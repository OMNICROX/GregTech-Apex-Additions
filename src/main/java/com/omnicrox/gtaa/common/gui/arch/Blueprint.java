package com.omnicrox.gtaa.common.gui.arch;

import com.lowdragmc.lowdraglib.gui.texture.ColorBorderTexture;
import com.lowdragmc.lowdraglib.gui.texture.ColorRectTexture;
import com.lowdragmc.lowdraglib.gui.texture.GuiTextureGroup;
import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.widget.Widget;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * The Architecture Fabricator's drafting-sheet look: a navy blueprint with a fine and a coarse grid, cyan ink lines,
 * a title band, framed areas with registration ticks, and amber for what is picked. {@link Sheet} draws the paper and
 * the frames; the textures are LDLib colour textures (no lambdas: those would not exist on a dedicated server).
 */
public final class Blueprint {

    private Blueprint() {}

    public static final int PAPER = 0xFF0C2340, GRID_FINE = 0xFF10305A, GRID_COARSE = 0xFF184272,
            INK = 0xFF63BCE8, INK_BRIGHT = 0xFFBDEBFF, INK_DIM = 0xFF2F6797, WELL = 0xFF081A31,
            TEXT = 0xFFE4F5FF, TEXT_DIM = 0xFF86B3D6, AMBER = 0xFFFFC14D, AMBER_DIM = 0x55FFC14D, RED = 0xFFFF6B6B;

    public static final IGuiTexture BUTTON = new GuiTextureGroup(new ColorRectTexture(0xFF12355E), new ColorBorderTexture(1, INK));
    public static final IGuiTexture BUTTON_ON = new GuiTextureGroup(new ColorRectTexture(0xFF3A3110), new ColorBorderTexture(1, AMBER));
    public static final IGuiTexture SLOT = new GuiTextureGroup(new ColorRectTexture(WELL), new ColorBorderTexture(1, INK_DIM));
    public static final IGuiTexture POPUP = new GuiTextureGroup(new ColorRectTexture(0xF00C2340), new ColorBorderTexture(1, INK));

    // ---------------- drawing helpers (client only) ----------------

    @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
    public static void frame(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + 1, color);
        g.fill(x, y + h - 1, x + w, y + h, color);
        g.fill(x, y, x + 1, y + h, color);
        g.fill(x + w - 1, y, x + w, y + h, color);
    }

    /** a framed well with small ticks sticking out of its corners, like a drawing's viewport */
    @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
    public static void well(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, 0xC0081A31);
        frame(g, x, y, w, h, INK_DIM);
        int t = 3;
        // corner ticks
        g.fill(x - t, y, x, y + 1, INK);
        g.fill(x, y - t, x + 1, y, INK);
        g.fill(x + w, y, x + w + t, y + 1, INK);
        g.fill(x + w - 1, y - t, x + w, y, INK);
        g.fill(x - t, y + h - 1, x, y + h, INK);
        g.fill(x, y + h, x + 1, y + h + t, INK);
        g.fill(x + w, y + h - 1, x + w + t, y + h, INK);
        g.fill(x + w - 1, y + h, x + w, y + h + t, INK);
    }

    /** small caps label (scaled) */
    @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
    public static void label(GuiGraphics g, String text, float x, float y, float scale, int color) {
        Font font = net.minecraft.client.Minecraft.getInstance().font;
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(scale, scale, 1);
        g.drawString(font, text, 0, 0, color, false);
        g.pose().popPose();
    }

    @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
    public static int width(String text, float scale) {
        return (int) Math.ceil(net.minecraft.client.Minecraft.getInstance().font.width(text) * scale);
    }

    /** a dimension line with arrow heads and a label in its middle (horizontal) */
    @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
    public static void dimension(GuiGraphics g, int x1, int x2, int y, String text) {
        int c = INK_DIM;
        g.fill(x1, y - 3, x1 + 1, y + 4, c);
        g.fill(x2 - 1, y - 3, x2, y + 4, c);
        int tw = width(text, 0.5f) + 4, mid = (x1 + x2) / 2;
        g.fill(x1, y, mid - tw / 2, y + 1, c);
        g.fill(mid + tw / 2, y, x2, y + 1, c);
        g.fill(x1 + 1, y - 1, x1 + 3, y + 2, c);
        g.fill(x2 - 3, y - 1, x2 - 1, y + 2, c);
        label(g, text, mid - tw / 2f + 2, y - 1.5f, 0.5f, TEXT_DIM);
    }

    /**
     * The drawing sheet: navy paper, fine grid every 6 px, coarse every 30, a double ink border, the title band with
     * the machine's name and drawing number, and the frames of the screen's areas.
     */
    public static class Sheet extends Widget {

        private final int[][] wells;
        private final String title, drawing;

        /** wells: {x, y, w, h} relative to the sheet */
        public Sheet(int w, int h, String title, String drawing, int[]... wells) {
            super(0, 0, w, h);
            this.title = title;
            this.drawing = drawing;
            this.wells = wells;
        }

        @Override
        @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
        public void drawInBackground(GuiGraphics g, int mx, int my, float pt) {
            int x = getPositionX(), y = getPositionY(), w = getSizeWidth(), h = getSizeHeight();
            g.fill(x, y, x + w, y + h, PAPER);
            for (int gx = 6; gx < w; gx += 6) g.fill(x + gx, y + 1, x + gx + 1, y + h - 1, gx % 30 == 0 ? GRID_COARSE : GRID_FINE);
            for (int gy = 6; gy < h; gy += 6) g.fill(x + 1, y + gy, x + w - 1, y + gy + 1, gy % 30 == 0 ? GRID_COARSE : GRID_FINE);
            frame(g, x, y, w, h, INK);
            frame(g, x + 2, y + 2, w - 4, h - 4, INK_DIM);
            // title band
            g.fill(x + 3, y + 3, x + w - 3, y + 16, 0xE00A1E38);
            g.fill(x + 3, y + 16, x + w - 3, y + 17, INK_DIM);
            label(g, title, x + 7, y + 6, 0.85f, INK_BRIGHT);
            int dw = width(drawing, 0.6f);
            g.fill(x + w - dw - 13, y + 3, x + w - dw - 12, y + 16, INK_DIM);
            label(g, drawing, x + w - dw - 7, y + 7.5f, 0.6f, TEXT_DIM);
            for (int[] r : wells) well(g, x + r[0], y + r[1], r[2], r[3]);
        }
    }
}
