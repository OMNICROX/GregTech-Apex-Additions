package com.omnicrox.gtaa.common.bottledchaos;

import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.omnicrox.gtaa.common.data.GTAAPortedChainMaterials;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;

import java.util.Arrays;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.omnicrox.gtaa.common.bottledchaos.BottledChaosMoreRoutes.F;
import static com.omnicrox.gtaa.common.bottledchaos.BottledChaosMoreRoutes.I;
import static com.omnicrox.gtaa.common.bottledchaos.BottledChaosMoreRoutes.L;
import static com.omnicrox.gtaa.common.bottledchaos.RouteCatalog.step;

/**
 * Routes through the GT New Horizons chains GTAA ported for them (GTAAPortedChainMaterials / GTAAPortedChainRecipes):
 * radox (BottledChaosRadoxRecipes), Kevlar (BottledChaosKevlarRecipes), netherite (BottledChaosNetheriteRecipes),
 * prismatic acid (BottledChaosPrismaticRecipes), Ce:LuAG (BottledChaosRecipePool) and the lanthanide nano resins
 * (BottledChaosNanoExtractionRecipes). Like everywhere in Bottled Chaos here, a chain step is one recipe from one
 * marked input to one marked output; whatever else a step needs comes from the group's inputs.
 */
final class BottledChaosPortedRoutes {

    private BottledChaosPortedRoutes() {}

    private static final String NS = "gtapexadditions:";

    private static Fluid G(String id) {
        return F(NS + id);
    }

    private static Item P(String id) {
        return I(NS + id);
    }

