package com.omnicrox.gtaa.common.timebottle;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.common.data.GTAAMachines;
import com.omnicrox.gtaa.config.GTAACommonConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.network.NetworkHooks;

/**
 * The acceleration a Time in a Bottle puts on a block. Port of NH-Utilities' EntityTimeAccelerator (Keriils,
 * GPL-3.0) to 1.20.1 and GTCEu Modern:
 * <ul>
 * <li>a block entity gets {@code rate} extra ticks per game tick, cut off after 1 ms;</li>
 * <li>a GregTech machine in "machine mode" (the default) instead gets {@code rate x 0.8} ticks added to the progress
 * of its running recipe, which costs no server time;</li>
 * <li>a block that ticks at random gets {@code rate} of those ticks every second game tick.</li>
 * </ul>
 * It lasts 600 ticks and does not check what it sits on, exactly like the original.
 */
public class TimeAcceleratorEntity extends Entity {

    public static final int ACCELERATION_TICK = 600;

    private static final EntityDataAccessor<Integer> RATE = SynchedEntityData.defineId(TimeAcceleratorEntity.class, EntityDataSerializers.INT);

    private int remaining = ACCELERATION_TICK;
    private boolean machineMode = true;

    public TimeAcceleratorEntity(EntityType<? extends TimeAcceleratorEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
        setInvulnerable(true);
    }

    public static int initialRate() {
        return GTAACommonConfig.TIME_BOTTLE_BOOST.get() ? 8 : 4;
    }

    public static int maxRate() {
        return GTAACommonConfig.TIME_BOTTLE_BOOST.get() ? 256 : 128;
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(RATE, 4);
    }

    public int getTimeRate() {
        return entityData.get(RATE);
    }

    public void setTimeRate(int rate) {
        entityData.set(RATE, Math.max(1, rate));
    }

    public int getRemainingTime() {
        return remaining;
    }

    public void setRemainingTime(int ticks) {
        remaining = ticks;
    }

    public void setMachineMode(boolean mode) {
        machineMode = mode;
    }

    /** 0 for the first speed, 1 for the next ...: which note to play and which picture to draw */
    public int step() {
        int i = (31 - Integer.numberOfLeadingZeros(Math.max(1, getTimeRate()))) - (GTAACommonConfig.TIME_BOTTLE_BOOST.get() ? 3 : 2);
        return i < 0 ? 0 : i;
    }

    @Override
    public void tick() {
        baseTick();
        if (level().isClientSide) return;
        if (remaining-- > 0) accelerate((ServerLevel) level(), blockPosition());
        if (remaining <= 0) discard();
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    private void accelerate(ServerLevel level, BlockPos pos) {
        if (!level.isLoaded(pos)) return;
        int rate = getTimeRate();
        BlockState state = level.getBlockState(pos);
        BlockEntity be = level.getBlockEntity(pos);
        MetaMachine machine = be instanceof IMachineBlockEntity mbe ? mbe.getMetaMachine() : null;
        if (machine != null && machine.getDefinition() == GTAAMachines.MAXWELL_MAKER) return;   // patience

        // Referenced GTNH to control the performance in 1ms
        long maxTime = System.nanoTime() + 1_000_000;
        try {
            if (GTAACommonConfig.TIME_BOTTLE_BLOCK_MODE.get() && state.isRandomlyTicking()
                    && level.getGameTime() % GTAACommonConfig.TIME_BOTTLE_BLOCK_INTERVAL.get() == 0) {
                for (int i = 0; i < rate; i++) {
                    BlockState now = level.getBlockState(pos);
                    if (!now.isRandomlyTicking()) break;
                    now.randomTick(level, pos, level.random);
                    if (System.nanoTime() > maxTime) break;
                }
            }
            if (be == null || be.isRemoved()) return;
            if (machineMode && machine != null && addProgress(machine, rate)) return;
            BlockEntityTicker ticker = state.getTicker(level, be.getType());
            if (ticker == null) return;
            for (int i = 0; i < rate; i++) {
                if (be.isRemoved()) break;
                ticker.tick(level, pos, state, be);
                if (System.nanoTime() > maxTime) break;
            }
        } catch (Exception e) {
            GTAA.LOGGER.warn("An error occurred accelerating the block at {}: {}", pos, e.toString());
        }
    }

    /**
     * Machine mode: adds {@code rate x discount} ticks to the running recipe.
     * @return true when the recipe was pushed on, false when the machine should get plain extra ticks instead: it
     *         has no recipe logic, or its logic is not the one working (many multiblocks here run their own loop
     *         from a tick subscription, the Mystical Cultivation Array for one, and only extra ticks reach that)
     */
    private static boolean addProgress(MetaMachine machine, int rate) {
        if (!(machine instanceof IRecipeLogicMachine rlm)) return false;
        RecipeLogic logic = rlm.getRecipeLogic();
        if (logic == null) return false;
        if (!logic.isWorking()) {
            // GregTech's own logic and not running: nothing to do, like the original ("not acceleration while machine
            // is shutdown"). Another mod's logic that never reports working runs its own loop: give that the ticks.
            return logic.getClass().getName().startsWith("com.gregtechceu.");
        }
        int duration = logic.getDuration();
        if (duration >= 2) {
            int add = (int) (rate * GTAACommonConfig.TIME_BOTTLE_GT_DISCOUNT.get());
            logic.setProgress(Math.min(duration, logic.getProgress() + add));
        }
        return true;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        setTimeRate(tag.getInt("timeRate"));
        machineMode = tag.getBoolean("isGregTechMachineMode");
        remaining = tag.getInt("remainingTime");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("timeRate", getTimeRate());
        tag.putBoolean("isGregTechMachineMode", machineMode);
        tag.putInt("remainingTime", remaining);
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 128 * 128;
    }
}
