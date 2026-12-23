package com.omnicrox.gtaa.client.status;

import com.omnicrox.gtaa.common.network.GTAANetwork;
import com.omnicrox.gtaa.common.status.MachineState;
import com.omnicrox.gtaa.common.status.MachineStatus;
import com.omnicrox.gtaa.common.status.StatusPackets;
import com.omnicrox.gtaa.config.GuiStyle;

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
 *
 * <p>Vanilla Plus and GregTech Steel show it as a list with a details column. Three styles have their own layout:
 * Apex Night = cards with a coloured top edge, state pills that filter, a details panel with the last ten minutes;
 * Phosphor Terminal = MACHINES.LOG, a text table run from the keyboard ([P] point, [O] open, [L] lock, [Tab] filter,
 * [/] search, arrows and 1-9 select); Blueprint = a site plan with the machines drawn where they stand around you,
 * a numbered list, a detail box and a title block whose sheets are the filters.
 */
@OnlyIn(Dist.CLIENT)
public class MachineOverviewScreen extends Screen implements LayoutProbe {

    // the readouts sit on black GregTech displays (McStyle), so their text stays light
    private int PANEL, PANEL_HI, CREAM, MUTED;
    private GuiSkin skin;
    private static final int ROW = 22, LIST_W = 262;
    private static final String[] FILTERS = { "All", "Problems", "Running", "Idle" };
    private int W = 440;

    private List<MachineStatus> all;
    private boolean remote;
    private int filter, scroll, left, top, h, selected = -1, refresh;
    private EditBox search;
    private List<MachineStatus> shown = List.of();
    private List<FormattedCharSequence> tooltip;
    private final List<int[]> hits = new ArrayList<>(); // x, y, w, h, kind, index
    private BlockPos selectedPos;
    /** set by the "What's wrong?" key: the machine asked about and the server's answer */
    private StatusPackets.Focus focus;
    private boolean scrollToSelected;
    /** the style this screen was laid out for; a different one re-lays it */
    private GuiStyle laid;
    private final LayoutDraw.Marks marks = new LayoutDraw.Marks();
    /** Blueprint: the machine list scrolls on its own */
    private int listScroll;

    // hit kinds
    private static final int FILTER = 1, SELECT = 2, POINT = 3, OPEN = 4, LOCK = 5, PILL = 6, SEARCH = 7, SHEET = 8, CONTROL = 9;

    public MachineOverviewScreen(StatusPackets.Overview data) {
        super(Component.literal("Machine Overview"));
        update(data);
    }

    public void update(StatusPackets.Overview data) {
        this.all = data.machines();
        this.remote = data.remote();
        if (data.focus() != null) {
            focus = data.focus();
            filter = 0;
            selectedPos = focus.pos();
            if (search != null) search.setValue("");
            scrollToSelected = true;
        }
        applyFilter();
    }

    private GuiStyle style() {
        return GuiSkin.current().style;
    }

    private boolean own() {
        GuiStyle s = laid == null ? style() : laid;
        return s == GuiStyle.APEX_NIGHT || s == GuiStyle.PHOSPHOR || s == GuiStyle.BLUEPRINT;
    }

