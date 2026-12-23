package com.omnicrox.gtaa.common.status.control;

import com.gregtechceu.gtceu.api.capability.IControllable;
import com.gregtechceu.gtceu.api.capability.IEnergyContainer;
import com.gregtechceu.gtceu.api.gui.factory.MachineUIFactory;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.IUIMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.omnicrox.gtaa.common.status.Teams;
import com.omnicrox.gtaa.common.gui.gtnh.GtnhPartsList;
import com.omnicrox.gtaa.common.network.GTAANetwork;
import com.omnicrox.gtaa.common.status.Diagnosis;
import com.omnicrox.gtaa.common.status.MachineState;
import com.omnicrox.gtaa.common.status.MachineStatus;
import com.omnicrox.gtaa.common.status.MachineTracker;
import com.omnicrox.gtaa.common.status.StatusPackets;
import com.omnicrox.gtaa.common.status.screen.OverviewScreenBlockEntity;
import com.omnicrox.gtaa.config.GTAACommonConfig;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Server side of the control screen (Machine Control Unit, a click on an Overview Screen, the Machine Overview's
 * Control button): what it shows, and switching the team's multiblocks on and off one by one, by type or by group.
 *
 * <p>Off means GregTech's own power button: a machine in the middle of a run finishes it first, so nothing is lost.
 */
public final class ControlCenter {

    private ControlCenter() {}

    /** how far from the station / screen the player may be while using it */
    private static final int REACH = 32;
    /** without a station, and without Remote Access on the Configurator, only machines this close can be switched */
    private static final int NEAR = 48;

    public static boolean enabled() {
        try {
            return GTAACommonConfig.CONTROL_SCREEN.get();
        } catch (IllegalStateException e) {
            return true;
        }
    }

    // ---------------------------------------------------------------- access

    /** desk = the Machine Control Unit or Overview Screen it was opened from, null = the Configurator in the inventory */
    public static boolean allowed(ServerPlayer p, @Nullable BlockPos desk) {
        if (!enabled()) return false;
        if (desk == null) return StatusPackets.Overviews.carries(p);
        if (!p.level().isLoaded(desk) || p.distanceToSqr(desk.getCenter()) > REACH * REACH) return false;
        if (MetaMachine.getMachine(p.level(), desk) instanceof ControlUnitMachine unit) return unit.isFormed();
        if (!(p.level().getBlockEntity(desk) instanceof OverviewScreenBlockEntity be)) return false;
        UUID team = be.origin().team();
        return team != null && team.equals(Teams.networkOfPlayer(p.getUUID()));
    }

    private static boolean reaches(ServerPlayer p, @Nullable BlockPos desk, MetaMachine m) {
        return desk != null || StatusPackets.Overviews.remote(p)
                || m.getLevel() == p.level() && p.distanceToSqr(m.getPos().getCenter()) <= NEAR * NEAR;
    }

    /** the team's loaded controller at a position, or null */
    @Nullable
    private static MetaMachine machine(MinecraftServer server, @Nullable UUID team, @Nullable GlobalPos at) {
        if (team == null || at == null) return null;
        ServerLevel l = server.getLevel(at.dimension());
        if (l == null || !l.isLoaded(at.pos())) return null;
        MetaMachine m = MetaMachine.getMachine(l, at.pos());
        return m instanceof IMultiController && !(m instanceof ControlUnitMachine) && team.equals(Teams.networkOf(m)) ? m : null;
    }

    private static GlobalPos where(MetaMachine m) {
        return GlobalPos.of(m.getLevel().dimension(), m.getPos());
    }

    // ---------------------------------------------------------------- what the screen shows

    public static void open(ServerPlayer p, @Nullable BlockPos desk, @Nullable GlobalPos select) {
        CompoundTag ask = new CompoundTag();
        if (select != null) ask.put("sel", ControlGroups.pos(select));
        ask.putBoolean("diag", true);
        send(p, desk, ask, true, "");
    }

    static void send(ServerPlayer p, @Nullable BlockPos desk, CompoundTag ask, boolean open, String message) {
        if (!allowed(p, desk)) return;
        CompoundTag t = view(p, ask);
        if (desk != null) t.putLong("desk", desk.asLong());
        if (!message.isEmpty()) t.putString("msg", message);
        GTAANetwork.send(p, new ControlPackets.View(t, open));
    }

