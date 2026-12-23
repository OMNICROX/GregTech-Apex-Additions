package com.omnicrox.gtaa.common.status;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.server.ServerLifecycleHooks;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Every loaded multiblock controller on the server, by team, with what it is doing and how it has been doing.
 *
 * <p>Nothing here polls machines. GTCEu tells us when a machine loads, unloads, forms, breaks, changes status or
 * finishes a recipe (mixins on MetaMachine, MultiblockControllerMachine and RecipeLogic); those calls only mark the
 * machine. Once a second the marked ones are looked at: their state is worked out, the team's version goes up when a
 * state changed (screens re-send only then), and alerts go out for problems that lasted 5 seconds.
 */
public final class MachineTracker {

    private MachineTracker() {}

    private static final Map<MetaMachine, Entry> ENTRIES = Collections.synchronizedMap(new IdentityHashMap<>());
    private static final Map<UUID, Set<MetaMachine>> BY_TEAM = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> VERSION = new ConcurrentHashMap<>();
    private static final Set<Entry> DIRTY = ConcurrentHashMap.newKeySet();
    /** machines that run from their own tick (IStatusSource): looked at every second, no event tells us they changed */
    private static final Set<Entry> SELF_RUN = ConcurrentHashMap.newKeySet();
    /** alerts are worth sending only after a problem lasted this long (ticks) */
    private static final int ALERT_DELAY = 100, ALERT_REPEAT = 1200;

    public static void register() {
        MinecraftForge.EVENT_BUS.register(MachineTracker.class);
    }

    /** one tracked controller */
    public static final class Entry {
        public final MetaMachine machine;
        @Nullable UUID team;
        public MachineState state = MachineState.IDLE;
        public boolean powerFailed;
        @Nullable Component lastWait;
        long problemSince = -1, lastAlert = -ALERT_REPEAT;
        public final Stats stats = new Stats();

        Entry(MetaMachine machine) {
            this.machine = machine;
        }

        @Nullable
        public UUID team() {
            return team;
        }
    }

    /** for tests: how many controllers are tracked, and their teams */
    public static String debug() {
        StringBuilder b = new StringBuilder(ENTRIES.size() + " tracked");
        synchronized (ENTRIES) {
            for (Entry e : ENTRIES.values())
                b.append("; ").append(e.machine.getDefinition().getId().getPath()).append(" team=").append(e.team)
                        .append(" owner=").append(e.machine.getOwnerUUID()).append(" state=").append(e.state);
        }
        return b.toString();
    }

    /** how many controllers are tracked (the /gtaa report counts them in single player) */
    public static int count() {
        return ENTRIES.size();
    }

    @Nullable
    public static Entry entry(MetaMachine machine) {
        return ENTRIES.get(machine);
    }

    // ---------------------------------------------------------------- hooks (called from the mixins)

    public static void load(MetaMachine machine) {
        if (machine.isRemote() || !(machine instanceof IMultiController)) return;
        if (machine instanceof com.omnicrox.gtaa.common.status.control.ControlUnitMachine) return; // it lists the others, not itself
        Entry e = ENTRIES.computeIfAbsent(machine, Entry::new);
        e.team = Teams.networkOf(machine);
        if (e.team != null) BY_TEAM.computeIfAbsent(e.team, k -> ConcurrentHashMap.newKeySet()).add(machine);
        e.stats.start(now());
        if (machine instanceof IStatusSource) SELF_RUN.add(e);
        mark(e);
    }

    public static void unload(MetaMachine machine) {
        if (machine.isRemote()) return;
        Entry e = ENTRIES.remove(machine);
        if (e == null) return;
        DIRTY.remove(e);
        SELF_RUN.remove(e);
        if (e.team != null) {
            Set<MetaMachine> s = BY_TEAM.get(e.team);
            if (s != null) s.remove(machine);
            bump(e.team);
        }
    }

    /** placed (the owner is set after the machine loaded) or handed to someone else: file it under the new team */
    public static void ownerChanged(MetaMachine machine) {
        if (machine.isRemote()) return;
        Entry e = ENTRIES.get(machine);
        if (e == null) return;
        java.util.UUID team = Teams.networkOf(machine);
        if (Objects.equals(team, e.team)) return;
        if (e.team != null) {
            Set<MetaMachine> s = BY_TEAM.get(e.team);
            if (s != null) s.remove(machine);
            bump(e.team);
        }
        e.team = team;
        if (team != null) BY_TEAM.computeIfAbsent(team, k -> ConcurrentHashMap.newKeySet()).add(machine);
        bump(team);
        mark(e);
    }

    /** formed, broken, switched on or off: look at it again */
    public static void changed(MetaMachine machine) {
        Entry e = ENTRIES.get(machine);
        if (e != null) mark(e);
    }

