package com.omnicrox.gtaa.common.bec;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;
import com.omnicrox.gtaa.common.block.BecConduitBlock;
import com.omnicrox.gtaa.common.machine.part.bec.BecHatchPartMachine;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.Predicate;

/**
 * The Bose-Einstein Condensate network, after GT5-Unofficial's BECFactoryGrid / BECFactoryNetwork (TecTech).
 * <p>
 * Multiblocks ({@link BecNode}) connect through their BEC Hatches: a hatch's front face touches a Conduit (or another
 * hatch facing it), conduits join conduits of the same colour, and any hatch whose front touches the same conduits
 * links its multiblock in. Colours have to match exactly (unpainted only joins unpainted), as in GTNH.
 * <p>
 * Condensate moves between multiblocks breadth-first, nearest first. A node that does not let a condensate through
 * (a Maxwell Gate filter) is skipped together with everything behind it, and a Maxwell Gate only routes onward from its
 * input hatch, which makes it one-way: condensate on the input side is visible from the output side, not the other way
 * round. A gate that is not running blocks everything.
 * <p>
 * Neighbours are worked out on demand and cached until anything in any network changes ({@link #invalidate()}).
 */
public final class BecNetwork {

    private BecNetwork() {}

    /** conduits flooded from one hatch at most (a guard against runaway networks) */
    public static final int MAX_CONDUITS = 8192;

    private static int version;
    private static final Map<BecNode, Cached> CACHE = new WeakHashMap<>();

    private record Cached(int version, List<BecNode> neighbours) {}

    /** anything changed: a conduit or hatch placed, broken, painted or turned, a multiblock formed or broken */
    public static void invalidate() {
        version++;
    }

    // ---------------- topology ----------------

    /** the multiblocks this node reaches directly through its routing hatches (not through other multiblocks) */
    public static List<BecNode> neighbours(BecNode node) {
        Cached c = CACHE.get(node);
        if (c != null && c.version == version) return c.neighbours;
        Set<BecNode> out = new LinkedHashSet<>();
        Level level = node.becLevel();
        if (level != null) for (BecHatchPartMachine seed : node.routingSeeds()) collect(level, seed, out);
        out.remove(node);
        List<BecNode> list = new ArrayList<>(out);
        CACHE.put(node, new Cached(version, list));
        return list;
    }

    /** the multiblocks this node can see at all, nearest first, ignoring filters (for display) */
    public static List<BecNode> reachable(BecNode start) {
        List<BecNode> out = new ArrayList<>();
        bfs(start, null, n -> { out.add(n); return true; });
        return out;
    }

    private static void collect(Level level, BecHatchPartMachine seed, Set<BecNode> out) {
        int color = seed.becColor();
        BlockPos front = seed.getPos().relative(seed.getFrontFacing());
        if (!level.isLoaded(front)) return;
        // a hatch facing a hatch connects directly
        if (MetaMachine.getMachine(level, front) instanceof BecHatchPartMachine other) {
            if (other.becColor() == color && other.getPos().relative(other.getFrontFacing()).equals(seed.getPos()))
                addControllers(other, out);
            return;
        }
        BlockState first = level.getBlockState(front);
        if (!(first.getBlock() instanceof BecConduitBlock) || first.getValue(BecConduitBlock.COLOR) != color) return;
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> seen = new HashSet<>();
        queue.add(front);
        seen.add(front);
        while (!queue.isEmpty() && seen.size() <= MAX_CONDUITS) {
            BlockPos p = queue.poll();
            for (Direction d : Direction.values()) {
                BlockPos q = p.relative(d);
                if (seen.contains(q) || !level.isLoaded(q)) continue;
                BlockState s = level.getBlockState(q);
                if (s.getBlock() instanceof BecConduitBlock) {
                    if (s.getValue(BecConduitBlock.COLOR) == color) {
                        seen.add(q);
                        queue.add(q);
                    }
                    continue;
                }
                if (MetaMachine.getMachine(level, q) instanceof BecHatchPartMachine hatch && hatch.becColor() == color
                        && q.relative(hatch.getFrontFacing()).equals(p))
                    addControllers(hatch, out);
            }
        }
    }

