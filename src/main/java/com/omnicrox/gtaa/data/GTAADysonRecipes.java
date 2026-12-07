package com.omnicrox.gtaa.data;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;
import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.common.data.GTAABlocks;
import com.omnicrox.gtaa.common.data.GTAADysonMachines;
import com.omnicrox.gtaa.common.data.GTAAItems;
import com.omnicrox.gtaa.common.data.GTAARecipeTypes;
import com.omnicrox.gtaa.common.machine.multiblock.dsp.DspLauncherMachine;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import java.util.function.Consumer;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.ASSEMBLER_RECIPES;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.ASSEMBLY_LINE_RECIPES;
import static com.omnicrox.gtaa.data.GTAABecRecipes.fluid;
import static com.omnicrox.gtaa.data.GTAABecRecipes.modItem;
import static com.omnicrox.gtaa.data.GTAABecRecipes.p;

/**
 * Dyson Sphere Program recipes, after Twist Space Technology's DSPRecipePool (GPL-3.0, by Nxer). GT New Horizons
 * tiers are mapped by number (GTNH UMV = UXV here, GTNH UXV = OpV); TST's Space Assembler / Crystalline Infinitier /
 * Photonic recipes run in the Space Assembler here. Items the pack doesn't have are swapped for the nearest one:
 * Lightweight Plate -> dense Tritanium plate, High Energy Flow Circuit -> UHV circuit, Nuclear Star -> Gravi-Star,
 * Graphene wire -> Graphene foil, the best silicon wafer -> Neutronium wafer.
 */
public final class GTAADysonRecipes {

    private GTAADysonRecipes() {}

    private static net.minecraft.resources.ResourceLocation id(String path) {
        return GTAA.id("dyson_sphere_program/" + path);
    }

    private static final String[] CN = { "gtca:cosmic_neutronium", "gtna:cosmic_neutronium" };
    private static final String[] TM = { "gtna:transcendent_metal", "gtceu:tritanium" };

    private static FluidStack solder(int amount) {
        return fluid(amount, GTMaterials.SolderingAlloy, "gtna:mutated_living_solder");
    }

    private static FluidStack plasma(Material m, int amount) {
        // GTCEu throws when a material has no plasma (hydrogen plasma comes from an add-on): fall back to the gas
        FluidStack f = null;
        try {
            f = m.getFluid(FluidStorageKeys.PLASMA, amount);
        } catch (IllegalArgumentException ignored) {}
        return f == null || f.isEmpty() ? m.getFluid(amount) : f;
    }

    private static ItemStack lightweight(int n) {
        return p(plateDense, n, "gtceu:tritanium");
    }

    private static ItemStack lens(int n) {
        return modItem("gtna:laser_lens_special", n, p(lens, n, "gtceu:nether_star", "gtceu:diamond"));
    }

    private static ItemStack tesseract(int n) {
        return modItem("gtna:tesseract", n, GTItems.QUANTUM_STAR.asStack(n));
    }

    private static ItemStack energisedTesseract(int n) {
        return modItem("gtna:energised_tesseract", n, modItem("gtna:tesseract", n * 2, GTItems.GRAVI_STAR.asStack(n)));
    }

    private static ItemStack eternalSingularity(int n) {
        return modItem("avaritia:eternal_singularity", n, GTItems.GRAVI_STAR.asStack(n * 4));
    }

    private static ItemStack graphene(int n) {
        return p(foil, Math.min(64, n * 4), "gtceu:graphene");
    }

    private static GTRecipeBuilder space(String name, int moduleTier) {
        return GTAARecipeTypes.SPACE_ASSEMBLER.recipeBuilder(id(name)).addData(GTAARecipeTypes.MODULE_TIER, moduleTier);
    }

    public static void init(Consumer<FinishedRecipe> provider) {
        launches(provider);
        controllers(provider);
        materials(provider);
        sails(provider);
        frames(provider);
        vehicles(provider);
        lensesAndWarpers(provider);
        antimatter(provider);
    }

    // ---------------- the antimatter chain: Critical Photons -> Antimatter -> fuel rods -> GTNA's Artificial Star ----------------

