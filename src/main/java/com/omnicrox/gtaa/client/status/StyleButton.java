package com.omnicrox.gtaa.client.status;

import com.omnicrox.gtaa.config.GTAAClientConfig;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.List;

/** The small GUI Style button in the bottom left corner of GTAA's screens: click for the next look, right-click for the previous. */
@OnlyIn(Dist.CLIENT)
public final class StyleButton {

    private StyleButton() {}

    private static boolean shown() {
        try {
            return GTAAClientConfig.STYLE_BUTTON.get();
        } catch (Throwable t) {
            return true;
        }
    }

    private static String label() {
        return "GUI: " + GuiSkin.current().style.title;
    }

    private static int[] rect(int x, int y) {
        Font font = Minecraft.getInstance().font;
        int w = font.width(GuiSkin.current().label(label())) + 12;
        return new int[] { x, y, w, 14 };
    }

    /** the corner of a full screen (Configurator, Machine Overview) */
    public static int cornerY(int screenH) {
        return screenH - 18;
    }

    /** draws the button at x, y (z above the screen); returns its tooltip while the mouse is on it, else null */
    public static List<Component> draw(GuiGraphics g, int x, int y, int mx, int my) {
        if (!shown()) return null;
        int[] r = rect(x, y);
        boolean over = mx >= r[0] && mx < r[0] + r[2] && my >= r[1] && my < r[1] + r[3];
        g.pose().pushPose();
        g.pose().translate(0, 0, 350);
        GuiSkin.current().button(g, Minecraft.getInstance().font, r[0], r[1], r[2], r[3], label(), over, true, false);
        g.pose().popPose();
        if (!over) return null;
        return List.of(Component.literal("GUI style: " + GuiSkin.current().style.title),
                Component.literal("Click: next style, right-click: previous").withStyle(ChatFormatting.GRAY),
                Component.literal("Client config: machineStatus.guiStyle / styleButton").withStyle(ChatFormatting.DARK_GRAY));
    }

    /** a click on the button switches the style; true when it was on the button */
    public static boolean click(double mx, double my, int button, int x, int y) {
        if (!shown() || (button != 0 && button != 1)) return false;
        int[] r = rect(x, y);
        if (mx < r[0] || mx >= r[0] + r[2] || my < r[1] || my >= r[1] + r[3]) return false;
        GuiSkin.cycle(button == 1 ? -1 : 1);
        com.omnicrox.gtaa.common.gui.gtnh.GtnhClient.clickSound();
        return true;
    }
}
