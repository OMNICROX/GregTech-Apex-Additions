package com.omnicrox.gtaa.common.data;

import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.pattern.TraceabilityPredicate;
import com.gregtechceu.gtceu.api.recipe.modifier.ModifierFunction;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.omnicrox.apexlib.tooltip.ApexTooltips;
import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.api.GTAAStructures;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import static com.gregtechceu.gtceu.api.pattern.Predicates.*;
import static com.omnicrox.gtaa.GTAA.REGISTRATE;

/**
 * Multiblocks that work with another mod's magic or bees and are built from its blocks. Each is registered only while its mod is
 * installed: Twist Space Technology's Elven Workshop (Botania), GT-Not-Leisure's Blood Soul Sacrificial Array (Blood
 * Magic) and kubatech's Mega Apiary (Forestry, in {@code compat/forestry}, the only one that loads classes of its mod).
 */
public final class GTAAModdedMachines {

    private GTAAModdedMachines() {}

    public static MultiblockMachineDefinition ELVEN_WORKSHOP, BLOOD_SOUL_SACRIFICIAL_ARRAY;

    public static void init() {
        if (ModList.get().isLoaded("botania")) elvenWorkshop();
        if (ModList.get().isLoaded("bloodmagic")) bloodSoulSacrificialArray();
        if (ModList.get().isLoaded("forestry")) com.omnicrox.gtaa.common.compat.forestry.ForestryPorts.machines();
    }

    // ---------------- Twist Space Technology Elven Workshop (Botania) ----------------

    private static Block botania(String path) {
        return ForgeRegistries.BLOCKS.getValue(new ResourceLocation("botania", path));
    }

    /** GTCM_ElvenWorkshop's structure and hatches; GT5U's smooth black granite is not on 1.20, polished blackstone stands there */
    private static void elvenWorkshop() {
        ELVEN_WORKSHOP = REGISTRATE.multiblock("elven_workshop", com.omnicrox.gtaa.common.machine.multiblock.tst.ElvenWorkshopMachine::new)
                .langValue("Elven Workshop")
                .rotationState(RotationState.NON_Y_AXIS)
                .recipeTypes(GTAAModdedTypes.RUNE_ENGRAVER, GTAAModdedTypes.MANA_INFUSER)
                .recipeModifiers(com.omnicrox.gtaa.common.machine.multiblock.tst.ElvenWorkshopMachine::recipeModifier)
                .tooltips(ApexTooltips.of("Mana Infuser / Rune Engraver")
                        .info("Engraves §dBotania§7's runes (the runes a recipe needs are not used up) and infuses items with mana")
                        .info("Needs §bliquid mana§7 (1 mB = 100 mana) in an input hatch, or a Mana Hatch")
                        .info("The controller floats in the middle, one block above the Dragonstone Block")
                        .info("§bMachine does not lose efficiency when overclocked")
                        .portedFrom("Twist Space Technology (GTNH addon)")
                        .author("§7Author: §dThe__Flames§7, added by §aTwist Space Technology").build())
                .appearanceBlock(() -> Blocks.POLISHED_BLACKSTONE)
                .pattern(definition -> GTAAStructures.pattern("modded", "elven_workshop")
                        .where('~', controller(blocks(definition.get())))
                        .where('A', blocks(Blocks.POLISHED_BLACKSTONE)
                                .or(abilities(PartAbility.INPUT_ENERGY, PartAbility.INPUT_LASER).setMinGlobalLimited(1).setPreviewCount(1))
                                .or(abilities(PartAbility.IMPORT_ITEMS).setMinGlobalLimited(1).setPreviewCount(1))
                                .or(abilities(PartAbility.EXPORT_ITEMS).setMinGlobalLimited(1).setPreviewCount(1))
                                .or(abilities(PartAbility.IMPORT_FLUIDS).setPreviewCount(0))
                                .or(abilities(GTAAMachines.MANA_HATCH_ABILITY).setPreviewCount(1)))
                        .where('B', blocks(botania("dragonstone_block")))
                        .where('C', blocks(botania("prism")))
                        .where('D', blocks(botania("mana_pylon")))
                        .where('E', blocks(botania("glimmering_livingwood")))
                        .where('F', blocks(botania("mana_glass")))
                        .where(' ', any())
                        .build())
                .workableCasingModel(new ResourceLocation("botania", "block/mana_bomb"), new ResourceLocation("gtceu", "block/void"))
                .register();
    }

    // ---------------- GT-Not-Leisure Blood Soul Sacrificial Array (Blood Magic) ----------------

    private static Block bm(String path) {
        return ForgeRegistries.BLOCKS.getValue(new ResourceLocation("bloodmagic", path));
    }

