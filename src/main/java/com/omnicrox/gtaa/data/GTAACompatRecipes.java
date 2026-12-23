package com.omnicrox.gtaa.data;

import com.gregtechceu.gtceu.api.data.chemical.material.stack.MaterialEntry;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.omnicrox.gtaa.common.data.GTAABlocks;
import com.omnicrox.gtaa.common.data.GTAAMachines;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.Map;
import java.util.function.Consumer;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

/**
 * Recipes that use items from other mods (Draconic Evolution, Mystical Agriculture). Those mods aren't in the
 * dev environment, so the recipes are built with stand-in vanilla items that are swapped for the real ids in the
 * JSON, and the recipe gets a forge:mod_loaded condition.
 */
public final class GTAACompatRecipes {

    private GTAACompatRecipes() {}

    // stand-ins, never used in real recipes
    private static final Item S1 = Items.BARRIER, S2 = Items.STRUCTURE_VOID, S3 = Items.LIGHT, S4 = Items.JIGSAW,
            S5 = Items.COMMAND_BLOCK, S6 = Items.CHAIN_COMMAND_BLOCK, S7 = Items.REPEATING_COMMAND_BLOCK,
            S8 = Items.DEBUG_STICK, S9 = Items.KNOWLEDGE_BOOK, S10 = Items.COMMAND_BLOCK_MINECART;

    static Consumer<FinishedRecipe> needing(Consumer<FinishedRecipe> provider, String modid, Map<Item, String> swap) {
        return needing(provider, new String[] { modid }, swap);
    }

    static Consumer<FinishedRecipe> needing(Consumer<FinishedRecipe> provider, String[] modids, Map<Item, String> swap) {
        return fr -> {
            String text = fr.serializeRecipe().toString();
            for (var e : swap.entrySet())
                text = text.replace("\"" + BuiltInRegistries.ITEM.getKey(e.getKey()) + "\"", "\"" + e.getValue() + "\"");
            JsonObject json = JsonParser.parseString(text).getAsJsonObject();
            JsonArray conditions = new JsonArray();
            for (String modid : modids) {
                JsonObject loaded = new JsonObject();
                loaded.addProperty("type", "forge:mod_loaded");
                loaded.addProperty("modid", modid);
                conditions.add(loaded);
            }
            json.add("conditions", conditions);
            provider.accept(GTAAComponentAssembly.wrap(fr.getId(), json));
        };
    }

    public static void init(Consumer<FinishedRecipe> provider) {
        draconic(provider);
        cultivation(provider);
        cultivationGuide(provider);
        chaos(provider);
        angelRing(provider);
        aether(provider);
        godforge(provider);
        alfheimArray(provider);
        draconicFusionCrafting(provider);
        matterFabricator(provider);
        neutroniumWireCutter(provider);
        kerrNewmanHomogenizer(provider);
        eyeOfHarmonyInjector(provider);
        nuclearStar(provider);
        cosmicCircuits(provider);
        crystallineInfinitier(provider);
        microSpacetime(provider);
        divineIsaForge(provider);
        realAnnihilationGenerator(provider);
        libraryOfRuina(provider);
        bloodyHell(provider);
        laserMeteorMiner(provider);
        singularityDataHub(provider);
        tstModular(provider);
        godforgeStarter(provider);
        missingSources(provider);
        topCircuits(provider);
        maxwellCats(provider);
        tieredGlass(provider);
        GTAAMissingRecipes.init(provider);
        GTAABeamline.init(provider);
        GTAABeamlineRecipes.init(provider);
        GTAAPortedCasingRecipes.init(provider);
        GTAABottledChaosRecipes.init(provider);
        GTAAPortedChainRecipes.init(provider);
        GTAADimensionRecipes.init(provider);
    }

    /**
     * Forge of the Gods (GT Nexus Additions): it boots on Star Fuel (Re-Avaritia's item, see ForgeOfGodsStarFuelMixin),
     * made here from Neutronium Blocks, and Star Fuel also melts into Raw Star Matter, the Forge's second running fuel,
     * which nothing else made.
     */
    private static void godforge(Consumer<FinishedRecipe> provider) {
        ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:godforge/star_fuel")
                .inputItems(net.minecraft.world.item.Item.byBlock(com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper.getBlock(
                        com.gregtechceu.gtceu.api.data.tag.TagPrefix.block, GTMaterials.Neutronium)))
                .inputItems(S1)
                .outputItems(S2)
                .duration(200).EUt(VA[UHV])
                .save(needing(provider, "avaritia", Map.of(S1, "avaritia:refined_coal_block", S2, "avaritia:star_fuel")));
        var rawStar = com.gregtechceu.gtceu.api.GTCEuAPI.materialManager.getMaterial("gtna:raw_star_matter");
        if (rawStar != null && !rawStar.isNull() && rawStar.hasProperty(com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey.FLUID))
            EXTRACTOR_RECIPES.recipeBuilder("gtapexadditions:godforge/raw_star_matter")
                    .inputItems(S1)
                    .outputFluids(rawStar.getFluid(250))
                    .duration(100).EUt(VA[UEV])
                    .save(needing(provider, "avaritia", Map.of(S1, "avaritia:star_fuel")));
    }

    /**
     * Aether tie-ins: aerclouds centrifuge into helium (golden ones into helium-3, an early fusion fuel), and
     * enchanted gravitite doubles Gravi Star output.
     */
    private static void aether(Consumer<FinishedRecipe> provider) {
        CENTRIFUGE_RECIPES.recipeBuilder("gtapexadditions:aether/cold_aercloud")
                .inputItems(S1)
                .outputFluids(GTMaterials.Helium.getFluid(250))
                .duration(100).EUt(VA[MV]).save(needing(provider, "aether", Map.of(S1, "aether:cold_aercloud")));
        CENTRIFUGE_RECIPES.recipeBuilder("gtapexadditions:aether/blue_aercloud")
                .inputItems(S1)
                .outputFluids(GTMaterials.Helium.getFluid(500))
                .duration(100).EUt(VA[MV]).save(needing(provider, "aether", Map.of(S1, "aether:blue_aercloud")));
        CENTRIFUGE_RECIPES.recipeBuilder("gtapexadditions:aether/golden_aercloud")
                .inputItems(S1)
                .outputFluids(GTMaterials.Helium3.getFluid(100), GTMaterials.Helium.getFluid(250))
                .duration(200).EUt(VA[HV]).save(needing(provider, "aether", Map.of(S1, "aether:golden_aercloud")));
        AUTOCLAVE_RECIPES.recipeBuilder("gtapexadditions:aether/gravi_star")
                .inputItems(Items.NETHER_STAR)
                .inputItems(S1, 4)
                .inputFluids(GTMaterials.Tritanium.getFluid(L))
                .outputItems(GTItems.GRAVI_STAR, 2)
                .duration(480).EUt(VA[UV]).save(needing(provider, "aether", Map.of(S1, "aether:enchanted_gravitite")));
    }

