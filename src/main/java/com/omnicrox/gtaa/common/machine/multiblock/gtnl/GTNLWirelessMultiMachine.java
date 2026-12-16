package com.omnicrox.gtaa.common.machine.multiblock.gtnl;

import com.gregtechceu.gtceu.api.capability.IParallelHatch;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.TieredPartMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.modifier.ModifierFunction;
import com.gregtechceu.gtceu.common.data.GTRecipeModifiers;
import com.omnicrox.apexlib.multiblock.ApexModifiers;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * GT-Not-Leisure's WirelessEnergyMultiMachineBase numbers (GT-Odyssey / 犰狳重工 machines such as the Neutronium
 * Wire Cutter and the Kerr-Newman Homogenizer):
 * <ul>
 * <li>8 parallels, 1/5 of the duration, 60% EU;</li>
 * <li>a Parallel Controller Hatch gives 16x its parallels, and per voltage tier of the hatch the duration x0.75 and
 * EU -2 points. GTNL's Parallel Controller Hatch is a GregTech Parallel Hatch here;</li>
 * <li>machines with a tiered glass add their glass bonus through {@link #glassFactor()}.</li>
 * </ul>
 * GTNL's wireless mode is covered by the pack's wireless energy hatches, which count as energy hatches.
 */
public class GTNLWirelessMultiMachine extends WorkableElectricMultiblockMachine {

    public GTNLWirelessMultiMachine(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
    }

    /** voltage tier of the parallel hatch, 0 without one */
    public int parallelTier() {
        for (IMultiPart part : getParts())
            if (part instanceof IParallelHatch && part instanceof TieredPartMachine t) return Math.max(0, t.getTier());
        return 0;
    }

    public int maxParallel() {
        for (IMultiPart part : getParts())
            if (part instanceof IParallelHatch h) return (int) Math.min(Integer.MAX_VALUE, (long) h.getCurrentParallel() << 4);
        return 8;
    }

    /** parallels for this recipe (some GTNL machines cut them for their second recipe type); 0 refuses the recipe */
    public int maxParallel(GTRecipe recipe) {
        return maxParallel();
    }

    /** extra duration and EU factor (1 = none); the Neutronium Wire Cutter uses 0.95 per glass tier */
    public double glassFactor() {
        return 1.0;
    }

    /** GTNL machines with getPerfectOC() (Fishing Ground): 4x speed per overclock */
    public boolean perfectOverclock() {
        return false;
    }

    public double durationModifier() {
        return 0.2 * Math.pow(0.75, parallelTier()) * glassFactor();
    }

    public double euModifier() {
        return Math.max(0.01, 0.6 - parallelTier() / 50.0) * glassFactor();
    }

    public static ModifierFunction recipeModifier(@NotNull MetaMachine machine, @NotNull GTRecipe recipe) {
        if (!(machine instanceof GTNLWirelessMultiMachine m)) return ModifierFunction.NULL;
        int max = m.maxParallel(recipe);
        if (max <= 0) return ModifierFunction.NULL;   // the machine refuses this recipe (Laser Engraver reach, Chemical Plant tier / catalyst)
        double speed = m.durationModifier(), eu = m.euModifier();
        ModifierFunction par = ApexModifiers.parallel(x -> max, x -> speed, eu).getModifier(machine, recipe);
        if (par == ModifierFunction.NULL) return par;
        return par.andThen((m.perfectOverclock() ? GTRecipeModifiers.OC_PERFECT_SUBTICK : GTRecipeModifiers.OC_NON_PERFECT_SUBTICK)
                .getModifier(machine, par.apply(recipe)));
    }

    @Override
    public void addDisplayText(List<Component> textList) {
        super.addDisplayText(textList);
        if (!isFormed()) return;
        textList.add(Component.literal("Parallels: §b" + maxParallel()).withStyle(ChatFormatting.GRAY));
        textList.add(Component.literal(String.format("Duration %.1f%%, EU %.1f%%", durationModifier() * 100, euModifier() * 100))
                .withStyle(ChatFormatting.GRAY));
    }
}
