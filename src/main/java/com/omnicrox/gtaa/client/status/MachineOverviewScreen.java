package com.omnicrox.gtaa.client.status;

import com.omnicrox.gtaa.common.network.GTAANetwork;
import com.omnicrox.gtaa.common.status.MachineState;
import com.omnicrox.gtaa.common.status.MachineStatus;
import com.omnicrox.gtaa.common.status.StatusPackets;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The Multiblock Configurator's machine overview (right-click with it in the air): every multiblock your team has
 * loaded, problems first, with what each is doing and why. Click one for its details (recipe, stats, power) and to
 * point to it in the world; with the Remote Access upgrade its own screen opens from here.
 */
@OnlyIn(Dist.CLIENT)
public class MachineOverviewScreen extends Screen {

    private static final int BG = 0xF20D1124, PANEL = 0xFF161C36, PANEL_HI = 0xFF1F2748, EDGE = 0xFF2C3766,
            GOLD = 0xFFE8B440, GOLD_DIM = 0xFF8A6A26, CYAN = 0xFF6EE0F6, CREAM = 0xFFEEE8D8, MUTED = 0xFF8C93B8;
    private static final int W = 440, ROW = 22, LIST_W = 262;
    private static final String[] FILTERS = { "All", "Problems", "Running", "Idle" };

    private List<MachineStatus> all;
    private boolean remote;
    private int filter, scroll, left, top, h, selected = -1, refresh;
    private EditBox search;
    private List<MachineStatus> shown = List.of();
    private List<FormattedCharSequence> tooltip;
    private final List<int[]> hits = new ArrayList<>(); // x, y, w, h, kind, index
    private BlockPos selectedPos;

    public MachineOverviewScreen(StatusPackets.Overview data) {
        super(Component.literal("Machine Overview"));
        update(data);
    }

    public void update(StatusPackets.Overview data) {
        this.all = data.machines();
        this.remote = data.remote();
        applyFilter();
    }

    @Override
    protected void init() {
        h = Math.min(height - 16, 300);
        left = (width - W) / 2;
        top = (height - h) / 2;
        String old = search == null ? "" : search.getValue();
        search = new EditBox(font, left + W - 128, top + 37, 120, 12, Component.literal("Search"));
        search.setValue(old);
        search.setHint(Component.literal("Search...").withStyle(ChatFormatting.DARK_GRAY));
        search.setResponder(s -> applyFilter());
        search.setBordered(true);
        addRenderableWidget(search);
    }

    private void applyFilter() {
        String q = search == null ? "" : search.getValue().toLowerCase(Locale.ROOT).trim();
        List<MachineStatus> out = new ArrayList<>();
        for (MachineStatus s : all) {
            boolean keep = switch (filter) {
                case 1 -> s.state().problem;
                case 2 -> s.state() == MachineState.RUNNING;
                case 3 -> !s.state().problem && s.state() != MachineState.RUNNING;
                default -> true;
            };
            if (keep && !q.isEmpty() && !s.name().getString().toLowerCase(Locale.ROOT).contains(q)
                    && !s.state().label.toLowerCase(Locale.ROOT).contains(q)) keep = false;
            if (keep) out.add(s);
        }
        shown = out;
        // keep the same machine selected after a refresh
        selected = -1;
        if (selectedPos != null) for (int i = 0; i < shown.size(); i++) if (shown.get(i).pos().equals(selectedPos)) selected = i;
    }

    @Override
    public void tick() {
        if (++refresh % 40 == 0) GTAANetwork.CHANNEL.sendToServer(new StatusPackets.OverviewRequest());
    }

    private int count(java.util.function.Predicate<MachineStatus> p) {
        int n = 0;
        for (MachineStatus s : all) if (p.test(s)) n++;
        return n;
    }

    private boolean in(double mx, double my, int x, int y, int w, int hh) {
        return mx >= x && mx < x + w && my >= y && my < y + hh;
    }

