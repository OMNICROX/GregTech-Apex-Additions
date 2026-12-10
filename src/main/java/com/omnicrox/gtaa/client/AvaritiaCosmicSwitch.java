package com.omnicrox.gtaa.client;

import com.mojang.blaze3d.vertex.PoseStack;
import committee.nova.mods.avaritia.api.client.model.PerspectiveModel;
import committee.nova.mods.avaritia.api.client.model.PerspectiveModelState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.ItemModelShaper;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.model.BakedModelWrapper;

/**
 * Only loaded with Re-Avaritia installed. Avaritia draws its cosmic items itself (its ItemRenderer mixin takes any
 * {@link PerspectiveModel}); this one hands GUI drawing to the cosmic model and draws the plain texture (stars
 * painted in) everywhere else, where the cosmic layer came out as a dark blank in the hand and on the ground.
 */
final class AvaritiaCosmicSwitch extends BakedModelWrapper<BakedModel> implements PerspectiveModel {

    private final PerspectiveModel cosmic;
    private final BakedModel flat;

    private AvaritiaCosmicSwitch(PerspectiveModel cosmic, BakedModel flat) {
        super(cosmic);
        this.cosmic = cosmic;
        this.flat = flat;
    }

    static BakedModel wrap(BakedModel cosmic, BakedModel flat) {
        return cosmic instanceof PerspectiveModel p ? new AvaritiaCosmicSwitch(p, flat) : cosmic;
    }

    @Override
    public PerspectiveModelState getModelState() {
        return cosmic.getModelState();
    }

    @Override
    public BakedModel applyTransform(ItemDisplayContext context, PoseStack pose, boolean leftHand) {
        if (context == ItemDisplayContext.GUI) {
            cosmic.applyTransform(context, pose, leftHand);
        } else {
            flat.applyTransform(context, pose, leftHand);
        }
        return this;
    }

    @Override
    public void renderItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers,
            int light, int overlay, ItemModelShaper shaper, TextureManager textures) {
        if (context == ItemDisplayContext.GUI) {
            cosmic.renderItem(stack, context, pose, buffers, light, overlay, shaper, textures);
            return;
        }
        ItemRenderer renderer = Minecraft.getInstance().getItemRenderer();
        for (RenderType type : flat.getRenderTypes(stack, true)) {
            renderer.renderModelLists(flat, stack, light, overlay, pose,
                    ItemRenderer.getFoilBufferDirect(buffers, type, true, stack.hasFoil()));
        }
    }

    /** Avaritia's overrides remember the holder and hand back the cosmic model: keep this switch in front of it */
    @Override
    public ItemOverrides getOverrides() {
        ItemOverrides inner = cosmic.getOverrides();
        return new ItemOverrides() {
            @Override
            public BakedModel resolve(BakedModel model, ItemStack stack, ClientLevel level, LivingEntity entity, int seed) {
                BakedModel resolved = inner.resolve(cosmic, stack, level, entity, seed);
                if (resolved == null || resolved == cosmic) {
                    return AvaritiaCosmicSwitch.this;
                }
                return resolved instanceof AvaritiaCosmicSwitch ? resolved : wrap(resolved, flat);
            }
        };
    }

    @Override
    public boolean isCustomRenderer() {
        return false;
    }
}
