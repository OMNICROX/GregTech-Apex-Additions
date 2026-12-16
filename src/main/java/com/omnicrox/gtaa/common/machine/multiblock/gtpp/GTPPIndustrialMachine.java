package com.omnicrox.gtaa.common.machine.multiblock.gtpp;

import com.gregtechceu.gtceu.api.block.ICoilType;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.utils.GTUtil;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import com.omnicrox.apexlib.multiblock.ApexHatches;
import com.omnicrox.gtaa.common.machine.multiblock.gtnl.GTNLWirelessMultiMachine;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraftforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Supplier;
import java.util.function.ToDoubleFunction;
import java.util.function.ToIntFunction;

/**
 * GT++ / GregTech 5 Unofficial's industrial machines (MTEExtendedPowerMultiBlockBase): the Industrial Centrifuge,
 * Electrolyzer, Extrusion Machine, Wire Factory, Maceration Stack, Large Sifter, Ore Washing Plant, Amazon Warehousing
 * Depot, Mass Solidifier, Large Electric Compressor, Large Thermal Refinery and Cryogenic Freezer.
 * <p>
 * Each is a {@link Spec}: parallels (mostly "N per voltage tier", the tier of the energy input), a duration factor and
 * an EU factor, all as GT5-Unofficial's ProcessingLogic numbers, with GregTech's normal (non-perfect) overclock.
 * Some read a tier from their structure: Item Pipe Casings (Tin 1 .. Black Plutonium 8), heating coils (Cupronickel 0)
 * and Solenoid Superconductor Coils (their voltage tier, MV 2 .. UMV 12). Some ramp up while they run (the centrifuge's
 * momentum, the Mass Solidifier's speed-up), some burn a fluid every second (the Cryogenic Freezer's Cryotheum).
 * Based on GregTech 5 Unofficial (GTNH team, LGPL-3.0).
 */
