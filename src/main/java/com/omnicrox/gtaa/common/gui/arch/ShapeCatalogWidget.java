package com.omnicrox.gtaa.common.gui.arch;

import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.omnicrox.gtaa.common.arch.ArchShapes;
import com.omnicrox.gtaa.common.gui.gtnh.GtnhClient;
import com.omnicrox.gtaa.common.gui.gtnh.GtnhPopup;
import com.omnicrox.gtaa.common.machine.multiblock.ArchitectureFabricatorMachine;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/**
 * The shape catalogue: a tab per RE:Architecture Craft sawbench page plus a Chipped tab, a search line that looks
 * through every page (Ctrl+F or click it; typing stays in the line), and a grid of the page's shapes drawn in the
 * material the machine is about to cut. Clicking a shape sends its number to the server; right-clicking the picked
 * one clears the target. Everything else (tab, search, scroll) is the screen's own state: one widget instead of a
 * button per shape, so the screen is cheap to sync.
 */
public class ShapeCatalogWidget extends Widget {

    public static final int COLS = 8, ROWS = 4, CELL = 18, TABS_H = 16, SEARCH_Y = 18, SEARCH_H = 12, GRID_Y = 33;

    private final ArchitectureFabricatorMachine machine;
    private final Supplier<BlockState> material;
    /** shown only on the Chipped tab */
    private final Widget chippedSlot;

    private int tab;
    private String query = "";
    private boolean focused;
    private int scroll;
    private int caretTimer;

    // client caches
    private BlockState cachedFor;
    private final Map<Integer, ItemStack> icons = new HashMap<>();
    private List<Component> hoverTip;

    public ShapeCatalogWidget(int x, int y, ArchitectureFabricatorMachine machine, Supplier<BlockState> material, Widget chippedSlot) {
        super(x, y, COLS * CELL + 4, GRID_Y + ROWS * CELL);
        this.machine = machine;
        this.material = material;
        this.chippedSlot = chippedSlot;
        int[][] pages = ArchShapes.pages();
        this.tab = !machine.variant().isEmpty() || pages.length == 0 ? pages.length : Math.max(0, pageOf(machine.shape()));
        chippedSlot.setVisible(tab == pages.length);
    }

    private static int pageOf(int shape) {
        int[][] pages = ArchShapes.pages();
        for (int p = 0; p < pages.length; p++) for (int s : pages[p]) if (s == shape) return p;
        return 0;
    }

    private boolean chippedTab() {
        return query.isEmpty() && tab == ArchShapes.pages().length;
    }

    /** the shapes shown now: the tab's page, or every match of the search */
    private int[] shown() {
        int[][] pages = ArchShapes.pages();
        if (!query.isEmpty()) {
            Set<Integer> hits = new LinkedHashSet<>();
            String q = query.toLowerCase(Locale.ROOT);
            for (int[] page : pages)
                for (int s : page) if (ArchShapes.title(s).toLowerCase(Locale.ROOT).contains(q)) hits.add(s);
            return hits.stream().mapToInt(Integer::intValue).toArray();
        }
        return tab < pages.length ? pages[tab] : new int[0];
    }

    private int maxScroll() {
        int rows = (shown().length + COLS - 1) / COLS;
        return Math.max(0, rows - ROWS);
    }

    private void setTab(int t) {
        tab = t;
        scroll = 0;
        chippedSlot.setVisible(chippedTab());
    }

    private void setQuery(String q) {
        query = q;
        scroll = 0;
        chippedSlot.setVisible(chippedTab());
    }

    // ---------------- server side ----------------

    @Override
    public void handleClientAction(int id, FriendlyByteBuf buf) {
        if (id == 1) machine.setShape(buf.readVarInt());
        else super.handleClientAction(id, buf);
    }

    private void pick(int shape) {
        machine.setShape(shape); // the client copy at once; the server confirms through the synced field
        writeClientAction(1, b -> b.writeVarInt(shape));
        GtnhClient.clickSound();
    }

    // ---------------- input (client) ----------------

    private boolean overSearch(double mx, double my) {
        int x = getPositionX(), y = getPositionY() + SEARCH_Y;
        return mx >= x && mx < x + COLS * CELL && my >= y && my < y + SEARCH_H;
    }

    private int cellAt(double mx, double my) {
        int x = getPositionX(), y = getPositionY() + GRID_Y;
        if (mx < x || my < y) return -1;
        int c = (int) ((mx - x) / CELL), r = (int) ((my - y) / CELL);
        if (c >= COLS || r >= ROWS) return -1;
        int i = (r + scroll) * COLS + c;
        int[] s = shown();
        return i < s.length ? s[i] : -1;
    }

