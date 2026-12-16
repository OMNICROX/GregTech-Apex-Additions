package com.omnicrox.gtaa.common.gui.gtnh;

import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.widget.Widget;

import net.minecraft.client.gui.GuiGraphics;

import java.util.function.Supplier;

/** A picture that can change, picked on the client each frame (LDLib's ImageWidget would sync it from the server). */
public class GtnhImage extends Widget {

    private final Supplier<IGuiTexture> texture;

    public GtnhImage(int x, int y, int w, int h, Supplier<IGuiTexture> texture) {
        super(x, y, w, h);
        this.texture = texture;
    }

    @Override
    @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
    public void drawInBackground(GuiGraphics g, int mouseX, int mouseY, float partialTicks) {
        IGuiTexture t = texture.get();
        if (t != null) t.draw(g, mouseX, mouseY, getPositionX(), getPositionY(), getSizeWidth(), getSizeHeight());
    }
}
