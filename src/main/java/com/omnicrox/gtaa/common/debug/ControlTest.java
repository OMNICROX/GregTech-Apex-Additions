package com.omnicrox.gtaa.common.debug;

import com.gregtechceu.gtceu.api.capability.IControllable;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.mojang.authlib.GameProfile;
import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.common.data.GTAAControlUnit;
import com.omnicrox.gtaa.common.status.Diagnosis;
import com.omnicrox.gtaa.common.status.MachineTracker;
import com.omnicrox.gtaa.common.status.control.ControlCenter;
import com.omnicrox.gtaa.common.status.control.ControlGroups;
import com.omnicrox.gtaa.common.status.control.ControlUnitMachine;
import com.omnicrox.gtaa.common.status.control.PowerUse;
import com.omnicrox.gtaa.common.status.screen.OverviewScreenBlock;
import com.omnicrox.gtaa.common.status.screen.OverviewScreenBlockEntity;
import com.omnicrox.gtaa.common.status.Teams;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.UUID;

/**
 * Dev test of the Machine Control Unit and the control screen's server side (GTAA_CONTROLTEST=1 with GTAA_FORMTEST="&lt;a&gt;;owner;auto=...,&lt;a&gt;;owner,
 * &lt;b&gt;;owner": the first machine running, the second of the same type, the third of another): who may use it, one / type /
 * group switching, a running machine finishes its run and hands out its outputs, groups survive saving, another team
 * can do nothing, the power numbers.
 */
@Mod.EventBusSubscriber(modid = GTAA.MOD_ID)
public final class ControlTest {

    private ControlTest() {}

    private static int t, fails;
    private static long recipesBefore;
    private static ServerPlayer owner, stranger;
    private static BlockPos desk;
    private static boolean stoppedClean;

    private static void check(boolean ok, String what, Object... args) {
        if (!ok) fails++;
        GTAA.LOGGER.info("[controltest] " + (ok ? "PASS " : "FAIL ") + what, args);
    }

    private static MetaMachine m(ServerLevel l, int i) {
        return MetaMachine.getMachine(l, FormTest.CTRL.get(i));
    }

    private static boolean on(ServerLevel l, int i) {
        return ((IControllable) m(l, i)).isWorkingEnabled();
    }

    private static CompoundTag op(String op) {
        CompoundTag c = new CompoundTag();
        c.putString("op", op);
        return c;
    }

    private static CompoundTag at(CompoundTag c, ServerLevel l, int i) {
        c.put("at", ControlGroups.pos(GlobalPos.of(l.dimension(), FormTest.CTRL.get(i))));
        return c;
    }

    private static CompoundTag on(CompoundTag c, boolean on) {
        c.putBoolean("on", on);
        return c;
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent event) {
        if (System.getenv("GTAA_CONTROLTEST") == null || event.phase != TickEvent.Phase.END) return;
        t++;
        try {
            run(event.getServer().overworld());
        } catch (Throwable e) {
            check(false, "exception {}", e.toString());
            GTAA.LOGGER.error("[controltest]", e);
            t = 100000;
        }
    }

    private static MetaMachine m(BlockPos p, ServerLevel l) {
        return MetaMachine.getMachine(l, p);
    }

    /** the Overview Screens of the control unit */
    private static java.util.List<BlockPos> screens(ServerLevel l) {
        java.util.List<BlockPos> out = new java.util.ArrayList<>();
        for (BlockPos p : BlockPos.betweenClosed(desk.offset(-2, 0, -2), desk.offset(2, 3, 2)))
            if (l.getBlockState(p).getBlock() instanceof OverviewScreenBlock) out.add(p.immutable());
        return out;
    }

