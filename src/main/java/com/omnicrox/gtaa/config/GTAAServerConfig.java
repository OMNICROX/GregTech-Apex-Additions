package com.omnicrox.gtaa.config;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * serverconfig/gtapexadditions-server.toml (per world; Forge sends it to every client that joins, so the server and
 * its players build the same screens).
 */
public final class GTAAServerConfig {

    public enum Screens {
        /** GTNH-style screens for GTAA's multiblocks (default) */
        GTAA,
        /** also for every other GregTech multiblock without screen extras of its own */
        ALL,
        /** GregTech Modern's own screens everywhere (machines with their own GTNH screen keep it) */
        OFF
    }

    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.EnumValue<Screens> GTNH_SCREENS;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.push("gui");
        GTNH_SCREENS = b.comment("Which multiblocks open GT New Horizons style screens (terminal, gap row buttons, popups) instead of",
                        "GregTech Modern's: GTAA = GTAA's own multiblocks, ALL = every GregTech multiblock that has no screen extras",
                        "of its own, OFF = none. Machines that only have a GTNH screen (Forge of the Gods, its modules, Eye of",
                        "Harmony) always keep it.")
                .defineEnum("gtnhScreens", Screens.GTAA);
        b.pop();
        SPEC = b.build();
    }

    private GTAAServerConfig() {}

    /** the setting, or the default before a world has loaded it */
    public static Screens screens() {
        try {
            return GTNH_SCREENS.get();
        } catch (IllegalStateException e) {
            return Screens.GTAA;
        }
    }
}
