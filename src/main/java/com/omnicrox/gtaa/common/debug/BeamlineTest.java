package com.omnicrox.gtaa.common.debug;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;
import com.lowdragmc.lowdraglib.utils.BlockInfo;
import com.omnicrox.gtaa.common.beamline.BeamInformation;
import com.omnicrox.gtaa.common.beamline.Particle;
import com.omnicrox.gtaa.common.data.GTAABeamlineMachines;
import com.omnicrox.gtaa.common.data.GTAABlocks;
import com.omnicrox.gtaa.common.data.GTAAMachines;
import com.omnicrox.gtaa.common.machine.part.BeamHatchPartMachine;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * /gtapexadditions beamtest build | check : places the beamline machines from their own preview shapes high above the
 * spawn point and reports whether each structure forms and whether a beam crosses a line of pipes. A development check
 * (op only), so structure and transport can be verified on a dedicated server without a client.
 */
@Mod.EventBusSubscriber(modid = com.omnicrox.gtaa.GTAA.MOD_ID)
public final class BeamlineTest {

    private BeamlineTest() {}

    private static final BlockPos ORIGIN = new BlockPos(0, 200, 0);

    @SubscribeEvent
    public static void onCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("gtapexadditions").then(Commands.literal("beamtest")
                .requires(s -> s.hasPermission(2))
                .then(Commands.literal("build").executes(c -> build(c.getSource())))
                .then(Commands.literal("check").executes(c -> check(c.getSource())))));
    }

    // ---- unattended run: start the dev server with the environment variable GTAA_BEAMTEST=1
    private static int ticks = -1;

    @SubscribeEvent
    public static void onStarted(net.minecraftforge.event.server.ServerStartedEvent event) {
        if (System.getenv("GTAA_BEAMTEST") != null) ticks = 0;
        if (System.getenv("GTAA_CASINGTEST") != null) casingTicks = 0;
        if (System.getenv("GTAA_BCTEST") != null) bcTicks = 0;
        if (System.getenv("GTAA_BCCTEST") != null) bccTicks = 0;
    }

    /** GTAA_BCTEST=1: only the Bottled Chaos checks, two seconds after the server is up, then the server stops */
    private static int bcTicks = -1;

    // ---- unattended run GTAA_CASINGTEST=1: do the multis whose casings were changed still form?
    private static int casingTicks = -1;
    private static boolean casingsLogged;
    private static int ringCount;

    private static final java.util.List<BlockPos> CASING_PLACED = new java.util.ArrayList<>();

    private static MultiblockMachineDefinition[] casingMachines() {
        var g = com.omnicrox.gtaa.common.data.GTAAGTNHMachines.class;
        java.util.List<MultiblockMachineDefinition> out = new java.util.ArrayList<>();
        for (String f : new String[] { "ALFHEIM_TELEPORTATION_ARRAY", "DRACONIC_FUSION_CRAFTING", "MATTER_FABRICATOR", "EDEN_GARDEN",
                "LIBRARY_OF_RUINA", "REAL_ANNIHILATION_GENERATOR", "SINGULARITY_DATA_HUB", "EXOTHERMIC_HEARTH", "INDUSTRIAL_ROCK_BREAKER", "SPINMATRON",
                "SILICON_ROCK_SYNTHESIZER", "NETHER_INTERFACE", "ORE_PROCESSING_FACTORY", "PLASMA_FORGE_PROTOTYPE", "MIRACLE_TOP",
                "SUPER_WATER_PURIFIER", "CRYSTALLINE_INFINITIER", "INTEGRATED_ASSEMBLY_MATRIX", "MICRO_SPACETIME_FABRICATORIO",
                "LASER_METEOR_MINER", "STRANGE_MATTER_AGGREGATOR", "MASS_FABRICATOR_GENESIS",
                "DIVINE_ISA_FORGE", "EYE_OF_HARMONY_INJECTOR", "PLASMA_FORGE_PROTOTYPE_MK2", "VACUUM_DRYING_FURNACE",
                "DIMENSIONALLY_TRANSCENDENT_PLASMA_FORGE", "TRANSCENDENT_PLASMA_MIXER" })
            try { out.add((MultiblockMachineDefinition) g.getField(f).get(null)); }
            catch (Throwable t) { com.omnicrox.gtaa.GTAA.LOGGER.info("[casingtest] no field {}", f); }
        try { out.add((MultiblockMachineDefinition) GTAAMachines.class.getField("LIGHTNING_SPIRE").get(null)); } catch (Throwable t) { }
        if (!casingsLogged) for (String id : new String[] { "gtna:molecular_casing", "gtna:red_steel_casing", "gtna:radiant_naquadah_alloy_casing",
                "gtna:dimensionally_transcendent_casing", "gtna:infinite_spacetime_energy_boundary_casing" })
            com.omnicrox.gtaa.GTAA.LOGGER.info("[casingtest] {} accepts {}", id,
                    java.util.Arrays.toString(com.omnicrox.gtaa.common.data.GTAACasings.any(id)));
        casingsLogged = true;
        out.add(GTAAMachines.HYPER_NAQUADAH_REACTOR);
        out.add(GTAAMachines.ADVANCED_HYPER_NAQUADAH_REACTOR);
        return out.toArray(new MultiblockMachineDefinition[0]);
    }

    /** Bottled Chaos stage 1: capacity columns, module packing, credential binding */
    private static void bottledChaosSelfTest(ServerLevel level) {
        var log = com.omnicrox.gtaa.GTAA.LOGGER;
        try {
            var cap = GTAABlocks.BOTTLED_CHAOS_CAPACITY.get(2).get();
            BlockPos base = new BlockPos(2900, 150, 0);
            for (int i = 0; i < 18; i++) level.setBlock(base.above(i), cap.defaultBlockState(), Block.UPDATE_ALL);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 18; i++) sb.append(level.getBlockState(base.above(i)).getValue(com.omnicrox.gtaa.common.block.BottledChaosCapacityBlock.LAYER)).append(' ');
            level.setBlock(base.above(4), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            StringBuilder sb2 = new StringBuilder();
            for (int i = 5; i < 9; i++) sb2.append(level.getBlockState(base.above(i)).getValue(com.omnicrox.gtaa.common.block.BottledChaosCapacityBlock.LAYER)).append(' ');
            log.info("[bctest] capacity column layers: {}| after cutting at 4, blocks 5-8: {}| tier {} capacity {}", sb, sb2, cap.tier(), cap.capacity());

            var module = new net.minecraft.world.item.ItemStack(com.omnicrox.gtaa.common.data.GTAAItems.BOTTLED_CHAOS_MODULE.get());
            boolean packed = com.omnicrox.gtaa.common.item.BottledChaosMachineModuleItem.pack(module, "gtceu:electric_blast_furnace", 0, 5400, 23, 10,
                    new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.FURNACE),
                    java.util.List.of(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_BLOCK)), java.util.List.of(1500L));
            var M = com.omnicrox.gtaa.common.item.BottledChaosMachineModuleItem.class;
            log.info("[bctest] module packed={} machine={} quantity={} speed={} heat={} circuit={} materials={}x{} | speeds for 1,3,6,35,36,44,100: {} {} {} {} {} {} {}",
                    packed, com.omnicrox.gtaa.common.item.BottledChaosMachineModuleItem.machineKey(module),
                    com.omnicrox.gtaa.common.item.BottledChaosMachineModuleItem.quantity(module),
                    com.omnicrox.gtaa.common.item.BottledChaosMachineModuleItem.quantitySpeed(module),
                    com.omnicrox.gtaa.common.item.BottledChaosMachineModuleItem.heat(module),
                    com.omnicrox.gtaa.common.item.BottledChaosMachineModuleItem.circuitParameter(module),
                    com.omnicrox.gtaa.common.item.BottledChaosMachineModuleItem.materialAmount(com.omnicrox.gtaa.common.item.BottledChaosMachineModuleItem.materials(module).get(0)),
                    com.omnicrox.gtaa.common.item.BottledChaosMachineModuleItem.materials(module).get(0).getItem(),
                    com.omnicrox.gtaa.common.bottledchaos.ModuleStacking.speed(1), com.omnicrox.gtaa.common.bottledchaos.ModuleStacking.speed(3),
                    com.omnicrox.gtaa.common.bottledchaos.ModuleStacking.speed(6), com.omnicrox.gtaa.common.bottledchaos.ModuleStacking.speed(35),
                    com.omnicrox.gtaa.common.bottledchaos.ModuleStacking.speed(36), com.omnicrox.gtaa.common.bottledchaos.ModuleStacking.speed(44),
                    com.omnicrox.gtaa.common.bottledchaos.ModuleStacking.speed(100));

            var C = com.omnicrox.gtaa.common.bottledchaos.CredentialModel.class;
            int ti = com.omnicrox.gtaa.common.bottledchaos.CredentialModel.indexForTag("titanium");
            int fu = com.omnicrox.gtaa.common.bottledchaos.CredentialModel.indexForTag("fusion");
            var frame4 = new net.minecraft.world.item.ItemStack(com.omnicrox.gtaa.common.data.GTAAItems.BOTTLED_CHAOS_CREDENTIALS.get(1).get());
            long mask = (1L << ti) | (1L << fu);
            boolean before = com.omnicrox.gtaa.common.item.BottledChaosCredentialItem.setBinding(frame4, mask, 3);
            com.omnicrox.gtaa.common.bottledchaos.CredentialModel.publish("titanium", 1);
            com.omnicrox.gtaa.common.bottledchaos.CredentialModel.publish("fusion", 2);
            boolean fits = com.omnicrox.gtaa.common.item.BottledChaosCredentialItem.setBinding(frame4, mask, 3);
            var frame1 = new net.minecraft.world.item.ItemStack(com.omnicrox.gtaa.common.data.GTAAItems.BOTTLED_CHAOS_CREDENTIALS.get(0).get());
            boolean tooBig = com.omnicrox.gtaa.common.item.BottledChaosCredentialItem.setBinding(frame1, mask, 3);
            log.info("[bctest] {} routes; bind before any route is published: {}; weight 3 on a frame of 4: {} (bound={}, mask read back ok={}, name '{}'); on a frame of 1: {}",
                    com.omnicrox.gtaa.common.bottledchaos.CredentialModel.routeCount(), before, fits,
                    com.omnicrox.gtaa.common.item.BottledChaosCredentialItem.isBound(frame4),
                    com.omnicrox.gtaa.common.item.BottledChaosCredentialItem.getRouteMask(frame4) == mask,
                    frame4.getHoverName().getString(), tooBig);
            bottledChaosPackagingTest();
            bottledChaosRouteTest();
            // how long the tooltip scan ("Used in") takes per machine: the client does one a tick
            long worst = 0, total = 0; String worstId = ""; int count = 0;
            java.util.Map<Block, Integer> uses = new java.util.IdentityHashMap<>();
            StringBuilder glassLimited = new StringBuilder();
            for (var def : com.gregtechceu.gtceu.api.registry.GTRegistries.MACHINES)
                if (def instanceof MultiblockMachineDefinition m && m.getId().getNamespace().equals("gtapexadditions")) {
                    long t0 = System.nanoTime();
                    com.omnicrox.gtaa.common.glass.GTAAGlass.previewedLimit = -1;
                    java.util.Set<Block> seen = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
                    try {
                        for (var shape : m.getMatchingShapes()) for (var plane : shape.getBlocks()) for (var row : plane) for (var info : row)
                            if (info != null && info.getBlockState() != null && !info.getBlockState().isAir()) seen.add(info.getBlockState().getBlock());
                    } catch (Throwable t) { log.info("[bctest] scan FAIL {} {}", m.getId(), t.toString()); }
                    if (com.omnicrox.gtaa.common.glass.GTAAGlass.previewedLimit >= 0) glassLimited.append(m.getId().getPath()).append('=').append(com.omnicrox.gtaa.common.glass.GTAAGlass.previewedLimit).append(' ');
                    long ms = (System.nanoTime() - t0) / 1_000_000;
                    for (Block b : seen) uses.merge(b, 1, Integer::sum);
                    total += ms; count++;
                    if (ms > worst) { worst = ms; worstId = m.getId().toString(); }
                }
            int unused = 0; StringBuilder un = new StringBuilder();
            for (var b : net.minecraftforge.registries.ForgeRegistries.BLOCKS) {
                var id = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(b);
                if (id.getNamespace().equals("gtapexadditions") && !(b instanceof com.gregtechceu.gtceu.api.block.IMachineBlock) && !uses.containsKey(b)) { unused++; un.append(id.getPath()).append(' '); }
            }
            log.info("[bctest] glass-limited multiblocks (lowest tier accepted, 0 = any): {}", glassLimited);
            log.info("[bctest] tooltip scan: {} multiblocks, {} ms in all, slowest {} ({} ms); blocks of this mod in no structure: {} [{}]", count, total, worstId, worst, unused, un);
        } catch (Throwable t) {
            log.info("[bctest] FAIL {}", t.toString());
        }
    }

    private static net.minecraft.world.item.ItemStack testModule(String machine, int profile, int count) {
        var def = com.omnicrox.gtaa.common.bottledchaos.StructureCatalog.machine(machine);
        var s = com.omnicrox.gtaa.common.bottledchaos.StructureCatalog.profile(def, profile);
        java.util.List<net.minecraft.world.item.ItemStack> in = new java.util.ArrayList<>();
        in.add(def.asStack(count));
        s.materials().forEach((item, n) -> { long left = n * count; while (left > 0) { int take = (int) Math.min(left, 64); in.add(new net.minecraft.world.item.ItemStack(item, take)); left -= take; } });
        return com.omnicrox.gtaa.common.bottledchaos.Packaging.pack(new net.minecraft.world.item.ItemStack(com.omnicrox.gtaa.common.data.GTAAItems.BOTTLED_CHAOS_MODULE.get()), in).module();
    }

    /** Bottled Chaos stage 4: the titanium chain against the loaded recipes, planned and costed */
    private static void bottledChaosRouteTest() {
        var log = com.omnicrox.gtaa.GTAA.LOGGER;
        var chains = com.omnicrox.gtaa.common.bottledchaos.RouteCatalog.chains("titanium");
        if (chains.isEmpty()) { log.info("[bctest] titanium chain did not resolve"); return; }
        var chain = chains.get(0);
        for (var st : chain.stages()) {
            StringBuilder sb = new StringBuilder();
            st.inputs().forEach((k, v) -> sb.append(v).append(' ').append(com.omnicrox.gtaa.common.bottledchaos.RouteCatalog.name(k)).append(" + "));
            sb.append("-> ");
            st.outputs().forEach((k, v) -> sb.append(v).append(' ').append(com.omnicrox.gtaa.common.bottledchaos.RouteCatalog.name(k)).append(", "));
            log.info("[bctest] titanium step {} [{} EU/t, {} t, {}, {} K]: {}", st.recipeId(), st.eut(), st.duration(), com.gregtechceu.gtceu.api.GTValues.VN[st.tier()], st.blastTemperature(), sb);
        }
        java.util.Map<Object, Long> stock = new java.util.LinkedHashMap<>();
        var M = com.gregtechceu.gtceu.common.data.GTMaterials.class;
        stock.put(com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper.get(com.gregtechceu.gtceu.api.data.tag.TagPrefix.dust, com.gregtechceu.gtceu.common.data.GTMaterials.Rutile).getItem(), 64L);
        stock.put(com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper.get(com.gregtechceu.gtceu.api.data.tag.TagPrefix.dust, com.gregtechceu.gtceu.common.data.GTMaterials.Carbon).getItem(), 500L);
        stock.put(com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper.get(com.gregtechceu.gtceu.api.data.tag.TagPrefix.dust, com.gregtechceu.gtceu.common.data.GTMaterials.Magnesium).getItem(), 500L);
        stock.put(com.gregtechceu.gtceu.common.data.GTMaterials.Chlorine.getFluid(), 1_000_000L);
        var plan = com.omnicrox.gtaa.common.bottledchaos.ChainPlanner.plan(chain, stock, 100);
        StringBuilder used = new StringBuilder(), made = new StringBuilder();
        plan.consumed().forEach((k, v) -> used.append(v).append(' ').append(com.omnicrox.gtaa.common.bottledchaos.RouteCatalog.name(k)).append(", "));
        plan.produced().forEach((k, v) -> made.append(v).append(' ').append(com.omnicrox.gtaa.common.bottledchaos.RouteCatalog.name(k)).append(", "));
        log.info("[bctest] plan for 100 rounds from 64 rutile: rounds={} runs={} ran out of={} | uses [{}] | makes [{}]", plan.rounds(),
                java.util.Arrays.toString(plan.runs()), plan.missing() == null ? "-" : com.omnicrox.gtaa.common.bottledchaos.RouteCatalog.name(plan.missing()), used, made);
        stock.remove(com.gregtechceu.gtceu.common.data.GTMaterials.Chlorine.getFluid());
        var none = com.omnicrox.gtaa.common.bottledchaos.ChainPlanner.plan(chain, stock, 5);
        log.info("[bctest] the same without chlorine: rounds={} ran out of={}", none.rounds(), none.missing() == null ? "-" : com.omnicrox.gtaa.common.bottledchaos.RouteCatalog.name(none.missing()));

        var lcr = testModule("gtceu:large_chemical_reactor", 0, 1);
        var freezer = testModule("gtceu:vacuum_freezer", 0, 1);
        var ebfCupro = testModule("gtceu:electric_blast_furnace", 0, 1);
        int last = com.omnicrox.gtaa.common.bottledchaos.StructureCatalog.profiles(com.omnicrox.gtaa.common.bottledchaos.StructureCatalog.machine("gtceu:electric_blast_furnace")).size() - 1;
        var ebfBest1 = testModule("gtceu:electric_blast_furnace", last, 1);
        var ebfBest6 = testModule("gtceu:electric_blast_furnace", last, 6);
        var iv = new com.omnicrox.gtaa.common.bottledchaos.SupportedMachines.Host(com.gregtechceu.gtceu.api.GTValues.IV, com.gregtechceu.gtceu.api.GTValues.IV);
        var uv = new com.omnicrox.gtaa.common.bottledchaos.SupportedMachines.Host(com.gregtechceu.gtceu.api.GTValues.UV, com.gregtechceu.gtceu.api.GTValues.UV);
        var hv = new com.omnicrox.gtaa.common.bottledchaos.SupportedMachines.Host(com.gregtechceu.gtceu.api.GTValues.HV, com.gregtechceu.gtceu.api.GTValues.HV);
        Object[][] cases = {
                { "no freezer module, IV", java.util.List.of(lcr, ebfBest1), iv },
                { "cupronickel furnace, IV", java.util.List.of(lcr, ebfCupro, freezer), iv },
                { "best coil x1, HV controller", java.util.List.of(lcr, ebfBest1, freezer), hv },
                { "best coil x1, IV", java.util.List.of(lcr, ebfBest1, freezer), iv },
                { "best coil x6 (speed 3), IV", java.util.List.of(lcr, ebfBest6, freezer), iv },
                { "best coil x1, UV", java.util.List.of(lcr, ebfBest1, freezer), uv } };
        for (Object[] c : cases) {
            @SuppressWarnings("unchecked") var mods = (java.util.List<net.minecraft.world.item.ItemStack>) c[1];
            var w = com.omnicrox.gtaa.common.bottledchaos.RouteProcessor.work(chain, plan, mods, (com.omnicrox.gtaa.common.bottledchaos.SupportedMachines.Host) c[2]);
            log.info("[bctest] work, {}: {}", c[0], w.ok() ? w.energy() + " EU, " + w.ticks() + " ticks, per step " + java.util.Arrays.toString(w.stageTicks()) : "BLOCKED: " + w.blocked());
        }
    }

    /** Bottled Chaos stages 2 and 3: structure lists, packing, unpacking, machine rules */
    private static void bottledChaosPackagingTest() {
        var log = com.omnicrox.gtaa.GTAA.LOGGER;
        var host = new com.omnicrox.gtaa.common.bottledchaos.SupportedMachines.Host(com.gregtechceu.gtceu.api.GTValues.UV, com.gregtechceu.gtceu.api.GTValues.UHV);
        int packable = 0, withShapes = 0, own = 0;
        for (var def : com.gregtechceu.gtceu.api.registry.GTRegistries.MACHINES)
            if (def instanceof MultiblockMachineDefinition m && com.omnicrox.gtaa.common.bottledchaos.StructureCatalog.isPackable(m)) {
                packable++;
                if (!com.omnicrox.gtaa.common.bottledchaos.StructureCatalog.profiles(m).isEmpty()) withShapes++;
                if (com.omnicrox.gtaa.common.bottledchaos.SupportedMachines.hasOwnRule(m.getId().toString())) own++;
            }
        log.info("[bctest] multiblocks that run recipes: {}; with a readable structure: {}; with a rule of their own: {}", packable, withShapes, own);
        for (String id : new String[] { "gtceu:electric_blast_furnace", "gtceu:large_chemical_reactor", "gtceu:cracker", "gtceu:multi_smelter",
                "gtceu:large_centrifuge", "gtceu:distillation_tower", "gtceu:luv_fusion_reactor", "gtapexadditions:eden_garden" }) {
            var def = com.omnicrox.gtaa.common.bottledchaos.StructureCatalog.machine(id);
            if (def == null) { log.info("[bctest] {}: not registered", id); continue; }
            var profiles = com.omnicrox.gtaa.common.bottledchaos.StructureCatalog.profiles(def);
            if (profiles.isEmpty()) { log.info("[bctest] {}: no structure", id); continue; }
            var last = profiles.get(profiles.size() - 1);
            StringBuilder mats = new StringBuilder();
            last.materials().forEach((item, n) -> mats.append(n).append("x ").append(net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(item).getPath()).append(", "));
            // pack two machines of the last profile, with the materials split over odd stacks
            java.util.List<net.minecraft.world.item.ItemStack> in = new java.util.ArrayList<>();
            in.add(def.asStack(2));
            last.materials().forEach((item, n) -> { long left = n * 2; while (left > 0) { int take = (int) Math.min(left, 37); in.add(new net.minecraft.world.item.ItemStack(item, take)); left -= take; } });
            var blank = new net.minecraft.world.item.ItemStack(com.omnicrox.gtaa.common.data.GTAAItems.BOTTLED_CHAOS_MODULE.get());
            var res = com.omnicrox.gtaa.common.bottledchaos.Packaging.pack(blank, in);
            String eval = "-";
            if (res.ok()) {
                var pool = def.getRecipeTypes()[0];
                var p = com.omnicrox.gtaa.common.bottledchaos.SupportedMachines.evaluate(res.module(), host, pool, com.gregtechceu.gtceu.api.GTValues.EV);
                eval = p == null ? "cannot run " + pool : pool.registryName.getPath() + " -> " + p;
            }
            log.info("[bctest] {}: {} profiles; last: coil={} heat={} glass={} [{}] | pack x2: {} | {}", id, profiles.size(),
                    last.coil() == null ? "-" : last.coil().getName(), last.heat(), last.glassTier(), mats,
                    res.ok() ? "ok, quantity " + com.omnicrox.gtaa.common.item.BottledChaosMachineModuleItem.quantity(res.module()) : "FAIL " + res.reason().getString(), eval);
            if (id.equals("gtceu:electric_blast_furnace") && res.ok()) {
                // one block short, a foreign block, a parallel hatch on the mega furnace, circuits, then unpack
                var shortIn = new java.util.ArrayList<>(in); shortIn.get(shortIn.size() - 1).shrink(1);
                var r1 = com.omnicrox.gtaa.common.bottledchaos.Packaging.pack(blank, shortIn);
                shortIn.get(shortIn.size() - 1).grow(1);
                var extra = new java.util.ArrayList<>(in); extra.add(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIRT, 3));
                var r2 = com.omnicrox.gtaa.common.bottledchaos.Packaging.pack(blank, extra);
                var circ = new java.util.ArrayList<>(in);
                var c11 = com.gregtechceu.gtceu.common.item.IntCircuitBehaviour.stack(11); c11.setCount(20); circ.add(c11);
                circ.add(com.gregtechceu.gtceu.common.item.IntCircuitBehaviour.stack(3));
                var r3 = com.omnicrox.gtaa.common.bottledchaos.Packaging.pack(blank, circ);
                var again = com.omnicrox.gtaa.common.bottledchaos.Packaging.pack(res.module(), in);
                var back = com.omnicrox.gtaa.common.bottledchaos.Packaging.unpack(res.module());
                StringBuilder sb = new StringBuilder();
                for (var e : back) sb.append(e.getValue()).append("x ").append(net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(e.getKey().getItem()).getPath()).append(", ");
                log.info("[bctest] EBF checks: one short -> '{}'; dirt added -> '{}'; circuits 11x20 + 3x1 -> parameter {} ({} circuits handed back); packing a filled module -> '{}'; unpacked: [{}] module blank again={}",
                        r1.ok() ? "PACKED?!" : r1.reason().getString(), r2.ok() ? "PACKED?!" : r2.reason().getString(),
                        r3.ok() ? com.omnicrox.gtaa.common.item.BottledChaosMachineModuleItem.circuitParameter(r3.module()) : -99, r3.returned().size(),
                        again.ok() ? "PACKED?!" : again.reason().getString(), sb,
                        !com.omnicrox.gtaa.common.item.BottledChaosMachineModuleItem.isPacked(res.module()));
            }
        }
        // a mega furnace with one UV parallel hatch per machine
        var mega = com.omnicrox.gtaa.common.bottledchaos.StructureCatalog.machine("gtceu:mega_blast_furnace");
        var hatch = com.gregtechceu.gtceu.api.registry.GTRegistries.MACHINES.get(new net.minecraft.resources.ResourceLocation("gtceu", "uv_parallel_hatch"));
        if (mega != null && hatch != null) {
            var profiles = com.omnicrox.gtaa.common.bottledchaos.StructureCatalog.profiles(mega);
            var s0 = profiles.get(0);
            java.util.List<net.minecraft.world.item.ItemStack> in = new java.util.ArrayList<>();
            in.add(mega.asStack(1)); in.add(hatch.asStack(1));
            s0.materials().forEach((item, n) -> { long left = n; while (left > 0) { int take = (int) Math.min(left, 64); in.add(new net.minecraft.world.item.ItemStack(item, take)); left -= take; } });
            var res = com.omnicrox.gtaa.common.bottledchaos.Packaging.pack(new net.minecraft.world.item.ItemStack(com.omnicrox.gtaa.common.data.GTAAItems.BOTTLED_CHAOS_MODULE.get()), in);
            log.info("[bctest] mega furnace + UV parallel hatch: {} profiles, {} -> {}", profiles.size(), res.ok() ? "packed" : "FAIL " + res.reason().getString(),
                    res.ok() ? com.omnicrox.gtaa.common.bottledchaos.SupportedMachines.evaluate(res.module(), host, mega.getRecipeTypes()[0], com.gregtechceu.gtceu.api.GTValues.IV) : null);
        } else log.info("[bctest] mega furnace or uv_parallel_hatch not registered: {} {}", mega, hatch);
    }

    private static void casingTick(net.minecraft.server.MinecraftServer server) {
        casingTicks++;
        ServerLevel level = server.overworld();
        var defs = casingMachines();
        if (casingTicks == 20) {
            for (int i = 0; i < defs.length; i++)
                for (int cx = -1; cx <= 9; cx++) for (int cz = -1; cz <= 9; cz++)
                    level.setChunkForced((3000 + 200 * i) / 16 + cx, cz, true);
        } else if (casingTicks == 100) {
            CASING_PLACED.clear();
            for (int i = 0; i < defs.length; i++) CASING_PLACED.add(place(level, defs[i], new BlockPos(3000 + 200 * i, 150, 0), 0));
        } else if (casingTicks == 300) {
            for (int i = 0; i < defs.length; i++) {
                BlockPos c = CASING_PLACED.get(i);
                String result = "FAIL: controller not found";
                // GTCEu forms multiblocks on its own thread: only read the result here, never check from this thread
                try {
                    if (c != null && MetaMachine.getMachine(level, c) instanceof IMultiController mc)
                        result = mc.isFormed() ? "OK forms, parts=" + mc.getParts().size() : "FAIL does not form: " + describe(mc, level);
                    if (c != null && MetaMachine.getMachine(level, c) instanceof com.omnicrox.gtaa.common.machine.multiblock.tst.StrangeMatterAggregatorMachine sma) {
                        var fp = sma.getClass().getDeclaredField("pieces"); fp.setAccessible(true);
                        var ft = sma.getClass().getDeclaredField("tiers"); ft.setAccessible(true);
                        result += " rings per family=" + java.util.Arrays.toString((int[]) fp.get(sma)) + " tiers=" + java.util.Arrays.toString((int[]) ft.get(sma));
                    }
                } catch (Throwable t) { result = "FAIL " + t; }
                com.omnicrox.gtaa.GTAA.LOGGER.info("[casingtest] {}: {}", defs[i].getId(), result);
            }
            bottledChaosSelfTest(level);
            com.omnicrox.gtaa.GTAA.LOGGER.info("[casingtest] end");
            casingTicks = -1;
        }
    }

    /** GTAA_BCCTEST=1: builds the Bottled Chaos controller, runs the titanium route through it, then the server stops */
    private static int bccTicks = -1;
    private static BlockPos bccController;

    private static void bccTick(net.minecraft.server.MinecraftServer server) {
        bccTicks++;
        ServerLevel level = server.overworld();
        var log = com.omnicrox.gtaa.GTAA.LOGGER;
        var def = com.omnicrox.gtaa.common.data.GTAABottledChaosMachines.BOTTLED_CHAOS;
        try {
            if (bccTicks == 20) {
                for (int cx = -1; cx <= 3; cx++) for (int cz = -1; cz <= 3; cz++) level.setChunkForced(5000 / 16 + cx, cz, true);
            } else if (bccTicks == 60) {
                for (int cx = -1; cx <= 2; cx++) for (int cz = -1; cz <= 2; cz++) level.setChunkForced(5200 / 16 + cx, cz, true);
                bottledChaosStage67Test(server);
                bccProto = place(level, com.omnicrox.gtaa.common.data.GTAABottledChaosMachines.BOTTLED_CHAOS_PROTOTYPE, new BlockPos(5200, 100, 0), 0);
            } else if (bccTicks == 99) {
                if (MetaMachine.getMachine(level, bccProto) instanceof com.omnicrox.gtaa.common.machine.multiblock.bottledchaos.BottledChaosMachine p)
                    log.info("[bcctest] prototype formed={} groups max={} recipe tier={} {}", p.isFormed(), p.hatchLimit(),
                            com.gregtechceu.gtceu.api.GTValues.VN[p.recipeTier()], p.isFormed() ? p.debugState() : describe(p, level));
                else log.info("[bcctest] FAIL: no prototype at {}", bccProto);
            } else if (bccTicks == 100) {
                bccController = place(level, def, new BlockPos(5000, 100, 0), 0);
                log.info("[bcctest] placed, controller at {}", bccController);
            } else if (bccTicks >= 300 && bccController != null
                    && MetaMachine.getMachine(level, bccController) instanceof com.omnicrox.gtaa.common.machine.multiblock.bottledchaos.BottledChaosMachine bc) {
                if (bccTicks == 300) {
                    log.info("[bcctest] formed={} parts={} {}", bc.isFormed(), bc.getParts().size(), bc.isFormed() ? bc.debugState() : describe(bc, level));
                    if (!bc.isFormed()) { bccTicks = 1990; return; }
                    // the shape with the hottest coil (other mods can add coil-less preview shapes after it)
                    var ebfProfiles = com.omnicrox.gtaa.common.bottledchaos.StructureCatalog.profiles(com.omnicrox.gtaa.common.bottledchaos.StructureCatalog.machine("gtceu:electric_blast_furnace"));
                    int last = 0;
                    for (int pi = 0; pi < ebfProfiles.size(); pi++) if (ebfProfiles.get(pi).heat() > ebfProfiles.get(last).heat()) last = pi;
                    boolean a = bc.installModule(testModule("gtceu:large_chemical_reactor", 0, 1));
                    boolean b = bc.installModule(testModule("gtceu:electric_blast_furnace", last, 6));
                    log.info("[bcctest] modules without the freezer: {} {}", a, b);
                    com.omnicrox.gtaa.common.bottledchaos.CredentialModel.publish("titanium", 1);
                    var frame = new net.minecraft.world.item.ItemStack(com.omnicrox.gtaa.common.data.GTAAItems.BOTTLED_CHAOS_CREDENTIALS.get(0).get());
                    boolean bound = com.omnicrox.gtaa.common.item.BottledChaosCredentialItem.setBinding(frame, 1L << com.omnicrox.gtaa.common.bottledchaos.CredentialModel.indexForTag("titanium"), 1);
                    int groups = 0;
                    for (int slot = 0; slot < 15; slot++) if (bc.hatch(slot) != null) { bc.hatch(slot).setCredential(frame); groups++; }
                    log.info("[bcctest] credential bound={} given to {} group(s)", bound, groups);
                    var in = buses(bc, IO.IN);
                    if (!in.isEmpty()) {
                        var bus = in.get(0);
                        bus.setStackInSlot(0, com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper.get(com.gregtechceu.gtceu.api.data.tag.TagPrefix.dust, com.gregtechceu.gtceu.common.data.GTMaterials.Rutile, 8));
                        bus.setStackInSlot(1, com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper.get(com.gregtechceu.gtceu.api.data.tag.TagPrefix.dust, com.gregtechceu.gtceu.common.data.GTMaterials.Carbon, 64));
                        bus.setStackInSlot(2, com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper.get(com.gregtechceu.gtceu.api.data.tag.TagPrefix.dust, com.gregtechceu.gtceu.common.data.GTMaterials.Magnesium, 64));
                    }
                    fill(bc, new net.minecraftforge.fluids.FluidStack(com.gregtechceu.gtceu.common.data.GTMaterials.Chlorine.getFluid(), 64000));
                    log.info("[bcctest] input buses={} stock of group: {}", in.size(), groups > 0 ? stockOfFirstGroup(bc) : "-");
                }
                bc.debugAddEnergy(Long.MAX_VALUE / 4);
                if (bccTicks == 345) {
                    log.info("[bcctest] t=345 (no freezer): {}", bc.debugState());
                    log.info("[bcctest] freezer installed: {}", bc.installModule(testModule("gtceu:vacuum_freezer", 0, 1)));
                }
                if (bccTicks == 400 || bccTicks == 700 || bccTicks == 1100 || bccTicks == 1600 || bccTicks == 1980) {
                    StringBuilder out = new StringBuilder();
                    for (var bus : buses(bc, IO.OUT)) for (int i = 0; i < bus.getSlots(); i++) {
                        var st = bus.getStackInSlot(i);
                        if (!st.isEmpty()) out.append(st.getCount()).append(' ').append(net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(st.getItem())).append(", ");
                    }
                    for (var part : bc.getParts()) for (var list : part.getRecipeHandlers()) if (list.isValid(IO.OUT))
                        for (Object h : list.getCapability(com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability.CAP))
                            if (h instanceof com.gregtechceu.gtceu.api.machine.trait.NotifiableFluidTank tank && tank.getHandlerIO() == IO.OUT)
                                for (int i = 0; i < tank.getTanks(); i++) if (!tank.getFluidInTank(i).isEmpty())
                                    out.append(tank.getFluidInTank(i).getAmount()).append(" mB ").append(net.minecraftforge.registries.ForgeRegistries.FLUIDS.getKey(tank.getFluidInTank(i).getFluid())).append(", ");
                    log.info("[bcctest] t={} status={} {} | outputs: {} | inputs left: {}", bccTicks, bc.getRecipeLogic().getStatus(), bc.debugState(), out, stockOfFirstGroup(bc));
                }
            } else if (bccTicks == 300) {
                log.info("[bcctest] FAIL: no controller at {}", bccController);
                bccTicks = 1990;
            }
        } catch (Throwable t) {
            log.info("[bcctest] FAIL {}", t.toString());
            for (var el : t.getStackTrace()) if (el.getClassName().contains("omnicrox")) { log.info("[bcctest]   at {}", el); }
            bccTicks = 1990;
        }
        if (bccTicks >= 1990) {
            log.info("[bcctest] end");
            bccTicks = -1;
            server.halt(false);
        }
    }

    private static BlockPos bccProto;

    /** stage 6 and 7: routes resolved, the two workbenches, the survival recipes */
    private static void bottledChaosStage67Test(net.minecraft.server.MinecraftServer server) {
        var log = com.omnicrox.gtaa.GTAA.LOGGER;
        var all = com.omnicrox.gtaa.common.bottledchaos.RouteCatalog.all();
        log.info("[bcctest] routes resolved: {} {}", all.size(), all.keySet());
        for (var e : all.entrySet())
            for (var c : e.getValue()) {
                StringBuilder sb = new StringBuilder();
                for (var st : c.stages()) sb.append(st.recipeId()).append(" ");
                log.info("[bcctest]   {}: {}", e.getKey(), sb);
            }
        // credential workbench
        var ws = com.omnicrox.gtaa.common.bottledchaos.Workspace.class;
        var inv = new com.gregtechceu.gtceu.api.transfer.item.CustomItemStackHandler(10);
        inv.setStackInSlot(0, com.omnicrox.gtaa.common.data.GTAAItems.BOTTLED_CHAOS_CREDENTIALS.get(2).asStack());
        int tungsten = com.omnicrox.gtaa.common.bottledchaos.CredentialModel.indexForTag("tungsten");
        long mask = 1L << tungsten;
        log.info("[bcctest] write unpaid: {}", com.omnicrox.gtaa.common.bottledchaos.Workspace.write(inv, mask).getString());
        int tier = com.omnicrox.gtaa.common.bottledchaos.Workspace.routeTier(tungsten);
        var circuits = net.minecraftforge.registries.ForgeRegistries.ITEMS.tags().getTag(com.omnicrox.gtaa.common.bottledchaos.Workspace.circuitTag(tier)).stream().findFirst();
        inv.setStackInSlot(1, com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper.get(com.gregtechceu.gtceu.api.data.tag.TagPrefix.dust, com.gregtechceu.gtceu.common.data.GTMaterials.Scheelite, 64));
        circuits.ifPresent(c -> inv.setStackInSlot(2, new net.minecraft.world.item.ItemStack(c, 8)));
        log.info("[bcctest] price {} ; write paid: {} ; frame mask={} left: {} {} and {} circuits", ws.getSimpleName()
                + " " + com.omnicrox.gtaa.common.bottledchaos.Workspace.describe(com.omnicrox.gtaa.common.bottledchaos.Workspace.price(0, mask)),
                com.omnicrox.gtaa.common.bottledchaos.Workspace.write(inv, mask).getString(),
                com.omnicrox.gtaa.common.item.BottledChaosCredentialItem.getRouteMask(inv.getStackInSlot(0)) == mask,
                inv.getStackInSlot(1).getCount(), inv.getStackInSlot(1).getItem(), inv.getStackInSlot(2).getCount());
        log.info("[bcctest] clear: {} bound={}", com.omnicrox.gtaa.common.bottledchaos.Workspace.write(inv, 0).getString(),
                com.omnicrox.gtaa.common.item.BottledChaosCredentialItem.isBound(inv.getStackInSlot(0)));
        // packaging workbench
        var pack = new com.gregtechceu.gtceu.api.transfer.item.CustomItemStackHandler(37);
        var lcr = com.omnicrox.gtaa.common.bottledchaos.StructureCatalog.machine("gtceu:large_chemical_reactor");
        var shape = com.omnicrox.gtaa.common.bottledchaos.StructureCatalog.profile(lcr, 0);
        pack.setStackInSlot(0, com.omnicrox.gtaa.common.data.GTAAItems.BOTTLED_CHAOS_MODULE.asStack());
        pack.setStackInSlot(1, lcr.asStack());
        int slot = 2;
        for (var e : shape.materials().entrySet()) {
            long left = e.getValue();
            while (left > 0) { int n = (int) Math.min(64, left); pack.setStackInSlot(slot++, new net.minecraft.world.item.ItemStack(e.getKey(), n)); left -= n; }
        }
        log.info("[bcctest] pack: {} packed={}", com.omnicrox.gtaa.common.bottledchaos.Workspace.pack(pack).getString(),
                com.omnicrox.gtaa.common.item.BottledChaosMachineModuleItem.isPacked(pack.getStackInSlot(0)));
        java.util.List<net.minecraft.world.item.ItemStack> spilled = new java.util.ArrayList<>();
        String un = com.omnicrox.gtaa.common.bottledchaos.Workspace.unpack(pack, spilled::add).getString();
        int back = 0;
        for (int i = 1; i < pack.getSlots(); i++) back += pack.getStackInSlot(i).getCount();
        log.info("[bcctest] unpack: {} items back={} spilled={} blank again={}", un, back, spilled.size(),
                !com.omnicrox.gtaa.common.item.BottledChaosMachineModuleItem.isPacked(pack.getStackInSlot(0)));
        // survival recipes
        var rm = server.getRecipeManager();
        StringBuilder miss = new StringBuilder();
        int found = 0;
        for (String id : new String[] {"controller", "prototype_controller", "credential_hatch", "containment_field_machine_casing",
                "reinforced_bedrock_casing", "high_power_radiation_proof_casing", "cryogenic_cooling_casing", "energy_conduction_glass",
                "energy_sustainment_matrix_0", "stabilisation_field_generator_4", "capacity_block_1", "capacity_block_5",
                "credential_frame_0", "credential_frame_5", "structure_module"}) {
            if (rm.byKey(com.omnicrox.gtaa.GTAA.id("assembler/bottled_chaos/" + id)).isPresent()) found++; else miss.append(id).append(' ');
        }
        log.info("[bcctest] recipes found {} / 15, missing: {}", found, miss);
    }

    private static String stockOfFirstGroup(com.omnicrox.gtaa.common.machine.multiblock.bottledchaos.BottledChaosMachine bc) {
        for (int slot = 0; slot < 15; slot++) if (bc.hatch(slot) != null)
            return com.omnicrox.gtaa.common.machine.multiblock.bottledchaos.BottledChaosMachine.names(bc.stock(slot));
        return "-";
    }

    @SubscribeEvent
    public static void onTick(net.minecraftforge.event.TickEvent.ServerTickEvent event) {
        if (bccTicks >= 0 && event.phase == net.minecraftforge.event.TickEvent.Phase.END) bccTick(event.getServer());
        if (casingTicks >= 0 && event.phase == net.minecraftforge.event.TickEvent.Phase.END) casingTick(event.getServer());
        if (bcTicks >= 0 && event.phase == net.minecraftforge.event.TickEvent.Phase.END && ++bcTicks == 40) {
            bcTicks = -1;
            bottledChaosSelfTest(event.getServer().overworld());
            com.omnicrox.gtaa.GTAA.LOGGER.info("[bctest] end");
            event.getServer().halt(false);
        }
        if (ticks < 0 || event.phase != net.minecraftforge.event.TickEvent.Phase.END) return;
        ticks++;
        var server = event.getServer();
        ServerLevel level = server.overworld();
        var src = server.createCommandSourceStack();
        if (ticks == 20) {
            for (int cx = -1; cx <= 8; cx++) for (int cz = -1; cz <= 48; cz++) level.setChunkForced(cx, cz, true);
        } else if (ticks == 100) build(src);
        else if (ticks == 300) check(src);
        else if (ticks == 330) feed(src);
        if (ticks >= 330 && ticks <= 760 && ticks % 20 == 10) beams(ticks < 380 || ticks >= 480);   // the Target Chamber's beam is cut for a while
        if (ticks >= 330 && ticks <= 760) power();
        if (ticks == 440) closeOneSplitterHatch(src);
        if (ticks == 375 || ticks == 425 || ticks == 475) report(src, "t=" + ticks);
        else if (ticks == 760) { report(src, "end"); ticks = -1; }
    }

    private static final int SPACING = 50;
    /** where the controllers were placed, in the order of machines() */
    private static final java.util.List<BlockPos> PLACED = new java.util.ArrayList<>();

    private static BlockPos spot(int i) {
        return i < 9 ? ORIGIN.offset(0, 0, SPACING * i) : ORIGIN.offset(0, 0, SPACING * 9 + 140 * (i - 9));
    }
    /** the machines found by check(), so the later steps need not search the world again */
    private static final java.util.List<MetaMachine> FOUND = new java.util.ArrayList<>();

    private static MultiblockMachineDefinition[] machines() {
        return new MultiblockMachineDefinition[] { GTAAMachines.SOURCE_CHAMBER, GTAABeamlineMachines.LINAC,
                GTAABeamlineMachines.SYNCHROTRON, GTAABeamlineMachines.TARGET_CHAMBER,
                GTAABeamlineMachines.BEAM_MIRROR, GTAABeamlineMachines.BEAM_MIRROR, GTAABeamlineMachines.BEAM_SPLITTER,
                GTAABeamlineMachines.BEAM_STABILIZER, GTAABeamlineMachines.BEAM_CRAFTER,
                GTAABeamlineMachines.LARGE_HADRON_COLLIDER, GTAABeamlineMachines.LARGE_HADRON_COLLIDER };
    }

    /** the test has no generators: keep the hatches full */
    private static void power() {
        for (MetaMachine m : FOUND) {
            if (m instanceof com.omnicrox.gtaa.common.machine.multiblock.SourceChamberMachine sc) sc.debugAddEnergy(Long.MAX_VALUE / 4);
            else if (m instanceof com.omnicrox.gtaa.common.machine.multiblock.BeamlineMachine acc) acc.debugAddEnergy(Long.MAX_VALUE / 4);
            else if (m instanceof com.omnicrox.gtaa.common.machine.multiblock.TargetChamberMachine tc) tc.debugAddEnergy(Long.MAX_VALUE / 4);
            else if (m instanceof com.omnicrox.gtaa.common.machine.multiblock.BeamCrafterMachine bc) bc.debugAddEnergy(Long.MAX_VALUE / 4);
        }
    }

    /** once a second a packet arrives in the input hatches of the machines under test, as from a real source */
    private static void beams(boolean targetChamberToo) {
        for (MetaMachine m : FOUND) {
            BeamInformation beam = null;
            if (m instanceof com.omnicrox.gtaa.common.machine.multiblock.LinacMachine) beam = new BeamInformation(1000, 20, Particle.ELECTRON, 98);
            else if (m instanceof com.omnicrox.gtaa.common.machine.multiblock.SynchrotronMachine) beam = new BeamInformation(25000, 20, Particle.ELECTRON, 63);
            else if (m instanceof com.omnicrox.gtaa.common.machine.multiblock.TargetChamberMachine && targetChamberToo) beam = new BeamInformation(2e-3f, 100, Particle.PHOTON, 50);
            else if (m instanceof com.omnicrox.gtaa.common.machine.multiblock.BeamMirrorMachine) beam = new BeamInformation(500, 30, Particle.PROTON, 80);
            else if (m instanceof com.omnicrox.gtaa.common.machine.multiblock.BeamSplitterMachine) beam = new BeamInformation(700, 10, Particle.NEUTRON, 70);
            else if (m instanceof com.omnicrox.gtaa.common.machine.multiblock.BeamStabilizerMachine) beam = new BeamInformation(300, 500, Particle.MUON, 60);
            else if (m instanceof com.omnicrox.gtaa.common.machine.multiblock.LargeHadronColliderMachine) beam = new BeamInformation(990_000, 1, Particle.PROTON, 90);
            int n = 0;
            for (var part : ((IMultiController) m).getParts())
                if (part instanceof BeamHatchPartMachine b && b.getIo() == IO.IN) {
                    if (m instanceof com.omnicrox.gtaa.common.machine.multiblock.BeamCrafterMachine)   // one hatch gets protons, the other electrons
                        b.setBeam(n++ == 0 ? new BeamInformation(900, 120, Particle.PROTON, 50) : new BeamInformation(40, 720, Particle.ELECTRON, 50));
                    else if (beam != null) b.setBeam(beam);
                }
        }
    }

    private static void closeOneSplitterHatch(CommandSourceStack src) {
        for (MetaMachine m : FOUND)
            if (m instanceof com.omnicrox.gtaa.common.machine.multiblock.BeamSplitterMachine sp)
                for (var part : sp.getParts())
                    if (part instanceof com.omnicrox.gtaa.common.machine.part.AdvancedBeamOutputHatchPartMachine a) {
                        a.setAccepted(Particle.NEUTRON, false);
                        say(src, "splitter: one hatch no longer passes neutrons");
                        return;
                    }
    }

    private static void fill(IMultiController mc, net.minecraftforge.fluids.FluidStack fluid) {
        for (var part : mc.getParts())
            for (var list : part.getRecipeHandlers()) if (list.isValid(IO.IN))
                for (Object h : list.getCapability(com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability.CAP))
                    if (h instanceof com.gregtechceu.gtceu.api.machine.trait.NotifiableFluidTank tank && tank.getHandlerIO() == IO.IN)
                        tank.fillInternal(fluid.copy(), net.minecraftforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);
    }

    private static java.util.List<com.gregtechceu.gtceu.api.machine.trait.NotifiableItemStackHandler> buses(IMultiController mc, IO io) {
        java.util.List<com.gregtechceu.gtceu.api.machine.trait.NotifiableItemStackHandler> out = new java.util.ArrayList<>();
        java.util.List<com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart> parts = new java.util.ArrayList<>(mc.getParts());
        parts.sort(java.util.Comparator.comparingDouble(pt -> pt.self().getPos().distSqr(mc.self().getPos())));
        for (var part : parts) {
            com.gregtechceu.gtceu.api.machine.trait.NotifiableItemStackHandler biggest = null;
            for (var list : part.getRecipeHandlers()) if (list.isValid(io))
                for (Object h : list.getCapability(com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability.CAP))
                    if (h instanceof com.gregtechceu.gtceu.api.machine.trait.NotifiableItemStackHandler inv && inv.getHandlerIO() == io
                            && (biggest == null || inv.getSlots() > biggest.getSlots())) biggest = inv;
            if (biggest != null) out.add(biggest);
        }
        return out;
    }

    private static void say(CommandSourceStack src, String s) {
        src.sendSuccess(() -> Component.literal("[beamtest] " + s), false);
        com.omnicrox.gtaa.GTAA.LOGGER.info("[beamtest] {}", s);
    }

    private static BlockPos place(ServerLevel level, MultiblockMachineDefinition def, BlockPos at, int shape) {
        var shapes = def.getMatchingShapes();
        if (shapes.size() <= shape) return null;
        BlockInfo[][][] blocks = shapes.get(shape).getBlocks();
        BlockPos controller = null;
        for (int x = 0; x < blocks.length; x++)
            for (int y = 0; y < blocks[x].length; y++)
                for (int z = 0; z < blocks[x][y].length; z++) {
                    BlockInfo info = blocks[x][y][z];
                    if (info == null) continue;
                    BlockState state = info.getBlockState();
                    if (state == null || state.isAir()) continue;
                    BlockPos p = at.offset(x, y, z);
                    String path = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(state.getBlock()).toString();
                    for (String kind : new String[] { "_energy_input_hatch", "_input_hatch", "_output_hatch", "_input_bus", "_output_bus" })
                        if (path.startsWith("gtceu:") && path.endsWith(kind) && path.indexOf('_') == path.length() - kind.length()) {
                            String better = def == GTAABeamlineMachines.LARGE_HADRON_COLLIDER && kind.equals("_energy_input_hatch") ? "uv_energy_input_hatch_16a" : "luv" + kind;
                            Block up = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getValue(new net.minecraft.resources.ResourceLocation("gtceu", better));
                            if (up != null && up != net.minecraft.world.level.block.Blocks.AIR) {
                                BlockState ns = up.defaultBlockState();
                                for (var prop : state.getProperties()) ns = copy(state, ns, prop);
                                state = ns;
                            }
                        }
                    // Strange Matter Aggregator: the preview fills every ring with one generator; spread the three
                    // families (48 blocks each per ring) so the rings count, all at tier 4 (ring tier 2)
                    if (def == com.omnicrox.gtaa.common.data.GTAAGTNHMachines.STRANGE_MATTER_AGGREGATOR
                            && state.getBlock() == com.omnicrox.gtaa.common.data.GTAABlocks.FIELD_GENERATORS[0][0].get()) {
                        state = com.omnicrox.gtaa.common.data.GTAABlocks.FIELD_GENERATORS[(ringCount / 48) % 3][4].get().defaultBlockState();
                        ringCount++;
                    }
                    level.setBlock(p, state, Block.UPDATE_ALL);
                    if (state.getBlock() == def.getBlock()) controller = p;
                }
        return controller;
    }

    private static <T extends Comparable<T>> BlockState copy(BlockState from, BlockState to, net.minecraft.world.level.block.state.properties.Property<T> prop) {
        return to.hasProperty(prop) ? to.setValue(prop, from.getValue(prop)) : to;
    }

    /** give the formed machines power and inputs, then let them run */
    private static int feed(CommandSourceStack src) {
        ServerLevel level = src.getLevel();
        var lox = new net.minecraftforge.fluids.FluidStack(com.gregtechceu.gtceu.common.data.GTMaterials.Oxygen.getFluid(
                com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys.LIQUID), 400_000);
        for (MetaMachine m : FOUND) {
            if (m instanceof com.omnicrox.gtaa.common.machine.multiblock.SourceChamberMachine sc) {
                sc.debugAddEnergy(Long.MAX_VALUE / 4);
                for (var inv : buses(sc, IO.IN)) inv.setStackInSlot(0, com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper.get(
                        com.gregtechceu.gtceu.api.data.tag.TagPrefix.rod, com.gregtechceu.gtceu.common.data.GTMaterials.Tungsten, 16));
                say(src, "source chamber fed: " + sc.debugStatus());
            } else if (m instanceof com.omnicrox.gtaa.common.machine.multiblock.BeamlineMachine acc) {
                acc.debugAddEnergy(Long.MAX_VALUE / 4);
                fill(acc, lox);
                say(src, m.getDefinition().getId() + " fed: " + acc.debugStatus());
            } else if (m instanceof com.omnicrox.gtaa.common.machine.multiblock.TargetChamberMachine tc) {
                tc.debugAddEnergy(Long.MAX_VALUE / 4);
                var in = buses(tc, IO.IN);
                if (in.size() == 2) {
                    in.get(0).setStackInSlot(0, new net.minecraft.world.item.ItemStack(
                            com.omnicrox.gtaa.common.data.GTAAItems.PHOTOMASKS.get(com.omnicrox.gtaa.common.beamline.Mask.ILC).get(), 2));
                    var wafer = com.omnicrox.gtaa.common.beamline.Mask.wafer(1);
                    in.get(1).setStackInSlot(0, new net.minecraft.world.item.ItemStack(wafer, 64));
                    in.get(1).setStackInSlot(1, new net.minecraft.world.item.ItemStack(wafer, 64));
                }
                say(src, "target chamber fed (" + in.size() + " input buses): " + tc.debugStatus());
            } else if (m instanceof com.omnicrox.gtaa.common.machine.multiblock.BeamCrafterMachine bc) {
                fill(bc, com.gregtechceu.gtceu.common.data.GTMaterials.Hydrogen.getFluid(16_000));
                say(src, "beam crafter fed: " + bc.debugStatus());
            }
        }
        return 1;
    }

    private static int report(CommandSourceStack src, String when) {
        ServerLevel level = src.getLevel();
        for (MetaMachine m : FOUND) {
            if (m instanceof com.omnicrox.gtaa.common.machine.multiblock.LargeHadronColliderMachine lhcProbe)
                say(src, when + " collider module probe took " + lhcProbe.lastProbeMicros + " us (modules " + lhcProbe.getModules() + ")");
            if (m instanceof com.omnicrox.gtaa.common.machine.multiblock.SourceChamberMachine sc) say(src, when + " source chamber: " + sc.debugStatus());
            else if (m instanceof com.omnicrox.gtaa.common.machine.multiblock.BeamlineMachine acc) {
                StringBuilder hatches = new StringBuilder();
                if (!(m instanceof com.omnicrox.gtaa.common.machine.multiblock.LinacMachine) && !(m instanceof com.omnicrox.gtaa.common.machine.multiblock.SynchrotronMachine))
                    for (var part : acc.getParts())
                        if (part instanceof BeamHatchPartMachine b) hatches.append(' ').append(b.getIo() == IO.IN ? "in" : "out").append("->").append(b.getFrontFacing());
                if (m instanceof com.omnicrox.gtaa.common.machine.multiblock.LargeHadronColliderMachine) {
                    hatches = new StringBuilder(" parts=" + acc.getParts().size() + " hatch particle lists:");
                    for (var part : acc.getParts())
                        if (part instanceof com.omnicrox.gtaa.common.machine.part.AdvancedBeamOutputHatchPartMachine h) hatches.append(' ').append(h.allowedParticles().size());
                }
                say(src, when + " " + m.getDefinition().getId().getPath() + " (front " + acc.getFrontFacing() + "): " + acc.debugStatus() + hatches);
            } else if (m instanceof com.omnicrox.gtaa.common.machine.multiblock.BeamCrafterMachine bc) {
                int n = 0;
                for (var inv : buses(bc, IO.OUT)) for (int i = 0; i < inv.getSlots(); i++) n += inv.getStackInSlot(i).getCount();
                say(src, when + " beam crafter: " + bc.debugStatus() + " | output items: " + n);
            }
            else if (m instanceof com.omnicrox.gtaa.common.machine.multiblock.TargetChamberMachine tc) {
                StringBuilder out = new StringBuilder();
                for (var inv : buses(tc, IO.OUT)) {
                    int n = 0; String what = "";
                    for (int i = 0; i < inv.getSlots(); i++) if (!inv.getStackInSlot(i).isEmpty()) { n += inv.getStackInSlot(i).getCount(); what = inv.getStackInSlot(i).getItem().toString(); }
                    out.append(n).append(" x ").append(what);
                }
                StringBuilder left = new StringBuilder();
                for (var inv : buses(tc, IO.IN)) {
                    int n = 0;
                    for (int i = 0; i < inv.getSlots(); i++) n += inv.getStackInSlot(i).getCount();
                    left.append(n).append(' ');
                }
                say(src, when + " target chamber: " + tc.debugStatus() + " | inputs left: " + left + "| output: " + out);
            }
        }
        return 1;
    }

    private static int build(CommandSourceStack src) {
        ServerLevel level = src.getLevel();
        int i = 0;
        MultiblockMachineDefinition before = null;
        PLACED.clear();
        for (MultiblockMachineDefinition def : machines()) {
            // the same machine twice in a row: the second one is built in its second shape
            BlockPos c = place(level, def, spot(i++), def == before ? 1 : 0);
            PLACED.add(c);
            before = def;
            say(src, def.getId() + " placed, controller at " + c);
        }
        // a straight line: output hatch, three pipes, input hatch, along +x
        BlockPos line = ORIGIN.offset(0, 30, 0);
        level.setBlock(line, GTAAMachines.BEAM_OUTPUT_HATCH.getBlock().defaultBlockState().setValue(BlockStateProperties.FACING, Direction.EAST), Block.UPDATE_ALL);
        for (int d = 1; d <= 3; d++)
            level.setBlock(line.east(d), GTAABlocks.BEAMLINE_PIPE.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X), Block.UPDATE_ALL);
        level.setBlock(line.east(4), GTAAMachines.BEAM_INPUT_HATCH.getBlock().defaultBlockState().setValue(BlockStateProperties.FACING, Direction.WEST), Block.UPDATE_ALL);
        if (MetaMachine.getMachine(level, line) instanceof BeamHatchPartMachine out) {
            out.setBeam(new BeamInformation(1234.5f, 42, Particle.ELECTRON, 77));
            say(src, "beam put into the output hatch");
        } else say(src, "FAIL: no output hatch machine at " + line);
        return 1;
    }

    private static String describe(IMultiController mc, ServerLevel level) {
        var e = mc.getMultiblockState().error;
        if (e == null) return "no error recorded";
        String s = e.getClass().getSimpleName();
        if (mc instanceof com.omnicrox.gtaa.common.machine.multiblock.LinacMachine l) {
            String fe = l.firstError; var bp = fe == null ? null : fe;
            return "first length tried: " + bp;
        }
        try { s += " " + e.getErrorInfo().getString(); } catch (Throwable t) { }
        try { var p = e.getPos(); if (p != null) s += " at " + p + " (" + level.getBlockState(p).getBlock() + ")"; } catch (Throwable t) { }
        return s;
    }

    private static int check(CommandSourceStack src) {
        ServerLevel level = src.getLevel();
        int i = 0;
        FOUND.clear();
        for (MultiblockMachineDefinition def : machines()) {
            BlockPos c = i < PLACED.size() ? PLACED.get(i) : null;
            i++;
            String result = "FAIL: controller not found";
            if (c != null && MetaMachine.getMachine(level, c) instanceof IMultiController mc) {
                boolean ok = mc.isFormed() || mc.checkPattern();
                FOUND.add(mc.self());
                result = (ok ? "OK forms" : "FAIL does not form: " + describe(mc, level)) + ", isFormed=" + mc.isFormed()
                        + ", parts=" + mc.getParts().size();
                if (mc instanceof com.omnicrox.gtaa.common.machine.multiblock.LargeHadronColliderMachine lhc) {
                    lhc.setTargetCycles(6);
                    StringBuilder sb = new StringBuilder(", modules=" + lhc.getModules() + ", hatch particle lists:");
                    for (var part : lhc.getParts())
                        if (part instanceof com.omnicrox.gtaa.common.machine.part.AdvancedBeamOutputHatchPartMachine h) sb.append(' ').append(h.allowedParticles().size());
                    result += sb;
                    if (lhc.getModules() == 0 && i == 11) {   // the second collider was built with all four modules
                        for (int bit = 1; bit <= 8; bit <<= 1) {
                            boolean fits = GTAABeamlineMachines.lhcPattern(bit).checkPatternAt(mc.getMultiblockState(), false);
                            result += " | module " + bit + ": " + (fits ? "fits" : describe(mc, level));
                        }
                    }
                }
            }
            say(src, def.getId() + ": " + result);
        }
        BlockPos line = ORIGIN.offset(0, 30, 0);
        if (MetaMachine.getMachine(level, line.east(4)) instanceof BeamHatchPartMachine in && in.getIo() == IO.IN) {
            BeamInformation b = in.getBeam();
            say(src, "input hatch holds: " + (b.isEmpty() ? "FAIL nothing" : "OK " + b));
        } else say(src, "FAIL: no input hatch machine");
        return 1;
    }
}
