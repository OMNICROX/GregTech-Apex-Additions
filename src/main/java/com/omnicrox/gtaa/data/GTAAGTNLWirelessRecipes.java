package com.omnicrox.gtaa.data;

import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.machines.GCYMMachines;
import com.gregtechceu.gtceu.common.data.machines.GTMultiMachines;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.common.data.GTAABlocks;
import com.omnicrox.gtaa.common.data.GTAAMachines;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.ASSEMBLY_LINE_RECIPES;
import static com.omnicrox.gtaa.common.data.GTAAGTNLWirelessMachines.*;
import static com.omnicrox.gtaa.data.GTAABecRecipes.fluid;
import static com.omnicrox.gtaa.data.GTAABecRecipes.modItem;
import static com.omnicrox.gtaa.data.GTAABecRecipes.p;

/**
 * Controllers of the GT-Not-Leisure endgame line, following GTNL's own assembly line recipes (AssemblingLineRecipes /
 * NHCoreRecipes): the same tier, time, part counts and fluids. GTNH-only parts are swapped for this pack's nearest
 * ones: GTNL's "Large" machines for GregTech CEu / GCYM's, GTNH casings for the casing the machine is built from,
 * HiC T5 for Gravi Stars, High Energy Flow Circuits for UHV circuits, superdense plates for dense ones where the pack
 * has none, and very large fluid amounts capped at 1,024,000 mB.
 * <p>Based on recipes from GT-Not-Leisure (HFstudio, LineBroke and contributors). This file is subject to the
 * additional terms in LICENSE-ADDITIONAL-TERMS.md.
 */
public final class GTAAGTNLWirelessRecipes {

    private GTAAGTNLWirelessRecipes() {}

    private static final int FLUID_CAP = 1_024_000;

    private record Circ(TagKey<Item> tag, int count) {}

    // ------------------------------------------------------------------ ingredient helpers

    private static ItemStack gt(String id, int n) {
        return modItem("gtceu:" + id, n, modItem("gtceu:gravi_star", n, ItemStack.EMPTY));
    }

    private static ItemStack m(MachineDefinition d, int n) {
        return d.asStack(n);
    }

    private static ItemStack b(ItemLike block, int n) {
        return new ItemStack(block, n);
    }

    private static Circ c(int tier, int n) {
        TagKey<Item> t = switch (tier) {
            case ZPM -> CustomTags.ZPM_CIRCUITS;
            case UV -> CustomTags.UV_CIRCUITS;
            case UHV -> CustomTags.UHV_CIRCUITS;
            case UEV -> CustomTags.UEV_CIRCUITS;
            default -> CustomTags.UIV_CIRCUITS;
        };
        return new Circ(t, n);
    }

    /** GTNL's HiC T5 */
    private static ItemStack hic(int n) {
        return gt("gravi_star", Math.max(1, n / 4));
    }

    /** NH High Energy Flow Circuits (64 each) */
    private static Circ flow(int stacks) {
        return c(UHV, 16 * stacks);
    }

    private static ItemStack lens(int n) {
        return modItem("gtna:laser_lens_special", n, p(lens, n, "gtceu:nether_star", "gtceu:diamond"));
    }

    private static ItemStack nanite(String mat, int n) {
        return modItem("gtna:" + mat + "_nanites", n, modItem("gtca:" + mat + "_nanites", n, gt("quantum_star", n)));
    }

    /** a superdense plate (gtna's where it exists, else 4 dense plates each, up to 64) */
    private static ItemStack superdense(String gtnaName, int n, String... materials) {
        return modItem("gtna:superdense_" + gtnaName + "_plate", n, p(plateDense, Math.min(64, n * 4), materials));
    }

    private static ItemStack hexWire(int tier, int n) {
        String mat = switch (tier) {
            case ZPM -> "gtceu:uranium_rhodium_dinaquadide";
            case UV -> "gtceu:enriched_naquadah_trinium_europium_duranide";
            default -> "gtceu:ruthenium_trinium_americium_neutronate";
        };
        if (tier >= UIV) return modItem("gtna:superconductor_uiv_hex_wire", n, p(wireGtHex, n, mat));
        return p(wireGtHex, n, mat);
    }

