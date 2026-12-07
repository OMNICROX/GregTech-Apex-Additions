package com.omnicrox.gtaa.common.machine.part.bec;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.feature.IFancyUIMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.lowdragmc.lowdraglib.gui.texture.TextTexture;
import com.lowdragmc.lowdraglib.gui.widget.ButtonWidget;
import com.lowdragmc.lowdraglib.gui.widget.LabelWidget;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import net.minecraft.core.Direction;

/**
 * Teleportation Node Controller Hatch, ported from GT5-Unofficial ({@code MTEHatchIONodeController}): a redstone signal
 * pauses its Bose-Einstein Condensate Teleportation Node, either at once or when it reaches its next step. Paused nodes
 * use no condensate and do not fail from contaminants.
 */
public class NodeControllerHatchPartMachine extends MultiblockPartMachine implements IFancyUIMachine {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            NodeControllerHatchPartMachine.class, MultiblockPartMachine.MANAGED_FIELD_HOLDER);

    @Persisted @DescSynced
    protected boolean pauseOnStep;

    public NodeControllerHatchPartMachine(IMachineBlockEntity holder) {
        super(holder);
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    public boolean pausesOnStep() {
        return pauseOnStep;
    }

    public boolean receivingSignal() {
        var level = getLevel();
        return level != null && level.hasNeighborSignal(getPos());
    }

    @Override
    public boolean canShared() {
        return false;
    }

    @Override
    public boolean canConnectRedstone(Direction side) {
        return true;
    }

    @Override
    public Widget createUIWidget() {
        WidgetGroup g = new WidgetGroup(0, 0, 176, 40);
        g.addWidget(new LabelWidget(4, 6, "On redstone signal:"));
        g.addWidget(new ButtonWidget(4, 18, 168, 18,
                new TextTexture("").setSupplier(() -> pauseOnStep ? "Pause at the next step" : "Pause immediately"),
                cd -> { if (!cd.isRemote) pauseOnStep = !pauseOnStep; }));
        return g;
    }
}
