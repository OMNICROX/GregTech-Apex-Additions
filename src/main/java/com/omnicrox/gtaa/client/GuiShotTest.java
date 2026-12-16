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
 * Dev only: screenshots of machine screens. GTAA_GUISHOT=&lt;save name&gt; opens that save; GTAA_GUISHOT_STEPS is a list
 * of "tick:action" separated by ';' (ticks after the world loaded), actions:
 * {@code cmd /command...}, {@code open x y z} (right-click a block), {@code click x y [button]} and {@code wheel x y d}
 * (screen coordinates relative to the screen's top left corner), {@code shot name} (screenshots/name.png),
 * {@code close}, {@code key code}, {@code quit}.
 */
@Mod.EventBusSubscriber(modid = GTAA.MOD_ID, value = Dist.CLIENT)
public final class GuiShotTest {

    private static int t = -1;
    private static boolean opened;
    private static net.minecraft.core.BlockPos found;

    private GuiShotTest() {}

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        String world = System.getenv("GTAA_GUISHOT");
        if (world == null || event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (!opened && mc.screen instanceof TitleScreen && mc.getOverlay() == null) {
            opened = true;
            mc.createWorldOpenFlows().loadLevel(mc.screen, world);
            return;
        }
        if (mc.level == null || mc.player == null || mc.getSingleplayerServer() == null) return;
        t++;
        for (String step : System.getenv().getOrDefault("GTAA_GUISHOT_STEPS", "").split(";")) {
            int c = step.indexOf(':');
            if (c < 0) continue;
            if (Integer.parseInt(step.substring(0, c).trim()) != t) continue;
            String[] a = step.substring(c + 1).trim().split(" ");
            try {
                run(mc, a, step.substring(c + 1).trim());
            } catch (Exception e) {
                GTAA.LOGGER.info("[guishot] {} failed: {}", step, e.toString());
            }
        }
    }

    private static void run(Minecraft mc, String[] a, String whole) {
        GTAA.LOGGER.info("[guishot] t={} {} (screen {})", t, whole, mc.screen == null ? "none" : mc.screen.getClass().getSimpleName());
        var gui = mc.screen instanceof com.lowdragmc.lowdraglib.gui.modular.ModularUIGuiContainer g ? g : null;
        int left = gui == null ? 0 : gui.modularUI.getGuiLeft(), top = gui == null ? 0 : gui.modularUI.getGuiTop();
        switch (a[0]) {
            case "cmd" -> {
                var server = mc.getSingleplayerServer();
                String cmd = whole.substring(4);
                server.execute(() -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), cmd));
            }
            case "open" -> {
                var p = new net.minecraft.core.BlockPos(Integer.parseInt(a[1]), Integer.parseInt(a[2]), Integer.parseInt(a[3]));
                mc.gameMode.useItemOn(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND,
                        new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(p), net.minecraft.core.Direction.UP, p, false));
            }
            case "click" -> {
                if (mc.screen == null) return;
                double x = left + Double.parseDouble(a[1]), y = top + Double.parseDouble(a[2]);
                int b = a.length > 3 ? Integer.parseInt(a[3]) : 0;
                mc.screen.mouseMoved(x, y);
                mc.screen.mouseClicked(x, y, b);
                mc.screen.mouseReleased(x, y, b);
            }
            case "move" -> {
                if (mc.screen == null) return;
                double x = left + Double.parseDouble(a[1]), y = top + Double.parseDouble(a[2]);
                org.lwjgl.glfw.GLFW.glfwSetCursorPos(mc.getWindow().getWindow(), x * mc.getWindow().getGuiScale(), y * mc.getWindow().getGuiScale());
                mc.screen.mouseMoved(x, y);
            }
            case "wheel" -> {
                if (mc.screen == null) return;
                mc.screen.mouseScrolled(left + Double.parseDouble(a[1]), top + Double.parseDouble(a[2]), Double.parseDouble(a[3]));
            }
            case "pcmd" -> { // as the player; @found = the found controller's position
                var server = mc.getSingleplayerServer();
                var id = mc.player.getUUID();
                String cmd = whole.substring(5).replace("@found", found == null ? "~ ~ ~" : found.getX() + " " + found.getY() + " " + found.getZ());
                server.execute(() -> {
                    var sp = server.getPlayerList().getPlayer(id);
                    if (sp != null) server.getCommands().performPrefixedCommand(sp.createCommandSourceStack(), cmd);
                });
            }
            case "own" -> { // the found controller (and its team) becomes the player's
                if (found == null) return;
                var server = mc.getSingleplayerServer();
                var pos = found;
                var id = mc.player.getUUID();
                server.execute(() -> {
                    var mm = com.gregtechceu.gtceu.api.machine.MetaMachine.getMachine(server.overworld(), pos);
                    if (mm == null) return;
                    mm.setOwnerUUID(id);
                    com.omnicrox.gtaa.common.status.MachineTracker.unload(mm);
                    com.omnicrox.gtaa.common.status.MachineTracker.load(mm);
                });
            }
            case "breakone" -> { // takes one casing out of the found multiblock (to see the Structure tab)
                if (found == null) return;
                var server = mc.getSingleplayerServer();
                var pos = found;
                server.execute(() -> {
                    var mm = com.gregtechceu.gtceu.api.machine.MetaMachine.getMachine(server.overworld(), pos);
                    if (!(mm instanceof com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController c)) return;
                    for (var bp : c.getMultiblockState().getCache()) {
                        if (bp.equals(pos) || com.gregtechceu.gtceu.api.machine.MetaMachine.getMachine(server.overworld(), bp) != null) continue;
                        server.overworld().removeBlock(bp, false);
                        GTAA.LOGGER.info("[guishot] removed {}", bp);
                        return;
                    }
                });
            }
            case "feed" -> { // feed <item> <count>: fills the found controller's input buses and empties its output buses
                if (found == null) return;
                var server = mc.getSingleplayerServer();
                var pos = found;
                var item = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation(a[1]));
                int count = Integer.parseInt(a[2]);
                server.execute(() -> {
                    var mm = com.gregtechceu.gtceu.api.machine.MetaMachine.getMachine(server.overworld(), pos);
                    if (!(mm instanceof com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController c)) return;
                    int rest = count;
                    for (var p : c.getParts()) {
                        if (!(p instanceof com.gregtechceu.gtceu.common.machine.multiblock.part.ItemBusPartMachine b)) continue;
                        var inv = b.getInventory();
                        for (int i = 0; i < inv.getSlots(); i++) {
                            if (inv.handlerIO == com.gregtechceu.gtceu.api.capability.recipe.IO.OUT) inv.storage.setStackInSlot(i, net.minecraft.world.item.ItemStack.EMPTY);
                            else if (rest > 0) {
                                int n = Math.min(64, rest);
                                inv.storage.setStackInSlot(i, new net.minecraft.world.item.ItemStack(item, n));
                                rest -= n;
                            }
                        }
                    }
                });
            }
            case "type" -> { // type <text>: characters into the screen ('_' = space)
                if (mc.screen == null) return;
                for (char ch : whole.substring(5).replace('_', ' ').toCharArray()) mc.screen.charTyped(ch, 0);
            }
            case "front" -> { // front <dist> <up> <side>: stands in front of the found controller and looks at the structure's middle
                if (found == null) return;
                var mm = com.gregtechceu.gtceu.api.machine.MetaMachine.getMachine(mc.level, found);
                var f = mm.getFrontFacing();
                double d = Double.parseDouble(a[1]), up = Double.parseDouble(a[2]), side = Double.parseDouble(a[3]);
                double back = a.length > 4 ? Double.parseDouble(a[4]) : 2;
                var c = net.minecraft.world.phys.Vec3.atCenterOf(found);
                var cw = f.getClockWise();
                var eye = c.add(f.getStepX() * d + cw.getStepX() * side, up, f.getStepZ() * d + cw.getStepZ() * side);
                var target = c.add(-f.getStepX() * back, a.length > 5 ? Double.parseDouble(a[5]) : 1.5, -f.getStepZ() * back);
                var dir = target.subtract(eye);
                float yaw = (float) Math.toDegrees(Math.atan2(-dir.x, dir.z));
                float pitch = (float) -Math.toDegrees(Math.atan2(dir.y, Math.sqrt(dir.x * dir.x + dir.z * dir.z)));
                var server = mc.getSingleplayerServer();
                String cmd = String.format(java.util.Locale.ROOT, "tp @p %.2f %.2f %.2f %.1f %.1f", eye.x, eye.y - 1.62, eye.z, yaw, pitch);
                server.execute(() -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), cmd));
            }
            case "power" -> { // fills the found controller's energy hatches
                if (found == null) return;
                var server = mc.getSingleplayerServer();
                var pos = found;
                server.execute(() -> {
                    var mm = com.gregtechceu.gtceu.api.machine.MetaMachine.getMachine(server.overworld(), pos);
                    if (!(mm instanceof com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController c)) return;
                    for (var p : c.getParts())
                        if (p instanceof com.gregtechceu.gtceu.common.machine.multiblock.part.EnergyHatchPartMachine e)
                            e.energyContainer.setEnergyStored(e.energyContainer.getEnergyCapacity());
                });
            }
            case "jeishapes" -> com.omnicrox.gtaa.integration.jei.GTAAJeiPlugin.showShapes();
            case "jeiuses" -> com.omnicrox.gtaa.integration.jei.GTAAJeiPlugin.showFocus(
                    new net.minecraft.world.item.ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(new net.minecraft.resources.ResourceLocation(a[1]))), false);
            case "jeishape" -> com.omnicrox.gtaa.integration.jei.GTAAJeiPlugin.showFocus(com.omnicrox.gtaa.common.arch.ArchShapes.result(
                    Integer.parseInt(a[1]), net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(new net.minecraft.resources.ResourceLocation(a[2])).defaultBlockState(), 1), true);
            case "hidegui" -> mc.options.hideGui = true;
            case "emi" -> EmiShot.show(a[1], a.length > 2 && a[2].equals("uses"));
            case "useitem" -> mc.gameMode.useItem(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND);
            case "key" -> {
                if (mc.screen != null) mc.screen.keyPressed(Integer.parseInt(a[1]), 0, 0);
            }
            case "shot" -> Screenshot.grab(mc.gameDirectory, a[1] + ".png", mc.getMainRenderTarget(), m -> GTAA.LOGGER.info("[guishot] {}", m.getString()));
            case "find" -> { // find <machine id>: the nearest such controller in loaded chunks; stand 3 blocks in front of it
                found = null;
                int pcx = mc.player.blockPosition().getX() >> 4, pcz = mc.player.blockPosition().getZ() >> 4;
                double best = Double.MAX_VALUE;
                for (int cx = pcx - 12; cx <= pcx + 12; cx++)
                    for (int cz = pcz - 12; cz <= pcz + 12; cz++) {
                        if (!mc.level.hasChunk(cx, cz)) continue;
                        for (var be : mc.level.getChunk(cx, cz).getBlockEntities().values()) {
                            var mm = com.gregtechceu.gtceu.api.machine.MetaMachine.getMachine(mc.level, be.getBlockPos());
                            if (mm == null || !mm.getDefinition().getId().toString().equals(a[1])) continue;
                            double d = be.getBlockPos().distSqr(mc.player.blockPosition());
                            if (d < best) {
                                best = d;
                                found = be.getBlockPos();
                            }
                        }
                    }
                GTAA.LOGGER.info("[guishot] {} at {}", a[1], found);
                if (found == null) return;
                var mm = com.gregtechceu.gtceu.api.machine.MetaMachine.getMachine(mc.level, found);
                var front = found.relative(mm.getFrontFacing(), 3);
                var server = mc.getSingleplayerServer();
                String cmd = "tp @p " + front.getX() + " " + front.getY() + " " + front.getZ();
                server.execute(() -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), cmd));
            }
            case "use" -> { // opens the machine's screen from the server side (no reach or facing checks)
                if (found == null) return;
                var server = mc.getSingleplayerServer();
                var pos = found;
                var id = mc.player.getUUID();
                server.execute(() -> {
                    var sp = server.getPlayerList().getPlayer(id);
                    var mm = com.gregtechceu.gtceu.api.machine.MetaMachine.getMachine(server.overworld(), pos);
                    if (sp != null && mm != null)
                        com.gregtechceu.gtceu.api.gui.factory.MachineUIFactory.INSTANCE.openUI(mm, sp);
                });
            }
            case "close" -> mc.setScreen(null);
            case "quit" -> {
                mc.stop();
                Thread k = new Thread(() -> { // dev only: the client sometimes hangs while closing under Xvfb
                    try {
                        Thread.sleep(20000);
                    } catch (InterruptedException ignored) {}
                    Runtime.getRuntime().halt(0);
                });
                k.setDaemon(true);
                k.start();
            }
            default -> GTAA.LOGGER.info("[guishot] unknown {}", a[0]);
        }
    }
}
