package com.omnicrox.gtaa.common.data;

import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.pattern.TraceabilityPredicate;
import com.lowdragmc.lowdraglib.utils.BlockInfo;
import com.omnicrox.apexlib.tooltip.ApexTooltips;
import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.common.machine.multiblock.bec.ContainmentFieldMachine;
import com.omnicrox.gtaa.common.machine.multiblock.bec.EntanglementApparatusMachine;
import com.omnicrox.gtaa.common.machine.multiblock.bec.MaxwellGateMachine;
import com.omnicrox.gtaa.common.machine.multiblock.bec.ObservationArrayMachine;
import com.omnicrox.gtaa.common.machine.multiblock.bec.TeleportationNodeMachine;
import com.omnicrox.gtaa.common.machine.part.bec.BecHatchPartMachine;
import com.omnicrox.gtaa.common.machine.part.bec.CondensateDetectorHatchPartMachine;
import com.omnicrox.gtaa.common.machine.part.bec.LosHatchPartMachine;
import com.omnicrox.gtaa.common.machine.part.bec.NaniteBusPartMachine;
import com.omnicrox.gtaa.common.machine.part.bec.NaniteDetectorHatchPartMachine;
import com.omnicrox.gtaa.common.machine.part.bec.NodeControllerHatchPartMachine;
import net.minecraft.network.chat.Component;

import static com.gregtechceu.gtceu.api.GTValues.UIV;
import static com.gregtechceu.gtceu.api.pattern.Predicates.*;
import static com.gregtechceu.gtceu.common.data.models.GTMachineModels.createWorkableCasingMachineModel;
import static com.omnicrox.gtaa.GTAA.REGISTRATE;

/**
 * Bose-Einstein Condensate machines and hatches, ported from GT5-Unofficial / TecTech (the BEC update by Recursive
 * Pineapple and the GTNH team). Structures are GT5U's BECStructureDefinitions, letter for letter.
 */
public final class GTAABecMachines {

    private GTAABecMachines() {}

    private static final String PORT = "GT5-Unofficial / TecTech (GTNH)";

    public static final PartAbility BEC_HATCH_ABILITY = new PartAbility("gtapexadditions_bec_hatch");
    public static final PartAbility NANITE_BUS_ABILITY = new PartAbility("gtapexadditions_nanite_bus");
    public static final PartAbility LOS_ABILITY = new PartAbility("gtapexadditions_los_connector");
    public static final PartAbility CONDENSATE_DETECTOR_ABILITY = new PartAbility("gtapexadditions_condensate_detector");
    public static final PartAbility NANITE_DETECTOR_ABILITY = new PartAbility("gtapexadditions_nanite_detector");
    public static final PartAbility NODE_CONTROLLER_ABILITY = new PartAbility("gtapexadditions_node_controller");

    // ---------------- hatches ----------------

    public static final MachineDefinition BEC_HATCH = REGISTRATE
            .machine("bec_hatch", BecHatchPartMachine::new)
            .langValue("Bose-Einstein Condensate Hatch")
            .tier(UIV).rotationState(RotationState.ALL)
            .abilities(BEC_HATCH_ABILITY)
            .overlayTieredHullModel(GTAA.id("block/machine/part/bec_hatch"))
            .tooltips(Component.literal("§7Joins its multiblock to a §bBose-Einstein Condensate§7 network through the"),
                    Component.literal("§7conduit (or BEC Hatch) in front of it"),
                    Component.literal("§7Paint it with a spray can: it only connects to conduits and hatches of its colour"))
            .register();

    public static final MachineDefinition NANITE_CONTAINMENT_BUS = REGISTRATE
            .machine("nanite_containment_bus", NaniteBusPartMachine::new)
            .langValue("Nanite Containment Bus")
            .tier(UIV).rotationState(RotationState.ALL)
            .abilities(NANITE_BUS_ABILITY)
            .overlayTieredHullModel(GTAA.id("block/machine/part/nanite_containment_bus"))
            .tooltips(Component.literal("§7Holds nanites for use in multiblocks"),
                    Component.literal("§7One kind, up to §e2,147,483,647§7; they are never used up"))
            .register();

