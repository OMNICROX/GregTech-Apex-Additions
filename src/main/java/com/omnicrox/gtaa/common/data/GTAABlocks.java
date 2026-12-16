package com.omnicrox.gtaa.common.data;

import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.omnicrox.gtaa.common.block.SpaceElevatorCableBlock;
import com.omnicrox.gtaa.common.block.SpaceElevatorCableBlockEntity;
import com.tterrag.registrate.util.entry.BlockEntityEntry;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.omnicrox.gtaa.GTAA.REGISTRATE;

public class GTAABlocks {

    static {
        REGISTRATE.creativeModeTab(() -> GTAACreativeTab.MAIN);
    }

    // Fusion MK IV / MK V (textures from GT5-Unofficial / GT++, LGPL-3.0)
    public static final BlockEntry<Block> FUSION_CASING_MK4 = casing("fusion_casing_mk4", "Fusion Machine Casing MK IV");
    public static final BlockEntry<Block> FUSION_COIL_MK4 = casing("fusion_coil_mk4", "Advanced Fusion Coil");
    public static final BlockEntry<Block> FUSION_CASING_MK5 = casing("fusion_casing_mk5", "Fusion Machine Casing MK V");
    public static final BlockEntry<Block> FUSION_COIL_MK5 = casing("fusion_coil_mk5", "Ultimate Fusion Coil");

    // Compact Fusion Computers - coil textures from GoodGenerator (GT5-Unofficial)
    public static final BlockEntry<Block> COMPACT_FUSION_COIL_MK1 = casing("compact_fusion_coil_mk1", "Compact Fusion Coil");
    public static final BlockEntry<Block> COMPACT_FUSION_COIL_MK2 = casing("compact_fusion_coil_mk2", "Advanced Compact Fusion Coil");
    public static final BlockEntry<Block> COMPACT_FUSION_COIL_MK3 = casing("compact_fusion_coil_mk3", "Compact Fusion Coil Mk-II Prototype");
    public static final BlockEntry<Block> COMPACT_FUSION_COIL_MK4 = casing("compact_fusion_coil_mk4", "Compact Fusion Coil Mk-II");
    public static final BlockEntry<Block> COMPACT_FUSION_COIL_MK5 = casing("compact_fusion_coil_mk5", "Compact Fusion Coil Mk-II Finaltype");

    // Naquadah fuel line - textures from GoodGenerator / GT5-Unofficial
    public static final BlockEntry<Block> NAQUADAH_REACTOR_CASING = casing("naquadah_reactor_casing", "Naquadah Reactor Casing");
    public static final BlockEntry<Block> FIELD_RESTRICTION_CASING = casing("field_restriction_casing", "Field Restriction Casing");
    public static final BlockEntry<Block> NAQUADAH_FUEL_REFINERY_CASING = casing("naquadah_fuel_refinery_casing", "Naquadah Fuel Refinery Casing");
    public static final BlockEntry<Block> EUROPIUM_RADIATION_PROOF_CASING = casing("europium_radiation_proof_casing", "Europium Reinforced Radiation Proof Machine Casing");
    public static final BlockEntry<Block> FIELD_RESTRICTION_GLASS = glass("field_restriction_glass", "Field Restriction Glass");
    public static final BlockEntry<Block> RADIATION_PROOF_STEEL_FRAME = glass("radiation_proof_steel_frame", "Radiation Proof Steel Frame Box");
    public static final BlockEntry<Block> FIELD_RESTRICTION_COIL_T1 = casing("field_restriction_coil_t1", "Field Restriction Coil T1");
    public static final BlockEntry<Block> FIELD_RESTRICTION_COIL_T2 = casing("field_restriction_coil_t2", "Field Restriction Coil T2");
    public static final BlockEntry<Block> FIELD_RESTRICTION_COIL_T3 = casing("field_restriction_coil_t3", "Field Restriction Coil T3");
    public static final BlockEntry<Block> FIELD_RESTRICTION_COIL_T4 = casing("field_restriction_coil_t4", "Field Restriction Coil T4");

    public static Block[] fieldRestrictionCoils() {
        return new Block[] { FIELD_RESTRICTION_COIL_T1.get(), FIELD_RESTRICTION_COIL_T2.get(),
                FIELD_RESTRICTION_COIL_T3.get(), FIELD_RESTRICTION_COIL_T4.get() };
    }

    public static int fieldRestrictionCoilTier(Block b) {
        Block[] coils = fieldRestrictionCoils();
        for (int i = 0; i < coils.length; i++) if (coils[i] == b) return i + 1;
        return 0;
    }

    // Component Assembly Line - textures from GoodGenerator / GT5-Unofficial
    public static final BlockEntry<Block> ADVANCED_IRIDIUM_PLATED_CASING = casing("advanced_iridium_plated_casing", "Advanced Iridium Plated Machine Casing");
    /** index = voltage tier (LV=1 .. OpV=13) */
    public static final java.util.List<BlockEntry<Block>> COAL_CASINGS = coalCasings();

    private static java.util.List<BlockEntry<Block>> coalCasings() {
        java.util.List<BlockEntry<Block>> list = new java.util.ArrayList<>();
        list.add(null);
        for (int t = com.gregtechceu.gtceu.api.GTValues.LV; t <= com.gregtechceu.gtceu.api.GTValues.OpV; t++) {
            String vn = com.gregtechceu.gtceu.api.GTValues.VN[t];
            list.add(casing("component_assembly_line_casing_" + vn.toLowerCase(java.util.Locale.ROOT),
                    "Component Assembly Line Casing (" + vn + ")"));
        }
        return list;
    }

    public static int coalCasingTier(Block b) {
        for (int t = 1; t < COAL_CASINGS.size(); t++) if (COAL_CASINGS.get(t).get() == b) return t;
        return 0;
    }

    // Quantum Force Transformer - textures from GT++ (GT5-Unofficial)
    public static final BlockEntry<Block> QFT_MANIPULATOR_T1 = casing("qft_manipulator_t1", "Neutron Pulse Manipulator");
    public static final BlockEntry<Block> QFT_MANIPULATOR_T2 = casing("qft_manipulator_t2", "Cosmic Fabric Manipulator");
    public static final BlockEntry<Block> QFT_MANIPULATOR_T3 = casing("qft_manipulator_t3", "Infinity Infused Manipulator");
    public static final BlockEntry<Block> QFT_MANIPULATOR_T4 = casing("qft_manipulator_t4", "SpaceTime Continuum Ripper");
    public static final BlockEntry<Block> QFT_SHIELDING_T1 = casing("qft_shielding_t1", "Neutron Shielding Core");
    public static final BlockEntry<Block> QFT_SHIELDING_T2 = casing("qft_shielding_t2", "Cosmic Fabric Shielding Core");
    public static final BlockEntry<Block> QFT_SHIELDING_T3 = casing("qft_shielding_t3", "Infinity Infused Shielding Core");
    public static final BlockEntry<Block> QFT_SHIELDING_T4 = casing("qft_shielding_t4", "SpaceTime Bending Core");
    public static final BlockEntry<Block> FORCE_FIELD_GLASS = glass("force_field_glass", "Force Field Glass");
    public static final BlockEntry<Block> QFT_COIL = casing("qft_coil", "Quantum Force Conductor");
    public static final BlockEntry<Block> QFT_CONTAINMENT_CASING = casing("qft_containment_casing", "Particle Containment Casing");

