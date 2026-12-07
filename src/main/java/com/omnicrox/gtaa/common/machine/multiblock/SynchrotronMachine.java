package com.omnicrox.gtaa.common.machine.multiblock;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.IEnergyContainer;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.utils.GTUtil;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import com.omnicrox.gtaa.common.beamline.BeamInformation;
import com.omnicrox.gtaa.common.beamline.Particle;
import com.omnicrox.gtaa.common.machine.part.BeamHatchPartMachine;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * Synchrotron. Ported from GT New Horizons (gtnhlanth {@code MTESynchrotron}, LGPL-3.0): the same structure and formulas.
 * It bends a beam of charged particles round a ring and sends on the light they give off: the output is always photons.
 * Photon energy rises steeply with the input beam's energy and with the antenna tier; the amount of photons rises with
 * the square root of the power. Four energy hatches, all of one kind.
 */
public class SynchrotronMachine extends BeamlineMachine {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            SynchrotronMachine.class, BeamlineMachine.MANAGED_FIELD_HOLDER);

    /** coolant used every second */
    public static final int CONSUMED_FLUID = 32_000;
    /** the input beam needs at least this focus */
    public static final int MIN_INPUT_FOCUS = 25;
    /** match context key: int[1] holding the antenna tier, 0 while none was seen */
    public static final String ANTENNA = "gtaa_antenna_tier";

    @Persisted @DescSynced private int antennaTier;
    @Persisted @DescSynced private float machineFocus;

    public SynchrotronMachine(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    @Override
    public void onStructureFormed() {
        super.onStructureFormed();
        int[] tier = getMultiblockState().getMatchContext().get(ANTENNA);
        antennaTier = tier == null ? 0 : tier[0];
    }

    // ---- the original formulas
    public static float voltageFactor(long eu) {
        return (float) (Math.sqrt(eu) / 1500);
    }

    /** photon energy in keV: E_in^(1.13 x tier^(4/9)) / 40,000,000 x (1 - 0.15^(EU / (30384 x tier^2.5))) */
    public static double outputParticleEnergy(long voltage, double inputParticleEnergy, int antennaTier) {
        return (Math.pow(inputParticleEnergy, 1.13 * Math.pow(antennaTier, 4.0 / 9.0)) / 40_000_000)
                * (1 - (Math.pow(0.15, (voltage) / ((Math.pow(antennaTier, 2.5) * 30384.0)))));
    }

    public static float machineFocus(int temperature) {
        return (float) Math.min(Math.max(Math.pow(1.5, -1.0 / 40.0 * (temperature - 480)), 10), 90);
    }

    public static float outputRatio(float voltageFactor, int antennaTier) {
        return (float) (voltageFactor / (10.0 / Math.pow(2.5, antennaTier)));
    }

    public static float outputFocus(float inputFocus, float machineFocus) {
        return inputFocus > machineFocus ? (inputFocus + machineFocus) / 2.5f : inputFocus * (machineFocus / 100);
    }

    @Override
    protected void cycle() {
        BeamHatchPartMachine in = beamHatch(IO.IN);
        if (in == null || energyContainer == null || antennaTier <= 0) { clear(IDLE); return; }
        BeamInformation beam = in.takeBeam();
        Coolant coolant = coolant();
        if (coolant == null) { clear(NO_COOLANT); return; }
        if (beam.isEmpty() || beam.energy() <= 0) { clear(IDLE); return; }
        if (beam.focus() < MIN_INPUT_FOCUS) { clear(LOW_FOCUS); return; }
        if (!beam.particle().canAccelerate()) { clear(NO_CHARGE); return; }

        // four hatches of one voltage and one amperage; the machine uses all they can take
        List<IEnergyContainer> hatches = energyHatches();
        if (hatches.size() != 4) { clear(BAD_HATCHES); return; }
        long volts = hatches.get(0).getInputVoltage(), amps = hatches.get(0).getInputAmperage();
        for (IEnergyContainer h : hatches)
            if (h.getInputVoltage() != volts || h.getInputAmperage() != amps) { clear(BAD_HATCHES); return; }
        long totalAmps = amps * 4;
        long voltage = volts * totalAmps;
        long perTick = volts * 15 / 16 * totalAmps;

        float focus = machineFocus(coolant.temp());
        int rate = (int) (beam.rate() * outputRatio(voltageFactor(voltage), antennaTier));
        if (rate == 0) { clear(LOW_VOLTAGE); return; }
        if (!coolant.usable(CONSUMED_FLUID)) { clear(NO_COOLANT); return; }
        if (!hasPower(perTick)) { clear(NO_POWER); return; }

        drain = perTick;
        useCoolant(coolant, CONSUMED_FLUID);
        machineFocus = focus;
        outEnergy = (float) outputParticleEnergy(voltage, beam.energy(), antennaTier);
        outFocus = outputFocus(beam.focus(), focus);
        outRate = rate;
        send(Particle.PHOTON);
    }

    @Override
    public String debugStatus() {
        return "antenna=" + antennaTier + " machineFocus=" + machineFocus + " " + super.debugStatus();
    }

    @Override
    public void addDisplayText(List<Component> text) {
        if (!isFormed()) { super.addDisplayText(text); return; }
        text.add(Component.literal("§7Antenna tier: §e" + antennaTier));
        if (energyContainer != null)
            text.add(Component.literal("§7Input: §e" + GTValues.VNF[GTUtil.getTierByVoltage(energyContainer.getInputVoltage())]));
        switch (status) {
            case RUNNING -> {
                beamText(text, "Emitting");
                text.add(Component.literal("§7Machine focus: §b" + String.format("%.1f", machineFocus)));
            }
            case NO_COOLANT -> text.add(Component.literal("§cNeeds " + String.format("%,d", CONSUMED_FLUID) + " L/s of coolant below " + MAX_COOLANT_TEMP + " K"));
            case NO_CHARGE -> text.add(Component.literal("§cThis particle has no charge: it cannot be accelerated"));
            case NO_POWER -> text.add(Component.literal("§cNot enough power"));
            case LOW_FOCUS -> text.add(Component.literal("§cThe input beam's focus is below " + MIN_INPUT_FOCUS));
            case BAD_HATCHES -> text.add(Component.literal("§cNeeds four energy hatches of the same voltage and amperage"));
            case LOW_VOLTAGE -> text.add(Component.literal("§cToo little power: no photons come out"));
            default -> text.add(Component.literal("§7Waiting for a beam"));
        }
    }
}