    public static void status(RecipeLogic logic, RecipeLogic.Status from, RecipeLogic.Status to) {
        MetaMachine m = logic.machine.self();
        Entry e = ENTRIES.get(m);
        if (e == null) return;
        long now = now();
        if (to == RecipeLogic.Status.SUSPEND && from == RecipeLogic.Status.WAITING
                && MachineStatus.classify(e.lastWait, MachineState.WAITING) == MachineState.NO_POWER)
            e.powerFailed = true;
        else if (to != RecipeLogic.Status.SUSPEND) e.powerFailed = false;
        if (to == RecipeLogic.Status.WORKING) e.stats.workStart(now);
        else if (from == RecipeLogic.Status.WORKING) e.stats.workStop(now);
        mark(e);
    }

    public static void waiting(RecipeLogic logic, @Nullable Component reason) {
        Entry e = ENTRIES.get(logic.machine.self());
        if (e == null || Objects.equals(e.lastWait, reason)) return;
        e.lastWait = reason;
        mark(e);
    }

    public static void finished(RecipeLogic logic, @Nullable GTRecipe recipe) {
        Entry e = ENTRIES.get(logic.machine.self());
        if (e != null && recipe != null) e.stats.recipe(recipe, now());
    }

    private static void mark(Entry e) {
        DIRTY.add(e);
    }

    private static void bump(@Nullable UUID team) {
        if (team != null) VERSION.merge(team, 1, Integer::sum);
    }

    // ---------------------------------------------------------------- queries

    /** goes up whenever a machine of the team appears, disappears or changes state */
    public static int version(@Nullable UUID team) {
        return team == null ? 0 : VERSION.getOrDefault(team, 0);
    }

    /** every team that has (or had) a loaded controller */
    public static Set<UUID> teams() {
        return BY_TEAM.keySet();
    }

    /** the team's loaded controllers (a copy) */
    public static List<MetaMachine> machines(@Nullable UUID team) {
        if (team == null) return List.of();
        Set<MetaMachine> s = BY_TEAM.get(team);
        if (s == null) return List.of();
        List<MetaMachine> out = new ArrayList<>();
        for (MetaMachine m : s) if (!m.isInValid()) out.add(m);
        return out;
    }

    /** the team's machine whose problem started last, or null when nothing of theirs has a problem */
    @Nullable
    public static MetaMachine latestProblem(@Nullable UUID team) {
        if (team == null) return null;
        Entry best = null;
        for (Entry e : ENTRIES.values()) {
            if (!team.equals(e.team) || !e.state.problem || e.machine.isInValid()) continue;
            if (best == null || e.problemSince > best.problemSince) best = e;
        }
        return best == null ? null : best.machine;
    }

    public static List<MachineStatus> statuses(@Nullable UUID team) {
        List<MachineStatus> out = new ArrayList<>();
        for (MetaMachine m : machines(team)) {
            try {
                out.add(MachineStatus.of(m));
            } catch (Throwable ignored) {}
        }
        return out;
    }

    private static long now() {
        MinecraftServer s = ServerLifecycleHooks.getCurrentServer();
        return s == null ? 0 : s.getTickCount();
    }

