package com.omnicrox.gtaa.common.gui.gtnh;

import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * A piece of the GT New Horizons-style screens (panel, terminal, button, slot) drawn in the player's GUI style
 * (client config guiStyle); GregTech's own texture when the style keeps it. The widget trees are the same on both
 * sides: only the drawing changes.
 */
public class SkinnedTexture implements IGuiTexture {

    private final String role;
    private final IGuiTexture fallback;

    public SkinnedTexture(String role, IGuiTexture fallback) {
        this.role = role;
        this.fallback = fallback;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void draw(GuiGraphics g, int mouseX, int mouseY, float x, float y, int width, int height) {
        if (!com.omnicrox.gtaa.client.status.GuiSkin.current().gtnh(role, g, Math.round(x), Math.round(y), width, height))
            fallback.draw(g, mouseX, mouseY, x, y, width, height);
    }
}
