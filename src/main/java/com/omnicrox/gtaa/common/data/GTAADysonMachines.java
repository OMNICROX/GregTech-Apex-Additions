package com.omnicrox.gtaa.common.data;

import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.omnicrox.apexlib.tooltip.ApexTooltips;
import com.omnicrox.apexlib.util.ApexFormat;
import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.api.GTAAStructures;
import com.omnicrox.gtaa.common.machine.multiblock.dsp.DspLauncherMachine;
import com.omnicrox.gtaa.common.machine.multiblock.dsp.DspReceiverMachine;
import com.omnicrox.gtaa.common.machine.multiblock.elevator.SpaceElevatorPredicates;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.function.Supplier;

import static com.gregtechceu.gtceu.api.pattern.Predicates.*;
import static com.gregtechceu.gtceu.common.data.models.GTMachineModels.createWorkableCasingMachineModel;
import static com.omnicrox.gtaa.GTAA.REGISTRATE;

/**
 * Dyson Sphere Program, ported from Twist Space Technology (GPL-3.0, by Nxer): the Launch Site and the Ray Receiving
 * Station with TST's structures and blocks. Structures: {@code gtapexadditions/structures/tst.json}.
 */
public final class GTAADysonMachines {

    private GTAADysonMachines() {}

    private static Block modBlock(String id, Supplier<Block> fallback) {
        Block b = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getValue(new ResourceLocation(id));
        return b == null || b == Blocks.AIR ? fallback.get() : b;
    }

    private static Material mat(String... ids) {
        for (String s : ids) {
            Material m = GTCEuAPI.materialManager.getMaterial(s);
            if (m != null && !m.isNull()) return m;
        }
        return GTMaterials.Neutronium;
    }

    public static final MultiblockMachineDefinition DYSON_SPHERE_LAUNCH_SITE = REGISTRATE
            .multiblock("dyson_sphere_launch_site", DspLauncherMachine::new)
            .langValue("Dyson Sphere Module Launch Site")
            .rotationState(RotationState.NON_Y_AXIS)
            .recipeType(GTAARecipeTypes.DSP_LAUNCH)
            .tooltips(ApexTooltips.of("Dyson Sphere Program: Launch Site")
                    .flavor("\"Low altitude flight...\"")
                    .info("Launches Dyson Sphere components into orbit to build a Dyson Sphere")
                    .info("around this star system's star; every player has their own sphere per star system")
                    .info("§eSolar Sail§7: one more sail; §e120 s§7 at §6UHV§7")
                    .info("§eSmall Launch Vehicle§7: one more node; §e900 s§7 at §cUXV§7;")
                    .info(" the §eEmpty Small Launch Vehicle§7 comes back 99% of the time")
                    .info("No overclock and no parallels")
                    .speed("Time / Space Elevator Motor tier")
                    .bonus("§dSpace Warpers§7 are used up as soon as they're put in: §d15 minutes§7 of overload each")
                    .bonus("Overload: time / (m × 30 × motor tier), m = 1 + t^(1 / (900 × 1000 / t + 5)), t = overload seconds")
                    .info("Without an energy hatch it pays each launch up front from the §bwireless EU network§7")
                    .info("A sphere holds 2,048 sails + 256 per node; extra sails are slowly lost")
                    .portedFrom("Twist Space Technology (GTNH addon)").build())
            .appearanceBlock(GTAABlocks.SE_BASE_CASING)
            .pattern(definition -> GTAAStructures.pattern("tst", "dsp_launcher")
                    .where('~', controller(blocks(definition.get())))
                    .where('A', blocks(GTAABlocks.ADVANCED_IRIDIUM_PLATED_CASING.get()))
                    .where('B', blocks(GTAABlocks.SE_BASE_CASING.get()))
                    .where('C', blocks(GTAABlocks.SE_SUPPORT_STRUCTURE.get()))
                    .where('D', blocks(GTAABlocks.SE_INTERNAL_STRUCTURE.get()))
                    .where('E', SpaceElevatorPredicates.motors())
                    .where('F', blocks(GTBlocks.HIGH_POWER_CASING.get()))
                    .where('G', blocks(GTAABlocks.SE_CONCRETE_FLOOR.get()))
                    .where('H', blocks(GTAABlocks.SE_BASE_CASING.get())
                            .or(abilities(PartAbility.IMPORT_ITEMS).setMinGlobalLimited(1).setPreviewCount(1))
                            .or(abilities(PartAbility.EXPORT_ITEMS).setPreviewCount(1))
                            .or(abilities(PartAbility.INPUT_ENERGY, PartAbility.INPUT_LASER).setPreviewCount(1)))
                    .where('I', frames(mat("gtca:cosmic_neutronium", "gtna:cosmic_neutronium")))
                    .where(' ', any())
                    .build())
            .modelProperty(GTMachineModelProperties.RECIPE_LOGIC_STATUS, RecipeLogic.Status.IDLE)
            .model(createWorkableCasingMachineModel(GTAA.id("block/space_elevator/base_casing"),
                    GTAA.id("block/multiblock/dyson_sphere_program")))
            .register();

