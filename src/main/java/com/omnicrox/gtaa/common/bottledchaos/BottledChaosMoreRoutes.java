package com.omnicrox.gtaa.common.bottledchaos;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.omnicrox.gtaa.common.data.GTAARecipeTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.omnicrox.gtaa.common.bottledchaos.RouteCatalog.step;

/**
 * The rest of Twist Space Technology's credential routes, re-expressed with this pack's recipes (the original classes
 * are named at each block; costs and rated voltages are the original's). Every item, fluid and recipe type is looked
 * up by id, so a route whose mod is missing logs one line and is left out.
 * <p>
 * Not here: honeycomb (needs Forestry's bee combs, which this pack does not have), magmatter and quark-gluon plasma
 * (this pack makes them in the godforge's own code, not with recipes a chain could follow).
 */
final class BottledChaosMoreRoutes {

    private BottledChaosMoreRoutes() {}

    static Item I(String id) {
        Item i = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
        return i == null || i == Items.AIR ? null : i;
    }

    static Fluid F(String id) {
        Fluid f = ForgeRegistries.FLUIDS.getValue(new ResourceLocation(id));
        return f == null || f == Fluids.EMPTY ? null : f;
    }

    static GTRecipeType T(String id) {
        return GTRegistries.RECIPE_TYPES.get(new ResourceLocation(id));
    }

    /** item or fluid ids; "f:" marks a fluid */
    static List<Object> L(String... ids) {
        List<Object> out = new ArrayList<>();
        for (String id : ids) out.add(id.startsWith("f:") ? F(id.substring(2)) : I(id));
        return out;
    }

    static Object O(String id) {
        return id.startsWith("f:") ? F(id.substring(2)) : I(id);
    }

    static void register() {
        isaMill();
        platinumResidues();
        petrochemistry();
        naquadahFuels();
        fusion();
        biological();
        exotic();
    }

    // ---------------------------------------------------------------- IsaMill (BottledChaosIsaMillRecipes)

    /** mineral, rated tier, products of GTCA's thermal reactor (main first) */
    private static void isaMill() {
        Object[][] minerals = {
                { "sphalerite", LuV, "gtceu:indium_dust", "gtceu:zinc_dust", "gtceu:germanium_dust", "gtceu:iron_dust" },
                { "chalcopyrite", IV, "gtceu:indium_dust", "gtceu:copper_dust", "gtceu:cadmium_dust", "gtceu:iron_dust" },
                { "nickel", IV, "gtceu:nickel_dust", "gtceu:cobalt_dust", "gtceu:rhodium_dust", "gtceu:ruthenium_dust" },
                { "platinum", LuV, "gtceu:platinum_dust", "gtceu:palladium_dust", "gtceu:iridium_dust", "gtceu:rhodium_dust", "gtceu:ruthenium_dust" },
                { "pentlandite", LuV, "gtceu:iron_dust", "gtceu:nickel_dust" },
                { "redstone", IV, "minecraft:redstone", "gtceu:chromium_dust", "gtceu:gold_dust" },
                { "spessartine", LuV, "gtceu:manganese_dust", "gtceu:aluminium_dust", "gtceu:iridium_dust" },
                { "grossular", LuV, "gtceu:calcium_dust", "gtceu:aluminium_dust", "gtceu:tungsten_dust" },
                { "almandine", LuV, "gtceu:aluminium_dust", "gtceu:magnesium_dust", "gtceu:yttrium_dust" },
                { "pyrope", EV, "gtceu:magnesium_dust", "gtceu:borax_dust", "gtceu:manganese_dust" },
                { "monazite", UV, "gtceu:europium_dust", "gtceu:lanthanum_dust", "gtceu:lutetium_dust" } };
        GTRecipeType mill = T("gtceu:isamill"), cell = T("gtceu:flotation_cell_regulator"), reactor = T("gtceu:thermal_reactor");
        GTRecipeType gtnaMill = T("gtna:isa_mill"), beneficiation = T("gtna:flotating_beneficiation"), drying = T("gtna:vacuum_drying");
        for (Object[] m : minerals) {
            String name = (String) m[0];
            int tier = (Integer) m[1];
            List<Object> products = new ArrayList<>();
            for (int i = 2; i < m.length; i++) products.add(I((String) m[i]));
            Item main = (Item) products.get(0);
            // GTCA: crushed ore -> IsaMill -> Flotation Cell -> Thermal Reactor (the original's trunk: milling,
            // flotation, drying)
            Item crushed = I("gtceu:crushed_" + name + "_ore"), milled = I("gtca:milled_" + name);
            Fluid froth = F("gtca:" + name + "_froth");
            RouteCatalog.registerChain("isamill", 1, V[tier], crushed, products,
                    step(mill, crushed, milled, -1), step(cell, milled, froth, -1), step(reactor, froth, main, -1));
            // GT: New Age: raw ore -> Isa Mill -> Flotating Beneficiation -> Vacuum Drying
            Item raw = I("gtceu:raw_" + name), milled2 = I("gtceu:milled_" + name);
            Fluid front = F("gtna:" + name + "_front");
            RouteCatalog.registerChain("isamill", 1, V[tier], raw, java.util.Arrays.asList((Object) main),
                    step(gtnaMill, raw, milled2, -1), step(beneficiation, milled2, front, -1), step(drying, front, main, -1));
        }
    }

