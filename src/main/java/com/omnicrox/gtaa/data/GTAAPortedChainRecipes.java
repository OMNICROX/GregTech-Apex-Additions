package com.omnicrox.gtaa.data;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.common.data.GTAAItems;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.function.Consumer;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;
import static com.omnicrox.gtaa.common.data.GTAAPortedChainMaterials.*;

/**
 * Recipes of the GT New Horizons chains Bottled Chaos routes through (materials in GTAAPortedChainMaterials).
 * Amounts, tiers and durations are GTNH's where GTNH's recipe could be kept. Where GTNH uses a machine or an
 * ingredient this pack lacks, the step moves to the nearest machine here and the ingredient to the nearest material,
 * each named at the recipe: the bacterial vat and the chemical plant become the large chemical reactor, the
 * dissolution tank the mixer, the vacuum furnace the electric blast furnace, a chemical bath with two items the mixer.
 */
public final class GTAAPortedChainRecipes {

    private GTAAPortedChainRecipes() {}

    private static ResourceLocation id(String name) {
        return GTAA.id("ported/" + name);
    }

    private static FluidStack fs(String id, int amount) {
        Fluid f = ForgeRegistries.FLUIDS.getValue(new ResourceLocation(id));
        return f == null || f == Fluids.EMPTY ? null : new FluidStack(f, amount);
    }

    private static ItemStack is(String id, int count) {
        Item i = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
        return i == null || i == Items.AIR ? ItemStack.EMPTY : new ItemStack(i, count);
    }

    private static FluidStack f(Material m, int amount) {
        return m.getFluid(amount);
    }

    /** the first of gtca's / GTAA's grade-n purified water that exists, else distilled water */
    private static FluidStack purified(int grade, int amount) {
        FluidStack s = fs("gtca:purified_water_grade_" + grade, amount);
        if (s == null) s = fs("gtapexadditions:grade_" + grade + "_purified_water", amount);
        return s != null ? s : GTMaterials.DistilledWater.getFluid(amount);
    }

    public static void init(Consumer<FinishedRecipe> provider) {
        java.util.Map<String, Consumer<Consumer<FinishedRecipe>>> lines = new java.util.LinkedHashMap<>();
        lines.put("radox", GTAAPortedChainRecipes::radox);
        lines.put("kevlar", GTAAPortedChainRecipes::kevlar);
        lines.put("biology", GTAAPortedChainRecipes::biology);
        lines.put("prismatic", GTAAPortedChainRecipes::prismatic);
        lines.put("netherite", GTAAPortedChainRecipes::netherite);
        lines.put("garnet", GTAAPortedChainRecipes::garnet);
        lines.put("nano resins", GTAAPortedChainRecipes::nanoResins);
        lines.put("solidify", GTAAPortedChainRecipes::solidify);
        // one line that cannot be built (a fluid another mod adds is missing) must not stop the game from loading
        lines.forEach((name, line) -> {
            try {
                line.accept(provider);
            } catch (Throwable t) {
                GTAA.LOGGER.error("[GTAA] ported {} recipes stopped early: {}", name, t.toString());
            }
        });
    }

    /** a plasma by GTCEu's id (gtceu:<material>_plasma), or the given fallback when no mod adds it */
    private static FluidStack plasma(String material, int amount, FluidStack fallback) {
        FluidStack s = fs("gtceu:" + material + "_plasma", amount);
        return s != null ? s : fallback;
    }

    // ---------------------------------------------------------------- radox (GTNH Core Mod)

    private static void radox(Consumer<FinishedRecipe> provider) {
        // GTNH grows xenoxene in a bacterial vat (Xenoxene Xenoxsis culture) from antimony trioxide, osmium and oil
        LARGE_CHEMICAL_RECIPES.recipeBuilder(id("xenoxene"))
                .inputItems(dust, GTMaterials.AntimonyTrioxide, 16).inputItems(dust, GTMaterials.Osmium, 16)
                .inputFluids(GTMaterials.Oil.getFluid(20)).outputFluids(f(XENOXENE, 20))
                .duration(3600).EUt(VA[UEV]).save(provider);
        // GTNH pyrolyses 64 Barnarda clog (GalaxySpace, not in this pack) with it; here coke
        PYROLYSE_RECIPES.recipeBuilder(id("raw_radox"))
                .inputItems(gem, GTMaterials.Coke, 16).circuitMeta(24).inputFluids(f(XENOXENE, 1000))
                .outputItems(dust, GTMaterials.Ash, 8).outputFluids(f(RAW_RADOX, 1000))
                .duration(3600).EUt(VA[UV]).save(provider);
        DISTILLATION_RECIPES.recipeBuilder(id("raw_radox_distillation"))
                .inputFluids(f(RAW_RADOX, 5000)).outputItems(dust, GTMaterials.Ash, 5)
                .outputFluids(GTMaterials.OilHeavy.getFluid(600), GTMaterials.Oil.getFluid(300), GTMaterials.Creosote.getFluid(1000),
                        GTMaterials.Water.getFluid(1400), GTMaterials.FermentedBiomass.getFluid(50), f(SUPER_HEAVY_RADOX, 100),
                        f(HEAVY_RADOX, 150), f(DILUTED_XENOXENE, 50), f(LIGHT_RADOX, 300), f(SUPER_LIGHT_RADOX, 500))
                .duration(800).EUt(VA[UHV]).disableDistilleryRecipes(true).save(provider);
        DISTILLATION_RECIPES.recipeBuilder(id("diluted_xenoxene_distillation"))
                .inputFluids(f(DILUTED_XENOXENE, 1000)).outputItems(dust, GTMaterials.Ash, 1)
                .outputFluids(f(XENOXENE, 250), f(LIGHT_RADOX, 300))
                .duration(600).EUt(VA[UV]).disableDistilleryRecipes(true).save(provider);
        CENTRIFUGE_RECIPES.recipeBuilder(id("super_heavy_radox"))
                .inputFluids(f(SUPER_HEAVY_RADOX, 1000)).outputFluids(f(HEAVY_RADOX, 2000))
                .duration(60000).EUt(VA[UV]).save(provider);
        // GTNH cracks with a drop of silver plasma; hydrogen when no mod adds silver plasma
        FluidStack silver = plasma("silver", 1, GTMaterials.Hydrogen.getFluid(100));
        CRACKING_RECIPES.recipeBuilder(id("heavy_radox_cracking")).circuitMeta(24)
                .inputFluids(f(HEAVY_RADOX, 100), silver).outputFluids(f(LIGHT_RADOX, 20)).duration(500).EUt(VA[UV]).save(provider);
        CRACKING_RECIPES.recipeBuilder(id("light_radox_cracking")).circuitMeta(24)
                .inputFluids(f(LIGHT_RADOX, 100), silver.copy()).outputFluids(f(SUPER_LIGHT_RADOX, 50)).duration(500).EUt(VA[UV]).save(provider);
        CRACKING_RECIPES.recipeBuilder(id("super_light_radox_cracking")).circuitMeta(24)
                .inputFluids(f(SUPER_LIGHT_RADOX, 100), silver.copy()).outputFluids(f(CRACKED_RADOX, 100)).duration(500).EUt(VA[UV]).save(provider);
        DISTILLATION_RECIPES.recipeBuilder(id("cracked_radox_distillation"))
                .inputFluids(f(CRACKED_RADOX, 1000)).outputItems(dust, GTMaterials.Ash, 1)
                .outputFluids(f(RADOX_GAS, 100), f(LIGHT_RADOX, 200))
                .duration(600).EUt(VA[UV]).disableDistilleryRecipes(true).save(provider);
        FluidStack oxygenPlasma = plasma("oxygen", 7500, null);
        FluidStack titaniumPlasma = plasma("titanium", 100, null);
        if (titaniumPlasma != null && oxygenPlasma != null)
            LARGE_CHEMICAL_RECIPES.recipeBuilder(id("radox_polymer")).circuitMeta(2)
                    .inputFluids(f(RADOX_GAS, 2160), oxygenPlasma, titaniumPlasma).outputFluids(f(RADOX_POLYMER, 720))
                    .duration(600).EUt(VA[UV]).save(provider);
    }

