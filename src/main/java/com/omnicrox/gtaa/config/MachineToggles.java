package com.omnicrox.gtaa.config;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.omnicrox.gtaa.GTAA;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.loading.FMLPaths;

import java.nio.file.Path;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Consumer;

/**
 * config/gtapexadditions-machines.toml: one line per GTAA multiblock, true = on. A multiblock set to false is taken
 * out of play without touching worlds: it leaves the creative tab and the recipe viewers (JEI, EMI) and GTAA's
 * recipes that make its controller are not added. The block itself stays registered, so controllers already placed
 * keep working and no world loses anything. New multiblocks are added to the file as true when GTAA updates; lines
 * the pack set stay as they are. Recipes for a controller added by the pack's own scripts are the pack's to remove.
 */
public final class MachineToggles {

    private MachineToggles() {}

    private static final Set<ResourceLocation> DISABLED = new HashSet<>();
    private static final Set<String> DISABLED_IDS = new HashSet<>();
    private static boolean loaded;

    public static Path file() {
        return FMLPaths.CONFIGDIR.get().resolve(GTAA.MOD_ID + "-machines.toml");
    }

    /** Reads the file, adds any multiblock it lacks (as on) and writes it back. Safe to call more than once. */
    public static synchronized void load() {
        Map<String, MultiblockMachineDefinition> multis = new TreeMap<>();
        for (var def : GTRegistries.MACHINES.values())
            if (def instanceof MultiblockMachineDefinition m && GTAA.MOD_ID.equals(def.getId().getNamespace()))
                multis.put(def.getId().getPath(), m);
        DISABLED.clear();
        DISABLED_IDS.clear();
        try (CommentedFileConfig cfg = CommentedFileConfig.builder(file()).preserveInsertionOrder().sync().build()) {
            cfg.load();
            cfg.setComment("multiblocks", String.join("\n",
                    " GTAA multiblocks: true = on, false = off.",
                    " Off: hidden from the creative tab, JEI and EMI, and GTAA's recipes for its controller are not added.",
                    " The block stays registered, so controllers already placed keep working and worlds lose nothing.",
                    " New multiblocks are added here as true; your changes are kept. Takes effect after a restart."));
            for (var e : multis.entrySet()) {
                String key = "multiblocks." + e.getKey();
                Object v = cfg.get(key);
                boolean on = !(v instanceof Boolean b) || b;
                if (!(v instanceof Boolean)) cfg.set(key, true);
                if (cfg.getComment(key) == null) cfg.setComment(key, " " + e.getValue().getLangValue());
                if (!on) {
                    DISABLED.add(e.getValue().getId());
                    DISABLED_IDS.add(e.getValue().getId().toString());
                }
            }
            cfg.save();
        } catch (Exception ex) {
            GTAA.LOGGER.error("GTAA: could not read or write {}; every multiblock stays on", file(), ex);
        }
        loaded = true;
        if (!DISABLED.isEmpty()) GTAA.LOGGER.info("GTAA: multiblocks turned off in config: {}", DISABLED);
    }

    private static void ensure() {
        if (!loaded) load();
    }

    public static boolean isDisabled(ResourceLocation machine) {
        ensure();
        return DISABLED.contains(machine);
    }

    public static boolean isDisabled(Item item) {
        ensure();
        if (DISABLED.isEmpty()) return false;
        var key = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(item);
        return key != null && DISABLED.contains(key);
    }

    public static boolean isDisabled(ItemStack stack) {
        return !stack.isEmpty() && isDisabled(stack.getItem());
    }

    public static Set<ResourceLocation> disabled() {
        ensure();
        return Set.copyOf(DISABLED);
    }

    /** Wraps a recipe consumer so recipes whose result is a turned-off controller are dropped. */
    public static Consumer<FinishedRecipe> filter(Consumer<FinishedRecipe> provider) {
        ensure();
        if (DISABLED_IDS.isEmpty()) return provider;
        return r -> {
            JsonObject json = r.serializeRecipe();
            if (mentionsDisabled(json.get("result")) || mentionsDisabled(json.get("outputs"))) {
                GTAA.LOGGER.debug("GTAA: dropped recipe {} (its result is turned off)", r.getId());
                return;
            }
            provider.accept(r);
        };
    }

    private static boolean mentionsDisabled(JsonElement e) {
        if (e == null || e.isJsonNull()) return false;
        if (e.isJsonPrimitive()) return e.getAsJsonPrimitive().isString() && DISABLED_IDS.contains(e.getAsString());
        if (e.isJsonArray()) {
            for (JsonElement c : e.getAsJsonArray()) if (mentionsDisabled(c)) return true;
            return false;
        }
        for (var entry : e.getAsJsonObject().entrySet()) if (mentionsDisabled(entry.getValue())) return true;
        return false;
    }
}
