package com.omnicrox.gtaa.common.bottledchaos;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.utils.GTUtil;
import com.omnicrox.gtaa.common.item.BottledChaosCredentialItem;
import com.omnicrox.gtaa.common.item.BottledChaosMachineModuleItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandlerModifiable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

/**
 * The two workbenches of the controller's GUI, kept apart from the widgets so the dev test can drive them.
 * <p>
 * Packaging (the original's packaging workspace, BottledChaosStructureModulePackaging): slot 0 holds the module, the
 * other slots the controller(s), the structure's blocks, an optional Parallel Hatch and programmed circuits. Packing
 * needs the blocks of exactly one structure profile; it uses them up and gives the circuits back. Unpacking returns
 * everything a module was packed from.
 * <p>
 * Credentials (the original writes routes with an injection recipe, BottledChaosCredentialRecipes): slot 0 holds the
 * frame, the other slots the payment. Each route that is new on the frame costs 64 of its raw input when that is an
 * item, and circuits of the route's rated tier: half its capacity cost, at least 2. Taking routes off is free.
 */
public final class Workspace {

    private Workspace() {}

    // ---------------------------------------------------------------- packaging

    /** @return what to show the player; overflow gets the items unpacking could not put into the workspace */
    public static Component pack(IItemHandlerModifiable inv) {
        ItemStack module = inv.getStackInSlot(0);
        if (!BottledChaosMachineModuleItem.isModule(module))
            return Component.literal("Put a Structure Module into the first slot");
        if (BottledChaosMachineModuleItem.isPacked(module))
            return Component.literal("This module is already packed: unpack it first");
        if (module.getCount() != 1) return Component.literal("Use one module at a time");
        List<ItemStack> inputs = new ArrayList<>();
        for (int i = 1; i < inv.getSlots(); i++) inputs.add(inv.getStackInSlot(i));
        Packaging.Result r = Packaging.pack(module, inputs);
        if (!r.ok()) return r.reason();
        for (int i = 1; i < inv.getSlots(); i++) inv.setStackInSlot(i, ItemStack.EMPTY);
        int slot = 1;
        for (ItemStack c : r.returned()) if (slot < inv.getSlots()) inv.setStackInSlot(slot++, c);
        inv.setStackInSlot(0, r.module());
        return Component.literal("Packed " + BottledChaosMachineModuleItem.quantity(r.module()) + "x "
                + BottledChaosMachineModuleItem.controller(r.module()).getHoverName().getString());
    }

    public static Component unpack(IItemHandlerModifiable inv, Consumer<ItemStack> overflow) {
        ItemStack module = inv.getStackInSlot(0);
        if (!BottledChaosMachineModuleItem.isPacked(module)) return Component.literal("Put a packed Structure Module into the first slot");
        ItemStack copy = module.copyWithCount(1);
        var parts = Packaging.unpack(copy);
        if (module.getCount() > 1) {
            module.shrink(1);
            overflow.accept(copy);
        } else inv.setStackInSlot(0, copy);
        int spilled = 0;
        for (var e : parts) {
            long left = e.getValue();
            Item item = e.getKey().getItem();
            int max = e.getKey().getMaxStackSize();
            for (int i = 1; i < inv.getSlots() && left > 0; i++) {
                ItemStack s = inv.getStackInSlot(i);
                if (s.isEmpty()) {
                    int n = (int) Math.min(max, left);
                    inv.setStackInSlot(i, e.getKey().copyWithCount(n));
                    left -= n;
                } else if (s.getItem() == item && ItemStack.isSameItemSameTags(s, e.getKey()) && s.getCount() < max) {
                    int n = (int) Math.min(max - s.getCount(), left);
                    s.grow(n);
                    inv.setStackInSlot(i, s);
                    left -= n;
                }
            }
            while (left > 0) {
                int n = (int) Math.min(max, left);
                overflow.accept(e.getKey().copyWithCount(n));
                left -= n;
                spilled += n;
            }
        }
        return Component.literal(spilled == 0 ? "Unpacked" : "Unpacked; " + spilled + " items did not fit and went to your inventory");
    }

    // ---------------------------------------------------------------- credentials

