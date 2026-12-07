package com.omnicrox.gtaa.client;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.omnicrox.gtaa.GTAA;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Hatches on a formed multi take the controller's casing texture when they're drawn, but the hatch is often redrawn
 * before the client has heard that its controller formed (or before the controller's chunk has loaded), and nothing
 * redraws it afterwards, so it keeps its own hull colour until F3+A. This watches every multi controller near the
 * player and, whenever one forms, unforms or comes into view, redraws its hatches (again a second later, in case the
 * sync was late). Works for every GregTech multi, not just ours.
 */
@Mod.EventBusSubscriber(modid = GTAA.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class FormedPartRefresh {

    private FormedPartRefresh() {}

    private static final int SCAN_EVERY = 10, FIND_EVERY = 40, PART_CHUNK_RADIUS = 3, MAX_SCAN_RADIUS = 10;
    /** the multiblock controllers found by the last walk over the loaded chunks */
    private static final List<BlockPos> CONTROLLERS = new ArrayList<>();
    private static final Map<BlockPos, Boolean> FORMED = new HashMap<>();
    /** controller -> tick to redraw its hatches again */
    private static final Map<BlockPos, Long> AGAIN = new HashMap<>();
    private static ClientLevel lastLevel;
    private static long ticks;

    @SubscribeEvent
    public static void clientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || mc.player == null) {
            FORMED.clear();
            AGAIN.clear();
            CONTROLLERS.clear();
            lastLevel = null;
            return;
        }
        if (level != lastLevel) {
            FORMED.clear();
            AGAIN.clear();
            CONTROLLERS.clear();
            lastLevel = level;
        }
        ticks++;
        if (!AGAIN.isEmpty()) {
            List<BlockPos> due = new ArrayList<>();
            AGAIN.forEach((p, t) -> { if (t <= ticks) due.add(p); });
            for (BlockPos p : due) {
                AGAIN.remove(p);
                redrawParts(level, p);
            }
        }
        if (ticks % SCAN_EVERY != 0) return;

        // Walking every block entity of every loaded chunk is the expensive part (a big base has tens of thousands),
        // and controllers appear rarely: look for them every 2 s, and in between only ask the known ones.
        if (ticks % FIND_EVERY == 0 || CONTROLLERS.isEmpty() && ticks % (SCAN_EVERY * 2) == 0) {
            CONTROLLERS.clear();
            int r = Math.min(MAX_SCAN_RADIUS, mc.options.getEffectiveRenderDistance());
            ChunkPos center = mc.player.chunkPosition();
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    LevelChunk c = level.getChunkSource().getChunk(center.x + dx, center.z + dz, false);
                    if (c == null) continue;
                    for (BlockEntity be : c.getBlockEntities().values())
                        if (be instanceof IMachineBlockEntity mbe && mbe.getMetaMachine() instanceof IMultiController)
                            CONTROLLERS.add(be.getBlockPos().immutable());
                }
            }
        }
        Set<BlockPos> seen = new HashSet<>();
        for (BlockPos p : CONTROLLERS) {
            if (!level.isLoaded(p)) continue;
            BlockEntity be = level.getBlockEntity(p);
            if (!(be instanceof IMachineBlockEntity mbe) || !(mbe.getMetaMachine() instanceof IMultiController ctrl)) continue;
            seen.add(p);
            boolean formed = ctrl.isFormed();
            Boolean before = FORMED.put(p, formed);
            if (before == null ? formed : before != formed) {
                redrawParts(level, p);
                AGAIN.put(p, ticks + 20);
            }
        }
        FORMED.keySet().retainAll(seen);
    }

    private static void redrawParts(ClientLevel level, BlockPos controller) {
        Minecraft mc = Minecraft.getInstance();
        ChunkPos cp = new ChunkPos(controller);
        for (int dx = -PART_CHUNK_RADIUS; dx <= PART_CHUNK_RADIUS; dx++) {
            for (int dz = -PART_CHUNK_RADIUS; dz <= PART_CHUNK_RADIUS; dz++) {
                LevelChunk c = level.getChunkSource().getChunk(cp.x + dx, cp.z + dz, false);
                if (c == null) continue;
                for (BlockEntity be : c.getBlockEntities().values()) {
                    if (!(be instanceof IMachineBlockEntity mbe) || !(mbe.getMetaMachine() instanceof IMultiPart part))
                        continue;
                    boolean belongs = part.getControllers().isEmpty();
                    for (IMultiController ctrl : part.getControllers())
                        if (ctrl.self().getPos().equals(controller)) belongs = true;
                    if (!belongs) continue;
                    BlockPos p = be.getBlockPos();
                    mc.levelRenderer.setBlocksDirty(p.getX(), p.getY(), p.getZ(), p.getX(), p.getY(), p.getZ());
                }
            }
        }
    }
}