    // ---------------------------------------------------------------- platinum residues (BottledChaosPlatinumRecipes)

    private static void platinumResidues() {
        GTRecipeType lcr = GTRecipeTypes.LARGE_CHEMICAL_RECIPES;
        // what platinum group sludge leaves after the platinum and palladium: the two residue mixtures
        RouteCatalog.registerChain("platinum_residue", 2, V[ZPM], I("gtceu:platinum_group_sludge_dust"),
                L("gtceu:inert_metal_mixture_dust", "gtceu:rarest_metal_mixture_dust", "gtceu:platinum_sludge_residue_dust"),
                step(GTRecipeTypes.CENTRIFUGE_RECIPES, I("gtceu:platinum_group_sludge_dust"), I("gtceu:inert_metal_mixture_dust"), -1));
        // crude rhodium: the inert mixture in sulfuric acid, then the rhodium sulfate split
        RouteCatalog.registerChain("crude_rhodium_metal", 2, V[ZPM], I("gtceu:inert_metal_mixture_dust"), L("gtceu:rhodium_dust"),
                step(lcr, I("gtceu:inert_metal_mixture_dust"), F("gtceu:rhodium_sulfate"), -1),
                step(GTRecipeTypes.ELECTROLYZER_RECIPES, F("gtceu:rhodium_sulfate"), I("gtceu:rhodium_dust"), -1));
        // leach residue: the same leach, the ruthenium tetroxide reduced with carbon
        RouteCatalog.registerChain("leach_residue", 2, V[ZPM], I("gtceu:inert_metal_mixture_dust"), L("gtceu:ruthenium_dust"),
                step(lcr, I("gtceu:inert_metal_mixture_dust"), I("gtceu:ruthenium_tetroxide_dust"), -1),
                step(lcr, I("gtceu:ruthenium_tetroxide_dust"), I("gtceu:ruthenium_dust"), -1));
        // rarest metal residue: hydrochloric acid, the osmium solution distilled, the tetroxide reduced
        RouteCatalog.registerChain("rarest_metal_residue", 2, V[ZPM], I("gtceu:rarest_metal_mixture_dust"),
                L("gtceu:osmium_dust", "gtceu:iridium_metal_residue_dust"),
                step(lcr, I("gtceu:rarest_metal_mixture_dust"), F("gtceu:acidic_osmium_solution"), -1),
                step(GTRecipeTypes.DISTILLATION_RECIPES, F("gtceu:acidic_osmium_solution"), I("gtceu:osmium_tetroxide_dust"), -1),
                step(lcr, I("gtceu:osmium_tetroxide_dust"), I("gtceu:osmium_dust"), -1));
        // iridium metal residue: centrifuged to the chloride, reduced with hydrogen
        RouteCatalog.registerChain("iridium_metal_residue", 2, V[ZPM], I("gtceu:iridium_metal_residue_dust"), L("gtceu:iridium_dust"),
                step(GTRecipeTypes.CENTRIFUGE_RECIPES, I("gtceu:iridium_metal_residue_dust"), I("gtceu:iridium_chloride_dust"), -1),
                step(lcr, I("gtceu:iridium_chloride_dust"), I("gtceu:iridium_dust"), -1));
    }

    // ---------------------------------------------------------------- petrochemistry (BottledChaosPetrochemicalRecipes)

