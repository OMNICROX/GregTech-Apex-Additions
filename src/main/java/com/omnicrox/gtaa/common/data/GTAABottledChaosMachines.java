package com.omnicrox.gtaa.common.data;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.pattern.TraceabilityPredicate;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.common.data.models.GTMachineModels;
import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.api.GTAAStructures;
import com.omnicrox.gtaa.common.machine.multiblock.bottledchaos.BottledChaosMachine;
import com.omnicrox.gtaa.common.machine.part.CredentialHatchPartMachine;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.registries.ForgeRegistries;

import static com.gregtechceu.gtceu.api.pattern.Predicates.*;
import static com.gregtechceu.gtceu.common.data.models.GTMachineModels.createWorkableCasingMachineModel;
import static com.omnicrox.gtaa.GTAA.REGISTRATE;

/** Bottled Chaos (Twist Space Technology, GPL-3.0): the controller and its Credential Hatch. */
public final class GTAABottledChaosMachines {

    private GTAABottledChaosMachines() {}

    public static final PartAbility CREDENTIAL_HATCH_ABILITY = new PartAbility("gtapexadditions_credential_hatch");

    public static final MachineDefinition CREDENTIAL_HATCH = REGISTRATE
            .machine("bottled_chaos_credential_hatch", CredentialHatchPartMachine::new)
            .langValue("Bottled Chaos Credential Hatch")
            .tier(GTValues.UHV)
            .rotationState(RotationState.ALL)
            .abilities(CREDENTIAL_HATCH_ABILITY)
            .colorOverlayTieredHullModel(GTMachineModels.OVERLAY_ITEM_HATCH_INPUT, null, "overlay_pipe_in_emissive")
            .tooltips(Component.literal("§7One processing group of §dBottled Chaos§7: holds the group's credential"),
                    Component.literal("§7The two positions below it are the group's own inputs"),
                    Component.literal("§7Right-click with a bound credential to install it"),
                    Component.literal("§7Sneak + right-click with an empty hand takes it out"),
                    Component.literal("§7Right-click with an empty hand: routes, state and buffer"),
                    Component.literal("§7Screwdriver: pause / resume the group"),
                    Component.literal("§8Ported from Twist Space Technology"))
            .register();