    private static void antimatter(Consumer<FinishedRecipe> provider) {
        GTAARecipeTypes.QUANTUM_INVERSION.recipeBuilder(id("antimatter"))
                .inputItems(GTAAItems.CRITICAL_PHOTON.asStack(2))
                .outputItems(GTAAItems.ANTIMATTER.asStack())
                .outputFluids(plasma(GTMaterials.Hydrogen, 1000))
                .duration(10240).EUt(16000).save(provider);
        GTAARecipeTypes.QUANTUM_INVERSION.recipeBuilder(id("core_element"))
                .notConsumable(GTAAItems.MATTER_RECOMBINATOR.asStack())
                .inputItems(GTItems.ENERGY_MODULE.asStack())  // TST uses GT5U's Zero Point Module; GTCEu's has no recipe
                .inputFluids(fluid(1, GTMaterials.Neutronium, "gtna:excited_dimensionally_transcendent_stellar_catalyst",
                        "gtna:dimensionally_transcendent_stellar_catalyst"))
                .chancedOutput(GTAAItems.ENERGY_SHARD.asStack(), 9990, 0)
                .chancedOutput(GTAAItems.CORE_ELEMENT.asStack(), 10, 0)
                .duration(1200).EUt(VA[MAX]).save(provider);

        // Matter Recombinator: Miracle Top (Twist's numbers: 1.14%, 11.4% and 51.4%)
        String[][] nanites = { { "gtna:white_dwarf_matter_nanites", "gtna:black_dwarf_matter_nanites" },
                { "gtna:eternity_nanites", "gtna:universium_nanites" }, { "gtna:eternity_nanites", "gtna:universium_nanites" } };
        int[] chance = { 114, 1140, 5140 };
        int[] tier = { UXV, OpV, MAX };
        for (int i = 0; i < 3; i++) {
            var b = GTAARecipeTypes.MIRACLE_TOP.recipeBuilder(id("matter_recombinator_" + (i + 1))).circuitMeta(11)
                    .inputItems(GTItems.FIELD_GENERATOR_UXV.asStack(4))
                    .inputItems(GTItems.EMITTER_UXV.asStack(8))
                    .inputItems(GTAAItems.GRAVITATIONAL_LENS.asStack(32))
                    .inputItems(lens(16))
                    .inputItems(i < 2 ? p(plate, 64, "gtna:void", "gtceu:neutronium")
                            : p(plate, 16, "gtna:magnetohydrodynamically_constrained_star_matter", "gtceu:neutronium"));
            for (String n : nanites[i]) b.inputItems(modItem(n, 1, p(dust, 4, "gtceu:neutronium")));
            b.inputFluids(fluid(100, GTMaterials.Neutronium, "gtna:excited_dimensionally_transcendent_stellar_catalyst",
                            "gtna:dimensionally_transcendent_stellar_catalyst"))
                    .chancedOutput(GTAAItems.MATTER_RECOMBINATOR.asStack(), chance[i], 0)
                    .duration(i == 0 ? 4000 : 6000).EUt(VA[tier[i]]).save(provider);
        }

        // Antimatter Fuel Rods (Twist: Space Assembler)
        ItemStack constrainer = modItem("gtna:annihilation_constrainer", 1, GTAAItems.NUCLEAR_STAR.asStack());
        space("antimatter_fuel_rod_2", 3).circuitMeta(21)
                .inputItems(constrainer.copy())
                .inputItems(GTAAItems.ANTIMATTER.asStack(32))
                .inputItems(tesseract(1))
                .inputItems(GTAAItems.STELLAR_CONSTRUCTION_FRAME_MATERIAL.asStack(6))
                .inputItems(p(foil, 64, "gtna:space_time", "gtceu:neutronium"))
                .inputFluids(plasma(GTMaterials.Hydrogen, 32000))
                .outputItems(GTAAItems.ANTIMATTER_FUEL_ROD.asStack(2))
                .duration(640).EUt(VA[UEV]).save(provider);
        space("antimatter_fuel_rod_8", 3).circuitMeta(22)
                .inputItems(constrainer.copy())
                .inputItems(GTAAItems.ANTIMATTER.asStack(64))
                .inputItems(tesseract(1))
                .inputItems(GTAAItems.STELLAR_CONSTRUCTION_FRAME_MATERIAL.asStack(16))
                .inputItems(p(foil, 16, "gtna:shirabon", "gtceu:neutronium"))
                .inputFluids(plasma(GTMaterials.Hydrogen, 64000))
                .inputFluids(fluid(576, GTMaterials.Neutronium, "gtna:spatial_fluid"))
                .inputFluids(fluid(576, GTMaterials.Neutronium, "gtna:temporal_fluid"))
                .outputItems(GTAAItems.ANTIMATTER_FUEL_ROD.asStack(8))
                .duration(640).EUt(VA[UEV]).save(provider);
        space("antimatter_fuel_rod_64", 3).circuitMeta(23)
                .inputItems(constrainer.copy())
                .inputItems(GTAAItems.ANTIMATTER.asStack(128))
                .inputItems(modItem("gtna:timepiece", 1, tesseract(4)))
                .inputItems(GTAAItems.STELLAR_CONSTRUCTION_FRAME_MATERIAL.asStack(64))
                .inputItems(p(foil, 6, "gtna:magnetohydrodynamically_constrained_star_matter", "gtceu:neutronium"))
                .inputFluids(plasma(GTMaterials.Hydrogen, 128000))
                .outputItems(GTAAItems.ANTIMATTER_FUEL_ROD.asStack(64))
                .duration(640).EUt(VA[UEV]).save(provider);

        // GTNA's Artificial Star burns them (EU/t in the common config)
        var star = com.gregtechceu.gtceu.api.registry.GTRegistries.RECIPE_TYPES.get(
                new net.minecraft.resources.ResourceLocation("gtna", "annihilate_generator"));
        if (star == null) return;
        star.recipeBuilder(id("star/antimatter_fuel_rod"))
                .inputItems(GTAAItems.ANTIMATTER_FUEL_ROD.asStack())
                .chancedOutput(GTAAItems.STELLAR_CONSTRUCTION_FRAME_MATERIAL.asStack(), 2500, 0)
                .EUt(-com.omnicrox.gtaa.config.GTAACommonConfig.STAR_ANTIMATTER_ROD_EUT.get()).duration(200).save(provider);
        star.recipeBuilder(id("star/strange_annihilation_fuel_rod"))
                .inputItems(GTAAItems.STRANGE_ANNIHILATION_FUEL_ROD.asStack())
                .chancedOutput(GTAAItems.STELLAR_CONSTRUCTION_FRAME_MATERIAL.asStack(), 5000, 0)
                .EUt(-com.omnicrox.gtaa.config.GTAACommonConfig.STAR_STRANGE_ROD_EUT.get()).duration(200).save(provider);
        star.recipeBuilder(id("star/antimatter"))
                .inputItems(GTAAItems.ANTIMATTER.asStack())
                .EUt(-com.omnicrox.gtaa.config.GTAACommonConfig.STAR_ANTIMATTER_EUT.get()).duration(200).save(provider);
    }