    public static Block[] qftManipulators() {
        return new Block[] { QFT_MANIPULATOR_T1.get(), QFT_MANIPULATOR_T2.get(), QFT_MANIPULATOR_T3.get(), QFT_MANIPULATOR_T4.get() };
    }

    public static Block[] qftShieldings() {
        return new Block[] { QFT_SHIELDING_T1.get(), QFT_SHIELDING_T2.get(), QFT_SHIELDING_T3.get(), QFT_SHIELDING_T4.get() };
    }

    // Purification Plant - textures from GT5-Unofficial
    public static final BlockEntry<Block> PUR_CONCRETE = casing("pur_concrete", "Industrial Strength Concrete");
    public static final BlockEntry<Block> PUR_INDUSTRIAL_CASING = casing("pur_industrial_casing", "Industrial Water Plant Casing");
    public static final BlockEntry<Block> PUR_STERILE_CASING = casing("pur_sterile_casing", "Reinforced Sterile Water Plant Casing");
    public static final BlockEntry<Block> PUR_FLOCCULATION_CASING = casing("pur_flocculation_casing", "Reinforced Sterile Water Plant Casing (Flocculation)");
    public static final BlockEntry<Block> PUR_NAQUADAH_CASING = casing("pur_naquadah_casing", "Naquadah Reinforced Water Plant Casing");
    public static final BlockEntry<Block> PUR_CORROSION_CASING = casing("pur_corrosion_casing", "Extreme Corrosion Resistant Casing");
    public static final BlockEntry<Block> PUR_PRESSURE_CASING = casing("pur_pressure_casing", "High Pressure Resistant Casing");
    public static final BlockEntry<Block> PUR_OZONE_CASING = casing("pur_ozone_casing", "Ozonation Casing");
    public static final BlockEntry<Block> PUR_PLASMA_HEATING_CASING = casing("pur_plasma_heating_casing", "Plasma Heating Casing");
    public static final BlockEntry<Block> PUR_NAQUADRIA_CASING = casing("pur_naquadria_casing", "Naquadria-Reinforced Water Plant Casing");
    public static final BlockEntry<Block> PUR_UV_EMITTER = casing("pur_uv_emitter", "UV Backlight Sterilizer Casing");
    public static final BlockEntry<Block> PUR_QUARK_PIPE = casing("pur_quark_pipe", "Quark Exclusion Casing");
    public static final BlockEntry<Block> PUR_QUARK_RELEASE = casing("pur_quark_release", "Quark Release Chamber");
    public static final BlockEntry<Block> PUR_QUARK_CONTAINMENT = casing("pur_quark_containment", "Femtometer-Calibrated Particle Beam Casing");
    public static final BlockEntry<Block> PUR_PH_GLASS = glass("pur_ph_glass", "pH-Resistant Glass");
    public static final BlockEntry<Block> PUR_UV_GLASS = glass("pur_uv_glass", "Neutronium-Coated UV-Resistant Glass");
    public static final BlockEntry<Block> PUR_INFINITY_GLASS = glass("pur_infinity_glass", "Omni-Purpose Infinity Fused Glass");
    public static final BlockEntry<Block> PUR_QUARK_GLASS = glass("pur_quark_glass", "Quark Containment Glass");

    public static Block compactFusionCoil(int mk) {
        return switch (mk) {
            case 1 -> COMPACT_FUSION_COIL_MK1.get();
            case 2 -> COMPACT_FUSION_COIL_MK2.get();
            case 3 -> COMPACT_FUSION_COIL_MK3.get();
            case 4 -> COMPACT_FUSION_COIL_MK4.get();
            default -> COMPACT_FUSION_COIL_MK5.get();
        };
    }

    // Antimatter (SASS / SLAM) - textures from GoodGenerator (GT5-Unofficial)
    public static final BlockEntry<Block> MAGNETIC_FLUX_CASING = casing("magnetic_flux_casing", "Magnetic Flux Casing");
    public static final BlockEntry<Block> GRAVITY_STABILIZATION_CASING = casing("gravity_stabilization_casing", "Gravity Stabilization Casing");
    // see-through texture: must be glass, or the game culls the blocks behind it and you see through the world
    public static final BlockEntry<Block> ANTIMATTER_CONTAINMENT_CASING = glass("antimatter_containment_casing", "Antimatter Containment Casing");
    public static final BlockEntry<Block> PROTOMATTER_ACTIVATION_COIL = casing("protomatter_activation_coil", "Protomatter Activation Coil");
    public static final BlockEntry<Block> ANTIMATTER_ANNIHILATION_MATRIX = casing("antimatter_annihilation_matrix", "Antimatter Annihilation Matrix");

    // Space Elevator - textures from GTNH-Intergalactic (MIT)
    public static final BlockEntry<Block> SE_BASE_CASING = casing("space_elevator_base_casing", "Space Elevator Base Casing");
    public static final BlockEntry<Block> SE_SUPPORT_STRUCTURE = casing("space_elevator_support_structure", "Space Elevator Support Structure");
    public static final BlockEntry<Block> SE_INTERNAL_STRUCTURE = casing("space_elevator_internal_structure", "Space Elevator Internal Structure");
    public static final BlockEntry<Block> SE_CONCRETE_FLOOR = casing("ultra_high_strength_concrete_floor", "Ultra High Strength Concrete Floor");
    public static final BlockEntry<Block> SE_MOTOR_MK1 = casing("space_elevator_motor_mk1", "Space Elevator Motor MK-I");
    public static final BlockEntry<Block> SE_MOTOR_MK2 = casing("space_elevator_motor_mk2", "Space Elevator Motor MK-II");
    public static final BlockEntry<Block> SE_MOTOR_MK3 = casing("space_elevator_motor_mk3", "Space Elevator Motor MK-III");
    public static final BlockEntry<Block> SE_MOTOR_MK4 = casing("space_elevator_motor_mk4", "Space Elevator Motor MK-IV");
    public static final BlockEntry<Block> SE_MOTOR_MK5 = casing("space_elevator_motor_mk5", "Space Elevator Motor MK-V");

    public static final BlockEntry<com.omnicrox.gtaa.common.personal.PersonalPortalBlock> PERSONAL_PORTAL = REGISTRATE
            .block("personal_space_portal", com.omnicrox.gtaa.common.personal.PersonalPortalBlock::new)
            .initialProperties(() -> Blocks.IRON_BLOCK)
            .properties(p -> p.strength(5.0f, 10.0f).lightLevel(s -> 10))
            .blockstate(NonNullBiConsumer.noop())
            .tag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
            .lang("Personal Space Portal")
            .item(BlockItem::new).model(NonNullBiConsumer.noop()).build()
            .register();

