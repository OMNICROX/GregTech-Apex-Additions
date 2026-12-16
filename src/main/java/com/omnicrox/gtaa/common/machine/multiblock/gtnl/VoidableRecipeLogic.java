package com.omnicrox.gtaa.common.machine.multiblock.gtnl;

import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;

/**
 * A recipe logic whose running recipe can be voided (inputs spent, no outputs), as GT5U's stopMachine does when an upkeep
 * runs dry. GTCEu's own interruptRecipe() inside onWorking() resets progress and duration to 0, after which the same tick
 * still sees progress >= duration and hands out the outputs; voidRun() first forgets the recipe so nothing is given.
 */
public class VoidableRecipeLogic extends RecipeLogic {

    public VoidableRecipeLogic(IRecipeLogicMachine machine) {
        super(machine);
    }

    /**
     * Call from onWorking() and return false. stop: like GT5U's stopMachine the machine then waits to be switched back
     * on (GTNL upkeeps); without it the next recipe starts as usual (GT++'s Quantum Force Transformer).
     */
    public void voidRun(boolean stop) {
        lastRecipe = null;
        progress = 0;
        duration = 0;
        setStatus(Status.IDLE);
        if (stop) setWorkingEnabled(false);
    }
}
