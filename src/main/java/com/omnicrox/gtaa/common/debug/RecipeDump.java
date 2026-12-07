package com.omnicrox.gtaa.common.debug;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.omnicrox.gtaa.GTAA;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.io.FileWriter;
import java.util.List;

/**
 * GTAA_RECIPEDUMP=1 on the dev server: writes every GTAA GregTech recipe in the format of the pack's
 * apex_quest_dump.js (run/gtaa_recipes.json), for tools/recipes/check.py, then stops the server.
 */
@Mod.EventBusSubscriber(modid = GTAA.MOD_ID)
public final class RecipeDump {

    private RecipeDump() {}

    @SubscribeEvent
    public static void onStarted(ServerStartedEvent event) {
        if (System.getenv("GTAA_RECIPEDUMP") == null) return;
        JsonArray out = new JsonArray();
        for (var r : event.getServer().getRecipeManager().getRecipes()) {
            if (!(r instanceof GTRecipe g) || !r.getId().getNamespace().equals(GTAA.MOD_ID)) continue;
            JsonObject o = new JsonObject();
            o.addProperty("id", r.getId().toString());
            o.addProperty("t", g.recipeType.registryName.toString());
            o.addProperty("tier", RecipeHelper.getRecipeEUtTier(g));
            o.addProperty("d", g.duration);
            o.add("i", items(g.inputs.get(ItemRecipeCapability.CAP), 40));
            JsonArray oo = new JsonArray();
            for (var e : items(g.outputs.get(ItemRecipeCapability.CAP), 1)) oo.add(e.getAsJsonArray().get(0));
            o.add("o", oo);
            o.add("fi", fluids(g.inputs.get(FluidRecipeCapability.CAP)));
            o.add("fo", fluids(g.outputs.get(FluidRecipeCapability.CAP)));
            out.add(o);
        }
        JsonObject root = new JsonObject();
        root.add("recipes", out);
        try (FileWriter w = new FileWriter("gtaa_recipes.json")) {
            new GsonBuilder().create().toJson(root, w);
        } catch (Exception e) {
            GTAA.LOGGER.error("[recipedump] {}", e.toString());
        }
        GTAA.LOGGER.info("[recipedump] wrote {} recipes", out.size());
        event.getServer().halt(false);
    }

    private static JsonArray items(List<Content> contents, int max) {
        JsonArray a = new JsonArray();
        if (contents == null) return a;
        for (Content c : contents) {
            JsonArray alts = new JsonArray();
            var ing = ItemRecipeCapability.CAP.of(c.content);
            for (var st : ing.getItems()) {
                if (alts.size() >= max) break;
                if (!st.isEmpty()) alts.add(ForgeRegistries.ITEMS.getKey(st.getItem()).toString());
            }
            if (alts.size() > 0) a.add(alts);
        }
        return a;
    }

    private static JsonArray fluids(List<Content> contents) {
        JsonArray a = new JsonArray();
        if (contents == null) return a;
        for (Content c : contents) {
            var ing = FluidRecipeCapability.CAP.of(c.content);
            var st = ing.getStacks();
            if (st.length > 0) a.add(ForgeRegistries.FLUIDS.getKey(st[0].getFluid()).toString());
        }
        return a;
    }
}
