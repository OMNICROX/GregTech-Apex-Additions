package com.omnicrox.gtaa.client.status;

import com.omnicrox.gtaa.common.gui.gtnh.GtnhTex;
import com.omnicrox.gtaa.config.GTAAClientConfig;
import com.omnicrox.gtaa.config.GuiStyle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

/**
 * The five looks of GTAA's own screens (client config guiStyle, the GUI Style button): the Multiblock Configurator,
 * the Machine Overview and the GT New Horizons-style machine screens draw their windows, displays, buttons, rows and
 * slots through the current skin, and take their text colours from it.
 */
@OnlyIn(Dist.CLIENT)
public final class GuiSkin {

    private static final ResourceLocation WIDGETS = new ResourceLocation("textures/gui/widgets.png");
    private static final Map<GuiStyle, GuiSkin> SKINS = new EnumMap<>(GuiStyle.class);
    private static GuiStyle override;

    public final GuiStyle style;
    /** text on the window itself (header) */
    public final int windowText, windowSoft, windowRed, windowGreen;
    /** text on the displays / panels */
    public final int light, dim, heading, headingDim, accent, green, red, amber;
    /** backgrounds and edges on the displays */
    public final int row, rowHover, rowSel, edge, problemEdge, tile, selBg, greenBg, redBg, track;
    /** buttons and tabs are written in capitals */
    public final boolean caps;
    /** whether the window is dark (text that was meant for a grey window is lightened) */
    public final boolean dark;

    private GuiSkin(GuiStyle style, int windowText, int windowSoft, int windowRed, int windowGreen, int light, int dim, int heading,
                    int headingDim, int accent, int green, int red, int amber, int row, int rowHover, int rowSel, int edge,
                    int problemEdge, int tile, int selBg, int greenBg, int redBg, int track, boolean caps, boolean dark) {
        this.style = style;
        this.windowText = windowText;
        this.windowSoft = windowSoft;
        this.windowRed = windowRed;
        this.windowGreen = windowGreen;
        this.light = light;
        this.dim = dim;
        this.heading = heading;
        this.headingDim = headingDim;
        this.accent = accent;
        this.green = green;
        this.red = red;
        this.amber = amber;
        this.row = row;
        this.rowHover = rowHover;
        this.rowSel = rowSel;
        this.edge = edge;
        this.problemEdge = problemEdge;
        this.tile = tile;
        this.selBg = selBg;
        this.greenBg = greenBg;
        this.redBg = redBg;
        this.track = track;
        this.caps = caps;
        this.dark = dark;
    }

