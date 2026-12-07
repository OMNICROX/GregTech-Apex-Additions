package com.omnicrox.gtaa.data;

import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.MarkerMaterials;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.machine.multiblock.CleanroomType;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

/**
 * Items that other mods register but never give a recipe (found with /gtapexadditions audit):
 * - GTCA's wafer and optical line (europium / optical boules, NPIC, PPIC, pico wafers, optical SMDs, optical RAM,
 *   optically perfect CPU, optical circuit board): our Cosmic and Transcendent circuits need them. Modeled on GT New
 *   Horizons' optical line, which GTCA copies; GTCA's Optical Processor / Assembly / Supercomputer / Mainframe become
 *   UV / UHV / UEV / UIV circuits as in GTNH.
 * - GTMThings' UHV-OpV wireless energy covers (its UHV+ wireless hatches need them, but it only makes LV-UV covers).
 */
public final class GTAAMissingRecipes {

    private GTAAMissingRecipes() {}

    private static final Item[] S = { Items.BARRIER, Items.STRUCTURE_VOID, Items.LIGHT, Items.JIGSAW, Items.COMMAND_BLOCK,
            Items.CHAIN_COMMAND_BLOCK, Items.REPEATING_COMMAND_BLOCK, Items.DEBUG_STICK, Items.KNOWLEDGE_BOOK,
            Items.COMMAND_BLOCK_MINECART };

    /** a provider that swaps S[0..] for these ids and only loads with the given mod */
    private static Consumer<FinishedRecipe> with(Consumer<FinishedRecipe> provider, String mod, String... ids) {
        Map<Item, String> m = new HashMap<>();
        for (int i = 0; i < ids.length; i++) m.put(S[i], ids[i]);
        return GTAACompatRecipes.needing(provider, mod, m);
    }

    private static boolean has(TagPrefix p, Material m) {
        return m != null && !ChemicalHelper.get(p, m).isEmpty();
    }

    private static Material pick(TagPrefix p, Material... options) {
        for (Material m : options) if (has(p, m)) return m;
        return options[options.length - 1];
    }

    public static void init(Consumer<FinishedRecipe> provider) {
        gtcaWafers(provider);
        gtcaOptical(provider);
        opticalCircuits(provider);
        wirelessCovers(provider);
        adAstraPlates(provider);
        gtnaIngots(provider);
        highTierStorage(provider);
        cosmicMetals(provider);
        unsourcedChemicals(provider);
        uncraftableControllers(provider);
        orphanForms(provider);
    }

    /**
     * Single material forms nothing makes although the material itself is obtainable: GTCA's celestial tungsten and
     * eglin steel plates, stellar alloy rod, hot tantalloy 61 ingot and strange crystal block; GTNA's space time plate,
     * long universium rod, small black dwarf matter gear and tiny black dwarf matter dust.
     */
    private static void orphanForms(Consumer<FinishedRecipe> p) {
        BENDER_RECIPES.recipeBuilder("gtapexadditions:gtca/celestial_tungsten_plate")
                .inputItems(S[0]).circuitMeta(1).outputItems(S[1]).duration(300).EUt(VA[UHV])
                .save(with(p, "gtca", "gtca:celestial_tungsten_ingot", "gtca:celestial_tungsten_plate"));
        BENDER_RECIPES.recipeBuilder("gtapexadditions:gtca/eglin_steel_plate")
                .inputItems(S[0]).circuitMeta(1).outputItems(S[1]).duration(100).EUt(VA[MV])
                .save(with(p, "gtca", "gtca:eglin_steel_ingot", "gtca:eglin_steel_plate"));
        LATHE_RECIPES.recipeBuilder("gtapexadditions:gtca/stellar_alloy_rod")
                .inputItems(S[0]).outputItems(S[1], 2).duration(200).EUt(VA[EV])
                .save(with(p, "gtca", "gtca:stellar_alloy_ingot", "gtca:stellar_alloy_rod"));
        BLAST_RECIPES.recipeBuilder("gtapexadditions:gtca/tantalloy_61")
                .inputItems(S[0]).circuitMeta(1).outputItems(S[1]).blastFurnaceTemp(3400).duration(600).EUt(VA[EV])
                .save(with(p, "gtca", "gtca:tantalloy_61_dust", "gtca:hot_tantalloy_61_ingot"));
        COMPRESSOR_RECIPES.recipeBuilder("gtapexadditions:gtca/strange_crystal_block")
                .inputItems(S[0], 9).outputItems(S[1]).duration(300).EUt(2)
                .save(with(p, "gtca", "gtca:strange_crystal_gem", "gtca:strange_crystal_block"));
        BENDER_RECIPES.recipeBuilder("gtapexadditions:gtna/space_time_plate")
                .inputItems(S[0]).circuitMeta(1).outputItems(S[1]).duration(200).EUt(VA[OpV])
                .save(with(p, "gtna", "gtna:space_time_ingot", "gtna:space_time_plate"));
        EXTRUDER_RECIPES.recipeBuilder("gtapexadditions:gtna/universium_rod")
                .inputItems(S[0]).notConsumable(GTItems.SHAPE_EXTRUDER_ROD).outputItems(S[1], 2).duration(200).EUt(VA[OpV])
                .save(with(p, "gtna", "gtna:universium_ingot", "gtna:universium_rod"));
        FORGE_HAMMER_RECIPES.recipeBuilder("gtapexadditions:gtna/long_universium_rod")
                .inputItems(S[0], 2).outputItems(S[1]).duration(100).EUt(VA[OpV])
                .save(with(p, "gtna", "gtna:universium_rod", "gtna:long_universium_rod"));
        EXTRUDER_RECIPES.recipeBuilder("gtapexadditions:gtna/small_black_dwarf_matter_gear")
                .inputItems(S[0]).notConsumable(GTItems.SHAPE_EXTRUDER_GEAR_SMALL).outputItems(S[1]).duration(200).EUt(VA[OpV])
                .save(with(p, "gtna", "gtna:black_dwarf_matter_ingot", "gtna:small_black_dwarf_matter_gear"));
        PACKER_RECIPES.recipeBuilder("gtapexadditions:gtna/tiny_black_dwarf_matter_dust")
                .inputItems(S[0]).circuitMeta(1).outputItems(S[1], 9).duration(40).EUt(VA[LV])
                .save(with(p, "gtna", "gtna:black_dwarf_matter_dust", "gtna:tiny_black_dwarf_matter_dust"));
    }

