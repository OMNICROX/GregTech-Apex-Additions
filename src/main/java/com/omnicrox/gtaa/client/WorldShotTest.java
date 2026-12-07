package com.omnicrox.gtaa.client;

import com.omnicrox.gtaa.GTAA;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Dev only. GTAA_WORLDSHOT=&lt;save name&gt; on runClient: opens that save, runs the commands in GTAA_WORLDSHOT_CMDS
 * (separated by ';', through the integrated server, no cheats needed), waits, saves screenshots/worldshot.png, quits.
 */
@Mod.EventBusSubscriber(modid = GTAA.MOD_ID, value = Dist.CLIENT)
public final class WorldShotTest {

    private static int t = -1;
    private static boolean opened;

    private WorldShotTest() {}

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        String world = System.getenv("GTAA_WORLDSHOT");
        if (world == null || event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (!opened && mc.screen instanceof TitleScreen && mc.getOverlay() == null) {
            opened = true;
            GTAA.LOGGER.info("[worldshot] opening {}", world);
            mc.createWorldOpenFlows().loadLevel(mc.screen, world);
            return;
        }
        if (mc.level == null || mc.player == null || mc.getSingleplayerServer() == null) return;
        t++;
        var server = mc.getSingleplayerServer();
        if (t == 40 || t == 380) {
            // GTAA_WORLDSHOT_CMDS2 runs 17 seconds after the first set (to read back what the first set started)
            String cmds = System.getenv().getOrDefault(t == 40 ? "GTAA_WORLDSHOT_CMDS" : "GTAA_WORLDSHOT_CMDS2", "");
            for (String c : cmds.split(";")) {
                if (c.isBlank()) continue;
                String cmd = c.trim();
                server.execute(() -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), cmd));
            }
        }
        if (t == 400) Screenshot.grab(mc.gameDirectory, "worldshot.png", mc.getMainRenderTarget(), m -> GTAA.LOGGER.info("[worldshot] {}", m.getString()));
        if (t == 440) mc.stop();
    }
}
