package com.omnicrox.gtaa.common.gui.gtnh;

import com.lowdragmc.lowdraglib.gui.widget.Widget;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.Supplier;

/**
 * A GTNH-style slider (ModularUI2's SliderWidget in GT5U's star colour editor): a thin bar with a knob, click or drag to
 * set a value between min and max. It only changes screen-side state (the colour being edited), so it is a client-side
 * widget: the server builds it too, but never reads or writes it.
 */
public class GtnhSlider extends Widget {

    private final double min, max;
    private final DoubleSupplier value;
    private final DoubleConsumer onChange;
    private int barColor = 0xFFAAAAAA;
    private Supplier<List<Component>> tooltip;
    private boolean dragging;

    public GtnhSlider(int x, int y, int w, int h, double min, double max, DoubleSupplier value, DoubleConsumer onChange) {
        super(x, y, w, h);
        this.min = min;
        this.max = max;
        this.value = value;
        this.onChange = onChange;
        setClientSideWidget();
    }

    public GtnhSlider color(int argb) {
        this.barColor = argb;
        return this;
    }

    public GtnhSlider tooltip(Supplier<List<Component>> tooltip) {
        this.tooltip = tooltip;
        return this;
    }

    /** the value at the mouse x (screen coordinates) */
    public double valueAt(double mouseX) {
        double f = (mouseX - getPositionX() - 2) / Math.max(1, getSizeWidth() - 4);
        f = Math.max(0, Math.min(1, f));
        return min + f * (max - min);
    }

    /** sets the value as a click at that fraction of the bar would (tests) */
    public void setFraction(double f) {
        onChange.accept(min + Math.max(0, Math.min(1, f)) * (max - min));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!isVisible() || !isActive() || button != 0 || !isMouseOverElement(mouseX, mouseY) || !GtnhPopup.reachable(this)) return false;
        dragging = true;
        onChange.accept(valueAt(mouseX));
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (!dragging) return false;
        onChange.accept(valueAt(mouseX));
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        boolean was = dragging;
        dragging = false;
        return was;
    }

    @Override
    @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
    public void drawInBackground(GuiGraphics g, int mouseX, int mouseY, float partialTicks) {
        int x = getPositionX(), y = getPositionY(), w = getSizeWidth(), h = getSizeHeight();
        int mid = y + h / 2;
        g.fill(x, mid - 1, x + w, mid + 1, 0xFF202020);
        g.fill(x + 1, mid - 1, x + w - 1, mid, barColor);
        double v = value.getAsDouble();
        double f = max == min ? 0 : Math.max(0, Math.min(1, (v - min) / (max - min)));
        int kx = x + 2 + (int) Math.round(f * (w - 4));
        g.fill(kx - 2, y, kx + 2, y + h, 0xFF101010);
        g.fill(kx - 1, y + 1, kx + 1, y + h - 1, dragging ? 0xFFFFFFFF : 0xFFDDDDDD);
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
