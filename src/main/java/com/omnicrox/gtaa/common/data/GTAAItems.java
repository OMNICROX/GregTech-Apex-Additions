package com.omnicrox.gtaa.common.data;

import com.gregtechceu.gtceu.api.GTValues;
import com.tterrag.registrate.util.entry.ItemEntry;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import net.minecraft.world.item.Item;

import static com.omnicrox.gtaa.GTAA.REGISTRATE;

public class GTAAItems {

    static {
        REGISTRATE.creativeModeTab(() -> GTAACreativeTab.MAIN);
    }

    /** Mining drones LV..OpV (index = GT voltage tier). Textures from GTNH-Intergalactic. */
    @SuppressWarnings("unchecked")
    public static final ItemEntry<Item>[] MINING_DRONES = new ItemEntry[GTValues.OpV + 1];

    static {
        for (int tier = GTValues.LV; tier <= GTValues.OpV; tier++) {
            String vn = GTValues.VN[tier].toLowerCase(java.util.Locale.ROOT);
            MINING_DRONES[tier] = REGISTRATE.item("mining_drone_" + vn, Item::new)
                    .lang(GTValues.VN[tier] + " Mining Drone")
                    .model(NonNullBiConsumer.noop())
                    .register();
        }
    }

    /** The steps to Maxwell (after Twist Space Technology's token chain): each is one absurd recipe. */
    public static final ItemEntry<Item> CONCENTRATED_EFFORT = trophy("concentrated_effort", "Concentrated Effort");
    public static final ItemEntry<Item> PROOF_OF_HEROES = trophy("proof_of_heroes", "Proof of Heroes");
    public static final ItemEntry<Item> GIGA_CHAD_TOKEN = trophy("giga_chad_token", "Giga Chad Token");
    public static final ItemEntry<Item> SPACE_WARPER = trophy("space_warper", "Space Warper");

    private static ItemEntry<Item> trophy(String id, String name) {
        return REGISTRATE.item(id, Item::new)
                .properties(p -> p.rarity(net.minecraft.world.item.Rarity.EPIC))
                .lang(name)
                .model(NonNullBiConsumer.noop())
                .register();
    }

    // ---- Beamline (Large Hadron Collider port). Items and textures from GT New Horizons (gtnhlanth, LGPL-3.0).
    /** photolithographic masks, by {@link com.omnicrox.gtaa.common.beamline.Mask} */
    public static final java.util.Map<com.omnicrox.gtaa.common.beamline.Mask, ItemEntry<Item>> PHOTOMASKS =
            new java.util.EnumMap<>(com.omnicrox.gtaa.common.beamline.Mask.class);
    /** one display item per particle, index = particle id */
    @SuppressWarnings("unchecked")
    public static final ItemEntry<Item>[] PARTICLES = new ItemEntry[com.omnicrox.gtaa.common.beamline.Particle.VALUES.length];
    public static final ItemEntry<Item> IRON_COATED_QUARTZ = plain("iron_quartz_plate", "Iron-Coated Quartz Plate");
    public static final ItemEntry<Item> SUBSTRATE_PRECURSOR = plain("substrate_precursor", "Silicon Substrate Precursor");
    public static final ItemEntry<Item> MASK_SUBSTRATE = plain("mask_substrate", "Mask Substrate");
    public static final ItemEntry<Item> MASKED_MASK = plain("masked_mask_substrate", "Masked Mask Substrate");
    public static final ItemEntry<Item> ETCHED_MASK = plain("etched_mask1", "Etched Mask Substrate");

    /** GT++'s "Unknown Particle": the Beam Crafter makes it from hydrogen */
    public static final ItemEntry<Item> UNKNOWN_PARTICLE = plain("unknown_particle", "Unknown Particle");

