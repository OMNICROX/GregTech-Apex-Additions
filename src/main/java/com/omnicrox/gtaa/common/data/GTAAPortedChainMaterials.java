package com.omnicrox.gtaa.common.data;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags;
import com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialIconSet;
import com.gregtechceu.gtceu.api.fluids.FluidBuilder;
import com.omnicrox.gtaa.GTAA;

/**
 * Materials of the GT New Horizons chains that Bottled Chaos has routes for and this pack did not have: the radox
 * line (GTNH Core Mod), the Kevlar line, the netherite and prismatic acid lines (GT5-Unofficial), the biological
 * catalyst media (GT5-Unofficial / GTNH Core Mod), the cerium-doped lutetium aluminium garnet and the lanthanide nano
 * resins (GTNH-Lanthanides). Names and colours are GTNH's; fluids use GT's tinted fluid texture like GTNH's do, except
 * prismatic acid, which has GTNH's own animated texture.
 */
public final class GTAAPortedChainMaterials {

    private GTAAPortedChainMaterials() {}

    // radox
    public static Material XENOXENE, DILUTED_XENOXENE, RAW_RADOX, SUPER_HEAVY_RADOX, HEAVY_RADOX, LIGHT_RADOX,
            SUPER_LIGHT_RADOX, CRACKED_RADOX, RADOX_GAS, RADOX_POLYMER;
    // kevlar
    public static Material ANILINE, NITROANILINE, PARA_PHENYLENEDIAMINE, TEREPHTHALIC_ACID, DIMETHYL_TEREPHTHALATE,
            THIONYL_CHLORIDE, TEREPHTHALOYL_CHLORIDE, METHYLAMINE, GAMMA_BUTYROLACTONE, N_METHYL_PYRROLIDONE,
            LIQUID_CRYSTAL_KEVLAR, KEVLAR, POLYURETHANE_RESIN, KEVLAR_CATALYST, PENTAERYTHRITOL, MDI, MDI_MIXTURE,
            DIAMINODIPHENYLMETHANE_MIXTURE, ETHYLENE_GLYCOL, SILICONE_OIL, ETHYLENE_OXIDE, ACETALDEHYDE, BUTANOL,
            PROPIONIC_ACID, PHOSGENE, ETHANOL_GASOLINE;
    // biology
    public static Material UNKNOWN_NUTRIENT_AGAR, SEAWEED_BROTH, RAW_BIO_MEDIUM, STERILIZED_BIO_MEDIUM;
    // prismatic acid
    public static Material PRISMARINE_SOLUTION, PRISMARINE_CONTAMINATED_PEROXIDE, PRISMARINE_RICH_NITROBENZENE,
            PRISMARINE_CONTAMINATED_NITROBENZENE, PRISMATIC_GAS, PRISMATIC_ACID, STRONTIUM_HYDROXIDE;
    // netherite
    public static Material PRISMATIC_NAQUADAH;
    public static Material NETHER_SEMIFLUID, NEFARIOUS_GAS, NEFARIOUS_OIL, POOR_NETHER_WASTE, RICH_NETHER_WASTE, HELLISH_METAL;
    // garnet
    public static Material CERIUM_LUTETIUM_BLEND, CERIUM_LUTETIUM_GARNET;
    // nano resins: index = ELEMENTS
    public static final String[] ELEMENTS = { "lanthanum", "praseodymium", "cerium", "neodymium", "samarium", "europium",
            "gadolinium", "terbium", "dysprosium", "holmium", "erbium", "thulium", "ytterbium", "lutetium" };
    public static final Material[] CHLORIDE_CONCENTRATE = new Material[ELEMENTS.length];
    public static final Material[] NANO_RESIN = new Material[ELEMENTS.length];
    public static final Material[] FILLED_NANO_RESIN = new Material[ELEMENTS.length];
    public static Material CHLORINATED_RARE_EARTH_CONCENTRATE, P507;

    private static Material liquid(String id, String lang, int color) {
        return new Material.Builder(GTAA.id(id)).langValue(lang).liquid(new FluidBuilder()).color(color)
                .flags(MaterialFlags.DISABLE_DECOMPOSITION).buildAndRegister();
    }

    private static Material gas(String id, String lang, int color) {
        return new Material.Builder(GTAA.id(id)).langValue(lang).gas(new FluidBuilder()).color(color)
                .flags(MaterialFlags.DISABLE_DECOMPOSITION).buildAndRegister();
    }

    private static Material dust(String id, String lang, int color) {
        return new Material.Builder(GTAA.id(id)).langValue(lang).dust().color(color).iconSet(MaterialIconSet.DULL)
                .flags(MaterialFlags.DISABLE_DECOMPOSITION).buildAndRegister();
    }