public class GTPPIndustrialMachine extends GTNLWirelessMultiMachine {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            GTPPIndustrialMachine.class, WorkableElectricMultiblockMachine.MANAGED_FIELD_HOLDER);

    /** match-context keys the structure predicates fill */
    public static final String ITEM_PIPE = "GTPPItemPipeTier", SOLENOID = "GTPPSolenoidTier";

    /** a value that grows while the machine runs and falls while it idles (GT5U: per 10 running / per 5 idle ticks) */
    public record Ramp(double min, double max, double gainPer10Ticks, double decayPer5Ticks, String format) {}

    public static final class Spec {

        ToIntFunction<GTPPIndustrialMachine> parallels = m -> 1;
        ToDoubleFunction<GTPPIndustrialMachine> duration = m -> 1;
        ToDoubleFunction<GTPPIndustrialMachine> eu = m -> 1;
        @Nullable Ramp ramp;
        @Nullable Supplier<FluidStack> upkeep;

        public Spec parallels(ToIntFunction<GTPPIndustrialMachine> f) {
            parallels = f;
            return this;
        }

        /** N parallels per voltage tier of the energy input */
        public Spec perTier(int n) {
            return parallels(m -> n * m.energyTier());
        }

        public Spec duration(ToDoubleFunction<GTPPIndustrialMachine> f) {
            duration = f;
            return this;
        }

        /** GT5U setSpeedBonus(1 / speed): recipes take 1/speed of their time */
        public Spec speed(double speed) {
            return duration(m -> 1 / speed);
        }

        public Spec eu(double factor) {
            return eu(m -> factor);
        }

        public Spec eu(ToDoubleFunction<GTPPIndustrialMachine> f) {
            eu = f;
            return this;
        }

        public Spec ramp(Ramp r) {
            ramp = r;
            return this;
        }

        /** this fluid every second while running; without it the recipe stops */
        public Spec upkeep(Supplier<FluidStack> perSecond) {
            upkeep = perSecond;
            return this;
        }
    }

    private final Spec spec;

    @Persisted @DescSynced
    private double ramp;
    @DescSynced
    private int itemPipeTier, coilTier = -1, solenoidTier;
    @DescSynced
    private boolean starved;
    private TickableSubscription tick;

    public GTPPIndustrialMachine(IMachineBlockEntity holder, Spec spec) {
        super(holder);
        this.spec = spec;
        this.ramp = spec.ramp == null ? 0 : spec.ramp.min();
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    // ---------------- what the numbers read ----------------

    /** GT5U GTUtility.getTier(getMaxInputVoltage()): the voltage tier of the energy input, at least LV */
    public int energyTier() {
        return Math.max(1, GTUtil.getFloorTierByVoltage(getMaxVoltage()));
    }

    public int itemPipeTier() {
        return itemPipeTier;
    }

    /** heating coil tier, Cupronickel 0 (GT5U HeatingCoilLevel.getTier()); -1 without coils */
    public int coilTier() {
        return coilTier;
    }

    /** voltage tier of the Solenoid Superconductor Coils (MV 2 .. UMV 12), 0 without */
    public int solenoidTier() {
        return solenoidTier;
    }

    public double ramp() {
        return ramp;
    }

    @Override
    public int maxParallel() {
        return Math.max(1, spec.parallels.applyAsInt(this));
    }

    @Override
    public double durationModifier() {
        return Math.max(0.01, spec.duration.applyAsDouble(this));
    }

    @Override
    public double euModifier() {
        return Math.max(0.01, spec.eu.applyAsDouble(this));
    }

    // ---------------- structure ----------------

    @Override
    public void onStructureFormed() {
        super.onStructureFormed();
        var ctx = getMultiblockState().getMatchContext();
        itemPipeTier = ctx.get(ITEM_PIPE) instanceof Integer t ? t : 0;
        solenoidTier = ctx.get(SOLENOID) instanceof Integer t ? t + 1 : 0; // MV is the first coil
        coilTier = ctx.get("CoilType") instanceof ICoilType c ? c.getTier() : -1;
        if (!isRemote() && (spec.ramp != null || spec.upkeep != null)) tick = subscribeServerTick(tick, this::upkeepTick);
    }

    @Override
    public void onStructureInvalid() {
        super.onStructureInvalid();
        itemPipeTier = 0;
        solenoidTier = 0;
        coilTier = -1;
        if (tick != null) {
            tick.unsubscribe();
            tick = null;
        }
    }

    // ---------------- running ----------------

    @Override
    public boolean beforeWorking(@Nullable GTRecipe recipe) {
        if (spec.upkeep != null && !ApexHatches.has(this, spec.upkeep.get())) {
            starved = true;
            return false;
        }
        starved = false;
        return super.beforeWorking(recipe);
    }

    private void upkeepTick() {
        long t = getOffsetTimer();
        boolean working = getRecipeLogic().isWorking();
        Ramp r = spec.ramp;
        if (r != null) {
            if (working && t % 10 == 0) ramp = Math.min(r.max(), ramp + r.gainPer10Ticks());
            else if (!working && t % 5 == 0) ramp = Math.max(r.min(), ramp - r.decayPer5Ticks());
        }
        if (spec.upkeep != null && working && t % 20 == 0) {
            starved = !ApexHatches.drain(this, spec.upkeep.get());
            if (starved) getRecipeLogic().interruptRecipe();
        }
    }

    /** whether the display shows GTCEu's coil tier (the Chemical Plant shows GT5U's) */
    protected boolean showCoilTier() {
        return true;
    }

    @Override
    public void addDisplayText(List<Component> textList) {
        super.addDisplayText(textList);
        if (!isFormed()) return;
        if (spec.ramp != null) textList.add(Component.literal(String.format(spec.ramp.format(), ramp)).withStyle(ChatFormatting.AQUA));
        if (itemPipeTier > 0) textList.add(Component.literal("Item Pipe Casing tier: §e" + itemPipeTier).withStyle(ChatFormatting.GRAY));
        if (coilTier >= 0 && showCoilTier()) textList.add(Component.literal("Heating coil tier: §e" + (coilTier + 1)).withStyle(ChatFormatting.GRAY));
        if (solenoidTier > 0) textList.add(Component.literal("Solenoid tier: §e" + com.gregtechceu.gtceu.api.GTValues.VNF[Math.min(solenoidTier, 14)])
                .withStyle(ChatFormatting.GRAY));
        if (starved && spec.upkeep != null) {
            FluidStack f = spec.upkeep.get();
            textList.add(Component.literal("Needs " + f.getAmount() + " mB/s of ").append(f.getDisplayName()).withStyle(ChatFormatting.RED));
        }
    }
}