    private static void petrochemistry() {
        GTRecipeType lcr = GTRecipeTypes.LARGE_CHEMICAL_RECIPES;
        // gasoline: naphtha blended to raw gasoline, toluene added, then high octane
        RouteCatalog.registerChain("gasoline_blending", 2, V[EV], F("gtceu:naphtha"), L("f:gtceu:high_octane_gasoline", "f:gtceu:gasoline"),
                step(lcr, F("gtceu:naphtha"), F("gtceu:raw_gasoline"), -1),
                step(lcr, F("gtceu:raw_gasoline"), F("gtceu:gasoline"), -1),
                step(lcr, F("gtceu:gasoline"), F("gtceu:high_octane_gasoline"), -1));
        // ethanol gasoline (GTAA's port of GTNH's): raw gasoline with ethanol
        RouteCatalog.registerChain("ethanol_gasoline_blending", 1, V[EV], F("gtceu:raw_gasoline"), L("f:gtapexadditions:ethanol_gasoline"),
                step(lcr, F("gtceu:raw_gasoline"), F("gtapexadditions:ethanol_gasoline"), -1));
    }

    // ---------------------------------------------------------------- naquadah fuel (BottledChaosNaquadahFuelRecipes)

    private static void naquadahFuels() {
        GTRecipeType refinery = GTAARecipeTypes.NAQUADAH_FUEL_REFINERY;
        RouteCatalog.registerChain("naquadah_fuel_preparation", 48, V[UEV], I("gtceu:naquadah_dust"),
                L("f:gtapexadditions:light_naquadah_fuel", "f:gtapexadditions:heavy_naquadah_fuel"),
                step(GTRecipeTypes.LARGE_CHEMICAL_RECIPES, I("gtceu:naquadah_dust"), F("gtapexadditions:naquadah_solution"), -1),
                step(GTRecipeTypes.DISTILLATION_RECIPES, F("gtapexadditions:naquadah_solution"), F("gtapexadditions:light_naquadah_fuel"), -1));
        RouteCatalog.registerChain("naquadah_fuel_preparation", 48, V[UEV], I("gtceu:naquadria_dust"),
                L("gtapexadditions:extremely_unstable_naquadah_dust"),
                step(GTRecipeTypes.BLAST_RECIPES, I("gtceu:naquadria_dust"), I("gtapexadditions:extremely_unstable_naquadah_dust"), -1));
        String[] mk = { null, "mki", "mkii", "mkiii", "mkiv", "mkv", "mkvi" };
        int[] cost = { 0, 0, 0, 32, 128, 256, 560 };
        for (int f = 3; f <= 6; f++) {
            Object from = f == 3 ? F("gtapexadditions:heavy_naquadah_fuel") : F("gtapexadditions:naquadah_based_liquid_fuel_" + mk[f - 1]);
            Fluid to = F("gtapexadditions:naquadah_based_liquid_fuel_" + mk[f]);
            RouteCatalog.registerChain("naquadah_fuel_" + f, cost[f], V[UEV], from, java.util.Arrays.asList((Object) to),
                    step(refinery, from, to, -1));
        }
    }

    // ---------------------------------------------------------------- fusion (BottledChaosFusionRecipes)

    private static void fusion() {
        String[][] reactions = {
                { "gtceu:neodymium", "gtceu:europium" }, { "gtceu:plutonium_241", "gtceu:americium_plasma" },
                { "gtceu:lutetium", "gtceu:americium" }, { "gtceu:enriched_naquadah", "gtceu:naquadria" },
                { "gtceu:americium", "gtceu:neutronium" }, { "gtceu:gallium", "gtceu:duranium" },
                { "gtceu:duranium", "gtceu:tritanium" }, { "gtceu:arsenic", "gtceu:darmstadtium" },
                { "gtceu:lanthanum", "gtceu:lutetium" }, { "gtceu:gold", "gtceu:radon" },
                { "gtceu:krypton", "gtceu:plutonium_241" }, { "gtceu:mercury", "gtceu:uranium_235" },
                { "gtceu:liquid_curium", "gtceu:liquid_californium" }, { "gtceu:plutonium_241", "gtceu:liquid_flerovium" },
                { "gtceu:oganesson", "gtna:metastable_oganesson" } };
        for (String[] r : reactions) {
            Fluid in = F(r[0]), out = F(r[1]);
            RouteCatalog.registerChain("fusion", 128, V[UEV], in, java.util.Arrays.asList((Object) out),
                    step(GTRecipeTypes.FUSION_RECIPES, in, out, -1));
        }
        // the crystal cycle (BottledChaosRecipePool): raw crystal chips hammered and regrown in europium
        RouteCatalog.registerChain("crystal_cycle", 1, V[HV], I("gtceu:raw_crystal_chip"), L("gtceu:raw_crystal_chip"),
                step(GTRecipeTypes.FORGE_HAMMER_RECIPES, I("gtceu:raw_crystal_chip"), I("gtceu:raw_crystal_chip_parts"), -1),
                step(GTRecipeTypes.AUTOCLAVE_RECIPES, I("gtceu:raw_crystal_chip_parts"), I("gtceu:raw_crystal_chip"), -1));
    }

