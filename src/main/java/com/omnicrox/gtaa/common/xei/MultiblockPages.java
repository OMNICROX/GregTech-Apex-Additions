package com.omnicrox.gtaa.common.xei;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.omnicrox.gtaa.GTAA;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * How the Multiblock Structure pages are sorted: a tab per job, inside it by the tier a multiblock can first be built at,
 * then by name. Read from gtaa/multiblock_pages.json (GTAA 0.3.0's file, cut to the machines of this version). A multiblock that file does not
 * know (another mod's) gets the tab of its recipe type and goes to the end of it.
 */
public final class MultiblockPages {

    private MultiblockPages() {}

    public record Tab(String key, String title, ResourceLocation iconId, int order) {
        public ItemStack icon() {
            var item = ForgeRegistries.ITEMS.getValue(iconId);
            return item == null || item == Items.AIR ? new ItemStack(Items.BRICKS) : new ItemStack(item);
        }
    }

    /** the only tab when multiblockPreview.tabPerJob is off */
    public static final Tab ALL = new Tab("all", "Multiblock Structure", new ResourceLocation("gtceu", "electric_blast_furnace"), 0);

    /** after every known tier */
    private static final int NO_TIER = GTValues.TIER_COUNT;

    private record Page(Tab tab, int tier, String text) {}

    private static final Tab FALLBACK = new Tab("other", "Multiblock Structure", new ResourceLocation("gtceu", "electric_blast_furnace"), 0);
    private static final List<Tab> TABS = new ArrayList<>();
    private static final Map<String, Page> PAGES = new java.util.concurrent.ConcurrentHashMap<>();
    private static final Map<String, Tab> BY_TYPE = new HashMap<>();

    static {
        try (var in = MultiblockPages.class.getResourceAsStream("/gtaa/multiblock_pages.json")) {
            JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            Map<String, Tab> byKey = new HashMap<>();
            for (var e : root.getAsJsonArray("tabs")) {
                JsonObject t = e.getAsJsonObject();
                Tab tab = new Tab(t.get("key").getAsString(), "Multiblocks: " + t.get("title").getAsString(),
                        new ResourceLocation(t.get("icon").getAsString()), TABS.size());
                TABS.add(tab);
                byKey.put(tab.key(), tab);
            }
            for (var e : root.getAsJsonObject("types").entrySet()) BY_TYPE.put(e.getKey(), byKey.get(e.getValue().getAsString()));
            for (var e : root.getAsJsonObject("machines").entrySet()) {
                JsonObject m = e.getValue().getAsJsonObject();
                PAGES.put(e.getKey(), new Page(byKey.get(m.get("tab").getAsString()), m.has("tier") ? m.get("tier").getAsInt() : NO_TIER,
                        m.has("text") ? m.get("text").getAsString() : ""));
            }
        } catch (Exception e) {
            GTAA.LOGGER.error("GTAA: could not read gtaa/multiblock_pages.json; every multiblock page goes in one tab", e);
            TABS.clear();
            PAGES.clear();
            BY_TYPE.clear();
            TABS.add(FALLBACK);
        }
    }

    public static final Comparator<MultiblockMachineDefinition> ORDER = Comparator
            .comparingInt((MultiblockMachineDefinition d) -> tab(d).order())
            .thenComparingInt(d -> page(d).tier())
            .thenComparing(d -> name(d), String.CASE_INSENSITIVE_ORDER)
            .thenComparing(d -> d.getId().toString());

    public static List<Tab> viewerTabs() {
        return com.omnicrox.gtaa.config.GTAAClientConfig.PREVIEW_TABS.get() ? TABS : List.of(ALL);
    }

    public static Tab tab(MultiblockMachineDefinition def) {
        return page(def).tab();
    }

    private static Page page(MultiblockMachineDefinition def) {
        return PAGES.computeIfAbsent(def.getId().toString(), id -> {
            for (GTRecipeType type : types(def)) {
                Tab tab = BY_TYPE.get(type.registryName.getPath());
                if (tab != null) return new Page(tab, NO_TIER, "");
            }
            return new Page(TABS.get(TABS.size() - 1), NO_TIER, "");
        });
    }

    private static List<GTRecipeType> types(MultiblockMachineDefinition def) {
        GTRecipeType[] types = def.getRecipeTypes();
        List<GTRecipeType> out = new ArrayList<>();
        if (types != null) for (GTRecipeType t : types)
            if (t != null && t != com.gregtechceu.gtceu.common.data.GTRecipeTypes.DUMMY_RECIPES) out.add(t);
        return out;
    }

    public static String name(MultiblockMachineDefinition def) {
        return def.getItem().getDescription().getString();
    }

    /** "EV " in GregTech's tier colour (ULV's is too dark to read on a dark plate), "" for a multiblock without a known tier */
    public static String tierPrefix(MultiblockMachineDefinition def) {
        int tier = page(def).tier();
        return tier >= NO_TIER ? "" : (tier == GTValues.ULV ? "§7ULV" : GTValues.VNF[tier]) + "§r ";
    }

    /** "Runs: ..." with the recipe types, "" for a multiblock without recipes */
    private static String runs(MultiblockMachineDefinition def) {
        List<String> names = new ArrayList<>();
        for (GTRecipeType type : types(def)) names.add(Component.translatable(type.registryName.toLanguageKey()).getString());
        return names.isEmpty() ? "" : "Runs: " + String.join(", ", names);
    }

    /** the page's one line on what the multiblock does: the recipes it runs, else our description */
    public static String summary(MultiblockMachineDefinition def) {
        String runs = runs(def);
        return runs.isEmpty() ? page(def).text() : runs;
    }

    /** the tooltip of the page's name */
    public static List<Component> about(MultiblockMachineDefinition def) {
        List<Component> tip = new ArrayList<>();
        tip.add(Component.literal(name(def)));
        int tier = page(def).tier();
        if (tier < NO_TIER) tip.add(Component.literal("Can be built from: " + GTValues.VNF[tier]).withStyle(ChatFormatting.GRAY));
        for (String text : List.of(runs(def), page(def).text()))
            if (!text.isEmpty()) for (String line : wrap(text)) tip.add(Component.literal(line).withStyle(ChatFormatting.GRAY));
        String mod = def.getId().getNamespace();
        tip.add(Component.literal(ModList.get().getModContainerById(mod).map(c -> c.getModInfo().getDisplayName()).orElse(mod))
                .withStyle(ChatFormatting.BLUE, ChatFormatting.ITALIC));
        return tip;
    }

    private static List<String> wrap(String text) {
        List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            if (line.length() + word.length() > 45 && !line.isEmpty()) {
                lines.add(line.toString());
                line.setLength(0);
            }
            if (!line.isEmpty()) line.append(' ');
            line.append(word);
        }
        lines.add(line.toString());
        return lines;
    }
}
