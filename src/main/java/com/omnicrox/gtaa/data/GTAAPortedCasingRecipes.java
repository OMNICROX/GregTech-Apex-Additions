package com.omnicrox.gtaa.data;

import com.gregtechceu.gtceu.common.data.GCYMBlocks;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.common.data.GTAABlocks;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.function.Consumer;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

/**
 * Recipes for the casings the ported GTNH multis are built from (the blocks themselves and their textures come from
 * GT5-Unofficial, GT++, GT-Not-Leisure and Twist Space Technology; see CREDITS.md). The recipes are Apex's own,
 * priced by the tier of the multi that needs the casing.
 */
public class GTAAPortedCasingRecipes {

    private static final int INGOT = 144;

    private static ResourceLocation id(String name) {
        return GTAA.id("ported_casing/" + name);
    }

    private static Item item(String id, Item fallback) {
        Item i = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
        return i == null || i == Items.AIR ? fallback : i;
    }

    public static void init(Consumer<FinishedRecipe> provider) {
        ownCasings(provider);
        thirdBatch(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("fortify_glowstone"))
                .inputItems(new ItemStack(Items.GLOWSTONE, 4)).inputItems(frameGt, GTMaterials.Steel)
                .circuitMeta(6)
                .outputItems(GTAABlocks.FORTIFY_GLOWSTONE.asStack(4))
                .duration(200).EUt(VA[HV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("mechanically_enhanced_obsidian"))
                .inputItems(new ItemStack(Items.OBSIDIAN, 2)).inputItems(plate, GTMaterials.BlackSteel, 2)
                .circuitMeta(6)
                .outputItems(GTAABlocks.MECHANICALLY_ENHANCED_OBSIDIAN.asStack(2))
                .duration(200).EUt(VA[HV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("processor_machine_casing"))
                .inputItems(frameGt, GTMaterials.Steel).inputItems(plate, GTMaterials.Steel, 4)
                .inputItems(CustomTags.HV_CIRCUITS, 2)
                .circuitMeta(6)
                .outputItems(GTAABlocks.PROCESSOR_MACHINE_CASING.asStack(2))
                .duration(200).EUt(VA[HV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("incoloy_ds_fluid_containment_block"))
                .inputItems(frameGt, GTMaterials.StainlessSteel).inputItems(plate, GTMaterials.IncoloyMA956, 6)
                .circuitMeta(6)
                .outputItems(GTAABlocks.INCOLOY_DS_FLUID_CONTAINMENT_BLOCK.asStack(2))
                .duration(300).EUt(VA[EV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(id("electric_compressor_casing"))
                .inputItems(frameGt, GTMaterials.TungstenSteel).inputItems(plate, GTMaterials.TungstenSteel, 6)
                .inputItems(GTItems.ELECTRIC_PISTON_IV)
                .circuitMeta(6)
                .outputItems(GTAABlocks.ELECTRIC_COMPRESSOR_CASING.asStack(2))
                .duration(400).EUt(VA[IV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("compression_pipe_casing"))
                .inputItems(frameGt, GTMaterials.TungstenSteel).inputItems(plate, GTMaterials.TungstenSteel, 4)
                .inputItems(pipeNormalFluid, GTMaterials.TungstenSteel, 4)
                .circuitMeta(7)
                .outputItems(GTAABlocks.COMPRESSION_PIPE_CASING.asStack(2))
                .duration(400).EUt(VA[IV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("hearth_casing"))
                .inputItems(frameGt, GTMaterials.TungstenSteel).inputItems(plate, GTMaterials.HSSS, 6)
                .circuitMeta(6)
                .inputFluids(GTMaterials.Invar.getFluid(4 * INGOT))
                .outputItems(GTAABlocks.HEARTH_CASING.asStack(2))
                .duration(400).EUt(VA[IV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("blast_smelter_heat_containment_coil"))
                .inputItems(frameGt, GTMaterials.TungstenSteel).inputItems(plate, GTMaterials.TungstenSteel, 4)
                .inputItems(wireGtDouble, GTMaterials.Tungsten, 8)
                .circuitMeta(8)
                .outputItems(GTAABlocks.BLAST_SMELTER_HEAT_CONTAINMENT_COIL.asStack())
                .duration(400).EUt(VA[IV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("turbine_shaft"))
                .inputItems(frameGt, GTMaterials.TungstenSteel).inputItems(rodLong, GTMaterials.TungstenSteel, 4)
                .inputItems(gear, GTMaterials.TungstenSteel, 2)
                .circuitMeta(9)
                .outputItems(GTAABlocks.TURBINE_SHAFT.asStack())
                .duration(400).EUt(VA[IV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("chamber_grate"))
                .inputItems(GTBlocks.CASING_GRATE.asStack()).inputItems(plate, GTMaterials.NaquadahAlloy, 2)
                .circuitMeta(6)
                .outputItems(GTAABlocks.CHAMBER_GRATE.asStack(2))
                .duration(400).EUt(VA[IV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("pbi_pipe_casing"))
                .inputItems(plate, GTMaterials.Polybenzimidazole, 4)
                .inputItems(pipeNormalFluid, GTMaterials.Polybenzimidazole, 4)
                .inputItems(frameGt, GTMaterials.TungstenSteel)
                .circuitMeta(6)
                .outputItems(GTAABlocks.PBI_PIPE_CASING.asStack(2))
                .duration(400).EUt(VA[IV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(id("quantum_glass"))
                .inputItems(GTBlocks.FUSION_GLASS.asStack()).inputItems(plate, GTMaterials.Osmiridium, 2)
                .inputItems(GTItems.EMITTER_LuV)
                .circuitMeta(6)
                .outputItems(GTAABlocks.QUANTUM_GLASS.asStack(2))
                .duration(400).EUt(VA[LuV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("gaia_glass"))
                .inputItems(GTBlocks.CASING_LAMINATED_GLASS.asStack(4))
                .inputItems(new ItemStack(item("botania:gaia_ingot", Items.NETHER_STAR)))
                .circuitMeta(6)
                .outputItems(GTAABlocks.GAIA_GLASS.asStack(4))
                .duration(400).EUt(VA[LuV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("terra_glass"))
                .inputItems(GTBlocks.CASING_LAMINATED_GLASS.asStack(4))
                .inputItems(new ItemStack(item("botania:terrasteel_ingot", Items.EMERALD_BLOCK)))
                .circuitMeta(7)
                .outputItems(GTAABlocks.TERRA_GLASS.asStack(4))
                .duration(400).EUt(VA[LuV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(id("gtnl_fusion_glass"))
                .inputItems(GTBlocks.FUSION_GLASS.asStack(2)).inputItems(plate, GTMaterials.Naquadria, 2)
                .circuitMeta(8)
                .outputItems(GTAABlocks.GTNL_FUSION_GLASS.asStack(2))
                .duration(400).EUt(VA[ZPM]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("pressure_balanced_casing"))
                .inputItems(frameGt, GTMaterials.NaquadahAlloy).inputItems(plateDouble, GTMaterials.Trinium, 4)
                .inputItems(GTItems.ELECTRIC_PUMP_ZPM)
                .circuitMeta(6)
                .outputItems(GTAABlocks.PRESSURE_BALANCED_CASING.asStack(2))
                .duration(600).EUt(VA[ZPM]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("advanced_cryogenic_casing"))
                .inputItems(GTBlocks.CASING_ALUMINIUM_FROSTPROOF.asStack()).inputItems(plate, GTMaterials.Naquadah, 4)
                .inputItems(GTItems.ELECTRIC_PUMP_ZPM)
                .circuitMeta(6)
                .inputFluids(GTMaterials.Helium.getFluid(com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys.LIQUID, 1000))
                .outputItems(GTAABlocks.ADVANCED_CRYOGENIC_CASING.asStack(2))
                .duration(600).EUt(VA[ZPM]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("advanced_filter_casing"))
                .inputItems(GTBlocks.FILTER_CASING.asStack()).inputItems(plate, GTMaterials.Naquadah, 4)
                .inputItems(GTItems.ITEM_FILTER)
                .circuitMeta(7)
                .outputItems(GTAABlocks.ADVANCED_FILTER_CASING.asStack())
                .duration(600).EUt(VA[ZPM]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("black_plutonium_item_pipe_casing"))
                .inputItems(frameGt, GTMaterials.NaquadahAlloy).inputItems(plate, GTMaterials.Plutonium239, 4)
                .inputItems(plate, GTMaterials.BlackSteel, 4)
                .inputItems(GTItems.CONVEYOR_MODULE_ZPM)
                .circuitMeta(8)
                .outputItems(GTAABlocks.BLACK_PLUTONIUM_ITEM_PIPE_CASING.asStack(2))
                .duration(600).EUt(VA[ZPM]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(id("dimensionally_stable_casing"))
                .inputItems(frameGt, GTMaterials.Neutronium).inputItems(plate, GTMaterials.Tritanium, 6)
                .inputItems(GTItems.FIELD_GENERATOR_ZPM)
                .circuitMeta(6)
                .outputItems(GTAABlocks.DIMENSIONALLY_STABLE_CASING.asStack(2))
                .duration(800).EUt(VA[UV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("neutronium_pipe_casing"))
                .inputItems(frameGt, GTMaterials.Neutronium).inputItems(plate, GTMaterials.Neutronium, 4)
                .inputItems(pipeNormalFluid, GTMaterials.Neutronium, 4)
                .circuitMeta(7)
                .outputItems(GTAABlocks.NEUTRONIUM_PIPE_CASING.asStack(2))
                .duration(800).EUt(VA[UV]).save(provider);
        // GT-Not-Leisure's own neutron casings (Neutronium Wire Cutter, Matter Fabricator, Hyper Naquadah Reactor)
        ASSEMBLER_RECIPES.recipeBuilder(id("gtnl_neutron_pipe_block"))
                .inputItems(frameGt, GTMaterials.Neutronium).inputItems(plate, GTMaterials.Neutronium, 2)
                .inputItems(pipeNormalFluid, GTMaterials.Neutronium, 4)
                .circuitMeta(8)
                .outputItems(GTAABlocks.GTNL_NEUTRON_PIPE_BLOCK.asStack(2))
                .duration(800).EUt(VA[UV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("gtnl_neutron_gearbox_casing"))
                .inputItems(frameGt, GTMaterials.Neutronium).inputItems(plate, GTMaterials.Neutronium, 4)
                .inputItems(gear, GTMaterials.Neutronium, 2)
                .circuitMeta(9)
                .outputItems(GTAABlocks.GTNL_NEUTRON_GEARBOX_CASING.asStack(2))
                .duration(800).EUt(VA[UV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("gtnl_heat_sink"))
                .inputItems(frameGt, GTMaterials.Titanium).inputItems(plate, GTMaterials.Aluminium, 6)
                .inputItems(rotor, GTMaterials.Titanium)
                .circuitMeta(7)
                .outputItems(GTAABlocks.GTNL_HEAT_SINK.asStack(2))
                .duration(200).EUt(VA[EV]).save(provider);
        // GT5-Unofficial Neutronium Casing (blockcasings10:6)
        ASSEMBLER_RECIPES.recipeBuilder(id("neutronium_casing"))
                .inputItems(frameGt, GTMaterials.Neutronium).inputItems(plate, GTMaterials.Neutronium, 6)
                .circuitMeta(6)
                .outputItems(GTAABlocks.NEUTRONIUM_CASING.asStack(2))
                .duration(600).EUt(VA[UV]).save(provider);
        // GT5-Unofficial Reinforced Glass (glass with an advanced alloy plate; stainless steel here)
        ALLOY_SMELTER_RECIPES.recipeBuilder(id("reinforced_glass"))
                .inputItems(new ItemStack(Items.GLASS)).inputItems(plate, GTMaterials.StainlessSteel)
                .outputItems(GTAABlocks.REINFORCED_GLASS.asStack())
                .duration(100).EUt(VA[MV]).save(provider);
        // ---- Kerr-Newman Homogenizer blocks (GTNH textures; recipes adapted to this pack's materials)
        ASSEMBLER_RECIPES.recipeBuilder(id("hastelloy_x_structural_block"))
                .inputItems(frameGt, GTMaterials.HastelloyX).inputItems(plate, GTMaterials.HastelloyX, 6).circuitMeta(6)
                .outputItems(GTAABlocks.HASTELLOY_X_STRUCTURAL_BLOCK.asStack(2)).duration(200).EUt(VA[IV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("radiation_proof_machine_casing"))
                .inputItems(frameGt, GTMaterials.Titanium).inputItems(plate, GTMaterials.Lead, 6).circuitMeta(6)
                .outputItems(GTAABlocks.RADIATION_PROOF_MACHINE_CASING.asStack(2)).duration(200).EUt(VA[EV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("osmium_item_pipe_casing"))
                .inputItems(frameGt, GTMaterials.TungstenSteel).inputItems(plate, GTMaterials.Osmium, 2)
                .inputItems(pipeNormalItem, GTMaterials.Osmium, 4).circuitMeta(7)
                .outputItems(GTAABlocks.OSMIUM_ITEM_PIPE_CASING.asStack(2)).duration(200).EUt(VA[LuV]).save(provider);
        CHEMICAL_BATH_RECIPES.recipeBuilder(id("tinted_industrial_glass_light_gray"))
                .inputItems(GTBlocks.CASING_TEMPERED_GLASS.asStack())
                .inputFluids(GTMaterials.CHEMICAL_DYES[net.minecraft.world.item.DyeColor.LIGHT_GRAY.ordinal()].getFluid(18))
                .outputItems(GTAABlocks.TINTED_INDUSTRIAL_GLASS_LIGHT_GRAY.asStack()).duration(40).EUt(VA[MV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("bulk_production_frame"))
                .inputItems(frameGt, GTMaterials.HSSG).inputItems(plate, GTMaterials.HSSG, 4)
                .inputItems(GTItems.ELECTRIC_MOTOR_IV, 2).circuitMeta(6)
                .outputItems(GTAABlocks.BULK_PRODUCTION_FRAME.asStack()).duration(200).EUt(VA[IV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("reinforced_sc_turbine_casing"))
                .inputItems(GTBlocks.CASING_TUNGSTENSTEEL_TURBINE.asStack()).inputItems(plate, GTMaterials.HSSS, 6).circuitMeta(6)
                .outputItems(GTAABlocks.REINFORCED_SC_TURBINE_CASING.asStack()).duration(200).EUt(VA[LuV]).save(provider);
        // ---- Dyson Swarm casings (GTNH NewHorizonsCoreMod assembly lines, UEV; GTNH-only parts swapped for this pack's)
        var radox = com.omnicrox.gtaa.common.data.GTAAPortedChainMaterials.RADOX_POLYMER;
        ASSEMBLY_LINE_RECIPES.recipeBuilder(id("dyson_swarm_receiver_casing"))
                .inputItems(com.gregtechceu.gtceu.common.data.GTMachines.HULL[UEV].asStack(4))
                .inputItems(wireGtHex, GTMaterials.RutheniumTriniumAmericiumNeutronate, 4)
                .inputItems(GTItems.SENSOR_UEV, 4).inputItems(CustomTags.UEV_CIRCUITS, 4)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(11520)).inputFluids(GTMaterials.UUMatter.getFluid(8000))
                .outputItems(GTAABlocks.DYSON_SWARM_RECEIVER_CASING.asStack(4)).duration(800).EUt(VA[UEV]).save(provider);
        ASSEMBLY_LINE_RECIPES.recipeBuilder(id("dyson_swarm_receiver_dish"))
                .inputItems(plateDense, GTMaterials.Neutronium, 8).inputItems(pipeNormalFluid, GTMaterials.Neutronium, 8)
                .inputItems(GTItems.FIELD_GENERATOR_UHV, 2)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(11520)).inputFluids(GTMaterials.UUMatter.getFluid(8000))
                .outputItems(GTAABlocks.DYSON_SWARM_RECEIVER_DISH.asStack(3)).duration(600).EUt(VA[UEV]).save(provider);
        ASSEMBLY_LINE_RECIPES.recipeBuilder(id("dyson_swarm_deployment_casing"))
                .inputItems(com.gregtechceu.gtceu.common.data.GTMachines.HULL[UIV].asStack(4)).inputItems(CustomTags.UIV_CIRCUITS, 8)
                .inputItems(GTItems.ELECTRIC_PUMP_UIV, 32).inputItems(GTItems.CONVEYOR_MODULE_UIV, 32).inputItems(foil, radox, 64)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(11520)).inputFluids(GTMaterials.UUMatter.getFluid(8000))
                .outputItems(GTAABlocks.DYSON_SWARM_DEPLOYMENT_CASING.asStack(4)).duration(800).EUt(VA[UEV]).save(provider);
        ASSEMBLY_LINE_RECIPES.recipeBuilder(id("dyson_swarm_deployment_core"))
                .inputItems(com.gregtechceu.gtceu.common.data.GTMachines.HULL[UIV].asStack(4))
                .inputItems(GTItems.CONVEYOR_MODULE_UIV, 32).inputItems(GTItems.ROBOT_ARM_UIV, 32).inputItems(GTItems.ELECTRIC_PISTON_UIV, 32)
                .inputItems(new ItemStack(Items.SEA_LANTERN, 64)).inputItems(new ItemStack(Items.SEA_LANTERN, 64))
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(11520)).inputFluids(GTMaterials.UUMatter.getFluid(8000))
                .outputItems(GTAABlocks.DYSON_SWARM_DEPLOYMENT_CORE.asStack()).duration(200).EUt(VA[UEV]).save(provider);
        ASSEMBLY_LINE_RECIPES.recipeBuilder(id("dyson_swarm_deployment_magnet"))
                .inputItems(com.gregtechceu.gtceu.common.data.GTMachines.HULL[UIV].asStack(4))
                .inputItems(wireGtHex, GTMaterials.RutheniumTriniumAmericiumNeutronate, 16).inputItems(CustomTags.UIV_CIRCUITS, 16)
                .inputItems(rodLong, radox, 32)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(11520)).inputFluids(GTMaterials.UUMatter.getFluid(8000))
                .outputItems(GTAABlocks.DYSON_SWARM_DEPLOYMENT_MAGNET.asStack(4)).duration(800).EUt(VA[UEV]).save(provider);
        ASSEMBLY_LINE_RECIPES.recipeBuilder(id("dyson_swarm_control_casing"))
                .inputItems(com.gregtechceu.gtceu.common.data.GTMachines.HULL[UIV].asStack(4)).inputItems(CustomTags.UIV_CIRCUITS, 8)
                .inputItems(GTItems.SENSOR_UIV, 4).inputItems(GTItems.EMITTER_UIV, 4)
                .inputFluids(radox.getFluid(2304)).inputFluids(GTMaterials.SolderingAlloy.getFluid(11520))
                .outputItems(GTAABlocks.DYSON_SWARM_CONTROL_CASING.asStack(8)).duration(1600).EUt(VA[UEV]).save(provider);
        ASSEMBLY_LINE_RECIPES.recipeBuilder(id("dyson_swarm_control_primary"))
                .inputItems(GTAABlocks.TESLA_PRIMARY_WINDINGS_IV.asStack(4))
                .inputItems(foil, GTMaterials.Neutronium, 24).inputItems(GTBlocks.COIL_TRITANIUM.asStack(4))
                .inputFluids(radox.getFluid(3456)).inputFluids(GTMaterials.SolderingAlloy.getFluid(11520))
                .outputItems(GTAABlocks.DYSON_SWARM_CONTROL_PRIMARY.asStack(4)).duration(800).EUt(VA[UEV]).save(provider);
        ASSEMBLY_LINE_RECIPES.recipeBuilder(id("dyson_swarm_control_secondary"))
                .inputItems(GTAABlocks.TESLA_SECONDARY_WINDINGS.asStack())
                .inputItems(foil, GTMaterials.Neutronium, 24).inputItems(GTBlocks.COIL_TRITANIUM.asStack(4))
                .inputFluids(radox.getFluid(3240)).inputFluids(GTMaterials.SolderingAlloy.getFluid(11520))
                .outputItems(GTAABlocks.DYSON_SWARM_CONTROL_SECONDARY.asStack(4)).duration(800).EUt(VA[UEV]).save(provider);
        ASSEMBLY_LINE_RECIPES.recipeBuilder(id("dyson_swarm_control_toroid"))
                .inputItems(GTAABlocks.TESLA_TOROID_CASING.asStack())
                .inputItems(screw, GTMaterials.Neutronium, 4).inputItems(foil, GTMaterials.Neutronium, 8)
                .inputFluids(radox.getFluid(144)).inputFluids(GTMaterials.SolderingAlloy.getFluid(11520))
                .outputItems(GTAABlocks.DYSON_SWARM_CONTROL_TOROID.asStack()).duration(200).EUt(VA[UEV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("active_neutronium_casing"))
                .inputItems(frameGt, GTMaterials.Neutronium).inputItems(plateDense, GTMaterials.Neutronium, 2)
                .inputItems(GTItems.FIELD_GENERATOR_UV)
                .circuitMeta(8)
                .inputFluids(GTMaterials.Naquadria.getFluid(4 * INGOT))
                .outputItems(GTAABlocks.ACTIVE_NEUTRONIUM_CASING.asStack(2))
                .duration(800).EUt(VA[UHV]).save(provider);
        ASSEMBLY_LINE_RECIPES.recipeBuilder(id("hyper_core"))
                .inputItems(frameGt, GTMaterials.Neutronium, 4).inputItems(plateDense, GTMaterials.Neutronium, 4)
                .inputItems(GTItems.FIELD_GENERATOR_UV, 2).inputItems(GTItems.EMITTER_UV, 2)
                .inputItems(CustomTags.UHV_CIRCUITS, 4)
                .inputItems(wireGtQuadruple, GTMaterials.EnrichedNaquadahTriniumEuropiumDuranide, 8)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(16 * INGOT), GTMaterials.Naquadria.getFluid(8 * INGOT))
                .outputItems(GTAABlocks.HYPER_CORE.asStack())
                .scannerResearch(b -> b.researchStack(GTItems.FIELD_GENERATOR_UV.asStack()).duration(2400).EUt(VA[ZPM]))
                .duration(1200).EUt(VA[UV]).save(provider);
        // ---- third batch
        ASSEMBLER_RECIPES.recipeBuilder(id("structural_solar_casing"))
                .inputItems(frameGt, GTMaterials.StainlessSteel).inputItems(plate, GTMaterials.MaragingSteel300, 6)
                .circuitMeta(6)
                .outputItems(GTAABlocks.STRUCTURAL_SOLAR_CASING.asStack(2))
                .duration(300).EUt(VA[EV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("thermally_insulated_casing"))
                .inputItems(frameGt, GTMaterials.StainlessSteel).inputItems(plate, GTMaterials.Aluminium, 4)
                .inputItems(plate, GTMaterials.Polytetrafluoroethylene, 4)
                .circuitMeta(7)
                .outputItems(GTAABlocks.THERMALLY_INSULATED_CASING.asStack(2))
                .duration(300).EUt(VA[EV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("tesla_base_casing"))
                .inputItems(frameGt, GTMaterials.Titanium).inputItems(plate, GTMaterials.Titanium, 6)
                .inputItems(wireGtSingle, GTMaterials.Platinum, 4)
                .circuitMeta(6)
                .outputItems(GTAABlocks.TESLA_BASE_CASING.asStack(2))
                .duration(300).EUt(VA[EV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("tesla_toroid_casing"))
                .inputItems(frameGt, GTMaterials.Titanium).inputItems(foil, GTMaterials.Aluminium, 16)
                .circuitMeta(7)
                .outputItems(GTAABlocks.TESLA_TOROID_CASING.asStack(2))
                .duration(300).EUt(VA[EV]).save(provider);
        // TecTech: secondary windings from a frame and fine superconductor wire
        ASSEMBLER_RECIPES.recipeBuilder(id("tesla_secondary_windings"))
                .inputItems(frameGt, GTMaterials.Titanium).inputItems(wireFine, GTMaterials.Electrum, 32)
                .circuitMeta(9).inputFluids(GTMaterials.Glue.getFluid(500))
                .outputItems(GTAABlocks.TESLA_SECONDARY_WINDINGS.asStack())
                .duration(300).EUt(VA[EV]).save(provider);
        // GT++ Thermal Containment Casing (Exothermic Hearth); GT++ builds it from Tantalloy-61, which this pack lacks
        ASSEMBLER_RECIPES.recipeBuilder(id("thermal_containment_casing"))
                .inputItems(frameGt, GTMaterials.StainlessSteel).inputItems(plate, GTMaterials.Tantalum, 4)
                .inputItems(plate, GTMaterials.TungstenCarbide, 2).circuitMeta(6)
                .outputItems(GTAABlocks.THERMAL_CONTAINMENT_CASING.asStack(2))
                .duration(200).EUt(VA[IV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("tesla_primary_windings_iv"))
                .inputItems(wireGtSingle, GTMaterials.SamariumIronArsenicOxide, 8)
                .inputItems(foil, GTMaterials.Polybenzimidazole, 8)
                .circuitMeta(8)
                .inputFluids(GTMaterials.Glue.getFluid(1000))
                .outputItems(GTAABlocks.TESLA_PRIMARY_WINDINGS_IV.asStack())
                .duration(400).EUt(VA[IV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(id("mining_neutronium_casing"))
                .inputItems(frameGt, GTMaterials.Neutronium).inputItems(plate, GTMaterials.Neutronium, 6)
                .inputItems(GTItems.ELECTRIC_MOTOR_UV)
                .circuitMeta(9)
                .outputItems(GTAABlocks.MINING_NEUTRONIUM_CASING.asStack(2))
                .duration(800).EUt(VA[UV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("mining_black_plutonium_casing"))
                .inputItems(GTAABlocks.MINING_NEUTRONIUM_CASING.asStack()).inputItems(plate, GTMaterials.Plutonium239, 4)
                .inputItems(plate, GTMaterials.BlackSteel, 4)
                .circuitMeta(6)
                .outputItems(GTAABlocks.MINING_BLACK_PLUTONIUM_CASING.asStack())
                .duration(800).EUt(VA[UV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("neutronium_load_bearing_casing"))
                .inputItems(frameGt, GTMaterials.Neutronium).inputItems(plateDense, GTMaterials.Neutronium, 2)
                .inputItems(rodLong, GTMaterials.Neutronium, 4)
                .circuitMeta(10)
                .outputItems(GTAABlocks.NEUTRONIUM_LOAD_BEARING_CASING.asStack(2))
                .duration(800).EUt(VA[UV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("iridium_reinforced_neutronium_casing"))
                .inputItems(frameGt, GTMaterials.Neutronium).inputItems(plate, GTMaterials.Neutronium, 4)
                .inputItems(plate, GTMaterials.Iridium, 4)
                .circuitMeta(11)
                .outputItems(GTAABlocks.IRIDIUM_REINFORCED_NEUTRONIUM_CASING.asStack(2))
                .duration(800).EUt(VA[UV]).save(provider);

        // TecTech's late casings: assembly line, one research each
        ASSEMBLY_LINE_RECIPES.recipeBuilder(id("spacetime_altering_casing"))
                .inputItems(GTBlocks.HIGH_POWER_CASING.asStack()).inputItems(plateDense, GTMaterials.Neutronium, 2)
                .inputItems(GTItems.FIELD_GENERATOR_UV).inputItems(GTItems.EMITTER_UV, 2)
                .inputItems(CustomTags.UHV_CIRCUITS, 2)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(8 * INGOT), GTMaterials.Naquadria.getFluid(4 * INGOT))
                .outputItems(GTAABlocks.SPACETIME_ALTERING_CASING.asStack(2))
                .scannerResearch(b -> b.researchStack(GTBlocks.HIGH_POWER_CASING.asStack()).duration(2400).EUt(VA[ZPM]))
                .duration(800).EUt(VA[UV]).save(provider);
        ASSEMBLY_LINE_RECIPES.recipeBuilder(id("teleportation_casing"))
                .inputItems(GTBlocks.HIGH_POWER_CASING.asStack()).inputItems(plateDense, GTMaterials.Neutronium, 2)
                .inputItems(GTItems.FIELD_GENERATOR_UV).inputItems(GTItems.SENSOR_UV, 2)
                .inputItems(new ItemStack(Items.ENDER_EYE, 16))
                .inputItems(CustomTags.UHV_CIRCUITS, 2)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(8 * INGOT), GTMaterials.Naquadria.getFluid(4 * INGOT))
                .outputItems(GTAABlocks.TELEPORTATION_CASING.asStack(2))
                .scannerResearch(b -> b.researchStack(GTItems.SENSOR_UV.asStack()).duration(2400).EUt(VA[ZPM]))
                .duration(800).EUt(VA[UV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("infinity_cooled_casing"))
                .inputItems(frameGt, GTMaterials.Neutronium)
                .inputItems(new ItemStack(item("gtna:infinity_plate", Items.NETHER_STAR), 4))
                .inputItems(GTItems.ELECTRIC_PUMP_UV)
                .circuitMeta(12)
                .inputFluids(GTMaterials.Helium.getFluid(com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys.LIQUID, 8000))
                .outputItems(GTAABlocks.INFINITY_COOLED_CASING.asStack(2))
                .duration(800).EUt(VA[UHV]).save(provider);
        Item molecular = GTAABlocks.MOLECULAR_CASING.asItem();
        Item field = item("gtna:containment_field_generator", GTBlocks.FUSION_COIL.asStack().getItem());
        ASSEMBLY_LINE_RECIPES.recipeBuilder(id("ultimate_molecular_casing"))
                .inputItems(new ItemStack(molecular, 2)).inputItems(plateDense, GTMaterials.Neutronium, 4)
                .inputItems(new ItemStack(item("gtna:infinity_plate", Items.NETHER_STAR), 2))
                .inputItems(GTItems.FIELD_GENERATOR_UV, 2)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(16 * INGOT), GTMaterials.Naquadria.getFluid(8 * INGOT))
                .outputItems(GTAABlocks.ULTIMATE_MOLECULAR_CASING.asStack(2))
                .scannerResearch(b -> b.researchStack(new ItemStack(molecular)).duration(2400).EUt(VA[UV]))
                .duration(1200).EUt(VA[UHV]).save(provider);
        ASSEMBLY_LINE_RECIPES.recipeBuilder(id("ultimate_advanced_molecular_casing"))
                .inputItems(GTAABlocks.ULTIMATE_MOLECULAR_CASING.asStack(2))
                .inputItems(new ItemStack(item("gtna:infinity_plate", Items.NETHER_STAR), 4))
                .inputItems(GTItems.EMITTER_UV, 4).inputItems(CustomTags.UHV_CIRCUITS, 4)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(16 * INGOT), GTMaterials.Naquadria.getFluid(8 * INGOT))
                .outputItems(GTAABlocks.ULTIMATE_ADVANCED_MOLECULAR_CASING.asStack(2))
                .scannerResearch(b -> b.researchStack(GTAABlocks.ULTIMATE_MOLECULAR_CASING.asStack()).duration(2400).EUt(VA[UV]))
                .duration(1200).EUt(VA[UHV]).save(provider);
        ASSEMBLY_LINE_RECIPES.recipeBuilder(id("ultimate_containment_field_generator"))
                .inputItems(new ItemStack(field, 2)).inputItems(GTAABlocks.ULTIMATE_MOLECULAR_CASING.asStack())
                .inputItems(GTItems.FIELD_GENERATOR_UV, 4)
                .inputItems(wireGtQuadruple, GTMaterials.EnrichedNaquadahTriniumEuropiumDuranide, 16)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(16 * INGOT), GTMaterials.Naquadria.getFluid(8 * INGOT))
                .outputItems(GTAABlocks.ULTIMATE_CONTAINMENT_FIELD_GENERATOR.asStack())
                .scannerResearch(b -> b.researchStack(new ItemStack(field)).duration(2400).EUt(VA[UV]))
                .duration(1200).EUt(VA[UHV]).save(provider);
    }

    /** one assembler recipe for two casings: a frame, plates, extra parts and an optional fluid, at the given tier */
    private static void asm(Consumer<FinishedRecipe> provider, String name, ItemStack out, com.gregtechceu.gtceu.api.data.chemical.material.Material frame,
                            int tier, com.gregtechceu.gtceu.api.data.chemical.material.Material plateMat, int plates,
                            com.gregtechceu.gtceu.api.fluids.store.FluidStorageKey fk, com.gregtechceu.gtceu.api.data.chemical.material.Material fluid,
                            int fluidAmount, Object... extra) {
        var b = ASSEMBLER_RECIPES.recipeBuilder(id(name));
        if (frame != null) b.inputItems(frameGt, frame);
        if (plateMat != null) b.inputItems(plate, plateMat, plates);
        for (int i = 0; i < extra.length; i++) {
            Object o = extra[i];
            if (o instanceof ItemStack st) b.inputItems(st);
            else if (o instanceof com.gregtechceu.gtceu.api.data.tag.TagPrefix tp)
                b.inputItems(tp, (com.gregtechceu.gtceu.api.data.chemical.material.Material) extra[++i], (Integer) extra[++i]);
            else if (o instanceof net.minecraft.tags.TagKey<?> tk) {
                @SuppressWarnings("unchecked") var t = (net.minecraft.tags.TagKey<Item>) tk;
                b.inputItems(t, (Integer) extra[++i]);
            }
        }
        if (fluid != null) b.inputFluids(fk == null ? fluid.getFluid(fluidAmount) : fluid.getFluid(fk, fluidAmount));
        b.circuitMeta(6).outputItems(out).duration(400).EUt(VA[tier]).save(provider);
    }

    /**
     * The third batch of ported casings (GT5-Unofficial / GT++ / GT-Not-Leisure / Twist): each is made one voltage tier
     * below the cheapest multi that uses it.
     */
    private static void thirdBatch(Consumer<FinishedRecipe> p) {
        asm(p, "data_drive_machine_casing", GTAABlocks.DATA_DRIVE_MACHINE_CASING.asStack(2), GTMaterials.Tritanium, UHV,
                GTMaterials.Darmstadtium, 4, null, null, 0, GTItems.TOOL_DATA_MODULE.asStack(), CustomTags.UHV_CIRCUITS, 1);
        asm(p, "assembler_machine_casing", GTAABlocks.ASSEMBLER_MACHINE_CASING.asStack(2), GTMaterials.Tritanium, UHV,
                GTMaterials.Naquadria, 4, null, null, 0, GTItems.ROBOT_ARM_UV.asStack(2), GTItems.CONVEYOR_MODULE_UV.asStack());
        asm(p, "motor_machine_casing", GTAABlocks.MOTOR_MACHINE_CASING.asStack(2), GTMaterials.Tritanium, UHV,
                GTMaterials.Naquadria, 4, null, null, 0, GTItems.ELECTRIC_MOTOR_UV.asStack(2));
        asm(p, "mining_osmiridium_casing", GTAABlocks.MINING_OSMIRIDIUM_CASING.asStack(2), GTMaterials.Neutronium, UEV,
                GTMaterials.Osmiridium, 6, null, null, 0, GTItems.ELECTRIC_PISTON_UHV.asStack());
        asm(p, "hermetic_casing_8", GTAABlocks.HERMETIC_CASING_8.asStack(2), GTMaterials.NaquadahAlloy, UV,
                GTMaterials.Trinium, 6, null, GTMaterials.Polybenzimidazole, 4 * INGOT, GTItems.ELECTRIC_PUMP_UV.asStack());
        asm(p, "hermetic_casing_9", GTAABlocks.HERMETIC_CASING_9.asStack(2), GTMaterials.Tritanium, UHV,
                GTMaterials.Duranium, 6, null, GTMaterials.Polybenzimidazole, 4 * INGOT, GTItems.ELECTRIC_PUMP_UHV.asStack());
        asm(p, "hermetic_casing_10", GTAABlocks.HERMETIC_CASING_10.asStack(2), GTMaterials.Neutronium, UEV,
                GTMaterials.Neutronium, 6, null, GTMaterials.Polybenzimidazole, 8 * INGOT, GTItems.ELECTRIC_PUMP_UHV.asStack(2));
        asm(p, "basic_photolithographic_framework_casing", GTAABlocks.BASIC_PHOTOLITHOGRAPHIC_CASING.asStack(2), GTMaterials.NaquadahAlloy, UV,
                GTMaterials.Europium, 4, null, null, 0, GTItems.EMITTER_ZPM.asStack(2));
        asm(p, "reinforced_photolithographic_framework_casing", GTAABlocks.REINFORCED_PHOTOLITHOGRAPHIC_CASING.asStack(2), null, UHV,
                GTMaterials.Darmstadtium, 4, null, null, 0, GTAABlocks.BASIC_PHOTOLITHOGRAPHIC_CASING.asStack(2), GTItems.EMITTER_UV.asStack(2));
        asm(p, "magtech_casing", GTAABlocks.MAGTECH_CASING.asStack(2), GTMaterials.NaquadahAlloy, UV,
                GTMaterials.Trinium, 4, null, null, 0, rod, GTMaterials.SamariumMagnetic, 4);
        asm(p, "laser_containment_casing", GTAABlocks.LASER_CONTAINMENT_CASING.asStack(2), GTMaterials.HSSE, ZPM,
                GTMaterials.Iridium, 6, null, null, 0, GTItems.EMITTER_ZPM.asStack());
        asm(p, "graphite_moderator_casing", GTAABlocks.GRAPHITE_MODERATOR_CASING.asStack(2), GTMaterials.NaquadahAlloy, UV,
                GTMaterials.Trinium, 4, null, null, 0, dust, GTMaterials.Graphite, 16);
        asm(p, "naquadah_reinforced_block", GTAABlocks.NAQUADAH_REINFORCED_BLOCK.asStack(2), null, UHV,
                GTMaterials.NaquadahAlloy, 6, null, null, 0, block, GTMaterials.Naquadah, 1);
        asm(p, "inconel_reinforced_casing", GTAABlocks.INCONEL_REINFORCED_CASING.asStack(2), GTMaterials.NaquadahAlloy, UV,
                GTMaterials.TungstenCarbide, 4, null, GTMaterials.Nichrome, 4 * INGOT, plate, GTMaterials.Osmiridium, 2);
        asm(p, "molecular_containment_casing", GTAABlocks.MOLECULAR_CONTAINMENT_CASING.asStack(2), GTMaterials.Tritanium, UHV,
                GTMaterials.Neutronium, 4, null, null, 0, GTItems.FIELD_GENERATOR_UV.asStack());
        asm(p, "volcanus_casing", GTAABlocks.VOLCANUS_CASING.asStack(2), GTMaterials.Tritanium, UHV,
                GTMaterials.TungstenCarbide, 4, null, GTMaterials.Lava, 4000, plate, GTMaterials.Naquadria, 2);
        asm(p, "rugged_botmium_casing", GTAABlocks.RUGGED_BOTMIUM_CASING.asStack(2), GTMaterials.NaquadahAlloy, UV,
                GTMaterials.Osmiridium, 4, null, null, 0, plate, GTMaterials.TungstenCarbide, 2);
        asm(p, "wash_plant_casing", GTAABlocks.WASH_PLANT_CASING.asStack(2), GTMaterials.NaquadahAlloy, UV,
                GTMaterials.Polytetrafluoroethylene, 6, null, null, 0, GTItems.ELECTRIC_PUMP_ZPM.asStack());
        asm(p, "speeding_pipe_casing", GTAABlocks.SPEEDING_PIPE_CASING.asStack(2), GTMaterials.NaquadahAlloy, UV,
                GTMaterials.Trinium, 4, null, null, 0, GTItems.CONVEYOR_MODULE_UV.asStack());
        asm(p, "laser_cooling_casing", GTAABlocks.LASER_COOLING_CASING.asStack(2), GTMaterials.HSSE, ZPM,
                GTMaterials.Iridium, 4, null, null, 0, GTItems.ELECTRIC_PUMP_ZPM.asStack(), dust, GTMaterials.Ice, 16);
        asm(p, "antifreeze_heatproof_casing", GTAABlocks.ANTIFREEZE_HEATPROOF_CASING.asStack(2), GTMaterials.HSSE, ZPM,
                GTMaterials.Osmiridium, 4, null, null, 0, plate, GTMaterials.TungstenCarbide, 2, dust, GTMaterials.Ice, 8);
        asm(p, "molybdenum_disilicide_coil", GTAABlocks.MOLYBDENUM_DISILICIDE_COIL.asStack(2), GTMaterials.NaquadahAlloy, UV,
                null, 0, null, GTMaterials.Naquadah, 4 * INGOT, dust, GTMaterials.MolybdenumDisilicide, 16);
        asm(p, "chemically_resistant_casing", GTAABlocks.CHEMICALLY_RESISTANT_CASING.asStack(2), GTMaterials.Tritanium, UHV,
                GTMaterials.Polybenzimidazole, 6, null, null, 0, plate, GTMaterials.Polytetrafluoroethylene, 2);
    }

    /**
     * GTAA's own versions of casings GT: Nexus also adds (textures from GT: New Horizons). Tiers follow the earliest
     * GTAA machine that needs each one: Red Steel MV, Radiant Naquadah Alloy IV, Molecular UV, Dimensionally
     * Transcendent UHV, Infinite Spacetime Energy Boundary UEV.
     */
    private static void ownCasings(Consumer<FinishedRecipe> provider) {
        fieldGenerators(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("red_steel_casing"))
                .inputItems(plate, GTMaterials.RedSteel, 6).inputItems(frameGt, GTMaterials.Steel)
                .circuitMeta(6)
                .outputItems(GTAABlocks.RED_STEEL_CASING.asStack(2))
                .duration(50).EUt(VA[LV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("radiant_naquadah_alloy_casing"))
                .inputItems(plate, GTMaterials.Naquadah, 6).inputItems(frameGt, GTMaterials.TungstenSteel)
                .circuitMeta(6)
                .outputItems(GTAABlocks.RADIANT_NAQUADAH_ALLOY_CASING.asStack(2))
                .duration(50).EUt(VA[IV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("molecular_casing"))
                .inputItems(plate, GTMaterials.Osmiridium, 6).inputItems(frameGt, GTMaterials.NaquadahAlloy)
                .inputItems(GTItems.FIELD_GENERATOR_ZPM)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(2 * INGOT))
                .circuitMeta(6)
                .outputItems(GTAABlocks.MOLECULAR_CASING.asStack(2))
                .duration(100).EUt(VA[ZPM]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("dimensionally_transcendent_casing"))
                .inputItems(plate, GTMaterials.Neutronium, 6).inputItems(frameGt, GTMaterials.Tritanium)
                .inputItems(GTItems.FIELD_GENERATOR_UV, 2)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(4 * INGOT))
                .circuitMeta(6)
                .outputItems(GTAABlocks.DIMENSIONALLY_TRANSCENDENT_CASING.asStack(2))
                .duration(200).EUt(VA[UV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("infinite_spacetime_energy_boundary_casing"))
                .inputItems(plateDense, GTMaterials.Neutronium, 4).inputItems(frameGt, GTMaterials.Neutronium)
                .inputItems(GTItems.FIELD_GENERATOR_UHV, 2).inputItems(CustomTags.UHV_CIRCUITS, 2)
                .inputFluids(GTMaterials.Naquadria.getFluid(4 * INGOT))
                .circuitMeta(6)
                .outputItems(GTAABlocks.INFINITE_SPACETIME_ENERGY_BOUNDARY_CASING.asStack(2))
                .duration(400).EUt(VA[UHV]).save(provider);
    }


    /**
     * GTAA's 27 Field Generators (the Strange Matter Aggregator's ring blocks): tiers 0-2 at UHV, 3-5 at UEV, 6-8 at
     * UIV, 2 per craft, programmed circuit 1-3 = tier within the band. Spacetime Compression takes Gravi Stars, Stabilisation sensors, Time Acceleration emitters.
     */
    private static void fieldGenerators(Consumer<FinishedRecipe> provider) {
        int[] volt = { UHV, UEV, UIV };
        Item[] fieldGen = { GTItems.FIELD_GENERATOR_UHV.get(), GTItems.FIELD_GENERATOR_UEV.get(), GTItems.FIELD_GENERATOR_UIV.get() };
        Item[] sensor = { GTItems.SENSOR_UHV.get(), GTItems.SENSOR_UEV.get(), GTItems.SENSOR_UIV.get() };
        Item[] emitter = { GTItems.EMITTER_UHV.get(), GTItems.EMITTER_UEV.get(), GTItems.EMITTER_UIV.get() };
        var circuits = java.util.List.of(CustomTags.UHV_CIRCUITS, CustomTags.UEV_CIRCUITS, CustomTags.UIV_CIRCUITS);
        var fluids = new com.gregtechceu.gtceu.api.data.chemical.material.Material[] { GTMaterials.SolderingAlloy,
                GTMaterials.Naquadria, GTMaterials.Neutronium };
        for (int f = 0; f < 3; f++)
            for (int t = 0; t < 9; t++) {
                int band = t / 3, n = t % 3 + 1;
                Item part = f == 0 ? GTItems.GRAVI_STAR.get() : f == 1 ? sensor[band] : emitter[band];
                var b = ASSEMBLER_RECIPES.recipeBuilder(id(GTAABlocks.FIELD_GENERATOR_FAMILIES[f] + "_tier_" + t))
                        .inputItems(frameGt, GTMaterials.Neutronium)
                        .inputItems(plateDense, GTMaterials.Neutronium, 2 + 2 * band)
                        .inputItems(fieldGen[band], n)
                        .inputItems(part, n)
                        .inputItems(circuits.get(band), n)
                        // the three tiers of a band differ only in counts, which GTCEu's lookup treats as one recipe
                        .circuitMeta(n);
                if (band == 2) b.inputItems(com.omnicrox.gtaa.common.data.GTAAItems.NUCLEAR_STAR.get(), n);
                b.inputFluids(fluids[band].getFluid(2 * n * INGOT))
                        .outputItems(GTAABlocks.FIELD_GENERATORS[f][t].asStack(2))
                        .duration(200 * (t + 1)).EUt(VA[volt[band]]).save(provider);
            }
    }
}