    @Override
    protected void init() {
        laid = style();
        if (own()) {
            W = Math.min(width - 24, 470);
            h = Math.min(height - 24, 300);
        } else {
            W = 440;
            h = Math.min(height - 16, 300);
        }
        left = (width - W) / 2;
        top = (height - h) / 2;
        String old = search == null ? "" : search.getValue();
        switch (laid) {
            case APEX_NIGHT -> {
                search = new EditBox(font, left + W - 118, top + 11, 108, 10, Component.literal("Search"));
                search.setBordered(false);
                search.setHint(Component.literal("Search...").withStyle(st -> st.withColor(0x5E6684)));
            }
            case PHOSPHOR -> {
                search = new EditBox(font, left + 18, top + h - 13, 220, 10, Component.literal("Search"));
                search.setBordered(false);
                search.setTextColor(0x46FF7A);
                search.setHint(Component.literal(""));
            }
            case BLUEPRINT -> {
                search = new EditBox(font, left + W - 124, top + 8, 112, 10, Component.literal("Search"));
                search.setBordered(false);
                search.setTextColor(0xE4F5FF);
                search.setHint(Component.literal("FIND...").withStyle(st -> st.withColor(0x4F7AA3)));
            }
            default -> {
                search = new EditBox(font, left + W - 128, top + 36, 120, 12, Component.literal("Search"));
                search.setBordered(true);
                search.setHint(Component.literal("Search...").withStyle(ChatFormatting.DARK_GRAY));
            }
        }
        search.setValue(old);
        search.setResponder(s -> applyFilter());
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

    private void setFilter(int f) {
        filter = Math.floorMod(f, FILTERS.length);
        scroll = 0;
        listScroll = 0;
        applyFilter();
    }

    private void select(int i) {
        if (i < 0 || i >= shown.size()) return;
        selected = i;
        selectedPos = shown.get(i).pos();
        scrollToSelected = true;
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

    private MachineStatus sel() {
        return selected >= 0 && selected < shown.size() ? shown.get(selected) : null;
    }

    private boolean focused(MachineStatus s) {
        return focus != null && s.pos().equals(focus.pos()) && s.dimension().equals(focus.dimension());
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        if (style() != laid) rebuildWidgets();
        skin = GuiSkin.current();
        PANEL = skin.row;
        PANEL_HI = skin.rowSel;
        CREAM = skin.light;
        MUTED = skin.dim;
        renderBackground(g);
        hits.clear();
        marks.clear();
        tooltip = null;
        switch (laid) {
            case APEX_NIGHT -> renderNight(g, mx, my);
            case PHOSPHOR -> renderPhosphor(g, mx, my);
            case BLUEPRINT -> renderBlueprint(g, mx, my);
            default -> renderClassic(g, mx, my);
        }
        super.render(g, mx, my, pt);
        skin.overlay(g, left - 4, top - 4, W + 8, h + 8);
        var styleTip = StyleButton.draw(g, 4, StyleButton.cornerY(height), mx, my);
        if (styleTip != null) g.renderComponentTooltip(font, styleTip, mx, my);
        else if (tooltip != null) g.renderTooltip(font, tooltip, mx, my);
    }

    // ================================================================== Vanilla Plus / GregTech Steel

    private void renderClassic(GuiGraphics g, int mx, int my) {
        McStyle.window(g, left - 4, top - 4, W + 8, h + 8);
        g.renderItem(stack("gtapexadditions:structure_upgrader"), left + 4, top + 6);
        g.drawString(font, "Machine Overview", left + 24, top + 6, skin.windowText, false);
        g.drawString(font, all.size() + (all.size() == 1 ? " multiblock" : " multiblocks") + " loaded" + (remote ? "  ·  Remote Access" : ""),
                left + 24, top + 17, skin.windowSoft, false);
        // summary
        int problems = count(s -> s.state().problem), running = count(s -> s.state() == MachineState.RUNNING);
        String sum2 = running + " running";
        String sum1 = problems + (problems == 1 ? " problem" : " problems") + "  ·  ";
        int sx = left + W - 4 - font.width(sum1 + sum2);
        g.drawString(font, sum1, sx, top + 6, problems > 0 ? skin.windowRed : skin.windowSoft, false);
        g.drawString(font, sum2, sx + font.width(sum1), top + 6, running > 0 ? skin.windowGreen : skin.windowSoft, false);
        // filters: Minecraft buttons, the chosen one lit
        int fx = left + 2;
        for (int i = 0; i < FILTERS.length; i++) {
            int w = font.width(FILTERS[i]) + 16;
            boolean sel = i == filter, over = in(mx, my, fx, top + 33, w, 18);
            McStyle.button(g, font, fx, top + 33, w, 18, FILTERS[i], over, true, sel);
            hits.add(new int[] { fx, top + 33, w, 18, FILTER, i });
            marks.add("filter", fx, top + 33, w, 18);
            fx += w + 2;
        }
        // the control screen (switch machines on and off, power page)
        int cw = font.width("Control") + 16, cx = left + W - 128 - 6 - cw;
        if (cx > fx) {
            McStyle.button(g, font, cx, top + 33, cw, 18, "Control", in(mx, my, cx, top + 33, cw, 18), true, false);
            hits.add(new int[] { cx, top + 33, cw, 18, CONTROL, 0 });
            marks.add("control", cx, top + 33, cw, 18);
            if (in(mx, my, cx, top + 33, cw, 18)) tip(List.of(Component.literal("Control screen"),
                    Component.literal("Switch machines on and off one by one, by type or in groups, and see your power use").withStyle(ChatFormatting.GRAY)));
        }

        // list, on a black display
        int ly = top + 56, lh = h - 60;
        if (scrollToSelected && selected >= 0) {
            scrollToSelected = false;
            int maxScroll = Math.max(0, shown.size() * (ROW + 2) - lh);
            scroll = Math.max(0, Math.min(maxScroll, selected * (ROW + 2) - lh / 3));
        }
        McStyle.display(g, left + 3, ly - 2, LIST_W + 6, lh + 4);
        g.enableScissor(left + 2, ly, left + LIST_W + 4, ly + lh);
        int y = ly - scroll;
        if (shown.isEmpty()) g.drawString(font, all.isEmpty() ? "No multiblocks of your team are loaded." : "Nothing matches.",
                left + 10, ly + 6, MUTED, false);
        for (int i = 0; i < shown.size(); i++, y += ROW + 2) {
            if (y + ROW < ly || y > ly + lh) continue;
            MachineStatus s = shown.get(i);
            boolean over = in(mx, my, left + 6, y, LIST_W - 4, ROW) && my >= ly && my < ly + lh;
            g.fill(left + 6, y, left + 2 + LIST_W, y + ROW, i == selected ? PANEL_HI : over ? skin.rowHover : PANEL);
            g.fill(left + 6, y, left + 8, y + ROW, 0xFF000000 | s.state().color);
            g.renderItem(stack(s.itemId()), left + 11, y + 3);
            int labelW = font.width(s.state().label);
            g.drawString(font, McStyle.fit(font, s.name().getString(), LIST_W - 38 - labelW), left + 30, y + 3, CREAM, false);
            String sub = s.state() == MachineState.RUNNING && s.duration() > 0
                    ? Math.round(s.progressFraction() * 100) + "%  ·  " + StatusDraw.time(s.ticksLeft()) + " left"
                    : s.reason().getString();
            LayoutDraw.small(g, font, McStyle.fit(font, sub, (int) ((LIST_W - 30) / 0.75f)), left + 30, y + 13, s.state().problem ? 0xFFFF9A9A : MUTED, 0.75f);
            g.drawString(font, s.state().label, left + LIST_W - 2 - labelW, y + 3,
                    0xFF000000 | s.state().color, false);
            if (s.state() == MachineState.RUNNING) StatusDraw.bar(g, left + LIST_W - 56, y + 15, 52, 2, s.progressFraction(), s.state().color);
            hits.add(new int[] { left + 6, y, LIST_W - 4, ROW, SELECT, i });
            marks.add("row", left + 6, y, LIST_W - 4, ROW);
            if (over) tip(List.of(s.name(), s.reason().copy().withStyle(ChatFormatting.GRAY),
                    Component.literal(where(s)).withStyle(ChatFormatting.DARK_GRAY),
                    Component.literal("Click: details and point to it" + (remote ? ", shift-click: open it" : "")).withStyle(ChatFormatting.DARK_AQUA)));
        }
        g.disableScissor();
        int content = shown.size() * (ROW + 2);
        if (content > lh) {
            int bar = Math.max(14, lh * lh / content);
            int by = ly + (lh - bar) * scroll / Math.max(1, content - lh);
            McStyle.scrollbar(g, left + LIST_W + 4, by, 4, bar);
        }

        // details
        int dx = left + LIST_W + 10, dw = W - LIST_W - 16;
        McStyle.display(g, dx, ly - 2, dw, lh + 4);
        if (sel() != null) details(g, sel(), dx + 5, ly + 5, dw - 10, mx, my);
        else {
            int ty = ly + 8;
            for (FormattedCharSequence l : font.split(FormattedText.of("Pick a machine on the left to see its recipe, numbers and where it is."), dw - 12)) {
                g.drawString(font, l, dx + 6, ty, MUTED, false);
                ty += 10;
            }
        }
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
        boolean focused = focused(s);
        if (!focused) { // the "What's wrong?" lines below say it in more detail
            for (FormattedCharSequence l : font.split(s.reason(), w)) {
                g.drawString(font, l, x, y, MUTED, false);
                y += 9;
            }
        }
        y += 3;
        if (focused) y = whatsWrong(g, x, y, w, CREAM, MUTED, false) + 3;
        if (!s.inputs().isEmpty() || !s.outputs().isEmpty() || !s.fluidInputs().isEmpty() || !s.fluidOutputs().isEmpty()) {
            List<Component> t = StatusDraw.recipeStrip(g, s, x, y, w, mx, my);
            if (t != null) tip(t);
            y += 20;
        }
        if (s.duration() > 0) {
            StatusDraw.bar(g, x, y, w, 3, s.progressFraction(), s.state().color);
            y += 6;
            line(g, x, y, w, "Time left", StatusDraw.time(s.ticksLeft()));
            y += 10;
        }
        if (s.eut() != 0) {
            g.drawString(font, "Power", x, y, MUTED, false);
            Component e = StatusDraw.eut(s.eut());
            g.drawString(font, e, x + w - font.width(e), y, 0xFFFFFFFF, false);
            y += 10;
        }
        if (s.parallels() > 1) {
            line(g, x, y, w, "Parallels", StatusDraw.num(s.parallels()));
            y += 10;
        }
        if (s.locked() != null) {
            line(g, x, y, w, "Recipe lock", "on");
            y += 10;
        }
        var st = s.stats();
        line(g, x, y, w, "Uptime (10 min)", Math.round(st.uptime * 100) + "%");
        y += 10;
        if (st.itemsPerMinute > 0) {
            line(g, x, y, w, "Items / min", StatusDraw.num(st.itemsPerMinute));
            y += 10;
        }
        if (st.fluidPerMinute > 0) {
            line(g, x, y, w, "Fluid / min", StatusDraw.num(st.fluidPerMinute) + " L");
            y += 10;
        }
        y += 2;
        StatusDraw.graph(g, x, y, w, 14, st.uptimeHistory, s.state() == MachineState.RUNNING ? 0x55FF55 : 0x6EE0F6);
        if (in(mx, my, x, y, w, 14)) tip(List.of(Component.literal("Time running, by minute (oldest left)")));
        y += 18;
        LayoutDraw.small(g, font, where(s), x, y, MUTED, 0.75f);
        y += 10;
        // actions
        int bw = (w - 8) / 3;
        button(g, mx, my, x, y, bw, 16, "Find", POINT, true, false);
        button(g, mx, my, x + bw + 4, y, bw, 16, "Open", OPEN, remote, false);
        button(g, mx, my, x + 2 * (bw + 4), y, bw, 16, s.locked() != null ? "Unlock" : "Lock", LOCK, true, false);
        hoverTips(mx, my, x, y, bw);
    }

    /** the "What's wrong?" lines of the focused machine; returns the y under them */
    private int whatsWrong(GuiGraphics g, int x, int y, int w, int light, int dim, boolean caps) {
        g.drawString(font, caps ? "> WHAT'S WRONG?" : "What's wrong?", x, y, light, false);
        y += 11;
        for (String line : focus.lines()) {
            if (line.length() < 2) continue;
            char k = line.charAt(0);
            String mark = k == 'E' ? (caps ? "X " : "✖ ") : k == 'W' ? "! " : k == 'O' ? (caps ? "+ " : "✔ ") : (caps ? "- " : "• ");
            int c = k == 'E' ? 0xFFFF5555 : k == 'W' ? 0xFFFFAA00 : k == 'O' ? 0xFF55FF55 : dim;
            int mw = font.width(mark);
            g.drawString(font, mark, x, y, c, false);
            String text = caps ? LayoutDraw.caps(line.substring(2)) : line.substring(2);
            for (FormattedCharSequence l : font.split(FormattedText.of(text), w - mw)) {
                g.drawString(font, l, x + mw, y, k == 'I' ? dim : light, false);
                y += 9;
            }
            y += 2;
        }
        return y;
    }

    private void hoverTips(int mx, int my, int x, int y, int bw) {
        if (in(mx, my, x + bw + 4, y, bw, 16) && !remote)
            tip(List.of(Component.literal("Opening a machine from here needs the Remote Access upgrade on the Configurator.")));
        if (in(mx, my, x + 2 * (bw + 4), y, bw, 16))
            tip(List.of(Component.literal("Recipe lock: only the recipe it runs (or ran last) runs, and the recipe search is skipped."),
                    Component.literal("From afar it needs the Remote Access upgrade (or stand within 48 blocks).").withStyle(ChatFormatting.GRAY)));
    }

    private void line(GuiGraphics g, int x, int y, int w, String label, String value) {
        g.drawString(font, label, x, y, MUTED, false);
        g.drawString(font, value, x + w - font.width(value), y, CREAM, false);
    }

    private void button(GuiGraphics g, int mx, int my, int x, int y, int w, int hh, String label, int kind, boolean enabled, boolean primary) {
        boolean over = in(mx, my, x, y, w, hh);
        skin.button(g, font, x, y, w, hh, label, over, enabled, primary);
        hits.add(new int[] { x, y, w, hh, kind, 0 });
        marks.add(kind == POINT ? "point" : kind == OPEN ? "open" : kind == CONTROL ? "control" : "lock", x, y, w, hh);
    }

    // ================================================================== Apex Night

    private void renderNight(GuiGraphics g, int mx, int my) {
        skin.window(g, left - 4, top - 4, W + 8, h + 8);
        g.renderItem(stack("gtapexadditions:structure_upgrader"), left + 4, top + 5);
        g.drawString(font, "MACHINE OVERVIEW", left + 24, top + 4, skin.heading, false);
        String sub = all.size() + (all.size() == 1 ? " multiblock" : " multiblocks") + (remote ? "  ·  Remote Access" : "");
        g.drawString(font, sub, left + 24, top + 15, skin.dim, false);
        // pills: counts by kind, a click filters to them (again = all)
        int running = count(s -> s.state() == MachineState.RUNNING), problems = count(s -> s.state().problem);
        int waiting = all.size() - running - problems;
        int px = left + 30 + Math.max(font.width("MACHINE OVERVIEW"), font.width(sub));
        int[][] pills = { { running, 2, 0xFF5BE38A }, { waiting, 3, 0xFFF2B441 }, { problems, 1, 0xFFFF6174 } };
        String[] words = { " running", " idle", problems == 1 ? " problem" : " problems" };
        for (int i = 0; i < 3; i++) {
            String t = pills[i][0] + words[i];
            int w = font.width(t) + 8;
            boolean on = filter == pills[i][1], over = in(mx, my, px, top + 8, w, 12);
            g.fill(px, top + 8, px + w, top + 20, pills[i][2]);
            if (on || over) LayoutDraw.outline(g, px - 1, top + 7, w + 2, 14, on ? 0xFFFFFFFF : 0x80FFFFFF);
            g.drawString(font, t, px + 4, top + 10, 0xFF10121A, false);
            hits.add(new int[] { px, top + 8, w, 12, PILL, pills[i][1] });
            marks.add("pill", px, top + 8, w, 12);
            if (over) tip(List.of(Component.literal(on ? "Click to show every machine" : "Click to show only these")));
            px += w + 4;
        }
        // search field
        LayoutDraw.rounded(g, left + W - 122, top + 7, 116, 16, 0xFF0A0C12, search.isFocused() ? 0xFFF2B441 : 0xFF2A3150);

        int bodyY = top + 30, bodyB = top + h - 4;
        int dw = 152, dx = left + W - dw - 2;
        int gx = left + 2, gw = dx - 6 - gx;
        int cols = 2, cw = (gw - 4) / cols, ch = 48;
        if (scrollToSelected && selected >= 0) {
            scrollToSelected = false;
            int row = selected / cols, view = bodyB - bodyY;
            int maxScroll = Math.max(0, ((shown.size() + cols - 1) / cols) * (ch + 4) - view);
            scroll = Math.max(0, Math.min(maxScroll, row * (ch + 4) - view / 3));
        }
        g.enableScissor(gx, bodyY, gx + gw, bodyB);
        if (shown.isEmpty()) g.drawString(font, all.isEmpty() ? "No multiblocks of your team are loaded." : "Nothing matches.", gx + 6, bodyY + 6, skin.dim, false);
        for (int i = 0; i < shown.size(); i++) {
            int x = gx + (i % cols) * (cw + 4), y = bodyY - scroll + (i / cols) * (ch + 4);
            if (y + ch < bodyY || y > bodyB) continue;
            MachineStatus s = shown.get(i);
            boolean over = in(mx, my, x, y, cw, ch) && my >= bodyY && my < bodyB, isSel = i == selected;
            int c = LayoutDraw.color(GuiStyle.APEX_NIGHT, s.state());
            LayoutDraw.rounded(g, x, y, cw, ch, over ? skin.rowHover : skin.row, isSel ? 0xFFF2B441 : 0xFF2A3150);
            g.fill(x + 1, y, x + cw - 1, y + 2, c);
            g.renderItem(stack(s.itemId()), x + 4, y + 6);
            g.drawString(font, McStyle.fit(font, s.name().getString(), cw - 28), x + 24, y + 5, skin.light, false);
            g.drawString(font, LayoutDraw.caps(LayoutDraw.word(s.state())), x + 24, y + 15, c, false);
            boolean run = s.state() == MachineState.RUNNING && s.duration() > 0;
            g.drawString(font, McStyle.fit(font, LayoutDraw.line(s), cw - 10), x + 5, y + 27, run ? skin.light : s.state().problem ? 0xFFFFB0BA : skin.dim, false);
            if (run) {
                String pc = Math.round(s.progressFraction() * 100) + "%";
                LayoutDraw.gradientBar(g, x + 5, y + 39, cw - 14 - font.width(pc), 3, s.progressFraction());
                g.drawString(font, pc, x + cw - 4 - font.width(pc), y + 37, skin.accent, false);
            } else g.drawString(font, LayoutDraw.distance(s) + (LayoutDraw.meters(s) != null ? " away" : ""), x + 5, y + 37, 0xFF5E6684, false);
            hits.add(new int[] { x, y, cw, ch, SELECT, i });
            marks.add("card", x, y, cw, ch);
            if (over) tip(List.of(s.name(), s.reason().copy().withStyle(ChatFormatting.GRAY),
                    Component.literal(where(s)).withStyle(ChatFormatting.DARK_GRAY),
                    Component.literal("Click: details" + (remote ? ", shift-click: open it" : "")).withStyle(ChatFormatting.DARK_AQUA)));
        }
        g.disableScissor();
        int rows = (shown.size() + cols - 1) / cols, content = rows * (ch + 4), view = bodyB - bodyY;
        if (content > view) {
            int bar = Math.max(14, view * view / content);
            skin.scrollbar(g, gx + gw + 1, bodyY + (view - bar) * scroll / Math.max(1, content - view), 2, bar);
        }

        // details
        LayoutDraw.rounded(g, dx, bodyY, dw, bodyB - bodyY, 0xFF12151F, 0xFF2A3150);
        MachineStatus s = sel();
        int x = dx + 7, w = dw - 14, y = bodyY + 6;
        bodyB -= 19; // room for the Control button
        button(g, mx, my, x, bodyB + 1, w, 15, "Control", CONTROL, true, false);
        if (s == null) {
            for (FormattedCharSequence l : font.split(FormattedText.of("Pick a machine to see what it makes, its last ten minutes and where it is."), w)) {
                g.drawString(font, l, x, y, skin.dim, false);
                y += 10;
            }
            return;
        }
        int by = bodyB - 40;
        g.enableScissor(dx, bodyY, dx + dw, by - 2); // a long answer never runs under the buttons
        LayoutDraw.item(g, stack(s.itemId()), x, y, 2f);
        int ny = y;
        for (FormattedCharSequence l : font.split(LayoutDraw.bold(s.name().getString()), w - 36)) {
            if (ny > y + 18) break;
            g.drawString(font, l, x + 36, ny, skin.light, false);
            ny += 9;
        }
        int c = LayoutDraw.color(GuiStyle.APEX_NIGHT, s.state());
        String state = LayoutDraw.caps(s.state().label);
        boolean wide = font.width(state) + 6 > w - 36; // too long to sit next to the icon: a row of its own
        LayoutDraw.chip(g, font, wide ? x : x + 36, wide ? y + 36 : Math.max(ny + 1, y + 21), state, 0xFF10121A, c);
        y += wide ? 51 : 38;
        if (focused(s)) y = whatsWrong(g, x, y, w, skin.light, skin.dim, false) + 2;
        else {
            g.drawString(font, McStyle.fit(font, LayoutDraw.line(s), w), x, y, skin.light, false);
            y += 11;
        }
        if (s.duration() > 0) {
            LayoutDraw.gradientBar(g, x, y, w, 3, s.progressFraction());
            y += 7;
        }
        g.drawString(font, "LAST 10 MINUTES", x, y, skin.dim, false);
        y += 11;
        LayoutDraw.minuteBars(g, x, y, w, 20, s.stats().uptimeHistory, 0xFF9D7BFF, 0xFFF2B441, 0xFF181C2A);
        if (in(mx, my, x, y, w, 20)) tip(List.of(Component.literal("Time running, by minute (oldest left)")));
        y += 25;
        List<String[]> facts = new ArrayList<>();
        facts.add(new String[] { "Power", s.eut() != 0 ? StatusDraw.num(Math.abs(s.eut())) + " EU/t" : "-" });
        facts.add(new String[] { "Uptime", Math.round(s.stats().uptime * 100) + "%" });
        facts.add(new String[] { "Made", StatusDraw.num(LayoutDraw.made(s)) + " items" });
        facts.add(new String[] { "Distance", LayoutDraw.distance(s) });
        if (s.parallels() > 1) facts.add(new String[] { "Parallels", StatusDraw.num(s.parallels()) });
        if (s.locked() != null) facts.add(new String[] { "Recipe lock", "on" });
        for (String[] kv : facts) {
            if (y + 9 > by - 2) break;
            kvNight(g, x, y, w, kv[0], kv[1]);
            y += 10;
        }
        g.disableScissor();
        button(g, mx, my, x, by, w, 16, "Point to it", POINT, true, true);
        int bw = (w - 4) / 2;
        button(g, mx, my, x, by + 19, bw, 15, "Open", OPEN, remote, false);
        button(g, mx, my, x + bw + 4, by + 19, bw, 15, s.locked() != null ? "Unlock" : "Lock", LOCK, true, false);
        if (in(mx, my, x, by + 19, bw, 15) && !remote)
            tip(List.of(Component.literal("Opening a machine from here needs the Remote Access upgrade on the Configurator.")));
        if (in(mx, my, x + bw + 4, by + 19, bw, 15))
            tip(List.of(Component.literal("Recipe lock: only the recipe it runs (or ran last) runs, and the recipe search is skipped."),
                    Component.literal("From afar it needs the Remote Access upgrade (or stand within 48 blocks).").withStyle(ChatFormatting.GRAY)));
    }

    private void kvNight(GuiGraphics g, int x, int y, int w, String k, String v) {
        g.drawString(font, k, x, y, skin.dim, false);
        String t = McStyle.fit(font, v, w - font.width(k) - 6);
        g.drawString(font, t, x + w - font.width(t), y, skin.light, false);
    }

    // ================================================================== Phosphor Terminal

    private static final int P_ON = 0xFF46FF7A, P_DIM = 0xFF1E9E46, P_DARK = 0xFF0C3D1C, P_AMBER = 0xFFFFB000;

    private void renderPhosphor(GuiGraphics g, int mx, int my) {
        skin.window(g, left - 4, top - 4, W + 8, h + 8);
        String title = "MACHINES.LOG";
        g.fill(left + 6, top - 6, left + 14 + font.width(title), top - 1, 0xFF030A05);
        g.drawString(font, title, left + 10, top - 8, P_ON, false);
        int problems = count(s -> s.state().problem);
        String head = "> SCAN COMPLETE. " + all.size() + (all.size() == 1 ? " MULTIBLOCK. " : " MULTIBLOCKS. ") + problems + " NEED"
                + (problems == 1 ? "S" : "") + " ATTENTION." + (remote ? " REMOTE ACCESS." : "");
        g.drawString(font, McStyle.fit(font, head, W - 12), left + 6, top + 4, P_ON, false);
        int lw = (int) (W * 0.64), colS = lw - 100, colD = lw - 36;
        int ly = top + 17;
        g.drawString(font, "ID", left + 6, ly, P_DIM, false);
        g.drawString(font, "MACHINE", left + 24, ly, P_DIM, false);
        g.drawString(font, "STATE", left + colS, ly, P_DIM, false);
        g.drawString(font, "DIST", left + colD, ly, P_DIM, false);
        g.fill(left + 4, top + 27, left + W - 4, top + 28, P_DARK);
        int footY = top + h - 28;
        g.fill(left + lw + 4, top + 29, left + lw + 5, footY - 2, P_DARK);
        int bodyY = top + 30, bodyB = footY - 2, rowH = 24;
        if (scrollToSelected && selected >= 0) {
            scrollToSelected = false;
            int view = bodyB - bodyY;
            int maxScroll = Math.max(0, shown.size() * rowH - view);
            if (selected * rowH < scroll) scroll = selected * rowH;
            else if ((selected + 1) * rowH > scroll + view) scroll = (selected + 1) * rowH - view;
            scroll = Math.max(0, Math.min(maxScroll, scroll));
        }
        g.enableScissor(left, bodyY, left + lw + 3, bodyB);
        if (shown.isEmpty()) g.drawString(font, all.isEmpty() ? "> NO MULTIBLOCKS OF YOUR TEAM ARE LOADED." : "> NOTHING MATCHES.", left + 6, bodyY + 4, P_DIM, false);
        for (int i = 0; i < shown.size(); i++) {
            int y = bodyY - scroll + i * rowH;
            if (y + rowH < bodyY || y > bodyB) continue;
            MachineStatus s = shown.get(i);
            boolean isSel = i == selected, over = in(mx, my, left + 2, y, lw, rowH) && my >= bodyY && my < bodyB;
            if (isSel) g.fill(left + 2, y, left + lw + 2, y + rowH - 1, 0xFF0B2414);
            else if (over) g.fill(left + 2, y, left + lw + 2, y + rowH - 1, 0xFF06140A);
            int c = LayoutDraw.color(GuiStyle.PHOSPHOR, s.state());
            g.drawString(font, String.format("%02d", i + 1), left + 6, y + 2, P_DIM, false);
            g.drawString(font, McStyle.fit(font, LayoutDraw.caps(s.name().getString()), colS - 30), left + 24, y + 2, P_ON, false);
            g.drawString(font, LayoutDraw.caps(LayoutDraw.word(s.state())), left + colS, y + 2, c, false);
            g.drawString(font, McStyle.fit(font, LayoutDraw.caps(LayoutDraw.distance(s)), lw - colD), left + colD, y + 2, P_DIM, false);
            boolean run = s.state() == MachineState.RUNNING && s.duration() > 0;
            g.drawString(font, McStyle.fit(font, LayoutDraw.caps(LayoutDraw.line(s)), colS - 42), left + 34, y + 12, s.state().problem ? 0xFFFF8080 : P_DIM, false);
            if (run) LayoutDraw.asciiBar(g, font, left + colS, y + 12, 14, s.progressFraction(), P_ON, P_DARK);
            hits.add(new int[] { left + 2, y, lw, rowH, SELECT, i });
            marks.add("row", left + 2, y, lw, rowH);
        }
        g.disableScissor();
        int content = shown.size() * rowH, view = bodyB - bodyY;
        if (content > view) {
            int bar = Math.max(14, view * view / content);
            skin.scrollbar(g, left + lw + 1, bodyY + (view - bar) * scroll / Math.max(1, content - view), 2, bar);
        }

        // the selected machine
        int x = left + lw + 10, w = W - lw - 16, y = bodyY + 2;
        MachineStatus s = sel();
        if (s == null) {
            g.drawString(font, "SELECTED: --", x, y, P_ON, false);
            y += 14;
            for (FormattedCharSequence l : font.split(FormattedText.of("USE THE ARROW KEYS OR 1-9 TO PICK A MACHINE."), w)) {
                g.drawString(font, l, x, y, P_DIM, false);
                y += 10;
            }
        } else {
            g.drawString(font, String.format("SELECTED: %02d", selected + 1), x, y, P_ON, false);
            y += 14;
            for (FormattedCharSequence l : font.split(FormattedText.of(LayoutDraw.caps(s.name().getString())), w)) {
                g.drawString(font, l, x, y, P_ON, false);
                y += 10;
            }
            y += 6;
            int col = 50;
            LayoutDraw.leader(g, font, x, y, col, "STATE", McStyle.fit(font, LayoutDraw.caps(s.state().label), w - col), P_DIM, LayoutDraw.color(GuiStyle.PHOSPHOR, s.state()));
            y += 10;
            LayoutDraw.leader(g, font, x, y, col, "POWER", s.eut() != 0 ? StatusDraw.num(Math.abs(s.eut())) + " EU/T" : "-", P_DIM, P_ON);
            y += 10;
            LayoutDraw.leader(g, font, x, y, col, "UPTIME", Math.round(s.stats().uptime * 100) + "%", P_DIM, P_ON);
            y += 10;
            LayoutDraw.leader(g, font, x, y, col, "MADE", StatusDraw.num(LayoutDraw.made(s)) + " ITEMS", P_DIM, P_ON);
            y += 10;
            if (s.duration() > 0) {
                LayoutDraw.leader(g, font, x, y, col, "LEFT", LayoutDraw.caps(StatusDraw.time(s.ticksLeft())), P_DIM, P_ON);
                y += 10;
            }
            if (s.parallels() > 1) {
                LayoutDraw.leader(g, font, x, y, col, "PAR", StatusDraw.num(s.parallels()), P_DIM, P_ON);
                y += 10;
            }
            LayoutDraw.leader(g, font, x, y, col, "LOCK", s.locked() != null ? "ON" : "OFF", P_DIM, s.locked() != null ? P_AMBER : P_DIM);
            y += 10;
            LayoutDraw.leader(g, font, x, y, col, "AT", s.pos().getX() + "," + s.pos().getY() + "," + s.pos().getZ(), P_DIM, P_ON);
            y += 10;
            LayoutDraw.leader(g, font, x, y, col, "DIM", LayoutDraw.caps(s.dimension().getPath().replace('_', ' ')), P_DIM, P_ON);
            y += 13;
            g.drawString(font, "LAST 10 MIN", x, y, P_DIM, false);
            LayoutDraw.minuteBars(g, x + 62, y - 1, w - 62, 9, s.stats().uptimeHistory, P_ON, P_AMBER, P_DARK);
            y += 14;
            if (focused(s) && y < footY - 20) {
                g.enableScissor(x - 2, y, x + w + 2, footY - 3);
                whatsWrong(g, x, y, w, P_ON, P_DIM, true);
                g.disableScissor();
            }
        }

        // footer: hotkeys (also clickable) and the prompt
        g.fill(left + 4, footY, left + W - 4, footY + 1, P_DARK);
        int fx = left + 6, fy = footY + 4;
        fx = hotkey(g, mx, my, fx, fy, "[P] POINT", POINT, s != null);
        fx = hotkey(g, mx, my, fx, fy, "[O] OPEN", OPEN, s != null && remote);
        fx = hotkey(g, mx, my, fx, fy, s != null && s.locked() != null ? "[L] UNLOCK" : "[L] LOCK", LOCK, s != null);
        fx = hotkey(g, mx, my, fx, fy, "[TAB] " + LayoutDraw.caps(FILTERS[filter]), FILTER, true);
        fx = hotkey(g, mx, my, fx, fy, "[/] FIND", SEARCH, true);
        hotkey(g, mx, my, fx, fy, "[C] CONTROL", CONTROL, true);
        g.drawString(font, ">", left + 6, top + h - 13, P_ON, false);
        if (!search.isFocused() && search.getValue().isEmpty() && (System.currentTimeMillis() / 500) % 2 == 0)
            g.drawString(font, "_", left + 18, top + h - 13, P_ON, false);
        if (in(mx, my, left + 6, footY + 2, W - 12, 12) && tooltip == null)
            tip(List.of(Component.literal("Keys: arrows or 1-9 pick a machine, P point, O open (Remote Access), L lock / unlock, C control,"),
                    Component.literal("Tab next filter, / type to find (Enter or Esc to stop typing)").withStyle(ChatFormatting.GRAY)));
    }

    private int hotkey(GuiGraphics g, int mx, int my, int x, int y, String text, int kind, boolean enabled) {
        int w = font.width(text);
        boolean over = in(mx, my, x - 1, y - 1, w + 2, 10) && enabled;
        if (over) g.fill(x - 1, y - 1, x + w + 1, y + 9, P_ON);
        g.drawString(font, text, x, y, over ? 0xFF030A05 : enabled ? P_ON : P_DARK, false);
        hits.add(new int[] { x - 1, y - 1, w + 2, 10, kind, -1 });
        marks.add("key", x - 1, y - 1, w + 2, 10);
        return x + w + 12;
    }

    // ================================================================== Blueprint

    private static final int B_LINE = 0xFF63BCE8, B_TEXT = 0xFFE4F5FF, B_SOFT = 0xFF86B3D6, B_GOLD = 0xFFFFC14D, B_FILL = 0xFF0C2340;

    private void renderBlueprint(GuiGraphics g, int mx, int my) {
        skin.window(g, left - 4, top - 4, W + 8, h + 8);
        g.drawString(font, LayoutDraw.bold("SITE PLAN  -  " + all.size() + (all.size() == 1 ? " MULTIBLOCK" : " MULTIBLOCKS")), left + 8, top + 7, B_TEXT, false);
        LayoutDraw.outline(g, left + W - 128, top + 5, 120, 14, search.isFocused() ? B_GOLD : B_LINE);

        int mapX = left + 8, mapY = top + 28, mapW = (int) (W * 0.5), mapH = (int) ((h - 36) * 0.5);
        int listX = mapX + mapW + 8, listW = left + W - 8 - listX;
        // the map: the team's machines where they stand around the player (north up)
        LayoutDraw.labelBox(g, font, mapX, mapY, mapW, mapH, "MAP", B_LINE, B_SOFT, 0);
        map(g, mx, my, mapX, mapY, mapW, mapH);

        // the numbered list
        String filt = filter == 0 ? "MACHINES" : "MACHINES - " + LayoutDraw.caps(FILTERS[filter]);
        LayoutDraw.labelBox(g, font, listX, mapY, listW, mapH, filt, B_LINE, B_SOFT, 0);
        int rowH = 14, ly = mapY + 4, lb = mapY + mapH - 2;
        if (scrollToSelected && selected >= 0) {
            scrollToSelected = false;
            int view = lb - ly;
            if (selected * rowH < listScroll) listScroll = selected * rowH;
            else if ((selected + 1) * rowH > listScroll + view) listScroll = (selected + 1) * rowH - view;
        }
        g.enableScissor(listX + 1, ly, listX + listW - 1, lb);
        if (shown.isEmpty()) g.drawString(font, all.isEmpty() ? "NO MULTIBLOCKS LOADED" : "NOTHING MATCHES", listX + 6, ly + 3, B_SOFT, false);
        for (int i = 0; i < shown.size(); i++) {
            int y = ly - listScroll + i * rowH;
            if (y + rowH < ly || y > lb) continue;
            MachineStatus s = shown.get(i);
            boolean isSel = i == selected, over = in(mx, my, listX + 2, y, listW - 4, rowH) && my >= ly && my < lb;
            if (isSel) g.fill(listX + 2, y, listX + listW - 2, y + rowH, 0xFF1A4470);
            else if (over) g.fill(listX + 2, y, listX + listW - 2, y + rowH, 0xFF12355E);
            String word = LayoutDraw.caps(LayoutDraw.word(s.state()));
            g.drawString(font, Integer.toString(i + 1), listX + 6, y + 3, B_SOFT, false);
            g.drawString(font, McStyle.fit(font, LayoutDraw.caps(s.name().getString()), listW - 30 - font.width(word)), listX + 18, y + 3, B_TEXT, false);
            g.drawString(font, word, listX + listW - 6 - font.width(word), y + 3, LayoutDraw.color(GuiStyle.BLUEPRINT, s.state()), false);
            hits.add(new int[] { listX + 2, y, listW - 4, rowH, SELECT, i });
            marks.add("row", listX + 2, y, listW - 4, rowH);
        }
        g.disableScissor();

        // detail box, buttons, title block
        int dy = mapY + mapH + 12, dw = (int) (W * 0.62), dh = top + h - 8 - dy;
        MachineStatus s = sel();
        LayoutDraw.labelBox(g, font, mapX, dy, dw, dh, s == null ? "DETAIL" : String.format("DETAIL / %02d", selected + 1), B_LINE, B_SOFT, 0);
        int x = mapX + 8, w = dw - 16, y = dy + 8;
        if (s == null) g.drawString(font, "PICK A MACHINE ON THE MAP OR IN THE LIST", x, y, B_SOFT, false);
        else {
            LayoutDraw.item(g, stack(s.itemId()), x, y, 2f);
            g.drawString(font, McStyle.fit(font, LayoutDraw.caps(s.name().getString()), w - 40), x + 38, y + 1, B_TEXT, false);
            int c = LayoutDraw.color(GuiStyle.BLUEPRINT, s.state());
            String r = LayoutDraw.recipe(s);
            String st = LayoutDraw.caps(s.state().label) + (s.state() == MachineState.RUNNING && !r.isEmpty() ? " - " + LayoutDraw.caps(r) : "");
            g.drawString(font, McStyle.fit(font, st, w - 40), x + 38, y + 12, c, false);
            if (s.duration() > 0) LayoutDraw.draftBar(g, x + 38, y + 25, w - 40, s.progressFraction(), B_LINE, B_GOLD);
            else g.drawString(font, McStyle.fit(font, LayoutDraw.caps(s.reason().getString()), w - 40), x + 38, y + 23, B_SOFT, false);
            y += 38;
            int half = w / 2;
            kvBlue(g, x, y, "POWER", s.eut() != 0 ? StatusDraw.num(Math.abs(s.eut())) + " EU/T" : "-");
            kvBlue(g, x + half, y, "UPTIME", Math.round(s.stats().uptime * 100) + "%");
            kvBlue(g, x, y + 11, "MADE", StatusDraw.num(LayoutDraw.made(s)));
            kvBlue(g, x + half, y + 11, "DIST", LayoutDraw.caps(LayoutDraw.distance(s)));
            y += 24;
            if (focused(s) && y < dy + dh - 10) {
                g.enableScissor(x - 2, y, x + w + 2, dy + dh - 2);
                whatsWrong(g, x, y, w, B_TEXT, B_SOFT, true);
                g.disableScissor();
            }
        }
        int bx = mapX + dw + 8, bw = left + W - 8 - bx;
        button(g, mx, my, bx, dy, bw, 15, "Point to it", POINT, s != null, s != null);
        button(g, mx, my, bx, dy + 19, bw, 15, "Open machine", OPEN, s != null && remote, false);
        button(g, mx, my, bx, dy + 38, bw, 15, s != null && s.locked() != null ? "Unlock recipe" : "Lock recipe", LOCK, s != null, false);
        button(g, mx, my, bx, dy + 57, bw, 15, "Control", CONTROL, true, false);
        if (in(mx, my, bx, dy + 19, bw, 15) && !remote)
            tip(List.of(Component.literal("Opening a machine from here needs the Remote Access upgrade on the Configurator.")));
        titleBlock(g, mx, my, left + W - 8, top + h - 8, "MACHINE OVERVIEW", filter + 1, FILTERS.length);
    }

    private void kvBlue(GuiGraphics g, int x, int y, String k, String v) {
        g.drawString(font, k, x, y, B_SOFT, false);
        g.drawString(font, v, x + 46, y, B_TEXT, false);
    }

    /** the drawing's title block in the bottom right corner; a click turns to the next sheet (= filter) */
    private void titleBlock(GuiGraphics g, int mx, int my, int right, int bottom, String name, int sheet, int sheets) {
        int w = 172, hh = 26, x = right - w, y = bottom - hh, split = x + w - 46;
        boolean over = in(mx, my, x, y, w, hh);
        g.fill(x, y, x + w, y + hh, over ? 0xFF12355E : B_FILL);
        LayoutDraw.outline(g, x, y, w, hh, B_LINE);
        g.fill(x, y + 13, x + w, y + 14, B_LINE);
        g.fill(split, y, split + 1, y + hh, B_LINE);
        g.drawString(font, name, x + 4, y + 3, B_TEXT, false);
        g.drawString(font, "APEX ASCENSION", x + 4, y + 16, B_SOFT, false);
        g.drawString(font, "SHEET", split + 4, y + 3, B_SOFT, false);
        g.drawString(font, sheet + " / " + sheets, split + 4, y + 16, B_TEXT, false);
        hits.add(new int[] { x, y, w, hh, SHEET, 0 });
        marks.add("sheet", x, y, w, hh);
        if (over) {
            List<Component> l = new ArrayList<>();
            l.add(Component.literal("Sheets: one per filter. Click (or Tab) for the next."));
            for (int i = 0; i < FILTERS.length; i++)
                l.add(Component.literal((i + 1) + " / " + FILTERS.length + "  " + FILTERS[i]).withStyle(i == filter ? ChatFormatting.AQUA : ChatFormatting.GRAY));
            tip(l);
        }
    }

    /** the site plan: YOU in the middle, every machine of this dimension at its real offset (north up) */
    private void map(GuiGraphics g, int mx, int my, int mapX, int mapY, int mapW, int mapH) {
        var mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        double px = mc.player.getX(), pz = mc.player.getZ();
        ResourceLocation dim = mc.level.dimension().location();
        int cx = mapX + mapW / 2, cy = mapY + mapH / 2;
        // each axis has its own reach, so a row of machines along x uses the map's full width
        double reachX = 16, reachZ = 16;
        int other = 0;
        for (MachineStatus s : shown) {
            if (!s.dimension().equals(dim)) {
                other++;
                continue;
            }
            reachX = Math.max(reachX, Math.abs(s.pos().getX() + 0.5 - px));
            reachZ = Math.max(reachZ, Math.abs(s.pos().getZ() + 0.5 - pz));
        }
        double scale = Math.min(4, Math.min((mapW / 2.0 - 16) / reachX, (mapH / 2.0 - 16) / reachZ));
        g.enableScissor(mapX + 1, mapY + 1, mapX + mapW - 1, mapY + mapH - 1);
        // north and the scale bar
        g.drawString(font, "N", mapX + 6, mapY + 5, B_SOFT, false);
        g.fill(mapX + 8, mapY + 14, mapX + 9, mapY + 22, B_SOFT);
        int meters = niceMeters(30 / scale);
        int len = (int) Math.round(meters * scale);
        int sx = mapX + mapW - 8 - len, sy = mapY + mapH - 8;
        g.fill(sx, sy, sx + len, sy + 1, B_SOFT);
        g.fill(sx, sy - 2, sx + 1, sy + 3, B_SOFT);
        g.fill(sx + len - 1, sy - 2, sx + len, sy + 3, B_SOFT);
        LayoutDraw.small(g, font, meters + " M", sx, sy - 9, B_SOFT, 0.75f);
        if (other > 0) LayoutDraw.small(g, font, "+" + other + " IN OTHER WORLDS", mapX + 6, mapY + mapH - 9, B_SOFT, 0.75f);
        // you, with your facing
        g.fill(cx - 2, cy - 2, cx + 2, cy + 2, B_GOLD);
        double yaw = Math.toRadians(mc.player.getYRot());
        int fx = cx + (int) Math.round(-Math.sin(yaw) * 7), fz = cy + (int) Math.round(Math.cos(yaw) * 7);
        g.fill(fx - 1, fz - 1, fx + 1, fz + 1, B_GOLD);
        marks.add("you", cx - 2, cy - 2, 4, 4);
        // markers: drawn in list order, the selected one last (on top)
        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < shown.size(); i++) if (i != selected) order.add(i);
        if (selected >= 0) order.add(selected);
        int hovered = -1;
        int[][] rects = new int[shown.size()][];
        for (int i : order) {
            MachineStatus s = shown.get(i);
            if (!s.dimension().equals(dim)) continue;
            int x = cx + (int) Math.round((s.pos().getX() + 0.5 - px) * scale) - 9;
            int y = cy + (int) Math.round((s.pos().getZ() + 0.5 - pz) * scale) - 9;
            x = Math.max(mapX + 2, Math.min(mapX + mapW - 30, x));
            y = Math.max(mapY + 2, Math.min(mapY + mapH - 20, y));
            int c = LayoutDraw.color(GuiStyle.BLUEPRINT, s.state());
            g.fill(x, y, x + 18, y + 18, B_FILL);
            LayoutDraw.outline(g, x, y, 18, 18, c);
            if (i == selected) LayoutDraw.outline(g, x - 1, y - 1, 20, 20, B_GOLD);
            g.renderItem(stack(s.itemId()), x + 1, y + 1);
            // the number as a small tag on the marker's top-right corner (stays inside its own box)
            String num = Integer.toString(i + 1);
            int tw = (int) Math.ceil(font.width(num) * 0.75f) + 3;
            g.pose().pushPose();
            g.pose().translate(0, 0, 200);
            g.fill(x + 18 - tw, y - 3, x + 19, y + 5, B_FILL);
            LayoutDraw.outline(g, x + 18 - tw, y - 3, tw + 1, 8, c);
            LayoutDraw.small(g, font, num, x + 20 - tw, y - 1, c, 0.75f);
            g.pose().popPose();
            rects[i] = new int[] { x, y, 18, 18 };
            if (in(mx, my, x, y, 18, 18) && in(mx, my, mapX, mapY, mapW, mapH)) hovered = i;
        }
        // "YOU" on the first spot around the dot that no marker (or its number tag) covers; with none free it goes on a
        // filled box under the markers' number tags, so a number is never hidden
        int yw = font.width("YOU");
        int[][] spots = { { cx + 5, cy - 4 }, { cx - 5 - yw, cy - 4 }, { cx - yw / 2, cy + 5 }, { cx - yw / 2, cy - 13 },
                { cx + 5, cy + 5 }, { cx - 5 - yw, cy + 5 }, { cx + 5, cy - 13 }, { cx - 5 - yw, cy - 13 },
                { cx + 14, cy - 4 }, { cx - 14 - yw, cy - 4 }, { cx - yw / 2, cy + 14 }, { cx - yw / 2, cy - 22 } };
        int[] spot = null;
        for (int[] sp : spots) {
            if (sp[0] < mapX + 2 || sp[0] + yw > mapX + mapW - 2 || sp[1] < mapY + 2 || sp[1] + 9 > mapY + mapH - 2) continue;
            boolean free = true;
            for (int[] r : rects) if (r != null && sp[0] < r[0] + r[2] + 2 && sp[0] + yw > r[0] - 1 && sp[1] < r[1] + r[3] + 2 && sp[1] + 9 > r[1] - 4) free = false;
            if (free) { spot = sp; break; }
        }
        g.pose().pushPose();
        if (spot == null) {
            spot = spots[0];
            g.pose().translate(0, 0, 190);
            g.fill(spot[0] - 1, spot[1] - 1, spot[0] + yw + 1, spot[1] + 9, B_FILL);
        } else {
            g.pose().translate(0, 0, 210);
        }
        g.drawString(font, "YOU", spot[0], spot[1], B_GOLD, false);
        marks.add("you_label", spot[0], spot[1], yw, 8);
        g.pose().popPose();
        g.disableScissor();
        // hits: the top-most (last drawn) first
        for (int k = order.size() - 1; k >= 0; k--) {
            int i = order.get(k);
            if (rects[i] == null) continue;
            hits.add(new int[] { rects[i][0], rects[i][1], 18, 18, SELECT, i });
        }
        for (int i = 0; i < shown.size(); i++) if (rects[i] != null) {
            marks.add("marker", rects[i][0], rects[i][1], 18, 18);
            marks.add("marker#" + (i + 1), rects[i][0], rects[i][1], 18, 18);
        }
        if (hovered >= 0) {
            MachineStatus s = shown.get(hovered);
            tip(List.of(Component.literal((hovered + 1) + "  ").append(s.name()), s.reason().copy().withStyle(ChatFormatting.GRAY),
                    Component.literal(where(s)).withStyle(ChatFormatting.DARK_GRAY), Component.literal("Click to pick it").withStyle(ChatFormatting.DARK_AQUA)));
        }
    }

    /** a round scale-bar length near the wanted metres */
    private static int niceMeters(double want) {
        int[] steps = { 1, 2, 5, 10, 16, 20, 25, 32, 50, 64, 100, 128, 200, 250, 500, 1000, 2000, 5000 };
        int best = 1;
        for (int st : steps) if (st <= want) best = st;
        return best;
    }

    // ================================================================== shared

    private String where(MachineStatus s) {
        var p = s.pos();
        String dim = s.dimension().getPath().replace('_', ' ');
        Integer m = LayoutDraw.meters(s);
        return p.getX() + ", " + p.getY() + ", " + p.getZ() + "  ·  " + dim + (m != null ? "  ·  " + m + " m" : "");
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

    /** a key or button: point (0), open (1), lock / unlock (2) the selected machine */
    private boolean actSelected(int action) {
        MachineStatus s = sel();
        if (s == null) return false;
        if (action == 1 && !remote) return false;
        act(s, action);
        com.omnicrox.gtaa.common.gui.gtnh.GtnhClient.clickSound();
        return true;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (StyleButton.click(mx, my, button, 4, StyleButton.cornerY(height))) return true;
        if (super.mouseClicked(mx, my, button)) return true;
        if (search.isFocused()) {
            search.setFocused(false);
            setFocused(null);
        }
        for (int[] hit : hits) {
            if (!in(mx, my, hit[0], hit[1], hit[2], hit[3])) continue;
            switch (hit[4]) {
                case FILTER -> setFilter(hit[5] < 0 ? filter + 1 : hit[5]);
                case PILL -> setFilter(filter == hit[5] ? 0 : hit[5]);
                case SHEET -> setFilter(filter + (button == 1 ? -1 : 1));
                case SEARCH -> {
                    setFocused(search);
                    search.setFocused(true);
                }
                case SELECT -> {
                    MachineStatus s = shown.get(hit[5]);
                    selected = hit[5];
                    selectedPos = s.pos();
                    if (hasShiftDown() && remote) act(s, 1);
                    else if (!own()) act(s, 0);
                }
                case POINT -> {
                    if (sel() != null) act(sel(), 0);
                }
                case OPEN -> {
                    if (sel() != null && remote) act(sel(), 1);
                }
                case LOCK -> {
                    if (sel() != null) act(sel(), 2);
                }
                case CONTROL -> {
                    control();
                    return true;
                }
            }
            com.omnicrox.gtaa.common.gui.gtnh.GtnhClient.clickSound();
            return true;
        }
        return false;
    }

    private void control() {
        com.omnicrox.gtaa.common.gui.gtnh.GtnhClient.clickSound();
        MachineStatus s = sel();
        com.omnicrox.gtaa.client.status.control.ControlScreen.openFromConfigurator(this, s == null ? null : net.minecraft.core.GlobalPos.of(
                net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION, s.dimension()), s.pos()));
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double delta) {
        if (laid == GuiStyle.BLUEPRINT) {
            listScroll = Math.max(0, Math.min(Math.max(0, shown.size() * 14 - (int) ((h - 36) * 0.5) + 6), listScroll - (int) (delta * 14)));
            return true;
        }
        int view, content;
        switch (laid) {
            case APEX_NIGHT -> {
                view = h - 34;
                content = ((shown.size() + 1) / 2) * 52;
            }
            case PHOSPHOR -> {
                view = h - 60;
                content = shown.size() * 24;
            }
            default -> {
                view = h - 60;
                content = shown.size() * (ROW + 2);
            }
        }
        scroll = Math.max(0, Math.min(Math.max(0, content - view), scroll - (int) (delta * 16)));
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (search.isFocused()) {
            if (key == 257 || key == 335 || key == 256) { // Enter / Esc: stop typing
                search.setFocused(false);
                setFocused(null);
                return true;
            }
            return super.keyPressed(key, scan, mods);
        }
        if (key == 258) { // Tab: next filter
            setFilter(filter + 1);
            return true;
        }
        if (own()) {
            if (key == 264 || key == 265) { // arrows
                if (shown.isEmpty()) return true;
                int next = selected < 0 ? 0 : Math.floorMod(selected + (key == 264 ? 1 : -1), shown.size());
                select(next);
                return true;
            }
            if (key >= 49 && key <= 57) { // 1-9: the machine with that number
                select(key - 49);
                return true;
            }
            if (laid == GuiStyle.PHOSPHOR) {
                switch (key) {
                    case 80, 79, 76 -> { // P point, O open, L lock
                        actSelected(key == 80 ? 0 : key == 79 ? 1 : 2);
                        return true;
                    }
                    case 67 -> { // C: the control screen
                        control();
                        return true;
                    }
                    case 47 -> { // '/'
                        setFocused(search);
                        search.setFocused(true);
                        return true;
                    }
                }
            }
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean charTyped(char c, int mods) {
        if (!search.isFocused() && laid == GuiStyle.PHOSPHOR) {
            if (c == '/') {
                setFocused(search);
                search.setFocused(true);
            }
            return true; // keys are hotkeys while not typing
        }
        return super.charTyped(c, mods);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    // ================================================================== dev tests

    @Override
    public String probe(String key) {
        if (key.equals("layout")) return laid == null ? "none" : laid.name();
        if (key.equals("selected")) return sel() == null ? "none" : id(sel());
        if (key.equals("filter")) return FILTERS[filter];
        if (key.equals("search")) return search.getValue();
        if (key.equals("typing")) return Boolean.toString(search.isFocused());
        if (key.equals("shown")) return Integer.toString(shown.size());
        if (key.equals("problems")) return Integer.toString(all == null ? 0 : (int) all.stream().filter(m -> m.state().problem).count());
        if (key.startsWith("name:")) {
            int n = Integer.parseInt(key.substring(5));
            return n >= 1 && n <= shown.size() ? id(shown.get(n - 1)) : "none";
        }
        if (key.startsWith("count:")) return Integer.toString(marks.count(key.substring(6)));
        if (key.startsWith("at:")) {
            String[] p = key.split(":");
            return marks.at(p[1], Integer.parseInt(p[2]));
        }
        return null;
    }

    private static String id(MachineStatus s) {
        return s.name().getString().replace(' ', '_') + "@" + s.pos().getX() + "," + s.pos().getY() + "," + s.pos().getZ();
    }

    /** dev test: the machines in list order and where their markers are (empty when this layout has no map) */
    public List<MachineStatus> shownMachines() {
        return shown;
    }
}