    public static final BlockEntry<SpaceElevatorCableBlock> SPACE_ELEVATOR_CABLE = REGISTRATE
            .block("space_elevator_cable", SpaceElevatorCableBlock::new)
            .initialProperties(() -> Blocks.IRON_BLOCK)
            .properties(p -> p.strength(5.0f, 10.0f).noOcclusion())
            .addLayer(() -> RenderType::cutout)
            .blockstate(NonNullBiConsumer.noop())
            .tag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
            .lang("Space Elevator Cable")
            .item(BlockItem::new).model(NonNullBiConsumer.noop()).build()
            .register();

    public static final BlockEntityEntry<SpaceElevatorCableBlockEntity> SPACE_ELEVATOR_CABLE_BE = REGISTRATE
            .blockEntity("space_elevator_cable", SpaceElevatorCableBlockEntity::new)
            .validBlocks(SPACE_ELEVATOR_CABLE)
            .renderer(() -> com.omnicrox.gtaa.client.SpaceElevatorCableRenderer::new)
            .register();

    /** Motor tier for a block (1-5), or 0 if it isn't a motor. */
    public static int motorTier(Block block) {
        if (block == SE_MOTOR_MK1.get()) return 1;
        if (block == SE_MOTOR_MK2.get()) return 2;
        if (block == SE_MOTOR_MK3.get()) return 3;
        if (block == SE_MOTOR_MK4.get()) return 4;
        if (block == SE_MOTOR_MK5.get()) return 5;
        return 0;
    }

    // ---------------- Draconic Fusion Crafter (KubaTech DEFC) ----------------
    public static final BlockEntry<Block> DEFC_CASING = casing("defc_casing", "Naquadah Alloy Fusion Casing");
    public static final BlockEntry<Block> DEFC_CORE_T1 = casing("defc_core_t1", "Draconium Fusion Casing");
    public static final BlockEntry<Block> DEFC_CORE_T2 = casing("defc_core_t2", "Wyvern Fusion Casing");
    public static final BlockEntry<Block> DEFC_CORE_T3 = casing("defc_core_t3", "Awakened Draconium Fusion Casing");
    public static final BlockEntry<Block> DEFC_CORE_T4 = casing("defc_core_t4", "Chaotic Fusion Casing");

    public static Block[] defcCores() {
        return new Block[] { DEFC_CORE_T1.get(), DEFC_CORE_T2.get(), DEFC_CORE_T3.get(), DEFC_CORE_T4.get() };
    }


    /** Plain casing. Blockstate / models / loot are static files in resources (no datagen needed). */
    // ---- Nanochip Assembly Complex (GT5-Unofficial 2.9 textures) ----
    public static final BlockEntry<Block> NANOCHIP_MESH_INTERFACE_CASING = casing("nanochip_mesh_interface_casing", "Nanochip Mesh Interface Casing");
    public static final BlockEntry<Block> NANOCHIP_REINFORCEMENT_CASING = casing("nanochip_reinforcement_casing", "Nanochip Reinforcement Casing");
    public static final BlockEntry<Block> NANOCHIP_COMPUTATIONAL_MATRIX_CASING = casing("nanochip_computational_matrix_casing", "Nanochip Computational Matrix Casing");
    public static final BlockEntry<Block> NANOCHIP_FIREWALL_PROJECTION_CASING = casing("nanochip_firewall_projection_casing", "Nanochip Firewall Projection Casing");
    /** NAC modules, in the order of com.omnicrox.gtaa.common.machine.multiblock.NanochipAssemblyComplexMachine.Module */
    public static final String[][] NAC_MODULE_IDS = {
            { "assembly_matrix", "Assembly Matrix" }, { "part_processor", "Part Processor" },
            { "board_processor", "Board Processor" }, { "etching_array", "Etching Array" },
            { "cutting_chamber", "Cutting Chamber" }, { "wire_tracer", "Wire Tracer" },
            { "optical_organizer", "Optical Organizer" }, { "biological_coordination", "Biological Coordination" },
            { "encasement_wrapper", "Encasement Wrapper" } };
    @SuppressWarnings("unchecked")
    public static final BlockEntry<Block>[] NAC_MODULES = new BlockEntry[NAC_MODULE_IDS.length];
    static {
        for (int i = 0; i < NAC_MODULE_IDS.length; i++)
            NAC_MODULES[i] = casing("nac_module_" + NAC_MODULE_IDS[i][0], "Nanochip Module: " + NAC_MODULE_IDS[i][1]);
    }

    public static Block[] nacModules() {
        Block[] out = new Block[NAC_MODULES.length];
        for (int i = 0; i < out.length; i++) out[i] = NAC_MODULES[i].get();
        return out;
    }

    // ---- Black Hole Compressor (GT5-Unofficial 2.9 textures) ----
    public static final BlockEntry<Block> EXTREME_DENSITY_CASING = casing("extreme_density_casing", "Extreme Density Space-Bending Casing");
    public static final BlockEntry<Block> RADIATION_ABSORBENT_CASING = casing("radiation_absorbent_casing", "Background Radiation Absorbent Casing");
    public static final BlockEntry<Block> HAWKING_GLASS = glass("hawking_glass", "Hawking Radiation Realignment Focus");

    // Bloody Hell - textures from Twist Space Technology (GPL-3.0) and GT New Horizons' NewHorizonsCoreMod (GPL-3.0)
    public static final BlockEntry<Block> REINFORCED_STONE_BRICK_CASING = casing("reinforced_stone_brick_casing", "Reinforced Stone Brick Casing");
    public static final BlockEntry<Block> GORE_CASING = casing("gore_casing", "Gore Casing");
    public static final BlockEntry<Block> ICHOR_DRACONIC_BLOCK = casing("ichor_draconic_block", "Ichor Draconic Block");
    public static final BlockEntry<Block> BLOODY_ICHORIUM_BLOCK = casing("bloody_ichorium_block", "Block of Bloody Ichorium");
    public static final BlockEntry<Block> BLOODY_THAUMIUM_BLOCK = casing("bloody_thaumium_block", "Block of Bloody Thaumium");
    public static final BlockEntry<Block> BLOODY_VOID_BLOCK = casing("bloody_void_block", "Block of Bloody Void");

    // Tiered borosilicate glass, HV to UXV - textures from GT5-Unofficial / BartWorks (LGPL-3.0)
    public static final String[] TIERED_GLASS_IDS = { "borosilicate_glass", "titanium_reinforced_borosilicate_glass",
            "tungstensteel_reinforced_borosilicate_glass", "rhodium_plated_palladium_reinforced_borosilicate_glass",
            "iridium_reinforced_borosilicate_glass", "osmium_reinforced_borosilicate_glass",
            "neutronium_reinforced_borosilicate_glass", "infinity_reinforced_borosilicate_glass",
            "transcendentally_reinforced_borosilicate_glass", "hexanite_reinforced_borosilicate_glass",
            "universium_reinforced_borosilicate_glass" };
    private static final String[] TIERED_GLASS_NAMES = { "Borosilicate Glass Block", "Titanium Reinforced Borosilicate Glass Block",
            "Tungstensteel Reinforced Borosilicate Glass Block", "Rhodium-Plated Palladium Reinforced Borosilicate Glass Block",
            "Iridium Reinforced Borosilicate Glass Block", "Osmium Reinforced Borosilicate Glass Block",
            "Neutronium Reinforced Borosilicate Glass Block", "Infinity Reinforced Borosilicate Glass Block",
            "Transcendentally Reinforced Borosilicate Glass Block", "Hexanite Reinforced Borosilicate Glass Block",
            "Universium Reinforced Borosilicate Glass Block" };
    /** index i = voltage tier HV + i */
    @SuppressWarnings("unchecked")
    public static final BlockEntry<Block>[] TIERED_GLASS = new BlockEntry[TIERED_GLASS_IDS.length];
    static {
        for (int i = 0; i < TIERED_GLASS_IDS.length; i++) TIERED_GLASS[i] = clearGlass(TIERED_GLASS_IDS[i], TIERED_GLASS_NAMES[i]);
    }