    /**
     * Like {@link #with}, for several mods at once, and also swapping placeholder fluids: Lava stands for the first
     * fluid id, Water for the second (in recipes that use no real lava or water).
     */
    private static Consumer<FinishedRecipe> withAll(Consumer<FinishedRecipe> provider, String[] mods, String[] fluids, String... ids) {
        Map<Item, String> m = new HashMap<>();
        for (int i = 0; i < ids.length; i++) m.put(S[i], ids[i]);
        Consumer<FinishedRecipe> items = GTAACompatRecipes.needing(provider, mods, m);
        if (fluids.length == 0) return items;
        return fr -> items.accept(new FinishedRecipe() {
            private com.google.gson.JsonObject swapped() {
                String text = fr.serializeRecipe().toString();
                text = text.replace("\"minecraft:lava\"", "\"" + fluids[0] + "\"");
                if (fluids.length > 1) text = text.replace("\"minecraft:water\"", "\"" + fluids[1] + "\"");
                return com.google.gson.JsonParser.parseString(text).getAsJsonObject();
            }
            @Override public void serializeRecipeData(com.google.gson.JsonObject json) {
                swapped().entrySet().forEach(e -> json.add(e.getKey(), e.getValue()));
            }
            @Override public com.google.gson.JsonObject serializeRecipe() { return swapped(); }
            @Override public net.minecraft.resources.ResourceLocation getId() { return fr.getId(); }
            @Override public net.minecraft.world.item.crafting.RecipeSerializer<?> getType() { return fr.getType(); }
            @Override public com.google.gson.JsonObject serializeAdvancement() { return fr.serializeAdvancement(); }
            @Override public net.minecraft.resources.ResourceLocation getAdvancementId() { return fr.getAdvancementId(); }
        });
    }

    private static final String[] NO_FLUIDS = {};

