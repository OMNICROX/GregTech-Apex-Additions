package com.omnicrox.gtaa.common.data;

import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.pattern.FactoryBlockPattern;
import com.gregtechceu.gtceu.api.pattern.TraceabilityPredicate;
import com.gregtechceu.gtceu.api.pattern.error.PatternStringError;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.lowdragmc.lowdraglib.utils.BlockInfo;
import com.omnicrox.apexlib.tooltip.ApexTooltips;
import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.api.GTAAStructures;
import com.omnicrox.gtaa.common.machine.multiblock.gtnl.GTNLWirelessMultiMachine;
import com.omnicrox.gtaa.common.machine.multiblock.gtpp.GTPPIndustrialMachine;
import com.omnicrox.gtaa.common.machine.multiblock.gtpp.GTPPIndustrialMachine.Spec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

import java.util.Arrays;
import java.util.Objects;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

import static com.gregtechceu.gtceu.api.pattern.Predicates.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;
import static com.omnicrox.gtaa.GTAA.REGISTRATE;

/**
 * GT++ / GregTech 5 Unofficial machines (and GTAA's own Architecture Fabricator, built on them). Structures: GT5U's shapes
 * (structures/gtpp_industrial.json, gt5u.json, gtnl_aquatic.json); numbers: each GT5U class; names and controller faces:
 * GT New Horizons'. Based on GregTech 5 Unofficial and GT++ (GTNH team, LGPL-3.0).
 */
public final class GTAAGTPPMachines {

    private GTAAGTPPMachines() {}

    private static final String FROM = "GT5-Unofficial / GT++ (GT New Horizons)";

    // ---------------- structure parts ----------------

    /** the casing that takes the hatches: at least {@code min} of it (GT5U checkCasingMin) */
    private static TraceabilityPredicate hatches(Supplier<? extends Block> casing, int min, boolean muffler) {
        TraceabilityPredicate p = blocks(casing.get()).setMinGlobalLimited(min)
                .or(abilities(PartAbility.IMPORT_ITEMS).setPreviewCount(1))
                .or(abilities(PartAbility.EXPORT_ITEMS).setPreviewCount(1))
                .or(abilities(PartAbility.IMPORT_FLUIDS).setPreviewCount(1))
                .or(abilities(PartAbility.EXPORT_FLUIDS).setPreviewCount(1))
                .or(abilities(PartAbility.MAINTENANCE).setMaxGlobalLimited(1).setPreviewCount(1))
                .or(abilities(PartAbility.INPUT_ENERGY, PartAbility.INPUT_LASER).setMinGlobalLimited(1).setMaxGlobalLimited(2)
                        .setPreviewCount(1));
        return muffler ? p.or(abilities(PartAbility.MUFFLER).setExactLimit(1)) : p;
    }

    /**
     * GT5U chainItemPipeCasings: Tin 1, Brass 2, Electrum 3, Platinum 4, Osmium 5, (Quantium 6, Fluxed Electrum 7: not in
     * this version yet), Black Plutonium 8; all the same in one machine.
     */
    private static TraceabilityPredicate itemPipes() {
        Supplier<Block[]> tiers = () -> new Block[] { GTAABlocks.TIN_ITEM_PIPE_CASING.get(), GTAABlocks.BRASS_ITEM_PIPE_CASING.get(),
                GTAABlocks.ELECTRUM_ITEM_PIPE_CASING.get(), GTAABlocks.PLATINUM_ITEM_PIPE_CASING.get(),
                GTAABlocks.OSMIUM_ITEM_PIPE_CASING.get(), null, null, GTAABlocks.BLACK_PLUTONIUM_ITEM_PIPE_CASING.get() };
        return new TraceabilityPredicate(s -> {
            Block[] arr = tiers.get();
            Block here = s.getBlockState().getBlock();
            int tier = 0;
            for (int i = 0; i < arr.length; i++) if (arr[i] == here) tier = i + 1;
            if (tier == 0) return false;
            Object current = s.getMatchContext().getOrPut(GTPPIndustrialMachine.ITEM_PIPE, tier);
            if (!current.equals(tier)) {
                s.setError(new PatternStringError("Item Pipe Casings must all be the same tier"));
                return false;
            }
            return true;
        }, () -> Arrays.stream(tiers.get()).filter(Objects::nonNull).map(b -> BlockInfo.fromBlockState(b.defaultBlockState()))
                .toArray(BlockInfo[]::new));
    }

