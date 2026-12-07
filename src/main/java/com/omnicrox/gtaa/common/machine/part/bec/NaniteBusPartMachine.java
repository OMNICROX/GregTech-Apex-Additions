package com.omnicrox.gtaa.common.machine.part.bec;

import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.feature.IFancyUIMachine;
import com.gregtechceu.gtceu.api.machine.feature.IMachineModifyDrops;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.gregtechceu.gtceu.api.transfer.item.CustomItemStackHandler;
import com.lowdragmc.lowdraglib.gui.widget.LabelWidget;
import com.gregtechceu.gtceu.api.gui.widget.SlotWidget;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import com.omnicrox.gtaa.common.bec.NaniteTier;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandlerModifiable;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Nanite Containment Bus, ported from GT5-Unofficial ({@code MTEHatchNanite}): one kind of nanites, up to
 * 2,147,483,647 of them. The Bose-Einstein Condensate Observation Array reads its nanites; they are never used up.
 */
public class NaniteBusPartMachine extends MultiblockPartMachine implements IFancyUIMachine, IMachineModifyDrops {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            NaniteBusPartMachine.class, MultiblockPartMachine.MANAGED_FIELD_HOLDER);

    @Persisted
    protected final CustomItemStackHandler inventory = new CustomItemStackHandler(1) {

        @Override
        public int getSlotLimit(int slot) {
            return Integer.MAX_VALUE;
        }

        @Override
        protected int getStackLimit(int slot, @NotNull ItemStack stack) {
            return Integer.MAX_VALUE;
        }

        // vanilla saves stack counts as a byte: keep the real count beside a one-item copy
        @Override
        public net.minecraft.nbt.CompoundTag serializeNBT() {
            var tag = new net.minecraft.nbt.CompoundTag();
            ItemStack s = getStackInSlot(0);
            if (!s.isEmpty()) {
                tag.put("Item", s.copyWithCount(1).save(new net.minecraft.nbt.CompoundTag()));
                tag.putInt("Count", s.getCount());
            }
            return tag;
        }

        @Override
        public void deserializeNBT(net.minecraft.nbt.CompoundTag tag) {
            ItemStack s = tag.contains("Item") ? ItemStack.of(tag.getCompound("Item")) : ItemStack.EMPTY;
            if (!s.isEmpty()) s.setCount(Math.max(1, tag.getInt("Count")));
            setStackInSlot(0, s);
        }
    };

    public NaniteBusPartMachine(IMachineBlockEntity holder) {
        super(holder);
        inventory.setFilter(NaniteTier::isNanite);
        inventory.setOnContentsChanged(() -> {
            for (var c : getControllers()) if (c instanceof com.omnicrox.gtaa.common.machine.multiblock.bec.ObservationArrayMachine a) a.markNanitesDirty();
        });
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    public ItemStack getNanites() {
        return inventory.getStackInSlot(0);
    }

    @Nullable
    public NaniteTier getTier() {
        return NaniteTier.fromStack(getNanites());
    }

    @Override
    public boolean canShared() {
        return false;
    }

    @Override
    public @Nullable IItemHandlerModifiable getItemHandlerCap(@Nullable Direction side, boolean useCoverCapability) {
        return inventory;
    }

    @Override
    public void onDrops(List<ItemStack> drops) {
        ItemStack s = inventory.getStackInSlot(0);
        while (!s.isEmpty()) {
            int n = Math.min(s.getCount(), s.getMaxStackSize());
            drops.add(s.copyWithCount(n));
            s.shrink(n);
        }
        inventory.setStackInSlot(0, ItemStack.EMPTY);
    }

    @Override
    public Widget createUIWidget() {
        WidgetGroup g = new WidgetGroup(0, 0, 120, 40);
        g.addWidget(new SlotWidget(inventory, 0, 4, 4, true, true).setBackgroundTexture(GuiTextures.SLOT));
        g.addWidget(new LabelWidget(26, 9, () -> {
            ItemStack s = getNanites();
            return s.isEmpty() ? "No nanites" : String.format("%,d", s.getCount());
        }));
        return g;
    }
}
