package com.omnicrox.gtaa.data;

import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.MarkerMaterials;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys;
import com.gregtechceu.gtceu.api.machine.multiblock.CleanroomType;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gregtechceu.gtceu.data.recipe.VanillaRecipeHelper;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;
import com.omnicrox.gtaa.common.beamline.Mask;
import com.omnicrox.gtaa.common.data.GTAABeamlineMachines;
import com.omnicrox.gtaa.common.data.GTAABlocks;
import com.omnicrox.gtaa.common.data.GTAAItems;
import com.omnicrox.gtaa.common.data.GTAAMachines;
import com.omnicrox.gtaa.common.data.GTAAMaterials;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.function.Consumer;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

/**
 * How everything in the beamline is made.
 * <p>
 * The accelerators, the Target Chamber and the mask chain follow GT New Horizons' recipes (gtnhlanth {@code RecipeLoader},
 * LGPL-3.0) at its tiers (IV to ZPM), with this pack's nearest materials where the original's do not exist; each such
 * swap is noted where it happens.
 * <p>
 * The collider and its relays are deliberately later and dearer than in GT New Horizons (the pack owner asked for a hard
 * end-game machine): two tiers up, on the Assembly Line with research, and fed by the pack's late machines (the
 * Dimensionally Transcendent Plasma Forge and the Transcendent Plasma Mixer). The original's ingredient lists
 * (NewHorizonsCoreMod {@code AssemblerRecipes.makeBeamcraftingRecipes}, tectech {@code ResearchStationAssemblyLine},
 * both GPL/LGPL) are the starting point.
 */
public final class GTAABeamlineRecipes {

    private GTAABeamlineRecipes() {}

    private static final int INGOT = 144;

    // ---- lookups: other mods' things by id; the first id that exists wins
    private static Item item(String... ids) {
        for (String id : ids) {
            Item i = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
            if (i != null && i != Items.AIR) return i;
        }
        return Items.AIR;
    }

    private static FluidStack fluid(int amount, String... ids) {
        for (String id : ids) {
            Fluid f = ForgeRegistries.FLUIDS.getValue(new ResourceLocation(id));
            if (f != null && f != Fluids.EMPTY) return new FluidStack(f, amount);
        }
        return null;
    }

    /** adds the item if it exists; a missing mod's ingredient is simply left out */
    private static GTRecipeBuilder in(GTRecipeBuilder b, Item item, int count) {
        return item == Items.AIR ? b : b.inputItems(new ItemStack(item, count));
    }

    private static GTRecipeBuilder in(GTRecipeBuilder b, FluidStack fluid) {
        return fluid == null ? b : b.inputFluids(fluid);
    }

    private static ItemStack stack(ItemLike item, int count) {
        return new ItemStack(item, count);
    }

    private static Item tiered(String what, int tier) {
        return item("gtceu:" + VN[tier].toLowerCase(java.util.Locale.ROOT) + "_" + what);
    }

    private static GTRecipeType type(String id, GTRecipeType fallback) {
        GTRecipeType t = GTRegistries.RECIPE_TYPES.get(new ResourceLocation(id));
        return t == null ? fallback : t;
    }

    private static String id(String name) {
        return "gtapexadditions:beamline/" + name;
    }

    public static void init(Consumer<FinishedRecipe> provider) {
        materials(provider);
        casings(provider);
        transport(provider);
        accelerators(provider);
        masks(provider);
        collider(provider);
    }