    // items the Beam Crafter makes or uses (GT New Horizons items this pack did not have; textures from GT5-Unofficial)
    public static final ItemEntry<Item> QUARK_CATALYST_HOUSING = plain("quark_catalyst_housing", "Empty Quark Release Catalyst Housing");
    /** up, down, strange, charm, bottom, top */
    public static final java.util.Map<String, ItemEntry<Item>> QUARK_CATALYSTS = new java.util.LinkedHashMap<>();
    public static final ItemEntry<Item> PSEUDO_STAR = plain("pseudo_star", "Pseudo Star");
    public static final ItemEntry<Item> STABLE_EMPTY_CONTAINMENT_UNIT = plain("stable_empty_containment_unit", "Stable Empty Containment Unit");
    public static final ItemEntry<Item> STABLE_BARYON_CONTAINMENT_UNIT = plain("stable_baryon_containment_unit", "Stable Baryon Containment Unit");
    public static final ItemEntry<Item> STABLE_LEPTON_CONTAINMENT_UNIT = plain("stable_lepton_containment_unit", "Stable Lepton Containment Unit");
    public static final ItemEntry<Item> STABLE_MESON_CONTAINMENT_UNIT = plain("stable_meson_containment_unit", "Stable Meson Containment Unit");
    /** made from gtna's Raw Tesseract; the icon is GT New Horizons' rotating wireframe (its renderer's own geometry and colour), as frames */
    public static final ItemEntry<Item> ENERGISED_TESSERACT = plain("energised_tesseract", "Energised Tesseract");

    static {
        for (String q : new String[] { "up", "down", "strange", "charm", "bottom", "top" })
            QUARK_CATALYSTS.put(q, plain("quark_creation_catalyst_" + q, Character.toUpperCase(q.charAt(0)) + q.substring(1) + "-Quark Releasing Catalyst"));
    }

    public static final ItemEntry<Item> CAPILLARY_EXCHANGE = plain("capillary_exchange", "Capillary Exchange");
    public static final ItemEntry<Item> MM_LATTICE = plain("mm_lattice", "Mu-metal Lattice");

    private static ItemEntry<Item> plain(String id, String name) {
        return REGISTRATE.item(id, Item::new).lang(name).model(NonNullBiConsumer.noop()).register();
    }

    static {
        for (var mask : com.omnicrox.gtaa.common.beamline.Mask.VALUES) {
            String name = mask.isBlank() ? (mask == com.omnicrox.gtaa.common.beamline.Mask.CBLANK ? "Crystal Blank Mask" : mask.englishName + " Mask")
                    : "Mask (" + mask.englishName + ")";
            PHOTOMASKS.put(mask, REGISTRATE.item(mask.itemId(), p -> (Item) new Item(p) {
                @Override
                public void appendHoverText(net.minecraft.world.item.ItemStack stack, @org.jetbrains.annotations.Nullable net.minecraft.world.level.Level level,
                                            java.util.List<net.minecraft.network.chat.Component> tip, net.minecraft.world.item.TooltipFlag flag) {
                    if (!mask.spectrum.isEmpty()) tip.add(net.minecraft.network.chat.Component.literal("§7Spectrum: §b" + mask.spectrum));
                    if (mask.hasRecipe()) {
                        tip.add(net.minecraft.network.chat.Component.literal("§7Target Chamber focus: one mask does §e" + mask.maxUses + "§7 "
                                + (mask.usesWafers() ? "wafers" : "items")));
                        tip.add(net.minecraft.network.chat.Component.literal("§7Photons of §a" + ev(mask.minEnergy) + "§7 to §a" + ev(mask.maxEnergy)
                                + "§7, focus §b" + (int) mask.minFocus + "§7 or better"));
                    }
                }
            }).lang(name).model(NonNullBiConsumer.noop()).register());
        }
        for (var particle : com.omnicrox.gtaa.common.beamline.Particle.VALUES) {
            PARTICLES[particle.getId()] = REGISTRATE.item("particle_" + particle.getName(), p -> (Item) new Item(p) {
                @Override
                public net.minecraft.network.chat.Component getName(net.minecraft.world.item.ItemStack stack) {
                    return net.minecraft.network.chat.Component.translatable(particle.translationKey());
                }

                @Override
                public void appendHoverText(net.minecraft.world.item.ItemStack stack, @org.jetbrains.annotations.Nullable net.minecraft.world.level.Level level,
                                            java.util.List<net.minecraft.network.chat.Component> tip, net.minecraft.world.item.TooltipFlag flag) {
                    float c = particle.getCharge();
                    tip.add(net.minecraft.network.chat.Component.literal("§7Rest mass: §e" + particle.getMass() + " MeV/c²"));
                    tip.add(net.minecraft.network.chat.Component.literal("§7Charge: §e" + (c > 0 ? "+" : "") + c + " e"));
                }
            }).model(NonNullBiConsumer.noop()).register();
        }
    }

