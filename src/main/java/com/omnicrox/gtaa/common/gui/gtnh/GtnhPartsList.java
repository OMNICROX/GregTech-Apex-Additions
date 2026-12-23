package com.omnicrox.gtaa.common.gui.gtnh;

import com.gregtechceu.gtceu.api.capability.IEnergyContainer;
import com.gregtechceu.gtceu.api.gui.factory.MachineUIFactory;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.IUIMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.gregtechceu.gtceu.api.machine.trait.MachineTrait;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableFluidTank;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableItemStackHandler;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.omnicrox.gtaa.common.network.GTAANetwork;
import com.omnicrox.gtaa.common.status.StatusPackets;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Every hatch and bus of the multiblock with what's in it. Click one to open its own screen, the eye to point to it
 * in the world. Replaces GTCEu's part side tabs.
 */
public class GtnhPartsList extends Widget {

    private static final int ROW = 20;
    private final GtnhData data;
    private final IMultiController controller;
    private final Player player;
    private int scroll;
    private List<Component> hoverTip;

    public GtnhPartsList(int x, int y, int w, int h, GtnhData data, IMultiController controller, Player player) {
        super(x, y, w, h);
        this.data = data;
        this.controller = controller;
        this.player = player;
    }

    /** server: the parts in a fixed order (by kind, then position), so a click's index means the same part */
    public static List<IMultiPart> parts(IMultiController c) {
        List<IMultiPart> l = new ArrayList<>(c.getParts());
        l.sort(Comparator.comparing((IMultiPart p) -> p.self().getDefinition().getId().getPath())
                .thenComparing(p -> p.self().getPos()));
        return l;
    }

    public static CompoundTag tag(IMultiController c) {
        ListTag rows = new ListTag();
        for (IMultiPart part : parts(c)) {
            MetaMachine m = part.self();
            CompoundTag r = new CompoundTag();
            r.putString("item", BuiltInRegistries.ITEM.getKey(m.getDefinition().getItem()).toString());
            r.putString("name", m.getDefinition().getBlock().getName().getString());
            r.putLong("pos", m.getPos().asLong());
            r.putBoolean("ui", m instanceof IUIMachine);
            ListTag icons = new ListTag();
            int stacks = 0, slots = 0, tanks = 0;
            long fluid = 0;
            Object circuit = m instanceof com.gregtechceu.gtceu.api.machine.feature.IHasCircuitSlot cs ? cs.getCircuitInventory() : null;
            for (MachineTrait t : m.getTraits()) {
                if (t instanceof NotifiableItemStackHandler h && h.getHandlerIO() != IO.NONE && h != circuit) {
                    for (int i = 0; i < h.getSlots(); i++) {
                        slots++;
                        ItemStack s = h.getStackInSlot(i);
                        if (s.isEmpty()) continue;
                        stacks++;
                        if (icons.size() < 4) {
                            CompoundTag ic = new CompoundTag();
                            ic.putString("i", BuiltInRegistries.ITEM.getKey(s.getItem()).toString());
                            ic.putInt("n", s.getCount());
                            icons.add(ic);
                        }
                    }
                } else if (t instanceof NotifiableFluidTank ft) {
                    for (int i = 0; i < ft.getTanks(); i++) {
                        tanks++;
                        FluidStack f = ft.getFluidInTank(i);
                        if (f.isEmpty()) continue;
                        fluid += f.getAmount();
                        if (icons.size() < 4) {
                            CompoundTag ic = new CompoundTag();
                            ic.putString("f", BuiltInRegistries.FLUID.getKey(f.getFluid()).toString());
                            ic.putInt("n", f.getAmount());
                            icons.add(ic);
                        }
                    }
                }
            }
            r.put("icons", icons);
            String sum = "";
            IEnergyContainer e = energyOf(m);
            if (e != null) sum = String.format("%,d / %,d EU", e.getEnergyStored(), e.getEnergyCapacity());
            else if (slots > 0 && tanks > 0) sum = stacks + "/" + slots + " slots, " + String.format("%,d", fluid) + " L";
            else if (slots > 0) sum = stacks + " of " + slots + " slots used";
            else if (tanks > 0) sum = String.format("%,d L", fluid);
            r.putString("sum", sum);
            rows.add(r);
            if (rows.size() >= 96) break;
        }
        CompoundTag t = new CompoundTag();
        t.put("rows", rows);
        return t;
    }

    private static IEnergyContainer energyOf(MetaMachine m) {
        for (MachineTrait t : m.getTraits()) if (t instanceof IEnergyContainer e) return e;
        return null;
    }

    // ---------------------------------------------------------------- client

