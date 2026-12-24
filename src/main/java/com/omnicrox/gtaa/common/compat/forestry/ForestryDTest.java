package com.omnicrox.gtaa.common.compat.forestry;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ItemBusPartMachine;
import com.omnicrox.gtaa.common.debug.DTest;
import com.omnicrox.gtaa.common.debug.DTest.Scenario;
import forestry.api.apiculture.ForestryBeeSpecies;
import forestry.api.apiculture.genetics.BeeLifeStage;
import forestry.api.apiculture.genetics.IBee;
import forestry.api.apiculture.genetics.IBeeSpecies;
import forestry.api.core.IProduct;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/**
 * The Mega Apiary's part of GTAA_DTEST (see {@link DTest}). Expected outputs are worked out here from kubatech's / GTNH's
 * formulas written out again (not by calling the machine's own code), from Forestry's species data.
 */
public final class ForestryDTest {

    private ForestryDTest() {}

    public static void add(List<Scenario> list) {
        list.add(new Mega("mega_run", 0));
        list.add(new Mega("mega_swarmer", 1));
        list.add(new Mega("mega_iv_hatch", 2));
        list.add(new Mega("mega_no_flower", 3));
        list.add(new Mega("mega_off", 4));
        list.add(new Mega("mega_break", 5));
        list.add(new Mega("mega_reload", 6));
    }

    // ---------------- bees ----------------

    static IBeeSpecies forest() {
        return Bees.type().getSpecies(ForestryBeeSpecies.FOREST);
    }

    static ItemStack queen() {
        IBee b = forest().createIndividual();
        b.setMate(b.getGenome());
        return forest().createStack(b, BeeLifeStage.QUEEN);
    }

    /** GTNH getFinalChance, written out on its own: 2.8 x (100 c)^0.52 x (p + t)^0.52 x s^0.37 / 100 */
    static double chance(double c, double speed, double prod, double t) {
        return 2.8 * Math.pow(c * 100, 0.52) * Math.pow(prod + t, 0.52) * Math.pow(speed, 0.37) / 100;
    }

    /** per honeycomb kind: the summed effective chance x stack size of a forest x forest queen (secondary at half) */
    static Map<String, Double> perCycle(double prod, double t) {
        IBeeSpecies sp = forest();
        float speed = sp.createIndividual().getGenome().getActiveValue(forestry.api.genetics.alleles.BeeChromosomes.SPEED);
        Map<String, Double> m = new HashMap<>();
        for (IProduct p : sp.getProducts()) {
            ItemStack s = p.createStack();
            String id = BuiltInRegistries.ITEM.getKey(s.getItem()).toString();
            m.merge(id, chance(p.chance(), speed, prod, t) * s.getCount(), Double::sum);
            m.merge(id, chance(p.chance() / 2, speed, prod, t) * s.getCount(), Double::sum);
        }
        return m;
    }

    // ---------------- Mega Apiary ----------------

    /**
     * kubatech MTEMegaIndustrialApiary. Built with a LuV 2 A energy hatch (65,536 EU/t -> 2 bee slots, exact tier
     * log4(65536 / 8) = 6.5 (kubatech getVoltageTierExact)). Normal run (100 ticks, 2 x 32,440 EU/t): each comb line gains
     * finalChance(c, speed, 17.2, 6.5) x 6400 x boost x bees / 550, whole items come out; Royal Jelly up to 40 per bee
     * gives boost 1 + 2 x jelly / (40 x bees). Kinds: 0 normal runs (no jelly, then 80 jelly = x3), 1 swarmer (100 jelly ->
     * an ignoble princess in 1200 / 2 = 600 ticks at 32,760 EU/t), 2 an IV hatch (no slot), 3 no flower, 4 off mid-run,
     * 5 broken mid-run, 6 saved mid-run.
     */
    static final class Mega extends Scenario {

        private final int kind;
        private double perRun;
        private String comb;
        private long mark;
        private int markProgress;
        private BlockPos casing;
        private BlockState casingState;

        Mega(String name, int kind) {
            super(name);
            this.kind = kind;
        }

        @Override
        public boolean reloads() {
            return kind == 6;
        }

        @Override
        public void place(ServerLevel level) {
            pos = DTest.place(level, ForestryPorts.MEGA_APIARY, 0, new BlockPos(43000 + 60 * kind, 100, 0),
                    kind == 2 ? GTValues.IV : GTValues.LuV);
        }

        MegaApiaryMachine m(ServerLevel level) {
            return MetaMachine.getMachine(level, pos) instanceof MegaApiaryMachine a ? a : null;
        }

