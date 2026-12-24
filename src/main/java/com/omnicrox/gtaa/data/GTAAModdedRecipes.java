package com.omnicrox.gtaa.data;

import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;
import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.common.compat.forestry.ForestryPorts;
import com.omnicrox.gtaa.common.data.GTAAMaterials;
import com.omnicrox.gtaa.common.data.GTAAModdedMachines;
import com.omnicrox.gtaa.common.data.GTAAModdedTypes;
import com.omnicrox.gtaa.common.data.GTAAPortsC3Parts;
import com.omnicrox.gtaa.common.machine.multiblock.gtnl.AlfheimTeleportationArrayMachine;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.function.Consumer;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

/**
 * Staballoy, and the multiblocks of {@link GTAAModdedMachines} with what they run. Every part of a multiblock can be made
 * here: where the original needs Thaumcraft, Blood Arsenal or Gendustry (none of them on 1.20), the recipe is GTAA's own, from
 * the other mod's items at a tier that fits the machine.
 */
public final class GTAAModdedRecipes {

    private GTAAModdedRecipes() {}

    private static final int SEC = 20;

    public static void init(Consumer<FinishedRecipe> provider) {
        staballoy(provider);
        if (ModList.get().isLoaded("botania")) elvenWorkshop(provider);
        if (ModList.get().isLoaded("bloodmagic")) bloodSoulSacrificialArray(provider);
        if (ModList.get().isLoaded("forestry")) megaApiary(provider);
    }

    private static ResourceLocation id(String path) {
        return GTAA.id(path);
    }

    private static ItemStack mod(String id, int count) {
        Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
        if (item == null || item == Items.AIR) throw new IllegalStateException("GTAA: no item " + id);
        return new ItemStack(item, count);
    }

    /** GT++ RecipeGenDustGeneration / RecipeGenBlastSmelter */
    private static void staballoy(Consumer<FinishedRecipe> provider) {
        MIXER_RECIPES.recipeBuilder(id("staballoy_dust")).circuitMeta(12)
                .inputItems(dust, GTMaterials.Uranium238, 9).inputItems(dust, GTMaterials.Titanium)
                .outputItems(dust, GTAAMaterials.STABALLOY, 10).duration(286).EUt(480).save(provider);
        com.gregtechceu.gtceu.common.data.GCYMRecipeTypes.ALLOY_BLAST_RECIPES.recipeBuilder(id("staballoy_from_parts")).circuitMeta(2)
                .inputItems(dust, GTMaterials.Uranium238, 9).inputItems(dust, GTMaterials.Titanium)
                .outputFluids(GTAAMaterials.STABALLOY.getFluid(1440)).blastFurnaceTemp(3723).duration(600).EUt(480).save(provider);
    }

    // ---------------- Elven Workshop (Botania) ----------------