    private static void run(ServerLevel l) {
        if (t == 200) {
            owner = FakePlayerFactory.get(l, new GameProfile(m(l, 0).getOwnerUUID(), "control_owner"));
            stranger = FakePlayerFactory.get(l, new GameProfile(UUID.fromString("00000000-0000-0000-0000-0000000000c3"), "control_stranger"));
            desk = FormTest.CTRL.get(0).above(12);
            desk = FormTest.place(l, GTAAControlUnit.MACHINE_CONTROL_UNIT.getMatchingShapes().get(0).getBlocks(), desk,
                    GTAAControlUnit.MACHINE_CONTROL_UNIT.getBlock(), java.util.Map.of());
            m(desk, l).setOwnerUUID(owner.getUUID());
            // one screen placed the wrong way round: the unit turns it when it forms
            for (BlockPos p : screens(l))
                if (p.getY() == desk.getY() + 2) l.setBlock(p, l.getBlockState(p).setValue(OverviewScreenBlock.FACING, m(desk, l).getFrontFacing().getOpposite()), 3);
            for (ServerPlayer p : new ServerPlayer[] { owner, stranger }) p.setPos(desk.getCenter().add(2, 0, 0));
        }
        if (t == 260) {
            var team = Teams.networkOfPlayer(owner.getUUID());
            check(m(desk, l) instanceof ControlUnitMachine u && u.isFormed(), "the control unit forms");
            var front = m(desk, l).getFrontFacing();
            var wall = screens(l);
            check(wall.size() == 4 && wall.stream().allMatch(p -> l.getBlockState(p).getValue(OverviewScreenBlock.FACING) == front),
                    "its {} screens all face its front ({})", wall.size(), front);
            var screen = ((OverviewScreenBlockEntity) l.getBlockEntity(wall.get(0))).origin();
            check(screen.groupWidth() == 2 && screen.groupHeight() == 2 && owner.getUUID().equals(screen.owner()),
                    "they are one {}x{} display of the unit's owner", screen.groupWidth(), screen.groupHeight());
            check(screen.settings.scale == 0, "with small text");
            check(screen.listed().size() == 3, "the display lists the 3 machines, not the unit ({})", screen.listed().size());
            check(ControlCenter.allowed(owner, desk), "the owner may use the unit");
            check(!ControlCenter.allowed(owner, desk.above(5)), "another block is no unit");
            check(!ControlCenter.allowed(owner, null), "no unit and no Configurator: refused");
            owner.setPos(desk.getCenter().add(60, 0, 0));
            check(!ControlCenter.allowed(owner, desk), "60 blocks from the unit: refused");
            check(ControlCenter.act(owner, desk, on(at(op("switch"), l, 0), false)).isEmpty() && on(l, 0), "and a click from there does nothing");
            owner.setPos(desk.getCenter().add(2, 0, 0));

            CompoundTag view = ControlCenter.view(owner, at(new CompoundTag(), l, 0));
            check(view.getList("rows", Tag.TAG_COMPOUND).size() == 3, "3 machines listed ({})", view.getList("rows", Tag.TAG_COMPOUND).size());
            check(ControlCenter.view(stranger, new CompoundTag()).getList("rows", Tag.TAG_COMPOUND).isEmpty(), "a stranger sees none of them");
            CompoundTag ask = new CompoundTag();
            ask.put("sel", ControlGroups.pos(GlobalPos.of(l.dimension(), FormTest.CTRL.get(0))));
            ask.putBoolean("diag", true);
            CompoundTag one = ControlCenter.view(owner, ask).getCompound("one");
            check(!one.getList("parts", Tag.TAG_COMPOUND).isEmpty() && !one.getList("diag", Tag.TAG_STRING).isEmpty() && one.getLong("capacity") > 0,
                    "details: {} parts, {} lines, {} EU capacity", one.getList("parts", Tag.TAG_COMPOUND).size(), one.getList("diag", Tag.TAG_STRING).size(), one.getLong("capacity"));
            check(ControlCenter.view(stranger, ask).getCompound("one").isEmpty(), "a stranger gets no details");

            RecipeLogic logic = ((IRecipeLogicMachine) m(l, 0)).getRecipeLogic();
            double[] power = PowerUse.now(team);
            check(logic.isWorking() && power[0] > 0 && power[1] == 0, "the running machine's power is counted ({} EU/t, running {})", power[0], logic.isWorking());

            ControlCenter.act(stranger, desk, on(at(op("switch"), l, 0), false));
            check(on(l, 0), "a stranger can't switch it");
            recipesBefore = MachineTracker.entry(m(l, 0)).stats.copy(m(l, 0)).recipesDone;
            String said = ControlCenter.act(owner, desk, on(at(op("switch"), l, 0), false));
            var lines = Diagnosis.of(m(l, 0));
            check(lines.stream().noneMatch(x -> x.startsWith("E")) && lines.stream().anyMatch(x -> x.contains("finishes this run")),
                    "and that is explained, not shown as a fault ({})", lines);
            check(!on(l, 0) && logic.isWorking(), "switched off while running: it is off but finishes the run (\"{}\")", said);
        }
        if (t > 260 && !stoppedClean && owner != null && ((IRecipeLogicMachine) m(l, 0)).getRecipeLogic().isSuspend()) {
            stoppedClean = true;
            long done = MachineTracker.entry(m(l, 0)).stats.copy(m(l, 0)).recipesDone;
            check(done == recipesBefore + 1, "it finished exactly the run it was in ({} -> {} recipes), stopped at tick {}", recipesBefore, done, t);
        }
        if (t == 900) {
            check(stoppedClean, "the switched-off machine stopped");
            String type = m(l, 0).getDefinition().getId().toString();
            CompoundTag sw = op("switch");
            sw.putString("type", type);
            String said = ControlCenter.act(owner, desk, on(sw, false));
            check(!on(l, 0) && !on(l, 1) && on(l, 2), "off by type: both of the type, not the third (\"{}\")", said);
            said = ControlCenter.act(owner, desk, on(sw, true));
            check(on(l, 0) && on(l, 1), "on by type (\"{}\")", said);
            check(ControlCenter.act(owner, desk, on(op("switch"), false)).startsWith("Switched off 0") && on(l, 0) && on(l, 1) && on(l, 2),
                    "a switch click without a target switches nothing");

            // a group of machines 2 and 3
            CompoundTag make = op("new");
            make.putString("name", "  Steel line ");
            ControlCenter.act(owner, desk, make);
            var team = Teams.networkOfPlayer(owner.getUUID());
            ControlGroups groups = ControlGroups.get(l.getServer());
            ControlGroups.Group g = groups.of(team).get(groups.of(team).size() - 1);
            for (int i = 1; i <= 2; i++) {
                CompoundTag add = at(op("member"), l, i);
                add.putInt("id", g.id);
                add.putBoolean("in", true);
                ControlCenter.act(stranger, desk, add);
                check(g.members.size() == i - 1, "a stranger can't add to the group");
                ControlCenter.act(owner, desk, add);
            }
            CompoundTag bad = op("member");
            bad.put("at", ControlGroups.pos(GlobalPos.of(l.dimension(), desk)));
            bad.putInt("id", g.id);
            bad.putBoolean("in", true);
            ControlCenter.act(owner, desk, bad);
            check(g.name.equals("Steel line") && g.members.size() == 2, "group \"{}\" with {} machines, only real controllers", g.name, g.members.size());
            CompoundTag byGroup = op("switch");
            byGroup.putInt("group", g.id);
            ControlCenter.act(stranger, desk, on(byGroup, false));
            check(on(l, 1) && on(l, 2), "a stranger can't switch the group");
            ControlCenter.act(owner, desk, on(byGroup, false));
            check(on(l, 0) && !on(l, 1) && !on(l, 2), "off by group: only its machines");
            ControlCenter.act(owner, desk, on(byGroup, true));
            check(on(l, 1) && on(l, 2), "on by group");
            ControlGroups again = ControlGroups.load(groups.save(new CompoundTag()));
            var back = again.find(team, g.id);
            check(back != null && back.name.equals(g.name) && back.members.equals(g.members), "groups are the same after saving and loading");
            check(again.create(team, "x").id != g.id, "a new group never reuses an id");

            double[][] past = PowerUse.history(team, PowerUse.POINTS);
            check(past[0].length > 1 && java.util.Arrays.stream(past[0]).max().orElse(0) > 0, "the power history saw it run ({} points)", past[0].length);

            // break the second machine (a casing sits behind a blast furnace's controller): it can't be switched, the third can
            l.setBlock(FormTest.CTRL.get(1).relative(m(l, 1).getFrontFacing().getOpposite()), Blocks.AIR.defaultBlockState(), 3);
        }
        if (t == 1000) {
            var team = Teams.networkOfPlayer(owner.getUUID());
            ControlGroups groups = ControlGroups.get(l.getServer());
            ControlGroups.Group g = groups.of(team).get(groups.of(team).size() - 1);
            CompoundTag byGroup = op("switch");
            byGroup.putInt("group", g.id);
            String said = ControlCenter.act(owner, desk, on(byGroup, false));
            check(on(l, 1) && !on(l, 2) && said.contains("1 not built completely"), "a broken machine in the group is left out and named (\"{}\")", said);
            CompoundTag del = op("delete");
            del.putInt("id", g.id);
            ControlCenter.act(stranger, desk, del);
            check(groups.find(team, g.id) != null, "a stranger can't delete the group");
            ControlCenter.act(owner, desk, del);
            check(groups.find(team, g.id) == null, "the owner can");
            l.setBlock(screens(l).get(0), Blocks.AIR.defaultBlockState(), 3);
        }
        if (t == 1060) {
            check(!((ControlUnitMachine) m(desk, l)).isFormed() && !ControlCenter.allowed(owner, desk), "a unit with a screen missing is refused");
            GTAA.LOGGER.info("[controltest] done: {} failures", fails);
        }
    }
}