    static {
        SKINS.put(GuiStyle.VANILLA_PLUS, new GuiSkin(GuiStyle.VANILLA_PLUS, 0xFF404040, 0xFF6B6B6B, 0xFFAA0000, 0xFF00802A,
                0xFFE0E0E0, 0xFF9A9A9A, 0xFFFFFF55, 0xFFAAAAAA, 0xFF55FFFF, 0xFF55FF55, 0xFFFF5555, 0xFFFFAA00,
                0xFF181818, 0xFF262626, 0xFF2C2C2C, 0xFF3A3A3A, 0xFF7A2A36, 0xFF101010, 0xFF34341A, 0xFF142A16, 0xFF2E1414,
                0xFF0A0A0A, false, false));
        SKINS.put(GuiStyle.GREGTECH_STEEL, new GuiSkin(GuiStyle.GREGTECH_STEEL, 0xFF404040, 0xFF707070, 0xFFAA0000, 0xFF1F7A2F,
                0xFFF0F4F8, 0xFF7F9FBF, 0xFF3FB8FF, 0xFF5F7F9F, 0xFF7FD8FF, 0xFF55FF55, 0xFFFF5555, 0xFFFFAA00,
                0xFF10202E, 0xFF173048, 0xFF1E3D5C, 0xFF2A4A66, 0xFF7A2A36, 0xFF081018, 0xFF143450, 0xFF12301C, 0xFF301418,
                0xFF05080B, false, false));
        SKINS.put(GuiStyle.APEX_NIGHT, new GuiSkin(GuiStyle.APEX_NIGHT, 0xFFE6E9F5, 0xFF8A91AD, 0xFFFF6174, 0xFF5BE38A,
                0xFFE6E9F5, 0xFF8A91AD, 0xFFF2B441, 0xFF8A91AD, 0xFF5CE1F0, 0xFF5BE38A, 0xFFFF6174, 0xFFF2B441,
                0xFF161A26, 0xFF1D2233, 0xFF232A40, 0xFF2A3150, 0xFF7A2A44, 0xFF0A0C12, 0xFF2A2410, 0xFF13291D, 0xFF2D141C,
                0xFF0A0C12, false, true));
        SKINS.put(GuiStyle.PHOSPHOR, new GuiSkin(GuiStyle.PHOSPHOR, 0xFF46FF7A, 0xFF1E9E46, 0xFFFF4848, 0xFF46FF7A,
                0xFF46FF7A, 0xFF1E9E46, 0xFFFFB000, 0xFF1E9E46, 0xFF9CFFB8, 0xFF46FF7A, 0xFFFF4848, 0xFFFFB000,
                0xFF06140A, 0xFF0B2414, 0xFF103A1E, 0xFF0C3D1C, 0xFF5A1A1A, 0xFF030A05, 0xFF103A1E, 0xFF0B2A14, 0xFF2A0C0C,
                0xFF020602, true, true));
        SKINS.put(GuiStyle.BLUEPRINT, new GuiSkin(GuiStyle.BLUEPRINT, 0xFFE4F5FF, 0xFF86B3D6, 0xFFFF6B6B, 0xFF7CF2A8,
                0xFFE4F5FF, 0xFF86B3D6, 0xFFFFC14D, 0xFF86B3D6, 0xFFBDEBFF, 0xFF7CF2A8, 0xFFFF6B6B, 0xFFFFC14D,
                0xFF0E2A4C, 0xFF12355E, 0xFF1A4470, 0xFF2F6797, 0xFF7A3A48, 0xFF081A31, 0xFF3A3110, 0xFF103A2A, 0xFF3A1820,
                0xFF06142A, true, true));
    }

    /** the skin the screens use now */
    public static GuiSkin current() {
        GuiStyle s = override;
        if (s == null) {
            try {
                s = GTAAClientConfig.GUI_STYLE.get();
            } catch (Throwable t) {
                s = GuiStyle.VANILLA_PLUS;
            }
        }
        return SKINS.get(s);
    }

    /** next (dir 1) or previous (dir -1) style, saved to the client config */
    public static void cycle(int dir) {
        GuiStyle[] all = GuiStyle.values();
        GuiStyle next = all[Math.floorMod(current().style.ordinal() + dir, all.length)];
        set(next);
    }

    public static void set(GuiStyle s) {
        override = s;
        try {
            GTAAClientConfig.GUI_STYLE.set(s);
            GTAAClientConfig.GUI_STYLE.save();
        } catch (Throwable ignored) {}
    }

    public String label(String s) {
        return caps ? s.toUpperCase(Locale.ROOT) : s;
    }

    /** a colour meant for a grey Minecraft window, made readable on this skin's window */
    public int onWindow(int color) {
        if (!dark) return color;
        int r = (color >> 16) & 0xFF, g = (color >> 8) & 0xFF, b = color & 0xFF;
        if (r + g + b < 3 * 0x70) return (color & 0xFF000000) == 0 ? (windowText & 0xFFFFFF) : windowText;
        return color;
    }

    // ------------------------------------------------------------------ shapes

