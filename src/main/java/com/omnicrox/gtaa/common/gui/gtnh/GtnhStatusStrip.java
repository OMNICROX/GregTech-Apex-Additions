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
            var cut = font.substrByWidth(line, (int) ((w - 14) / 0.8f));
            g.drawString(font, net.minecraft.locale.Language.getInstance().getVisualOrder(cut), 0, 0, 0xFFFFFF, false);
            g.pose().popPose();
            hoverTip = isMouseOverElement(mx, my) ? List.of(Component.literal(s.state().label).withStyle(st -> st.withColor(s.state().color)),
                    s.reason()) : null;
        }
    }

    private List<Component> hoverTip;

    @Override
    @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
    public void drawInForeground(GuiGraphics g, int mx, int my, float pt) {
        if (hoverTip != null && isMouseOverElement(mx, my) && GtnhPopup.reachable(this) && enabled()) GtnhClient.tooltip(gui, hoverTip);
    }
}