    /** see-through, half-transparent glass (translucent layer) */
    public static BlockEntry<Block> clearGlass(String name, String lang) {
        return REGISTRATE.<Block>block(name, p -> new net.minecraft.world.level.block.GlassBlock(p))
                .initialProperties(() -> Blocks.GLASS)
                .properties(p -> p.strength(5.0f, 10.0f).noOcclusion().isValidSpawn((s, l, pos, e) -> false)
                        .isSuffocating((s, l, pos) -> false).isViewBlocking((s, l, pos) -> false))
                .addLayer(() -> RenderType::translucent)
                .blockstate(NonNullBiConsumer.noop())
                .tag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
                .lang(lang)
                .item(BlockItem::new).model(NonNullBiConsumer.noop()).build()
                .register();
    }

    // Casings the GTNH multis were built from (GT5-Unofficial and GT++ textures, LGPL-3.0; the last seven from GT-Not-Leisure)
    public static final BlockEntry<Block> NEUTRONIUM_PIPE_CASING = casing("neutronium_pipe_casing", "Neutronium Pipe Casing");
    public static final BlockEntry<Block> ADVANCED_CRYOGENIC_CASING = casing("advanced_cryogenic_casing", "Advanced Cryogenic Casing");
    public static final BlockEntry<Block> INCOLOY_DS_FLUID_CONTAINMENT_BLOCK = casing("incoloy_ds_fluid_containment_block", "Incoloy-DS Fluid Containment Block");
    public static final BlockEntry<Block> ACTIVE_NEUTRONIUM_CASING = casing("active_neutronium_casing", "Active Neutronium Casing");
    public static final BlockEntry<Block> ELECTRIC_COMPRESSOR_CASING = casing("electric_compressor_casing", "Electric Compressor Casing");
    public static final BlockEntry<Block> COMPRESSION_PIPE_CASING = casing("compression_pipe_casing", "Compression Pipe Casing");
    public static final BlockEntry<Block> QUANTUM_GLASS = clearGlass("quantum_glass", "Quantum Glass");
    public static final BlockEntry<Block> DIMENSIONALLY_STABLE_CASING = casing("dimensionally_stable_casing", "Dimensionally Stable Casing");
    public static final BlockEntry<Block> PRESSURE_BALANCED_CASING = casing("pressure_balanced_casing", "Pressure Balanced Casing");
    public static final BlockEntry<Block> HYPER_CORE = casing("hyper_core", "Hyper Core");
    public static final BlockEntry<Block> GAIA_GLASS = clearGlass("gaia_glass", "Gaia Glass");
    public static final BlockEntry<Block> TERRA_GLASS = clearGlass("terra_glass", "Terra Glass");
    public static final BlockEntry<Block> GTNL_FUSION_GLASS = glass("gtnl_fusion_glass", "Reinforced Fusion Glass");
    public static final BlockEntry<Block> FORTIFY_GLOWSTONE = glowCasing("fortify_glowstone", "Reinforced Glowstone Casing");

    // more GT5-Unofficial / GT++ casings; Mechanically Enhanced Obsidian from Twist Space Technology
    public static final BlockEntry<Block> HEARTH_CASING = casing("hearth_casing", "Hearth Casing");
    public static final BlockEntry<Block> BLACK_PLUTONIUM_ITEM_PIPE_CASING = casing("black_plutonium_item_pipe_casing", "Black Plutonium Item Pipe Casing");
    public static final BlockEntry<Block> PROCESSOR_MACHINE_CASING = casing("processor_machine_casing", "Processor Machine Casing");
    public static final BlockEntry<Block> ADVANCED_FILTER_CASING = casing("advanced_filter_casing", "Advanced Filter Casing");
    public static final BlockEntry<Block> CHAMBER_GRATE = glass("chamber_grate", "Chamber Grate");
    public static final BlockEntry<Block> TURBINE_SHAFT = casing("turbine_shaft", "Turbine Shaft");
    public static final BlockEntry<Block> BLAST_SMELTER_HEAT_CONTAINMENT_COIL = casing("blast_smelter_heat_containment_coil", "Blast Smelter Heat Containment Coil");
    public static final BlockEntry<Block> PBI_PIPE_CASING = casing("pbi_pipe_casing", "PBI Pipe Casing");
    public static final BlockEntry<Block> MECHANICALLY_ENHANCED_OBSIDIAN = casing("mechanically_enhanced_obsidian", "Mechanically Enhanced Obsidian");