    public static final MachineDefinition LOS_CONNECTOR_HATCH = REGISTRATE
            .machine("los_connector_hatch", LosHatchPartMachine::new)
            .langValue("Line-Of-Sight Connector Hatch")
            .tier(UIV).rotationState(RotationState.ALL)
            .abilities(LOS_ABILITY)
            .overlayTieredHullModel(GTAA.id("block/machine/part/los_connector_hatch"))
            .tooltips(Component.literal("§7Connects to another §6Line-Of-Sight Connector Hatch§7"),
                    Component.literal("§7Connectors must face each other; opaque blocks prevent connections"),
                    Component.literal("§7The maximum distance between two connectors is §e128§7 blocks"))
            .register();

    public static final MachineDefinition CONDENSATE_DETECTOR_HATCH = REGISTRATE
            .machine("condensate_detector_hatch", CondensateDetectorHatchPartMachine::new)
            .langValue("Bose-Einstein Condensate Detector Hatch")
            .tier(UIV).rotationState(RotationState.ALL)
            .abilities(CONDENSATE_DETECTOR_ABILITY)
            .overlayTieredHullModel(GTAA.id("block/machine/part/condensate_detector_hatch"))
            .tooltips(Component.literal("§7Checks the condensate stored in a §6Containment Field§7"),
                    Component.literal("§7Emits a redstone signal when the condition (set in its UI) is true"),
                    Component.literal("§7No filter: the total of all stored condensate"))
            .register();

    public static final MachineDefinition NANITE_DETECTOR_HATCH = REGISTRATE
            .machine("nanite_detector_hatch", NaniteDetectorHatchPartMachine::new)
            .langValue("Nanite Tier Detector Hatch")
            .tier(UIV).rotationState(RotationState.ALL)
            .abilities(NANITE_DETECTOR_ABILITY)
            .overlayTieredHullModel(GTAA.id("block/machine/part/nanite_detector_hatch"))
            .tooltips(Component.literal("§7Checks the nanite tier requested by a §6Teleportation Node§7"),
                    Component.literal("§7Emits a redstone signal when the condition (set in its UI) is true"),
                    Component.literal("§7Analog mode ignores the threshold and emits the requested tier"))
            .register();

    public static final MachineDefinition NODE_CONTROLLER_HATCH = REGISTRATE
            .machine("node_controller_hatch", NodeControllerHatchPartMachine::new)
            .langValue("Teleportation Node Controller Hatch")
            .tier(UIV).rotationState(RotationState.ALL)
            .abilities(NODE_CONTROLLER_ABILITY)
            .overlayTieredHullModel(GTAA.id("block/machine/part/node_controller_hatch"))
            .tooltips(Component.literal("§7Pauses a §6Teleportation Node§7 while it receives a redstone signal"),
                    Component.literal("§7Immediately, or upon entering the next step (set in its UI)"),
                    Component.literal("§7Paused nodes use no condensate and do not fail from contaminants"))
            .register();

    // ---------------- structure helpers ----------------

    private static TraceabilityPredicate casing(java.util.function.Supplier<? extends net.minecraft.world.level.block.Block> b) {
        return blocks(b.get());
    }

    private static TraceabilityPredicate common(TraceabilityPredicate b) {
        return b;
    }

    /** the Maxwell Gate's input hatch ('1'): a BEC Hatch whose position the gate remembers */
    private static TraceabilityPredicate gateInput() {
        return new TraceabilityPredicate(MaxwellGateMachine::recordInput,
                () -> new BlockInfo[] { BlockInfo.fromBlockState(BEC_HATCH.getBlock().defaultBlockState()) });
    }

    private static final String BEC_TOOLTIP_TAIL = "§aSupports Multi-Amp and Laser Hatches!";

    // ---------------- multiblocks ----------------