    private static void rounded(GuiGraphics g, int x, int y, int w, int h, int fill, int line) {
        g.fill(x + 1, y, x + w - 1, y + h, line);
        g.fill(x, y + 1, x + w, y + h - 1, line);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, fill);
    }

    private static void outline(GuiGraphics g, int x, int y, int w, int h, int c) {
        g.fill(x, y, x + w, y + 1, c);
        g.fill(x, y + h - 1, x + w, y + h, c);
        g.fill(x, y, x + 1, y + h, c);
        g.fill(x + w - 1, y, x + w, y + h, c);
    }

    private static void grid(GuiGraphics g, int x, int y, int w, int h) {
        for (int gx = x + 4; gx < x + w; gx += 4) g.fill(gx, y, gx + 1, y + h, (gx - x) % 16 == 0 ? 0xFF184272 : 0xFF10305A);
        for (int gy = y + 4; gy < y + h; gy += 4) g.fill(x, gy, x + w, gy + 1, (gy - y) % 16 == 0 ? 0xFF184272 : 0xFF10305A);
    }

    /** the outer window */
    public void window(GuiGraphics g, int x, int y, int w, int h) {
        switch (style) {
            case GREGTECH_STEEL -> GtnhTex.PANEL_GT.draw(g, 0, 0, x, y, w, h);
            case APEX_NIGHT -> rounded(g, x, y, w, h, 0xFF0E1018, 0xFF2A3150);
            case PHOSPHOR -> {
                g.fill(x, y, x + w, y + h, 0xFF030A05);
                outline(g, x, y, w, h, 0xFF1E9E46);
                outline(g, x + 2, y + 2, w - 4, h - 4, 0xFF0C3D1C);
            }
            case BLUEPRINT -> {
                g.fill(x, y, x + w, y + h, 0xFF0C2340);
                grid(g, x, y, w, h);
                outline(g, x, y, w, h, 0xFF63BCE8);
                outline(g, x + 3, y + 3, w - 6, h - 6, 0xFF2F6797);
            }
            default -> {
                g.fill(x + 1, y, x + w - 1, y + h, 0xFF000000);
                g.fill(x, y + 1, x + w, y + h - 1, 0xFF000000);
                g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFFC6C6C6);
                g.fill(x + 1, y + 1, x + w - 2, y + 3, 0xFFFFFFFF);
                g.fill(x + 1, y + 1, x + 3, y + h - 2, 0xFFFFFFFF);
                g.fill(x + 2, y + h - 3, x + w - 1, y + h - 1, 0xFF555555);
                g.fill(x + w - 3, y + 2, x + w - 1, y + h - 1, 0xFF555555);
            }
        }
    }

    /** a popup window (smaller panel on top of a screen) */
    public void popup(GuiGraphics g, int x, int y, int w, int h) {
        if (style == GuiStyle.GREGTECH_STEEL) GtnhTex.POPUP_GT.draw(g, 0, 0, x, y, w, h);
        else window(g, x, y, w, h);
    }

    /** a display set into the window: lists, readouts, the machine terminal */
    public void display(GuiGraphics g, int x, int y, int w, int h) {
        switch (style) {
            case GREGTECH_STEEL -> {
                g.fill(x, y, x + w, y + h, 0xFF373737);
                g.fill(x + 1, y + 1, x + w, y + h, 0xFFFFFFFF);
                g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF0B1620);
            }
            case APEX_NIGHT -> rounded(g, x, y, w, h, 0xFF12151F, 0xFF2A3150);
            case PHOSPHOR -> {
                g.fill(x, y, x + w, y + h, 0xFF020602);
                outline(g, x, y, w, h, 0xFF0C3D1C);
            }
            case BLUEPRINT -> {
                g.fill(x, y, x + w, y + h, 0xFF081A31);
                outline(g, x, y, w, h, 0xFF63BCE8);
            }
            default -> inset(g, x, y, w, h, 0xFF0C0C0C);
        }
    }

    /** Minecraft's sunken frame (slots, text fields) */
    public static void inset(GuiGraphics g, int x, int y, int w, int h, int fill) {
        g.fill(x, y, x + w, y + h, 0xFF373737);
        g.fill(x + 1, y + 1, x + w, y + h, 0xFFFFFFFF);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, fill);
    }

    /** a thin groove between parts of the window */
    public void groove(GuiGraphics g, int x, int y, int w) {
        if (dark) {
            g.fill(x, y, x + w, y + 1, edge);
            return;
        }
        g.fill(x, y, x + w, y + 1, 0xFF8B8B8B);
        g.fill(x, y + 1, x + w, y + 2, 0xFFFFFFFF);
    }

    /** a button or tab with a text label; selected tabs look lit */
    public void button(GuiGraphics g, Font font, int x, int y, int w, int h, String label, boolean over, boolean enabled, boolean selected) {
        int color;
        switch (style) {
            case GREGTECH_STEEL -> {
                (!enabled ? GtnhTex.BUTTON_DISABLED_GT : selected ? GtnhTex.BUTTON_PRESSED_GT : GtnhTex.BUTTON_GT).draw(g, 0, 0, x, y, w, h);
                if (over && enabled) g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0x30FFFFFF);
                color = !enabled ? 0xFF8A8A8A : selected ? 0xFFFFFF55 : 0xFF303030;
            }
            case APEX_NIGHT -> {
                if (selected) rounded(g, x, y, w, h, 0xFFF2B441, 0xFFF2B441);
                else rounded(g, x, y, w, h, enabled ? (over ? 0xFF262C42 : 0xFF1D2233) : 0xFF14171F, over && enabled ? 0xFFF2B441 : 0xFF2A3150);
                color = selected ? 0xFF10121A : enabled ? 0xFFE6E9F5 : 0xFF4A506A;
            }
            case PHOSPHOR -> {
                if (selected) g.fill(x, y, x + w, y + h, 0xFF46FF7A);
                else {
                    g.fill(x, y, x + w, y + h, over && enabled ? 0xFF0B2414 : 0xFF030A05);
                    outline(g, x, y, w, h, over && enabled ? 0xFF46FF7A : 0xFF1E9E46);
                }
                color = selected ? 0xFF030A05 : enabled ? 0xFF46FF7A : 0xFF0F6B2E;
            }
            case BLUEPRINT -> {
                g.fill(x, y, x + w, y + h, selected ? 0xFF3A3110 : over && enabled ? 0xFF1A4470 : 0xFF12355E);
                outline(g, x, y, w, h, selected ? 0xFFFFC14D : enabled ? (over ? 0xFFBDEBFF : 0xFF63BCE8) : 0xFF2F6797);
                color = selected ? 0xFFFFC14D : enabled ? 0xFFE4F5FF : 0xFF4F7AA3;
            }
            default -> {
                int v = !enabled ? 46 : over || selected ? 86 : 66;
                g.blitNineSliced(WIDGETS, x, y, w, h, 20, 4, 200, 20, 0, v);
                color = !enabled ? 0xFFA0A0A0 : selected || over ? 0xFFFFFFA0 : 0xFFFFFFFF;
            }
        }
        String shown = McStyle.fit(font, label(label), w - 6);
        boolean shadow = style == GuiStyle.VANILLA_PLUS || (style == GuiStyle.APEX_NIGHT && !selected);
        g.drawString(font, shown, x + (w - font.width(shown)) / 2, y + (h - 8) / 2 + (style == GuiStyle.VANILLA_PLUS ? 0 : 1), color, shadow);
    }

    /** a scrollbar thumb */
    public void scrollbar(GuiGraphics g, int x, int y, int w, int h) {
        switch (style) {
            case VANILLA_PLUS, GREGTECH_STEEL -> {
                g.fill(x, y, x + w, y + h, 0xFF8B8B8B);
                g.fill(x, y, x + w - 1, y + h - 1, 0xFFDDDDDD);
                g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFFC6C6C6);
            }
            case APEX_NIGHT -> rounded(g, x, y, w, h, 0xFF9D7BFF, 0xFF9D7BFF);
            case PHOSPHOR -> g.fill(x, y, x + w, y + h, 0xFF1E9E46);
            case BLUEPRINT -> g.fill(x, y, x + w, y + h, 0xFF63BCE8);
        }
    }

    /** drawn last over a window: the Phosphor skin's scan lines */
    public void overlay(GuiGraphics g, int x, int y, int w, int h) {
        if (style != GuiStyle.PHOSPHOR) return;
        double scale = Minecraft.getInstance().getWindow().getGuiScale();
        g.pose().pushPose();
        g.pose().translate(0, 0, 400);
        g.pose().scale((float) (1 / scale), (float) (1 / scale), 1);
        int rx = (int) Math.round(x * scale), ry = (int) Math.round(y * scale), rw = (int) Math.round(w * scale),
                rh = (int) Math.round(h * scale);
        int step = Math.max(2, (int) Math.round(scale));
        for (int yy = ry; yy < ry + rh; yy += step) g.fill(rx, yy, rx + rw, yy + 1, 0x2A000000);
        g.pose().popPose();
    }

    // ------------------------------------------------------------------ the GTNH machine screens (LDLib textures)

    /** draws one of the GT New Horizons screens' pieces; false = draw GregTech's own texture */
    public boolean gtnh(String role, GuiGraphics g, int x, int y, int w, int h) {
        if (style == GuiStyle.GREGTECH_STEEL) {
            if (role.equals("terminal")) {
                display(g, x, y, w, h);
                return true;
            }
            return false;
        }
        switch (role) {
            case "panel" -> window(g, x, y, w, h);
            case "popup" -> popup(g, x, y, w, h);
            case "terminal" -> {
                if (style == GuiStyle.VANILLA_PLUS) inset(g, x, y, w, h, 0xFF000000);
                else display(g, x, y, w, h);
            }
            case "button", "button_pressed", "button_disabled" -> {
                if (style == GuiStyle.VANILLA_PLUS) return false;
                boolean pressed = role.equals("button_pressed"), disabled = role.equals("button_disabled");
                switch (style) {
                    case APEX_NIGHT -> rounded(g, x, y, w, h, pressed ? 0xFF3A2E12 : disabled ? 0xFF14171F : 0xFF1D2233,
                            pressed ? 0xFFF2B441 : 0xFF2A3150);
                    case PHOSPHOR -> {
                        g.fill(x, y, x + w, y + h, pressed ? 0xFF0F3A1C : 0xFF030A05);
                        outline(g, x, y, w, h, pressed ? 0xFF46FF7A : disabled ? 0xFF0C3D1C : 0xFF1E9E46);
                    }
                    default -> {
                        g.fill(x, y, x + w, y + h, pressed ? 0xFF3A3110 : 0xFF12355E);
                        outline(g, x, y, w, h, pressed ? 0xFFFFC14D : disabled ? 0xFF2F6797 : 0xFF63BCE8);
                    }
                }
            }
            case "slot", "slot_fluid" -> {
                switch (style) {
                    case VANILLA_PLUS -> {
                        g.fill(x, y, x + w, y + h, 0xFF8B8B8B);
                        g.fill(x, y, x + w - 1, y + 1, 0xFF373737);
                        g.fill(x, y, x + 1, y + h - 1, 0xFF373737);
                        g.fill(x + 1, y + h - 1, x + w, y + h, 0xFFFFFFFF);
                        g.fill(x + w - 1, y + 1, x + w, y + h, 0xFFFFFFFF);
                    }
                    case APEX_NIGHT -> {
                        g.fill(x, y, x + w, y + h, 0xFF0A0C12);
                        outline(g, x, y, w, h, 0xFF232842);
                    }
                    case PHOSPHOR -> {
                        g.fill(x, y, x + w, y + h, 0xFF030A05);
                        outline(g, x, y, w, h, 0xFF0C3D1C);
                    }
                    default -> {
                        g.fill(x, y, x + w, y + h, 0xFF081A31);
                        outline(g, x, y, w, h, 0xFF2F6797);
                    }
                }
            }
            default -> {
                return false;
            }
        }
        return true;
    }
}