    private static Block modBlock(String id, Block fallback) {
        Block b = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(id));
        return b == null || b == Blocks.AIR ? fallback : b;
    }

    /** a hatch position: the hatch casing, or what the position is for */
    private static TraceabilityPredicate casingOr(TraceabilityPredicate other) {
        return blocks(GTAABlocks.IRIDIUM_REINFORCED_NEUTRONIUM_CASING.get()).or(other);
    }

    public static final MultiblockMachineDefinition BOTTLED_CHAOS = REGISTRATE
            .multiblock("bottled_chaos", BottledChaosMachine::new)
            .langValue("Bottled Chaos")
            .rotationState(RotationState.NON_Y_AXIS)
            .recipeType(GTRecipeTypes.DUMMY_RECIPES)
            .tooltips(Component.literal("§7Machine Type: §fModularized Machine §7- §eProduction Chain Processor"),
                    Component.literal("§b§oCountless processes, one bottle."),
                    Component.literal("§7Runs whole production chains: raw input in, product out, intermediates stay inside"),
                    Component.literal("§eStructure modules§7 (a packed machine) give it machines; §ecredentials§7 in Credential Hatches choose the routes"),
                    Component.literal("§7Core: §eEnergy Sustainment Matrix§7 + §eStabilisation Field Generator§7 of one tier, Framework = UHV"),
                    Component.literal("§7Shaft and capacity-region glass: one tier, at least the core's; energy hatches no higher than the glass"),
                    Component.literal("§7Four capacity regions: empty (1) or 64 §eCapacity Blocks§7 of one tier (4 - 1024); a group spends its routes' weight"),
                    Component.literal("§71 group and 6 module slots; a §eParallel Hatch§7 in a module-slot position adds 2 groups and 6 slots per tier (IV = 1)"),
                    Component.literal("§7Groups with the same credential share one job"),
                    Component.literal("§7Right-click the controller with a packed module to install it; sneak + empty hand removes the last one"),
                    Component.literal("§8Ported from Twist Space Technology"))
            .appearanceBlock(GTAABlocks.IRIDIUM_REINFORCED_NEUTRONIUM_CASING)
            .pattern(definition -> GTAAStructures.pattern("bottled_chaos", "standard")
                    .where('~', controller(blocks(definition.get())))
                    .where('A', BottledChaosMachine.anyGlass())
                    .where('a', BottledChaosMachine.upgradeGlass())
                    .where('B', blocks(GTBlocks.SUPERCONDUCTING_COIL.get()))
                    .where('C', blocks(GTAABlocks.CONTAINMENT_FIELD_MACHINE_CASING.get()))
                    .where('D', blocks(GTAABlocks.ADVANCED_IRIDIUM_PLATED_CASING.get()))
                    .where('E', blocks(modBlock("gtna:radiant_naquadah_alloy_casing", GTBlocks.CASING_TUNGSTENSTEEL_ROBUST.get())))
                    .where('F', blocks(GTAABlocks.ADVANCED_FILTER_CASING.get()))
                    .where('G', BottledChaosMachine.capacityRegion())
                    .where('H', blocks(GTBlocks.HIGH_POWER_CASING.get()))
                    .where('I', blocks(Blocks.IRON_BARS))
                    .where('J', frames(GTMaterials.Neutronium))
                    .where('K', frames(GTMaterials.NaquadahAlloy))
                    .where('L', blocks(GTAABlocks.REINFORCED_BEDROCK_CASING.get()))
                    .where('M', blocks(GTAABlocks.HIGH_POWER_RADIATION_PROOF_CASING.get()))
                    .where('N', blocks(GTAABlocks.IRIDIUM_REINFORCED_NEUTRONIUM_CASING.get()))
                    .where('O', blocks(GTAABlocks.NEUTRONIUM_PIPE_CASING.get()))
                    .where('P', blocks(GTAABlocks.CRYOGENIC_COOLING_CASING.get()))
                    .where('Q', blocks(GTAABlocks.NEUTRONIUM_LOAD_BEARING_CASING.get()))
                    .where('R', blocks(GTAABlocks.ENERGY_CONDUCTION_GLASS.get()))
                    .where('S', BottledChaosMachine.matrix())
                    .where('T', BottledChaosMachine.fieldGenerator())
                    // a group: Credential Hatch on top, its two own inputs below
                    .where('U', casingOr(abilities(CREDENTIAL_HATCH_ABILITY).setPreviewCount(1)))
                    .where('V', casingOr(abilities(PartAbility.IMPORT_ITEMS, PartAbility.IMPORT_FLUIDS)))
                    .where('W', casingOr(abilities(PartAbility.IMPORT_ITEMS, PartAbility.IMPORT_FLUIDS)))
                    // module-slot positions: the Parallel Hatch goes here; hatches fit too
                    .where('X', casingOr(abilities(PartAbility.PARALLEL_HATCH).setMaxGlobalLimited(1).setPreviewCount(1))
                            .or(abilities(PartAbility.IMPORT_ITEMS, PartAbility.IMPORT_FLUIDS, PartAbility.EXPORT_ITEMS, PartAbility.EXPORT_FLUIDS))
                            .or(abilities(PartAbility.INPUT_ENERGY, PartAbility.INPUT_LASER)))
                    // the central hatches
                    .where('Y', casingOr(abilities(PartAbility.IMPORT_ITEMS).setPreviewCount(1))
                            .or(abilities(PartAbility.IMPORT_FLUIDS).setPreviewCount(1))
                            .or(abilities(PartAbility.EXPORT_ITEMS).setMinGlobalLimited(1).setPreviewCount(1))
                            .or(abilities(PartAbility.EXPORT_FLUIDS).setPreviewCount(1))
                            .or(abilities(PartAbility.INPUT_ENERGY, PartAbility.INPUT_LASER).setMinGlobalLimited(1).setPreviewCount(1))
                            .or(abilities(PartAbility.MAINTENANCE).setMaxGlobalLimited(1)))
                    .where(' ', any())
                    .build())
            .modelProperty(GTMachineModelProperties.RECIPE_LOGIC_STATUS, RecipeLogic.Status.IDLE)
            .model(createWorkableCasingMachineModel(GTAA.id("block/casing/iridium_reinforced_neutronium_casing"),
                    new ResourceLocation("gtceu", "block/multiblock/fusion_reactor")))
            .register();

    private static TraceabilityPredicate radiant() {
        return blocks(modBlock("gtna:radiant_naquadah_alloy_casing", GTBlocks.CASING_TUNGSTENSTEEL_ROBUST.get()));
    }

    /** Recipe Chain Validation Prototype (Twist Space Technology's BottledChaosPrototypeStructure) */
    public static final MultiblockMachineDefinition BOTTLED_CHAOS_PROTOTYPE = REGISTRATE
            .multiblock("bottled_chaos_prototype", com.omnicrox.gtaa.common.machine.multiblock.bottledchaos.BottledChaosPrototypeMachine::new)
            .langValue("Recipe Chain Validation Prototype")
            .rotationState(RotationState.NON_Y_AXIS)
            .recipeType(GTRecipeTypes.DUMMY_RECIPES)
            .tooltips(Component.literal("§7Machine Type: §fModularized Machine §7- §eProduction Chain Processor"),
                    Component.literal("§b§oA first step towards unattended production."),
                    Component.literal("§7The small Bottled Chaos: recipes up to §eUV§7, no core blocks"),
                    Component.literal("§73 Credential Hatches; a §eZPM§7 / §eUV§7 Parallel Hatch raises it to 4 / 5"),
                    Component.literal("§7Energy hatches up to 64A, no laser hatches"),
                    Component.literal("§7Capacity segment: empty (1) or 48 §eCapacity Blocks I§7 (4) or §eII§7 (16)"),
                    Component.literal("§7Modules, packaging and credentials work as on Bottled Chaos (see its GUI tabs)"),
                    Component.literal("§8Ported from Twist Space Technology"))
            .appearanceBlock(() -> modBlock("gtna:radiant_naquadah_alloy_casing", GTBlocks.CASING_TUNGSTENSTEEL_ROBUST.get()))
            .pattern(definition -> GTAAStructures.pattern("bottled_chaos", "prototype")
                    .where('~', controller(blocks(definition.get())))
                    .where('A', BottledChaosMachine.anyGlass())
                    .where('B', frames(GTMaterials.Germanium))
                    .where('C', blocks(GTAABlocks.COMPACT_FUSION_COIL_MK1.get()))
                    .where('D', blocks(GTAABlocks.ADVANCED_IRIDIUM_PLATED_CASING.get()))
                    .where('E', radiant())
                    .where('F', blocks(GTBlocks.HIGH_POWER_CASING.get()))
                    .where('G', blocks(GTAABlocks.REINFORCED_BEDROCK_CASING.get()))
                    .where('H', blocks(GTAABlocks.IRIDIUM_REINFORCED_NEUTRONIUM_CASING.get()))
                    .where('I', BottledChaosMachine.capacityRegion())
                    .where('J', radiant().or(abilities(CREDENTIAL_HATCH_ABILITY).setPreviewCount(1)))
                    .where('K', radiant().or(abilities(PartAbility.IMPORT_ITEMS, PartAbility.IMPORT_FLUIDS)))
                    .where('L', radiant().or(abilities(PartAbility.IMPORT_ITEMS, PartAbility.IMPORT_FLUIDS)))
                    .where('M', radiant()
                            .or(abilities(PartAbility.PARALLEL_HATCH).setMaxGlobalLimited(1))
                            .or(abilities(PartAbility.IMPORT_ITEMS).setPreviewCount(1))
                            .or(abilities(PartAbility.IMPORT_FLUIDS).setPreviewCount(1))
                            .or(abilities(PartAbility.EXPORT_ITEMS).setMinGlobalLimited(1).setPreviewCount(1))
                            .or(abilities(PartAbility.EXPORT_FLUIDS).setPreviewCount(1))
                            .or(abilities(PartAbility.INPUT_ENERGY).setMinGlobalLimited(1).setPreviewCount(1))
                            .or(abilities(PartAbility.MAINTENANCE).setMaxGlobalLimited(1)))
                    .where('R', frames(GTMaterials.Steel))
                    .where(' ', any())
                    .build())
            .modelProperty(GTMachineModelProperties.RECIPE_LOGIC_STATUS, RecipeLogic.Status.IDLE)
            .model(createWorkableCasingMachineModel(new ResourceLocation("gtceu", "block/casings/solid/machine_casing_robust_tungstensteel"),
                    new ResourceLocation("gtceu", "block/multiblock/fusion_reactor")))
            .register();

    public static void init() {}
}
