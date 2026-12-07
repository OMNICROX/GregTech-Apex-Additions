package com.omnicrox.gtaa.common.machine.multiblock;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableFluidTank;
import com.gregtechceu.gtceu.api.pattern.BlockPattern;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.utils.GTUtil;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import com.omnicrox.gtaa.common.beamline.BeamInformation;
import com.omnicrox.gtaa.common.beamline.Particle;
import com.omnicrox.gtaa.common.data.GTAABeamlineMachines;
import com.omnicrox.gtaa.common.machine.part.BeamHatchPartMachine;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

import java.util.List;

/**
 * Linear Accelerator. Ported from GT New Horizons (gtnhlanth {@code MTELINAC}, LGPL-3.0): the same structure pieces, length
 * rule and formulas. It takes a beam of a charged particle and raises its energy; a longer machine and more power give
 * more energy, a longer machine and warmer coolant cost focus. No recipes: it runs once a second while a beam arrives.
 * <p>
 * Structure: base (8 slices), then 1-33 pairs of layer slices, then the end piece (9 slices): 19 to 83 blocks long.
 * GTCEu can only repeat single slices, so there is one pattern per length and the controller tries them in turn.
 */
public class LinacMachine extends BeamlineMachine {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            LinacMachine.class, BeamlineMachine.MANAGED_FIELD_HOLDER);

    public static final int MIN_PAIRS = 1, MAX_PAIRS = 33;

    @Persisted @DescSynced private int pairs = MIN_PAIRS;
    /** why the shortest length that was tried first did not match (for the structure test) */
    public transient String firstError;

    public LinacMachine(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    /** blocks from the front face to the back face */
    public int length() {
        return 17 + 2 * pairs;
    }

    // ---- structure: one pattern per length
    @Override
    public BlockPattern getPattern() {
        return GTAABeamlineMachines.linacPattern(pairs);
    }

    @Override
    public boolean checkPattern() {
        int known = pairs;
        if (getPattern().checkPatternAt(getMultiblockState(), false)) return true;
        var first = getMultiblockState().error;
        firstError = first == null ? null : (first.getPos() + " " + (first.getErrorInfo() == null ? "" : first.getErrorInfo().getString()));
        for (int n = MIN_PAIRS; n <= MAX_PAIRS; n++) {
            if (n == known) continue;
            pairs = n;
            if (getPattern().checkPatternAt(getMultiblockState(), false)) return true;
        }
        pairs = known;
        return false;
    }

    // ---- the original formulas
    public static float machineEnergy(int length, long voltage) {
        return (float) Math.max((length - 1) / 4.0 * Math.pow(voltage, 1.0 / 3.0), 50);
    }

    public static float outputEnergy(float inputEnergy, Particle particle, float machineEnergy) {
        inputEnergy = Math.min(inputEnergy, 7500);   // does not scale past 7500 keV: no chaining LINACs for free
        return (float) Math.pow(10, 1 + inputEnergy / particle.maxSourceEnergy()) * machineEnergy;
    }

    public static float temperatureFactor(int fluidTemp) {
        return (float) Math.pow(1.1, 0.2 * fluidTemp);
    }

    public static float outputFocus(float inputFocus, int length, int fluidTemp) {
        float machineFocus = (-0.9f * (length - 1) * temperatureFactor(fluidTemp)) + 110;
        machineFocus = Math.min(Math.max(machineFocus, 5), 90);
        return inputFocus > machineFocus ? (inputFocus + machineFocus) / 2 : inputFocus * (machineFocus / 100);
    }

    @Override
    protected void cycle() {
        BeamHatchPartMachine in = beamHatch(IO.IN);
        if (in == null || energyContainer == null) { clear(IDLE); return; }
        BeamInformation beam = in.takeBeam();
        if (beam.isEmpty() || beam.energy() <= 0) { clear(IDLE); return; }
        if (!beam.particle().canAccelerate()) { clear(NO_CHARGE); return; }

        // coolant: 1000 L per block of length each second
        int need = 1000 * length();
        Coolant coolant = coolant();
        if (coolant == null || !coolant.usable(need)) { clear(NO_COOLANT); return; }

        // power: 1 A of the hatch voltage with one energy hatch, the whole input with two
        long volts = energyContainer.getInputVoltage();
        long power = energyHatches().size() <= 1 ? volts : volts * Math.max(1, energyContainer.getInputAmperage());
        long perTick = power * 15 / 16;
        if (!hasPower(perTick)) { clear(NO_POWER); return; }
        drain = perTick;
        useCoolant(coolant, need);

        outEnergy = outputEnergy(beam.energy(), beam.particle(), machineEnergy(length(), power));
        outFocus = outputFocus(beam.focus(), length(), coolant.temp());
        outRate = beam.rate();
        send(beam.particle());
    }

    @Override
    public String debugStatus() {
        return "pairs=" + pairs + " length=" + length() + " " + super.debugStatus();
    }

    @Override
    public void addDisplayText(List<Component> text) {
        if (!isFormed()) { super.addDisplayText(text); return; }
        text.add(Component.literal("§7Length: §e" + length() + "§7 blocks"));
        if (energyContainer != null)
            text.add(Component.literal("§7Input: §e" + GTValues.VNF[GTUtil.getTierByVoltage(energyContainer.getInputVoltage())]));
        switch (status) {
            case RUNNING -> beamText(text, "Accelerating");
            case NO_COOLANT -> text.add(Component.literal("§cNeeds " + String.format("%,d", 1000 * length()) + " L/s of coolant below " + MAX_COOLANT_TEMP + " K"));
            case NO_CHARGE -> text.add(Component.literal("§cThis particle has no charge: it cannot be accelerated"));
            case NO_POWER -> text.add(Component.literal("§cNot enough power"));
            default -> text.add(Component.literal("§7Waiting for a beam"));
        }
    }
}
