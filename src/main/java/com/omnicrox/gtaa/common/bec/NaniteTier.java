package com.omnicrox.gtaa.common.bec;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

/**
 * Nanite tiers for Bose-Einstein Condensate crafting, ported from GT5-Unofficial ({@code gregtech.api.enums.NaniteTier}).
 * The nanites themselves are GTNA's (and GTCA's for carbon / silver / gold); GTAA adds MagMatter nanites.
 */
public enum NaniteTier {

    CARBON(1, "Carbon", "gtna:carbon_nanites", "gtca:carbon_nanites"),
    GLOWSTONE(1, "Glowstone", "gtna:glowstone_nanites"),
    SILVER(2, "Silver", "gtna:silver_nanites", "gtca:silver_nanites"),
    NEUTRONIUM(2, "Neutronium", "gtna:neutronium_nanites"),
    GOLD(3, "Gold", "gtna:gold_nanites", "gtca:gold_nanites"),
    TRANSCENDENT(4, "Transcendent Metal", "gtna:transcendent_metal_nanites"),
    SIX_PHASED_COPPER(5, "Six-Phased Copper", "gtna:six_phased_copper_nanites"),
    WHITE_DWARF(6, "White Dwarf Matter", "gtna:white_dwarf_matter_nanites"),
    BLACK_DWARF(7, "Black Dwarf Matter", "gtna:black_dwarf_matter_nanites"),
    UNIVERSIUM(8, "Universium", "gtna:universium_nanites"),
    ETERNITY(9, "Eternity", "gtna:eternity_nanites"),
    MAGMATTER(10, "MagMatter", "gtapexadditions:magmatter_nanites");

    public static final NaniteTier[] VALUES = values();
    /** GT5U's recipe tiers 1..10 -> nanite (BECRecipes.TIER_TO_NANITE) */
    public static final NaniteTier[] RECIPE_TIER = { CARBON, SILVER, GOLD, TRANSCENDENT, SIX_PHASED_COPPER, WHITE_DWARF,
            BLACK_DWARF, UNIVERSIUM, ETERNITY, MAGMATTER };

    public final int tier;
    public final String displayName;
    private final String[] itemIds;

    NaniteTier(int tier, String displayName, String... itemIds) {
        this.tier = tier;
        this.displayName = displayName;
        this.itemIds = itemIds;
    }

    public boolean matches(Item item) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
        for (String s : itemIds) if (s.equals(id.toString())) return true;
        return false;
    }

    /** the first nanite item that exists in this pack */
    public ItemStack stack(int count) {
        for (String s : itemIds) {
            Item i = BuiltInRegistries.ITEM.get(new ResourceLocation(s));
            if (i != Items.AIR) return new ItemStack(i, count);
        }
        return ItemStack.EMPTY;
    }

    @Nullable
    public static NaniteTier fromStack(ItemStack stack) {
        if (stack.isEmpty()) return null;
        for (NaniteTier t : VALUES) if (t.matches(stack.getItem())) return t;
        return null;
    }

    public static boolean isNanite(ItemStack stack) {
        return fromStack(stack) != null;
    }
}
