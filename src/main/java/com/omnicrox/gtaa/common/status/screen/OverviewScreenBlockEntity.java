package com.omnicrox.gtaa.common.status.screen;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;
import com.omnicrox.gtaa.common.status.Teams;
import com.omnicrox.gtaa.common.data.GTAABlocks;
import com.omnicrox.gtaa.common.network.GTAANetwork;
import com.omnicrox.gtaa.common.status.MachineState;
import com.omnicrox.gtaa.common.status.MachineStatus;
import com.omnicrox.gtaa.common.status.MachineTracker;
import com.omnicrox.gtaa.common.status.StatusPackets;
import com.omnicrox.gtaa.common.status.control.ControlCenter;
import com.omnicrox.gtaa.common.status.control.ControlUnitMachine;
import com.omnicrox.gtaa.config.GTAACommonConfig;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * One block of an Overview Screen. Every block knows its place in its group (gx, gy from the bottom-left origin, group
 * size gw x gh) and who placed it; only the origin holds the settings, works out what to show and draws the group.
 *
 * <p>Server cost: the origin looks once every refreshTicks whether a player is within updateRange; with nobody there it
 * does nothing else (the redstone output only re-reads MachineTracker's cached states when the team's version moved).
 * With players near it rebuilds its data only when the team's version moved, a shown machine is running (its progress
 * moves) or the page turns, and sends it only when it changed, to the players in range (a player who walks in gets the
 * last data once). Only the machines on the shown page are looked at (MachineStatus.of); the rest is filtered and sorted
 * from MachineTracker's states.
 */
public class OverviewScreenBlockEntity extends BlockEntity {

    /** place in the group (0, 0 = origin) and the group's size */
    int gx, gy, gw = 1, gh = 1;
    @Nullable
    UUID owner;
    public ScreenSettings settings = new ScreenSettings();

    // ---------------- server, not saved
    private int lastVersion = Integer.MIN_VALUE, redstoneVersion = Integer.MIN_VALUE;
    @Nullable
    private CompoundTag lastData;
    private final Set<UUID> sentTo = new HashSet<>();
    private boolean running, force = true, touchDirty = true;
    private int page, pages = 1;
    private long pageFlipAt, pausePagingUntil;
    @Nullable
    private BlockPos touching;
    /** what the shown rows are, for clicks and the CC peripheral */
    private final List<Shown> shown = new ArrayList<>();
    boolean problem;
    /** the players a screen can be seen by (a seam for the dev test, which uses fake players) */
    public static java.util.function.Function<ServerLevel, List<? extends ServerPlayer>> viewers = ServerLevel::players;
    /** test counters */
    public int dataBuilds, dataSends, highlights, pagesOpened;

    public record Shown(ResourceLocation dim, BlockPos pos) {}

    // ---------------- client, not saved
    /** the client's parsed copy of the data (client.status.screen.ScreenView); Object so servers never load it */
    @Nullable
    public Object clientView;
    @Nullable
    public Object peripheral;

