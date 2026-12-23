package com.omnicrox.gtaa.common.gui.gtnh;

import com.lowdragmc.lowdraglib.gui.widget.Widget;

import java.util.Map;

/** keyboard shortcuts for a GTNH screen's buttons (only with no popup open, client config screenShortcuts) */
public class GtnhKeys extends Widget {

    private final Map<Integer, GtnhButton> keys;

    public GtnhKeys(Map<Integer, GtnhButton> keys) {
        super(0, 0, 0, 0);
        this.keys = keys;
    }

    /** the GUI Style button under the window's bottom left corner, and the Phosphor style's scan lines */
    @Override
    @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
    public void drawInForeground(net.minecraft.client.gui.GuiGraphics g, int mouseX, int mouseY, float partialTicks) {
        super.drawInForeground(g, mouseX, mouseY, partialTicks);
        var gui = getGui();
        if (gui == null) return;
        com.omnicrox.gtaa.client.status.GuiSkin.current().overlay(g, gui.getGuiLeft(), gui.getGuiTop(), gui.getWidth(), gui.getHeight());
        if (GtnhPopup.top() != null) return; // a popup may cover the button's spot (it can't be clicked then anyway)
        var tip = com.omnicrox.gtaa.client.status.StyleButton.draw(g, gui.getGuiLeft(), gui.getGuiTop() + gui.getHeight() + 3, mouseX, mouseY);
        if (tip != null) GtnhClient.tooltip(gui, tip);
    }

    @Override
    @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        var gui = getGui();
        if (gui != null && GtnhPopup.top() == null
                && com.omnicrox.gtaa.client.status.StyleButton.click(mouseX, mouseY, button, gui.getGuiLeft(), gui.getGuiTop() + gui.getHeight() + 3))
            return true;
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (GtnhPopup.top() != null) return false;
        try {
            if (!com.omnicrox.gtaa.config.GTAAClientConfig.SCREEN_SHORTCUTS.get()) return false;
        } catch (Throwable ignored) {}
        if (modifiers != 0 && modifiers != 1) return false; // plain or shift only
        GtnhButton b = keys.get(keyCode);
        return b != null && b.press();
    }
}
