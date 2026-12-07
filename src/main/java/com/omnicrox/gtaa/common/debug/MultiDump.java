package com.omnicrox.gtaa.common.debug;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.omnicrox.gtaa.GTAA;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.FileWriter;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * GTAA_MULTIDUMP=1 on the dev server: writes every multiblock (all mods) with its recipe types, recipe counts and the
 * blocks of its smallest and largest shape to run/gtaa_multis.json, for the guide's multiblock pages
 * (tools/guide/pages_multispec.py), then stops the server.
 */
@Mod.EventBusSubscriber(modid = GTAA.MOD_ID)
public final class MultiDump {

    private MultiDump() {}

    @SubscribeEvent
    public static void onStarted(ServerStartedEvent event) {
        if (System.getenv("GTAA_MULTIDUMP") == null) return;
        Map<String, Integer> perType = new HashMap<>();
        // per recipe type: largest item/fluid input and output counts, voltage range, generator, circuits, heat
        Map<String, int[]> stats = new HashMap<>();
        for (var r : event.getServer().getRecipeManager().getRecipes()) {
            if (!(r instanceof GTRecipe g)) continue;
            String t = g.recipeType.registryName.toString();
            perType.merge(t, 1, Integer::sum);
            int[] st = stats.computeIfAbsent(t, k -> new int[] { 0, 0, 0, 0, 99, -1, 0, 0, 0, 0 });
            var ii = g.inputs.getOrDefault(com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability.CAP, java.util.List.of());
            var fi = g.inputs.getOrDefault(com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability.CAP, java.util.List.of());
            var io = g.outputs.getOrDefault(com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability.CAP, java.util.List.of());
            var fo = g.outputs.getOrDefault(com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability.CAP, java.util.List.of());
            st[0] = Math.max(st[0], ii.size()); st[1] = Math.max(st[1], fi.size());
            st[2] = Math.max(st[2], io.size()); st[3] = Math.max(st[3], fo.size());
            boolean gen = g.tickOutputs.containsKey(com.gregtechceu.gtceu.api.capability.recipe.EURecipeCapability.CAP);
            if (gen) st[6]++;
            else {
                int tier = com.gregtechceu.gtceu.api.recipe.RecipeHelper.getRecipeEUtTier(g);
                st[4] = Math.min(st[4], tier); st[5] = Math.max(st[5], tier);
            }
            boolean circuit = false;
            for (var c : ii) {
                try {
                    if (c.content instanceof net.minecraft.world.item.crafting.Ingredient ing)
                        for (var s0 : ing.getItems())
                            if (s0.getItem() instanceof com.gregtechceu.gtceu.api.item.ComponentItem ci && String.valueOf(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(ci)).contains("programmed_circuit")) circuit = true;
                } catch (Throwable ignored) {}
            }
            if (circuit) st[7]++;
            if (g.data.contains("ebf_temp")) st[8] = Math.max(st[8], g.data.getInt("ebf_temp"));
            st[9] = Math.max(st[9], g.duration);
        }
        JsonArray out = new JsonArray();
        for (var def : GTRegistries.MACHINES) {
            if (!(def instanceof MultiblockMachineDefinition mb)) continue;
            JsonObject o = new JsonObject();
            o.addProperty("id", mb.getId().toString());
            o.addProperty("tier", mb.getTier());
            JsonArray types = new JsonArray();
            for (GTRecipeType t : mb.getRecipeTypes()) {
                if (t == null) continue;
                JsonObject to = new JsonObject();
                to.addProperty("id", t.registryName.toString());
                to.addProperty("recipes", perType.getOrDefault(t.registryName.toString(), 0));
                int[] st = stats.get(t.registryName.toString());
                if (st != null) {
                    to.addProperty("itemIn", st[0]); to.addProperty("fluidIn", st[1]);
                    to.addProperty("itemOut", st[2]); to.addProperty("fluidOut", st[3]);
                    if (st[5] >= 0) { to.addProperty("minTier", st[4]); to.addProperty("maxTier", st[5]); }
                    to.addProperty("generator", st[6]); to.addProperty("circuit", st[7]);
                    to.addProperty("maxHeat", st[8]);
                }
                types.add(to);
            }
            o.add("types", types);
            JsonArray tips = new JsonArray();
            try {
                var stack = mb.asStack();
                java.util.List<net.minecraft.network.chat.Component> lines = new java.util.ArrayList<>();
                stack.getItem().appendHoverText(stack, null, lines, net.minecraft.world.item.TooltipFlag.Default.NORMAL);
                for (var c : lines) tips.add(c.getString());
            } catch (Throwable t) {
                tips.add("!" + t);
            }
            o.add("tooltip", tips);
            try {
                var shapes = mb.getMatchingShapes();
                o.addProperty("shapes", shapes.size());
                if (!shapes.isEmpty()) {
                    o.add("first", count(shapes.get(0).getBlocks()));
                    if (shapes.size() > 1) o.add("last", count(shapes.get(shapes.size() - 1).getBlocks()));
                }
            } catch (Throwable t) {
                o.addProperty("error", t.toString());
            }
            out.add(o);
        }
        try (FileWriter w = new FileWriter("gtaa_multis.json")) {
            new GsonBuilder().setPrettyPrinting().create().toJson(out, w);
        } catch (Exception e) {
            GTAA.LOGGER.error("[multidump] {}", e.toString());
        }
        GTAA.LOGGER.info("[multidump] wrote {} multiblocks", out.size());
        event.getServer().halt(false);
    }

    private static JsonObject count(com.lowdragmc.lowdraglib.utils.BlockInfo[][][] blocks) {
        Map<String, Integer> n = new LinkedHashMap<>();
        int sx = blocks.length, sy = 0, sz = 0;
        for (var a : blocks) {
            sy = Math.max(sy, a.length);
            for (var b : a) {
                sz = Math.max(sz, b.length);
                for (var info : b) {
                    if (info == null || info.getBlockState().isAir()) continue;
                    Item it = info.getBlockState().getBlock().asItem();
                    if (it == Items.AIR) continue;
                    n.merge(BuiltInRegistries.ITEM.getKey(it).toString(), 1, Integer::sum);
                }
            }
        }
        JsonObject o = new JsonObject();
        o.addProperty("size", sx + "x" + sy + "x" + sz);
        JsonObject b = new JsonObject();
        n.entrySet().stream().sorted((x, y) -> y.getValue() - x.getValue()).forEach(e -> b.addProperty(e.getKey(), e.getValue()));
        o.add("blocks", b);
        return o;
    }
}
