package com.omnicrox.gtaa.common.machine.multiblock;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.utils.GTUtil;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import com.omnicrox.gtaa.common.beamline.BeamInformation;
import com.omnicrox.gtaa.common.beamline.Particle;
import com.omnicrox.gtaa.common.machine.part.BeamHatchPartMachine;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Source Chamber: turns a material into a particle beam. Ported from GT New Horizons (gtnhlanth {@code MTESourceChamber},
 * LGPL-3.0). Every recipe is one second long and makes one beam packet. The beam's energy grows with the voltage above the
 * recipe's own: E = min(material maximum x (1 - 1.001^(-ratio x (V - recipe EU/t))), particle maximum).
 * No overclocking: more voltage means a harder beam, not a faster one.
 */
public class SourceChamberMachine extends WorkableElectricMultiblockMachine {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            SourceChamberMachine.class, WorkableElectricMultiblockMachine.MANAGED_FIELD_HOLDER);

    /** recipe data keys */
    public static final String PARTICLE = "beam_particle", RATE = "beam_rate", MAX_ENERGY = "beam_max_energy",
            FOCUS = "beam_focus", ENERGY_RATIO = "beam_energy_ratio", RECIPE_EUT = "beam_recipe_eut";

    @Persisted @DescSynced private float outEnergy;
    @Persisted @DescSynced private int outRate;
    @Persisted @DescSynced private int outParticle;
    @Persisted @DescSynced private float outFocus;

    public SourceChamberMachine(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    /** the original formula; all energies in keV, voltages in EU/t */
    public static float beamEnergy(float materialMax, float ratio, long machineVoltage, long recipeEUt, Particle particle) {
        double e = materialMax * (1 - Math.pow(1.001, -ratio * (double) (machineVoltage - recipeEUt)));
        return (float) Math.min(e, particle.maxSourceEnergy());
    }

    @Override
    public boolean beforeWorking(@Nullable GTRecipe recipe) {
        if (recipe == null || !recipe.data.contains(PARTICLE)) return false;
        int id = recipe.data.getInt(PARTICLE);
        if (id < 0 || id >= Particle.VALUES.length) return false;
        long recipeEUt = recipe.data.getLong(RECIPE_EUT);
        float energy = beamEnergy(recipe.data.getFloat(MAX_ENERGY), recipe.data.getFloat(ENERGY_RATIO), getMaxVoltage(),
                recipeEUt, Particle.VALUES[id]);
        if (energy <= 0) return false;   // not enough voltage above the recipe's own to make a beam at all
        if (!super.beforeWorking(recipe)) return false;
        outEnergy = energy;
        outRate = recipe.data.getInt(RATE);
        outParticle = id;
        outFocus = recipe.data.getFloat(FOCUS);
        BeamInformation beam = new BeamInformation(outEnergy, outRate, Particle.VALUES[outParticle], outFocus);
        for (var part : getParts())
            if (part instanceof BeamHatchPartMachine hatch && hatch.getIo() == IO.OUT) hatch.setBeam(beam);
        return true;
    }

    /** for the structure test and tooling */
    public String debugStatus() {
        return "working=" + getRecipeLogic().isWorking() + " status=" + getRecipeLogic().getStatus() + " out=" + outEnergy
                + "keV rate=" + outRate + " particle=" + outParticle + " stored=" + (energyContainer == null ? -1 : energyContainer.getEnergyStored());
    }

    public void debugAddEnergy(long eu) {
        if (energyContainer != null) energyContainer.changeEnergy(eu);
    }

    @Override
    public void addDisplayText(List<Component> text) {
        super.addDisplayText(text);
        if (!isFormed()) return;
        text.add(Component.literal("§7Input: §e" + GTValues.VNF[GTUtil.getTierByVoltage(getMaxVoltage())]));
        if (outRate > 0 && getRecipeLogic().isWorking() && outParticle >= 0 && outParticle < Particle.VALUES.length) {
            Particle p = Particle.VALUES[outParticle];
            text.add(Component.literal("§6").append(Component.translatable(p.translationKey()))
                    .append(Component.literal(" §7" + p.getShortName())));
            text.add(Component.literal("§7Energy: §a" + String.format("%,.1f", outEnergy) + " keV"));
            text.add(Component.literal("§7Focus: §b" + outFocus + "§7   Amount: §b" + outRate));
        }
    }
}
