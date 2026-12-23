package com.omnicrox.gtaa.common.debug;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;
import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.common.data.GTAABlocks;
import com.omnicrox.gtaa.common.status.MachineTracker;
import com.omnicrox.gtaa.common.status.screen.OverviewScreenBlock;
import com.omnicrox.gtaa.common.status.screen.OverviewScreenBlockEntity;
import com.omnicrox.gtaa.common.status.screen.ScreenFrame;
import com.omnicrox.gtaa.common.status.screen.ScreenLayout;
import com.omnicrox.gtaa.common.status.screen.ScreenSettings;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import com.mojang.authlib.GameProfile;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Dev test of the Overview Screen (GTAA_SCREENTEST=1 together with GTAA_FORMTEST="<a multiblock>;owner"):
 * a 3 x 2 screen against the formed controller (single machine, auto mode) and a 2 x 2 team-list screen nearby. Checks
 * grouping, mode, that nothing is built without a viewer, that data is re-sent only when something changed (a new
 * viewer gets the old data without a rebuild), clicks on rows, the redstone output when the machine breaks, settings
 * moving with a group that is split, and the CC: Tweaked peripheral when computercraft is loaded.
 */
@Mod.EventBusSubscriber(modid = GTAA.MOD_ID)
public final class ScreenTest {

    private ScreenTest() {}

    private static int t;
    private static final UUID OWNER = UUID.fromString("00000000-0000-0000-0000-00000000a11e");
    private static final List<ServerPlayer> VIEWERS = new ArrayList<>();
    private static BlockPos ctrl, a0, b0;
    private static ScreenFrame fa, fb;
    private static int buildsB, sendsB, buildsA, sendsA;
    private static int fails;
    private static boolean settingsShown;

    private static void log(String s, Object... args) {
        GTAA.LOGGER.info("[screentest] " + s, args);
    }

    private static void check(boolean ok, String what, Object... args) {
        if (!ok) fails++;
        log((ok ? "PASS " : "FAIL ") + what, args);
    }

    private static OverviewScreenBlockEntity be(ServerLevel l, BlockPos p) {
        return l.getBlockEntity(p) instanceof OverviewScreenBlockEntity be ? be : null;
    }

    private static void place(ServerLevel l, BlockPos p, Direction facing) {
        BlockState s = GTAABlocks.OVERVIEW_SCREEN.get().defaultBlockState().setValue(OverviewScreenBlock.FACING, facing)
                .setValue(OverviewScreenBlock.ORIENTATION, ScreenFrame.Orientation.FRONT);
        l.setBlock(p, s, 3);
        OverviewScreenBlockEntity be = be(l, p);
        if (be != null && be.owner() == null) be.setOwner(OWNER);
    }

    /** the world point of canvas pixel (px, py) on a group's face */
    private static Vec3 at(OverviewScreenBlockEntity o, double px, double py) {
        ScreenFrame f = o.frame();
        int ppb = o.settings.pixelsPerBlock();
        Vec3 tl = o.topLeft();
        Direction r = f.right(), u = f.up();
        return tl.add(r.getStepX() * px / ppb - u.getStepX() * py / ppb, r.getStepY() * px / ppb - u.getStepY() * py / ppb,
                r.getStepZ() * px / ppb - u.getStepZ() * py / ppb);
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent event) {
        if (System.getenv("GTAA_SCREENTEST") == null || event.phase != TickEvent.Phase.END) return;
        t++;
        ServerLevel l = event.getServer().overworld();
        try {
            if ("scene".equals(System.getenv("GTAA_SCREENTEST"))) scene(l);
            else run(l);
        } catch (Throwable e) {
            log("FAIL exception {}", e.toString());
            for (var el : e.getStackTrace()) if (el.getClassName().contains("omnicrox")) log("  at {}", el);
            fails++;
            t = 100000;
        }
    }

