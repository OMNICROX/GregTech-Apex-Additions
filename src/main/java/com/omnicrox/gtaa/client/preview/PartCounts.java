package com.omnicrox.gtaa.client.preview;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

/**
 * Block counts for the "blocks needed" slots (preview page and Apex Guide scene).
 * Vanilla's {@code renderItemDecorations} draws the count at full size, right-aligned to the slot, so a count with
 * four or more digits grows to the left past the 16 px slot, over the item and the slot before it. Here big counts
 * are shortened (1.2k, 64k, 1.2M) and a label still wider than a slot is drawn at 3/4 size, anchored to the slot's
 * bottom-right corner like vanilla. The exact number goes in the tooltip ({@link #exact}).
 */
public final class PartCounts {

    private PartCounts() {}

    /** widest label drawn at full size: three digits, as vanilla draws "999" (1 px over the slot edge) */
    private static final int FULL_SIZE_MAX = 18;

    /** 999, 1.2k, 64k, 999k, 1.2M, 12M, 2.1G; never rounds up, so a label never says more than is needed */
    public static String shortCount(long n) {
        if (n < 1_000) return Long.toString(n);
        if (n < 10_000) return oneDecimal(n, 1_000, "k");
        if (n < 1_000_000) return (n / 1_000) + "k";
        if (n < 10_000_000) return oneDecimal(n, 1_000_000, "M");
        if (n < 1_000_000_000) return (n / 1_000_000) + "M";
        if (n < 10_000_000_000L) return oneDecimal(n, 1_000_000_000, "G");
        return (n / 1_000_000_000) + "G";
    }

    private static String oneDecimal(long n, long unit, String suffix) {
        long whole = n / unit, tenth = (n % unit) * 10 / unit;
        return tenth == 0 ? whole + suffix : whole + "." + tenth + suffix;
    }

    /** "12,345" for the tooltip */
    public static String exact(long n) {
        return String.format("%,d", n);
    }

    /**
     * Everything {@code renderItemDecorations} would draw (durability bar, cooldown) plus the shortened count, for a
     * 16 px item at (x, y).
     */
    public static void decorations(GuiGraphics g, Font font, ItemStack stack, int x, int y) {
        if (stack.isEmpty()) return;
        // vanilla draws the bar and cooldown; a count of 1 keeps it from drawing its own (too wide) number
        g.renderItemDecorations(font, stack.getCount() == 1 ? stack : stack.copyWithCount(1), x, y);
        if (stack.getCount() > 1) drawCount(g, font, stack.getCount(), x, y);
    }

    /** the count label, bottom-right in the 16 px slot at (x, y), on top of the item like vanilla's */
    public static void drawCount(GuiGraphics g, Font font, long count, int x, int y) {
        String s = shortCount(count);
        int w = font.width(s);
        float scale = w <= FULL_SIZE_MAX ? 1f : (w * 0.75f <= FULL_SIZE_MAX ? 0.75f : 0.5f);
        PoseStack pose = g.pose();
        pose.pushPose();
        // vanilla: drawString at (x + 17 - width, y + 9), z + 200; scaled around the bottom-right corner instead
        pose.translate(x + 17, y + 17, 200);
        pose.scale(scale, scale, 1);
        g.drawString(font, s, -w, -8, 0xFFFFFF, true);
        pose.popPose();
    }
}