    // third batch: TecTech (GT5-Unofficial) casings, GT5U mining casings, GT++ solar casings, two Twist Space Technology casings
    public static final BlockEntry<Block> SPACETIME_ALTERING_CASING = casing("spacetime_altering_casing", "Spacetime Altering Casing");
    // GT-Not-Leisure meta_casing 2 / 4 / 5 (GTNL's Neutron Pipe Block differs from TST's Neutronium Pipe Casing)
    public static final BlockEntry<Block> GTNL_HEAT_SINK = casing("gtnl_heat_sink", "Heat Sink");
    public static final BlockEntry<Block> GTNL_NEUTRON_PIPE_BLOCK = casing("gtnl_neutron_pipe_block", "Neutron Pipe Block");
    public static final BlockEntry<Block> GTNL_NEUTRON_GEARBOX_CASING = casing("gtnl_neutron_gearbox_casing", "Neutron Gearbox Casing");
    /** GT5U blockcasings10:6 */
    public static final BlockEntry<Block> NEUTRONIUM_CASING = casing("neutronium_casing", "Neutronium Casing");
    /** GT5U blockglass1:10 */
    public static final BlockEntry<Block> REINFORCED_GLASS = glass("reinforced_glass", "Reinforced Glass");
    // Kerr-Newman Homogenizer (GT-Not-Leisure) blocks, GTNH textures
    /** GT++ blockcasings2Misc:2 (uses GT++'s Hastelloy-N texture, as in GTNH) */
    public static final BlockEntry<Block> HASTELLOY_X_STRUCTURAL_BLOCK = casing("hastelloy_x_structural_block", "Hastelloy-X Structural Block");
    /** GT5U blockcasings3:12 */
    public static final BlockEntry<Block> RADIATION_PROOF_MACHINE_CASING = casing("radiation_proof_machine_casing", "Radiation Proof Machine Casing");
    /** GT5U blockcasings11:4 */
    public static final BlockEntry<Block> OSMIUM_ITEM_PIPE_CASING = casing("osmium_item_pipe_casing", "Osmium Item Pipe Casing");
    /** GT5U tinted industrial glass:1 */
    public static final BlockEntry<Block> TINTED_INDUSTRIAL_GLASS_LIGHT_GRAY = clearGlass("tinted_industrial_glass_light_gray", "Tinted Industrial Glass (Light Gray)");
    /** GT++ blockcasings2Misc:12 */
    public static final BlockEntry<Block> BULK_PRODUCTION_FRAME = casing("bulk_production_frame", "Bulk Production Frame");
    /** GT++ special multi casings:15 */
    public static final BlockEntry<Block> REINFORCED_SC_TURBINE_CASING = casing("reinforced_sc_turbine_casing", "Reinforced SC Turbine Casing");
    // GTNH-Intergalactic Dyson Swarm casings (meta 9, the floor, is ULTRA_HIGH_STRENGTH concrete = SE_CONCRETE_FLOOR)
    public static final BlockEntry<Block> DYSON_SWARM_RECEIVER_CASING = casing("dyson_swarm_receiver_casing", "Dyson Swarm Energy Receiver Base Casing");
    public static final BlockEntry<Block> DYSON_SWARM_RECEIVER_DISH = casing("dyson_swarm_receiver_dish", "Dyson Swarm Energy Receiver Dish Block");
    public static final BlockEntry<Block> DYSON_SWARM_DEPLOYMENT_CASING = casing("dyson_swarm_deployment_casing", "Dyson Swarm Module Deployment Unit Base Casing");
    public static final BlockEntry<Block> DYSON_SWARM_DEPLOYMENT_CORE = casing("dyson_swarm_deployment_core", "Dyson Swarm Module Deployment Unit Core");
    public static final BlockEntry<Block> DYSON_SWARM_DEPLOYMENT_MAGNET = casing("dyson_swarm_deployment_magnet", "Dyson Swarm Module Deployment Unit Superconducting Magnet");
    public static final BlockEntry<Block> DYSON_SWARM_CONTROL_CASING = casing("dyson_swarm_control_casing", "Dyson Swarm Control Center Base Casing");
    public static final BlockEntry<Block> DYSON_SWARM_CONTROL_PRIMARY = casing("dyson_swarm_control_primary", "Dyson Swarm Control Center Primary Windings");
    public static final BlockEntry<Block> DYSON_SWARM_CONTROL_SECONDARY = casing("dyson_swarm_control_secondary", "Dyson Swarm Control Center Secondary Windings");
    public static final BlockEntry<Block> DYSON_SWARM_CONTROL_TOROID = casing("dyson_swarm_control_toroid", "Dyson Swarm Control Center Toroid Casing");
    /** GT++ blockcasings2:11, the Thermal Boiler / Exothermic Hearth casing */
    public static final BlockEntry<Block> THERMAL_CONTAINMENT_CASING = casing("thermal_containment_casing", "Thermal Containment Casing");
    // ---- GT-Not-Leisure endgame line (GTNH / GT++ / GoodGenerator / GTNL textures) ----
    public static final BlockEntry<Block> DATA_DRIVE_MACHINE_CASING = casing("data_drive_machine_casing", "Data Drive Machine Casing");
    public static final BlockEntry<Block> ASSEMBLER_MACHINE_CASING = casing("assembler_machine_casing", "Assembler Machine Casing");
    public static final BlockEntry<Block> MOTOR_MACHINE_CASING = casing("motor_machine_casing", "Motor Machine Casing");
    public static final BlockEntry<Block> MINING_OSMIRIDIUM_CASING = casing("mining_osmiridium_casing", "Mining Osmiridium Casing");
    public static final BlockEntry<Block> HERMETIC_CASING_8 = casing("hermetic_casing_8", "Hermetic Casing VIII");
    public static final BlockEntry<Block> HERMETIC_CASING_9 = casing("hermetic_casing_9", "Hermetic Casing IX");
    public static final BlockEntry<Block> HERMETIC_CASING_10 = casing("hermetic_casing_10", "Hermetic Casing X");
    public static final BlockEntry<Block> BASIC_PHOTOLITHOGRAPHIC_CASING = casing("basic_photolithographic_framework_casing", "Basic Photolithographic Framework Casing");
    public static final BlockEntry<Block> REINFORCED_PHOTOLITHOGRAPHIC_CASING = casing("reinforced_photolithographic_framework_casing", "Reinforced Photolithographic Framework Casing");
    public static final BlockEntry<Block> MAGTECH_CASING = casing("magtech_casing", "MagTech Casing");
    public static final BlockEntry<Block> LASER_CONTAINMENT_CASING = casing("laser_containment_casing", "Laser Containment Casing");
    public static final BlockEntry<Block> GRAPHITE_MODERATOR_CASING = casing("graphite_moderator_casing", "Graphite Moderator Casing");
    public static final BlockEntry<Block> NAQUADAH_REINFORCED_BLOCK = casing("naquadah_reinforced_block", "Naquadah Reinforced Block");
    public static final BlockEntry<Block> INCONEL_REINFORCED_CASING = casing("inconel_reinforced_casing", "Inconel Reinforced Casing");
    public static final BlockEntry<Block> MOLECULAR_CONTAINMENT_CASING = casing("molecular_containment_casing", "Molecular Containment Casing");
    public static final BlockEntry<Block> VOLCANUS_CASING = casing("volcanus_casing", "Volcanus Casing");
    public static final BlockEntry<Block> RUGGED_BOTMIUM_CASING = casing("rugged_botmium_casing", "Rugged Botmium Machine Casing");
    public static final BlockEntry<Block> WASH_PLANT_CASING = casing("wash_plant_casing", "Wash Plant Casing");
    public static final BlockEntry<Block> SPEEDING_PIPE_CASING = casing("speeding_pipe_casing", "Speeding Pipe Casing");
    public static final BlockEntry<Block> LASER_COOLING_CASING = casing("laser_cooling_casing", "Laser Cooling Casing");
    public static final BlockEntry<Block> ANTIFREEZE_HEATPROOF_CASING = casing("antifreeze_heatproof_casing", "Antifreeze Heatproof Machine Casing");
    public static final BlockEntry<Block> MOLYBDENUM_DISILICIDE_COIL = casing("molybdenum_disilicide_coil", "Molybdenum Disilicide Coil Block");
    public static final BlockEntry<Block> CHEMICALLY_RESISTANT_CASING = casing("chemically_resistant_casing", "Chemically Resistant Casing");
    public static final BlockEntry<Block> TELEPORTATION_CASING = casing("teleportation_casing", "Teleportation Casing");
    // GTAA's own copies of the casings GT: Nexus also adds, so GTAA multiblocks work and look right without Nexus.
    // Textures are GT: New Horizons' originals (GT5-Unofficial, LGPL-3.0); see CREDITS.md. Structures accept these or
    // the Nexus block (GTAACasings).
    public static final BlockEntry<Block> MOLECULAR_CASING = casing("molecular_casing", "Molecular Casing");
    public static final BlockEntry<Block> RED_STEEL_CASING = casing("red_steel_casing", "Red Steel Casing");
    public static final BlockEntry<Block> RADIANT_NAQUADAH_ALLOY_CASING = casing("radiant_naquadah_alloy_casing", "Radiant Naquadah Alloy Casing");
    public static final BlockEntry<Block> DIMENSIONALLY_TRANSCENDENT_CASING = casing("dimensionally_transcendent_casing", "Dimensionally Transcendent Casing");
    public static final BlockEntry<Block> INFINITE_SPACETIME_ENERGY_BOUNDARY_CASING = casing("infinite_spacetime_energy_boundary_casing", "Infinite Spacetime Energy Boundary Casing");
    // GTAA's own Field Generators (3 families x 9 tiers, same ids as GT: Nexus's) for the Strange Matter Aggregator's
    // rings, so it builds without Nexus. Textures are GT: New Horizons' TecTech originals (LGPL-3.0); see CREDITS.md.
    public static final String[] FIELD_GENERATOR_FAMILIES = { "spacetime_compression_field_generator",
            "stabilisation_field_generator", "time_acceleration_field_generator" };
    private static final String[] FIELD_GENERATOR_LANG = { "Spacetime Compression Field Generator",
            "Stabilisation Field Generator", "Time Acceleration Field Generator" };
    private static final String[] FIELD_GENERATOR_TIERS = { "Crude", "Primitive", "Stable", "Advanced", "Superb",
            "Exotic", "Perfect", "Tipler", "Gallifreyan" };
    /** [family][tier 0-8], families in FIELD_GENERATOR_FAMILIES order */
    public static final BlockEntry<Block>[][] FIELD_GENERATORS = fieldGenerators();

