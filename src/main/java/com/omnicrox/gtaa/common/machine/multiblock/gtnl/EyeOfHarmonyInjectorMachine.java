package com.omnicrox.gtaa.common.machine.multiblock.gtnl;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableFluidTank;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import com.omnicrox.apexlib.multiblock.ApexHatches;
import com.omnicrox.gtaa.GTAA;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fml.common.Mod;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Eye of Harmony Injector, ported from GT-Not-Leisure (EyeOfHarmonyInjector, "Love from Korosensei"). Feeds hydrogen
 * and helium from its own input hatches straight into linked Eyes of Harmony (GTNA's), up to what each Eye's current
 * planet needs (GTNL's "auto max amount"). Linking works like GTNL's: sneak-right-click the injector controller with a
 * Data Stick, then right-click an Eye of Harmony controller with that stick. Sneak + screwdriver on the injector clears
 * its links. GTNA's Eye has no raw star matter tank, so that part of GTNL's injector has nothing to fill here.
 * <p>
 * GTNA's Eye is read through reflection (its hydrogen / helium fields and the current planet's program), so GTAA has
 * no hard dependency on GTNA.
 */
@Mod.EventBusSubscriber(modid = GTAA.MOD_ID)
public class EyeOfHarmonyInjectorMachine extends WorkableElectricMultiblockMachine {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            EyeOfHarmonyInjectorMachine.class, WorkableElectricMultiblockMachine.MANAGED_FIELD_HOLDER);

    public static final String STICK_TYPE = "EyeOfHarmonyInjector";
    public static final String EOH_CLASS = "com.raishxn.gtna.common.machine.multiblock.noenergy.EyeOfHarmonyMachine";

    /** saved by hand in saveCustomPersistedData */
    protected final List<BlockPos> links = new ArrayList<>();
    /** one line per linked Eye, joined with newlines (synced to the client for the controller screen) */
    @DescSynced
    protected String status = "";
    private TickableSubscription tickSub;

    public EyeOfHarmonyInjectorMachine(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    @Override
    public void onStructureFormed() {
        super.onStructureFormed();
        if (!isRemote()) tickSub = subscribeServerTick(tickSub, this::tick);
    }

    @Override
    public void onStructureInvalid() {
        super.onStructureInvalid();
        if (tickSub != null) {
            tickSub.unsubscribe();
            tickSub = null;
        }
    }

    @Override
    public void saveCustomPersistedData(@org.jetbrains.annotations.NotNull CompoundTag tag, boolean forDrop) {
        super.saveCustomPersistedData(tag, forDrop);
        long[] arr = new long[links.size()];
        for (int i = 0; i < arr.length; i++) arr[i] = links.get(i).asLong();
        tag.putLongArray("eohLinks", arr);
    }

    @Override
    public void loadCustomPersistedData(@org.jetbrains.annotations.NotNull CompoundTag tag) {
        super.loadCustomPersistedData(tag);
        links.clear();
        for (long l : tag.getLongArray("eohLinks")) links.add(BlockPos.of(l));
    }

    // ---------------- GTNA Eye of Harmony access ----------------

    private static Field hydrogenField, heliumField;
    private static Method catalogMethod;
    private static boolean reflectionFailed;

    private static boolean isEye(MetaMachine m) {
        return m != null && m.getClass().getName().equals(EOH_CLASS);
    }

    private static synchronized boolean resolve(Class<?> eye) {
        if (reflectionFailed) return false;
        if (hydrogenField != null) return true;
        try {
            hydrogenField = eye.getDeclaredField("hydrogen");
            heliumField = eye.getDeclaredField("helium");
            catalogMethod = eye.getDeclaredMethod("catalog", ServerLevel.class);
            hydrogenField.setAccessible(true);
            heliumField.setAccessible(true);
            catalogMethod.setAccessible(true);
            return true;
        } catch (Throwable t) {
            reflectionFailed = true;
            GTAA.LOGGER.warn("[GTAA] Eye of Harmony Injector: cannot read GTNA's Eye of Harmony ({})", t.toString());
            return false;
        }
    }

    /** [hydrogen needed, helium needed] for the Eye's current planet, or null when it has none */
    private static long[] required(MetaMachine eye, ServerLevel level) {
        try {
            Object catalog = catalogMethod.invoke(eye, level);
            if (catalog == null) return null;
            Object program = catalog.getClass().getMethod("program").invoke(catalog);
            long h = ((Number) program.getClass().getMethod("hydrogen").invoke(program)).longValue();
            long he = ((Number) program.getClass().getMethod("helium").invoke(program)).longValue();
            return new long[] { h, he };
        } catch (Throwable t) {
            return null;
        }
    }

    // ---------------- feeding ----------------

    private void tick() {
        if (getOffsetTimer() % 20 != 0 || !(getLevel() instanceof ServerLevel level)) return;
        List<String> lines = new ArrayList<>();
        for (BlockPos pos : links) {
            if (!level.isLoaded(pos)) {
                lines.add(pos.toShortString() + ": not loaded");
                continue;
            }
            MetaMachine m = MetaMachine.getMachine(level, pos);
            if (!isEye(m) || !resolve(m.getClass())) {
                lines.add(pos.toShortString() + ": no Eye of Harmony");
                continue;
            }
            long[] need = required(m, level);
            if (need == null) {
                lines.add(pos.toShortString() + ": no planet");
                continue;
            }
            try {
                long h = hydrogenField.getLong(m), he = heliumField.getLong(m);
                long nh = h + drain(GTMaterials.Hydrogen.getFluid(), need[0] - h);
                long nhe = he + drain(GTMaterials.Helium.getFluid(), need[1] - he);
                if (nh != h || nhe != he) {
                    hydrogenField.setLong(m, nh);
                    heliumField.setLong(m, nhe);
                    m.markDirty();
                }
                lines.add(pos.toShortString() + ": H " + fmt(nh) + "/" + fmt(need[0]) + ", He " + fmt(nhe) + "/" + fmt(need[1]));
            } catch (Throwable t) {
                lines.add(pos.toShortString() + ": error");
            }
        }
        String joined = String.join("\n", lines);
        if (!joined.equals(status)) status = joined;
        getRecipeLogic().setStatus(links.isEmpty() ? com.gregtechceu.gtceu.api.machine.trait.RecipeLogic.Status.IDLE :
                com.gregtechceu.gtceu.api.machine.trait.RecipeLogic.Status.WORKING);
    }

    private static String fmt(long mb) {
        return String.format("%,d", mb / 1000) + " B";
    }

    /** drains up to amount mB of the fluid from the input hatches, returns what was drained */
    private long drain(Fluid fluid, long amount) {
        long done = 0;
        if (amount <= 0) return 0;
        for (NotifiableFluidTank tank : ApexHatches.fluidTanks(this, IO.IN)) {
            for (int t = 0; t < tank.getTanks() && done < amount; t++) {
                FluidStack in = tank.getFluidInTank(t);
                if (in.isEmpty() || in.getFluid() != fluid) continue;
                int want = (int) Math.min(Integer.MAX_VALUE, amount - done);
                FluidStack got = tank.getStorages()[t].drain(want, IFluidHandler.FluidAction.EXECUTE);
                done += got.getAmount();
            }
            if (done >= amount) break;
        }
        return done;
    }

    // ---------------- linking ----------------

    @Override
    public InteractionResult onUse(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.Level world,
                                   BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        if (player.isShiftKeyDown() && GTItems.TOOL_DATA_STICK.isIn(held)) {
            if (!world.isClientSide) {
                CompoundTag tag = held.getOrCreateTag();
                tag.putString("type", STICK_TYPE);
                tag.putInt("x", getPos().getX());
                tag.putInt("y", getPos().getY());
                tag.putInt("z", getPos().getZ());
                tag.putString("dim", world.dimension().location().toString());
                player.displayClientMessage(Component.literal("Injector saved: right-click an Eye of Harmony controller to link it"), true);
            }
            return InteractionResult.sidedSuccess(world.isClientSide);
        }
        return super.onUse(state, world, pos, player, hand, hit);
    }

    @Override
    protected InteractionResult onScrewdriverClick(Player player, InteractionHand hand, Direction gridSide, BlockHitResult hitResult) {
        if (player.isShiftKeyDown()) {
            if (!isRemote()) {
                links.clear();
                status = "";
                player.displayClientMessage(Component.literal("All Eye of Harmony links cleared"), true);
            }
            return InteractionResult.CONSUME;
        }
        return super.onScrewdriverClick(player, hand, gridSide, hitResult);
    }

    /** right-clicking an Eye of Harmony with a saved Data Stick links it to the injector */
    @SubscribeEvent
    public static void onRightClick(PlayerInteractEvent.RightClickBlock event) {
        ItemStack held = event.getItemStack();
        if (!GTItems.TOOL_DATA_STICK.isIn(held) || held.getTag() == null || !STICK_TYPE.equals(held.getTag().getString("type"))) return;
        var level = event.getLevel();
        MetaMachine target = MetaMachine.getMachine(level, event.getPos());
        if (!isEye(target)) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (level.isClientSide) return;
        CompoundTag tag = held.getTag();
        BlockPos injectorPos = new BlockPos(tag.getInt("x"), tag.getInt("y"), tag.getInt("z"));
        Player player = event.getEntity();
        if (!level.dimension().location().toString().equals(tag.getString("dim"))) {
            player.displayClientMessage(Component.literal("Link failed: the injector is in another dimension"), true);
            return;
        }
        if (!(MetaMachine.getMachine(level, injectorPos) instanceof EyeOfHarmonyInjectorMachine injector)) {
            player.displayClientMessage(Component.literal("Link failed: no injector at " + injectorPos.toShortString()), true);
            return;
        }
        BlockPos eye = event.getPos().immutable();
        if (!injector.links.contains(eye)) injector.links.add(eye);
        injector.markDirty();
        player.displayClientMessage(Component.literal("Link successful (" + injector.links.size() + " linked)"), true);
    }

    // ---------------- display ----------------

    @Override
    public void addDisplayText(List<Component> textList) {
        super.addDisplayText(textList);
        if (!isFormed()) return;
        String[] lines = status.isEmpty() ? new String[0] : status.split("\n");
        textList.add(Component.literal("Linked Eyes of Harmony: " + lines.length).withStyle(ChatFormatting.AQUA));
        for (String s : lines) textList.add(Component.literal(" " + s).withStyle(ChatFormatting.GRAY));
        if (lines.length == 0)
            textList.add(Component.literal("Sneak-click with a Data Stick, then click an Eye of Harmony").withStyle(ChatFormatting.GRAY));
    }
}