    // ---------------- what the Launch Site shows in JEI (the machine runs its own logic) ----------------

    private static void launches(Consumer<FinishedRecipe> provider) {
        // Receiving Station in Critical Photon mode; Strange Matter Aggregator with Twist's Antimatter items in its buses
        GTAARecipeTypes.DSP_RECEIVE.recipeBuilder(id("receive_critical_photon"))
                .outputItems(GTAAItems.CRITICAL_PHOTON.asStack())
                .duration(20).save(provider);
        ItemStack constrainer = modItem("gtna:annihilation_constrainer", 1, GTAAItems.NUCLEAR_STAR.asStack());
        long smaEUt = com.omnicrox.gtaa.common.machine.multiblock.tst.StrangeMatterAggregatorMachine.BASE_EUT;
        GTAARecipeTypes.STRANGE_MATTER_AGGREGATOR.recipeBuilder(id("aggregate_antimatter_fuel_rod"))
                .inputItems(GTAAItems.ANTIMATTER.asStack()).inputItems(constrainer.copy())
                .inputItems(GTAAItems.STELLAR_CONSTRUCTION_FRAME_MATERIAL.asStack()).inputItems(tesseract(1))
                .inputFluids(plasma(GTMaterials.Hydrogen, 1000))
                .outputItems(GTAAItems.ANTIMATTER_FUEL_ROD.asStack())
                .duration(2400).EUt(smaEUt).save(provider);
        GTAARecipeTypes.STRANGE_MATTER_AGGREGATOR.recipeBuilder(id("aggregate_strange_annihilation_fuel_rod"))
                .inputItems(GTAAItems.ANTIMATTER.asStack()).inputItems(constrainer.copy())
                .inputItems(GTAAItems.STELLAR_CONSTRUCTION_FRAME_MATERIAL.asStack()).inputItems(tesseract(1))
                .inputItems(GTAAItems.CORE_ELEMENT.asStack())
                .inputFluids(plasma(GTMaterials.Hydrogen, 1000))
                .outputItems(GTAAItems.STRANGE_ANNIHILATION_FUEL_ROD.asStack())
                .duration(2400).EUt(smaEUt).save(provider);
        GTAARecipeTypes.DSP_LAUNCH.recipeBuilder(id("launch_solar_sail"))
                .inputItems(GTAAItems.SOLAR_SAIL.asStack())
                .duration(DspLauncherMachine.SAIL_TICKS).EUt(DspLauncherMachine.SAIL_EUT).save(provider);
        GTAARecipeTypes.DSP_LAUNCH.recipeBuilder(id("launch_small_launch_vehicle"))
                .inputItems(GTAAItems.SMALL_LAUNCH_VEHICLE.asStack())
                .chancedOutput(GTAAItems.EMPTY_SMALL_LAUNCH_VEHICLE.asStack(), 9900, 0)
                .duration(DspLauncherMachine.NODE_TICKS).EUt(DspLauncherMachine.NODE_EUT).save(provider);
    }