    /** a photon energy in keV, written in eV or keV */
    public static String ev(float keV) {
        return keV < 1 ? trim(keV * 1000) + " eV" : trim(keV) + " keV";
    }

    private static String trim(float v) {
        return v == Math.rint(v) ? String.valueOf((int) v) : String.valueOf(Math.round(v * 100) / 100f);
    }

    // ---- Dyson Sphere Program (Twist Space Technology, GPL-3.0, by Nxer; names, tooltips and textures are TST's) ----
    private static ItemEntry<Item> dsp(String id, String name, String... tooltip) {
        return REGISTRATE.<Item>item(id, p -> new Item(p) {
                    @Override
                    public void appendHoverText(net.minecraft.world.item.ItemStack stack, @org.jetbrains.annotations.Nullable net.minecraft.world.level.Level level,
                                                java.util.List<net.minecraft.network.chat.Component> lines, net.minecraft.world.item.TooltipFlag flag) {
                        for (String t : tooltip) lines.add(net.minecraft.network.chat.Component.literal(t).withStyle(net.minecraft.ChatFormatting.GRAY));
                        lines.add(net.minecraft.network.chat.Component.literal("Dyson Sphere Program").withStyle(net.minecraft.ChatFormatting.DARK_PURPLE));
                    }
                })
                .lang(name)
                .model(NonNullBiConsumer.noop())
                .register();
    }

    public static final ItemEntry<Item> SOLAR_SAIL = dsp("solar_sail", "Solar Sail", "Collect and concentrate light energy.");
    public static final ItemEntry<Item> DYSON_SPHERE_FRAME_COMPONENT = dsp("dyson_sphere_frame_component", "Dyson Sphere Frame Component",
            "Stellar gravity can't destroy these structures, even black hole.");
    public static final ItemEntry<Item> SMALL_LAUNCH_VEHICLE = dsp("small_launch_vehicle", "Small Launch Vehicle", "Subtle and sophisticated.");
    public static final ItemEntry<Item> EMPTY_SMALL_LAUNCH_VEHICLE = dsp("empty_small_launch_vehicle", "Empty Small Launch Vehicle",
            "Subtle and sophisticated but Empty.");
    public static final ItemEntry<Item> CRITICAL_PHOTON = dsp("critical_photon", "Critical Photon", "The future has arrived.");
    public static final ItemEntry<Item> STELLAR_CONSTRUCTION_FRAME_MATERIAL = dsp("stellar_construction_frame_material",
            "Stellar Construction Frame Material", "Perfect and expensive.");
    public static final ItemEntry<Item> ANTIMATTER = dsp("antimatter", "Antimatter", "The Other Side of Matter.");
    public static final ItemEntry<Item> ANTIMATTER_FUEL_ROD = dsp("antimatter_fuel_rod", "Antimatter Fuel Rod", "More...");
    public static final ItemEntry<Item> STRANGE_ANNIHILATION_FUEL_ROD = dsp("strange_annihilation_fuel_rod", "Strange Annihilation Fuel Rod",
            "Using strange matter as the main annihilation reaction raw material,",
            "the energy density and output power are greatly improved.");
    public static final ItemEntry<Item> CORE_ELEMENT = dsp("core_element", "Core Element",
            "Adding core elements to the singularization reaction of strange matter",
            "can slow down the singularization reaction",
            "and make it proceed in an orderly manner.");
    public static final ItemEntry<Item> ENERGY_SHARD = dsp("energy_shard", "Energy Shard", "A piece of pure energy, from dark...");
    public static final ItemEntry<Item> MATTER_RECOMBINATOR = dsp("matter_recombinator", "Matter Recombinator",
            "The fundamental unit of material manipulation at the scale of elementary particles.");
    public static final ItemEntry<Item> GRAVITATIONAL_LENS = dsp("gravitational_lens", "Gravitational Lens",
            "Its twisted and powerful gravitational field is shielded in a container.",
            "It is usually utilized to work and alter spatial structures,",
            "but that doesn't stop some people from taking it and focusing sunlight to light fires for fun.");