    private static ResourceLocation own(String casing) {
        return GTAA.id("block/casing/" + casing);
    }

    private static ResourceLocation gt(String path) {
        return new ResourceLocation("gtceu", path);
    }

    private static MultiblockMachineDefinition machine(String id, String name,
                                                      java.util.function.Function<com.gregtechceu.gtceu.api.machine.IMachineBlockEntity, ? extends com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine> factory,
                                                      ApexTooltips tips, Supplier<? extends Block> appearance, ResourceLocation casing,
                                                      ResourceLocation face, UnaryOperator<FactoryBlockPattern> where, GTRecipeType... types) {
        return REGISTRATE.multiblock(id, factory)
                .langValue(name)
                .rotationState(RotationState.NON_Y_AXIS)
                .recipeTypes(types)
                .recipeModifiers(GTNLWirelessMultiMachine::recipeModifier)
                .tooltips((id.equals("architecture_fabricator") ? tips.info("GTAA's own machine (numbers from GT++'s Amazon Warehousing Depot)")
                        : tips.portedFrom(FROM)).build())
                .appearanceBlock(appearance)
                .pattern(definition -> where.apply(GTAAStructures.pattern("gtpp_industrial", id))
                        .where('~', controller(blocks(definition.get())))
                        .where(' ', any())
                        .build())
                .workableCasingModel(casing, face != null ? face : GTAA.id("block/multiblock/gtpp/" + id))
                .register();
    }

    // ---------------- the machines ----------------

    /** GT5U MTEIndustrialPackager (Amazon Warehousing Depot): 16 parallels per tier, speed 1 + Item Pipe Casing tier, 75% EU */
    public static final MultiblockMachineDefinition INDUSTRIAL_PACKAGER = machine("industrial_packager", "Amazon Warehousing Depot",
            h -> new GTPPIndustrialMachine(h, new Spec().perTier(16).duration(m -> 1.0 / (m.itemPipeTier() + 1)).eu(0.75)),
            ApexTooltips.of("Packer").parallel("16 per voltage tier").speed("+100% speed per Item Pipe Casing tier")
                    .info("§b75% EU Usage"),
            GTAABlocks.SUPPLY_DEPOT_CASING, own("supply_depot_casing"), null,
            p -> p.where('A', GTAAGTNHMachines.anyGlass()).where('B', itemPipes()).where('C', frames(GTMaterials.Iron))
                    .where('D', hatches(GTAABlocks.SUPPLY_DEPOT_CASING, 4, true)),
            PACKER_RECIPES);

    /** GT5U MTEIndustrialWireMill: 4 parallels per tier, speed 1 + 0.5 per Item Pipe Casing tier, 75% EU */
    public static final MultiblockMachineDefinition INDUSTRIAL_WIRE_FACTORY = machine("industrial_wire_factory", "Industrial Wire Factory",
            h -> new GTPPIndustrialMachine(h, new Spec().perTier(4).duration(m -> 1 / (1 + 0.5 * m.itemPipeTier())).eu(0.75)),
            ApexTooltips.of("Wiremill").parallel("4 per voltage tier").speed("+50% speed per Item Pipe Casing tier")
                    .info("§b75% EU Usage"),
            GTAABlocks.WIRE_FACTORY_CASING, own("wire_factory_casing"), null,
            p -> p.where('A', itemPipes()).where('B', GTAAGTNHMachines.anyGlass())
                    .where('C', hatches(GTAABlocks.WIRE_FACTORY_CASING, 14, true)),
            WIREMILL_RECIPES);