    // ---------------- controllers ----------------

    private static void controllers(Consumer<FinishedRecipe> provider) {
        ASSEMBLY_LINE_RECIPES.recipeBuilder(id("ray_receiving_station"))
                .inputItems(GTItems.ULTIMATE_BATTERY.asStack())
                .inputItems(p(frameGt, 64, CN))
                .inputItems(CustomTags.UHV_CIRCUITS, 64)
                .inputItems(CustomTags.UXV_CIRCUITS, 64)
                .inputItems(GTItems.SENSOR_UEV.asStack(64))
                .inputItems(GTItems.SENSOR_UEV.asStack(64))
                .inputItems(GTItems.EMITTER_UEV.asStack(64))
                .inputItems(GTItems.EMITTER_UEV.asStack(64))
                .inputItems(GTAAItems.STELLAR_CONSTRUCTION_FRAME_MATERIAL.asStack(64))
                .inputItems(GTItems.FIELD_GENERATOR_UEV.asStack(64))
                .inputItems(p(wireGtHex, 64, "gtceu:ruthenium_trinium_americium_neutronate"))
                .inputItems(lens(64))
                .inputItems(GTAAItems.SPACE_WARPER.asStack(64))
                .inputItems(GTAABlocks.SE_BASE_CASING.asStack(64))
                .inputItems(GTAABlocks.SE_CONCRETE_FLOOR.asStack(64))
                .inputFluids(solder(1_179_648))
                .inputFluids(GTMaterials.UUMatter.getFluid(1_024_000))
                .inputFluids(fluid(8_192_000, GTMaterials.Helium, "thermal:cryotheum", "gtna:cryotheum"))
                .inputFluids(fluid(147_456, GTMaterials.Neutronium, CN))
                .outputItems(GTAADysonMachines.DYSON_SPHERE_RAY_RECEIVING_STATION.asStack())
                .duration(48000).EUt(VA[UIV]).save(provider);

        ASSEMBLY_LINE_RECIPES.recipeBuilder(id("launch_site"))
                .inputItems(modItem("ad_astra:launch_pad", 64, GTAABlocks.SE_CONCRETE_FLOOR.asStack(64)))
                .inputItems(p(frameGt, 64, CN))
                .inputItems(GTItems.FIELD_GENERATOR_UEV.asStack(64))
                .inputItems(CustomTags.UXV_CIRCUITS, 64)
                .inputItems(GTItems.ELECTRIC_MOTOR_UEV.asStack(64))
                .inputItems(GTItems.ELECTRIC_PISTON_UEV.asStack(64))
                .inputItems(GTItems.ROBOT_ARM_UEV.asStack(64))
                .inputItems(GTItems.SENSOR_UEV.asStack(64))
                .inputItems(GTAAItems.STELLAR_CONSTRUCTION_FRAME_MATERIAL.asStack(64))
                .inputItems(p(wireGtHex, 64, "gtceu:ruthenium_trinium_americium_neutronate"))
                .inputItems(p(gear, 32, "gtna:infinity", "gtceu:neutronium"))
                .inputItems(lightweight(64))
                .inputItems(GTBlocks.HIGH_POWER_CASING.asStack(64))
                .inputItems(GTAABlocks.SE_BASE_CASING.asStack(64))
                .inputItems(GTAABlocks.SE_CONCRETE_FLOOR.asStack(64))
                .inputFluids(solder(1_179_648))
                .inputFluids(GTMaterials.UUMatter.getFluid(128_000))
                .inputFluids(fluid(1_024_000, GTMaterials.Helium, "gtna:super_coolant", "gtca:super_coolant"))
                .inputFluids(fluid(147_456, GTMaterials.Neutronium, CN))
                .outputItems(GTAADysonMachines.DYSON_SPHERE_LAUNCH_SITE.asStack())
                .duration(48000).EUt(VA[UIV]).save(provider);
    }