    // ---------------------------------------------------------------- biology (BottledChaosBiologicalRecipes)

    private static void biological() {
        GTRecipeType lcr = GTRecipeTypes.LARGE_CHEMICAL_RECIPES;
        RouteCatalog.registerChain("growth_medium_sterilized", 16, V[UHV], I("gtceu:meat_dust"), L("f:gtceu:sterilized_growth_medium"),
                step(GTRecipeTypes.MIXER_RECIPES, I("gtceu:meat_dust"), F("gtceu:raw_growth_medium"), -1),
                step(GTRecipeTypes.FLUID_HEATER_RECIPES, F("gtceu:raw_growth_medium"), F("gtceu:sterilized_growth_medium"), -1));
        RouteCatalog.registerChain("stem_cells", 48, V[UHV], F("gtceu:sterilized_growth_medium"), L("gtceu:stem_cells"),
                step(lcr, F("gtceu:sterilized_growth_medium"), I("gtceu:stem_cells"), -1));
        // the rest of the biological line is GTAA's port of GTNH's (GTAAPortedChains)
        RouteCatalog.registerChain("seaweed_broth", 16, V[UHV], I("gtceu:stem_cells"), L("f:gtapexadditions:seaweed_broth"),
                step(lcr, I("gtceu:stem_cells"), F("gtapexadditions:unknown_nutrient_agar"), -1),
                step(GTRecipeTypes.MIXER_RECIPES, F("gtapexadditions:unknown_nutrient_agar"), F("gtapexadditions:seaweed_broth"), -1));
        RouteCatalog.registerChain("tau_ceti_e_seaweed_extract", 48, V[UHV], F("gtapexadditions:seaweed_broth"),
                L("gtapexadditions:tceti_e_seaweed_extract"),
                step(GTRecipeTypes.CENTRIFUGE_RECIPES, F("gtapexadditions:seaweed_broth"), I("gtapexadditions:tceti_e_seaweed_extract"), -1));
        RouteCatalog.registerChain("bio_medium_sterilized", 32, V[UHV], I("gtapexadditions:tceti_e_seaweed_extract"),
                L("f:gtapexadditions:sterilized_bio_catalyst_medium"),
                step(lcr, I("gtceu:stem_cells"), I("gtapexadditions:bio_cells"), 2),
                step(lcr, I("gtapexadditions:bio_cells"), F("gtapexadditions:raw_bio_catalyst_medium"), -1),
                step(GTRecipeTypes.FLUID_HEATER_RECIPES, F("gtapexadditions:raw_bio_catalyst_medium"),
                        F("gtapexadditions:sterilized_bio_catalyst_medium"), -1));
        RouteCatalog.registerChain("bio_cells", 96, V[UHV], F("gtapexadditions:sterilized_bio_catalyst_medium"), L("gtapexadditions:bio_cells"),
                step(lcr, F("gtapexadditions:sterilized_bio_catalyst_medium"), I("gtapexadditions:bio_cells"), 1));
    }

    // ---------------------------------------------------------------- exotic matter (BottledChaosAdvancedMaterialRecipes,
    // BottledChaosTesseractRecipes)

    private static void exotic() {
        RouteCatalog.registerChain("tesseract", 256, V[UEV], I("gtna:infinity_frame"), L("gtna:tesseract"),
                step(GTRecipeTypes.ASSEMBLY_LINE_RECIPES, I("gtna:infinity_frame"), I("gtna:tesseract"), -1));
        // GTNH's UMV and UXV are GTCEu's UXV and OpV
        RouteCatalog.registerChain("eternity", 512, V[UXV], F("gtna:shirabon"), L("f:gtna:eternity"),
                step(T("gtna:plasma_forge"), F("gtna:shirabon"), F("gtna:eternity"), -1));
        RouteCatalog.registerChain("phonon_medium", 1024, V[OpV], I("gtna:mellion_dust"), L("f:gtna:phonon_medium"),
                step(GTRecipeTypes.AUTOCLAVE_RECIPES, I("gtna:mellion_dust"), I("gtna:phononic_seed_crystal"), -1),
                step(T("gtna:plasma_forge"), I("gtna:phononic_seed_crystal"), F("gtna:phonon_crystal_solution"), -1),
                step(T("gtceu:alloy_blast_smelter"), F("gtna:phonon_crystal_solution"), F("gtna:phonon_medium"), -1));
    }
}
