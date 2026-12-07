package com.omnicrox.gtaa.common.debug;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableItemStackHandler;
import com.lowdragmc.lowdraglib.utils.BlockInfo;
import com.omnicrox.apexlib.compat.ApexWireless;
import com.omnicrox.apexlib.multiblock.ApexHatches;
import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.common.data.GTAABlocks;
import com.omnicrox.gtaa.common.data.GTAADysonMachines;
import com.omnicrox.gtaa.common.data.GTAAItems;
import com.omnicrox.gtaa.common.dsp.DspData;
import com.omnicrox.gtaa.common.dsp.DspLocation;
import com.omnicrox.gtaa.common.machine.multiblock.dsp.DspLauncherMachine;
import com.omnicrox.gtaa.common.machine.multiblock.dsp.DspReceiverMachine;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * GTAA_DSPTEST=1 on the dev server: builds the Dyson Sphere Launch Site and Ray Receiving Station from their preview
 * shapes, launches sails and a vehicle through the wireless network, receives EU and Critical Photons, then stops.
 */
@Mod.EventBusSubscriber(modid = GTAA.MOD_ID)
public final class DspTest {

    private DspTest() {}

    private static int t = -1;
    private static final UUID OWNER = UUID.fromString("00000000-0000-0000-0000-0000000d5900");
    private static BlockPos launcherPos, receiverPos;

    @SubscribeEvent
    public static void onStarted(ServerStartedEvent event) {
        if (System.getenv("GTAA_DSPTEST") != null) t = 0;
    }

    private static void log(String s, Object... args) {
        GTAA.LOGGER.info("[dsptest] " + s, args);
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent event) {
        if (t < 0 || event.phase != TickEvent.Phase.END) return;
        t++;
        MinecraftServer server = event.getServer();
        ServerLevel level = server.overworld();
        try {
            if (t == 20) {
                for (int cx = 6000 / 16 - 1; cx <= 6200 / 16 + 5; cx++) for (int cz = -2; cz <= 5; cz++) level.setChunkForced(cx, cz, true);
            } else if (t == 60) {
                launcherPos = place(level, GTAADysonMachines.DYSON_SPHERE_LAUNCH_SITE, new BlockPos(6000, 80, 0), true);
                receiverPos = place(level, GTAADysonMachines.DYSON_SPHERE_RAY_RECEIVING_STATION, new BlockPos(6200, 80, 0), false);
                log("placed launcher {} receiver {}", launcherPos, receiverPos);
                { MetaMachine m = MetaMachine.getMachine(level, launcherPos); if (m != null) m.setOwnerUUID(OWNER); }
                { MetaMachine m = MetaMachine.getMachine(level, receiverPos); if (m != null) m.setOwnerUUID(OWNER); }
            } else if (t == 200) {
                var l = (DspLauncherMachine) MetaMachine.getMachine(level, launcherPos);
                var r = (DspReceiverMachine) MetaMachine.getMachine(level, receiverPos);
                log("launcher formed={} parts={} | receiver formed={} parts={}", l.isFormed(), l.getParts().size(), r.isFormed(), r.getParts().size());
                if (!l.isFormed()) log("launcher error: {}", describe(l.getMultiblockState().error, level));
                if (!r.isFormed()) log("receiver error: {}", describe(r.getMultiblockState().error, level));
                if (!l.isFormed() || !r.isFormed()) { t = 4000; return; }
                log("wireless available={}", ApexWireless.isAvailable());
                ApexWireless.addEU(OWNER, Long.MAX_VALUE / 4, l, true);
                var in = ApexHatches.itemHandlers(l, IO.IN);
                log("launcher input buses={} output buses={}", in.size(), ApexHatches.itemHandlers(l, IO.OUT).size());
                NotifiableItemStackHandler bus = in.stream().max(java.util.Comparator.comparingInt(NotifiableItemStackHandler::getSlots)).get();
                bus.setStackInSlot(0, new ItemStack(GTAAItems.SOLAR_SAIL.get(), 3));
                bus.setStackInSlot(1, new ItemStack(GTAAItems.SMALL_LAUNCH_VEHICLE.get(), 1));
                bus.setStackInSlot(2, new ItemStack(GTAAItems.SPACE_WARPER.get(), 1));
            } else if (t > 200 && t < 900 && t % 100 == 0) {
                var l = (DspLauncherMachine) MetaMachine.getMachine(level, launcherPos);
                var s = DspData.sphere(server, OWNER, DspLocation.Galaxy.SOLAR_SYSTEM);
                log("t={} launcher: {} | sphere sails={} nodes={} points={}", t, text(l), s.sails(), s.nodes(), s.maxPowerPoints());
            } else if (t == 900) {
                var l = (DspLauncherMachine) MetaMachine.getMachine(level, launcherPos);
                StringBuilder out = new StringBuilder();
                for (var b : ApexHatches.itemHandlers(l, IO.OUT)) for (int i = 0; i < b.getSlots(); i++)
                    if (!b.getStackInSlot(i).isEmpty()) out.append(b.getStackInSlot(i)).append(' ');
                log("launcher outputs: {}", out);
                log("wireless before receiving: {}", ApexWireless.storedText(OWNER));
            } else if (t == 1300) {
                var r = (DspReceiverMachine) MetaMachine.getMachine(level, receiverPos);
                log("receiver (EU mode): {} | wireless: {}", text(r), ApexWireless.storedText(OWNER));
                r.debugSetMode(1);
                var in = ApexHatches.itemHandlers(r, IO.IN);
                if (!in.isEmpty()) in.stream().max(java.util.Comparator.comparingInt(NotifiableItemStackHandler::getSlots)).get().setStackInSlot(0, new ItemStack(GTAAItems.GRAVITATIONAL_LENS.get(), 1));
            } else if (t == 2400) {
                var r = (DspReceiverMachine) MetaMachine.getMachine(level, receiverPos);
                StringBuilder out = new StringBuilder();
                for (var b : ApexHatches.itemHandlers(r, IO.OUT)) for (int i = 0; i < b.getSlots(); i++)
                    if (!b.getStackInSlot(i).isEmpty()) out.append(b.getStackInSlot(i)).append(' ');
                log("receiver (photon mode): {} | outputs: {}", text(r), out);
                t = 4000;
            }
        } catch (Throwable e) {
            log("FAIL {}", e.toString());
            for (var el : e.getStackTrace()) if (el.getClassName().contains("omnicrox")) log("  at {}", el);
            t = 4000;
        }
        if (t >= 4000) {
            log("end");
            t = -1;
            server.halt(false);
        }
    }

