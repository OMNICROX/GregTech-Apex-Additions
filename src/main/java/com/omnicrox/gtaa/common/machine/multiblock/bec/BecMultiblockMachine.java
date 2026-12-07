package com.omnicrox.gtaa.common.machine.multiblock.bec;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.misc.EnergyContainerList;
import com.omnicrox.gtaa.common.bec.BecNetwork;
import com.omnicrox.gtaa.common.bec.BecNode;
import com.omnicrox.gtaa.common.machine.part.bec.BecHatchPartMachine;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/**
 * Base of the Bose-Einstein Condensate multiblocks (GT5-Unofficial's MTEBECMultiblockBase, TecTech). These machines
 * run their own logic every tick instead of GregTech's recipe logic, which only shows whether they are working.
 * Like GTNH's, they need no maintenance.
 */
public abstract class BecMultiblockMachine extends WorkableElectricMultiblockMachine implements BecNode {

    protected final List<BecHatchPartMachine> becHatches = new ArrayList<>();
    private TickableSubscription tickSub;

    public BecMultiblockMachine(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
    }

    /** recipe logic that never runs: the status is set by the machine itself, for the working texture */
    @Override
    protected RecipeLogic createRecipeLogic(Object... args) {
        return new RecipeLogic(this) {

            @Override
            public void serverTick() {}

            @Override
            public void findAndHandleRecipe() {}
        };
    }

    @Override
    public boolean beforeWorking(@org.jetbrains.annotations.Nullable com.gregtechceu.gtceu.api.recipe.GTRecipe recipe) {
        return false;
    }

    @Override
    public void onStructureFormed() {
        super.onStructureFormed();
        becHatches.clear();
        for (IMultiPart part : getParts()) if (part instanceof BecHatchPartMachine h) becHatches.add(h);
        collectParts();
        BecNetwork.invalidate();
        if (!isRemote()) tickSub = subscribeServerTick(tickSub, this::becTick);
    }

    @Override
    public void onStructureInvalid() {
        super.onStructureInvalid();
        becHatches.clear();
        BecNetwork.invalidate();
        if (tickSub != null) {
            tickSub.unsubscribe();
            tickSub = null;
        }
        onStopped();
        setWorking(false);
    }

    /** sort the other parts this machine cares about (called when formed) */
    protected void collectParts() {}

    /** the structure broke: drop whatever the machine was doing */
    protected void onStopped() {}

    protected abstract void becTick();

    protected void setWorking(boolean working) {
        var logic = getRecipeLogic();
        var want = working ? RecipeLogic.Status.WORKING : RecipeLogic.Status.IDLE;
        if (logic.getStatus() != want) logic.setStatus(want);
    }

    // ---------------- energy ----------------

    /** GT's getMaxInputEu: every energy hatch's voltage times its amperage */
    public long maxInputEu() {
        EnergyContainerList e = getEnergyContainer();
        return e == null ? 0 : e.getInputVoltage() * e.getInputAmperage();
    }

    /** takes eu from the energy hatches if they hold that much */
    protected boolean drawEnergy(long eu) {
        if (eu <= 0) return true;
        EnergyContainerList e = getEnergyContainer();
        if (e == null || e.getEnergyStored() < eu) return false;
        e.changeEnergy(-eu);
        return true;
    }

    // ---------------- network ----------------

    @Override
    public Level becLevel() {
        return getLevel();
    }

    @Override
    public boolean isBecFormed() {
        return isFormed();
    }

    @Override
    public List<BecHatchPartMachine> routingSeeds() {
        return becHatches;
    }
}
