package com.omnicrox.gtaa.common.bottledchaos;

import com.gregtechceu.gtceu.api.block.ICoilType;
import com.gregtechceu.gtceu.api.block.IMachineBlock;
import com.gregtechceu.gtceu.api.item.MetaMachineItem;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.common.block.CoilBlock;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.lowdragmc.lowdraglib.utils.BlockInfo;
import com.omnicrox.gtaa.common.glass.GTAAGlass;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * What a machine costs to package: its controller plus every block of the structure. The original
 * ({@code BottledChaosStructureCatalog}, Twist Space Technology, GPL-3.0; Nxer and contributors) reads the blocks out of
 * each machine's StructureLib definition; here they come from the multiblock's own preview shapes, one profile per
 * shape (a coil machine has one per coil).
 * <p>
 * Hatches are not part of a package: where the preview shows a hatch, the structure's most common casing is counted
 * instead. Blocks with no item (water, lava) are left out.
 */
public final class StructureCatalog {

    /**
     * @param profile   index of the preview shape
     * @param materials block item to amount for ONE machine, controller not included
     * @param coil      the heating coil of the shape, null if it has none
     * @param glassTier lowest tier of glass in the shape, -1 if none
     */
    public record Structure(String machineKey, int profile, Map<Item, Long> materials, @Nullable ICoilType coil, int glassTier) {
        public long heat() { return coil == null ? 0 : coil.getCoilTemperature(); }
    }

    private static final Map<ResourceLocation, List<Structure>> CACHE = new ConcurrentHashMap<>();

    private StructureCatalog() {}

    /** the multiblock a controller item stands for, null if it is not one a module can hold */
    @Nullable
    public static MultiblockMachineDefinition machineOf(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof MetaMachineItem item)) return null;
        MachineDefinition def = item.getDefinition();
        return def instanceof MultiblockMachineDefinition multi && isPackable(multi) ? multi : null;
    }

    @Nullable
    public static MultiblockMachineDefinition machine(String key) {
        ResourceLocation id = ResourceLocation.tryParse(key);
        return id != null && GTRegistries.MACHINES.get(id) instanceof MultiblockMachineDefinition m ? m : null;
    }

    /** a machine is worth packaging when it runs recipes */
    public static boolean isPackable(MultiblockMachineDefinition def) {
        var types = def.getRecipeTypes();
        if (types == null || types.length == 0) return false;
        for (var t : types) if (t != null && t != GTRecipeTypes.DUMMY_RECIPES) return true;
        return false;
    }

    public static List<Structure> profiles(MultiblockMachineDefinition def) {
        return CACHE.computeIfAbsent(def.getId(), id -> read(def));
    }

    @Nullable
    public static Structure profile(MultiblockMachineDefinition def, int profile) {
        List<Structure> all = profiles(def);
        return profile >= 0 && profile < all.size() ? all.get(profile) : null;
    }

    private static List<Structure> read(MultiblockMachineDefinition def) {
        List<Structure> out = new ArrayList<>();
        List<com.gregtechceu.gtceu.api.pattern.MultiblockShapeInfo> shapes;
        try {
            shapes = def.getMatchingShapes();
        } catch (Throwable t) {
            com.omnicrox.gtaa.GTAA.LOGGER.warn("Bottled Chaos: no shapes for {}: {}", def.getId(), t.toString());
            return out;
        }
        for (int i = 0; i < shapes.size(); i++) {
            Map<Block, Long> blocks = new LinkedHashMap<>();
            long hatches = 0;
            ICoilType coil = null;
            int glass = Integer.MAX_VALUE;
            BlockInfo[][][] grid = shapes.get(i).getBlocks();
            for (BlockInfo[][] plane : grid)
                for (BlockInfo[] row : plane)
                    for (BlockInfo info : row) {
                        if (info == null) continue;
                        BlockState state = info.getBlockState();
                        if (state == null || state.isAir()) continue;
                        Block block = state.getBlock();
                        if (block == def.getBlock()) continue;
                        if (block instanceof IMachineBlock) { hatches++; continue; }
                        if (block.asItem() == Items.AIR) continue;
                        blocks.merge(block, 1L, Long::sum);
                        ICoilType ct = coilOf(block);
                        if (ct != null && (coil == null || ct.getCoilTemperature() < coil.getCoilTemperature())) coil = ct;
                        int g = GTAAGlass.tierOf(block);
                        if (g >= 0) glass = Math.min(glass, g);
                    }
            if (blocks.isEmpty()) continue;
            if (hatches > 0) {
                Block filler = null;
                long best = -1;
                for (var e : blocks.entrySet())
                    if (coilOf(e.getKey()) == null && GTAAGlass.tierOf(e.getKey()) < 0 && e.getValue() > best) {
                        best = e.getValue();
                        filler = e.getKey();
                    }
                if (filler == null) filler = blocks.keySet().iterator().next();
                blocks.merge(filler, hatches, Long::sum);
            }
            Map<Item, Long> items = new LinkedHashMap<>();
            blocks.forEach((b, n) -> items.merge(b.asItem(), n, Long::sum));
            Structure s = new Structure(def.getId().toString(), out.size(), java.util.Collections.unmodifiableMap(items), coil,
                    glass == Integer.MAX_VALUE ? -1 : glass);
            boolean duplicate = false;
            for (Structure o : out) if (o.materials().equals(s.materials())) { duplicate = true; break; }
            if (!duplicate) out.add(s);
        }
        return java.util.Collections.unmodifiableList(out);
    }

    /** the heating coil type of a block: GTCEu's own coils and every add-on coil registered in GTCEuAPI.HEATING_COILS */
    @Nullable
    static ICoilType coilOf(Block block) {
        if (block instanceof CoilBlock cb) return cb.coilType;
        for (var e : com.gregtechceu.gtceu.api.GTCEuAPI.HEATING_COILS.entrySet()) {
            try {
                if (e.getValue().get() == block) return e.getKey();
            } catch (Throwable ignored) {}
        }
        return null;
    }
}
