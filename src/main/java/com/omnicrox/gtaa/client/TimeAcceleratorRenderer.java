package com.omnicrox.gtaa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.common.entity.GTAAEntities;
import com.omnicrox.gtaa.common.timebottle.TimeAcceleratorEntity;
import com.omnicrox.gtaa.config.GTAAClientConfig;
import com.omnicrox.gtaa.config.GTAACommonConfig;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * The turning circle on every side of an accelerated block: NH-Utilities' RenderTimeAccelerator (Keriils, GPL-3.0)
 * with its textures, one per speed; same size (0.34), distance (0.51) and turning speed (7.12 degrees a tick).
 */
public class TimeAcceleratorRenderer extends EntityRenderer<TimeAcceleratorEntity> {

    private static final ResourceLocation[] CIRCLES = new ResourceLocation[6], NUMBERS = new ResourceLocation[7];
    private static final float ROTATE_SPEED = 7.12f, RADIUS = 0.34f, OFFSET = 0.51f;

    static {
        for (int i = 0; i < CIRCLES.length; i++) CIRCLES[i] = GTAA.id("textures/entity/time_accelerator/circle_" + i + ".png");
        for (int i = 0; i < NUMBERS.length; i++) NUMBERS[i] = GTAA.id("textures/entity/time_accelerator/number_" + i + ".png");
    }

    public TimeAcceleratorRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public void render(TimeAcceleratorEntity e, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        boolean numbers = GTAAClientConfig.TIME_BOTTLE_NUMBERS.get();
        int i = e.step();
        ResourceLocation texture;
        if (numbers) {
            int n = i + (GTAACommonConfig.TIME_BOTTLE_BOOST.get() ? 1 : 0);
            texture = NUMBERS[n >= NUMBERS.length ? 0 : n];
        } else {
            texture = CIRCLES[i >= CIRCLES.length ? 0 : i];
        }
        float angle = numbers ? 0 : (ROTATE_SPEED * (e.level().getGameTime() + partial)) % 360;
        VertexConsumer vc = buffers.getBuffer(RenderType.entityTranslucentEmissive(texture));
        for (Direction side : Direction.values()) {
            pose.pushPose();
            // the entity sits in the middle of the block: turn to the side, go just outside it, spin in its plane
            pose.mulPose(side.getRotation());
            pose.translate(0, OFFSET, 0);
            pose.mulPose(Axis.YP.rotationDegrees(-angle));
            Matrix4f m = pose.last().pose();
            Matrix3f n = pose.last().normal();
            vertex(vc, m, n, RADIUS, RADIUS, 0, 0);
            vertex(vc, m, n, -RADIUS, RADIUS, 1, 0);
            vertex(vc, m, n, -RADIUS, -RADIUS, 1, 1);
            vertex(vc, m, n, RADIUS, -RADIUS, 0, 1);
            pose.popPose();
        }
    }

    private static void vertex(VertexConsumer vc, Matrix4f m, Matrix3f n, float x, float z, float u, float v) {
        vc.vertex(m, x, 0, z).color(255, 255, 255, 255).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(0xF000F0)
                .normal(n, 0, 1, 0).endVertex();
    }

    @Override
    public ResourceLocation getTextureLocation(TimeAcceleratorEntity e) {
        return CIRCLES[0];
    }

    @Mod.EventBusSubscriber(modid = GTAA.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        @SubscribeEvent
        public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(GTAAEntities.TIME_ACCELERATOR.get(), TimeAcceleratorRenderer::new);
        }

        @SubscribeEvent
        public static void loaders(ModelEvent.RegisterGeometryLoaders event) {
            event.register("cosmic", new CosmicIfAvailableLoader());
        }
    }
}