    /** Quantum Force Transformer catalysts (GT++). Not consumed; the stack size sets the parallels. */
    public static final java.util.Map<String, ItemEntry<Item>> QFT_CATALYSTS = new java.util.LinkedHashMap<>();

    static {
        String[][] cats = { { "platinum_group", "Platinum Group Catalyst" }, { "plastic_polymer", "Plastic Polymer Catalyst" },
                { "rubber_polymer", "Rubber Polymer Catalyst" }, { "adhesion_promoter", "Adhesion Promoter Catalyst" },
                { "tita_tungsten_indium", "Tita-Tungsten Indium Catalyst" }, { "radioactivity", "Radioactivity Catalyst" },
                { "rare_earth_group", "Rare-Earth Group Catalyst" }, { "simple_naquadah", "Simple Naquadah Catalyst" },
                { "advanced_naquadah", "Advanced Naquadah Catalyst" }, { "raw_intelligence", "Raw Intelligence Catalyst" },
                { "ultimate_plastic", "Ultimate Plasticizer Catalyst" },
                { "biological_intelligence", "Biological Intelligence Catalyst" },
                { "temporal_harmony", "Temporal Harmonizer Catalyst" } };
        for (String[] c : cats) {
            QFT_CATALYSTS.put(c[0], REGISTRATE.item(c[0] + "_catalyst", Item::new)
                    .lang(c[1]).model(NonNullBiConsumer.noop()).register());
        }
    }

    /** GT New Horizons' Raw Orbs: made in GregTech, soaked in the Blood Altar into Blood Orbs (tier 1-5 = LV-IV) */
    @SuppressWarnings("unchecked")
    public static final ItemEntry<Item>[] RAW_BLOOD_ORBS = new ItemEntry[5];
    static {
        String[] names = { "Weak", "Apprentice", "Magician", "Master", "Archmage" };
        for (int i = 0; i < 5; i++) RAW_BLOOD_ORBS[i] = REGISTRATE.item("raw_blood_orb_" + (i + 1), Item::new)
                .lang("Raw " + names[i] + " Blood Orb").model(NonNullBiConsumer.noop()).register();
    }


