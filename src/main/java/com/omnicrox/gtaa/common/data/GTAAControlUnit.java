package com.omnicrox.gtaa.common.data;

import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.pattern.FactoryBlockPattern;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.omnicrox.apexlib.tooltip.ApexTooltips;
import com.omnicrox.gtaa.common.status.control.ControlUnitMachine;

import net.minecraft.resources.ResourceLocation;

import java.util.function.Function;

import static com.gregtechceu.gtceu.api.pattern.Predicates.blocks;
import static com.gregtechceu.gtceu.api.pattern.Predicates.controller;
import static com.omnicrox.gtaa.GTAA.REGISTRATE;

/** The Machine Control Unit (GTAA's own, no GTNH original): a 2 x 2 x 3 cabinet with a wall of Overview Screens. */
public final class GTAAControlUnit {

    private GTAAControlUnit() {}

    public static void init() {}

    public static final MultiblockMachineDefinition MACHINE_CONTROL_UNIT = REGISTRATE
            .multiblock("machine_control_unit", (Function<IMachineBlockEntity, MultiblockControllerMachine>) ControlUnitMachine::new)
            .langValue("Machine Control Unit")
            .rotationState(RotationState.NON_Y_AXIS)
            .recipeType(GTRecipeTypes.DUMMY_RECIPES)
            .tooltips(ApexTooltips.of("Machine Control")
                    .info("Shows and switches every loaded multiblock of your team")
                    .info("On / off one by one, for §eall machines of a type§7, or for §egroups§7 you make")
                    .info("A machine you switch off finishes its run first")
                    .info("Power page: what your multiblocks use and make, with a graph")
                    .info("Its four §bOverview Screens§7 join into one live display")
                    .info("2 x 2 x 3, needs no power and no hatches")
                    .build())
            .appearanceBlock(GTBlocks.HIGH_POWER_CASING)
            // aisles from the back to the front, each from the bottom up
            .pattern(definition -> FactoryBlockPattern.start()
                    .aisle("PP", "VV", "CC")
                    .aisle("~P", "OO", "OO")
                    .where('~', controller(blocks(definition.get())))
                    .where('P', blocks(GTBlocks.HIGH_POWER_CASING.get()))
                    .where('V', blocks(GTBlocks.COMPUTER_HEAT_VENT.get()))
                    .where('C', blocks(GTBlocks.COMPUTER_CASING.get()))
                    .where('O', blocks(GTAABlocks.OVERVIEW_SCREEN.get()))
                    .build())
            .workableCasingModel(new ResourceLocation("gtceu", "block/casings/hpca/high_power_casing"),
                    new ResourceLocation("gtceu", "block/multiblock/network_switch"))
            .register();
}
