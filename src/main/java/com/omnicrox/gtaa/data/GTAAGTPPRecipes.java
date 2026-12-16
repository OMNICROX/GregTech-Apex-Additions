package com.omnicrox.gtaa.data;

import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gregtechceu.gtceu.data.recipe.VanillaRecipeHelper;
import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.common.data.GTAABlocks;
import com.omnicrox.gtaa.common.data.GTAAGTPPMachines;
import com.omnicrox.gtaa.common.data.GTAARecipeTypes;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.block.Blocks;

import java.util.function.Consumer;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.ASSEMBLER_RECIPES;

/**
 * Recipes of the 0.2.0 machines (GT5U / GT++ / NewHorizonsCoreMod, GT New Horizons'): Amazon Warehousing Depot, Industrial
 * Wire Factory, Industrial Maceration Stack, Zhuhai - Fishing Port with the Fish Trap and its pond recipes, the Architecture
 * Fabricator, and their casings. GT++ alloys come from whichever installed mod has them (GT: Nexus, GTCA); a recipe whose
 * part no installed mod makes is left out (logged), never made from something else.
 */
public final class GTAAGTPPRecipes {

    private GTAAGTPPRecipes() {}

    private static String id(String name) {
        return "gtapexadditions:gtpp/" + name;
    }

    /** thrown by {@link #p} when no installed mod makes the part: the recipe is skipped */
    private static final class Missing extends RuntimeException {
        Missing(String what) {
            super(what, null, false, false);
        }
    }

    /** the first registered material of these names: the given one, then GT: Nexus's, GTCA's, GregTech's */
    private static Material material(String id) {
        String path = id.contains(":") ? id.substring(id.indexOf(':') + 1) : id;
        for (String cand : new String[] { id, "gtapexadditions:" + path, "gtna:" + path, "gtca:" + path, "gtceu:" + path }) {
            Material m = GTCEuAPI.materialManager.getMaterial(cand);
            if (m != null && !m.isNull()) return m;
        }
        return null;
    }

    private static ItemStack p(TagPrefix prefix, String material, int n) {
        Material m = material(material);
        ItemStack st = m == null ? ItemStack.EMPTY : ChemicalHelper.get(prefix, m, n);
        if (st.isEmpty()) throw new Missing(prefix.name + " " + material);
        return st;
    }

    private static void add(String name, Runnable recipe) {
        try {
            recipe.run();
        } catch (Missing m) {
            GTAA.LOGGER.info("[GTAA] recipe {} left out: no installed mod makes {}", name, m.getMessage());
        }
    }

    public static void init(Consumer<FinishedRecipe> provider) {
        casings(provider);
        machines(provider);
        fishing(provider);
    }

    private static void casings(Consumer<FinishedRecipe> provider) {
        // GT5-Unofficial Item Pipe Casings: 4 medium item pipes + 4 plates + a frame, circuit 12 (LV)
        Object[][] itemPipeCasings = { { "gtceu:tin", GTAABlocks.TIN_ITEM_PIPE_CASING }, { "gtceu:brass", GTAABlocks.BRASS_ITEM_PIPE_CASING },
                { "gtceu:electrum", GTAABlocks.ELECTRUM_ITEM_PIPE_CASING }, { "gtceu:platinum", GTAABlocks.PLATINUM_ITEM_PIPE_CASING } };
        for (Object[] c : itemPipeCasings) {
            String m = (String) c[0];
            var block = (com.tterrag.registrate.util.entry.BlockEntry<?>) c[1];
            add(block.getId().getPath(), () -> ASSEMBLER_RECIPES.recipeBuilder(id(block.getId().getPath())).circuitMeta(12)
                    .inputItems(p(pipeNormalItem, m, 4)).inputItems(p(plate, m, 4)).inputItems(p(frameGt, m, 1))
                    .outputItems(new ItemStack(block.get())).duration(100).EUt(VA[LV]).save(provider));
        }
        // NewHorizonsCoreMod: Wire Factory Casing (Blue Steel)
        add("wire_factory_casing", () -> {
            VanillaRecipeHelper.addShapedRecipe(provider, id("wire_factory_casing"), GTAABlocks.WIRE_FACTORY_CASING.asStack(),
                    "PRP", "RFR", "PRP", 'P', p(plate, "gtceu:blue_steel", 1), 'R', p(rod, "gtceu:blue_steel", 1),
                    'F', p(frameGt, "gtceu:blue_steel", 1));
            ASSEMBLER_RECIPES.recipeBuilder(id("wire_factory_casing_assembler"))
                    .inputItems(p(plate, "gtceu:blue_steel", 4)).inputItems(p(rod, "gtceu:blue_steel", 4))
                    .inputItems(p(frameGt, "gtceu:blue_steel", 1))
                    .outputItems(GTAABlocks.WIRE_FACTORY_CASING.asStack()).duration(50).EUt(16).save(provider);
        });
        // NewHorizonsCoreMod: Supply Depot Casing (Hastelloy C-276 double plates, a Tungsten Carbide frame, an HV motor and conveyor)
        add("supply_depot_casing", () -> {
            VanillaRecipeHelper.addShapedRecipe(provider, id("supply_depot_casing"),
                    GTAABlocks.SUPPLY_DEPOT_CASING.asStack(), "PMP", "wFh", "PCP", 'P', p(plateDouble, "gtceu:hastelloy_c_276", 1),
                    'M', GTItems.ELECTRIC_MOTOR_HV.asStack(), 'F', p(frameGt, "gtceu:tungsten_carbide", 1),
                    'C', GTItems.CONVEYOR_MODULE_HV.asStack());
            ASSEMBLER_RECIPES.recipeBuilder(id("supply_depot_casing_assembler"))
                    .inputItems(p(frameGt, "gtceu:tungsten_carbide", 1)).inputItems(p(plateDouble, "gtceu:hastelloy_c_276", 4))
                    .inputItems(GTItems.ELECTRIC_MOTOR_HV.asStack()).inputItems(GTItems.CONVEYOR_MODULE_HV.asStack())
                    .outputItems(GTAABlocks.SUPPLY_DEPOT_CASING.asStack()).duration(50).EUt(16).save(provider);
        });
    }