    // GT New Horizons items of the chains Bottled Chaos routes through (GT5-Unofficial / GTNH Core Mod textures)
    /** GT5-Unofficial MagMatter nanites (GTNA has every other tier): the top Bose-Einstein Condensate nanite */
    public static final ItemEntry<Item> MAGMATTER_NANITES = REGISTRATE.item("magmatter_nanites", Item::new)
            .lang("MagMatter Nanites").model(NonNullBiConsumer.noop()).register();
    public static final ItemEntry<Item> BIO_CELLS = REGISTRATE.item("bio_cells", Item::new)
            .lang("Bio Cells").model(NonNullBiConsumer.noop()).register();
    public static final ItemEntry<Item> KEVLAR_FIBER = REGISTRATE.item("kevlar_fiber", Item::new)
            .lang("Kevlar Fiber").model(NonNullBiConsumer.noop()).register();
    public static final ItemEntry<Item> WOVEN_KEVLAR = REGISTRATE.item("woven_kevlar", Item::new)
            .lang("Woven Kevlar").model(NonNullBiConsumer.noop()).register();
    public static final ItemEntry<Item> HEAVY_HELLISH_MUD = REGISTRATE.item("heavy_hellish_mud", Item::new)
            .lang("Heavy Hellish Mud").model(NonNullBiConsumer.noop()).register();
    public static final ItemEntry<Item> NETHERITE_SCRAP_SEED = REGISTRATE.item("netherite_scrap_seed", Item::new)
            .lang("Netherite Scrap Seed").model(NonNullBiConsumer.noop()).register();
    public static final ItemEntry<Item> BRITTLE_NETHERITE_SCRAP = REGISTRATE.item("brittle_netherite_scrap", Item::new)
            .lang("Brittle Netherite Scrap").model(NonNullBiConsumer.noop()).register();
    public static final ItemEntry<Item> NETHERITE_NANOPARTICLES = REGISTRATE.item("netherite_nanoparticles", Item::new)
            .lang("Netherite Nanoparticles").model(NonNullBiConsumer.noop()).register();
    public static final ItemEntry<Item> INTENSELY_BONDED_NETHERITE_NANOPARTICLES = REGISTRATE.item("intensely_bonded_netherite_nanoparticles", Item::new)
            .lang("Intensely Bonded Netherite Nanoparticles").model(NonNullBiConsumer.noop()).register();
    public static final ItemEntry<Item> HOT_NETHERITE_SCRAP = REGISTRATE.item("hot_netherite_scrap", Item::new)
            .lang("Hot Netherite Scrap").model(NonNullBiConsumer.noop()).register();
    public static final ItemEntry<Item> PRISMARINE_PRECIPITATE = REGISTRATE.item("prismarine_precipitate", Item::new)
            .lang("Prismarine Precipitate").model(NonNullBiConsumer.noop()).register();
    public static final ItemEntry<Item> PRISMATIC_CRYSTAL = REGISTRATE.item("prismatic_crystal", Item::new)
            .lang("Prismatic Crystal").model(NonNullBiConsumer.noop()).register();
    public static final ItemEntry<Item> TCETI_E_SEAWEED_EXTRACT = REGISTRATE.item("tceti_e_seaweed_extract", Item::new)
            .lang("T Ceti E Seaweed Extract").model(NonNullBiConsumer.noop()).register();

    public static final ItemEntry<Item> ACTIVATED_CARBON_FILTER_MESH = REGISTRATE.item("activated_carbon_filter_mesh", Item::new)
            .lang("Activated Carbon Filter Mesh").model(NonNullBiConsumer.noop()).register();
    public static final ItemEntry<com.omnicrox.gtaa.common.item.AngelRingItem> ANGEL_RING = REGISTRATE
            .item("angel_ring", com.omnicrox.gtaa.common.item.AngelRingItem::new)
            .lang("Angel Ring").model(NonNullBiConsumer.noop()).register();
    public static final ItemEntry<com.omnicrox.gtaa.common.item.StructureUpgrader> STRUCTURE_UPGRADER = REGISTRATE
            .item("structure_upgrader", com.omnicrox.gtaa.common.item.StructureUpgrader::new)
            .lang("Multiblock Configurator").model(NonNullBiConsumer.noop()).register();
    public static final ItemEntry<com.omnicrox.gtaa.common.item.InfernalSigilItem> ELITE_SIGIL = sigil("elite_sigil", "Rare Sigil",
            com.omnicrox.gtaa.common.infernal.InfernalMobs.Rank.ELITE);
    public static final ItemEntry<com.omnicrox.gtaa.common.item.InfernalSigilItem> ULTRA_SIGIL = sigil("ultra_sigil", "Ultra Sigil",
            com.omnicrox.gtaa.common.infernal.InfernalMobs.Rank.ULTRA);
    public static final ItemEntry<com.omnicrox.gtaa.common.item.InfernalSigilItem> INFERNAL_SIGIL = sigil("infernal_sigil", "Infernal Sigil",
            com.omnicrox.gtaa.common.infernal.InfernalMobs.Rank.INFERNAL);