    // ---------------- Stellar Construction Frame Material ----------------

    private static void materials(Consumer<FinishedRecipe> provider) {
        ItemStack nanite = modItem("gtna:neutronium_nanites", 1, p(dust, 16, "gtceu:neutronium"));
        space("stellar_construction_frame_material_1", 2).circuitMeta(21)
                .inputItems(p(frameGt, 64, CN))
                .inputItems(lightweight(6))
                .inputItems(p(plateDense, 16, "gtca:cosmic_plutonium", "gtceu:plutonium"))
                .inputItems(nanite.copy())
                .inputFluids(solder(2304))
                .inputFluids(fluid(2592, GTMaterials.Titanium, "gtna:astral_titanium"))
                .inputFluids(fluid(2592, GTMaterials.Tungsten, "gtna:celestial_tungsten", "gtca:celestial_tungsten"))
                .outputItems(GTAAItems.STELLAR_CONSTRUCTION_FRAME_MATERIAL.asStack(1))
                .duration(2560).EUt(VA[UEV]).save(provider);
        space("stellar_construction_frame_material_4", 2).circuitMeta(22)
                .inputItems(p(frameGt, 64, CN))
                .inputItems(lightweight(9))
                .inputItems(p(plateDense, 8, "gtna:space_time", "gtceu:neutronium"))
                .inputItems(nanite.copy())
                .inputFluids(solder(2304))
                .inputFluids(fluid(2592, GTMaterials.Titanium, "gtna:astral_titanium"))
                .inputFluids(fluid(2592, GTMaterials.Tungsten, "gtna:celestial_tungsten", "gtca:celestial_tungsten"))
                .outputItems(GTAAItems.STELLAR_CONSTRUCTION_FRAME_MATERIAL.asStack(4))
                .duration(1280).EUt(VA[UEV]).save(provider);
        space("stellar_construction_frame_material_32", 3).circuitMeta(23)
                .inputItems(p(frameGt, 48, TM))
                .inputItems(lightweight(36))
                .inputItems(energisedTesseract(12))
                .inputItems(p(plateDense, 12, "gtna:eternity", "gtceu:neutronium"))
                .inputItems(nanite.copy())
                .inputFluids(fluid(4608, GTMaterials.Neutronium, "gtna:raw_star_matter"))
                .inputFluids(fluid(10368, GTMaterials.Titanium, "gtna:astral_titanium"))
                .inputFluids(fluid(10368, GTMaterials.Tungsten, "gtna:celestial_tungsten", "gtca:celestial_tungsten"))
                .outputItems(GTAAItems.STELLAR_CONSTRUCTION_FRAME_MATERIAL.asStack(32))
                .duration(1280).EUt(VA[UEV]).save(provider);
    }