    private int tabAt(double mx, double my) {
        int x = getPositionX(), y = getPositionY();
        if (my < y || my >= y + TABS_H || mx < x) return -1;
        int t = (int) ((mx - x) / CELL);
        return t <= ArchShapes.pages().length ? t : -1;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (!isMouseOverElement(mx, my) || !GtnhPopup.reachable(this)) {
            focused = false;
            return false;
        }
        if (overSearch(mx, my)) {
            focused = true;
            if (button == 1) setQuery("");
            return true;
        }
        focused = false;
        int t = tabAt(mx, my);
        if (t >= 0) {
            setQuery("");
            setTab(t);
            GtnhClient.clickSound();
            return true;
        }
        if (chippedTab()) return false;
        int s = cellAt(mx, my);
        if (s >= 0) {
            if (button == 1) {
                if (machine.shape() == s) pick(-1);
            } else pick(s);
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseWheelMove(double mx, double my, double delta) {
        if (!isMouseOverElement(mx, my) || chippedTab()) return false;
        if (my < getPositionY() + TABS_H) {
            int n = ArchShapes.pages().length + 1;
            setTab(Math.floorMod(tab + (delta > 0 ? -1 : 1), n));
            return true;
        }
        scroll = Math.max(0, Math.min(maxScroll(), scroll + (delta > 0 ? -1 : 1)));
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (!focused) {
            if (key == org.lwjgl.glfw.GLFW.GLFW_KEY_F && (mods & org.lwjgl.glfw.GLFW.GLFW_MOD_CONTROL) != 0) {
                focused = true;
                return true;
            }
            return false;
        }
        switch (key) {
            case org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE, org.lwjgl.glfw.GLFW.GLFW_KEY_ENTER, org.lwjgl.glfw.GLFW.GLFW_KEY_KP_ENTER -> {
                focused = false;
                if (key != org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE) {
                    int[] s = shown();
                    if (s.length == 1) pick(s[0]); // Enter on a single hit picks it
                }
            }
            case org.lwjgl.glfw.GLFW.GLFW_KEY_BACKSPACE -> {
                if (!query.isEmpty())
                    setQuery((mods & org.lwjgl.glfw.GLFW.GLFW_MOD_CONTROL) != 0 ? "" : query.substring(0, query.length() - 1));
            }
            default -> {}
        }
        return true; // typing never reaches the inventory key or other shortcuts
    }

    @Override
    public boolean charTyped(char c, int mods) {
        if (!focused) return false;
        if (c >= ' ' && query.length() < 24) setQuery(query + c);
        return true;
    }

    // ---------------- drawing (client) ----------------

    @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
    private ItemStack icon(int shape) {
        BlockState m = material.get();
        if (m != cachedFor) {
            icons.clear();
            cachedFor = m;
        }
        return icons.computeIfAbsent(shape, s -> ArchShapes.result(s, m, 1));
    }

    @Override
    @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
    public void drawInBackground(GuiGraphics g, int mx, int my, float pt) {
        int x = getPositionX(), y = getPositionY();
        int[][] pages = ArchShapes.pages();
        String[] names = ArchShapes.pageNames();
        boolean reach = GtnhPopup.reachable(this);
        hoverTip = null;

        // tabs
        for (int t = 0; t <= pages.length; t++) {
            int tx = x + t * CELL;
            boolean on = query.isEmpty() && t == tab;
            boolean over = reach && mx >= tx && mx < tx + CELL - 1 && my >= y && my < y + TABS_H;
            g.fill(tx, y, tx + CELL - 1, y + TABS_H, on ? 0xFF1C3F68 : over ? 0xFF153659 : 0xFF0E2847);
            Blueprint.frame(g, tx, y, CELL - 1, TABS_H, on ? Blueprint.AMBER : Blueprint.INK_DIM);
            if (on) g.fill(tx + 1, y + TABS_H - 1, tx + CELL - 2, y + TABS_H, 0xFF1C3F68);
            ItemStack ic = t < pages.length ? (pages[t].length > 0 ? icon(pages[t][0]) : ItemStack.EMPTY) : new ItemStack(Items.STONECUTTER);
            g.pose().pushPose();
            g.pose().translate(tx + 1.5f, y + 1, 0);
            g.pose().scale(0.875f, 0.875f, 1);
            g.renderItem(ic, 0, 0);
            g.pose().popPose();
            if (over) hoverTip = List.of(Component.literal(t < names.length ? names[t] : "Chipped variants").withStyle(ChatFormatting.AQUA),
                    Component.literal(t < pages.length ? pages[t].length + " shapes" : "Turn blocks into a Chipped variant, 1 to 1")
                            .withStyle(ChatFormatting.GRAY));
        }

        // search line
        int sy = y + SEARCH_Y, sw = COLS * CELL;
        g.fill(x, sy, x + sw, sy + SEARCH_H, Blueprint.WELL);
        Blueprint.frame(g, x, sy, sw, SEARCH_H, focused ? Blueprint.INK : Blueprint.INK_DIM);
        // magnifier
        Blueprint.frame(g, x + 3, sy + 3, 5, 5, Blueprint.TEXT_DIM);
        g.fill(x + 7, sy + 7, x + 9, sy + 9, Blueprint.TEXT_DIM);
        if (query.isEmpty() && !focused)
            Blueprint.label(g, "search all shapes  (Ctrl+F)", x + 12, sy + 3, 0.6f, 0xFF4F7FA8);
        else {
            Blueprint.label(g, query, x + 12, sy + 2.5f, 0.75f, Blueprint.TEXT);
            if (focused && (caretTimer++ / 20) % 2 == 0) {
                int cw = Blueprint.width(query, 0.75f);
                g.fill(x + 12 + cw + 1, sy + 2, x + 13 + cw + 1, sy + SEARCH_H - 2, Blueprint.TEXT);
            }
            if (!query.isEmpty()) {
                String n = shown().length + " found";
                Blueprint.label(g, n, x + sw - Blueprint.width(n, 0.6f) - 3, sy + 3.5f, 0.6f, Blueprint.TEXT_DIM);
            }
        }

        // grid
        int gy = y + GRID_Y;
        if (chippedTab()) {
            drawChipped(g, x, gy);
            return;
        }
        int[] s = shown();
        int picked = machine.shape();
        for (int r = 0; r < ROWS; r++)
            for (int c = 0; c < COLS; c++) {
                int cx = x + c * CELL, cy = gy + r * CELL, i = (r + scroll) * COLS + c;
                g.fill(cx, cy, cx + CELL - 1, cy + CELL - 1, 0x80081A31);
                Blueprint.frame(g, cx, cy, CELL - 1, CELL - 1, 0xFF173A63);
                if (i >= s.length) continue;
                int id = s[i];
                boolean over = reach && mx >= cx && mx < cx + CELL - 1 && my >= cy && my < cy + CELL - 1;
                if (id == picked) {
                    g.fill(cx, cy, cx + CELL - 1, cy + CELL - 1, Blueprint.AMBER_DIM);
                    Blueprint.frame(g, cx, cy, CELL - 1, CELL - 1, Blueprint.AMBER);
                } else if (over) {
                    g.fill(cx, cy, cx + CELL - 1, cy + CELL - 1, 0x4063BCE8);
                    Blueprint.frame(g, cx, cy, CELL - 1, CELL - 1, Blueprint.INK);
                }
                g.renderItem(icon(id), cx, cy);
                if (over) {
                    List<Component> tip = new ArrayList<>();
                    tip.add(Component.literal(ArchShapes.title(id)).withStyle(ChatFormatting.WHITE));
                    int used = ArchShapes.used(id, false), made = ArchShapes.made(id);
                    tip.add(Component.literal(used + (used == 1 ? " block" : " blocks") + " → " + made)
                            .withStyle(ChatFormatting.AQUA).append(Component.literal("  (slabs: " + used * 2 + ")").withStyle(ChatFormatting.DARK_GRAY)));
                    tip.add(Component.literal(id == picked ? "Picked · right-click to clear" : "Click to make this").withStyle(ChatFormatting.GRAY));
                    hoverTip = tip;
                }
            }
        if (s.length == 0)
            Blueprint.label(g, query.isEmpty() ? "RE:Architecture Craft is not installed" : "No shape is called that", x + 4, gy + 4, 0.7f,
                    Blueprint.TEXT_DIM);
        int max = maxScroll();
        if (max > 0) {
            int bx = x + COLS * CELL + 1, bh = ROWS * CELL - 1;
            g.fill(bx, gy, bx + 2, gy + bh, 0xFF0E2847);
            int th = Math.max(8, bh * ROWS / (ROWS + max)), ty = gy + (bh - th) * scroll / max;
            g.fill(bx, ty, bx + 2, ty + th, Blueprint.INK);
        }
    }

    @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
    private void drawChipped(GuiGraphics g, int x, int gy) {
        Blueprint.label(g, "CHIPPED VARIANT", x + 2, gy + 2, 0.7f, Blueprint.INK_BRIGHT);
        Blueprint.label(g, "Drop a block variant in the slot.", x + 2, gy + 30, 0.6f, Blueprint.TEXT_DIM);
        Blueprint.label(g, "Every block Chipped groups with it", x + 2, gy + 38, 0.6f, Blueprint.TEXT_DIM);
        Blueprint.label(g, "is turned into it, 1 to 1.", x + 2, gy + 46, 0.6f, Blueprint.TEXT_DIM);
        Blueprint.label(g, "Right-click the slot to clear it.", x + 2, gy + 58, 0.6f, 0xFF4F7FA8);
    }

    @Override
    @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
    public void drawInForeground(GuiGraphics g, int mx, int my, float pt) {
        if (hoverTip != null && isMouseOverElement(mx, my) && GtnhPopup.reachable(this)) GtnhClient.tooltip(gui, hoverTip);
    }
}
