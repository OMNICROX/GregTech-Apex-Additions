package com.omnicrox.gtaa.common.block;

import com.omnicrox.gtaa.common.data.GTAABlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.core.NonNullList;
import org.jetbrains.annotations.Nullable;

/**
 * GT++'s Fish Trap (TileEntityFishTrap): with at least 2 water blocks next to it, it adds loot every 5600 / 4400 / 3200 /
 * 2000 / 1750 ticks for 2-6 water neighbours (up to 4 neighbouring traps count as water too); 0.2 % of the time three
 * catches at once. Loot table as GT++'s: slime ball, bone, sand, ink sac 5 % each, dirt 3 % (GT++: Pam's seaweed if
 * present), a fish 76 % (vanilla 1.20.1 fish weights: cod 60, salmon 25, pufferfish 13, tropical fish 2), 1 % rare
 * (iron nugget / gold nugget / emerald / diamond 4:3:2:1). GT++'s 15 slots are 18 here (two chest rows); pipes and
 * hoppers can take items out, not put them in.
 */
public class FishTrapBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer {

    private static final short[] TICK_RATE = { 0, 0, 5600, 4400, 3200, 2000, 1750 };
    private static final int[] SLOTS = java.util.stream.IntStream.range(0, 18).toArray();

    private final NonNullList<ItemStack> items = NonNullList.withSize(18, ItemStack.EMPTY);
    private int tickCount, water;

    public FishTrapBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, FishTrapBlockEntity be) {
        be.tickCount++;
        if (be.tickCount % 20 == 0) be.water = be.surroundingWater();
        int rate = TICK_RATE[Math.min(be.water, TICK_RATE.length - 1)];
        if (rate != 0 && be.tickCount > rate) {
            int n = level.random.nextInt(1000) + 1 >= 999 ? 3 : 1;
            for (int i = 0; i < n; i++) be.addLoot(be.loot(level));
            be.setChanged();
            be.tickCount = 0;
        }
    }

    private int surroundingWater() {
        if (level == null) return 0;
        int waterCount = 0, traps = 0;
        for (Direction d : Direction.values()) {
            BlockPos p = worldPosition.relative(d);
            BlockState st = level.getBlockState(p);
            if (st.is(GTAABlocks.FISH_TRAP.get())) traps++;
            else if (st.getFluidState().is(Fluids.WATER) || st.getFluidState().is(Fluids.FLOWING_WATER)) waterCount++;
        }
        return waterCount < 2 ? 0 : waterCount + Math.min(traps, 4);
    }

    private ItemStack loot(Level level) {
        int w = level.random.nextInt(101);
        if (w <= 5) return new ItemStack(Items.SLIME_BALL);
        if (w <= 10) return new ItemStack(Items.BONE);
        if (w <= 15) return new ItemStack(net.minecraft.world.level.block.Blocks.SAND);
        if (w <= 20) return new ItemStack(Items.INK_SAC);
        if (w <= 23) return new ItemStack(net.minecraft.world.level.block.Blocks.DIRT);
        if (w <= 99) {
            int f = level.random.nextInt(100);
            return new ItemStack(f < 60 ? Items.COD : f < 85 ? Items.SALMON : f < 98 ? Items.PUFFERFISH : Items.TROPICAL_FISH);
        }
        int r = level.random.nextInt(10) + 1;
        if (r <= 4) return com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper.get(com.gregtechceu.gtceu.api.data.tag.TagPrefix.nugget,
                com.gregtechceu.gtceu.common.data.GTMaterials.Iron);
        if (r <= 7) return new ItemStack(Items.GOLD_NUGGET);
        if (r <= 9) return new ItemStack(Items.EMERALD);
        return new ItemStack(Items.DIAMOND);
    }

    private void addLoot(ItemStack loot) {
        if (loot.isEmpty()) return;
        for (ItemStack s : items)
            if (ItemStack.isSameItemSameTags(s, loot) && s.getCount() < s.getMaxStackSize()) {
                s.grow(1);
                return;
            }
        for (int i = 0; i < items.size(); i++)
            if (items.get(i).isEmpty()) {
                items.set(i, loot.copyWithCount(1));
                return;
            }
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("block.gtapexadditions.fish_trap");
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inv) {
        return new ChestMenu(net.minecraft.world.inventory.MenuType.GENERIC_9x2, id, inv, this, 2);
    }

    @Override
    public int getContainerSize() {
        return items.size();
    }

    @Override
    public boolean isEmpty() {
        return items.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public ItemStack getItem(int slot) {
        return items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack s = ContainerHelper.removeItem(items, slot, amount);
        if (!s.isEmpty()) setChanged();
        return s;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return net.minecraft.world.Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        items.clear();
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return SLOTS;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        return false;
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return true;
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        items.clear();
        ContainerHelper.loadAllItems(tag, items);
        tickCount = tag.getInt("TickCount");
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, items);
        tag.putInt("TickCount", tickCount);
    }
}
