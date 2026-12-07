package com.omnicrox.gtaa.common.debug;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableItemStackHandler;
import com.lowdragmc.lowdraglib.utils.BlockInfo;
import com.omnicrox.apexlib.multiblock.ApexHatches;
import com.omnicrox.gtaa.GTAA;
import net.minecraft.core.BlockPos;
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

/** GTAA_GTNLTEST=1 on the dev server: builds every GTNL wireless machine from its preview, checks it forms, runs one wiremill recipe. */
@Mod.EventBusSubscriber(modid = GTAA.MOD_ID)
public final class GtnlTest {

    private GtnlTest() {}

    private static int t = -1;
    private static final List<MultiblockMachineDefinition> DEFS = new ArrayList<>();
    private static final List<BlockPos> POS = new ArrayList<>();

    @SubscribeEvent
    public static void onStarted(ServerStartedEvent event) {
        if (System.getenv("GTAA_GTNLTEST") != null) t = 0;
    }

    private static void log(String s, Object... args) {
        GTAA.LOGGER.info("[gtnltest] " + s, args);
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent event) {
        if (t < 0 || event.phase != TickEvent.Phase.END) return;
        t++;
        MinecraftServer server = event.getServer();
        ServerLevel level = server.overworld();
        try {
            if (t == 20) {
                for (var f : com.omnicrox.gtaa.common.data.GTAAGTNLWirelessMachines.class.getFields())
                    if (f.get(null) instanceof MultiblockMachineDefinition m) DEFS.add(m);
                for (int i = 0; i < DEFS.size(); i++)
                    for (int cx = -1; cx <= 5; cx++) for (int cz = -1; cz <= 4; cz++) level.setChunkForced((8000 + 96 * i) / 16 + cx, cz, true);
            } else if (t == 60) {
                for (int i = 0; i < DEFS.size(); i++) POS.add(place(level, DEFS.get(i), new BlockPos(8000 + 96 * i, 80, 0)));
            } else if (t == 300) {
                int ok = 0;
                for (int i = 0; i < DEFS.size(); i++) {
                    var m = MetaMachine.getMachine(level, POS.get(i));
                    if (m instanceof WorkableElectricMultiblockMachine w && w.isFormed()) { ok++; continue; }
                    String err = "no controller";
                    if (m instanceof WorkableElectricMultiblockMachine w) {
                        var e = w.getMultiblockState().error;
                        err = e == null ? "no error" : e.getClass().getSimpleName();
                        try { err += " " + e.getErrorInfo().getString(); } catch (Throwable ignored) {}
                    }
                    log("NOT FORMED {}: {}", DEFS.get(i).getId(), err);
                }
                log("formed {}/{}", ok, DEFS.size());
                var w = (WorkableElectricMultiblockMachine) MetaMachine.getMachine(level, POS.get(0));
                NotifiableItemStackHandler bus = ApexHatches.itemHandlers(w, IO.IN).stream()
                        .max(java.util.Comparator.comparingInt(NotifiableItemStackHandler::getSlots)).get();
                var rec = server.getRecipeManager().getAllRecipesFor(com.gregtechceu.gtceu.common.data.GTRecipeTypes.WIREMILL_RECIPES).stream()
                        .filter(r -> r.getInputEUt().getTotalEU() > 0).findFirst().orElse(null);
                int slot = 0;
                if (rec != null) {
                    for (var c : rec.getInputContents(com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability.CAP)) {
                        var ing = com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability.CAP.of(c.content);
                        var items = ing.getItems();
                        if (items.length == 0) continue;
                        bus.setStackInSlot(slot++, items[0].copyWithCount(Math.max(1, Math.min(64, items[0].getCount() * 64))));
                    }
                    log("test recipe {} inputs put: {}", rec.getId(), slot);
                }
            } else if (t > 300 && t < 600) {
                var w = (WorkableElectricMultiblockMachine) MetaMachine.getMachine(level, POS.get(0));
                if (w.getEnergyContainer() != null) w.getEnergyContainer().changeEnergy(w.getEnergyContainer().getEnergyCapacity());
                if (t == 599) {
                    StringBuilder out = new StringBuilder();
                    for (var b : ApexHatches.itemHandlers(w, IO.OUT)) for (int i = 0; i < b.getSlots(); i++)
                        if (!b.getStackInSlot(i).isEmpty()) out.append(b.getStackInSlot(i)).append(' ');
                    List<net.minecraft.network.chat.Component> lines = new ArrayList<>();
                    w.addDisplayText(lines);
                    StringBuilder sb = new StringBuilder();
                    for (var c : lines) sb.append(c.getString()).append(" / ");
                    log("{} outputs: {} | {}", DEFS.get(0).getId(), out, sb);
                    t = 4000;
                }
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

    private static BlockState copyProps(BlockState from, BlockState to) {
        for (var prop : from.getProperties()) if (to.hasProperty(prop)) to = copy(from, to, prop);
        return to;
    }

    private static <T extends Comparable<T>> BlockState copy(BlockState from, BlockState to, net.minecraft.world.level.block.state.properties.Property<T> prop) {
        return to.setValue(prop, from.getValue(prop));
    }

    private static BlockPos place(ServerLevel level, MultiblockMachineDefinition def, BlockPos at) {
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
                                        for (String kind : new String[] { "_input_bus", "_output_bus", "_input_hatch", "_output_hatch", "_energy_input_hatch" })
                        if (id.startsWith("gtceu:") && id.endsWith(kind) && id.indexOf('_') == id.length() - kind.length() && !id.startsWith("gtceu:luv")) {
                            Block up = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getValue(new net.minecraft.resources.ResourceLocation("gtceu:luv" + kind));
                            if (up != null) state = copyProps(state, up.defaultBlockState());
                        }
                    level.setBlock(at.offset(x, y, z), state, Block.UPDATE_ALL);
                    if (state.getBlock() == def.getBlock()) controller = at.offset(x, y, z);
                }
        return controller;
    }
}
