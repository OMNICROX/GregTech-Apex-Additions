package com.omnicrox.gtaa.common.bottledchaos;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Turns a plan into energy and time using the machines packaged in the installed modules: each step runs on the best
 * module that can run it, with that machine's own parallels, bonuses and overclocks, times the module's stacking speed.
 * After Twist Space Technology's {@code BottledChaosRecipeProcessor} and {@code BottledChaosOverclock} (GPL-3.0; Nxer and
 * contributors). The group pays the whole job's energy up front and the job takes the sum of its steps' times.
 */
public final class RouteProcessor {

    /**
     * @param energy   EU for the whole job
     * @param ticks    how long it takes
     * @param blocked  why a step cannot run (null when the job is fine)
     * @param stageTicks time per step
     */
    public record Work(long energy, long ticks, @Nullable String blocked, long[] stageTicks) {
        public boolean ok() { return blocked == null; }
    }

    private record StageWork(double energyPerRun, double ticksPerBatch, long parallel, long speed) {}

    private RouteProcessor() {}

    public static Work work(RouteCatalog.Chain chain, ChainPlanner.Plan plan, List<ItemStack> modules, SupportedMachines.Host host) {
        int n = chain.stages().size();
        long[] stageTicks = new long[n];
        double energy = 0;
        long ticks = 0;
        for (int i = 0; i < n; i++) {
            long runs = plan.runs()[i];
            if (runs == 0) continue;
            RouteCatalog.Stage stage = chain.stages().get(i);
            StageWork best = null;
            String reason = "no installed structure module runs " + stage.pool().registryName;
            for (ItemStack module : modules) {
                Object r = evaluate(stage, module, host);
                if (r instanceof String s) { reason = s; continue; }
                StageWork w = (StageWork) r;
                if (w == null) continue;
                if (best == null || time(w, runs) < time(best, runs)) best = w;
            }
            if (best == null) return new Work(0, 0, reason, stageTicks);
            stageTicks[i] = time(best, runs);
            ticks = Math.addExact(ticks, stageTicks[i]);
            energy += best.energyPerRun() * runs;
        }
        return new Work((long) Math.ceil(energy), ticks, null, stageTicks);
    }

    private static long time(StageWork w, long runs) {
        long batches = (runs + w.parallel() - 1) / w.parallel();
        return Math.max(1, (long) Math.ceil(batches * w.ticksPerBatch() / w.speed()));
    }

    /** a StageWork, a String saying why this module cannot do the step, or null if the module is for another machine */
    @Nullable
    private static Object evaluate(RouteCatalog.Stage stage, ItemStack module, SupportedMachines.Host host) {
        GTRecipeType pool = stage.pool();
        MachineProfile p = SupportedMachines.evaluate(module, host, pool, stage.tier());
        if (p == null) return null;
        if (stage.tier() > host.voltageTier()) return "the controller's voltage (" + GTValues.VN[host.voltageTier()] + ") is below the recipe's (" + GTValues.VN[stage.tier()] + ")";
        if (p.maximumRecipeTier() >= 0 && stage.tier() > p.maximumRecipeTier())
            return "the packaged machine runs recipes up to " + GTValues.VN[p.maximumRecipeTier()] + ", this step is " + GTValues.VN[stage.tier()];
        if (stage.blastTemperature() > 0 && p.heat() < stage.blastTemperature())
            return "the packaged coils reach " + p.heat() + " K, this step needs " + stage.blastTemperature() + " K";
        double eut = stage.eut() * p.euMultiplier();
        double duration = stage.duration() * p.timeMultiplier();
        long spareHeat = stage.blastTemperature() > 0 ? p.heat() - stage.blastTemperature() : 0;
        if (p.heatDiscount() < 1 && spareHeat > 0) eut *= Math.pow(p.heatDiscount(), spareHeat / 900);
        int overclocks = Math.max(0, host.voltageTier() - stage.tier());
        if (p.maximumOverclocks() >= 0) overclocks = Math.min(overclocks, p.maximumOverclocks());
        long perfectFromHeat = p.heatPerfectOverclock() ? spareHeat / 1800 : 0;
        for (int o = 0; o < overclocks && duration > 1; o++) {
            eut *= 4;
            duration /= o < perfectFromHeat ? 4 : p.overclockDivisor();
        }
        duration = Math.max(1, duration);
        long speed = Math.max(1, com.omnicrox.gtaa.common.item.BottledChaosMachineModuleItem.quantitySpeed(module));
        return new StageWork(eut * duration, duration, Math.max(1, p.parallel()), speed);
    }
}