    @SuppressWarnings("unchecked")
    private static BlockEntry<Block>[][] fieldGenerators() {
        BlockEntry<Block>[][] out = new BlockEntry[3][9];
        for (int f = 0; f < 3; f++)
            for (int t = 0; t < 9; t++)
                out[f][t] = casing(FIELD_GENERATOR_FAMILIES[f] + "_tier_" + t, FIELD_GENERATOR_TIERS[t] + " " + FIELD_GENERATOR_LANG[f]);
        return out;
    }
    public static final BlockEntry<Block> ULTIMATE_MOLECULAR_CASING = casing("ultimate_molecular_casing", "Ultimate Molecular Casing");
    public static final BlockEntry<Block> ULTIMATE_ADVANCED_MOLECULAR_CASING = casing("ultimate_advanced_molecular_casing", "Ultimate Advanced Molecular Casing");
    public static final BlockEntry<Block> ULTIMATE_CONTAINMENT_FIELD_GENERATOR = casing("ultimate_containment_field_generator", "Ultimate Containment Field Generator");
    public static final BlockEntry<Block> TESLA_BASE_CASING = casing("tesla_base_casing", "Tesla Base Casing");
    public static final BlockEntry<Block> TESLA_TOROID_CASING = casing("tesla_toroid_casing", "Tesla Toroid Casing");
    public static final BlockEntry<Block> TESLA_SECONDARY_WINDINGS = casing("tesla_secondary_windings", "Tesla Secondary Windings");
    public static final BlockEntry<Block> TESLA_PRIMARY_WINDINGS_IV = casing("tesla_primary_windings_iv", "IV Superconductor Primary Tesla Windings");
    public static final BlockEntry<Block> MINING_NEUTRONIUM_CASING = casing("mining_neutronium_casing", "Mining Neutronium Casing");
    public static final BlockEntry<Block> MINING_BLACK_PLUTONIUM_CASING = casing("mining_black_plutonium_casing", "Mining Black Plutonium Casing");
    public static final BlockEntry<Block> INFINITY_COOLED_CASING = casing("infinity_cooled_casing", "Infinity Cooled Casing");
    public static final BlockEntry<Block> STRUCTURAL_SOLAR_CASING = casing("structural_solar_casing", "Structural Solar Casing");
    public static final BlockEntry<Block> THERMALLY_INSULATED_CASING = casing("thermally_insulated_casing", "Thermally Insulated Casing");
    public static final BlockEntry<Block> IRIDIUM_REINFORCED_NEUTRONIUM_CASING = casing("iridium_reinforced_neutronium_casing", "Iridium-Reinforced Neutronium Casing");
    public static final BlockEntry<Block> NEUTRONIUM_LOAD_BEARING_CASING = casing("neutronium_load_bearing_casing", "Neutronium Load-Bearing Casing");

    // Bottled Chaos controller structure: Twist Space Technology's casings and its five-tier core blocks (original textures);
    // the Containment Field Machine Casing is GT5-Unofficial's
    public static final BlockEntry<Block> HIGH_POWER_RADIATION_PROOF_CASING = casing("high_power_radiation_proof_casing", "High Power Radiation Proof Casing");
    public static final BlockEntry<Block> REINFORCED_BEDROCK_CASING = casing("reinforced_bedrock_casing", "Reinforced Bedrock Casing");
    public static final BlockEntry<Block> CRYOGENIC_COOLING_CASING = casing("cryogenic_cooling_casing", "Cryogenic Cooling Casing");
    public static final BlockEntry<Block> ENERGY_CONDUCTION_GLASS = clearGlass("energy_conduction_glass", "Energy Conduction Glass");
    public static final BlockEntry<Block> CONTAINMENT_FIELD_MACHINE_CASING = casing("containment_field_machine_casing", "Containment Field Machine Casing");
    /** index = core level: the framework (UHV), then UEV, UIV, UXV, OpV */
    @SuppressWarnings("unchecked")
    public static final BlockEntry<Block>[] ENERGY_SUSTAINMENT_MATRIX = new BlockEntry[5];
    @SuppressWarnings("unchecked")
    public static final BlockEntry<Block>[] BC_STABILISATION_FIELD_GENERATOR = new BlockEntry[5];
    public static final String[] BC_CORE_TIERS = { "uhv", "uev", "uiv", "uxv", "opv" };
    static {
        String[] names = { "Framework", "UEV Tier", "UIV Tier", "UXV Tier", "OpV Tier" };
        for (int i = 0; i < 5; i++) {
            ENERGY_SUSTAINMENT_MATRIX[i] = glowCasing("energy_sustainment_matrix_" + BC_CORE_TIERS[i], "Energy Sustainment Matrix " + names[i]);
            BC_STABILISATION_FIELD_GENERATOR[i] = glowCasing("bc_stabilisation_field_generator_" + BC_CORE_TIERS[i], "Stabilisation Field Generator " + names[i]);
        }
    }

    // Bottled Chaos (Twist Space Technology, GPL-3.0): capacity blocks I-V, textures included
    public static final java.util.List<BlockEntry<com.omnicrox.gtaa.common.block.BottledChaosCapacityBlock>> BOTTLED_CHAOS_CAPACITY = new java.util.ArrayList<>();