    /**
     * GTCA metals that exist only as materials: no vein, no recipe (found with tools/recipes/check.py, 2026-11-29).
     * Cosmic Neutronium: GregTech neutronium compressed with something cosmic (Avaritia's own neutronium is swapped for
     * GregTech's in this pack, so it cannot be the second ingredient). Best in the Pseudostable Black Hole Containment
     * Field's Neutronium Compressor mode with a Crystal Matrix Ingot (needs an open black hole, no loss); the Electric
     * Implosion Compressor makes it without a black hole from neutronium and Nether Star dust at half the neutronium. Cosmic Plutonium is
     * Plutonium-241 driven into cosmic neutronium (straight to ingots: GTCA has no dust-to-ingot route for it). Thaumium is iron and Botania's mana powder; Mytryl an alloy of
     * thaumium, vinteum and titanium; GTCA Bedrockium comes from Extra Utilities' bedrockium ingot.
     * Endium, Vinteum and Strange Crystal get veins instead (kubejs apex_missing_veins.js).
     */
    private static void cosmicMetals(Consumer<FinishedRecipe> p) {
        String[] both = { "gtca", "avaritia" };
        com.omnicrox.gtaa.common.data.GTAARecipeTypes.NEUTRONIUM_COMPRESSION.recipeBuilder("gtapexadditions:gtca/cosmic_neutronium_black_hole")
                .inputItems(ingot, GTMaterials.Neutronium, 16).inputItems(S[0])
                .outputItems(S[1], 16).duration(200).EUt(VA[UHV])
                .save(withAll(p, both, NO_FLUIDS, "avaritia:crystal_matrix_ingot", "gtca:cosmic_neutronium_ingot"));
        com.omnicrox.gtaa.common.data.GTAARecipeTypes.ELECTRIC_IMPLOSION.recipeBuilder("gtapexadditions:gtca/cosmic_neutronium_implosion")
                .inputItems(dust, GTMaterials.Neutronium, 8).inputItems(dust, GTMaterials.NetherStar)
                .outputItems(S[0], 4).duration(200).EUt(VA[UHV])
                .save(with(p, "gtca", "gtca:cosmic_neutronium_dust"));
        com.omnicrox.gtaa.common.data.GTAARecipeTypes.ELECTRIC_IMPLOSION.recipeBuilder("gtapexadditions:gtca/cosmic_plutonium_implosion")
                .inputItems(dust, GTMaterials.Plutonium241, 4).inputItems(S[0])
                .outputItems(S[1], 4).duration(200).EUt(VA[UEV])
                .save(with(p, "gtca", "gtca:cosmic_neutronium_dust", "gtca:cosmic_plutonium_ingot"));
        MIXER_RECIPES.recipeBuilder("gtapexadditions:gtca/thaumium_dust")
                .inputItems(dust, GTMaterials.Iron).inputItems(S[0]).circuitMeta(1)
                .outputItems(S[1]).duration(200).EUt(VA[MV])
                .save(withAll(p, new String[] { "gtca", "botania" }, NO_FLUIDS, "botania:mana_powder", "gtca:thaumium_dust"));
        MIXER_RECIPES.recipeBuilder("gtapexadditions:gtca/mytryl_dust")
                .inputItems(S[0]).inputItems(S[1]).inputItems(dust, GTMaterials.Titanium).circuitMeta(3)
                .outputItems(S[2], 3).duration(300).EUt(VA[EV])
                .save(with(p, "gtca", "gtca:thaumium_dust", "gtca:vinteum_dust", "gtca:mytryl_dust"));
        MACERATOR_RECIPES.recipeBuilder("gtapexadditions:gtca/bedrockium_dust")
                .inputItems(S[0]).outputItems(S[1]).duration(400).EUt(VA[HV])
                .save(withAll(p, new String[] { "gtca", "extrautilitiesreborn" }, NO_FLUIDS,
                        "extrautilitiesreborn:bedrockium_ingot", "gtca:bedrockium_dust"));
    }

    /**
     * Fluids and dusts that other recipes ask for but nothing makes: GTCA's ender fluid (our Deep Earth Reactor Fuel),
     * GTCA calcium fluoride (GTNA's liquid rubidium, tellurium and curium are in GTAAFusion), and GregTech chemicals that
     * have no source in this pack (their ores have no vein): calcium carbonate, potassium sulfate, perlite, technetium.
     */
    private static void unsourcedChemicals(Consumer<FinishedRecipe> p) {
        EXTRACTOR_RECIPES.recipeBuilder("gtapexadditions:gtca/ender_fluid")
                .inputItems(Items.ENDER_PEARL).outputFluids(new net.minecraftforge.fluids.FluidStack(net.minecraft.world.level.material.Fluids.LAVA, 250))
                .duration(100).EUt(VA[HV])
                .save(withAll(p, new String[] { "gtca" }, new String[] { "gtca:ender_fluid" }));
        CHEMICAL_RECIPES.recipeBuilder("gtapexadditions:gtca/calcium_fluoride")
                .inputItems(dust, GTMaterials.Calcium).inputFluids(GTMaterials.Fluorine.getFluid(2000)).circuitMeta(2)
                .outputItems(S[0], 3).duration(120).EUt(VA[MV])
                .save(with(p, "gtca", "gtca:calcium_fluoride_dust"));
        CHEMICAL_RECIPES.recipeBuilder("gtapexadditions:missing/calcium_carbonate")
                .inputItems(dust, GTMaterials.Quicklime, 2).inputFluids(GTMaterials.CarbonDioxide.getFluid(1000)).circuitMeta(5)
                .outputItems(dust, GTMaterials.CalciumCarbonate, 5).duration(100).EUt(VA[LV]).save(p);
        CHEMICAL_RECIPES.recipeBuilder("gtapexadditions:missing/potassium_sulfate")
                .inputItems(dust, GTMaterials.RockSalt, 4).inputFluids(GTMaterials.SulfuricAcid.getFluid(1000)).circuitMeta(7)
                .outputItems(dust, GTMaterials.PotassiumSulfate, 7).outputFluids(GTMaterials.HydrochloricAcid.getFluid(2000))
                .duration(160).EUt(VA[LV]).save(p);
        AUTOCLAVE_RECIPES.recipeBuilder("gtapexadditions:missing/perlite")
                .inputItems(dust, GTMaterials.Obsidian).inputFluids(GTMaterials.Water.getFluid(250))
                .outputItems(dust, GTMaterials.Perlite).duration(200).EUt(VA[LV]).save(p);
        // technetium has no dust in GregTech itself; another mod in the pack adds it
        if (has(dust, GTMaterials.Technetium)) CHEMICAL_RECIPES.recipeBuilder("gtapexadditions:missing/technetium")
                .inputItems(dust, GTMaterials.Molybdenum).inputFluids(GTMaterials.Deuterium.getFluid(250)).circuitMeta(9)
                .outputItems(dust, GTMaterials.Technetium).duration(400).EUt(VA[IV]).save(p);
    }

