package com.omnicrox.gtaa.client.preview;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.omnicrox.gtaa.client.status.GuiSkin;
import com.omnicrox.gtaa.client.status.McStyle;
import com.omnicrox.gtaa.config.GTAAClientConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The multiblock structure page at full size, for structures the recipe page is too small for (Eye of Harmony, Forge of
 * the Gods ...): the scene, a tier slider for every block group on its own, layers one at a time or up to a layer (the
 * order you build in), the whole block list with a search field, and what the picked spot accepts. Same scene and state
 * as the small page ({@link MultiblockPreview}), so going back keeps the view.
 */
public final class BigPreviewScreen extends Screen {

    private static final int HEAD = 20, SIDE = 150, PAD = 6, ROW = 18, CTRL = 26;

    private final MultiblockPreview p;
    private final Screen parent;
    private int listScroll, ctrlScroll, drag = -1;
    private String search = "";
    private boolean typing;
    /** the left column shows what the machine does instead of the block list */
    private boolean about;
    /** what the mouse is over this frame */
    private ItemStack overItem = ItemStack.EMPTY;
    private final List<Hit> hits = new ArrayList<>();

    private record Hit(int x, int y, int w, int h, String id, Runnable press) {}

    private BigPreviewScreen(MultiblockMachineDefinition def, Screen parent) {
        super(def.getItem().getDescription());
        this.p = MultiblockPreview.of(def);
        this.parent = parent;
        p.fill = true;
        p.resetView();
    }

    public static void open(MultiblockMachineDefinition def) {
        Minecraft mc = Minecraft.getInstance();
        mc.setScreen(new BigPreviewScreen(def, mc.screen));
    }

    @Override
    public void removed() {
        p.fill = false;
        p.resetView();
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    // ---------------- layout ----------------
    private int listX() { return PAD; }
    private int sceneX() { return PAD + SIDE + PAD; }
    private int sceneW() { return Math.max(80, width - 2 * (SIDE + 2 * PAD)); }
    private int ctrlX() { return width - PAD - SIDE; }
    private int top() { return HEAD + PAD; }
    private int bodyH() { return height - top() - PAD; }
    private int listTop() { return top() + 30; }
    private int listRows() { return Math.max(1, (top() + bodyH() - 4 - listTop()) / ROW); }

    private boolean inScene(double x, double y) {
        return PreviewPanel.in(x, y, sceneX(), top(), sceneW(), bodyH());
    }

    private List<ItemStack> list() {
        List<ItemStack> all = p.layerParts();
        if (search.isBlank()) return all;
        String q = search.toLowerCase(Locale.ROOT);
        return all.stream().filter(s -> s.getHoverName().getString().toLowerCase(Locale.ROOT).contains(q)).toList();
    }

    // ---------------- drawing ----------------
    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);
        hits.clear();
        overItem = ItemStack.EMPTY;
        GuiSkin skin = GuiSkin.current();
        McStyle.window(g, 0, 0, width, height);
        String title = getTitle().getString();
        g.drawString(font, McStyle.fit(font, title, width - 170), PAD + 2, 7, skin.windowText, false);
        button(g, width - PAD - 50, 4, 50, "Back", false, mx, my, this::onClose);
        button(g, width - PAD - 102, 4, 50, "About", about, mx, my, () -> {
            about = !about;
            listScroll = 0;
        });

        McStyle.display(g, sceneX(), top(), sceneW(), bodyH());
        BlockPos hovered = null;
        if (p.error() == null) {
            try {
                hovered = p.render(g, sceneX() + 2, top() + 2, sceneW() - 4, bodyH() - 4, mx, my);
            } catch (Throwable t) {
                g.drawString(font, "Preview failed: " + t.getClass().getSimpleName(), sceneX() + 6, top() + 6, skin.red, false);
            }
        } else g.drawWordWrap(font, Component.literal(p.error()), sceneX() + 6, top() + 6, sceneW() - 12, skin.red);
        if (p.isCompiling())
            g.drawString(font, "Loading " + (int) (p.compileProgress() * 100) + "%", sceneX() + 6, top() + bodyH() - 13, skin.light, true);
        else g.drawString(font, McStyle.fit(font, "Drag: turn  Wheel: zoom  Middle: move  Right-click: what fits",
                sceneW() - 12), sceneX() + 6, top() + bodyH() - 13, skin.dim, true);