    private static void run(ServerLevel l) {
        if (t == 1) OverviewScreenBlockEntity.viewers = lvl -> VIEWERS;
        if (t == 210) {
            if (FormTest.CTRL.isEmpty() || FormTest.CTRL.get(0) == null) {
                log("FAIL no FormTest controller");
                return;
            }
            ctrl = FormTest.CTRL.get(0);
            MetaMachine m = MetaMachine.getMachine(l, ctrl);
            log("controller {} formed={} owner={}", ctrl, m instanceof IMultiController c && c.isFormed(), m.getOwnerUUID());
            MachineTracker.changed(m);
            Direction front = m.getFrontFacing();
            // A: 3 x 2 against the controller's front, facing away from it
            fa = ScreenFrame.of(front, ScreenFrame.Orientation.FRONT);
            BlockPos base = ctrl.relative(front);
            for (int b = 0; b < 2; b++)
                for (int a = -1; a <= 1; a++) place(l, fa.offset(base, a, b), front);
            a0 = fa.offset(base, -1, 0);
            // B: 2 x 2 team list 12 blocks to the side, facing north
            fb = ScreenFrame.of(Direction.NORTH, ScreenFrame.Orientation.FRONT);
            BlockPos bb = new BlockPos(ctrl.getX() + 2, ctrl.getY() + 8, -10);
            for (int b = 0; b < 2; b++)
                for (int a = 0; a < 2; a++) place(l, fb.offset(bb, a, b), Direction.NORTH);
            b0 = bb;
            log("placed A at {} (front {}), B at {}", a0, front, b0);
        }
        if (t == 260) {
            // grouping
            OverviewScreenBlockEntity A = be(l, a0), B = be(l, b0);
            int origins = 0;
            for (int b = 0; b < 2; b++)
                for (int a = 0; a < 3; a++) {
                    var x = be(l, fa.offset(a0, a, b));
                    if (x != null && x.isOrigin()) origins++;
                    if (x != null && !x.originPos().equals(a0)) log("  A cell {} {} -> origin {}", a, b, x.originPos());
                }
            check(A != null && A.isOrigin() && A.groupWidth() == 3 && A.groupHeight() == 2 && origins == 1,
                    "A is one 3x2 group with its origin bottom-left ({}x{}, {} origins)", A == null ? -1 : A.groupWidth(),
                    A == null ? -1 : A.groupHeight(), origins);
            check(B != null && B.isOrigin() && B.groupWidth() == 2 && B.groupHeight() == 2, "B is one 2x2 group");
            check(A.dataBuilds == 0 && B.dataBuilds == 0, "nothing built without a viewer (A {} B {})", A.dataBuilds, B.dataBuilds);
            // a viewer arrives
            ServerPlayer p = FakePlayerFactory.get(l, new GameProfile(OWNER, "screen_tester"));
            p.setPos(ctrl.getX() + 0.5, ctrl.getY() + 4, ctrl.getZ() - 4.5);
            VIEWERS.add(p);
        }
        if (t == 320) {
            OverviewScreenBlockEntity A = be(l, a0), B = be(l, b0);
            check(A.isSingle(), "A shows the touching controller (single mode): {}", A.lastData() == null ? "-" : A.lastData().getAllKeys());
            var d = B.lastData();
            check(d != null && d.getInt("total") >= 1 && !d.contains("one"), "B shows the team list: total {} rows {}",
                    d == null ? -1 : d.getInt("total"), d == null ? -1 : d.getList("rows", 10).size());
            check(A.dataSends >= 1 && B.dataSends >= 1, "data sent to the viewer (A {} B {})", A.dataSends, B.dataSends);
            buildsB = B.dataBuilds;
            sendsB = B.dataSends;
            buildsA = A.dataBuilds;
            sendsA = A.dataSends;
            // click B's first row and A anywhere
            var lay = ScreenLayout.of(B.groupWidth(), B.groupHeight(), B.settings);
            int hit = B.click(VIEWERS.get(0), at(B, lay.colX(0) + 30, lay.rowY(0) + 6));
            int hitHeader = B.click(VIEWERS.get(0), at(B, lay.w - 10, 6));
            int hitA = A.click(VIEWERS.get(0), at(A, 50, 50));
            check(hit == 0 && B.pagesOpened == 1 && B.highlights == 0, "click on B's row 0 -> row {} ({} pages opened)", hit, B.pagesOpened);
            B.settings.clickPoints = true;
            B.click(VIEWERS.get(0), at(B, lay.colX(0) + 30, lay.rowY(0) + 6));
            B.settings.clickPoints = false;
            check(B.highlights == 1 && B.pagesOpened == 1, "with \"only point\" the click points ({} highlight)", B.highlights);
            check(hitHeader == ScreenLayout.HIT_NEXT_PAGE, "click on B's header right half -> next page ({})", hitHeader);
            check(hitA == 0 && A.pagesOpened == 1, "click on A -> its machine ({} pages opened)", A.pagesOpened);
            check(B.problem() == false, "no redstone while the machine is fine");
        }
        if (t == 420) {
            OverviewScreenBlockEntity A = be(l, a0), B = be(l, b0);
            log("idle 100 ticks: B builds {} -> {}, sends {} -> {}; A builds {} -> {}, sends {} -> {}", buildsB, B.dataBuilds,
                    sendsB, B.dataSends, buildsA, A.dataBuilds, sendsA, A.dataSends);
            check(B.dataSends == sendsB && B.dataBuilds == buildsB, "B: nothing rebuilt or re-sent while nothing changed");
            check(A.dataSends == sendsA, "A: nothing re-sent while nothing changed");
            // a second viewer: gets the old data, nothing is rebuilt
            ServerPlayer p2 = FakePlayerFactory.get(l, new GameProfile(UUID.fromString("00000000-0000-0000-0000-0000000000b2"), "screen_tester_2"));
            p2.setPos(ctrl.getX() + 0.5, ctrl.getY() + 4, ctrl.getZ() - 6.5);
            VIEWERS.add(p2);
            buildsB = B.dataBuilds;
            sendsB = B.dataSends;
        }
        if (t == 450) {
            OverviewScreenBlockEntity B = be(l, b0);
            check(B.dataSends == sendsB + 1 && B.dataBuilds == buildsB, "a new viewer gets the data once without a rebuild (sends {} -> {}, builds {} -> {})",
                    sendsB, B.dataSends, buildsB, B.dataBuilds);
            // break the machine: the casing behind the controller
            MetaMachine m = MetaMachine.getMachine(l, ctrl);
            BlockPos behind = ctrl.relative(m.getFrontFacing().getOpposite());
            log("removing {} behind the controller", l.getBlockState(behind).getBlock());
            l.setBlock(behind, Blocks.AIR.defaultBlockState(), 3);
            sendsB = B.dataSends;
            buildsB = B.dataBuilds;
        }
        if (t == 560) {
            OverviewScreenBlockEntity A = be(l, a0), B = be(l, b0);
            MetaMachine m = MetaMachine.getMachine(l, ctrl);
            log("machine formed={} tracked state={}", ((IMultiController) m).isFormed(), MachineTracker.entry(m) == null ? "-" : MachineTracker.entry(m).state);
            check(B.dataSends > sendsB && B.dataBuilds > buildsB, "B rebuilt and re-sent after the machine broke (sends {} -> {})", sendsB, B.dataSends);
            check(B.problem(), "B's redstone is on (a listed machine has a problem)");
            BlockState bs = l.getBlockState(b0);
            int sig = bs.getSignal(l, b0, fb.normal());
            int sigFront = bs.getSignal(l, b0, fb.normal().getOpposite());
            check(sig == 15 && sigFront == 0, "signal 15 from the back only (back {} front {})", sig, sigFront);
            BlockPos behindB = b0.relative(fb.normal().getOpposite());
            check(l.getSignal(behindB, fb.normal().getOpposite()) == 15 || l.hasNeighborSignal(behindB),
                    "the block behind B is powered ({})", l.getBestNeighborSignal(behindB));
            check(A.problem(), "A's redstone is on too");
            // filter: problems only
            ScreenSettings s = B.settings.copy();
            s.filter = ScreenSettings.F_PROBLEMS;
            B.applySettings(VIEWERS.get(0), s.save(), 0);
            // A: bigger text, then split it by breaking the top middle block
            ScreenSettings sa = A.settings.copy();
            sa.scale = 2;
            sa.theme = 1;
            A.applySettings(VIEWERS.get(0), sa.save(), 0);
            l.setBlock(fa.offset(a0, 1, 1), Blocks.AIR.defaultBlockState(), 3);
        }
        if (t == 620) {
            OverviewScreenBlockEntity A = be(l, a0), B = be(l, b0);
            var d = B.lastData();
            check(d != null && d.getInt("total") == d.getInt("prob") && d.getInt("total") >= 1, "B with \"problems only\": total {} problems {}",
                    d == null ? -1 : d.getInt("total"), d == null ? -1 : d.getInt("prob"));
            OverviewScreenBlockEntity tl = be(l, fa.offset(a0, 0, 1)), tr = be(l, fa.offset(a0, 2, 1));
            check(A.isOrigin() && A.groupWidth() == 3 && A.groupHeight() == 1, "after the split A is 3x1 ({}x{})", A.groupWidth(), A.groupHeight());
            check(tl != null && tl.isOrigin() && tl.groupWidth() == 1 && tr != null && tr.isOrigin(), "the two top blocks are their own screens");
            check(tl != null && tl.settings.scale == 2 && tl.settings.theme == 1 && OWNER.equals(tl.owner()),
                    "settings and owner went with the split (scale {} theme {})", tl == null ? -1 : tl.settings.scale, tl == null ? -1 : tl.settings.theme);
            // put it back: one 3x2 again, settings kept
            place(l, fa.offset(a0, 1, 1), fa.normal());
        }
        if (t == 660) {
            OverviewScreenBlockEntity A = be(l, a0);
            check(A.groupWidth() == 3 && A.groupHeight() == 2 && A.settings.scale == 2, "rejoined into 3x2 with its settings ({}x{} scale {})",
                    A.groupWidth(), A.groupHeight(), A.settings.scale);
            if (net.minecraftforge.fml.ModList.get().isLoaded("computercraft")) ScreenTestCC.run(be(l, b0), ScreenTest::check);
            else log("computercraft not loaded: peripheral not tested");
        }
        if (t == 700) {
            log("done: {} failures", fails);
            OverviewScreenBlockEntity.viewers = ServerLevel::players;
        }
    }

