package com.omnicrox.gtaa.common.data;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Map;
import java.util.function.Supplier;

/**
 * GTAA's own versions of casings that GT: Nexus also adds. Multiblocks are built from GTAA's casing; when Nexus is
 * installed its casing is accepted too, so structures built with either keep forming.
 */
public final class GTAACasings {

    private GTAACasings() {}

    private static final Map<String, Supplier<Block>> OWN = Map.of(
            "gtna:molecular_casing", GTAABlocks.MOLECULAR_CASING,
            "gtna:red_steel_casing", GTAABlocks.RED_STEEL_CASING,
            "gtna:radiant_naquadah_alloy_casing", GTAABlocks.RADIANT_NAQUADAH_ALLOY_CASING,
            "gtna:dimensionally_transcendent_casing", GTAABlocks.DIMENSIONALLY_TRANSCENDENT_CASING,
            "gtna:infinite_spacetime_energy_boundary_casing", GTAABlocks.INFINITE_SPACETIME_ENERGY_BOUNDARY_CASING);

    public static boolean covers(String nexusId) {
        return OWN.containsKey(nexusId);
    }

    /** GTAA's casing for a Nexus casing id (for appearance blocks, previews and recipes). */
    public static Block own(String nexusId) {
        Supplier<Block> s = OWN.get(nexusId);
        if (s == null) throw new IllegalArgumentException("No GTAA casing for " + nexusId);
        return s.get();
    }

    /** Blocks a structure accepts: GTAA's casing first (shown in previews), then the Nexus one if installed. */
    public static Block[] any(String nexusId) {
        Block own = own(nexusId);
        Block nexus = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(nexusId));
        return nexus == null || nexus == Blocks.AIR || nexus == own ? new Block[] { own } : new Block[] { own, nexus };
    }

    /** {@code first}, then GTAA's casing and the Nexus one (for slots that already take another block). */
    public static Block[] with(Block first, String nexusId) {
        Block[] rest = any(nexusId);
        Block[] all = new Block[rest.length + 1];
        all[0] = first;
        System.arraycopy(rest, 0, all, 1, rest.length);
        return all;
    }

    /**
     * A Field Generator slot: GTAA's own block of that family and tier first, then GT: Nexus's of the same name when
     * Nexus is installed, so structures built from Nexus's keep forming. family: 0 spacetime compression,
     * 1 stabilisation, 2 time acceleration (GTAABlocks.FIELD_GENERATOR_FAMILIES); tier 0-8.
     */
    public static Block[] fieldGenerator(int family, int tier) {
        Block own = GTAABlocks.FIELD_GENERATORS[family][tier].get();
        Block nexus = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("gtna", GTAABlocks.FIELD_GENERATOR_FAMILIES[family] + "_tier_" + tier));
        return nexus == null || nexus == Blocks.AIR ? new Block[] { own } : new Block[] { own, nexus };
    }
}
