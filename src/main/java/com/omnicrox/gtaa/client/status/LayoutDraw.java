package com.omnicrox.gtaa.client.status;

import com.omnicrox.gtaa.common.status.MachineState;
import com.omnicrox.gtaa.common.status.MachineStatus;
import com.omnicrox.gtaa.config.GuiStyle;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Drawing shared by the own layouts of the Apex Night, Phosphor Terminal and Blueprint styles (Multiblock Configurator,
 * Machine Overview, the GT New Horizons machine screens): state colours by style, gradient / ASCII / drafting progress
 * bars, dotted leaders, labelled boxes, chips. Everything it shows comes from a {@link MachineStatus}.
 */
@OnlyIn(Dist.CLIENT)
public final class LayoutDraw {

    private LayoutDraw() {}

    /** what a state means to the player: the colour family a layout draws it in */
    public enum Kind {
        RUN("Running"), WAIT("Waiting"), PROBLEM("Problem"), IDLE("Idle"), OFF("Off");

        public final String word;

        Kind(String word) {
            this.word = word;
        }
    }

    public static Kind kind(MachineState s) {
        if (s == MachineState.RUNNING) return Kind.RUN;
        if (s.problem) return Kind.PROBLEM;
        if (s == MachineState.OFF) return Kind.OFF;
        if (s == MachineState.IDLE) return Kind.IDLE;
        return Kind.WAIT;
    }

    /** the colour of a state in the given style (the classic layouts use the state's own colour) */
    public static int color(GuiStyle style, MachineState s) {
        Kind k = kind(s);
        return switch (style) {
            case APEX_NIGHT -> switch (k) {
                case RUN -> 0xFF5BE38A;
                case WAIT -> 0xFFF2B441;
                case PROBLEM -> 0xFFFF6174;
                case IDLE -> 0xFF8A91AD;
                case OFF -> 0xFF5E6684;
            };
            case PHOSPHOR -> switch (k) {
                case RUN -> 0xFF46FF7A;
                case WAIT -> 0xFFFFB000;
                case PROBLEM -> 0xFFFF4848;
                case IDLE -> 0xFF1E9E46;
                case OFF -> 0xFF0F6B2E;
            };
            case BLUEPRINT -> switch (k) {
                case RUN -> 0xFF7CF2A8;
                case WAIT -> 0xFFFFC14D;
                case PROBLEM -> 0xFFFF6B6B;
                case IDLE -> 0xFF86B3D6;
                case OFF -> 0xFF4F7AA3;
            };
            default -> 0xFF000000 | s.color;
        };
    }

    /** the word a card shows: Running / Waiting / Problem / Idle / Off */
    public static String word(MachineState s) {
        return kind(s).word;
    }

    /** what it makes: the first output's name ("" when it runs nothing) */
    public static String recipe(MachineStatus s) {
        if (!s.outputs().isEmpty()) return s.outputs().get(0).getHoverName().getString();
        if (!s.fluidOutputs().isEmpty()) return s.fluidOutputs().get(0).getDisplayName().getString();
        return "";
    }

    /** the line under a machine's name: what it makes while it runs, else why it doesn't */
    public static String line(MachineStatus s) {
        if (s.state() == MachineState.RUNNING) {
            String r = recipe(s);
            if (!r.isEmpty()) return r;
        }
        String reason = s.reason().getString();
        return reason.isEmpty() ? s.state().label : reason;
    }

