package com.omnicrox.gtaa.common.bottledchaos;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.block.ICoilType;
import com.gregtechceu.gtceu.api.item.MetaMachineItem;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.omnicrox.gtaa.common.item.BottledChaosMachineModuleItem;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/**
 * How each multiblock of this pack performs once it is packaged into a Bottled Chaos module: the counterpart of Twist Space
 * Technology's {@code BottledChaosSupportedMachine} and {@code BottledChaosMachineParameters} (GPL-3.0; Nxer and
 * contributors), written for the machines that exist here. Each rule restates what the real machine does (its GTCEu
 * recipe modifier or its GTAA definition), so a packaged machine is no better and no worse than the built one.
 * <p>
 * A machine with no rule of its own gets {@link #GENERIC}: one recipe at a time, normal overclocks, parallels only from a
 * packaged Parallel Hatch. That is right for GCYM's large machines and a safe floor for machines whose own rules have
 * not been written down here yet ({@link #hasOwnRule} tells them apart).
 */
public final class SupportedMachines {

    /** what was paid for the module beyond the bare structure */
    public record Upgrades(@Nullable ICoilType coil, int glassTier, long hatchParallels) {
        public int coilTier() { return coil == null ? -1 : coil.getTier(); }
    }

    /**
     * @param voltageTier tier of the Bottled Chaos controller's input voltage ("T" in the original's tooltips)
     * @param powerTier   tier of the power it has available ("P")
     */
    public record Host(int voltageTier, int powerTier) {}

    public interface Rule {
        /** null: this packaged machine cannot run that recipe type */
        @Nullable
        MachineProfile evaluate(StructureCatalog.Structure structure, Upgrades u, Host host, GTRecipeType pool, int recipeTier);
    }

    private static final Map<String, Rule> RULES = new HashMap<>();

    public static final Rule GENERIC = (s, u, h, pool, tier) -> base(s, u).parallel(Math.max(1, u.hatchParallels())).build();

    private static MachineProfile.Builder base(StructureCatalog.Structure s, Upgrades u) {
        return MachineProfile.builder().glass(u.glassTier()).heat(s.heat());
    }

    private static void rule(Rule rule, String... ids) {
        for (String id : ids) RULES.put(id, rule);
    }

    static {
        // --- GTCEu: GTRecipeModifiers.ebfOverclock (heat = coil + 100 K per tier above MV, 0.95x EU per 900 K spare,
        //     a perfect overclock per 1800 K spare). The mega furnace and the alloy smelter also take a Parallel Hatch.
        rule((s, u, h, pool, tier) -> u.coil() == null ? null
                        : base(s, u).heat(s.heat() + 100L * Math.max(0, h.voltageTier() - GTValues.MV)).coilHeatRules().build(),
                "gtceu:electric_blast_furnace");
        rule((s, u, h, pool, tier) -> u.coil() == null ? null
                        : base(s, u).heat(s.heat() + 100L * Math.max(0, h.voltageTier() - GTValues.MV)).coilHeatRules()
                                .parallel(Math.max(1, u.hatchParallels())).build(),
                "gtceu:mega_blast_furnace", "gtceu:alloy_blast_smelter");
        // perfect overclocks
        rule((s, u, h, pool, tier) -> base(s, u).perfect().build(), "gtceu:large_chemical_reactor");
        // GTRecipeModifiers.crackerOverclock: EU x (1 - 0.1 per coil tier)
        rule((s, u, h, pool, tier) -> u.coil() == null ? null : base(s, u).eu(1 - 0.1 * u.coilTier()).build(), "gtceu:cracker");
        // GTRecipeModifiers.pyrolyseOvenOverclock: cupronickel is a third slower, then 2 / (coil tier + 1)
        rule((s, u, h, pool, tier) -> u.coil() == null ? null
                : base(s, u).time(u.coilTier() == 0 ? 4d / 3 : 2d / (u.coilTier() + 1)).build(), "gtceu:pyrolyse_oven");
        // GTRecipeModifiers.multiSmelterParallel: 32 per coil level, 4 EU/t per item divided by the coil's discount
        rule((s, u, h, pool, tier) -> u.coil() == null ? null
                : base(s, u).parallel(32L * u.coil().getLevel()).eu(1d / Math.max(1, u.coil().getEnergyDiscount())).build(), "gtceu:multi_smelter");
        // fusion: each reactor runs recipes up to its own tier, doubles power and speed per overclock, and has as many
        // overclocks as its tier is above the recipe
        fusion("gtceu:luv_fusion_reactor", GTValues.LuV);
        fusion("gtceu:zpm_fusion_reactor", GTValues.ZPM);
        fusion("gtceu:uv_fusion_reactor", GTValues.UV);
        fusion("gtapexadditions:uhv_fusion_reactor", GTValues.UHV);
        fusion("gtapexadditions:uev_fusion_reactor", GTValues.UEV);
        // machines that take no Parallel Hatch in the world: one recipe, normal overclocks
        rule((s, u, h, pool, tier) -> base(s, u).build(), "gtceu:vacuum_freezer", "gtceu:distillation_tower",
                "gtceu:implosion_compressor", "gtceu:assembly_line");
        // GCYM's large machines and the mega freezer: a Parallel Hatch, normal overclocks
        rule(GENERIC, "gtceu:mega_vacuum_freezer", "gtceu:large_arc_smelter", "gtceu:large_assembler", "gtceu:large_autoclave",
                "gtceu:large_brewer", "gtceu:large_centrifuge", "gtceu:large_chemical_bath", "gtceu:large_circuit_assembler",
                "gtceu:large_cutter", "gtceu:large_distillery", "gtceu:large_electrolyzer", "gtceu:large_electromagnet",
                "gtceu:large_engraving_laser", "gtceu:large_extractor", "gtceu:large_extruder", "gtceu:large_maceration_tower",
                "gtceu:large_material_press", "gtceu:large_mixer", "gtceu:large_packer", "gtceu:large_sifting_funnel",
                "gtceu:large_solidifier", "gtceu:large_wiremill");

        // --- GTAA's own ports: the numbers of their definitions (ApexModifiers.parallel(max, speed, eu))
        // Industrial Rock Breaker: 8 parallels per voltage tier, three times as fast
        rule((s, u, h, pool, tier) -> base(s, u).set(8L * Math.max(1, h.voltageTier()), 1, 1d / 3).build(), "gtapexadditions:industrial_rock_breaker");
        // Nether Interface: 64 parallels
        rule((s, u, h, pool, tier) -> base(s, u).parallel(64).build(), "gtapexadditions:nether_interface");
        // Eden Garden: 64 parallels per voltage tier, a hundred times as fast
        rule((s, u, h, pool, tier) -> base(s, u).set(64L * Math.max(1, h.voltageTier()), 1, 0.01).build(), "gtapexadditions:eden_garden");
    }