    /** Angel Ring: flight earned in the Aether (Enchanted Gravitite, Golden Feather) plus the ExU Angel Block. */
    private static void angelRing(Consumer<FinishedRecipe> provider) {
        ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:angel_ring")
                .inputItems(S1, 4)
                .inputItems(S2)
                .inputItems(S3)
                .inputItems(S4)   // the Advanced Chicken Wing Ring: the gliding ring is the step before flight
                .inputItems(foil, GTMaterials.Gold, 8)
                .inputItems(GTItems.EMITTER_HV, 2)
                .inputItems(CustomTags.HV_CIRCUITS, 2)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(L * 2))
                .outputItems(com.omnicrox.gtaa.common.data.GTAAItems.ANGEL_RING.asStack())
                .duration(600).EUt(VA[HV])
                .save(needing(provider, new String[] { "aether", "extrautilitiesreborn" }, Map.of(
                        S1, "aether:enchanted_gravitite", S2, "aether:golden_feather",
                        S3, "extrautilitiesreborn:angel_block", S4, "extrautilitiesreborn:advanced_chicken_wing_ring")));
    }

    /**
     * JEI guide for the Mystical Cultivation Array: one entry per crop seed (vanilla crops and every enabled
     * Mystical Agriculture / Agradditions crop). Built when recipes load, so it follows the crops in the pack.
     */
    private static void cultivationGuide(Consumer<FinishedRecipe> provider) {
        Map<Item, Object[]> vanilla = Map.of(
                Items.WHEAT_SEEDS, new Object[] { Items.WHEAT, 1 },
                Items.CARROT, new Object[] { Items.CARROT, 3 },
                Items.POTATO, new Object[] { Items.POTATO, 3 },
                Items.BEETROOT_SEEDS, new Object[] { Items.BEETROOT, 1 });
        int made = 0;
        for (Item seed : BuiltInRegistries.ITEM) {
            if (!(seed instanceof net.minecraft.world.item.BlockItem bi) ||
                    !(bi.getBlock() instanceof net.minecraft.world.level.block.CropBlock crop)) continue;
            Item product = null;
            int amount = 1;
            Object[] v = vanilla.get(seed);
            if (v != null) {
                product = (Item) v[0];
                amount = (int) v[1];
            } else {
                try {
                    Object c = crop.getClass().getMethod("getCrop").invoke(crop);
                    if (!(boolean) c.getClass().getMethod("isEnabled").invoke(c)) continue;
                    product = (Item) c.getClass().getMethod("getEssenceItem").invoke(c);
                } catch (Throwable ignored) {}
            }
            if (product == null || product == Items.AIR) continue;
            var id = BuiltInRegistries.ITEM.getKey(seed);
            com.omnicrox.gtaa.common.data.GTAARecipeTypes.CULTIVATION
                    .recipeBuilder("gtapexadditions:cultivation/" + id.getNamespace() + "/" + id.getPath())
                    .notConsumable(seed)
                    .inputFluids(GTMaterials.Water.getFluid(25))
                    .outputItems(new net.minecraft.world.item.ItemStack(product, amount * 4))
                    .duration(100).EUt(VA[LV]).save(provider);
            made++;
        }
        com.omnicrox.gtaa.GTAA.LOGGER.info("[GTAA] Mystical Cultivation Array guide: {} crops", made);
    }

    /**
     * Chaos Shards without fighting the Chaos Guardian every time, made in the Draconic Fusion Crafter: a Draconic-tier
     * (casing tier 3) bootstrap from a Dragon Heart, and a Chaotic-tier replication that grows one shard into two.
     * Dragon Hearts themselves are fused from a Cyclic Heart Container, so the Dragon only has to die once.
     * The Cyclic hearts are GregTech recipes too.
     */
    private static void chaos(Consumer<FinishedRecipe> provider) {
        var defc = com.omnicrox.gtaa.common.data.GTAARecipeTypes.DRACONIC_FUSION;
        String tier = com.omnicrox.gtaa.api.DefcRecipeType.TIER_KEY;
        defc.recipeBuilder("gtapexadditions:chaos_shard")
                .inputItems(S1)
                .inputItems(S2, 16)
                .inputItems(plateDense, GTMaterials.Neutronium, 4)
                .inputItems(ingot, GTMaterials.Neutronium, 8)
                .inputItems(GTItems.FIELD_GENERATOR_ZPM, 2)
                .inputItems(CustomTags.UV_CIRCUITS, 2)
                .inputItems(Items.NETHER_STAR, 4)
                .outputItems(S3)
                .duration(1200).EUt(VA[UV]).addData(tier, 3)
                .save(needing(provider, "draconicevolution", Map.of(S1, "draconicevolution:dragon_heart",
                        S2, "draconicevolution:awakened_draconium_ingot", S3, "draconicevolution:chaos_shard")));
        defc.recipeBuilder("gtapexadditions:chaos_shard_replication")
                .inputItems(S1)
                .inputItems(S2, 8)
                .inputItems(ingot, GTMaterials.Neutronium, 4)
                .inputItems(Items.NETHER_STAR, 2)
                .inputItems(CustomTags.UHV_CIRCUITS, 1)
                .outputItems(S1, 2)
                .duration(600).EUt(VA[UHV]).addData(tier, 4)
                .save(needing(provider, "draconicevolution", Map.of(
                        S1, "draconicevolution:chaos_shard", S2, "draconicevolution:awakened_draconium_ingot")));
        defc.recipeBuilder("gtapexadditions:dragon_heart")
                .inputItems(S1)
                .inputItems(S2, 4)
                .inputItems(Items.DRAGON_BREATH, 4)
                .inputItems(Items.NETHER_STAR)
                .inputItems(Items.END_CRYSTAL, 2)
                .outputItems(S3)
                .duration(1200).EUt(VA[UV]).addData(tier, 3)
                .save(needing(provider, new String[] { "draconicevolution", "cyclic" }, Map.of(S1, "cyclic:heart",
                        S2, "draconicevolution:awakened_draconium_ingot", S3, "draconicevolution:dragon_heart")));

        // Cyclic's Heart Containers (+1 max heart each), built like GregTech parts
        ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:cyclic_heart_empty")
                .inputItems(plate, GTMaterials.RoseGold, 4)
                .inputItems(GTItems.FLUID_CELL, 1)
                .inputItems(Items.FERMENTED_SPIDER_EYE)
                .inputItems(Items.GLISTERING_MELON_SLICE, 2)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(L))
                .outputItems(S1)
                .duration(300).EUt(VA[MV])
                .save(needing(provider, "cyclic", Map.of(S1, "cyclic:heart_empty")));
        // four item inputs: more than a Chemical Reactor takes (two), so it is an Assembler recipe
        ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:cyclic_heart")
                .inputItems(S1)
                .inputItems(Items.ENCHANTED_GOLDEN_APPLE)
                .inputItems(gem, GTMaterials.Emerald, 4)
                .inputItems(dust, GTMaterials.Diamond, 2)
                .inputFluids(GTMaterials.Biomass.getFluid(1000))
                .outputItems(S2)
                .duration(600).EUt(VA[HV])
                .save(needing(provider, "cyclic", Map.of(S1, "cyclic:heart_empty", S2, "cyclic:heart")));
    }

    private static void draconic(Consumer<FinishedRecipe> provider) {
        ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:defc_casing")
                .inputItems(plate, GTMaterials.NaquadahAlloy, 6)
                .inputItems(frameGt, GTMaterials.TungstenSteel)
                .circuitMeta(6)
                .outputItems(GTAABlocks.DEFC_CASING.asStack(2))
                .duration(100).EUt(VA[LuV]).save(provider);

        String[][] cores = {
                { "draconicevolution:draconium_ingot", "draconicevolution:draconium_core" },
                { "draconicevolution:draconium_block", "draconicevolution:wyvern_core" },
                { "draconicevolution:awakened_draconium_ingot", "draconicevolution:awakened_core" },
                { "draconicevolution:large_chaos_frag", "draconicevolution:chaotic_core" } };
        var blocks = new com.tterrag.registrate.util.entry.BlockEntry<?>[] { GTAABlocks.DEFC_CORE_T1,
                GTAABlocks.DEFC_CORE_T2, GTAABlocks.DEFC_CORE_T3, GTAABlocks.DEFC_CORE_T4 };
        int[] volt = { LuV, ZPM, UV, UHV };
        for (int i = 0; i < 4; i++) {
            ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:defc_core_t" + (i + 1))
                    .inputItems(GTAABlocks.DEFC_CASING.asStack())
                    .inputItems(S1, 4)
                    .inputItems(S2)
                    .inputItems(CustomTags.CIRCUITS_ARRAY[volt[i]], 1)
                    .inputFluids(GTMaterials.SolderingAlloy.getFluid(L * 2 * (i + 1)))
                    .outputItems(blocks[i].asStack())
                    .duration(200 * (i + 1)).EUt(VA[volt[i]])
                    .save(needing(provider, "draconicevolution", Map.of(S1, cores[i][0], S2, cores[i][1])));
        }

    }

    private static void cultivation(Consumer<FinishedRecipe> provider) {
        // LV: you'll want crops early
        ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:mystical_cultivation_array")
                .inputItems(GTBlocks.CASING_STEEL_SOLID.asStack(4))
                .inputItems(GTItems.ELECTRIC_PUMP_LV, 2)
                .inputItems(GTItems.ROBOT_ARM_LV, 2)
                .inputItems(CustomTags.LV_CIRCUITS, 4)
                .inputItems(S3, 4)
                .inputItems(S4, 8)
                .inputFluids(GTMaterials.Tin.getFluid(L * 4))
                .outputItems(GTAAMachines.MYSTICAL_CULTIVATION_ARRAY.asStack())
                .duration(600).EUt(VA[LV])
                .save(needing(provider, "mysticalagriculture", Map.of(
                        S3, "mysticalagriculture:inferium_ingot", S4, "mysticalagriculture:inferium_essence")));
    }


    /**
     * The other final goal: Placeable Maxwell's cats, made the way Twist Space Technology makes its token: in the
     * Miracle Top, at MAX, out of a thousand of everything, for an absurd time (only the rings' speed helps).
     * Mars, Poomba, Valenok and Vasilisa take 9,999,999 seconds each; Maxwell needs all four and 99,999,999.
     * The patient way is the Maxwell Maker: LV, 8 EU/t, 16,000,000 seconds.
     */
    private static void maxwellCats(Consumer<FinishedRecipe> provider) {
        String[] mods = { "placeablemaxwell", "gtna", "avaritia", "draconicevolution" };
        var top = com.omnicrox.gtaa.common.data.GTAARecipeTypes.MIRACLE_TOP;
        int friend = 9_999_999 * 20, maxwell = 99_999_999 * 20;
        top.recipeBuilder("gtapexadditions:maxwell/mars")
                .circuitMeta(1)
                .inputItems(GTItems.FIELD_GENERATOR_UHV, 64)
                .inputItems(Items.NETHER_STAR, 64)
                .inputItems(S1, 64)
                .inputItems(dust, GTMaterials.Neutronium, 1000)
                .inputItems(dust, GTMaterials.Naquadria, 1000)
                .inputItems(dust, GTMaterials.Iron, 1000)
                .inputItems(dust, GTMaterials.Redstone, 1000)
                .inputFluids(GTMaterials.Neutronium.getFluid(50_000))
                .inputFluids(GTMaterials.Lava.getFluid(1000))
                .outputItems(S10)
                .duration(friend).EUt(VA[MAX])
                .save(needing(provider, mods, Map.of(S1, "gtna:infinity_ingot", S10, "placeablemaxwell:mars")));
        top.recipeBuilder("gtapexadditions:maxwell/poomba")
                .circuitMeta(2)
                .inputItems(GTItems.FIELD_GENERATOR_UEV, 64)
                .inputItems(GTItems.SENSOR_UEV, 64)
                .inputItems(S1, 64)
                .inputItems(S2, 64)
                .inputItems(dust, GTMaterials.Neutronium, 1000)
                .inputItems(dust, GTMaterials.Tritanium, 1000)
                .inputItems(dust, GTMaterials.Sugar, 1000)
                .inputFluids(GTMaterials.Neutronium.getFluid(50_000))
                .inputFluids(GTMaterials.Milk.getFluid(1000))
                .outputItems(S10)
                .duration(friend).EUt(VA[MAX])
                .save(needing(provider, mods, Map.of(S1, "gtna:infinity_block", S2, "draconicevolution:chaotic_core",
                        S10, "placeablemaxwell:poomba")));
        top.recipeBuilder("gtapexadditions:maxwell/valenok")
                .circuitMeta(3)
                .inputItems(GTItems.FIELD_GENERATOR_UIV, 64)
                .inputItems(GTItems.ROBOT_ARM_UIV, 64)
                .inputItems(S1, 64)
                .inputItems(S2, 64)
                .inputItems(dust, GTMaterials.Neutronium, 1000)
                .inputItems(dust, GTMaterials.Duranium, 1000)
                .inputItems(dust, GTMaterials.Ice, 1000)
                .inputFluids(GTMaterials.Neutronium.getFluid(50_000))
                .inputFluids(GTMaterials.Water.getFluid(1000))
                .outputItems(S10)
                .duration(friend).EUt(VA[MAX])
                .save(needing(provider, mods, Map.of(S1, "gtna:magmatter_ingot", S2, "avaritia:eternal_singularity",
                        S10, "placeablemaxwell:valenok")));
        top.recipeBuilder("gtapexadditions:maxwell/vasilisa")
                .circuitMeta(4)
                .inputItems(GTItems.FIELD_GENERATOR_UXV, 64)
                .inputItems(GTItems.EMITTER_UXV, 64)
                .inputItems(S1, 64)
                .inputItems(S2, 64)
                .inputItems(S3, 64)
                .inputItems(dust, GTMaterials.Neutronium, 1000)
                .inputItems(dust, GTMaterials.Darmstadtium, 1000)
                .inputFluids(GTMaterials.Neutronium.getFluid(50_000))
                .inputFluids(GTMaterials.Milk.getFluid(1000))
                .outputItems(S10)
                .duration(friend).EUt(VA[MAX])
                .save(needing(provider, mods, Map.of(S1, "gtna:magmatter_ingot", S2, "avaritia:eternal_singularity",
                        S3, "avaritia:infinity_ingot", S10, "placeablemaxwell:vasilisa")));
        top.recipeBuilder("gtapexadditions:maxwell/maxwell")
                .circuitMeta(5)
                .inputItems(S5)
                .inputItems(S6)
                .inputItems(S7)
                .inputItems(S8)
                .inputItems(GTItems.FIELD_GENERATOR_OpV, 64)
                .inputItems(S1, 64)
                .inputItems(S2, 64)
                .inputItems(S3, 64)
                .inputItems(dust, GTMaterials.Neutronium, 1000)
                .inputItems(dust, GTMaterials.Tritanium, 1000)
                .inputItems(dust, GTMaterials.Naquadria, 1000)
                .inputItems(com.omnicrox.gtaa.common.data.GTAAItems.CONCENTRATED_EFFORT)
                .inputItems(com.omnicrox.gtaa.common.data.GTAAItems.PROOF_OF_HEROES)
                .inputItems(com.omnicrox.gtaa.common.data.GTAAItems.GIGA_CHAD_TOKEN)
                .inputItems(com.omnicrox.gtaa.common.data.GTAAItems.SPACE_WARPER, 16)
                .inputFluids(GTMaterials.Neutronium.getFluid(50_000))
                .inputFluids(GTMaterials.Milk.getFluid(1000))
                .inputFluids(com.omnicrox.gtaa.common.data.GTAAMaterials.LIQUID_STARGATE.getFluid(1000))
                .outputItems(S10)
                .duration(maxwell).EUt(VA[MAX])
                .save(needing(provider, mods, Map.of(S5, "placeablemaxwell:mars", S6, "placeablemaxwell:poomba",
                        S7, "placeablemaxwell:valenok", S8, "placeablemaxwell:vasilisa", S1, "gtna:magmatter_block",
                        S2, "avaritia:eternal_singularity", S3, "avaritia:infinity_catalyst", S10, "placeablemaxwell:maxwell")));

        maxwellSteps(provider, top);

        // the patient way: fish, yarn, a warm box and half a year
        ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:maxwell_maker")
                .inputItems(com.gregtechceu.gtceu.common.data.GTMachines.HULL[LV].asStack())
                .inputItems(CustomTags.LV_CIRCUITS, 2)
                .inputItems(Items.COD, 8)
                .inputItems(Items.WHITE_WOOL, 4)
                .inputItems(plate, GTMaterials.Steel, 8)
                .outputItems(com.omnicrox.gtaa.common.data.GTAAMachines.MAXWELL_MAKER.asStack())
                .duration(400).EUt(VA[LV]).save(provider);
        if (com.omnicrox.gtaa.config.GTAACommonConfig.MAXWELL_MAKER.get())
            com.omnicrox.gtaa.common.data.GTAARecipeTypes.MAXWELL_MAKER.recipeBuilder("gtapexadditions:maxwell_maker/maxwell")
                    .inputItems(Items.COD, 64)
                    .inputItems(Items.SALMON, 64)
                    .inputItems(Items.STRING, 64)
                    .inputItems(Items.BLACK_WOOL, 1)
                    .inputItems(Items.MILK_BUCKET, 1)
                    .outputItems(S10)
                    .duration(16_000_000 * 20).EUt(8)
                    .save(needing(provider, "placeablemaxwell", Map.of(S10, "placeablemaxwell:maxwell")));
    }

    /** Mana Bloom Leaves: the Great Mana Tree's canopy in the Mana Nexus */
    /**
     * The Forge of the Gods chain had no start: Celestial Tungsten Plasma only came from the Forge's own Plasma module,
     * and building the Forge needs Creon, which needs that plasma. Two starter routes, both slower than the Godforge:
     * the Dimensionally Transcendent Plasma Forge (UIV, 1 min) and Fusion Reactor MK V (UEV, 5 min, 10B EU to start).
     */
    private static void godforgeStarter(Consumer<FinishedRecipe> provider) {
        var mat = com.gregtechceu.gtceu.api.GTCEuAPI.materialManager.getMaterial("gtna:celestial_tungsten");
        if (mat == null || mat.isNull()) return;
        var plasma = plasmaOf(mat, 144);
        var molten = mat.hasFluid() && mat.getFluid() != null ? mat.getFluid(144) : net.minecraftforge.fluids.FluidStack.EMPTY;
        var dtpf = com.gregtechceu.gtceu.api.registry.GTRegistries.RECIPE_TYPES.get(
                new net.minecraft.resources.ResourceLocation("gtna", "plasma_forge"));
        if (dtpf != null && !plasma.isEmpty())
            dtpf.recipeBuilder("gtapexadditions:godforge_starter/celestial_tungsten_plasma")
                    .inputItems(dust, mat)
                    .inputFluids(GTMaterials.Neutronium.getFluid(144))
                    .outputFluids(plasma)
                    .duration(1200).EUt(VA[UIV]).blastFurnaceTemp(10800)
                    .save(provider);
        if (!plasma.isEmpty() && !molten.isEmpty())
            FUSION_RECIPES.recipeBuilder("gtapexadditions:godforge_starter/celestial_tungsten_plasma_fusion")
                    .inputFluids(molten)
                    .inputFluids(GTMaterials.Helium3.getFluid(500))
                    .outputFluids(plasma)
                    .duration(6000).EUt(VA[UEV]).fusionStartEU(10_000_000_000L)
                    .save(provider);
    }

    /**
     * What Maxwell asks for besides his friends, each one absurd recipe (after Twist Space Technology's token chain):
     * Concentrated Effort (100,000 of every motor), Proof of Heroes (64 of eleven endgame controllers), the Giga Chad
     * Token (two days in the plasma forge at 2,000,000,000 EU/t), sixteen Space Warpers and a bucket of Liquid Stargate.
     */
    private static void maxwellSteps(Consumer<FinishedRecipe> provider, com.gregtechceu.gtceu.api.recipe.GTRecipeType top) {
        var effort = top.recipeBuilder("gtapexadditions:maxwell/concentrated_effort").circuitMeta(6);
        for (var motor : new com.tterrag.registrate.util.entry.ItemEntry<?>[] { GTItems.ELECTRIC_MOTOR_LV,
                GTItems.ELECTRIC_MOTOR_MV, GTItems.ELECTRIC_MOTOR_HV, GTItems.ELECTRIC_MOTOR_EV, GTItems.ELECTRIC_MOTOR_IV,
                GTItems.ELECTRIC_MOTOR_LuV, GTItems.ELECTRIC_MOTOR_ZPM, GTItems.ELECTRIC_MOTOR_UV,
                GTItems.ELECTRIC_MOTOR_UHV, GTItems.ELECTRIC_MOTOR_UEV })
            effort.inputItems(new net.minecraft.world.item.ItemStack(motor.get(), 100_000));
        effort.inputFluids(GTMaterials.Lubricant.getFluid(1_000_000_000))
                .outputItems(com.omnicrox.gtaa.common.data.GTAAItems.CONCENTRATED_EFFORT)
                .duration(99_999_999 * 20).EUt(VA[MAX]).save(provider);

        var proof = top.recipeBuilder("gtapexadditions:maxwell/proof_of_heroes").circuitMeta(7);
        for (var def : new com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition[] {
                com.omnicrox.gtaa.common.data.GTAAGTNHMachines.MIRACLE_TOP,
                com.omnicrox.gtaa.common.data.GTAAGTNHMachines.BLACK_HOLE_COMPRESSOR,
                com.omnicrox.gtaa.common.data.GTAAGTNHMachines.NANOCHIP_ASSEMBLY_COMPLEX,
                com.omnicrox.gtaa.common.data.GTAAGTNHMachines.PLASMA_FORGE_PROTOTYPE,
                com.omnicrox.gtaa.common.data.GTAAGTNHMachines.STRANGE_MATTER_AGGREGATOR,
                com.omnicrox.gtaa.common.data.GTAAGTNHMachines.MASS_FABRICATOR_GENESIS,
                com.omnicrox.gtaa.common.data.GTAAGTNHMachines.MICRO_SPACETIME_FABRICATORIO,
                com.omnicrox.gtaa.common.data.GTAAGTNHMachines.DIVINE_ISA_FORGE,
                com.omnicrox.gtaa.common.data.GTAAGTNHMachines.SINGULARITY_DATA_HUB,
                com.omnicrox.gtaa.common.data.GTAAMachines.QUANTUM_FORCE_TRANSFORMER,
                com.omnicrox.gtaa.common.data.GTAADysonMachines.DYSON_LAUNCH_SITE })
            proof.inputItems(def.asStack(64));
        for (var m : new com.gregtechceu.gtceu.api.data.chemical.material.Material[] { GTMaterials.Neutronium,
                GTMaterials.Tritanium, GTMaterials.Duranium, GTMaterials.Naquadria, GTMaterials.Trinium,
                GTMaterials.Americium, GTMaterials.Europium })
            proof.inputFluids(m.getFluid(114_514_000));
        proof.outputItems(com.omnicrox.gtaa.common.data.GTAAItems.PROOF_OF_HEROES)
                .duration(1_919_810 * 20).EUt(VA[MAX]).save(provider);

        // Giga Chad Token: the plasma forge, as hot as the pack's forge recipes go
        var dtpf = com.gregtechceu.gtceu.api.registry.GTRegistries.RECIPE_TYPES.get(
                new net.minecraft.resources.ResourceLocation("gtna", "plasma_forge"));
        var chad = (dtpf != null ? dtpf : top).recipeBuilder("gtapexadditions:maxwell/giga_chad_token")
                .inputItems(GTItems.GRAVI_STAR, 64)
                .inputItems(GTItems.QUANTUM_STAR, 64)
                .inputItems(GTItems.QUANTUM_EYE, 64)
                .inputFluids(GTMaterials.Neutronium.getFluid(100_000_000))
                .inputFluids(GTMaterials.Naquadria.getFluid(165_000))
                .outputItems(com.omnicrox.gtaa.common.data.GTAAItems.GIGA_CHAD_TOKEN)
                .duration(172_800 * 20).EUt(2_000_000_000L);
        if (dtpf != null) chad.blastFurnaceTemp(10800);
        chad.save(provider);

        ASSEMBLY_LINE_RECIPES.recipeBuilder("gtapexadditions:maxwell/space_warper")
                .inputItems(GTItems.FIELD_GENERATOR_UIV, 16)
                .inputItems(GTItems.EMITTER_UIV, 16)
                .inputItems(GTItems.GRAVI_STAR, 8)
                .inputItems(GTItems.SENSOR_UIV, 16)
                .inputItems(CustomTags.UIV_CIRCUITS, 1)
                .inputFluids(GTMaterials.Neutronium.getFluid(9216))
                .inputFluids(GTMaterials.Tritanium.getFluid(2304))
                .outputItems(com.omnicrox.gtaa.common.data.GTAAItems.SPACE_WARPER)
                .duration(512 * 20).EUt(VA[MAX]).save(provider);

        // Liquid Stargate: sixteen whole Stargates, melted
        var universium = com.gregtechceu.gtceu.api.GTCEuAPI.materialManager.getMaterial("gtna:universium");
        var solvent = universium != null && !universium.isNull() && !universium.getFluid(1).isEmpty()
                ? universium.getFluid(1000) : GTMaterials.Neutronium.getFluid(1000);
        top.recipeBuilder("gtapexadditions:maxwell/liquid_stargate")
                .circuitMeta(8)
                .inputItems(S1, 4).inputItems(S2, 4).inputItems(S3, 4).inputItems(S4, 4)
                .inputFluids(solvent)
                .outputFluids(com.omnicrox.gtaa.common.data.GTAAMaterials.LIQUID_STARGATE.getFluid(1000))
                .duration(99_999_999 * 20).EUt(VA[MAX])
                .save(needing(provider, "sgjourney", Map.of(S1, "sgjourney:milky_way_stargate",
                        S2, "sgjourney:pegasus_stargate", S3, "sgjourney:universe_stargate",
                        S4, "sgjourney:tollan_stargate")));

        // Stargate Journey has no recipes for its gates (they are found, one per world). Sixteen are needed above,
        // so each kind gets an Assembly Line recipe, a tier apart: UHV, UEV, UIV, UXV.
        if (com.omnicrox.gtaa.config.GTAACommonConfig.STARGATE_RECIPES.get()) {
            String[] gates = { "milky_way_stargate", "pegasus_stargate", "universe_stargate", "tollan_stargate" };
            for (int i = 0; i < gates.length; i++) {
                int tier = UHV + i;
                var gateB = ASSEMBLY_LINE_RECIPES.recipeBuilder("gtapexadditions:stargate/" + gates[i])
                        .inputItems(frameGt, GTMaterials.NaquadahAlloy, 16)
                        .inputItems(plateDense, GTMaterials.NaquadahAlloy, 32)
                        .inputItems(plateDense, GTMaterials.Neutronium, 16)
                        .inputItems(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation(
                                "gtceu", VN[tier].toLowerCase() + "_field_generator")), 9)
                        .inputItems(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation(
                                "gtceu", VN[tier].toLowerCase() + "_emitter")), 9)
                        .inputItems(CustomTags.CIRCUITS_ARRAY[tier], 16)
                        .inputItems(GTItems.GRAVI_STAR, 8)
                        .inputFluids(GTMaterials.Naquadria.getFluid(L * 64))
                        .inputFluids(GTMaterials.Neutronium.getFluid(L * 32))
                        .inputFluids(GTMaterials.SolderingAlloy.getFluid(L * 64))
                        .outputItems(S1)
                        .duration(3600 * 20).EUt(VA[tier]);
                gateB.save(needing(provider, "sgjourney", Map.of(S1, "sgjourney:" + gates[i])));
            }
        }
    }

    /** sources for the elements GTAA gave dust forms (Rhenium, Erbium, Praseodymium) */
    private static void missingSources(Consumer<FinishedRecipe> provider) {
        CHEMICAL_RECIPES.recipeBuilder("gtapexadditions:missing/rhenium_from_molybdenite")
                .inputItems(dust, GTMaterials.Molybdenite, 8)
                .inputFluids(GTMaterials.Oxygen.getFluid(1000))
                .outputItems(dust, GTMaterials.Rhenium)
                .outputItems(dust, GTMaterials.Molybdenum, 4)
                .outputFluids(GTMaterials.SulfurDioxide.getFluid(1000))
                .duration(400).EUt(VA[IV]).save(provider);
        ELECTROLYZER_RECIPES.recipeBuilder("gtapexadditions:missing/rare_earth_split")
                .inputItems(dust, GTMaterials.RareEarth, 8)
                .outputItems(dust, GTMaterials.Erbium)
                .outputItems(dust, GTMaterials.Praseodymium)
                .outputItems(dust, GTMaterials.Neodymium, 2)
                .outputItems(dust, GTMaterials.Lanthanum, 2)
                .duration(600).EUt(VA[EV]).save(provider);
        // dysprosium and ytterbium had no source except the nano resins, which need them first
        CHEMICAL_RECIPES.recipeBuilder("gtapexadditions:missing/heavy_rare_earth_leach").circuitMeta(4)
                .inputItems(dust, GTMaterials.RareEarth, 8)
                .inputFluids(GTMaterials.HydrochloricAcid.getFluid(2000))
                .outputItems(dust, GTMaterials.Dysprosium)
                .outputItems(dust, GTMaterials.Ytterbium)
                .outputFluids(GTMaterials.Hydrogen.getFluid(1000))
                .duration(600).EUt(VA[IV]).save(provider);
        // GTNA has a dense space-time plate item but nothing makes it
        var denseST = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("gtna", "dense_space_time_plate"));
        var plateST = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("gtna", "space_time_plate"));
        if (denseST != null && denseST != Items.AIR && plateST != null && plateST != Items.AIR)
            BENDER_RECIPES.recipeBuilder("gtapexadditions:gtna/dense_space_time_plate").circuitMeta(9)
                    .inputItems(new net.minecraft.world.item.ItemStack(plateST, 9))
                    .outputItems(new net.minecraft.world.item.ItemStack(denseST))
                    .duration(900).EUt(VA[UIV]).save(provider);
    }

    /**
     * There was no real OpV or MAX circuit (the only one was Extended Features' Universal Circuit, made from itself).
     * OpV: Space Assembler from UXV circuits and UXV parts; MAX: from OpV circuits and OpV parts.
     */
    private static void topCircuits(Consumer<FinishedRecipe> provider) {
        Item opv = BuiltInRegistries.ITEM.get(new net.minecraft.resources.ResourceLocation("extendedfeatures", "opv_universal_circuit"));
        if (opv != Items.AIR)
            com.omnicrox.gtaa.common.data.GTAARecipeTypes.SPACE_ASSEMBLER.recipeBuilder("gtapexadditions:circuits/opv")
                    .inputItems(CustomTags.UXV_CIRCUITS, 2)
                    .inputItems(GTItems.EMITTER_UXV.asStack(2))
                    .inputItems(GTItems.SENSOR_UXV.asStack(2))
                    .inputItems(foil, GTMaterials.Neutronium, 16)
                    .inputFluids(GTMaterials.SolderingAlloy.getFluid(2304))
                    .outputItems(new net.minecraft.world.item.ItemStack(opv))
                    .duration(1200).EUt(VA[UXV]).save(provider);
        // nothing in the pack made a MAX circuit (extendedfeatures stops at OpV): GTAA's own, for the MAX hatches
        com.omnicrox.gtaa.common.data.GTAARecipeTypes.SPACE_ASSEMBLER.recipeBuilder("gtapexadditions:circuits/max")
                    .inputItems(CustomTags.OpV_CIRCUITS, 2)
                    .inputItems(GTItems.EMITTER_OpV.asStack(2))
                    .inputItems(GTItems.SENSOR_OpV.asStack(2))
                    .inputItems(foil, GTMaterials.Neutronium, 64)
                    .inputFluids(GTMaterials.SolderingAlloy.getFluid(4608))
                    .outputItems(com.omnicrox.gtaa.common.data.GTAAItems.MAX_CIRCUIT.asStack())
                    .duration(2400).EUt(VA[OpV]).save(provider);
    }


    /** GT-Not-Leisure's Alfheim Teleportation Array, brought down to IV for this pack (GTNL: ZPM assembly line) */
    private static void alfheimArray(Consumer<FinishedRecipe> provider) {
        ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:alfheim_teleportation_array")
                .inputItems(com.gregtechceu.gtceu.common.data.GTMachines.HULL[IV].asStack(4))
                .inputItems(S1, 4)
                .inputItems(S2, 4)
                .inputItems(S3, 4)
                .inputItems(S4, 4)
                .inputItems(S5, 8)
                .inputItems(GTItems.FIELD_GENERATOR_IV, 4)
                .inputItems(CustomTags.IV_CIRCUITS, 8)
                .inputItems(GTBlocks.HIGH_POWER_CASING.asStack(16))
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(L * 16))
                .outputItems(com.omnicrox.gtaa.common.data.GTAAGTNHMachines.ALFHEIM_TELEPORTATION_ARRAY.asStack())
                .duration(1200).EUt(VA[IV])
                .save(needing(provider, "botania", Map.of(
                        S1, "botania:alfheim_portal", S2, "botania:runic_altar", S3, "botania:mana_pool",
                        S4, "botania:natura_pylon", S5, "botania:mana_spreader")));
    }

    /** GT-Not-Leisure's Draconic Fusion Crafting: the only GT fusion crafter, so it sits at LuV like the old one did */
    private static void draconicFusionCrafting(Consumer<FinishedRecipe> provider) {
        ASSEMBLY_LINE_RECIPES.recipeBuilder("gtapexadditions:draconic_fusion_crafting")
                .inputItems(S1)
                .inputItems(S2, 8)
                .inputItems(GTBlocks.SUPERCONDUCTING_COIL.asStack(16))   // LuV (a fusion coil is a ZPM recipe)
                .inputItems(GTItems.FIELD_GENERATOR_LuV, 4)
                .inputItems(GTItems.ROBOT_ARM_LuV, 8)
                .inputItems(CustomTags.LuV_CIRCUITS, 8)
                .inputItems(plateDouble, GTMaterials.NaquadahAlloy, 16)
                .inputItems(GTAABlocks.RADIATION_ABSORBENT_CASING.asStack(16))
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(L * 32))
                .outputItems(com.omnicrox.gtaa.common.data.GTAAGTNHMachines.DRACONIC_FUSION_CRAFTING.asStack())
                .duration(1600).EUt(VA[LuV])
                .save(needing(provider, "draconicevolution", Map.of(
                        S1, "draconicevolution:crafting_core", S2, "draconicevolution:basic_crafting_injector")));
    }

    /** GT-Not-Leisure's Neutronium Wire Cutter (UHV assembly line in GTNL) */
    private static void neutroniumWireCutter(Consumer<FinishedRecipe> provider) {
        ASSEMBLY_LINE_RECIPES.recipeBuilder("gtapexadditions:neutronium_wire_cutter")
                .inputItems(com.gregtechceu.gtceu.common.data.machines.GCYMMachines.LARGE_CUTTER.asStack(16))
                .inputItems(GTAABlocks.ACTIVE_NEUTRONIUM_CASING.asStack(64))
                .inputItems(GTItems.ELECTRIC_MOTOR_UHV, 32)
                .inputItems(GTItems.ELECTRIC_PISTON_UHV, 32)
                .inputItems(GTItems.CONVEYOR_MODULE_UHV, 32)
                .inputItems(CustomTags.UEV_CIRCUITS, 12)
                .inputItems(wireGtHex, GTMaterials.RutheniumTriniumAmericiumNeutronate, 12)
                .inputItems(plateDense, GTMaterials.Neutronium, 4)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(L * 160))
                .inputFluids(GTMaterials.Lubricant.getFluid(64000))
                .outputItems(com.omnicrox.gtaa.common.data.GTAAGTNHMachines.NEUTRONIUM_WIRE_CUTTER.asStack())
                .duration(1000).EUt(VA[UHV])
                .save(provider);
    }

    /** GT-Not-Leisure's Kerr-Newman Homogenizer (UMV assembly line in GTNL; UIV here) */
    private static void kerrNewmanHomogenizer(Consumer<FinishedRecipe> provider) {
        ASSEMBLY_LINE_RECIPES.recipeBuilder("gtapexadditions:kerr_newman_homogenizer")
                .inputItems(com.gregtechceu.gtceu.common.data.machines.GCYMMachines.LARGE_MIXER.asStack(16))
                .inputItems(GTAABlocks.EXTREME_DENSITY_CASING.asStack(64))
                .inputItems(GTItems.ELECTRIC_MOTOR_UEV, 48)
                .inputItems(GTItems.FIELD_GENERATOR_UEV, 48)
                .inputItems(CustomTags.UIV_CIRCUITS, 32)
                .inputItems(GTAABlocks.GRAVITY_STABILIZATION_CASING.asStack(32))
                .inputItems(wireGtHex, GTMaterials.RutheniumTriniumAmericiumNeutronate, 32)
                .inputItems(plateDense, GTMaterials.Neutronium, 16)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(L * 256))
                .inputFluids(GTMaterials.Neutronium.getFluid(L * 64))
                .outputItems(com.omnicrox.gtaa.common.data.GTAAGTNHMachines.KERR_NEWMAN_HOMOGENIZER.asStack())
                .duration(2000).EUt(VA[UIV])
                .save(provider);
    }

    /** GT-Not-Leisure's Eye of Harmony Injector (UMV assembly line in GTNL; UXV here). Needs GTNA's Eye of Harmony. */
    private static void eyeOfHarmonyInjector(Consumer<FinishedRecipe> provider) {
        ASSEMBLY_LINE_RECIPES.recipeBuilder("gtapexadditions:eye_of_harmony_injector")
                .inputItems(GTAABlocks.PROTOMATTER_ACTIVATION_COIL.asStack(16))
                .inputItems(GTAABlocks.EXTREME_DENSITY_CASING.asStack(16))
                .inputItems(com.omnicrox.gtaa.common.data.GTAAMachines.ANTIMATTER_FORGE.asStack(2))
                .inputItems(com.omnicrox.gtaa.common.data.GTAAGTNHMachines.BLACK_HOLE_COMPRESSOR.asStack(2))
                .inputItems(S1, 2)
                .inputItems(GTItems.FIELD_GENERATOR_UXV, 16)
                .inputItems(CustomTags.UXV_CIRCUITS, 16)
                .inputItems(GTAABlocks.GRAVITY_STABILIZATION_CASING.asStack(16))
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(L * 512))
                .inputFluids(GTMaterials.Neutronium.getFluid(L * 128))
                .outputItems(com.omnicrox.gtaa.common.data.GTAAGTNHMachines.EYE_OF_HARMONY_INJECTOR.asStack())
                .duration(4000).EUt(VA[UXV])
                .save(needing(provider, "gtna", Map.of(S1, "gtna:eye_of_harmony")));
    }

    /** GT-Not-Leisure's Matter Fabricator (ZPM) */
    private static void matterFabricator(Consumer<FinishedRecipe> provider) {
        ASSEMBLY_LINE_RECIPES.recipeBuilder("gtapexadditions:matter_fabricator")
                .inputItems(com.gregtechceu.gtceu.common.data.GTMachines.HULL[ZPM].asStack(4))
                .inputItems(GTItems.FIELD_GENERATOR_ZPM, 8)
                .inputItems(GTItems.ELECTRIC_PUMP_ZPM, 8)
                .inputItems(CustomTags.ZPM_CIRCUITS, 8)
                .inputItems(GTBlocks.SUPERCONDUCTING_COIL.asStack(16))
                .inputItems(GTBlocks.FUSION_CASING.asStack(8))
                .inputItems(frameGt, GTMaterials.Naquadria, 8)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(L * 32))
                .outputItems(com.omnicrox.gtaa.common.data.GTAAGTNHMachines.MATTER_FABRICATOR.asStack())
                .duration(1600).EUt(VA[ZPM])
                .save(provider);
        // real recipes for what MatterFabricationLogic does, so recipe viewers list them, plus the AE2 Singularity
        // (V, 2026-12-10: in GTNH it makes the singularities for AE2). 1000 matter balls = AE2's own condenser cost.
        var mf = com.omnicrox.gtaa.common.data.GTAARecipeTypes.MATTER_FABRICATOR;
        String[][] kinds = { { "ingots", "1" }, { "gems", "1" }, { "storage_blocks", "9" } };
        for (String[] k : kinds) {
            int units = Integer.parseInt(k[1]);
            mf.recipeBuilder("gtapexadditions:matter_fabricator/matter_balls_from_" + k[0])
                    .inputItems(net.minecraft.tags.ItemTags.create(new net.minecraft.resources.ResourceLocation("forge", k[0])), 1)
                    .circuitMeta(1)
                    .outputItems(new net.minecraft.world.item.ItemStack(S1, com.omnicrox.gtaa.common.recipe.MatterFabricationLogic.BALLS * units))
                    .duration(com.omnicrox.gtaa.common.recipe.MatterFabricationLogic.DURATION).EUt(VA[MV])
                    .save(needing(provider, "ae2", Map.of(S1, "ae2:matter_ball")));
            mf.recipeBuilder("gtapexadditions:matter_fabricator/uu_amplifier_from_" + k[0])
                    .inputItems(net.minecraft.tags.ItemTags.create(new net.minecraft.resources.ResourceLocation("forge", k[0])), 1)
                    .circuitMeta(2)
                    .outputFluids(GTMaterials.UUMatter.getFluid(com.omnicrox.gtaa.common.recipe.MatterFabricationLogic.AMPLIFIER_MB * units))
                    .duration(com.omnicrox.gtaa.common.recipe.MatterFabricationLogic.DURATION).EUt(VA[MV])
                    .save(needingText(provider, "gtca", Map.of("gtceu:uu_matter", "gtca:uu_matter_amplifier")));
        }
        mf.recipeBuilder("gtapexadditions:matter_fabricator/ae2_singularity")
                .inputItems(S1, 1000).circuitMeta(3)
                .outputItems(S2, 1)
                .duration(400).EUt(VA[LuV])
                .save(needing(provider, "ae2", Map.of(S1, "ae2:matter_ball", S2, "ae2:singularity")));
    }

    /** Like needing(), but swaps any quoted id (fluids too) and needs one mod. */
    static Consumer<FinishedRecipe> needingText(Consumer<FinishedRecipe> provider, String modid, Map<String, String> swap) {
        return fr -> {
            String text = fr.serializeRecipe().toString();
            for (var e : swap.entrySet()) text = text.replace("\"" + e.getKey() + "\"", "\"" + e.getValue() + "\"");
            JsonObject json = JsonParser.parseString(text).getAsJsonObject();
            JsonArray conditions = new JsonArray();
            JsonObject loaded = new JsonObject();
            loaded.addProperty("type", "forge:mod_loaded");
            loaded.addProperty("modid", modid);
            conditions.add(loaded);
            json.add("conditions", conditions);
            provider.accept(GTAAComponentAssembly.wrap(fr.getId(), json));
        };
    }

    /**
     * The material's plasma, or an empty stack when it has none (which plasmas exist depends on the add-ons and their versions).
     * GTCEu's own getFluid(key, amount) throws for a missing one, which stops every world from loading (public issue #2).
     */
    private static net.minecraftforge.fluids.FluidStack plasmaOf(com.gregtechceu.gtceu.api.data.chemical.material.Material m, int amount) {
        var fluid = m.hasFluid() ? m.getFluid(com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys.PLASMA) : null;
        return fluid == null ? net.minecraftforge.fluids.FluidStack.EMPTY : new net.minecraftforge.fluids.FluidStack(fluid, amount);
    }

    /** GT5-Unofficial's Nuclear Star: 16 Gravi Stars in molten Infinity (UEV), or 64 Nether Stars in Infinity plasma (UIV) */
    private static void nuclearStar(Consumer<FinishedRecipe> provider) {
        var infinity = com.gregtechceu.gtceu.api.GTCEuAPI.materialManager.getMaterial("gtna:infinity");
        if (infinity == null || !infinity.hasFluid()) return;
        AUTOCLAVE_RECIPES.recipeBuilder("gtapexadditions:nuclear_star")
                .inputItems(GTItems.GRAVI_STAR, 16)
                .inputFluids(infinity.getFluid(L * 2))
                .outputItems(com.omnicrox.gtaa.common.data.GTAAItems.NUCLEAR_STAR.asStack())
                .duration(480).EUt(VA[UEV]).save(provider);
        // GTNA's Forge of the Gods makes gtna:infinity_plasma; the material's own plasma key points at another mod's fluid
        var gtnaPlasma = net.minecraftforge.registries.ForgeRegistries.FLUIDS.getValue(new net.minecraft.resources.ResourceLocation("gtna", "infinity_plasma"));
        var plasma = gtnaPlasma != null && gtnaPlasma != net.minecraft.world.level.material.Fluids.EMPTY
                ? new net.minecraftforge.fluids.FluidStack(gtnaPlasma, (int) (L * 2))
                : plasmaOf(infinity, (int) (L * 2));
        if (!plasma.isEmpty())
            AUTOCLAVE_RECIPES.recipeBuilder("gtapexadditions:nuclear_star_plasma")
                    .inputItems(Items.NETHER_STAR, 64)
                    .inputFluids(plasma)
                    .outputItems(com.omnicrox.gtaa.common.data.GTAAItems.NUCLEAR_STAR.asStack())
                    .duration(20).EUt(VA[UIV]).save(provider);
    }

    /**
     * GTNH's Cosmic and Transcendent circuits on GTCEu tiers: Cosmic UIV / UXV / OpV / MAX, Transcendent UXV / OpV /
     * MAX / MAX. Built from GTCA's optical parts and Quantum Anomaly, GTNA's Infinity and Transcendent Metal, and the
     * Nuclear Star. Each circuit is made one tier below its own, in a sterile cleanroom (the NAC runs these too).
     */
    private static void cosmicCircuits(Consumer<FinishedRecipe> provider) {
        var mm = com.gregtechceu.gtceu.api.GTCEuAPI.materialManager;
        var infinity = mm.getMaterial("gtna:infinity");
        var transcendent = mm.getMaterial("gtna:transcendent_metal");
        if (infinity == null || !infinity.hasFluid() || transcendent == null || !transcendent.hasFluid()) return;
        var sterile = com.gregtechceu.gtceu.api.machine.multiblock.CleanroomType.STERILE_CLEANROOM;
        String[] mods = { "gtca", "gtna" };
        Map<Item, String> parts = Map.of(S1, "gtca:optical_circuit_board", S2, "gtca:quantum_anomaly",
                S3, "gtca:piko_wafer_ic", S4, "gtca:optical_smd_transistor", S5, "gtca:optical_smd_resistor",
                S6, "gtca:optical_smd_capacitor", S7, "gtca:optical_smd_inductor", S8, "gtca:accurate_optical_ram",
                S9, "gtca:optical_smd_diode", S10, "gtca:optically_perfect_cpu");
        var p = needing(provider, mods, parts);
        var star = com.omnicrox.gtaa.common.data.GTAAItems.NUCLEAR_STAR;
        var cb = com.omnicrox.gtaa.common.data.GTAAItems.COSMIC_CIRCUIT_BOARD;
        var tb = com.omnicrox.gtaa.common.data.GTAAItems.TRANSCENDENT_CIRCUIT_BOARD;

        ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:cosmic_circuit_board")
                .inputItems(S1).inputItems(S2).inputItems(foil, GTMaterials.Neutronium, 8)
                .inputFluids(infinity.getFluid(L * 2))
                .outputItems(cb.asStack(4)).cleanroom(sterile).duration(600).EUt(VA[UEV]).save(p);
        ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:transcendent_circuit_board")
                .inputItems(cb.asStack(2)).inputItems(star.asStack()).inputItems(foil, GTMaterials.Neutronium, 16)
                .inputFluids(transcendent.getFluid(L * 2))
                .outputItems(tb.asStack(4)).cleanroom(sterile).duration(600).EUt(VA[UIV]).save(p);

        CIRCUIT_ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:cosmic_processor")
                .inputItems(cb.asStack()).inputItems(S3, 2).inputItems(S4, 8).inputItems(S5, 8).inputItems(S6, 8)
                .inputItems(wireFine, GTMaterials.Neutronium, 8).inputFluids(infinity.getFluid(L / 2))
                .outputItems(com.omnicrox.gtaa.common.data.GTAAItems.COSMIC_PROCESSOR.asStack(2))
                .cleanroom(sterile).duration(200).EUt(VA[UEV]).save(p);
        CIRCUIT_ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:cosmic_assembly")
                .inputItems(cb.asStack()).inputItems(com.omnicrox.gtaa.common.data.GTAAItems.COSMIC_PROCESSOR.asStack(2))
                .inputItems(S7, 8).inputItems(S6, 16).inputItems(S8, 16)
                .inputItems(wireFine, GTMaterials.Neutronium, 16).inputFluids(infinity.getFluid(L))
                .outputItems(com.omnicrox.gtaa.common.data.GTAAItems.COSMIC_ASSEMBLY.asStack())
                .cleanroom(sterile).duration(400).EUt(VA[UIV]).save(p);
        CIRCUIT_ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:cosmic_computer")
                .inputItems(cb.asStack()).inputItems(com.omnicrox.gtaa.common.data.GTAAItems.COSMIC_ASSEMBLY.asStack(2))
                .inputItems(S9, 16).inputItems(S10, 16).inputItems(S8, 24)
                .inputItems(wireFine, GTMaterials.Neutronium, 24).inputFluids(infinity.getFluid(L * 2))
                .outputItems(com.omnicrox.gtaa.common.data.GTAAItems.COSMIC_COMPUTER.asStack())
                .cleanroom(sterile).duration(600).EUt(VA[UXV]).save(p);
        CIRCUIT_ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:cosmic_mainframe")
                .inputItems(frameGt, GTMaterials.Neutronium, 2)
                .inputItems(com.omnicrox.gtaa.common.data.GTAAItems.COSMIC_COMPUTER.asStack(2))
                .inputItems(S7, 32).inputItems(S6, 32).inputItems(S8, 32).inputItems(star.asStack())
                .inputFluids(infinity.getFluid(L * 4))
                .outputItems(com.omnicrox.gtaa.common.data.GTAAItems.COSMIC_MAINFRAME.asStack())
                .cleanroom(sterile).duration(800).EUt(VA[OpV]).save(p);

        CIRCUIT_ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:transcendent_processor")
                .inputItems(tb.asStack()).inputItems(S3, 4).inputItems(S4, 16).inputItems(S9, 16)
                .inputItems(wireFine, GTMaterials.Neutronium, 16).inputFluids(transcendent.getFluid(L / 2))
                .outputItems(com.omnicrox.gtaa.common.data.GTAAItems.TRANSCENDENT_PROCESSOR.asStack(2))
                .cleanroom(sterile).duration(200).EUt(VA[UIV]).save(p);
        CIRCUIT_ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:transcendent_assembly")
                .inputItems(tb.asStack()).inputItems(com.omnicrox.gtaa.common.data.GTAAItems.TRANSCENDENT_PROCESSOR.asStack(2))
                .inputItems(S7, 32).inputItems(S6, 32).inputItems(S8, 32).inputFluids(transcendent.getFluid(L))
                .outputItems(com.omnicrox.gtaa.common.data.GTAAItems.TRANSCENDENT_ASSEMBLY.asStack())
                .cleanroom(sterile).duration(400).EUt(VA[UXV]).save(p);
        CIRCUIT_ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:transcendent_computer")
                .inputItems(tb.asStack()).inputItems(com.omnicrox.gtaa.common.data.GTAAItems.TRANSCENDENT_ASSEMBLY.asStack(2))
                .inputItems(S9, 32).inputItems(S10, 32).inputItems(star.asStack()).inputFluids(transcendent.getFluid(L * 2))
                .outputItems(com.omnicrox.gtaa.common.data.GTAAItems.TRANSCENDENT_COMPUTER.asStack())
                .cleanroom(sterile).duration(600).EUt(VA[OpV]).save(p);
        CIRCUIT_ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:transcendent_mainframe")
                .inputItems(frameGt, GTMaterials.Neutronium, 4)
                .inputItems(com.omnicrox.gtaa.common.data.GTAAItems.TRANSCENDENT_COMPUTER.asStack(2))
                .inputItems(star.asStack(4)).inputItems(S10, 64).inputFluids(transcendent.getFluid(L * 8))
                .outputItems(com.omnicrox.gtaa.common.data.GTAAItems.TRANSCENDENT_MAINFRAME.asStack(2))
                .cleanroom(sterile).duration(1200).EUt(VA[OpV]).save(p);
    }

    /** Twist Space Technology's Crystalline Infinitier (UHV, with GTNA's molecular casings and field generators) */
    private static void crystallineInfinitier(Consumer<FinishedRecipe> provider) {
        ASSEMBLY_LINE_RECIPES.recipeBuilder("gtapexadditions:crystalline_infinitier")
                .inputItems(com.gregtechceu.gtceu.common.data.GTMachines.AUTOCLAVE[UV].asStack(4))
                .inputItems(com.gregtechceu.gtceu.common.data.GTMachines.CHEMICAL_BATH[UV].asStack(4))
                .inputItems(GTItems.FIELD_GENERATOR_UHV, 4)
                .inputItems(CustomTags.UHV_CIRCUITS, 8)
                .inputItems(com.omnicrox.gtaa.common.data.GTAABlocks.MOLECULAR_CASING.asStack(16))
                .inputItems(S2, 4)
                .inputItems(frameGt, GTMaterials.NaquadahAlloy, 16)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(L * 32))
                .outputItems(com.omnicrox.gtaa.common.data.GTAAGTNHMachines.CRYSTALLINE_INFINITIER.asStack())
                .duration(1600).EUt(VA[UHV])
                .save(needing(provider, "gtna", Map.of(S2, "gtna:containment_field_generator")));
    }

    /** Twist Space Technology's Micro SpaceTime Fabricatorio (GTAA's own Field Generators) and its bulk recipes */
    private static void microSpacetime(Consumer<FinishedRecipe> provider) {
        var mm = com.gregtechceu.gtceu.api.GTCEuAPI.materialManager;
        var infinity = mm.getMaterial("gtna:infinity");
        String[] mods = { "gtca", "gtna" };
        ASSEMBLY_LINE_RECIPES.recipeBuilder("gtapexadditions:micro_spacetime_fabricatorio")
                .inputItems(com.omnicrox.gtaa.common.data.GTAABlocks.DIMENSIONALLY_TRANSCENDENT_CASING.asStack(64))
                .inputItems(GTBlocks.FUSION_CASING_MK3.asStack(32))
                .inputItems(GTItems.FIELD_GENERATOR_UEV, 16)
                .inputItems(CustomTags.UIV_CIRCUITS, 8)
                .inputItems(com.omnicrox.gtaa.common.data.GTAABlocks.FIELD_GENERATORS[1][0].asStack(4))
                .inputItems(com.omnicrox.gtaa.common.data.GTAAItems.NUCLEAR_STAR.asStack(4))
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(L * 128))
                .outputItems(com.omnicrox.gtaa.common.data.GTAAGTNHMachines.MICRO_SPACETIME_FABRICATORIO.asStack())
                .duration(4800).EUt(VA[UIV])
                .save(provider);
        // hydrogen plasma comes from GTNA; dev runs without it must not crash
        if (GTMaterials.Hydrogen.getFluid(com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys.PLASMA) != null)
        com.omnicrox.gtaa.common.data.GTAARecipeTypes.MICRO_SPACETIME.recipeBuilder("gtapexadditions:mstf/quantum_anomaly")
                .circuitMeta(24).inputItems(S1, 16)
                .inputFluids(GTMaterials.Hydrogen.getFluid(com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys.PLASMA, 1000))
                .outputItems(S2, 64)
                .duration(1200).EUt(VA[UIV])
                .save(needing(provider, mods, Map.of(S1, "gtna:stable_boson_containment_unit", S2, "gtca:quantum_anomaly")));
        if (infinity != null && infinity.hasFluid())
            com.omnicrox.gtaa.common.data.GTAARecipeTypes.MICRO_SPACETIME.recipeBuilder("gtapexadditions:mstf/nuclear_star")
                    .circuitMeta(23).inputItems(GTItems.GRAVI_STAR, 256)
                    .inputFluids(infinity.getFluid(L * 32))
                    .outputItems(com.omnicrox.gtaa.common.data.GTAAItems.NUCLEAR_STAR.asStack(32))
                    .duration(1200).EUt(VA[UIV]).save(provider);
    }

    /** 123Technology's Divine Isa Forge: end-game (UXV), built from tier-8 field generators */
    private static void divineIsaForge(Consumer<FinishedRecipe> provider) {
        ASSEMBLY_LINE_RECIPES.recipeBuilder("gtapexadditions:divine_isa_forge")
                .inputItems(S1, 16)
                .inputItems(com.omnicrox.gtaa.common.data.GTAABlocks.FIELD_GENERATORS[0][8].asStack(4))
                .inputItems(com.omnicrox.gtaa.common.data.GTAABlocks.FIELD_GENERATORS[1][8].asStack(4))
                .inputItems(com.omnicrox.gtaa.common.data.GTAABlocks.FIELD_GENERATORS[2][8].asStack(4))
                .inputItems(GTItems.FIELD_GENERATOR_UXV, 16)
                .inputItems(GTItems.ROBOT_ARM_UXV, 16)
                .inputItems(CustomTags.OpV_CIRCUITS, 8)
                .inputItems(com.omnicrox.gtaa.common.data.GTAAItems.NUCLEAR_STAR.asStack(16))
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(L * 256))
                .outputItems(com.omnicrox.gtaa.common.data.GTAAGTNHMachines.DIVINE_ISA_FORGE.asStack())
                .duration(6000).EUt(VA[UXV])
                .save(needing(provider, new String[] { "gtna" }, Map.of(S1, "gtna:isa_mill")));
    }

    /** GT-Not-Leisure's Real Annihilation Generator (UXV) */
    private static void realAnnihilationGenerator(Consumer<FinishedRecipe> provider) {
        ASSEMBLY_LINE_RECIPES.recipeBuilder("gtapexadditions:real_annihilation_generator")
                .inputItems(com.omnicrox.gtaa.common.data.GTAAMachines.ANTIMATTER_GENERATOR.asStack(4))
                .inputItems(com.omnicrox.gtaa.common.data.GTAABlocks.FIELD_GENERATORS[2][0].asStack(4))
                .inputItems(com.omnicrox.gtaa.common.data.GTAABlocks.FIELD_GENERATORS[0][0].asStack(4))
                .inputItems(com.omnicrox.gtaa.common.data.GTAABlocks.FIELD_GENERATORS[1][0].asStack(4))
                .inputItems(GTAABlocks.COMPACT_FUSION_COIL_MK5.asStack(64))
                .inputItems(GTItems.FIELD_GENERATOR_UXV, 16)
                .inputItems(CustomTags.OpV_CIRCUITS, 8)
                .inputItems(com.omnicrox.gtaa.common.data.GTAAItems.NUCLEAR_STAR.asStack(16))
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(L * 256))
                .outputItems(com.omnicrox.gtaa.common.data.GTAAGTNHMachines.REAL_ANNIHILATION_GENERATOR.asStack())
                .duration(6000).EUt(VA[UXV])
                .save(provider);
    }

    /** GT-Not-Leisure's Library of Ruina: the controller, and what each Twilight Forest boss trophy brings back */
    private static void libraryOfRuina(Consumer<FinishedRecipe> provider) {
        // IV: the Twilight Forest opens at HV (apex_twilight_gate.js), its bosses' trophies make this
        ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:library_of_ruina")
                .inputItems(com.gregtechceu.gtceu.common.data.GTMachines.HULL[IV].asStack(1))
                .inputItems(S1, 1).inputItems(S2, 1).inputItems(S3, 1).inputItems(S4, 1)
                .inputItems(GTItems.FIELD_GENERATOR_IV, 2)
                .inputItems(CustomTags.IV_CIRCUITS, 4)
                .inputItems(GTBlocks.CASING_TUNGSTENSTEEL_ROBUST.asStack(8))
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(L * 16))
                .outputItems(com.omnicrox.gtaa.common.data.GTAAGTNHMachines.LIBRARY_OF_RUINA.asStack())
                .duration(1200).EUt(VA[IV])
                .save(needing(provider, "twilightforest", Map.of(S1, "twilightforest:naga_trophy",
                        S2, "twilightforest:lich_trophy", S3, "twilightforest:hydra_trophy", S4, "twilightforest:ur_ghast_trophy")));
        // trophy -> loot, GTNL's chances; outputs[i] = { item, count, chance/10000 }
        Object[][] bosses = {
                { "naga_trophy", new Object[][] { { "naga_scale", 16, 10000 }, { "minecraft:emerald", 16, 2500 } } },
                { "lich_trophy", new Object[][] { { "twilight_scepter", 1, 5000 }, { "zombie_scepter", 1, 5000 },
                        { "minecraft:ender_pearl", 16, 7500 }, { "minecraft:gold_ingot", 32, 7500 } } },
                { "minoshroom_trophy", new Object[][] { { "steeleaf_ingot", 32, 10000 }, { "ironwood_ingot", 32, 10000 },
                        { "minecraft:emerald", 16, 2500 }, { "minecraft:emerald_block", 1, 1000 }, { "minecraft:iron_ingot", 32, 7500 } } },
                { "hydra_trophy", new Object[][] { { "fiery_blood", 16, 9500 }, { "hydra_chop", 16, 7500 },
                        { "minecraft:redstone_block", 2, 7500 }, { "minecraft:lapis_block", 2, 7500 }, { "minecraft:iron_block", 2, 5000 },
                        { "minecraft:gold_block", 2, 5000 }, { "minecraft:emerald_block", 2, 2500 }, { "minecraft:diamond_block", 2, 2500 } } },
                { "knight_phantom_trophy", new Object[][] { { "knightmetal_ingot", 24, 7500 }, { "charm_of_life_1", 1, 2500 } } },
                { "ur_ghast_trophy", new Object[][] { { "fiery_tears", 16, 9500 }, { "carminite", 16, 7500 } } },
                { "alpha_yeti_trophy", new Object[][] { { "alpha_yeti_fur", 16, 8000 }, { "ice_bomb", 16, 8000 }, { "arctic_fur", 32, 7500 } } },
                { "snow_queen_trophy", new Object[][] { { "ice_bomb", 32, 8000 }, { "arctic_fur", 32, 7500 }, { "minecraft:packed_ice", 64, 10000 } } },
                { "quest_ram_trophy", new Object[][] { { "giant_cobblestone", 8, 7500 }, { "giant_obsidian", 8, 7500 }, { "giant_log", 8, 7500 },
                        { "fluffy_cloud", 32, 7500 }, { "wispy_cloud", 32, 7500 }, { "huge_stalk", 8, 7500 } } } };
        for (Object[] boss : bosses) {
            String trophy = (String) boss[0];
            var b = com.omnicrox.gtaa.common.data.GTAARecipeTypes.LIBRARY_OF_RUINA.recipeBuilder("gtapexadditions:library_of_ruina/" + trophy)
                    .notConsumable(S1).duration(600).EUt(VA[IV]);
            java.util.Map<Item, String> swap = new java.util.HashMap<>();
            swap.put(S1, "twilightforest:" + trophy);
            Item[] slots = { S2, S3, S4, S5, S6, S7, S8, S9 };
            Object[][] outs = (Object[][]) boss[1];
            for (int i = 0; i < outs.length; i++) {
                String id = (String) outs[i][0];
                swap.put(slots[i], id.contains(":") ? id : "twilightforest:" + id);
                b.chancedOutput(new net.minecraft.world.item.ItemStack(slots[i], (Integer) outs[i][1]), (Integer) outs[i][2], 0);
            }
            b.save(needing(provider, "twilightforest", swap));
        }
    }

    /** Twist's Bloody Hell: the graduation of Blood Magic (master ritual stone, altar, alchemy table) at IV */
    private static void bloodyHell(Consumer<FinishedRecipe> provider) {
        // Twist's casings and GTNH's bloody metal blocks
        ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:reinforced_stone_brick_casing")
                .inputItems(new net.minecraft.world.item.ItemStack(Items.STONE_BRICKS, 6))
                .inputItems(frameGt, GTMaterials.Steel, 1)
                .outputItems(GTAABlocks.REINFORCED_STONE_BRICK_CASING.asStack(2))
                .circuitMeta(6).duration(100).EUt(VA[MV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:gore_casing")
                .inputItems(S1, 1).inputItems(S2, 1)
                .inputItems(plate, GTMaterials.StainlessSteel, 4)
                .inputItems(frameGt, GTMaterials.StainlessSteel, 1)
                .outputItems(GTAABlocks.GORE_CASING.asStack(2))
                .circuitMeta(6).duration(200).EUt(VA[HV])
                .save(needing(provider, "bloodmagic", Map.of(S1, "bloodmagic:largebloodstonebrick", S2, "bloodmagic:infusedslate")));
        ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:ichor_draconic_block")
                .inputItems(GTAABlocks.GORE_CASING.asStack(1)).inputItems(S1, 1)
                .inputItems(plate, GTMaterials.TungstenSteel, 4)
                .outputItems(GTAABlocks.ICHOR_DRACONIC_BLOCK.asStack(1))
                .circuitMeta(6).duration(300).EUt(VA[IV])
                .save(needing(provider, "bloodmagic", Map.of(S1, "bloodmagic:etherealslate")));
        Object[][] metals = { { GTAABlocks.BLOODY_THAUMIUM_BLOCK, GTMaterials.Titanium, "bloodmagic:infusedslate", EV },
                { GTAABlocks.BLOODY_ICHORIUM_BLOCK, GTMaterials.Naquadah, "bloodmagic:demonslate", IV },
                { GTAABlocks.BLOODY_VOID_BLOCK, GTMaterials.TungstenSteel, "bloodmagic:etherealslate", IV } };
        for (Object[] m : metals) {
            @SuppressWarnings("unchecked")
            var out = (com.tterrag.registrate.util.entry.BlockEntry<net.minecraft.world.level.block.Block>) m[0];
            ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:" + out.getId().getPath())
                    .inputItems(com.gregtechceu.gtceu.api.data.tag.TagPrefix.block, (com.gregtechceu.gtceu.api.data.chemical.material.Material) m[1], 1)
                    .inputItems(S1, 1)
                    .outputItems(out.asStack(1))
                    .circuitMeta(7).duration(300).EUt(VA[(Integer) m[3]])
                    .save(needing(provider, "bloodmagic", Map.of(S1, (String) m[2])));
        }
        ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:bloody_hell")
                .inputItems(S1, 1).inputItems(S2, 1).inputItems(S3, 1).inputItems(S4, 1).inputItems(S5, 4)
                .inputItems(CustomTags.IV_CIRCUITS, 4)
                .inputItems(GTItems.SENSOR_IV, 2)
                .inputItems(plateDense, GTMaterials.TungstenSteel, 4)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(L * 8))
                .outputItems(com.omnicrox.gtaa.common.data.GTAAGTNHMachines.BLOODY_HELL.asStack())
                .duration(1200).EUt(VA[IV])
                .save(needing(provider, "bloodmagic", Map.of(S1, "bloodmagic:masterritualstone", S2, "bloodmagic:altar",
                        S3, "bloodmagic:alchemytable", S4, "bloodmagic:masterbloodorb", S5, "bloodmagic:demonslate")));
    }

    /** Twist's Laser Meteor Miner: an Ore Drilling Plant with a ritual stone, LuV sensors and emitters */
    private static void laserMeteorMiner(Consumer<FinishedRecipe> provider) {
        ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:laser_meteor_miner")
                .inputItems(com.gregtechceu.gtceu.common.data.machines.GTMultiMachines.LARGE_MINER[IV].asStack())
                .inputItems(S1, 1).inputItems(S2, 2)
                .inputItems(GTItems.SENSOR_LuV, 2)
                .inputItems(GTItems.EMITTER_LuV, 2)
                .inputItems(CustomTags.LuV_CIRCUITS, 4)
                .inputItems(plateDense, GTMaterials.TungstenSteel, 2)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(L * 16))
                .outputItems(com.omnicrox.gtaa.common.data.GTAAGTNHMachines.LASER_METEOR_MINER.asStack())
                .duration(1200).EUt(VA[LuV])
                .save(needing(provider, "bloodmagic", Map.of(S1, "bloodmagic:masterritualstone", S2, "bloodmagic:demonslate")));
    }

    /** GT-Not-Leisure's Singularity Data Hub: drives, singularities, cell parts, quantum chests and tanks (UEV there) */
    private static void singularityDataHub(Consumer<FinishedRecipe> provider) {
        ASSEMBLY_LINE_RECIPES.recipeBuilder("gtapexadditions:singularity_data_hub")
                .inputItems(S1, 16).inputItems(S2, 16).inputItems(S3, 16)
                .inputItems(com.gregtechceu.gtceu.common.data.GTMachines.QUANTUM_CHEST[IV].asStack(16))
                .inputItems(com.gregtechceu.gtceu.common.data.GTMachines.QUANTUM_TANK[IV].asStack(16))
                .inputItems(GTItems.FIELD_GENERATOR_UV, 32)
                .inputItems(CustomTags.UHV_CIRCUITS, 48)
                .inputItems(GTAABlocks.GRAVITY_STABILIZATION_CASING.asStack(16))
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(L * 128))
                .inputFluids(GTMaterials.Neutronium.getFluid(L * 32))
                .outputItems(com.omnicrox.gtaa.common.data.GTAAGTNHMachines.SINGULARITY_DATA_HUB.asStack())
                .duration(8000).EUt(VA[UHV])
                .save(needing(provider, "ae2", Map.of(S1, "ae2:drive", S2, "ae2:singularity", S3, "ae2:cell_component_256k")));
    }

    /** Twist's Strange Matter Aggregator and Mass Fabricator Genesis (UMV / UXV there, UIV here) */
    private static void tstModular(Consumer<FinishedRecipe> provider) {
        ASSEMBLY_LINE_RECIPES.recipeBuilder("gtapexadditions:mass_fabricator_genesis")
                .inputItems(com.omnicrox.gtaa.common.data.GTAAGTNHMachines.MATTER_FABRICATOR.asStack(16))
                .inputItems(GTItems.FIELD_GENERATOR_UIV, 32)
                .inputItems(GTItems.EMITTER_UIV, 32)
                .inputItems(CustomTags.UIV_CIRCUITS, 32)
                .inputItems(com.omnicrox.gtaa.common.data.GTAAItems.NUCLEAR_STAR, 4)
                .inputItems(plateDense, GTMaterials.Neutronium, 32)
                .inputItems(GTAABlocks.GRAVITY_STABILIZATION_CASING.asStack(64))
                .inputFluids(GTMaterials.Neutronium.getFluid(L * 512))
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(L * 256))
                .outputItems(com.omnicrox.gtaa.common.data.GTAAGTNHMachines.MASS_FABRICATOR_GENESIS.asStack())
                .duration(6000).EUt(VA[UIV])
                .save(provider);
        com.omnicrox.gtaa.common.data.GTAARecipeTypes.MASS_FABRICATOR_GENESIS.recipeBuilder("gtapexadditions:mass_fabricator_genesis/uu_matter")
                .circuitMeta(1)
                .outputFluids(GTMaterials.UUMatter.getFluid(1000))
                .duration(1000).EUt(200000)
                .save(provider);
        ASSEMBLY_LINE_RECIPES.recipeBuilder("gtapexadditions:strange_matter_aggregator")
                .inputItems(GTAABlocks.ANTIMATTER_CONTAINMENT_CASING.asStack(64))
                .inputItems(GTAABlocks.MAGNETIC_FLUX_CASING.asStack(64))
                .inputItems(GTItems.FIELD_GENERATOR_UIV, 64)
                .inputItems(GTItems.EMITTER_UIV, 32)
                .inputItems(CustomTags.UIV_CIRCUITS, 64)
                .inputItems(com.omnicrox.gtaa.common.data.GTAAItems.NUCLEAR_STAR, 16)
                .inputItems(plateDense, GTMaterials.Neutronium, 64)
                .inputItems(GTItems.GRAVI_STAR, 64)
                .inputFluids(GTMaterials.Neutronium.getFluid(L * 1024))
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(L * 512))
                .outputItems(com.omnicrox.gtaa.common.data.GTAAGTNHMachines.STRANGE_MATTER_AGGREGATOR.asStack())
                .duration(12000).EUt(VA[UIV])
                .save(provider);
    }

    /**
     * GT New Horizons' BartWorks glass line: borosilicate glass, then each tier is a borosilicate block solidified with
     * 8 ingots' worth of a molten metal, one voltage tier below the glass. Hexanite has no GTCEu material, so Spacetime
     * takes its place.
     */
    private static void tieredGlass(Consumer<FinishedRecipe> provider) {
        var mm = com.gregtechceu.gtceu.api.GTCEuAPI.materialManager;
        var boro = GTAABlocks.TIERED_GLASS[0].asStack();
        FLUID_SOLIDFICATION_RECIPES.recipeBuilder("gtapexadditions:glass/borosilicate_glass")
                .inputItems(Items.GLASS)
                .inputFluids(GTMaterials.BorosilicateGlass.getFluid(L * 4))
                .outputItems(boro).duration(200).EUt(VA[MV]).save(provider);
        Object[] metals = { GTMaterials.Titanium, GTMaterials.TungstenSteel, GTMaterials.RhodiumPlatedPalladium,
                GTMaterials.Iridium, GTMaterials.Osmium, GTMaterials.Neutronium, "gtna:infinity",
                "gtna:transcendent_metal", "gtna:space_time", "gtna:universium" };
        for (int i = 0; i < metals.length; i++) {
            var m = metals[i] instanceof String id ? mm.getMaterial(id)
                    : (com.gregtechceu.gtceu.api.data.chemical.material.Material) metals[i];
            if (m == null || !m.hasFluid()) continue;
            var fluid = moltenOrLiquid(m, (int) (L * 8));
            if (fluid == null) continue;
            int glassTier = HV + 1 + i;
            FLUID_SOLIDFICATION_RECIPES.recipeBuilder("gtapexadditions:glass/" + GTAABlocks.TIERED_GLASS_IDS[i + 1])
                    .inputItems(boro.copy())
                    .inputFluids(fluid)
                    .outputItems(GTAABlocks.TIERED_GLASS[i + 1].asStack())
                    .duration(800).EUt(VA[glassTier - 1]).save(provider);
        }
    }

    private static net.minecraftforge.fluids.FluidStack moltenOrLiquid(
            com.gregtechceu.gtceu.api.data.chemical.material.Material m, int amount) {
        var props = m.getProperty(com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey.FLUID);
        if (props == null) return null;
        for (var key : new com.gregtechceu.gtceu.api.fluids.store.FluidStorageKey[] {
                com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys.MOLTEN,
                com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys.LIQUID }) {
            if (props.getStorage().get(key) != null) return m.getFluid(key, amount);
        }
        return m.getFluid(amount);
    }

    /** GT New Horizons' Personal Space Portal, at MV */
    private static void personalSpace(Consumer<FinishedRecipe> provider) {
        ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:personal_space_portal")
                .inputItems(com.gregtechceu.gtceu.common.data.GTMachines.HULL[MV].asStack())
                .inputItems(GTItems.EMITTER_MV, 2)
                .inputItems(CustomTags.MV_CIRCUITS, 2)
                .inputItems(Items.ENDER_EYE, 4)
                .inputItems(plate, GTMaterials.Aluminium, 4)
                .outputItems(GTAABlocks.PERSONAL_PORTAL.asStack())
                .duration(400).EUt(VA[MV]).save(provider);
    }
}
