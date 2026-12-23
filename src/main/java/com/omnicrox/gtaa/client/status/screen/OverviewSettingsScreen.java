package com.omnicrox.gtaa.client.status.screen;

import com.omnicrox.gtaa.common.network.GTAANetwork;
import com.omnicrox.gtaa.common.status.screen.OverviewScreenPackets;
import com.omnicrox.gtaa.common.status.screen.ScreenSettings;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.ArrayList;
import java.util.List;

/**
 * The Overview Screen's settings (sneak + right-click the screen): mode, filter, sort, coordinates, text size, theme,
 * redstone, binding. Every click is sent at once, so the screen in the world changes while this is open. Drawn in the
 * Multiblock Configurator's Apex palette.
 */
@OnlyIn(Dist.CLIENT)
public class OverviewSettingsScreen extends Screen {

    private static final int BG = 0xF20D1124, PANEL = 0xFF161C36, PANEL_HI = 0xFF1F2748, EDGE = 0xFF2C3766,
            GOLD = 0xFFE8B440, GOLD_DIM = 0xFF8A6A26, CYAN = 0xFF6EE0F6, CREAM = 0xFFEEE8D8, MUTED = 0xFF8C93B8,
            GREEN = 0xFF6FE08A, GREEN_BG = 0xFF173A26, RED = 0xFFFF6B6B;
    private static final int W = 300, ROW = 17;

    private OverviewScreenPackets.Open data;
    private ScreenSettings s;
    private int left, top, h;
    private final List<Hit> hits = new ArrayList<>();
    private String hover;

    private record Hit(int x, int y, int w, int h, Runnable action) {}

