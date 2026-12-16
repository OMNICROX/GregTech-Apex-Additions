package com.omnicrox.gtaa.client;

import com.omnicrox.gtaa.common.network.GTAANetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Multiblock Configurator, redesigned: a header with the machine, its state and where blocks come from (inventory /
 * ME network), then tabs. Overview says what's wrong and has the big actions; Blocks shows each block family as a
 * tier ladder of clickable block icons with have / need bars; Hatches shows each hatch as current -> next; Growth
 * shows staged multis as a stage track; Modules lists Space Elevator modules. Every button runs the same
 * /gtapexadditions upgrade command the chat version uses.
 */
public class StructureUpgraderScreen extends Screen {

    // Apex palette (matches the Apex Guide book and the quest book)
    private static final int BG = 0xF20D1124, PANEL = 0xFF161C36, PANEL_HI = 0xFF1F2748, EDGE = 0xFF2C3766,
            GOLD = 0xFFE8B440, GOLD_DIM = 0xFF8A6A26, CYAN = 0xFF6EE0F6, CREAM = 0xFFEEE8D8, MUTED = 0xFF8C93B8,
            GREEN = 0xFF6FE08A, GREEN_BG = 0xFF173A26, RED = 0xFFFF6B6B, RED_BG = 0xFF3E1520, AMBER = 0xFFFFC94A;
    private static final int W = 420, TILE = 24;

    private final GTAANetwork.UpgraderScreenPacket data;
    private final List<String> tabs = new ArrayList<>();
    private int tab, left, top, h, scroll, contentH;
    private final List<Hit> hits = new ArrayList<>();
    private List<FormattedCharSequence> tooltip;

    private record Hit(int x, int y, int w, int h, String command, int toTab, boolean stay) {
        Hit(int x, int y, int w, int h, String command, int toTab) {
            this(x, y, w, h, command, toTab, false);
        }
    }

    public static void open(GTAANetwork.UpgraderScreenPacket data) {
        Minecraft mc = Minecraft.getInstance();
        StructureUpgraderScreen next = new StructureUpgraderScreen(data);
        // the same machine again (after a button): stay on the same tab and scroll
        if (mc.screen instanceof StructureUpgraderScreen old && old.data.footer().equals(data.footer())) {
            int i = next.tabs.indexOf(old.tabs.get(old.tab));
            if (i >= 0) {
                next.tab = i;
                next.scroll = old.scroll;
            }
        }
        mc.setScreen(next);
    }

    private final net.minecraft.nbt.CompoundTag extra;
    private final com.omnicrox.gtaa.common.status.MachineStatus status;

    StructureUpgraderScreen(GTAANetwork.UpgraderScreenPacket data) {
        super(Component.literal("Multiblock Configurator"));
        this.data = data;
        this.extra = data.extra();
        this.status = extra.contains("status") ? com.omnicrox.gtaa.common.status.MachineStatus.load(extra.getCompound("status")) : null;
        boolean formed = !extra.contains("formed") || extra.getBoolean("formed");
        if (!formed) {
            tabs.add("Structure");
            return;
        }
        tabs.add("Overview");
        if (status != null) tabs.add("Machine");
        if (!extra.getCompound("parts").getList("rows", 10).isEmpty()) tabs.add("Parts");
        if (count("family") > 0) tabs.add("Blocks");
        if (count("hatch") > 0) tabs.add("Hatches");
        if (count("stage") > 0) tabs.add("Growth");
        if (count("module") > 0) tabs.add("Modules");
    }

    private long count(String kind) {
        return data.rows().stream().filter(r -> r.kind().equals(kind)).count();
    }

    private List<GTAANetwork.Row> rows(String kind) {
        return data.rows().stream().filter(r -> r.kind().equals(kind)).toList();
    }

    private GTAANetwork.Row row(String kind) {
        return data.rows().stream().filter(r -> r.kind().equals(kind)).findFirst().orElse(null);
    }

    private String base() {
        return data.footer();      // "/gtapexadditions upgrade x y z"
    }

    @Override
    protected void init() {
        h = Math.min(height - 16, 320);
        left = (width - W) / 2;
        top = (height - h) / 2;
    }

    // ------------------------------------------------------------------ drawing helpers

    private void panel(GuiGraphics g, int x, int y, int w, int hh, int fill, int edge) {
        g.fill(x, y, x + w, y + hh, fill);
        g.renderOutline(x, y, w, hh, edge);
    }

    private void chip(GuiGraphics g, int rightX, int y, String text, int fg, int bg) {
        int w = font.width(text) + 8;
        g.fill(rightX - w, y, rightX, y + 11, bg);
        g.drawString(font, text, rightX - w + 4, y + 2, fg, false);
    }

    private boolean in(int mx, int my, int x, int y, int w, int hh) {
        return mx >= x && mx < x + w && my >= y && my < y + hh;
    }

    private void tip(String text) {
        List<FormattedCharSequence> t = new ArrayList<>();
        for (String s : text.split("\n")) t.addAll(font.split(FormattedText.of(s), 240));
        tooltip = t;
    }

    private void button(GuiGraphics g, int mx, int my, int x, int y, int w, int hh, String label, String command,
                        boolean primary, boolean ok, String hover) {
        button(g, mx, my, x, y, w, hh, label, command, primary, ok, hover, false);
    }