    private static void machines(Consumer<FinishedRecipe> provider) {
        // GT5U MTERecipeLoader
        add("industrial_wire_factory", () -> VanillaRecipeHelper.addShapedRecipe(provider, id("industrial_wire_factory"),
                GTAAGTPPMachines.INDUSTRIAL_WIRE_FACTORY.asStack(),
                "PHP", "CMC", "PHP", 'P', p(plate, "gtceu:blue_steel", 1), 'H', GTBlocks.MACHINE_CASING_IV.asStack(),
                'C', CustomTags.IV_CIRCUITS, 'M', GTMachines.WIREMILL[IV].asStack()));
        VanillaRecipeHelper.addShapedRecipe(provider, id("industrial_packager"), GTAAGTPPMachines.INDUSTRIAL_PACKAGER.asStack(),
                "DCD", "PMP", "ODO", 'D', GTAABlocks.SUPPLY_DEPOT_CASING.asStack(), 'C', CustomTags.IV_CIRCUITS,
                'P', GTItems.ELECTRIC_PISTON_IV.asStack(), 'M', GTMachines.PACKER[IV].asStack(), 'O', GTItems.CONVEYOR_MODULE_IV.asStack());
        // GT++ RecipesMachinesMulti
        add("maceration_stack", () -> VanillaRecipeHelper.addShapedRecipe(provider, id("maceration_stack"),
                GTAAGTPPMachines.MACERATION_STACK.asStack(),
                "PMP", "MCM", "PMP", 'P', p(plate, "gtceu:titanium", 1), 'M', GTMachines.MACERATOR[EV].asStack(),
                'C', CustomTags.EV_CIRCUITS));
        // GTAA's own (V's design): the Architecture Fabricator, at the Amazon Warehousing Depot's tier
        var sawbench = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(new ResourceLocation("gtnh_arch", "sawbench"));
        if (sawbench != Items.AIR)
            ASSEMBLER_RECIPES.recipeBuilder(id("architecture_fabricator")).inputItems(GTMachines.HULL[IV].asStack())
                    .inputItems(new ItemStack(sawbench, 4))
                    .inputItems(GTAABlocks.SUPPLY_DEPOT_CASING.asStack(4)).inputItems(GTItems.CONVEYOR_MODULE_IV.asStack(2))
                    .inputItems(GTItems.ROBOT_ARM_IV.asStack(2)).inputItems(CustomTags.IV_CIRCUITS, 4).inputItems(TagPrefix.plate, GTMaterials.TungstenSteel, 8)
                    .inputFluids(GTMaterials.SolderingAlloy.getFluid(4 * 144))
                    .outputItems(GTAAGTPPMachines.ARCHITECTURE_FABRICATOR.asStack()).duration(60 * 20).EUt(VA[IV]).save(provider);
        else GTAA.LOGGER.info("[GTAA] recipe architecture_fabricator left out: RE:Architecture Craft is not installed");
    }