    public static final MultiblockMachineDefinition ENTANGLEMENT_APPARATUS = REGISTRATE
            .multiblock("bec_entanglement_apparatus", EntanglementApparatusMachine::new)
            .langValue("Bose-Einstein Condensate Entanglement Apparatus")
            .rotationState(RotationState.NON_Y_AXIS)
            .recipeType(GTAARecipeTypes.CONDENSATE_GENERATOR)
            .tooltips(ApexTooltips.of("BEC Generator, Condensate Entangler, Input Hatch")
                    .info("Converts fluids into §bEntangled Condensate")
                    .info("Entangled Condensate can only be moved by a §6Bose-Einstein Condensate Conduit")
                    .info("Condensate is made even if there is no space in the network")
                    .info("Condensate can only be stored in a §6Bose-Einstein Condensate Containment Field")
                    .info("Performs complex parallels: uses as much fluid as the supplied EU/t allows")
                    .info("Processing time is the longest of all the condensates being made")
                    .info(BEC_TOOLTIP_TAIL)
                    .portedFrom(PORT).build())
            .appearanceBlock(GTAABlocks.BEC_ELECTROMAGNETICALLY_ISOLATED_CASING)
            .pattern(def -> com.omnicrox.gtaa.api.GTAAStructures.pattern("bec", "entanglement_apparatus")
                    .where('~', controller(blocks(def.get())))
                    .where('A', casing(GTAABlocks.BEC_COHERENCE_PRESERVING_PLASMA_CONDUIT))
                    .where('B', casing(GTAABlocks.BEC_ELECTROMAGNETICALLY_ISOLATED_CASING))
                    .where('C', casing(GTAABlocks.BEC_FINE_STRUCTURE_CONSTANT_MANIPULATOR))
                    .where('D', casing(GTAABlocks.BEC_CONFLICT_INDUCEMENT_CASING))
                    .where('E', casing(GTAABlocks.BEC_PEACE_ENFORCEMENT_CASING))
                    .where('F', casing(GTAABlocks.BEC_CONDENSATE_TRANSFORMATIVE_COIL))
                    .where('G', casing(GTAABlocks.BEC_ELECTROMAGNETIC_WAVEGUIDE))
                    .where('1', casing(GTAABlocks.BEC_ELECTROMAGNETICALLY_ISOLATED_CASING)
                            .or(abilities(com.gregtechceu.gtceu.api.machine.multiblock.PartAbility.IMPORT_FLUIDS).setMinGlobalLimited(1).setPreviewCount(1))
                            .or(abilities(com.gregtechceu.gtceu.api.machine.multiblock.PartAbility.IMPORT_ITEMS).setPreviewCount(1))
                            .or(abilities(com.gregtechceu.gtceu.api.machine.multiblock.PartAbility.INPUT_ENERGY,
                                    com.gregtechceu.gtceu.api.machine.multiblock.PartAbility.INPUT_LASER).setMinGlobalLimited(1).setPreviewCount(1)))
                    .where('2', casing(GTAABlocks.BEC_FINE_STRUCTURE_CONSTANT_MANIPULATOR)
                            .or(abilities(BEC_HATCH_ABILITY).setMinGlobalLimited(1).setPreviewCount(1)))
                    .where(' ', any())
                    .build())
            .modelProperty(GTMachineModelProperties.RECIPE_LOGIC_STATUS, RecipeLogic.Status.IDLE)
            .model(createWorkableCasingMachineModel(GTAA.id("block/casing/bec_electromagnetically_isolated_casing"),
                    GTAA.id("block/multiblock/bec_entanglement_apparatus")))
            .register();

