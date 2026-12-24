package com.omnicrox.gtaa;

import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.chemical.material.event.MaterialEvent;
import com.gregtechceu.gtceu.api.data.chemical.material.event.MaterialRegistryEvent;
import com.omnicrox.gtaa.common.data.GTAAMaterials;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.common.machine.multiblock.electric.FusionReactorMachine;
import com.mojang.logging.LogUtils;
import com.omnicrox.gtaa.common.data.GTAABlocks;
import com.omnicrox.gtaa.common.data.GTAACreativeTab;
import com.omnicrox.gtaa.common.data.GTAAMachines;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

/**
 * GregTech Apex Additions - GTNH-style late-game multiblocks for GregTech CEu Modern.
 * Several machines are ports of GT5-Unofficial / GT New Horizons (LGPL-3.0); see CREDITS.md.
 */
@Mod(GTAA.MOD_ID)
public class GTAA {

    public static final String MOD_ID = "gtapexadditions";
    public static final String NAME = "GregTech Apex Additions";
    public static final Logger LOGGER = LogUtils.getLogger();
    public static final GTRegistrate REGISTRATE = GTRegistrate.create(MOD_ID);

    public GTAA() {
        GTAACreativeTab.init();
        GTAABlocks.init();
        com.omnicrox.gtaa.common.data.GTAAItems.init();
        com.omnicrox.gtaa.common.data.GTAAPortsC3Parts.init();
        REGISTRATE.registerRegistrate();

        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        bus.addGenericListener(com.gregtechceu.gtceu.api.recipe.GTRecipeType.class, this::registerRecipeTypes);
        bus.addGenericListener(MachineDefinition.class, this::registerMachines);
        bus.addListener(this::commonSetup);
        bus.addListener(com.omnicrox.gtaa.client.CompatPacks::onAddPackFinders);
        if (net.minecraftforge.fml.loading.FMLEnvironment.dist.isClient()) {
            bus.addListener(com.omnicrox.gtaa.client.status.WhatsWrongKey::onRegisterKeys);
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(com.omnicrox.gtaa.client.status.WhatsWrongKey::onTick);
        }
        com.omnicrox.gtaa.common.item.AngelRingItem.registerEvents();
        com.omnicrox.gtaa.common.infernal.InfernalMobs.register();
        com.omnicrox.gtaa.common.entity.GTAAEntities.register(bus);
        com.omnicrox.gtaa.common.network.GTAANetwork.register();
        com.omnicrox.gtaa.common.item.StructureUpgrader.registerEvents();
        com.omnicrox.gtaa.common.status.MachineTracker.register();
        com.omnicrox.gtaa.common.status.control.PowerUse.register();
        if (net.minecraftforge.fml.ModList.get().isLoaded("botania")) com.omnicrox.gtaa.common.compat.BotaniaCompat.init();
        if (net.minecraftforge.fml.ModList.get().isLoaded("botanicadds")) com.omnicrox.gtaa.common.compat.BotanicAdditionsCompat.init(bus);
        net.minecraftforge.fml.ModLoadingContext.get().registerConfig(net.minecraftforge.fml.config.ModConfig.Type.COMMON,
                com.omnicrox.gtaa.common.infernal.InfernalConfig.SPEC, "gtapexadditions-infernal.toml");
        net.minecraftforge.fml.ModLoadingContext.get().registerConfig(net.minecraftforge.fml.config.ModConfig.Type.COMMON,
                com.omnicrox.gtaa.config.GTAACommonConfig.SPEC, "gtapexadditions-common.toml");
        net.minecraftforge.fml.ModLoadingContext.get().registerConfig(net.minecraftforge.fml.config.ModConfig.Type.CLIENT,
                com.omnicrox.gtaa.config.GTAAClientConfig.SPEC, "gtapexadditions-client.toml");
        net.minecraftforge.fml.ModLoadingContext.get().registerConfig(net.minecraftforge.fml.config.ModConfig.Type.SERVER,
                com.omnicrox.gtaa.config.GTAAServerConfig.SPEC, "gtapexadditions-server.toml");
        if (net.minecraftforge.fml.loading.FMLEnvironment.dist.isClient()) {
            com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderManager.register(id("antimatter_core"),
                    com.omnicrox.gtaa.client.AntimatterCoreRender.TYPE);
            if (net.minecraftforge.fml.ModList.get().isLoaded("apexguide")) com.omnicrox.gtaa.client.guide.GuideLoader.load();
        }
        com.omnicrox.gtaa.common.data.GTAASounds.register(bus);
        bus.addListener(this::registerMaterialRegistry);
        bus.addListener(this::registerMaterials);
        bus.addListener(this::postMaterials);
    }

    private void registerMaterialRegistry(MaterialRegistryEvent event) {
        GTCEuAPI.materialManager.createRegistry(MOD_ID);
    }

    private void registerMaterials(MaterialEvent event) {
        GTAAMaterials.init();
        com.omnicrox.gtaa.common.data.GTAAPortedChainMaterials.init();
        com.omnicrox.gtaa.common.bec.CondensateType.registerMaterials();
    }

    private void postMaterials(com.gregtechceu.gtceu.api.data.chemical.material.event.PostMaterialEvent event) {
        GTAAMaterials.addMissingForms();
        GTAAMaterials.addFusionFluids();
        GTAAMaterials.resolveExternal();
        com.omnicrox.gtaa.common.data.GTAAFluidTextures.apply();
    }