    private static void elvenWorkshop(Consumer<FinishedRecipe> provider) {
        // Twist: a Thaumcraft infusion of the terra plate, 2 EV field generators, 2 IV machine casings, steeleaf and 2 life aggregators
        ASSEMBLER_RECIPES.recipeBuilder(id("elven_workshop"))
                .inputItems(mod("botania:terra_plate", 1)).inputItems(GTItems.FIELD_GENERATOR_EV.asStack(2))
                .inputItems(GTBlocks.MACHINE_CASING_IV.asStack(2)).inputItems(mod("botania:spawner_mover", 2))
                .inputItems(mod("botania:mana_pylon", 4)).inputItems(CustomTags.IV_CIRCUITS, 2)
                .outputItems(GTAAModdedMachines.ELVEN_WORKSHOP.asStack()).duration(60 * SEC).EUt(VA[EV]).save(provider);

        // Twist ElvenWorkshopRecipePool; the mana is Botania's own for the same infusion
        infuse(provider, "manasteel_ingot", 3000, SEC, LV, Items.IRON_INGOT);
        infuse(provider, "manasteel_block", 27000, 9 * SEC, LV, Items.IRON_BLOCK);
        infuse(provider, "mana_diamond", 10000, SEC, LV, Items.DIAMOND);
        infuse(provider, "mana_diamond_block", 90000, 9 * SEC, LV, Items.DIAMOND_BLOCK);
        infuse(provider, "quartz_mana", 250, SEC, LV, Items.QUARTZ);
        infuse(provider, "mana_glass", 150, SEC, LV, Items.GLASS);
        infuse(provider, "mana_string", 1250, SEC, LV, Items.STRING);
        infuse(provider, "mana_pearl", 6000, SEC, LV, Items.ENDER_PEARL);
        infuse(provider, "mana_powder", 500, SEC, LV, Items.GLOWSTONE_DUST);
        run(GTAAModdedTypes.MANA_INFUSER, "mana_infuser/terrasteel_ingot", 500_000).circuitMeta(1)
                .inputItems(mod("botania:manasteel_ingot", 1)).inputItems(mod("botania:mana_diamond", 1)).inputItems(mod("botania:mana_pearl", 1))
                .outputItems(mod("botania:terrasteel_ingot", 1)).duration(SEC).EUt(VA[HV]).save(provider);
        // the pure daisy's work
        run(GTAAModdedTypes.MANA_INFUSER, "mana_infuser/livingwood_log", 0).circuitMeta(1).inputItems(ItemTags.LOGS, 16)
                .outputItems(mod("botania:livingwood_log", 16)).duration(30 * SEC).EUt(VA[HV]).save(provider);
        run(GTAAModdedTypes.MANA_INFUSER, "mana_infuser/livingrock", 0).circuitMeta(1).inputItems(new ItemStack(Items.STONE, 16))
                .outputItems(mod("botania:livingrock", 16)).duration(30 * SEC).EUt(VA[HV]).save(provider);
        run(GTAAModdedTypes.MANA_INFUSER, "mana_infuser/ender_air_bottle", 0).circuitMeta(1)
                .inputItems(new ItemStack(Items.END_STONE, 16)).inputItems(new ItemStack(Items.GLASS_BOTTLE, 16))
                .outputItems(new ItemStack(Items.COBBLED_DEEPSLATE, 16)).outputItems(mod("botania:ender_air_bottle", 16))
                .duration(30 * SEC).EUt(VA[HV]).save(provider);

        // Twist RuneEngraverRecipePool. Infused shards are Thaumcraft's: the elements take what Botania's altar takes for them
        element(provider, "water", Items.SUGAR_CANE);
        element(provider, "fire", Items.NETHER_BRICK);
        element(provider, "earth", Items.COAL_BLOCK);
        element(provider, "air", Items.FEATHER);
        // GregTech has no jasper: garnet
        season(provider, "spring", "water", "fire", GTMaterials.Olivine);
        season(provider, "summer", "earth", "air", GTMaterials.GarnetRed);
        season(provider, "autumn", "fire", "air", GTMaterials.Topaz);
        season(provider, "winter", "water", "earth", GTMaterials.Amethyst);
        // Twist: also 4 thaumium plates
        run(GTAAModdedTypes.RUNE_ENGRAVER, "rune_engraver/mana", 30000)
                .inputItems(plate, GTMaterials.SterlingSilver, 4).inputItems(mod("botania:manasteel_ingot", 4))
                .inputItems(mod("botania:mana_pearl", 4)).inputItems(mod("botania:livingrock", 4))
                .outputItems(mod("botania:rune_mana", 6)).duration(20 * SEC).EUt(VA[EV]).save(provider);
        sin(provider, "lust", "air", "summer");
        sin(provider, "gluttony", "fire", "winter");
        sin(provider, "greed", "water", "spring");
        sin(provider, "sloth", "air", "autumn");
        sin(provider, "wrath", "earth", "winter");
        sin(provider, "envy", "water", "winter");
        sin(provider, "pride", "fire", "summer");
    }

    private static GTRecipeBuilder run(GTRecipeType type, String name, long mana) {
        GTRecipeBuilder b = type.recipeBuilder(id(name));
        return mana > 0 ? b.addData(AlfheimTeleportationArrayMachine.MANA, mana) : b;
    }

    private static void infuse(Consumer<FinishedRecipe> provider, String out, long mana, int ticks, int tier, ItemLike in) {
        run(GTAAModdedTypes.MANA_INFUSER, "mana_infuser/" + out, mana).circuitMeta(1).inputItems(new ItemStack(in))
                .outputItems(mod("botania:" + out, 1)).duration(ticks).EUt(VA[tier]).save(provider);
    }

