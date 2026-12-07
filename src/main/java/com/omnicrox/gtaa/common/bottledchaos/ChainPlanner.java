package com.omnicrox.gtaa.common.bottledchaos;

import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Whole-number, demand-driven planning of one recipe chain: "to run the last step N times I need these inputs; what
 * the stock does not hold, an earlier step makes; what that step needs, ...". It only does arithmetic on a copy of the
 * stock; nothing real is touched. After Twist Space Technology's {@code BottledChaosChainPlanner} (GPL-3.0; Nxer and
 * contributors), without its alternative suppliers and automatic recycling of byproducts.
 */
public final class ChainPlanner {

    /**
     * @param rounds   how many times the last step runs (0: nothing can be made)
     * @param runs     how often each step runs
     * @param consumed what leaves the stock
     * @param produced what is new in the stock afterwards: products, byproducts and left-over intermediates
     * @param missing  when rounds is 0 (or lower than asked): the material that ran out first
     */
    public record Plan(long rounds, long[] runs, Map<Object, Long> consumed, Map<Object, Long> produced, @Nullable Object missing) {}

    private final List<RouteCatalog.Stage> stages;
    private Map<Object, Long> stock;
    private long[] runs;
    private Object missing;

    private ChainPlanner(List<RouteCatalog.Stage> stages) { this.stages = stages; }

    /** the largest number of rounds, up to wanted, that the stock allows */
    public static Plan plan(RouteCatalog.Chain chain, Map<Object, Long> available, long wanted) {
        ChainPlanner p = new ChainPlanner(chain.stages());
        if (wanted <= 0 || chain.stages().isEmpty()) return new Plan(0, new long[chain.stages().size()], Map.of(), Map.of(), null);
        Object firstMissing = null;
        long low = 0, high = wanted;
        Plan best = null;
        // feasibility is monotone in the number of rounds: binary search, every attempt on a fresh copy
        while (low < high) {
            long mid = low + (high - low + 1) / 2;
            Plan attempt = p.attempt(available, mid);
            if (attempt != null) { low = mid; best = attempt; }
            else { high = mid - 1; if (firstMissing == null || mid == 1) firstMissing = p.missing; }
        }
        if (best == null) {
            if (low == 0) { p.attempt(available, 1); firstMissing = p.missing; }
            return new Plan(0, new long[chain.stages().size()], Map.of(), Map.of(), firstMissing);
        }
        return low < wanted ? new Plan(best.rounds(), best.runs(), best.consumed(), best.produced(), firstMissing) : best;
    }

    @Nullable
    private Plan attempt(Map<Object, Long> available, long rounds) {
        stock = new LinkedHashMap<>(available);
        runs = new long[stages.size()];
        missing = null;
        if (!execute(stages.size() - 1, rounds, 0)) return null;
        Map<Object, Long> consumed = new LinkedHashMap<>(), produced = new LinkedHashMap<>();
        for (var e : available.entrySet()) {
            long now = stock.getOrDefault(e.getKey(), 0L);
            if (now < e.getValue()) consumed.put(e.getKey(), e.getValue() - now);
        }
        for (var e : stock.entrySet()) {
            long before = available.getOrDefault(e.getKey(), 0L);
            if (e.getValue() > before) produced.put(e.getKey(), e.getValue() - before);
        }
        return new Plan(rounds, runs.clone(), consumed, produced, null);
    }

    private boolean execute(int index, long count, int depth) {
        if (count <= 0) return true;
        if (depth > stages.size() + 2) return false;   // a loop in the chain
        RouteCatalog.Stage stage = stages.get(index);
        for (var e : stage.catalysts().entrySet())
            if (!supply(index, e.getKey(), e.getValue(), depth)) return false;
        for (var e : stage.inputs().entrySet()) {
            long needed = Math.multiplyExact(e.getValue(), count);
            if (!supply(index, e.getKey(), needed, depth)) return false;
            stock.merge(e.getKey(), -needed, Long::sum);
        }
        for (var e : stage.outputs().entrySet()) stock.merge(e.getKey(), Math.multiplyExact(e.getValue(), count), Long::sum);
        runs[index] = Math.addExact(runs[index], count);
        return true;
    }

    /** makes sure the stock holds at least needed of key, running an earlier step that makes it if it must */
    private boolean supply(int consumer, Object key, long needed, int depth) {
        long have = stock.getOrDefault(key, 0L);
        if (have >= needed) return true;
        for (int s = consumer - 1; s >= 0; s--) {
            Long per = stages.get(s).outputs().get(key);
            if (per == null || per <= 0) continue;
            long shortBy = needed - have;
            long times = (shortBy + per - 1) / per;
            if (!execute(s, times, depth + 1)) return false;
            return stock.getOrDefault(key, 0L) >= needed;
        }
        if (missing == null) missing = key;
        return false;
    }
}
