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

import com.omnicrox.gtaa.client.status.McStyle;

/**
 * Multiblock Configurator, redesigned: a header with the machine, its state and where blocks come from (inventory /
 * ME network), then tabs. Overview says what's wrong and has the big actions; Blocks shows each block family as a
 * tier ladder of clickable block icons with have / need bars; Hatches shows each hatch as current -> next; Growth
 * shows staged multis as a stage track; Modules lists Space Elevator modules. Every button runs the same
 * /gtapexadditions upgrade command the chat version uses.
 */
public class StructureUpgraderScreen extends Screen implements com.omnicrox.gtaa.client.status.LayoutProbe {

    // GTNH look (McStyle): a grey Minecraft window, Minecraft buttons and a black GregTech display for the content,
    // with Minecraft's own text colours on it
    // the colours come from the player's GUI style (GuiSkin), read again on every frame
    private int PANEL, PANEL_HI, EDGE, GOLD, GOLD_DIM, CYAN, CREAM, MUTED, GREEN, GREEN_BG, RED, RED_BG, AMBER, PROB, TILE_BG, SEL;
    private com.omnicrox.gtaa.client.status.GuiSkin skin;

    private void colors() {
        skin = com.omnicrox.gtaa.client.status.GuiSkin.current();
        PANEL = skin.row; PANEL_HI = skin.rowHover; EDGE = skin.edge; GOLD = skin.heading; GOLD_DIM = skin.headingDim;
        CYAN = skin.accent; CREAM = skin.light; MUTED = skin.dim; GREEN = skin.green; GREEN_BG = skin.greenBg; RED = skin.red;
        RED_BG = skin.redBg; AMBER = skin.amber; PROB = skin.problemEdge; TILE_BG = skin.tile; SEL = skin.selBg;
    }
    private static final int TILE = 24;
    private int W = 420;
    /** the content area of the current layout (tabs draw into it) */
    private int areaX, areaW, areaTop, areaBottom;
    /** the style the screen was laid out for; another one re-lays it */
    private com.omnicrox.gtaa.config.GuiStyle laid;
    private final com.omnicrox.gtaa.client.status.LayoutDraw.Marks marks = new com.omnicrox.gtaa.client.status.LayoutDraw.Marks();
    /** Phosphor: the keyboard cursor over the clickable things (index into the focusable hits) */
    private int cursor = -1;
    private boolean cursorMoved;

    private final GTAANetwork.UpgraderScreenPacket data;
    private final List<String> tabs = new ArrayList<>();
    private int tab, left, top, h, scroll, contentH;
    private final List<Hit> hits = new ArrayList<>();
    private List<FormattedCharSequence> tooltip;

    /** anywhere = outside the scrolled content (header, sidebar, footer): no content clipping */
    private record Hit(int x, int y, int w, int h, String command, int toTab, boolean stay, boolean anywhere) {
        Hit(int x, int y, int w, int h, String command, int toTab) {
            this(x, y, w, h, command, toTab, false, false);
        }

        Hit(int x, int y, int w, int h, String command, int toTab, boolean stay) {
            this(x, y, w, h, command, toTab, stay, false);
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
        laid = com.omnicrox.gtaa.client.status.GuiSkin.current().style;
        if (ownLayout()) {
            W = Math.min(width - 24, 470);
            h = Math.min(height - 24, 300);
        } else {
            W = 420;
            h = Math.min(height - 16, 320);
        }
        left = (width - W) / 2;
        top = (height - h) / 2;
        areaX = left + 8;
        areaW = W - 16;
        areaTop = top + 54;
        areaBottom = top + h - 6;
    }

    private boolean ownLayout() {
        return laid == com.omnicrox.gtaa.config.GuiStyle.APEX_NIGHT || laid == com.omnicrox.gtaa.config.GuiStyle.PHOSPHOR
                || laid == com.omnicrox.gtaa.config.GuiStyle.BLUEPRINT;
    }

    // ------------------------------------------------------------------ drawing helpers

    private void panel(GuiGraphics g, int x, int y, int w, int hh, int fill, int edge) {
        g.fill(x, y, x + w, y + hh, fill);
        g.renderOutline(x, y, w, hh, edge);
    }

    /** right-aligned plain text on the grey window */
    private void note(GuiGraphics g, int rightX, int y, String text, int color) {
        String t = com.omnicrox.gtaa.client.status.McStyle.fit(font, text, 180);
        g.drawString(font, t, rightX - font.width(t), y, color, false);
    }

    private void chip(GuiGraphics g, int rightX, int y, String text, int fg, int bg) {
        int w = font.width(text) + 8;
        g.fill(rightX - w, y, rightX, y + 11, bg);
        g.drawString(font, text, rightX - w + 4, y + 2, fg, false);
    }

    /** "RECIPE LOCK" -> "Recipe lock" */
    private static String sentence(String t) {
        if (t.isEmpty() || !t.equals(t.toUpperCase(java.util.Locale.ROOT))) return t;
        String l = t.toLowerCase(java.util.Locale.ROOT);
        return Character.toUpperCase(l.charAt(0)) + l.substring(1);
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
            McStyle.button(g, font, x, y, w, hh, label, false, false, false);
            if (in(mx, my, x, y, w, hh) && inContent(my) && hover != null && !hover.isEmpty()) tip(hover);
            return;
        }
        McStyle.button(g, font, x, y, w, hh, label, over, true, false);
        hits.add(new Hit(x, y, w, hh, command, -1, stay));
        if (over && hover != null && !hover.isEmpty()) tip(hover);
    }

    private int contentTop() {
        return areaTop;
    }

    private int contentBottom() {
        return areaBottom;
    }

    private boolean inContent(int my) {
        return my >= contentTop() && my < contentBottom();
    }

    private int verdictColor(int v) {
        return v == 2 ? RED : v == 1 ? GREEN : GOLD;
    }

    private String verdictWord(int v) {
        return v == 2 ? "Needed" : v == 1 ? "Optional" : "Maxed";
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
        if (com.omnicrox.gtaa.client.status.GuiSkin.current().style != laid) rebuildWidgets();
        colors();
        renderBackground(g);
        hits.clear();
        marks.clear();
        tooltip = null;
        long time = minecraft.level == null ? 0 : minecraft.level.getGameTime();
        float pulse = (float) (0.5 + 0.5 * Math.sin((time + pt) / 8.0));
        switch (laid) {
            case APEX_NIGHT -> frameNight(g, mx, my);
            case PHOSPHOR -> framePhosphor(g, mx, my);
            case BLUEPRINT -> frameBlueprint(g, mx, my);
            default -> frameClassic(g, mx, my);
        }

        // content
        g.enableScissor(areaX - 6, contentTop(), areaX + areaW + 6, contentBottom());
        int y0 = contentTop() + 4 - scroll;
        int end = switch (tabs.get(tab)) {
            case "Blocks" -> blocks(g, mx, my, y0);
            case "Hatches" -> hatches(g, mx, my, y0);
            case "Growth" -> growth(g, mx, my, y0, pulse);
            case "Modules" -> modules(g, mx, my, y0);
            case "Machine" -> machine(g, mx, my, y0);
            case "Parts" -> parts(g, mx, my, y0);
            case "Structure" -> structure(g, mx, my, y0);
            default -> switch (laid) {
                case APEX_NIGHT -> overviewNight(g, mx, my, y0);
                case PHOSPHOR -> overviewPhosphor(g, mx, my, y0);
                case BLUEPRINT -> overviewBlueprint(g, mx, my, y0);
                default -> overview(g, mx, my, y0, pulse);
            };
        };
        g.disableScissor();
        if (laid == com.omnicrox.gtaa.config.GuiStyle.PHOSPHOR) drawCursor(g);
        contentH = end + scroll - contentTop();
        int view = contentBottom() - contentTop();
        if (contentH > view) {
            int track = view - 4, bar = Math.max(14, track * view / contentH);
            int by = contentTop() + 2 + (track - bar) * scroll / Math.max(1, contentH - view);
            McStyle.scrollbar(g, areaX + areaW + 4, by, 2, bar);
        } else scroll = 0;
        super.render(g, mx, my, pt);
        skin.overlay(g, left - 4, top - 4, W + 8, h + 8);
        var styleTip = com.omnicrox.gtaa.client.status.StyleButton.draw(g, 4, com.omnicrox.gtaa.client.status.StyleButton.cornerY(height), mx, my);
        if (styleTip != null) g.renderComponentTooltip(font, styleTip, mx, my);
        else if (tooltip != null) g.renderTooltip(font, tooltip, mx, my);
    }