    /** blocks to the machine from the player, or null in another dimension */
    public static Integer meters(MachineStatus s) {
        var mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || !mc.level.dimension().location().equals(s.dimension())) return null;
        return (int) Math.round(Math.sqrt(s.pos().distToCenterSqr(mc.player.position())));
    }

    /** "41 m" or the other dimension's name */
    public static String distance(MachineStatus s) {
        Integer m = meters(s);
        return m != null ? m + " m" : s.dimension().getPath().replace('_', ' ');
    }

    /** items made in the last ten minutes (the tracker's per-minute buckets) */
    public static long made(MachineStatus s) {
        long n = 0;
        for (long v : s.stats().itemHistory) n += v;
        return n;
    }

    /** "Electric Blast Furnace" -> "EBF" */
    public static String initials(String name) {
        StringBuilder b = new StringBuilder();
        for (String w : name.split("[\\s\\-]+")) if (!w.isEmpty() && Character.isLetterOrDigit(w.charAt(0))) b.append(Character.toUpperCase(w.charAt(0)));
        return b.length() == 0 ? "MB" : b.length() > 5 ? b.substring(0, 5) : b.toString();
    }

    public static String caps(String s) {
        return s.toUpperCase(Locale.ROOT);
    }

    public static Component bold(String s) {
        return Component.literal(s).withStyle(ChatFormatting.BOLD);
    }

    // ------------------------------------------------------------------ shapes

    public static void outline(GuiGraphics g, int x, int y, int w, int h, int c) {
        g.fill(x, y, x + w, y + 1, c);
        g.fill(x, y + h - 1, x + w, y + h, c);
        g.fill(x, y, x + 1, y + h, c);
        g.fill(x + w - 1, y, x + w, y + h, c);
    }

    public static void rounded(GuiGraphics g, int x, int y, int w, int h, int fill, int line) {
        g.fill(x + 1, y, x + w - 1, y + h, line);
        g.fill(x, y + 1, x + w, y + h - 1, line);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, fill);
    }

    private static int lerp(int a, int b, float t) {
        int ar = (a >> 16) & 0xFF, ag = (a >> 8) & 0xFF, ab = a & 0xFF, br = (b >> 16) & 0xFF, bg = (b >> 8) & 0xFF, bb = b & 0xFF;
        return 0xFF000000 | (Math.round(ar + (br - ar) * t) << 16) | (Math.round(ag + (bg - ag) * t) << 8) | Math.round(ab + (bb - ab) * t);
    }

    /** Apex Night: a violet to cyan bar on a dark track */
    public static void gradientBar(GuiGraphics g, int x, int y, int w, int h, float f) {
        g.fill(x, y, x + w, y + h, 0xFF0A0C12);
        int filled = Math.round(w * Math.max(0, Math.min(1, f)));
        for (int i = 0; i < filled; i += 2) g.fill(x + i, y, x + Math.min(filled, i + 2), y + h, lerp(0xFF9D7BFF, 0xFF5CB8F0, i / (float) Math.max(1, w)));
    }

    /** Phosphor: "[" cells "]", lit cells up to the progress; returns the width drawn */
    public static int asciiBar(GuiGraphics g, Font font, int x, int y, int cells, float f, int on, int off) {
        g.drawString(font, "[", x, y, on, false);
        int cx = x + font.width("[") + 1;
        int lit = Math.round(cells * Math.max(0, Math.min(1, f)));
        for (int i = 0; i < cells; i++) {
            g.fill(cx, y + 1, cx + 3, y + 7, i < lit ? on : off);
            cx += 4;
        }
        g.drawString(font, "]", cx, y, on, false);
        return cx + font.width("]") - x;
    }

    /** Blueprint: a thin track line with end ticks, the done part as a thick orange line */
    public static void draftBar(GuiGraphics g, int x, int y, int w, float f, int track, int fill) {
        g.fill(x, y + 1, x + w, y + 2, track);
        g.fill(x, y - 2, x + 1, y + 5, fill);
        g.fill(x + w - 1, y - 2, x + w, y + 5, track);
        int d = Math.round(w * Math.max(0, Math.min(1, f)));
        if (d > 0) {
            g.fill(x, y, x + d, y + 3, fill);
            g.fill(x + d - 1, y - 2, x + d, y + 5, fill);
        }
    }

    /** Phosphor: "LABEL ..... value", the value starting at x + col */
    public static void leader(GuiGraphics g, Font font, int x, int y, int col, String label, String value, int labelColor, int valueColor) {
        g.drawString(font, label, x, y, labelColor, false);
        int dx = x + font.width(label) + 3, end = x + col - 4;
        while (dx + font.width(".") <= end) {
            g.drawString(font, ".", dx, y, labelColor & 0x80FFFFFF | 0x80000000, false);
            dx += font.width(".") + 1;
        }
        g.drawString(font, value, x + col, y, valueColor, false);
    }

    /** Blueprint: a box whose label sits on its top line */
    public static void labelBox(GuiGraphics g, Font font, int x, int y, int w, int h, String label, int line, int text, int fill) {
        if (fill != 0) g.fill(x, y, x + w, y + h, fill);
        outline(g, x, y, w, h, line);
        if (label != null && !label.isEmpty()) {
            int lw = font.width(label);
            g.fill(x + 6, y - 1, x + 10 + lw, y + 1, fill != 0 ? fill : 0xFF0C2340);
            g.drawString(font, label, x + 8, y - 4, text, false);
        }
    }

    /** a filled chip with text; returns its width */
    public static int chip(GuiGraphics g, Font font, int x, int y, String text, int fg, int bg) {
        int w = font.width(text) + 6;
        g.fill(x, y, x + w, y + 10, bg);
        g.drawString(font, text, x + 3, y + 1, fg, false);
        return w;
    }

    public static void item(GuiGraphics g, ItemStack s, int x, int y, float scale) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(scale, scale, 1);
        g.renderItem(s, 0, 0);
        g.pose().popPose();
    }

    /** a text drawn smaller */
    public static void small(GuiGraphics g, Font font, String text, int x, int y, int color, float scale) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(scale, scale, 1);
        g.drawString(font, text, 0, 0, color, false);
        g.pose().popPose();
    }

    /** the ten-minute chart: one bar per minute (oldest left), height = time running that minute */
    public static void minuteBars(GuiGraphics g, int x, int y, int w, int h, float[] values, int on, int low, int track) {
        int n = values.length;
        float bw = w / (float) n;
        for (int i = 0; i < n; i++) {
            int bx = x + Math.round(i * bw), bx2 = x + Math.round((i + 1) * bw) - 2;
            float v = Math.max(0, Math.min(1, values[i]));
            int bh = Math.max(1, Math.round(h * v));
            if (track != 0) g.fill(bx, y, Math.max(bx + 1, bx2), y + h, track);
            g.fill(bx, y + h - bh, Math.max(bx + 1, bx2), y + h, v < 0.34f ? low : on);
        }
    }

    // ------------------------------------------------------------------ marks (dev tests)

    /** where the layout drew its clickable things this frame, by kind, in drawing order (dev tests read them) */
    public static final class Marks {
        private final Map<String, List<int[]>> map = new LinkedHashMap<>();

        public void clear() {
            map.clear();
        }

        public void add(String kind, int x, int y, int w, int h) {
            map.computeIfAbsent(kind, k -> new ArrayList<>()).add(new int[] { x, y, w, h });
        }

        public int count(String kind) {
            return map.getOrDefault(kind, List.of()).size();
        }

        /** "x y" of the n-th (1-based) mark's centre, or null */
        public String at(String kind, int n) {
            var l = map.get(kind);
            if (l == null || n < 1 || n > l.size()) return null;
            int[] r = l.get(n - 1);
            return (r[0] + r[2] / 2) + " " + (r[1] + r[3] / 2);
        }

        public int[] rect(String kind, int n) {
            var l = map.get(kind);
            return l == null || n < 1 || n > l.size() ? null : l.get(n - 1);
        }
    }
}
