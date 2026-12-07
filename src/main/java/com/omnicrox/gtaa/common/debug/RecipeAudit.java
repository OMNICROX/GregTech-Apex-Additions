package com.omnicrox.gtaa.common.debug;

import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.omnicrox.gtaa.GTAA;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * GTAA_RECIPEAUDIT=1 on the dev server: writes every GTAA item that no recipe makes and/or no recipe uses to
 * run/gtaa_recipe_audit.tsv (made / used flags), then stops the server.
 */
@Mod.EventBusSubscriber(modid = GTAA.MOD_ID)
public final class RecipeAudit {

    private RecipeAudit() {}

    @SubscribeEvent
    public static void onStarted(ServerStartedEvent event) {
        if (System.getenv("GTAA_RECIPEAUDIT") == null) return;
        var server = event.getServer();
        Set<Item> made = new HashSet<>(), used = new HashSet<>();
        List<String> broken = new ArrayList<>();
        for (var r : server.getRecipeManager().getRecipes()) {
            try {
                if (r instanceof GTRecipe g) {
                    if (GTAA.MOD_ID.equals(r.getId().getNamespace()))
                        for (var c : g.inputs.getOrDefault(ItemRecipeCapability.CAP, List.of()))
                            if (c.content instanceof Ingredient ing && ing.getItems().length == 0)
                                broken.add("BROKEN\t" + r.getId() + "\t" + ing.toJson());
                    for (var c : g.outputs.getOrDefault(ItemRecipeCapability.CAP, List.of())) add(made, c.content);
                    for (var c : g.inputs.getOrDefault(ItemRecipeCapability.CAP, List.of())) add(used, c.content);
                    continue;
                }
                ItemStack out = r.getResultItem(server.registryAccess());
                if (out != null && !out.isEmpty()) made.add(out.getItem());
                for (Ingredient ing : r.getIngredients()) add(used, ing);
            } catch (Throwable ignored) {}
        }
        List<String> rows = new ArrayList<>();
        for (Item it : BuiltInRegistries.ITEM) {
            var key = BuiltInRegistries.ITEM.getKey(it);
            if (!GTAA.MOD_ID.equals(key.getNamespace())) continue;
            boolean m = made.contains(it), u = used.contains(it);
            if (!m || !u) rows.add(key.getPath() + "\t" + (m ? "made" : "-") + "\t" + (u ? "used" : "-"));
        }
        rows.addAll(broken);
        try {
            Files.write(Path.of("gtaa_recipe_audit.tsv"), rows);
        } catch (Exception e) {
            GTAA.LOGGER.error("[recipeaudit] {}", e.toString());
        }
        GTAA.LOGGER.info("[recipeaudit] {} items", rows.size());
        server.halt(false);
    }

    private static void add(Set<Item> set, Object content) {
        if (content instanceof Ingredient ing) {
            for (ItemStack s : ing.getItems()) set.add(s.getItem());
        } else if (content instanceof ItemStack s) set.add(s.getItem());
    }
}
