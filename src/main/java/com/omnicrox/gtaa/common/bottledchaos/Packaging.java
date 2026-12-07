package com.omnicrox.gtaa.common.bottledchaos;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.common.item.IntCircuitBehaviour;
import com.omnicrox.gtaa.common.item.BottledChaosMachineModuleItem;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Packing a batch of machines into a blank module and taking it apart again. The rules are the original's
 * ({@code BottledChaosStructurePackaging}, Twist Space Technology, GPL-3.0; Nxer and contributors): the number of
 * controllers is the number of machines, every construction material must be there exactly that many times, nothing
 * else may be in the inputs, integrated circuits set a parameter (sum of circuit number x stack size) and are not used
 * up, a filled module cannot be topped up.
 * <p>
 * Different here: an optional Parallel Hatch per machine may be packed with it (this pack's large machines get their
 * parallels from one). Bulk materials from an ME storage cell are not read yet.
 */
public final class Packaging {

    /** module is null when it failed; then reason says why. circuits are handed back untouched */
    public record Result(@Nullable ItemStack module, @Nullable Component reason, List<ItemStack> returned) {
        public boolean ok() { return module != null; }
    }

    private Packaging() {}

    private static Result fail(String key, Object... args) {
        return new Result(null, Component.translatable("gtapexadditions.bottled_chaos.packaging." + key, args), List.of());
    }

    public static Result pack(ItemStack blank, List<ItemStack> inputs) {
        if (!BottledChaosMachineModuleItem.isModule(blank) || BottledChaosMachineModuleItem.isPacked(blank)) return fail("not_blank");
        Map<Item, Long> counts = new LinkedHashMap<>();
        List<ItemStack> circuits = new ArrayList<>();
        long circuitSum = 0;
        MultiblockMachineDefinition machine = null;
        ItemStack controller = ItemStack.EMPTY;
        long quantity = 0;
        Item hatchItem = null;
        long hatchCount = 0;
        for (ItemStack in : inputs) {
            if (in.isEmpty()) continue;
            if (IntCircuitBehaviour.isIntegratedCircuit(in)) {
                circuitSum += (long) IntCircuitBehaviour.getCircuitConfiguration(in) * in.getCount();
                circuits.add(in.copy());
                continue;
            }
            MultiblockMachineDefinition def = StructureCatalog.machineOf(in);
            if (def != null) {
                if (machine != null && machine != def) return fail("two_machines", machine.asStack().getHoverName(), in.getHoverName());
                machine = def;
                controller = in;
                quantity += in.getCount();
                continue;
            }
            if (SupportedMachines.hatchParallels(in) > 0) {
                if (hatchItem != null && hatchItem != in.getItem()) return fail("two_hatches");
                hatchItem = in.getItem();
                hatchCount += in.getCount();
                continue;
            }
            counts.merge(in.getItem(), (long) in.getCount(), Long::sum);
        }
        if (machine == null) return fail("no_controller");
        if (hatchItem != null && hatchCount != quantity) return fail("hatch_count", hatchCount, quantity);
        if (circuitSum > Integer.MAX_VALUE) return fail("circuit_range");
        List<StructureCatalog.Structure> profiles = StructureCatalog.profiles(machine);
        if (profiles.isEmpty()) return fail("no_structure", controller.getHoverName());
        StructureCatalog.Structure match = null, closest = null;
        long closestMiss = Long.MAX_VALUE;
        for (StructureCatalog.Structure s : profiles) {
            long miss = mismatch(s, counts, quantity);
            if (miss == 0) { match = s; break; }
            if (miss < closestMiss) { closestMiss = miss; closest = s; }
        }
        if (match == null) return new Result(null, describe(closest, counts, quantity), List.of());
        List<ItemStack> materials = new ArrayList<>();
        List<Long> amounts = new ArrayList<>();
        for (var e : match.materials().entrySet()) {
            materials.add(new ItemStack(e.getKey()));
            amounts.add(e.getValue() * quantity);
        }
        if (hatchItem != null) {
            materials.add(new ItemStack(hatchItem));
            amounts.add(hatchCount);
        }
        ItemStack module = blank.copy();
        if (!BottledChaosMachineModuleItem.pack(module, match.machineKey(), match.profile(), match.heat(),
                circuits.isEmpty() ? -1 : (int) circuitSum, quantity, controller, materials, amounts)) return fail("not_blank");
        return new Result(module, null, circuits);
    }

    /** blocks missing plus blocks too many, over all kinds */
    private static long mismatch(StructureCatalog.Structure s, Map<Item, Long> counts, long quantity) {
        long miss = 0;
        for (var e : s.materials().entrySet()) miss += Math.abs(e.getValue() * quantity - counts.getOrDefault(e.getKey(), 0L));
        for (var e : counts.entrySet()) if (!s.materials().containsKey(e.getKey())) miss += e.getValue();
        return miss;
    }

    private static Component describe(StructureCatalog.Structure s, Map<Item, Long> counts, long quantity) {
        for (var e : s.materials().entrySet()) {
            long need = e.getValue() * quantity, have = counts.getOrDefault(e.getKey(), 0L);
            if (have != need)
                return Component.translatable("gtapexadditions.bottled_chaos.packaging.amount", new ItemStack(e.getKey()).getHoverName(), need, have);
        }
        for (var e : counts.entrySet())
            if (!s.materials().containsKey(e.getKey()))
                return Component.translatable("gtapexadditions.bottled_chaos.packaging.extra", new ItemStack(e.getKey()).getHoverName());
        return Component.translatable("gtapexadditions.bottled_chaos.packaging.no_controller");
    }

    /**
     * Everything a module was packed from: the controllers first, then the materials, each as (item, amount). The
     * module itself is cleared. Amounts can be far above a stack: the caller puts them where they fit.
     */
    public static List<Map.Entry<ItemStack, Long>> unpack(ItemStack module) {
        List<Map.Entry<ItemStack, Long>> out = new ArrayList<>();
        if (!BottledChaosMachineModuleItem.isPacked(module)) return out;
        out.add(Map.entry(BottledChaosMachineModuleItem.controller(module), BottledChaosMachineModuleItem.quantity(module)));
        for (ItemStack m : BottledChaosMachineModuleItem.materials(module)) {
            long amount = BottledChaosMachineModuleItem.materialAmount(m);
            ItemStack clean = new ItemStack(m.getItem());
            out.add(Map.entry(clean, amount));
        }
        BottledChaosMachineModuleItem.clear(module);
        return out;
    }
}