    /** Vanilla Plus / GregTech Steel: the grey window, a header line, a row of tabs, one big display */
    private void frameClassic(GuiGraphics g, int mx, int my) {
        areaX = left + 8;
        areaW = W - 16;
        areaTop = top + 54;
        areaBottom = top + h - 6;
        // frame
        McStyle.window(g, left - 4, top - 4, W + 8, h + 8);
        // header
        g.renderItem(stack("gtapexadditions:structure_upgrader"), left + 4, top + 6);
        g.drawString(font, "Multiblock Configurator", left + 28, top + 6, skin.windowText, false);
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
        g.drawString(font, com.omnicrox.gtaa.client.status.McStyle.fit(font, data.machine(), 200), nameX, top + 19, skin.windowSoft, false);
        // chips: state + source
        GTAANetwork.Row status = row("status");
        boolean needed = status != null && status.verdict() == 2;
        boolean unformed = extra.contains("formed") && !extra.getBoolean("formed");
        if (unformed) note(g, left + W - 4, top + 6, "Not formed", skin.windowRed);
        else if (this.status != null && this.status.state().problem)
            note(g, left + W - 4, top + 6, this.status.state().label, skin.windowRed);
        else note(g, left + W - 4, top + 6, needed ? "Locked recipes" : "All good", needed ? skin.windowRed : skin.windowGreen);
        note(g, left + W - 4, top + 19, "Blocks from: " + (data.source().isEmpty() ? "inventory" : data.source()), skin.windowSoft);

        // tabs
        int tx = left + 2;
        for (int i = 0; i < tabs.size(); i++) {
            String label = tabs.get(i) + tabCount(tabs.get(i));
            int w = font.width(label) + 16;
            boolean sel = i == tab, over = in(mx, my, tx, top + 32, w, 18);
            McStyle.button(g, font, tx, top + 32, w, 18, label, over, true, sel);
            tabHit(tx, top + 32, w, 18, i);
            tx += w + 2;
        }
        McStyle.display(g, left - 1, contentTop() - 2, W + 2, contentBottom() - contentTop() + 4);
    }

    /** " 3" after a tab's name: how many things it lists */
    private String tabCount(String name) {
        return switch (name) {
            case "Blocks" -> " " + count("family");
            case "Hatches" -> " " + count("hatch");
            case "Modules" -> " " + count("module");
            case "Parts" -> " " + extra.getCompound("parts").getList("rows", 10).size();
            default -> "";
        };
    }

    // ------------------------------------------------------------------ tabs

