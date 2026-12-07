package com.omnicrox.gtaa.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.omnicrox.gtaa.GTAA;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

/** GTAA's key bindings (Controls, category "GregTech Apex Additions"). */
@Mod.EventBusSubscriber(modid = GTAA.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class GTAAKeys {

    private GTAAKeys() {}

    /** hold over a structure block to see what it is for, which multiblocks use it and where it comes from */
    public static final KeyMapping BLOCK_DETAILS = new KeyMapping("key.gtapexadditions.block_details",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_CONTROL, "key.categories.gtapexadditions");

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        event.register(BLOCK_DETAILS);
    }

    /** key held right now (works inside screens, where KeyMapping.isDown() is not updated) */
    public static boolean held(KeyMapping key) {
        if (key.isUnbound()) return false;
        var k = key.getKey();
        if (k.getType() != InputConstants.Type.KEYSYM) return key.isDown();
        return InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), k.getValue());
    }
}
