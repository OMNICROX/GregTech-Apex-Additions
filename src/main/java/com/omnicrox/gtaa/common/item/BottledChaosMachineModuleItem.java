package com.omnicrox.gtaa.common.item;

import com.omnicrox.gtaa.common.bottledchaos.ModuleStacking;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Bottled Chaos Machine Structure Module. One item owns a whole batch of packaged machines: which machine, in which
 * configuration, how many, the controller and every construction block that was paid for it (so it can be unpacked
 * exactly even if a later version changes the structure). Ported from Twist Space Technology (GPL-3.0),
 * {@code ItemBottledChaosMachineModule}; authors: Nxer and the Twist Space Technology contributors.
 */
public class BottledChaosMachineModuleItem extends Item {

    public static final String ASSEMBLY = "bottledChaosAssembly";

    public BottledChaosMachineModuleItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    public static boolean isModule(ItemStack stack) {
        return stack != null && stack.getCount() == 1 && stack.getItem() instanceof BottledChaosMachineModuleItem;
    }

    private static CompoundTag assembly(ItemStack stack) {
        return isModule(stack) && stack.getTag() != null ? stack.getTag().getCompound(ASSEMBLY) : new CompoundTag();
    }

    public static boolean isPacked(ItemStack stack) { return quantity(stack) > 0 && !machineKey(stack).isEmpty(); }

    /** id of the packaged machine (its machine definition id, e.g. {@code gtceu:electric_blast_furnace}) */
    public static String machineKey(ItemStack stack) { return assembly(stack).getString("machine"); }

    /** which of the machine's supported configurations was packaged */
    public static int profile(ItemStack stack) { return assembly(stack).getInt("profile"); }

    public static long heat(ItemStack stack) { return assembly(stack).getLong("heat"); }

    /** the value of the integrated circuits given while packaging (sum of circuit number x stack size), -1 if none */
    public static int circuitParameter(ItemStack stack) {
        CompoundTag a = assembly(stack);
        return a.contains("circuit", Tag.TAG_INT) ? a.getInt("circuit") : -1;
    }

    public static long quantity(ItemStack stack) { return assembly(stack).getLong("quantity"); }

    public static long quantitySpeed(ItemStack stack) { return ModuleStacking.speed(Math.max(1, quantity(stack))); }

    public static ItemStack controller(ItemStack stack) { return ItemStack.of(assembly(stack).getCompound("controller")); }

    /** the construction materials paid for the whole batch (counts may exceed a stack) */
    public static List<ItemStack> materials(ItemStack stack) {
        List<ItemStack> out = new ArrayList<>();
        ListTag list = assembly(stack).getList("materials", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag t = list.getCompound(i);
            ItemStack s = ItemStack.of(t);
            if (s.isEmpty()) continue;
            s.setCount(1);
            // the amount is kept apart from the stack: it can be far above 64
            s.getOrCreateTag().putLong("bottledChaosAmount", t.getLong("amount"));
            out.add(s);
        }
        return out;
    }

    public static long materialAmount(ItemStack listed) {
        return listed.getTag() == null ? 0 : listed.getTag().getLong("bottledChaosAmount");
    }

    /** fills a blank module; quantity is the number of machines in the batch */
    public static boolean pack(ItemStack stack, String machineKey, int profile, long heat, int circuitParameter, long quantity,
                               ItemStack controller, List<ItemStack> materials, List<Long> amounts) {
        if (!isModule(stack) || isPacked(stack) || quantity <= 0 || materials.size() != amounts.size()) return false;
        CompoundTag data = new CompoundTag();
        data.putString("machine", machineKey);
        data.putInt("profile", profile);
        data.putLong("heat", heat);
        if (circuitParameter >= 0) data.putInt("circuit", circuitParameter);
        data.putLong("quantity", quantity);
        ItemStack one = controller.copy();
        one.setCount(1);
        data.put("controller", one.save(new CompoundTag()));
        ListTag list = new ListTag();
        for (int i = 0; i < materials.size(); i++) {
            ItemStack m = materials.get(i).copy();
            m.setCount(1);
            CompoundTag t = m.save(new CompoundTag());
            t.putLong("amount", amounts.get(i));
            list.add(t);
        }
        data.put("materials", list);
        stack.getOrCreateTag().put(ASSEMBLY, data);
        return true;
    }

    /** back to a blank module */
    public static void clear(ItemStack stack) {
        if (stack.getTag() == null) return;
        stack.getTag().remove(ASSEMBLY);
        if (stack.getTag().isEmpty()) stack.setTag(null);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
        if (!isPacked(stack)) {
            lines.add(Component.translatable("gtapexadditions.bottled_chaos.module.empty").withStyle(ChatFormatting.DARK_GRAY));
            return;
        }
        ItemStack c = controller(stack);
        long q = quantity(stack);
        lines.add(Component.translatable("gtapexadditions.bottled_chaos.module.machine",
                c.isEmpty() ? Component.literal(machineKey(stack)) : c.getHoverName(), q).withStyle(ChatFormatting.AQUA));
        lines.add(Component.translatable("gtapexadditions.bottled_chaos.module.speed", quantitySpeed(stack),
                ModuleStacking.cost(quantitySpeed(stack) + 1) - q).withStyle(ChatFormatting.GRAY));
        if (heat(stack) > 0) lines.add(Component.translatable("gtapexadditions.bottled_chaos.module.heat", heat(stack)).withStyle(ChatFormatting.GRAY));
        if (circuitParameter(stack) >= 0)
            lines.add(Component.translatable("gtapexadditions.bottled_chaos.module.circuit", circuitParameter(stack)).withStyle(ChatFormatting.GRAY));
        List<ItemStack> mats = materials(stack);
        if (flag.isAdvanced() || mats.size() <= 8) {
            for (ItemStack m : mats)
                lines.add(Component.literal(" " + materialAmount(m) + "x ").append(m.getHoverName()).withStyle(ChatFormatting.DARK_GRAY));
        } else {
            lines.add(Component.translatable("gtapexadditions.bottled_chaos.module.shift", mats.size()).withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