    private int overview(GuiGraphics g, int mx, int my, int y, float pulse) {
        int x = areaX, w = areaW;
        GTAANetwork.Row status = row("status");
        if (status != null) {
            int ih = 0;
            for (String s : status.info()) ih += wrapHeight(s, w - 16);
            int vh = status.verdictText().isEmpty() ? 0 : wrapHeight(status.verdictText(), w - 16);
            int ch = 18 + ih + vh + 4;
            panel(g, x, y, w, ch, PANEL, status.verdict() == 2 ? PROB : EDGE);
            g.fill(x, y, x + 3, y + ch, verdictColor(status.verdict()));
            g.drawString(font, "Status", x + 9, y + 5, GOLD, false);
            int ly = y + 17;
            for (String s : status.info()) ly = wrap(g, s, x + 9, ly, w - 16, CREAM);
            wrap(g, status.verdictText(), x + 9, ly, w - 16, verdictColor(status.verdict()));
            y += ch + 8;
        }
        // big actions
        g.drawString(font, "Quick actions", x, y, MUTED, false);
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
            g.drawString(font, "Needs attention", x, y, RED, false);
            y += 12;
            for (GTAANetwork.Row r : need) {
                boolean over = in(mx, my, x, y, w, 20) && inContent(my);
                panel(g, x, y, w, 20, over ? PANEL_HI : PANEL, PROB);
                g.renderItem(stack(r.itemId()), x + 3, y + 2);
                g.drawString(font, r.kind().equals("hatch") ? r.current() : r.title(), x + 24, y + 6, CREAM, false);
                g.drawString(font, "open ›", x + w - 6 - font.width("open ›"), y + 6, CYAN, false);
                hits.add(new Hit(x, y, w, 20, null, tabs.indexOf(r.kind().equals("family") ? "Blocks" : "Hatches")));
                if (over) tip(r.verdictText());
                y += 23;
            }
        } else if (status == null) {
            g.drawString(font, "Nothing is blocking recipes. Upgrades only make it faster or bigger.", x, y, GREEN, false);
            y += 14;
        }
        return y + 4;
    }

    private int blocks(GuiGraphics g, int mx, int my, int y) {
        int x = areaX, w = areaW;
        for (GTAANetwork.Row r : rows("family")) {
            int perRow = Math.max(1, (w - 70) / (TILE + 6));
            int lines = Math.max(1, (r.choices().size() + perRow - 1) / perRow);
            int ch = 34 + lines * (TILE + 18);
            boolean overCard = in(mx, my, x, y, w, 20) && inContent(my);
            panel(g, x, y, w, ch, PANEL, r.verdict() == 2 ? PROB : EDGE);
            g.fill(x, y, x + 3, y + ch, verdictColor(r.verdict()));
            g.drawString(font, r.title(), x + 9, y + 5, CYAN, false);
            g.drawString(font, com.omnicrox.gtaa.client.status.McStyle.fit(font, r.current(), w - 140 - font.width(r.title())),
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
        panel(g, x, y, TILE, TILE, over ? PANEL_HI : TILE_BG, edge);
        if (current) g.renderOutline(x - 1, y - 1, TILE + 2, TILE + 2, GOLD_DIM);
        g.renderItem(stack(item), x + 4, y + 4);
        if (tag != null && !tag.isEmpty()) {
            int tc = tag.startsWith("★") ? GOLD : tag.startsWith("↓") ? RED : tag.startsWith("+") ? GREEN : CYAN;
            String t = com.omnicrox.gtaa.client.status.McStyle.fit(font, tag, TILE + 4);
            g.pose().pushPose();
            g.pose().translate(0, 0, 300);
            g.drawString(font, t, x + (TILE - font.width(t)) / 2, y - 11, tc, true);
            g.pose().popPose();
        }
        if (need > 0) {
            float f = Math.min(1f, have / (float) need);
            g.fill(x, y + TILE + 2, x + TILE, y + TILE + 5, skin.track);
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
        int x = areaX, w = areaW;
        GTAANetwork.Row ah = row("allhatches");
        if (ah != null && !ah.choices().isEmpty()) {
            var c = ah.choices().get(0);
            button(g, mx, my, x, y, w, 18, "⇅ " + c.label(), c.command(), true, true, c.hover());
            y += 24;
        }
        for (GTAANetwork.Row r : rows("hatch")) {
            int ch = 28;
            panel(g, x, y, w, ch, PANEL, r.verdict() == 2 ? PROB : EDGE);
            g.fill(x, y, x + 3, y + ch, verdictColor(r.verdict()));
            g.renderItem(stack(r.itemId()), x + 8, y + 6);
            g.drawString(font, com.omnicrox.gtaa.client.status.McStyle.fit(font, r.current(), 150), x + 28, y + 4, CREAM, false);
            g.drawString(font, com.omnicrox.gtaa.client.status.McStyle.fit(font, r.verdictText().isEmpty() ? verdictWord(r.verdict()) : r.verdictText(), 150),
                    x + 28, y + 15, verdictColor(r.verdict()), false);
            if (!r.choices().isEmpty()) {
                var c = r.choices().get(0);
                int bx = x + w - 150;
                g.drawString(font, "➜", bx - 12, y + 10, GOLD_DIM, false);
                boolean over = in(mx, my, bx, y + 4, 144, 20) && inContent(my);
                panel(g, bx, y + 4, 144, 20, over ? 0xFF245A34 : GREEN_BG, GREEN);
                g.renderItem(stack(c.itemId()), bx + 2, y + 6);
                int tagW = c.tag().isEmpty() ? 0 : font.width(c.tag()) + 6;
                g.drawString(font, com.omnicrox.gtaa.client.status.McStyle.fit(font, c.label(), 144 - 25 - tagW), bx + 21, y + 10, 0xFFDFFFE6, false);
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
        int x = areaX, w = areaW;
        GTAANetwork.Row r = row("stage");
        if (r == null) return y;
        int total = r.info().size();
        int cur;
        try { cur = Integer.parseInt(r.current().substring(0, r.current().indexOf('/'))); } catch (Exception e) { cur = 0; }
        g.drawString(font, "Stage " + cur + " of " + total, x, y, GOLD, false);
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
            int fill = done ? SEL : next ? (over ? 0xFF1C4C5C : 0xFF13323E) : over ? PANEL_HI : PANEL;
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
            g.drawString(font, "Build", x, y, GOLD_DIM, false);
            y += 12;
            for (var c : r.choices()) {
                button(g, mx, my, x, y, w, 16, c.label() + (c.tag().isEmpty() ? "" : "  " + c.tag()), c.command(), false, c.ok(), c.hover());
                y += 20;
            }
        }
        return y + 4;
    }

    private int modules(GuiGraphics g, int mx, int my, int y) {
        int x = areaX, w = areaW;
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
            g.drawString(font, com.omnicrox.gtaa.client.status.McStyle.fit(font, r.current(), w - 60 - font.width(r.title())), x + 32 + font.width(r.title()), y + 6, MUTED, false);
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
        g.drawString(font, sentence(t), x, y, GOLD_DIM, false);
        return y + 11;
    }

    private void kv(GuiGraphics g, int x, int y, int w, String k, String v, int vc) {
        g.drawString(font, k, x, y, MUTED, false);
        g.drawString(font, v, x + w - font.width(v), y, vc, false);
    }

    private int machine(GuiGraphics g, int mx, int my, int y) {
        int x = areaX, w = areaW;
        var s = status;
        var mt = extra.getCompound("machine");
        // status card
        int ch = 62;
        panel(g, x, y, w, ch, PANEL, s.state().problem ? PROB : EDGE);
        g.fill(x, y, x + 3, y + ch, 0xFF000000 | s.state().color);
        com.omnicrox.gtaa.client.status.StatusDraw.light(g, x + 9, y + 7, s.state());
        g.drawString(font, s.state().label, x + 18, y + 6, 0xFF000000 | s.state().color, false);
        String reason = s.reason().getString();
        if (!reason.equalsIgnoreCase(s.state().label))
            g.drawString(font, com.omnicrox.gtaa.client.status.McStyle.fit(font, reason, w - 30 - font.width(s.state().label)), x + 24 + font.width(s.state().label), y + 6, MUTED, false);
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
            g.drawString(font, com.omnicrox.gtaa.client.status.McStyle.fit(font, text, w - 110), x, y + 4, locked.isEmpty() ? CREAM : CYAN, false);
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
                panel(g, cx, cy, cell, cell, sel ? SEL : over ? PANEL_HI : TILE_BG, sel ? GOLD : EDGE);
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
        String clipText = clip.isEmpty() ? "Copy batch, voiding, overclock, mode, lock and circuit to other machines."
                : "Copied from " + clip + (mt.getBoolean("clipSame") ? "" : " (another machine: mode, lock and circuit stay)");
        g.drawString(font, com.omnicrox.gtaa.client.status.McStyle.fit(font, clipText, w), x, y, MUTED, false);
        if (font.width(clipText) > w && in(mx, my, x, y, w, 10) && inContent(my)) tip(clipText);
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
        int x = areaX, w = areaW;
        var rows = extra.getCompound("parts").getList("rows", 10);
        for (int i = 0; i < rows.size(); i++) {
            var r = rows.getCompound(i);
            int ch = 24;
            boolean over = in(mx, my, x, y, w - 120, ch) && inContent(my);
            panel(g, x, y, w, ch, over ? PANEL_HI : PANEL, EDGE);
            g.renderItem(stack(r.getString("item")), x + 4, y + 4);
            g.drawString(font, com.omnicrox.gtaa.client.status.McStyle.fit(font, r.getString("name"), w - 150), x + 24, y + 3, CREAM, false);
            g.drawString(font, com.omnicrox.gtaa.client.status.McStyle.fit(font, r.getString("sum"), w - 150), x + 24, y + 13, MUTED, false);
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
        int x = areaX, w = areaW;
        var sc = extra.getCompound("scan");
        long missing = sc.getLong("missing"), wrong = sc.getLong("wrong");
        int ch = 34;
        panel(g, x, y, w, ch, PANEL, missing + wrong > 0 ? PROB : EDGE);
        g.fill(x, y, x + 3, y + ch, missing + wrong > 0 ? RED : GREEN);
        g.drawString(font, "Structure", x + 9, y + 5, GOLD, false);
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
        y += 24;
        if (sc.contains("me")) y = meOrder(g, mx, my, x, y, w, sc.getCompound("me"));
        y += 4;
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
                g.drawString(font, com.omnicrox.gtaa.client.status.McStyle.fit(font, st.getHoverName().getString(), colW - 70), cx + 22, y + 3, CREAM, false);
                String cnt = shortNum(have) + " / " + shortNum(want);
                g.drawString(font, cnt, cx + colW - 4 - font.width(cnt), y + 3, have >= want ? GREEN : AMBER, false);
                float f = Math.min(1f, have / (float) Math.max(1, want));
                g.fill(cx + 22, y + 15, cx + colW - 4, y + 18, skin.track);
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
                g.fill(x, y, x + 3, y + 22, empty ? 0xFF55AAFF : RED);
                if (!s.getString("item").isEmpty()) {
                    g.pose().pushPose();
                    g.pose().translate(x + 6, y - 1, 0);
                    g.pose().scale(0.75f, 0.75f, 1);
                    g.renderItem(stack(s.getString("item")), 0, 0);
                    g.pose().popPose();
                }
                String want = s.getString("item").isEmpty() ? "?" : stack(s.getString("item")).getHoverName().getString();
                String line = empty ? "Empty, needs " + want : "Wrong: " + s.getString("found") + ", needs " + want;
                g.drawString(font, com.omnicrox.gtaa.client.status.McStyle.fit(font, line, w - 24), x + 22, y + 2, empty ? CREAM : 0xFFFFB0B0, false);
                g.drawString(font, com.omnicrox.gtaa.client.status.McStyle.fit(font, s.getString("where"), w - 24), x + 22, y + 12, MUTED, false);
                y += 25;
            }
        }
        return y + 4;
    }

    /** AE2: "Order missing from ME" and the order's lines (only drawn when AE2 is installed) */
    private int meOrder(GuiGraphics g, int mx, int my, int x, int y, int w, net.minecraft.nbt.CompoundTag me) {
        String why = me.getString("why");
        var order = me.getCompound("order");
        var lines = order.getList("lines", 10);
        int bw = (w - 6) / 2;
        button(g, mx, my, x, y, bw, 20, "\u25A3 Order missing from ME", why.isEmpty() ? base() + " meorder" : null, !why.isEmpty() ? false : lines.isEmpty(), true,
                why.isEmpty() ? "Takes what you carry and what the ME network has, and sends the rest to autocrafting:\none crafting job per block type."
                        : why, true);
        marks.add("meorder", x, y, bw, 20);
        button(g, mx, my, x + bw + 6, y, bw, 20, "\u2692 Place everything", lines.isEmpty() ? null : base() + " build", !lines.isEmpty(), true,
                "Places every empty spot from your inventory and the ME network (crafted blocks arrive in the network).", true);
        marks.add("placeall", x + bw + 6, y, bw, 20);
        y += 24;
        if (lines.isEmpty()) return y;
        int stock = 0, crafting = 0, cant = 0;
        for (int i = 0; i < lines.size(); i++) {
            var l = lines.getCompound(i);
            switch (l.getString("state")) {
                case "STOCK" -> stock++;
                case "CRAFTING", "CALCULATING" -> crafting++;
                default -> cant++;
            }
        }
        y = sectionTitle(g, "ME ORDER: " + stock + " in stock, " + crafting + " crafting, " + cant + " can't be made", x, y);
        for (int i = 0; i < lines.size(); i++) {
            var l = lines.getCompound(i);
            String state = l.getString("state");
            long have = l.getLong("have"), need = l.getInt("need"), req = l.getLong("requested");
            boolean ready = have >= need;
            String text;
            int col;
            switch (state) {
                case "STOCK" -> { text = "In stock"; col = GREEN; }
                case "CALCULATING" -> { text = "Working out the crafting..."; col = AMBER; }
                case "CRAFTING" -> {
                    text = ready ? "Crafted, ready" : req > 0 ? "Crafting " + l.getLong("craft") + " (" + req + " to go)" : "Crafting job ended";
                    col = ready ? GREEN : AMBER;
                }
                case "NO_PATTERN" -> { text = "No pattern in the network"; col = RED; }
                case "MISSING" -> { text = "Can't craft: " + l.getString("note"); col = RED; }
                default -> { text = "Can't start: " + l.getString("note"); col = RED; }
            }
            panel(g, x, y, w, 20, PANEL, EDGE);
            g.fill(x, y, x + 3, y + 20, col);
            ItemStack st = stack(l.getString("item"));
            g.renderItem(st, x + 5, y + 2);
            String cnt = (have > 99999 ? "99999+" : Long.toString(have)) + " / " + need;
            g.drawString(font, McStyle.fit(font, st.getHoverName().getString(), Math.max(20, w / 2 - font.width(cnt) - 32)), x + 24, y + 6, CREAM, false);
            g.drawString(font, cnt, x + w / 2 - font.width(cnt), y + 6, ready ? GREEN : CREAM, false);
            g.drawString(font, McStyle.fit(font, text, w / 2 - 10), x + w / 2 + 6, y + 6, col, false);
            marks.add("orderline", x, y, w, 20);
            if (in(mx, my, x, y, w, 20) && inContent(my)) tip(st.getHoverName().getString() + "\nNeeded " + need + ", you and the network have " + have
                    + (l.getLong("craft") > 0 ? "\nOrdered: " + l.getLong("craft") : "") + "\n" + text);
            y += 22;
        }
        // keep the numbers fresh while AE2 still works on it
        if (order.getBoolean("pending")) {
            long now = System.currentTimeMillis();
            if (refreshAt == 0) refreshAt = now + 2000;
            else if (now >= refreshAt) {
                refreshAt = now + 2000;
                String cmd = base() + " check";
                minecraft.player.connection.sendCommand(cmd.substring(1));
            }
        }
        return y + 2;
    }

    private long refreshAt;

    // ------------------------------------------------------------------ own layouts: shared

    private static final com.omnicrox.gtaa.config.GuiStyle NIGHT = com.omnicrox.gtaa.config.GuiStyle.APEX_NIGHT,
            PHOS = com.omnicrox.gtaa.config.GuiStyle.PHOSPHOR, BLUE = com.omnicrox.gtaa.config.GuiStyle.BLUEPRINT;
    private static final int P_ON = 0xFF46FF7A, P_DIM = 0xFF1E9E46, P_DARK = 0xFF0C3D1C, P_AMBER = 0xFFFFB000;
    private static final int B_LINE = 0xFF63BCE8, B_TEXT = 0xFFE4F5FF, B_SOFT = 0xFF86B3D6, B_GOLD = 0xFFFFC14D, B_FILL = 0xFF0C2340;

    /** an upgrade the screen suggests: the row and the next tier of it */
    private record Suggest(GTAANetwork.Row row, GTAANetwork.Choice next) {
        String title() {
            String t = row.kind().equals("hatch") ? "Hatch" : row.title();
            int x = t.indexOf(" \u00d7");
            return x > 0 ? t.substring(0, x) : t;
        }

        String change() {
            return row.current() + " -> " + next.label();
        }

        String why() {
            String first = next.hover() == null ? "" : next.hover().split("\n")[0];
            String tag = next.tag() == null || next.tag().isEmpty() || next.tag().equals("\u2605") ? "" : next.tag() + "  ";
            String have = next.need() > 0 ? "  (you have " + next.have() + " of " + next.need() + ")" : "";
            return tag + first + have;
        }
    }

    /** every family / hatch row with a better tier: the first upgrade of each, rows that unlock recipes first */
    private List<Suggest> suggestions() {
        List<Suggest> out = new ArrayList<>();
        for (GTAANetwork.Row r : data.rows()) {
            if (!r.kind().equals("family") && !r.kind().equals("hatch")) continue;
            for (GTAANetwork.Choice c : r.choices()) {
                if (c.command() == null || c.tag().startsWith("\u2193") || c.label().equals(r.current())) continue;
                out.add(new Suggest(r, c));
                break;
            }
        }
        out.sort(java.util.Comparator.comparingInt((Suggest a) -> -a.row().verdict()));
        return out;
    }

    /** the big actions besides the single upgrades: label, command, hover, primary */
    private List<String[]> actions() {
        List<String[]> actions = new ArrayList<>();
        GTAANetwork.Row all = row("all");
        if (all != null && !all.choices().isEmpty())
            actions.add(new String[] { "Upgrade everything", all.choices().get(0).command(), all.choices().get(0).hover(), "1" });
        actions.add(new String[] { "Fill missing blocks", base() + " build",
                "Places every block of the structure that is missing or wrong, from your inventory" +
                        (data.source().contains("ME") ? " and the ME network" : "") + ".", "0" });
        GTAANetwork.Row stage = row("stage");
        if (stage != null && !stage.choices().isEmpty()) {
            var c = stage.choices().get(0);
            actions.add(new String[] { c.label(), c.command(), c.hover(), "0" });
        }
        GTAANetwork.Row ah = row("allhatches");
        if (ah != null && !ah.choices().isEmpty())
            actions.add(new String[] { ah.choices().get(0).label() + " hatches", ah.choices().get(0).command(), ah.choices().get(0).hover(), "0" });
        return actions;
    }

    private String source() {
        return data.source().isEmpty() ? "Inventory" : data.source();
    }

    /** the machine's position from the screen's command ("/gtapexadditions upgrade x y z") */
    private String posText() {
        String[] p = base().trim().split(" ");
        return p.length >= 3 ? p[p.length - 3] + "," + p[p.length - 2] + "," + p[p.length - 1] : "";
    }

    private boolean unformed() {
        return extra.contains("formed") && !extra.getBoolean("formed");
    }

    /** the state line: Running / Not formed / Locked recipes / All good, and its colour in this style */
    private String stateLabel() {
        if (unformed()) return "Not formed";
        if (status != null) return status.state().label;
        GTAANetwork.Row st = row("status");
        return st != null && st.verdict() == 2 ? "Locked recipes" : "All good";
    }

    private int stateColor() {
        if (unformed()) return laid == PHOS ? P_AMBER : RED;
        if (status != null) return com.omnicrox.gtaa.client.status.LayoutDraw.color(laid, status.state());
        GTAANetwork.Row st = row("status");
        return st != null && st.verdict() == 2 ? RED : GREEN;
    }

    /** the icon a tab shows in the Night sidebar */
    private ItemStack tabIcon(String name) {
        return switch (name) {
            case "Machine" -> com.gregtechceu.gtceu.common.item.IntCircuitBehaviour.stack(1);
            case "Parts" -> {
                var rows = extra.getCompound("parts").getList("rows", 10);
                yield rows.isEmpty() ? stack(data.machineItem()) : stack(rows.getCompound(0).getString("item"));
            }
            case "Blocks" -> rows("family").isEmpty() ? ItemStack.EMPTY : stack(rows("family").get(0).itemId());
            case "Hatches" -> rows("hatch").isEmpty() ? ItemStack.EMPTY : stack(rows("hatch").get(0).itemId());
            case "Modules" -> rows("module").isEmpty() ? ItemStack.EMPTY : stack(rows("module").get(0).itemId());
            case "Growth", "Structure" -> stack("gtapexadditions:structure_upgrader");
            default -> stack(data.machineItem());
        };
    }

    /** a button outside the scrolled content (sidebar, footer, pinned bar) */
    private void freeButton(GuiGraphics g, int mx, int my, int x, int y, int w, int hh, String label, String command, boolean primary,
                            String hover, String mark) {
        boolean over = in(mx, my, x, y, w, hh);
        skin.button(g, font, x, y, w, hh, label, over, command != null, primary);
        if (command != null) hits.add(new Hit(x, y, w, hh, command, -1, false, true));
        if (mark != null) marks.add(mark, x, y, w, hh);
        if (over && hover != null && !hover.isEmpty()) tip(hover);
    }

    private void tabHit(int x, int y, int w, int hh, int i) {
        hits.add(new Hit(x, y, w, hh, null, i, false, true));
        marks.add("tab", x, y, w, hh);
    }

    /** a part card: click goes to the Parts tab */
    private int partsTab() {
        return tabs.indexOf("Parts");
    }

    // ------------------------------------------------------------------ Apex Night

    private void frameNight(GuiGraphics g, int mx, int my) {
        int sw = 108;
        skin.window(g, left - 4, top - 4, W + 8, h + 8);
        g.fill(left - 3, top - 3, left + sw, top + h + 3, 0xFF131622);
        g.fill(left + sw, top - 3, left + sw + 1, top + h + 3, 0xFF2A3150);
        g.renderItem(stack("gtapexadditions:structure_upgrader"), left + 2, top + 3);
        g.drawString(font, "CONFIGURATOR", left + 21, top + 4, GOLD, false);
        g.drawString(font, "Multiblock", left + 21, top + 14, MUTED, false);
        for (int i = 0; i < tabs.size(); i++) {
            int y = top + 30 + i * 21;
            boolean sel = i == tab, over = in(mx, my, left - 2, y, sw, 19);
            if (sel) g.fill(left - 2, y, left + sw - 2, y + 19, 0xFF232A40);
            else if (over) g.fill(left - 2, y, left + sw - 2, y + 19, 0xFF1A1E2E);
            if (sel) g.fill(left - 2, y, left, y + 19, GOLD);
            ItemStack icon = tabIcon(tabs.get(i));
            if (!icon.isEmpty()) g.renderItem(icon, left + 3, y + 2);
            g.drawString(font, tabs.get(i) + tabCount(tabs.get(i)), left + 23, y + 6, sel ? CREAM : MUTED, false);
            tabHit(left - 2, y, sw, 19, i);
        }
        g.drawString(font, "Blocks from", left + 4, top + h - 22, MUTED, false);
        g.drawString(font, McStyle.fit(font, source(), sw - 8), left + 4, top + h - 11, CREAM, false);
        // header of the content side
        int x0 = left + sw + 10;
        com.omnicrox.gtaa.client.status.LayoutDraw.item(g, stack(data.machineItem()), x0, top + 2, 1.5f);
        g.drawString(font, com.omnicrox.gtaa.client.status.LayoutDraw.bold(McStyle.fit(font, data.machine(), W - sw - 50)), x0 + 30, top + 3, CREAM, false);
        com.omnicrox.gtaa.client.status.LayoutDraw.chip(g, font, x0 + 30, top + 14, stateLabel().toUpperCase(java.util.Locale.ROOT), 0xFF10121A, stateColor());
        boolean overview = tabs.get(tab).equals("Overview");
        areaX = x0;
        areaW = left + W - 6 - x0;
        areaTop = top + 30;
        areaBottom = top + h - (overview ? 26 : 2);
        if (overview) {
            List<String[]> acts = actions();
            int by = top + h - 20, n = Math.min(2, acts.size()), bw = (areaW - 4 * (n - 1)) / n;
            for (int i = 0; i < n; i++) {
                String[] a = acts.get(i);
                freeButton(g, mx, my, areaX + i * (bw + 4), by, bw, 18, a[0], a[1], a[3].equals("1"), a[2], "action");
            }
        }
    }

    private int overviewNight(GuiGraphics g, int mx, int my, int y) {
        int x = areaX, w = areaW;
        var s = status;
        if (s != null) {
            int cw3 = (w - 8) / 3;
            String[][] cards = {
                    { "RECIPE", com.omnicrox.gtaa.client.status.LayoutDraw.recipe(s).isEmpty() ? "-" : com.omnicrox.gtaa.client.status.LayoutDraw.recipe(s) },
                    { "POWER", s.eut() != 0 ? com.omnicrox.gtaa.client.status.StatusDraw.num(Math.abs(s.eut())) + " EU/t"
                            : s.maxVoltage() > 0 ? "up to " + com.gregtechceu.gtceu.api.GTValues.VN[com.gregtechceu.gtceu.utils.GTUtil.getTierByVoltage(s.maxVoltage())] : "-" },
                    { s.duration() > 0 ? "TIME LEFT" : "UPTIME", s.duration() > 0 ? com.omnicrox.gtaa.client.status.StatusDraw.time(s.ticksLeft())
                            : Math.round(s.stats().uptime * 100) + "%" } };
            for (int i = 0; i < 3; i++) {
                int cx = x + i * (cw3 + 4);
                com.omnicrox.gtaa.client.status.LayoutDraw.rounded(g, cx, y, cw3, 24, PANEL, EDGE);
                g.drawString(font, cards[i][0], cx + 5, y + 3, MUTED, false);
                g.drawString(font, McStyle.fit(font, cards[i][1], cw3 - 10), cx + 5, y + 13, CREAM, false);
            }
            y += 28;
            if (s.duration() > 0) {
                String pc = Math.round(s.progressFraction() * 100) + "%";
                com.omnicrox.gtaa.client.status.LayoutDraw.gradientBar(g, x, y + 2, w - font.width(pc) - 6, 3, s.progressFraction());
                g.drawString(font, pc, x + w - font.width(pc), y, CYAN, false);
                y += 12;
            }
        }
        GTAANetwork.Row st = row("status");
        if (st != null && !st.verdictText().isEmpty()) y = wrap(g, st.verdictText(), x, y, w, verdictColor(st.verdict())) + 4;
        List<Suggest> sug = suggestions();
        g.drawString(font, "SUGGESTED UPGRADES", x, y, GOLD, false);
        y += 12;
        if (sug.isEmpty()) {
            g.drawString(font, "Nothing to upgrade here.", x, y, MUTED, false);
            y += 12;
        }
        for (Suggest sg : sug) {
            int ch = 26;
            boolean overCard = in(mx, my, x, y, w - 70, ch) && inContent(my);
            com.omnicrox.gtaa.client.status.LayoutDraw.rounded(g, x, y, w, ch, overCard ? PANEL_HI : PANEL, sg.row().verdict() == 2 ? PROB : EDGE);
            g.renderItem(stack(sg.next().itemId()), x + 4, y + 5);
            g.drawString(font, McStyle.fit(font, sg.title() + ": " + sg.change(), w - 96), x + 24, y + 4, CREAM, false);
            g.drawString(font, McStyle.fit(font, sg.why(), w - 96), x + 24, y + 15, sg.row().verdict() == 2 ? RED : MUTED, false);
            button(g, mx, my, x + w - 66, y + 5, 62, 16, "Upgrade", sg.next().command(), false, true, sg.next().hover());
            marks.add("upgrade", x + w - 66, y + 5, 62, 16);
            if (overCard) tip(String.join("\n", sg.row().info()) + (sg.row().verdictText().isEmpty() ? "" : "\n" + sg.row().verdictText()));
            y += ch + 4;
        }
        List<String[]> acts = actions();
        if (acts.size() > 2) {
            int bw = (w - 4) / 2;
            for (int i = 2; i < acts.size(); i++) {
                String[] a = acts.get(i);
                button(g, mx, my, x + ((i - 2) % 2) * (bw + 4), y, bw, 18, a[0], a[1], false, true, a[2]);
                if (i % 2 == 1 || i == acts.size() - 1) y += 22;
            }
        }
        var parts = extra.getCompound("parts").getList("rows", 10);
        if (!parts.isEmpty()) {
            y += 4;
            g.drawString(font, "PARTS", x, y, GOLD, false);
            String n = parts.size() + (parts.size() == 1 ? " part" : " parts");
            g.drawString(font, n, x + w - font.width(n), y, MUTED, false);
            y += 12;
            int cols = 3, pw = (w - 8) / cols;
            for (int i = 0; i < parts.size(); i++) {
                var r = parts.getCompound(i);
                int px = x + (i % cols) * (pw + 4), py = y + (i / cols) * 26;
                boolean over = in(mx, my, px, py, pw, 22) && inContent(my);
                com.omnicrox.gtaa.client.status.LayoutDraw.rounded(g, px, py, pw, 22, over ? PANEL_HI : PANEL, EDGE);
                g.renderItem(stack(r.getString("item")), px + 3, py + 3);
                g.drawString(font, McStyle.fit(font, r.getString("name"), pw - 26), px + 22, py + 3, CREAM, false);
                g.drawString(font, McStyle.fit(font, r.getString("sum"), pw - 26), px + 22, py + 12, MUTED, false);
                hits.add(new Hit(px, py, pw, 22, null, partsTab()));
                marks.add("part", px, py, pw, 22);
                if (over) tip(r.getString("name") + "\n" + r.getString("sum") + "\n\u00a7eClick for the Parts tab");
            }
            y += ((parts.size() + cols - 1) / cols) * 26;
        }
        return y + 4;
    }

    // ------------------------------------------------------------------ Phosphor Terminal

    private void framePhosphor(GuiGraphics g, int mx, int my) {
        skin.window(g, left - 4, top - 4, W + 8, h + 8);
        String title = "CONFIG.EXE";
        g.fill(left + 6, top - 6, left + 14 + font.width(title), top - 1, 0xFF030A05);
        g.drawString(font, title, left + 10, top - 8, P_ON, false);
        g.drawString(font, "> MULTIBLOCK CONFIGURATOR", left + 6, top + 4, P_ON, false);
        String target = "  TARGET: " + data.machine().toUpperCase(java.util.Locale.ROOT) + " @ " + posText();
        g.drawString(font, McStyle.fit(font, target, W - 20 - font.width(stateLabel())), left + 6, top + 14, P_DIM, false);
        String st = stateLabel().toUpperCase(java.util.Locale.ROOT);
        g.drawString(font, st, left + W - 6 - font.width(st), top + 14, stateColor(), false);
        int tx = left + 6;
        for (int i = 0; i < tabs.size(); i++) {
            String t = "[" + (i + 1) + "] " + tabs.get(i).toUpperCase(java.util.Locale.ROOT) + (tabCount(tabs.get(i)).isEmpty() ? "" : "(" + tabCount(tabs.get(i)).trim() + ")");
            int w = font.width(t);
            boolean sel = i == tab, over = in(mx, my, tx - 2, top + 25, w + 4, 11);
            if (sel) g.fill(tx - 2, top + 25, tx + w + 2, top + 36, P_ON);
            else if (over) g.fill(tx - 2, top + 25, tx + w + 2, top + 36, 0xFF0B2414);
            g.drawString(font, t, tx, top + 27, sel ? 0xFF030A05 : P_DIM, false);
            tabHit(tx - 2, top + 25, w + 4, 11, i);
            tx += w + 12;
        }
        g.fill(left + 4, top + 39, left + W - 4, top + 40, P_DARK);
        areaX = left + 8;
        areaW = W - 16;
        areaTop = top + 42;
        areaBottom = top + h - 30;
        int fy = top + h - 28;
        g.fill(left + 4, fy, left + W - 4, fy + 1, P_DARK);
        int fx = left + 6;
        GTAANetwork.Row all = row("all");
        fx = hotkey(g, mx, my, fx, fy + 4, "[A] UPGRADE ALL", all == null || all.choices().isEmpty() ? null : all.choices().get(0).command(), "hotkey");
        fx = hotkey(g, mx, my, fx, fy + 4, "[F] FILL MISSING", base() + " build", "hotkey");
        fx = hotkey(g, mx, my, fx, fy + 4, "[\u2191\u2193] SELECT [ENTER] RUN", null, null);
        hotkey(g, mx, my, fx, fy + 4, "[ESC] EXIT", null, null);
        g.drawString(font, ">", left + 6, top + h - 13, P_ON, false);
        if ((System.currentTimeMillis() / 500) % 2 == 0) g.drawString(font, "_", left + 14, top + h - 13, P_ON, false);
    }

    private int hotkey(GuiGraphics g, int mx, int my, int x, int y, String text, String command, String mark) {
        int w = font.width(text);
        boolean over = command != null && in(mx, my, x - 1, y - 1, w + 2, 10);
        if (over) g.fill(x - 1, y - 1, x + w + 1, y + 9, P_ON);
        g.drawString(font, text, x, y, over ? 0xFF030A05 : command != null || mark == null ? P_ON : P_DARK, false);
        if (command != null) hits.add(new Hit(x - 1, y - 1, w + 2, 10, command, -1, false, true));
        if (mark != null) marks.add(mark, x - 1, y - 1, w + 2, 10);
        return x + w + 12;
    }

    private int overviewPhosphor(GuiGraphics g, int mx, int my, int y) {
        int x = areaX, w = areaW, col = 72;
        var s = status;
        if (s != null) {
            String r = com.omnicrox.gtaa.client.status.LayoutDraw.recipe(s);
            com.omnicrox.gtaa.client.status.LayoutDraw.leader(g, font, x, y, col, "STATUS", s.state().label.toUpperCase(java.util.Locale.ROOT), P_DIM,
                    com.omnicrox.gtaa.client.status.LayoutDraw.color(PHOS, s.state()));
            y += 10;
            com.omnicrox.gtaa.client.status.LayoutDraw.leader(g, font, x, y, col, "RECIPE", r.isEmpty() ? "-" : McStyle.fit(font, r.toUpperCase(java.util.Locale.ROOT), w - col), P_DIM, P_ON);
            y += 10;
            if (s.duration() > 0) {
                g.drawString(font, "PROGRESS", x, y, P_DIM, false);
                int bw = com.omnicrox.gtaa.client.status.LayoutDraw.asciiBar(g, font, x + col, y, 30, s.progressFraction(), P_ON, P_DARK);
                g.drawString(font, Math.round(s.progressFraction() * 100) + "%  " + com.omnicrox.gtaa.client.status.StatusDraw.time(s.ticksLeft()).toUpperCase(java.util.Locale.ROOT) + " LEFT",
                        x + col + bw + 4, y, P_ON, false);
                y += 10;
            }
            com.omnicrox.gtaa.client.status.LayoutDraw.leader(g, font, x, y, col, "POWER", s.eut() != 0 ? com.omnicrox.gtaa.client.status.StatusDraw.num(Math.abs(s.eut())) + " EU/T"
                    : s.maxVoltage() > 0 ? "UP TO " + com.gregtechceu.gtceu.api.GTValues.VN[com.gregtechceu.gtceu.utils.GTUtil.getTierByVoltage(s.maxVoltage())] : "-", P_DIM, P_ON);
            y += 10;
            if (s.parallels() > 1) {
                com.omnicrox.gtaa.client.status.LayoutDraw.leader(g, font, x, y, col, "PARALLELS", com.omnicrox.gtaa.client.status.StatusDraw.num(s.parallels()), P_DIM, P_ON);
                y += 10;
            }
            com.omnicrox.gtaa.client.status.LayoutDraw.leader(g, font, x, y, col, "UPTIME", Math.round(s.stats().uptime * 100) + "%", P_DIM, P_ON);
            y += 12;
        }
        GTAANetwork.Row st = row("status");
        if (st != null) {
            for (String line : st.info()) y = wrap(g, line.toUpperCase(java.util.Locale.ROOT), x, y, w, P_DIM);
            if (!st.verdictText().isEmpty()) y = wrap(g, st.verdictText().toUpperCase(java.util.Locale.ROOT), x, y, w, st.verdict() == 2 ? 0xFFFF4848 : P_ON);
            y += 4;
        }
        List<Suggest> sug = suggestions();
        g.drawString(font, "> UPGRADES AVAILABLE: " + sug.size(), x, y, P_AMBER, false);
        y += 12;
        for (Suggest sg : sug) {
            String t = sg.title().toUpperCase(java.util.Locale.ROOT);
            g.drawString(font, McStyle.fit(font, t, 62), x + 6, y, sg.row().verdict() == 2 ? 0xFFFF4848 : P_ON, false);
            g.drawString(font, McStyle.fit(font, sg.change().toUpperCase(java.util.Locale.ROOT), w - 150), x + 72, y, P_ON, false);
            g.drawString(font, McStyle.fit(font, sg.why().toUpperCase(java.util.Locale.ROOT), w - 150), x + 72, y + 10, P_DIM, false);
            button(g, mx, my, x + w - 70, y + 1, 68, 16, "[U]PGRADE", sg.next().command(), false, true, sg.next().hover());
            marks.add("upgrade", x + w - 70, y + 1, 68, 16);
            y += 22;
        }
        List<String[]> acts = actions();
        if (acts.size() > 2) {
            g.drawString(font, "> MORE", x, y, P_AMBER, false);
            y += 12;
            for (int i = 2; i < acts.size(); i++) {
                String[] a = acts.get(i);
                button(g, mx, my, x + 6, y, Math.min(w - 12, font.width(a[0].toUpperCase(java.util.Locale.ROOT)) + 16), 14, a[0], a[1], false, true, a[2]);
                y += 17;
            }
        }
        var parts = extra.getCompound("parts").getList("rows", 10);
        if (!parts.isEmpty()) {
            y += 2;
            g.drawString(font, "> PARTS", x, y, P_AMBER, false);
            y += 12;
            int colW = (w - 6) / 2;
            for (int i = 0; i < parts.size(); i++) {
                var r = parts.getCompound(i);
                int px = x + 6 + (i % 2) * colW, py = y + (i / 2) * 11;
                String t = String.format("%02d ", i + 1) + r.getString("name").toUpperCase(java.util.Locale.ROOT);
                boolean over = in(mx, my, px, py - 1, colW - 4, 10) && inContent(my);
                g.drawString(font, McStyle.fit(font, t, colW - 6), px, py, over ? P_ON : P_DIM, false);
                hits.add(new Hit(px, py - 1, colW - 4, 10, null, partsTab()));
                marks.add("part", px, py - 1, colW - 4, 10);
                if (over) tip(r.getString("name") + "\n" + r.getString("sum") + "\n\u00a7eClick for the Parts tab");
            }
            y += ((parts.size() + 1) / 2) * 11;
        }
        return y + 4;
    }

    /** Phosphor: an inverse frame and a blinking ">" on the thing Enter would press */
    private void drawCursor(GuiGraphics g) {
        List<Hit> f = new ArrayList<>();
        for (Hit hit : hits) if (hit.command != null) f.add(hit);
        if (cursor < 0 || f.isEmpty()) return;
        cursor = Math.min(cursor, f.size() - 1);
        Hit c = f.get(cursor);
        // keep it in view
        if (cursorMoved && !c.anywhere) {
            if (c.y < contentTop()) scroll = Math.max(0, scroll - (contentTop() - c.y) - 4);
            else if (c.y + c.h > contentBottom()) scroll += c.y + c.h - contentBottom() + 4;
        }
        cursorMoved = false;
        if (!c.anywhere && (c.y + c.h <= contentTop() || c.y >= contentBottom())) return;
        g.pose().pushPose();
        g.pose().translate(0, 0, 300);
        com.omnicrox.gtaa.client.status.LayoutDraw.outline(g, c.x - 2, c.y - 2, c.w + 4, c.h + 4, P_ON);
        if ((System.currentTimeMillis() / 400) % 2 == 0) g.drawString(font, ">", c.x - 8, c.y + (c.h - 8) / 2, P_ON, false);
        g.pose().popPose();
    }

    // ------------------------------------------------------------------ Blueprint

    private void frameBlueprint(GuiGraphics g, int mx, int my) {
        skin.window(g, left - 4, top - 4, W + 8, h + 8);
        g.fill(left + 6, top + 6, left + 40, top + 40, B_FILL);
        com.omnicrox.gtaa.client.status.LayoutDraw.outline(g, left + 6, top + 6, 34, 34, B_LINE);
        com.omnicrox.gtaa.client.status.LayoutDraw.item(g, stack(data.machineItem()), left + 7, top + 7, 2f);
        g.drawString(font, com.omnicrox.gtaa.client.status.LayoutDraw.bold(McStyle.fit(font, data.machine().toUpperCase(java.util.Locale.ROOT), W - 60)), left + 46, top + 6, B_TEXT, false);
        List<String> sub = new ArrayList<>();
        if (status != null && status.maxVoltage() > 0)
            sub.add(com.gregtechceu.gtceu.api.GTValues.VN[com.gregtechceu.gtceu.utils.GTUtil.getTierByVoltage(status.maxVoltage())]);
        int nParts = extra.getCompound("parts").getList("rows", 10).size();
        if (nParts > 0) sub.add(nParts + " PARTS");
        if (count("family") > 0) sub.add(count("family") + " BLOCK FAMILIES");
        sub.add(stateLabel().toUpperCase(java.util.Locale.ROOT));
        g.drawString(font, McStyle.fit(font, String.join("  /  ", sub), W - 60), left + 46, top + 17, B_SOFT, false);
        int tx = left + 46;
        for (int i = 0; i < tabs.size(); i++) {
            String t = tabs.get(i).toUpperCase(java.util.Locale.ROOT) + tabCount(tabs.get(i));
            int w = font.width(t) + 10;
            boolean sel = i == tab, over = in(mx, my, tx, top + 28, w, 13);
            g.fill(tx, top + 28, tx + w, top + 41, sel ? 0xFF3A3110 : over ? 0xFF1A4470 : 0xFF12355E);
            com.omnicrox.gtaa.client.status.LayoutDraw.outline(g, tx, top + 28, w, 13, sel ? B_GOLD : B_LINE);
            g.drawString(font, t, tx + 5, top + 31, sel ? B_GOLD : B_TEXT, false);
            tabHit(tx, top + 28, w, 13, i);
            tx += w + 3;
        }
        areaX = left + 8;
        areaW = W - 16;
        areaTop = top + 48;
        areaBottom = top + h - 34;
        g.drawString(font, McStyle.fit(font, "BLOCKS FROM: " + source().toUpperCase(java.util.Locale.ROOT), W - 200), left + 8, top + h - 20, B_SOFT, false);
        // title block: a click turns to the next sheet (= tab)
        int w = 172, hh = 26, x = left + W - 8 - w, y = top + h - 8 - hh, split = x + w - 46;
        boolean over = in(mx, my, x, y, w, hh);
        g.fill(x, y, x + w, y + hh, over ? 0xFF12355E : B_FILL);
        com.omnicrox.gtaa.client.status.LayoutDraw.outline(g, x, y, w, hh, B_LINE);
        g.fill(x, y + 13, x + w, y + 14, B_LINE);
        g.fill(split, y, split + 1, y + hh, B_LINE);
        g.drawString(font, "CONFIGURATOR", x + 4, y + 3, B_TEXT, false);
        g.drawString(font, "APEX ASCENSION", x + 4, y + 16, B_SOFT, false);
        g.drawString(font, "SHEET", split + 4, y + 3, B_SOFT, false);
        g.drawString(font, (tab + 1) + " / " + tabs.size(), split + 4, y + 16, B_TEXT, false);
        hits.add(new Hit(x, y, w, hh, null, (tab + 1) % tabs.size(), false, true));
        marks.add("sheet", x, y, w, hh);
        if (over) tip("Sheet " + (tab + 1) + " of " + tabs.size() + ": " + tabs.get(tab) + "\n\u00a7eClick for the next sheet");
    }

    private int overviewBlueprint(GuiGraphics g, int mx, int my, int y) {
        int x = areaX, w = areaW;
        y += 4;
        var s = status;
        GTAANetwork.Row st = row("status");
        int sh = 22 + (st != null && !st.verdictText().isEmpty() ? wrapHeight(st.verdictText(), w - 16) : 0);
        com.omnicrox.gtaa.client.status.LayoutDraw.labelBox(g, font, x, y, w, sh, "STATUS", B_LINE, B_SOFT, 0);
        String line = stateLabel().toUpperCase(java.util.Locale.ROOT);
        if (s != null && !com.omnicrox.gtaa.client.status.LayoutDraw.recipe(s).isEmpty() && s.state() == com.omnicrox.gtaa.common.status.MachineState.RUNNING)
            line += "  -  " + com.omnicrox.gtaa.client.status.LayoutDraw.recipe(s).toUpperCase(java.util.Locale.ROOT);
        g.drawString(font, McStyle.fit(font, line, w / 2), x + 8, y + 6, stateColor(), false);
        if (s != null && s.duration() > 0) {
            String pc = Math.round(s.progressFraction() * 100) + "%  " + com.omnicrox.gtaa.client.status.StatusDraw.time(s.ticksLeft()).toUpperCase(java.util.Locale.ROOT) + " LEFT";
            int bx = x + w / 2 + 6, bw = w / 2 - 18 - font.width(pc);
            com.omnicrox.gtaa.client.status.LayoutDraw.draftBar(g, bx, y + 8, bw, s.progressFraction(), B_LINE, B_GOLD);
            g.drawString(font, pc, bx + bw + 6, y + 6, B_TEXT, false);
        } else if (s != null && s.eut() != 0) g.drawString(font, com.omnicrox.gtaa.client.status.StatusDraw.num(Math.abs(s.eut())) + " EU/T", x + w / 2 + 6, y + 6, B_TEXT, false);
        if (st != null && !st.verdictText().isEmpty()) wrap(g, st.verdictText().toUpperCase(java.util.Locale.ROOT), x + 8, y + 17, w - 16, st.verdict() == 2 ? 0xFFFF6B6B : B_SOFT);
        y += sh + 10;
        // upgrades | parts
        int uw = (int) (w * 0.62), pw = w - uw - 8, px = x + uw + 8;
        int top0 = y;
        List<Suggest> sug = suggestions();
        int uy = y + 7;
        for (int i = 0; i < sug.size(); i++) {
            Suggest sg = sug.get(i);
            g.renderItem(stack(sg.next().itemId()), x + 6, uy + 4);
            g.drawString(font, McStyle.fit(font, sg.title().toUpperCase(java.util.Locale.ROOT), uw - 100), x + 26, uy, sg.row().verdict() == 2 ? 0xFFFF6B6B : B_GOLD, false);
            g.drawString(font, McStyle.fit(font, sg.change().toUpperCase(java.util.Locale.ROOT), uw - 100), x + 26, uy + 10, B_TEXT, false);
            g.drawString(font, McStyle.fit(font, sg.why().toUpperCase(java.util.Locale.ROOT), uw - 100), x + 26, uy + 20, B_SOFT, false);
            button(g, mx, my, x + uw - 70, uy + 4, 64, 15, "Upgrade", sg.next().command(), false, true, sg.next().hover());
            marks.add("upgrade", x + uw - 70, uy + 4, 64, 15);
            uy += 32;
            g.fill(x + 6, uy - 3, x + uw - 6, uy - 2, 0xFF2F6797);
        }
        if (sug.isEmpty()) {
            g.drawString(font, "NOTHING TO UPGRADE", x + 8, uy, B_SOFT, false);
            uy += 14;
        }
        List<String[]> acts = actions();
        int bw = (uw - 16) / 2;
        for (int i = 0; i < acts.size(); i++) {
            String[] a = acts.get(i);
            button(g, mx, my, x + 6 + (i % 2) * (bw + 4), uy, bw, 15, a[0], a[1], a[3].equals("1"), true, a[2]);
            marks.add("action", x + 6 + (i % 2) * (bw + 4), uy, bw, 15);
            if (i % 2 == 1 || i == acts.size() - 1) uy += 19;
        }
        uy += 3;
        var parts = extra.getCompound("parts").getList("rows", 10);
        int py = y + 7;
        for (int i = 0; i < parts.size(); i++) {
            var r = parts.getCompound(i);
            boolean over = in(mx, my, px + 4, py, pw - 8, 16) && inContent(my);
            if (over) g.fill(px + 4, py, px + pw - 4, py + 16, 0xFF12355E);
            g.renderItem(stack(r.getString("item")), px + 4, py);
            g.drawString(font, McStyle.fit(font, r.getString("name").toUpperCase(java.util.Locale.ROOT), pw - 30), px + 23, py + 4, B_TEXT, false);
            hits.add(new Hit(px + 4, py, pw - 8, 16, null, partsTab()));
            marks.add("part", px + 4, py, pw - 8, 16);
            if (over) tip(r.getString("name") + "\n" + r.getString("sum") + "\n\u00a7eClick for the Parts tab");
            py += 18;
        }
        if (parts.isEmpty()) {
            g.drawString(font, "NONE", px + 8, py, B_SOFT, false);
            py += 12;
        }
        int bottom = Math.max(uy, py + 4);
        com.omnicrox.gtaa.client.status.LayoutDraw.labelBox(g, font, x, top0, uw, bottom - top0, "UPGRADES", B_LINE, B_SOFT, 0);
        com.omnicrox.gtaa.client.status.LayoutDraw.labelBox(g, font, px, top0, pw, bottom - top0, "PARTS " + parts.size(), B_LINE, B_SOFT, 0);
        return bottom + 4;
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

    private void run(Hit hit) {
        if (hit.toTab >= 0) {
            selectTab(hit.toTab);
            return;
        }
        String cmd = hit.command;
        if (cmd.startsWith("/")) cmd = cmd.substring(1);
        minecraft.player.connection.sendCommand(cmd);
        com.omnicrox.gtaa.common.gui.gtnh.GtnhClient.clickSound();
        if (!hit.stay) onClose();
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (com.omnicrox.gtaa.client.status.StyleButton.click(mx, my, button, 4, com.omnicrox.gtaa.client.status.StyleButton.cornerY(height))) return true;
        for (Hit hit : hits) {
            if (!in((int) mx, (int) my, hit.x, hit.y, hit.w, hit.h)) continue;
            if (!hit.anywhere && !inContent((int) my)) continue;
            if (hit.toTab < 0 && hit.command == null) continue;
            run(hit);
            return true;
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
        if (key == 258) {          // Tab: next tab (shift: previous)
            selectTab(Math.floorMod(tab + ((mods & 1) != 0 ? -1 : 1), tabs.size()));
            return true;
        }
        if (laid == PHOS) {
            if (key >= 49 && key <= 57) { // 1-9: that tab
                if (key - 49 < tabs.size()) selectTab(key - 49);
                return true;
            }
            List<Hit> f = new ArrayList<>();
            for (Hit hit : hits) if (hit.command != null) f.add(hit);
            switch (key) {
                case 264, 265 -> { // arrows: move the cursor
                    if (!f.isEmpty()) {
                        cursor = cursor < 0 ? (key == 264 ? 0 : f.size() - 1) : Math.floorMod(cursor + (key == 264 ? 1 : -1), f.size());
                        cursorMoved = true;
                    }
                    return true;
                }
                case 257, 335 -> { // Enter: press it
                    if (cursor >= 0 && cursor < f.size()) run(f.get(cursor));
                    return true;
                }
                case 65 -> { // A: upgrade everything
                    GTAANetwork.Row all = row("all");
                    if (all != null && !all.choices().isEmpty()) run(new Hit(0, 0, 0, 0, all.choices().get(0).command(), -1));
                    return true;
                }
                case 70 -> { // F: fill in what is missing
                    run(new Hit(0, 0, 0, 0, base() + " build", -1));
                    return true;
                }
                case 85 -> { // U: the upgrade under the cursor, else the first one
                    Hit at = cursor >= 0 && cursor < f.size() ? f.get(cursor) : null;
                    if (at != null && (at.command.contains(" family ") || at.command.contains(" hatch "))) run(at);
                    else {
                        List<Suggest> sug = suggestions();
                        if (!sug.isEmpty()) run(new Hit(0, 0, 0, 0, sug.get(0).next().command(), -1));
                    }
                    return true;
                }
                case 266, 267 -> { // page up / down
                    mouseScrolled(0, 0, key == 266 ? 6 : -6);
                    return true;
                }
            }
        }
        return super.keyPressed(key, scan, mods);
    }

    /** for the UI test: show tab i (clamped) */
    int tabCount() {
        return tabs.size();
    }

    void selectTab(int i) {
        tab = Math.max(0, Math.min(i, tabs.size() - 1));
        scroll = 0;
        cursor = -1;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    // ------------------------------------------------------------------ dev tests

    @Override
    public String probe(String key) {
        if (key.equals("layout")) return laid == null ? "none" : laid.name();
        if (key.equals("tab")) return tabs.get(tab);
        if (key.startsWith("tabname:")) {
            int n = Integer.parseInt(key.substring(8));
            return n >= 1 && n <= tabs.size() ? tabs.get(n - 1) : "none";
        }
        if (key.equals("tabs")) return Integer.toString(tabs.size());
        if (key.equals("cursor")) {
            List<Hit> f = new ArrayList<>();
            for (Hit hit : hits) if (hit.command != null) f.add(hit);
            return cursor >= 0 && cursor < f.size() ? f.get(cursor).command : "none";
        }
        if (key.equals("suggest:1")) {
            List<Suggest> s = suggestions();
            return s.isEmpty() ? "none" : s.get(0).next().command();
        }
        if (key.startsWith("count:")) return Integer.toString(marks.count(key.substring(6)));
        if (key.startsWith("order:")) {
            var ls = extra.getCompound("scan").getCompound("me").getCompound("order").getList("lines", 10);
            if (key.equals("order:size")) return Integer.toString(ls.size());
            StringBuilder b = new StringBuilder();
            for (int i = 0; i < ls.size(); i++) b.append(ls.getCompound(i).getString("item")).append('=').append(ls.getCompound(i).getString("state")).append(' ');
            return b.toString().trim();
        }
        if (key.equals("me")) return extra.getCompound("scan").contains("me") ? "shown" : "hidden";
        if (key.startsWith("at:")) {
            String[] p = key.split(":");
            return marks.at(p[1], Integer.parseInt(p[2]));
        }
        return null;
    }
}
