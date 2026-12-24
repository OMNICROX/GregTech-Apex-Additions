package com.omnicrox.gtaa.config;

import net.minecraftforge.common.ForgeConfigSpec;

/** config/gtapexadditions-client.toml */
public final class GTAAClientConfig {

    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue PREVIEW_ENABLED, PREVIEW_HIDE_GREGTECH, PREVIEW_TABS, PREVIEW_INVERT_X, PREVIEW_INVERT_Y;
    public static final ForgeConfigSpec.DoubleValue PREVIEW_ROTATE_SPEED, PREVIEW_ZOOM_SPEED;
    public static final ForgeConfigSpec.IntValue PREVIEW_CACHE;
    public static final ForgeConfigSpec.BooleanValue TOOLTIP_DETAILS_ALWAYS, TOOLTIP_HIGHLIGHT;
    public static final ForgeConfigSpec.BooleanValue WARM_UP_NEI;
    public static final ForgeConfigSpec.BooleanValue TIME_BOTTLE_NUMBERS;
    public static final ForgeConfigSpec.BooleanValue GTNH_STEAM_AGE;
    public static final ForgeConfigSpec.BooleanValue ALERTS, ALERT_SOUND, RECIPE_PANEL, SHORT_NUMBERS, SCREEN_SHORTCUTS;
    public static final ForgeConfigSpec.IntValue OVERVIEW_TEXT_DISTANCE, OVERVIEW_DRAW_DISTANCE;
    public static final ForgeConfigSpec.EnumValue<GuiStyle> GUI_STYLE;
    public static final ForgeConfigSpec.BooleanValue STYLE_BUTTON;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.comment("Multiblock Structure page (GT New Horizons-style multiblock preview in JEI / NEI)").push("multiblockPreview");
        PREVIEW_ENABLED = b.comment("Show the Multiblock Structure page. Off: GregTech's own multiblock page comes back.",
                "Takes effect on the next world join.").define("enabled", true);
        PREVIEW_HIDE_GREGTECH = b.comment("Hide GregTech's own multiblock page while ours is on").define("hideGregTechPage", true);
        PREVIEW_TABS = b.comment("A tab for each kind of multiblock (ores, smelting, power ...). Off: one tab with all of them.",
                "Takes effect on the next world join.").define("tabPerJob", true);
        PREVIEW_ROTATE_SPEED = b.comment("Degrees turned per pixel dragged (GT New Horizons: 1)").defineInRange("rotateSpeed", 1.0, 0.1, 10.0);
        PREVIEW_ZOOM_SPEED = b.comment("Blocks of zoom per scroll notch (GT New Horizons: 5)").defineInRange("scrollZoom", 5.0, 0.5, 50.0);
        PREVIEW_INVERT_X = b.comment("Turn the other way when dragging left/right").define("invertHorizontal", false);
        PREVIEW_INVERT_Y = b.comment("Tilt the other way when dragging up/down").define("invertVertical", false);
        PREVIEW_CACHE = b.comment("How many previews keep their 3D scene in memory").defineInRange("cachedScenes", 8, 1, 64);
        b.pop();
        b.comment("Item tooltips").push("tooltips");
        TOOLTIP_DETAILS_ALWAYS = b.comment("Always show a structure block's description, 'Used in' list and source.",
                "Off: only its tier shows, the rest while the 'Block details' key (default Left Ctrl) is held.").define("alwaysShowBlockDetails", false);
        TOOLTIP_HIGHLIGHT = b.comment("Colour the numbers (aqua) and voltage tiers (their GregTech colour) in GTAA's grey description text,",
                "like GT: New Horizons' tooltips. Off: plain grey.").define("highlightNumbers", true);
        b.pop();
        b.comment("Recipe viewer").push("recipeViewer");
        WARM_UP_NEI = b.comment("Build NEI's item list and recipe index while the world loads, instead of on the first",
                "inventory open and the first recipe lookup (one long stutter each). Joining takes that much longer once;",
                "after it E, U and R open at once. Does nothing without NEI.").define("warmUpNei", true);
        b.pop();
        b.comment("Time in a Bottle").push("timeBottles");
        TIME_BOTTLE_NUMBERS = b.comment("Show the speed as a number (x8, x16) on an accelerated block instead of the turning circle.")
                .define("enableNumberMultiplierTexture", false);
        b.pop();
        b.comment("Item looks").push("looks");
        GTNH_STEAM_AGE = b.comment("Give GregTech's steam-age casings and hulls (bronze plated bricks, solid steel casing, gearboxes, pipe",
                        "casings, fireboxes, bronze/steel hulls) GT: New Horizons' textures, and call Wrought Iron Cast Iron as GTNH does.",
                        "Off: GregTech CEu's own look and names. Takes effect after a restart.")
                .define("gtnhSteamAge", true);
        b.pop();
        b.comment("Machine status: screens, alerts and the Multiblock Configurator's overview").push("machineStatus");
        ALERTS = b.comment("Pop up a notice when a multiblock of your team stops for something you have to fix",
                "(out of power, output full, voltage too low, structure broken). Once a minute at most per machine.").define("alerts", true);
        ALERT_SOUND = b.comment("Play a short sound with those notices").define("alertSound", true);
        RECIPE_PANEL = b.comment("Show the running recipe (inputs, progress, outputs, time left) at the bottom of the",
                "GT New Horizons-style machine screens").define("recipePanel", true);
        SHORT_NUMBERS = b.comment("Write big numbers short (1.2M EU/t) on status screens. Off: every digit.").define("shortNumbers", true);
        SCREEN_SHORTCUTS = b.comment("Keyboard shortcuts in the GT New Horizons-style machine screens: P power, B batch, V voiding,",
                "M mode, L recipe lock, S stats, H parts").define("screenShortcuts", true);
        OVERVIEW_TEXT_DISTANCE = b.comment("Overview Screens draw text and icons up to this many blocks away; further away only",
                "the panel and the coloured state lights").defineInRange("overviewScreenTextDistance", 24, 4, 128);
        OVERVIEW_DRAW_DISTANCE = b.comment("Overview Screens draw their content up to this many blocks away; further away only the",
                "glowing panel").defineInRange("overviewScreenDrawDistance", 64, 8, 256);
        b.pop();
        GUI_STYLE = b.comment("The look of the machine screens, the Multiblock Configurator and the Machine Overview:",
                "VANILLA_PLUS (Minecraft's grey windows), GREGTECH_STEEL (GT: New Horizons), APEX_NIGHT (dark, Apex colours),",
                "PHOSPHOR (green terminal) or BLUEPRINT. The GUI Style button in those screens' bottom left corner switches it too.")
                .defineEnum("guiStyle", GuiStyle.VANILLA_PLUS);
        STYLE_BUTTON = b.comment("Show the GUI Style button in the bottom left corner of those screens").define("styleButton", true);
        SPEC = b.build();
    }

    private GTAAClientConfig() {}
}
