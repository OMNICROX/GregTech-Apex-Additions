package com.omnicrox.gtaa.common.item;

import appeng.api.config.Actionable;
import appeng.api.networking.GridHelper;
import appeng.api.networking.IGrid;
import appeng.api.networking.IGridNode;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEItemKey;
import appeng.api.storage.MEStorage;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * The Multiblock Configurator's link to an AE2 network. Shift-right-click any ME block (Wireless Access Point,
 * Controller, Interface, ...) to link it; from then on the Configurator counts and takes blocks and hatches from that
 * network and puts swapped-out ones back into it. It also shows the network as an item handler on the Configurator
 * itself, so GregTech's auto-build (Build / Build stage) pulls the blocks it places from the network too.
 * Same dimension only; the network must be powered. Only loaded when AE2 is installed.
 */
public final class ConfiguratorME {

    private ConfiguratorME() {}

    private static final String TAG = "MeLink";

    /** shift-right-click on an ME block: link (or relink) the Configurator; returns false if it isn't an ME block */
    public static boolean tryLink(ItemStack stack, Level level, BlockPos pos, Player player) {
        var host = GridHelper.getNodeHost(level, pos);
        if (host == null) return false;
        if (level.isClientSide()) return true;
        IGridNode node = host.getGridNode(null);
        if (node == null) for (Direction d : Direction.values()) if ((node = host.getGridNode(d)) != null) break;
        if (node == null) return false;
        CompoundTag t = new CompoundTag();
        t.putString("dim", level.dimension().location().toString());
        t.putLong("pos", pos.asLong());
        stack.getOrCreateTag().put(TAG, t);
        player.displayClientMessage(Component.literal("Linked to the ME network at " + pos.getX() + " " + pos.getY() + " " +
                pos.getZ() + ". Blocks now come from (and go back to) that network.").withStyle(ChatFormatting.AQUA), false);
        return true;
    }

    public static void unlink(ItemStack stack, Player player) {
        if (stack.getTag() != null && stack.getTag().contains(TAG)) {
            stack.getTag().remove(TAG);
            player.displayClientMessage(Component.literal("ME link removed.").withStyle(ChatFormatting.GRAY), true);
        }
    }

    public static boolean linked(ItemStack stack) {
        return stack.getTag() != null && stack.getTag().contains(TAG);
    }

    @Nullable
    public static String linkText(ItemStack stack) {
        if (!linked(stack)) return null;
        CompoundTag t = stack.getTag().getCompound(TAG);
        BlockPos p = BlockPos.of(t.getLong("pos"));
        return p.getX() + " " + p.getY() + " " + p.getZ() + " (" + new ResourceLocation(t.getString("dim")).getPath() + ")";
    }

    /** the linked network's storage, or null when unlinked, unloaded, in another dimension or unpowered */
    @Nullable
    public static MEStorage storage(ItemStack stack, @Nullable Level playerLevel) {
        IGrid grid = grid(stack, playerLevel);
        return grid == null ? null : grid.getStorageService().getInventory();
    }

    /** the linked network, or null when unlinked, unloaded, in another dimension or unpowered */
    @Nullable
    public static IGrid grid(ItemStack stack, @Nullable Level playerLevel) {
        IGridNode node = node(stack, playerLevel);
        return node == null ? null : node.getGrid();
    }

    /** the linked ME block's grid node (AE2's crafting calculation looks patterns up through it) */
    @Nullable
    public static IGridNode node(ItemStack stack, @Nullable Level playerLevel) {
        if (!linked(stack)) return null;
        CompoundTag t = stack.getTag().getCompound(TAG);
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return null;
        ResourceKey<Level> dim = ResourceKey.create(Registries.DIMENSION, new ResourceLocation(t.getString("dim")));
        if (playerLevel != null && !playerLevel.dimension().equals(dim)) return null;
        ServerLevel level = server.getLevel(dim);
        BlockPos pos = BlockPos.of(t.getLong("pos"));
        if (level == null || !level.isLoaded(pos)) return null;
        var host = GridHelper.getNodeHost(level, pos);
        if (host == null) return null;
        IGridNode node = host.getGridNode(null);
        if (node == null) for (Direction d : Direction.values()) if ((node = host.getGridNode(d)) != null) break;
        if (node == null || !node.isActive()) return null;
        return node;
    }