    private static String title(String s) {
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    public static void init() {
        // ---------------- radox (GTNH Core Mod; colours from GT5-Unofficial's MaterialsInit)
        XENOXENE = liquid("xenoxene", "Xenoxene", 0x858280);
        DILUTED_XENOXENE = liquid("diluted_xenoxene", "Diluted Xenoxene", 0xCECAC4);
        RAW_RADOX = liquid("raw_radox", "Raw Radox", 0x501E50);
        SUPER_HEAVY_RADOX = liquid("super_heavy_radox", "Super Heavy Radox", 0x640064);
        HEAVY_RADOX = liquid("heavy_radox", "Heavy Radox", 0x730073);
        LIGHT_RADOX = gas("light_radox", "Light Radox", 0x8C008C);
        SUPER_LIGHT_RADOX = gas("super_light_radox", "Super Light Radox", 0x9B009B);
        CRACKED_RADOX = gas("cracked_radox", "Cracked Radox", 0xB482B4);
        RADOX_GAS = gas("radox_gas", "Radox Gas", 0xFF82FF);
        RADOX_POLYMER = new Material.Builder(GTAA.id("radox_polymer")).langValue("Radox Polymer").ingot().liquid()
                .color(0x850080).iconSet(MaterialIconSet.DULL)
                .flags(MaterialFlags.DISABLE_DECOMPOSITION, MaterialFlags.GENERATE_PLATE, MaterialFlags.GENERATE_FOIL)
                .buildAndRegister();

        // ---------------- kevlar (GT5-Unofficial)
        ANILINE = liquid("aniline", "Aniline", 0x4A6B7B);
        NITROANILINE = liquid("nitroaniline", "4-Nitroaniline", 0xFF8833);
        PARA_PHENYLENEDIAMINE = dust("para_phenylenediamine", "para-Phenylenediamine", 0xFBEC5D);
        TEREPHTHALIC_ACID = liquid("terephthalic_acid", "Terephthalic Acid", 0xF5F5F5);
        DIMETHYL_TEREPHTHALATE = liquid("dimethyl_terephthalate", "Dimethyl Terephthalate", 0xD1D1D1);
        THIONYL_CHLORIDE = liquid("thionyl_chloride", "Thionyl Chloride", 0xF9F8B7);
        TEREPHTHALOYL_CHLORIDE = dust("terephthaloyl_chloride", "Terephthaloyl Chloride", 0x00FF0C);
        METHYLAMINE = gas("methylamine", "Methylamine", 0x414469);
        GAMMA_BUTYROLACTONE = liquid("gamma_butyrolactone", "gamma-Butyrolactone", 0xFFFF97);
        N_METHYL_PYRROLIDONE = liquid("n_methyl_pyrrolidone", "N-Methyl-2-pyrrolidone", 0xE1E1E1);
        LIQUID_CRYSTAL_KEVLAR = liquid("liquid_crystal_kevlar", "Liquid Crystal Kevlar", 0xF0F078);
        KEVLAR = new Material.Builder(GTAA.id("kevlar")).langValue("Kevlar").ingot().liquid().color(0xF0F078)
                .iconSet(MaterialIconSet.DULL)
                .flags(MaterialFlags.DISABLE_DECOMPOSITION, MaterialFlags.GENERATE_PLATE, MaterialFlags.NO_SMELTING)
                .buildAndRegister();
        POLYURETHANE_RESIN = liquid("polyurethane_resin", "Polyurethane Resin", 0xE6E678);
        KEVLAR_CATALYST = dust("polyurethane_catalyst_a", "Polyurethane Catalyst A", 0x323232);
        PENTAERYTHRITOL = dust("pentaerythritol", "Pentaerythritol", 0xF5F5F5);
        MDI = dust("diphenylmethane_diisocyanate", "4,4'-Diphenylmethane Diisocyanate", 0xFFE632);
        MDI_MIXTURE = liquid("diphenylmethane_diisocyanate_mixture", "Diphenylmethane Diisocyanate Mixture", 0xFFE632);
        DIAMINODIPHENYLMETHANE_MIXTURE = liquid("diaminodiphenylmethane_mixture", "Diaminodiphenylmethane Mixture", 0xFFF37A);
        ETHYLENE_GLYCOL = liquid("ethylene_glycol", "Ethylene Glycol", 0xC6E0EE);
        SILICONE_OIL = liquid("silicone_oil", "Silicon Oil", 0xDCDCDC);
        ETHYLENE_OXIDE = gas("ethylene_oxide", "Ethylene Oxide", 0xC8E6E6);
        ACETALDEHYDE = gas("acetaldehyde", "Acetaldehyde", 0xF5F0D2);
        BUTANOL = liquid("butanol", "Butanol", 0xC7AF2E);
        PROPIONIC_ACID = liquid("propionic_acid", "Propionic Acid", 0xE6D4AC);
        PHOSGENE = gas("phosgene", "Phosgene", 0x7B9B7B);
        ETHANOL_GASOLINE = liquid("ethanol_gasoline", "Ethanol Gasoline", 0xF0D278);

        // ---------------- biology
        UNKNOWN_NUTRIENT_AGAR = liquid("unknown_nutrient_agar", "Unknown Nutrient Agar", 0x3C5A2D);
        SEAWEED_BROTH = liquid("seaweed_broth", "Seaweed Broth", 0x2E6435);
        RAW_BIO_MEDIUM = liquid("raw_bio_catalyst_medium", "Raw Bio Catalyst Medium", 0x61932E);
        STERILIZED_BIO_MEDIUM = liquid("sterilized_bio_catalyst_medium", "Sterilized Bio Catalyst Medium", 0xA2FD35);

        // ---------------- prismatic acid (GT5-Unofficial NetheriteRecipes)
        PRISMARINE_SOLUTION = liquid("prismarine_solution", "Prismarine Solution", 0x559A8A);
        PRISMARINE_CONTAMINATED_PEROXIDE = liquid("prismarine_contaminated_hydrogen_peroxide",
                "Prismarine Contaminated Hydrogen Peroxide", 0x7FB0A0);
        PRISMARINE_RICH_NITROBENZENE = liquid("prismarine_rich_nitrobenzene_solution", "Prismarine-Rich Nitrobenzene Solution", 0x3E8F7B);
        PRISMARINE_CONTAMINATED_NITROBENZENE = liquid("prismarine_contaminated_nitrobenzene_solution",
                "Prismarine Contaminated Nitrobenzene Solution", 0x5E8070);
        PRISMATIC_GAS = gas("prismatic_gas", "Prismatic Gas", 0x76BABD);
        PRISMATIC_ACID = new Material.Builder(GTAA.id("prismatic_acid")).langValue("Prismatic Acid")
                .liquid(new FluidBuilder().customStill().disableColor()).color(0xFFFFFF)
                .flags(MaterialFlags.DISABLE_DECOMPOSITION).buildAndRegister();
        STRONTIUM_HYDROXIDE = dust("strontium_hydroxide", "Strontium Hydroxide", 0xD7E1DB);

        // ---------------- netherite (GT5-Unofficial NetheriteRecipes)
        NETHER_SEMIFLUID = liquid("nether_semifluid", "Nether Semifluid", 0xDAC172);
        NEFARIOUS_GAS = gas("nefarious_gas", "Nefarious Gas", 0x300A05);
        NEFARIOUS_OIL = liquid("nefarious_oil", "Nefarious Oil", 0x391616);
        POOR_NETHER_WASTE = liquid("poor_nether_waste", "Poor Nether Waste", 0xA0827E);
        RICH_NETHER_WASTE = liquid("rich_nether_waste", "Rich Nether Waste", 0xF98242);
        // GT5-Unofficial: "Absorbs all radiation"; the Exothermic Hearth's frame
        PRISMATIC_NAQUADAH = new Material.Builder(GTAA.id("prismatic_naquadah")).langValue("Prismatic Naquadah").ingot().liquid()
                .color(0x373737).iconSet(MaterialIconSet.METALLIC)
                .flags(MaterialFlags.DISABLE_DECOMPOSITION, MaterialFlags.GENERATE_FRAME, MaterialFlags.GENERATE_ROD,
                        MaterialFlags.GENERATE_PLATE)
                .buildAndRegister();
        HELLISH_METAL = new Material.Builder(GTAA.id("hellish_metal")).langValue("Hellish Metal").ingot().liquid()
                .color(0xAAAAAA).iconSet(MaterialIconSet.METALLIC)
                .flags(MaterialFlags.DISABLE_DECOMPOSITION).buildAndRegister();

        // ---------------- garnet (GTNH-Lanthanides)
        CERIUM_LUTETIUM_BLEND = dust("cerium_doped_lutetium_aluminium_oxygen_blend",
                "Cerium-doped Lutetium Aluminium Oxygen Blend", 0x80FF80);
        CERIUM_LUTETIUM_GARNET = new Material.Builder(GTAA.id("cerium_doped_lutetium_aluminium_garnet"))
                .langValue("Cerium-doped Lutetium Aluminium Garnet (Ce:LuAG)").gem().color(0x00FF00)
                .iconSet(MaterialIconSet.GEM_VERTICAL)
                .flags(MaterialFlags.DISABLE_DECOMPOSITION, MaterialFlags.CRYSTALLIZABLE).buildAndRegister();

        // ---------------- lanthanide nano resins (GTNH-Lanthanides)
        int[] colors = { 0x7AA1A1, 0x84B089, 0xC9C76E, 0x8C8CB5, 0xB0A06E, 0xA6C2D1, 0x8EA6B0, 0x9AB3A0, 0xB3A28E,
                0xA28EB3, 0xB38E9A, 0x8EB3B0, 0xA6B38E, 0x8E9AB3 };
        for (int i = 0; i < ELEMENTS.length; i++) {
            String e = ELEMENTS[i], t = title(e);
            CHLORIDE_CONCENTRATE[i] = liquid(e + "_chloride_concentrate", t + " Chloride Concentrate", colors[i]);
            NANO_RESIN[i] = liquid(e + "_extracting_nano_resin", t + " Extracting Nano Resin", colors[i] - 0x101010);
            FILLED_NANO_RESIN[i] = liquid("filled_" + e + "_extracting_nano_resin", "Filled " + t + " Extracting Nano Resin",
                    colors[i] - 0x202020);
        }
        CHLORINATED_RARE_EARTH_CONCENTRATE = liquid("chlorinated_rare_earth_concentrate", "Chlorinated Rare Earth Concentrate", 0x8E9A7A);
        P507 = liquid("p507", "P-507", 0x29377F);
    }
}