        if (about) drawAbout(g, skin);
        else drawList(g, skin, mx, my);
        List<Component> tip = drawControls(g, skin, mx, my);

        if (!overItem.isEmpty()) {
            tip = new ArrayList<>(getTooltipFromItem(Minecraft.getInstance(), overItem));
            if (overItem.getCount() > 1) {
                tip.add(Component.literal("Needed: " + PartCounts.exact(overItem.getCount()) + stacks(overItem)).withStyle(ChatFormatting.YELLOW));
            }
        } else if (tip == null && hovered != null && drag < 0) tip = p.tooltip(hovered);
        if (tip != null && !tip.isEmpty()) g.renderComponentTooltip(font, tip, mx, my);
    }

    private static String stacks(ItemStack s) {
        int max = Math.max(1, s.getMaxStackSize()), n = s.getCount();
        if (n <= max) return "";
        return " (" + PartCounts.exact(n / max) + " stacks" + (n % max == 0 ? "" : " + " + n % max) + ")";
    }

    private void drawList(GuiGraphics g, GuiSkin skin, int mx, int my) {
        int x = listX();
        McStyle.display(g, x, top(), SIDE, bodyH());
        List<ItemStack> list = list();
        long total = 0;
        for (ItemStack s : list) total += s.getCount();
        String head = p.layer == 0 ? "Blocks" : p.layerUpTo ? "Up to layer " + p.layer : "Layer " + p.layer;
        g.drawString(font, skin.label(head), x + 5, top() + 5, skin.heading, false);
        String sum = PartCounts.exact(total);
        g.drawString(font, sum, x + SIDE - 5 - font.width(sum), top() + 5, skin.dim, false);
        int sy = top() + 16;
        g.fill(x + 4, sy, x + SIDE - 4, sy + 11, skin.tile);
        g.renderOutline(x + 4, sy, SIDE - 8, 11, typing ? skin.accent : skin.edge);
        g.drawString(font, search.isEmpty() && !typing ? "Search" : McStyle.fit(font, search, SIDE - 18) + (typing ? "_" : ""),
                x + 7, sy + 2, search.isEmpty() && !typing ? skin.dim : skin.light, false);
        hits.add(new Hit(x + 4, sy, SIDE - 8, 11, "search", () -> typing = true));

        int rows = listRows(), max = Math.max(0, list.size() - rows);
        listScroll = Math.max(0, Math.min(max, listScroll));
        int right = x + SIDE - (max > 0 ? 9 : 4);
        for (int i = 0; i < rows && listScroll + i < list.size(); i++) {
            ItemStack s = list.get(listScroll + i);
            int y = listTop() + i * ROW;
            boolean over = PreviewPanel.in(mx, my, x + 3, y, right - x - 3, ROW);
            if (over) {
                g.fill(x + 3, y, right, y + ROW, skin.rowHover);
                overItem = s;
            }
            g.renderItem(s, x + 5, y + 1);
            String n = PartCounts.shortCount(s.getCount());
            int nw = font.width(n);
            g.drawString(font, n, right - 3 - nw, y + 5, skin.accent, false);
            g.drawString(font, McStyle.fit(font, s.getHoverName().getString(), right - 6 - nw - (x + 24)), x + 24, y + 5, skin.light, false);
            if (PreviewPanel.SHOW_RECIPES != null)
                hits.add(new Hit(x + 3, y, right - x - 3, ROW, "part", () -> recipes(s, false)));
        }
        if (list.isEmpty()) g.drawString(font, "Nothing matches", x + 6, listTop() + 4, skin.dim, false);
        if (max > 0) {
            int h = rows * ROW, th = Math.max(8, h * rows / list.size());
            g.fill(x + SIDE - 8, listTop(), x + SIDE - 3, listTop() + h, skin.track);
            McStyle.scrollbar(g, x + SIDE - 8, listTop() + (h - th) * listScroll / max, 5, th);
        }
    }

    /** what the machine does: its item's own description */
    private void drawAbout(GuiGraphics g, GuiSkin skin) {
        int x = listX();
        McStyle.display(g, x, top(), SIDE, bodyH());
        g.drawString(font, skin.label("About"), x + 5, top() + 5, skin.heading, false);
        List<net.minecraft.util.FormattedCharSequence> lines = new ArrayList<>();
        for (Component line : com.omnicrox.gtaa.client.status.StatusDraw.description(p.def.asStack())) lines.addAll(font.split(line, SIDE - 16));
        int y0 = top() + 18, rows = Math.max(1, (top() + bodyH() - 4 - y0) / 10), max = Math.max(0, lines.size() - rows);
        listScroll = Math.max(0, Math.min(max, listScroll));
        for (int i = 0; i < rows && listScroll + i < lines.size(); i++)
            g.drawString(font, lines.get(listScroll + i), x + 5, y0 + i * 10, skin.light, false);
        if (lines.isEmpty()) g.drawString(font, "It has no description.", x + 5, y0, skin.dim, false);
        if (max > 0) {
            int h = rows * 10, th = Math.max(8, h * rows / lines.size());
            McStyle.scrollbar(g, x + SIDE - 8, y0 + (h - th) * listScroll / max, 5, th);
        }
    }

    private void recipes(ItemStack s, boolean uses) {
        // the viewer opens over the screen below ours
        ItemStack one = s.copyWithCount(1);
        Minecraft.getInstance().setScreen(parent);
        Minecraft.getInstance().tell(() -> PreviewPanel.SHOW_RECIPES.accept(one, uses));
    }

    private List<Component> drawControls(GuiGraphics g, GuiSkin skin, int mx, int my) {
        int x = ctrlX(), w = SIDE;
        McStyle.display(g, x, top(), w, bodyH());
        List<Component> tip = null;
        int y = top() + 5, bottom = top() + bodyH() - 4;
        if (p.pages() > 1) {
            g.drawString(font, skin.label("Shape " + (p.page + 1) + " / " + p.pages()), x + 5, y + 3, skin.heading, false);
            button(g, x + w - 45, y, 20, "<", false, mx, my, () -> shape(-1));
            button(g, x + w - 24, y, 20, ">", false, mx, my, () -> shape(1));
            y += 18;
        }
        slider(g, skin, x + 5, y, w - 10, "Layer", p.layer == 0 ? "All" : p.layer + " / " + p.layers(), p.layer, p.layers(), -1, mx, my);
        y += CTRL;
        button(g, x + 5, y, (w - 12) / 2, "Only this", !p.layerUpTo, mx, my, () -> p.setLayerUpTo(false));
        button(g, x + 7 + (w - 12) / 2, y, (w - 12) / 2, "Up to this", p.layerUpTo, mx, my, () -> p.setLayerUpTo(true));
        if (PreviewPanel.in(mx, my, x + 5, y, w - 10, 14))
            tip = List.of(Component.literal("Only this: one layer of the structure"),
                    Component.literal("Up to this: everything below too, the way you build it").withStyle(ChatFormatting.GRAY));
        y += 18;
        button(g, x + 5, y, (w - 12) / 2, "Hatch spots", p.highlightHatches, mx, my, () -> p.highlightHatches = !p.highlightHatches);
        button(g, x + 7 + (w - 12) / 2, y, (w - 12) / 2, "Reset view", false, mx, my, p::resetView);
        y += 20;

        // what the picked spot accepts
        List<ItemStack> fits = p.selected == null ? List.of() : p.candidates(p.selected);
        int cols = (w - 10) / 18, fitRows = fits.isEmpty() ? 0 : Math.min(4, (fits.size() + cols - 1) / cols);
        int groupsBottom = bottom - (fitRows == 0 ? 0 : fitRows * 18 + 14);

        var groups = p.groups();
        if (!groups.isEmpty() && y + 12 + CTRL <= groupsBottom) {
            McStyle.groove(g, x + 5, y - 3, w - 10);
            g.drawString(font, skin.label("Tiers"), x + 5, y + 1, skin.heading, false);
            if (groups.size() > 1) button(g, x + w - 45, y - 1, 40, "Clear", false, mx, my, () -> p.setTier(-1));
            y += 14;
            int fit = Math.max(1, (groupsBottom - y) / CTRL), max = Math.max(0, groups.size() - fit);
            ctrlScroll = Math.max(0, Math.min(max, ctrlScroll));
            for (int i = 0; i < fit && ctrlScroll + i < groups.size(); i++) {
                List<List<Block>> group = groups.get(ctrlScroll + i);
                int t = p.groupTier(group);
                boolean over = slider(g, skin, x + 5, y, w - 10, MultiblockPreview.groupName(group), t < 0 ? "as shown" : (Math.min(t, group.size() - 1) + 1) + " / " + group.size(),
                        t + 1, group.size(), ctrlScroll + i, mx, my);
                if (over) {
                    tip = new ArrayList<>();
                    tip.add(Component.literal(MultiblockPreview.groupName(group)));
                    for (int k = 0; k < group.size() && k < 14; k++)
                        tip.add(Component.literal((k + 1) + "  ").append(group.get(k).get(0).getName())
                                .withStyle(k == t ? ChatFormatting.GREEN : ChatFormatting.GRAY));
                }
                y += CTRL;
            }
            if (max > 0) g.drawString(font, "wheel: " + (max - ctrlScroll) + " more", x + 5, y, skin.dim, false);
        }
        if (fitRows > 0) {
            int fy = groupsBottom + 2;
            g.drawString(font, McStyle.fit(font, "Fits the picked spot", w - 10), x + 5, fy, skin.heading, false);
            fy += 11;
            for (int i = 0; i < Math.min(fits.size(), fitRows * cols); i++) {
                int ix = x + 5 + i % cols * 18, iy = fy + i / cols * 18;
                g.renderItem(fits.get(i), ix, iy);
                if (PreviewPanel.in(mx, my, ix, iy, 17, 17)) overItem = fits.get(i);
            }
        }
        return tip;
    }

    private void shape(int by) {
        p.page = Math.floorMod(p.page + by, p.pages());
        p.layer = 0;
        listScroll = 0;
        p.markDirty();
    }

    private void button(GuiGraphics g, int x, int y, int w, String label, boolean on, int mx, int my, Runnable press) {
        McStyle.button(g, font, x, y, w, 14, McStyle.fit(font, label, w - 4), PreviewPanel.in(mx, my, x, y, w, 14), true, on);
        hits.add(new Hit(x, y, w, 14, label, press));
    }

    /** name and value over a track; id -1 = layer, otherwise the group's index. Returns whether the mouse is over it. */
    private boolean slider(GuiGraphics g, GuiSkin skin, int x, int y, int w, String name, String value, int at, int max, int id, int mx, int my) {
        int vw = font.width(value);
        g.drawString(font, McStyle.fit(font, name, w - vw - 4), x, y, skin.light, false);
        g.drawString(font, value, x + w - vw, y, skin.accent, false);
        int ty = y + 11;
        g.fill(x, ty + 3, x + w, ty + 6, skin.dim);
        int tx = x + (max <= 0 ? 0 : (w - 6) * Math.max(0, Math.min(max, at)) / max);
        McStyle.scrollbar(g, tx, ty, 6, 9);
        hits.add(new Hit(x, ty - 1, w, 12, "slider" + id, () -> { drag = 1000 + id; slide(mouseX()); }));
        return PreviewPanel.in(mx, my, x, y, w, CTRL - 4);
    }

    private double mouseX() {
        Minecraft mc = Minecraft.getInstance();
        return mc.mouseHandler.xpos() * mc.getWindow().getGuiScaledWidth() / mc.getWindow().getScreenWidth();
    }

    private void slide(double mx) {
        int id = drag - 1000, x = ctrlX() + 5, w = SIDE - 10;
        int max = id < 0 ? p.layers() : id < p.groups().size() ? p.groups().get(id).size() : 0;
        int v = (int) Math.round((mx - x - 3) / (w - 6) * max);
        v = Math.max(0, Math.min(max, v));
        if (id < 0) p.setLayer(v);
        else if (max > 0) p.setGroupTier(p.groups().get(id), v - 1);
    }

    // ---------------- input ----------------
    @Override
    public boolean mouseClicked(double mx, double my, int b) {
        boolean wasTyping = typing;
        typing = false;
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit h = hits.get(i);
            if (!PreviewPanel.in(mx, my, h.x(), h.y(), h.w(), h.h())) continue;
            if (b == 1 && h.id().equals("part")) {
                if (!overItem.isEmpty()) recipes(overItem, true);
                return true;
            }
            if (b == 1 && h.id().equals("search")) search = "";
            if (!h.id().startsWith("slider"))
                Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1f));
            h.press().run();
            return true;
        }
        if (inScene(mx, my)) {
            drag = b;
            if (b == 1) p.selected = p.hoveredBlock();
            return true;
        }
        return wasTyping || super.mouseClicked(mx, my, b);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int b) {
        drag = -1;
        return super.mouseReleased(mx, my, b);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int b, double dx, double dy) {
        if (drag >= 999) {
            slide(mx);
            return true;
        }
        switch (drag) {
            case 0 -> {
                float sp = GTAAClientConfig.PREVIEW_ROTATE_SPEED.get().floatValue();
                p.rotH = (p.rotH + (float) dx * (GTAAClientConfig.PREVIEW_INVERT_X.get() ? -sp : sp) + 360) % 360;
                p.rotV = (float) Math.max(-89.9, Math.min(89.9, p.rotV + dy * (GTAAClientConfig.PREVIEW_INVERT_Y.get() ? -sp : sp)));
            }
            case 1 -> zoom(dy * 0.15);
            case 2 -> p.pan(dx, dy);
            default -> { return super.mouseDragged(mx, my, b, dx, dy); }
        }
        return true;
    }

    private void zoom(double by) {
        p.distance = (float) Math.max(3, Math.min(999, p.distance + by));
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double d) {
        int step = d > 0 ? 1 : -1;
        if (inScene(mx, my)) zoom(-d * GTAAClientConfig.PREVIEW_ZOOM_SPEED.get() * Math.max(1, p.distance / 20));
        else if (mx < sceneX()) listScroll -= step * 2;
        else {
            for (Hit h : hits)
                if (h.id().equals("slider-1") && PreviewPanel.in(mx, my, h.x(), h.y() - 10, h.w(), CTRL - 2)) {
                    p.setLayer(p.layer + step);
                    return true;
                }
            ctrlScroll -= step;
        }
        return true;
    }

    @Override
    public boolean charTyped(char c, int mods) {
        if (!typing || c < ' ') return super.charTyped(c, mods);
        if (search.length() < 40) search += c;
        listScroll = 0;
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (typing) {
            if (key == org.lwjgl.glfw.GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) search = search.substring(0, search.length() - 1);
            else if (key == org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE || key == org.lwjgl.glfw.GLFW.GLFW_KEY_ENTER) typing = false;
            return true;
        }
        if (key == org.lwjgl.glfw.GLFW.GLFW_KEY_UP) p.setLayer(p.layer + 1);
        else if (key == org.lwjgl.glfw.GLFW.GLFW_KEY_DOWN) p.setLayer(p.layer - 1);
        else return super.keyPressed(key, scan, mods);
        return true;
    }
}