    static {
        String[] roman = { "I", "II", "III", "IV", "V" };
        for (int t = 1; t <= 5; t++) {
            final int tier = t;
            BOTTLED_CHAOS_CAPACITY.add(REGISTRATE
                    .block("bottled_chaos_capacity_block_" + t, p -> new com.omnicrox.gtaa.common.block.BottledChaosCapacityBlock(p, tier))
                    .initialProperties(() -> Blocks.IRON_BLOCK)
                    .properties(p -> p.strength(5.0f, 10.0f).isValidSpawn((st, l, pos, e) -> false))
                    .addLayer(() -> RenderType::solid)
                    .blockstate(NonNullBiConsumer.noop())
                    .tag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
                    .lang("Bottled Chaos Capacity Block " + roman[t - 1])
                    .item(BlockItem::new).model(NonNullBiConsumer.noop()).build()
                    .register());
        }
    }

    // Beamline casings: GT New Horizons (gtnhlanth, LGPL-3.0), textures included
    public static final BlockEntry<Block> SHIELDED_ACCELERATOR_CASING = casing("shielded_accelerator_casing", "Shielded Accelerator Casing");
    public static final BlockEntry<Block> SHIELDED_ACCELERATOR_GLASS = glass("shielded_accelerator_glass", "Shielded Accelerator Glass");
    public static final BlockEntry<Block> ELECTRODE_CASING = casing("electrode_casing", "Electrode Casing");
    public static final BlockEntry<Block> COOLANT_DELIVERY_CASING = casing("coolant_delivery_casing", "Coolant Delivery Casing");
    // Large Hadron Collider (GT5-Unofficial textures)
    public static final BlockEntry<Block> COLLIDER_CASING = casing("collider_casing", "Collider Casing");
    public static final BlockEntry<Block> CMS_CASING = casing("cms_casing", "CMS Casing");
    public static final BlockEntry<Block> ATLAS_CASING = casing("atlas_casing", "ATLAS Casing");
    public static final BlockEntry<Block> ALICE_CASING = casing("alice_casing", "ALICE Casing");
    public static final BlockEntry<Block> LHCB_CASING = casing("lhcb_casing", "LHCb Casing");
    /** the magnet solenoids the module casings are made from, by tier name */
    public static final java.util.Map<String, BlockEntry<Block>> MAGNET_SOLENOIDS = new java.util.LinkedHashMap<>();

    static {
        for (String t : new String[] { "UV", "UHV", "UEV", "UIV" })
            MAGNET_SOLENOIDS.put(t, casing("superconducting_magnet_solenoid_" + t.toLowerCase(java.util.Locale.ROOT), "Superconducting Magnet Solenoid (" + t + ")"));
    }
    // Synchrotron and Target Chamber parts (gtnhlanth textures)
    public static final BlockEntry<Block> ANTENNA_CASING_T1 = casing("antenna_casing_t1", "Antenna Casing T1");
    public static final BlockEntry<Block> ANTENNA_CASING_T2 = casing("antenna_casing_t2", "Antenna Casing T2");
    public static final BlockEntry<Block> NIOBIUM_CAVITY_CASING = casing("niobium_cavity_casing", "Niobium Cavity Casing");
    public static final BlockEntry<Block> FOCUS_MANIPULATION_CASING = casing("focus_manipulation_casing", "Focus Manipulator");
    public static final BlockEntry<Block> FOCUS_HOLDER = casing("focus_holder", "Focus Holder");
    public static final BlockEntry<Block> TARGET_RECEPTACLE_CASING = casing("target_receptacle_casing", "Target Receptacle");
    public static final BlockEntry<Block> TARGET_HOLDER = casing("target_holder", "Target Holder");

    /** Beam Pipe (beamline): axis block, blockstate and model written by hand */
    public static final BlockEntry<com.omnicrox.gtaa.common.block.BeamlinePipeBlock> BEAMLINE_PIPE = REGISTRATE
            .block("beamline_pipe", com.omnicrox.gtaa.common.block.BeamlinePipeBlock::new)
            .initialProperties(() -> Blocks.IRON_BLOCK)
            .properties(p -> p.strength(5.0f, 10.0f).isValidSpawn((s, l, pos, e) -> false))
            .addLayer(() -> RenderType::solid)
            .blockstate(NonNullBiConsumer.noop())
            .tag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
            .lang("Beam Pipe")
            .item(BlockItem::new).model(NonNullBiConsumer.noop()).build()
            .register();

    // ---------------- Bose-Einstein Condensate (GT5-Unofficial / TecTech) ----------------
    public static final BlockEntry<com.omnicrox.gtaa.common.block.AxisCasingBlock> BEC_COHERENCE_PRESERVING_PLASMA_CONDUIT = axisCasing("bec_coherence_preserving_plasma_conduit", "Coherence-Preserving Plasma Conduit");
    public static final BlockEntry<Block> BEC_ELECTROMAGNETICALLY_ISOLATED_CASING = casing("bec_electromagnetically_isolated_casing", "Electromagnetically-Isolated Casing");
    public static final BlockEntry<Block> BEC_FINE_STRUCTURE_CONSTANT_MANIPULATOR = casing("bec_fine_structure_constant_manipulator", "Fine-Structure Constant Manipulator");
    public static final BlockEntry<Block> BEC_CONFLICT_INDUCEMENT_CASING = casing("bec_conflict_inducement_casing", "Conflict Inducement Casing");
    public static final BlockEntry<Block> BEC_PEACE_ENFORCEMENT_CASING = casing("bec_peace_enforcement_casing", "Peace Enforcement Casing");
    public static final BlockEntry<Block> BEC_CONDENSATE_TRANSFORMATIVE_COIL = casing("bec_condensate_transformative_coil", "Condensate Transformative Coil");
    public static final BlockEntry<Block> BEC_CONDENSATE_GUIDANCE_COIL = casing("bec_condensate_guidance_coil", "Condensate Guidance Coil");
    public static final BlockEntry<Block> BEC_ELECTROMAGNETIC_WAVEGUIDE = clearGlass("bec_electromagnetic_waveguide", "Electromagnetic Waveguide");
    /** BEC Conduit (thin, connects on its sides) and Conduit Casing (full, explosion-proof): blockstates written by hand */
    public static final BlockEntry<com.omnicrox.gtaa.common.block.BecConduitBlock> BEC_CONDUIT = becConduit("bec_conduit",
            "Bose-Einstein Condensate Conduit", false);
    public static final BlockEntry<com.omnicrox.gtaa.common.block.BecConduitBlock> BEC_CONDUIT_CASING = becConduit("bec_conduit_casing",
            "Bose-Einstein Condensate Conduit Casing", true);

    private static BlockEntry<com.omnicrox.gtaa.common.block.BecConduitBlock> becConduit(String id, String lang, boolean full) {
        return REGISTRATE.<com.omnicrox.gtaa.common.block.BecConduitBlock>block(id, p -> new com.omnicrox.gtaa.common.block.BecConduitBlock(p, full))
                .initialProperties(() -> Blocks.IRON_BLOCK)
                .properties(p -> {
                    p = p.strength(5.0f, full ? 1200.0f : 10.0f).isValidSpawn((s, l, pos, e) -> false);
                    return full ? p : p.noOcclusion();
                })
                .addLayer(() -> RenderType::cutout)
                .blockstate(NonNullBiConsumer.noop())
                .tag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
                .lang(lang)
                .item(BlockItem::new).model(NonNullBiConsumer.noop()).build()
                .register();
    }