    // ---------------------------------------------------------------- once a second

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.getServer().getTickCount() % 20 != 0) return;
        long now = event.getServer().getTickCount();
        DIRTY.addAll(SELF_RUN);
        if (!DIRTY.isEmpty()) {
            List<Entry> work = new ArrayList<>(DIRTY);
            DIRTY.clear();
            for (Entry e : work) {
                if (e.machine.isInValid()) continue;
                if (e.team == null) {
                    // placed just now: the owner is set after the machine loaded
                    e.team = Teams.networkOf(e.machine);
                    if (e.team != null) {
                        BY_TEAM.computeIfAbsent(e.team, k -> ConcurrentHashMap.newKeySet()).add(e.machine);
                        bump(e.team);
                    }
                }
                MachineState s;
                try {
                    s = MachineStatus.of(e.machine).state();
                } catch (Throwable t) {
                    continue;
                }
                if (s != e.state) {
                    e.state = s;
                    bump(e.team);
                    e.problemSince = s.problem ? now : -1;
                }
                if (e.problemSince >= 0) DIRTY_PROBLEMS.add(e);
            }
        }
        // problems that lasted ALERT_DELAY ticks go out as alerts, once a minute at most per machine
        if (!DIRTY_PROBLEMS.isEmpty()) {
            for (var it = DIRTY_PROBLEMS.iterator(); it.hasNext(); ) {
                Entry e = it.next();
                if (e.problemSince < 0 || !e.state.problem || e.machine.isInValid()) {
                    it.remove();
                    continue;
                }
                if (now - e.problemSince < ALERT_DELAY) continue;
                it.remove();
                if (now - e.lastAlert < ALERT_REPEAT) continue;
                e.lastAlert = now;
                alert(event.getServer(), e);
            }
        }
    }

    private static final Set<Entry> DIRTY_PROBLEMS = ConcurrentHashMap.newKeySet();

    private static void alert(MinecraftServer server, Entry e) {
        if (e.team == null) return;
        MachineStatus status;
        try {
            status = MachineStatus.of(e.machine);
        } catch (Throwable t) {
            return;
        }
        if (!status.state().problem) return;
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            if (!e.team.equals(Teams.networkOfPlayer(p.getUUID()))) continue;
            com.omnicrox.gtaa.common.network.GTAANetwork.send(p, new StatusPackets.Alert(status));
        }
    }

    // ---------------------------------------------------------------- stats

    /**
     * How a machine has been doing over the last ten minutes, by minute: recipes, items and fluid made, EU used and
     * time spent running. Kept in memory only (a reload starts over).
     */
    public static final class Stats {
        public static final int MINUTES = 10;
        long started;
        long recipes;
        final long[] items = new long[MINUTES], fluid = new long[MINUTES], eu = new long[MINUTES];
        final int[] working = new int[MINUTES];
        long bucketMinute = -1;
        long workingSince = -1;

        // filled in for snapshots
        public long recipesDone;
        public float uptime, itemsPerMinute, fluidPerMinute;
        public long euPerTick;
        public long[] itemHistory = new long[MINUTES];
        public float[] uptimeHistory = new float[MINUTES];

        void start(long now) {
            if (started == 0) started = now;
        }

        private int bucket(long now) {
            long minute = now / 1200;
            if (bucketMinute < 0) bucketMinute = minute;
            while (bucketMinute < minute) {
                bucketMinute++;
                int i = (int) (bucketMinute % MINUTES);
                items[i] = 0;
                fluid[i] = 0;
                eu[i] = 0;
                working[i] = 0;
            }
            return (int) (minute % MINUTES);
        }

        synchronized void recipe(GTRecipe r, long now) {
            int b = bucket(now);
            recipes++;
            try {
                long n = 0, f = 0;
                for (ItemStack s : RecipeHelper.getOutputItems(r)) n += s.getCount();
                for (FluidStack s : RecipeHelper.getOutputFluids(r)) f += s.getAmount();
                items[b] += n;
                fluid[b] += f;
                var e = RecipeHelper.getRealEUtWithIO(r);
                if (e.isInput()) eu[b] += e.stack().getTotalEU() * Math.max(1, r.duration);
            } catch (Throwable ignored) {}
        }

        synchronized void workStart(long now) {
            if (workingSince < 0) workingSince = now;
        }

        synchronized void workStop(long now) {
            if (workingSince < 0) return;
            addWorking(workingSince, now);
            workingSince = -1;
        }

        private void addWorking(long from, long to) {
            // spread over the minutes it covers
            long t = Math.max(from, to - MINUTES * 1200L);
            while (t < to) {
                long minuteEnd = (t / 1200 + 1) * 1200;
                long end = Math.min(to, minuteEnd);
                bucket(t);
                working[(int) ((t / 1200) % MINUTES)] += (int) (end - t);
                t = end;
            }
            bucket(to);
        }

        /** a snapshot with the per-minute numbers worked out (includes a run that is still going) */
        public synchronized Stats copy(MetaMachine machine) {
            long now = now();
            if (workingSince >= 0) {
                addWorking(workingSince, now);
                workingSince = now;
            }
            int cur = bucket(now);
            Stats s = new Stats();
            s.recipesDone = recipes;
            long span = Math.max(1, Math.min(MINUTES * 1200L, now - started));
            long work = 0, it = 0, fl = 0, energy = 0;
            for (int i = 0; i < MINUTES; i++) {
                work += working[i];
                it += items[i];
                fl += fluid[i];
                energy += eu[i];
            }
            float minutes = span / 1200f;
            s.uptime = Math.min(1f, work / (float) span);
            s.itemsPerMinute = it / Math.max(1f / 60f, minutes);
            s.fluidPerMinute = fl / Math.max(1f / 60f, minutes);
            s.euPerTick = energy / span;
            for (int k = 0; k < MINUTES; k++) {
                int i = (int) Math.floorMod(cur - (MINUTES - 1 - k), MINUTES);
                s.itemHistory[k] = items[i];
                long full = k == MINUTES - 1 ? Math.max(1, now % 1200) : 1200;
                s.uptimeHistory[k] = Math.min(1f, working[i] / (float) full);
            }
            return s;
        }

        public CompoundTag save() {
            CompoundTag t = new CompoundTag();
            t.putLong("r", recipesDone);
            t.putFloat("u", uptime);
            t.putFloat("i", itemsPerMinute);
            t.putFloat("f", fluidPerMinute);
            t.putLong("e", euPerTick);
            t.putLongArray("ih", itemHistory);
            int[] uh = new int[MINUTES];
            for (int i = 0; i < MINUTES; i++) uh[i] = Math.round(uptimeHistory[i] * 1000);
            t.putIntArray("uh", uh);
            return t;
        }

        public static Stats load(CompoundTag t) {
            Stats s = new Stats();
            s.recipesDone = t.getLong("r");
            s.uptime = t.getFloat("u");
            s.itemsPerMinute = t.getFloat("i");
            s.fluidPerMinute = t.getFloat("f");
            s.euPerTick = t.getLong("e");
            long[] ih = t.getLongArray("ih");
            if (ih.length == MINUTES) s.itemHistory = ih;
            int[] uh = t.getIntArray("uh");
            if (uh.length == MINUTES) for (int i = 0; i < MINUTES; i++) s.uptimeHistory[i] = uh[i] / 1000f;
            return s;
        }
    }
}