    /** stay = the screen stays open (the server sends it again with fresh numbers) */
    private void button(GuiGraphics g, int mx, int my, int x, int y, int w, int hh, String label, String command,
                        boolean primary, boolean ok, String hover, boolean stay) {
        boolean over = in(mx, my, x, y, w, hh) && inContent(my) && command != null;
        if (command == null) {
            panel(g, x, y, w, hh, 0xFF14182E, 0xFF232A4A);
            int tw = font.width(label);
            g.drawString(font, label, x + (w - tw) / 2, y + (hh - 8) / 2, 0xFF5A6080, false);
            if (in(mx, my, x, y, w, hh) && inContent(my) && hover != null && !hover.isEmpty()) tip(hover);
            return;
        }
        int fill = primary ? (over ? 0xFF6B5216 : 0xFF4A3A12) : ok ? (over ? 0xFF245A34 : GREEN_BG) : (over ? 0xFF2A3156 : PANEL_HI);
        int edge = primary ? GOLD : ok ? GREEN : EDGE;
        panel(g, x, y, w, hh, fill, edge);
        int tw = font.width(label);
        g.drawString(font, label, x + (w - tw) / 2, y + (hh - 8) / 2, primary ? GOLD : ok ? 0xFFDFFFE6 : CREAM, false);
        hits.add(new Hit(x, y, w, hh, command, -1, stay));
        if (over && hover != null && !hover.isEmpty()) tip(hover);
    }

    private int contentTop() {
        return top + 54;
    }

    private int contentBottom() {
        return top + h - 6;
    }

    private boolean inContent(int my) {
        return my >= contentTop() && my < contentBottom();
    }

    private int verdictColor(int v) {
        return v == 2 ? RED : v == 1 ? GREEN : GOLD;
    }

    private String verdictWord(int v) {
        return v == 2 ? "NEEDED" : v == 1 ? "OPTIONAL" : "MAXED";
    }

    private int wrap(GuiGraphics g, String text, int x, int y, int w, int color) {
        for (FormattedCharSequence line : font.split(FormattedText.of(text), w)) {
            g.drawString(font, line, x, y, color, false);
            y += 10;
        }
        return y;
    }

    private int wrapHeight(String text, int w) {
        return font.split(FormattedText.of(text), w).size() * 10;
    }