    /**
     * Multiblock controllers that have recipes but no recipe of their own (GTCA's controller recipes do not load with
     * its empty config; Extended Features leaves the Expanded Assembly Line's to the pack). Priced at the tier their
     * recipes start.
     */
    private static void uncraftableControllers(Consumer<FinishedRecipe> p) {
        var hull = com.gregtechceu.gtceu.common.data.GTMachines.HULL;
        ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:gtca/green_house")
                .inputItems(hull[MV].asStack()).inputItems(plate, GTMaterials.Aluminium, 4).inputItems(cableGtSingle, GTMaterials.Cupronickel, 4)
                .inputItems(new net.minecraft.world.item.ItemStack(Items.GLASS, 4)).inputItems(CustomTags.MV_CIRCUITS, 2)
                .outputItems(S[0]).duration(400).EUt(VA[MV])
                .save(with(p, "gtca", "gtca:green_house"));
        ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:gtna/cold_ice_freezer")
                .inputItems(hull[MV].asStack()).inputItems(GTItems.ELECTRIC_PUMP_MV, 2).inputItems(plate, GTMaterials.Aluminium, 4)
                .inputItems(new net.minecraft.world.item.ItemStack(Items.BLUE_ICE, 4)).inputItems(CustomTags.MV_CIRCUITS, 2)
                .outputItems(S[0]).duration(400).EUt(VA[MV])
                .save(with(p, "gtna", "gtna:cold_ice_freezer"));
        ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:gtna/leap_forward_one_blast_furnace")
                .inputItems(com.gregtechceu.gtceu.common.data.machines.GTMultiMachines.PRIMITIVE_BLAST_FURNACE.asStack())
                .inputItems(plate, GTMaterials.Steel, 4).inputItems(CustomTags.LV_CIRCUITS)
                .outputItems(S[0]).duration(200).EUt(VA[LV])
                .save(with(p, "gtna", "gtna:leap_forward_one_blast_furnace"));
        ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:gtca/isamill")
                .inputItems(hull[IV].asStack()).inputItems(GTItems.ELECTRIC_MOTOR_IV, 4).inputItems(gear, GTMaterials.TungstenSteel, 4)
                .inputItems(CustomTags.IV_CIRCUITS, 2)
                .outputItems(S[0]).duration(600).EUt(VA[EV])
                .save(with(p, "gtca", "gtca:isamill"));
        ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:gtca/flotation_cell_regulator")
                .inputItems(hull[IV].asStack()).inputItems(GTItems.ELECTRIC_PUMP_IV, 4).inputItems(plate, GTMaterials.StainlessSteel, 8)
                .inputItems(CustomTags.IV_CIRCUITS, 2)
                .outputItems(S[0]).duration(600).EUt(VA[EV])
                .save(with(p, "gtca", "gtca:flotation_cell_regulator"));
        ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:gtca/nano_forge")
                .inputItems(hull[LuV].asStack()).inputItems(GTItems.FIELD_GENERATOR_LuV, 2).inputItems(plate, GTMaterials.HSSS, 8)
                .inputItems(CustomTags.LuV_CIRCUITS, 4)
                .outputItems(S[0]).duration(800).EUt(VA[IV])
                .save(with(p, "gtca", "gtca:nano_forge"));
        ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:extendedfeatures/expanded_assembly_line")
                .inputItems(com.gregtechceu.gtceu.common.data.machines.GTMultiMachines.ASSEMBLY_LINE.asStack())
                .inputItems(GTItems.ROBOT_ARM_ZPM, 4).inputItems(GTItems.CONVEYOR_MODULE_ZPM, 4).inputItems(CustomTags.ZPM_CIRCUITS, 4)
                .outputItems(S[0]).duration(1200).EUt(VA[ZPM])
                .save(with(p, "extendedfeatures", "extendedfeatures:expanded_assembly_line"));
    }

    /** Ad Astra's desh / ostrum / calorite plates (its compressor recipes are gone): GregTech bender and forge hammer */
    private static void adAstraPlates(Consumer<FinishedRecipe> p) {
        Object[][] metals = { { "desh", EV }, { "ostrum", IV }, { "calorite", LuV } };
        for (Object[] m : metals) {
            String n = (String) m[0];
            int t = (Integer) m[1];
            BENDER_RECIPES.recipeBuilder("gtapexadditions:ad_astra/" + n + "_plate")
                    .inputItems(S[0]).circuitMeta(1).outputItems(S[1]).duration(200).EUt(VA[t - 1])
                    .save(with(p, "ad_astra", "ad_astra:" + n + "_ingot", "ad_astra:" + n + "_plate"));
            FORGE_HAMMER_RECIPES.recipeBuilder("gtapexadditions:ad_astra/" + n + "_plate_hammer")
                    .inputItems(S[0], 3).outputItems(S[1], 2).duration(200).EUt(VA[t - 1])
                    .save(with(p, "ad_astra", "ad_astra:" + n + "_ingot", "ad_astra:" + n + "_plate"));
        }
    }

