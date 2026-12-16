package com.omnicrox.gtaa.common.data;

import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.pattern.BlockPattern;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.common.machine.multiblock.HeroFabricatorMachine;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

import static com.gregtechceu.gtceu.api.pattern.Predicates.*;
import static com.gregtechceu.gtceu.common.data.models.GTMachineModels.createWorkableCasingMachineModel;
import static com.omnicrox.gtaa.GTAA.REGISTRATE;

/**
 * The Hero Fabricator (Hero Tower): five structure tiers in structures/hero_fabricator.json, made from casings the pack
 * already has. Designed for Apex Ascension (tools/structures/hero_fab renders and exports the shapes).
 */
public final class GTAAHeroFabricator {

    private GTAAHeroFabricator() {}

    /** per tier: main casing (takes hatches), secondary, trim, glass, core, energy accent */
    private static final String[][] BLOCKS = {
            {},
            { "gtceu:solid_machine_casing", "gtceu:assembly_line_casing", "gtceu:nonconducting_casing", "gtceu:tempered_glass",
                    "gtceu:heat_vent", "gtceu:cupronickel_coil_block" },
            { "gtceu:clean_machine_casing", "gtceu:assembly_line_unit", "gtceu:stress_proof_casing", "gtceu:laminated_glass",
                    "gtceu:large_scale_assembler_casing", "gtceu:rtm_alloy_coil_block" },
            { "gtceu:robust_machine_casing", "gtceu:high_power_casing", "gtceu:fusion_casing", "gtceu:fusion_glass",
                    "gtceu:fusion_coil", "gtceu:trinium_coil_block" },
            { "gtapexadditions:advanced_iridium_plated_casing", "gtceu:fusion_casing_mk3", "gtna:three_proof_computer_casing",
                    "gtna:plasma_field_glass", "gtapexadditions:hyper_core", "gtceu:tritanium_coil_block" },
            { "gtna:neutronium_stable_casing", "gtapexadditions:magtech_casing", "gtapexadditions:dimensionally_transcendent_casing|gtna:dimensionally_transcendent_casing",
                    "gtapexadditions:force_field_glass", "gtna:spacetime_assembly_line_unit", "gtapexadditions:infinity_cooled_casing" },
    };
    /** stand-ins when an add-on block is missing (dev without GTNA) */
    private static final Supplier<Block>[] FALLBACK = fallbacks();

    @SuppressWarnings("unchecked")
    private static Supplier<Block>[] fallbacks() {
        return new Supplier[] { GTBlocks.CASING_TUNGSTENSTEEL_ROBUST, GTBlocks.HIGH_POWER_CASING, GTBlocks.FUSION_CASING_MK3,
                GTBlocks.FUSION_GLASS, GTBlocks.FUSION_COIL, GTBlocks.CASING_TUNGSTENSTEEL_ROBUST };
    }

    /** the blocks a slot accepts: "a|b" lists alternatives (GTAA's own casing first); missing ones are skipped */
    private static Block[] block(String ids, int slot) {
        java.util.List<Block> found = new java.util.ArrayList<>();
        for (String id : ids.split("\\|")) {
            Block b = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(id));
            if (b != null && b != Blocks.AIR) found.add(b);
        }
        return found.isEmpty() ? new Block[] { FALLBACK[slot].get() } : found.toArray(Block[]::new);
    }

    public static Block mainCasing(int tier) {
        return block(BLOCKS[tier][0], 0)[0];
    }

    private static final Map<Integer, BlockPattern> PATTERNS = new ConcurrentHashMap<>();

    public static BlockPattern pattern(MachineDefinition md, int tier) {
        if (tier < 1 || tier > HeroFabricatorMachine.MAX_TIER) return null;
        MultiblockMachineDefinition definition = (MultiblockMachineDefinition) md;
        return PATTERNS.computeIfAbsent(tier, t -> com.omnicrox.gtaa.api.GTAAStructures.pattern("hero_fabricator", "hero_tower_" + t)
                .where('~', controller(blocks(definition.get())))
                .where('A', blocks(block(BLOCKS[t][0], 0))
                        .or(abilities(PartAbility.IMPORT_ITEMS).setMinGlobalLimited(1).setPreviewCount(1))
                        .or(abilities(PartAbility.EXPORT_ITEMS).setMinGlobalLimited(1).setPreviewCount(1))
                        .or(abilities(PartAbility.IMPORT_FLUIDS).setPreviewCount(1))
                        .or(abilities(PartAbility.INPUT_ENERGY).setMinGlobalLimited(1).setMaxGlobalLimited(2).setPreviewCount(1))
                        .or(abilities(PartAbility.MAINTENANCE).setExactLimit(1)))
                .where('B', blocks(block(BLOCKS[t][1], 1)))
                .where('C', blocks(block(BLOCKS[t][2], 2)))
                .where('G', blocks(block(BLOCKS[t][3], 3)))
                .where('K', blocks(block(BLOCKS[t][4], 4)))
                .where('E', blocks(block(BLOCKS[t][5], 5)))
                .where(' ', any())
                .build());
    }

    public static final MultiblockMachineDefinition HERO_FABRICATOR = REGISTRATE
            .multiblock("hero_fabricator", HeroFabricatorMachine::new)
            .langValue("Hero Fabricator")
            .rotationState(RotationState.NON_Y_AXIS)
            .recipeType(GTAARecipeTypes.HERO_FABRICATION)
            .recipeModifiers(HeroFabricatorMachine::recipeModifier)
            .tooltips(com.omnicrox.apexlib.tooltip.ApexTooltips.of("Hero Fabrication")
                    .flavor("Every hero needs a suit. Every suit needs a tower.")
                    .info("Builds §cIron Man§7 marks and §9Powerborne§7 hero suits from GregTech parts")
                    .info("§65 tower tiers§7 (Steel Booth, Workshop, Armory, Hall of Heroes, Ascension Forge);")
                    .info(" the highest tier fully built counts, and a suit needs a tower of at least its tier")
                    .info("Parallels double each tier (§b1, 2, 4, 8, 16§7); each tier above a suit's makes it faster")
                    .info("The Multiblock Configurator builds and upgrades the tower one tier at a time")
                    .build())
            .appearanceBlock(GTBlocks.CASING_STEEL_SOLID)
            .pattern(definition -> pattern(definition, 1))
            .shapeInfos(definition -> GTAAGTNHMachines.variantShapes(pattern(definition, 1), pattern(definition, 2),
                    pattern(definition, 3), pattern(definition, 4), pattern(definition, 5)))
            .modelProperty(GTMachineModelProperties.RECIPE_LOGIC_STATUS, RecipeLogic.Status.IDLE)
            .model(createWorkableCasingMachineModel(new ResourceLocation("gtceu", "block/casings/solid/machine_casing_solid_steel"),
                    new ResourceLocation("gtceu", "block/multiblock/assembly_line")))
            .register();

    public static void init() {}
}