    @Override
    @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
    public void drawInBackground(GuiGraphics g, int mx, int my, float pt) {
        int x = getPositionX(), y = getPositionY(), w = getSizeWidth(), h = getSizeHeight();
        var font = GtnhClient.font();
        ListTag rows = data.tag().getList("rows", Tag.TAG_COMPOUND);
        hoverTip = null;
        g.fill(x, y, x + w, y + h, 0xFF1E1E1E);
        g.enableScissor(x, y, x + w, y + h);
        int ry = y - scroll;
        if (rows.isEmpty()) g.drawString(font, "No hatches or buses.", x + 4, y + 4, 0xAAAAAA, false);
        for (int i = 0; i < rows.size(); i++, ry += ROW) {
            if (ry + ROW < y || ry > y + h) continue;
            CompoundTag r = rows.getCompound(i);
            boolean over = mx >= x && mx < x + w - 16 && my >= Math.max(y, ry) && my < Math.min(y + h, ry + ROW);
            g.fill(x + 1, ry + 1, x + w - 1, ry + ROW - 1, over ? 0xFF3A3A3A : (i % 2 == 0 ? 0xFF2A2A2A : 0xFF262626));
            g.renderItem(new ItemStack(BuiltInRegistries.ITEM.get(new ResourceLocation(r.getString("item")))), x + 2, ry + 2);
            g.pose().pushPose();
            g.pose().translate(x + 20, ry + 3, 0);
            g.pose().scale(0.75f, 0.75f, 1);
            g.drawString(font, font.plainSubstrByWidth(r.getString("name"), (int) ((w - 60) / 0.75f)), 0, 0, 0xFFFFFF, false);
            g.drawString(font, r.getString("sum"), 0, 11, 0xAAAAAA, false);
            g.pose().popPose();
            // contents icons, small
            ListTag icons = r.getList("icons", Tag.TAG_COMPOUND);
            int ix = x + w - 30 - icons.size() * 10;
            for (int k = 0; k < icons.size(); k++) {
                CompoundTag ic = icons.getCompound(k);
                g.pose().pushPose();
                g.pose().translate(ix + k * 10, ry + 5, 0);
                g.pose().scale(0.6f, 0.6f, 1);
                if (ic.contains("i")) g.renderItem(new ItemStack(BuiltInRegistries.ITEM.get(new ResourceLocation(ic.getString("i")))), 0, 0);
                else {
                    var fl = BuiltInRegistries.FLUID.get(new ResourceLocation(ic.getString("f")));
                    com.lowdragmc.lowdraglib.gui.util.DrawerHelper.drawFluidForGui(g,
                            com.lowdragmc.lowdraglib.side.fluid.FluidStack.create(fl, 1000), 1000, 0, 0, 16, 16);
                }
                g.pose().popPose();
            }
            // eye: point to it
            boolean eye = mx >= x + w - 16 && mx < x + w - 2 && my >= ry + 3 && my < ry + 17;
            GtnhTex.gt("highlight_block").draw(g, mx, my, x + w - 16, ry + 3, 14, 14);
            if (eye) g.fill(x + w - 16, ry + 3, x + w - 2, ry + 17, 0x30FFFFFF);
            if (eye) hoverTip = List.of(Component.literal("Point to it in the world"));
            else if (over) {
                List<Component> t = new ArrayList<>();
                t.add(Component.literal(r.getString("name")));
                if (!r.getString("sum").isEmpty()) t.add(Component.literal(r.getString("sum")).withStyle(ChatFormatting.GRAY));
                for (int k = 0; k < icons.size(); k++) {
                    CompoundTag ic = icons.getCompound(k);
                    Component n = ic.contains("i")
                            ? new ItemStack(BuiltInRegistries.ITEM.get(new ResourceLocation(ic.getString("i")))).getHoverName()
                            : new FluidStack(BuiltInRegistries.FLUID.get(new ResourceLocation(ic.getString("f"))), 1).getDisplayName();
                    t.add(Component.literal(" " + String.format("%,d", ic.getInt("n")) + (ic.contains("f") ? " L " : " x ")).append(n)
                            .withStyle(ChatFormatting.DARK_GRAY));
                }
                BlockPos p = BlockPos.of(r.getLong("pos"));
                t.add(Component.literal(p.getX() + ", " + p.getY() + ", " + p.getZ()).withStyle(ChatFormatting.DARK_GRAY));
                if (r.getBoolean("ui")) t.add(Component.literal("Click to open it").withStyle(ChatFormatting.DARK_AQUA));
                hoverTip = t;
            }
        }
        g.disableScissor();
        int content = rows.size() * ROW;
        if (content > h) {
            int bar = Math.max(10, h * h / content);
            int by = y + (h - bar) * scroll / Math.max(1, content - h);
            g.fill(x + w - 2, by, x + w, by + bar, 0xFF888888);
        }
    }

    @Override
    @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
    public void drawInForeground(GuiGraphics g, int mx, int my, float pt) {
        if (hoverTip != null && isMouseOverElement(mx, my) && GtnhPopup.reachable(this)) GtnhClient.tooltip(gui, hoverTip);
    }

    @Override
    public boolean mouseWheelMove(double mx, double my, double delta) {
        if (!isVisible() || !isMouseOverElement(mx, my)) return false;
        int content = data.tag().getList("rows", Tag.TAG_COMPOUND).size() * ROW;
        scroll = (int) Math.max(0, Math.min(Math.max(0, content - getSizeHeight()), scroll - delta * 12));
        return true;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (!isVisible() || !isMouseOverElement(mx, my) || !GtnhPopup.reachable(this)) return false;
        int x = getPositionX(), y = getPositionY(), w = getSizeWidth();
        int index = (int) ((my - y + scroll) / ROW);
        ListTag rows = data.tag().getList("rows", Tag.TAG_COMPOUND);
        if (index < 0 || index >= rows.size()) return true;
        boolean eye = mx >= x + w - 16;
        long pos = rows.getCompound(index).getLong("pos");
        writeClientAction(eye ? 2 : 1, b -> b.writeLong(pos));
        GtnhClient.clickSound();
        return true;
    }

    @Override
    public void handleClientAction(int id, FriendlyByteBuf buf) {
        if (id != 1 && id != 2) {
            super.handleClientAction(id, buf);
            return;
        }
        BlockPos pos = BlockPos.of(buf.readLong());
        if (!(player instanceof ServerPlayer sp)) return;
        for (IMultiPart part : controller.getParts()) {
            if (!part.self().getPos().equals(pos)) continue;
            if (id == 2) {
                GTAANetwork.send(sp, new StatusPackets.Highlight(sp.level().dimension().location(), List.of(pos), 0xFFFFD040, 20, true));
                sp.closeContainer();
            } else if (part.self() instanceof IUIMachine) {
                MachineUIFactory.INSTANCE.openUI(part.self(), sp);
            }
            return;
        }
    }
}