    // ------------------------------------------------------------------ render

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);
        hits.clear();
        tooltip = null;
        long time = minecraft.level == null ? 0 : minecraft.level.getGameTime();
        float pulse = (float) (0.5 + 0.5 * Math.sin((time + pt) / 8.0));

        // frame
        g.fill(left - 3, top - 3, left + W + 3, top + h + 3, 0xFF06080F);
        panel(g, left - 1, top - 1, W + 2, h + 2, BG, GOLD_DIM);
        // header
        g.fillGradient(left, top, left + W, top + 32, 0xFF1B2450, 0xFF101530);
        g.fill(left, top + 32, left + W, top + 33, GOLD_DIM);
        g.renderItem(stack("gtapexadditions:structure_upgrader"), left + 6, top + 8);
        g.drawString(font, "MULTIBLOCK CONFIGURATOR", left + 28, top + 6, GOLD, true);
        ItemStack mi = stack(data.machineItem());
        int nameX = left + 28;
        if (!mi.isEmpty()) {
            g.pose().pushPose();
            g.pose().translate(nameX, top + 17, 0);
            g.pose().scale(0.625f, 0.625f, 1);
            g.renderItem(mi, 0, 0);
            g.pose().popPose();
            nameX += 13;
        }
        g.drawString(font, font.plainSubstrByWidth(data.machine(), 200), nameX, top + 19, CREAM, false);
        // chips: state + source
        GTAANetwork.Row status = row("status");
        boolean needed = status != null && status.verdict() == 2;
        boolean unformed = extra.contains("formed") && !extra.getBoolean("formed");
        if (unformed) chip(g, left + W - 6, top + 5, "NOT FORMED", RED, RED_BG);
        else if (this.status != null && this.status.state().problem)
            chip(g, left + W - 6, top + 5, this.status.state().label.toUpperCase(java.util.Locale.ROOT), RED, RED_BG);
        else chip(g, left + W - 6, top + 5, needed ? "LOCKED RECIPES" : "ALL GOOD", needed ? RED : GREEN, needed ? RED_BG : GREEN_BG);
        boolean me = data.source().contains("ME network");
        chip(g, left + W - 6, top + 18, data.source().isEmpty() ? "Inventory" : data.source(),
                me ? CYAN : MUTED, me ? 0xFF113040 : 0xFF1A1F38);

        // tabs
        int tx = left + 6;
        for (int i = 0; i < tabs.size(); i++) {
            String name = tabs.get(i);
            String n = switch (name) {
                case "Blocks" -> " " + count("family");
                case "Hatches" -> " " + count("hatch");
                case "Modules" -> " " + count("module");
                case "Parts" -> " " + extra.getCompound("parts").getList("rows", 10).size();
                default -> "";
            };
            String label = name + n;
            int w = font.width(label) + 14;
            boolean sel = i == tab, over = in(mx, my, tx, top + 37, w, 14);
            g.fill(tx, top + 37, tx + w, top + 51, sel ? PANEL_HI : over ? 0xFF1A2142 : 0x00000000);
            if (sel) g.fill(tx, top + 49, tx + w, top + 51, GOLD);
            g.drawString(font, label, tx + 7, top + 40, sel ? GOLD : over ? CREAM : MUTED, false);
            hits.add(new Hit(tx, top + 37, w, 14, null, i));
            tx += w + 2;
        }
        g.fill(left + 4, top + 51, left + W - 4, top + 52, EDGE);

        // content
        g.enableScissor(left + 2, contentTop(), left + W - 2, contentBottom());
        int y0 = contentTop() + 4 - scroll;
        int end = switch (tabs.get(tab)) {
            case "Blocks" -> blocks(g, mx, my, y0);
            case "Hatches" -> hatches(g, mx, my, y0);
            case "Growth" -> growth(g, mx, my, y0, pulse);
            case "Modules" -> modules(g, mx, my, y0);
            case "Machine" -> machine(g, mx, my, y0);
            case "Parts" -> parts(g, mx, my, y0);
            case "Structure" -> structure(g, mx, my, y0);
            default -> overview(g, mx, my, y0, pulse);
        };
        g.disableScissor();
        contentH = end + scroll - contentTop();
        int view = contentBottom() - contentTop();
        if (contentH > view) {
            int track = view - 4, bar = Math.max(14, track * view / contentH);
            int by = contentTop() + 2 + (track - bar) * scroll / Math.max(1, contentH - view);
            g.fill(left + W - 5, by, left + W - 3, by + bar, GOLD_DIM);
        }
        super.render(g, mx, my, pt);
        if (tooltip != null) g.renderTooltip(font, tooltip, mx, my);
    }

    // ------------------------------------------------------------------ tabs

    private int overview(GuiGraphics g, int mx, int my, int y, float pulse) {
        int x = left + 8, w = W - 16;
        GTAANetwork.Row status = row("status");
        if (status != null) {
            int ih = 0;
            for (String s : status.info()) ih += wrapHeight(s, w - 16);
            int vh = status.verdictText().isEmpty() ? 0 : wrapHeight(status.verdictText(), w - 16);
            int ch = 18 + ih + vh + 4;
            panel(g, x, y, w, ch, PANEL, status.verdict() == 2 ? 0xFF7A2A36 : EDGE);
            g.fill(x, y, x + 3, y + ch, verdictColor(status.verdict()));
            g.drawString(font, "STATUS", x + 9, y + 5, GOLD, false);
            int ly = y + 17;
            for (String s : status.info()) ly = wrap(g, s, x + 9, ly, w - 16, CREAM);
            wrap(g, status.verdictText(), x + 9, ly, w - 16, verdictColor(status.verdict()));
            y += ch + 8;
        }
        // big actions
        g.drawString(font, "QUICK ACTIONS", x, y, MUTED, false);
        y += 12;
        List<String[]> actions = new ArrayList<>();   // label, command, hover, primary
        GTAANetwork.Row all = row("all");
        if (all != null && !all.choices().isEmpty())
            actions.add(new String[] { "★ Upgrade everything", all.choices().get(0).command(), all.choices().get(0).hover(), "1" });
        GTAANetwork.Row stage = row("stage");
        if (stage != null && !stage.choices().isEmpty()) {
            var c = stage.choices().get(0);
            actions.add(new String[] { "▲ " + c.label(), c.command(), c.hover(), all == null ? "1" : "0" });
        }
        actions.add(new String[] { "⚒ Fill in missing blocks", base() + " build",
                "Places every block of the structure that is missing or wrong, from your inventory" +
                        (data.source().contains("ME") ? " and the ME network" : "") + ".", "0" });
        GTAANetwork.Row ah = row("allhatches");
        if (ah != null && !ah.choices().isEmpty())
            actions.add(new String[] { "⇅ " + ah.choices().get(0).label() + " hatches", ah.choices().get(0).command(), ah.choices().get(0).hover(), "0" });
        int bw = (w - 6) / 2;
        for (int i = 0; i < actions.size(); i++) {
            String[] a = actions.get(i);
            int bx = x + (i % 2) * (bw + 6), by = y + (i / 2) * 26;
            button(g, mx, my, bx, by, bw, 22, a[0], a[1], a[3].equals("1"), true, a[2]);
        }
        y += ((actions.size() + 1) / 2) * 26 + 6;
        // what needs attention
        List<GTAANetwork.Row> need = data.rows().stream()
                .filter(r -> r.verdict() == 2 && (r.kind().equals("family") || r.kind().equals("hatch"))).toList();
        if (!need.isEmpty()) {
            g.drawString(font, "NEEDS ATTENTION", x, y, RED, false);
            y += 12;
            for (GTAANetwork.Row r : need) {
                boolean over = in(mx, my, x, y, w, 20) && inContent(my);
                panel(g, x, y, w, 20, over ? PANEL_HI : PANEL, 0xFF7A2A36);
                g.renderItem(stack(r.itemId()), x + 3, y + 2);
                g.drawString(font, r.kind().equals("hatch") ? r.current() : r.title(), x + 24, y + 6, CREAM, false);
                g.drawString(font, "open ›", x + w - 6 - font.width("open ›"), y + 6, CYAN, false);
                hits.add(new Hit(x, y, w, 20, null, tabs.indexOf(r.kind().equals("family") ? "Blocks" : "Hatches")));
                if (over) tip(r.verdictText());
                y += 23;
            }
        } else {
            g.drawString(font, "Nothing is blocking recipes. Upgrades only make it faster or bigger.", x, y, GREEN, false);
            y += 14;
        }
        return y + 4;
    }

    private int blocks(GuiGraphics g, int mx, int my, int y) {
        int x = left + 8, w = W - 16;
        for (GTAANetwork.Row r : rows("family")) {
            int perRow = Math.max(1, (w - 70) / (TILE + 6));
            int lines = Math.max(1, (r.choices().size() + perRow - 1) / perRow);
            int ch = 34 + lines * (TILE + 18);
            boolean overCard = in(mx, my, x, y, w, 20) && inContent(my);
            panel(g, x, y, w, ch, PANEL, r.verdict() == 2 ? 0xFF7A2A36 : EDGE);
            g.fill(x, y, x + 3, y + ch, verdictColor(r.verdict()));
            g.drawString(font, r.title(), x + 9, y + 5, CYAN, false);
            g.drawString(font, font.plainSubstrByWidth(r.current(), w - 140 - font.width(r.title())),
                    x + 15 + font.width(r.title()), y + 5, MUTED, false);
            chip(g, x + w - 5, y + 4, verdictWord(r.verdict()), verdictColor(r.verdict()),
                    r.verdict() == 2 ? RED_BG : r.verdict() == 1 ? GREEN_BG : 0xFF3A2E10);
            if (overCard) {
                StringBuilder sb = new StringBuilder(String.join("\n", r.info()));
                if (!r.verdictText().isEmpty()) sb.append("\n").append(r.verdictText());
                tip(sb.toString());
            }
            // NOW tile, then the ladder of upgrades
            int ty = y + 31;
            tile(g, mx, my, x + 9, ty, r.itemId(), true, false, -1, -1, null, "NOW", null, r.current() + " (current)");
            int arrowX = x + 9 + TILE + 6;
            g.drawString(font, "➜", arrowX, ty + 8, GOLD_DIM, false);
            int i = 0;
            for (GTAANetwork.Choice c : r.choices()) {
                int col = i % perRow, line = i / perRow;
                int tx = x + 58 + col * (TILE + 6), tyy = ty + line * (TILE + 18);
                tile(g, mx, my, tx, tyy, c.itemId(), false, c.ok(), c.have(), c.need(), c.command(), c.tag(), c.label(), c.hover());
                i++;
            }
            if (r.choices().isEmpty()) g.drawString(font, "Top tier", x + 58, ty + 8, GOLD, false);
            y += ch + 6;
        }
        return y;
    }

    /** one block tile: icon, border by state, star / +N tag, have/need bar */
    private void tile(GuiGraphics g, int mx, int my, int x, int y, String item, boolean current, boolean ok, int have,
                      int need, String command, String tag, String label, String hover) {
        boolean over = in(mx, my, x, y, TILE, TILE) && inContent(my) && command != null;
        int edge = current ? GOLD : ok ? GREEN : over ? CREAM : EDGE;
        panel(g, x, y, TILE, TILE, over ? PANEL_HI : 0xFF10152C, edge);
        if (current) g.renderOutline(x - 1, y - 1, TILE + 2, TILE + 2, GOLD_DIM);
        g.renderItem(stack(item), x + 4, y + 4);
        if (tag != null && !tag.isEmpty()) {
            int tc = tag.startsWith("★") ? GOLD : tag.startsWith("↓") ? RED : tag.startsWith("+") ? GREEN : CYAN;
            String t = font.plainSubstrByWidth(tag, TILE + 4);
            g.pose().pushPose();
            g.pose().translate(0, 0, 300);
            g.drawString(font, t, x + (TILE - font.width(t)) / 2, y - 11, tc, true);
            g.pose().popPose();
        }
        if (need > 0) {
            float f = Math.min(1f, have / (float) need);
            g.fill(x, y + TILE + 2, x + TILE, y + TILE + 5, 0xFF0A0D1C);
            g.fill(x, y + TILE + 2, x + Math.round(TILE * f), y + TILE + 5, f >= 1 ? GREEN : AMBER);
            String n = shortNum(have) + "/" + shortNum(need);
            g.pose().pushPose();
            g.pose().translate(x + TILE / 2f, y + TILE + 7, 0);
            g.pose().scale(0.6f, 0.6f, 1);
            g.drawString(font, n, -font.width(n) / 2, 0, f >= 1 ? GREEN : MUTED, false);
            g.pose().popPose();
        }
        if (command != null) hits.add(new Hit(x, y, TILE, TILE, command, -1));
        if (in(mx, my, x, y, TILE, TILE) && inContent(my))
            tip((label == null ? "" : label + "\n") + (hover == null ? "" : hover)
                    + (need > 0 ? "\nYou have " + have + " of " + need + (ok ? "" : "; it swaps as many as you have.") : "")
                    + (command != null ? "\n§eClick to swap" : ""));
    }

    private static String shortNum(int n) {
        return n >= 10000 ? (n / 1000) + "k" : n >= 1000 ? String.format("%.1fk", n / 1000.0) : Integer.toString(n);
    }

    private int hatches(GuiGraphics g, int mx, int my, int y) {
        int x = left + 8, w = W - 16;
        GTAANetwork.Row ah = row("allhatches");
        if (ah != null && !ah.choices().isEmpty()) {
            var c = ah.choices().get(0);
            button(g, mx, my, x, y, w, 18, "⇅ " + c.label(), c.command(), true, true, c.hover());
            y += 24;
        }
        for (GTAANetwork.Row r : rows("hatch")) {
            int ch = 28;
            panel(g, x, y, w, ch, PANEL, r.verdict() == 2 ? 0xFF7A2A36 : EDGE);
            g.fill(x, y, x + 3, y + ch, verdictColor(r.verdict()));
            g.renderItem(stack(r.itemId()), x + 8, y + 6);
            g.drawString(font, font.plainSubstrByWidth(r.current(), 150), x + 28, y + 4, CREAM, false);
            g.drawString(font, font.plainSubstrByWidth(r.verdictText().isEmpty() ? verdictWord(r.verdict()) : r.verdictText(), 150),
                    x + 28, y + 15, verdictColor(r.verdict()), false);
            if (!r.choices().isEmpty()) {
                var c = r.choices().get(0);
                int bx = x + w - 150;
                g.drawString(font, "➜", bx - 12, y + 10, GOLD_DIM, false);
                boolean over = in(mx, my, bx, y + 4, 144, 20) && inContent(my);
                panel(g, bx, y + 4, 144, 20, over ? 0xFF245A34 : GREEN_BG, GREEN);
                g.renderItem(stack(c.itemId()), bx + 2, y + 6);
                g.drawString(font, font.plainSubstrByWidth(c.label(), 104), bx + 21, y + 10, 0xFFDFFFE6, false);
                if (!c.tag().isEmpty()) g.drawString(font, c.tag(), bx + 144 - 4 - font.width(c.tag()), y + 10, GOLD, false);
                hits.add(new Hit(bx, y + 4, 144, 20, c.command(), -1));
                if (over) tip(c.hover());
            }
            if (in(mx, my, x, y, w - 160, ch) && inContent(my)) tip(String.join("\n", r.info()));
            y += ch + 4;
        }
        return y;
    }

    private int growth(GuiGraphics g, int mx, int my, int y, float pulse) {
        int x = left + 8, w = W - 16;
        GTAANetwork.Row r = row("stage");
        if (r == null) return y;
        int total = r.info().size();
        int cur;
        try { cur = Integer.parseInt(r.current().substring(0, r.current().indexOf('/'))); } catch (Exception e) { cur = 0; }
        g.drawString(font, "STAGE " + cur + " OF " + total, x, y, GOLD, false);
        g.drawString(font, r.verdictText(), x + 80, y, MUTED, false);
        y += 14;
        // the track
        int node = 22, gap = Math.max(node + 6, Math.min(72, (w - 20) / Math.max(1, total)));
        int trackY = y + 6;
        int sx = x + 10;
        g.fill(sx + node / 2, trackY + node / 2 - 1, sx + (total - 1) * gap + node / 2, trackY + node / 2 + 1, EDGE);
        if (cur > 1) g.fill(sx + node / 2, trackY + node / 2 - 1, sx + (cur - 1) * gap + node / 2, trackY + node / 2 + 1, GOLD);
        for (int st = 1; st <= total; st++) {
            int nx = sx + (st - 1) * gap;
            boolean done = st <= cur, next = st == cur + 1;
            String cmd = st > cur ? base() + " stage " + st : null;
            boolean over = in(mx, my, nx, trackY, node, node) && inContent(my);
            int fill = done ? 0xFF4A3A12 : next ? (over ? 0xFF1C4C5C : 0xFF13323E) : over ? PANEL_HI : PANEL;
            int edge = done ? GOLD : next ? (pulse > 0.5 ? CYAN : 0xFF3A8FA3) : EDGE;
            panel(g, nx, trackY, node, node, fill, edge);
            String n = Integer.toString(st);
            g.drawString(font, n, nx + (node - font.width(n)) / 2, trackY + 7, done ? GOLD : next ? CYAN : MUTED, false);
            if (cmd != null) hits.add(new Hit(nx, trackY, node, node, cmd, -1));
            if (over) tip(r.info().get(st - 1) + (cmd != null ? "\n§eClick to build up to this stage" : "\n§aBuilt"));
        }
        y = trackY + node + 10;
        for (int st = 1; st <= total; st++) {
            String line = r.info().get(st - 1);
            int c = st <= cur ? GOLD : st == cur + 1 ? CYAN : MUTED;
            y = wrap(g, line, x + 4, y, w - 8, c) + 2;
        }
        // the build buttons, so the stages read as clickable even without hovering the track
        if (!r.choices().isEmpty()) {
            y += 6;
            g.drawString(font, "BUILD", x, y, GOLD_DIM, false);
            y += 12;
            for (var c : r.choices()) {
                button(g, mx, my, x, y, w, 16, c.label() + (c.tag().isEmpty() ? "" : "  " + c.tag()), c.command(), false, c.ok(), c.hover());
                y += 20;
            }
        }
        return y + 4;
    }

    private int modules(GuiGraphics g, int mx, int my, int y) {
        int x = left + 8, w = W - 16;
        for (GTAANetwork.Row r : rows("module")) {
            int lines = Math.max(1, r.choices().size());
            // the explanation lines (why slots are 0, what a motor gives) under the title
            List<String> notes = new ArrayList<>(r.info());
            if (!r.verdictText().isEmpty()) notes.add(r.verdictText());
            int noteH = 0;
            for (String n : notes) noteH += wrapHeight(n, w - 34) + 2;
            int ch = 22 + noteH + lines * 20;
            panel(g, x, y, w, ch, PANEL, EDGE);
            g.renderItem(stack(r.itemId()), x + 5, y + 2);
            g.drawString(font, r.title(), x + 26, y + 6, CYAN, false);
            g.drawString(font, font.plainSubstrByWidth(r.current(), w - 60 - font.width(r.title())), x + 32 + font.width(r.title()), y + 6, MUTED, false);
            int ny = y + 19;
            for (String n : notes) ny = wrap(g, n, x + 26, ny, w - 34, MUTED) + 2;
            int by = ny + 3;
            for (var c : r.choices()) {
                button(g, mx, my, x + 26, by, w - 34, 16, c.label() + (c.tag().isEmpty() ? "" : "  " + c.tag()), c.command(), false, c.ok(), c.hover());
                by += 20;
            }
            y += ch + 4;
        }
        return y;
    }

    // ------------------------------------------------------------------ Machine / Parts / Structure

    private int sectionTitle(GuiGraphics g, String t, int x, int y) {
        g.drawString(font, t, x, y, GOLD_DIM, false);
        return y + 11;
    }

    private void kv(GuiGraphics g, int x, int y, int w, String k, String v, int vc) {
        g.drawString(font, k, x, y, MUTED, false);
        g.drawString(font, v, x + w - font.width(v), y, vc, false);
    }

    private int machine(GuiGraphics g, int mx, int my, int y) {
        int x = left + 8, w = W - 16;
        var s = status;
        var mt = extra.getCompound("machine");
        // status card
        int ch = 62;
        panel(g, x, y, w, ch, PANEL, s.state().problem ? 0xFF7A2A36 : EDGE);
        g.fill(x, y, x + 3, y + ch, 0xFF000000 | s.state().color);
        com.omnicrox.gtaa.client.status.StatusDraw.light(g, x + 9, y + 7, s.state());
        g.drawString(font, s.state().label, x + 18, y + 6, 0xFF000000 | s.state().color, false);
        String reason = s.reason().getString();
        if (!reason.equalsIgnoreCase(s.state().label))
            g.drawString(font, font.plainSubstrByWidth(reason, w - 30 - font.width(s.state().label)), x + 24 + font.width(s.state().label), y + 6, MUTED, false);
        boolean recipe = !s.inputs().isEmpty() || !s.outputs().isEmpty() || !s.fluidInputs().isEmpty() || !s.fluidOutputs().isEmpty();
        if (recipe) {
            var t = com.omnicrox.gtaa.client.status.StatusDraw.recipeStrip(g, s, x + 9, y + 19, w - 130, mx, my);
            if (t != null && inContent(my)) {
                List<FormattedCharSequence> l = new ArrayList<>();
                for (Component c : t) l.addAll(font.split(c, 240));
                tooltip = l;
            }
            com.omnicrox.gtaa.client.status.StatusDraw.bar(g, x + 9, y + 39, w - 130, 3, s.progressFraction(), s.state().color);
        } else g.drawString(font, "No recipe yet.", x + 9, y + 24, MUTED, false);
        int kx = x + w - 112;
        kv(g, kx, y + 18, 104, "Time left", com.omnicrox.gtaa.client.status.StatusDraw.time(s.ticksLeft()), CREAM);
        Component e = com.omnicrox.gtaa.client.status.StatusDraw.eut(s.eut());
        g.drawString(font, "Power", kx, y + 28, MUTED, false);
        g.drawString(font, e, kx + 104 - font.width(e), y + 28, 0xFFFFFFFF, false);
        kv(g, kx, y + 38, 104, "Parallels", s.parallels() > 0 ? com.omnicrox.gtaa.client.status.StatusDraw.num(s.parallels()) : "-", CREAM);
        var st = s.stats();
        kv(g, kx, y + 48, 104, "Uptime", Math.round(st.uptime * 100) + "%", st.uptime > 0.9 ? GREEN : st.uptime > 0.5 ? AMBER : RED);
        g.pose().pushPose();
        g.pose().translate(x + 9, y + 49, 0);
        g.pose().scale(0.75f, 0.75f, 1);
        g.drawString(font, "Items/min " + com.omnicrox.gtaa.client.status.StatusDraw.num(st.itemsPerMinute)
                + "   Fluid/min " + com.omnicrox.gtaa.client.status.StatusDraw.num(st.fluidPerMinute) + " L   Recipes "
                + com.omnicrox.gtaa.client.status.StatusDraw.num(st.recipesDone), 0, 0, MUTED, false);
        g.pose().popPose();
        y += ch + 8;

        // recipe lock
        y = sectionTitle(g, "RECIPE LOCK", x, y);
        String locked = mt.getString("locked"), current = mt.getString("current");
        if (!mt.getBoolean("lockable")) {
            g.drawString(font, "This machine builds its recipes itself, so it can't be locked.", x, y + 2, MUTED, false);
            y += 16;
        } else {
            String text = !locked.isEmpty() ? "Locked to " + locked : current.isEmpty() ? "Off. Run a recipe once, then lock it." : "Off. Lock to: " + current;
            g.drawString(font, font.plainSubstrByWidth(text, w - 110), x, y + 4, locked.isEmpty() ? CREAM : CYAN, false);
            button(g, mx, my, x + w - 100, y, 100, 16, locked.isEmpty() ? "Lock recipe" : "Unlock",
                    locked.isEmpty() && current.isEmpty() ? null : base() + (locked.isEmpty() ? " lock" : " unlock"), false, true,
                    "A locked machine only runs that recipe: nothing wrong from shared inputs, and GregTech's recipe search is skipped.", true);
            y += 22;
        }

        // circuit
        y = sectionTitle(g, "INPUT BUS CIRCUIT", x, y);
        int circuit = mt.getInt("circuit");
        if (circuit == -1) {
            g.drawString(font, "No input bus here takes a programmed circuit.", x, y + 2, MUTED, false);
            y += 16;
        } else {
            g.drawString(font, circuit == -2 ? "The buses use different circuits. Pick one for all:" :
                    circuit == 0 ? "No circuit. Pick one for every input bus:" : "Every input bus: circuit " + circuit + ". Pick another:", x, y, CREAM, false);
            y += 12;
            int cell = 16, per = (w) / (cell + 1);
            for (int n = 0; n <= 32; n++) {
                int cx = x + (n % per) * (cell + 1), cy = y + (n / per) * (cell + 1);
                boolean sel = n == circuit, over = in(mx, my, cx, cy, cell, cell) && inContent(my);
                panel(g, cx, cy, cell, cell, sel ? 0xFF4A3A12 : over ? PANEL_HI : 0xFF10152C, sel ? GOLD : EDGE);
                if (n == 0) g.drawString(font, "x", cx + 5, cy + 4, MUTED, false);
                else {
                    g.pose().pushPose();
                    g.pose().translate(cx + 1, cy + 1, 0);
                    g.pose().scale(0.875f, 0.875f, 1);
                    g.renderItem(com.gregtechceu.gtceu.common.item.IntCircuitBehaviour.stack(n), 0, 0);
                    g.pose().popPose();
                }
                hits.add(new Hit(cx, cy, cell, cell, base() + " circuit " + n, -1, true));
                if (over) tip(n == 0 ? "No circuit in any input bus" : "Circuit " + n + " in every input bus");
            }
            y += ((32 / per) + 1) * (cell + 1) + 6;
        }

        // settings clipboard
        y = sectionTitle(g, "SETTINGS", x, y);
        String clip = mt.getString("clip");
        int same = mt.getInt("same");
        g.drawString(font, clip.isEmpty() ? "Copy batch, voiding, overclock, mode, lock and circuit to other machines."
                : "Copied from " + clip + (mt.getBoolean("clipSame") ? "" : " (another machine: mode, lock and circuit stay)"), x, y, MUTED, false);
        y += 12;
        int bw = (w - 8) / 3;
        button(g, mx, my, x, y, bw, 18, "Copy settings", base() + " copy", false, true,
                "Puts this machine's settings on the Configurator.", true);
        button(g, mx, my, x + bw + 4, y, bw, 18, "Paste here", clip.isEmpty() ? null : base() + " paste", false, true,
                "Batch, voiding, overclock and muffling always; mode, recipe lock and circuit when it's the same machine.", true);
        button(g, mx, my, x + 2 * (bw + 4), y, bw, 18, "Paste to " + same + " nearby", clip.isEmpty() || same == 0 ? null : base() + " pasteall",
                false, true, "Every machine of this type of your team within 64 blocks.", true);
        return y + 26;
    }

    private int parts(GuiGraphics g, int mx, int my, int y) {
        int x = left + 8, w = W - 16;
        var rows = extra.getCompound("parts").getList("rows", 10);
        for (int i = 0; i < rows.size(); i++) {
            var r = rows.getCompound(i);
            int ch = 24;
            boolean over = in(mx, my, x, y, w - 120, ch) && inContent(my);
            panel(g, x, y, w, ch, over ? PANEL_HI : PANEL, EDGE);
            g.renderItem(stack(r.getString("item")), x + 4, y + 4);
            g.drawString(font, font.plainSubstrByWidth(r.getString("name"), w - 150), x + 24, y + 3, CREAM, false);
            g.drawString(font, font.plainSubstrByWidth(r.getString("sum"), w - 150), x + 24, y + 13, MUTED, false);
            var icons = r.getList("icons", 10);
            for (int k = 0; k < icons.size(); k++) {
                var ic = icons.getCompound(k);
                int ix = x + w - 186 + k * 17;
                if (ic.contains("i")) com.omnicrox.gtaa.client.status.StatusDraw.item(g, stack(ic.getString("i")).copyWithCount(Math.max(1, ic.getInt("n"))), ix, y + 4);
                else com.omnicrox.gtaa.client.status.StatusDraw.fluid(g, new net.minecraftforge.fluids.FluidStack(
                        BuiltInRegistries.FLUID.get(new ResourceLocation(ic.getString("f"))), Math.max(1, ic.getInt("n"))), ix, y + 4);
            }
            var p = net.minecraft.core.BlockPos.of(r.getLong("pos"));
            String pa = p.getX() + " " + p.getY() + " " + p.getZ();
            button(g, mx, my, x + w - 116, y + 4, 54, 16, "Open", r.getBoolean("ui") ? base() + " part " + pa + " open" : null, false, true,
                    "Open this hatch's own screen", false);
            button(g, mx, my, x + w - 58, y + 4, 54, 16, "Show", base() + " part " + pa + " show", false, false,
                    "Outline it in the world for 20 seconds", false);
            y += ch + 3;
        }
        return y;
    }

    private int structure(GuiGraphics g, int mx, int my, int y) {
        int x = left + 8, w = W - 16;
        var sc = extra.getCompound("scan");
        long missing = sc.getLong("missing"), wrong = sc.getLong("wrong");
        int ch = 34;
        panel(g, x, y, w, ch, PANEL, missing + wrong > 0 ? 0xFF7A2A36 : EDGE);
        g.fill(x, y, x + 3, y + ch, missing + wrong > 0 ? RED : GREEN);
        g.drawString(font, "STRUCTURE", x + 9, y + 5, GOLD, false);
        String sum = missing + wrong == 0 ? "Every block is in place: it forms on the next check."
                : missing + " empty spot" + (missing == 1 ? "" : "s") + ", " + wrong + " wrong block" + (wrong == 1 ? "" : "s")
                  + " (of " + sc.getInt("checked") + " checked)";
        g.drawString(font, sum, x + 9, y + 18, missing + wrong == 0 ? GREEN : CREAM, false);
        y += ch + 6;
        int bw = (w - 6) / 2;
        boolean me = data.source().contains("ME");
        button(g, mx, my, x, y, bw, 20, "\u2692 Build missing blocks", base() + " build", true, true,
                "Places every empty spot from your inventory" + (me ? " and the ME network" : "") + " (creative: free).", true);
        button(g, mx, my, x + bw + 6, y, bw, 20, "\u25CE Show in world", base() + " showscan", false, true,
                "Outlines every empty spot (blue) and wrong block (red) for a minute, through walls.", false);
        y += 24;
        button(g, mx, my, x, y, bw, 20, "\u21C4 Swap wrong blocks", wrong == 0 ? null : base() + " fixwrong", false, true,
                "Takes out the blocks that don't fit (they go back to you) and builds the right ones.", true);
        button(g, mx, my, x + bw + 6, y, bw, 20, "\u21BB Check again", base() + " check", false, false, "Scan the structure again", true);
        y += 28;
        var need = sc.getList("need", 10);
        if (!need.isEmpty()) {
            y = sectionTitle(g, "WHAT TO BRING", x, y);
            int col = 0, colW = (w - 6) / 2;
            for (int i = 0; i < need.size(); i++) {
                var n = need.getCompound(i);
                int cx = x + col * (colW + 6);
                int have = n.getInt("have"), want = n.getInt("need");
                panel(g, cx, y, colW, 22, PANEL, have >= want ? 0xFF2A5A3A : EDGE);
                ItemStack st = stack(n.getString("item"));
                g.renderItem(st, cx + 3, y + 3);
                g.drawString(font, font.plainSubstrByWidth(st.getHoverName().getString(), colW - 70), cx + 22, y + 3, CREAM, false);
                String cnt = shortNum(have) + " / " + shortNum(want);
                g.drawString(font, cnt, cx + colW - 4 - font.width(cnt), y + 3, have >= want ? GREEN : AMBER, false);
                float f = Math.min(1f, have / (float) Math.max(1, want));
                g.fill(cx + 22, y + 15, cx + colW - 4, y + 18, 0xFF0A0D1C);
                g.fill(cx + 22, y + 15, cx + 22 + Math.round((colW - 26) * f), y + 18, f >= 1 ? GREEN : AMBER);
                if (in(mx, my, cx, y, colW, 22) && inContent(my)) tip(st.getHoverName().getString() + "\nYou have " + have + ", it needs " + want + ".");
                if (++col == 2) {
                    col = 0;
                    y += 25;
                }
            }
            if (col != 0) y += 25;
            y += 4;
        }
        var spots = sc.getList("spots", 10);
        if (!spots.isEmpty()) {
            y = sectionTitle(g, "WHERE" + (missing + wrong > spots.size() ? " (first " + spots.size() + ")" : ""), x, y);
            for (int i = 0; i < spots.size(); i++) {
                var s = spots.getCompound(i);
                boolean empty = s.getBoolean("missing");
                g.fill(x, y, x + 3, y + 12, empty ? 0xFF55AAFF : RED);
                if (!s.getString("item").isEmpty()) {
                    g.pose().pushPose();
                    g.pose().translate(x + 6, y - 1, 0);
                    g.pose().scale(0.75f, 0.75f, 1);
                    g.renderItem(stack(s.getString("item")), 0, 0);
                    g.pose().popPose();
                }
                String want = s.getString("item").isEmpty() ? "?" : stack(s.getString("item")).getHoverName().getString();
                String line = (empty ? "Empty, needs " + want : "Wrong: " + s.getString("found") + ", needs " + want) + "  \u00b7  " + s.getString("where");
                g.drawString(font, font.plainSubstrByWidth(line, w - 24), x + 22, y + 2, empty ? CREAM : 0xFFFFB0B0, false);
                y += 13;
            }
        }
        return y + 4;
    }

    // ------------------------------------------------------------------ input

    private static ItemStack stack(String id) {
        if (id == null || id.isEmpty()) return ItemStack.EMPTY;
        try {
            return new ItemStack(BuiltInRegistries.ITEM.get(new ResourceLocation(id)));
        } catch (Exception e) {
            return ItemStack.EMPTY;
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (Hit hit : hits) {
            if (!in((int) mx, (int) my, hit.x, hit.y, hit.w, hit.h)) continue;
            if (hit.toTab >= 0) {
                tab = hit.toTab;
                scroll = 0;
                return true;
            }
            if (hit.command != null && inContent((int) my)) {
                String cmd = hit.command;
                if (cmd.startsWith("/")) cmd = cmd.substring(1);
                minecraft.player.connection.sendCommand(cmd);
                com.omnicrox.gtaa.common.gui.gtnh.GtnhClient.clickSound();
                if (!hit.stay) onClose();
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double delta) {
        int view = contentBottom() - contentTop();
        scroll = Math.max(0, Math.min(Math.max(0, contentH - view), scroll - (int) (delta * 14)));
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == 258) {          // Tab: next tab
            tab = (tab + 1) % tabs.size();
            scroll = 0;
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    /** for the UI test: show tab i (clamped) */
    int tabCount() {
        return tabs.size();
    }

    void selectTab(int i) {
        tab = Math.min(i, tabs.size() - 1);
        scroll = 0;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