    // ---------------------------------------------------------------- kevlar (GT5-Unofficial ChemicalRecipes)

    private static void kevlar(Consumer<FinishedRecipe> provider) {
        // aniline (GT++): nitrobenzene hydrogenated
        LARGE_CHEMICAL_RECIPES.recipeBuilder(id("aniline")).circuitMeta(1)
                .inputFluids(GTMaterials.Nitrobenzene.getFluid(1000), GTMaterials.Hydrogen.getFluid(6000))
                .outputFluids(f(ANILINE, 1000), GTMaterials.Water.getFluid(2000)).duration(200).EUt(VA[EV]).save(provider);
        LARGE_CHEMICAL_RECIPES.recipeBuilder(id("nitroaniline")).circuitMeta(2)
                .inputFluids(f(ANILINE, 1000), GTMaterials.AceticAnhydride.getFluid(100), GTMaterials.NitrationMixture.getFluid(2000))
                .outputFluids(f(NITROANILINE, 1000), GTMaterials.DilutedSulfuricAcid.getFluid(1000)).duration(300).EUt(VA[EV]).save(provider);
        LARGE_CHEMICAL_RECIPES.recipeBuilder(id("para_phenylenediamine")).circuitMeta(1)
                .inputItems(dust, GTMaterials.Palladium, 1)
                .inputFluids(GTMaterials.NitrogenDioxide.getFluid(100), GTMaterials.Hydrogen.getFluid(6000), f(NITROANILINE, 1000))
                .outputItems(dust, PARA_PHENYLENEDIAMINE, 16).outputFluids(GTMaterials.Water.getFluid(2000))
                .duration(400).EUt(VA[UV]).save(provider);
        // GTNH oxidises p-xylene over 41 cobalt(II) naphthenate; here a cobalt dust it keeps
        LARGE_CHEMICAL_RECIPES.recipeBuilder(id("terephthalic_acid")).circuitMeta(1)
                .notConsumable(dust, GTMaterials.Cobalt).inputFluids(GTMaterials.Dimethylbenzene.getFluid(1000), GTMaterials.Oxygen.getFluid(6000))
                .outputFluids(f(TEREPHTHALIC_ACID, 1000), GTMaterials.Water.getFluid(2000)).duration(150).EUt(VA[HV]).save(provider);
        LARGE_CHEMICAL_RECIPES.recipeBuilder(id("dimethyl_terephthalate")).circuitMeta(1)
                .inputFluids(f(TEREPHTHALIC_ACID, 1000), GTMaterials.Methanol.getFluid(2000), GTMaterials.SulfuricAcid.getFluid(2000))
                .outputFluids(f(DIMETHYL_TEREPHTHALATE, 1000), GTMaterials.DilutedSulfuricAcid.getFluid(2000)).duration(250).EUt(VA[EV]).save(provider);
        // GTNH makes it from sulfur trioxide and sulfur dichloride, which this pack lacks; here sulfur and chlorine
        LARGE_CHEMICAL_RECIPES.recipeBuilder(id("thionyl_chloride")).circuitMeta(1)
                .inputItems(dust, GTMaterials.Sulfur, 1).inputFluids(GTMaterials.SulfurTrioxide.getFluid(1000), GTMaterials.Chlorine.getFluid(2000))
                .outputFluids(f(THIONYL_CHLORIDE, 1000), GTMaterials.SulfurDioxide.getFluid(1000)).duration(150).EUt(VA[HV]).save(provider);
        LARGE_CHEMICAL_RECIPES.recipeBuilder(id("terephthaloyl_chloride")).circuitMeta(1)
                .inputFluids(f(THIONYL_CHLORIDE, 18000), f(DIMETHYL_TEREPHTHALATE, 5000), GTMaterials.CarbonDioxide.getFluid(6000))
                .outputItems(dust, TEREPHTHALOYL_CHLORIDE, 64).outputItems(dust, TEREPHTHALOYL_CHLORIDE, 48)
                .outputFluids(GTMaterials.DilutedHydrochloricAcid.getFluid(22000), GTMaterials.SulfurDioxide.getFluid(18000))
                .duration(400).EUt(VA[EV]).save(provider);
        // GTNH uses alumina and silica as catalysts; sapphire is this pack's alumina
        LARGE_CHEMICAL_RECIPES.recipeBuilder(id("methylamine")).circuitMeta(10)
                .inputItems(dust, GTMaterials.Sapphire, 1).inputItems(dust, GTMaterials.SiliconDioxide, 1)
                .inputFluids(GTMaterials.Methanol.getFluid(1000), GTMaterials.Ammonia.getFluid(1000))
                .outputFluids(f(METHYLAMINE, 1000), GTMaterials.Water.getFluid(1000)).duration(1500).EUt(VA[UV]).save(provider);
        // GTNH dehydrogenates 1,4-butanediol over copper; this pack has no butanediol, so butyraldehyde is oxidised
        LARGE_CHEMICAL_RECIPES.recipeBuilder(id("gamma_butyrolactone")).circuitMeta(1)
                .notConsumable(dust, GTMaterials.Copper).inputFluids(GTMaterials.Butyraldehyde.getFluid(1000), GTMaterials.Oxygen.getFluid(1000))
                .outputFluids(f(GAMMA_BUTYROLACTONE, 1000), GTMaterials.Water.getFluid(1000)).duration(100).EUt(VA[EV]).save(provider);
        LARGE_CHEMICAL_RECIPES.recipeBuilder(id("n_methyl_pyrrolidone"))
                .inputFluids(f(METHYLAMINE, 1000), f(GAMMA_BUTYROLACTONE, 1000))
                .outputFluids(f(N_METHYL_PYRROLIDONE, 1000), GTMaterials.Water.getFluid(1000)).duration(600).EUt(VA[IV]).save(provider);
        LARGE_CHEMICAL_RECIPES.recipeBuilder(id("liquid_crystal_kevlar")).circuitMeta(1)
                .inputItems(dust, GTMaterials.CalciumChloride, 1).inputItems(dust, PARA_PHENYLENEDIAMINE, 9).inputItems(dust, TEREPHTHALOYL_CHLORIDE, 9)
                .inputFluids(f(N_METHYL_PYRROLIDONE, 1000))
                .outputFluids(f(LIQUID_CRYSTAL_KEVLAR, 9000), GTMaterials.DilutedHydrochloricAcid.getFluid(2000)).duration(600).EUt(VA[UV]).save(provider);
        // GTNH spins it through a spinneret; here the cylinder mold
        FLUID_SOLIDFICATION_RECIPES.recipeBuilder(id("kevlar_fiber")).notConsumable(GTItems.SHAPE_MOLD_CYLINDER.asStack())
                .inputFluids(f(LIQUID_CRYSTAL_KEVLAR, 144)).outputItems(GTAAItems.KEVLAR_FIBER.asStack(8))
                .duration(800).EUt(VA[EV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("woven_kevlar")).circuitMeta(8)
                .inputItems(GTAAItems.KEVLAR_FIBER.asStack(8)).outputItems(GTAAItems.WOVEN_KEVLAR.asStack())
                .duration(300).EUt(VA[EV]).save(provider);
        CHEMICAL_BATH_RECIPES.recipeBuilder(id("kevlar_plate"))
                .inputItems(GTAAItems.WOVEN_KEVLAR.asStack()).inputFluids(f(POLYURETHANE_RESIN, 1000)).outputItems(plate, KEVLAR, 1)
                .duration(1200).EUt(VA[LV]).save(provider);
        // polyurethane resin and its feeds
        LARGE_CHEMICAL_RECIPES.recipeBuilder(id("polyurethane_resin")).circuitMeta(1)
                .inputItems(dust, KEVLAR_CATALYST, 1).inputItems(dust, PENTAERYTHRITOL, 1).inputItems(dust, MDI, 5)
                .inputFluids(f(ETHYLENE_GLYCOL, 4000), f(SILICONE_OIL, 1000)).outputFluids(f(POLYURETHANE_RESIN, 1000))
                .duration(200).EUt(VA[UV]).save(provider);
        LARGE_CHEMICAL_RECIPES.recipeBuilder(id("polyurethane_catalyst_a")).circuitMeta(1)
                .inputItems(dust, GTMaterials.Tin, 1)
                .inputFluids(f(BUTANOL, 2000), f(PROPIONIC_ACID, 1000), GTMaterials.Iron3Chloride.getFluid(100))
                .outputItems(dust, KEVLAR_CATALYST, 1).duration(600).EUt(VA[EV]).save(provider);
        LARGE_CHEMICAL_RECIPES.recipeBuilder(id("butanol")).circuitMeta(1).notConsumable(dust, GTMaterials.Palladium)
                .inputFluids(GTMaterials.Butyraldehyde.getFluid(1000), GTMaterials.Hydrogen.getFluid(2000)).outputFluids(f(BUTANOL, 1000))
                .duration(200).EUt(VA[LV]).save(provider);
        // GTNH carbonylates with nickel tetracarbonyl; here a nickel dust it keeps
        LARGE_CHEMICAL_RECIPES.recipeBuilder(id("propionic_acid")).circuitMeta(1).notConsumable(dust, GTMaterials.Nickel)
                .inputFluids(GTMaterials.Ethylene.getFluid(1000), GTMaterials.CarbonMonoxide.getFluid(1000), GTMaterials.Water.getFluid(1000))
                .outputFluids(f(PROPIONIC_ACID, 1000)).duration(200).EUt(VA[EV]).save(provider);
        LARGE_CHEMICAL_RECIPES.recipeBuilder(id("acetaldehyde")).circuitMeta(5)
                .inputFluids(GTMaterials.Ethylene.getFluid(2000), GTMaterials.Oxygen.getFluid(1000)).outputFluids(f(ACETALDEHYDE, 1000))
                .duration(200).EUt(VA[MV]).save(provider);
        LARGE_CHEMICAL_RECIPES.recipeBuilder(id("pentaerythritol"))
                .inputItems(dust, GTMaterials.SodiumHydroxide, 1).inputFluids(GTMaterials.Formaldehyde.getFluid(4000), f(ACETALDEHYDE, 1000))
                .outputItems(dust, PENTAERYTHRITOL, 21).outputFluids(GTMaterials.CarbonMonoxide.getFluid(1000))
                .duration(600).EUt(VA[HV]).save(provider);
        LARGE_CHEMICAL_RECIPES.recipeBuilder(id("phosgene")).circuitMeta(1)
                .inputFluids(GTMaterials.CarbonMonoxide.getFluid(1000), GTMaterials.Chlorine.getFluid(2000)).outputFluids(f(PHOSGENE, 1000))
                .duration(100).EUt(VA[HV]).save(provider);
        LARGE_CHEMICAL_RECIPES.recipeBuilder(id("diaminodiphenylmethane_mixture")).circuitMeta(1)
                .inputFluids(f(ANILINE, 2000), GTMaterials.Formaldehyde.getFluid(1000), GTMaterials.HydrochloricAcid.getFluid(100))
                .outputFluids(f(DIAMINODIPHENYLMETHANE_MIXTURE, 1000), GTMaterials.Water.getFluid(1000)).duration(400).EUt(VA[EV]).save(provider);
        LARGE_CHEMICAL_RECIPES.recipeBuilder(id("diphenylmethane_diisocyanate_mixture")).circuitMeta(1)
                .inputFluids(f(DIAMINODIPHENYLMETHANE_MIXTURE, 1000), f(PHOSGENE, 2000))
                .outputFluids(f(MDI_MIXTURE, 1000), GTMaterials.HydrochloricAcid.getFluid(4000)).duration(600).EUt(VA[EV]).save(provider);
        DISTILLATION_RECIPES.recipeBuilder(id("diphenylmethane_diisocyanate"))
                .inputFluids(f(MDI_MIXTURE, 1000)).outputItems(dust, MDI, 5).outputFluids(f(ANILINE, 100))
                .duration(400).EUt(VA[EV]).disableDistilleryRecipes(true).save(provider);
        LARGE_CHEMICAL_RECIPES.recipeBuilder(id("ethylene_oxide")).circuitMeta(2)
                .inputItems(dust, GTMaterials.Silver, 1).inputItems(dust, GTMaterials.Sapphire, 1)
                .inputFluids(GTMaterials.Ethylene.getFluid(1000), GTMaterials.Oxygen.getFluid(1000)).outputFluids(f(ETHYLENE_OXIDE, 1000))
                .duration(50).EUt(VA[HV]).save(provider);
        LARGE_CHEMICAL_RECIPES.recipeBuilder(id("ethylene_glycol")).circuitMeta(1)
                .inputFluids(f(ETHYLENE_OXIDE, 1000), GTMaterials.Water.getFluid(1000)).outputFluids(f(ETHYLENE_GLYCOL, 1000))
                .duration(200).EUt(VA[HV]).save(provider);
        LARGE_CHEMICAL_RECIPES.recipeBuilder(id("silicone_oil")).circuitMeta(2)
                .inputFluids(f(ETHYLENE_OXIDE, 1000), GTMaterials.Dimethyldichlorosilane.getFluid(4000), GTMaterials.Water.getFluid(5000))
                .outputFluids(f(SILICONE_OIL, 5000)).duration(15).EUt(VA[EV]).save(provider);
        // ethanol gasoline (GTNH's petrochemistry): raw gasoline cut with ethanol, burns like gasoline
        LARGE_CHEMICAL_RECIPES.recipeBuilder(id("ethanol_gasoline")).circuitMeta(3)
                .inputFluids(GTMaterials.RawGasoline.getFluid(1000), GTMaterials.Ethanol.getFluid(1000)).outputFluids(f(ETHANOL_GASOLINE, 2000))
                .duration(100).EUt(VA[EV]).save(provider);
        COMBUSTION_GENERATOR_FUELS.recipeBuilder(id("ethanol_gasoline_fuel"))
                .inputFluids(f(ETHANOL_GASOLINE, 1)).duration(60).EUt(-V[LV]).save(provider);
    }

    // ---------------------------------------------------------------- biological catalyst media

    private static void biology(Consumer<FinishedRecipe> provider) {
        ItemStack stemCells = is("gtceu:stem_cells", 8);
        if (stemCells.isEmpty()) return;
        LARGE_CHEMICAL_RECIPES.recipeBuilder(id("unknown_nutrient_agar")).circuitMeta(1)
                .inputItems(dust, GTMaterials.Agar, 4).inputItems(stemCells).inputItems(dust, GTMaterials.Meat, 4)
                .inputFluids(GTMaterials.SterileGrowthMedium.getFluid(1000)).outputFluids(f(UNKNOWN_NUTRIENT_AGAR, 1000))
                .duration(600).EUt(VA[UHV]).save(provider);
        // GTNH brews the broth in a bacterial vat from energium, mytryl and Pam's seaweed; here kelp and GTCA's mytryl
        ItemStack mytryl = is("gtca:mytryl_dust", 4);
        var broth = MIXER_RECIPES.recipeBuilder(id("seaweed_broth"))
                .inputItems(new ItemStack(Items.KELP, 16))
                .inputFluids(f(UNKNOWN_NUTRIENT_AGAR, 1000)).outputFluids(f(SEAWEED_BROTH, 1000)).duration(1200).EUt(VA[UHV]);
        if (!mytryl.isEmpty()) broth.inputItems(mytryl);
        ItemStack energium = is("gtceu:energium_dust", 4);
        if (!energium.isEmpty()) broth.inputItems(energium);
        broth.save(provider);
        // GTNH centrifuges Tau Ceti E seaweed out of the broth and extracts it; the seaweed is GalaxySpace's, so one step
        CENTRIFUGE_RECIPES.recipeBuilder(id("tceti_e_seaweed_extract"))
                .inputFluids(f(SEAWEED_BROTH, 1000)).outputItems(GTAAItems.TCETI_E_SEAWEED_EXTRACT.asStack())
                .outputFluids(GTMaterials.Water.getFluid(500)).duration(3600).EUt(VA[UHV]).save(provider);
        ItemStack cosmic = is("gtca:cosmic_neutronium_dust", 4);
        if (!cosmic.isEmpty()) {
            // GTNH's: stem cells and cosmic neutronium in the sterilized bio medium make bio cells
            LARGE_CHEMICAL_RECIPES.recipeBuilder(id("bio_cells")).circuitMeta(1)
                    .inputItems(is("gtceu:stem_cells", 32)).inputItems(cosmic.copy())
                    .inputFluids(f(STERILIZED_BIO_MEDIUM, 2000)).outputItems(GTAAItems.BIO_CELLS.asStack(32))
                    .outputFluids(GTMaterials.Mutagen.getFluid(2000)).duration(1200).EUt(VA[UV]).save(provider);
            // the first bio cells, before there is any bio medium: half as many, in growth medium
            LARGE_CHEMICAL_RECIPES.recipeBuilder(id("bio_cells_from_growth_medium")).circuitMeta(2)
                    .inputItems(is("gtceu:stem_cells", 32)).inputItems(cosmic.copy())
                    .inputFluids(GTMaterials.SterileGrowthMedium.getFluid(2000)).outputItems(GTAAItems.BIO_CELLS.asStack(16))
                    .duration(2400).EUt(VA[UHV]).save(provider);
        }
        // GTNH's bacterial vat: bio cells, the seaweed extract and infinity catalyst in mutagen
        LARGE_CHEMICAL_RECIPES.recipeBuilder(id("raw_bio_catalyst_medium"))
                .inputItems(GTAAItems.BIO_CELLS.asStack(4)).inputItems(GTAAItems.TCETI_E_SEAWEED_EXTRACT.asStack())
                .inputItems(new ItemStack(Items.LIGHT))
                .inputFluids(GTMaterials.Mutagen.getFluid(4000)).outputFluids(f(RAW_BIO_MEDIUM, 4000))
                .duration(1200).EUt(VA[UHV]).save(GTAACompatRecipes.needing(provider, "avaritia",
                        java.util.Map.of(Items.LIGHT, "avaritia:infinity_catalyst")));
        FLUID_HEATER_RECIPES.recipeBuilder(id("sterilized_bio_catalyst_medium")).circuitMeta(1)
                .inputFluids(f(RAW_BIO_MEDIUM, 1000)).outputFluids(f(STERILIZED_BIO_MEDIUM, 1000))
                .duration(200).EUt(VA[LuV]).save(provider);
    }

    // ---------------------------------------------------------------- prismatic acid (GT5-Unofficial NetheriteRecipes)

    private static void prismatic(Consumer<FinishedRecipe> provider) {
        // GTNH grows prismarine shards from red algae; here from kelp
        AUTOCLAVE_RECIPES.recipeBuilder(id("prismarine_shard"))
                .inputItems(new ItemStack(Items.KELP, 32)).inputItems(dust, GTMaterials.CertusQuartz, 32)
                .inputFluids(purified(1, 8000)).outputItems(new ItemStack(Items.PRISMARINE_SHARD, 8))
                .duration(300).EUt(VA[LuV]).save(provider);
        // GTNH's dissolution tank
        MIXER_RECIPES.recipeBuilder(id("prismarine_solution"))
                .inputItems(new ItemStack(Items.PRISMARINE_SHARD, 24))
                .inputFluids(GTMaterials.HydrofluoricAcid.getFluid(4000), GTMaterials.HydrogenPeroxide.getFluid(4000))
                .outputItems(dust, GTMaterials.CertusQuartz, 4).outputFluids(f(PRISMARINE_SOLUTION, 8000))
                .duration(400).EUt(VA[IV]).save(provider);
        MIXER_RECIPES.recipeBuilder(id("prismarine_solution_recycled"))
                .inputItems(new ItemStack(Items.PRISMARINE_SHARD, 6))
                .inputFluids(f(PRISMARINE_CONTAMINATED_PEROXIDE, 6000), GTMaterials.HydrogenPeroxide.getFluid(2000))
                .outputItems(dust, GTMaterials.NetherQuartz, 1).outputFluids(f(PRISMARINE_SOLUTION, 8000))
                .duration(400).EUt(VA[IV]).save(provider);
        // GTNH's chemical bath takes two fluids; the large chemical reactor here
        LARGE_CHEMICAL_RECIPES.recipeBuilder(id("prismarine_rich_nitrobenzene")).circuitMeta(1)
                .inputFluids(f(PRISMARINE_SOLUTION, 1000), GTMaterials.Nitrobenzene.getFluid(2000))
                .outputFluids(f(PRISMARINE_CONTAMINATED_PEROXIDE, 1000), f(PRISMARINE_RICH_NITROBENZENE, 2000))
                .duration(300).EUt(VA[EV]).save(provider);
        LARGE_CHEMICAL_RECIPES.recipeBuilder(id("prismarine_rich_nitrobenzene_recycled")).circuitMeta(2)
                .inputFluids(f(PRISMARINE_SOLUTION, 1000), f(PRISMARINE_CONTAMINATED_NITROBENZENE, 3000))
                .outputFluids(f(PRISMARINE_CONTAMINATED_PEROXIDE, 1000), f(PRISMARINE_RICH_NITROBENZENE, 2000))
                .duration(600).EUt(VA[IV]).save(provider);
        LARGE_CHEMICAL_RECIPES.recipeBuilder(id("strontium_hydroxide"))
                .inputItems(dust, GTMaterials.Strontium, 1).inputFluids(GTMaterials.Oxygen.getFluid(1000), GTMaterials.Hydrogen.getFluid(1000))
                .outputItems(dust, STRONTIUM_HYDROXIDE, 3).duration(200).EUt(VA[MV]).save(provider);
        // GTNH's chemical plant
        LARGE_CHEMICAL_RECIPES.recipeBuilder(id("prismarine_precipitate"))
                .inputItems(dust, STRONTIUM_HYDROXIDE, 42).inputFluids(f(PRISMARINE_RICH_NITROBENZENE, 16000))
                .outputItems(GTAAItems.PRISMARINE_PRECIPITATE.asStack(8))
                .outputFluids(f(PRISMARINE_CONTAMINATED_NITROBENZENE, 12000), GTMaterials.Nitrobenzene.getFluid(4000))
                .duration(800).EUt(VA[LuV]).save(provider);
        // GTNH engraves with a magneto-resonatic lens and crystalline alloy; the gem (GT: New Age) is the lens here,
        // and this engraver takes no fluid
        ItemStack resonatic = is("gtna:magneto_resonatic_gem", 1);
        var engrave = LASER_ENGRAVER_RECIPES.recipeBuilder(id("prismatic_crystal"))
                .inputItems(GTAAItems.PRISMARINE_PRECIPITATE.asStack()).outputItems(GTAAItems.PRISMATIC_CRYSTAL.asStack())
                .duration(200).EUt(VA[LuV]);
        if (!resonatic.isEmpty()) engrave.notConsumable(resonatic); else engrave.notConsumable(lens, GTMaterials.Diamond);
        engrave.save(provider);
        // GTNH's vacuum furnace (7200 K)
        BLAST_RECIPES.recipeBuilder(id("prismatic_gas"))
                .inputItems(GTAAItems.PRISMATIC_CRYSTAL.asStack())
                .inputFluids(plasma("boron", 100, GTMaterials.Helium.getFluid(1000)))
                .outputFluids(f(PRISMATIC_GAS, 1000)).blastFurnaceTemp(7200).duration(1600).EUt(VA[LuV]).save(provider);
        // GTNH freezes it with liquid nitrogen; liquid air here
        VACUUM_RECIPES.recipeBuilder(id("prismatic_acid"))
                .inputFluids(f(PRISMATIC_GAS, 4000), GTMaterials.LiquidAir.getFluid(12000)).outputFluids(f(PRISMATIC_ACID, 16000))
                .duration(500).EUt(VA[ZPM]).save(provider);
    }

    // ---------------------------------------------------------------- netherite (GT5-Unofficial NetheriteRecipes)

    private static void netherite(Consumer<FinishedRecipe> provider) {
        VACUUM_RECIPES.recipeBuilder(id("nether_semifluid"))
                .inputFluids(GTMaterials.NetherAir.getFluid(1000)).outputFluids(f(NETHER_SEMIFLUID, 100))
                .duration(200).EUt(VA[LV]).save(provider);
        // GTNH distils 100 000 mB at once; a tenth here, the same proportions
        DISTILLATION_RECIPES.recipeBuilder(id("nether_semifluid_distillation"))
                .inputFluids(f(NETHER_SEMIFLUID, 12500)).outputItems(GTAAItems.HEAVY_HELLISH_MUD.asStack())
                .outputFluids(f(NEFARIOUS_GAS, 1000), GTMaterials.CoalGas.getFluid(2000), GTMaterials.SulfurTrioxide.getFluid(2625),
                        GTMaterials.SulfurDioxide.getFluid(4750), GTMaterials.NitrogenDioxide.getFluid(1750), GTMaterials.Neon.getFluid(450))
                .duration(480).EUt(VA[IV]).disableDistilleryRecipes(true).save(provider);
        CRACKING_RECIPES.recipeBuilder(id("nefarious_oil")).circuitMeta(1)
                .inputFluids(purified(1, 4000), f(NEFARIOUS_GAS, 16000)).outputFluids(f(NEFARIOUS_OIL, 12000))
                .duration(520).EUt(VA[IV]).save(provider);
        CRACKING_RECIPES.recipeBuilder(id("nefarious_oil_grade_2")).circuitMeta(2)
                .inputFluids(purified(2, 1000), f(NEFARIOUS_GAS, 16000)).outputFluids(f(NEFARIOUS_OIL, 18000))
                .duration(120).EUt(VA[IV]).save(provider);
        // GTNH floats it off milled netherrack (GT++'s IsaMill line); here netherrack washed in nefarious oil
        MIXER_RECIPES.recipeBuilder(id("poor_nether_waste"))
                .inputItems(dust, GTMaterials.Netherrack, 16).inputFluids(f(NEFARIOUS_OIL, 1000), GTMaterials.DistilledWater.getFluid(8000))
                .outputFluids(f(POOR_NETHER_WASTE, 8000)).duration(300).EUt(VA[IV]).save(provider);
        MIXER_RECIPES.recipeBuilder(id("rich_nether_waste"))
                .inputItems(GTAAItems.HEAVY_HELLISH_MUD.asStack(32)).inputFluids(f(POOR_NETHER_WASTE, 16000))
                .outputFluids(f(RICH_NETHER_WASTE, 16000)).duration(300).EUt(VA[ZPM]).save(provider);
        CHEMICAL_BATH_RECIPES.recipeBuilder(id("hot_netherite_scrap"))
                .inputItems(new ItemStack(Items.NETHERITE_SCRAP)).inputFluids(GTMaterials.Lava.getFluid(100))
                .outputItems(GTAAItems.HOT_NETHERITE_SCRAP.asStack()).duration(500).EUt(VA[MV]).save(provider);
        AUTOCLAVE_RECIPES.recipeBuilder(id("netherite_scrap_seed"))
                .inputItems(GTAAItems.HOT_NETHERITE_SCRAP.asStack(2)).inputFluids(f(RICH_NETHER_WASTE, 2000))
                .chancedOutput(GTAAItems.NETHERITE_SCRAP_SEED.asStack(), 1000, 0).outputItems(new ItemStack(Items.NETHERITE_SCRAP, 2))
                .duration(1200).EUt(VA[IV]).save(provider);
        // GTNH's chemical bath takes two items; the mixer here
        MIXER_RECIPES.recipeBuilder(id("brittle_netherite_scrap"))
                .inputItems(GTAAItems.HOT_NETHERITE_SCRAP.asStack(16)).inputItems(GTAAItems.HEAVY_HELLISH_MUD.asStack(16))
                .inputFluids(f(POOR_NETHER_WASTE, 8000))
                .outputItems(GTAAItems.BRITTLE_NETHERITE_SCRAP.asStack(3)).outputItems(new ItemStack(Items.NETHERITE_SCRAP, 16))
                .duration(200).EUt(VA[UHV]).save(provider);
        CHEMICAL_BATH_RECIPES.recipeBuilder(id("brittle_netherite_scrap_from_seed"))
                .inputItems(GTAAItems.NETHERITE_SCRAP_SEED.asStack()).inputFluids(f(POOR_NETHER_WASTE, 16000))
                .chancedOutput(GTAAItems.BRITTLE_NETHERITE_SCRAP.asStack(3), 5000, 0).chancedOutput(GTAAItems.NETHERITE_SCRAP_SEED.asStack(), 5000, 0)
                .duration(1200).EUt(VA[IV]).save(provider);
        MACERATOR_RECIPES.recipeBuilder(id("netherite_nanoparticles"))
                .inputItems(GTAAItems.BRITTLE_NETHERITE_SCRAP.asStack()).outputItems(GTAAItems.NETHERITE_NANOPARTICLES.asStack())
                .duration(320).EUt(VA[LuV]).save(provider);
        // GTNH fuses hellish metal in a Draconic fusion crafter; an alloy blast smelter here
        var abs = com.gregtechceu.gtceu.api.registry.GTRegistries.RECIPE_TYPES.get(new ResourceLocation("gtceu", "alloy_blast_smelter"));
        (abs != null ? abs : BLAST_RECIPES).recipeBuilder(id("hellish_metal"))
                .inputItems(dust, GTMaterials.Rhodium, 9).inputItems(new ItemStack(Items.BLAZE_POWDER, 16)).circuitMeta(4)
                .inputFluids(GTMaterials.Lava.getFluid(1000)).outputFluids(f(HELLISH_METAL, 1296))
                .blastFurnaceTemp(7500).duration(600).EUt(VA[ZPM]).save(provider);
        // GT5-Unofficial NetheriteRecipes: enriched naquadah dissolved into prismatic acid
        (abs != null ? abs : BLAST_RECIPES).recipeBuilder(id("prismatic_naquadah"))
                .inputItems(dust, GTMaterials.NaquadahEnriched, 32).circuitMeta(2)
                .inputFluids(f(PRISMATIC_ACID, 8000)).outputFluids(f(PRISMATIC_NAQUADAH, 2304))
                .blastFurnaceTemp(7200).duration(400).EUt(VA[LuV]).save(provider);
        BLAST_RECIPES.recipeBuilder(id("intensely_bonded_netherite_nanoparticles")).circuitMeta(1)
                .inputItems(GTAAItems.NETHERITE_NANOPARTICLES.asStack()).inputFluids(f(HELLISH_METAL, 144))
                .outputItems(GTAAItems.INTENSELY_BONDED_NETHERITE_NANOPARTICLES.asStack())
                .blastFurnaceTemp(7500).duration(300).EUt(VA[ZPM]).save(provider);
        // GTNH bonds them to infused gold in an arc furnace to make netherite; gold here, vanilla netherite out
        BLAST_RECIPES.recipeBuilder(id("netherite_ingot")).circuitMeta(2)
                .inputItems(ingot, GTMaterials.Gold, 1).inputItems(GTAAItems.INTENSELY_BONDED_NETHERITE_NANOPARTICLES.asStack())
                .inputFluids(plasma("boron", 2, GTMaterials.Helium.getFluid(100)))
                .outputItems(new ItemStack(Items.NETHERITE_INGOT)).blastFurnaceTemp(7600).duration(80).EUt(VA[LuV]).save(provider);
    }

    // ---------------------------------------------------------------- Ce:LuAG (GTNH-Lanthanides)

    private static void garnet(Consumer<FinishedRecipe> provider) {
        MIXER_RECIPES.recipeBuilder(id("cerium_lutetium_blend")).circuitMeta(4)
                .inputItems(dust, GTMaterials.Cerium, 1).inputItems(dust, GTMaterials.Lutetium, 3).inputItems(dust, GTMaterials.Sapphire, 5)
                .outputItems(dust, CERIUM_LUTETIUM_BLEND, 9).duration(100).EUt(VA[UV]).save(provider);
        AUTOCLAVE_RECIPES.recipeBuilder(id("cerium_lutetium_garnet_seed"))
                .inputItems(dust, CERIUM_LUTETIUM_BLEND, 1).inputFluids(GTMaterials.Lutetium.getFluid(1152))
                .chancedOutput(gem, CERIUM_LUTETIUM_GARNET, 514, 0).duration(500).EUt(VA[UV]).save(provider);
        AUTOCLAVE_RECIPES.recipeBuilder(id("cerium_lutetium_garnet_oganesson"))
                .inputItems(dust, CERIUM_LUTETIUM_BLEND, 1).inputItems(gem, CERIUM_LUTETIUM_GARNET, 1)
                .inputFluids(GTMaterials.Oganesson.getFluid(10))
                .outputItems(gemExquisite, CERIUM_LUTETIUM_GARNET, 1).chancedOutput(gemExquisite, CERIUM_LUTETIUM_GARNET, 2, 2000, 0)
                .duration(128).EUt(VA[UHV]).save(provider);
        FORGE_HAMMER_RECIPES.recipeBuilder(id("cerium_lutetium_garnet_exquisite"))
                .inputItems(gemExquisite, CERIUM_LUTETIUM_GARNET, 1).outputItems(gemFlawless, CERIUM_LUTETIUM_GARNET, 2)
                .duration(64).EUt(VA[LV]).save(provider);
        FORGE_HAMMER_RECIPES.recipeBuilder(id("cerium_lutetium_garnet_flawless"))
                .inputItems(gemFlawless, CERIUM_LUTETIUM_GARNET, 1).outputItems(gem, CERIUM_LUTETIUM_GARNET, 2)
                .duration(64).EUt(VA[LV]).save(provider);
    }

    // ---------------------------------------------------------------- lanthanide nano resins (GTNH-Lanthanides)

    private static void nanoResins(Consumer<FinishedRecipe> provider) {
        // P-507 (GoodGenerator's extractant); GTNH builds it from 2-ethylhexanol; phosphoric acid and butanol here
        LARGE_CHEMICAL_RECIPES.recipeBuilder(id("p507")).circuitMeta(1)
                .inputFluids(GTMaterials.PhosphoricAcid.getFluid(1000), f(BUTANOL, 2000))
                .outputFluids(f(P507, 1000), GTMaterials.Water.getFluid(2000)).duration(400).EUt(VA[EV]).save(provider);
        Material[] metal = { GTMaterials.Lanthanum, GTMaterials.Praseodymium, GTMaterials.Cerium, GTMaterials.Neodymium,
                GTMaterials.Samarium, GTMaterials.Europium, GTMaterials.Gadolinium, GTMaterials.Terbium, GTMaterials.Dysprosium,
                GTMaterials.Holmium, GTMaterials.Erbium, GTMaterials.Thulium, GTMaterials.Ytterbium, GTMaterials.Lutetium };
        for (int i = 0; i < ELEMENTS.length; i++) {
            String e = ELEMENTS[i];
            Material m = metal[i];
            // GTNH's digester; the dust here (few of these have ores in this pack)
            LARGE_CHEMICAL_RECIPES.recipeBuilder(id("chloride_concentrate/" + e)).circuitMeta(1)
                    .inputItems(dust, m, 4).inputFluids(GTMaterials.HydrochloricAcid.getFluid(4000))
                    .outputFluids(f(CHLORIDE_CONCENTRATE[i], 1000), GTMaterials.Hydrogen.getFluid(2000)).duration(200).EUt(VA[ZPM]).save(provider);
            // GTNH engraves the resin with carbon nanites and a mysterious crystal lens; graphene and the reactor here
            LARGE_CHEMICAL_RECIPES.recipeBuilder(id("nano_resin/" + e)).circuitMeta(2)
                    .inputItems(dust, m, 1).inputItems(dust, GTMaterials.Graphene, 1).inputFluids(f(P507, 4000))
                    .outputFluids(f(NANO_RESIN[i], 1000)).duration(200).EUt(VA[UV]).save(provider);
            LARGE_CHEMICAL_RECIPES.recipeBuilder(id("filled_nano_resin/" + e)).circuitMeta(3)
                    .inputFluids(f(NANO_RESIN[i], 1000), f(CHLORIDE_CONCENTRATE[i], 1000))
                    .outputFluids(f(FILLED_NANO_RESIN[i], 1000), f(CHLORINATED_RARE_EARTH_CONCENTRATE, 1000))
                    .duration(20).EUt(VA[UV]).save(provider);
            ELECTROLYZER_RECIPES.recipeBuilder(id("nano_resin_recovery/" + e))
                    .inputFluids(f(FILLED_NANO_RESIN[i], 1000)).outputItems(dust, m, 4).outputFluids(f(NANO_RESIN[i], 1000))
                    .duration(100).EUt(VA[UV]).save(provider);
        }
    }

    // ---------------------------------------------------------------- fluid -> ingot / gem -> dust
    /**
     * These lines end in a fluid (or a gem), but GregTech makes no solidifier recipe for addon materials with
     * DISABLE_DECOMPOSITION, so their ingots, plates, foils and frames (the Exothermic Hearth's Prismatic Naquadah
     * frames, the Dyson Swarm Deployment Casing's Radox Polymer foil) could never be made.
     */
    private static void solidify(Consumer<FinishedRecipe> provider) {
        Object[][] metals = { { RADOX_POLYMER, UV }, { KEVLAR, ZPM }, { PRISMATIC_NAQUADAH, LuV }, { HELLISH_METAL, LuV } };
        for (Object[] m : metals) {
            Material mat = (Material) m[0];
            int tier = (Integer) m[1];
            FLUID_SOLIDFICATION_RECIPES.recipeBuilder(id("solidify_" + mat.getName()))
                    .notConsumable(com.gregtechceu.gtceu.common.data.GTItems.SHAPE_MOLD_INGOT.asStack())
                    .inputFluids(f(mat, 144)).outputItems(ingot, mat)
                    .duration(100).EUt(VA[tier]).save(provider);
        }
        MACERATOR_RECIPES.recipeBuilder(id("macerate_cerium_lutetium_garnet"))
                .inputItems(gem, CERIUM_LUTETIUM_GARNET).outputItems(dust, CERIUM_LUTETIUM_GARNET)
                .duration(200).EUt(VA[LV]).save(provider);
    }
}
