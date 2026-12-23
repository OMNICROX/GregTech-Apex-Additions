package com.omnicrox.gtaa.common.gui.gtnh;

import com.lowdragmc.lowdraglib.gui.modular.ModularUI;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** Client-only helpers of the GTNH-style screens (only called from code that runs in the screen). */
public final class GtnhClient {

    private GtnhClient() {}

    public static void clickSound() {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1f));
    }

    public static void tooltip(ModularUI gui, List<Component> lines) {
        if (gui != null && gui.getModularUIGui() != null)
            gui.getModularUIGui().setHoverTooltip(lines, ItemStack.EMPTY, null, null);
    }

    /** the client's level (null outside a world). Kept here so common classes never name ClientLevel: a dedicated
     *  server would fail to verify them ("Attempted to load class ClientLevel for invalid dist") */
    public static net.minecraft.world.level.Level level() {
        return Minecraft.getInstance().level;
    }

    /** the client level's game time, 0 outside a world */
    public static long gameTime() {
        var l = Minecraft.getInstance().level;
        return l == null ? 0 : l.getGameTime();
    }

    public static void setClipboard(String text) {
        Minecraft.getInstance().keyboardHandler.setClipboard(text);
    }

    public static String clipboard() {
        String s = Minecraft.getInstance().keyboardHandler.getClipboard();
        return s == null ? "" : s;
    }

    public static boolean shiftDown() {
        return net.minecraft.client.gui.screens.Screen.hasShiftDown();
    }

    public static Font font() {
        return Minecraft.getInstance().font;
    }

    /** text wrapped to width, each line centred (or left-aligned) at the given scale; returns the height used */
    public static int drawWrapped(GuiGraphics g, Component text, int x, int y, int width, float scale, int color, boolean center,
                                  boolean shadow) {
        Font font = font();
        int wrap = (int) (width / scale);
        List<FormattedCharSequence> lines = font.split(text, wrap);
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(scale, scale, 1);
        int ly = 0;
        for (FormattedCharSequence line : lines) {
            int lx = center ? (wrap - font.width(line)) / 2 : 0;
            g.drawString(font, line, lx, ly, color, shadow);
            ly += font.lineHeight + 1;
        }
        g.pose().popPose();
        return (int) Math.ceil(ly * scale);
    }

    /** the scale (at most {@code max}) at which the text fits in width x height */
    public static float fitScale(FormattedText text, int width, int height, float max) {
        Font font = font();
        for (float s = max; s > 0.45f; s -= 0.05f) {
            int lines = font.split(text, (int) (width / s)).size();
            if (lines * (font.lineHeight + 1) * s <= height) return s;
        }
        return 0.45f;
    }
}
