package com.omnicrox.gtaa.common.compat.forestry;

import static com.gregtechceu.gtceu.api.pattern.Predicates.*;
import static com.omnicrox.gtaa.GTAA.REGISTRATE;

import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.pattern.TraceabilityPredicate;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.lowdragmc.lowdraglib.utils.BlockInfo;
import com.omnicrox.apexlib.tooltip.ApexTooltips;
import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.api.GTAAStructures;
import com.omnicrox.gtaa.common.data.GTAAModdedTypes;
import com.omnicrox.gtaa.common.glass.GTAAGlass;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.registries.ForgeRegistries;

import static com.gregtechceu.gtceu.common.data.models.GTMachineModels.createWorkableCasingMachineModel;

/**
 * GTNH's Forestry multiblock, registered only when Forestry (Community Edition) is installed, so that no Forestry class is
 * loaded without it: kubatech's Mega Apiary ({@link MegaApiaryMachine}), structure structures/forestry_d.json. GTAA 0.3.0
 * adds the Industrial Apiary and the Steam Elevator's bee modules to this class.
 */
public final class ForestryPorts {

    private ForestryPorts() {}

    public static final String KUBATECH = "kubatech (GT5-Unofficial)";

    public static MultiblockMachineDefinition MEGA_APIARY;

    private static Block forestry(String id) {
        Block b = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("forestry", id));
        return b == null ? Blocks.BARRIER : b;
    }

    public static void machines() {
        MEGA_APIARY = REGISTRATE.multiblock("mega_apiary", MegaApiaryMachine::new)
                .langValue("Industrial Apicultural Acclimatiser and Drone Domestication Station")
                .rotationState(RotationState.NON_Y_AXIS)
                .recipeType(GTAAModdedTypes.APIARY_RUN)
                .recipeModifier((m, r) -> com.gregtechceu.gtceu.api.recipe.modifier.ModifierFunction.IDENTITY)
                .tooltips(ApexTooltips.of("Mega Apiary, Mapiary")
                        .info("Screwdriver: §fInput§7 (queens from the input buses) / §fOutput§7 / §fOperating")
                        .info("Sneak + screwdriver with no bees inside: §fNormal§7 / §fSwarmer")
                        .info("Normal: one queen per §dLuV§7 amp; §a100 s§7 runs at §e99%§7 of the hatches' power")
                        .info("Every queen works §a64x§7 as fast; production as 8 GT Production Upgrades, t = the exact voltage tier")
                        .info("Up to §a40§7 Royal Jelly per bee per run: up to §a+200%§7 production")
                        .info("Each queen's flower must stand on one of the flower spots")
                        .info("Swarmer: one queen, §a100§7 Royal Jelly per run, §a60 s§7 at §5IV§7 (overclocked) -> an ignoble princess")
                        .info("Energy hatches LuV or better, no higher than the glass tier")
                        .info("190+ Bronze Plated Bricks, 1 maintenance hatch, 1+ output bus, 1+ energy hatch")
                        .portedFrom(KUBATECH).build())
                .appearanceBlock(GTBlocks.CASING_BRONZE_BRICKS)
                .pattern(definition -> GTAAStructures.pattern("forestry_d", "mega_apiary")
                        .where('~', controller(blocks(definition.get())))
                        .where('A', GTAAGlass.tiered())
                        .where('B', blocks(Blocks.DIRT, Blocks.GRASS_BLOCK))
                        .where('G', blocks(GTBlocks.CASING_BRONZE_BRICKS.get()).setMinGlobalLimited(190)
                                .or(abilities(PartAbility.IMPORT_ITEMS).setPreviewCount(1))
                                .or(abilities(PartAbility.EXPORT_ITEMS).setMinGlobalLimited(1).setPreviewCount(1))
                                .or(abilities(PartAbility.INPUT_ENERGY).setMinGlobalLimited(1).setPreviewCount(1))
                                .or(abilities(PartAbility.MAINTENANCE).setExactLimit(1)))
                        .where('H', tag(BlockTags.PLANKS, Blocks.OAK_PLANKS))
                        .where('I', tag(BlockTags.WOODEN_SLABS, Blocks.OAK_SLAB))
                        .where('J', blocks(forestry("apiary")))
                        .where('K', blocks(forestry("alveary_plain")))
                        .where('L', blocks(forestry("alveary_hygro")))
                        .where('N', blocks(forestry("alveary_stabiliser")))
                        .where('O', blocks(forestry("alveary_heater")))
                        .where('P', blocks(forestry("alveary_fan")))
                        .where('W', MegaApiaryMachine.water())
                        .where('F', MegaApiaryMachine.flowerSpot())
                        .where(' ', any())
                        .build())
                .modelProperty(GTMachineModelProperties.RECIPE_LOGIC_STATUS, RecipeLogic.Status.IDLE)
                .model(createWorkableCasingMachineModel(new ResourceLocation("gtceu", "block/casings/solid/machine_casing_bronze_plated_bricks"),
                        GTAA.id("block/multiblock/mega_apiary")))
                .register();
    }

    /** a block tag, previewed as one of its blocks */
    private static TraceabilityPredicate tag(net.minecraft.tags.TagKey<Block> tag, Block preview) {
        return new TraceabilityPredicate(s -> s.getBlockState().is(tag),
                () -> new BlockInfo[] { BlockInfo.fromBlockState(preview.defaultBlockState()) });
    }
}