    /** GTNA's Magmatter and Magnetohydrodynamically Constrained Star Matter only exist as fluids: solidify them */
    private static void gtnaIngots(Consumer<FinishedRecipe> p) {
        var mm = com.gregtechceu.gtceu.api.GTCEuAPI.materialManager;
        Object[][] mats = { { "gtna:magmatter", UXV }, { "gtna:magnetohydrodynamically_constrained_star_matter", UIV } };
        for (Object[] o : mats) {
            Material m = mm.getMaterial((String) o[0]);
            if (m == null || !m.hasFluid() || !has(ingot, m)) continue;
            int t = (Integer) o[1];
            String n = m.getName();
            FLUID_SOLIDFICATION_RECIPES.recipeBuilder("gtapexadditions:gtna/solidify_" + n + "_ingot")
                    .notConsumable(GTItems.SHAPE_MOLD_INGOT).inputFluids(m.getFluid(L)).outputItems(ingot, m)
                    .duration(400).EUt(VA[t]).save(p);
            if (has(block, m)) FLUID_SOLIDFICATION_RECIPES.recipeBuilder("gtapexadditions:gtna/solidify_" + n + "_block")
                    .notConsumable(GTItems.SHAPE_MOLD_BLOCK).inputFluids(m.getFluid(L * 9)).outputItems(block, m)
                    .duration(1800).EUt(VA[t]).save(p);
        }
    }

    // ---------------- GTCA wafers: europium boule -> NPIC -> PPIC -> pico wafer ----------------
    private static void gtcaWafers(Consumer<FinishedRecipe> p) {
        BLAST_RECIPES.recipeBuilder("gtapexadditions:gtca/europium_boule")
                .inputItems(dust, GTMaterials.Silicon, 64).inputItems(dust, GTMaterials.Europium, 8)
                .inputItems(dust, GTMaterials.GalliumArsenide, 4).inputFluids(GTMaterials.Argon.getFluid(8000))
                .outputItems(S[0]).blastFurnaceTemp(7200).duration(9000).EUt(VA[UV])
                .save(with(p, "gtca", "gtca:europium_doped_monocrystalyne_silicon_boule"));
        CUTTER_RECIPES.recipeBuilder("gtapexadditions:gtca/europium_waffle")
                .inputItems(S[0]).inputFluids(GTMaterials.Lubricant.getFluid(500)).outputItems(S[1], 64)
                .cleanroom(CleanroomType.CLEANROOM).duration(1600).EUt(VA[UV])
                .save(with(p, "gtca", "gtca:europium_doped_monocrystalyne_silicon_boule", "gtca:europium_waffle"));
        LASER_ENGRAVER_RECIPES.recipeBuilder("gtapexadditions:gtca/npic_wafer")
                .inputItems(S[0]).notConsumable(lens, MarkerMaterials.Color.Red).outputItems(S[1])
                .cleanroom(CleanroomType.CLEANROOM).duration(600).EUt(VA[UHV])
                .save(with(p, "gtca", "gtca:europium_waffle", "gtca:npic_wafer"));
        CUTTER_RECIPES.recipeBuilder("gtapexadditions:gtca/nano_power_ic")
                .inputItems(S[0]).inputFluids(GTMaterials.Lubricant.getFluid(100)).outputItems(S[1], 2)
                .cleanroom(CleanroomType.CLEANROOM).duration(900).EUt(VA[UHV])
                .save(with(p, "gtca", "gtca:npic_wafer", "gtca:nano_power_ic"));
        LASER_ENGRAVER_RECIPES.recipeBuilder("gtapexadditions:gtca/ppic_wafer")
                .inputItems(S[0]).notConsumable(lens, MarkerMaterials.Color.Purple).outputItems(S[1])
                .cleanroom(CleanroomType.CLEANROOM).duration(600).EUt(VA[UEV])
                .save(with(p, "gtca", "gtca:npic_wafer", "gtca:ppic_wafer"));
        CUTTER_RECIPES.recipeBuilder("gtapexadditions:gtca/piko_wafer_ic")
                .inputItems(S[0]).inputFluids(GTMaterials.Lubricant.getFluid(100)).outputItems(S[1], 2)
                .cleanroom(CleanroomType.CLEANROOM).duration(900).EUt(VA[UEV])
                .save(with(p, "gtca", "gtca:ppic_wafer", "gtca:piko_wafer_ic"));
    }