    /** why the link isn't usable right now (for the screen), or "" when it works */
    public static String problem(ItemStack stack, Level playerLevel) {
        if (!linked(stack)) return "";
        return storage(stack, playerLevel) == null ? "ME network offline, unloaded or in another dimension" : "";
    }

    public static long count(ItemStack conf, Player player, Item item) {
        MEStorage s = storage(conf, player.level());
        return s == null ? 0 : s.getAvailableStacks().get(AEItemKey.of(item));
    }

    public static boolean extract(ItemStack conf, Player player, Item item, int n) {
        MEStorage s = storage(conf, player.level());
        if (s == null) return false;
        AEItemKey key = AEItemKey.of(item);
        IActionSource src = IActionSource.ofPlayer(player);
        if (s.extract(key, n, Actionable.SIMULATE, src) < n) return false;
        return s.extract(key, n, Actionable.MODULATE, src) == n;
    }

    /** puts a swapped-out block back into the network; returns what didn't fit */
    public static ItemStack insert(ItemStack conf, Player player, ItemStack stack) {
        MEStorage s = storage(conf, player.level());
        if (s == null || stack.isEmpty()) return stack;
        AEItemKey key = AEItemKey.of(stack);
        if (key == null) return stack;
        long in = s.insert(key, stack.getCount(), Actionable.MODULATE, IActionSource.ofPlayer(player));
        ItemStack rest = stack.copy();
        rest.shrink((int) in);
        return rest;
    }

    // ------------------------------------------------------------------ the network as an item handler for auto-build

    public static ICapabilityProvider provider(ItemStack stack) {
        return new ICapabilityProvider() {
            private final LazyOptional<IItemHandler> handler = LazyOptional.of(() -> new Handler(stack));

            @Override
            public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
                return cap == ForgeCapabilities.ITEM_HANDLER && linked(stack) ? handler.cast() : LazyOptional.empty();
            }
        };
    }

    /** read-only view of the network's block items (extract works, insert doesn't) */
    private static final class Handler implements IItemHandler {
        private final ItemStack conf;
        private List<AEItemKey> keys = List.of();
        private long refreshed = -1;

        Handler(ItemStack conf) {
            this.conf = conf;
        }

        private MEStorage storage() {
            return ConfiguratorME.storage(conf, null);
        }

        private void refresh() {
            MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
            long now = server == null ? 0 : server.getTickCount();
            if (now == refreshed) return;
            refreshed = now;
            MEStorage s = storage();
            List<AEItemKey> list = new ArrayList<>();
            if (s != null) for (var e : s.getAvailableStacks())
                if (e.getKey() instanceof AEItemKey k && k.getItem() instanceof BlockItem && e.getLongValue() > 0) list.add(k);
            keys = list;
        }

        @Override
        public int getSlots() {
            if (ServerLifecycleHooks.getCurrentServer() == null) return 0;
            refresh();
            return keys.size();
        }

        @Override
        public @NotNull ItemStack getStackInSlot(int slot) {
            refresh();
            if (slot < 0 || slot >= keys.size()) return ItemStack.EMPTY;
            MEStorage s = storage();
            if (s == null) return ItemStack.EMPTY;
            AEItemKey k = keys.get(slot);
            long n = s.getAvailableStacks().get(k);
            return n <= 0 ? ItemStack.EMPTY : k.toStack((int) Math.min(n, 64));
        }

        @Override
        public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
            return stack;
        }

        @Override
        public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
            refresh();
            if (slot < 0 || slot >= keys.size() || amount <= 0) return ItemStack.EMPTY;
            MEStorage s = storage();
            if (s == null) return ItemStack.EMPTY;
            AEItemKey k = keys.get(slot);
            long got = s.extract(k, amount, simulate ? Actionable.SIMULATE : Actionable.MODULATE, IActionSource.empty());
            return got <= 0 ? ItemStack.EMPTY : k.toStack((int) got);
        }

        @Override
        public int getSlotLimit(int slot) {
            return 64;
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return false;
        }
    }
}
