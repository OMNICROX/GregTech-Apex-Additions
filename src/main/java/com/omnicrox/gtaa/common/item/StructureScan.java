package com.omnicrox.gtaa.common.item;

import com.gregtechceu.gtceu.api.block.MetaMachineBlock;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;
import com.gregtechceu.gtceu.api.pattern.BlockPattern;
import com.gregtechceu.gtceu.api.pattern.MultiblockState;
import com.gregtechceu.gtceu.api.pattern.TraceabilityPredicate;
import com.gregtechceu.gtceu.api.pattern.predicates.SimplePredicate;
import com.lowdragmc.lowdraglib.utils.BlockInfo;
import com.omnicrox.gtaa.mixin.BlockPatternInvoker;

import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Walks a multiblock's pattern exactly like GTCEu's survival auto-build (same positions, same min-count picks for
 * hatches) without placing anything, and lists every spot that is empty or holds a block that doesn't fit, with the
 * block it wants. GTCEu's own check stops at the first wrong block; this gives the whole list, for the Configurator's
 * Structure tab and the world highlight.
 */
public final class StructureScan {

    /** one problem spot: missing = nothing there yet; want = what the build would put there */
    public record Spot(BlockPos pos, boolean missing, ItemStack want, net.minecraft.world.level.block.state.BlockState wantState) {
        public Spot(BlockPos pos, boolean missing, ItemStack want) {
            this(pos, missing, want, want.getItem() instanceof BlockItem bi ? bi.getBlock().defaultBlockState() : null);
        }
    }

    public final List<Spot> spots = new ArrayList<>();
    public int checked;

    private StructureScan() {}

    public static StructureScan of(IMultiController controller) {
        return of(controller, controller.getPattern());
    }

    public static StructureScan of(IMultiController controller, BlockPattern pattern) {
        StructureScan scan = new StructureScan();
        if (pattern == null) return scan;
        Level level = controller.self().getLevel();
        if (level == null) return scan;
        BlockPatternInvoker acc = (BlockPatternInvoker) pattern;
        TraceabilityPredicate[][][] matches = acc.gtaa$blockMatches();
        int finger = acc.gtaa$fingerLength(), thumb = acc.gtaa$thumbLength(), palm = acc.gtaa$palmLength();
        int[] center = acc.gtaa$centerOffset();
        BlockPos cpos = controller.self().getPos();
        Direction facing = controller.self().getFrontFacing();
        Direction up = controller.self().getUpwardsFacing();
        boolean flipped = controller.self().isFlipped();
        MultiblockState state = new MultiblockState(level, cpos);
        state.clean();
        Object2IntOpenHashMap<SimplePredicate> global = state.getGlobalCount();
        Object2IntOpenHashMap<SimplePredicate> layer = state.getLayerCount();
        int z = -center[4];
        for (int c = 0; c < finger; c++) {
            for (int r = 0; r < pattern.aisleRepetitions[c][0]; r++) {
                layer.clear();
                for (int b = 0, y = -center[1]; b < thumb; b++, y++) {
                    for (int a = 0, x = -center[0]; a < palm; a++, x++) {
                        TraceabilityPredicate pred = matches[c][b][a];
                        if (pred == null || pred.isController) continue;
                        BlockPos pos = acc.gtaa$offset(x, y, z, facing, up, flipped).offset(cpos.getX(), cpos.getY(), cpos.getZ());
                        if (pos.equals(cpos) || !level.isLoaded(pos)) continue;
                        state.update(pos, pred);
                        if (pred.isAny()) continue;
                        scan.checked++;
                        boolean air = level.isEmptyBlock(pos);
                        if (!air) {
                            boolean ok;
                            try {
                                ok = pred.test(state);
                            } catch (Throwable t) {
                                ok = true;
                            }
                            if (!ok) scan.spots.add(spot(pos.immutable(), false, all(pred)));
                            continue;
                        }
                        // empty: does the spot accept air?
                        boolean airOk;
                        try {
                            airOk = pred.isAir() || pred.test(state);
                        } catch (Throwable t) {
                            airOk = false;
                        }
                        if (airOk) continue;
                        scan.spots.add(spot(pos.immutable(), true, pick(pred, global, layer)));
                    }
                }
                z++;
            }
        }
        return scan;
    }