    private static ItemEntry<com.omnicrox.gtaa.common.item.InfernalSigilItem> sigil(String id, String name,
                                                                                    com.omnicrox.gtaa.common.infernal.InfernalMobs.Rank rank) {
        return REGISTRATE.item(id, p -> new com.omnicrox.gtaa.common.item.InfernalSigilItem(rank, p))
                .lang(name).model(NonNullBiConsumer.noop()).register();
    }
    public static final ItemEntry<Item> QUARK_CREATION_CATALYST = REGISTRATE.item("quark_creation_catalyst", Item::new)
            .lang("Quark Creation Catalyst").model(NonNullBiConsumer.noop()).register();

    /** the MAX circuit: GregTech has the tag but nothing in the pack made one (the MAX hatches need them) */
    public static final ItemEntry<Item> MAX_CIRCUIT = REGISTRATE
            .<Item>item("max_universal_circuit", p -> new Item(p.rarity(net.minecraft.world.item.Rarity.EPIC)))
            .lang("MAX Universal Circuit").tag(com.gregtechceu.gtceu.data.recipe.CustomTags.MAX_CIRCUITS)
            .model(NonNullBiConsumer.noop()).register();

    /** GT5-Unofficial's Nuclear Star (texture from GT5-Unofficial, LGPL-3.0) */
    public static final ItemEntry<Item> NUCLEAR_STAR = REGISTRATE
            .<Item>item("nuclear_star", p -> new Item(p.rarity(net.minecraft.world.item.Rarity.EPIC)) {
                @Override
                public void appendHoverText(net.minecraft.world.item.ItemStack stack, net.minecraft.world.level.Level level,
                                            java.util.List<net.minecraft.network.chat.Component> tooltip,
                                            net.minecraft.world.item.TooltipFlag flag) {
                    tooltip.add(net.minecraft.network.chat.Component.literal("§7By the powers of Greg, I command this star to be really hot."));
                }

                @Override
                public boolean isFoil(net.minecraft.world.item.ItemStack stack) {
                    return true;
                }
            })
            .lang("Nuclear Star").model(NonNullBiConsumer.noop()).register();


    // ---------------- GTNH's Cosmic and Transcendent circuits (textures from GT5-Unofficial, LGPL-3.0) ----------------
    private static ItemEntry<Item> circuit(String id, String name, String tierLine,
                                           net.minecraft.tags.TagKey<Item> tag) {
        var b = REGISTRATE.<Item>item(id, p -> new Item(p.rarity(net.minecraft.world.item.Rarity.EPIC)) {
            @Override
            public void appendHoverText(net.minecraft.world.item.ItemStack stack, net.minecraft.world.level.Level level,
                                        java.util.List<net.minecraft.network.chat.Component> tooltip,
                                        net.minecraft.world.item.TooltipFlag flag) {
                tooltip.add(net.minecraft.network.chat.Component.literal(tierLine));
            }
        }).lang(name).model(NonNullBiConsumer.noop());
        if (tag != null) b = b.tag(tag);
        return b.register();
    }

