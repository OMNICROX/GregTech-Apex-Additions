package com.omnicrox.gtaa.data;

import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.omnicrox.gtaa.GTAA;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.omnicrox.gtaa.common.data.GTAABlocks;
import com.omnicrox.gtaa.common.data.GTAAControlUnit;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraftforge.common.Tags;

import java.util.function.Consumer;

import static com.gregtechceu.gtceu.api.GTValues.LV;
import static com.gregtechceu.gtceu.api.GTValues.IV;
import static com.gregtechceu.gtceu.api.GTValues.VA;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.dust;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.plate;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.ASSEMBLER_RECIPES;

/** Machine status blocks (GTAA's own): the Overview Screen and the Machine Control Unit. */
public final class GTAAStatusRecipes {

    private GTAAStatusRecipes() {}

    public static void init(Consumer<FinishedRecipe> provider) {
        // LV assembler: 2 steel plates, an LV circuit, 4 glass panes, redstone -> 2 Overview Screens
        ASSEMBLER_RECIPES.recipeBuilder(GTAA.id("status/machine_overview_screen"))
                .inputItems(plate, GTMaterials.Steel, 2).inputItems(CustomTags.LV_CIRCUITS)
                .inputItems(Tags.Items.GLASS_PANES, 4).inputItems(dust, GTMaterials.Redstone)
                .outputItems(GTAABlocks.OVERVIEW_SCREEN.asStack(2)).duration(200).EUt(VA[LV]).save(provider);
        // IV assembler: an Overview Screen on an IV hull, with a sensor and an emitter to reach the machines
        ASSEMBLER_RECIPES.recipeBuilder(GTAA.id("status/machine_control_unit"))
                .inputItems(GTMachines.HULL[IV].asStack()).inputItems(GTAABlocks.OVERVIEW_SCREEN.asStack())
                .inputItems(GTItems.SENSOR_IV).inputItems(GTItems.EMITTER_IV).inputItems(CustomTags.IV_CIRCUITS, 4)
                .outputItems(GTAAControlUnit.MACHINE_CONTROL_UNIT.asStack()).duration(400).EUt(VA[IV]).save(provider);
    }
}
