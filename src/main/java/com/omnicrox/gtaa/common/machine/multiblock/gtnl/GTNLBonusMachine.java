package com.omnicrox.gtaa.common.machine.multiblock.gtnl;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.block.ICoilType;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.utils.GTUtil;
import com.omnicrox.gtaa.common.glass.GTAAGlass;
import com.omnicrox.gtaa.common.machine.multiblock.ComponentAssemblyLineMachine;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * A GT-Not-Leisure endgame ("wireless") machine with the per-machine bonus of its original class on top of
 * {@link GTNLWirelessMultiMachine}'s numbers. Ports: Mega Wiremill, Engraving Laser Plant, Integrated Assembly
 * Facility, Aetron Pressor, Heavy Rolling, ... (see {@code GTAAGTNLWirelessMachines}).
 * <p>Based on code from GT-Not-Leisure (HFstudio, LineBroke and contributors). This file is subject to the additional
 * terms in LICENSE-ADDITIONAL-TERMS.md.
 */
public class GTNLBonusMachine extends GTNLWirelessMultiMachine {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            GTNLBonusMachine.class, com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine.MANAGED_FIELD_HOLDER);

    /**
     * Per-tier factors (1 = none), applied as factor^tier to both duration and EU unless noted.
     * @param coilDuration  duration x this per heating coil tier (Cupronickel = 0)
     * @param coilEu        EU x this per heating coil tier
     * @param glass         duration and EU x this per glass voltage tier
     * @param casing        duration and EU x this per Component Assembly Line Casing tier (LV = 0)
     * @param voltage       duration and EU x this per voltage tier of the energy hatches
     * @param slowType      recipes of this type get 1/16 of the parallels (GTNL's second mode), or null
     */
    public record Bonus(double coilDuration, double coilEu, double glass, double casing, double voltage, GTRecipeType slowType) {

        public static final Bonus NONE = new Bonus(1, 1, 1, 1, 1, null);

        public static Bonus coil(double duration) {
            return new Bonus(duration, 1, 1, 1, 1, null);
        }

        public static Bonus coilBoth(double f) {
            return new Bonus(f, f, 1, 1, 1, null);
        }

        public static Bonus glass(double f) {
            return new Bonus(1, 1, f, 1, 1, null);
        }

        public static Bonus glassCasing(double f, GTRecipeType slowType) {
            return new Bonus(1, 1, f, f, 1, slowType);
        }

        public static Bonus voltage(double f) {
            return new Bonus(1, 1, 1, 1, f, null);
        }

        public boolean usesCoil() {
            return coilDuration != 1 || coilEu != 1;
        }

        public boolean usesGlass() {
            return glass != 1;
        }

        public boolean usesCasing() {
            return casing != 1;
        }
    }

    private final Bonus bonus;
    @DescSynced private int coilTier = -1;
    @DescSynced private int glassTier;
    @DescSynced private int casingTier;

    public GTNLBonusMachine(IMachineBlockEntity holder, Bonus bonus, Object... args) {
        super(holder, args);
        this.bonus = bonus;
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    public Bonus bonus() {
        return bonus;
    }

    @Override
    public void onStructureFormed() {
        super.onStructureFormed();
        var ctx = getMultiblockState().getMatchContext();
        Object coil = ctx.get("CoilType");
        coilTier = coil instanceof ICoilType c ? c.getTier() : -1;
        glassTier = bonus.usesGlass() ? Math.max(0, GTAAGlass.structureTier(this)) : 0;
        Object casing = ctx.get(ComponentAssemblyLineMachine.CTX_CASING);
        casingTier = casing instanceof Integer i ? Math.max(0, i - 1) : 0;
    }

    private int voltageTier() {
        var e = getEnergyContainer();
        return e == null ? 0 : GTUtil.getTierByVoltage(e.getInputVoltage());
    }

    private double tierFactor(boolean eu) {
        double f = 1;
        if (coilTier > 0) f *= Math.pow(eu ? bonus.coilEu : bonus.coilDuration, coilTier);
        f *= Math.pow(bonus.glass, glassTier);
        f *= Math.pow(bonus.casing, casingTier);
        if (bonus.voltage != 1) f *= Math.pow(bonus.voltage, voltageTier());
        return f;
    }

    @Override
    public double durationModifier() {
        return super.durationModifier() * tierFactor(false);
    }

    @Override
    public double euModifier() {
        return super.euModifier() * tierFactor(true);
    }

    @Override
    public int maxParallel(GTRecipe recipe) {
        int max = super.maxParallel(recipe);
        if (bonus.slowType != null && recipe.recipeType == bonus.slowType) max = Math.max(1, max >> 4);
        return max;
    }

    @Override
    public void addDisplayText(List<Component> textList) {
        super.addDisplayText(textList);
        if (!isFormed()) return;
        if (bonus.usesCoil() && coilTier >= 0)
            textList.add(Component.literal("Coil tier: " + coilTier).withStyle(ChatFormatting.GRAY));
        if (bonus.usesGlass())
            textList.add(Component.literal("Glass tier: " + GTValues.VNF[Math.min(glassTier, GTValues.VNF.length - 1)]).withStyle(ChatFormatting.GRAY));
        if (bonus.usesCasing())
            textList.add(Component.literal("Casing tier: " + GTValues.VNF[Math.min(casingTier + 1, GTValues.VNF.length - 1)]).withStyle(ChatFormatting.GRAY));
    }
}
