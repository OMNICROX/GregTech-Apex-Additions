package com.omnicrox.gtaa.common.gui.gtnh;

import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.omnicrox.gtaa.common.status.MachineState;
import com.omnicrox.gtaa.common.status.MachineStatus;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * The bottom line of the terminal: a state light and what the machine is doing; while it runs, the recipe (inputs,
 * an arrow that fills, outputs) and the time left; when it stops, why. Reads a {@link GtnhData} holding
 * {@link MachineStatus#save()} under "s".
 */
public class GtnhStatusStrip extends Widget {

    private final GtnhData data;
    private MachineStatus cached;
    private Object cachedTag;

    public GtnhStatusStrip(int x, int y, int w, int h, GtnhData data) {
        super(x, y, w, h);
        this.data = data;
    }

    public MachineStatus status() {
        var t = data.tag();
        if (cachedTag != t) {
            cachedTag = t;
            cached = t.contains("s") ? MachineStatus.load(t.getCompound("s")) : null;
        }
        return cached;
    }

    private static boolean enabled() {
        try {
            return com.omnicrox.gtaa.config.GTAAClientConfig.RECIPE_PANEL.get();
        } catch (Throwable t) {
            return true;
        }
    }

    @Override
    @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
    public void drawInBackground(GuiGraphics g, int mx, int my, float pt) {
        MachineStatus s = status();
        if (s == null || !enabled()) return;
        int x = getPositionX(), y = getPositionY(), w = getSizeWidth(), h = getSizeHeight();
        var font = GtnhClient.font();
        var style = com.omnicrox.gtaa.client.status.GuiSkin.current().style;
        if (style == com.omnicrox.gtaa.config.GuiStyle.APEX_NIGHT || style == com.omnicrox.gtaa.config.GuiStyle.PHOSPHOR
                || style == com.omnicrox.gtaa.config.GuiStyle.BLUEPRINT) {
            drawStyled(g, s, style, x, y, w, h, mx, my);
            return;
        }
        g.fill(x, y, x + w, y + h, 0x50000000);
        g.fill(x, y, x + w, y + 1, 0x30FFFFFF);
        com.omnicrox.gtaa.client.status.StatusDraw.light(g, x + 3, y + (h - 5) / 2, s.state());
        boolean recipe = !s.inputs().isEmpty() || !s.outputs().isEmpty() || !s.fluidInputs().isEmpty() || !s.fluidOutputs().isEmpty();
        if (recipe && (s.state() == MachineState.RUNNING || s.duration() > 0)) {
            int left = Math.max(0, s.ticksLeft() - (s.state() == MachineState.RUNNING ? (int) Math.min(data.age(), s.ticksLeft()) : 0));
            String t = s.state() == MachineState.RUNNING ? com.omnicrox.gtaa.client.status.StatusDraw.time(left) : s.state().label;
            int tw = font.width(t);
            g.pose().pushPose();
            g.pose().translate(x + w - 3 - tw * 0.8f, y + (h - 7) / 2f, 0);
            g.pose().scale(0.8f, 0.8f, 1);
            g.drawString(font, t, 0, 0, s.state() == MachineState.RUNNING ? 0xFFFFFF : s.state().color, false);
            g.pose().popPose();
            // smooth progress between updates
            MachineStatus shown = s;
            if (s.state() == MachineState.RUNNING && s.duration() > 0)
                shown = new MachineStatus(s.pos(), s.dimension(), s.machineId(), s.itemId(), s.name(), s.state(), s.reason(),
                        (int) Math.min(s.duration(), s.progress() + data.age()), s.duration(), s.inputs(), s.outputs(), s.fluidInputs(),
                        s.fluidOutputs(), s.eut(), s.maxVoltage(), s.parallels(), s.locked(), s.stats());
            List<Component> tip = com.omnicrox.gtaa.client.status.StatusDraw.recipeStrip(g, shown, x + 11, y + (h - 16) / 2,
                    w - 18 - (int) (tw * 0.8f), mx, my);
            hoverTip = tip;
        } else {
            Component line = Component.literal(s.state().label).withStyle(st -> st.withColor(s.state().color));
            String reason = s.reason().getString();
            if (!reason.isEmpty() && !reason.equalsIgnoreCase(s.state().label))
                line = line.copy().append(Component.literal(": " + reason).withStyle(st -> st.withColor(0xBBBBBB)));
            g.pose().pushPose();
            g.pose().translate(x + 11, y + (h - 7) / 2f, 0);
            g.pose().scale(0.8f, 0.8f, 1);
            int room = (int) ((w - 14) / 0.8f);
            net.minecraft.network.chat.FormattedText cut = font.width(line) <= room ? line
                    : net.minecraft.network.chat.FormattedText.composite(font.substrByWidth(line, room - font.width("...")),
                            net.minecraft.network.chat.FormattedText.of("..."));
            g.drawString(font, net.minecraft.locale.Language.getInstance().getVisualOrder(cut), 0, 0, 0xFFFFFF, false);
            g.pose().popPose();
            hoverTip = isMouseOverElement(mx, my) ? List.of(Component.literal(s.state().label).withStyle(st -> st.withColor(s.state().color)),
                    s.reason()) : null;
        }
    }

    private List<Component> hoverTip;

    /**
     * The three styles with their own layout draw the strip their way (the widget is the same on both sides; only the
     * drawing differs): Apex Night = "NOW MAKING" with the output, a violet-cyan bar and the percent; Phosphor = a
     * "> RUNNING ..." command line with an ASCII bar; Blueprint = the state in its colour over a drafting line.
     */
    @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
    private void drawStyled(GuiGraphics g, MachineStatus s, com.omnicrox.gtaa.config.GuiStyle style, int x, int y, int w, int h, int mx, int my) {
        var font = GtnhClient.font();
        boolean running = s.state() == MachineState.RUNNING && s.duration() > 0;
        long age = running ? Math.min(data.age(), s.ticksLeft()) : 0;
        float f = s.duration() > 0 ? Math.min(1f, (s.progress() + age) / (float) s.duration()) : 0;
        int left = Math.max(0, s.ticksLeft() - (int) age);
        String recipe = com.omnicrox.gtaa.client.status.LayoutDraw.recipe(s);
        String reason = s.reason().getString();
        String why = reason.isEmpty() || reason.equalsIgnoreCase(s.state().label) ? s.state().label : s.state().label + ": " + reason;
        int c = com.omnicrox.gtaa.client.status.LayoutDraw.color(style, s.state());
        String pc = Math.round(f * 100) + "%";
        String time = com.omnicrox.gtaa.client.status.StatusDraw.time(left);
        switch (style) {
            case APEX_NIGHT -> {
                g.fill(x, y, x + w, y + h, 0xFF12151F);
                g.fill(x, y, x + w, y + 1, 0xFF2A3150);
                if (running && !recipe.isEmpty()) {
                    if (!s.outputs().isEmpty()) g.renderItem(s.outputs().get(0), x + 2, y + 1);
                    com.omnicrox.gtaa.client.status.LayoutDraw.small(g, font, "NOW MAKING", x + 20, y + 2, 0xFF8A91AD, 0.6f);
                    com.omnicrox.gtaa.client.status.LayoutDraw.small(g, font, com.omnicrox.gtaa.client.status.McStyle.fit(font, recipe, 100), x + 20, y + 8, 0xFFE6E9F5, 0.8f);
                    int bx = x + (int) (w * 0.56), bw = x + w - 4 - (int) (font.width(pc) * 0.8f) - 3 - bx;
                    com.omnicrox.gtaa.client.status.LayoutDraw.gradientBar(g, bx, y + 8, bw, 3, f);
                    com.omnicrox.gtaa.client.status.LayoutDraw.small(g, font, pc, x + w - 3 - (int) (font.width(pc) * 0.8f), y + 6, 0xFF5CE1F0, 0.8f);
                    com.omnicrox.gtaa.client.status.LayoutDraw.small(g, font, time + " left", bx, y + 12, 0xFF8A91AD, 0.6f);
                } else {
                    String t = s.state().label.toUpperCase(java.util.Locale.ROOT);
                    int cw = (int) (font.width(t) * 0.7f) + 6;
                    g.fill(x + 3, y + 4, x + 3 + cw, y + 13, c);
                    com.omnicrox.gtaa.client.status.LayoutDraw.small(g, font, t, x + 6, y + 6, 0xFF10121A, 0.7f);
                    com.omnicrox.gtaa.client.status.LayoutDraw.small(g, font, com.omnicrox.gtaa.client.status.McStyle.fit(font, reason, (int) ((w - cw - 12) / 0.8f)),
                            x + cw + 7, y + 6, 0xFF8A91AD, 0.8f);
                }
            }
            case PHOSPHOR -> {
                g.fill(x, y, x + w, y + h, 0xFF030A05);
                g.fill(x, y, x + w, y + 1, 0xFF0C3D1C);
                String line = "> " + (running && !recipe.isEmpty() ? "RUNNING " + recipe : why).toUpperCase(java.util.Locale.ROOT);
                com.omnicrox.gtaa.client.status.LayoutDraw.small(g, font, com.omnicrox.gtaa.client.status.McStyle.fit(font, line, (int) ((w - 6) / 0.7f)), x + 3, y + 2, running ? 0xFF46FF7A : c, 0.7f);
                if (running) {
                    g.pose().pushPose();
                    g.pose().translate(x + 3, y + 10, 0);
                    g.pose().scale(0.7f, 0.7f, 1);
                    int bw = com.omnicrox.gtaa.client.status.LayoutDraw.asciiBar(g, font, 0, 0, 34, f, 0xFF46FF7A, 0xFF0C3D1C);
                    g.drawString(font, pc + "  " + time.toUpperCase(java.util.Locale.ROOT) + " LEFT", bw + 4, 0, 0xFF46FF7A, false);
                    g.pose().popPose();
                }
            }
            default -> { // Blueprint
                g.fill(x, y, x + w, y + h, 0xFF081A31);
                g.fill(x, y, x + w, y + 1, 0xFF63BCE8);
                String line = (running && !recipe.isEmpty() ? s.state().label + ": " + recipe : why).toUpperCase(java.util.Locale.ROOT);
                com.omnicrox.gtaa.client.status.LayoutDraw.small(g, font, com.omnicrox.gtaa.client.status.McStyle.fit(font, line, (int) ((w - 6) / 0.75f)), x + 3, y + 2, c, 0.75f);
                if (running) {
                    int tw = (int) (font.width(pc) * 0.75f);
                    com.omnicrox.gtaa.client.status.LayoutDraw.draftBar(g, x + 4, y + 12, w - 12 - tw, f, 0xFF63BCE8, 0xFFFFC14D);
                    com.omnicrox.gtaa.client.status.LayoutDraw.small(g, font, pc, x + w - 3 - tw, y + 10, 0xFFFFC14D, 0.75f);
                }
            }
        }
        List<Component> tip = new java.util.ArrayList<>();
        tip.add(Component.literal(s.state().label).withStyle(st -> st.withColor(s.state().color)));
        if (!reason.isEmpty()) tip.add(s.reason());
        if (running && !recipe.isEmpty()) tip.add(Component.literal("Making " + recipe + ", " + time + " left"));
        hoverTip = isMouseOverElement(mx, my) ? tip : null;
    }

    @Override
    @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
    public void drawInForeground(GuiGraphics g, int mx, int my, float pt) {
        if (hoverTip != null && isMouseOverElement(mx, my) && GtnhPopup.reachable(this) && enabled()) GtnhClient.tooltip(gui, hoverTip);
    }
}