    // ---------------- GTCA optical line ----------------
    private static void gtcaOptical(Consumer<FinishedRecipe> p) {
        var sterile = CleanroomType.STERILE_CLEANROOM;
        BLAST_RECIPES.recipeBuilder("gtapexadditions:gtca/optical_boule")
                .inputItems(dust, GTMaterials.Silicon, 64).inputItems(dust, GTMaterials.Europium, 16)
                .inputItems(dust, GTMaterials.Rubidium, 8).inputFluids(GTMaterials.Radon.getFluid(8000))
                .outputItems(S[0]).blastFurnaceTemp(9900).duration(12000).EUt(VA[UHV])
                .save(with(p, "gtca", "gtca:opticaly_enriched_monocrystalyne_silicon_boule"));
        CUTTER_RECIPES.recipeBuilder("gtapexadditions:gtca/photonically_prepared_wafer")
                .inputItems(S[0]).inputFluids(GTMaterials.Lubricant.getFluid(500)).outputItems(S[1], 32)
                .cleanroom(sterile).duration(1600).EUt(VA[UHV])
                .save(with(p, "gtca", "gtca:opticaly_enriched_monocrystalyne_silicon_boule", "gtca:photonically_prepared_wafer"));
        LASER_ENGRAVER_RECIPES.recipeBuilder("gtapexadditions:gtca/raw_exposed_optical_chip")
                .inputItems(S[0]).notConsumable(lens, MarkerMaterials.Color.White).outputItems(S[1])
                .cleanroom(sterile).duration(900).EUt(VA[UEV])
                .save(with(p, "gtca", "gtca:photonically_prepared_wafer", "gtca:raw_exposed_optical_chip"));
        LASER_ENGRAVER_RECIPES.recipeBuilder("gtapexadditions:gtca/accurate_optical_ram")
                .inputItems(S[0]).notConsumable(lens, MarkerMaterials.Color.Cyan).outputItems(S[1], 8)
                .cleanroom(sterile).duration(900).EUt(VA[UEV])
                .save(with(p, "gtca", "gtca:photonically_prepared_wafer", "gtca:accurate_optical_ram"));
        Material housingFoil = pick(foil, GTMaterials.Tritanium, GTMaterials.Neutronium);
        ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:gtca/optical_cpu_containment_housing")
                .inputItems(plate, GTMaterials.Neutronium, 2).inputItems(foil, housingFoil, 8)
                .inputFluids(GTMaterials.Polybenzimidazole.getFluid(L * 2)).outputItems(S[0])
                .cleanroom(sterile).duration(400).EUt(VA[UHV])
                .save(with(p, "gtca", "gtca:optical_cpu_containment_housing"));
        ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:gtca/optically_perfect_cpu")
                .inputItems(S[0]).inputItems(S[1]).inputFluids(GTMaterials.Polybenzimidazole.getFluid(L))
                .outputItems(S[2]).cleanroom(sterile).duration(400).EUt(VA[UEV])
                .save(with(p, "gtca", "gtca:raw_exposed_optical_chip", "gtca:optical_cpu_containment_housing", "gtca:optically_perfect_cpu"));
        CHEMICAL_RECIPES.recipeBuilder("gtapexadditions:gtca/optical_circuit_board")
                .inputItems(GTItems.WETWARE_CIRCUIT_BOARD.asStack()).inputItems(foil, GTMaterials.Neutronium, 4)
                .inputFluids(GTMaterials.Radon.getFluid(1000)).outputItems(S[0])
                .cleanroom(sterile).duration(600).EUt(VA[UEV])
                .save(with(p, "gtca", "gtca:optical_circuit_board"));
        // optical SMDs: GTCEu's advanced SMD recipes one step up (16 per craft)
        Material wire = pick(wireFine, GTMaterials.Trinium, GTMaterials.NaquadahAlloy, GTMaterials.Europium);
        Material nFoil = pick(foil, GTMaterials.Neutronium, GTMaterials.Tritanium);
        Material nRing = pick(ring, GTMaterials.Neutronium, GTMaterials.Tritanium, GTMaterials.NaquadahAlloy);
        smd(p, "optical_smd_transistor", b -> b.inputItems(foil, nFoil, 1).inputItems(wireFine, wire, 8));
        smd(p, "optical_smd_resistor", b -> b.inputItems(dust, GTMaterials.Naquadria, 1).inputItems(wireFine, wire, 4));
        smd(p, "optical_smd_capacitor", b -> b.inputItems(foil, GTMaterials.Polybenzimidazole, 2).inputItems(foil, nFoil, 1));
        smd(p, "optical_smd_diode", b -> b.inputItems(dust, GTMaterials.IndiumGalliumPhosphide, 2).inputItems(wireFine, wire, 16));
        smd(p, "optical_smd_inductor", b -> b.inputItems(ring, nRing, 1).inputItems(wireFine, wire, 4));
        ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:gtca/nanotube_spool")
                .inputItems(foil, GTMaterials.Graphene, 16).inputItems(rod, GTMaterials.Neutronium, 2)
                .inputFluids(GTMaterials.Polybenzimidazole.getFluid(L)).outputItems(S[0])
                .cleanroom(CleanroomType.CLEANROOM).duration(800).EUt(VA[UHV])
                .save(with(p, "gtca", "gtca:nanotube_spool"));
    }