    /** ask: "sel" = the machine to describe, "diag" = with its What's wrong lines, "power" = samples of history wanted */
    public static CompoundTag view(ServerPlayer p, CompoundTag ask) {
        CompoundTag t = new CompoundTag();
        UUID team = Teams.networkOfPlayer(p.getUUID());
        ListTag rows = new ListTag();
        for (MetaMachine m : MachineTracker.machines(team)) {
            if (m.getLevel() == null) continue;
            try {
                rows.add(row(m));
            } catch (Throwable ignored) {} // one broken machine must not hide the others
        }
        t.put("rows", rows);
        if (team == null) return t;

        ListTag groups = new ListTag();
        for (ControlGroups.Group g : ControlGroups.get(p.server).of(team)) {
            CompoundTag c = new CompoundTag();
            c.putInt("id", g.id);
            c.putString("name", g.name);
            ListTag members = new ListTag();
            for (GlobalPos pos : g.members) members.add(ControlGroups.pos(pos));
            c.put("members", members);
            groups.add(c);
        }
        t.put("groups", groups);

        GlobalPos sel = ask.contains("sel") ? ControlGroups.pos(ask.getCompound("sel")) : null;
        MetaMachine m = machine(p.server, team, sel);
        if (m != null) t.put("one", details(m, ask.getBoolean("diag")));

        if (ask.contains("power")) {
            double[][] h = PowerUse.history(team, Math.max(2, Math.min(PowerUse.POINTS, ask.getInt("power"))));
            t.put("used", doubles(h[0]));
            t.put("made", doubles(h[1]));
        }
        return t;
    }

    private static CompoundTag row(MetaMachine m) {
        MachineStatus s = MachineStatus.of(m);
        CompoundTag r = ControlGroups.pos(where(m));
        r.putString("t", s.machineId());
        r.putString("i", s.itemId());
        r.putString("n", Component.Serializer.toJson(s.name()));
        r.putByte("s", (byte) s.state().ordinal());
        if (s.state() == MachineState.RUNNING) {
            r.putInt("pr", s.progress());
            r.putInt("du", s.duration());
            r.putLong("eu", s.eut());
        } else r.putString("r", Component.Serializer.toJson(s.reason()));
        r.putBoolean("on", !(m instanceof IControllable c) || c.isWorkingEnabled());
        r.putBoolean("sw", switchable(m));
        return r;
    }

    private static CompoundTag details(MetaMachine m, boolean diagnosis) {
        CompoundTag d = ControlGroups.pos(where(m));
        d.put("status", MachineStatus.of(m).save());
        if (m instanceof IMultiController c && c.isFormed()) d.put("parts", GtnhPartsList.tag(c).getList("rows", Tag.TAG_COMPOUND));
        if (m instanceof WorkableElectricMultiblockMachine w && w.isFormed()) {
            IEnergyContainer e = w.getEnergyContainer();
            if (e != null) {
                d.putLong("stored", e.getEnergyStored());
                d.putLong("capacity", e.getEnergyCapacity());
            }
        }
        if (diagnosis) {
            ListTag l = new ListTag();
            for (String line : Diagnosis.of(m)) l.add(StringTag.valueOf(line));
            d.put("diag", l);
        }
        return d;
    }

    private static ListTag doubles(double[] v) {
        ListTag l = new ListTag();
        for (double x : v) l.add(net.minecraft.nbt.DoubleTag.valueOf(x));
        return l;
    }

    // ---------------------------------------------------------------- switching

    private static boolean switchable(MetaMachine m) {
        return m instanceof IControllable && m instanceof IMultiController c && c.isFormed();
    }

    /** the power button; false when it was already so or the machine has none */
    public static boolean set(MetaMachine m, boolean on) {
        if (!switchable(m)) return false;
        IControllable c = (IControllable) m;
        if (c.isWorkingEnabled() == on) return false;
        c.setWorkingEnabled(on);
        MachineTracker.changed(m);
        return true;
    }

    /** the machines a click means: one ("at"), a type ("type"), a group ("group") or all of the team's */
    private static List<GlobalPos> targets(ServerPlayer p, UUID team, CompoundTag act) {
        if (act.contains("at")) {
            GlobalPos one = ControlGroups.pos(act.getCompound("at"));
            return one == null ? List.of() : List.of(one);
        }
        if (act.contains("group")) {
            ControlGroups.Group g = ControlGroups.get(p.server).find(team, act.getInt("group"));
            return g == null ? List.of() : new ArrayList<>(g.members);
        }
        List<GlobalPos> out = new ArrayList<>();
        String type = act.getString("type");
        if (type.isEmpty() && !act.getBoolean("all")) return out;
        for (MetaMachine m : MachineTracker.machines(team))
            if (m.getLevel() != null && (type.isEmpty() || type.equals(m.getDefinition().getId().toString()))) out.add(where(m));
        return out;
    }