    /** GT++ MTEIndustrialMacerator, tier 1: 2 parallels per tier, 1.6x speed (the tier-2 upgrade chip is not ported yet) */
    public static final MultiblockMachineDefinition MACERATION_STACK = machine("maceration_stack", "Industrial Maceration Stack",
            h -> new GTPPIndustrialMachine(h, new Spec().perTier(2).speed(1.6)),
            ApexTooltips.of("Macerator").parallel("2 per voltage tier").speed("60% faster than a single machine"),
            GTBlocks.CASING_TITANIUM_STABLE, gt("block/casings/solid/machine_casing_stable_titanium"), null,
            p -> p.where('C', blocks(GTBlocks.CASING_TITANIUM_STABLE.get()).setMinGlobalLimited(26)
                    .or(abilities(PartAbility.IMPORT_ITEMS).setPreviewCount(1))
                    .or(abilities(PartAbility.EXPORT_ITEMS).setPreviewCount(1))
                    .or(abilities(PartAbility.MAINTENANCE).setMaxGlobalLimited(1).setPreviewCount(1))
                    .or(abilities(PartAbility.INPUT_ENERGY, PartAbility.INPUT_LASER).setMinGlobalLimited(1).setMaxGlobalLimited(2).setPreviewCount(1))
                    .or(abilities(PartAbility.MUFFLER).setExactLimit(1))),
            MACERATOR_RECIPES);

    /** any full block that gives light (sea lanterns, glowstone, froglights, lit lamps, RE:Arch's light blocks...) */
    private static TraceabilityPredicate lights() {
        return new TraceabilityPredicate(st -> {
            var state = st.getBlockState();
            if (state.getLightEmission() < 10) return false;
            try {
                return net.minecraft.world.level.block.Block.isShapeFullBlock(state.getCollisionShape(st.getWorld(), st.getPos()));
            } catch (Exception e) {
                return false;
            }
        }, () -> new BlockInfo[] { BlockInfo.fromBlockState(net.minecraft.world.level.block.Blocks.SEA_LANTERN.defaultBlockState()),
                BlockInfo.fromBlockState(net.minecraft.world.level.block.Blocks.GLOWSTONE.defaultBlockState()),
                BlockInfo.fromBlockState(net.minecraft.world.level.block.Blocks.OCHRE_FROGLIGHT.defaultBlockState()) });
    }

    private static TraceabilityPredicate sawbench() {
        Block b = net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(new ResourceLocation("gtnh_arch", "sawbench"));
        return b == net.minecraft.world.level.block.Blocks.AIR ? frames(GTMaterials.Steel) : blocks(b);
    }

    /**
     * V's design: mass production of RE:Arch shapes and Chipped variants at Amazon Warehousing Depot numbers. Built as
     * three fluted, twisting needle spires round a domed workshop on a round plaza (37 x 63 x 37, V's reference picture;
     * tools/structures/architecture_fabricator.py): Clean Stainless fins over Solid Steel grooves, light strips in the
     * grooves, a Solid Steel deck (the hatches go there), the hub with a glass band, the sawbenches and the Item Pipe ring.
     */
    public static final MultiblockMachineDefinition ARCHITECTURE_FABRICATOR = machine("architecture_fabricator", "Architecture Fabricator",
            com.omnicrox.gtaa.common.machine.multiblock.ArchitectureFabricatorMachine::new,
            ApexTooltips.of("Architecture Fabrication").parallel("16 per voltage tier").speed("+100% speed per Item Pipe Casing tier")
                    .info("§b75% EU Usage")
                    .info("Pick the target in the controller: an RE:Architecture Craft shape (sawbench ratios) or a Chipped variant")
                    .info("Cuts every block in its input buses, ME Stocking Input Buses included")
                    .info("ME Pattern Buffer: each pattern makes the shape, Face Panel or variant it outputs")
                    .info("§7Three fluted spires round a workshop; hatches and buses go on the Solid Steel deck")
                    .info("§7Its lights take any light block: sea lanterns, glowstone, froglights, lit lamps"),
            GTBlocks.CASING_STEEL_SOLID, own("supply_depot_casing"), gt("block/multiblock/gcym/large_assembler"),
            p -> p.where('P', blocks(GTBlocks.CASING_STEEL_SOLID.get()).setMinGlobalLimited(800)
                            .or(abilities(PartAbility.IMPORT_ITEMS).setMinGlobalLimited(1).setPreviewCount(1))
                            .or(abilities(PartAbility.EXPORT_ITEMS).setMinGlobalLimited(1).setPreviewCount(1))
                            .or(abilities(PartAbility.MAINTENANCE).setMaxGlobalLimited(1).setPreviewCount(1))
                            .or(abilities(PartAbility.INPUT_ENERGY, PartAbility.INPUT_LASER).setMinGlobalLimited(1).setMaxGlobalLimited(2)
                                    .setPreviewCount(1)))
                    .where('T', blocks(GTBlocks.CASING_STEEL_SOLID.get()))
                    .where('W', blocks(GTBlocks.CASING_STAINLESS_CLEAN.get()))
                    .where('R', blocks(GTBlocks.CASING_ALUMINIUM_FROSTPROOF.get()))
                    .where('K', blocks(GTBlocks.CASING_TUNGSTENSTEEL_ROBUST.get()))
                    .where('A', blocks(GTAABlocks.SUPPLY_DEPOT_CASING.get()))
                    .where('G', GTAAGTNHMachines.anyGlass()).where('B', itemPipes())
                    .where('3', blocks(GTBlocks.CASING_TITANIUM_GEARBOX.get()))
                    .where('F', frames(GTMaterials.Steel)).where('Y', frames(GTMaterials.TungstenSteel))
                    .where('S', sawbench()).where('N', lights()),
            GTAARecipeTypes.ARCHITECTURE_FABRICATOR);