    public static final ItemEntry<Item> COSMIC_CIRCUIT_BOARD = circuit("cosmic_circuit_board", "Cosmic Circuit Board",
            "§7A board woven from the fabric of space", null);
    public static final ItemEntry<Item> COSMIC_PROCESSOR = circuit("cosmic_processor", "Cosmic Processor",
            "§7A §5UIV§7 circuit", com.gregtechceu.gtceu.data.recipe.CustomTags.UIV_CIRCUITS);
    public static final ItemEntry<Item> COSMIC_ASSEMBLY = circuit("cosmic_assembly", "Cosmic Assembly",
            "§7A §4UXV§7 circuit", com.gregtechceu.gtceu.data.recipe.CustomTags.UXV_CIRCUITS);
    public static final ItemEntry<Item> COSMIC_COMPUTER = circuit("cosmic_computer", "Cosmic Supercomputer",
            "§7An §9OpV§7 circuit", com.gregtechceu.gtceu.data.recipe.CustomTags.OpV_CIRCUITS);
    public static final ItemEntry<Item> COSMIC_MAINFRAME = circuit("cosmic_mainframe", "Cosmic Mainframe",
            "§7A §cMAX§7 circuit", com.gregtechceu.gtceu.data.recipe.CustomTags.MAX_CIRCUITS);
    public static final ItemEntry<Item> TRANSCENDENT_CIRCUIT_BOARD = circuit("transcendent_circuit_board",
            "Transcendent Circuit Board", "§7Exists slightly outside of time", null);
    public static final ItemEntry<Item> TRANSCENDENT_PROCESSOR = circuit("transcendent_processor", "Transcendent Processor",
            "§7A §4UXV§7 circuit", com.gregtechceu.gtceu.data.recipe.CustomTags.UXV_CIRCUITS);
    public static final ItemEntry<Item> TRANSCENDENT_ASSEMBLY = circuit("transcendent_assembly", "Transcendent Assembly",
            "§7An §9OpV§7 circuit", com.gregtechceu.gtceu.data.recipe.CustomTags.OpV_CIRCUITS);
    public static final ItemEntry<Item> TRANSCENDENT_COMPUTER = circuit("transcendent_computer", "Transcendent Supercomputer",
            "§7A §cMAX§7 circuit", com.gregtechceu.gtceu.data.recipe.CustomTags.MAX_CIRCUITS);
    public static final ItemEntry<Item> TRANSCENDENT_MAINFRAME = circuit("transcendent_mainframe", "Transcendent Mainframe",
            "§7A §cMAX§7 circuit, the last one there is", com.gregtechceu.gtceu.data.recipe.CustomTags.MAX_CIRCUITS);

    public static final ItemEntry<Item> SPIRE_LIGHTNING_ROD = REGISTRATE.item("spire_lightning_rod", Item::new)
            .lang("Spire Lightning Rod").model(NonNullBiConsumer.noop()).register();

    public static final ItemEntry<Item> BLACK_HOLE_SEED = REGISTRATE.item("black_hole_seed", Item::new)
            .lang("Black Hole Seed").model(NonNullBiConsumer.noop()).register();
    public static final ItemEntry<Item> BLACK_HOLE_COLLAPSER = REGISTRATE.item("black_hole_collapser", Item::new)
            .lang("Black Hole Collapser").model(NonNullBiConsumer.noop()).register();

    // ---- Time in a Bottle and Eternity Bottle (see TimeBottleItem) ----
    public static final ItemEntry<com.omnicrox.gtaa.common.timebottle.TimeBottleItem> TIME_IN_A_BOTTLE = REGISTRATE
            .item("time_in_a_bottle", p -> new com.omnicrox.gtaa.common.timebottle.TimeBottleItem(p, false))
            .lang("Time in a Bottle").model(NonNullBiConsumer.noop()).register();
    public static final ItemEntry<com.omnicrox.gtaa.common.timebottle.TimeBottleItem> ETERNITY_BOTTLE = REGISTRATE
            .item("eternity_bottle", p -> new com.omnicrox.gtaa.common.timebottle.TimeBottleItem(p, true))
            .lang("Eternity Bottle").model(NonNullBiConsumer.noop()).register();

    static {
        REGISTRATE.addRawLang("entity.gtapexadditions.time_accelerator", "Time Acceleration");
    }

    public static void init() {}

    // ---------------- Bottled Chaos (Twist Space Technology, GPL-3.0) ----------------
    /** credential frames by capacity: 1, 4, 16, 64, 256, 1024 */
    public static final java.util.List<ItemEntry<com.omnicrox.gtaa.common.item.BottledChaosCredentialItem>> BOTTLED_CHAOS_CREDENTIALS = new java.util.ArrayList<>();

    static {
        for (int t = 0; t <= com.omnicrox.gtaa.common.item.BottledChaosCredentialItem.MAX_TIER; t++) {
            final int tier = t;
            int cap = com.omnicrox.gtaa.common.item.BottledChaosCredentialItem.capacityOfTier(t);
            BOTTLED_CHAOS_CREDENTIALS.add(REGISTRATE
                    .item("bottled_chaos_credential_frame_" + cap, p -> new com.omnicrox.gtaa.common.item.BottledChaosCredentialItem(p, tier))
                    .lang("Bottled Chaos Credential Frame " + cap).model(NonNullBiConsumer.noop()).register());
        }
    }

