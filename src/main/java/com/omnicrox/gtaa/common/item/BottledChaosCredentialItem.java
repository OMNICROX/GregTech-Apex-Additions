package com.omnicrox.gtaa.common.item;

import com.omnicrox.gtaa.common.bottledchaos.CredentialModel;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Bottled Chaos Credential Frame. The tier sets the capacity (1, 4, 16, 64, 256, 1024); the route binding is stored on the
 * stack. Ported from Twist Space Technology (GPL-3.0), {@code ItemBottledChaosCredential}; authors: Nxer and the Twist Space
 * Technology contributors.
 */
public class BottledChaosCredentialItem extends Item {

    public static final int MAX_TIER = 5;

    private final int tier;

    public BottledChaosCredentialItem(Properties properties, int tier) {
        super(properties.stacksTo(1));
        this.tier = tier;
    }

    public int tier() { return tier; }

    public static int capacityOfTier(int tier) { return tier >= 0 && tier <= MAX_TIER ? 1 << (2 * tier) : 0; }

    public static int getCapacity(ItemStack stack) {
        return stack != null && stack.getCount() == 1 && stack.getItem() instanceof BottledChaosCredentialItem c ? capacityOfTier(c.tier) : 0;
    }

    public static long getRouteMask(ItemStack stack) {
        return getCapacity(stack) == 0 ? 0 : CredentialModel.readRouteMask(stack.getTag());
    }

    public static int getOccupiedWeight(ItemStack stack) {
        return getCapacity(stack) == 0 || stack.getTag() == null ? 0 : stack.getTag().getInt(CredentialModel.OCCUPIED_WEIGHT_NBT_KEY);
    }

    public static boolean isBound(ItemStack stack) {
        int weight = getOccupiedWeight(stack);
        long mask = getRouteMask(stack);
        return mask != 0 && weight >= CredentialModel.requiredWeight(mask) && weight <= getCapacity(stack);
    }

    /** writes the routes onto the frame; false (and nothing changed) if they do not fit or are not valid */
    public static boolean setBinding(ItemStack stack, long routeMask, int occupiedWeight) {
        int capacity = getCapacity(stack);
        if (capacity == 0 || (routeMask & ~CredentialModel.allRouteMask()) != 0
                || (routeMask == 0) != (occupiedWeight == 0)
                || occupiedWeight < CredentialModel.requiredWeight(routeMask)
                || occupiedWeight > capacity) return false;
        if (routeMask == 0) {
            CompoundTag tag = stack.getTag();
            if (tag != null) {
                tag.remove(CredentialModel.TAGS_NBT_KEY);
                tag.remove(CredentialModel.OCCUPIED_WEIGHT_NBT_KEY);
                if (tag.isEmpty()) stack.setTag(null);
            }
            return true;
        }
        CompoundTag tag = stack.getOrCreateTag();
        CredentialModel.writeRouteMask(tag, routeMask);
        tag.putInt(CredentialModel.OCCUPIED_WEIGHT_NBT_KEY, occupiedWeight);
        return true;
    }

    /** two credentials are "exactly identical" (and then share their dedicated inputs) when frame and binding match */
    public static boolean sameCredential(ItemStack a, ItemStack b) {
        return isBound(a) && isBound(b) && a.getItem() == b.getItem()
                && getRouteMask(a) == getRouteMask(b) && getOccupiedWeight(a) == getOccupiedWeight(b);
    }

    @Override
    public Component getName(ItemStack stack) {
        return isBound(stack) ? Component.translatable("item.gtapexadditions.bottled_chaos_credential.bound", getCapacity(stack))
                : super.getName(stack);
    }

    @Override
    public boolean isFoil(ItemStack stack) { return false; }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("gtapexadditions.bottled_chaos.credential.capacity", getOccupiedWeight(stack), capacityOfTier(tier))
                .withStyle(ChatFormatting.GRAY));
        if (!isBound(stack)) {
            lines.add(Component.translatable("gtapexadditions.bottled_chaos.credential.empty").withStyle(ChatFormatting.DARK_GRAY));
            return;
        }
        long mask = getRouteMask(stack);
        for (int i = 0; i < CredentialModel.routeCount(); i++)
            if ((mask & (1L << i)) != 0)
                lines.add(Component.literal(" ").append(Component.translatable(CredentialModel.route(i).translationKey()))
                        .withStyle(ChatFormatting.AQUA));
    }
}