    private void tip(List<Component> lines) {
        List<FormattedCharSequence> t = new ArrayList<>();
        for (Component c : lines) t.addAll(font.split(c, 240));
        tooltip = t;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);
        hits.clear();
        tooltip = null;
        g.fill(left - 3, top - 3, left + W + 3, top + h + 3, 0xFF06080F);
        g.fill(left - 1, top - 1, left + W + 1, top + h + 1, GOLD_DIM);
        g.fill(left, top, left + W, top + h, BG);
        g.fillGradient(left, top, left + W, top + 32, 0xFF1B2450, 0xFF101530);
        g.fill(left, top + 32, left + W, top + 33, GOLD_DIM);
        g.renderItem(stack("gtapexadditions:structure_upgrader"), left + 6, top + 8);
        g.drawString(font, "MACHINE OVERVIEW", left + 28, top + 6, GOLD, true);
        g.drawString(font, all.size() + " multiblocks loaded" + (remote ? "  ·  Remote Access" : ""), left + 28, top + 19, CREAM, false);
        // summary chips
        int cx = left + W - 6;
        cx = chip(g, cx, top + 6, count(s -> s.state().problem) + " problems", 0xFFFF6B6B, 0xFF3E1520);
        cx = chip(g, cx, top + 6, count(s -> s.state() == MachineState.RUNNING) + " running", 0xFF6FE08A, 0xFF173A26);
        // filters
        int fx = left + 6;
        for (int i = 0; i < FILTERS.length; i++) {
            int w = font.width(FILTERS[i]) + 14;
            boolean sel = i == filter, over = in(mx, my, fx, top + 37, w, 14);
            g.fill(fx, top + 37, fx + w, top + 51, sel ? PANEL_HI : over ? 0xFF1A2142 : 0);
            if (sel) g.fill(fx, top + 49, fx + w, top + 51, GOLD);
            g.drawString(font, FILTERS[i], fx + 7, top + 40, sel ? GOLD : over ? CREAM : MUTED, false);
            hits.add(new int[] { fx, top + 37, w, 14, 1, i });
            fx += w + 2;
        }
        g.fill(left + 4, top + 52, left + W - 4, top + 53, EDGE);

        // list
        int ly = top + 56, lh = h - 60;
        g.enableScissor(left + 2, ly, left + LIST_W + 4, ly + lh);
        int y = ly - scroll;
        if (shown.isEmpty()) g.drawString(font, all.isEmpty() ? "No multiblocks of your team are loaded." : "Nothing matches.",
                left + 10, ly + 6, MUTED, false);
        for (int i = 0; i < shown.size(); i++, y += ROW + 2) {
            if (y + ROW < ly || y > ly + lh) continue;
            MachineStatus s = shown.get(i);
            boolean over = in(mx, my, left + 6, y, LIST_W - 4, ROW) && my >= ly && my < ly + lh;
            g.fill(left + 6, y, left + 2 + LIST_W, y + ROW, i == selected ? PANEL_HI : over ? 0xFF1A2142 : PANEL);
            g.fill(left + 6, y, left + 8, y + ROW, 0xFF000000 | s.state().color);
            g.renderItem(stack(s.itemId()), left + 11, y + 3);
            g.drawString(font, font.plainSubstrByWidth(s.name().getString(), 150), left + 30, y + 3, CREAM, false);
            String sub = s.state() == MachineState.RUNNING && s.duration() > 0
                    ? Math.round(s.progressFraction() * 100) + "%  ·  " + StatusDraw.time(s.ticksLeft()) + " left"
                    : s.reason().getString();
            g.pose().pushPose();
            g.pose().translate(left + 30, y + 13, 0);
            g.pose().scale(0.75f, 0.75f, 1);
            g.drawString(font, font.plainSubstrByWidth(sub, 200), 0, 0, s.state().problem ? 0xFFFF9A9A : MUTED, false);
            g.pose().popPose();
            g.drawString(font, font.plainSubstrByWidth(s.state().label, 80), left + LIST_W - 2 - Math.min(80, font.width(s.state().label)), y + 3,
                    0xFF000000 | s.state().color, false);
            if (s.state() == MachineState.RUNNING) StatusDraw.bar(g, left + LIST_W - 56, y + 15, 52, 2, s.progressFraction(), s.state().color);
            hits.add(new int[] { left + 6, y, LIST_W - 4, ROW, 2, i });
            if (over) tip(List.of(s.name(), s.reason().copy().withStyle(ChatFormatting.GRAY),
                    Component.literal(where(s)).withStyle(ChatFormatting.DARK_GRAY),
                    Component.literal("Click: details and point to it" + (remote ? ", shift-click: open it" : "")).withStyle(ChatFormatting.DARK_AQUA)));
        }
        g.disableScissor();
        int content = shown.size() * (ROW + 2);
        if (content > lh) {
            int bar = Math.max(14, lh * lh / content);
            int by = ly + (lh - bar) * scroll / Math.max(1, content - lh);
            g.fill(left + LIST_W + 4, by, left + LIST_W + 6, by + bar, GOLD_DIM);
        }

