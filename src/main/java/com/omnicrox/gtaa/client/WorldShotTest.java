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
        // GTAA_WORLDSHOT_USE="x y z": right-click that block at tick 200 (opens a machine's UI)
        String use = System.getenv("GTAA_WORLDSHOT_USE");
        if (use != null && t == 200 && mc.gameMode != null) {
            String[] xyz = use.trim().split(" ");
            var p = new net.minecraft.core.BlockPos(Integer.parseInt(xyz[0]), Integer.parseInt(xyz[1]), Integer.parseInt(xyz[2]));
            mc.gameMode.useItemOn(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND,
                    new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(p), net.minecraft.core.Direction.NORTH, p, false));
        }
        // GTAA_WORLDSHOT_CLICKS="tick:classPart:index;...": click the index-th visible ldlib widget whose class name has classPart
        if (mc.screen instanceof com.lowdragmc.lowdraglib.gui.modular.ModularUIGuiContainer gui) {
            if (t == 260 || t == 330) for (var w : gui.modularUI.getFlatWidgetCollection())
                if (w.isVisible()) GTAA.LOGGER.info("[worldshot] widget {} at {} size {}", w.getClass().getName(), w.getPosition(), w.getSize());
            for (String c : System.getenv().getOrDefault("GTAA_WORLDSHOT_CLICKS", "").split(";")) {
                String[] a = c.split(":");
                if (a.length == 2 && a[1].startsWith("@") && Integer.parseInt(a[0]) == t) {
                    String[] xy = a[1].substring(1).split(",");
                    double x = Double.parseDouble(xy[0]), y = Double.parseDouble(xy[1]);
                    GTAA.LOGGER.info("[worldshot] click at {},{}", x, y);
                    gui.mouseClicked(x, y, 0);
                    gui.mouseReleased(x, y, 0);
                    continue;
                }
                if (a.length != 3 || Integer.parseInt(a[0]) != t) continue;
                int idx = Integer.parseInt(a[2]), k = 0;
                for (var w : gui.modularUI.getFlatWidgetCollection()) {
                    if (!w.getClass().getName().contains(a[1])) continue;
                    boolean shown = w.isVisible();
                    for (var par = w.getParent(); shown && par != null; par = par.getParent()) shown = par.isVisible();
                    if (!shown) continue;
                    if (k++ != idx) continue;
                    double x = w.getPosition().x + w.getSize().width / 2.0, y = w.getPosition().y + w.getSize().height / 2.0;
                    GTAA.LOGGER.info("[worldshot] click {} at {},{}", w.getClass().getName(), x, y);
                    gui.mouseClicked(x, y, 0);
                    gui.mouseReleased(x, y, 0);
                    break;
                }
            }
        }
        // GTAA_WORLDSHOT_INV=1: the inventory screen is open for the picture
        if (t == 360 && "1".equals(System.getenv("GTAA_WORLDSHOT_INV")))
            mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player));
        if (t == 400) Screenshot.grab(mc.gameDirectory, "worldshot.png", mc.getMainRenderTarget(), m -> GTAA.LOGGER.info("[worldshot] {}", m.getString()));
        if (t == 440) mc.stop();
    }
}