    public static final MultiblockMachineDefinition CONTAINMENT_FIELD = REGISTRATE
            .multiblock("bec_containment_field", ContainmentFieldMachine::new)
            .langValue("Bose-Einstein Condensate Containment Field")
            .rotationState(RotationState.NON_Y_AXIS)
            .recipeType(com.gregtechceu.gtceu.common.data.GTRecipeTypes.DUMMY_RECIPES)
            .tooltips(ApexTooltips.of("BEC Storage, Entangled Condensate Storage")
                    .info("Contained condensate is exposed to all Observation Arrays on its network")
                    .info("Condensate routing can be controlled with a §6Bose-Einstein Condensate Maxwell Gate")
                    .info("Storage capacity is the §bfield strength§7, set in the UI:")
                    .info(" 1 unit of field strength stores 1 L of condensate and uses 1 EU/t")
                    .info("Several fields on one network split injected condensate by capacity")
                    .warning("Overfilled: 1/10 of its condensate is deleted every second")
                    .warning("If the field shuts down at any point, its contents are voided")
                    .info("The §6Bose-Einstein Condensate Detector Hatch§7 reads stored condensate levels")
                    .info(BEC_TOOLTIP_TAIL)
                    .portedFrom(PORT).build())
            .appearanceBlock(GTAABlocks.BEC_FINE_STRUCTURE_CONSTANT_MANIPULATOR)
            .pattern(def -> com.omnicrox.gtaa.api.GTAAStructures.pattern("bec", "containment_field")
                    .where('~', controller(blocks(def.get())))
                    .where('A', casing(GTAABlocks.BEC_COHERENCE_PRESERVING_PLASMA_CONDUIT))
                    .where('B', casing(GTAABlocks.BEC_ELECTROMAGNETICALLY_ISOLATED_CASING)
                            .or(abilities(com.gregtechceu.gtceu.api.machine.multiblock.PartAbility.INPUT_ENERGY,
                                    com.gregtechceu.gtceu.api.machine.multiblock.PartAbility.INPUT_LASER).setMinGlobalLimited(1).setPreviewCount(1))
                            .or(abilities(CONDENSATE_DETECTOR_ABILITY).setPreviewCount(1)))
                    .where('C', casing(GTAABlocks.BEC_FINE_STRUCTURE_CONSTANT_MANIPULATOR))
                    .where('D', casing(GTAABlocks.BEC_CONFLICT_INDUCEMENT_CASING))
                    .where('E', casing(GTAABlocks.BEC_PEACE_ENFORCEMENT_CASING))
                    .where('F', casing(GTAABlocks.BEC_CONDENSATE_TRANSFORMATIVE_COIL))
                    .where('G', casing(GTAABlocks.BEC_CONDENSATE_GUIDANCE_COIL))
                    .where('H', casing(GTAABlocks.BEC_ELECTROMAGNETIC_WAVEGUIDE))
                    .where('1', casing(GTAABlocks.BEC_FINE_STRUCTURE_CONSTANT_MANIPULATOR)
                            .or(abilities(BEC_HATCH_ABILITY).setMinGlobalLimited(1).setPreviewCount(1)))
                    .where(' ', any())
                    .build())
            .modelProperty(GTMachineModelProperties.RECIPE_LOGIC_STATUS, RecipeLogic.Status.IDLE)
            .model(createWorkableCasingMachineModel(GTAA.id("block/casing/bec_fine_structure_constant_manipulator"),
                    GTAA.id("block/multiblock/bec_containment_field")))
            .register();

    public static final MultiblockMachineDefinition OBSERVATION_ARRAY = REGISTRATE
            .multiblock("bec_observation_array", ObservationArrayMachine::new)
            .langValue("Bose-Einstein Condensate Observation Array")
            .rotationState(RotationState.NON_Y_AXIS)
            .recipeType(GTAARecipeTypes.CONDENSATE_ASSEMBLY)
            .tooltips(ApexTooltips.of("BEC Assembler, Observation Array")
                    .info("Supplies nanites, power and condensate to §6Bose-Einstein Condensate Teleportation Nodes")
                    .info("Nanites must be stored in a §6Nanite Containment Bus")
                    .info("Mixed nanites count as the §nlowest§7 tier of them all")
                    .info("Only §e30,720§7 nanites can be provided at once; the rest are ignored")
                    .info("Nodes stall if they request more power than the array can provide")
                    .info("A recipe's condensate can arrive any time while it crafts; missing at the end, the craft fails")
                    .info("Condensate the recipe does not ask for slows crafting down")
                    .warning("More than 3 unrequested condensates while a node runs: the craft fails at once")
                    .info(BEC_TOOLTIP_TAIL)
                    .portedFrom(PORT).build())
            .appearanceBlock(GTAABlocks.BEC_COHERENCE_PRESERVING_PLASMA_CONDUIT)
            .pattern(def -> com.omnicrox.gtaa.api.GTAAStructures.pattern("bec", "observation_array")
                    .where('~', controller(blocks(def.get())))
                    .where('A', casing(GTAABlocks.BEC_COHERENCE_PRESERVING_PLASMA_CONDUIT))
                    .where('B', casing(GTAABlocks.BEC_ELECTROMAGNETICALLY_ISOLATED_CASING))
                    .where('C', casing(GTAABlocks.BEC_FINE_STRUCTURE_CONSTANT_MANIPULATOR))
                    .where('D', casing(GTAABlocks.BEC_CONFLICT_INDUCEMENT_CASING))
                    .where('E', casing(GTAABlocks.BEC_PEACE_ENFORCEMENT_CASING))
                    .where('F', casing(GTAABlocks.BEC_CONDENSATE_TRANSFORMATIVE_COIL))
                    .where('G', casing(GTAABlocks.BEC_CONDENSATE_GUIDANCE_COIL))
                    .where('H', casing(GTAABlocks.BEC_ELECTROMAGNETIC_WAVEGUIDE))
                    .where('1', casing(GTAABlocks.BEC_ELECTROMAGNETICALLY_ISOLATED_CASING)
                            .or(abilities(com.gregtechceu.gtceu.api.machine.multiblock.PartAbility.INPUT_ENERGY,
                                    com.gregtechceu.gtceu.api.machine.multiblock.PartAbility.INPUT_LASER).setMinGlobalLimited(1).setPreviewCount(1))
                            .or(abilities(NANITE_BUS_ABILITY).setMinGlobalLimited(1).setPreviewCount(1)))
                    .where('2', casing(GTAABlocks.BEC_FINE_STRUCTURE_CONSTANT_MANIPULATOR)
                            .or(abilities(BEC_HATCH_ABILITY).setPreviewCount(1)))
                    .where('3', casing(GTAABlocks.BEC_FINE_STRUCTURE_CONSTANT_MANIPULATOR)
                            .or(abilities(LOS_ABILITY).setMinGlobalLimited(1).setPreviewCount(1)))
                    .where(' ', any())
                    .build())
            .modelProperty(GTMachineModelProperties.RECIPE_LOGIC_STATUS, RecipeLogic.Status.IDLE)
            .model(createWorkableCasingMachineModel(GTAA.id("block/casing/bec_coherence_preserving_plasma_conduit"),
                    GTAA.id("block/multiblock/bec_observation_array")))
            .register();