        // details
        int dx = left + LIST_W + 10, dw = W - LIST_W - 16;
        g.fill(dx, ly, dx + dw, ly + lh, PANEL);
        g.renderOutline(dx, ly, dw, lh, EDGE);
        if (selected >= 0 && selected < shown.size()) details(g, shown.get(selected), dx + 5, ly + 5, dw - 10, mx, my);
        else {
            int ty = ly + 8;
            for (FormattedCharSequence l : font.split(FormattedText.of("Pick a machine on the left to see its recipe, numbers and where it is."), dw - 12)) {
                g.drawString(font, l, dx + 6, ty, MUTED, false);
                ty += 10;
            }
        }
        super.render(g, mx, my, pt);
        if (tooltip != null) g.renderTooltip(font, tooltip, mx, my);
    }

    private void details(GuiGraphics g, MachineStatus s, int x, int y, int w, int mx, int my) {
        g.renderItem(stack(s.itemId()), x, y);
        int ny = y + 1;
        for (FormattedCharSequence l : font.split(s.name(), w - 20)) {
            g.drawString(font, l, x + 20, ny, CREAM, false);
            ny += 9;
        }
        y = Math.max(y + 20, ny + 2);
        StatusDraw.light(g, x, y + 2, s.state());
        g.drawString(font, s.state().label, x + 8, y, 0xFF000000 | s.state().color, false);
        y += 11;
        for (FormattedCharSequence l : font.split(s.reason(), w)) {
            g.drawString(font, l, x, y, MUTED, false);
            y += 9;
        }
        y += 3;
        if (!s.inputs().isEmpty() || !s.outputs().isEmpty() || !s.fluidInputs().isEmpty() || !s.fluidOutputs().isEmpty()) {
            List<Component> t = StatusDraw.recipeStrip(g, s, x, y, w, mx, my);
            if (t != null) tip(t);
            y += 20;
        }
        if (s.duration() > 0) {
            StatusDraw.bar(g, x, y, w, 3, s.progressFraction(), s.state().color);
            y += 6;
            line(g, x, y, "Time left", StatusDraw.time(s.ticksLeft()));
            y += 10;
        }
        if (s.eut() != 0) {
            g.drawString(font, "Power", x, y, MUTED, false);
            Component e = StatusDraw.eut(s.eut());
            g.drawString(font, e, x + w - font.width(e), y, 0xFFFFFFFF, false);
            y += 10;
        }
        if (s.parallels() > 1) {
            line(g, x, y, "Parallels", StatusDraw.num(s.parallels()));
            y += 10;
        }
        if (s.locked() != null) {
            line(g, x, y, "Recipe lock", "on");
            y += 10;
        }
        var st = s.stats();
        line(g, x, y, "Uptime (10 min)", Math.round(st.uptime * 100) + "%");
        y += 10;
        if (st.itemsPerMinute > 0) {
            line(g, x, y, "Items / min", StatusDraw.num(st.itemsPerMinute));
            y += 10;
        }
        if (st.fluidPerMinute > 0) {
            line(g, x, y, "Fluid / min", StatusDraw.num(st.fluidPerMinute) + " L");
            y += 10;
        }
        y += 2;
        StatusDraw.graph(g, x, y, w, 14, st.uptimeHistory, s.state() == MachineState.RUNNING ? 0x55FF55 : 0x6EE0F6);
        if (in(mx, my, x, y, w, 14)) tip(List.of(Component.literal("Time running, by minute (oldest left)")));
        y += 18;
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(0.75f, 0.75f, 1);
        g.drawString(font, where(s), 0, 0, MUTED, false);
        g.pose().popPose();
        y += 10;
        // actions
        int bw = remote ? (w - 4) / 2 : w;
        button(g, mx, my, x, y, bw, 14, "Point to it", 3);
        if (remote) button(g, mx, my, x + bw + 4, y, bw, 14, "Open", 4);
    }

    private void line(GuiGraphics g, int x, int y, String label, String value) {
        g.drawString(font, label, x, y, MUTED, false);
        g.drawString(font, value, x + (W - LIST_W - 26) - font.width(value), y, CREAM, false);
    }

    private void button(GuiGraphics g, int mx, int my, int x, int y, int w, int hh, String label, int kind) {
        boolean over = in(mx, my, x, y, w, hh);
        g.fill(x, y, x + w, y + hh, over ? 0xFF245A34 : 0xFF173A26);
        g.renderOutline(x, y, w, hh, 0xFF6FE08A);
        g.drawString(font, label, x + (w - font.width(label)) / 2, y + 3, 0xFFDFFFE6, false);
        hits.add(new int[] { x, y, w, hh, kind, 0 });
    }

    private int chip(GuiGraphics g, int rightX, int y, String text, int fg, int bg) {
        int w = font.width(text) + 8;
        g.fill(rightX - w, y, rightX, y + 11, bg);
        g.drawString(font, text, rightX - w + 4, y + 2, fg, false);
        return rightX - w - 4;
    }

    private String where(MachineStatus s) {
        var p = s.pos();
        String dim = s.dimension().getPath().replace('_', ' ');
        var mc = Minecraft.getInstance();
        String dist = "";
        if (mc.player != null && mc.level != null && mc.level.dimension().location().equals(s.dimension()))
            dist = "  ·  " + Math.round(Math.sqrt(p.distToCenterSqr(mc.player.position()))) + " m";
        return p.getX() + ", " + p.getY() + ", " + p.getZ() + "  ·  " + dim + dist;
    }

    private static ItemStack stack(String id) {
        try {
            return new ItemStack(BuiltInRegistries.ITEM.get(new ResourceLocation(id)));
        } catch (Exception e) {
            return ItemStack.EMPTY;
        }
    }

    private void act(MachineStatus s, int action) {
        GTAANetwork.CHANNEL.sendToServer(new StatusPackets.OverviewAction(s.dimension(), s.pos(), action));
        if (action == 1) onClose();
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (super.mouseClicked(mx, my, button)) return true;
        for (int[] hit : hits) {
            if (!in(mx, my, hit[0], hit[1], hit[2], hit[3])) continue;
            switch (hit[4]) {
                case 1 -> {
                    filter = hit[5];
                    scroll = 0;
                    applyFilter();
                }
                case 2 -> {
                    MachineStatus s = shown.get(hit[5]);
                    selected = hit[5];
                    selectedPos = s.pos();
                    if (hasShiftDown() && remote) act(s, 1);
                    else act(s, 0);
                }
                case 3 -> {
                    if (selected >= 0 && selected < shown.size()) act(shown.get(selected), 0);
                }
                case 4 -> {
                    if (selected >= 0 && selected < shown.size()) act(shown.get(selected), 1);
                }
            }
            com.omnicrox.gtaa.common.gui.gtnh.GtnhClient.clickSound();
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double delta) {
        int lh = h - 60;
        int content = shown.size() * (ROW + 2);
        scroll = Math.max(0, Math.min(Math.max(0, content - lh), scroll - (int) (delta * 16)));
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == 258) { // Tab: next filter
            filter = (filter + 1) % FILTERS.length;
            scroll = 0;
            applyFilter();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
