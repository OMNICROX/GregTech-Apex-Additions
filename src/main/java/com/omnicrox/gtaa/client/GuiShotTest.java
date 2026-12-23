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

    private static com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition bigDef;

    private static int t = -1;
    private static boolean opened;
    private static net.minecraft.core.BlockPos found, powered;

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
        if (powered != null) {
            var server = mc.getSingleplayerServer();
            var pos = powered;
            server.execute(() -> {
                if (com.gregtechceu.gtceu.api.machine.MetaMachine.getMachine(server.overworld(), pos) instanceof com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController c)
                    for (var p : c.getParts())
                        if (p instanceof com.gregtechceu.gtceu.common.machine.multiblock.part.EnergyHatchPartMachine e)
                            e.energyContainer.setEnergyStored(e.energyContainer.getEnergyCapacity());
            });
        }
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

    private static int passed, failed;
    private static final java.util.List<net.minecraft.core.BlockPos> foundAll = new java.util.ArrayList<>();
    private static final java.util.List<String> failures = new java.util.ArrayList<>();

    private static void check(boolean ok, String what, String got) {
        if (ok) passed++;
        else {
            failed++;
            failures.add(what + " (got " + got + ")");
        }
        GTAA.LOGGER.info("[layouttest] {} t={} {} -> {}", ok ? "PASS" : "FAIL", t, what, got);
    }

    private static String probe(Minecraft mc, String key) {
        return mc.screen instanceof com.omnicrox.gtaa.client.status.LayoutProbe p ? p.probe(key) : "no-probe-screen";
    }

    /**
     * Blueprint map: each machine's marker must sit on the side of YOU it stands on (east = right, south = down), and
     * markers keep the machines' east-west and north-south order. Worked out here from the machines' real positions,
     * not from the screen's own maths.
     */
    private static void mapCheck(Minecraft mc) {
        if (!(mc.screen instanceof com.omnicrox.gtaa.client.status.MachineOverviewScreen ov)) {
            check(false, "mapcheck", "no overview");
            return;
        }
        String you = ov.probe("at:you:1");
        if (you == null) {
            check(false, "mapcheck: YOU marker", "none");
            return;
        }
        double ux = Double.parseDouble(you.split(" ")[0]), uy = Double.parseDouble(you.split(" ")[1]);
        var list = ov.shownMachines();
        var dim = mc.level.dimension().location();
        java.util.List<double[]> pts = new java.util.ArrayList<>(); // dx, dz, markerX, markerY
        for (int n = 1; n <= list.size(); n++) {
            var s = list.get(n - 1);
            String at = ov.probe("at:marker#" + n + ":1");
            if (!s.dimension().equals(dim)) {
                check(at == null, "mapcheck: machine " + n + " of another world has no marker", at);
                continue;
            }
            if (at == null) {
                check(false, "mapcheck: machine " + n + " has a marker", "none");
                continue;
            }
            double mx = Double.parseDouble(at.split(" ")[0]), my = Double.parseDouble(at.split(" ")[1]);
            double dx = s.pos().getX() + 0.5 - mc.player.getX(), dz = s.pos().getZ() + 0.5 - mc.player.getZ();
            boolean okx = Math.abs(dx) < 3 || Math.signum(mx - ux) == Math.signum(dx);
            boolean okz = Math.abs(dz) < 3 || Math.signum(my - uy) == Math.signum(dz);
            check(okx && okz, "mapcheck: machine " + n + " (" + s.name().getString() + ") on the right side of YOU",
                    String.format("dx %.0f dz %.0f -> marker %+.0f %+.0f", dx, dz, mx - ux, my - uy));
            pts.add(new double[] { dx, dz, mx, my });
        }
        for (int i = 0; i < pts.size(); i++)
            for (int j = 0; j < pts.size(); j++) {
                double[] p = pts.get(i), q = pts.get(j);
                if (p[0] + 4 < q[0] && p[2] > q[2]) check(false, "mapcheck: east-west order " + i + "/" + j, p[2] + " > " + q[2]);
                if (p[1] + 4 < q[1] && p[3] > q[3]) check(false, "mapcheck: north-south order " + i + "/" + j, p[3] + " > " + q[3]);
            }
        // machines 30+ m apart get markers that don't cover each other (18 px boxes)
        int overlaps = 0;
        for (int i = 0; i < pts.size(); i++)
            for (int j = i + 1; j < pts.size(); j++) {
                double[] p = pts.get(i), q = pts.get(j);
                if (Math.hypot(p[0] - q[0], p[1] - q[1]) >= 30 && Math.abs(p[2] - q[2]) < 18 && Math.abs(p[3] - q[3]) < 18) overlaps++;
            }
        check(overlaps == 0, "mapcheck: far-apart machines' markers don't overlap", Integer.toString(overlaps));
        check(!pts.isEmpty(), "mapcheck: markers in this world", Integer.toString(pts.size()));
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
            case "clickabs" -> { // clickabs <x> <y> [button]: screen coordinates, e.g. the GUI Style button
                if (mc.screen == null) return;
                double x = Double.parseDouble(a[1]), y = mc.getWindow().getGuiScaledHeight() - Double.parseDouble(a[2]);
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
            case "keeppower" -> powered = a.length > 1 && a[1].equals("off") ? null : found; // power every tick (keeppower off)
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
            case "big" -> { // big <controller id> | big layer <n> [upto] | big tier <group> <tier>: the full-screen structure viewer
                var pv = com.omnicrox.gtaa.client.preview.MultiblockPreview.of(bigDef);
                if (a[1].equals("layer")) { pv.setLayerUpTo(a.length > 3); pv.setLayer(Integer.parseInt(a[2])); }
                else if (a[1].equals("tier")) pv.setGroupTier(pv.groups().get(Integer.parseInt(a[2])), Integer.parseInt(a[3]));
            }
            case "bigopen" -> {
                bigDef = (com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition) com.gregtechceu.gtceu.api.registry.GTRegistries.MACHINES
                        .get(new net.minecraft.resources.ResourceLocation(a[1]));
                com.omnicrox.gtaa.client.preview.BigPreviewScreen.open(bigDef);
            }
            case "jeishapes" -> com.omnicrox.gtaa.integration.jei.GTAAJeiPlugin.showShapes();
            case "jeiuses" -> com.omnicrox.gtaa.integration.jei.GTAAJeiPlugin.showFocus(
                    new net.minecraft.world.item.ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(new net.minecraft.resources.ResourceLocation(a[1]))), false);
            case "jeishape" -> com.omnicrox.gtaa.integration.jei.GTAAJeiPlugin.showFocus(com.omnicrox.gtaa.common.arch.ArchShapes.result(
                    Integer.parseInt(a[1]), net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(new net.minecraft.resources.ResourceLocation(a[2])).defaultBlockState(), 1), true);
            case "hidegui" -> mc.options.hideGui = true;
            case "sneak" -> mc.options.keyShift.setDown(a.length < 2 || a[1].equals("1")); // sneak 1|0
            case "style" -> com.omnicrox.gtaa.client.status.GuiSkin.set(com.omnicrox.gtaa.config.GuiStyle.valueOf(a[1]));
            case "emi" -> EmiShot.show(a[1], a.length > 2 && a[2].equals("uses"));
            case "useitem" -> mc.gameMode.useItem(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND);
            case "key" -> {
                if (mc.screen != null) mc.screen.keyPressed(Integer.parseInt(a[1]), 0, 0);
            }
            case "press" -> { // press whatswrong: as if the "What's wrong?" key was pressed in the world
                if (a[1].equals("whatswrong"))
                    net.minecraft.client.KeyMapping.click(com.omnicrox.gtaa.client.status.WhatsWrongKey.KEY.getKey());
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
                if (!foundAll.contains(found)) foundAll.add(found);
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
            case "expect", "expectne" -> { // expect <probe key> <value>: what the screen says it shows (LayoutProbe)
                String key = a[1], want = whole.substring(whole.indexOf(key) + key.length()).trim().replace('_', ' ');
                String got = probe(mc, key);
                check(a[0].equals("expect") == want.equals(got == null ? "null" : got.replace('_', ' ')), whole, got);
            }
            case "expecteq" -> { // expecteq <key a> <key b>: two probes give the same answer
                String x = probe(mc, a[1]), y = probe(mc, a[2]);
                check(x != null && x.equals(y), whole, x + " vs " + y);
            }
            case "clickat" -> { // clickat <kind> <n> [button]: clicks the n-th thing of that kind the layout drew
                String at = probe(mc, "at:" + a[1] + ":" + a[2]);
                if (at == null) {
                    check(false, whole, "no " + a[1] + " " + a[2]);
                    return;
                }
                String[] xy = at.split(" ");
                double x = Double.parseDouble(xy[0]), y = Double.parseDouble(xy[1]);
                int b = a.length > 3 ? Integer.parseInt(a[3]) : 0;
                mc.screen.mouseMoved(x, y);
                mc.screen.mouseClicked(x, y, b);
                mc.screen.mouseReleased(x, y, b);
            }
            case "char" -> { // char <c>: one typed character ('_' = space)
                if (mc.screen != null) mc.screen.charTyped(a[1].equals("_") ? ' ' : a[1].charAt(0), 0);
            }
            case "mapcheck" -> mapCheck(mc);
            case "pick" -> { // pick <kind> <text>: clicks the drawn thing of the machine whose name contains text ("marker#" = map markers)
                for (int n = 1; n <= 64; n++) {
                    String name = probe(mc, "name:" + n);
                    if (name == null || name.equals("none")) break;
                    if (!name.replace('_', ' ').contains(whole.substring(whole.indexOf(a[1]) + a[1].length()).trim().replace('_', ' '))) continue;
                    String at = a[1].endsWith("#") ? probe(mc, "at:" + a[1] + n + ":1") : probe(mc, "at:" + a[1] + ":" + n);
                    if (at == null) break;
                    double x = Double.parseDouble(at.split(" ")[0]), y = Double.parseDouble(at.split(" ")[1]);
                    mc.screen.mouseClicked(x, y, 0);
                    mc.screen.mouseReleased(x, y, 0);
                    return;
                }
                GTAA.LOGGER.info("[guishot] pick: nothing matched {}", whole);
            }
            case "repower" -> { // fills the energy hatches of every controller found so far
                var server = mc.getSingleplayerServer();
                var list = new java.util.ArrayList<>(foundAll);
                server.execute(() -> {
                    for (var pos : list) {
                        var mm = com.gregtechceu.gtceu.api.machine.MetaMachine.getMachine(server.overworld(), pos);
                        if (!(mm instanceof com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController c)) continue;
                        int n = 0;
                        for (var p : c.getParts())
                            if (p instanceof com.gregtechceu.gtceu.common.machine.multiblock.part.EnergyHatchPartMachine e) {
                                e.energyContainer.setEnergyStored(Math.max(e.energyContainer.getEnergyCapacity(), 1_000_000_000L)); // lasts the whole test
                                n++;
                            }
                        GTAA.LOGGER.info("[guishot] repower {}: {} energy hatches of {} parts", pos, n, c.getParts().size());
                    }
                });
            }
            case "summary" -> GTAA.LOGGER.info("[layouttest] SUMMARY {} passed, {} failed{}", passed, failed, failed == 0 ? "" : ": " + failures);
            case "off" -> { // switches the found controller off
                if (found == null) return;
                var server = mc.getSingleplayerServer();
                var pos = found;
                server.execute(() -> {
                    var mm = com.gregtechceu.gtceu.api.machine.MetaMachine.getMachine(server.overworld(), pos);
                    if (mm instanceof com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine w) w.getRecipeLogic().setWorkingEnabled(false);
                });
            }
            case "on" -> { // switches the found controller (back) on, e.g. after a power fail suspended it
                if (found == null) return;
                var server = mc.getSingleplayerServer();
                var pos = found;
                server.execute(() -> {
                    var mm = com.gregtechceu.gtceu.api.machine.MetaMachine.getMachine(server.overworld(), pos);
                    if (mm instanceof com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine w) {
                        w.getRecipeLogic().setWorkingEnabled(true);
                        GTAA.LOGGER.info("[guishot] on {}: {}", pos, w.getRecipeLogic().getStatus());
                    }
                });
            }
            case "fillout" -> { // fillout <item>: fills the found controller's output buses
                if (found == null) return;
                var server = mc.getSingleplayerServer();
                var pos = found;
                var item = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation(a[1]));
                server.execute(() -> {
                    var mm = com.gregtechceu.gtceu.api.machine.MetaMachine.getMachine(server.overworld(), pos);
                    if (!(mm instanceof com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController c)) return;
                    for (var p : c.getParts())
                        if (p instanceof com.gregtechceu.gtceu.common.machine.multiblock.part.ItemBusPartMachine b
                                && b.getInventory().handlerIO == com.gregtechceu.gtceu.api.capability.recipe.IO.OUT)
                            for (int i = 0; i < b.getInventory().getSlots(); i++) b.getInventory().storage.setStackInSlot(i, new net.minecraft.world.item.ItemStack(item, 64));
                });
            }
            case "close" -> mc.setScreen(null);
            case "ccmd" -> net.minecraftforge.client.ClientCommandHandler.runCommand(whole.substring(5)); // a client command (/gtaa ...)
            case "lookat" -> { // lookat <dist>: stands <dist> blocks in front of the found controller, looking at it
                if (found == null) return;
                var mm = com.gregtechceu.gtceu.api.machine.MetaMachine.getMachine(mc.level, found);
                var front = found.relative(mm.getFrontFacing(), Integer.parseInt(a[1]));
                var server = mc.getSingleplayerServer();
                String cmd = "tp @p " + (front.getX() + 0.5) + " " + (front.getY() - 1) + " " + (front.getZ() + 0.5) + " facing "
                        + (found.getX() + 0.5) + " " + (found.getY() - 1) + " " + (found.getZ() + 0.5); // "facing" aims from the feet: level eyes
                server.execute(() -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), cmd));
            }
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