    public static final MultiblockMachineDefinition TELEPORTATION_NODE = REGISTRATE
            .multiblock("bec_teleportation_node", TeleportationNodeMachine::new)
            .langValue("Bose-Einstein Condensate Teleportation Node")
            .rotationState(RotationState.NON_Y_AXIS)
            .recipeType(GTAARecipeTypes.CONDENSATE_ASSEMBLY)
            .tooltips(ApexTooltips.of("BEC I/O Node, Input Bus, Output Bus")
                    .info("Teleports items into and out of the §6Bose-Einstein Condensate Observation Array")
                    .info("Link it to an Observation Array with a §6Line-Of-Sight Connector Hatch")
                    .info("Each item slot of a recipe has a §bnanite tier§7; to get through that slot it needs a")
                    .info(" nanite of the same or a higher tier. More nanites craft faster (linearly);")
                    .info(" a higher tier than requested slows that slot down by 2^(provided - requested)")
                    .info("The EU/t stays constant even when paused, stalled or slowed; each parallel adds its EU/t")
                    .info("This multiblock does not overclock")
                    .info("Min / max parallels and a §6Speed Divisor§7 can be set in the UI")
                    .info("The §6Nanite Tier Detector Hatch§7 reads the requested nanites;")
                    .info(" the §6Teleportation Node Controller Hatch§7 pauses the node")
                    .portedFrom(PORT).build())
            .appearanceBlock(GTAABlocks.BEC_COHERENCE_PRESERVING_PLASMA_CONDUIT)
            .pattern(def -> com.omnicrox.gtaa.api.GTAAStructures.pattern("bec", "teleportation_node")
                    .where('~', controller(blocks(def.get())))
                    .where('A', casing(GTAABlocks.BEC_COHERENCE_PRESERVING_PLASMA_CONDUIT))
                    .where('B', casing(GTAABlocks.BEC_ELECTROMAGNETICALLY_ISOLATED_CASING)
                            .or(abilities(com.gregtechceu.gtceu.api.machine.multiblock.PartAbility.IMPORT_ITEMS).setMinGlobalLimited(1).setPreviewCount(1))
                            .or(abilities(com.gregtechceu.gtceu.api.machine.multiblock.PartAbility.EXPORT_ITEMS).setMinGlobalLimited(1).setPreviewCount(1))
                            .or(abilities(NANITE_DETECTOR_ABILITY).setPreviewCount(1))
                            .or(abilities(NODE_CONTROLLER_ABILITY).setPreviewCount(1)))
                    .where('C', casing(GTAABlocks.BEC_FINE_STRUCTURE_CONSTANT_MANIPULATOR))
                    .where('D', casing(GTAABlocks.BEC_CONFLICT_INDUCEMENT_CASING))
                    .where('E', casing(GTAABlocks.BEC_PEACE_ENFORCEMENT_CASING))
                    .where('F', casing(GTAABlocks.BEC_CONDENSATE_TRANSFORMATIVE_COIL))
                    .where('G', casing(GTAABlocks.BEC_CONDENSATE_GUIDANCE_COIL))
                    .where('H', casing(GTAABlocks.BEC_ELECTROMAGNETIC_WAVEGUIDE))
                    .where('1', casing(GTAABlocks.BEC_FINE_STRUCTURE_CONSTANT_MANIPULATOR)
                            .or(abilities(LOS_ABILITY).setExactLimit(1).setPreviewCount(1)))
                    .where(' ', any())
                    .build())
            .modelProperty(GTMachineModelProperties.RECIPE_LOGIC_STATUS, RecipeLogic.Status.IDLE)
            .model(createWorkableCasingMachineModel(GTAA.id("block/casing/bec_coherence_preserving_plasma_conduit"),
                    GTAA.id("block/multiblock/bec_teleportation_node")))
            .register();

