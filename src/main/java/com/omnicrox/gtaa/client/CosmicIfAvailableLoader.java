package com.omnicrox.gtaa.client;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.util.function.Function;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.model.ItemLayerModel;
import net.minecraftforge.client.model.geometry.GeometryLoaderManager;
import net.minecraftforge.client.model.geometry.IGeometryBakingContext;
import net.minecraftforge.client.model.geometry.IGeometryLoader;
import net.minecraftforge.client.model.geometry.IUnbakedGeometry;

/**
 * Model loader {@code gtapexadditions:cosmic}: hands the model to Avaritia's cosmic loader ({@code avaritia:cosmic},
 * the starfield seen through the texture's mask) when that mod is there, and is an ordinary flat item otherwise.
 * The Eternity Bottle uses it, like NH-Utilities' Eternity Vial uses Avaritia's cosmic render.
 * <p>
 * The cosmic look is only used in inventories and the hotbar. In the hand, on the ground, in item frames and on
 * armour stands Avaritia's layer drew a dark blank over the bottle (worst with a shader pack), so there the plain
 * texture is drawn, which has the stars painted in.
 */
@SuppressWarnings({ "rawtypes", "unchecked" })
public class CosmicIfAvailableLoader implements IGeometryLoader {

    private static final ResourceLocation AVARITIA = new ResourceLocation("avaritia", "cosmic");

    @Override
    public IUnbakedGeometry read(JsonObject json, JsonDeserializationContext ctx) throws JsonParseException {
        IUnbakedGeometry plain = ItemLayerModel.Loader.INSTANCE.read(json, ctx);
        IGeometryLoader<?> cosmic = GeometryLoaderManager.get(AVARITIA);
        if (cosmic != null) {
            try {
                return new GuiOnly(cosmic.read(json, ctx), plain);
            } catch (RuntimeException e) {
                com.omnicrox.gtaa.GTAA.LOGGER.warn("Avaritia's cosmic model loader failed, using a flat item: {}", e.toString());
            }
        }
        return plain;
    }

    /** cosmic model in GUIs, plain flat item everywhere else */
    private record GuiOnly(IUnbakedGeometry cosmic, IUnbakedGeometry plain) implements IUnbakedGeometry<GuiOnly> {

        @Override
        public BakedModel bake(IGeometryBakingContext context, ModelBaker baker, Function<Material, TextureAtlasSprite> sprites,
                ModelState state, ItemOverrides overrides, ResourceLocation location) {
            BakedModel flat = plain.bake(context, baker, sprites, state, overrides, location);
            BakedModel star;
            try {
                star = cosmic.bake(context, baker, sprites, state, overrides, location);
            } catch (RuntimeException e) {
                com.omnicrox.gtaa.GTAA.LOGGER.warn("Avaritia's cosmic model failed to bake, using a flat item: {}", e.toString());
                return flat;
            }
            return AvaritiaCosmicSwitch.wrap(star, flat);
        }

        @Override
        public void resolveParents(Function<ResourceLocation, UnbakedModel> getter, IGeometryBakingContext context) {
            cosmic.resolveParents(getter, context);
            plain.resolveParents(getter, context);
        }
    }
}