    /** GT5U MTEIndustrialFishingPond ("Zhuhai - Fishing Port"): see FishingPortMachine */
    public static final MultiblockMachineDefinition FISHING_PORT = REGISTRATE
            .multiblock("fishing_port", com.omnicrox.gtaa.common.machine.multiblock.gtpp.FishingPortMachine::new)
            .langValue("Zhuhai - Fishing Port")
            .rotationState(RotationState.NON_Y_AXIS)
            .recipeType(GTAARecipeTypes.FISHING_POND)
            .recipeModifiers(com.omnicrox.gtaa.common.machine.multiblock.gtpp.FishingPortMachine::recipeModifier,
                    com.gregtechceu.gtceu.common.data.GTRecipeModifiers.OC_NON_PERFECT, com.gregtechceu.gtceu.common.data.GTRecipeModifiers.BATCH_MODE)
            .tooltips(ApexTooltips.of("Fishing Pond")
                    .info("Circuit §e14§7: fish, §e15§7: junk, §e16§7: treasure (the fishing loot tables)")
                    .info("§62 x (energy tier + 1)§7 parallels")
                    .info("Fills its pond with water once built")
                    .portedFrom(FROM).build())
            .appearanceBlock(GTAABlocks.AQUATIC_CASING)
            .pattern(definition -> GTAAStructures.pattern("gtnl_aquatic", "fishing_port")
                    .where('~', controller(blocks(definition.get())))
                    .where('C', blocks(GTAABlocks.AQUATIC_CASING.get()).setMinGlobalLimited(160)
                            // the programmed circuit (fish / junk / treasure) goes into an input bus
                            .or(abilities(PartAbility.IMPORT_ITEMS).setMinGlobalLimited(1).setPreviewCount(1))
                            .or(abilities(PartAbility.EXPORT_ITEMS).setMinGlobalLimited(1).setPreviewCount(1))
                            .or(abilities(PartAbility.IMPORT_FLUIDS).setPreviewCount(1))
                            .or(abilities(PartAbility.MAINTENANCE).setExactLimit(1))
                            .or(abilities(PartAbility.MUFFLER).setExactLimit(1))
                            .or(abilities(PartAbility.INPUT_ENERGY).setMinGlobalLimited(1).setPreviewCount(1)))
                    .where('A', frames(GTMaterials.StainlessSteel))
                    .where('B', blocks(GTAABlocks.STAINLESS_STEEL_SHEETMETAL.get()))
                    .where('D', com.omnicrox.gtaa.common.machine.multiblock.gtpp.FishingPortMachine.pondWater())
                    .where(' ', any())
                    .build())
            .workableCasingModel(GTAA.id("block/casing/aquatic_casing_side"), GTAA.id("block/multiblock/fishing_port"))
            .register();

    public static final MultiblockMachineDefinition[] ALL = { INDUSTRIAL_PACKAGER, INDUSTRIAL_WIRE_FACTORY, MACERATION_STACK, ARCHITECTURE_FABRICATOR, FISHING_PORT };

    public static void init() {}
}