    /** a click in the screen; returns the line shown at its bottom ("" = nothing to say) */
    public static String act(ServerPlayer p, @Nullable BlockPos desk, CompoundTag act) {
        UUID team = Teams.networkOfPlayer(p.getUUID());
        if (team == null || !allowed(p, desk)) return "";
        ControlGroups groups = ControlGroups.get(p.server);
        switch (act.getString("op")) {
            case "switch" -> {
                return switchAll(p, desk, team, targets(p, team, act), act.getBoolean("on"));
            }
            case "point", "open", "lock" -> {
                MetaMachine m = machine(p.server, team, ControlGroups.pos(act.getCompound("at")));
                if (m == null) return "That machine isn't loaded.";
                if (act.getString("op").equals("point")) {
                    BlockPos at = act.contains("part") ? BlockPos.of(act.getLong("part")) : m.getPos();
                    GTAANetwork.send(p, new StatusPackets.Highlight(m.getLevel().dimension().location(), List.of(at), 0xFF55FFFF, 30, true));
                    return "Marked in the world for 30 seconds.";
                }
                if (!reaches(p, desk, m)) return TOO_FAR;
                if (act.getString("op").equals("lock"))
                    return ((ServerLevel) m.getLevel()).mayInteract(p, m.getPos()) ? StatusPackets.Overviews.toggleLock(m) : "";
                int view = p.server.getPlayerList().getViewDistance() * 16;
                if (m.getLevel() != p.level() || Math.abs(m.getPos().getX() - p.getX()) > view || Math.abs(m.getPos().getZ() - p.getZ()) > view)
                    return "Its own screen only opens within view distance.";
                if (!(m instanceof IUIMachine ui)) return "It has no screen.";
                MachineUIFactory.INSTANCE.openUI(m, p);
                return "";
            }
            case "new" -> {
                ControlGroups.Group g = groups.create(team, act.getString("name"));
                return g == null ? "A team can have " + ControlGroups.MAX_GROUPS + " groups." : "Made the group \"" + g.name + "\".";
            }
        }
        ControlGroups.Group g = groups.find(team, act.getInt("id"));
        if (g == null) return "";
        switch (act.getString("op")) {
            case "rename" -> groups.rename(g, act.getString("name"));
            case "delete" -> {
                groups.delete(team, g);
                return "Deleted the group \"" + g.name + "\". Its machines are untouched.";
            }
            case "member" -> {
                boolean in = act.getBoolean("in");
                for (GlobalPos at : targets(p, team, act)) {
                    if (in && machine(p.server, team, at) == null) continue;
                    if (!groups.member(g, at, in) && in && g.members.size() >= ControlGroups.MAX_MEMBERS)
                        return "A group holds up to " + ControlGroups.MAX_MEMBERS + " machines.";
                }
            }
        }
        return "";
    }

    private static final String TOO_FAR = "Too far away: use a Machine Control Unit, or the Remote Access upgrade on the Configurator.";

    private static String switchAll(ServerPlayer p, @Nullable BlockPos desk, UUID team, List<GlobalPos> targets, boolean on) {
        int done = 0, running = 0, already = 0, unloaded = 0, unformed = 0, far = 0;
        Set<GlobalPos> once = new LinkedHashSet<>(targets);
        for (GlobalPos at : once) {
            MetaMachine m = machine(p.server, team, at);
            if (m == null) unloaded++;
            else if (!switchable(m)) unformed++;
            else if (!reaches(p, desk, m) || !((ServerLevel) m.getLevel()).mayInteract(p, m.getPos())) far++;
            else {
                boolean busy = MachineStatus.of(m).state() == MachineState.RUNNING;
                if (!set(m, on)) already++;
                else {
                    done++;
                    if (busy) running++;
                }
            }
        }
        if (once.size() == 1 && far == 1) return TOO_FAR;
        List<String> say = new ArrayList<>();
        if (done > 0 || already == 0) say.add("Switched " + (on ? "on " : "off ") + done + (done == 1 ? " machine" : " machines"));
        if (!on && running > 0) say.add(running + (running == 1 ? " finishes its run first" : " finish their run first"));
        if (already > 0) say.add(already + " already " + (on ? "on" : "off"));
        if (unformed > 0) say.add(unformed + " not built completely");
        if (unloaded > 0) say.add(unloaded + " not loaded");
        if (far > 0) say.add(far + " out of reach");
        return String.join(", ", say) + ".";
    }
}
