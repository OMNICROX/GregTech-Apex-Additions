package com.omnicrox.gtaa.client.status.control;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.omnicrox.gtaa.client.preview.BigPreviewScreen;
import com.omnicrox.gtaa.client.status.GuiSkin;
import com.omnicrox.gtaa.client.status.LayoutDraw;
import com.omnicrox.gtaa.client.status.LayoutProbe;
import com.omnicrox.gtaa.client.status.McStyle;
import com.omnicrox.gtaa.client.status.StatusDraw;
import com.omnicrox.gtaa.client.status.StyleButton;
import com.omnicrox.gtaa.common.gui.gtnh.GtnhClient;
import com.omnicrox.gtaa.common.network.GTAANetwork;
import com.omnicrox.gtaa.common.status.MachineState;
import com.omnicrox.gtaa.common.status.MachineStatus;
import com.omnicrox.gtaa.common.status.control.ControlGroups;
import com.omnicrox.gtaa.common.status.control.ControlPackets;
import com.omnicrox.gtaa.common.status.control.PowerUse;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fluids.FluidStack;

import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * The control screen of the team's multiblocks (Machine Control Unit, a click on an Overview Screen, the Machine Overview's
 * Control button). Three pages: Machines (sorted by type, each with a switch; the picked one with its status, what it
 * is and its hatches and buses), Groups (sets of machines switched together) and Power (use and output with a graph and
 * the biggest users). The server works everything out ({@link com.omnicrox.gtaa.common.status.control.ControlCenter}).
 */
@OnlyIn(Dist.CLIENT)
public class ControlScreen extends Screen implements LayoutProbe {

    private static final String[] TABS = { "Machines", "Groups", "Power" };
    private static final int MACHINES = 0, GROUPS = 1, POWER = 2;
    private static final String[] FILTERS = { "All", "Problems", "Running", "Off" };
    private static final String[] PAGES = { "Status", "About", "Parts" };
    private static final int STATUS = 0, ABOUT = 1, PARTS = 2;
    private static final String[] RANGES = { "5 min", "15 min", "1 hour" };
    private static final int[] RANGE_SAMPLES = { 300 / PowerUse.SECONDS, 900 / PowerUse.SECONDS, PowerUse.POINTS };
    private static final int HEAD = 15, ROW = 20, REFRESH = 40;

    /** one machine of the team, as the lists need it */
    private record Machine(GlobalPos at, String type, String item, String name, MachineState state, Component reason,
                           int progress, int duration, long eut, boolean on, boolean switchable) {
        static Machine load(CompoundTag t) {
            GlobalPos at = ControlGroups.pos(t);
            Component name = Component.Serializer.fromJson(t.getString("n"));
            Component reason = t.contains("r") ? Component.Serializer.fromJson(t.getString("r")) : null;
            return new Machine(at, t.getString("t"), t.getString("i"), name == null ? "?" : name.getString(), MachineState.byId(t.getByte("s")),
                    reason == null ? Component.empty() : reason, t.getInt("pr"), t.getInt("du"), t.getLong("eu"), t.getBoolean("on"), t.getBoolean("sw"));
        }
    }

    private record Group(int id, String name, Set<GlobalPos> members) {}

    /** the picked machine */
    private record Details(GlobalPos at, MachineStatus status, ListTag parts, long stored, long capacity) {}

    /** something clickable drawn this frame */
    private record Hit(int x, int y, int w, int h, Runnable press) {}

    /** a scrolling area: where it is, how tall its content was last frame and how far it is scrolled */
    private static final class Scroll {
        int x, y, w, h, content, at;

