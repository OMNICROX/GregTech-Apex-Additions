package com.omnicrox.gtaa.common.machine.multiblock;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;

/** How many parallels of a recipe a machine's energy hatches can power (like Apex Lib's ApexModifiers.parallel). */
public final class PowerCap {

    private PowerCap() {}

    /** at most {@code max}; 0 when not even one fits; {@code euFactor} = the machine's EU/t multiplier */
    public static int of(MetaMachine machine, GTRecipe recipe, int max, double euFactor) {
        if (!(machine instanceof WorkableElectricMultiblockMachine w)) return max;
        var io = RecipeHelper.getRealEUtWithIO(recipe);
        long eut = io.isInput() ? io.stack().getTotalEU() : 0;
        if (eut <= 0) return max;
        long byEU = (long) (w.getOverclockVoltage() / (eut * Math.max(euFactor, 1e-9)));
        return (int) Math.max(0, Math.min(max, byEU));
    }
}
