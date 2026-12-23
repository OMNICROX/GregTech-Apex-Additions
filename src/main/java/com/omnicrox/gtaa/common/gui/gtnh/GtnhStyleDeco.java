package com.omnicrox.gtaa.common.gui.gtnh;

import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.omnicrox.gtaa.common.status.MachineStatus;

import net.minecraft.client.gui.GuiGraphics;

/**
 * The trimmings of the Apex Night, Phosphor Terminal and Blueprint layouts on a GT New Horizons machine screen: Phosphor's
 * title tab on the window's top edge ("EBF-HV"), Blueprint's drawing label on the window's frame ("EBF / HV"), Apex Night's state chip in the
 * terminal's corner. Nothing in the other styles. It has no size, takes no clicks and syncs nothing (it reads the status
 * strip's data), so the widget tree stays the same on the server and the client: only the drawing depends on the style.
 */
public class GtnhStyleDeco extends Widget {

    private final GtnhStatusStrip strip;

    public GtnhStyleDeco(GtnhStatusStrip strip) {
        super(0, 0, 0, 0);
        this.strip = strip;
    }

    @Override
    @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
    public void drawInBackground(GuiGraphics g, int mouseX, int mouseY, float partialTicks) {
        MachineStatus s = strip.status();
        if (s == null) return;
        var style = com.omnicrox.gtaa.client.status.GuiSkin.current().style;
        var font = GtnhClient.font();
        int x = getPositionX(), y = getPositionY();
        String id = com.omnicrox.gtaa.client.status.LayoutDraw.initials(s.name().getString());
        String tier = s.maxVoltage() > 0 ? com.gregtechceu.gtceu.api.GTValues.VN[com.gregtechceu.gtceu.utils.GTUtil.getTierByVoltage(s.maxVoltage())] : "";
        g.pose().pushPose();
        g.pose().translate(0, 0, 50);
        switch (style) {
            case PHOSPHOR -> {
                String t = id + (tier.isEmpty() ? "" : "-" + tier);
                g.fill(x + 6, y - 2, x + 12 + font.width(t), y + 2, 0xFF030A05);
                g.drawString(font, t, x + 9, y - 4, 0xFF46FF7A, false);
            }
            case BLUEPRINT -> {
                // a drawing label sitting on the window's top frame line: "EBF / EV"
                String t = id + (tier.isEmpty() ? "" : " / " + tier);
                g.fill(x + 6, y - 2, x + 12 + font.width(t), y + 5, 0xFF0C2340);
                g.drawString(font, t, x + 9, y - 4, 0xFF9FD8F5, false);
            }
            case APEX_NIGHT -> {
                String t = com.omnicrox.gtaa.client.status.LayoutDraw.caps(s.state().label);
                int c = com.omnicrox.gtaa.client.status.LayoutDraw.color(style, s.state());
                int tw = (int) (font.width(t) * 0.7f) + 6;
                int cx = x + 4 + GtnhMachineUI.TERMINAL_W - 4 - tw, cy = y + 4 + 3;
                g.fill(cx, cy, cx + tw, cy + 9, c);
                com.omnicrox.gtaa.client.status.LayoutDraw.small(g, font, t, cx + 3, cy + 2, 0xFF10121A, 0.7f);
            }
            default -> {}
        }
        g.pose().popPose();
    }
}