        void area(int x, int y, int w, int h) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            at = Math.max(0, Math.min(Math.max(0, content - h), at));
        }
    }

    @Nullable
    private final BlockPos desk;
    @Nullable
    private final Screen parent;
    private List<Machine> machines = List.of();
    private List<Group> groups = List.of();
    @Nullable
    private Details one;
    private List<String> diagnosis = List.of();
    /** the machine's state when the lines were written: they are out of date once it changes */
    @Nullable
    private MachineState diagnosed;
    private double[] used = {}, made = {};
    private String message = "";
    private int messageUntil;

    private int tab, filter, page, range, ticks;
    @Nullable
    private GlobalPos selected;
    private int group = -1, part = -1;
    private boolean picking, confirmDelete;
    private final Set<String> folded = new HashSet<>();
    private EditBox search, nameBox;
    private final Scroll list = new Scroll(), detail = new Scroll();

    private int left, top, W, H;
    private GuiSkin skin;
    private final List<Hit> hits = new ArrayList<>();
    private final LayoutDraw.Marks marks = new LayoutDraw.Marks();
    private List<Component> tooltip;

    private ControlScreen(@Nullable BlockPos desk, @Nullable Screen parent) {
        super(Component.literal("Machine Control Unit"));
        this.desk = desk;
        this.parent = parent;
    }

    // ------------------------------------------------------------------ talking to the server

    /** from the Machine Overview (the Configurator) */
    public static void openFromConfigurator(@Nullable Screen parent, @Nullable GlobalPos select) {
        ControlScreen s = new ControlScreen(null, parent);
        s.selected = select;
        Minecraft.getInstance().setScreen(s);
        s.ask(new CompoundTag());
    }

    public static void receive(CompoundTag data, boolean open) {
        Minecraft mc = Minecraft.getInstance();
        BlockPos desk = data.contains("desk") ? BlockPos.of(data.getLong("desk")) : null;
        if (mc.screen instanceof ControlScreen s && java.util.Objects.equals(s.desk, desk)) {
            s.update(data);
        } else if (open) {
            ControlScreen s = new ControlScreen(desk, null);
            if (data.contains("one")) s.selected = ControlGroups.pos(data.getCompound("one"));
            s.update(data);
            mc.setScreen(s);
        }
    }

    private void update(CompoundTag t) {
        List<Machine> l = new ArrayList<>();
        ListTag rows = t.getList("rows", Tag.TAG_COMPOUND);
        for (int i = 0; i < rows.size(); i++) l.add(Machine.load(rows.getCompound(i)));
        l.sort(Comparator.comparing(Machine::name).thenComparing(Machine::type).thenComparing(m -> m.at.dimension().location().toString())
                .thenComparing(m -> m.at.pos()));
        machines = l;
        List<Group> gs = new ArrayList<>();
        ListTag gl = t.getList("groups", Tag.TAG_COMPOUND);
        for (int i = 0; i < gl.size(); i++) {
            CompoundTag c = gl.getCompound(i);
            Set<GlobalPos> members = new java.util.LinkedHashSet<>();
            ListTag ml = c.getList("members", Tag.TAG_COMPOUND);
            for (int k = 0; k < ml.size(); k++) members.add(ControlGroups.pos(ml.getCompound(k)));
            gs.add(new Group(c.getInt("id"), c.getString("name"), members));
        }
        // a group just made is the one to fill next
        if (gs.size() == groups.size() + 1 && awaitingGroup) {
            pickGroup(gs.get(gs.size() - 1));
            picking = true;
        }
        awaitingGroup = false;
        groups = gs;
        if (group() == null && !groups.isEmpty()) pickGroup(groups.get(0));

        if (t.contains("one")) {
            CompoundTag d = t.getCompound("one");
            GlobalPos at = ControlGroups.pos(d);
            if (at != null && at.equals(selected)) {
                one = new Details(at, MachineStatus.load(d.getCompound("status")), d.getList("parts", Tag.TAG_COMPOUND), d.getLong("stored"), d.getLong("capacity"));
                if (d.contains("diag")) {
                    List<String> lines = new ArrayList<>();
                    ListTag dl = d.getList("diag", Tag.TAG_STRING);
                    for (int i = 0; i < dl.size(); i++) lines.add(dl.getString(i));
                    diagnosis = lines;
                    diagnosed = one.status.state();
                }
                if (part >= one.parts.size()) part = -1;
            }
        } else one = null;
        if (t.contains("used")) {
            used = doubles(t.getList("used", Tag.TAG_DOUBLE));
            made = doubles(t.getList("made", Tag.TAG_DOUBLE));
        }
        if (t.contains("msg")) {
            message = t.getString("msg");
            messageUntil = ticks + 160;
        }
    }

    private boolean awaitingGroup;

    private static double[] doubles(ListTag l) {
        double[] v = new double[l.size()];
        for (int i = 0; i < v.length; i++) v[i] = l.get(i) instanceof DoubleTag d ? d.getAsDouble() : 0;
        return v;
    }

    /** does act (may be empty) and brings fresh numbers */
    private void ask(CompoundTag act) {
        CompoundTag ask = new CompoundTag();
        if (selected != null) {
            ask.put("sel", ControlGroups.pos(selected));
            // the structure scan behind "What's wrong?" is the costly part: on a change and every 10 s
            ask.putBoolean("diag", !act.isEmpty() || diagnosis.isEmpty() || one != null && one.status.state() != diagnosed || ticks % (5 * REFRESH) == 0);
        }
        if (tab == POWER) ask.putInt("power", RANGE_SAMPLES[range]);
        GTAANetwork.CHANNEL.sendToServer(new ControlPackets.Ask(desk, ask, act, false));
    }

    private static CompoundTag op(String op) {
        CompoundTag t = new CompoundTag();
        t.putString("op", op);
        return t;
    }

    private void atMachine(String op, GlobalPos at) {
        CompoundTag t = op(op);
        t.put("at", ControlGroups.pos(at));
        ask(t);
    }

    private void switchOne(Machine m) {
        CompoundTag t = op("switch");
        t.put("at", ControlGroups.pos(m.at));
        t.putBoolean("on", !m.on);
        ask(t);
    }

    private void switchType(String type, boolean on) {
        CompoundTag t = op("switch");
        t.putString("type", type);
        t.putBoolean("on", on);
        ask(t);
    }

    private void switchGroup(Group g, boolean on) {
        CompoundTag t = op("switch");
        t.putInt("group", g.id);
        t.putBoolean("on", on);
        ask(t);
    }

    private void member(Group g, @Nullable GlobalPos at, String type, boolean in) {
        CompoundTag t = op("member");
        t.putInt("id", g.id);
        if (at != null) t.put("at", ControlGroups.pos(at));
        else t.putString("type", type);
        t.putBoolean("in", in);
        ask(t);
    }

    // ------------------------------------------------------------------ state

    @Override
    protected void init() {
        W = Math.min(width - 16, 480);
        H = Math.min(height - 44, 300);
        left = (width - W) / 2;
        top = Math.max(6, (height - H) / 2 - 6);
        String old = search == null ? "" : search.getValue();
        search = new EditBox(font, left + W - 112, top + 25, 106, 12, Component.literal("Search"));
        search.setHint(Component.literal("Search...").withStyle(ChatFormatting.DARK_GRAY));
        search.setValue(old);
        search.setResponder(s -> list.at = 0);
        addRenderableWidget(search);
        String name = nameBox == null ? "" : nameBox.getValue();
        nameBox = new EditBox(font, 0, 0, 100, 12, Component.literal("Group name"));
        nameBox.setMaxLength(ControlGroups.MAX_NAME);
        nameBox.setValue(name);
        addRenderableWidget(nameBox);
    }

    @Override
    public void tick() {
        search.tick();
        nameBox.tick();
        if (++ticks % REFRESH == 0) ask(new CompoundTag());
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private void setTab(int t) {
        tab = t;
        list.at = 0;
        detail.at = 0;
        confirmDelete = false;
        if (t == POWER) ask(new CompoundTag());
    }

    private void select(GlobalPos at) {
        if (!at.equals(selected)) {
            selected = at;
            one = null;
            part = -1;
            diagnosis = List.of();
            detail.at = 0;
        }
        ask(new CompoundTag());
    }

    private void pickGroup(Group g) {
        group = g.id;
        confirmDelete = false;
        detail.at = 0;
        if (nameBox != null) nameBox.setValue(g.name);
    }

    @Nullable
    private Group group() {
        for (Group g : groups) if (g.id == group) return g;
        return null;
    }

    @Nullable
    private Machine machine(@Nullable GlobalPos at) {
        for (Machine m : machines) if (m.at.equals(at)) return m;
        return null;
    }

    private boolean matches(Machine m) {
        String q = search.getValue().toLowerCase(Locale.ROOT).trim();
        return q.isEmpty() || m.name.toLowerCase(Locale.ROOT).contains(q) || m.state.label.toLowerCase(Locale.ROOT).contains(q);
    }

    /** the machines by type, in name order */
    private Map<String, List<Machine>> byType(boolean filtered) {
        Map<String, List<Machine>> out = new LinkedHashMap<>();
        for (Machine m : machines) {
            boolean keep = !filtered || switch (filter) {
                case 1 -> m.state.problem;
                case 2 -> m.state == MachineState.RUNNING;
                case 3 -> !m.on;
                default -> true;
            };
            if (keep && matches(m)) out.computeIfAbsent(m.type, k -> new ArrayList<>()).add(m);
        }
        return out;
    }

    private static String distance(GlobalPos at) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.level.dimension() != at.dimension()) return at.dimension().location().getPath().replace('_', ' ');
        return Math.round(Math.sqrt(at.pos().distToCenterSqr(mc.player.position()))) + " m";
    }

    private static String where(GlobalPos at) {
        return at.pos().toShortString() + " (" + distance(at) + ")";
    }

    private static ItemStack stack(String id) {
        ResourceLocation rl = ResourceLocation.tryParse(id);
        return rl == null ? ItemStack.EMPTY : new ItemStack(BuiltInRegistries.ITEM.get(rl));
    }

    private int color(MachineState s) {
        return LayoutDraw.color(skin.style, s);
    }

    // ------------------------------------------------------------------ drawing: the frame

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        skin = GuiSkin.current();
        renderBackground(g);
        hits.clear();
        marks.clear();
        tooltip = null;
        McStyle.window(g, left - 4, top - 4, W + 8, H + 8);
        g.renderItem(stack("gtapexadditions:machine_control_unit"), left + 3, top + 3);
        g.drawString(font, "Machine Control Unit", left + 23, top + 3, skin.windowText, false);
        int running = 0, problems = 0;
        for (Machine m : machines) {
            if (m.state == MachineState.RUNNING) running++;
            if (m.state.problem) problems++;
        }
        g.drawString(font, machines.size() + (machines.size() == 1 ? " multiblock, " : " multiblocks, ") + running + " running"
                + (problems > 0 ? ", " + problems + (problems == 1 ? " problem" : " problems") : ""), left + 23, top + 13,
                problems > 0 ? skin.windowRed : skin.windowSoft, false);
        int tx = left + W - 2;
        for (int i = TABS.length - 1; i >= 0; i--) {
            int w = font.width(skin.label(TABS[i])) + 14, k = i;
            tx -= w;
            button(g, mx, my, tx, top + 3, w, 16, TABS[i], true, tab == i, () -> setTab(k));
            marks.add("tab", tx, top + 3, w, 16);
            tx -= 2;
        }
        search.visible = tab == MACHINES || tab == GROUPS && picking;
        nameBox.visible = tab == GROUPS && group() != null;
        switch (tab) {
            case GROUPS -> renderGroups(g, mx, my);
            case POWER -> renderPower(g, mx, my);
            default -> renderMachines(g, mx, my);
        }
        super.render(g, mx, my, pt);
        if (ticks < messageUntil && !message.isEmpty()) {
            String s = McStyle.fit(font, message, W - 20);
            int w = font.width(s) + 12, x = left + (W - w) / 2, y = top + H + 7;
            g.fill(x, y, x + w, y + 13, 0xF0101010);
            g.renderOutline(x, y, w, 13, skin.accent);
            g.drawString(font, s, x + 6, y + 3, 0xFFE8E8E8, false);
        }
        skin.overlay(g, left - 4, top - 4, W + 8, H + 8);
        var styleTip = StyleButton.draw(g, 4, StyleButton.cornerY(height), mx, my);
        if (styleTip != null) tooltip = styleTip;
        if (tooltip != null) {
            List<FormattedCharSequence> lines = new ArrayList<>();
            for (Component c : tooltip) lines.addAll(font.split(c, 240));
            g.renderTooltip(font, lines, mx, my);
        }
    }

    private void button(GuiGraphics g, int mx, int my, int x, int y, int w, int h, String label, boolean enabled, boolean lit, Runnable press) {
        McStyle.button(g, font, x, y, w, h, label, in(mx, my, x, y, w, h), enabled, lit);
        if (enabled) hits.add(new Hit(x, y, w, h, press));
    }

    /** a click area inside a scrolling list: only the visible part of it */
    private void hit(Scroll s, int x, int y, int w, int h, Runnable press) {
        int y0 = Math.max(y, s.y), y1 = Math.min(y + h, s.y + s.h);
        if (y1 > y0) hits.add(new Hit(x, y0, w, y1 - y0, press));
    }

    private static boolean over(Scroll s, int mx, int my, int x, int y, int w, int h) {
        return in(mx, my, x, y, w, h) && my >= s.y && my < s.y + s.h;
    }

    /** the power switch: knob right and green = on, knob left = off, faded = has none (or not built) */
    private void toggle(GuiGraphics g, int x, int y, boolean on, boolean enabled) {
        int bg = !enabled ? skin.tile : on ? skin.greenBg : skin.tile, knob = !enabled ? skin.edge : on ? skin.green : skin.dim;
        g.fill(x, y, x + 20, y + 10, bg);
        g.renderOutline(x, y, 20, 10, enabled ? knob : skin.edge);
        int kx = on ? x + 11 : x + 2;
        g.fill(kx, y + 2, kx + 7, y + 8, knob);
    }

    private void scrollbar(GuiGraphics g, Scroll s) {
        if (s.content <= s.h) return;
        int bar = Math.max(12, s.h * s.h / s.content);
        McStyle.scrollbar(g, s.x + s.w - 3, s.y + (s.h - bar) * s.at / (s.content - s.h), 3, bar);
    }

    // ------------------------------------------------------------------ Machines

    private void renderMachines(GuiGraphics g, int mx, int my) {
        int fx = left + 2;
        for (int i = 0; i < FILTERS.length; i++) {
            int w = font.width(skin.label(FILTERS[i])) + 12, k = i;
            button(g, mx, my, fx, top + 24, w, 14, FILTERS[i], true, filter == i, () -> {
                filter = k;
                list.at = 0;
            });
            fx += w + 2;
        }
        int lw = W * 9 / 20, y = top + 42, h = H - 44;
        McStyle.display(g, left + 1, y, lw, h);
        list.area(left + 3, y + 2, lw - 4, h - 4);
        g.enableScissor(list.x, list.y, list.x + list.w, list.y + list.h);
        int ry = list.y - list.at, start = ry;
        var types = byType(true);
        for (var e : types.entrySet()) {
            List<Machine> ms = e.getValue();
            boolean fold = folded.contains(e.getKey());
            if (ms.size() > 1) {
                typeHeader(g, mx, my, ry, e.getKey(), ms, fold);
                ry += HEAD + 1;
            }
            if (ms.size() > 1 && fold) continue;
            for (Machine m : ms) {
                machineRow(g, mx, my, ry, m, ms.size() > 1);
                ry += ROW + 1;
            }
        }
        if (types.isEmpty()) paragraph(g, machines.isEmpty() ? "No multiblock of your team is loaded right now." : "Nothing matches.",
                list.x + 6, list.y + 6, list.w - 12, skin.dim);
        g.disableScissor();
        list.content = ry - start;
        scrollbar(g, list);

        int dx = left + lw + 4;
        renderDetails(g, mx, my, dx, y, left + W - 1 - dx, h);
    }

    private void typeHeader(GuiGraphics g, int mx, int my, int y, String type, List<Machine> ms, boolean fold) {
        int x = list.x, w = list.w - 4, bx = x + w - 52;
        boolean over = over(list, mx, my, x, y, bx - x, HEAD);
        g.fill(x, y, x + w, y + HEAD, over ? skin.rowHover : skin.tile);
        String n = " x" + ms.size();
        g.drawString(font, fold ? "+" : "-", x + 4, y + 4, skin.dim, false);
        String name = McStyle.fit(font, ms.get(0).name, bx - x - 18 - font.width(n));
        g.drawString(font, name, x + 13, y + 4, skin.heading, false);
        g.drawString(font, n, x + 13 + font.width(name), y + 4, skin.dim, false);
        hit(list, x, y, bx - x, HEAD, () -> {
            if (!folded.remove(type)) folded.add(type);
        });
        if (over) tooltip = List.of(Component.literal(ms.get(0).name), Component.literal("Click: fold or unfold").withStyle(ChatFormatting.GRAY));
        onOff(g, mx, my, bx, y + 1, "all your " + ms.get(0).name + " machines", on -> switchType(type, on));
        marks.add("type", x, y, bx - x, HEAD);
    }

    /** two small buttons that switch several machines; 50 wide, 13 tall, inside the list */
    private void onOff(GuiGraphics g, int mx, int my, int x, int y, String what, java.util.function.Consumer<Boolean> press) {
        for (int i = 0; i < 2; i++) {
            boolean on = i == 0;
            int bx = x + i * 26;
            boolean over = over(list, mx, my, bx, y, 24, 13);
            McStyle.button(g, font, bx, y, 24, 13, on ? "On" : "Off", over, true, false);
            hit(list, bx, y, 24, 13, () -> press.accept(on));
            marks.add(on ? "allon" : "alloff", bx, y, 24, 13);
            if (over) tooltip = List.of(Component.literal("Switch " + (on ? "on " : "off ") + what),
                    Component.literal(on ? "Those already on are left alone." : "Each one finishes its run first, so nothing is lost.").withStyle(ChatFormatting.GRAY));
        }
    }

    private void machineRow(GuiGraphics g, int mx, int my, int y, Machine m, boolean nested) {
        int x = list.x, w = list.w - 4, sx = x + w - 24;
        boolean sel = m.at.equals(selected), over = over(list, mx, my, x, y, sx - x, ROW);
        g.fill(x, y, x + w, y + ROW, sel ? skin.rowSel : over ? skin.rowHover : skin.row);
        g.fill(x, y, x + 2, y + ROW, color(m.state));
        g.renderItem(stack(m.item), x + (nested ? 10 : 4), y + 2);
        int tx = x + (nested ? 30 : 24), tw = sx - tx - 4;
        g.drawString(font, McStyle.fit(font, nested ? where(m.at) : m.name, tw), tx, y + 2, skin.light, false);
        String sub = m.state == MachineState.RUNNING && m.duration > 0
                ? "Running " + 100L * m.progress / m.duration + "%" + (m.on ? "" : ", then off")
                : m.state.label;
        LayoutDraw.small(g, font, McStyle.fit(font, sub, (int) (tw / 0.75f)), tx, y + 12, color(m.state), 0.75f);
        hit(list, x, y, sx - x, ROW, () -> select(m.at));
        marks.add("row", x, y, sx - x, ROW);
        if (over) {
            List<Component> tip = new ArrayList<>(List.of(Component.literal(m.name)));
            if (!m.reason.getString().isEmpty()) tip.add(m.reason.copy().withStyle(ChatFormatting.GRAY));
            tip.add(Component.literal(where(m.at)).withStyle(ChatFormatting.DARK_GRAY));
            tooltip = tip;
        }
        machineToggle(g, mx, my, list, sx, y + 5, m);
    }

    private void machineToggle(GuiGraphics g, int mx, int my, Scroll s, int x, int y, Machine m) {
        toggle(g, x, y, m.on, m.switchable);
        marks.add("switch", x, y, 20, 10);
        if (m.switchable) hit(s, x, y, 20, 10, () -> switchOne(m));
        if (over(s, mx, my, x, y, 20, 10)) tooltip = List.of(Component.literal(!m.switchable ? "Can't be switched: it isn't built completely, or has no switch."
                : m.on ? "On. Click to switch it off (it finishes its run first)." : "Off. Click to switch it on."));
    }

    // ------------------------------------------------------------------ the picked machine

    private void renderDetails(GuiGraphics g, int mx, int my, int x, int y, int w, int h) {
        McStyle.display(g, x, y, w, h);
        int ix = x + 6, iw = w - 12;
        Machine m = machine(selected);
        if (m == null) {
            paragraph(g, selected != null && !machines.isEmpty() ? "That machine isn't loaded any more." : "Pick a machine to see what it does, what is wrong with it "
                    + "and what is in its hatches and buses.", ix, y + 6, iw, skin.dim);
            return;
        }
        g.renderItem(stack(m.item), ix, y + 5);
        g.drawString(font, McStyle.fit(font, m.name, iw - 46), ix + 20, y + 5, skin.heading, false);
        g.drawString(font, McStyle.fit(font, where(m.at), iw - 46), ix + 20, y + 15, skin.dim, false);
        Scroll fixed = new Scroll();
        fixed.area(x, y, w, h);
        machineToggle(g, mx, my, fixed, ix + iw - 20, y + 8, m);
        int px = ix, pw = (iw - 4) / 3;
        for (int i = 0; i < PAGES.length; i++) {
            int k = i;
            button(g, mx, my, px, y + 27, pw, 13, PAGES[i], true, page == i, () -> {
                page = k;
                part = -1;
                detail.at = 0;
            });
            marks.add("page", px, y + 27, pw, 13);
            px += pw + 2;
        }
        // actions at the bottom
        int by = y + h - 18, bw = (iw - 6) / 4;
        GlobalPos at = m.at;
        boolean locked = one != null && one.status.locked() != null;
        action(g, mx, my, ix, by, bw, "Find", "Marks it in the world for 30 seconds", () -> atMachine("point", at));
        action(g, mx, my, ix + bw + 2, by, bw, "Open", "Opens its own screen (within view distance)", () -> atMachine("open", at));
        action(g, mx, my, ix + 2 * (bw + 2), by, bw, locked ? "Unlock" : "Lock", "Recipe lock: it only runs the recipe it runs now (or ran last)", () -> atMachine("lock", at));
        action(g, mx, my, ix + 3 * (bw + 2), by, bw, "3D", "Its structure in 3D, with every block it needs", () -> show3d(m));

        detail.area(ix, y + 43, iw, by - 3 - (y + 43));
        if (one == null) {
            g.drawString(font, "Asking the server...", ix, y + 47, skin.dim, false);
            return;
        }
        g.enableScissor(detail.x, detail.y, detail.x + detail.w, detail.y + detail.h);
        int start = detail.y + 2 - detail.at;
        int end = switch (page) {
            case ABOUT -> about(g, m.item, start, detail.w - 6);
            case PARTS -> part >= 0 ? onePart(g, mx, my, start) : parts(g, mx, my, start);
            default -> status(g, mx, my, start);
        };
        g.disableScissor();
        detail.content = end - start + 4;
        scrollbar(g, detail);
    }

    private void action(GuiGraphics g, int mx, int my, int x, int y, int w, String label, String tip, Runnable press) {
        button(g, mx, my, x, y, w, 14, label, true, false, press);
        marks.add("action", x, y, w, 14);
        if (in(mx, my, x, y, w, 14)) tooltip = List.of(Component.literal(tip));
    }

    private void show3d(Machine m) {
        if (GTRegistries.MACHINES.get(new ResourceLocation(m.type)) instanceof MultiblockMachineDefinition def) BigPreviewScreen.open(def);
    }

    /** wrapped text; returns the y under it */
    private int paragraph(GuiGraphics g, String text, int x, int y, int w, int color) {
        for (FormattedCharSequence l : font.split(FormattedText.of(text), w)) {
            g.drawString(font, l, x, y, color, false);
            y += 10;
        }
        return y;
    }

    private int line(GuiGraphics g, int y, String label, String value) {
        int w = detail.w - 6;
        g.drawString(font, label, detail.x, y, skin.dim, false);
        g.drawString(font, value, detail.x + w - font.width(value), y, skin.light, false);
        return y + 11;
    }

    private int status(GuiGraphics g, int mx, int my, int y) {
        MachineStatus s = one.status;
        int x = detail.x, w = detail.w - 6;
        StatusDraw.light(g, x, y + 2, s.state());
        g.drawString(font, s.state().label, x + 9, y, color(s.state()), false);
        y += 13;
        for (String line : one.status.state() == diagnosed ? diagnosis : List.<String>of()) {
            if (line.length() < 3) continue;
            char k = line.charAt(0);
            // a healthy machine's one line only repeats its state
            if (k == 'O') continue;
            int c = k == 'E' ? skin.red : k == 'W' ? skin.amber : skin.dim;
            g.fill(x, y, x + 2, y + 8, c);
            y = paragraph(g, line.substring(2), x + 6, y, w - 6, k == 'I' ? skin.dim : skin.light) + 2;
        }
        if (!s.inputs().isEmpty() || !s.outputs().isEmpty() || !s.fluidInputs().isEmpty() || !s.fluidOutputs().isEmpty()) {
            List<Component> t = StatusDraw.recipeStrip(g, s, x, y, w, mx, my);
            if (t != null && over(detail, mx, my, x, y, w, 16)) tooltip = t;
            y += 20;
        }
        if (s.duration() > 0) {
            StatusDraw.bar(g, x + 1, y, w - 2, 3, s.progressFraction(), color(s.state()) & 0xFFFFFF);
            y = line(g, y + 7, "Time left", StatusDraw.time(s.ticksLeft()));
        }
        if (s.eut() != 0) {
            g.drawString(font, s.eut() > 0 ? "Uses" : "Makes", x, y, skin.dim, false);
            Component e = StatusDraw.eut(Math.abs(s.eut()));
            g.drawString(font, e, x + w - font.width(e), y, skin.light, false);
            y += 11;
        }
        if (one.capacity > 0) {
            y = line(g, y, "Stored power", StatusDraw.num(one.stored) + " / " + StatusDraw.num(one.capacity) + " EU");
        }
        if (s.parallels() > 1) y = line(g, y, "Parallels", StatusDraw.num(s.parallels()));
        if (s.locked() != null) y = line(g, y, "Recipe lock", "on");
        var st = s.stats();
        y = line(g, y, "Running (last 10 min)", Math.round(st.uptime * 100) + "%");
        if (st.itemsPerMinute > 0) y = line(g, y, "Items a minute", StatusDraw.num(st.itemsPerMinute));
        if (st.fluidPerMinute > 0) y = line(g, y, "Fluid a minute", StatusDraw.num(st.fluidPerMinute) + " L");
        LayoutDraw.minuteBars(g, x, y, w, 14, st.uptimeHistory, skin.green, skin.amber, skin.track);
        if (over(detail, mx, my, x, y, w, 14)) tooltip = List.of(Component.literal("Time running in each of the last ten minutes, newest right"));
        y += 18;
        List<String> in = new ArrayList<>();
        for (Group gr : groups) if (gr.members.contains(one.at)) in.add(gr.name);
        if (!in.isEmpty()) y = paragraph(g, "In group: " + String.join(", ", in), x, y, w, skin.dim);
        return y;
    }

    /** an item's own description (what its tooltip says), without the name */
    private int about(GuiGraphics g, String item, int y, int w) {
        List<Component> tip = StatusDraw.description(stack(item));
        boolean any = false;
        for (int i = 0; i < tip.size(); i++) {
            if (tip.get(i).getString().isBlank()) {
                y += 4;
                continue;
            }
            any = true;
            for (FormattedCharSequence l : font.split(tip.get(i), w)) {
                g.drawString(font, l, detail.x, y, skin.light, false);
                y += 10;
            }
            y += 1;
        }
        return any ? y : paragraph(g, "It has no description.", detail.x, y, w, skin.dim);
    }

    private int parts(GuiGraphics g, int mx, int my, int y) {
        if (one.parts.isEmpty()) return paragraph(g, one.status.state() == MachineState.UNFORMED ? "Its hatches and buses show here once the structure is complete."
                : "It has no hatches or buses.", detail.x, y, detail.w - 6, skin.dim);
        int w = detail.w - 5;
        for (int i = 0; i < one.parts.size(); i++) {
            CompoundTag p = one.parts.getCompound(i);
            boolean over = over(detail, mx, my, detail.x, y, w, ROW);
            g.fill(detail.x, y, detail.x + w, y + ROW, over ? skin.rowHover : skin.row);
            g.renderItem(stack(p.getString("item")), detail.x + 2, y + 2);
            ListTag icons = p.getList("icons", Tag.TAG_COMPOUND);
            int ix = detail.x + w - 3 - icons.size() * 11;
            for (int k = 0; k < icons.size(); k++) content(g, icons.getCompound(k), ix + k * 11, y + 5, 0.62f);
            g.drawString(font, McStyle.fit(font, p.getString("name"), ix - detail.x - 24), detail.x + 21, y + 2, skin.light, false);
            LayoutDraw.small(g, font, McStyle.fit(font, p.getString("sum"), (int) ((ix - detail.x - 24) / 0.75f)), detail.x + 21, y + 12, skin.dim, 0.75f);
            int k = i;
            hit(detail, detail.x, y, w, ROW, () -> {
                part = k;
                detail.at = 0;
            });
            marks.add("part", detail.x, y, w, ROW);
            if (over) tooltip = List.of(Component.literal(p.getString("name")), Component.literal("Click: what's in it and what it does").withStyle(ChatFormatting.GRAY));
            y += ROW + 1;
        }
        return y;
    }

    private int onePart(GuiGraphics g, int mx, int my, int y) {
        CompoundTag p = one.parts.getCompound(part);
        int x = detail.x, w = detail.w - 6;
        BlockPos pos = BlockPos.of(p.getLong("pos"));
        for (int i = 0; i < 2; i++) {
            int bx = x + i * 42;
            boolean back = i == 0;
            McStyle.button(g, font, bx, y, 40, 13, back ? "Back" : "Find", over(detail, mx, my, bx, y, 40, 13), true, false);
            marks.add(back ? "back" : "findpart", bx, y, 40, 13);
            hit(detail, bx, y, 40, 13, () -> {
                if (back) {
                    part = -1;
                    detail.at = 0;
                    return;
                }
                CompoundTag t = op("point");
                t.put("at", ControlGroups.pos(one.at));
                t.putLong("part", pos.asLong());
                ask(t);
            });
        }
        y += 18;
        g.renderItem(stack(p.getString("item")), x, y - 1);
        g.drawString(font, McStyle.fit(font, p.getString("name"), w - 20), x + 20, y, skin.heading, false);
        g.drawString(font, pos.toShortString(), x + 20, y + 10, skin.dim, false);
        y += 23;
        if (!p.getString("sum").isEmpty()) y = paragraph(g, p.getString("sum"), x, y, w, skin.accent) + 2;
        ListTag icons = p.getList("icons", Tag.TAG_COMPOUND);
        for (int k = 0; k < icons.size(); k++) {
            CompoundTag c = icons.getCompound(k);
            content(g, c, x, y, 1f);
            String amount = String.format(Locale.ROOT, "%,d", c.getInt("n")) + (c.contains("f") ? " L " : " x ");
            g.drawString(font, McStyle.fit(font, amount + contentName(c), w - 20), x + 20, y + 4, skin.light, false);
            y += 18;
        }
        return about(g, p.getString("item"), y + 4, w);
    }

    private static FluidStack fluid(CompoundTag c) {
        return new FluidStack(BuiltInRegistries.FLUID.get(new ResourceLocation(c.getString("f"))), Math.max(1, c.getInt("n")));
    }

    private static String contentName(CompoundTag c) {
        return c.contains("f") ? fluid(c).getDisplayName().getString() : stack(c.getString("i")).getHoverName().getString();
    }

    private static void content(GuiGraphics g, CompoundTag c, int x, int y, float scale) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(scale, scale, 1);
        if (c.contains("f")) com.lowdragmc.lowdraglib.gui.util.DrawerHelper.drawFluidForGui(g,
                com.lowdragmc.lowdraglib.side.fluid.FluidStack.create(fluid(c).getFluid(), 1000), 1000, 0, 0, 16, 16);
        else g.renderItem(stack(c.getString("i")), 0, 0);
        g.pose().popPose();
    }

    // ------------------------------------------------------------------ Groups

    private void renderGroups(GuiGraphics g, int mx, int my) {
        int lw = W * 9 / 20, y = top + 42, h = H - 44;
        button(g, mx, my, left + 2, top + 24, 70, 14, "New group", true, false, () -> {
            awaitingGroup = true;
            ask(op("new"));
        });
        marks.add("newgroup", left + 2, top + 24, 70, 14);
        McStyle.display(g, left + 1, y, lw, h);
        list.area(left + 3, y + 2, lw - 4, h - 4);
        g.enableScissor(list.x, list.y, list.x + list.w, list.y + list.h);
        int ry = list.y - list.at, start = ry;
        for (Group gr : groups) {
            int x = list.x, w = list.w - 4, bx = x + w - 52, on = 0, loaded = 0;
            for (GlobalPos at : gr.members) {
                Machine m = machine(at);
                if (m == null) continue;
                loaded++;
                if (m.on) on++;
            }
            boolean over = over(list, mx, my, x, ry, bx - x, ROW);
            g.fill(x, ry, x + w, ry + ROW, gr.id == group ? skin.rowSel : over ? skin.rowHover : skin.row);
            g.drawString(font, McStyle.fit(font, gr.name, bx - x - 8), x + 4, ry + 2, skin.light, false);
            LayoutDraw.small(g, font, gr.members.isEmpty() ? "empty" : on + " of " + gr.members.size() + " on"
                    + (loaded < gr.members.size() ? ", " + (gr.members.size() - loaded) + " not loaded" : ""), x + 4, ry + 12, skin.dim, 0.75f);
            hit(list, x, ry, bx - x, ROW, () -> pickGroup(gr));
            marks.add("group", x, ry, bx - x, ROW);
            onOff(g, mx, my, bx, ry + 3, "the group " + gr.name, v -> switchGroup(gr, v));
            ry += ROW + 1;
        }
        if (groups.isEmpty()) paragraph(g, "Put the machines of one production line in a group and switch them together.\n\nPress New group to start.",
                list.x + 6, list.y + 6, list.w - 12, skin.dim);
        g.disableScissor();
        list.content = ry - start;
        scrollbar(g, list);

        int dx = left + lw + 4, dw = left + W - 1 - dx, ix = dx + 6, iw = dw - 12;
        McStyle.display(g, dx, y, dw, h);
        Group gr = group();
        if (gr == null) return;
        nameBox.setX(ix + 1);
        nameBox.setY(y + 6);
        nameBox.setWidth(iw - 52);
        button(g, mx, my, ix + iw - 47, y + 5, 47, 14, "Rename", !nameBox.getValue().isBlank() && !nameBox.getValue().equals(gr.name), false, this::rename);
        int half = (iw - 2) / 2;
        button(g, mx, my, ix, y + 23, half, 14, picking ? "Done" : "Choose machines", true, picking, () -> {
            picking = !picking;
            detail.at = 0;
        });
        marks.add("choose", ix, y + 23, half, 14);
        button(g, mx, my, ix + half + 2, y + 23, half, 14, confirmDelete ? "Really delete?" : "Delete group", true, confirmDelete, () -> {
            if (confirmDelete) {
                CompoundTag t = op("delete");
                t.putInt("id", gr.id);
                ask(t);
            }
            confirmDelete = !confirmDelete;
        });
        detail.area(ix, y + 41, iw, h - 45);
        g.enableScissor(detail.x, detail.y, detail.x + detail.w, detail.y + detail.h);
        int my0 = detail.y - detail.at, ey = picking ? picker(g, mx, my, my0, gr) : members(g, mx, my, my0, gr);
        g.disableScissor();
        detail.content = ey - my0;
        scrollbar(g, detail);
    }

    private void rename() {
        Group gr = group();
        if (gr == null || nameBox.getValue().isBlank()) return;
        CompoundTag t = op("rename");
        t.putInt("id", gr.id);
        t.putString("name", nameBox.getValue());
        ask(t);
        nameBox.setFocused(false);
        setFocused(null);
    }

    private int members(GuiGraphics g, int mx, int my, int y, Group gr) {
        int x = detail.x, w = detail.w - 5;
        if (gr.members.isEmpty()) return paragraph(g, "No machines yet. Press Choose machines.", x, y + 4, w, skin.dim);
        for (GlobalPos at : gr.members) {
            Machine m = machine(at);
            boolean over = over(detail, mx, my, x, y, w - 40, ROW);
            g.fill(x, y, x + w, y + ROW, over ? skin.rowHover : skin.row);
            g.fill(x, y, x + 2, y + ROW, m == null ? skin.dim : color(m.state));
            if (m != null) g.renderItem(stack(m.item), x + 4, y + 2);
            g.drawString(font, McStyle.fit(font, m == null ? "Not loaded, or gone" : m.name, w - 66), x + 23, y + 2, m == null ? skin.dim : skin.light, false);
            LayoutDraw.small(g, font, (m == null ? "" : m.state.label + ", ") + where(at), x + 23, y + 12, skin.dim, 0.75f);
            if (m != null) {
                hit(detail, x, y, w - 40, ROW, () -> {
                    setTab(MACHINES);
                    select(at);
                });
                machineToggle(g, mx, my, detail, x + w - 37, y + 5, m);
            }
            boolean rm = over(detail, mx, my, x + w - 14, y + 4, 12, 12);
            g.drawString(font, "x", x + w - 11, y + 6, rm ? skin.red : skin.dim, false);
            hit(detail, x + w - 14, y + 4, 12, 12, () -> member(gr, at, "", false));
            if (rm) tooltip = List.of(Component.literal("Take it out of the group"));
            y += ROW + 1;
        }
        return y;
    }

    /** every machine with a tick box; a type's box takes all of that type */
    private int picker(GuiGraphics g, int mx, int my, int y, Group gr) {
        int x = detail.x, w = detail.w - 5;
        for (var e : byType(false).entrySet()) {
            List<Machine> ms = e.getValue();
            if (ms.size() > 1) {
                boolean all = ms.stream().allMatch(m -> gr.members.contains(m.at)), over = over(detail, mx, my, x, y, w, HEAD);
                g.fill(x, y, x + w, y + HEAD, over ? skin.rowHover : skin.tile);
                box(g, x + 3, y + 3, all);
                g.drawString(font, McStyle.fit(font, "All " + ms.size() + ": " + ms.get(0).name, w - 20), x + 17, y + 4, skin.heading, false);
                hit(detail, x, y, w, HEAD, () -> member(gr, null, e.getKey(), !all));
                marks.add("picktype", x, y, w, HEAD);
                y += HEAD + 1;
            }
            for (Machine m : ms) {
                boolean in = gr.members.contains(m.at), over = over(detail, mx, my, x, y, w, HEAD);
                int ind = ms.size() > 1 ? 10 : 0;
                g.fill(x, y, x + w, y + HEAD, over ? skin.rowHover : skin.row);
                box(g, x + 3 + ind, y + 3, in);
                g.drawString(font, McStyle.fit(font, ms.size() > 1 ? where(m.at) : m.name, w - 20 - ind), x + 17 + ind, y + 4, skin.light, false);
                hit(detail, x, y, w, HEAD, () -> member(gr, m.at, "", !in));
                marks.add("pick", x, y, w, HEAD);
                y += HEAD + 1;
            }
        }
        return y;
    }

    private void box(GuiGraphics g, int x, int y, boolean on) {
        g.fill(x, y, x + 9, y + 9, skin.track);
        g.renderOutline(x, y, 9, 9, on ? skin.green : skin.dim);
        if (on) g.fill(x + 2, y + 2, x + 7, y + 7, skin.green);
    }

    // ------------------------------------------------------------------ Power

    private void renderPower(GuiGraphics g, int mx, int my) {
        int rx = left + 2;
        for (int i = 0; i < RANGES.length; i++) {
            int w = font.width(skin.label(RANGES[i])) + 12, k = i;
            button(g, mx, my, rx, top + 24, w, 14, RANGES[i], true, range == i, () -> {
                range = k;
                ask(new CompoundTag());
            });
            rx += w + 2;
        }

        double use = 0, make = 0;
        Map<String, long[]> types = new LinkedHashMap<>(); // EU/t, machines running
        Map<String, Machine> first = new LinkedHashMap<>();
        for (Machine m : machines) {
            if (m.eut > 0) use += m.eut;
            else make -= m.eut;
            if (m.eut == 0) continue;
            long[] v = types.computeIfAbsent(m.type, k -> new long[2]);
            v[0] += m.eut;
            v[1]++;
            first.putIfAbsent(m.type, m);
        }
        int y = top + 42, h = H - 44;
        McStyle.display(g, left + 1, y, W - 2, 32);
        int col = (W - 12) / 3;
        readout(g, left + 7, y + 5, "Using now", StatusDraw.eut((long) use), use > 0 ? skin.amber : skin.dim);
        readout(g, left + 7 + col, y + 5, "Making now", StatusDraw.eut((long) make), make > 0 ? skin.green : skin.dim);
        double net = make - use;
        readout(g, left + 7 + 2 * col, y + 5, net < 0 ? "More used than made" : "Left over", StatusDraw.eut((long) Math.abs(net)), net < 0 ? skin.red : skin.green);

        int gy = y + 35, gh = h - 35, gw = W * 11 / 20;
        McStyle.display(g, left + 1, gy, gw, gh);
        graph(g, left + 1, gy, gw, gh, mx, my);

        int lx = left + gw + 4, lw = left + W - 1 - lx;
        McStyle.display(g, lx, gy, lw, gh);
        g.drawString(font, skin.label("By machine"), lx + 6, gy + 5, skin.heading, false);
        list.area(lx + 5, gy + 17, lw - 8, gh - 20);
        g.enableScissor(list.x, list.y, list.x + list.w, list.y + list.h);
        int ry = list.y - list.at, start = ry;
        List<String> order = new ArrayList<>(types.keySet());
        order.sort(Comparator.comparingLong(k -> -Math.abs(types.get(k)[0])));
        long most = order.isEmpty() ? 1 : Math.max(1, Math.abs(types.get(order.get(0))[0]));
        for (String type : order) {
            long[] v = types.get(type);
            Machine m = first.get(type);
            int w = list.w - 5;
            boolean over = over(list, mx, my, list.x, ry, w, ROW + 2);
            if (over) g.fill(list.x, ry, list.x + w, ry + ROW + 2, skin.rowHover);
            String amount = (v[0] < 0 ? "+" : "") + StatusDraw.num(Math.abs(v[0]));
            g.drawString(font, McStyle.fit(font, m.name, w - font.width(amount) - 8), list.x + 2, ry + 3, skin.light, false);
            g.drawString(font, amount, list.x + w - 2 - font.width(amount), ry + 3, v[0] < 0 ? skin.green : skin.amber, false);
            g.fill(list.x + 2, ry + 15, list.x + w - 2, ry + 18, skin.track);
            g.fill(list.x + 2, ry + 15, list.x + 2 + Math.max(1, (int) ((w - 4) * (double) Math.abs(v[0]) / most)), ry + 18, v[0] < 0 ? skin.green : skin.amber);
            if (over) tooltip = List.of(Component.literal(m.name), Component.literal(v[1] + " running, " + String.format(Locale.ROOT, "%,d", Math.abs(v[0])) + " EU/t "
                    + (v[0] < 0 ? "made" : "used")).withStyle(ChatFormatting.GRAY), Component.literal("Click: show them in Machines").withStyle(ChatFormatting.DARK_AQUA));
            hit(list, list.x, ry, w, ROW + 2, () -> {
                setTab(MACHINES);
                filter = 0;
                search.setValue(m.name);
                select(m.at);
            });
            marks.add("user", list.x, ry, w, ROW + 2);
            ry += ROW + 3;
        }
        if (order.isEmpty()) paragraph(g, "None of your multiblocks uses or makes power right now.", list.x, list.y + 2, list.w - 4, skin.dim);
        g.disableScissor();
        list.content = ry - start;
        scrollbar(g, list);
    }

    private void readout(GuiGraphics g, int x, int y, String label, Component value, int color) {
        g.drawString(font, skin.label(label), x, y, skin.dim, false);
        g.drawString(font, value.getString(), x, y + 12, color, false);
    }

    private void graph(GuiGraphics g, int x, int y, int w, int h, int mx, int my) {
        g.fill(x + 6, y + 8, x + 12, y + 10, skin.amber);
        g.drawString(font, "used", x + 15, y + 5, skin.dim, false);
        g.fill(x + 44, y + 8, x + 50, y + 10, skin.green);
        g.drawString(font, "made", x + 53, y + 5, skin.dim, false);
        int n = used.length;
        if (n < 2 || made.length != n) {
            paragraph(g, "Collecting: one point every " + PowerUse.SECONDS + " seconds.", x + 8, y + h / 2 - 8, w - 16, skin.dim);
            return;
        }
        double max = 1;
        for (int i = 0; i < n; i++) max = Math.max(max, Math.max(used[i], made[i]));
        String[] labels = new String[3];
        int lw = 0;
        for (int i = 0; i < 3; i++) {
            labels[i] = StatusDraw.num(max * i / 2);
            lw = Math.max(lw, font.width(labels[i]));
        }
        int pl = x + lw + 10, pr = x + w - 7, pt = y + 19, pb = y + h - 16;
        for (int i = 0; i < 3; i++) {
            int gy = pb - (pb - pt) * i / 2;
            g.fill(pl, gy, pr, gy + 1, skin.edge);
            g.drawString(font, labels[i], pl - 4 - font.width(labels[i]), gy - 4, skin.dim, false);
        }
        int span = (n - 1) * PowerUse.SECONDS;
        g.drawString(font, StatusDraw.time(span * 20) + " ago", pl, pb + 5, skin.dim, false);
        g.drawString(font, "now", pr - font.width("now"), pb + 5, skin.dim, false);
        curve(g, made, max, pl, pr, pt, pb, skin.green);
        curve(g, used, max, pl, pr, pt, pb, skin.amber);
        if (in(mx, my, pl, pt, pr - pl, pb - pt)) {
            int i = (int) Math.round((mx - pl) / (double) (pr - pl - 1) * (n - 1));
            i = Math.max(0, Math.min(n - 1, i));
            g.fill(mx, pt, mx + 1, pb, skin.light & 0x80FFFFFF);
            tooltip = List.of(Component.literal(i == n - 1 ? "now" : StatusDraw.time((n - 1 - i) * PowerUse.SECONDS * 20) + " ago").withStyle(ChatFormatting.GRAY),
                    Component.literal("Used: " + StatusDraw.num(used[i]) + " EU/t"), Component.literal("Made: " + StatusDraw.num(made[i]) + " EU/t"));
        }
    }

    private static void curve(GuiGraphics g, double[] v, double max, int pl, int pr, int pt, int pb, int color) {
        int prev = -1;
        for (int cx = pl; cx < pr; cx++) {
            double at = (cx - pl) / (double) Math.max(1, pr - pl - 1) * (v.length - 1);
            int i = Math.min(v.length - 2, (int) at);
            double val = v[i] + (v[i + 1] - v[i]) * (at - i);
            int cy = pb - (int) Math.round(val / max * (pb - pt));
            g.fill(cx, prev < 0 ? cy : Math.min(prev, cy), cx + 1, (prev < 0 ? cy : Math.max(prev, cy)) + 1, color);
            prev = cy;
        }
    }

    // ------------------------------------------------------------------ input

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (StyleButton.click(mx, my, button, 4, StyleButton.cornerY(height))) return true;
        for (EditBox b : List.of(search, nameBox)) b.setFocused(false);
        setFocused(null);
        if (super.mouseClicked(mx, my, button)) return true;
        if (button != 0) return false;
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit h = hits.get(i);
            if (!in(mx, my, h.x, h.y, h.w, h.h)) continue;
            GtnhClient.clickSound();
            h.press.run();
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double delta) {
        for (Scroll s : List.of(list, detail)) {
            if (s == detail && tab == POWER || !in(mx, my, s.x, s.y, s.w, s.h)) continue;
            s.at = Math.max(0, Math.min(Math.max(0, s.content - s.h), s.at - (int) (delta * 18)));
            return true;
        }
        return false;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (search.isFocused() || nameBox.isFocused()) {
            if (key == GLFW.GLFW_KEY_ENTER && nameBox.isFocused()) {
                rename();
                return true;
            }
            if (key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_ENTER) {
                search.setFocused(false);
                nameBox.setFocused(false);
                setFocused(null);
                return true;
            }
            return super.keyPressed(key, scan, mods);
        }
        if (key == GLFW.GLFW_KEY_TAB) {
            setTab((tab + 1) % TABS.length);
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    // ------------------------------------------------------------------ dev tests

    @Override
    public String probe(String key) {
        if (key.equals("tab")) return TABS[tab];
        if (key.equals("machines")) return Integer.toString(machines.size());
        if (key.equals("on")) return Long.toString(machines.stream().filter(Machine::on).count());
        if (key.equals("groups")) return Integer.toString(groups.size());
        if (key.equals("members")) return group() == null ? "none" : Integer.toString(group().members.size());
        if (key.equals("selected")) return machine(selected) == null ? "none" : machine(selected).name.replace(' ', '_');
        if (key.equals("details")) return Boolean.toString(one != null);
        if (key.equals("parts")) return one == null ? "none" : Integer.toString(one.parts.size());
        if (key.equals("message")) return message.replace(' ', '_');
        if (key.equals("points")) return Integer.toString(used.length);
        if (key.startsWith("count:")) return Integer.toString(marks.count(key.substring(6)));
        if (key.startsWith("at:")) {
            String[] p = key.split(":");
            return marks.at(p[1], Integer.parseInt(p[2]));
        }
        return null;
    }
}
