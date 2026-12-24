package com.omnicrox.gtaa.client;

import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.common.entity.GTAAEntities;
import com.omnicrox.gtaa.common.entity.InfectedZealotEntity;
import net.minecraft.client.model.BlazeModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.IronGolemRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** GT++'s two mobs: the iron golem's and the blaze's models (as in GT++) with GT++'s textures. */
@Mod.EventBusSubscriber(modid = GTAA.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class MobRenderers {

    private MobRenderers() {}

    private static final ResourceLocation CONSTRUCT = GTAA.id("textures/entity/staballoy_construct.png");
    private static final ResourceLocation ZEALOT = GTAA.id("textures/entity/infected_zealot.png");

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(GTAAEntities.STABALLOY_CONSTRUCT.get(), ctx -> new IronGolemRenderer(ctx) {
            @Override
            public ResourceLocation getTextureLocation(IronGolem golem) {
                return CONSTRUCT;
            }
        });
        event.registerEntityRenderer(GTAAEntities.INFECTED_ZEALOT.get(), Zealot::new);
    }

    private static final class Zealot extends MobRenderer<InfectedZealotEntity, BlazeModel<InfectedZealotEntity>> {

        Zealot(EntityRendererProvider.Context ctx) {
            super(ctx, new BlazeModel<>(ctx.bakeLayer(ModelLayers.BLAZE)), 0.5f);
        }

        @Override
        protected int getBlockLightLevel(InfectedZealotEntity zealot, BlockPos pos) {
            return 15;
        }

        @Override
        public ResourceLocation getTextureLocation(InfectedZealotEntity zealot) {
            return ZEALOT;
        }
    }
}