    /** keeps the old field name used by other recipes */
    public static final MultiblockMachineDefinition DYSON_LAUNCH_SITE = DYSON_SPHERE_LAUNCH_SITE;

    public static final MultiblockMachineDefinition DYSON_SPHERE_RAY_RECEIVING_STATION = REGISTRATE
            .multiblock("dyson_sphere_ray_receiving_station", DspReceiverMachine::new)
            .langValue("Dyson Sphere Ray Receiving Station")
            .rotationState(RotationState.NON_Y_AXIS)
            .recipeType(GTAARecipeTypes.DSP_RECEIVE)
            .generator(true)
            .tooltips(ApexTooltips.of("Dyson Sphere Program: Ray Receiving Station")
                    .flavor("§5§lYou hold in your hands the true power of Master Nebula ...")
                    .info("Receives the high-energy rays sent back by your Dyson Sphere of this star system")
                    .info("EU/t = power points used × planet coefficient × star coefficient")
                    .info("Takes at most §6" + ApexFormat.num(2199023254528L) + "§7 power points (1,024 A of MAX)")
                    .info("§bAstral Array Fabricators§7 in the controller slot (GUI): n² × 2 times as many")
                    .info("A request limit (GUI) caps the share of the sphere it takes")
                    .bonus("§dGravitational Lenses§7 are used up as soon as they're put in: §d×4§7 output for §d10 minutes§7 each")
                    .info("Mode EU: into Dynamo / Laser Source hatches, or the §bwireless EU network§7 without one")
                    .info("Mode Critical Photons: one §eCritical Photon§7 per 2,147,483,647 EU")
                    .info("Overworld 1.0, End 1.07, Moon 1.3, Mars 1.01, Venus 1.6, Mercury 2.3, Glacio 2.2 × 2.3 (Proxima Centauri)")
                    .info("Dimensions without a planet count as the Overworld")
                    .portedFrom("Twist Space Technology (GTNH addon)").build())
            .appearanceBlock(GTAABlocks.SE_BASE_CASING)
            .pattern(definition -> GTAAStructures.pattern("tst", "dsp_receiver")
                    .where('~', controller(blocks(definition.get())))
                    .where('A', blocks(modBlock("gtna:plasma_forge_bridge_casing", GTBlocks.FUSION_CASING_MK3::get)))
                    .where('B', blocks(GTAABlocks.CONTAINMENT_FIELD_MACHINE_CASING.get()))
                    .where('C', blocks(GTAABlocks.MINING_NEUTRONIUM_CASING.get()))
                    .where('D', blocks(modBlock("gtna:radiant_naquadah_alloy_casing", GTBlocks.FUSION_CASING_MK2::get)))
                    .where('E', blocks(GTAABlocks.SE_BASE_CASING.get()))
                    .where('F', blocks(GTAABlocks.SE_SUPPORT_STRUCTURE.get()))
                    .where('G', blocks(GTAABlocks.SE_INTERNAL_STRUCTURE.get()))
                    .where('H', blocks(GTBlocks.HIGH_POWER_CASING.get()))
                    .where('I', blocks(modBlock("gtna:containment_field_generator", GTBlocks.FUSION_COIL::get)))
                    .where('J', blocks(modBlock("gtna:molecular_coil", GTBlocks.FUSION_COIL::get)))
                    .where('K', blocks(GTAABlocks.SPACETIME_ALTERING_CASING.get()))
                    .where('L', blocks(GTAABlocks.QFT_COIL.get()))
                    .where('M', blocks(GTAABlocks.DYSON_SWARM_RECEIVER_DISH.get()))
                    .where('N', blocks(GTAABlocks.SE_CONCRETE_FLOOR.get()))
                    .where('O', blocks(GTAABlocks.QUANTUM_GLASS.get()))
                    .where('P', blocks(GTAABlocks.SE_BASE_CASING.get())
                            .or(abilities(PartAbility.IMPORT_ITEMS).setPreviewCount(1))
                            .or(abilities(PartAbility.EXPORT_ITEMS).setPreviewCount(1))
                            .or(abilities(PartAbility.OUTPUT_ENERGY, PartAbility.OUTPUT_LASER).setPreviewCount(1)))
                    .where('Q', frames(GTMaterials.NaquadahAlloy))
                    .where('R', blocks(GTBlocks.HIGH_POWER_CASING.get(),
                            modBlock("gtna:radiant_naquadah_alloy_casing", GTBlocks.FUSION_CASING_MK2::get)))
                    .where(' ', any())
                    .build())
            .modelProperty(GTMachineModelProperties.RECIPE_LOGIC_STATUS, RecipeLogic.Status.IDLE)
            .model(createWorkableCasingMachineModel(GTAA.id("block/space_elevator/base_casing"),
                    GTAA.id("block/multiblock/dyson_sphere_program")))
            .register();

    public static void init() {}
}