    // =====================================================================================================
    private static void materials(Consumer<FinishedRecipe> provider) {
        // Permalloy: 4 nickel, 1 iron, 1 molybdenum (the original's commented-out mixer recipe)
        MIXER_RECIPES.recipeBuilder(id("permalloy"))
                .inputItems(dust, GTMaterials.Nickel, 4).inputItems(dust, GTMaterials.Iron).inputItems(dust, GTMaterials.Molybdenum)
                .circuitMeta(4)
                .outputItems(dust, GTAAMaterials.PERMALLOY, 6)
                .duration(200).EUt(VA[EV]).save(provider);
        // Mu-metal: 9 permalloy, 1 copper, 1 chromium; the original smelts them straight to ingots at 4,500 K (EV).
        // Here they are mixed to dust first and the dust is blasted at that temperature.
        MIXER_RECIPES.recipeBuilder(id("mu_metal"))
                .inputItems(dust, GTAAMaterials.PERMALLOY, 9).inputItems(dust, GTMaterials.Copper).inputItems(dust, GTMaterials.Chromium)
                .circuitMeta(2)
                .outputItems(dust, GTAAMaterials.MU_METAL, 11)
                .duration(400).EUt(VA[EV]).save(provider);

        // Silane is a base chemical in GT New Horizons; here: silicon and hydrogen
        LARGE_CHEMICAL_RECIPES.recipeBuilder(id("silane"))
                .inputItems(dust, GTMaterials.Silicon).inputFluids(GTMaterials.Hydrogen.getFluid(4000))
                .circuitMeta(4)
                .outputFluids(GTAAMaterials.SILANE.getFluid(1000))
                .duration(300).EUt(VA[HV]).save(provider);
        // original: chloroform and hydrofluoric acid, which GTCEu already turns into tetrafluoroethylene; so from methane
        LARGE_CHEMICAL_RECIPES.recipeBuilder(id("fluoroform"))
                .inputFluids(GTMaterials.Methane.getFluid(1000), GTMaterials.Fluorine.getFluid(6000))
                .circuitMeta(3)
                .outputFluids(GTAAMaterials.FLUOROFORM.getFluid(1000), GTMaterials.HydrofluoricAcid.getFluid(3000))
                .duration(300).EUt(VA[EV]).save(provider);
        MIXER_RECIPES.recipeBuilder(id("nitrogen_plasma_silane_mix"))
                .inputFluids(GTMaterials.Nitrogen.getFluid(FluidStorageKeys.PLASMA, 4000), GTAAMaterials.SILANE.getFluid(2000))
                .outputFluids(GTAAMaterials.NITROGEN_PLASMA_SILANE_MIX.getFluid(6000))
                .duration(400).EUt(VA[IV]).save(provider);
        MIXER_RECIPES.recipeBuilder(id("fluoroform_oxygen_mix"))
                .inputFluids(GTAAMaterials.FLUOROFORM.getFluid(3000), GTMaterials.Oxygen.getFluid(4000))
                .outputFluids(GTAAMaterials.FLUOROFORM_OXYGEN_MIX.getFluid(5000))
                .duration(300).EUt(VA[EV]).save(provider);

        // Abyssal Alloy, GT++'s parts: stainless steel, tungsten carbide, nichrome, bronze (Incoloy MA956 and germanium
        // do not exist here), iodine and radon
        MIXER_RECIPES.recipeBuilder(id("abyssal_alloy"))
                .inputItems(dust, GTMaterials.StainlessSteel, 5).inputItems(dust, GTMaterials.TungstenCarbide, 5)
                .inputItems(dust, GTMaterials.Nichrome, 5).inputItems(dust, GTMaterials.Bronze, 5)
                .inputItems(dust, GTMaterials.Iodine, 1)
                .inputFluids(GTMaterials.Radon.getFluid(1000))
                .outputItems(dust, GTAAMaterials.ABYSSAL_ALLOY, 21)
                .duration(600).EUt(VA[UV]).save(provider);

        // ---- the collider's late-game feedstock, from the pack's own end-game machines
        GTRecipeType forge = type("gtna:plasma_forge", BLAST_RECIPES);
        GTRecipeType plasmaMixer = type("gtna:transcendent_plasma_mixer", MIXER_RECIPES);
        // liquid hydrogen: hydrogen crushed cold in the plasma forge
        GTRecipeBuilder lh = forge.recipeBuilder(id("liquid_hydrogen"))
                .inputFluids(GTMaterials.Hydrogen.getFluid(64_000))
                .outputFluids(GTMaterials.Hydrogen.getFluid(FluidStorageKeys.LIQUID, 16_000))
                .blastFurnaceTemp(10_800).duration(600).EUt(VA[UEV]);
        in(lh, fluid(100, "gtna:excited_dtpc"));
        FluidStack residue = fluid(50, "gtna:dimensionally_transcendent_residue");
        if (residue != null) lh.outputFluids(residue);
        lh.save(provider);
        // Pseudo Star
        GTRecipeBuilder star = forge.recipeBuilder(id("pseudo_star"))
                .inputItems(GTItems.GRAVI_STAR)
                .inputFluids(GTMaterials.Neutronium.getFluid(8 * INGOT))
                .outputItems(GTAAItems.PSEUDO_STAR)
                .blastFurnaceTemp(10_800).duration(1200).EUt(VA[UIV]);
        in(star, fluid(1000, "gtna:raw_star_matter"));
        in(star, fluid(100, "gtna:excited_dtrc"));
        star.save(provider);
        // Inactive Cosmic Solder
        GTRecipeBuilder solder = plasmaMixer.recipeBuilder(id("inactive_cosmic_solder"))
                .circuitMeta(7)
                .outputFluids(GTAAMaterials.INACTIVE_COSMIC_SOLDER.getFluid(4000))
                .duration(100).EUt(VA[UIV]);
        FluidStack living = fluid(4000, "gtna:mutated_living_solder");
        solder.inputFluids(living != null ? living : GTMaterials.SolderingAlloy.getFluid(4000));
        FluidStack cosmic = fluid(8 * INGOT, "gtca:cosmic_neutronium", "gtca:molten_cosmic_neutronium");
        solder.inputFluids(cosmic != null ? cosmic : GTMaterials.Neutronium.getFluid(8 * INGOT));
        if (plasmaMixer != MIXER_RECIPES) in(solder, fluid(INGOT, "gtna:space_time", "gtapexadditions:space_time"));
        solder.save(provider);
    }

