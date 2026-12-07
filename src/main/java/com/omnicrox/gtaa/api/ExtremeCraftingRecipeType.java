package com.omnicrox.gtaa.api;

import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.GTRecipeSerializer;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.omnicrox.gtaa.GTAA;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.registries.ForgeRegistries;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Extreme Crafting (Twist Space Technology's "VisualExtremeCraftRecipeMap"): Avaritia's table recipes (the Extreme
 * Crafting Table and the other tiers) shown as GregTech recipes, so they can be looked up and encoded as processing
 * patterns for the Extreme Craft Center. The recipes are pulled in as proxy recipes every time recipes load, so datapack
 * and KubeJS changes carry over. Avaritia is only read through the vanilla recipe interfaces: no hard dependency.
 */
@net.minecraftforge.fml.common.Mod.EventBusSubscriber(modid = GTAA.MOD_ID)
public class ExtremeCraftingRecipeType extends GTRecipeType {

    @net.minecraftforge.eventbus.api.SubscribeEvent
    public static void onStarted(net.minecraftforge.event.server.ServerStartedEvent event) {
        var type = com.omnicrox.gtaa.common.data.GTAARecipeTypes.EXTREME_CRAFTING;
        int n = 0;
        if (type != null) for (var list : type.getProxyRecipes().values()) n += list.size();
        GTAA.LOGGER.info("[GTAA] Extreme Crafting: {} Avaritia table recipes", n);
        var rm = event.getServer().getRecipeManager();
        for (String id : new String[] { "quantum_inversion/dyson_sphere_program/antimatter", "space_assembler/dyson_sphere_program/antimatter_fuel_rod_2",
                "miracle_top/dyson_sphere_program/matter_recombinator_1" })
            GTAA.LOGGER.info("[GTAA] recipe {}: {}", id, rm.byKey(GTAA.id(id)).isPresent());
        GTAA.LOGGER.info("[GTAA] Artificial Star antimatter recipes: {}", rm.getRecipes().stream()
                .filter(r -> r.getId().getPath().startsWith("annihilate_generator/dyson_sphere_program/star")).count());
    }

    public static final ResourceLocation AVARITIA_TABLE = new ResourceLocation("avaritia", "crafting_table_recipe");
    public static final String TIER_KEY = "avaritia_tier";
    private static final RegistryAccess ACCESS = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);

    public ExtremeCraftingRecipeType(ResourceLocation id, String group) {
        super(id, group);
    }

    /** called in common setup, once Avaritia's recipe type is registered */
    public void linkProxy() {
        RecipeType<?> type = avaritiaType();
        if (type != null && !proxyRecipes.containsKey(type)) {
            proxyRecipes.put(type, new ArrayList<>());
            GTAA.LOGGER.info("Extreme Crafting linked to Avaritia table recipes");
        }
    }

    public static RecipeType<?> avaritiaType() {
        return ForgeRegistries.RECIPE_TYPES.getValue(AVARITIA_TABLE);
    }

    /** the table tier (1 = 3x3 ... 4 = 9x9 Extreme Crafting Table), 0 when the recipe does not say */
    public static int tier(Recipe<?> recipe) {
        try {
            return (int) recipe.getClass().getMethod("getTier").invoke(recipe);
        } catch (Throwable t) {
            return 0;
        }
    }

    /** non-empty ingredients merged by equality, in recipe order */
    public static Map<String, Ingredient> mergedIngredients(Recipe<?> recipe, Map<String, Integer> counts) {
        Map<String, Ingredient> keys = new LinkedHashMap<>();
        for (Ingredient ing : recipe.getIngredients()) {
            if (ing == null || ing.isEmpty()) continue;
            String key = ing.toJson().toString();
            keys.putIfAbsent(key, ing);
            counts.merge(key, 1, Integer::sum);
        }
        return keys;
    }

    public static ItemStack result(Recipe<?> recipe) {
        return recipe.getResultItem(ACCESS);
    }

    @Override
    public GTRecipe toGTrecipe(ResourceLocation id, Recipe<?> recipe) {
        try {
            var builder = recipeBuilder(id);
            Map<String, Integer> counts = new LinkedHashMap<>();
            mergedIngredients(recipe, counts).forEach((k, ing) -> builder.inputItems(ing, counts.get(k)));
            builder.outputItems(result(recipe)).duration(20);
            int tier = tier(recipe);
            if (tier > 0) builder.addData(TIER_KEY, tier);
            return GTRecipeSerializer.SERIALIZER.fromJson(id, builder.build().serializeRecipe());
        } catch (Throwable t) {
            GTAA.LOGGER.warn("Could not convert Avaritia table recipe {}: {}", id, t.toString());
            return super.toGTrecipe(id, recipe);
        }
    }

    // ---------------- lookup by output, for the Extreme Craft Center ----------------

    private static WeakReference<RecipeManager> cachedManager = new WeakReference<>(null);
    private static Map<Item, List<Recipe<?>>> byOutput = Map.of();

    @SuppressWarnings({ "unchecked", "rawtypes" })
    public static synchronized List<Recipe<?>> recipesFor(RecipeManager manager, Item output) {
        if (cachedManager.get() != manager) {
            Map<Item, List<Recipe<?>>> map = new HashMap<>();
            RecipeType type = avaritiaType();
            if (type != null) {
                for (Object o : manager.getAllRecipesFor(type)) {
                    Recipe<?> r = (Recipe<?>) o;
                    ItemStack out = result(r);
                    if (!out.isEmpty()) map.computeIfAbsent(out.getItem(), k -> new ArrayList<>()).add(r);
                }
            }
            byOutput = map;
            cachedManager = new WeakReference<>(manager);
        }
        return byOutput.getOrDefault(output, List.of());
    }
}