    private static void smd(Consumer<FinishedRecipe> p, String id,
                            java.util.function.UnaryOperator<com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder> parts) {
        parts.apply(ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:gtca/" + id))
                .inputFluids(GTMaterials.Polybenzimidazole.getFluid(L * 2)).outputItems(S[0], 16)
                .cleanroom(CleanroomType.STERILE_CLEANROOM).duration(160).EUt(VA[UEV])
                .save(with(p, "gtca", "gtca:" + id));
    }

    // ---------------- GTNH optical circuits (UV / UHV / UEV / UIV), tagged in data/gtceu/tags/items/circuits ----------------
    private static void opticalCircuits(Consumer<FinishedRecipe> p) {
        var sterile = CleanroomType.STERILE_CLEANROOM;
        Material wire = pick(wireFine, GTMaterials.Trinium, GTMaterials.NaquadahAlloy, GTMaterials.Europium);
        String[] ids = { "gtca:optical_circuit_board", "gtca:optically_perfect_cpu", "gtca:optical_smd_transistor",
                "gtca:optical_smd_resistor", "gtca:optical_smd_capacitor", "gtca:optical_smd_inductor",
                "gtca:accurate_optical_ram", "gtca:optical_smd_diode", "gtca:optical_processor", "gtca:optical_assembly" };
        var q = with(p, "gtca", ids);
        CIRCUIT_ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:gtca/optical_processor")
                .inputItems(S[0]).inputItems(S[1]).inputItems(S[2], 4).inputItems(S[3], 4).inputItems(S[4], 4)
                .inputItems(wireFine, wire, 8).inputFluids(GTMaterials.SolderingAlloy.getFluid(L / 2))
                .outputItems(S[8], 2).cleanroom(sterile).duration(200).EUt(VA[UHV]).save(q);
        CIRCUIT_ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:gtca/optical_assembly")
                .inputItems(S[0]).inputItems(S[8], 2).inputItems(S[5], 6).inputItems(S[4], 8).inputItems(S[6], 16)
                .inputItems(wireFine, wire, 16).inputFluids(GTMaterials.SolderingAlloy.getFluid(L))
                .outputItems(S[9]).cleanroom(sterile).duration(400).EUt(VA[UHV]).save(q);
        var r = with(p, "gtca", "gtca:optical_circuit_board", "gtca:optical_assembly", "gtca:optical_smd_diode",
                "gtca:accurate_optical_ram", "gtca:optical_supercomputer", "gtca:optical_smd_inductor",
                "gtca:optical_smd_capacitor", "gtca:optical_smd_transistor", "gtca:optical_smd_resistor", "gtca:optical_mainframe");
        CIRCUIT_ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:gtca/optical_supercomputer")
                .inputItems(S[0], 2).inputItems(S[1], 2).inputItems(S[2], 8).inputItems(S[3], 16)
                .inputItems(wireFine, wire, 24).inputFluids(GTMaterials.SolderingAlloy.getFluid(L * 2))
                .outputItems(S[4]).cleanroom(sterile).duration(600).EUt(VA[UEV]).save(r);
        ASSEMBLY_LINE_RECIPES.recipeBuilder("gtapexadditions:gtca/optical_mainframe")
                .inputItems(frameGt, GTMaterials.Neutronium, 2).inputItems(S[4], 2).inputItems(S[5], 32).inputItems(S[6], 32)
                .inputItems(S[7], 32).inputItems(S[8], 32).inputItems(S[2], 32).inputItems(S[3], 32)
                .inputItems(wireGtSingle, GTMaterials.Europium, 16)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(L * 20)).inputFluids(GTMaterials.Polybenzimidazole.getFluid(L * 8))
                .outputItems(S[9]).duration(2400).EUt(VA[UEV]).save(r);
    }

