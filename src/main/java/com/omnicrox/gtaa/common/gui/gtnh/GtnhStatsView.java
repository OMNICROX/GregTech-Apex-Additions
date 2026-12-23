package com.omnicrox.gtaa.common.gui.gtnh;

import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.omnicrox.gtaa.common.status.MachineStatus;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.List;

/** The statistics popup: uptime, output and power over the last ten minutes, with two small graphs. */
public class GtnhStatsView extends Widget {

    private final GtnhStatusStrip source;
    private List<Component> hoverTip;
    private int labelColor = 0x404040, valueColor = 0x202020;

    public GtnhStatsView(int x, int y, int w, int h, GtnhStatusStrip source) {
        super(x, y, w, h);
        this.source = source;
    }

    /** text colours (dark by default, for the grey GTNH popup) */
    public GtnhStatsView colors(int label, int value) {
        this.labelColor = label;
        this.valueColor = value;
        return this;
    }

    @Override
    @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
    public void drawInBackground(GuiGraphics g, int mx, int my, float pt) {
        MachineStatus s = source.status();
        hoverTip = null;
        if (s == null) return;
        var font = GtnhClient.font();
        int x = getPositionX(), y = getPositionY(), w = getSizeWidth();
        var st = s.stats();
        String[][] lines = {
                { "Uptime (10 min)", Math.round(st.uptime * 100) + "%" },
                { "Recipes done", com.omnicrox.gtaa.client.status.StatusDraw.num(st.recipesDone) },
                { "Items / minute", com.omnicrox.gtaa.client.status.StatusDraw.num(st.itemsPerMinute) },
                { "Fluid / minute", com.omnicrox.gtaa.client.status.StatusDraw.num(st.fluidPerMinute) + " L" },
                { "Average power", com.omnicrox.gtaa.client.status.StatusDraw.num(st.euPerTick) + " EU/t" },
        };
        int ly = y;
        for (String[] l : lines) {
            g.drawString(font, l[0], x, ly, com.omnicrox.gtaa.client.status.GuiSkin.current().onWindow(labelColor), false);
            g.drawString(font, l[1], x + w - font.width(l[1]), ly, com.omnicrox.gtaa.client.status.GuiSkin.current().onWindow(valueColor), false);
            ly += 10;
        }
        ly += 3;
        g.drawString(font, "Running time, by minute", x, ly, com.omnicrox.gtaa.client.status.GuiSkin.current().onWindow(labelColor), false);
        ly += 10;
        com.omnicrox.gtaa.client.status.StatusDraw.graph(g, x, ly, w, 16, st.uptimeHistory, 0x3FBF3F);
        if (mx >= x && mx < x + w && my >= ly && my < ly + 16) hoverTip = List.of(Component.literal("Oldest minute on the left, this minute on the right"));
        ly += 20;
        g.drawString(font, "Items made, by minute", x, ly, com.omnicrox.gtaa.client.status.GuiSkin.current().onWindow(labelColor), false);
        ly += 10;
        float[] items = new float[st.itemHistory.length];
        long max = 1;
        for (long v : st.itemHistory) max = Math.max(max, v);
        for (int i = 0; i < items.length; i++) items[i] = st.itemHistory[i] / (float) max;
        com.omnicrox.gtaa.client.status.StatusDraw.graph(g, x, ly, w, 16, items, 0x3F7FBF);
        if (mx >= x && mx < x + w && my >= ly && my < ly + 16) {
            int i = Math.min(items.length - 1, (int) ((mx - x) * items.length / (float) w));
            hoverTip = List.of(Component.literal(String.format("%,d items", st.itemHistory[i])),
                    Component.literal((items.length - 1 - i) == 0 ? "this minute" : (items.length - 1 - i) + " min ago")
                            .withStyle(net.minecraft.ChatFormatting.GRAY));
        }
    }

    @Override
    @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
    public void drawInForeground(GuiGraphics g, int mx, int my, float pt) {
        if (hoverTip != null && GtnhPopup.reachable(this)) GtnhClient.tooltip(gui, hoverTip);
    }
}