    public static void open(OverviewScreenPackets.Open data) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof OverviewSettingsScreen o && o.data.pos().equals(data.pos())) o.update(data);
        else mc.setScreen(new OverviewSettingsScreen(data));
    }

    private OverviewSettingsScreen(OverviewScreenPackets.Open data) {
        super(Component.literal("Overview Screen"));
        update(data);
    }

    private void update(OverviewScreenPackets.Open data) {
        this.data = data;
        this.s = ScreenSettings.load(data.settings());
    }

    @Override
    protected void init() {
        h = 38 + 9 * ROW + 72;
        left = (width - W) / 2;
        top = Math.max(4, (height - h) / 2);
    }

    private void send(int action) {
        if (!data.canEdit()) return;
        GTAANetwork.CHANNEL.sendToServer(new OverviewScreenPackets.Save(data.pos(), s.save(), action));
    }

    private int typeIndex() {
        return data.types().indexOf(s.filterType);
    }

    private String typeName() {
        int i = typeIndex();
        return i < 0 ? (s.filterType.isEmpty() ? "(none)" : s.filterType) : data.names().get(i);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);
        hits.clear();
        hover = null;
        g.fill(left - 3, top - 3, left + W + 3, top + h + 3, 0xFF06080F);
        g.fill(left - 1, top - 1, left + W + 1, top + h + 1, GOLD_DIM);
        g.fill(left, top, left + W, top + h, BG);
        g.fillGradient(left, top, left + W, top + 30, 0xFF1B2450, 0xFF101530);
        g.fill(left, top + 30, left + W, top + 31, GOLD_DIM);
        g.renderItem(new net.minecraft.world.item.ItemStack(com.omnicrox.gtaa.common.data.GTAABlocks.OVERVIEW_SCREEN.get()), left + 6, top + 7);
        g.drawString(font, "Overview Screen", left + 28, top + 6, GOLD, false);
        g.drawString(font, data.width() + " x " + data.height() + " blocks" + (data.canEdit() ? "" : "  ·  read only"),
                left + 28, top + 17, data.canEdit() ? MUTED : RED, false);

        int y = top + 38;
        y = cycle(g, mx, my, y, "Mode", ScreenSettings.MODES[s.mode], () -> {
            s.mode = (s.mode + 1) % 3;
        }, () -> s.mode = (s.mode + 2) % 3, "Automatic: one machine when the screen touches a controller or is bound, else the team list");
        y = cycle(g, mx, my, y, "Filter", ScreenSettings.FILTERS[s.filter], () -> s.filter = (s.filter + 1) % ScreenSettings.FILTERS.length,
                () -> s.filter = (s.filter + ScreenSettings.FILTERS.length - 1) % ScreenSettings.FILTERS.length, "Which machines the team list shows");
        if (s.filter == ScreenSettings.F_TYPE) {
            y = cycle(g, mx, my, y, "  Machine", typeName(), () -> stepType(1), () -> stepType(-1),
                    data.types().isEmpty() ? "Your team has no loaded multiblocks" : "Click to pick the next type");
        } else if (s.filter == ScreenSettings.F_RANGE) {
            y = cycle(g, mx, my, y, "  Range", s.range + " blocks", () -> stepRange(1), () -> stepRange(-1), "Machines this close to the screen");
        } else y += ROW;
        y = cycle(g, mx, my, y, "Sort", ScreenSettings.SORTS[s.sort], () -> s.sort = (s.sort + 1) % ScreenSettings.SORTS.length,
                () -> s.sort = (s.sort + ScreenSettings.SORTS.length - 1) % ScreenSettings.SORTS.length, null);
        y = cycle(g, mx, my, y, "Coordinates", s.coords ? "Shown" : "Hidden", () -> s.coords = !s.coords, () -> s.coords = !s.coords, null);
        y = cycle(g, mx, my, y, "Text size", ScreenSettings.SCALES[s.scale], () -> s.scale = (s.scale + 1) % 3,
                () -> s.scale = (s.scale + 2) % 3, "Bigger text = fewer rows");
        y = cycle(g, mx, my, y, "Theme", ScreenSettings.THEMES[s.theme], () -> s.theme = (s.theme + 1) % ScreenSettings.THEMES.length,
                () -> s.theme = (s.theme + ScreenSettings.THEMES.length - 1) % ScreenSettings.THEMES.length, null);
        y = cycle(g, mx, my, y, "Redstone", s.redstone ? "On a problem" : "Off", () -> s.redstone = !s.redstone, () -> s.redstone = !s.redstone,
                "Signal 15 from the back while a listed machine has a problem (out of power, output full, ...)");

        y = cycle(g, mx, my, y, "Click", s.clickPoints ? "Points to the machine" : "Opens the machine's page", () -> s.clickPoints = !s.clickPoints,
                () -> s.clickPoints = !s.clickPoints, "What a right-click on a machine does: its page (details, on / off, power) or only a beam to it");

        // binding
        y += 4;
        g.fill(left + 8, y, left + W - 8, y + 1, EDGE);
        y += 6;
        String b = data.bound().isEmpty() ? "Not bound to a machine" : "Shows: " + data.bound();
        g.drawString(font, font.plainSubstrByWidth(b, W - 20), left + 10, y, data.bound().isEmpty() ? MUTED : CYAN, false);
        y += 14;
        button(g, mx, my, left + 10, y, 170, 18, "Bind to nearest controller", true, () -> send(1),
                "Shows your team's controller closest to the screen (within 16 blocks)");
        button(g, mx, my, left + 186, y, 104, 18, "Unbind", false, () -> send(2), "Back to automatic: touching controller or team list");
        y += 24;
        button(g, mx, my, left + W / 2 - 40, top + h - 24, 80, 18, "Done", true, this::onClose, null);
        if (hover != null) g.renderTooltip(font, font.split(Component.literal(hover), 220), mx, my);
        super.render(g, mx, my, pt);
    }

    private void stepType(int d) {
        if (data.types().isEmpty()) return;
        int i = typeIndex();
        i = i < 0 ? 0 : Math.floorMod(i + d, data.types().size());
        s.filterType = data.types().get(i);
    }

    private void stepRange(int d) {
        int[] r = ScreenSettings.RANGES;
        int i = 0;
        for (int k = 0; k < r.length; k++) if (r[k] == s.range) i = k;
        s.range = r[Math.floorMod(i + d, r.length)];
    }

    private int cycle(GuiGraphics g, int mx, int my, int y, String label, String value, Runnable next, Runnable prev, String tip) {
        g.drawString(font, label, left + 10, y + 3, CREAM, false);
        int bx = left + 110, bw = W - 120;
        boolean over = in(mx, my, bx, y, bw, ROW - 4);
        g.fill(bx, y, bx + bw, y + ROW - 4, over && data.canEdit() ? PANEL_HI : PANEL);
        g.renderOutline(bx, y, bw, ROW - 4, over ? GOLD : EDGE);
        String v = font.plainSubstrByWidth(value, bw - 30);
        g.drawString(font, v, bx + (bw - font.width(v)) / 2, y + 3, data.canEdit() ? GOLD : MUTED, false);
        g.drawString(font, "◀", bx + 4, y + 3, MUTED, false);
        g.drawString(font, "▶", bx + bw - 10, y + 3, MUTED, false);
        hits.add(new Hit(bx, y, bw / 3, ROW - 4, () -> {
            if (!data.canEdit()) return;
            prev.run();
            send(0);
        }));
        hits.add(new Hit(bx + bw / 3, y, bw - bw / 3, ROW - 4, () -> {
            if (!data.canEdit()) return;
            next.run();
            send(0);
        }));
        if (over && tip != null) hover = tip;
        return y + ROW;
    }

    private void button(GuiGraphics g, int mx, int my, int x, int y, int w, int hh, String label, boolean primary, Runnable action, String tip) {
        boolean over = in(mx, my, x, y, w, hh);
        int fill = primary ? (over ? 0xFF6B5216 : 0xFF4A3A12) : (over ? 0xFF245A34 : GREEN_BG);
        g.fill(x, y, x + w, y + hh, fill);
        g.renderOutline(x, y, w, hh, primary ? GOLD : GREEN);
        g.drawString(font, label, x + (w - font.width(label)) / 2, y + (hh - 8) / 2, primary ? GOLD : 0xFFDFFFE6, false);
        hits.add(new Hit(x, y, w, hh, action));
        if (over && tip != null) hover = tip;
    }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (Hit hit : hits)
            if (in(mx, my, hit.x, hit.y, hit.w, hit.h)) {
                hit.action.run();
                Minecraft.getInstance().getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(
                        net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1f));
                return true;
            }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