    // =====================================================================================================
    private static void casings(Consumer<FinishedRecipe> provider) {
        // Shielded Accelerator Casing. Original: a Radiation Proof Machine Casing and 6 dense mu-metal plates;
        // this pack's radiation-proof casing is an end-game block, so: a steel casing lined with dense lead
        ASSEMBLER_RECIPES.recipeBuilder(id("shielded_accelerator_casing"))
                .inputItems(GTBlocks.CASING_STEEL_SOLID.asStack())
                .inputItems(plateDense, GTMaterials.Lead, 2)
                .inputItems(plateDense, GTAAMaterials.MU_METAL, 6)
                .circuitMeta(6)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(INGOT))
                .outputItems(GTAABlocks.SHIELDED_ACCELERATOR_CASING.asStack())
                .duration(800).EUt(VA[IV]).save(provider);
        // Accelerator Electrode Casing. Original: an advanced silver casing; here a silver frame
        ASSEMBLER_RECIPES.recipeBuilder(id("electrode_casing"))
                .inputItems(frameGt, GTMaterials.Silver)
                .inputItems(wireGtDouble, GTMaterials.Silver, 12)
                .inputItems(plateDense, GTMaterials.Gold, 6)
                .circuitMeta(6)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(2 * INGOT))
                .outputItems(GTAABlocks.ELECTRODE_CASING.asStack())
                .duration(800).EUt(VA[IV]).save(provider);
        // Capillary Exchange. Original insulator: mica insulator sheets; here mica plates... as dust: GTCEu's mica has only dust
        ASSEMBLER_RECIPES.recipeBuilder(id("capillary_exchange"))
                .inputItems(pipeTinyFluid, GTMaterials.TungstenSteel, 8)
                .inputItems(plateDouble, GTMaterials.Copper, 2)
                .inputItems(plate, GTMaterials.Titanium, 6)
                .inputItems(dust, GTMaterials.Mica, 4)
                .inputItems(GTItems.ELECTRIC_PUMP_LuV)
                .inputItems(dust, GTMaterials.Silver, 2)
                .inputFluids(GTMaterials.SiliconeRubber.getFluid(2 * INGOT))
                .outputItems(GTAAItems.CAPILLARY_EXCHANGE)
                .duration(400).EUt(VA[IV]).save(provider);
        ASSEMBLY_LINE_RECIPES.recipeBuilder(id("coolant_delivery_casing"))
                .inputItems(frameGt, GTMaterials.Aluminium)
                .inputItems(plate, GTMaterials.Copper, 6)
                .inputItems(pipeLargeFluid, GTMaterials.Naquadah, 2)
                .inputItems(GTItems.ELECTRIC_PUMP_LuV, 3)
                .inputItems(GTAAItems.CAPILLARY_EXCHANGE, 3)
                .inputItems(dust, GTMaterials.Mica, 6)
                .inputItems(wireGtSingle, GTMaterials.Tungsten)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(2 * INGOT), GTMaterials.Lubricant.getFluid(8 * INGOT))
                .outputItems(GTAABlocks.COOLANT_DELIVERY_CASING.asStack())
                .scannerResearch(b -> b.researchStack(GTBlocks.CASING_TUNGSTENSTEEL_PIPE.asStack()).duration(600).EUt(VA[IV]))
                .duration(1000).EUt(VA[LuV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("mm_lattice"))
                .inputItems(wireFine, GTAAMaterials.MU_METAL, 12)
                .inputItems(rod, GTMaterials.TungstenSteel, 4)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(INGOT))
                .outputItems(GTAAItems.MM_LATTICE)
                .duration(300).EUt(VA[EV]).save(provider);
        FLUID_SOLIDFICATION_RECIPES.recipeBuilder(id("shielded_accelerator_glass"))
                .inputItems(GTAAItems.MM_LATTICE, 4)
                .inputFluids(GTMaterials.BorosilicateGlass.getFluid(INGOT))
                .outputItems(GTAABlocks.SHIELDED_ACCELERATOR_GLASS.asStack())
                .duration(500).EUt(VA[IV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("niobium_cavity_casing"))
                .inputItems(frameGt, GTMaterials.Niobium)
                .inputItems(plate, GTMaterials.Niobium, 6)
                .inputFluids(GTMaterials.Helium.getFluid(2000))
                .outputItems(GTAABlocks.NIOBIUM_CAVITY_CASING.asStack())
                .duration(240).EUt(VA[IV]).save(provider);

        // Antenna Casings. Original superconductors: LuV and ZPM; circuits one tier above the recipe's
        ASSEMBLY_LINE_RECIPES.recipeBuilder(id("antenna_casing_t1"))
                .inputItems(frameGt, GTMaterials.Tungsten)
                .inputItems(plate, GTMaterials.Copper, 4)
                .inputItems(plate, GTAAMaterials.MU_METAL, 5)
                .inputItems(wireGtQuadruple, GTMaterials.IndiumTinBariumTitaniumCuprate, 4)
                .inputItems(CustomTags.ZPM_CIRCUITS, 4)
                .inputItems(GTItems.EMITTER_LuV, 6)
                .inputItems(wireFine, GTMaterials.Gold, 32)
                .inputItems(plateDense, GTMaterials.Electrum, 6)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(48 * INGOT), GTMaterials.Gold.getFluid(32 * INGOT), GTMaterials.Xenon.getFluid(2000))
                .outputItems(GTAABlocks.ANTENNA_CASING_T1.asStack())
                .scannerResearch(b -> b.researchStack(ChemicalHelper.get(block, GTMaterials.Niobium)).duration(1200).EUt(VA[IV]))
                .duration(600).EUt(VA[LuV]).save(provider);
        ASSEMBLY_LINE_RECIPES.recipeBuilder(id("antenna_casing_t2"))
                .inputItems(frameGt, GTMaterials.TungstenCarbide)
                .inputItems(plate, GTMaterials.Copper, 4)
                .inputItems(plate, GTAAMaterials.MU_METAL, 5)
                .inputItems(wireGtQuadruple, GTMaterials.UraniumRhodiumDinaquadide, 4)
                .inputItems(CustomTags.UV_CIRCUITS, 4)
                .inputItems(GTItems.EMITTER_ZPM, 6)
                .inputItems(wireFine, GTMaterials.Gold, 64)
                .inputItems(plateDense, GTMaterials.Electrum, 6)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(96 * INGOT), GTMaterials.Gold.getFluid(48 * INGOT), GTMaterials.Xenon.getFluid(2000))
                .outputItems(GTAABlocks.ANTENNA_CASING_T2.asStack())
                .scannerResearch(b -> b.researchStack(GTAABlocks.ANTENNA_CASING_T1.asStack()).duration(1400).EUt(VA[LuV]))
                .duration(1200).EUt(VA[ZPM]).save(provider);

        // Focus Manipulator and Target Receptacle
        ASSEMBLY_LINE_RECIPES.recipeBuilder(id("focus_manipulation_casing"))
                .inputItems(frameGt, GTMaterials.Aluminium)
                .inputItems(CustomTags.IV_CIRCUITS, 4)
                .inputItems(GTItems.ROBOT_ARM_LuV, 4)
                .inputItems(GTItems.CONVEYOR_MODULE_LuV, 2)
                .inputItems(wireFine, GTMaterials.Gold, 32)
                .inputItems(wireGtSingle, GTMaterials.Tungsten, 2)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(64 * INGOT), GTMaterials.Gold.getFluid(16 * INGOT), GTMaterials.Argon.getFluid(1000))
                .outputItems(GTAABlocks.FOCUS_MANIPULATION_CASING.asStack())
                .scannerResearch(b -> b.researchStack(GTAAItems.PHOTOMASKS.get(Mask.BLANK1).asStack()).duration(1200).EUt(VA[IV]))
                .duration(1200).EUt(VA[LuV]).save(provider);
        ASSEMBLY_LINE_RECIPES.recipeBuilder(id("target_receptacle_casing"))
                .inputItems(frameGt, GTMaterials.Aluminium)
                .inputItems(CustomTags.IV_CIRCUITS, 4)
                .inputItems(GTItems.ROBOT_ARM_LuV, 4)
                .inputItems(wireFine, GTMaterials.Gold, 16)
                .inputItems(wireGtSingle, GTMaterials.Tungsten, 2)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(64 * INGOT), GTMaterials.Gold.getFluid(16 * INGOT), GTMaterials.Argon.getFluid(1000))
                .outputItems(GTAABlocks.TARGET_RECEPTACLE_CASING.asStack())
                .scannerResearch(b -> b.researchStack(GTAABlocks.ELECTRODE_CASING.asStack()).duration(1200).EUt(VA[IV]))
                .duration(1200).EUt(VA[LuV]).save(provider);
        ItemStack hull = stack(tiered("machine_hull", LuV), 1);
        VanillaRecipeHelper.addShapedRecipe(provider, id("target_holder"), GTAABlocks.TARGET_HOLDER.asStack(),
                "MCM", "MHM", "MCM",
                'M', ChemicalHelper.get(plateDense, GTAAMaterials.MU_METAL), 'H', hull, 'C', GTItems.CONVEYOR_MODULE_LuV.asStack());
        VanillaRecipeHelper.addShapedRecipe(provider, id("focus_holder"), GTAABlocks.FOCUS_HOLDER.asStack(),
                "MCM", "R R", "MHM",
                'M', ChemicalHelper.get(plateDense, GTAAMaterials.MU_METAL), 'C', GTItems.CONVEYOR_MODULE_LuV.asStack(),
                'R', GTItems.ROBOT_ARM_LuV.asStack(), 'H', hull);
    }

    // =====================================================================================================
    private static void transport(Consumer<FinishedRecipe> provider) {
        ItemStack pipe = GTAABlocks.BEAMLINE_PIPE.asStack();
        ASSEMBLER_RECIPES.recipeBuilder(id("beamline_pipe"))
                .inputItems(plate, GTAAMaterials.MU_METAL, 4)
                .inputItems(rodLong, GTMaterials.TungstenCarbide, 4)
                .inputItems(rod, GTMaterials.TungstenCarbide, 8)
                .inputItems(foil, GTMaterials.Osmiridium, 4)
                .circuitMeta(7)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(INGOT))
                .outputItems(pipe)
                .duration(400).EUt(VA[LuV]).save(provider);
        ASSEMBLY_LINE_RECIPES.recipeBuilder(id("beam_input_hatch"))
                .inputItems(stack(tiered("machine_hull", LuV), 1))
                .inputItems(CustomTags.LuV_CIRCUITS, 2)
                .inputItems(GTAAItems.CAPILLARY_EXCHANGE, 2)
                .inputItems(GTItems.ELECTRIC_PUMP_LuV)
                .inputItems(pipe)
                .inputItems(plate, GTAAMaterials.MU_METAL, 4)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(64 * INGOT), GTMaterials.Argon.getFluid(1000), GTMaterials.Helium.getFluid(2000))
                .outputItems(GTAAMachines.BEAM_INPUT_HATCH.asStack())
                .scannerResearch(b -> b.researchStack(GTAABlocks.BEAMLINE_PIPE.asStack()).duration(1600).EUt(VA[IV]))
                .duration(2400).EUt(VA[LuV]).save(provider);
        ASSEMBLY_LINE_RECIPES.recipeBuilder(id("beam_output_hatch"))
                .inputItems(stack(tiered("machine_hull", LuV), 1))
                .inputItems(CustomTags.LuV_CIRCUITS, 6)
                .inputItems(GTAAItems.CAPILLARY_EXCHANGE, 4)
                .inputItems(GTItems.ELECTRIC_PUMP_LuV, 2)
                .inputItems(GTItems.ELECTRIC_MOTOR_LuV, 4)
                .inputItems(wireGtSingle, GTMaterials.IndiumTinBariumTitaniumCuprate, 8)
                .inputItems(pipe)
                .inputItems(plate, GTAAMaterials.MU_METAL, 8)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(64 * INGOT), GTMaterials.Argon.getFluid(1000), GTMaterials.Helium.getFluid(6000))
                .outputItems(GTAAMachines.BEAM_OUTPUT_HATCH.asStack())
                .scannerResearch(b -> b.researchStack(GTAAItems.CAPILLARY_EXCHANGE.asStack()).duration(1600).EUt(VA[IV]))
                .duration(4800).EUt(VA[LuV]).save(provider);
    }

    // =====================================================================================================
    private static void accelerators(Consumer<FinishedRecipe> provider) {
        ItemStack hull = stack(tiered("machine_hull", LuV), 1);
        ItemStack pipe2 = stack(GTAABlocks.BEAMLINE_PIPE.get(), 2);
        ASSEMBLER_RECIPES.recipeBuilder(id("source_chamber"))
                .inputItems(hull)
                .inputItems(plateDense, GTAAMaterials.MU_METAL, 8)
                .inputItems(CustomTags.ZPM_CIRCUITS, 4)
                .inputItems(GTItems.CONVEYOR_MODULE_LuV, 4)
                .inputItems(pipe2)
                .inputItems(cableGtQuadruple, GTMaterials.VanadiumGallium, 2)
                .circuitMeta(15)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(2 * INGOT))
                .outputItems(GTAAMachines.SOURCE_CHAMBER.asStack())
                .duration(600).EUt(VA[ZPM]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("linac"))
                .inputItems(hull)
                .inputItems(plateDense, GTAAMaterials.MU_METAL, 8)
                .inputItems(GTBlocks.SUPERCONDUCTING_COIL.asStack(2))
                .inputItems(CustomTags.ZPM_CIRCUITS, 8)
                .inputItems(GTItems.ELECTRIC_PUMP_LuV, 2)
                .inputItems(pipe2)
                .inputItems(cableGtOctal, GTMaterials.VanadiumGallium, 2)
                .circuitMeta(15)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(2 * INGOT))
                .outputItems(GTAABeamlineMachines.LINAC.asStack())
                .duration(1200).EUt(VA[ZPM]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("target_chamber"))
                .inputItems(hull)
                .inputItems(plateDense, GTAAMaterials.MU_METAL, 8)
                .inputItems(plateDense, GTMaterials.Lead, 4)
                .inputItems(CustomTags.ZPM_CIRCUITS, 4)
                .inputItems(CustomTags.UV_CIRCUITS, 2)
                .inputItems(pipe2)
                .inputItems(cableGtDouble, GTMaterials.VanadiumGallium)
                .circuitMeta(15)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(2 * INGOT))
                .outputItems(GTAABeamlineMachines.TARGET_CHAMBER.asStack())
                .duration(600).EUt(VA[ZPM]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("synchrotron"))
                .inputItems(hull)
                .inputItems(plateDense, GTAAMaterials.MU_METAL, 8)
                .inputItems(GTBlocks.SUPERCONDUCTING_COIL.asStack(12))
                .inputItems(CustomTags.ZPM_CIRCUITS, 8)
                .inputItems(CustomTags.UV_CIRCUITS, 8)
                .inputItems(stack(GTAABlocks.BEAMLINE_PIPE.get(), 8))
                .inputItems(cableGtOctal, GTMaterials.NiobiumTitanium, 8)
                .circuitMeta(15)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(48 * INGOT))
                .outputItems(GTAABeamlineMachines.SYNCHROTRON.asStack())
                .duration(1200).EUt(VA[ZPM]).save(provider);
    }

    // =====================================================================================================
    private static void masks(Consumer<FinishedRecipe> provider) {
        ItemStack blank1 = GTAAItems.PHOTOMASKS.get(Mask.BLANK1).asStack(), blank2 = GTAAItems.PHOTOMASKS.get(Mask.BLANK2).asStack(),
                blank3 = GTAAItems.PHOTOMASKS.get(Mask.BLANK3).asStack(), cblank = GTAAItems.PHOTOMASKS.get(Mask.CBLANK).asStack();
        ASSEMBLER_RECIPES.recipeBuilder(id("iron_quartz_plate"))
                .inputItems(dust, GTMaterials.Iron, 2).inputItems(plate, GTMaterials.NetherQuartz)
                .outputItems(GTAAItems.IRON_COATED_QUARTZ)
                .duration(200).EUt(VA[HV]).save(provider);
        AUTOCLAVE_RECIPES.recipeBuilder(id("mask_blank1"))
                .inputItems(GTAAItems.IRON_COATED_QUARTZ)
                .inputFluids(GTMaterials.Oxygen.getFluid(1000))
                .outputItems(blank1)
                .cleanroom(CleanroomType.CLEANROOM)
                .duration(2880).EUt(VA[LuV]).save(provider);
        AUTOCLAVE_RECIPES.recipeBuilder(id("substrate_precursor"))
                .inputItems(plate, GTMaterials.Glass)
                .inputFluids(GTAAMaterials.SILANE.getFluid(4000))
                .outputItems(GTAAItems.SUBSTRATE_PRECURSOR)
                .cleanroom(CleanroomType.CLEANROOM)
                .duration(1200).EUt(VA[LuV]).save(provider);
        BLAST_RECIPES.recipeBuilder(id("mask_substrate"))
                .inputItems(GTAAItems.SUBSTRATE_PRECURSOR)
                .inputFluids(GTAAMaterials.NITROGEN_PLASMA_SILANE_MIX.getFluid(4000))
                .outputItems(GTAAItems.MASK_SUBSTRATE)
                .outputFluids(GTMaterials.Nitrogen.getFluid(3000))
                .blastFurnaceTemp(3200).cleanroom(CleanroomType.CLEANROOM)
                .duration(600).EUt(VA[LuV]).save(provider);
        LASER_ENGRAVER_RECIPES.recipeBuilder(id("masked_mask_substrate"))
                .notConsumable(lens, MarkerMaterials.Color.Yellow)
                .inputItems(GTAAItems.MASK_SUBSTRATE)
                .outputItems(GTAAItems.MASKED_MASK)
                .cleanroom(CleanroomType.CLEANROOM)
                .duration(600).EUt(VA[IV]).save(provider);
        AUTOCLAVE_RECIPES.recipeBuilder(id("etched_mask"))
                .inputItems(GTAAItems.MASKED_MASK)
                .inputFluids(GTAAMaterials.FLUOROFORM_OXYGEN_MIX.getFluid(4000))
                .outputItems(GTAAItems.ETCHED_MASK)
                .cleanroom(CleanroomType.CLEANROOM)
                .duration(1200).EUt(VA[LuV]).save(provider);
        BLAST_RECIPES.recipeBuilder(id("mask_blank2"))
                .inputItems(GTAAItems.MASKED_MASK)
                .inputItems(dust, GTMaterials.LithiumChloride, 2)
                .inputItems(dust, GTMaterials.PotassiumHydroxide, 4)
                .inputFluids(GTMaterials.Nitrogen.getFluid(1000))
                .outputItems(blank2)
                .blastFurnaceTemp(2400)
                .duration(1600).EUt(VA[ZPM]).save(provider);
        BLAST_RECIPES.recipeBuilder(id("mask_blank3"))
                // the original also takes a sodium dust; the blast furnace here has three item slots
                .inputItems(GTAAItems.ETCHED_MASK)
                .inputItems(plate, GTMaterials.Chromium)
                .inputItems(plate, GTMaterials.Gold, 2)
                .inputFluids(GTMaterials.Hydrogen.getFluid(1000))
                .outputItems(blank3)
                .blastFurnaceTemp(3600)
                .duration(2400).EUt(VA[ZPM]).save(provider);
        // the original also takes two lithium hydroxide dusts; the blast furnace here has three item slots
        BLAST_RECIPES.recipeBuilder(id("mask_cblank"))
                .inputItems(stack(GTAAItems.ETCHED_MASK.get(), 4))
                .inputItems(plate, GTMaterials.Glass, 2)
                .inputItems(dust, GTMaterials.Epoxy, 4)
                .inputFluids(GTMaterials.Hydrogen.getFluid(2000))
                .outputItems(cblank)
                .blastFurnaceTemp(4200)
                .duration(4800).EUt(VA[ZPM]).save(provider);

        for (Mask mask : Mask.VALUES) {
            if (mask.precursor == null) continue;
            ItemStack from = GTAAItems.PHOTOMASKS.get(mask.precursor).asStack(), to = GTAAItems.PHOTOMASKS.get(mask).asStack();
            if (mask.lens == null) {   // "prepared" masks: a chemical bath of the finished mask, as in the original
                GTRecipeBuilder b = LARGE_CHEMICAL_RECIPES.recipeBuilder(id("mask_" + mask.id))
                        .inputItems(from).outputItems(to)
                        .cleanroom(CleanroomType.CLEANROOM)
                        .duration(1200).EUt(mask.engraverEUt);
                switch (mask) {
                    case PRPIC -> b.inputItems(dust, GTMaterials.IndiumGalliumPhosphide, 2).inputFluids(GTMaterials.VanadiumGallium.getFluid(2 * INGOT));
                    case PRHPIC -> b.inputItems(dust, GTMaterials.IndiumGalliumPhosphide, 8).inputFluids(GTMaterials.Naquadah.getFluid(4 * INGOT));
                    // original: molten sunnarium; europium stands in
                    case PRNPIC -> b.inputItems(dust, GTMaterials.IndiumGalliumPhosphide, 64).inputFluids(GTMaterials.Europium.getFluid(10 * INGOT));
                    case PRCPU -> b.inputItems(GTItems.CARBON_FIBERS, 16).inputFluids(GTMaterials.Glowstone.getFluid(4 * INGOT));
                    case PRNCPU -> b.inputItems(dust, GTMaterials.IndiumGalliumPhosphide, 1).inputFluids(GTMaterials.Radon.getFluid(50));
                    default -> { continue; }
                }
                b.save(provider);
                continue;
            }
            // engraved with a lens. The original's NAND and NOR masks use ender pearl and ender eye lenses, which GTCEu
            // does not have: the gray and pink lenses GTCEu itself engraves NAND and NOR chips with stand in
            Material colour = switch (mask.lens) {
                case "red" -> MarkerMaterials.Color.Red;
                case "cyan" -> MarkerMaterials.Color.Cyan;
                case "white" -> MarkerMaterials.Color.White;
                case "yellow" -> MarkerMaterials.Color.Yellow;
                case "green" -> MarkerMaterials.Color.Green;
                case "blue" -> MarkerMaterials.Color.Blue;
                case "orange" -> MarkerMaterials.Color.Orange;
                case "ender_pearl" -> MarkerMaterials.Color.Gray;
                case "ender_eye" -> MarkerMaterials.Color.Pink;
                default -> MarkerMaterials.Color.Colorless;
            };
            LASER_ENGRAVER_RECIPES.recipeBuilder(id("mask_" + mask.id))
                    .inputItems(from)
                    .notConsumable(lens, colour)
                    .outputItems(to)
                    .cleanroom(CleanroomType.CLEANROOM)
                    .duration(2400).EUt(mask.engraverEUt).save(provider);
        }
    }

    // =====================================================================================================
    /** the collider and its relays: late and dear on purpose */
    private static void collider(Consumer<FinishedRecipe> provider) {
        ItemStack shielded = GTAABlocks.SHIELDED_ACCELERATOR_CASING.asStack(), cavity = GTAABlocks.NIOBIUM_CAVITY_CASING.asStack();
        Item infinityPlate = item("gtna:infinity_plate");
        Item cosmicPlate = item("gtca:double_cosmic_neutronium_plate");
        FluidStack coolant16 = GTMaterials.PCBCoolant.getFluid(16_000);

        // Stable Empty Containment Unit x64. Original glue: ethyl cyanoacrylate
        ASSEMBLER_RECIPES.recipeBuilder(id("stable_empty_containment_unit"))
                .inputItems(cavity)
                .inputItems(plateDense, GTMaterials.Lead, 4)
                .inputFluids(GTMaterials.Glue.getFluid(100))
                .outputItems(stack(GTAAItems.STABLE_EMPTY_CONTAINMENT_UNIT.get(), 64))
                .duration(600).EUt(VA[ZPM]).save(provider);

        // Filtered Beam Output Hatch (original: UV, here UHV)
        ASSEMBLY_LINE_RECIPES.recipeBuilder(id("beam_filtered_output_hatch"))
                .inputItems(GTAAMachines.BEAM_OUTPUT_HATCH.asStack())
                .inputItems(GTItems.SENSOR_UHV, 4)
                .inputItems(GTItems.EMITTER_UHV, 4)
                .inputItems(stack(item("gtapexadditions:activated_carbon_filter_mesh"), 32))
                .inputItems(CustomTags.UHV_CIRCUITS, 4)
                .inputFluids(GTMaterials.UUMatter.getFluid(1000), GTMaterials.SolderingAlloy.getFluid(32 * INGOT))
                .outputItems(GTAAMachines.BEAM_FILTERED_OUTPUT_HATCH.asStack())
                .stationResearch(b -> b.researchStack(GTAAMachines.BEAM_OUTPUT_HATCH.asStack()).CWUt(64).EUt(VA[UV]))
                .duration(1200).EUt(VA[UHV]).save(provider);

        // Beam Splitter (original: a network switch, a samarium electromagnet, 4 shielded casings; UV)
        ASSEMBLY_LINE_RECIPES.recipeBuilder(id("beam_splitter"))
                .inputItems(stack(item("gtceu:network_switch"), 1))
                .inputItems(rodLong, GTMaterials.SamariumMagnetic, 16)
                .inputItems(GTAABlocks.SHIELDED_ACCELERATOR_CASING.asStack(4))
                .inputItems(GTAAMachines.BEAM_FILTERED_OUTPUT_HATCH.asStack())
                .inputItems(CustomTags.UHV_CIRCUITS, 4)
                .inputFluids(coolant16, GTMaterials.SolderingAlloy.getFluid(32 * INGOT))
                .outputItems(GTAABeamlineMachines.BEAM_SPLITTER.asStack())
                .stationResearch(b -> b.researchStack(stack(item("gtceu:network_switch"), 1)).CWUt(64).EUt(VA[UV]))
                .duration(1200).EUt(VA[UHV]).save(provider);

        // Beam Stabilizer and Beam Mirror (original: assembler at UHV with grade 6 purified water; here UEV)
        FluidStack pure = fluid(1000, "gtca:purified_water_grade_6", "gtapexadditions:purified_water_grade_6");
        GTRecipeBuilder stabilizer = ASSEMBLER_RECIPES.recipeBuilder(id("beam_stabilizer"))
                .inputItems(GTAABlocks.NIOBIUM_CAVITY_CASING.asStack(8))
                .inputItems(CustomTags.UEV_CIRCUITS, 2)
                .inputItems(GTAABlocks.FIELD_RESTRICTION_COIL_T1.asStack())
                .outputItems(GTAABeamlineMachines.BEAM_STABILIZER.asStack())
                .duration(600).EUt(VA[UEV]);
        stabilizer.inputFluids(pure != null ? pure : GTMaterials.DistilledWater.getFluid(1000)).save(provider);
        // original: a dense chronomatic glass plate; this pack's chronomatic glass has no dense plate, nine ingots stand in
        GTRecipeBuilder mirror = ASSEMBLER_RECIPES.recipeBuilder(id("beam_mirror"))
                .inputItems(GTAABlocks.SHIELDED_ACCELERATOR_GLASS.asStack(4))
                .inputItems(stack(GTAABlocks.BEAMLINE_PIPE.get(), 8))
                .inputItems(CustomTags.UEV_CIRCUITS, 2)
                .outputItems(GTAABeamlineMachines.BEAM_MIRROR.asStack())
                .duration(600).EUt(VA[UEV]);
        in(mirror, item("gtna:chronomatic_glass_ingot"), 9);
        mirror.inputFluids(pure != null ? pure.copy() : GTMaterials.DistilledWater.getFluid(1000)).save(provider);

        // Beam Crafter: no recipe of the original's was found in its sources; built from a Target Chamber
        ASSEMBLY_LINE_RECIPES.recipeBuilder(id("beam_crafter"))
                .inputItems(GTAABeamlineMachines.TARGET_CHAMBER.asStack())
                .inputItems(GTAABlocks.SHIELDED_ACCELERATOR_CASING.asStack(16))
                .inputItems(GTAAMachines.BEAM_INPUT_HATCH.asStack(2))
                .inputItems(GTItems.ROBOT_ARM_UHV, 4)
                .inputItems(GTItems.FIELD_GENERATOR_UHV, 4)
                .inputItems(CustomTags.UHV_CIRCUITS, 8)
                .inputItems(rodLong, GTMaterials.SamariumMagnetic, 16)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(64 * INGOT), GTMaterials.Naquadria.getFluid(16 * INGOT), coolant16.copy())
                .outputItems(GTAABeamlineMachines.BEAM_CRAFTER.asStack())
                .stationResearch(b -> b.researchStack(GTAABeamlineMachines.TARGET_CHAMBER.asStack()).CWUt(96).EUt(VA[UV]))
                .duration(2400).EUt(VA[UHV]).save(provider);

        // Collider Casing x32 (original: assembler at ZPM with pikyonium; here the Assembly Line at UEV)
        GTRecipeBuilder casing = ASSEMBLY_LINE_RECIPES.recipeBuilder(id("collider_casing"))
                .inputItems(GTAABlocks.SHIELDED_ACCELERATOR_CASING.asStack(32))
                .inputItems(GTAABlocks.NIOBIUM_CAVITY_CASING.asStack(32))
                .inputItems(cableGtQuadruple, GTMaterials.NiobiumTitanium, 64)
                .inputItems(GTItems.SENSOR_UEV)
                .inputItems(plateDouble, GTMaterials.Neutronium, 16)
                .outputItems(GTAABlocks.COLLIDER_CASING.asStack(32))
                .stationResearch(b -> b.researchStack(GTAABlocks.SHIELDED_ACCELERATOR_CASING.asStack()).CWUt(128).EUt(VA[UHV]))
                .duration(600).EUt(VA[UEV]);
        in(casing, cosmicPlate, 8);
        FluidStack pikyonium = fluid(64 * INGOT, "gtca:molten_pikyonium_64_y", "gtca:pikyonium_64_y");
        casing.inputFluids(pikyonium != null ? pikyonium : GTMaterials.Tritanium.getFluid(64 * INGOT));
        in(casing, fluid(8 * INGOT, "gtna:infinity"));
        casing.save(provider);

        // Superconducting Magnet Solenoids, each researched from the one below (the original's ladder)
        Object[][] solenoids = {
                // tier, double superconductor wire, long rod, double plate, pipe, coolant, solder
                { UV, ChemicalHelper.get(wireGtDouble, GTMaterials.EnrichedNaquadahTriniumEuropiumDuranide, 16), ChemicalHelper.get(rodLong, GTMaterials.Naquadria, 8),
                        ChemicalHelper.get(plateDouble, GTMaterials.Neutronium, 2), ChemicalHelper.get(pipeNormalFluid, GTMaterials.Naquadah),
                        16_000, fluid(16 * INGOT, "gtna:molten_indalloy_140", "gtna:indalloy_140") },
                { UHV, ChemicalHelper.get(wireGtDouble, GTMaterials.RutheniumTriniumAmericiumNeutronate, 16), ChemicalHelper.get(rodLong, GTMaterials.Naquadria, 8),
                        cosmicPlate == Items.AIR ? ChemicalHelper.get(plateDouble, GTMaterials.Neutronium, 4) : stack(cosmicPlate, 2),
                        ChemicalHelper.get(pipeNormalFluid, GTMaterials.Neutronium), 64_000, fluid(64 * INGOT, "gtna:molten_indalloy_140", "gtna:indalloy_140") },
                { UEV, stack(item("gtca:cosmic_neutronium_double_wire"), 16), stack(item("gtna:long_metastable_oganesson_rod"), 8),
                        stack(infinityPlate, 4), ChemicalHelper.get(pipeNormalFluid, GTMaterials.Neutronium), 256_000, fluid(8 * INGOT, "gtna:mutated_living_solder") },
                { UIV, stack(item("gtna:superconductor_uiv_quadruple_wire"), 16), stack(item("gtna:long_metastable_oganesson_rod"), 8),
                        stack(item("gtna:double_transcendent_metal_plate"), 2), ChemicalHelper.get(pipeNormalFluid, GTMaterials.Neutronium), 1_024_000,
                        fluid(32 * INGOT, "gtna:mutated_living_solder") } };
        ItemStack previous = GTBlocks.SUPERCONDUCTING_COIL.asStack();
        for (Object[] s : solenoids) {
            int tier = (int) s[0];
            ItemStack out = GTAABlocks.MAGNET_SOLENOIDS.get(VN[tier]).asStack();
            ItemStack research = previous;
            GTRecipeBuilder b = ASSEMBLY_LINE_RECIPES.recipeBuilder(id("magnet_solenoid_" + VN[tier].toLowerCase(java.util.Locale.ROOT)));
            for (int i = 1; i <= 4; i++) {
                ItemStack part = (ItemStack) s[i];
                if (!part.isEmpty()) b.inputItems(part);
            }
            b.inputItems(stack(tiered("electric_pump", tier), 1))
                    .inputItems(stack(tiered("field_generator", tier - 1), 2))
                    .inputFluids(GTMaterials.PCBCoolant.getFluid((int) s[5]));
            FluidStack solder = (FluidStack) s[6];
            b.inputFluids(solder != null ? solder : GTMaterials.SolderingAlloy.getFluid(64 * INGOT));
            b.outputItems(out)
                    .stationResearch(r -> r.researchStack(research).CWUt(32 << (tier - UV)).EUt(VA[tier - 1]))
                    .duration(400).EUt(VA[tier]).save(provider);
            previous = out;
        }

        // Quark Release Catalyst Housing (the original's recipe: purified water chain, Assembly Line at UIV)
        GTRecipeBuilder housing = ASSEMBLY_LINE_RECIPES.recipeBuilder(id("quark_catalyst_housing"))
                .inputItems(plate, GTMaterials.Neutronium, 16)
                .inputItems(plate, GTMaterials.Tritanium, 16)
                .inputItems(wireFine, GTMaterials.Neutronium, 64)
                .inputItems(wireFine, GTMaterials.Tritanium, 64)
                .inputItems(CustomTags.UHV_CIRCUITS, 16)
                .inputItems(CustomTags.UEV_CIRCUITS, 8)
                .inputItems(GTItems.FIELD_GENERATOR_UEV)
                .inputFluids(GTMaterials.Neutronium.getFluid(16 * INGOT), GTMaterials.Tritanium.getFluid(16 * INGOT))
                .outputItems(GTAAItems.QUARK_CATALYST_HOUSING)
                .stationResearch(b -> b.researchStack(GTAAItems.STABLE_EMPTY_CONTAINMENT_UNIT.asStack()).CWUt(128).EUt(VA[UHV]))
                .duration(1200).EUt(VA[UIV]);
        in(housing, infinityPlate, 16);
        in(housing, item("gtca:cosmic_neutronium_plate"), 16);
        in(housing, fluid(16 * INGOT, "gtna:infinity"));
        in(housing, fluid(16 * INGOT, "gtca:cosmic_neutronium", "gtca:molten_cosmic_neutronium"));
        housing.save(provider);

        // The controller. Original: research on a Synchrotron; 8 research stations, 8 UV neutron accelerators, 64 + 32
        // compact fusion coils, 64 UHV circuits, 64 UV field generators, a samarium electromagnet, 8 CMS casings,
        // 4,608 ingots each of neutronium and cosmic neutronium; Assembly Line at UHV. Here two tiers up, and the
        // neutron accelerators (not in this pack) are emitters.
        GTRecipeBuilder lhc = ASSEMBLY_LINE_RECIPES.recipeBuilder(id("large_hadron_collider"))
                .inputItems(stack(item("gtceu:research_station"), 8))
                .inputItems(GTItems.EMITTER_UIV, 8)
                .inputItems(GTAABlocks.COMPACT_FUSION_COIL_MK2.asStack(64))
                .inputItems(GTAABlocks.COMPACT_FUSION_COIL_MK3.asStack(32))
                .inputItems(CustomTags.UIV_CIRCUITS, 64)
                .inputItems(GTItems.FIELD_GENERATOR_UEV, 64)
                .inputItems(GTAABlocks.CMS_CASING.asStack(8))
                .inputItems(GTAABeamlineMachines.BEAM_CRAFTER.asStack())
                .inputFluids(GTMaterials.Neutronium.getFluid(64 * 9 * 8 * INGOT))
                .outputItems(GTAABeamlineMachines.LARGE_HADRON_COLLIDER.asStack())
                .stationResearch(b -> b.researchStack(GTAABeamlineMachines.SYNCHROTRON.asStack()).CWUt(256).EUt(VA[UEV]))
                .duration(6000).EUt(VA[UIV]);
        Item magnet = item("gtna:electromagnet_tengam");
        if (magnet != Items.AIR) lhc.inputItems(stack(magnet, 1));
        else lhc.inputItems(rodLong, GTMaterials.SamariumMagnetic, 64);
        FluidStack cosmic = fluid(64 * 9 * 8 * INGOT, "gtca:cosmic_neutronium", "gtca:molten_cosmic_neutronium");
        lhc.inputFluids(cosmic != null ? cosmic : GTMaterials.Tritanium.getFluid(64 * 9 * 8 * INGOT));
        in(lhc, fluid(64 * INGOT, "gtna:infinity"));
        lhc.save(provider);
    }
}