    static void register() {
        GTRecipeType lcr = GTRecipeTypes.LARGE_CHEMICAL_RECIPES, distil = GTRecipeTypes.DISTILLATION_RECIPES,
                crack = GTRecipeTypes.CRACKING_RECIPES;

        // ---------------- radox
        RouteCatalog.registerChain("xenoxene", 32, V[UEV], G("xenoxene"),
                Arrays.asList(G("super_heavy_radox"), G("heavy_radox"), G("light_radox"), G("super_light_radox")),
                step(GTRecipeTypes.PYROLYSE_RECIPES, G("xenoxene"), G("raw_radox"), 24),
                step(distil, G("raw_radox"), G("diluted_xenoxene"), -1),
                step(distil, G("diluted_xenoxene"), G("xenoxene"), -1));
        RouteCatalog.Step heavyCracking = step(crack, G("heavy_radox"), G("light_radox"), 24);
        RouteCatalog.Step lightCracking = step(crack, G("light_radox"), G("super_light_radox"), 24);
        RouteCatalog.Step superLightCracking = step(crack, G("super_light_radox"), G("cracked_radox"), 24);
        RouteCatalog.Step gas = step(distil, G("cracked_radox"), G("radox_gas"), -1);
        RouteCatalog.Step polymer = step(lcr, G("radox_gas"), G("radox_polymer"), 2);
        RouteCatalog.registerChain("super_light_radox", 32, V[UEV], G("super_light_radox"), Arrays.asList(G("radox_polymer")),
                superLightCracking, gas, polymer);
        RouteCatalog.registerChain("light_radox", 48, V[UEV], G("light_radox"), Arrays.asList(G("radox_polymer")),
                lightCracking, superLightCracking, gas, polymer);
        RouteCatalog.registerChain("heavy_radox", 64, V[UEV], G("heavy_radox"), Arrays.asList(G("radox_polymer")),
                heavyCracking, lightCracking, superLightCracking, gas, polymer);
        RouteCatalog.registerChain("super_heavy_radox", 80, V[UEV], G("super_heavy_radox"), Arrays.asList(G("radox_polymer")),
                step(GTRecipeTypes.CENTRIFUGE_RECIPES, G("super_heavy_radox"), G("heavy_radox"), -1),
                heavyCracking, lightCracking, superLightCracking, gas, polymer);

        // ---------------- kevlar: the finishing trunk, then each precursor as its own chain under the same credential
        RouteCatalog.registerChain("kevlar", 64, V[UV], P("para_phenylenediamine_dust"), L(NS + "kevlar_plate"),
                step(lcr, P("para_phenylenediamine_dust"), G("liquid_crystal_kevlar"), 1),
                step(GTRecipeTypes.FLUID_SOLIDFICATION_RECIPES, G("liquid_crystal_kevlar"), P("kevlar_fiber"), -1),
                step(GTRecipeTypes.ASSEMBLER_RECIPES, P("kevlar_fiber"), P("woven_kevlar"), 8),
                step(GTRecipeTypes.CHEMICAL_BATH_RECIPES, P("woven_kevlar"), P("kevlar_plate"), -1));
        RouteCatalog.registerChain("kevlar", 64, V[UV], F("gtceu:nitrobenzene"), L(NS + "para_phenylenediamine_dust"),
                step(lcr, F("gtceu:nitrobenzene"), G("aniline"), 1),
                step(lcr, G("aniline"), G("nitroaniline"), 2),
                step(lcr, G("nitroaniline"), P("para_phenylenediamine_dust"), 1));
        RouteCatalog.registerChain("kevlar", 64, V[UV], F("gtceu:dimethylbenzene"), L(NS + "terephthaloyl_chloride_dust"),
                step(lcr, F("gtceu:dimethylbenzene"), G("terephthalic_acid"), 1),
                step(lcr, G("terephthalic_acid"), G("dimethyl_terephthalate"), 1),
                step(lcr, G("dimethyl_terephthalate"), P("terephthaloyl_chloride_dust"), 1));
        RouteCatalog.registerChain("kevlar", 64, V[UV], F("gtceu:methanol"), L("f:" + NS + "n_methyl_pyrrolidone"),
                step(lcr, F("gtceu:methanol"), G("methylamine"), 10),
                step(lcr, G("methylamine"), G("n_methyl_pyrrolidone"), -1));
        RouteCatalog.registerChain("kevlar", 64, V[UV], G("ethylene_oxide"), L("f:" + NS + "polyurethane_resin"),
                step(lcr, G("ethylene_oxide"), G("ethylene_glycol"), 1),
                step(lcr, G("ethylene_glycol"), G("polyurethane_resin"), 1));

        // ---------------- netherite (the original's ancient_debris credential)
        RouteCatalog.registerChain("ancient_debris", 12, V[UV], Items.NETHERITE_SCRAP,
                L(NS + "intensely_bonded_netherite_nanoparticles", "minecraft:netherite_scrap"),
                step(GTRecipeTypes.CHEMICAL_BATH_RECIPES, Items.NETHERITE_SCRAP, P("hot_netherite_scrap"), -1),
                step(GTRecipeTypes.MIXER_RECIPES, P("hot_netherite_scrap"), P("brittle_netherite_scrap"), -1),
                step(GTRecipeTypes.MACERATOR_RECIPES, P("brittle_netherite_scrap"), P("netherite_nanoparticles"), -1),
                step(GTRecipeTypes.BLAST_RECIPES, P("netherite_nanoparticles"), P("intensely_bonded_netherite_nanoparticles"), 1));
        RouteCatalog.registerChain("ancient_debris", 12, V[UV], F("gtceu:nether_air"),
                L(NS + "heavy_hellish_mud", "f:" + NS + "nefarious_oil"),
                step(GTRecipeTypes.VACUUM_RECIPES, F("gtceu:nether_air"), G("nether_semifluid"), -1),
                step(distil, G("nether_semifluid"), G("nefarious_gas"), -1),
                step(crack, G("nefarious_gas"), G("nefarious_oil"), 1));

        // ---------------- prismatic acid
        RouteCatalog.registerChain("prismatic_acid", 32, V[UHV], Items.PRISMARINE_SHARD, L("f:" + NS + "prismatic_acid"),
                step(GTRecipeTypes.MIXER_RECIPES, Items.PRISMARINE_SHARD, G("prismarine_solution"), -1),
                step(lcr, G("prismarine_solution"), G("prismarine_rich_nitrobenzene_solution"), 1),
                step(lcr, G("prismarine_rich_nitrobenzene_solution"), P("prismarine_precipitate"), -1),
                step(GTRecipeTypes.LASER_ENGRAVER_RECIPES, P("prismarine_precipitate"), P("prismatic_crystal"), -1),
                step(GTRecipeTypes.BLAST_RECIPES, P("prismatic_crystal"), G("prismatic_gas"), -1),
                step(GTRecipeTypes.VACUUM_RECIPES, G("prismatic_gas"), G("prismatic_acid"), -1));

        // ---------------- Ce:LuAG: the oganesson autoclave doubles a seed into exquisite gems, hammered back to gems
        Item blend = P("cerium_doped_lutetium_aluminium_oxygen_blend_dust");
        Item exquisite = P("exquisite_cerium_doped_lutetium_aluminium_garnet_gem");
        Item flawless = P("flawless_cerium_doped_lutetium_aluminium_garnet_gem");
        Item gem = P("cerium_doped_lutetium_aluminium_garnet_gem");
        RouteCatalog.registerChain("cerium_lutetium_garnet", 16, V[UHV], blend, Arrays.asList(exquisite),
                step(GTRecipeTypes.AUTOCLAVE_RECIPES, blend, exquisite, -1),
                step(GTRecipeTypes.FORGE_HAMMER_RECIPES, exquisite, flawless, -1),
                step(GTRecipeTypes.FORGE_HAMMER_RECIPES, flawless, gem, -1));

        // ---------------- lanthanide nano resins: per element, dust -> chloride -> resin capture -> recovery
        for (int i = 0; i < GTAAPortedChainMaterials.ELEMENTS.length; i++) {
            String e = GTAAPortedChainMaterials.ELEMENTS[i];
            Item d = I("gtceu:" + e + "_dust");
            RouteCatalog.registerChain("nano_extraction", 48, V[UHV], d,
                    Arrays.asList(G("chlorinated_rare_earth_concentrate"), d),
                    step(lcr, d, G(e + "_chloride_concentrate"), 1),
                    step(lcr, G(e + "_chloride_concentrate"), G("filled_" + e + "_extracting_nano_resin"), 3),
                    step(GTRecipeTypes.ELECTROLYZER_RECIPES, G("filled_" + e + "_extracting_nano_resin"), d, -1));
        }
    }
}
