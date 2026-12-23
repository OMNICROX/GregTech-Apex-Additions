package com.omnicrox.gtaa.client.status;

import com.mojang.blaze3d.platform.InputConstants;
import com.omnicrox.gtaa.common.network.GTAANetwork;
import com.omnicrox.gtaa.common.status.StatusPackets;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import org.lwjgl.glfw.GLFW;

/**
 * "What's wrong?" key (N by default): asks the server about the multiblock under the crosshair (its controller or any
 * of its hatches, up to 64 blocks away) or, looking at nothing, the team's newest problem; the Machine Overview opens
 * on it with the answer and the pointer shows where it is. Needs a Multiblock Configurator in the inventory.
 */
@OnlyIn(Dist.CLIENT)
public final class WhatsWrongKey {

    private WhatsWrongKey() {}

    public static final KeyMapping KEY = new KeyMapping("key.gtapexadditions.whats_wrong", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_N, "key.categories.gtapexadditions");

    public static void onRegisterKeys(RegisterKeyMappingsEvent event) {
        event.register(KEY);
    }

    public static void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        while (KEY.consumeClick()) {
            if (mc.player == null || mc.level == null || mc.screen != null) continue;
            BlockPos looked = null;
            HitResult hit = mc.hitResult;
            if (!(hit instanceof BlockHitResult bh) || hit.getType() != HitResult.Type.BLOCK) hit = mc.player.pick(64, 1f, false);
            if (hit instanceof BlockHitResult bh && hit.getType() == HitResult.Type.BLOCK) looked = bh.getBlockPos();
            GTAANetwork.CHANNEL.sendToServer(new StatusPackets.WhatsWrong(looked));
        }
    }
}
