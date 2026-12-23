package com.omnicrox.gtaa.client.status;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Drawing helpers of the Configurator and Machine Overview screens, in the player's GUI style ({@link GuiSkin}).
 */
@OnlyIn(Dist.CLIENT)
public final class McStyle {

    private McStyle() {}

    public static GuiSkin skin() {
        return GuiSkin.current();
    }

    /** the outer window */
    public static void window(GuiGraphics g, int x, int y, int w, int h) {
        skin().window(g, x, y, w, h);
    }

    /** a sunken area, like a slot or a text field's frame */
    public static void inset(GuiGraphics g, int x, int y, int w, int h, int fill) {
        GuiSkin.inset(g, x, y, w, h, fill);
    }

    /** a display set into the window */
    public static void display(GuiGraphics g, int x, int y, int w, int h) {
        skin().display(g, x, y, w, h);
    }

    /** a thin groove between parts of the window */
    public static void groove(GuiGraphics g, int x, int y, int w) {
        skin().groove(g, x, y, w);
    }

    /** a button; selected tabs look lit */
    public static void button(GuiGraphics g, Font font, int x, int y, int w, int h, String label, boolean over, boolean enabled,
                              boolean selected) {
        skin().button(g, font, x, y, w, h, label, over, enabled, selected);
    }

    /** a scrollbar thumb */
    public static void scrollbar(GuiGraphics g, int x, int y, int w, int h) {
        skin().scrollbar(g, x, y, w, h);
    }

    /** cuts text to the width and ends it with "..." when it had to cut */
    public static String fit(Font font, String text, int width) {
        if (font.width(text) <= width) return text;
        return font.plainSubstrByWidth(text, Math.max(0, width - font.width("..."))).stripTrailing() + "...";
    }
}