    /**
     * The fishing line: GT++ Fish Trap (coremod recipes: Cast Iron frame + Steel Bars), coremod Steel Bars, GT++ Aquatic Casing
     * (Watertight Steel + Eglin Steel), GT5U Zhuhai - Fishing Port (GT++ RecipesMachinesCustom.zhuhai) and its FishPondRecipes
     * (circuit 14 fish x0.85, 15 junk x1.35, 16 treasure x20; chance = loot weight x 100 x factor, pufferfish x3; vanilla
     * 1.20.1 fishing loot tables, enchantments not rolled).
     */
    private static void fishing(Consumer<FinishedRecipe> provider) {
        ASSEMBLER_RECIPES.recipeBuilder(id("steel_bars")).circuitMeta(3).inputItems(rod, GTMaterials.Steel, 3)
                .outputItems(GTAABlocks.STEEL_BARS.asStack(4)).duration(400).EUt(48).save(provider);
        VanillaRecipeHelper.addShapedRecipe(provider, id("fish_trap"), GTAABlocks.FISH_TRAP.asStack(),
                "BBB", "BFB", "BBB", 'B', GTAABlocks.STEEL_BARS.asStack(), 'F', ChemicalHelper.get(frameGt, GTMaterials.WroughtIron));
        ASSEMBLER_RECIPES.recipeBuilder(id("fish_trap_assembler")).circuitMeta(1).inputItems(frameGt, GTMaterials.WroughtIron)
                .inputItems(GTAABlocks.STEEL_BARS.asStack(6)).outputItems(GTAABlocks.FISH_TRAP.asStack()).duration(200).EUt(VA[MV] / 2)
                .save(provider);
        add("aquatic_casing", () -> {
            VanillaRecipeHelper.addShapedRecipe(provider, id("aquatic_casing"), GTAABlocks.AQUATIC_CASING.asStack(),
                    "PhP", "EFE", "PwP", 'P', p(plate, "gtceu:watertight_steel", 1), 'E', p(plate, "eglin_steel", 1),
                    'F', p(frameGt, "eglin_steel", 1));
            ASSEMBLER_RECIPES.recipeBuilder(id("aquatic_casing_assembler")).circuitMeta(1)
                    .inputItems(p(plate, "gtceu:watertight_steel", 4)).inputItems(p(plate, "eglin_steel", 2))
                    .inputItems(p(frameGt, "eglin_steel", 1)).outputItems(GTAABlocks.AQUATIC_CASING.asStack())
                    .duration(50).EUt(VA[LV] / 2).save(provider);
        });
        // GT5U BlockSheetMetal: 2 plates bent into a sheetmetal block, circuit 11
        com.gregtechceu.gtceu.common.data.GTRecipeTypes.BENDER_RECIPES.recipeBuilder(id("stainless_steel_sheetmetal")).circuitMeta(11)
                .inputItems(plate, GTMaterials.StainlessSteel, 2).outputItems(GTAABlocks.STAINLESS_STEEL_SHEETMETAL.asStack())
                .duration(10).EUt(VA[LV]).save(provider);
        add("fishing_port", () -> VanillaRecipeHelper.addShapedRecipe(provider, id("fishing_port"), GTAAGTPPMachines.FISHING_PORT.asStack(),
                "PCP", "WFW", "PCP", 'P', p(plate, "gtceu:watertight_steel", 1), 'C', CustomTags.IV_CIRCUITS,
                'W', ChemicalHelper.get(wireFine, GTMaterials.Electrum), 'F', GTAABlocks.FISH_TRAP.asStack()));

        pond(provider, 14, "fish", 0.85, new Object[][] { { Items.COD, 60 }, { Items.SALMON, 25 }, { Items.TROPICAL_FISH, 2 },
                { Items.PUFFERFISH, 13 * 3 } });
        pond(provider, 15, "junk", 1.35, new Object[][] { { Blocks.LILY_PAD.asItem(), 17 }, { Items.LEATHER_BOOTS, 10 },
                { Items.LEATHER, 10 }, { Items.BONE, 10 }, { PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.WATER), 10 },
                { Items.STRING, 5 }, { Items.FISHING_ROD, 2 }, { Items.BOWL, 10 }, { Items.STICK, 5 }, { new ItemStack(Items.INK_SAC, 10), 1 },
                { Blocks.TRIPWIRE_HOOK.asItem(), 10 }, { Items.ROTTEN_FLESH, 10 }, { Items.BAMBOO, 10 } });
        pond(provider, 16, "treasure", 20, new Object[][] { { Items.NAME_TAG, 1 }, { Items.SADDLE, 1 }, { Items.BOW, 1 },
                { Items.FISHING_ROD, 1 }, { Items.BOOK, 1 }, { Items.NAUTILUS_SHELL, 1 } });
    }

    /** GT5U FishPondRecipes.generateRecipes: every loot entry a chanced output, 10 s at LV/2 */
    private static void pond(Consumer<FinishedRecipe> provider, int circuit, String name, double factor, Object[][] loot) {
        var b = GTAARecipeTypes.FISHING_POND.recipeBuilder(id("pond_" + name)).circuitMeta(circuit).duration(200).EUt(VA[LV] / 2);
        for (Object[] e : loot) {
            ItemStack st = e[0] instanceof ItemStack s ? s : new ItemStack((net.minecraft.world.level.ItemLike) e[0]);
            b.chancedOutput(st, (int) Math.min(10000, (Integer) e[1] * 100 * factor), 0);
        }
        b.save(provider);
    }
}