    public static final MultiblockMachineDefinition MAXWELL_GATE = REGISTRATE
            .multiblock("bec_maxwell_gate", MaxwellGateMachine::new)
            .langValue("Bose-Einstein Condensate Maxwell Gate")
            .rotationState(RotationState.NON_Y_AXIS)
            .recipeType(com.gregtechceu.gtceu.common.data.GTRecipeTypes.DUMMY_RECIPES)
            .tooltips(ApexTooltips.of("BEC Diode, Storage Bus")
                    .flavor("Maxwell's Demon's Big Brother")
                    .info("Controls the visibility and flow of condensate in the network")
                    .info("Condensate on the left hatch's network is exposed to the right hatch's network, not back:")
                    .info(" an §6Entanglement Apparatus§7 can only push condensate from the right hatch to the left")
                    .info(" an §6Observation Array§7 can only pull condensate from the left hatch to the right")
                    .info("One filter slot per condensate type in the UI; no filters set: everything passes")
                    .info("Fluid input hatches override the filters with the condensates of their fluids")
                    .info("Use a §6Machine Controller Cover§7 (or the power button) to switch the flow")
                    .info("Uses §e1A UIV§7 while active, whatever either network does")
                    .info(BEC_TOOLTIP_TAIL)
                    .portedFrom(PORT).build())
            .appearanceBlock(GTAABlocks.BEC_ELECTROMAGNETICALLY_ISOLATED_CASING)
            .pattern(def -> com.omnicrox.gtaa.api.GTAAStructures.pattern("bec", "maxwell_gate")
                    .where('~', controller(blocks(def.get())))
                    .where('A', casing(GTAABlocks.BEC_COHERENCE_PRESERVING_PLASMA_CONDUIT))
                    .where('B', casing(GTAABlocks.BEC_ELECTROMAGNETICALLY_ISOLATED_CASING)
                            .or(abilities(com.gregtechceu.gtceu.api.machine.multiblock.PartAbility.IMPORT_FLUIDS).setPreviewCount(1))
                            .or(abilities(com.gregtechceu.gtceu.api.machine.multiblock.PartAbility.INPUT_ENERGY,
                                    com.gregtechceu.gtceu.api.machine.multiblock.PartAbility.INPUT_LASER).setMinGlobalLimited(1).setPreviewCount(1)))
                    .where('C', casing(GTAABlocks.BEC_FINE_STRUCTURE_CONSTANT_MANIPULATOR))
                    .where('D', casing(GTAABlocks.BEC_CONFLICT_INDUCEMENT_CASING))
                    .where('E', casing(GTAABlocks.BEC_PEACE_ENFORCEMENT_CASING))
                    .where('F', casing(GTAABlocks.BEC_CONDENSATE_TRANSFORMATIVE_COIL))
                    .where('G', casing(GTAABlocks.BEC_CONDENSATE_GUIDANCE_COIL))
                    .where('H', casing(GTAABlocks.BEC_ELECTROMAGNETIC_WAVEGUIDE))
                    .where('1', gateInput())
                    .where('2', abilities(BEC_HATCH_ABILITY))
                    .where(' ', any())
                    .build())
            .modelProperty(GTMachineModelProperties.RECIPE_LOGIC_STATUS, RecipeLogic.Status.IDLE)
            .model(createWorkableCasingMachineModel(GTAA.id("block/casing/bec_electromagnetically_isolated_casing"),
                    GTAA.id("block/multiblock/bec_maxwell_gate")))
            .register();

    public static void init() {}
}
