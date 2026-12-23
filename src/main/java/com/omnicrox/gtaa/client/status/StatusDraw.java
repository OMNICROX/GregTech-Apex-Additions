package com.omnicrox.gtaa.client.status;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.utils.GTUtil;
import com.lowdragmc.lowdraglib.gui.util.DrawerHelper;
import com.omnicrox.gtaa.common.status.MachineState;
import com.omnicrox.gtaa.common.status.MachineStatus;
import com.omnicrox.gtaa.config.GTAAClientConfig;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;

/** Drawing shared by every status view: state light, progress bar, recipe strip, numbers. */
@OnlyIn(Dist.CLIENT)
public final class StatusDraw {

    private StatusDraw() {}

    /** an item's tooltip as a description: without its name and without the guide's "Hold [G]" line, which only works on an item */
    public static java.util.List<Component> description(ItemStack stack) {
        var tip = new java.util.ArrayList<>(stack.getTooltipLines(net.minecraft.client.Minecraft.getInstance().player,
                net.minecraft.world.item.TooltipFlag.Default.NORMAL));
        if (!tip.isEmpty()) tip.remove(0);
        tip.removeIf(c -> c.getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents t
                && t.getKey().equals("apexguide.guidebook.HoldToShow"));
        return tip;
    }

    public static Font font() {
        return Minecraft.getInstance().font;
    }

    /** 1,234 / 1.2k / 3.4M / 5.6G ... (or every digit when the client config says so) */
    public static String num(double v) {
        boolean shortNum = true;
        try {
            shortNum = GTAAClientConfig.SHORT_NUMBERS.get();
        } catch (Throwable ignored) {}
        double a = Math.abs(v);
        if (!shortNum || a < 10_000) {
            if (a >= 100 || v == Math.rint(v)) return String.format("%,d", Math.round(v));
            return String.format("%.1f", v);
        }
        String[] units = { "k", "M", "G", "T", "P", "E" };
        int u = -1;
        while (a >= 1000 && u < units.length - 1) {
            a /= 1000;
            u++;
        }
        String s = a >= 100 ? String.format("%.0f", a) : a >= 10 ? String.format("%.1f", a) : String.format("%.2f", a);
        return (v < 0 ? "-" : "") + s + units[u];
    }

    /** 3m 20s, 45s, 0.5s */
    public static String time(int ticks) {
        if (ticks <= 0) return "0s";
        if (ticks < 200) return String.format("%.1fs", ticks / 20f);
        int s = ticks / 20;
        if (s < 60) return s + "s";
        int m = s / 60;
        if (m < 60) return m + "m " + (s % 60) + "s";
        return (m / 60) + "h " + (m % 60) + "m";
    }

    /** "2,048 EU/t (EV)" with the tier in its colour */
    public static Component eut(long eut) {
        long a = Math.abs(eut);
        int tier = GTUtil.getTierByVoltage(a);
        MutableComponent c = Component.literal(num(a) + " EU/t ").withStyle(ChatFormatting.WHITE);
        if (a > 0) c.append(Component.literal(GTValues.VNF[Math.min(tier, GTValues.VNF.length - 1)]));
        return eut < 0 ? Component.literal("+").withStyle(ChatFormatting.GREEN).append(c) : c;
    }

    public static Component stateText(MachineStatus s) {
        return Component.literal(s.state().label).withStyle(st -> st.withColor(s.state().color));
    }

    /** a round-ish light of the state's colour (5x5), pulsing when it is a problem */
    public static void light(GuiGraphics g, int x, int y, MachineState state) {
        int c = 0xFF000000 | state.color;
        if (state.problem) {
            float t = (System.currentTimeMillis() % 1000) / 1000f;
            int a = (int) (160 + 95 * Math.sin(t * Math.PI * 2));
            c = (a << 24) | state.color;
        }
        g.fill(x + 1, y, x + 4, y + 5, c);
        g.fill(x, y + 1, x + 5, y + 4, c);
        g.fill(x + 1, y + 1, x + 2, y + 2, 0x60FFFFFF);
    }

    public static void bar(GuiGraphics g, int x, int y, int w, int h, float f, int color) {
        g.fill(x, y, x + w, y + h, 0xFF101010);
        g.fill(x, y, x + Math.round(w * Math.max(0, Math.min(1, f))), y + h, 0xFF000000 | color);
        g.renderOutline(x - 1, y - 1, w + 2, h + 2, 0xFF3A3A3A);
    }

    /** an item with its count drawn small in the corner */
    public static void item(GuiGraphics g, ItemStack s, int x, int y) {
        g.renderItem(s, x, y);
        if (s.getCount() > 1) {
            String n = num(s.getCount());
            g.pose().pushPose();
            g.pose().translate(x + 17 - font().width(n) * 0.6f, y + 11.5f, 200);
            g.pose().scale(0.6f, 0.6f, 1);
            g.drawString(font(), n, 0, 0, 0xFFFFFF, true);
            g.pose().popPose();
        }
    }

