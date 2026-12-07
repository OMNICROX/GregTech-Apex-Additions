package com.omnicrox.gtaa.data;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.data.recipe.VanillaRecipeHelper;
import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.config.GTAACommonConfig;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.function.Consumer;

import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.plate;

/**
 * Harder vanilla armor (GT New Horizons style): iron, gold and diamond armor take plates and a hammer instead of
 * ingots and gems, in GregTech's hard-armor shapes. Armor only: vanilla tools stay as they are (GTCEu's own
 * hardToolArmorRecipes changes both). Toggle: gtapexadditions-common.toml, recipes.harderArmor.
 */
public final class GTAAArmorRecipes {

    private GTAAArmorRecipes() {}

    private record Set(String name, Material mat, Item helmet, Item chest, Item legs, Item boots) {}

    private static final Set[] SETS = {
            new Set("iron", GTMaterials.Iron, Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS),
            new Set("golden", GTMaterials.Gold, Items.GOLDEN_HELMET, Items.GOLDEN_CHESTPLATE, Items.GOLDEN_LEGGINGS, Items.GOLDEN_BOOTS),
            new Set("diamond", GTMaterials.Diamond, Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS),
    };

    private static boolean enabled() {
        try {
            return GTAACommonConfig.HARDER_ARMOR.get();
        } catch (Throwable t) {
            return true;
        }
    }

    public static void remove(Consumer<ResourceLocation> consumer) {
        if (!enabled()) return;
        for (Set s : SETS)
            for (String piece : new String[] { "helmet", "chestplate", "leggings", "boots" })
                consumer.accept(new ResourceLocation("minecraft", s.name + "_" + piece));
    }

    public static void add(Consumer<FinishedRecipe> provider) {
        if (!enabled()) return;
        for (Set s : SETS) {
            String n = s.name;
            VanillaRecipeHelper.addShapedRecipe(provider, GTAA.id("armor/" + n + "_helmet"), new ItemStack(s.helmet),
                    "PPP", "PhP", 'P', new com.gregtechceu.gtceu.api.data.chemical.material.stack.MaterialEntry(plate, s.mat));
            VanillaRecipeHelper.addShapedRecipe(provider, GTAA.id("armor/" + n + "_chestplate"), new ItemStack(s.chest),
                    "PhP", "PPP", "PPP", 'P', new com.gregtechceu.gtceu.api.data.chemical.material.stack.MaterialEntry(plate, s.mat));
            VanillaRecipeHelper.addShapedRecipe(provider, GTAA.id("armor/" + n + "_leggings"), new ItemStack(s.legs),
                    "PPP", "PhP", "P P", 'P', new com.gregtechceu.gtceu.api.data.chemical.material.stack.MaterialEntry(plate, s.mat));
            VanillaRecipeHelper.addShapedRecipe(provider, GTAA.id("armor/" + n + "_boots"), new ItemStack(s.boots),
                    "P P", "PhP", 'P', new com.gregtechceu.gtceu.api.data.chemical.material.stack.MaterialEntry(plate, s.mat));
        }
    }
}