    private static FluidStack f(int amount, Material fallback, String... materials) {
        return fluid(Math.min(FLUID_CAP, amount), fallback, materials);
    }

    private static FluidStack plasma(int amount, Material fallback, String... materials) {
        amount = Math.min(FLUID_CAP, amount);
        for (String s : materials) {
            Material mat = GTCEuAPI.materialManager.getMaterial(s);
            if (mat == null || mat.isNull() || !mat.hasProperty(PropertyKey.FLUID)) continue;
            var fl = mat.getFluid(FluidStorageKeys.PLASMA);
            if (fl != null) return new FluidStack(fl, amount);
        }
        var fl = fallback.getFluid(FluidStorageKeys.PLASMA);
        return fl != null ? new FluidStack(fl, amount) : fallback.getFluid(amount);
    }

    private static FluidStack solder(int n) {
        return f(n, GTMaterials.SolderingAlloy, "gtna:mutated_living_solder");
    }

    private static FluidStack superSolder(int n) {
        return f(n, GTMaterials.SolderingAlloy, "gtna:super_mutated_living_solder", "gtna:mutated_living_solder");
    }

    private static FluidStack peek(int n) {
        return f(n, GTMaterials.Polybenzimidazole, "gtna:polyetheretherketone", "gtca:polyetheretherketone");
    }

    private static FluidStack lube(int n) {
        return f(n, GTMaterials.Lubricant);
    }

    private static FluidStack pikyonium(int n) {
        return f(n, GTMaterials.Neutronium, "gtca:pikyonium_64_y", "gtca:pikyonium", "gtna:pikyonium");
    }

    private static FluidStack coolant(int n) {
        return f(n, GTMaterials.PCBCoolant, "gtna:super_coolant", "gtca:super_coolant");
    }

    private static FluidStack uhvBase(int n) {
        return f(n, GTMaterials.RutheniumTriniumAmericiumNeutronate, "gtna:superconductor_uhv_base", "gtca:superconductor_uhv_base");
    }

    private static FluidStack pyrotheum(int n) {
        return f(n, GTMaterials.Blaze, "gtna:pyrotheum", "gtca:pyrotheum");
    }

    private static void r(MultiblockMachineDefinition out, int tier, int duration, Consumer<FinishedRecipe> provider,
                          Object[] items, FluidStack... fluids) {
        var builder = ASSEMBLY_LINE_RECIPES.recipeBuilder(GTAA.id("gtnl_wireless/" + out.getId().getPath()));
        List<Object> list = new ArrayList<>(List.of(items));
        for (Object o : list) {
            if (o instanceof ItemStack st) {
                if (!st.isEmpty()) builder.inputItems(st);
            } else if (o instanceof Circ ci) builder.inputItems(ci.tag(), ci.count());
        }
        for (FluidStack fl : fluids) if (!fl.isEmpty()) builder.inputFluids(fl);
        builder.outputItems(out.asStack()).duration(duration).EUt(VA[tier]).save(provider);
    }

    private static Object[] i(Object... items) {
        return items;
    }

    // ------------------------------------------------------------------ recipes

