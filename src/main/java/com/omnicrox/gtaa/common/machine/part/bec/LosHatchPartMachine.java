package com.omnicrox.gtaa.common.machine.part.bec;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.RequireRerender;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * Line-of-Sight Connector Hatch, ported from GT5-Unofficial ({@code MTEHatchLoS}, TecTech): links to another connector
 * that faces it, up to 128 blocks away, with nothing opaque in between. It links a Bose-Einstein Condensate Teleportation
 * Node to its Observation Array. The link is checked when placed or turned, and every five seconds.
 */
public class LosHatchPartMachine extends MultiblockPartMachine {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            LosHatchPartMachine.class, MultiblockPartMachine.MANAGED_FIELD_HOLDER);

    public static final int RANGE = 128;

    @DescSynced
    @RequireRerender
    @Nullable
    private BlockPos connection;
    private TickableSubscription scanner;

    public LosHatchPartMachine(IMachineBlockEntity holder) {
        super(holder);
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    @Override
    public boolean canShared() {
        return false;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (getLevel() != null && !getLevel().isClientSide) scanner = subscribeServerTick(scanner, this::tick);
    }

    @Override
    public void onUnload() {
        super.onUnload();
        if (scanner != null) {
            scanner.unsubscribe();
            scanner = null;
        }
        LosHatchPartMachine other = getConnectedHatch();
        if (other != null) other.disconnect();
        connection = null;
    }

    @Override
    public void onRotated(Direction oldFacing, Direction newFacing) {
        super.onRotated(oldFacing, newFacing);
        if (getLevel() != null && !getLevel().isClientSide) {
            LosHatchPartMachine other = getConnectedHatch();
            if (other != null) {
                disconnect();
                other.disconnect();
            }
            scan();
        }
    }

    private void tick() {
        long t = getOffsetTimer();
        if (t == 1 || t % 100 == 0) scan();
    }

    public boolean isConnected() {
        return connection != null;
    }

    private void disconnect() {
        connection = null;
    }

    private void connect(LosHatchPartMachine other) {
        connection = other.getPos();
    }

    @Nullable
    public LosHatchPartMachine getConnectedHatch() {
        Level level = getLevel();
        if (connection == null || level == null || !level.isLoaded(connection)) return null;
        if (MetaMachine.getMachine(level, connection) instanceof LosHatchPartMachine l) return l;
        connection = null;
        return null;
    }

    /** the first controller this hatch belongs to */
    @Nullable
    public IMultiController owner() {
        var cs = getControllers();
        return cs.isEmpty() ? null : cs.first();
    }

    /** GT5U's doScan: walk forward until a connector, an opaque block or the range */
    public void scan() {
        Level level = getLevel();
        if (level == null || level.isClientSide) return;
        Direction facing = getFrontFacing();
        BlockPos pos = getPos().relative(facing);
        for (int i = 0; i < RANGE; i++) {
            if (!level.isLoaded(pos)) break;
            if (MetaMachine.getMachine(level, pos) instanceof LosHatchPartMachine other) {
                if (other.getFrontFacing() == facing.getOpposite()) {
                    if (other == getConnectedHatch() && other.getConnectedHatch() == this) return;
                    LosHatchPartMachine mine = getConnectedHatch();
                    if (mine != null) { disconnect(); mine.disconnect(); }
                    LosHatchPartMachine theirs = other.getConnectedHatch();
                    if (theirs != null) { other.disconnect(); theirs.disconnect(); }
                    connect(other);
                    other.connect(this);
                } else {
                    LosHatchPartMachine mine = getConnectedHatch();
                    if (mine != null) { disconnect(); mine.disconnect(); }
                }
                return;
            }
            if (level.getBlockState(pos).getLightBlock(level, pos) > 0) break;
            pos = pos.relative(facing);
        }
        LosHatchPartMachine mine = getConnectedHatch();
        if (mine != null) {
            disconnect();
            if (mine.getConnectedHatch() == this) mine.disconnect();
        }
    }
}