        @SuppressWarnings("unchecked")
        private void flowers(MegaApiaryMachine m, boolean on) {
            for (BlockPos p : new ArrayList<>((List<BlockPos>) DTest.get(m, "flowerSpots")))
                m.getLevel().setBlock(p, on ? Blocks.POPPY.defaultBlockState() : Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        }

        @Override
        public void tick(ServerLevel level, int s) {
            MegaApiaryMachine m = m(level);
            if (s == 0) {
                if (!DTest.check(name + " forms", m != null && m.isFormed(), "controller {}", pos)) return;
                DTest.screen(level, m, name);
                flowers(m, kind != 3);
                for (BlockPos p : BlockPos.betweenClosed(pos.offset(-15, -16, -15), pos.offset(15, 2, 15)))
                    if (level.getBlockState(p).getBlock() == GTBlocks.CASING_BRONZE_BRICKS.get() && MetaMachine.getMachine(level, p) == null) {
                        casing = p.immutable();
                        casingState = level.getBlockState(p);
                        break;
                    }
                m.setModes(0, kind == 1 ? 1 : 0);
                DTest.give(m, queen().copyWithCount(kind == 1 ? 1 : 2));
                var per = perCycle(MegaApiaryMachine.MAX_PRODUCTION_FROM_UPGRADES, Math.log(65536d / 8) / Math.log(4));   // kubatech getVoltageTierExact
                comb = per.keySet().iterator().next();
                perRun = per.get(comb) * 6400 * 2 / 550;
                return;
            }
            if (m == null) return;
            DTest.power(m);
            var rl = m.getRecipeLogic();
            if (s == 40) {
                int want = kind == 2 ? 0 : kind == 1 ? 1 : 2;
                DTest.check(name + " takes the queens in", m.beeCount() == want, "{} bees (expected {}): {}", m.beeCount(), want, m.summary());
                if (kind == 2) {
                    DTest.check(name + " refuses below LuV", m.maxSlots() == 0 && DTest.items(m, IO.IN).values().stream().mapToLong(Long::longValue).sum() == 2,
                            "slots {} queens left in the bus {}", m.maxSlots(), DTest.items(m, IO.IN));
                    return;
                }
                m.setModes(2, kind == 1 ? 1 : 0);
                if (kind == 1) DTest.give(m, Bees.royalJelly(100));
                rl.markLastRecipeDirty();
            }
            if (s < 41) return;
            long combs = DTest.items(m, IO.OUT).getOrDefault(comb, 0L);
            if (kind == 0) {
                if (s == 60) {
                    var last = rl.getLastRecipe();
                    DTest.check(name + " cheapest run EU", last != null && last.getInputEUt().getTotalEU() == (long) (GTValues.V[GTValues.LuV] * 0.99) * 2,
                            "{} EU/t (expected 2 x {})", last == null ? -1 : last.getInputEUt().getTotalEU(), (long) (GTValues.V[GTValues.LuV] * 0.99));
                }
                if (s == 150) {
                    DTest.check(name + " cheapest run combs", Math.abs(combs - Math.floor(perRun)) <= 1, "{} {} after 1 run (expected {})",
                            combs, comb, Math.floor(perRun));
                    DTest.give(m, Bees.royalJelly(80));   // run 2 (no jelly) is under way; run 3 takes the 80 = x3
                }
                if (s == 360) {
                    long jelly = DTest.items(m, IO.IN).getOrDefault("forestry:royal_jelly", 0L);
                    double want = Math.floor(perRun * 5);   // runs 1 + 2 + 3 x 3, fractions carried
                    DTest.check(name + " hardest: Royal Jelly x3 run", Math.abs(combs - want) <= 1 && jelly == 0,
                            "{} combs after 3 runs (expected {}), jelly left {}", combs, want, jelly);
                }
            }
            if (kind == 1) {
                if (s == 45) {
                    DTest.check(name + " swarmer run", rl.isWorking() && rl.getMaxProgress() == 600 && rl.getLastRecipe() != null
                            && rl.getLastRecipe().getInputEUt().getTotalEU() == (GTValues.V[GTValues.IV] - 2) * 4,
                            "working {} {} ticks at {} EU/t (expected 600 at {})", rl.isWorking(), rl.getMaxProgress(),
                            rl.getLastRecipe() == null ? -1 : rl.getLastRecipe().getInputEUt().getTotalEU(), (GTValues.V[GTValues.IV] - 2) * 4);
                    DTest.setProgress(rl, 590);
                }
                if (s == 70) {
                    long princesses = 0;
                    for (ItemBusPartMachine b : DTest.buses(m, IO.OUT))
                        for (int i = 0; i < b.getInventory().getSlots(); i++)
                            if (Bees.isPrincess(b.getInventory().getStackInSlot(i))) princesses += b.getInventory().getStackInSlot(i).getCount();
                    DTest.check(name + " swarmer output", princesses == 1 && m.beeCount() == 1
                            && DTest.items(m, IO.IN).getOrDefault("forestry:royal_jelly", 0L) == 0,
                            "{} princess, {} queen kept, inputs {}", princesses, m.beeCount(), DTest.items(m, IO.IN));
                }
            }
            if (kind == 3 && s == 150)
                DTest.check(name + " refuses without flowers", combs == 0 && !rl.isWorking() && !m.summary().contains("missing []"),
                        "combs {} working {} {}", combs, rl.isWorking(), m.summary());
            if (kind == 4) {
                // GTCEu: switched off mid-run = the run in hand finishes (its inputs are paid), no new one starts
                if (s == 90) m.setWorkingEnabled(false);
                if (s == 150) {
                    mark = combs;
                    DTest.check(name + " switched off: the run in hand finishes", Math.abs(combs - Math.floor(perRun)) <= 1 && !rl.isWorking(),
                            "{} combs (expected {}) working {}", combs, Math.floor(perRun), rl.isWorking());
                }
                if (s == 290) {
                    DTest.check(name + " switched off: no new run", combs == mark && !rl.isWorking(), "combs {} -> {} working {}", mark, combs, rl.isWorking());
                    m.setWorkingEnabled(true);
                }
                if (s == 420) DTest.check(name + " runs again when switched on", combs > mark, "combs {} -> {}", mark, combs);
            }
            if (kind == 5) {
                if (s == 90) {
                    mark = combs;
                    DTest.check(name + " mid-run", rl.isWorking() && rl.getProgress() > 0, "progress {}", rl.getProgress());
                    level.setBlock(casing, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                }
                if (s == 290) {
                    DTest.check(name + " broken mid-run: nothing for free", !m.isFormed() && combs == mark && m.beeCount() == 2,
                            "formed {} combs {} -> {} bees {}", m.isFormed(), mark, combs, m.beeCount());
                    level.setBlock(casing, casingState, Block.UPDATE_ALL);
                }
                if (s == 600) DTest.check(name + " runs again when rebuilt", m.isFormed() && combs > mark, "formed {} combs {} -> {}", m.isFormed(), mark, combs);
            }
            if (kind == 6 && s == 1400) DTest.log("{}: {}", name, m.summary());
        }

        @Override
        public void save(Properties p) {
            MegaApiaryMachine m = m(DTest.level());
            var rl = m.getRecipeLogic();
            DTest.check(name + " mid-run when saved", rl.isWorking() && rl.getProgress() > 0, "progress {}", rl.getProgress());
            p.setProperty(key("progress"), Integer.toString(rl.getProgress()));
            p.setProperty(key("combs"), Long.toString(DTest.items(m, IO.OUT).getOrDefault(comb, 0L)));
            p.setProperty(key("comb"), comb);
            p.setProperty(key("bees"), Integer.toString(m.beeCount()));
            p.setProperty(key("expected"), Double.toString(perRun));
            p.setProperty(key("mode"), m.modeName());
        }

        @Override
        public void reload(ServerLevel level, int s, Properties p) {
            if (s == 510) {
                long queens = 0;
                for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(pos).inflate(3)))
                    if (Bees.isQueen(e.getItem())) queens += e.getItem().getCount();
                DTest.check(name + " controller broken: the queens come out", queens == 2, "{} queens dropped", queens);
            }
            MegaApiaryMachine m = m(level);
            if (m == null) {
                if (s == 2) DTest.check(name + " still there after the reload", false, "no controller at {}", pos);
                return;
            }
            DTest.power(m);
            comb = p.getProperty(key("comb"));
            if (s == 2) {
                int saved = Integer.parseInt(p.getProperty(key("progress")));
                DTest.check(name + " keeps its run", m.getRecipeLogic().isWorking() && m.getRecipeLogic().getProgress() >= saved - 1
                        && m.getRecipeLogic().getProgress() <= saved + 5, "progress {} (saved {})", m.getRecipeLogic().getProgress(), saved);
                DTest.check(name + " keeps its bees and mode", Integer.toString(m.beeCount()).equals(p.getProperty(key("bees")))
                        && m.modeName().equals(p.getProperty(key("mode"))), "{} bees, mode {} (saved {} / {})", m.beeCount(), m.modeName(),
                        p.getProperty(key("bees")), p.getProperty(key("mode")));
            }
            if (s == 400) {
                long before = Long.parseLong(p.getProperty(key("combs"))), now = DTest.items(m, IO.OUT).getOrDefault(comb, 0L);
                double per = Double.parseDouble(p.getProperty(key("expected")));
                DTest.check(name + " runs on after the reload", now - before >= Math.floor(per) * 3 - 1, "{} combs in 400 ticks (about {} per run)",
                        now - before, per);
            }
            if (s == 500) {
                // the controller broken: the bees come out with it
                level.destroyBlock(pos, false);
            }
        }
    }
}