    public static BlockEntry<Block> casing(String name, String lang) {
        return REGISTRATE.block(name, Block::new)
                .initialProperties(() -> Blocks.IRON_BLOCK)
                .properties(p -> p.strength(5.0f, 10.0f).isValidSpawn((s, l, pos, e) -> false))
                .addLayer(() -> RenderType::solid)
                .blockstate(NonNullBiConsumer.noop())
                .tag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
                .lang(lang)
                .item(BlockItem::new).model(NonNullBiConsumer.noop()).build()
                .register();
    }

    /** casing drawn as a line (conduit / pipe): turns to follow the line it is in; blockstate written by hand */
    public static BlockEntry<com.omnicrox.gtaa.common.block.AxisCasingBlock> axisCasing(String name, String lang) {
        return REGISTRATE.<com.omnicrox.gtaa.common.block.AxisCasingBlock>block(name, com.omnicrox.gtaa.common.block.AxisCasingBlock::new)
                .initialProperties(() -> Blocks.IRON_BLOCK)
                .properties(p -> p.strength(5.0f, 10.0f).isValidSpawn((s, l, pos, e) -> false))
                .addLayer(() -> RenderType::solid)
                .blockstate(NonNullBiConsumer.noop())
                .tag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
                .lang(lang)
                .item(BlockItem::new).model(NonNullBiConsumer.noop()).build()
                .register();
    }

    /** casing that gives off full light */
    public static BlockEntry<Block> glowCasing(String name, String lang) {
        return REGISTRATE.block(name, Block::new)
                .initialProperties(() -> Blocks.IRON_BLOCK)
                .properties(p -> p.strength(5.0f, 10.0f).lightLevel(st -> 15).isValidSpawn((st, l, pos, e) -> false))
                .addLayer(() -> RenderType::solid)
                .blockstate(NonNullBiConsumer.noop())
                .tag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
                .lang(lang)
                .item(BlockItem::new).model(NonNullBiConsumer.noop()).build()
                .register();
    }

    /** see-through casing (glass / frame boxes) */
    public static BlockEntry<Block> glass(String name, String lang) {
        // GlassBlock: faces between two of the same glass are skipped, light passes through
        return REGISTRATE.<Block>block(name, p -> new net.minecraft.world.level.block.GlassBlock(p))
                .initialProperties(() -> Blocks.GLASS)
                .properties(p -> p.strength(5.0f, 10.0f).noOcclusion().isValidSpawn((s, l, pos, e) -> false)
                        .isSuffocating((s, l, pos) -> false).isViewBlocking((s, l, pos) -> false))
                .addLayer(() -> RenderType::cutout)
                .blockstate(NonNullBiConsumer.noop())
                .tag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
                .lang(lang)
                .item(BlockItem::new).model(NonNullBiConsumer.noop()).build()
                .register();
    }


    /** Overview Screen: in-world status display of the team's multiblocks (common/status/screen) */
    public static final BlockEntry<com.omnicrox.gtaa.common.status.screen.OverviewScreenBlock> OVERVIEW_SCREEN = REGISTRATE
            .block("machine_overview_screen", com.omnicrox.gtaa.common.status.screen.OverviewScreenBlock::new)
            .initialProperties(() -> Blocks.IRON_BLOCK)
            .properties(p -> p.strength(3.0f, 6.0f).sound(net.minecraft.world.level.block.SoundType.METAL)
                    .lightLevel(s -> 4))
            .blockstate(NonNullBiConsumer.noop())
            .tag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
            .lang("Overview Screen")
            .item(BlockItem::new).model(NonNullBiConsumer.noop()).build()
            .register();
    public static final BlockEntityEntry<com.omnicrox.gtaa.common.status.screen.OverviewScreenBlockEntity> OVERVIEW_SCREEN_BE = REGISTRATE
            .blockEntity("machine_overview_screen", com.omnicrox.gtaa.common.status.screen.OverviewScreenBlockEntity::new)
            .validBlocks(OVERVIEW_SCREEN)
            .renderer(() -> com.omnicrox.gtaa.client.status.screen.OverviewScreenRenderer::new)
            .register();

    // GT++ / GT5U machines in 0.2.0: Amazon Warehousing Depot, Architecture Fabricator, Zhuhai - Fishing Port, Tree Growth Simulator
    public static final BlockEntry<Block> WIRE_FACTORY_CASING = casing("wire_factory_casing", "Wire Factory Casing");
    public static final BlockEntry<Block> SUPPLY_DEPOT_CASING = casing("supply_depot_casing", "Supply Depot Casing");
    public static final BlockEntry<Block> AQUATIC_CASING = casing("aquatic_casing", "Aquatic Casing");
    public static final BlockEntry<Block> STAINLESS_STEEL_SHEETMETAL = casing("stainless_steel_sheetmetal", "Stainless Steel Sheetmetal");
    public static final BlockEntry<Block> TIN_ITEM_PIPE_CASING = casing("tin_item_pipe_casing", "Tin Item Pipe Casing");
    public static final BlockEntry<Block> BRASS_ITEM_PIPE_CASING = casing("brass_item_pipe_casing", "Brass Item Pipe Casing");
    public static final BlockEntry<Block> ELECTRUM_ITEM_PIPE_CASING = casing("electrum_item_pipe_casing", "Electrum Item Pipe Casing");
    public static final BlockEntry<Block> PLATINUM_ITEM_PIPE_CASING = casing("platinum_item_pipe_casing", "Platinum Item Pipe Casing");
    /** GT++ Fish Trap (see FishTrapBlockEntity) */
    public static final BlockEntry<com.omnicrox.gtaa.common.block.FishTrapBlock> FISH_TRAP = REGISTRATE
            .block("fish_trap", com.omnicrox.gtaa.common.block.FishTrapBlock::new)
            .initialProperties(() -> Blocks.IRON_BARS)
            .properties(p -> p.strength(3.0f, 6.0f).noOcclusion())
            .addLayer(() -> RenderType::cutout)
            .blockstate(NonNullBiConsumer.noop())
            .tag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
            .lang("Fish Trap")
            .item(BlockItem::new).model(NonNullBiConsumer.noop()).build()
            .register();
    public static final BlockEntityEntry<com.omnicrox.gtaa.common.block.FishTrapBlockEntity> FISH_TRAP_BE = REGISTRATE
            .blockEntity("fish_trap", com.omnicrox.gtaa.common.block.FishTrapBlockEntity::new)
            .validBlocks(FISH_TRAP)
            .register();
    /** NewHorizonsCoreMod Steel Bars (the GT++ Fish Trap's walls) */
    public static final BlockEntry<net.minecraft.world.level.block.IronBarsBlock> STEEL_BARS = REGISTRATE
            .block("steel_bars", net.minecraft.world.level.block.IronBarsBlock::new)
            .initialProperties(() -> Blocks.IRON_BARS)
            .properties(p -> p.strength(5.0f, 10.0f).noOcclusion())
            .addLayer(() -> RenderType::cutoutMipped)
            .blockstate(NonNullBiConsumer.noop())
            .tag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
            .lang("Steel Bars")
            .item(BlockItem::new).model(NonNullBiConsumer.noop()).build()
            .register();

    public static void init() {}
}