    // ---------------- Solar Sails (TST: Crystalline Infinitier) ----------------

    private static void sails(Consumer<FinishedRecipe> provider) {
        space("solar_sail_3", 2)
                .inputItems(CustomTags.UHV_CIRCUITS, 64)
                .inputItems(graphene(16))
                .inputItems(GTItems.NEUTRONIUM_WAFER.asStack(16))
                .inputItems(GTItems.EMITTER_UEV.asStack(16))
                .inputFluids(GTMaterials.Silicon.getFluid(147_456))
                .inputFluids(fluid(9216, GTMaterials.Tritanium, TM))
                .outputItems(GTAAItems.SOLAR_SAIL.asStack(3))
                .duration(12000).EUt(VA[UXV]).save(provider);
        space("solar_sail_9", 2)
                .inputItems(CustomTags.UIV_CIRCUITS, 24)
                .inputItems(graphene(32))
                .inputItems(GTItems.NEUTRONIUM_WAFER.asStack(12))
                .inputItems(GTItems.EMITTER_UIV.asStack(12))
                .inputFluids(GTMaterials.Silicon.getFluid(294_912))
                .inputFluids(fluid(6912, GTMaterials.Neutronium, "gtna:space_time"))
                .outputItems(GTAAItems.SOLAR_SAIL.asStack(9))
                .duration(18000).EUt(VA[UXV]).save(provider);
        space("solar_sail_27", 3)
                .inputItems(CustomTags.UXV_CIRCUITS, 16)
                .inputItems(graphene(64))
                .inputItems(GTItems.NEUTRONIUM_WAFER.asStack(8))
                .inputItems(GTItems.EMITTER_UXV.asStack(8))
                .inputFluids(GTMaterials.Silicon.getFluid(589_824))
                .inputFluids(fluid(2304, GTMaterials.Neutronium, "gtna:primordial_matter"))
                .inputFluids(fluid(2304, GTMaterials.Neutronium, "gtna:eternity"))
                .outputItems(GTAAItems.SOLAR_SAIL.asStack(27))
                .duration(30000).EUt(VA[UXV]).save(provider);
        space("solar_sail_128", 3)
                .inputItems(CustomTags.OpV_CIRCUITS, 8)
                .inputItems(graphene(64))
                .inputItems(GTItems.NEUTRONIUM_WAFER.asStack(6))
                .inputItems(GTItems.EMITTER_OpV.asStack(2))
                .inputFluids(GTMaterials.Silicon.getFluid(1_179_648))
                .inputFluids(fluid(1152, GTMaterials.Neutronium, "gtna:magnetohydrodynamically_constrained_star_matter"))
                .inputFluids(fluid(1152, GTMaterials.Neutronium, "gtna:universium"))
                .outputItems(GTAAItems.SOLAR_SAIL.asStack(128))
                .duration(24000).EUt(VA[OpV]).save(provider);
    }

    // ---------------- Dyson Sphere Frame Components ----------------

