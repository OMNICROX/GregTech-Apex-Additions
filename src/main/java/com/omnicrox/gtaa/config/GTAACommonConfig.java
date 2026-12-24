package com.omnicrox.gtaa.config;

import net.minecraftforge.common.ForgeConfigSpec;

/** config/gtapexadditions-common.toml */
public final class GTAACommonConfig {

    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue AUTOBUILD_CASING_FIRST;
    public static final ForgeConfigSpec.BooleanValue GLASS_TIER_LIMITS_ENERGY;
    public static final ForgeConfigSpec.BooleanValue PERSONAL_SPACE;
    public static final ForgeConfigSpec.BooleanValue HARDER_ARMOR, TOXIC_MOBS;
    public static final ForgeConfigSpec.LongValue DSP_SAIL_POWER_POINT;
    public static final ForgeConfigSpec.LongValue DSP_MAX_POINTS_PER_RECEIVER;
    public static final ForgeConfigSpec.BooleanValue DSP_SAIL_DECAY;
    public static final ForgeConfigSpec.LongValue STAR_ANTIMATTER_ROD_EUT;
    public static final ForgeConfigSpec.LongValue STAR_STRANGE_ROD_EUT;
    public static final ForgeConfigSpec.LongValue STAR_ANTIMATTER_EUT;
    public static final ForgeConfigSpec.DoubleValue HERO_FAB_SPEED_PER_TIER;
    public static final ForgeConfigSpec.BooleanValue MOVE_OVERWORLD_VEINS;
    public static final ForgeConfigSpec.BooleanValue HNN_EXTRACTOR;
    public static final ForgeConfigSpec.BooleanValue GIVE_GUIDE;
    public static final ForgeConfigSpec.BooleanValue GIVE_QUEST_BOOK;
    public static final ForgeConfigSpec.BooleanValue MAXWELL_MAKER;
    public static final ForgeConfigSpec.BooleanValue ANTIMATTER_AT_UEV;
    public static final ForgeConfigSpec.BooleanValue STARGATE_RECIPES;
    public static final ForgeConfigSpec.IntValue INSANE_CELL_TYPES;
    public static final ForgeConfigSpec.DoubleValue HNN_SIM_COST;
    public static final ForgeConfigSpec.BooleanValue TIME_BOTTLES;
    public static final ForgeConfigSpec.BooleanValue TIME_BOTTLE_BOOST;
    public static final ForgeConfigSpec.DoubleValue TIME_BOTTLE_DISCOUNT;
    public static final ForgeConfigSpec.DoubleValue TIME_BOTTLE_GT_DISCOUNT;
    public static final ForgeConfigSpec.BooleanValue TIME_BOTTLE_BLOCK_MODE;
    public static final ForgeConfigSpec.IntValue TIME_BOTTLE_BLOCK_INTERVAL;
    public static final ForgeConfigSpec.BooleanValue TIME_BOTTLE_LIMIT_ONE;
    public static final ForgeConfigSpec.BooleanValue TIME_BOTTLE_RESET_TIME;
    public static final ForgeConfigSpec.BooleanValue TIME_BOTTLE_NO_SHIFT;
    public static final ForgeConfigSpec.DoubleValue TIME_BOTTLE_VOLUME;
    public static final ForgeConfigSpec.IntValue ETERNITY_BOTTLE_HOURS;
    public static final ForgeConfigSpec.BooleanValue TIME_BOTTLE_DISPENSER;
    public static final ForgeConfigSpec.BooleanValue CONTROL_SCREEN;
    public static final ForgeConfigSpec.IntValue SCREEN_MAX_WIDTH;
    public static final ForgeConfigSpec.IntValue SCREEN_MAX_HEIGHT;
    public static final ForgeConfigSpec.IntValue SCREEN_UPDATE_RANGE;
    public static final ForgeConfigSpec.IntValue SCREEN_REFRESH_TICKS;
    public static final ForgeConfigSpec.BooleanValue HIGH_TIER_COVER_SPEEDS;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.push("multiblocks");
        AUTOBUILD_CASING_FIRST = b.comment("GregTech's auto-builder (Terminal, Multiblock Configurator) puts casings, not hatches,",
                "in spots that take either. Applies to every mod's multiblocks; patterns built before a change keep the old order.")
                .define("autoBuildCasingFirst", true);
        GLASS_TIER_LIMITS_ENERGY = b.comment("GT New Horizons' glass rule: a multiblock built with tiered glass can't run with an energy",
                "hatch above its lowest glass tier (Borosilicate = HV ... Universium = UXV; tempered = HV, laminated = IV, fusion = LuV).")
                .define("glassTierLimitsEnergyHatches", true);
        b.pop();
        b.push("dimensionOres");
        MOVE_OVERWORLD_VEINS = b.comment("GT New Horizons: the sapphire and olivine veins only spawn in the Twilight Forest (not the Overworld).",
                "The Aether, Undergarden and Twilight veins are added either way. New chunks only; needs a restart.")
                .define("moveOverworldVeins", true);
        b.pop();
        b.push("guide");
        GIVE_QUEST_BOOK = b.comment("Give every player the quest book (FTB Quests) the first time they join a world.")
                .define("giveQuestBookOnFirstJoin", true);
        GIVE_GUIDE = b.comment("Also give the Apex Guide on first join (it can always be crafted: book + planks).")
                .define("giveGuideOnFirstJoin", false);
        b.pop();
        b.push("hostileNetworks");
        HNN_EXTRACTOR = b.comment("A Hostile Neural Networks prediction in a GregTech Extractor gives every drop its data model lists.")
                .define("extractorPredictions", true);
        HNN_SIM_COST = b.comment("Simulation Chamber power (FE/t per data model) is multiplied by this. 0.125 = an eighth of HNN's cost.")
                .defineInRange("simCostMultiplier", 0.125, 0.0, 10.0);
        b.pop();
        b.push("stargates");
        STARGATE_RECIPES = b.comment("Assembly Line recipes for Stargate Journey's four Stargates (Milky Way UHV, Pegasus UEV, Universe UIV,",
                "Tollan UXV). The mod has none: its gates are found in the world. Liquid Stargate needs sixteen.")
                .define("gateRecipes", true);
        b.pop();