    public OverviewScreenBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }


    // ---------------------------------------------------------------- group

    public boolean isOrigin() {
        return gx == 0 && gy == 0;
    }

    public int groupWidth() {
        return gw;
    }

    public int groupHeight() {
        return gh;
    }

    public ScreenFrame frame() {
        BlockState s = getBlockState();
        return s.getBlock() instanceof OverviewScreenBlock ? ScreenFrame.of(s) : ScreenFrame.of(Direction.NORTH, ScreenFrame.Orientation.FRONT);
    }

    public BlockPos originPos() {
        return frame().offset(worldPosition, -gx, -gy);
    }

    /** the origin of this block's group (this one if it can't be found) */
    public OverviewScreenBlockEntity origin() {
        if (isOrigin() || level == null) return this;
        BlockPos o = originPos();
        return level.isLoaded(o) && level.getBlockEntity(o) instanceof OverviewScreenBlockEntity be && be.isOrigin() ? be : this;
    }

    public List<BlockPos> groupBlocks() {
        List<BlockPos> out = new ArrayList<>(gw * gh);
        ScreenFrame f = frame();
        BlockPos o = originPos();
        for (int b = 0; b < gh; b++)
            for (int a = 0; a < gw; a++) out.add(f.offset(o, a, b));
        return out;
    }

    /** sets the place in a group; true if it changed */
    boolean setGroup(int x, int y, int w, int h) {
        if (x == gx && y == gy && w == gw && h == gh) return false;
        gx = x;
        gy = y;
        gw = w;
        gh = h;
        return true;
    }

    /** the world point of the group face's top-left corner (as the viewer sees it), on the face plane */
    public Vec3 topLeft() {
        ScreenFrame f = frame();
        BlockPos o = originPos();
        Direction n = f.normal(), u = f.up(), r = f.right();
        return new Vec3(o.getX() + 0.5 + 0.5 * n.getStepX() - 0.5 * r.getStepX() + (gh - 0.5) * u.getStepX(),
                o.getY() + 0.5 + 0.5 * n.getStepY() - 0.5 * r.getStepY() + (gh - 0.5) * u.getStepY(),
                o.getZ() + 0.5 + 0.5 * n.getStepZ() - 0.5 * r.getStepZ() + (gh - 0.5) * u.getStepZ());
    }

    public Vec3 center() {
        ScreenFrame f = frame();
        BlockPos o = originPos();
        Direction u = f.up(), r = f.right();
        double ca = (gw - 1) / 2.0, cb = (gh - 1) / 2.0;
        return new Vec3(o.getX() + 0.5 + ca * r.getStepX() + cb * u.getStepX(), o.getY() + 0.5 + ca * r.getStepY() + cb * u.getStepY(),
                o.getZ() + 0.5 + ca * r.getStepZ() + cb * u.getStepZ());
    }

    @Override
    public AABB getRenderBoundingBox() {
        if (!isOrigin()) return new AABB(worldPosition);
        ScreenFrame f = frame();
        BlockPos far = f.offset(worldPosition, gw - 1, gh - 1);
        return new AABB(worldPosition).minmax(new AABB(far)).inflate(0.1);
    }

    // ---------------------------------------------------------------- NBT

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        writeShared(tag);
    }

    private void writeShared(CompoundTag tag) {
        tag.putIntArray("group", new int[] { gx, gy, gw, gh });
        if (owner != null) tag.putUUID("owner", owner);
        if (isOrigin()) tag.put("settings", settings.save());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        int[] g = tag.getIntArray("group");
        if (g.length == 4) {
            gx = g[0];
            gy = g[1];
            gw = Math.max(1, g[2]);
            gh = Math.max(1, g[3]);
        }
        owner = tag.hasUUID("owner") ? tag.getUUID("owner") : null;
        settings = ScreenSettings.load(tag.getCompound("settings"));
        if (level != null && level.isClientSide) clientChanged();
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag t = new CompoundTag();
        writeShared(t);
        return t;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    /** group or settings arrived on the client: the cached layout is rebuilt on the next frame */
    private void clientChanged() {
        if (clientView != null) com.omnicrox.gtaa.client.status.screen.ScreenView.invalidate(clientView);
    }

    void sync() {
        setChanged();
        if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    void snapshot(CompoundTag into) {
        into.put("settings", settings.save());
        if (owner != null) into.putUUID("owner", owner);
    }

    void restore(CompoundTag from) {
        settings = ScreenSettings.load(from.getCompound("settings"));
        if (from.hasUUID("owner")) owner = from.getUUID("owner");
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (peripheral != null) {
            try {
                if (peripheral instanceof net.minecraftforge.common.util.LazyOptional<?> lo) lo.invalidate();
            } catch (Throwable ignored) {}
            peripheral = null;
        }
    }

    // ---------------------------------------------------------------- ownership

    @Nullable
    public UUID owner() {
        return owner;
    }

    public void setOwner(@Nullable UUID owner) {
        this.owner = owner;
        setChanged();
    }

    /** 0 = small, 1 = normal, 2 = large */
    public void setTextScale(int scale) {
        settings.scale = scale;
        forceRefresh();
        sync();
    }

    @Nullable
    public UUID team() {
        return owner == null ? null : Teams.networkOfPlayer(owner);
    }

    public boolean canEdit(Player p) {
        if (owner == null || p.getUUID().equals(owner) || p.hasPermissions(2)) return true;
        UUID t = team();
        return t != null && t.equals(Teams.networkOfPlayer(p.getUUID()));
    }

    // ---------------------------------------------------------------- server tick

    private static int cfg(java.util.function.Supplier<Integer> v, int def) {
        try {
            return v.get();
        } catch (Throwable t) {
            return def;
        }
    }

    public static int refreshTicks() {
        return cfg(() -> GTAACommonConfig.SCREEN_REFRESH_TICKS.get(), 20);
    }

    public static int updateRange() {
        return cfg(() -> GTAACommonConfig.SCREEN_UPDATE_RANGE.get(), 48);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, OverviewScreenBlockEntity be) {
        if (!be.isOrigin()) return;
        long t = level.getGameTime();
        if ((t + (pos.hashCode() & 0xFFFF)) % Math.max(1, refreshTicks()) != 0) return;
        be.refresh((ServerLevel) level, t);
    }

    /** forget what was sent: the next refresh rebuilds and sends again */
    public void forceRefresh() {
        force = true;
        touchDirty = true;
        redstoneVersion = Integer.MIN_VALUE;
        sentTo.clear();
    }

    public void neighbourChanged() {
        touchDirty = true;
    }

    /** what the screen shows: a machine, a message or (both null) the team list */
    private record Target(@Nullable MetaMachine machine, @Nullable String message) {}

    private Target target(ServerLevel level, @Nullable UUID team) {
        if (team == null) return new Target(null, "No owner: break the screen and place it again.");
        if (touchDirty) {
            touchDirty = false;
            BlockPos before = touching;
            touching = findTouching(level, team);
            if (!java.util.Objects.equals(before, touching)) force = true;
        }
        boolean bound = settings.boundPos != null && settings.boundDim != null;
        boolean single = settings.mode == ScreenSettings.MODE_SINGLE
                || settings.mode == ScreenSettings.MODE_AUTO && (bound || touching != null);
        if (!single) return new Target(null, null);
        ResourceLocation dim;
        BlockPos at;
        if (bound) {
            dim = settings.boundDim;
            at = settings.boundPos;
        } else if (touching != null) {
            dim = level.dimension().location();
            at = touching;
        } else return new Target(null, "No machine: put the screen against a controller, or sneak + right-click a controller "
                + "with the Multiblock Configurator and then this screen.");
        ServerLevel l = level.getServer().getLevel(ResourceKey.create(Registries.DIMENSION, dim));
        if (l == null || !l.isLoaded(at)) return new Target(null, "The machine is not loaded.");
        MetaMachine m = MetaMachine.getMachine(l, at);
        if (!(m instanceof IMultiController)) return new Target(null, "The machine is gone.");
        if (!team.equals(Teams.networkOf(m))) return new Target(null, "That machine belongs to another team.");
        return new Target(m, null);
    }

    @Nullable
    private BlockPos findTouching(ServerLevel level, UUID team) {
        for (BlockPos p : groupBlocks()) {
            for (Direction d : Direction.values()) {
                BlockPos q = p.relative(d);
                if (!level.isLoaded(q) || level.getBlockState(q).getBlock() instanceof OverviewScreenBlock) continue;
                MetaMachine m = MetaMachine.getMachine(level, q);
                // the screens of a Machine Control Unit show the team list, not the unit itself
                if (m instanceof IMultiController && !(m instanceof ControlUnitMachine) && team.equals(Teams.networkOf(m))) return q;
            }
        }
        return null;
    }

    void refresh(ServerLevel level, long t) {
        UUID team = team();
        Target target = target(level, team);
        int version = MachineTracker.version(team);

        // redstone: from MachineTracker's cached states, only when something changed
        if (version != redstoneVersion) {
            redstoneVersion = version;
            boolean p = false;
            if (settings.redstone && target.message == null) {
                if (target.machine != null) p = state(target.machine).problem;
                else for (MetaMachine m : filtered(level, team)) if (state(m).problem) {
                    p = true;
                    break;
                }
            }
            setProblem(level, p);
        }

        // players near the screen
        double range = updateRange();
        Vec3 c = center();
        List<ServerPlayer> near = new ArrayList<>();
        for (ServerPlayer p : viewers.apply(level)) if (p.distanceToSqr(c) <= range * range) near.add(p);
        if (near.isEmpty()) {
            sentTo.clear();
            return;
        }
        boolean turn = false;
        if (pages > 1 && t >= pageFlipAt && t >= pausePagingUntil) {
            page = (page + 1) % pages;
            pageFlipAt = t + 160;
            turn = true;
        }
        if (force || turn || running || version != lastVersion) {
            force = false;
            lastVersion = version;
            CompoundTag data = build(level, team, target);
            dataBuilds++;
            if (!data.equals(lastData)) {
                lastData = data;
                sentTo.clear();
            }
        }
        if (lastData == null) return;
        Set<UUID> now = new HashSet<>();
        for (ServerPlayer p : near) {
            now.add(p.getUUID());
            if (!sentTo.contains(p.getUUID())) {
                GTAANetwork.send(p, new OverviewScreenPackets.Data(worldPosition, lastData));
                dataSends++;
            }
        }
        sentTo.clear();
        sentTo.addAll(now);
    }

    private void setProblem(ServerLevel level, boolean p) {
        if (p == problem) return;
        problem = p;
        Direction back = frame().normal().getOpposite();
        for (BlockPos b : groupBlocks()) {
            level.updateNeighborsAt(b, getBlockState().getBlock());
            level.updateNeighborsAt(b.relative(back), getBlockState().getBlock());
        }
    }

    public boolean problem() {
        return problem;
    }

    private static MachineState state(MetaMachine m) {
        MachineTracker.Entry e = MachineTracker.entry(m);
        return e == null ? MachineState.IDLE : e.state;
    }

    private static int severity(MachineState s) {
        if (s.problem) return 0;
        return switch (s) {
            case NO_INPUT, WAITING -> 1;
            case RUNNING -> 2;
            case IDLE -> 3;
            default -> 4;
        };
    }

    /** the team's machines this screen lists, filtered and sorted (all pages) */
    public List<MetaMachine> filtered(ServerLevel level, @Nullable UUID team) {
        List<MetaMachine> out = new ArrayList<>();
        ResourceLocation here = level.dimension().location();
        Vec3 c = center();
        double r2 = (double) settings.range * settings.range;
        for (MetaMachine m : MachineTracker.machines(team)) {
            if (m.getLevel() == null) continue;
            MachineState s = state(m);
            boolean ok = switch (settings.filter) {
                case ScreenSettings.F_PROBLEMS -> s.problem;
                case ScreenSettings.F_RUNNING -> s == MachineState.RUNNING;
                case ScreenSettings.F_TYPE -> m.getDefinition().getId().toString().equals(settings.filterType);
                case ScreenSettings.F_RANGE -> m.getLevel().dimension().location().equals(here) && m.getPos().distToCenterSqr(c) <= r2;
                case ScreenSettings.F_DIMENSION -> m.getLevel().dimension().location().equals(here);
                default -> true;
            };
            if (ok) out.add(m);
        }
        Comparator<MetaMachine> byName = Comparator.comparing(m -> m.getDefinition().getId().getPath());
        Comparator<MetaMachine> byDist = Comparator.<MetaMachine>comparingInt(m -> m.getLevel().dimension().location().equals(here) ? 0 : 1)
                .thenComparingDouble(m -> m.getPos().distToCenterSqr(c));
        Comparator<MetaMachine> cmp = switch (settings.sort) {
            case ScreenSettings.S_NAME -> byName.thenComparing(byDist);
            case ScreenSettings.S_DISTANCE -> byDist;
            case ScreenSettings.S_TYPE -> Comparator.<MetaMachine, String>comparing(m -> m.getDefinition().getId().getNamespace())
                    .thenComparing(byName).thenComparing(byDist);
            default -> Comparator.<MetaMachine>comparingInt(m -> severity(state(m))).thenComparing(byName).thenComparing(byDist);
        };
        out.sort(cmp);
        return out;
    }

    private CompoundTag build(ServerLevel level, @Nullable UUID team, Target target) {
        CompoundTag d = new CompoundTag();
        shown.clear();
        running = false;
        ResourceLocation here = level.dimension().location();
        if (target.message != null) {
            d.putString("msg", target.message);
            pages = 1;
            return d;
        }
        if (target.machine != null) {
            MachineStatus s = MachineStatus.of(target.machine);
            d.put("one", s.save());
            running = s.state() == MachineState.RUNNING;
            shown.add(new Shown(s.dimension(), s.pos()));
            pages = 1;
            return d;
        }
        List<MetaMachine> list = filtered(level, team);
        int run = 0, prob = 0;
        for (MetaMachine m : list) {
            MachineState s = state(m);
            if (s == MachineState.RUNNING) run++;
            if (s.problem) prob++;
        }
        ScreenLayout lay = ScreenLayout.of(gw, gh, settings);
        pages = Math.max(1, (list.size() + lay.perPage - 1) / lay.perPage);
        if (page >= pages) page = 0;
        d.putInt("total", list.size());
        d.putInt("run", run);
        d.putInt("prob", prob);
        d.putByte("page", (byte) Math.min(127, page));
        d.putByte("pages", (byte) Math.min(127, pages));
        ListTag rows = new ListTag();
        int from = page * lay.perPage;
        for (int i = from; i < Math.min(list.size(), from + lay.perPage); i++) {
            MachineStatus s;
            try {
                s = MachineStatus.of(list.get(i));
            } catch (Throwable e) {
                continue;
            }
            rows.add(row(s, here));
            shown.add(new Shown(s.dimension(), s.pos()));
            if (s.state() == MachineState.RUNNING) running = true;
        }
        d.put("rows", rows);
        return d;
    }

    /** one list row: what the list draws and nothing more */
    static CompoundTag row(MachineStatus s, ResourceLocation here) {
        CompoundTag r = new CompoundTag();
        r.putLong("p", s.pos().asLong());
        if (!s.dimension().equals(here)) r.putString("d", s.dimension().toString());
        r.putString("i", s.itemId());
        r.putString("n", Component.Serializer.toJson(s.name()));
        r.putByte("s", (byte) s.state().ordinal());
        if (s.state() == MachineState.RUNNING) {
            r.putInt("pr", s.progress());
            r.putInt("du", s.duration());
        } else r.putString("r", Component.Serializer.toJson(s.reason()));
        return r;
    }

    // ---------------------------------------------------------------- interaction (server)

    /** a right-click on the face at a world point: a row -> that machine's page (or a pointer to it), the header -> turn the page */
    public int click(ServerPlayer player, Vec3 hit) {
        if (!(level instanceof ServerLevel sl)) return ScreenLayout.HIT_NONE;
        ScreenFrame f = frame();
        Vec3 tl = topLeft();
        Vec3 d = hit.subtract(tl);
        int ppb = settings.pixelsPerBlock();
        double px = (d.x * f.right().getStepX() + d.y * f.right().getStepY() + d.z * f.right().getStepZ()) * ppb;
        double py = -(d.x * f.up().getStepX() + d.y * f.up().getStepY() + d.z * f.up().getStepZ()) * ppb;
        if (shown.size() == 1 && lastData != null && lastData.contains("one")) {
            clicked(player, shown.get(0));
            return 0;
        }
        int h = ScreenLayout.of(gw, gh, settings).hit(px, py);
        if (h == ScreenLayout.HIT_NEXT_PAGE || h == ScreenLayout.HIT_PREV_PAGE) {
            if (pages > 1) {
                page = Math.floorMod(page + (h == ScreenLayout.HIT_NEXT_PAGE ? 1 : -1), pages);
                pausePagingUntil = sl.getGameTime() + 600;
                force = true;
                refresh(sl, sl.getGameTime());
            }
        } else if (h >= 0 && h < shown.size()) clicked(player, shown.get(h));
        return h;
    }

    /** opens the machine's page in the control screen, or points to it (the setting, or the control screen is off) */
    private void clicked(ServerPlayer player, Shown s) {
        if (settings.clickPoints || !ControlCenter.allowed(player, worldPosition)) {
            highlight(player, s);
            return;
        }
        ControlCenter.open(player, worldPosition, net.minecraft.core.GlobalPos.of(ResourceKey.create(Registries.DIMENSION, s.dim()), s.pos()));
        pagesOpened++;
    }

    private void highlight(ServerPlayer player, Shown s) {
        UUID team = team();
        if (team == null || !team.equals(Teams.networkOfPlayer(player.getUUID()))) {
            player.displayClientMessage(Component.literal("Only the screen's team can locate its machines").withStyle(ChatFormatting.RED), true);
            return;
        }
        ServerLevel l = player.server.getLevel(ResourceKey.create(Registries.DIMENSION, s.dim()));
        MetaMachine m = l == null || !l.isLoaded(s.pos()) ? null : MetaMachine.getMachine(l, s.pos());
        if (m == null || !team.equals(Teams.networkOf(m))) return;
        GTAANetwork.send(player, new StatusPackets.Highlight(s.dim(), List.of(s.pos()), 0xFF55FFFF, 30, true));
        highlights++;
        String where = s.dim().equals(player.level().dimension().location()) ? (int) Math.sqrt(s.pos().distSqr(player.blockPosition())) + " blocks away"
                : "in " + s.dim().getPath();
        player.displayClientMessage(Component.literal(m.getDefinition().getBlock().getName().getString() + " at "
                + s.pos().toShortString() + ", " + where).withStyle(ChatFormatting.AQUA), true);
    }

    public void openSettings(ServerPlayer player) {
        Map<String, String> types = new LinkedHashMap<>();
        for (MetaMachine m : MachineTracker.machines(team()))
            types.putIfAbsent(m.getDefinition().getId().toString(), m.getDefinition().getBlock().getName().getString());
        List<Map.Entry<String, String>> sorted = new ArrayList<>(types.entrySet());
        sorted.sort(Map.Entry.comparingByValue());
        String bound = "";
        if (settings.boundPos != null && settings.boundDim != null) {
            ServerLevel l = player.server.getLevel(ResourceKey.create(Registries.DIMENSION, settings.boundDim));
            MetaMachine m = l == null || !l.isLoaded(settings.boundPos) ? null : MetaMachine.getMachine(l, settings.boundPos);
            bound = (m == null ? "Machine" : m.getDefinition().getBlock().getName().getString()) + " at " + settings.boundPos.toShortString()
                    + (settings.boundDim.equals(player.level().dimension().location()) ? "" : " (" + settings.boundDim.getPath() + ")");
        } else if (touching != null && level != null) {
            MetaMachine m = MetaMachine.getMachine(level, touching);
            if (m != null) bound = "touching " + m.getDefinition().getBlock().getName().getString();
        }
        GTAANetwork.send(player, new OverviewScreenPackets.Open(worldPosition, settings.save(),
                sorted.stream().map(Map.Entry::getKey).toList(), sorted.stream().map(Map.Entry::getValue).toList(),
                canEdit(player), gw, gh, bound));
    }

    /** settings from the settings screen; action 1 = bind to the nearest controller, 2 = unbind */
    public void applySettings(ServerPlayer player, CompoundTag tag, int action) {
        if (!canEdit(player)) {
            player.displayClientMessage(Component.literal("Only the screen's team can change it").withStyle(ChatFormatting.RED), true);
            return;
        }
        ScreenSettings s = ScreenSettings.load(tag);
        s.boundDim = settings.boundDim;
        s.boundPos = settings.boundPos;
        if (owner == null) owner = player.getUUID();
        settings = s;
        if (action == 1) bindNearest(player);
        if (action == 2) {
            settings.boundDim = null;
            settings.boundPos = null;
        }
        page = 0;
        forceRefresh();
        sync();
        if (action != 0) openSettings(player);
    }

    private void bindNearest(ServerPlayer player) {
        if (!(level instanceof ServerLevel sl)) return;
        Vec3 c = center();
        MetaMachine best = null;
        double bestD = 16.5 * 16.5;
        for (MetaMachine m : MachineTracker.machines(team())) {
            if (m.getLevel() != sl) continue;
            double dd = m.getPos().distToCenterSqr(c);
            if (dd < bestD) {
                bestD = dd;
                best = m;
            }
        }
        if (best == null) {
            player.displayClientMessage(Component.literal("No controller of your team within 16 blocks").withStyle(ChatFormatting.RED), true);
            return;
        }
        bind(player, sl.dimension().location(), best.getPos());
    }

    /** shows one machine (from the Configurator's remembered controller or the settings screen) */
    public boolean bind(ServerPlayer player, ResourceLocation dim, BlockPos pos) {
        if (!canEdit(player)) {
            player.displayClientMessage(Component.literal("Only the screen's team can change it").withStyle(ChatFormatting.RED), true);
            return false;
        }
        ServerLevel l = player.server.getLevel(ResourceKey.create(Registries.DIMENSION, dim));
        MetaMachine m = l == null || !l.isLoaded(pos) ? null : MetaMachine.getMachine(l, pos);
        UUID team = team() != null ? team() : Teams.networkOfPlayer(player.getUUID());
        if (!(m instanceof IMultiController) || team == null || !team.equals(Teams.networkOf(m))) {
            player.displayClientMessage(Component.literal("That is not a loaded controller of your team").withStyle(ChatFormatting.RED), true);
            return false;
        }
        if (owner == null) owner = player.getUUID();
        settings.boundDim = dim;
        settings.boundPos = pos.immutable();
        if (settings.mode == ScreenSettings.MODE_LIST) settings.mode = ScreenSettings.MODE_AUTO;
        forceRefresh();
        sync();
        player.displayClientMessage(Component.literal("The screen now shows " + m.getDefinition().getBlock().getName().getString()
                + " at " + pos.toShortString()).withStyle(ChatFormatting.GREEN), true);
        return true;
    }

    // ---------------------------------------------------------------- CC: Tweaked / tests

    /** the listed machines as statuses (all pages), in the screen's order */
    public List<MachineStatus> listed() {
        List<MachineStatus> out = new ArrayList<>();
        if (!(level instanceof ServerLevel sl)) return out;
        UUID team = team();
        Target target = target(sl, team);
        if (target.message != null) return out;
        if (target.machine != null) {
            out.add(MachineStatus.of(target.machine));
            return out;
        }
        for (MetaMachine m : filtered(sl, team)) {
            try {
                out.add(MachineStatus.of(m));
            } catch (Throwable ignored) {}
        }
        return out;
    }

    /** highlights a machine for every online player of the screen's team */
    public boolean highlightForTeam(MachineStatus s) {
        if (!(level instanceof ServerLevel sl)) return false;
        UUID team = team();
        if (team == null) return false;
        boolean any = false;
        for (ServerPlayer p : sl.getServer().getPlayerList().getPlayers())
            if (team.equals(Teams.networkOfPlayer(p.getUUID()))) {
                GTAANetwork.send(p, new StatusPackets.Highlight(s.dimension(), List.of(s.pos()), 0xFF55FFFF, 30, true));
                any = true;
            }
        return any;
    }

    public boolean isSingle() {
        return lastData != null && lastData.contains("one");
    }

    @Nullable
    public CompoundTag lastData() {
        return lastData;
    }

    public int page() {
        return page;
    }

    public int pages() {
        return pages;
    }

    public static String itemName(String id) {
        var it = BuiltInRegistries.ITEM.get(new ResourceLocation(id));
        return it.getDescription().getString();
    }
}