    private static void fusion(String id, int reactorTier) {
        rule((s, u, h, pool, tier) -> tier > reactorTier ? null
                : base(s, u).maxTier(reactorTier).maxOverclocks(Math.max(0, reactorTier - tier)).build(), id);
    }

    private SupportedMachines() {}

    public static boolean hasOwnRule(String machineKey) { return RULES.containsKey(machineKey); }

    public static Rule ruleFor(String machineKey) { return RULES.getOrDefault(machineKey, GENERIC); }

    /** the parallels a packaged Parallel Hatch gives: 4 at IV, four times more per tier (0 if the item is not one) */
    public static long hatchParallels(ItemStack stack) {
        if (!(stack.getItem() instanceof MetaMachineItem item)) return 0;
        var def = item.getDefinition();
        if (def instanceof MultiblockMachineDefinition || !def.getId().getPath().contains("parallel_hatch")) return 0;
        int tier = def.getTier();
        return tier < GTValues.IV ? 0 : 1L << (2 * Math.min(30, tier - GTValues.EV));
    }

    public static Upgrades upgrades(StructureCatalog.Structure structure, ItemStack module) {
        long hatch = 0;
        for (ItemStack m : BottledChaosMachineModuleItem.materials(module)) hatch = Math.max(hatch, hatchParallels(m));
        return new Upgrades(structure.coil(), structure.glassTier(), hatch);
    }

    /**
     * What one machine of a packed module does for a recipe of that type and voltage tier; null when the module is
     * blank, its machine or configuration no longer exists, or the machine does not run that recipe type.
     */
    @Nullable
    public static MachineProfile evaluate(ItemStack module, Host host, GTRecipeType pool, int recipeTier) {
        if (!BottledChaosMachineModuleItem.isPacked(module)) return null;
        String key = BottledChaosMachineModuleItem.machineKey(module);
        MultiblockMachineDefinition def = StructureCatalog.machine(key);
        if (def == null) return null;
        StructureCatalog.Structure structure = StructureCatalog.profile(def, BottledChaosMachineModuleItem.profile(module));
        if (structure == null) return null;
        boolean runs = false;
        for (GTRecipeType t : def.getRecipeTypes()) if (t == pool) { runs = true; break; }
        if (!runs) return null;
        return ruleFor(key).evaluate(structure, upgrades(structure, module), host, pool, recipeTier);
    }
}
