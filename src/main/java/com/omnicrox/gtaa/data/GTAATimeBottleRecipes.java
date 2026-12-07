package com.omnicrox.gtaa.data;

import com.gregtechceu.gtceu.api.recipe.ingredient.nbtpredicate.NBTPredicates;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.omnicrox.gtaa.common.data.GTAAItems;
import com.omnicrox.gtaa.common.timebottle.TimeBottleItem;
import com.omnicrox.gtaa.config.GTAACommonConfig;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.function.Consumer;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

/** Time in a Bottle (late LV: an LV assembler and two MV circuits) and Eternity Bottle (UV assembly line, UHV circuits). */
public class GTAATimeBottleRecipes {

    public static void init(Consumer<FinishedRecipe> provider) {
        if (!GTAACommonConfig.TIME_BOTTLES.get()) return;

        ASSEMBLER_RECIPES.recipeBuilder("gtapexadditions:time_in_a_bottle")
                .inputItems(Items.GLASS_BOTTLE)
                .inputItems(Items.CLOCK, 8)
                .inputItems(gem, GTMaterials.Diamond, 4)
                .inputItems(CustomTags.MV_CIRCUITS, 2)
                .inputFluids(GTMaterials.Redstone.getFluid(L * 4))
                .outputItems(GTAAItems.TIME_IN_A_BOTTLE)
                .duration(60 * 20).EUt(VA[LV]).save(provider);

        long ticks = GTAACommonConfig.ETERNITY_BOTTLE_HOURS.get() * 72000L;
        var eternity = ASSEMBLY_LINE_RECIPES.recipeBuilder("gtapexadditions:eternity_bottle");
        ItemStack bottle = new ItemStack(GTAAItems.TIME_IN_A_BOTTLE.get());
        if (ticks > 0) {
            // shown in the recipe viewer with the time it needs
            TimeBottleItem.setStored(bottle, ticks);
            eternity.inputItemNbtPredicate(bottle, NBTPredicates.gte(TimeBottleItem.STORED, ticks));
        } else {
            eternity.inputItems(bottle);
        }
        eternity.inputItems(GTItems.FIELD_GENERATOR_UV, 4)
                .inputItems(GTItems.EMITTER_UV, 4)
                .inputItems(GTItems.GRAVI_STAR, 4)
                .inputItems(CustomTags.UHV_CIRCUITS, 2)
                .inputItems(plateDense, GTMaterials.Neutronium, 4)
                .inputItems(Items.CLOCK, 64)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(L * 32))
                .inputFluids(GTMaterials.Naquadria.getFluid(L * 16))
                .inputFluids(GTMaterials.Neutronium.getFluid(L * 8))
                .outputItems(GTAAItems.ETERNITY_BOTTLE)
                .stationResearch(b -> b.researchStack(new ItemStack(GTAAItems.TIME_IN_A_BOTTLE.get()))
                        .CWUt(96).EUt(VA[UV]))
                .duration(600 * 20).EUt(VA[UV]).save(provider);
    }
}