        b.push("antimatter");
        ANTIMATTER_AT_UEV = b.comment("true: antimatter starts at UEV. Protomatter from DT residue is a UEV laser engraver recipe and the first",
                "antimatter takes dense celestial tungsten plates. false: both are UIV and the plates are transcendent metal.",
                "Needs a restart.")
                .define("startsAtUEV", true);
        b.pop();

        b.push("insaneAE");
        INSANE_CELL_TYPES = b.comment("How many different items (or fluids) one InsaneAE storage cell holds. 1 = one type per cell, like",
                "GT New Horizons' singularity cells; storing many types at that scale is the Singularity Data Hub's job.",
                "0 = leave InsaneAE's own numbers (up to millions of types per cell). Needs a restart.")
                .defineInRange("typesPerCell", 1, 0, 63);
        b.pop();
        b.push("timeBottles");
        // the options and defaults of NH-Utilities' Time_Vial section
        TIME_BOTTLES = b.comment("Time in a Bottle and Eternity Bottle. Off: they have no recipes and do nothing when used",
                "(running accelerations still finish). Needs a restart or /reload for the recipes.")
                .define("enabled", true);
        TIME_BOTTLE_BOOST = b.comment("Speeds go 8x to 256x instead of 4x to 128x.")
                .define("enableTimeAcceleratorBoost", false);
        TIME_BOTTLE_DISCOUNT = b.comment("Every price is multiplied by this.")
                .defineInRange("timeVialDiscountValue", 0.9965, 0.0, 1.0);
        TIME_BOTTLE_GT_DISCOUNT = b.comment("GregTech machines: each tick the running recipe's progress grows by speed x this.")
                .defineInRange("accelerateGregTechMachineDiscount", 0.8, 0.0, 1.0);
        TIME_BOTTLE_BLOCK_MODE = b.comment("Blocks that tick at random (crops, saplings) are accelerated too.")
                .define("enableBlockMode", true);
        TIME_BOTTLE_BLOCK_INTERVAL = b.comment("Those blocks get their extra ticks every this many game ticks.")
                .defineInRange("accelerateBlockInterval", 2, 1, 1200);
        TIME_BOTTLE_LIMIT_ONE = b.comment("Every 30 seconds several bottles in one inventory are merged into the fullest.")
                .define("limitOneTimeVial", true);
        TIME_BOTTLE_RESET_TIME = b.comment("Doubling the speed also resets the 30 seconds (and costs accordingly).")
                .define("enableResetRemainingTime", false);
        TIME_BOTTLE_NO_SHIFT = b.comment("Sneaking on the first use no longer switches GregTech machines to plain extra ticks.")
                .define("disableShiftModification", false);
        TIME_BOTTLE_VOLUME = b.comment("Volume of the note a bottle plays.")
                .defineInRange("defaultTimeVialVolume", 0.5, 0.0, 1.0);
        ETERNITY_BOTTLE_HOURS = b.comment("The Eternity Bottle's recipe takes a Time in a Bottle holding at least this many hours.",
                "0 = any bottle. Needs a restart or /reload.")
                .defineInRange("eternityBottleNeedsHours", 24, 0, 100000);
        TIME_BOTTLE_DISPENSER = b.comment("A dispenser uses a bottle on the block in front of it and keeps the bottle.",
                "With an Eternity Bottle and a redstone clock that is permanent acceleration.")
                .define("dispensers", true);
        b.pop();
        b.push("maxwell");
        MAXWELL_MAKER = b.comment("The Maxwell Maker: an LV multiblock that makes Maxwell at 8 EU/t in 16,000,000 seconds (about 185 days).",
                "Off: the machine has no recipes (its controller can still be made). Needs a restart or /reload.")
                .define("maxwellMaker", true);
        b.pop();
        b.push("dysonSphere");
        DSP_SAIL_POWER_POINT = b.comment("Dyson Sphere Program (Twist Space Technology): power points one launched Solar Sail gives.",
                "A sphere's power points = this x sails x (nodes + 1)^0.8. Ray Receiving Stations turn power points into EU/t.")
                .defineInRange("solarSailPowerPoint", 524288L, 1L, Long.MAX_VALUE / 1024);
        DSP_MAX_POINTS_PER_RECEIVER = b.comment("Most power points one Ray Receiving Station takes (1024 A of MAX), times n^2 x 2 with",
                "n Astral Array Fabricators in its controller slot.")
                .defineInRange("maxPowerPointPerReceiver", 2199023254528L, 1L, Long.MAX_VALUE);
        DSP_SAIL_DECAY = b.comment("Sails a sphere can't hold (more than 2048 + 256 per node) are rarely lost, half at a time: every",
                "30 minutes there is a 1 in 5000 chance, then each sphere has a 1 in 4 chance.")
                .define("solarSailDecay", true);
        STAR_ANTIMATTER_ROD_EUT = b.comment("EU/t (for 200 ticks) GTNA's Artificial Star makes from one Antimatter Fuel Rod (Twist Space Technology).",
                "Default = GTNA's Draconium Antimatter Fuel Rod. Twist's own ratios: a Strange Annihilation Fuel Rod is 32 rods,",
                "one Antimatter is 1/341 of a rod. Needs a restart or /reload.")
                .defineInRange("artificialStarAntimatterFuelRodEUt", 140737488355328L, 1L, Long.MAX_VALUE / 64);
        STAR_STRANGE_ROD_EUT = b.comment("EU/t (for 200 ticks) from one Strange Annihilation Fuel Rod.")
                .defineInRange("artificialStarStrangeAnnihilationFuelRodEUt", 4503599627370496L, 1L, Long.MAX_VALUE / 64);
        STAR_ANTIMATTER_EUT = b.comment("EU/t (for 200 ticks) from one Antimatter (the item made from Critical Photons).")
                .defineInRange("artificialStarAntimatterEUt", 412718000000L, 1L, Long.MAX_VALUE / 64);
        b.pop();
        b.push("heroFabricator");
        HERO_FAB_SPEED_PER_TIER = b.comment("Hero Fabricator: suit time multiplier for each tower tier above the suit's tier.")
                .defineInRange("durationPerExtraTier", 0.75, 0.05, 1.0);
        b.pop();
        b.push("recipes");
        HARDER_ARMOR = b.comment("Iron, gold and diamond armor take plates and a hammer (GT New Horizons style) instead of ingots",
                "and gems. Tools are not changed. Needs a restart or /reload.")
                .define("harderArmor", true);
        b.pop();
        b.push("personalSpace");
        PERSONAL_SPACE = b.comment("Personal Space Portals (GT New Horizons): each player can make one world of their own.",
                "Needs the Infiniverse mod. Off by default: GTNA has its own personal dimension. The portal has no recipe",
                "while this is off (give it with /give); turning it off keeps the worlds on disk but the portals stop working.")
                .define("enabled", false);
        b.pop();
        CONTROL_SCREEN = b.comment("The control screen (Machine Control Unit, a click on an Overview Screen, the Machine Overview's Control",
                "button): details, remote on / off, machine groups and the power page. Off: the unit does nothing, a click",
                "on an Overview Screen only points to the machine, and no power history is kept.")
                .define("controlScreen", true);
        b.push("overviewScreen");
        SCREEN_MAX_WIDTH = b.comment("Overview Screens side by side join into one display up to this many blocks wide.")
                .defineInRange("maxWidth", 8, 1, 16);
        SCREEN_MAX_HEIGHT = b.comment("... and up to this many blocks tall.")
                .defineInRange("maxHeight", 6, 1, 16);
        SCREEN_UPDATE_RANGE = b.comment("A screen only updates while a player is within this many blocks of it (it costs nothing",
                "otherwise; the redstone output still follows the machines).")
                .defineInRange("updateRange", 48, 8, 256);
        SCREEN_REFRESH_TICKS = b.comment("How often (ticks) a watched screen looks at its machines. It sends data only when",
                "something changed.")
                .defineInRange("refreshTicks", 20, 5, 200);
        b.pop();
        b.push("covers");
        HIGH_TIER_COVER_SPEEDS = b.comment("GTCEu's pumps, fluid regulators, conveyors and robot arms stop getting faster at LuV. true: ZPM and up go on",
                "getting 4x faster per tier, as in GT New Horizons. false: GTCEu's limits. Needs a restart; use the same",
                "value on server and clients.")
                .define("highTierSpeeds", true);
        b.pop();
        b.comment("GTAA's own mobs").push("mobs");
        TOXIC_MOBS = b.comment("Infected Zealots and the rare Staballoy Construct spawn all over the Nether except the Warped Forest",
                "(biome tags gtapexadditions:toxic_mob_biomes, and toxic_mob_quiet_biomes where they are rarer). Off: only spawn eggs and commands make them.")
                .define("toxicMobsSpawn", true);
        b.pop();
        SPEC = b.build();
    }

    /** pumps, regulators, conveyors and robot arms above LuV are 4x faster per tier (true before the config is loaded) */
    public static boolean highTierCoverSpeeds() {
        try {
            return HIGH_TIER_COVER_SPEEDS.get();
        } catch (IllegalStateException e) {
            return true;
        }
    }

    private GTAACommonConfig() {}
}
