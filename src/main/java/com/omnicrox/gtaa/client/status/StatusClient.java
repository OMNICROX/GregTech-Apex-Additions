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
        // kept for the marker drawn over the GUI (onGui): camera rotation, projection and position of this frame
        VIEW.set(pose.last().pose());
        PROJ.set(event.getProjectionMatrix());
        CAM = cam;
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

    // ---------------------------------------------------------------- quest-style marker

    private static final org.joml.Matrix4f VIEW = new org.joml.Matrix4f(), PROJ = new org.joml.Matrix4f();
    private static Vec3 CAM = Vec3.ZERO;

    /**
     * The machine a beam points at gets a marker on the screen, like a quest marker in other games: drawn over
     * everything (walls don't hide it), with its name and how far away it is. When it is off screen or behind you, the
     * marker sits on the edge of the screen and points the way.
     */
    @SubscribeEvent
    public static void onGui(net.minecraftforge.client.event.RenderGuiEvent.Post event) {
        if (MARKS.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.options.hideGui) return;
        ResourceLocation dim = mc.level.dimension().location();
        net.minecraft.client.gui.GuiGraphics g = event.getGuiGraphics();
        int sw = g.guiWidth(), sh = g.guiHeight();
        float pulse = (float) (0.75 + 0.25 * Math.sin(System.currentTimeMillis() / 180.0));
        for (Mark m : MARKS) {
            if (!m.beam || m.positions.isEmpty() || !m.dim.equals(dim)) continue;
            BlockPos p = m.positions.get(0);
            Vec3 target = Vec3.atCenterOf(p);
            double dist = mc.player.getEyePosition().distanceTo(target);
            org.joml.Vector4f v = new org.joml.Vector4f((float) (target.x - CAM.x), (float) (target.y - CAM.y), (float) (target.z - CAM.z), 1f);
            VIEW.transform(v);
            // view space: x right, y up, the camera looks along -z
            float vx = v.x, vy = v.y;
            boolean behind = v.z >= -0.05f;
            PROJ.transform(v);
            float x = 0, y = 0;
            if (!behind) {
                x = (v.x / v.w * 0.5f + 0.5f) * sw;
                y = (1f - (v.y / v.w * 0.5f + 0.5f)) * sh;
            }
            int margin = 18, bottom = 52; // keep clear of the hotbar
            boolean onScreen = !behind && x >= margin && x <= sw - margin && y >= margin && y <= sh - bottom;
            int rgb = m.color & 0xFFFFFF;
            int alpha = (int) (255 * pulse);
            String name = mc.level.isLoaded(p) ? mc.level.getBlockState(p).getBlock().getName().getString() : "Machine";
            String far = dist < 1000 ? String.format("%.0f m", dist) : String.format("%.1f km", dist / 1000);
            var font = mc.font;
            if (onScreen) {
                // diamond over the machine, name and distance under it
                diamond(g, (int) x, (int) y, 5, (alpha << 24) | rgb);
                label(g, font, name, (int) x, (int) y + 9, 0xFFFFFF);
                label(g, font, far, (int) x, (int) y + 19, rgb);
            } else {
                // pin to the screen edge, pointing the way
                // the way to turn = the view-space direction (right/up), whether the machine is in front or behind
                float cx = sw / 2f, cy = (sh - bottom + margin) / 2f, dx = vx, dy = -vy;
                if (Math.abs(dx) < 0.001f && Math.abs(dy) < 0.001f) dy = 1;
                float k = Math.min((sw / 2f - margin) / Math.max(0.001f, Math.abs(dx)), ((sh - bottom - margin) / 2f) / Math.max(0.001f, Math.abs(dy)));
                float ex = cx + dx * k, ey = cy + dy * k;
                g.pose().pushPose();
                g.pose().translate(ex, ey, 0);
                g.pose().mulPose(com.mojang.math.Axis.ZP.rotation((float) Math.atan2(dy, dx)));
                arrow(g, (alpha << 24) | rgb);
                g.pose().popPose();
                int ly = (int) (ey + (dy > 0 ? -22 : 10));
                int lx = (int) Math.max(40, Math.min(sw - 40, ex));
                label(g, font, name, lx, ly, 0xFFFFFF);
                label(g, font, far, lx, ly + 10, rgb);
            }
        }
    }

    private static void diamond(net.minecraft.client.gui.GuiGraphics g, int x, int y, int r, int argb) {
        for (int i = -r; i <= r; i++) {
            int w = r - Math.abs(i);
            g.fill(x - w - 1, y + i, x + w + 2, y + i + 1, 0xC0000000);
        }
        for (int i = -r + 1; i <= r - 1; i++) {
            int w = r - 1 - Math.abs(i);
            g.fill(x - w, y + i, x + w + 1, y + i + 1, argb);
        }
    }

    /** a small arrow pointing along +x (the caller turns it) */
    private static void arrow(net.minecraft.client.gui.GuiGraphics g, int argb) {
        for (int i = 0; i <= 6; i++) {
            int h = 6 - i;
            g.fill(i - 4, -h - 1, i - 3, h + 2, 0xC0000000);
            g.fill(i - 4, -h, i - 3, h + 1, argb);
        }
    }

    private static void label(net.minecraft.client.gui.GuiGraphics g, net.minecraft.client.gui.Font font, String text, int cx, int y, int rgb) {
        int w = font.width(text);
        g.fill(cx - w / 2 - 2, y - 1, cx + w / 2 + 2, y + 9, 0x90000000);
        g.drawString(font, text, cx - w / 2, y, rgb, false);
    }
}