    private static void element(Consumer<FinishedRecipe> provider, String rune, ItemLike in) {
        run(GTAAModdedTypes.RUNE_ENGRAVER, "rune_engraver/" + rune, 20000)
                .inputItems(plate, GTMaterials.StainlessSteel).inputItems(new ItemStack(in, 4))
                .inputItems(mod("botania:mana_powder", 1)).inputItems(mod("botania:livingrock", 4))
                .outputItems(mod("botania:rune_" + rune, 8)).duration(10 * SEC).EUt(VA[EV]).save(provider);
    }

    private static void season(Consumer<FinishedRecipe> provider, String rune, String one, String two,
                               com.gregtechceu.gtceu.api.data.chemical.material.Material gem) {
        run(GTAAModdedTypes.RUNE_ENGRAVER, "rune_engraver/" + rune, 15000)
                .notConsumable(mod("botania:rune_" + one, 1)).notConsumable(mod("botania:rune_" + two, 1))
                .inputItems(plate, GTMaterials.SterlingSilver).inputItems(TagPrefix.gem, gem).inputItems(mod("botania:livingrock", 4))
                .outputItems(mod("botania:rune_" + rune, 4)).duration(15 * SEC).EUt(VA[EV]).save(provider);
    }

    private static void sin(Consumer<FinishedRecipe> provider, String rune, String element, String season) {
        run(GTAAModdedTypes.RUNE_ENGRAVER, "rune_engraver/" + rune, 30000)
                .notConsumable(mod("botania:rune_" + element, 1)).notConsumable(mod("botania:rune_" + season, 1))
                .inputItems(plate, GTMaterials.Titanium, 2).inputItems(mod("botania:mana_diamond", 4)).inputItems(mod("botania:livingrock", 4))
                .outputItems(mod("botania:rune_" + rune, 3)).duration(10 * SEC).EUt(VA[IV]).save(provider);
    }

    // ---------------- Blood Soul Sacrificial Array (Blood Magic) ----------------

