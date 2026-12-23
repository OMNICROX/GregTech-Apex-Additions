package com.omnicrox.gtaa.common.gui.gtnh;

import com.lowdragmc.lowdraglib.gui.widget.Widget;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.function.Supplier;

/**
 * Client-drawn text: wraps to the widget's width, centred or left, at a fixed scale or shrunk to fit the height.
 * The supplier runs on the client (from synced machine fields), so it costs the server nothing.
 */
public class GtnhText extends Widget {

    private final Supplier<Component> text;
    private int color = 0xFFFFFF;
    private float scale = 1f;
    private boolean center, shadow, fit;
    private Supplier<List<Component>> tooltip;

    public GtnhText(int x, int y, int w, int h, Supplier<Component> text) {
        super(x, y, w, h);
        this.text = text;
    }

    public static GtnhText of(int x, int y, int w, int h, String text) {
        Component c = Component.literal(text);
        return new GtnhText(x, y, w, h, () -> c);
    }

    /** text on a popup / window (not on a terminal): dark text turns light in the dark GUI styles (GuiSkin.onWindow) */
    public GtnhText onWindow() {
        this.onWindow = true;
        return this;
    }

    private boolean onWindow;

    public GtnhText color(int color) {
        this.color = color;
        return this;
    }

    public GtnhText scale(float scale) {
        this.scale = scale;
        return this;
    }

    public GtnhText center() {
        this.center = true;
        return this;
    }

    public GtnhText shadow() {
        this.shadow = true;
        return this;
    }

    /** shrink (from the set scale) until the text fits the widget's height */
    public GtnhText fit() {
        this.fit = true;
        return this;
    }

    public GtnhText tooltip(Supplier<List<Component>> tooltip) {
        this.tooltip = tooltip;
        return this;
    }

    @Override

    @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
    public void drawInBackground(GuiGraphics g, int mouseX, int mouseY, float partialTicks) {
        Component c = text.get();
        if (c == null) return;
        float s = fit ? GtnhClient.fitScale(c, getSizeWidth(), getSizeHeight(), scale) : scale;
        int col = onWindow ? com.omnicrox.gtaa.client.status.GuiSkin.current().onWindow(color) : color;
        GtnhClient.drawWrapped(g, c, getPositionX(), getPositionY(), getSizeWidth(), s, col, center, shadow);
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
