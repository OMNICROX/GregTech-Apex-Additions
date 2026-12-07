package com.omnicrox.gtaa.common.machine.part.bec;

import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.gui.widget.LongInputWidget;
import com.gregtechceu.gtceu.api.gui.widget.PhantomFluidWidget;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.lowdragmc.lowdraglib.gui.widget.ButtonWidget;
import com.lowdragmc.lowdraglib.gui.widget.LabelWidget;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import com.lowdragmc.lowdraglib.gui.texture.TextTexture;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import com.omnicrox.gtaa.common.bec.BecInventory;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.FluidStack;

/**
 * Bose-Einstein Condensate Detector Hatch, ported from GT5-Unofficial ({@code MTEHatchCondensateDetector}): reads the
 * condensate stored in its Containment Field and emits a redstone signal while the comparison holds. With no filter set
 * it compares the total of all stored condensate.
 */
public class CondensateDetectorHatchPartMachine extends BecRedstoneHatchPartMachine {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            CondensateDetectorHatchPartMachine.class, BecRedstoneHatchPartMachine.MANAGED_FIELD_HOLDER);

    /** registry name of the filter condensate, empty = all */
    @Persisted @DescSynced
    protected String filter = "";
    @Persisted @DescSynced
    protected long actual;

    public CondensateDetectorHatchPartMachine(IMachineBlockEntity holder) {
        super(holder);
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    private Fluid filterFluid() {
        if (filter.isEmpty()) return Fluids.EMPTY;
        Fluid f = BuiltInRegistries.FLUID.get(new ResourceLocation(filter));
        return f == null ? Fluids.EMPTY : f;
    }

    /** called by the Containment Field whenever its contents change */
    public void updateAmount(BecInventory inv) {
        Fluid f = filterFluid();
        long amount = 0;
        if (f == Fluids.EMPTY) for (long v : inv.becContents().values()) amount += v;
        else amount = inv.becContents().getLong(f);
        actual = amount;
        refresh();
    }

    @Override
    public void refresh() {
        setOutput(comparison().test(actual, threshold) ? 15 : 0);
    }

    @Override
    public Widget createUIWidget() {
        WidgetGroup g = new WidgetGroup(0, 0, 176, 74);
        g.addWidget(new LabelWidget(4, 6, "Condensate filter (empty = all):"));
        g.addWidget(new PhantomFluidWidget(null, 0, 4, 18, 18, 18,
                () -> filterFluid() == Fluids.EMPTY ? FluidStack.EMPTY : new FluidStack(filterFluid(), 1),
                fs -> {
                    filter = fs == null || fs.isEmpty() ? "" : BuiltInRegistries.FLUID.getKey(fs.getFluid()).toString();
                    for (var c : getControllers()) if (c instanceof BecInventory inv) updateAmount(inv);
                }).setShowAmount(false).setBackground(GuiTextures.FLUID_SLOT));
        g.addWidget(new ButtonWidget(28, 18, 30, 18, new TextTexture("").setSupplier(() -> comparison().symbol),
                cd -> { if (!cd.isRemote) cycleComparison(); }).setHoverTooltips("Comparison"));
        g.addWidget(new LongInputWidget(62, 18, 110, 18, () -> threshold, v -> { threshold = Math.max(1, v); refresh(); }).setMin(1L));
        g.addWidget(new LabelWidget(4, 44, () -> "Stored: " + String.format("%,d", actual) + " L"));
        g.addWidget(new LabelWidget(4, 56, () -> "Output: " + output));
        return g;
    }
}
