package com.omnicrox.gtaa.data;

import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.common.data.GTAABlocks;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraftforge.common.Tags;

import java.util.function.Consumer;

import static com.gregtechceu.gtceu.api.GTValues.LV;
import static com.gregtechceu.gtceu.api.GTValues.VA;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.dust;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.plate;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.ASSEMBLER_RECIPES;

/** Machine status blocks (GTAA's own): the Overview Screen. */
public final class GTAAStatusRecipes {

    private GTAAStatusRecipes() {}

    public static void init(Consumer<FinishedRecipe> provider) {
        // LV assembler: 2 steel plates, an LV circuit, 4 glass panes, redstone -> 2 Overview Screens
        ASSEMBLER_RECIPES.recipeBuilder(GTAA.id("status/machine_overview_screen"))
                .inputItems(plate, GTMaterials.Steel, 2).inputItems(CustomTags.LV_CIRCUITS)
                .inputItems(Tags.Items.GLASS_PANES, 4).inputItems(dust, GTMaterials.Redstone)
                .outputItems(GTAABlocks.OVERVIEW_SCREEN.asStack(2)).duration(200).EUt(VA[LV]).save(provider);
    }
}
