package com.omnicrox.gtaa.common.data;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.recipe.GTRecipeSerializer;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.lowdragmc.lowdraglib.gui.texture.ProgressTexture;
import com.omnicrox.gtaa.GTAA;
import net.minecraft.core.registries.BuiltInRegistries;

public class GTAARecipeTypes {

    /** Recipe data key: minimum Space Assembler module tier (1-3). */
    public static final String MODULE_TIER = "module_tier";

    public static GTRecipeType SPACE_ASSEMBLER;
    public static GTRecipeType FISHING_POND, ARCHITECTURE_FABRICATOR;
    public static GTRecipeType SPACE_MINING;
    public static GTRecipeType SPACE_PUMPING;
    public static GTRecipeType DSP_LAUNCH;
    public static GTRecipeType DSP_RECEIVE;
    /** Hero Fabricator: suits; data hf_tier = the tower tier needed */
    public static GTRecipeType HERO_FABRICATION;
    public static GTRecipeType QUANTUM_INVERSION;
    public static GTRecipeType NAQUADAH_FUEL_REFINERY;
    public static GTRecipeType NAQUADAH_REACTOR;
    public static GTRecipeType HYPER_NAQUADAH_REACTOR;
    public static GTRecipeType FUEL_REFINING_COMPLEX;
    public static GTRecipeType COMPONENT_ASSEMBLY_LINE;
    public static GTRecipeType QUANTUM_FORCE_TRANSFORMER;
    /** index 1..8 */
    public static final GTRecipeType[] PURIFICATION = new GTRecipeType[9];
    public static GTRecipeType PURIFICATION_PLANT;
    public static GTRecipeType ENTITY_CRUSHER;
    public static GTRecipeType SOURCE_CHAMBER;
    public static GTRecipeType TARGET_CHAMBER;
    public static GTRecipeType BEAM_CRAFTER;
    public static GTRecipeType LARGE_HADRON_COLLIDER;
    public static GTRecipeType MIRACLE_TOP;
    public static GTRecipeType MAXWELL_MAKER;
    public static GTRecipeType INDUSTRIAL_ROCK_BREAKER;
    public static GTRecipeType SUPER_WATER_PURIFIER;
    public static GTRecipeType ELECTRIC_IMPLOSION;
    public static GTRecipeType NEUTRONIUM_COMPRESSION;
    public static GTRecipeType CULTIVATION;
    public static GTRecipeType SEED_SYNTHESIS;
    public static GTRecipeType MANA_NEXUS;
    public static GTRecipeType MATTER_FABRICATOR;
    public static GTRecipeType NETHER_INTERFACE;
    public static GTRecipeType LIBRARY_OF_RUINA;
    public static GTRecipeType BLOODY_HELL;
    public static GTRecipeType LASER_METEOR_MINER;
    public static GTRecipeType SINGULARITY_DATA_HUB;
    public static GTRecipeType STRANGE_MATTER_AGGREGATOR;
    public static GTRecipeType MASS_FABRICATOR_GENESIS;
    public static GTRecipeType MICRO_SPACETIME;
    /** Bose-Einstein Condensate: entangling (source fluid -> condensate) and Teleportation Node crafting */
    public static GTRecipeType CONDENSATE_GENERATOR;
    public static GTRecipeType CONDENSATE_ASSEMBLY;
    public static com.omnicrox.gtaa.api.DefcRecipeType DRACONIC_FUSION;
    public static com.omnicrox.gtaa.api.ExtremeCraftingRecipeType EXTREME_CRAFTING;

    private static String beamCrafterLine(int particle, int amount) {
        var p = com.omnicrox.gtaa.common.beamline.Particle.byId(particle);
        return String.format("%,d", amount) + " x " + net.minecraft.network.chat.Component.translatable(p.translationKey()).getString()
                + " " + p.getShortName();
    }

    private static GTRecipeType register(String name, String group, String english) {
        GTAA.REGISTRATE.addRawLang(GTAA.MOD_ID + "." + name, english);
        var type = new GTRecipeType(GTAA.id(name), group);
        GTRegistries.register(BuiltInRegistries.RECIPE_TYPE, type.registryName, type);
        GTRegistries.register(BuiltInRegistries.RECIPE_SERIALIZER, type.registryName, new GTRecipeSerializer());
        GTRegistries.RECIPE_TYPES.register(type.registryName, type);
        return type;
    }