    private static void frames(Consumer<FinishedRecipe> provider) {
        space("dyson_sphere_frame_component_1", 2)
                .inputItems(GTAAItems.STELLAR_CONSTRUCTION_FRAME_MATERIAL.asStack(18))
                .inputItems(GTAAItems.SOLAR_SAIL.asStack(18))
                .inputItems(modItem("gtna:optical_mainframe", 18, modItem("gtca:optical_mainframe", 18, GTItems.GRAVI_STAR.asStack(18))))
                .inputItems(eternalSingularity(6))
                .inputItems(CustomTags.UHV_CIRCUITS, 64)
                .inputItems(GTItems.ELECTRIC_MOTOR_UEV.asStack(64))
                .inputItems(GTItems.FIELD_GENERATOR_UEV.asStack(32))
                .inputItems(GTItems.EMITTER_UEV.asStack(32))
                .inputFluids(fluid(18432, GTMaterials.Tritanium, TM))
                .outputItems(GTAAItems.DYSON_SPHERE_FRAME_COMPONENT.asStack(1))
                .duration(6000).EUt(VA[UEV]).save(provider);
        space("dyson_sphere_frame_component_3", 2)
                .inputItems(GTAAItems.STELLAR_CONSTRUCTION_FRAME_MATERIAL.asStack(18))
                .inputItems(GTAAItems.SOLAR_SAIL.asStack(18))
                .inputItems(CustomTags.UXV_CIRCUITS, 15)
                .inputItems(eternalSingularity(6))
                .inputItems(CustomTags.UHV_CIRCUITS, 64)
                .inputItems(GTItems.ELECTRIC_MOTOR_UIV.asStack(32))
                .inputItems(GTItems.FIELD_GENERATOR_UIV.asStack(16))
                .inputItems(GTItems.EMITTER_UIV.asStack(16))
                .inputFluids(fluid(18432, GTMaterials.Neutronium, "gtna:space_time"))
                .outputItems(GTAAItems.DYSON_SPHERE_FRAME_COMPONENT.asStack(3))
                .duration(12000).EUt(VA[UEV]).save(provider);
        space("dyson_sphere_frame_component_9", 3)
                .inputItems(GTAAItems.STELLAR_CONSTRUCTION_FRAME_MATERIAL.asStack(18))
                .inputItems(GTAAItems.SOLAR_SAIL.asStack(18))
                .inputItems(CustomTags.OpV_CIRCUITS, 12)
                .inputItems(eternalSingularity(6))
                .inputItems(CustomTags.UHV_CIRCUITS, 64)
                .inputItems(GTItems.ELECTRIC_MOTOR_UXV.asStack(16))
                .inputItems(GTItems.FIELD_GENERATOR_UXV.asStack(8))
                .inputItems(GTItems.EMITTER_UXV.asStack(8))
                .inputFluids(fluid(18432, GTMaterials.Neutronium, "gtna:eternity"))
                .inputFluids(fluid(9216, GTMaterials.Neutronium, "gtna:spatial_fluid"))
                .inputFluids(fluid(9216, GTMaterials.Neutronium, "gtna:temporal_fluid"))
                .inputFluids(fluid(4608, GTMaterials.Neutronium, "gtna:raw_star_matter"))
                .outputItems(GTAAItems.DYSON_SPHERE_FRAME_COMPONENT.asStack(9))
                .duration(6000).EUt(VA[UEV]).save(provider);
        space("dyson_sphere_frame_component_27", 3)
                .inputItems(GTAAItems.STELLAR_CONSTRUCTION_FRAME_MATERIAL.asStack(18))
                .inputItems(GTAAItems.SOLAR_SAIL.asStack(18))
                .inputItems(CustomTags.OpV_CIRCUITS, 6)
                .inputItems(eternalSingularity(6))
                .inputItems(CustomTags.UHV_CIRCUITS, 64)
                .inputItems(GTItems.ELECTRIC_MOTOR_OpV.asStack(8))
                .inputItems(GTItems.FIELD_GENERATOR_OpV.asStack(4))
                .inputItems(GTItems.EMITTER_OpV.asStack(4))
                .inputFluids(fluid(4608, GTMaterials.Neutronium, "gtna:magnetohydrodynamically_constrained_star_matter"))
                .inputFluids(fluid(18432, GTMaterials.Neutronium, "gtna:universium"))
                .outputItems(GTAAItems.DYSON_SPHERE_FRAME_COMPONENT.asStack(27))
                .duration(6000).EUt(VA[UEV]).save(provider);
    }

    // ---------------- Small Launch Vehicles ----------------

