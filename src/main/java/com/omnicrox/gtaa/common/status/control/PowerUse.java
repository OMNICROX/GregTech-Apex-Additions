package com.omnicrox.gtaa.common.status.control;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.omnicrox.gtaa.common.status.MachineState;
import com.omnicrox.gtaa.common.status.MachineStatus;
import com.omnicrox.gtaa.common.status.MachineTracker;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * How much power each team's multiblocks take and make, now and over the last hour (one sample every
 * {@link #SECONDS} s, in memory only). Only multiblocks: single-block machines are not tracked.
 */
public final class PowerUse {

    private PowerUse() {}

    public static final int SECONDS = 5, POINTS = 3600 / SECONDS;

    /** a ring of samples */
    private static final class Track {
        final double[] used = new double[POINTS], made = new double[POINTS];
        int next, count;

        void add(double u, double m) {
            used[next] = u;
            made[next] = m;
            next = (next + 1) % POINTS;
            count = Math.min(POINTS, count + 1);
        }

        double[] last(double[] v, int n) {
            n = Math.min(n, count);
            double[] out = new double[n];
            for (int i = 0; i < n; i++) out[i] = v[Math.floorMod(next - n + i, POINTS)];
            return out;
        }
    }

    private static final Map<UUID, Track> TRACKS = new HashMap<>();

    public static void register() {
        MinecraftForge.EVENT_BUS.register(PowerUse.class);
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.getServer().getTickCount() % (20 * SECONDS) != 0 || !ControlCenter.enabled()) return;
        for (UUID team : MachineTracker.teams()) {
            double[] now = now(team);
            TRACKS.computeIfAbsent(team, k -> new Track()).add(now[0], now[1]);
        }
    }

    @SubscribeEvent
    public static void onStopped(ServerStoppedEvent event) {
        TRACKS.clear();
    }

    /** EU/t the team's running multiblocks take and make right now */
    public static double[] now(UUID team) {
        double used = 0, made = 0;
        for (MetaMachine m : MachineTracker.machines(team)) {
            MachineTracker.Entry e = MachineTracker.entry(m);
            if (e == null || e.state != MachineState.RUNNING) continue;
            long eut = MachineStatus.eut(m);
            if (eut > 0) used += eut;
            else made -= eut;
        }
        return new double[] { used, made };
    }

    /** the last samples, oldest first: [0] taken, [1] made */
    public static double[][] history(UUID team, int samples) {
        Track t = TRACKS.get(team);
        if (t == null) return new double[2][0];
        return new double[][] { t.last(t.used, samples), t.last(t.made, samples) };
    }
}