    private static void bloodSoulSacrificialArray(Consumer<FinishedRecipe> provider) {
        // GT++: niobium carbide, Inconel-792 and Inconel-690 (come with GTAA 0.3.0)
        ASSEMBLER_RECIPES.recipeBuilder(id("matter_fabricator_casing"))
                .inputItems(plate, GTMaterials.TungstenCarbide, 4).inputItems(rod, GTMaterials.TungstenSteel, 4)
                .inputItems(frameGt, GTMaterials.TungstenSteel)
                .outputItems(GTAAPortsC3Parts.MATTER_FABRICATOR_CASING.asStack()).duration(50).EUt(VA[EV]).save(provider);
        // GTNH makes these with Thaumcraft or Blood Arsenal, or not at all: GTAA's own recipes from Blood Magic's items
        ASSEMBLER_RECIPES.recipeBuilder(id("rune_of_quickness"))
                .inputItems(mod("bloodmagic:accelerationrune", 1)).inputItems(mod("bloodmagic:speedrune", 2))
                .inputItems(mod("bloodmagic:demonslate", 1)).inputItems(plate, GTMaterials.Naquadah, 4)
                .outputItems(GTAAPortsC3Parts.RUNE_OF_QUICKNESS.asStack()).duration(20 * SEC).EUt(VA[LuV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("crystal_cluster"))
                .inputItems(mod("bloodmagic:largebloodstonebrick", 4)).inputItems(mod("bloodmagic:defaultcrystal", 8))
                .inputItems(mod("bloodmagic:etherealslate", 1)).inputItems(Items.NETHER_STAR)
                .outputItems(GTAAPortsC3Parts.CRYSTAL_CLUSTER.asStack()).duration(20 * SEC).EUt(VA[LuV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("blood_lamp"))
                .inputItems(mod("bloodmagic:reagentbloodlight", 1)).inputItems(new ItemStack(Items.GLOWSTONE, 2))
                .inputItems(GTBlocks.CASING_TEMPERED_GLASS.asStack(2)).inputItems(rod, GTMaterials.Iron, 4)
                .outputItems(GTAAPortsC3Parts.BLOOD_LAMP.asStack(2)).duration(10 * SEC).EUt(VA[HV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("lp_materializer"))
                .inputItems(GTMachines.HULL[LuV].asStack()).inputItems(mod("bloodmagic:altar", 1)).inputItems(mod("bloodmagic:etherealslate", 4))
                .inputItems(GTItems.ELECTRIC_PUMP_LuV.asStack(2)).inputItems(CustomTags.LuV_CIRCUITS, 2)
                .outputItems(GTAAPortsC3Parts.LP_MATERIALIZER.asStack()).duration(60 * SEC).EUt(VA[LuV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("life_infuser"))
                .inputItems(GTMachines.HULL[LuV].asStack()).inputItems(mod("bloodmagic:sacrificerune", 4)).inputItems(mod("bloodmagic:demonslate", 4))
                .inputItems(GTItems.EMITTER_LuV.asStack(2)).inputItems(CustomTags.LuV_CIRCUITS, 2)
                .outputItems(GTAAPortsC3Parts.LIFE_INFUSER.asStack()).duration(60 * SEC).EUt(VA[LuV]).save(provider);

        // GTNL AssemblyLineRecipes. Its 5 superdense plates come with GTAA 0.3.0 (7 dense plates, a full stack); the awakened
        // activation crystal has no recipe in Blood Magic 1.20 (the weak one); superconductor as single wires, 64 of which fit a slot
        ASSEMBLY_LINE_RECIPES.recipeBuilder(id("blood_soul_sacrificial_array"))
                .inputItems(mod("bloodmagic:masterritualstone", 32)).inputItems(CustomTags.ZPM_CIRCUITS, 32)
                .inputItems(CustomTags.UV_CIRCUITS, 16).inputItems(frameGt, GTMaterials.Trinium, 16)
                .inputItems(wireGtSingle, GTMaterials.EnrichedNaquadahTriniumEuropiumDuranide, 64)
                .inputItems(GTItems.FIELD_GENERATOR_ZPM.asStack(16)).inputItems(plateDense, GTMaterials.Naquadah, 7)
                .inputItems(GTItems.ELECTRIC_PUMP_ZPM.asStack(32)).inputItems(GTItems.EMITTER_ZPM.asStack(32))
                .inputItems(GTAAPortsC3Parts.LP_MATERIALIZER.asStack()).inputItems(GTAAPortsC3Parts.LIFE_INFUSER.asStack())
                .inputItems(mod("bloodmagic:alchemytable", 1)).inputItems(mod("bloodmagic:activationcrystalweak", 1))
                .inputItems(mod("bloodmagic:ritualdiviner", 1))
                .inputFluids(GTAAMaterials.pw(4, 64000)).inputFluids(GTMaterials.Americium.getFluid(4608))
                .inputFluids(GTMaterials.Neutronium.getFluid(2304)).inputFluids(GTMaterials.NaquadahEnriched.getFluid(1152))
                .outputItems(GTAAModdedMachines.BLOOD_SOUL_SACRIFICIAL_ARRAY.asStack())
                .scannerResearch(r -> r.researchStack(mod("bloodmagic:altar", 1)).duration(30 * 60 * SEC).EUt(VA[ZPM]))
                .duration(120 * SEC).EUt(VA[UV]).save(provider);
    }

    // ---------------- Mega Apiary (Forestry) ----------------

    private static void megaApiary(Consumer<FinishedRecipe> provider) {
        // kubatech: a UHV assembly line with 64 Industrial Apiaries and 128 of their upgrades, which need Gendustry. Forestry's own
        // hives and jelly instead, at LuV, the first tier the machine runs at
        var honey = ForgeRegistries.FLUIDS.getValue(new ResourceLocation("forestry", "honey"));
        if (honey == null || honey == net.minecraft.world.level.material.Fluids.EMPTY) throw new IllegalStateException("GTAA: no fluid forestry:honey");
        ASSEMBLER_RECIPES.recipeBuilder(id("mega_apiary"))
                .inputItems(GTMachines.HULL[LuV].asStack(4)).inputItems(mod("forestry:apiary", 16)).inputItems(mod("forestry:alveary_plain", 16))
                .inputItems(mod("forestry:hardened_machine", 4)).inputItems(mod("forestry:royal_jelly", 64))
                .inputItems(GTItems.ROBOT_ARM_LuV.asStack(16)).inputItems(GTItems.SENSOR_LuV.asStack(4)).inputItems(CustomTags.ZPM_CIRCUITS, 4)
                .inputFluids(new FluidStack(honey, 20_000))
                .outputItems(ForestryPorts.MEGA_APIARY.asStack()).duration(5 * 60 * SEC).EUt(VA[LuV]).save(provider);
    }
}
