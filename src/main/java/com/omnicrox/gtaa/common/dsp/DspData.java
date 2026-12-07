package com.omnicrox.gtaa.common.dsp;

import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.config.GTAACommonConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/**
 * The Dyson Spheres, one per owner and star system, after Twist Space Technology's DSP_DataCell /
 * DSP_WorldSavedData / DSP_SolarSailDecreaser (GPL-3.0, by Nxer).
 * <ul>
 * <li>power points = solar sail power point x sails x (nodes + 1)^0.8</li>
 * <li>a sphere holds 2048 + 256 per node sails; every 30 minutes there is a 1 in 5000 chance that each sphere has a
 * 1 in 4 chance of losing half of the sails it can't hold</li>
 * <li>Ray Receiving Stations reserve power points while they run; that reservation is not saved, the stations take
 * it again when they start</li>
 * </ul>
 */
@Mod.EventBusSubscriber(modid = GTAA.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class DspData extends SavedData {

    public static final long SAILS_HELD_DEFAULT = 2048;
    public static final long SAILS_HELD_PER_NODE = 256;

    public static final class Sphere {
        public final UUID owner;
        public final DspLocation.Galaxy galaxy;
        long sails;
        long nodes;
        /** power points reserved by running receivers, by receiver position + dimension */
        final Map<String, Long> reserved = new HashMap<>();

        Sphere(UUID owner, DspLocation.Galaxy galaxy) {
            this.owner = owner;
            this.galaxy = galaxy;
        }

        public long sails() {
            return sails;
        }

        public long nodes() {
            return nodes;
        }

        public long maxPowerPoints() {
            double v = (double) sails * solarSailPowerPoint() * Math.pow(nodes + 1, 0.8);
            return v >= Long.MAX_VALUE ? Long.MAX_VALUE : (long) v;
        }

        public long reservedPowerPoints() {
            long sum = 0;
            for (long v : reserved.values()) sum = saturatedAdd(sum, v);
            return sum;
        }

        /** power points not reserved by any receiver except {@code except} */
        public long freePowerPoints(String except) {
            long sum = 0;
            for (var e : reserved.entrySet()) if (!e.getKey().equals(except)) sum = saturatedAdd(sum, e.getValue());
            return Math.max(0, maxPowerPoints() - sum);
        }

        /** sails above what the nodes can hold (negative: room left) */
        public long excessSails() {
            return sails - SAILS_HELD_DEFAULT - SAILS_HELD_PER_NODE * nodes;
        }
    }

    private final Map<String, Sphere> spheres = new HashMap<>();

    public static long solarSailPowerPoint() {
        return GTAACommonConfig.DSP_SAIL_POWER_POINT.get();
    }

    public static long saturatedAdd(long a, long b) {
        long r = a + b;
        return ((a ^ r) & (b ^ r)) < 0 ? Long.MAX_VALUE : r;
    }

    private static String key(UUID owner, DspLocation.Galaxy galaxy) {
        return owner + "|" + galaxy.name();
    }

    public static DspData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(DspData::load, DspData::new, "gtapexadditions_dyson_spheres");
    }

    public static Sphere sphere(MinecraftServer server, UUID owner, DspLocation.Galaxy galaxy) {
        DspData d = get(server);
        return d.spheres.computeIfAbsent(key(owner, galaxy), k -> {
            d.setDirty();
            return new Sphere(owner, galaxy);
        });
    }

    public static void addSails(MinecraftServer server, Sphere s, long n) {
        s.sails = Math.max(0, saturatedAdd(s.sails, n));
        get(server).setDirty();
    }

    public static void addNodes(MinecraftServer server, Sphere s, long n) {
        s.nodes = Math.max(0, saturatedAdd(s.nodes, n));
        get(server).setDirty();
    }

    /** reserves up to {@code want} power points for a receiver; returns what it got */
    public static long reserve(Sphere s, String receiver, long want) {
        long got = Math.max(0, Math.min(want, s.freePowerPoints(receiver)));
        if (got > 0) s.reserved.put(receiver, got);
        else s.reserved.remove(receiver);
        return got;
    }

    public static void release(Sphere s, String receiver) {
        s.reserved.remove(receiver);
    }

    // ---------------- save ----------------

    static DspData load(CompoundTag tag) {
        DspData d = new DspData();
        for (Tag t : tag.getList("spheres", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            DspLocation.Galaxy g;
            try {
                g = DspLocation.Galaxy.valueOf(c.getString("galaxy"));
            } catch (IllegalArgumentException e) {
                continue;
            }
            Sphere s = new Sphere(c.getUUID("owner"), g);
            s.sails = c.getLong("sails");
            s.nodes = c.getLong("nodes");
            d.spheres.put(key(s.owner, g), s);
        }
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (Sphere s : spheres.values()) {
            CompoundTag c = new CompoundTag();
            c.putUUID("owner", s.owner);
            c.putString("galaxy", s.galaxy.name());
            c.putLong("sails", s.sails);
            c.putLong("nodes", s.nodes);
            list.add(c);
        }
        tag.put("spheres", list);
        return tag;
    }

    // ---------------- solar sail decay (TST's DSP_SolarSailDecreaser) ----------------

    private static final Random RANDOM = new Random();
    private static int tick;

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || ++tick < 36000) return;
        tick = 0;
        if (!GTAACommonConfig.DSP_SAIL_DECAY.get() || RANDOM.nextInt(5000) != 0) return;
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;
        DspData d = get(server);
        for (Sphere s : d.spheres.values()) {
            if (RANDOM.nextInt(4) != 0) continue;
            long excess = s.excessSails();
            if (excess >= 1) {
                s.sails -= excess / 2;
                d.setDirty();
            }
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        tick = 0;
    }
}
