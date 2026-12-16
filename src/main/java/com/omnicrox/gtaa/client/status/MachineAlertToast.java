package com.omnicrox.gtaa.client.status;

import com.omnicrox.gtaa.common.status.MachineStatus;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** "Large Chemical Reactor: Output full" in the corner, with the machine's icon and where it is */
@OnlyIn(Dist.CLIENT)
public class MachineAlertToast implements Toast {

    private final MachineStatus status;
    private final ItemStack icon;

    public MachineAlertToast(MachineStatus status) {
        this.status = status;
        ItemStack i;
        try {
            i = new ItemStack(BuiltInRegistries.ITEM.get(new ResourceLocation(status.itemId())));
        } catch (Throwable t) {
            i = ItemStack.EMPTY;
        }
        this.icon = i;
    }

    @Override
    public int width() {
        return 200;
    }

    @Override
    public Visibility render(GuiGraphics g, ToastComponent toasts, long time) {
        var font = toasts.getMinecraft().font;
        g.fill(0, 0, width(), height(), 0xF0101018);
        g.fill(0, 0, 3, height(), 0xFF000000 | status.state().color);
        g.renderOutline(0, 0, width(), height(), 0xFF3A3A4A);
        g.renderItem(icon, 7, 8);
        g.drawString(font, font.plainSubstrByWidth(status.name().getString(), width() - 34), 28, 5, 0xFFFFFF, false);
        g.drawString(font, font.plainSubstrByWidth(status.state().label, width() - 34), 28, 15, status.state().color, false);
        var p = status.pos();
        String where = p.getX() + ", " + p.getY() + ", " + p.getZ();
        g.pose().pushPose();
        g.pose().translate(28, 25, 0);
        g.pose().scale(0.75f, 0.75f, 1);
        g.drawString(font, where, 0, 0, 0x8C93B8, false);
        g.pose().popPose();
        return time >= 6000L ? Visibility.HIDE : Visibility.SHOW;
    }
}