    // ---------------- GTMThings wireless covers, UHV-OpV ----------------
    private static void wirelessCovers(Consumer<FinishedRecipe> p) {
        var mm = com.gregtechceu.gtceu.api.GTCEuAPI.materialManager;
        String[] names = { "uhv", "uev", "uiv", "uxv", "opv" };
        int[] tiers = { UHV, UEV, UIV, UXV, OpV };
        // GTNA's Spacetime / Universium plates have no recipe, so the top two use Transcendent Metal
        Material[] plates = { GTMaterials.Neutronium, mm.getMaterial("gtna:infinity"), mm.getMaterial("gtna:transcendent_metal"),
                mm.getMaterial("gtna:transcendent_metal"), mm.getMaterial("gtna:transcendent_metal") };
        var sensors = new com.tterrag.registrate.util.entry.ItemEntry[] { GTItems.SENSOR_UHV, GTItems.SENSOR_UEV, GTItems.SENSOR_UIV,
                GTItems.SENSOR_UXV, GTItems.SENSOR_OpV };
        var emitters = new com.tterrag.registrate.util.entry.ItemEntry[] { GTItems.EMITTER_UHV, GTItems.EMITTER_UEV, GTItems.EMITTER_UIV,
                GTItems.EMITTER_UXV, GTItems.EMITTER_OpV };
        var circuits = new net.minecraft.tags.TagKey[] { CustomTags.UHV_CIRCUITS, CustomTags.UEV_CIRCUITS, CustomTags.UIV_CIRCUITS,
                CustomTags.UXV_CIRCUITS, CustomTags.OpV_CIRCUITS };
        for (int i = 0; i < names.length; i++) {
            String n = names[i];
            Material plateMat = plates[i] != null && has(plate, plates[i]) ? plates[i] : GTMaterials.Neutronium;
            String cover = "gtmthings:" + n + "_wireless_energy_receive_cover";
            String cover4 = "gtmthings:" + n + "_4a_wireless_energy_receive_cover";
            ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:gtmthings/wireless_energy_receive_cover_" + n)
                    .inputItems(sensors[i].asStack()).inputItems(emitters[i].asStack()).inputItems(plate, GTMaterials.EnderPearl, 4)
                    .inputItems((net.minecraft.tags.TagKey<Item>) circuits[i], 2).inputItems(GTItems.VOLTAGE_COIL_UV.asStack(2))
                    .inputItems(GTItems.ULTRA_HIGH_POWER_INTEGRATED_CIRCUIT.asStack(4))
                    .inputItems(cableGtSingle, GTMaterials.Europium, 2).inputItems(plate, plateMat, 4)
                    .inputFluids(GTMaterials.SolderingAlloy.getFluid(L * 2)).outputItems(S[0])
                    .duration(200).EUt(VA[tiers[i]]).save(with(p, "gtmthings", cover));
            ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:gtmthings/wireless_energy_receive_cover_" + n + "_4a")
                    .inputItems(S[0], 2).inputItems(GTItems.ADVANCED_SMD_INDUCTOR.asStack(64))
                    .inputItems(cableGtQuadruple, GTMaterials.Europium, 4).inputItems(GTItems.VOLTAGE_COIL_UV.asStack(4))
                    .inputItems(plateDouble, plateMat, 2).inputFluids(GTMaterials.SolderingAlloy.getFluid(L * 2))
                    .outputItems(S[1]).duration(200).EUt(VA[tiers[i]]).save(with(p, "gtmthings", cover, cover4));
        }
    }

    /**
     * GTCEu registers UEV-OpV Quantum Chests and Tanks and UEV-MAX 4x / 9x fluid hatches when high tiers are on, but only
     * gives them recipes up to UHV (found by the quest audit: nothing could make them, and GTMThings' huge buses need the
     * chests). Same shape as the UHV recipes, one tier up each.
     */
    private static void highTierStorage(Consumer<FinishedRecipe> p) {
        String[] n = { "uev", "uiv", "uxv", "opv", "max" };
        for (int i = 0; i < n.length; i++) {
            int tier = UEV + i;
            Item hull = gt(n[i] + "_machine_hull");
            Item fieldGen = gt(VN[tier - 2].toLowerCase() + "_field_generator");
            Item pump = gt(VN[tier - 1].toLowerCase() + "_electric_pump");
            Item chest = gt(n[i] + "_quantum_chest"), tank = gt(n[i] + "_quantum_tank");
            if (chest != Items.AIR && hull != Items.AIR && fieldGen != Items.AIR)
                ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:" + n[i] + "_quantum_chest")
                        .inputItems(hull).inputItems(CustomTags.CIRCUITS_ARRAY[tier], 4)
                        .inputItems(plate, GTMaterials.Neutronium, 3).inputItems(fieldGen)
                        .circuitMeta(1).outputItems(chest)
                        .duration(400).EUt(VA[tier - 1]).save(p);
            if (tank != Items.AIR && hull != Items.AIR && fieldGen != Items.AIR && pump != Items.AIR)
                ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:" + n[i] + "_quantum_tank")
                        .inputItems(hull).inputItems(CustomTags.CIRCUITS_ARRAY[tier], 4)
                        .inputItems(plate, GTMaterials.Neutronium, 2).inputItems(fieldGen).inputItems(pump)
                        .circuitMeta(2).outputItems(tank)
                        .duration(400).EUt(VA[tier - 1]).save(p);
            for (String io : new String[] { "input", "output" }) {
                Item base = gt(n[i] + "_" + io + "_hatch");
                Item x4 = gt(n[i] + "_" + io + "_hatch_4x"), x9 = gt(n[i] + "_" + io + "_hatch_9x");
                if (base == Items.AIR) continue;
                if (x4 != Items.AIR)
                    ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:" + n[i] + "_" + io + "_hatch_4x")
                            .inputItems(base).inputItems(pipeQuadrupleFluid, GTMaterials.Neutronium)
                            .circuitMeta(4).outputItems(x4)
                            .duration(200).EUt(VA[tier - 1]).save(p);
                if (x9 != Items.AIR)
                    ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:" + n[i] + "_" + io + "_hatch_9x")
                            .inputItems(base).inputItems(pipeNonupleFluid, GTMaterials.Neutronium)
                            .circuitMeta(9).outputItems(x9)
                            .duration(200).EUt(VA[tier - 1]).save(p);
            }
        }
    }

    private static Item gt(String path) {
        return net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("gtceu", path));
    }
}