    private static String text(com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine m) {
        List<Component> lines = new ArrayList<>();
        m.addDisplayText(lines);
        StringBuilder sb = new StringBuilder();
        for (Component c : lines) sb.append(c.getString()).append(" / ");
        return sb.toString();
    }

    private static String describe(Object e, ServerLevel level) {
        if (e == null) return "no error recorded";
        String s = e.getClass().getSimpleName();
        try { s += " " + ((com.gregtechceu.gtceu.api.pattern.error.PatternError) e).getErrorInfo().getString(); } catch (Throwable ignored) {}
        try {
            var p = ((com.gregtechceu.gtceu.api.pattern.error.PatternError) e).getPos();
            if (p != null) s += " at " + p + " (" + level.getBlockState(p).getBlock() + ")";
        } catch (Throwable ignored) {}
        return s;
    }

    private static BlockState copyProps(BlockState from, BlockState to) {
        for (var prop : from.getProperties()) if (to.hasProperty(prop)) to = copy(from, to, prop);
        return to;
    }

    private static <T extends Comparable<T>> BlockState copy(BlockState from, BlockState to, net.minecraft.world.level.block.state.properties.Property<T> prop) {
        return to.setValue(prop, from.getValue(prop));
    }

    /** builds the preview shape; {@code noEnergy}: energy hatches become Space Elevator Base Casing (wireless mode) */
    private static BlockPos place(ServerLevel level, MultiblockMachineDefinition def, BlockPos at, boolean noEnergy) {
        BlockInfo[][][] blocks = def.getMatchingShapes().get(0).getBlocks();
        BlockPos controller = null;
        for (int x = 0; x < blocks.length; x++)
            for (int y = 0; y < blocks[x].length; y++)
                for (int z = 0; z < blocks[x][y].length; z++) {
                    BlockInfo info = blocks[x][y][z];
                    if (info == null) continue;
                    BlockState state = info.getBlockState();
                    if (state == null || state.isAir()) continue;
                    String id = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(state.getBlock()).toString();
                    if (noEnergy && (id.contains("energy_input_hatch") || id.contains("laser_target")))
                        state = GTAABlocks.SE_BASE_CASING.get().defaultBlockState();
                    for (String kind : new String[] { "_input_bus", "_output_bus" })
                        if (id.startsWith("gtceu:") && id.endsWith(kind) && id.indexOf('_') == id.length() - kind.length()) {
                            Block up = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getValue(new net.minecraft.resources.ResourceLocation("gtceu:luv" + kind));
                            if (up != null) state = copyProps(state, up.defaultBlockState());
                        }
                    level.setBlock(at.offset(x, y, z), state, Block.UPDATE_ALL);
                    if (state.getBlock() == def.getBlock()) controller = at.offset(x, y, z);
                }
        return controller;
    }
}
