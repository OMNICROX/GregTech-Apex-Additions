package com.omnicrox.gtaa.common.machine.part.bec;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.omnicrox.gtaa.common.bec.BecNetwork;
import com.omnicrox.gtaa.common.block.BecConduitBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;

/**
 * Bose-Einstein Condensate Hatch, ported from GT5-Unofficial ({@code MTEHatchBEC}, TecTech): joins its multiblock to a
 * BEC network through the conduit (or the BEC Hatch) in front of it. Paint it with a spray can to pick the network
 * colour; it only connects to conduits and hatches of exactly that colour (unpainted joins unpainted).
 */
public class BecHatchPartMachine extends MultiblockPartMachine {

    public BecHatchPartMachine(IMachineBlockEntity holder) {
        super(holder);
    }

    /** dye 0-15 matching the spray can colour, or {@link BecConduitBlock#UNPAINTED} */
    public int becColor() {
        int c = getPaintingColor();
        if (c == -1 || c == getDefaultPaintingColor()) return BecConduitBlock.UNPAINTED;
        for (DyeColor d : DyeColor.values()) if (d.getMapColor().col == c) return d.getId();
        return BecConduitBlock.UNPAINTED;
    }

    @Override
    public boolean canShared() {
        return false;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        BecNetwork.invalidate();
    }

    @Override
    public void onUnload() {
        super.onUnload();
        BecNetwork.invalidate();
    }

    @Override
    public void onPaintingColorChanged(int color) {
        super.onPaintingColorChanged(color);
        BecNetwork.invalidate();
    }

    @Override
    public void onRotated(Direction oldFacing, Direction newFacing) {
        super.onRotated(oldFacing, newFacing);
        BecNetwork.invalidate();
    }

    @Override
    public void addedToController(IMultiController controller) {
        super.addedToController(controller);
        BecNetwork.invalidate();
    }

    @Override
    public void removedFromController(IMultiController controller) {
        super.removedFromController(controller);
        BecNetwork.invalidate();
    }
}