    public static final ItemEntry<com.omnicrox.gtaa.common.item.BottledChaosMachineModuleItem> BOTTLED_CHAOS_MODULE = REGISTRATE
            .item("bottled_chaos_machine_structure_module", com.omnicrox.gtaa.common.item.BottledChaosMachineModuleItem::new)
            .lang("Bottled Chaos Machine Structure Module").model(NonNullBiConsumer.noop()).register();

    // GT++'s spawn egg colours
    public static final ItemEntry<net.minecraftforge.common.ForgeSpawnEggItem> STABALLOY_CONSTRUCT_SPAWN_EGG = REGISTRATE.item("staballoy_construct_spawn_egg",
            p -> new net.minecraftforge.common.ForgeSpawnEggItem(com.omnicrox.gtaa.common.entity.GTAAEntities.STABALLOY_CONSTRUCT, 0x14C814, 0x141414, p))
            .lang("Staballoy Construct Spawn Egg").model(NonNullBiConsumer.noop()).register();
    public static final ItemEntry<net.minecraftforge.common.ForgeSpawnEggItem> INFECTED_ZEALOT_SPAWN_EGG = REGISTRATE.item("infected_zealot_spawn_egg",
            p -> new net.minecraftforge.common.ForgeSpawnEggItem(com.omnicrox.gtaa.common.entity.GTAAEntities.INFECTED_ZEALOT, 0x28B428, 0x4B4B4B, p))
            .lang("Infected Zealot Spawn Egg").model(NonNullBiConsumer.noop()).register();

    static {
        var L = REGISTRATE;
        L.addRawLang("item.gtapexadditions.bottled_chaos_credential.bound", "Bottled Chaos Credential %s");
        L.addRawLang("gtapexadditions.bottled_chaos.credential.capacity", "Capacity: %s/%s");
        L.addRawLang("gtapexadditions.bottled_chaos.credential.empty", "Write routes onto it in the controller's credential injection area.");
        L.addRawLang("gtapexadditions.bottled_chaos.module.empty", "Place an empty module in the controller's packaging area to package a structure.");
        L.addRawLang("gtapexadditions.bottled_chaos.module.machine", "%s x %s");
        L.addRawLang("gtapexadditions.bottled_chaos.module.speed", "Stacking speed: x%s (%s more structures for the next step)");
        L.addRawLang("gtapexadditions.bottled_chaos.module.heat", "Recipe heat limit: %s K");
        L.addRawLang("gtapexadditions.bottled_chaos.module.circuit", "Circuit parameter: %s");
        L.addRawLang("gtapexadditions.bottled_chaos.module.shift", "%s kinds of construction material inside (advanced tooltips, F3+H, list them)");
        for (var r : com.omnicrox.gtaa.common.bottledchaos.CredentialModel.routes()) L.addRawLang(r.translationKey(), r.english());
        String pk = "gtapexadditions.bottled_chaos.packaging.";
        L.addRawLang(pk + "not_blank", "Needs a blank structure module: a filled one cannot be topped up.");
        L.addRawLang(pk + "no_controller", "No machine controller among the inputs.");
        L.addRawLang(pk + "two_machines", "Two kinds of machine at once: %s and %s. One kind per module.");
        L.addRawLang(pk + "two_hatches", "Two kinds of Parallel Hatch at once. One kind per module.");
        L.addRawLang(pk + "hatch_count", "%s Parallel Hatches for %s machines: one per machine, or none.");
        L.addRawLang(pk + "circuit_range", "The circuits add up to more than the parameter can hold.");
        L.addRawLang(pk + "no_structure", "%s has no structure this controller can read.");
        L.addRawLang(pk + "amount", "%s: the batch needs exactly %s, there are %s.");
        L.addRawLang(pk + "extra", "%s is not part of this machine.");
    }
}
