package com.omnicrox.gtaa.common.machine.part.bec;

import com.gregtechceu.gtceu.api.gui.widget.IntInputWidget;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.lowdragmc.lowdraglib.gui.texture.TextTexture;
import com.lowdragmc.lowdraglib.gui.widget.ButtonWidget;
import com.lowdragmc.lowdraglib.gui.widget.LabelWidget;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import com.omnicrox.gtaa.common.bec.NaniteTier;
import org.jetbrains.annotations.Nullable;

/**
 * Nanite Tier Detector Hatch, ported from GT5-Unofficial ({@code MTEHatchNaniteDetector}): reads the nanite tier its
 * Teleportation Node is asking for and emits a redstone signal when the comparison with the configured tier holds.
 * Analog mode ignores the threshold and emits the requested tier itself (0 when idle).
 */
public class NaniteDetectorHatchPartMachine extends BecRedstoneHatchPartMachine {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            NaniteDetectorHatchPartMachine.class, BecRedstoneHatchPartMachine.MANAGED_FIELD_HOLDER);

    @Persisted @DescSynced
    protected int requiredTier = -1;

    public NaniteDetectorHatchPartMachine(IMachineBlockEntity holder) {
        super(holder);
        comparison = Comparison.EQ.ordinal();
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    @Override
    protected boolean allowAnalog() {
        return true;
    }

    public void setRequiredTier(@Nullable NaniteTier tier) {
        int t = tier == null ? -1 : tier.tier;
        if (t != requiredTier) {
            requiredTier = t;
            refresh();
        }
    }

    @Override
    public void refresh() {
        if (comparison() == Comparison.ANALOG) setOutput(requiredTier < 0 ? 0 : requiredTier);
        else setOutput(requiredTier != -1 && comparison().test(requiredTier, threshold) ? 15 : 0);
    }

    @Override
    public Widget createUIWidget() {
        WidgetGroup g = new WidgetGroup(0, 0, 176, 62);
        g.addWidget(new LabelWidget(4, 6, "Requested nanite tier vs configured tier:"));
        g.addWidget(new ButtonWidget(4, 18, 40, 18, new TextTexture("").setSupplier(() -> comparison().symbol),
                cd -> { if (!cd.isRemote) cycleComparison(); }).setHoverTooltips("Comparison (analog: emits the tier)"));
        g.addWidget(new IntInputWidget(48, 18, 124, 18, () -> (int) threshold, v -> { threshold = Math.max(1, v); refresh(); })
                .setMin(1).setMax(10));
        g.addWidget(new LabelWidget(4, 42, () -> "Requested: " + (requiredTier < 0 ? "-" : requiredTier) + ", output: " + output));
        return g;
    }
}
