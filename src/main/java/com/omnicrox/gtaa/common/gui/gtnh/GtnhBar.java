package com.omnicrox.gtaa.common.gui.gtnh;

import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.texture.ResourceTexture;
import com.lowdragmc.lowdraglib.gui.widget.Widget;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.function.DoubleSupplier;
import java.util.function.Supplier;

/** A progress bar drawn from two textures of the same size (GT5U's godforge bars): empty, then the full one cut to the fill. */
public class GtnhBar extends Widget {

    private final IGuiTexture empty;
    private final ResourceTexture full;
    private final DoubleSupplier fill;
    private Supplier<List<Component>> tooltip;

    public GtnhBar(int x, int y, int w, int h, IGuiTexture empty, ResourceTexture full, DoubleSupplier fill) {
        super(x, y, w, h);
        this.empty = empty;
        this.full = full;
        this.fill = fill;
    }

    public GtnhBar tooltip(Supplier<List<Component>> tooltip) {
        this.tooltip = tooltip;
        return this;
    }

    @Override

    @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
    public void drawInBackground(GuiGraphics g, int mouseX, int mouseY, float partialTicks) {
        int x = getPositionX(), y = getPositionY(), w = getSizeWidth(), h = getSizeHeight();
        if (empty != null) empty.draw(g, mouseX, mouseY, x, y, w, h);
        double f = Math.max(0, Math.min(1, fill.getAsDouble()));
        if (f <= 0) return;
        int fw = (int) Math.round(w * f);
        full.getSubTexture(0, 0, f, 1).draw(g, mouseX, mouseY, x, y, fw, h);
    }

    @Override

    @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
    public void drawInForeground(GuiGraphics g, int mouseX, int mouseY, float partialTicks) {
        if (tooltip != null && isMouseOverElement(mouseX, mouseY) && GtnhPopup.reachable(this)) {
            List<Component> lines = tooltip.get();
            if (lines != null && !lines.isEmpty()) GtnhClient.tooltip(gui, lines);
        }
    }
}