    private static void bloodSoulSacrificialArray() {
        BLOOD_SOUL_SACRIFICIAL_ARRAY = REGISTRATE.multiblock("blood_soul_sacrificial_array",
                        com.omnicrox.gtaa.common.machine.multiblock.c3.BloodSoulSacrificialArrayMachine::new)
                .langValue("Blood Soul Sacrificial Array")
                .rotationState(RotationState.NON_Y_AXIS)
                .recipeTypes(GTAAModdedTypes.BSSA_BLOOD_DEMON, GTAAModdedTypes.BSSA_FALLING_TOWER, GTAAModdedTypes.BSSA_ALCHEMIC)
                .recipeModifier((m, r) -> ModifierFunction.IDENTITY, true)
                .tooltips(ApexTooltips.of("Blood Demon Injection / GT Falling Tower / Alchemic Chemistry")
                        .info("Blood Magic's recipes without the altar: Blood Altar and binding recipes, meteor rituals "
                                + "(every block of the meteor at once) and Alchemy Table recipes")
                        .info("No EU: each run takes its recipe's LP from the owner's soul network (more than the recipe's LP must be stored)")
                        .parallel("8; with a Parallel Hatch of tier T: 4^(T-2) x 4 (GT Falling Tower: / 4)")
                        .speed("Recipe time and LP x (1 - T / 50)")
                        .info("Binding recipes need circuit 11; the mode button picks the mode")
                        .info("1+ input bus and 1+ output bus on the Radiant Naquadah Alloy / Mining Black Plutonium Casings; "
                                + "no maintenance needed")
                        .portedFrom("GT-Not-Leisure").build())
                .appearanceBlock(GTAABlocks.RADIANT_NAQUADAH_ALLOY_CASING)
                .pattern(definition -> {
                    TraceabilityPredicate parts = abilities(PartAbility.IMPORT_ITEMS).setMinGlobalLimited(1).setPreviewCount(1)
                            .or(abilities(PartAbility.EXPORT_ITEMS).setMinGlobalLimited(1).setPreviewCount(1))
                            .or(abilities(PartAbility.MAINTENANCE).setMaxGlobalLimited(1).setPreviewCount(0))
                            .or(abilities(PartAbility.PARALLEL_HATCH).setMaxGlobalLimited(1).setPreviewCount(0));
                    return GTAAStructures.pattern("c3", "blood_soul_sacrificial_array")
                            .where('~', controller(blocks(definition.get())))
                            .where('A', blocks(GTAABlocks.NAQUADAH_FUEL_REFINERY_CASING.get()))
                            .where('B', blocks(GTAABlocks.RADIANT_NAQUADAH_ALLOY_CASING.get()).or(parts))
                            .where('C', blocks(GTAABlocks.QFT_CONTAINMENT_CASING.get()))
                            .where('D', blocks(GTAAPortsC3Parts.MATTER_FABRICATOR_CASING.get()))
                            .where('E', blocks(GTAABlocks.BLOODY_ICHORIUM_BLOCK.get()))
                            .where('F', blocks(GTAABlocks.BLOODY_THAUMIUM_BLOCK.get()))
                            .where('G', blocks(GTAABlocks.BLOODY_VOID_BLOCK.get()))
                            .where('H', blocks(Blocks.DIAMOND_BLOCK))
                            .where('I', blocks(bm("blankrune")))
                            .where('J', blocks(bm("orbcapacityrune")))
                            .where('K', blocks(bm("bettercapacityrune")))
                            .where('L', blocks(bm("accelerationrune")))
                            .where('M', blocks(GTAAPortsC3Parts.RUNE_OF_QUICKNESS.get()))
                            .where('N', blocks(GTAAPortsC3Parts.BLOOD_LAMP.get()))
                            .where('O', blocks(GTAAPortsC3Parts.CRYSTAL_CLUSTER.get()))
                            .where('P', blocks(bm("largebloodstonebrick")))
                            .where('Q', blocks(Blocks.GLOWSTONE))
                            .where('R', ritualStones())
                            .where('S', blocks(bm("sacrificerune")))
                            .where('T', blocks(bm("selfsacrificerune")))
                            .where('U', blocks(bm("speedrune")))
                            .where('V', blocks(Blocks.BEACON))
                            .where('W', blocks(GTAAPortsC3Parts.LP_MATERIALIZER.get()))
                            .where('X', frames(GTMaterials.NaquadahAlloy))
                            .where('Y', ritualStones())
                            .where('Z', blocks(GTAABlocks.MINING_BLACK_PLUTONIUM_CASING.get()).or(parts))
                            .where('0', blocks(bm("altar")))
                            .where('1', blocks(Blocks.HOPPER))
                            .where('2', frames(GTMaterials.Plutonium239))
                            .where('3', blocks(bm("bloodstonebrick")))
                            .where(' ', any())
                            .build();
                })
                .workableCasingModel(GTAA.id("block/casing/radiant_naquadah_alloy_casing"),
                        GTAA.id("block/multiblock/dimensionally_transcendent_plasma_forge"))
                .register();
    }

    /** GTNL ofBlockAnyMeta(ritualStone): any of Blood Magic's ritual stones (1.20 has the elemental ones as blocks) */
    private static TraceabilityPredicate ritualStones() {
        return blocks(bm("ritualstone"), bm("airritualstone"), bm("waterritualstone"), bm("fireritualstone"),
                bm("earthritualstone"), bm("duskritualstone"), bm("lightritualstone"));
    }
}
