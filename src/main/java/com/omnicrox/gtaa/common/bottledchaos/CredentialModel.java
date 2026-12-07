package com.omnicrox.gtaa.common.bottledchaos;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The routes a Bottled Chaos credential can authorise. A credential stores route <i>names</i> (so the list may grow or
 * reorder between versions) plus the capacity weight they occupy.
 * <p>
 * Ported from Twist Space Technology (GPL-3.0), {@code BottledChaosRecipeResources.CredentialModel}; authors: Nxer and the
 * Twist Space Technology contributors. The tag list, its order and the NBT keys are the original's. A route only becomes
 * usable once a recipe chain registers it with {@link #publish}; until then it is listed but costs nothing and cannot
 * be bound.
 */
public final class CredentialModel {

    public static final String TAGS_NBT_KEY = "bottledChaosTags";
    public static final String OCCUPIED_WEIGHT_NBT_KEY = "bottledChaosOccupiedWeight";

    /** family: routes of one family are planned together; page: the JEI tab they are shown on */
    public record Route(String tag, String family, String page, String english) {
        public String translationKey() {
            return "gtapexadditions.bottled_chaos.route." + tag;
        }
    }

    private static final List<Route> ROUTES = new ArrayList<>();
    private static final Map<String, Integer> INDEX = new HashMap<>();
    /** capacity cost per route; 0 = no recipe chain registered for it (yet) */
    private static int[] costs;

    private static void def(String tag, String family, String page, String english) {
        INDEX.put(tag, ROUTES.size());
        ROUTES.add(new Route(tag, family, page, english));
    }

    static {
        // HV and EV families
        def("wood_distillation", "wood_chemistry", "wood_chemistry", "Wood Distillation");
        def("wood_oxygenates", "wood_chemistry", "wood_chemistry", "Oxygenated Wood Products");
        def("petroleum_refining", "petrochemical", "petrochemical", "Crude Oil Refining");
        def("petroleum_cracking", "petrochemical", "petrochemical", "Petroleum Cracking");
        def("diesel_blending", "petrochemical", "petrochemical", "Diesel Blending");
        def("gasoline_blending", "petrochemical", "petrochemical", "Gasoline Blending");
        def("ethanol_gasoline_blending", "petrochemical", "petrochemical", "Ethanol Gasoline Blending");
        // IV and LuV families
        def("titanium", "titanium", "titanium", "Titanium");
        def("tungsten", "tungsten", "tungsten", "Tungsten");
        def("indium", "indium", "indium", "Indium");
        def("isamill", "isamill", "isamill", "IsaMill Processing");
        for (int g = 1; g <= 8; g++) def("purified_water_" + g, "purified_water", "purified_water", "Grade " + g + " Purified Water");
        // ZPM families
        def("platinum_metallic_powder", "platinum", "platinum", "Platinum Metallic Powder");
        def("palladium_metallic_powder", "platinum", "platinum", "Palladium Metallic Powder");
        def("platinum_residue", "platinum", "platinum", "Platinum Residue Dust");
        def("crude_rhodium_metal", "platinum", "platinum", "Crude Rhodium Metal Dust");
        def("leach_residue", "platinum", "platinum", "Leach Residue Dust");
        def("rarest_metal_residue", "platinum", "platinum", "Rare Metal Residue Dust");
        def("iridium_metal_residue", "platinum", "platinum", "Iridium Metal Residue Dust");
        // UV families
        def("monazite", "lanthanide", "lanthanide", "Monazite");
        def("bastnasite", "lanthanide", "lanthanide", "Bastnasite");
        def("cerium", "lanthanide", "lanthanide", "Cerium");
        def("samarium", "lanthanide", "lanthanide", "Samarium");
        def("ancient_debris", "ancient_debris", "netherite", "Netherite");
        def("kevlar", "kevlar", "kevlar", "Kevlar");
        // UHV families
        def("naquadah", "naquadah", "naquadah", "Naquadah");
        def("enriched_naquadah", "naquadah", "naquadah", "Enriched Naquadah");
        def("naquadria", "naquadah", "naquadah", "Naquadria");
        def("nano_extraction", "nano_extraction", "nano_extraction", "Nano Resin Extraction");
        def("prismatic_acid", "prismatic", "prismatic", "Prismatic Acid");
        def("growth_medium_sterilized", "biological", "biological", "Sterile Growth Medium");
        def("stem_cells", "biological", "biological", "Stem Cells");
        def("seaweed_broth", "biological", "biological", "Seaweed Broth");
        def("tau_ceti_e_seaweed_extract", "biological", "biological", "Tau Ceti E Seaweed Extract");
        def("bio_medium_sterilized", "biological", "biological", "Sterile Biological Medium");
        def("bio_cells", "biological", "biological", "Biological Cells");
        // UEV families
        def("super_heavy_radox", "radox", "radox", "Superheavy Radox");
        def("heavy_radox", "radox", "radox", "Heavy Radox");
        def("light_radox", "radox", "radox", "Light Radox");
        def("super_light_radox", "radox", "radox", "Superlight Radox");
        def("xenoxene", "radox", "radox", "Xenoxene Fractionation");
        def("naquadah_fuel_preparation", "naquadah_fuel_preparation", "naquadah_fuel", "Naquadah Fuel Precursors");
        for (int f = 3; f <= 6; f++) def("naquadah_fuel_" + f, "naquadah_fuel_" + f, "naquadah_fuel", "Naquadah Fuel " + new String[] { "III", "IV", "V", "VI" }[f - 3]);
        def("fusion", "fusion", "fusion", "Fusion");
        // main-page routes
        def("honeycomb", "honeycomb", "default", "Honeycomb Processing");
        def("crystal_cycle", "crystal_cycle", "default", "Crystal Cycle");
        def("cerium_lutetium_garnet", "cerium_lutetium_garnet", "default", "Cerium-doped Lutetium Aluminium Garnet");
        def("tesseract", "tesseract", "default", "Raw Tesseract");
        def("eternity", "eternity", "default", "Eternity");
        def("phonon_medium", "phonon_medium", "default", "Lossless Phonon Transfer Medium");
        def("magmatter", "magmatter", "default", "Magmatter");
        def("quark_gluon_plasma", "quark_gluon_plasma", "default", "Quark-Gluon Plasma");
        if (ROUTES.size() >= Long.SIZE) throw new IllegalStateException("Too many credential tags for a route mask");
        costs = new int[ROUTES.size()];
    }

    private CredentialModel() {}

    public static int routeCount() { return ROUTES.size(); }

    public static List<Route> routes() { return java.util.Collections.unmodifiableList(ROUTES); }

    public static Route route(int index) { return index >= 0 && index < ROUTES.size() ? ROUTES.get(index) : null; }

    public static int indexForTag(String tag) { return INDEX.getOrDefault(tag, -1); }

    public static long allRouteMask() { return (1L << ROUTES.size()) - 1; }

    /** a recipe chain announces that it serves this route and what the route costs in capacity */
    public static void publish(String tag, int cost) {
        int i = indexForTag(tag);
        if (i < 0) throw new IllegalArgumentException("unknown credential tag " + tag);
        if (cost <= 0) throw new IllegalArgumentException("invalid credential capacity cost");
        costs[i] = cost;
    }

    public static boolean isAvailable(int index) { return index >= 0 && index < costs.length && costs[index] > 0; }

    public static int cost(int index) { return index >= 0 && index < costs.length ? costs[index] : 0; }

    /** every selected route pays its own cost; a route nothing serves makes the mask unpayable */
    public static int requiredWeight(long routeMask) {
        if (routeMask == 0) return 0;
        long weight = 0;
        for (int i = 0; i < ROUTES.size(); i++)
            if ((routeMask & (1L << i)) != 0) {
                if (costs[i] <= 0) return Integer.MAX_VALUE;
                weight += costs[i];
                if (weight > Integer.MAX_VALUE) return Integer.MAX_VALUE;
            }
        return (int) weight;
    }

    public static long readRouteMask(CompoundTag tag) {
        if (tag == null) return 0;
        ListTag tags = tag.getList(TAGS_NBT_KEY, Tag.TAG_STRING);
        long mask = 0;
        for (int i = 0; i < tags.size(); i++) {
            int index = indexForTag(tags.getString(i));
            if (index >= 0) mask |= 1L << index;
        }
        return mask;
    }

    public static void writeRouteMask(CompoundTag tag, long routeMask) {
        ListTag tags = new ListTag();
        for (int i = 0; i < ROUTES.size(); i++)
            if ((routeMask & (1L << i)) != 0) tags.add(StringTag.valueOf(ROUTES.get(i).tag()));
        tag.put(TAGS_NBT_KEY, tags);
    }

    /** one name per JEI page (the last selected route of the page stands for it), for short summaries */
    public static List<Route> grouped(long mask) {
        Map<String, Integer> lastByPage = new java.util.LinkedHashMap<>();
        for (int i = 0; i < ROUTES.size(); i++)
            if ((mask & (1L << i)) != 0) {
                Route r = ROUTES.get(i);
                lastByPage.put(r.page().equals("default") ? r.tag() : r.page(), i);
            }
        List<Route> out = new ArrayList<>();
        lastByPage.values().stream().sorted().forEach(i -> out.add(ROUTES.get(i)));
        return out;
    }
}
