package com.omnicrox.gtaa.client.status;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.omnicrox.gtaa.common.status.MachineStatus;
import com.omnicrox.gtaa.common.status.StatusPackets;
import com.omnicrox.gtaa.config.GTAAClientConfig;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Client end of the status packets: alert toasts, the overview screen, highlighted blocks in the world. */
@OnlyIn(Dist.CLIENT)
public final class StatusClient {

    private StatusClient() {}

    private static boolean registered;

    public static void init() {
        if (registered) return;
        registered = true;
        MinecraftForge.EVENT_BUS.register(StatusClient.class);
    }

    // ---------------------------------------------------------------- alerts

    public static void alert(MachineStatus status) {
        try {
            if (!GTAAClientConfig.ALERTS.get()) return;
        } catch (Throwable ignored) {}
        Minecraft mc = Minecraft.getInstance();
        mc.getToasts().addToast(new MachineAlertToast(status));
        boolean sound = true;
        try {
            sound = GTAAClientConfig.ALERT_SOUND.get();
        } catch (Throwable ignored) {}
        if (sound && mc.player != null) mc.player.playSound(SoundEvents.NOTE_BLOCK_BELL.value(), 0.6f, 0.7f);
    }

    // ---------------------------------------------------------------- overview

    public static void overview(StatusPackets.Overview data) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof MachineOverviewScreen s) s.update(data);
        else if (data.open()) mc.setScreen(new MachineOverviewScreen(data));
    }

    // ---------------------------------------------------------------- highlights

    private record Mark(ResourceLocation dim, List<BlockPos> positions, int color, long until, boolean beam) {}

    private static final List<Mark> MARKS = new CopyOnWriteArrayList<>();

    public static void highlight(StatusPackets.Highlight h) {
        init();
        if (h.positions().isEmpty()) {
            MARKS.clear();
            return;
        }
        long until = System.currentTimeMillis() + h.seconds() * 1000L;
        MARKS.add(new Mark(h.dimension(), new ArrayList<>(h.positions()), h.color(), until, h.beam()));
        while (MARKS.size() > 8) MARKS.remove(0);
    }

    public static void clearHighlights() {
        MARKS.clear();
    }

    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS || MARKS.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        long now = System.currentTimeMillis();
        MARKS.removeIf(m -> m.until < now);
        ResourceLocation dim = mc.level.dimension().location();
        PoseStack pose = event.getPoseStack();
        Vec3 cam = event.getCamera().getPosition();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        VertexConsumer lines = buffers.getBuffer(SeeThroughLines.LINES);
        float pulse = (float) (0.65 + 0.35 * Math.sin(now / 180.0));
        pose.pushPose();
        pose.translate(-cam.x, -cam.y, -cam.z);
        for (Mark m : MARKS) {
            if (!m.dim.equals(dim)) continue;
            float r = ((m.color >> 16) & 255) / 255f, gr = ((m.color >> 8) & 255) / 255f, b = (m.color & 255) / 255f;
            int drawn = 0;
            for (BlockPos p : m.positions) {
                if (drawn++ > 2048) break;
                if (p.distToCenterSqr(cam) > 128 * 128) continue;
                AABB box = new AABB(p).inflate(0.004);
                LevelRenderer.renderLineBox(pose, lines, box, r, gr, b, pulse);
            }
            if (m.beam && !m.positions.isEmpty()) {
                BlockPos p = m.positions.get(0);
                // a thin column of light rising from the block, visible from far away
                AABB col = new AABB(p.getX() + 0.42, p.getY() + 1, p.getZ() + 0.42, p.getX() + 0.58, p.getY() + 48, p.getZ() + 0.58);
                LevelRenderer.renderLineBox(pose, lines, col, r, gr, b, pulse);
                AABB col2 = col.inflate(0.1, 0, 0.1);
                LevelRenderer.renderLineBox(pose, lines, col2, r, gr, b, pulse * 0.5f);
            }
        }
        pose.popPose();
        buffers.endBatch(SeeThroughLines.LINES);
    }
}