    /**
     * GTAA_SCREENTEST=scene (dev client, with GTAA_FORMTEST listing a few machines with ";owner" and GTAA_GUISHOT): the
     * screens for screenshots, owned by the dev player: A (3 x 2) against the first controller, B (4 x 3 team list) beside
     * it, C (1 x 1, large text, GTNH grey) on the floor; the second machine is switched off, the third broken for a red row.
     */
    private static void scene(ServerLevel l) {
        if (FormTest.CTRL.isEmpty()) return;
        UUID dev = net.minecraft.core.UUIDUtil.createOfflinePlayerUUID("Dev");
        if (t == 230) {
            for (BlockPos c : FormTest.CTRL) if (c != null && MetaMachine.getMachine(l, c) != null) {
                MetaMachine m = MetaMachine.getMachine(l, c);
                m.setOwnerUUID(dev);
                // the tracker files a machine under its team when it loads: file it again under the new owner
                MachineTracker.unload(m);
                MachineTracker.load(m);
            }
            l.setDayTime(6000);
        }
        if (t == 240) {
            ctrl = FormTest.CTRL.get(0);
            MetaMachine m = MetaMachine.getMachine(l, ctrl);
            Direction front = m.getFrontFacing();
            fa = ScreenFrame.of(front, ScreenFrame.Orientation.FRONT);
            BlockPos base = ctrl.relative(front);
            for (int b = 0; b < 2; b++)
                for (int a = -1; a <= 1; a++) place(l, fa.offset(base, a, b), front);
            a0 = fa.offset(base, -1, 0);
            b0 = fa.offset(base, -6, 0);
            for (int b = 0; b < 3; b++)
                for (int a = 0; a < 4; a++) {
                    l.setBlock(fa.offset(b0, a, b).relative(front.getOpposite()), Blocks.SMOOTH_STONE.defaultBlockState(), 3);
                    place(l, fa.offset(b0, a, b), front);
                }
            BlockPos c0 = fa.offset(base, 3, -1).relative(front, 1);
            l.setBlock(c0, GTAABlocks.OVERVIEW_SCREEN.get().defaultBlockState().setValue(OverviewScreenBlock.FACING, front)
                    .setValue(OverviewScreenBlock.ORIENTATION, ScreenFrame.Orientation.UP), 3);
            for (BlockPos p : List.of(a0, b0, c0)) {
                var be = be(l, p);
                if (be == null) continue;
                for (BlockPos q : be.groupBlocks()) if (be(l, q) != null) be(l, q).setOwner(dev);
                be.setOwner(dev);
                be.forceRefresh();
            }
            var B = be(l, b0);
            B.settings.mode = ScreenSettings.MODE_LIST;
            B.settings.coords = true;
            var C = be(l, c0);
            if (C != null) {
                C.settings.mode = ScreenSettings.MODE_LIST;
                C.settings.scale = 2;
                C.settings.theme = 1;
            }
            if (FormTest.CTRL.size() > 2 && FormTest.CTRL.get(2) != null) {
                BlockPos c2 = FormTest.CTRL.get(2);
                MetaMachine m2 = MetaMachine.getMachine(l, c2);
                l.setBlock(c2.relative(m2.getFrontFacing().getOpposite()), Blocks.AIR.defaultBlockState(), 3);
            }
            if (FormTest.CTRL.size() > 1 && FormTest.CTRL.get(1) != null) {
                MetaMachine m1 = MetaMachine.getMachine(l, FormTest.CTRL.get(1));
                if (m1 instanceof com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine r) r.getRecipeLogic().setWorkingEnabled(false);
            }
            log("scene: A {} B {} C {} front {}", a0, b0, c0, front);
        }
        // the dev client moves itself (GTAA_GUISHOT cmd steps); a player 4+ blocks above B gets B's settings screen once
        if (b0 != null && !settingsShown)
            for (ServerPlayer p : l.players())
                if (p.getY() > b0.getY() + 4 && p.blockPosition().distSqr(b0) < 100) {
                    be(l, b0).openSettings(p);
                    settingsShown = true;
                }
    }

    interface Checker {
        void check(boolean ok, String what, Object... args);
    }
}
