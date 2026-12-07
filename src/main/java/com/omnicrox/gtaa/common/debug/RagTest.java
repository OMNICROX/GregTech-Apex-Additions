package com.omnicrox.gtaa.common.debug;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableItemStackHandler;
import com.lowdragmc.lowdraglib.utils.BlockInfo;
import com.omnicrox.apexlib.compat.ApexWireless;
import com.omnicrox.apexlib.multiblock.ApexHatches;
import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.common.data.GTAAGTNHMachines;
import com.omnicrox.gtaa.common.data.GTAAItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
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
 * GTAA_RAGTEST=1 on the dev server: builds the Real Annihilation Generator from its preview shape, feeds it Antimatter
 * Fuel Rods and Twist Antimatter, and logs the EU it sends to the wireless network, then stops.
 */
@Mod.EventBusSubscriber(modid = GTAA.MOD_ID)
public final class RagTest {

    private RagTest() {}

    private static int t = -1;
    private static final UUID OWNER = UUID.fromString("00000000-0000-0000-0000-00000000a9a9");
    private static BlockPos pos;

    @SubscribeEvent
    public static void onStarted(ServerStartedEvent event) {
        if (System.getenv("GTAA_RAGTEST") != null) t = 0;
    }

    private static void log(String s, Object... args) {
        GTAA.LOGGER.info("[ragtest] " + s, args);
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent event) {
        if (t < 0 || event.phase != TickEvent.Phase.END) return;
        t++;
        var server = event.getServer();
        ServerLevel level = server.overworld();
        try {
            if (t == 20) {
                for (int cx = 7000 / 16 - 1; cx <= 7000 / 16 + 6; cx++) for (int cz = -2; cz <= 6; cz++) level.setChunkForced(cx, cz, true);
            } else if (t == 60) {
                pos = place(level, new BlockPos(7000, 80, 0));
                MetaMachine m = MetaMachine.getMachine(level, pos);
                if (m != null) m.setOwnerUUID(OWNER);
                log("placed at {}", pos);
            } else if (t == 200) {
                var m = (WorkableElectricMultiblockMachine) MetaMachine.getMachine(level, pos);
                log("formed={} wireless={}", m.isFormed(), ApexWireless.isAvailable());
                if (!m.isFormed()) { t = 4000; return; }
                var in = ApexHatches.itemHandlers(m, IO.IN);
                log("input buses={} output buses={}", in.size(), ApexHatches.itemHandlers(m, IO.OUT).size());
                NotifiableItemStackHandler bus = in.stream().max(java.util.Comparator.comparingInt(NotifiableItemStackHandler::getSlots)).get();
                bus.setStackInSlot(0, new ItemStack(GTAAItems.ANTIMATTER_FUEL_ROD.get(), 2));
                bus.setStackInSlot(1, new ItemStack(GTAAItems.ANTIMATTER.get(), 3));
                log("wireless before: {}", ApexWireless.storedText(OWNER));
            } else if (t == 420) {
                var m = (WorkableElectricMultiblockMachine) MetaMachine.getMachine(level, pos);
                List<Component> lines = new ArrayList<>();
                m.addDisplayText(lines);
                StringBuilder sb = new StringBuilder();
                for (Component c : lines) sb.append(c.getString()).append(" / ");
                log("display: {}", sb);
                log("wireless after: {}", ApexWireless.storedText(OWNER));
                StringBuilder left = new StringBuilder();
                for (var b : ApexHatches.itemHandlers(m, IO.IN)) for (int i = 0; i < b.getSlots(); i++)
                    if (!b.getStackInSlot(i).isEmpty()) left.append(b.getStackInSlot(i)).append(' ');
                StringBuilder out = new StringBuilder();
                for (var b : ApexHatches.itemHandlers(m, IO.OUT)) for (int i = 0; i < b.getSlots(); i++)
                    if (!b.getStackInSlot(i).isEmpty()) out.append(b.getStackInSlot(i)).append(' ');
                log("left in buses: [{}] outputs: [{}]", left, out);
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

    private static BlockPos place(ServerLevel level, BlockPos at) {
        var def = GTAAGTNHMachines.REAL_ANNIHILATION_GENERATOR;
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
                    for (String kind : new String[] { "_input_bus", "_output_bus" })
                        if (id.startsWith("gtceu:") && id.endsWith(kind) && id.indexOf('_') == id.length() - kind.length()) {
                            Block up = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getValue(new net.minecraft.resources.ResourceLocation("gtceu:luv" + kind));
                            if (up != null) {
                                BlockState n = up.defaultBlockState();
                                for (var prop : state.getProperties()) if (n.hasProperty(prop)) n = copy(state, n, prop);
                                state = n;
                            }
                        }
                    level.setBlock(at.offset(x, y, z), state, Block.UPDATE_ALL);
                    if (state.getBlock() == def.getBlock()) controller = at.offset(x, y, z);
                }
        return controller;
    }

    private static <T extends Comparable<T>> BlockState copy(BlockState from, BlockState to, net.minecraft.world.level.block.state.properties.Property<T> prop) {
        return to.setValue(prop, from.getValue(prop));
    }
}