    public static void init(Consumer<FinishedRecipe> provider) {
        var iridium = GTAABlocks.ADVANCED_IRIDIUM_PLATED_CASING.get();
        var electrode = GTAABlocks.ELECTRODE_CASING.get();
        var shielded = GTAABlocks.SHIELDED_ACCELERATOR_CASING.get();

        r(MEGA_WIREMILL, UEV, 1600, provider, i(m(GCYMMachines.LARGE_WIREMILL, 64), m(GTMachines.WIREMILL[UHV], 8),
                gt("uhv_electric_motor", 32), hic(64), c(UEV, 16), gt("quantum_star", 4), lens(16), nanite("gold", 4),
                hexWire(UEV, 12), superdense("infinity", 4, "gtna:infinity", "gtceu:neutronium"),
                p(rodLong, 16, "gtna:infinity_catalyst", "gtceu:neutronium")),
                solder(32768), peek(32768), lube(102400), pikyonium(23040));

        r(ENGRAVING_LASER_PLANT, UEV, 1200, provider, i(p(lens, 16, "gtna:dilithium", "gtceu:nether_star"),
                m(GCYMMachines.LARGE_ENGRAVING_LASER, 64), m(GTMachines.LASER_ENGRAVER[UHV], 32), gt("fusion_casing_mk3", 64),
                b(GTAABlocks.COMPACT_FUSION_COIL_MK2.get(), 32), b(electrode, 64), gt("uhv_emitter", 16),
                gt("uhv_electric_pump", 16), gt("uhv_electric_piston", 16), gt("uhv_field_generator", 8), flow(2), c(UEV, 32),
                nanite("silver", 2)),
                solder(64000), coolant(128000), uhvBase(27648), f(1000, GTMaterials.Naquadria, "gtna:excited_dtpc"));

        r(INTEGRATED_ASSEMBLY_FACILITY, UIV, 1600, provider, i(m(GCYMMachines.LARGE_ASSEMBLER, 64),
                m(GTAAMachines.COMPONENT_ASSEMBLY_LINE, 4), m(GTMachines.ASSEMBLER[UEV], 64), gt("gravi_star", 32),
                b(GTAABlocks.COAL_CASINGS.get(UEV).get(), 16), hexWire(UEV, 8),
                superdense("infinity", 4, "gtna:infinity", "gtceu:neutronium"), p(plateDense, 32, "gtna:hypogen", "gtceu:neutronium"),
                c(UIV, 16), gt("uev_conveyor_module", 32), gt("uev_robot_arm", 32), gt("uev_field_generator", 8),
                modItem("gtna:tesseract", 16, gt("quantum_star", 16)), nanite("silver", 2)),
                superSolder(16000), coolant(128000), plasma(36384, GTMaterials.Tin), lube(64000));

        r(AETRON_PRESSOR, UEV, 1200, provider, i(m(GCYMMachines.LARGE_EXTRUDER, 64), m(GTMachines.EXTRUDER[UHV], 8),
                b(electrode, 64), gt("high_power_casing", 32), p(frameGt, 64, "gtceu:tritanium"), gt("uev_field_generator", 2),
                gt("uev_electric_motor", 32), gt("uev_electric_piston", 32), c(UIV, 8), hic(16), hexWire(UEV, 8), lens(2)),
                solder(96000), f(12000, GTMaterials.Polybenzimidazole, "gtapexadditions:radox_polymer"), peek(32000),
                plasma(64000, GTMaterials.Tungsten, "gtna:celestial_tungsten"));

        r(HEAVY_ROLLING, UEV, 1200, provider, i(m(GCYMMachines.LARGE_MATERIAL_PRESS, 64), m(GTMachines.BENDER[UHV], 8),
                b(GTAABlocks.EXTREME_DENSITY_CASING.get(), 64), gt("fusion_casing_mk3", 32), gt("uhv_electric_motor", 32),
                gt("uhv_electric_piston", 32), gt("uhv_field_generator", 8), flow(1), hic(16), c(UEV, 16),
                superdense("infinity", 8, "gtna:infinity", "gtceu:neutronium"), hexWire(UHV, 16), lens(2), nanite("silver", 16)),
                solder(96000), lube(64000), peek(32000), pikyonium(66816));

        r(SUPERCONDUCTING_MAGNETIC_PRESSER, UEV, 1200, provider, i(m(GCYMMachines.LARGE_MATERIAL_PRESS, 64),
                m(GTMachines.FORMING_PRESS[UHV], 8), b(shielded, 64), b(iridium, 64), b(GTAABlocks.EXTREME_DENSITY_CASING.get(), 64),
                gt("uhv_electric_motor", 32), gt("uhv_electric_piston", 32), hic(16), lens(2), c(UEV, 16),
                superdense("infinity", 8, "gtna:infinity", "gtceu:neutronium"), hexWire(UHV, 16), nanite("silver", 16)),
                solder(96000), lube(64000), peek(32000), pikyonium(66816));

        r(FIELD_FORGE_PRESS, UHV, 1200, provider, i(m(GTMultiMachines.IMPLOSION_COMPRESSOR, 32),
                m(GCYMMachines.LARGE_MATERIAL_PRESS, 64), m(GTMachines.FORGE_HAMMER[UHV], 8), b(iridium, 16),
                gt("uev_electric_motor", 16), gt("uev_electric_piston", 16), gt("uev_field_generator", 4), hic(16), c(UIV, 32),
                lens(2), p(plateDense, 32, "gtceu:osmiridium"), nanite("silver", 16), p(wireGtHex, 16, "gtceu:duranium", "gtceu:tritanium")),
                solder(96000), coolant(12800), lube(64000), pikyonium(66816));

        r(HIGH_ENERGY_LASER_LATHE, UEV, 1200, provider, i(m(GCYMMachines.LARGE_CUTTER, 64), m(GTMachines.LATHE[UHV], 8),
                b(iridium, 64), gt("uhv_electric_motor", 32), gt("uhv_electric_piston", 32), gt("uhv_field_generator", 8),
                gt("uhv_emitter", 16), c(UHV, 16), hic(16), p(plateDense, 16, "gtceu:neutronium"), hexWire(UHV, 8),
                nanite("silver", 16), lens(2)),
                solder(96000), peek(32000), lube(256000), coolant(256000));

        r(GEMINI_CONTAINMENT_SYSTEM, UEV, 1200, provider, i(m(GCYMMachines.LARGE_PACKER, 64), m(GTMachines.PACKER[UHV], 8),
                b(iridium, 64), gt("uhv_electric_motor", 16), gt("uhv_electric_piston", 16), hic(16), c(UEV, 16), flow(1),
                lens(4), nanite("silver", 1), hexWire(UHV, 12), p(plateDense, 32, "gtceu:epoxy")),
                solder(50000), lube(64000), peek(28800), coolant(1024000));

        r(MEGA_CANNER, UEV, 1200, provider, i(m(GCYMMachines.LARGE_EXTRACTOR, 64), m(GTMachines.CANNER[UHV], 16),
                b(iridium, 32), gt("uhv_electric_pump", 32), gt("uhv_electric_motor", 32),
                gt("uhv_electric_pump", 16), hic(64), c(UEV, 16), flow(1), lens(8), nanite("gold", 4),
                p(plateDense, 32, "gtna:mysterious_crystal", "gtceu:naquadria")),
                solder(120000), lube(128000), peek(163840), f(144000, GTMaterials.Osmium, "gtna:botmium", "gtca:botmium"));

        r(PHASE_CHANGE_CUBE, UIV, 1200, provider, i(m(GCYMMachines.LARGE_SOLIDIFIER, 64), m(GTMachines.EXTRACTOR[UHV], 8),
                m(GTMachines.FLUID_SOLIDIFIER[UHV], 64), p(pipeLargeFluid, 64, "gtceu:naquadah", "gtceu:neutronium"),
                gt("uev_electric_piston", 32), gt("uev_electric_pump", 32), hic(16), c(UEV, 16), flow(1), lens(16),
                nanite("glowstone", 8), hexWire(UEV, 12), p(plateDense, 32, "gtceu:naquadria")),
                solder(100000), lube(512000), f(230400, GTMaterials.Naquadria, "gtna:atomic_separation_catalyst"));

        r(EXTREME_ELECTRIC_FURNACE, UEV, 1200, provider, i(m(GCYMMachines.BLAST_ALLOY_SMELTER, 32),
                m(GTMultiMachines.MULTI_SMELTER, 32), m(GTMachines.ALLOY_SMELTER[UHV], 8), b(GTAABlocks.PUR_NAQUADRIA_CASING.get(), 64),
                p(plateDense, 4, "gtceu:osmiridium"), p(wireGtQuadruple, 16, "gtceu:ruthenium_trinium_americium_neutronate"),
                gt("uhv_electric_motor", 32), gt("uhv_electric_piston", 32), hic(16), c(UEV, 16), flow(2), nanite("silver", 16)),
                solder(294912), lube(128000), peek(36864), pikyonium(36864));

        r(MAGNETIC_ENERGY_REACTION_FURNACE, UHV, 1200, provider, i(m(GCYMMachines.LARGE_ARC_SMELTER, 64),
                m(GCYMMachines.LARGE_ARC_SMELTER, 64), m(GTMachines.ARC_FURNACE[UV], 32), b(electrode, 64),
                b(iridium, 32), gt("energy_cluster", 16), gt("fusion_coil", 4),
                gt("uv_robot_arm", 16), gt("uv_electric_motor", 16), gt("uv_conveyor_module", 16), hexWire(UV, 8), c(UHV, 8),
                lens(1), flow(1), nanite("carbon", 64)),
                solder(64000), coolant(128000), f(92160, GTMaterials.Radon, "gtceu:oganesson"),
                plasma(64000, GTMaterials.Tungsten, "gtna:celestial_tungsten"));

        r(GIANT_ELECTROCHEMICAL_WORKSTATION, UEV, 1200, provider, i(m(GCYMMachines.LARGE_ELECTROLYZER, 64),
                m(GTMachines.ELECTROLYZER[UHV], 8), b(GTAABlocks.PUR_NAQUADAH_CASING.get(), 64), b(electrode, 64),
                gt("uhv_electric_motor", 32), hic(32), c(UEV, 32), flow(1), lens(4), nanite("gold", 4),
                gt("tritanium_coil_block", 64), hexWire(UHV, 16),
                p(plateDense, 32, "gtna:tengam_purified", "gtceu:samarium"), p(plateDense, 32, "gtna:tengam_attuned", "gtceu:neodymium")),
                solder(60480), lube(64000), peek(53280), coolant(1000000));

        r(SUPERCONDUCTING_ELECTROMAGNETISM, UHV, 1200, provider, i(m(GCYMMachines.LARGE_ELECTROMAGNET, 64),
                m(GTMachines.ELECTROMAGNETIC_SEPARATOR[UHV], 8), m(GTMachines.POLARIZER[UHV], 8), gt("naquadah_coil_block", 64),
                gt("high_power_casing", 32), b(electrode, 32), gt("uhv_electric_pump", 8), gt("uhv_robot_arm", 16),
                gt("uhv_emitter", 16), gt("uhv_sensor", 16), c(UHV, 32), lens(1), p(plateDense, 32, "gtceu:osmiridium"),
                nanite("carbon", 16)),
                solder(96000), coolant(128000), uhvBase(27648), plasma(9216, GTMaterials.Xenon));

        r(SMART_SIFTING_HUB, UEV, 1200, provider, i(m(GCYMMachines.LARGE_SIFTING_FUNNEL, 64), m(GTMachines.SIFTER[UHV], 8),
                b(iridium, 64), gt("heat_vent", 64), gt("uhv_field_generator", 8), hic(64), c(UEV, 16), flow(1), lens(1),
                nanite("silver", 1), hexWire(UHV, 8), superdense("infinity", 1, "gtna:infinity", "gtceu:neutronium")),
                solder(30000), lube(256000), peek(14400), coolant(256000));

        r(MEGA_BATH_TANK, UEV, 1200, provider, i(m(GCYMMachines.LARGE_CHEMICAL_BATH, 64), m(GTMachines.CHEMICAL_BATH[UHV], 8),
                m(GTMachines.ORE_WASHER[UHV], 8), b(GTAABlocks.PUR_STERILE_CASING.get(), 64), gt("uhv_electric_pump", 32),
                gt("uhv_electric_motor", 32), hic(16), c(UEV, 16), flow(1), hexWire(UHV, 16), lens(1), nanite("silver", 2),
                superdense("infinity", 2, "gtna:infinity", "gtceu:neutronium")),
                solder(64000), lube(1024000), peek(20736), pikyonium(20736));

        r(MEGA_BREWER, UEV, 1200, provider, i(m(GCYMMachines.LARGE_BREWER, 64), m(GTMachines.BREWERY[UHV], 8),
                m(GTMachines.FERMENTER[UHV], 8), b(GTAABlocks.THERMAL_CONTAINMENT_CASING.get(), 64), gt("uhv_electric_pump", 32),
                gt("uhv_field_generator", 8), hic(48), c(UEV, 48), flow(1), lens(2), nanite("gold", 4),
                p(wireGtOctal, 24, "gtceu:ruthenium_trinium_americium_neutronate"),
                superdense("infinity", 2, "gtna:infinity", "gtceu:neutronium")),
                solder(32767), lube(400000), f(256000, GTMaterials.Biomass, "gtna:bio_medium_sterilized", "gtca:sterilized_bio_culture"),
                f(512000, GTMaterials.FermentedBiomass, "gtna:bio_medium_raw", "gtca:raw_bio_culture"));

        r(MOLTEN_CORE, UEV, 1200, provider, i(m(GTMachines.FLUID_HEATER[UHV], 16), m(GTMachines.FLUID_HEATER[UV], 16),
                m(GCYMMachines.LARGE_BREWER, 16), b(iridium, 64), gt("uhv_electric_pump", 16), gt("uhv_emitter", 16), hic(64),
                c(UEV, 16), flow(1), lens(16), nanite("gold", 16), hexWire(UHV, 16),
                p(plateDense, 32, "gtapexadditions:abyssal_alloy", "gtceu:neutronium")),
                solder(50000), lube(64000), pyrotheum(256000), plasma(1024000, GTMaterials.Helium));

        r(COMPOUND_DISTILLATION_FRACTIONATOR, UEV, 1200, provider, i(m(GCYMMachines.LARGE_DISTILLERY, 64),
                m(GTMultiMachines.DISTILLATION_TOWER, 64), m(GTMachines.DISTILLERY[UHV], 8), b(GTAABlocks.PUR_NAQUADAH_CASING.get(), 64),
                gt("heat_vent", 64), gt("uhv_electric_motor", 32), gt("uhv_electric_pump", 32), gt("uhv_field_generator", 16),
                hic(32), c(UEV, 32), flow(1), hexWire(UHV, 16), p(plateDense, 1, "gtna:infinity", "gtceu:neutronium"), lens(16),
                nanite("silver", 2)),
                solder(96000), f(9216, GTMaterials.Neutronium, "gtca:cosmic_neutronium"), peek(32000), coolant(256000));

        r(NANO_PHAGOCYTOSIS_PLANT, UEV, 1200, provider, i(m(GCYMMachines.LARGE_MACERATION_TOWER, 64),
                m(GTMachines.MACERATOR[UHV], 8), b(GTAABlocks.PUR_NAQUADRIA_CASING.get(), 64),
                b(iridium, 64), gt("uhv_electric_motor", 64), hic(16),
                c(UEV, 16), lens(4), gt("quantum_star", 4), p(plateDense, 64, "gtceu:naquadah_alloy"), nanite("carbon", 64),
                nanite("silver", 4), nanite("gold", 4), nanite("carbon", 64)),
                solder(96000), f(147456, GTMaterials.Neutronium), peek(32000), pikyonium(18432));

        r(VORTEX_MATTER_CENTRIFUGE, UHV, 1000, provider, i(m(GCYMMachines.LARGE_CENTRIFUGE, 64),
                m(GTMachines.CENTRIFUGE[UHV], 16), m(GTMachines.THERMAL_CENTRIFUGE[UHV], 8), b(iridium, 64),
                p(frameGt, 32, "gtca:enriched_holmium", "gtceu:holmium", "gtceu:tritanium"), gt("fusion_casing_mk3", 32),
                gt("uhv_electric_motor", 16), gt("uv_field_generator", 16),
                modItem("avaritia_integration:infinity_rotor", 16, p(rotor, 16, "gtna:infinity", "gtceu:neutronium")), c(UHV, 16),
                hic(16), nanite("silver", 4), lens(2), p(plateDense, 32, "gtceu:osmiridium")),
                solder(96000), coolant(128000), uhvBase(27648), lube(20480000));

        r(CHEMICAL_COMPLEX, UEV, 1200, provider, i(m(GTMultiMachines.LARGE_CHEMICAL_REACTOR, 64),
                m(GTMachines.CHEMICAL_REACTOR[UHV], 8), gt("uhv_electric_motor", 16), gt("uhv_electric_pump", 16), hic(64),
                c(UEV, 16), gt("quantum_star", 4), lens(16), nanite("gold", 4),
                superdense("infinity", 1, "gtna:infinity", "gtceu:neutronium"),
                p(pipeQuadrupleFluid, 4, "gtna:infinity", "gtceu:neutronium"), p(pipeQuadrupleFluid, 4, "gtceu:polytetrafluoroethylene"),
                p(plateDense, 4, "gtceu:polytetrafluoroethylene")),
                solder(23040), peek(23040), f(163840, GTMaterials.Polytetrafluoroethylene), pikyonium(46080));

        r(CRACKER_HUB, UEV, 1200, provider, i(m(GTMultiMachines.CRACKER, 16), m(GTMachines.CHEMICAL_REACTOR[UHV], 8),
                b(iridium, 64), gt("fusion_casing_mk3", 16), gt("tritanium_coil_block", 64), gt("uhv_electric_pump", 32),
                gt("uhv_sensor", 16), gt("uhv_emitter", 16), hic(16), c(UEV, 32), flow(1), hexWire(UHV, 16),
                p(plateDense, 32, "gtna:polyetheretherketone", "gtceu:polybenzimidazole"), lens(16), nanite("silver", 2)),
                solder(96000), lube(64000), peek(64000), pyrotheum(256000));

        r(COMPOUND_EXTREME_COOLING_UNIT, UV, 1200, provider, i(m(GTMultiMachines.VACUUM_FREEZER, 64),
                m(GTMultiMachines.VACUUM_FREEZER, 64), m(GCYMMachines.MEGA_VACUUM_FREEZER, 4), m(GTMachines.FLUID_SOLIDIFIER[UV], 8),
                c(ZPM, 32), c(UV, 16), p(plateDense, 16, "gtceu:aluminium"), p(plateDouble, 16, "gtceu:tritanium"),
                p(plateDouble, 16, "gtceu:americium"), p(plateDouble, 16, "gtna:black_plutonium", "gtceu:plutonium"),
                hexWire(ZPM, 16), gt("zpm_field_generator", 4), gt("energy_module", 2)),
                f(64000, GTMaterials.DistilledWater, "gtca:purified_water_grade_4"));

        r(CRYSTAL_BUILDER, UIV, 1200, provider, i(m(GCYMMachines.LARGE_AUTOCLAVE, 64), m(GTMachines.AUTOCLAVE[UHV], 8),
                modItem("gtapexadditions:hyper_core", 16, gt("quantum_star", 16)), gt("fusion_casing_mk3", 48),
                gt("uev_electric_pump", 32), gt("uev_emitter", 16), gt("uev_sensor", 16), hic(64), c(UIV, 12), flow(1),
                modItem("gtapexadditions:energised_tesseract", 16, modItem("gtna:tesseract", 16, gt("quantum_star", 16))),
                nanite("transcendent_metal", 1), hexWire(UIV, 24),
                modItem("gtna:dense_superconductor_uiv_base_plate", 16, p(plateDense, 16, "gtceu:neutronium"))),
                solder(123000), lube(123000), f(1024000, GTMaterials.Naquadria, "gtna:mysterious_crystal"));

        r(HORIZONTAL_COMPRESSOR, UIV, 1200, provider, i(m(GCYMMachines.LARGE_MATERIAL_PRESS, 64),
                m(GTMachines.COMPRESSOR[UHV], 8), gt("robust_machine_casing", 64), gt("uev_electric_piston", 64),
                gt("uev_electric_motor", 64), hic(64), c(UIV, 16), flow(1), lens(1), nanite("neutronium", 8), hexWire(UEV, 16),
                p(plateDense, 32, "gtna:hdcs", "gtceu:neutronium")),
                solder(50000), lube(128000), f(144000, GTMaterials.Neutronium), f(144000, GTMaterials.Neutronium, "gtca:cosmic_neutronium"));
    }
}