    /** the candidates auto-build would use for an empty spot (it first fills the minimum counts of limited parts) */
    private static List<BlockInfo> pick(TraceabilityPredicate pred, Object2IntOpenHashMap<SimplePredicate> global,
                                        Object2IntOpenHashMap<SimplePredicate> layer) {
        for (SimplePredicate l : pred.limited) {
            if (l.minLayerCount > 0) {
                int cur = layer.getInt(l);
                if (cur < l.minLayerCount && (l.maxLayerCount == -1 || cur < l.maxLayerCount)) {
                    layer.addTo(l, 1);
                    return infos(l);
                }
            }
        }
        for (SimplePredicate l : pred.limited) {
            if (l.minCount > 0) {
                int cur = global.getInt(l);
                if (cur < l.minCount && (l.maxCount == -1 || cur < l.maxCount)) {
                    global.addTo(l, 1);
                    return infos(l);
                }
            }
        }
        // casings (common) first: a spot left over takes the plain block
        List<BlockInfo> out = new ArrayList<>();
        for (SimplePredicate c : pred.common) out.addAll(infos(c));
        if (out.isEmpty()) for (SimplePredicate l : pred.limited) out.addAll(infos(l));
        return out;
    }

    private static List<BlockInfo> all(TraceabilityPredicate pred) {
        List<BlockInfo> out = new ArrayList<>();
        for (SimplePredicate c : pred.common) out.addAll(infos(c));
        for (SimplePredicate l : pred.limited) out.addAll(infos(l));
        return out;
    }

    private static List<BlockInfo> infos(SimplePredicate p) {
        if (p.candidates == null) return List.of();
        try {
            BlockInfo[] a = p.candidates.get();
            return a == null ? List.of() : List.of(a);
        } catch (Throwable t) {
            return List.of();
        }
    }

    /** the spot with the block the build would place (its block state as the pattern gives it, for ghost blocks) */
    private static Spot spot(BlockPos pos, boolean missing, List<BlockInfo> infos) {
        ItemStack want = firstCandidate(infos);
        net.minecraft.world.level.block.state.BlockState state = null;
        if (!want.isEmpty())
            for (BlockInfo info : infos) {
                if (info == null || info.getBlockState() == null) continue;
                if (info.getBlockState().getBlock().asItem() == want.getItem()) {
                    state = info.getBlockState();
                    break;
                }
            }
        if (state == null && want.getItem() instanceof BlockItem bi) state = bi.getBlock().defaultBlockState();
        return new Spot(pos, missing, want, state);
    }

    /** the first placeable block of the list, casings before machines */
    private static ItemStack firstCandidate(List<BlockInfo> infos) {
        ItemStack machine = ItemStack.EMPTY;
        for (BlockInfo info : infos) {
            if (info == null || info.getBlockState() == null || info.getBlockState().getBlock() == Blocks.AIR) continue;
            ItemStack s;
            try {
                s = info.getItemStackForm();
            } catch (Throwable t) {
                continue;
            }
            if (s.isEmpty() || !(s.getItem() instanceof BlockItem bi)) continue;
            if (bi.getBlock() instanceof MetaMachineBlock) {
                if (machine.isEmpty()) machine = s;
                continue;
            }
            return s;
        }
        return machine;
    }

    /** missing blocks counted by item (what to bring), in pattern order */
    public Map<net.minecraft.world.item.Item, Integer> needed() {
        Map<net.minecraft.world.item.Item, Integer> m = new LinkedHashMap<>();
        for (Spot s : spots) if (!s.want.isEmpty()) m.merge(s.want.getItem(), 1, Integer::sum);
        return m;
    }

    public long missingCount() {
        return spots.stream().filter(Spot::missing).count();
    }

    public long wrongCount() {
        return spots.stream().filter(s -> !s.missing).count();
    }
}