    private void registerRecipeTypes(GTCEuAPI.RegisterEvent<ResourceLocation, com.gregtechceu.gtceu.api.recipe.GTRecipeType> event) {
        com.omnicrox.gtaa.common.data.GTAARecipeTypes.init();
    }

    private void registerMachines(GTCEuAPI.RegisterEvent<ResourceLocation, MachineDefinition> event) {
        GTAAMachines.init();
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        com.omnicrox.gtaa.config.MachineToggles.load();
        if (net.minecraftforge.fml.ModList.get().isLoaded("computercraft"))
            event.enqueueWork(com.omnicrox.gtaa.integration.cc.OverviewScreenPeripheral::register);
        event.enqueueWork(com.omnicrox.gtaa.common.compat.HnnPredictionLogic::register);
        event.enqueueWork(() -> {
            net.minecraft.world.level.block.DispenserBlock.registerBehavior(com.omnicrox.gtaa.common.data.GTAAItems.TIME_IN_A_BOTTLE.get(),
                    com.omnicrox.gtaa.common.timebottle.TimeBottleItem.DISPENSE);
            net.minecraft.world.level.block.DispenserBlock.registerBehavior(com.omnicrox.gtaa.common.data.GTAAItems.ETERNITY_BOTTLE.get(),
                    com.omnicrox.gtaa.common.timebottle.TimeBottleItem.DISPENSE);
        });
        event.enqueueWork(() -> {
            FusionReactorMachine.registerFusionTier(GTValues.UHV, " (MKIV)");
            FusionReactorMachine.registerFusionTier(GTValues.UEV, " (MKV)");
            com.omnicrox.gtaa.common.data.GTAARecipeTypes.DRACONIC_FUSION.linkProxy();
            com.omnicrox.gtaa.common.data.GTAARecipeTypes.EXTREME_CRAFTING.linkProxy();
            if (!net.minecraftforge.fml.loading.FMLEnvironment.production) {
                // dev self-check: build the big JSON patterns once so mistakes show up at startup
                GTAAMachines.ANTIMATTER_FORGE.getPatternFactory().get();
                GTAAMachines.ANTIMATTER_GENERATOR.getPatternFactory().get();
                GTAAMachines.SPACE_ELEVATOR.getPatternFactory().get();
                GTAAMachines.SPACE_ELEVATOR_EXTENDED_PATTERN.get();
                GTAAMachines.SPACE_ASSEMBLER_MK1.getPatternFactory().get();
                for (var cf : GTAAMachines.COMPACT_FUSION) cf.getPatternFactory().get();
                GTAAMachines.LARGE_NAQUADAH_REACTOR.getPatternFactory().get();
                GTAAMachines.NAQUADAH_FUEL_REFINERY.getPatternFactory().get();
                GTAAMachines.COMPONENT_ASSEMBLY_LINE.getPatternFactory().get();
                GTAAMachines.QUANTUM_FORCE_TRANSFORMER.getPatternFactory().get();
                for (var m : new com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition[] {
                        com.omnicrox.gtaa.common.data.GTAAGTNHMachines.NEUTRONIUM_WIRE_CUTTER,
                        com.omnicrox.gtaa.common.data.GTAAGTNHMachines.KERR_NEWMAN_HOMOGENIZER,
                        com.omnicrox.gtaa.common.data.GTAAGTNHMachines.EYE_OF_HARMONY_INJECTOR,
                        com.omnicrox.gtaa.common.data.GTAABecMachines.ENTANGLEMENT_APPARATUS,
                        com.omnicrox.gtaa.common.data.GTAABecMachines.CONTAINMENT_FIELD,
                        com.omnicrox.gtaa.common.data.GTAABecMachines.OBSERVATION_ARRAY,
                        com.omnicrox.gtaa.common.data.GTAABecMachines.TELEPORTATION_NODE,
                        com.omnicrox.gtaa.common.data.GTAABecMachines.MAXWELL_GATE,
                        com.omnicrox.gtaa.common.data.GTAADysonMachines.DYSON_SPHERE_LAUNCH_SITE,
                        com.omnicrox.gtaa.common.data.GTAADysonMachines.DYSON_SPHERE_RAY_RECEIVING_STATION }) {
                    m.getPatternFactory().get();
                    GTAA.LOGGER.info("[GTAA] pattern built OK: {}", m.getId());
                }
                for (var f : com.omnicrox.gtaa.common.data.GTAAGTNLWirelessMachines.class.getFields()) {
                    Object v;
                    try { v = f.get(null); } catch (IllegalAccessException e) { continue; }
                    if (v instanceof com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition m) {
                        m.getPatternFactory().get();
                        GTAA.LOGGER.info("[GTAA] pattern built OK: {}", m.getId());
                    }
                }
                for (var m : new com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition[] { GTAAMachines.PURIFICATION_PLANT,
                        GTAAMachines.PURIFICATION_CLARIFIER, GTAAMachines.PURIFICATION_OZONATION, GTAAMachines.PURIFICATION_FLOCCULATION,
                        GTAAMachines.PURIFICATION_PH, GTAAMachines.PURIFICATION_PLASMA, GTAAMachines.PURIFICATION_UV,
                        GTAAMachines.PURIFICATION_DEGASSER, GTAAMachines.PURIFICATION_BARYONIC, GTAAMachines.MEGA_DISTILLATION_TOWER,
                        GTAAMachines.EXTREME_ENTITY_CRUSHER,
                        GTAAMachines.MYSTICAL_CULTIVATION_ARRAY }) m.getPatternFactory().get();
                LOGGER.info("[GTAA] antimatter patterns built OK");
            }
        });
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
