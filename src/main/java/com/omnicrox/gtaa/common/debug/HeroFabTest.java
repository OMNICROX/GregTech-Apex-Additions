package com.omnicrox.gtaa.common.debug;

import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableItemStackHandler;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.lowdragmc.lowdraglib.utils.BlockInfo;
import com.omnicrox.apexlib.multiblock.ApexHatches;
import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.common.data.GTAAHeroFabricator;
import com.omnicrox.gtaa.common.machine.multiblock.HeroFabricatorMachine;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

/**
 * GTAA_HEROTEST=1 on the dev server: builds the five Hero Tower tiers from their preview shapes, checks each forms at
 * its tier, makes a tier 2 suit in the tier 2 tower and tries a tier 2 suit in the tier 1 tower (must be refused).
 */
@Mod.EventBusSubscriber(modid = GTAA.MOD_ID)
public final class HeroFabTest {

    private HeroFabTest() {}

    private static int t = -1;
    private static final BlockPos[] POS = new BlockPos[6];

    @SubscribeEvent
    public static void onStarted(ServerStartedEvent event) {
        if (System.getenv("GTAA_HEROTEST") != null) t = 0;
    }

    private static void log(String s, Object... args) {
        GTAA.LOGGER.info("[herotest] " + s, args);
    }

    private static HeroFabricatorMachine m(ServerLevel level, int tier) {
        return (HeroFabricatorMachine) MetaMachine.getMachine(level, POS[tier]);
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent event) {
        if (t < 0 || event.phase != TickEvent.Phase.END) return;
        t++;
        MinecraftServer server = event.getServer();
        ServerLevel level = server.overworld();
        try {
            if (t == 20) {
                for (int cx = 9000 / 16 - 2; cx <= (9000 + 5 * 50) / 16 + 2; cx++) for (int cz = -4; cz <= 4; cz++) level.setChunkForced(cx, cz, true);
            } else if (t == 60) {
                var shapes = GTAAHeroFabricator.HERO_FABRICATOR.getMatchingShapes();
                log("preview shapes: {}", shapes.size());
                for (int i = 0; i < shapes.size() && i < 5; i++) POS[i + 1] = place(level, shapes.get(i).getBlocks(), new BlockPos(9000 + i * 50, 70, -20));
            } else if (t == 200) {
                for (int i = 1; i <= 5; i++) {
                    var mm = m(level, i);
                    String err = "";
                    if (!mm.isFormed()) {
                        var e = mm.getMultiblockState().error;
                        err = e == null ? "no error" : e.getClass().getSimpleName();
                        try { err += " " + e.getErrorInfo().getString(); } catch (Throwable ignored) {}
                    }
                    log("shape {}: formed={} tier={} {}", i, mm.isFormed(), mm.tier(), err);
                }
                feed(server, level, 2, "powerborne/captain_america_suit");
                feed(server, level, 1, "powerborne/spiderman_suit");
            } else if (t > 200 && t < 1100) {
                for (int i = 1; i <= 2; i++) {
                    var mm = m(level, i);
                    if (mm.getEnergyContainer() != null) mm.getEnergyContainer().changeEnergy(mm.getEnergyContainer().getEnergyCapacity());
                }
                if (t == 1099) {
                    for (int i = 1; i <= 2; i++) {
                        var mm = m(level, i);
                        StringBuilder out = new StringBuilder();
                        for (var b : ApexHatches.itemHandlers(mm, IO.OUT)) for (int s = 0; s < b.getSlots(); s++)
                            if (!b.getStackInSlot(s).isEmpty()) out.append(b.getStackInSlot(s)).append(' ');
                        List<Component> lines = new ArrayList<>();
                        mm.addDisplayText(lines);
                        StringBuilder sb = new StringBuilder();
                        for (var c : lines) sb.append(c.getString()).append(" / ");
                        log("tower {} outputs: [{}] status={} | {}", i, out, mm.getRecipeLogic().getStatus(), sb);
                    }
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

    private static void feed(MinecraftServer server, ServerLevel level, int tower, String recipePath) {
        var mm = m(level, tower);
        var r = server.getRecipeManager().byKey(GTAA.id("hero_fabrication/" + recipePath)).orElse(null);
        if (!(r instanceof GTRecipe rec)) {
            log("recipe {} not found", recipePath);
            return;
        }
        NotifiableItemStackHandler bus = ApexHatches.itemHandlers(mm, IO.IN).stream()
                .max(java.util.Comparator.comparingInt(NotifiableItemStackHandler::getSlots)).get();
        int slot = 0;
        for (var c : rec.getInputContents(ItemRecipeCapability.CAP)) {
            var items = ItemRecipeCapability.CAP.of(c.content).getItems();
            if (items.length == 0) continue;
            bus.setStackInSlot(slot++, items[0].copy());
        }
        for (var c : rec.getInputContents(FluidRecipeCapability.CAP)) {
            var st = FluidRecipeCapability.CAP.of(c.content).getStacks();
            if (st.length == 0) continue;
            for (var tank : ApexHatches.fluidTanks(mm, IO.IN)) {
                if (tank.fillInternal(st[0].copy(), IFluidHandler.FluidAction.EXECUTE) > 0) break;
            }
        }
        log("tower {}: fed {} ({} item stacks, needs tier {})", tower, recipePath, slot, rec.data.getInt(HeroFabricatorMachine.TIER));
    }

    private static BlockState copyProps(BlockState from, BlockState to) {
        for (var prop : from.getProperties()) if (to.hasProperty(prop)) to = copy(from, to, prop);
        return to;
    }

    private static <T extends Comparable<T>> BlockState copy(BlockState from, BlockState to, net.minecraft.world.level.block.state.properties.Property<T> prop) {
        return to.setValue(prop, from.getValue(prop));
    }

    private static BlockPos place(ServerLevel level, BlockInfo[][][] blocks, BlockPos at) {
        BlockPos controller = null;
        for (int x = 0; x < blocks.length; x++)
            for (int y = 0; y < blocks[x].length; y++)
                for (int z = 0; z < blocks[x][y].length; z++) {
                    BlockInfo info = blocks[x][y][z];
                    if (info == null) continue;
                    BlockState state = info.getBlockState();
                    if (state == null || state.isAir()) continue;
                    String id = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(state.getBlock()).toString();
                    String up = null;
                    if (id.startsWith("gtceu:") && id.endsWith("_energy_input_hatch")) up = "gtceu:uev_energy_input_hatch";
                    for (String kind : new String[] { "_input_bus", "_output_bus", "_input_hatch" })
                        if (id.startsWith("gtceu:") && id.endsWith(kind) && !id.contains("energy")) up = "gtceu:luv" + kind;
                    if (up != null) {
                        Block b = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getValue(new ResourceLocation(up));
                        if (b != null) state = copyProps(state, b.defaultBlockState());
                    }
                    level.setBlock(at.offset(x, y, z), state, Block.UPDATE_ALL);
                    if (state.getBlock() == GTAAHeroFabricator.HERO_FABRICATOR.getBlock()) controller = at.offset(x, y, z);
                }
        return controller;
    }
}