    private static void vehicles(Consumer<FinishedRecipe> provider) {
        space("empty_small_launch_vehicle", 3)
                .inputItems(modItem("ad_astra:rocket_nose_cone", 1, p(rotor, 4, "gtceu:tritanium")))
                .inputItems(p(frameGt, 16, TM))
                .inputItems(GTAAItems.SPACE_WARPER.asStack(16))
                .inputItems(CustomTags.UXV_CIRCUITS, 32)
                .inputItems(GTAAItems.STELLAR_CONSTRUCTION_FRAME_MATERIAL.asStack(32))
                .inputItems(lightweight(32))
                .inputItems(modItem("ad_astra:calorite_engine", 4, GTItems.ELECTRIC_PUMP_UEV.asStack(4)))
                .inputFluids(solder(576))
                .inputFluids(fluid(576, GTMaterials.Polybenzimidazole, "gtapexadditions:radox_polymer", "gtna:radox_polymer"))
                .inputFluids(fluid(18432, GTMaterials.Neutronium, "gtna:infinity"))
                .inputFluids(GTMaterials.UUMatter.getFluid(256_000))
                .outputItems(GTAAItems.EMPTY_SMALL_LAUNCH_VEHICLE.asStack())
                .duration(24000).EUt(VA[UEV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("small_launch_vehicle"))
                .inputItems(GTAAItems.EMPTY_SMALL_LAUNCH_VEHICLE.asStack())
                .inputItems(GTAAItems.SPACE_WARPER.asStack())
                .inputItems(GTAAItems.DYSON_SPHERE_FRAME_COMPONENT.asStack(24))
                .inputItems(GTItems.GRAVI_STAR.asStack(16))
                .inputItems(modItem("gtna:stable_boson_containment_unit", 32, GTItems.QUANTUM_STAR.asStack(32)))
                .inputItems(CustomTags.OpV_CIRCUITS, 1)
                .inputFluids(plasma(GTMaterials.Hydrogen, 16000))
                .outputItems(GTAAItems.SMALL_LAUNCH_VEHICLE.asStack())
                .duration(12000).EUt(VA[UEV]).save(provider);
    }

    // ---------------- Gravitational Lens (TST: Beamcrafter) and Space Warper (TST: Photonic Quantum Master) ----------------

    private static void lensesAndWarpers(Consumer<FinishedRecipe> provider) {
        space("gravitational_lens", 2)
                .inputItems(GTAAItems.SPACE_WARPER.asStack())
                .inputItems(lens(4))
                .inputFluids(fluid(165_888, GTMaterials.Naquadria, "gtna:mysterious_crystal", "gtca:mysterious_crystal"))
                .outputItems(GTAAItems.GRAVITATIONAL_LENS.asStack(2))
                .duration(20).EUt(VA[UIV]).save(provider);

        space("space_warper_1", 3).circuitMeta(10)
                .inputItems(tesseract(16))
                .inputItems(energisedTesseract(16))
                .inputItems(eternalSingularity(1))
                .inputItems(GTItems.FIELD_GENERATOR_UEV.asStack(8))
                .inputItems(lens(16))
                .inputFluids(solder(9216))
                .inputFluids(GTMaterials.RutheniumTriniumAmericiumNeutronate.getFluid(2304))
                .outputItems(GTAAItems.SPACE_WARPER.asStack(1))
                .duration(10240).EUt(VA[UIV]).save(provider);
        space("space_warper_2", 3).circuitMeta(11)
                .inputItems(tesseract(12))
                .inputItems(energisedTesseract(12))
                .inputItems(eternalSingularity(1))
                .inputItems(GTItems.FIELD_GENERATOR_UIV.asStack(4))
                .inputItems(lens(8))
                .inputFluids(solder(4608))
                .inputFluids(fluid(1152, GTMaterials.RutheniumTriniumAmericiumNeutronate, "gtna:space_time"))
                .outputItems(GTAAItems.SPACE_WARPER.asStack(2))
                .duration(5120).EUt(VA[UXV]).save(provider);
        space("space_warper_4", 3).circuitMeta(12)
                .inputItems(tesseract(8))
                .inputItems(energisedTesseract(8))
                .inputItems(eternalSingularity(1))
                .inputItems(GTItems.FIELD_GENERATOR_UXV.asStack(2))
                .inputItems(lens(4))
                .inputFluids(solder(4608))
                .inputFluids(fluid(576, GTMaterials.RutheniumTriniumAmericiumNeutronate, "gtna:universium"))
                .outputItems(GTAAItems.SPACE_WARPER.asStack(4))
                .duration(2560).EUt(VA[OpV]).save(provider);
    }
}