    public static TagKey<Item> circuitTag(int tier) {
        return TagKey.create(Registries.ITEM, new ResourceLocation("gtceu", "circuits/" + GTValues.VN[tier].toLowerCase(Locale.ROOT)));
    }

    public static int routeTier(int index) {
        CredentialModel.Route r = CredentialModel.route(index);
        if (r == null) return GTValues.LV;
        List<RouteCatalog.Chain> chains = RouteCatalog.chains(r.tag());
        return chains.isEmpty() ? GTValues.LV : GTUtil.getTierByVoltage(chains.get(0).def().voltage());
    }

    public static int circuitCost(int index) {
        return Math.max(2, CredentialModel.cost(index) / 2);
    }

    /** the raw input a route costs (64 of it), or null when the route starts from a fluid */
    public static Item rootItem(int index) {
        CredentialModel.Route r = CredentialModel.route(index);
        if (r == null) return null;
        List<RouteCatalog.Chain> chains = RouteCatalog.chains(r.tag());
        return !chains.isEmpty() && chains.get(0).def().root() instanceof Item i ? i : null;
    }

    /** what writing newMask onto the frame costs: an item or a circuit tier (as Integer) to amount */
    public static Map<Object, Integer> price(long oldMask, long newMask) {
        Map<Object, Integer> out = new LinkedHashMap<>();
        long added = newMask & ~oldMask;
        for (int i = 0; i < CredentialModel.routeCount(); i++) {
            if ((added & (1L << i)) == 0) continue;
            Item root = rootItem(i);
            if (root != null) out.merge(root, 64, Integer::sum);
            out.merge(routeTier(i), circuitCost(i), Integer::sum);
        }
        return out;
    }

    public static String describe(Map<Object, Integer> price) {
        if (price.isEmpty()) return "free";
        StringBuilder sb = new StringBuilder();
        price.forEach((k, v) -> {
            if (sb.length() > 0) sb.append(", ");
            sb.append(v).append(' ').append(k instanceof Integer t ? GTValues.VN[t] + " circuits" : new ItemStack((Item) k).getHoverName().getString());
        });
        return sb.toString();
    }

    private static boolean matches(ItemStack s, Object key) {
        return key instanceof Integer t ? s.is(circuitTag(t)) : s.getItem() == key;
    }

    public static Component write(IItemHandlerModifiable inv, long newMask) {
        ItemStack frame = inv.getStackInSlot(0);
        int capacity = BottledChaosCredentialItem.getCapacity(frame);
        if (capacity == 0) return Component.literal("Put one Credential frame into the first slot");
        for (int i = 0; i < CredentialModel.routeCount(); i++)
            if ((newMask & (1L << i)) != 0 && !CredentialModel.isAvailable(i))
                return Component.literal(CredentialModel.route(i).english() + " has no recipe chain in this pack");
        int weight = CredentialModel.requiredWeight(newMask);
        if (weight > capacity) return Component.literal("Needs capacity " + weight + ", this frame holds " + capacity);
        long oldMask = BottledChaosCredentialItem.getRouteMask(frame);
        if (oldMask == newMask) return Component.literal("The frame already carries these routes");
        Map<Object, Integer> price = price(oldMask, newMask);
        for (var e : price.entrySet()) {
            int have = 0;
            for (int i = 1; i < inv.getSlots(); i++) if (matches(inv.getStackInSlot(i), e.getKey())) have += inv.getStackInSlot(i).getCount();
            if (have < e.getValue()) return Component.literal("Missing payment: " + describe(price));
        }
        ItemStack bound = frame.copy();
        if (!BottledChaosCredentialItem.setBinding(bound, newMask, weight)) return Component.literal("These routes cannot be written");
        for (var e : price.entrySet()) {
            int left = e.getValue();
            for (int i = 1; i < inv.getSlots() && left > 0; i++) {
                ItemStack s = inv.getStackInSlot(i);
                if (!matches(s, e.getKey())) continue;
                int n = Math.min(left, s.getCount());
                ItemStack rest = s.copy();
                rest.shrink(n);
                inv.setStackInSlot(i, rest.isEmpty() ? ItemStack.EMPTY : rest);
                left -= n;
            }
        }
        inv.setStackInSlot(0, bound);
        return Component.literal(newMask == 0 ? "Routes cleared" : "Written: weight " + weight + " / " + capacity);
    }
}