    public static void init() {
        // GT5U fishPondRecipes (Zhuhai - Fishing Port): circuit 14 fish / 15 junk / 16 treasure
        FISHING_POND = register("fishing_pond", "multiblock", "Fishing Pond")
                .setMaxIOSize(1, 25, 0, 0).setEUIO(IO.IN)
                .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, ProgressTexture.FillDirection.LEFT_TO_RIGHT);
        // GTAA's Architecture Fabricator: RE:Architecture Craft shapes and Chipped variants (built by the machine)
        ARCHITECTURE_FABRICATOR = register("architecture_fabricator", "multiblock", "Architecture Fabrication")
                .setMaxIOSize(1, 1, 0, 0)
                .setEUIO(IO.IN)
                .setProgressBar(GuiTextures.PROGRESS_BAR_SLICE, ProgressTexture.FillDirection.LEFT_TO_RIGHT)
                .setSound(com.gregtechceu.gtceu.common.data.GTSoundEntries.CUT);
        SOURCE_CHAMBER = register("source_chamber", "multiblock", "Source Chamber")
                .setMaxIOSize(1, 1, 1, 0)
                .setEUIO(IO.IN)
                .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, ProgressTexture.FillDirection.LEFT_TO_RIGHT)
                .addDataInfo(d -> d.contains("beam_particle") ? net.minecraft.network.chat.Component.translatable(
                        com.omnicrox.gtaa.common.beamline.Particle.byId(d.getInt("beam_particle")).translationKey()).getString()
                        + " " + com.omnicrox.gtaa.common.beamline.Particle.byId(d.getInt("beam_particle")).getShortName() : "")
                .addDataInfo(d -> "Up to " + String.format("%,.0f", d.getFloat("beam_max_energy")) + " keV")
                .addDataInfo(d -> "Amount " + d.getInt("beam_rate") + ", focus " + d.getFloat("beam_focus"))
                .addDataInfo(d -> "More voltage: more energy, not speed");
        TARGET_CHAMBER = register("target_chamber", "multiblock", "Target Chamber")
                .setMaxIOSize(2, 1, 0, 0)
                .setEUIO(IO.IN)
                .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, ProgressTexture.FillDirection.LEFT_TO_RIGHT)
                .addDataInfo(d -> d.contains("tc_particle") ? net.minecraft.network.chat.Component.translatable(
                        com.omnicrox.gtaa.common.beamline.Particle.byId(d.getInt("tc_particle")).translationKey()).getString()
                        + " " + com.omnicrox.gtaa.common.beamline.Particle.byId(d.getInt("tc_particle")).getShortName()
                        + ": " + String.format("%,d", d.getInt("tc_amount")) + " needed" : "")
                .addDataInfo(d -> "Energy " + GTAAItems.ev(d.getFloat("tc_min_energy")) + " to " + GTAAItems.ev(d.getFloat("tc_max_energy")))
                .addDataInfo(d -> "Focus " + (int) d.getFloat("tc_min_focus") + " or better")
                .addDataInfo(d -> "Time: amount / beam amount x 5 s");
        BEAM_CRAFTER = register("beam_crafter", "multiblock", "Beam Crafter")
                .setMaxIOSize(3, 2, 2, 1)
                .setEUIO(IO.IN)
                .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, ProgressTexture.FillDirection.LEFT_TO_RIGHT)
                .addDataInfo(d -> d.contains("bc_particle_a") ? beamCrafterLine(d.getInt("bc_particle_a"), d.getInt("bc_amount_a")) : "")
                .addDataInfo(d -> d.contains("bc_particle_b") ? beamCrafterLine(d.getInt("bc_particle_b"), d.getInt("bc_amount_b")) : "")
                .addDataInfo(d -> "Time: as fast as the particles arrive");
        // information only: which particles each module's hatches can give
        LARGE_HADRON_COLLIDER = register("large_hadron_collider", "multiblock", "Large Hadron Collider")
                .setMaxIOSize(1, 8, 0, 0)
                .setEUIO(IO.IN)
                .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, ProgressTexture.FillDirection.LEFT_TO_RIGHT)
                .addDataInfo(d -> "Collider mode, with this module built")
                .addDataInfo(d -> "A particle appears once the collision energy")
                .addDataInfo(d -> "(twice the beam's) reaches its rest mass");
        SPACE_ASSEMBLER = register("space_assembler", "multiblock", "Space Assembler")
                .setMaxIOSize(16, 1, 4, 0)
                .setEUIO(IO.IN)
                .setProgressBar(GuiTextures.PROGRESS_BAR_ASSEMBLER, ProgressTexture.FillDirection.LEFT_TO_RIGHT)
                .setMaxTooltips(4);
        SPACE_MINING = register("space_mining", "multiblock", "Space Mining")
                .setMaxIOSize(2, 9, 1, 0)
                .setEUIO(IO.IN)
                .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, ProgressTexture.FillDirection.LEFT_TO_RIGHT)
                .setMaxTooltips(4);
        SPACE_PUMPING = register("space_pumping", "multiblock", "Space Pumping")
                .setMaxIOSize(1, 0, 0, 1)
                .setEUIO(IO.IN)
                .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, ProgressTexture.FillDirection.LEFT_TO_RIGHT)
                .setMaxTooltips(4);
        HERO_FABRICATION = register("hero_fabrication", "multiblock", "Hero Fabrication")
                .setMaxIOSize(16, 1, 2, 0)
                .setEUIO(IO.IN)
                .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, ProgressTexture.FillDirection.LEFT_TO_RIGHT)
                .addDataInfo(data -> data.getInt("hf_tier") > 0 ? "Hero Tower tier: " + data.getInt("hf_tier") : "")
                .setMaxTooltips(4);
        DSP_LAUNCH = register("dsp_launch", "multiblock", "Dyson Sphere Program: Launch Site")
                .setMaxIOSize(1, 1, 0, 0)
                .setEUIO(IO.IN)
                .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, ProgressTexture.FillDirection.LEFT_TO_RIGHT)
                .setMaxTooltips(4);
        DSP_RECEIVE = register("dsp_receive", "multiblock", "Dyson Sphere Program: Receiving Station")
                .setMaxIOSize(0, 1, 0, 0)
                .setEUIO(IO.OUT)
                .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, ProgressTexture.FillDirection.LEFT_TO_RIGHT)
                .setMaxTooltips(4);
        NAQUADAH_FUEL_REFINERY = register("naquadah_fuel_refinery", "multiblock", "Naquadah Fuel Refinery")
                .setMaxIOSize(4, 0, 4, 1)
                .setEUIO(IO.IN)
                .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, ProgressTexture.FillDirection.LEFT_TO_RIGHT)
                .addDataInfo(d -> "Needs Field Restriction Coil T" + d.getInt("nfr_coil_tier"))
                .setMaxTooltips(4);
        NAQUADAH_REACTOR = register("naquadah_reactor", "multiblock", "Large Naquadah Reactor")
                .setMaxIOSize(0, 0, 1, 1)
                .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, ProgressTexture.FillDirection.LEFT_TO_RIGHT)
                .addDataInfo(d -> "Base output: " + com.omnicrox.apexlib.util.ApexFormat.num(d.getLong("lnr_output")) + " EU/t")
                .setMaxTooltips(4);
        HYPER_NAQUADAH_REACTOR = register("hyper_naquadah_reactor", "multiblock", "Hyper Naquadah Reaction")
                .setMaxIOSize(0, 0, 2, 1)
                .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, ProgressTexture.FillDirection.LEFT_TO_RIGHT)
                .addDataInfo(d -> "Output: " + com.omnicrox.apexlib.util.ApexFormat.num(d.getLong("hnr_power")) + " EU/t per parallel")
                .addDataInfo(d -> d.getInt("hnr_tier") >= 2 ? "Needs the Advanced Hyper Naquadah Reactor" : "Hyper or Advanced Hyper Naquadah Reactor")
                .setMaxTooltips(4);
        FUEL_REFINING_COMPLEX = register("fuel_refining_complex", "multiblock", "Fuel Refining Complex")
                .setMaxIOSize(3, 0, 8, 1)
                .setEUIO(IO.IN)
                .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, ProgressTexture.FillDirection.LEFT_TO_RIGHT)
                .addDataInfo(d -> "Heat: " + com.omnicrox.apexlib.util.ApexFormat.num(d.getInt("frc_heat")) + " K")
                .addDataInfo(d -> "Needs Field Restriction Coil T" + d.getInt("nfr_coil_tier"))
                .setMaxTooltips(4);
        COMPONENT_ASSEMBLY_LINE = register("component_assembly_line", "multiblock", "Component Assembly Line")
                .setMaxIOSize(16, 1, 6, 0)
                .setEUIO(IO.IN)
                .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, ProgressTexture.FillDirection.LEFT_TO_RIGHT)
                .addDataInfo(d -> "Casing tier: " + com.gregtechceu.gtceu.api.GTValues.VN[Math.max(1, Math.min(13, d.getInt("coal_casing_tier")))])
                .setMaxTooltips(4);
        QUANTUM_FORCE_TRANSFORMER = register("quantum_force_transformer", "multiblock", "Quantum Force Transformer")
                .setMaxIOSize(6, 6, 6, 6)
                .setEUIO(IO.IN)
                .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, ProgressTexture.FillDirection.LEFT_TO_RIGHT)
                .addDataInfo(d -> "Manipulator tier " + d.getInt("qft_tier") + ", focus tier " + d.getInt("qft_focus"))
                .addDataInfo(d -> "Catalyst: " + d.getString("qft_catalyst").replace("gtapexadditions:", ""))
                .setMaxTooltips(6);
        String[] unit = { "", "Clarifier", "Ozonation", "Flocculation", "pH Adjustment", "Extreme Temperature Fluctuation",
                "High Energy Laser Purification", "Residual Decontaminant Degasser", "Absolute Baryonic Perfection" };
        for (int g = 1; g <= 8; g++) {
            PURIFICATION[g] = register("purification_grade_" + g, "multiblock", "Purification: " + unit[g])
                    .setMaxIOSize(9, 4, 4, 2)
                    .setEUIO(IO.IN)
                    .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, ProgressTexture.FillDirection.LEFT_TO_RIGHT)
                    .addDataInfo(d -> "Base success chance: " + d.getInt("pur_chance") + "%")
                    .setMaxTooltips(4);
        }
        PURIFICATION_PLANT = register("purification_plant", "multiblock", "Water Purification Plant")
                .setMaxIOSize(0, 0, 0, 0).setEUIO(IO.IN);
        INDUSTRIAL_ROCK_BREAKER = register("industrial_rock_breaker", "multiblock", "Industrial Rock Breaker")
                .setMaxIOSize(2, 1, 0, 0)
                .setEUIO(IO.IN)
                .setProgressBar(GuiTextures.PROGRESS_BAR_MACERATE, ProgressTexture.FillDirection.LEFT_TO_RIGHT);
        SUPER_WATER_PURIFIER = register("super_water_purifier", "multiblock", "Super Water Purifier")
                .setMaxIOSize(1, 0, 1, 1)
                .setEUIO(IO.IN)
                .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, ProgressTexture.FillDirection.LEFT_TO_RIGHT);
        ELECTRIC_IMPLOSION = register("electric_implosion", "multiblock", "Electric Implosion Compressor")
                .setMaxIOSize(6, 2, 1, 0)
                .setEUIO(IO.IN)
                .setProgressBar(GuiTextures.PROGRESS_BAR_COMPRESS, ProgressTexture.FillDirection.LEFT_TO_RIGHT)
                .addCustomRecipeLogic(com.omnicrox.gtaa.common.recipe.ElectricImplosionLogic.INSTANCE);
        NEUTRONIUM_COMPRESSION = register("neutronium_compression", "multiblock", "Neutronium Compressor")
                .setMaxIOSize(2, 1, 0, 0)
                .setEUIO(IO.IN)
                .setProgressBar(GuiTextures.PROGRESS_BAR_COMPRESS, ProgressTexture.FillDirection.LEFT_TO_RIGHT)
                .addCustomRecipeLogic(com.omnicrox.gtaa.common.recipe.NeutroniumCompressionLogic.INSTANCE);
        MICRO_SPACETIME = register("micro_spacetime_fabricatorio", "multiblock", "Micro SpaceTime Fabricatorio")
                .setMaxIOSize(6, 3, 3, 2).setEUIO(IO.IN)
                .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, ProgressTexture.FillDirection.LEFT_TO_RIGHT);
        CONDENSATE_GENERATOR = register("bec_condensate_entangling", "multiblock", "Condensate Entangling")
                .setMaxIOSize(0, 0, 1, 1).setEUIO(IO.IN)
                .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, ProgressTexture.FillDirection.LEFT_TO_RIGHT)
                .addDataInfo(data -> "Goes straight into the BEC network's Containment Fields");
        CONDENSATE_ASSEMBLY = register("bec_condensate_assembly", "multiblock", "Condensate Assembly")
                .setMaxIOSize(16, 1, 6, 0).setEUIO(IO.IN)
                .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, ProgressTexture.FillDirection.LEFT_TO_RIGHT)
                .addDataInfo(data -> {
                    int[] t = data.getIntArray(com.omnicrox.gtaa.common.machine.multiblock.bec.TeleportationNodeMachine.NANITES_KEY);
                    if (t.length == 0) return "";
                    StringBuilder b = new StringBuilder("Nanite tiers per slot:");
                    for (int o : t) b.append(' ').append(com.omnicrox.gtaa.common.bec.NaniteTier.VALUES[Math.max(0, Math.min(11, o))].tier);
                    return b.toString();
                })
                .addDataInfo(data -> "Condensate comes from the Observation Array's network")
                .addDataInfo(data -> "EU/t is paid by the Observation Array; no overclocks");
        LIBRARY_OF_RUINA = register("library_of_ruina", "multiblock", "Eternal Twilight")
                .setMaxIOSize(1, 9, 0, 0).setEUIO(IO.IN)
                .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, ProgressTexture.FillDirection.LEFT_TO_RIGHT)
                .addDataInfo(data -> "The trophy is not used up");
        NETHER_INTERFACE = register("nether_interface", "multiblock", "Nether Interface")
                .setMaxIOSize(1, 9, 1, 1).setEUIO(IO.IN)
                .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, ProgressTexture.FillDirection.LEFT_TO_RIGHT);
        MATTER_FABRICATOR = register("matter_fabricator", "multiblock", "Matter Fabricator")
                .setMaxIOSize(2, 1, 0, 1)
                .setEUIO(IO.IN)
                .setProgressBar(GuiTextures.PROGRESS_BAR_MASS_FAB, ProgressTexture.FillDirection.LEFT_TO_RIGHT)
                .addDataInfo(data -> "Any ingot or gem works (a block counts as 9)")
                .addCustomRecipeLogic(com.omnicrox.gtaa.common.recipe.MatterFabricationLogic.INSTANCE);
        BLOODY_HELL = register("bloody_hell", "multiblock", "Bloody Hell")
                .setMaxIOSize(9, 1, 1, 0).setEUIO(IO.IN)
                .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, ProgressTexture.FillDirection.LEFT_TO_RIGHT)
                .addDataInfo(data -> data.getInt("bh_altar") > 0 ? "Altar tier: " + data.getInt("bh_altar") : "")
                .addDataInfo(data -> data.getInt("bh_orb") > 0 ? "Blood Orb tier: " + data.getInt("bh_orb") : "");
        LASER_METEOR_MINER = register("laser_meteor_miner", "multiblock", "Laser Meteor Miner")
                .setMaxIOSize(0, 0, 0, 0).setEUIO(IO.IN);
        SINGULARITY_DATA_HUB = register("singularity_data_hub", "multiblock", "Singularity Data Hub")
                .setMaxIOSize(0, 0, 0, 0).setEUIO(IO.IN);
        // shown in JEI only: the machine runs its own logic
        STRANGE_MATTER_AGGREGATOR = register("strange_matter_aggregator", "multiblock", "Strange Matter Aggregator")
                .setMaxIOSize(6, 1, 1, 0).setEUIO(IO.IN).setMaxTooltips(4);
        MASS_FABRICATOR_GENESIS = register("mass_fabricator_genesis", "multiblock", "Mass Fabricator Genesis")
                .setMaxIOSize(1, 0, 0, 1).setEUIO(IO.IN)
                .setProgressBar(GuiTextures.PROGRESS_BAR_MASS_FAB, ProgressTexture.FillDirection.LEFT_TO_RIGHT);
        ENTITY_CRUSHER = register("extreme_entity_crusher", "multiblock", "Extreme Entity Crusher")
                .setMaxIOSize(0, 0, 0, 0).setEUIO(IO.IN);
        MIRACLE_TOP = register("miracle_top", "multiblock", "Miracle Top")
                .setMaxIOSize(16, 1, 8, 1).setEUIO(IO.IN)
                .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, ProgressTexture.FillDirection.LEFT_TO_RIGHT)
                .addDataInfo(data -> "No parallels, no overclocks: only more rings make it faster")
                .addDataInfo(data -> "Original recipe idea: Twist Space Technology");
        QUANTUM_INVERSION = register("quantum_inversion", "multiblock", "Quantum Inversion")
                .setMaxIOSize(2, 2, 1, 1).setEUIO(IO.IN)
                .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, ProgressTexture.FillDirection.LEFT_TO_RIGHT)
                .addDataInfo(data -> "Miracle Top's second mode (Twist Space Technology)");
        MAXWELL_MAKER = register("maxwell_maker", "multiblock", "Maxwell Maker")
                .setMaxIOSize(6, 1, 0, 0).setEUIO(IO.IN)
                .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, ProgressTexture.FillDirection.LEFT_TO_RIGHT)
                .addDataInfo(data -> "That is about 185 days. He will not be rushed.");
        CULTIVATION = register("mystical_cultivation_array", "multiblock", "Mystical Cultivation Array")
                .setMaxIOSize(1, 2, 1, 0).setEUIO(IO.IN)
                .addDataInfo(data -> "Shown for plain soil; better farmland multiplies it")
                .addDataInfo(data -> "Seeds aren't used up; real drops follow the crop");
        MANA_NEXUS = register("mana_nexus", "multiblock", "Alfheim Teleportation Array")
                .setMaxIOSize(16, 4, 1, 0).setEUIO(IO.IN)
                .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, ProgressTexture.FillDirection.LEFT_TO_RIGHT)
                .addDataInfo(data -> data.getLong("mana") > 0 ? "Mana: " + com.omnicrox.apexlib.util.ApexFormat.num(data.getLong("mana")) : "");
        SEED_SYNTHESIS = register("seed_synthesizer", "electric", "Seed Synthesizer")
                .setMaxIOSize(9, 1, 0, 0).setEUIO(IO.IN)
                .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, ProgressTexture.FillDirection.LEFT_TO_RIGHT)
                .setSound(com.gregtechceu.gtceu.common.data.GTSoundEntries.SCIENCE);
        GTAA.REGISTRATE.addRawLang(GTAA.MOD_ID + ".draconic_fusion_crafter", "Draconic Fusion Crafting");
        // beamline particles (Large Hadron Collider port)
        GTAA.REGISTRATE.addRawLang("subtitles.gtapexadditions.lhc_spin_up", "Collider spins up");
        GTAA.REGISTRATE.addRawLang("gtapexadditions.particle.photon", "Photon");
        GTAA.REGISTRATE.addRawLang("gtapexadditions.particle.zboson", "Z Boson");
        GTAA.REGISTRATE.addRawLang("gtapexadditions.particle.wboson", "W Boson");
        GTAA.REGISTRATE.addRawLang("gtapexadditions.particle.higgs", "Higgs Boson");
        GTAA.REGISTRATE.addRawLang("gtapexadditions.particle.graviton", "Graviton");
        GTAA.REGISTRATE.addRawLang("gtapexadditions.particle.electron", "Electron");
        GTAA.REGISTRATE.addRawLang("gtapexadditions.particle.muon", "Muon");
        GTAA.REGISTRATE.addRawLang("gtapexadditions.particle.tau", "Tau");
        GTAA.REGISTRATE.addRawLang("gtapexadditions.particle.electron_neutrino", "Electron Neutrino");
        GTAA.REGISTRATE.addRawLang("gtapexadditions.particle.muon_neutrino", "Muon Neutrino");
        GTAA.REGISTRATE.addRawLang("gtapexadditions.particle.tau_neutrino", "Tau Neutrino");
        GTAA.REGISTRATE.addRawLang("gtapexadditions.particle.proton", "Proton");
        GTAA.REGISTRATE.addRawLang("gtapexadditions.particle.neutron", "Neutron");
        GTAA.REGISTRATE.addRawLang("gtapexadditions.particle.lambda", "Lambda Baryon");
        GTAA.REGISTRATE.addRawLang("gtapexadditions.particle.omega", "Omega Baryon");
        GTAA.REGISTRATE.addRawLang("gtapexadditions.particle.eta", "Eta Meson");
        GTAA.REGISTRATE.addRawLang("gtapexadditions.particle.jpsi", "J/Psi Meson");
        GTAA.REGISTRATE.addRawLang("gtapexadditions.particle.upsilon", "Upsilon Meson");
        GTAA.REGISTRATE.addRawLang("gtapexadditions.particle.alpha", "Alpha Particle");
        GTAA.REGISTRATE.addRawLang("gtapexadditions.particle.glueball", "Glueball");
        GTAA.REGISTRATE.addRawLang("gtapexadditions.particle.pion", "Pion");
        GTAAModdedTypes.init();
        DRACONIC_FUSION = new com.omnicrox.gtaa.api.DefcRecipeType(GTAA.id("draconic_fusion_crafter"), "multiblock");
        GTRegistries.register(BuiltInRegistries.RECIPE_TYPE, DRACONIC_FUSION.registryName, DRACONIC_FUSION);
        GTRegistries.register(BuiltInRegistries.RECIPE_SERIALIZER, DRACONIC_FUSION.registryName, new GTRecipeSerializer());
        GTRegistries.RECIPE_TYPES.register(DRACONIC_FUSION.registryName, DRACONIC_FUSION);
        DRACONIC_FUSION.setMaxIOSize(18, 1, 0, 0).setEUIO(IO.IN)
                .setProgressBar(com.gregtechceu.gtceu.api.gui.GuiTextures.PROGRESS_BAR_FUSION,
                        com.lowdragmc.lowdraglib.gui.texture.ProgressTexture.FillDirection.LEFT_TO_RIGHT)
                .addDataInfo(data -> "Fusion casing tier: " + data.getInt(com.omnicrox.gtaa.api.DefcRecipeType.TIER_KEY));
        EXTREME_CRAFTING = new com.omnicrox.gtaa.api.ExtremeCraftingRecipeType(GTAA.id("extreme_crafting"), "multiblock");
        GTRegistries.register(BuiltInRegistries.RECIPE_TYPE, EXTREME_CRAFTING.registryName, EXTREME_CRAFTING);
        GTRegistries.register(BuiltInRegistries.RECIPE_SERIALIZER, EXTREME_CRAFTING.registryName, new GTRecipeSerializer());
        GTRegistries.RECIPE_TYPES.register(EXTREME_CRAFTING.registryName, EXTREME_CRAFTING);
        EXTREME_CRAFTING.setMaxIOSize(27, 1, 0, 0)
                .setProgressBar(com.gregtechceu.gtceu.api.gui.GuiTextures.PROGRESS_BAR_ARROW,
                        com.lowdragmc.lowdraglib.gui.texture.ProgressTexture.FillDirection.LEFT_TO_RIGHT)
                .addDataInfo(data -> {
                    int t = data.getInt(com.omnicrox.gtaa.api.ExtremeCraftingRecipeType.TIER_KEY);
                    return t <= 0 ? "Avaritia crafting table recipe" : "Avaritia table: " + (2 * t + 1) + "x" + (2 * t + 1);
                })
                .addDataInfo(data -> "Encode as a processing pattern for the Extreme Craft Center");
    }
}
