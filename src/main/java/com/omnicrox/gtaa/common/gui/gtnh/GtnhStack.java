package com.omnicrox.gtaa.common.gui.gtnh;

import com.lowdragmc.lowdraglib.gui.util.DrawerHelper;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.side.fluid.FluidStack;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Shows one item or fluid with an amount (no slot: nothing can be taken or put in), like GT5U's fake display slots.
 * The supplier runs on the client. Amounts over a stack size are printed short (12K, 3.4M, ...); the tooltip has the
 * full number.
 */
public class GtnhStack extends Widget {

    /** an item, or a fluid with an amount in mB */
    public record Entry(ItemStack item, Fluid fluid, long amount) {

        public static Entry item(ItemStack s, long n) {
            return new Entry(s, null, n);
        }

        public static Entry fluid(Fluid f, long mB) {
            return new Entry(ItemStack.EMPTY, f, mB);
        }
    }

    private final Supplier<Entry> entry;
    private boolean slot = true;

    public GtnhStack(int x, int y, Supplier<Entry> entry) {
        super(x, y, 18, 18);
        this.entry = entry;
    }

    public GtnhStack noSlot() {
        this.slot = false;
        return this;
    }

    public static String shortNumber(long n) {
        if (n < 10_000) return Long.toString(n);
        String[] units = { "K", "M", "G", "T", "P", "E" };
        double v = n;
        int u = -1;
        while (v >= 1000 && u < units.length - 1) {
            v /= 1000;
            u++;
        }
        return (v >= 100 ? String.format("%.0f", v) : String.format("%.1f", v)).replace(".0", "") + units[u];
    }

    @Override

    @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
    public void drawInBackground(GuiGraphics g, int mouseX, int mouseY, float partialTicks) {
        int x = getPositionX(), y = getPositionY();
        Entry e = entry.get();
        boolean fluid = e != null && e.fluid() != null;
        if (slot) (fluid ? GtnhTex.SLOT_FLUID : GtnhTex.SLOT).draw(g, mouseX, mouseY, x, y, 18, 18);
        if (e == null) return;
        if (fluid) {
            DrawerHelper.drawFluidForGui(g, FluidStack.create(e.fluid(), Math.max(1, e.amount())), Math.max(1, e.amount()), x + 1, y + 1, 16, 16);
        } else if (!e.item().isEmpty()) {
            g.renderItem(e.item(), x + 1, y + 1);
        }
        String n = fluid ? shortNumber(e.amount()) + "L" : e.amount() > 1 ? shortNumber(e.amount()) : "";
        if (!n.isEmpty()) {
            var font = GtnhClient.font();
            g.pose().pushPose();
            g.pose().translate(0, 0, 200);
            float s = n.length() > 3 ? 0.5f : 0.75f;
            g.pose().scale(s, s, 1);
            g.drawString(font, n, (int) ((x + 17) / s) - font.width(n), (int) ((y + 17) / s) - font.lineHeight + 1, 0xFFFFFF, true);
            g.pose().popPose();
        }
    }

    @Override

    @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
    public void drawInForeground(GuiGraphics g, int mouseX, int mouseY, float partialTicks) {
        if (!isMouseOverElement(mouseX, mouseY) || !GtnhPopup.reachable(this)) return;
        Entry e = entry.get();
        if (e == null) return;
        List<Component> lines = new ArrayList<>();
        if (e.fluid() != null) {
            lines.add(FluidStack.create(e.fluid(), 1).getDisplayName());
            lines.add(Component.literal(String.format("%,d L", e.amount())).withStyle(ChatFormatting.AQUA));
        } else if (!e.item().isEmpty()) {
            lines.add(e.item().getHoverName());
            lines.add(Component.literal(String.format("%,d", e.amount())).withStyle(ChatFormatting.AQUA));
        }
        if (!lines.isEmpty()) GtnhClient.tooltip(gui, lines);
    }
}