    public static void fluid(GuiGraphics g, FluidStack f, int x, int y) {
        try {
            DrawerHelper.drawFluidForGui(g, com.lowdragmc.lowdraglib.side.fluid.FluidStack.create(f.getFluid(), Math.max(1, f.getAmount())),
                    Math.max(1, f.getAmount()), x, y, 16, 16);
        } catch (Throwable ignored) {
            g.fill(x, y, x + 16, y + 16, 0xFF3366AA);
        }
        String n = num(f.getAmount()) + "L";
        g.pose().pushPose();
        g.pose().translate(x + 17 - font().width(n) * 0.6f, y + 11.5f, 200);
        g.pose().scale(0.6f, 0.6f, 1);
        g.drawString(font(), n, 0, 0, 0xFFFFFF, true);
        g.pose().popPose();
    }

    /**
     * The recipe strip: inputs, an arrow that fills with progress, outputs. Returns the hovered stack's tooltip lines
     * (or null). w = space available; icons shrink to fit.
     */
    public static List<Component> recipeStrip(GuiGraphics g, MachineStatus s, int x, int y, int w, int mx, int my) {
        List<Object> ins = new ArrayList<>(s.inputs());
        ins.addAll(s.fluidInputs());
        List<Object> outs = new ArrayList<>(s.outputs());
        outs.addAll(s.fluidOutputs());
        int arrow = 22;
        int slots = Math.max(1, (w - arrow - 4) / 17);
        int inN = Math.min(ins.size(), Math.max(1, slots / 2)), outN = Math.min(outs.size(), slots - inN);
        List<Component> tip = null;
        int cx = x;
        for (int i = 0; i < inN; i++) {
            tip = icon(g, ins.get(i), cx, y, mx, my, tip);
            cx += 17;
        }
        if (ins.size() > inN) g.drawString(font(), "+", cx - 4, y + 4, 0xAAAAAA, false);
        cx += 2;
        // arrow: grey body, filled with the state colour up to the progress
        float f = s.progressFraction();
        int ay = y + 6;
        g.fill(cx, ay, cx + arrow - 6, ay + 4, 0xFF505050);
        g.fill(cx, ay, cx + Math.round((arrow - 6) * f), ay + 4, 0xFF000000 | s.state().color);
        for (int i = 0; i < 6; i++) g.fill(cx + arrow - 6 + i, ay - 2 + i / 2 + i % 2, cx + arrow - 5 + i, ay + 6 - i / 2 - i % 2,
                f >= 1 ? 0xFF000000 | s.state().color : 0xFF505050);
        if (mx >= cx && mx < cx + arrow && my >= y && my < y + 16)
            tip = List.of(Component.literal(Math.round(f * 100) + "%  ").append(Component.literal(time(s.ticksLeft()) + " left")
                    .withStyle(ChatFormatting.GRAY)));
        cx += arrow + 2;
        for (int i = 0; i < outN; i++) {
            tip = icon(g, outs.get(i), cx, y, mx, my, tip);
            cx += 17;
        }
        if (outs.size() > outN) g.drawString(font(), "+", cx - 4, y + 4, 0xAAAAAA, false);
        return tip;
    }

    private static List<Component> icon(GuiGraphics g, Object o, int x, int y, int mx, int my, List<Component> tip) {
        boolean over = mx >= x && mx < x + 16 && my >= y && my < y + 16;
        if (o instanceof ItemStack s) {
            item(g, s, x, y);
            if (over) {
                List<Component> l = new ArrayList<>(Screenish.tooltip(s));
                if (s.getCount() > 1) l.add(Component.literal(String.format("%,d", s.getCount())).withStyle(ChatFormatting.GRAY));
                return l;
            }
        } else if (o instanceof FluidStack f) {
            fluid(g, f, x, y);
            if (over) return List.of(f.getDisplayName(), Component.literal(String.format("%,d L", f.getAmount())).withStyle(ChatFormatting.GRAY));
        }
        return tip;
    }

    /** item tooltips without a Screen instance */
    static final class Screenish {
        static List<Component> tooltip(ItemStack s) {
            Minecraft mc = Minecraft.getInstance();
            return s.getTooltipLines(mc.player, mc.options.advancedItemTooltips
                    ? net.minecraft.world.item.TooltipFlag.Default.ADVANCED : net.minecraft.world.item.TooltipFlag.Default.NORMAL);
        }
    }

    /** a small bar graph of the last minutes (oldest left) */
    public static void graph(GuiGraphics g, int x, int y, int w, int h, float[] values, int color) {
        g.fill(x, y, x + w, y + h, 0xFF101010);
        int n = values.length;
        float bw = w / (float) n;
        for (int i = 0; i < n; i++) {
            int bh = Math.round(h * Math.max(0, Math.min(1, values[i])));
            int bx = x + Math.round(i * bw);
            int bx2 = x + Math.round((i + 1) * bw) - 1;
            if (bh > 0) g.fill(bx, y + h - bh, Math.max(bx + 1, bx2), y + h, 0xFF000000 | color);
        }
        g.renderOutline(x - 1, y - 1, w + 2, h + 2, 0xFF3A3A3A);
    }
}