    private static void addControllers(BecHatchPartMachine hatch, Set<BecNode> out) {
        for (IMultiController c : hatch.getControllers()) if (c instanceof BecNode n && n.isBecFormed()) out.add(n);
    }

    // ---------------- routing ----------------

    /**
     * Breadth-first over the network from start (start itself excluded). Nodes that do not let the condensate through
     * (when one is given) or are not routing are skipped with everything behind them. The visitor returns false to stop.
     */
    public static void bfs(BecNode start, Fluid condensate, Predicate<BecNode> visitor) {
        Set<BecNode> visited = java.util.Collections.newSetFromMap(new IdentityHashMap<>());
        visited.add(start);
        ArrayDeque<BecNode> queue = new ArrayDeque<>();
        queue.add(start);
        while (!queue.isEmpty()) {
            BecNode node = queue.poll();
            for (BecNode n : neighbours(node)) {
                if (!visited.add(n)) continue;
                if (!n.isRoutingNode()) continue;
                if (condensate != null && !n.allowsCondensate(condensate)) continue;
                if (!visitor.test(n)) return;
                queue.add(n);
            }
        }
    }

    /** the storages that condensate from start can reach */
    public static List<BecInventory> inventories(BecNode start, Fluid condensate) {
        List<BecInventory> out = new ArrayList<>();
        bfs(start, condensate, n -> {
            if (n instanceof BecInventory inv) out.add(inv);
            return true;
        });
        return out;
    }

    /** GTNH's injectCondensate: split over every reachable storage by capacity (overfilled storages decay later) */
    public static void inject(BecNode start, Fluid condensate, long amount) {
        List<BecInventory> invs = inventories(start, condensate);
        if (invs.isEmpty() || amount <= 0) return;
        double total = 0;
        for (BecInventory inv : invs) total += inv.becCapacity();
        int remaining = invs.size();
        for (BecInventory inv : invs) {
            long split;
            if (remaining == 1) split = amount;
            else if (total <= 0) split = (long) Math.ceil((double) amount / remaining);
            else {
                double weight = inv.becCapacity() / total;
                total -= inv.becCapacity();
                split = (long) Math.ceil(amount * weight);
            }
            split = Math.min(split, amount);
            remaining--;
            inv.addCondensate(condensate, split);
            amount -= split;
            if (amount <= 0) break;
        }
    }

    /** GTNH's drainCondensate: takes up to amount, nearest storage first; returns what was taken */
    public static long drain(BecNode start, Fluid condensate, long amount) {
        long[] left = { amount };
        bfs(start, condensate, n -> {
            if (n instanceof BecInventory inv) left[0] -= inv.removeCondensate(condensate, left[0]);
            return left[0] > 0;
        });
        return amount - left[0];
    }

    /** total of one condensate reachable from start */
    public static long stored(BecNode start, Fluid condensate) {
        long sum = 0;
        for (BecInventory inv : inventories(start, condensate)) sum += inv.becContents().getLong(condensate);
        return sum;
    }

    /** everything reachable from start, per condensate (each one routed on its own, through the filters) */
    public static Object2LongOpenHashMap<Fluid> storedAll(BecNode start) {
        Set<Fluid> kinds = new HashSet<>();
        for (BecNode n : reachable(start)) if (n instanceof BecInventory inv) kinds.addAll(inv.becContents().keySet());
        Object2LongOpenHashMap<Fluid> out = new Object2LongOpenHashMap<>();
        for (Fluid f : kinds) {
            long s = stored(start, f);
            if (s > 0) out.put(f, s);
        }
        return out;
    }

    /** GTNH's getSlowdowns: how many condensates the crafter can reach that the recipe does not ask for */
    public static int slowdowns(BecNode start, Collection<Fluid> wanted) {
        Set<Fluid> kinds = new HashSet<>();
        for (BecNode n : reachable(start)) if (n instanceof BecInventory inv) kinds.addAll(inv.becContents().keySet());
        kinds.removeAll(wanted);
        int count = 0;
        for (Fluid f : kinds) if (stored(start, f) > 0) count++;
        return count;
    }
}
