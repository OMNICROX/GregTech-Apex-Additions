package com.omnicrox.gtaa.client;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.model.ItemLayerModel;
import net.minecraftforge.client.model.geometry.GeometryLoaderManager;
import net.minecraftforge.client.model.geometry.IGeometryLoader;
import net.minecraftforge.client.model.geometry.IUnbakedGeometry;

/**
 * Model loader {@code gtapexadditions:cosmic}: hands the model to Avaritia's cosmic loader ({@code avaritia:cosmic},
 * the starfield seen through the texture's mask) when that mod is there, and is an ordinary flat item otherwise.
 * The Eternity Bottle uses it, like NH-Utilities' Eternity Vial uses Avaritia's cosmic render.
 */
@SuppressWarnings({ "rawtypes", "unchecked" })
public class CosmicIfAvailableLoader implements IGeometryLoader {

    private static final ResourceLocation AVARITIA = new ResourceLocation("avaritia", "cosmic");

    @Override
    public IUnbakedGeometry read(JsonObject json, JsonDeserializationContext ctx) throws JsonParseException {
        IGeometryLoader<?> cosmic = GeometryLoaderManager.get(AVARITIA);
        if (cosmic != null) {
            try {
                return cosmic.read(json, ctx);
            } catch (RuntimeException e) {
                com.omnicrox.gtaa.GTAA.LOGGER.warn("Avaritia's cosmic model loader failed, using a flat item: {}", e.toString());
            }
        }
        return ItemLayerModel.Loader.INSTANCE.read(json, ctx);
    }
}
