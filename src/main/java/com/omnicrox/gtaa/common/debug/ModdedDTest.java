package com.omnicrox.gtaa.common.debug;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.item.IntCircuitBehaviour;
import com.omnicrox.gtaa.common.compat.BloodMagicRecipes;
import com.omnicrox.gtaa.common.data.GTAAModdedMachines;
import com.omnicrox.gtaa.common.machine.multiblock.c3.BloodSoulSacrificialArrayMachine;
import com.omnicrox.gtaa.common.machine.multiblock.tst.ElvenWorkshopMachine;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.UUID;

/** the Elven Workshop's and the Blood Soul Sacrificial Array's part of GTAA_DTEST (see {@link DTest}) */
final class ModdedDTest {

    private ModdedDTest() {}

    private static ItemStack mod(String id, int n) {
        return new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation(id)), n);
    }

    /**
     * EV hatch: 3 Terrasteel (500,000 mana each) with mana for 2, then the mana for the third, then a rune of Lust (its two
     * runes stay in the bus).
     */
    static final class Elven extends DTest.Scenario {

        private static final String TERRA = "botania:terrasteel_ingot";

        Elven() {
            super("elven_workshop");
        }

        @Override
        public void place(ServerLevel level) {
            pos = DTest.place(level, GTAAModdedMachines.ELVEN_WORKSHOP, 0, new BlockPos(46000, 100, 0), GTValues.IV);
        }

        @Override
        public void tick(ServerLevel level, int s) {
            ElvenWorkshopMachine m = MetaMachine.getMachine(level, pos) instanceof ElvenWorkshopMachine e ? e : null;
            if (s == 0) {
                if (!DTest.check(name + " forms", m != null && m.isFormed(), "controller {}", pos)) {
                    DTest.log("  why: {}", m == null || m.getMultiblockState().error == null ? "-" : m.getMultiblockState().error.getErrorInfo().getString());
                    return;
                }
                DTest.screen(level, m, name);
                m.setActiveRecipeType(1);
                DTest.give(m, IntCircuitBehaviour.stack(1));
                for (String in : new String[] { "manasteel_ingot", "mana_diamond", "mana_pearl" }) DTest.give(m, mod("botania:" + in, 3));
                DTest.set(m, "storedMana", 1_000_000L);
                m.getRecipeLogic().markLastRecipeDirty();
                return;
            }
            if (m == null || !m.isFormed()) return;
            DTest.power(m);
            long mana = (long) DTest.get(m, "storedMana"), terra = DTest.items(m, IO.OUT).getOrDefault(TERRA, 0L);
            if (s == 200) {
                DTest.check(name + " stops when the mana is gone", terra == 2 && mana == 0 && !m.getRecipeLogic().isWorking(),
                        "{} terrasteel (expected 2), {} mana left, working {}", terra, mana, m.getRecipeLogic().isWorking());
                DTest.set(m, "storedMana", 500_000L);
                m.getRecipeLogic().markLastRecipeDirty();
                m.getRecipeLogic().updateTickSubscription();
            }
            if (s == 300) {
                DTest.check(name + " goes on when mana comes back", terra == 3 && mana == 0, "{} terrasteel (expected 3), {} mana left", terra, mana);
                m.setActiveRecipeType(0);
                DTest.give(m, mod("botania:rune_air", 1));
                DTest.give(m, mod("botania:rune_summer", 1));
                DTest.give(m, mod("botania:livingrock", 4));
                DTest.give(m, mod("botania:mana_diamond", 4));
                DTest.give(m, ChemicalHelper.get(TagPrefix.plate, GTMaterials.Titanium, 2));
                DTest.set(m, "storedMana", 30_000L);
                m.getRecipeLogic().markLastRecipeDirty();
                m.getRecipeLogic().updateTickSubscription();
            }
            if (s == 600) {
                var in = DTest.items(m, IO.IN);
                long lust = DTest.items(m, IO.OUT).getOrDefault("botania:rune_lust", 0L);
                DTest.check(name + " engraves a rune and keeps the two it needs", lust == 3 && in.getOrDefault("botania:rune_air", 0L) == 1
                        && in.getOrDefault("botania:rune_summer", 0L) == 1 && !in.containsKey("botania:livingrock"), "{} lust, bus {}", lust, in);
            }
        }
    }

    /** kinds: 0 a Blood Altar recipe without and with LP, 1 a meteor, 2 an Alchemy Table recipe, 3 broken mid-run and rebuilt */
    static final class Array extends DTest.Scenario {

        private static final int LP = 1_000_000;
        private final int kind;
        private BloodMagicRecipes.Entry entry;
        private UUID owner;
        private BlockPos casing;
        private BlockState casingState;
        private int before;

        Array(int kind) {
            super("blood_array_" + new String[] { "altar", "meteor", "table", "break" }[kind]);
            this.kind = kind;
        }

        @Override
        public void place(ServerLevel level) {
            pos = DTest.place(level, GTAAModdedMachines.BLOOD_SOUL_SACRIFICIAL_ARRAY, 0, new BlockPos(47000 + 80 * kind, 100, 0), GTValues.UV);
        }

        private long made(BloodSoulSacrificialArrayMachine m) {
            return DTest.items(m, IO.OUT).values().stream().mapToLong(Long::longValue).sum();
        }

        private long expected() {
            return entry.outputs().stream().mapToLong(ItemStack::getCount).sum();
        }

        @Override
        public void tick(ServerLevel level, int s) {
            BloodSoulSacrificialArrayMachine m = MetaMachine.getMachine(level, pos) instanceof BloodSoulSacrificialArrayMachine b ? b : null;
            if (s == 0) {
                if (!DTest.check(name + " forms", m != null && m.isFormed(), "controller {}", pos)) {
                    DTest.log("  why: {}", m == null || m.getMultiblockState().error == null ? "-" : m.getMultiblockState().error.getErrorInfo().getString());
                    return;
                }
                DTest.screen(level, m, name);
                owner = new UUID(0, 0xB100D0 + kind);
                m.setOwnerUUID(owner);
                m.setActiveRecipeType(kind == 3 ? 0 : kind);
                var all = BloodMagicRecipes.of(level, m.mode());
                // a recipe of a mod that is not here asks for an empty tag, shown as a barrier
                entry = all.stream().filter(e -> e.circuit() == 0 && e.lp() > 0 && e.lp() < LP
                        && e.inputs().stream().noneMatch(i -> i.getItems()[0].is(Items.BARRIER))).findFirst().orElseThrow();
                DTest.log("{}: {} recipes, runs {} for {} LP -> {}", name, all.size(), entry.id(), entry.lp(), entry.outputs());
                for (var p : BlockPos.betweenClosed(pos.offset(-40, -40, -40), pos.offset(40, 40, 40)))
                    if (level.getBlockState(p).is(Blocks.DIAMOND_BLOCK)) {
                        casing = p.immutable();
                        casingState = level.getBlockState(p);
                        break;
                    }
                BloodMagicRecipes.debugSetEssence(owner, 0);
                for (int k = 0; k < entry.inputs().size(); k++)
                    DTest.give(m, entry.inputs().get(k).getItems()[0].copyWithCount(entry.counts().get(k)));
                m.getRecipeLogic().markLastRecipeDirty();
                return;
            }
            if (m == null || entry == null) return;
            int lp = BloodMagicRecipes.essence(owner);
            if (s == 60) {
                DTest.check(name + " refuses without LP", !m.getRecipeLogic().isWorking() && made(m) == 0, "working {} made {}", m.getRecipeLogic().isWorking(), made(m));
                BloodMagicRecipes.debugSetEssence(owner, LP);
            }
            if (s == 150) {
                before = m.getRecipeLogic().getProgress();
                DTest.check(name + " starts once the network has LP, and pays it once", m.getRecipeLogic().isWorking() && lp == LP - entry.lp(),
                        "working {} at {}/{}, network {} (expected {})", m.getRecipeLogic().isWorking(), before, m.getRecipeLogic().getMaxProgress(), lp, LP - entry.lp());
                if (kind == 3) level.setBlock(casing, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                else DTest.setProgress(m.getRecipeLogic(), Math.max(before, m.getRecipeLogic().getMaxProgress() - 5));
            }
            if (kind < 3 && s == 200)
                DTest.check(name + " gives the recipe's items", made(m) == expected() && !m.getRecipeLogic().isWorking() && lp == LP - entry.lp(),
                        "{} items (expected {}), network {}", made(m), expected(), lp);
            if (kind == 3 && s == 350) {
                DTest.check(name + " gives nothing while broken", !m.isFormed() && made(m) == 0, "formed {} made {}", m.isFormed(), made(m));
                level.setBlock(casing, casingState, Block.UPDATE_ALL);
            }
            if (kind == 3 && s == 700)
                DTest.check(name + " rebuilt: forms again, no second payment", m.isFormed() && lp == LP - entry.lp(), "formed {} made {} network {}", m.isFormed(), made(m), lp);
        }
    }
}
