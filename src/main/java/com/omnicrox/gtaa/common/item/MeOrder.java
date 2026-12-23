package com.omnicrox.gtaa.common.item;

import appeng.api.config.Actionable;
import appeng.api.networking.IGrid;
import appeng.api.networking.crafting.CalculationStrategy;
import appeng.api.networking.crafting.ICraftingPlan;
import appeng.api.networking.crafting.ICraftingService;
import appeng.api.networking.crafting.ICraftingSubmitResult;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import com.omnicrox.gtaa.GTAA;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;

/**
 * The Multiblock Configurator's "Order missing from ME" (Structure tab of an unformed multiblock): counts every block
 * the structure still needs, takes what the player carries and what the linked ME network has in stock, and sends the
 * rest to AE2 autocrafting, one crafting request per item. Each line ends as In stock / Crafting (job started) / No
 * pattern / Can't craft (ingredients missing) / Can't start (no free crafting CPU ...). The Structure tab's "Place
 * everything" then builds from inventory + network as before. One order per player; it is forgotten after 30 minutes,
 * on a new order and when the server stops. Only loaded with AE2.
 */
public final class MeOrder {

    private MeOrder() {}

    public enum State { STOCK, CALCULATING, CRAFTING, NO_PATTERN, MISSING, FAILED }

    static final class Line {
        final Item item;
        final AEItemKey key;
        final int need;
        int carried;
        long inMe, craft;
        State state;
        String note = "";
        Future<ICraftingPlan> future;

        Line(Item item, int need) {
            this.item = item;
            this.key = AEItemKey.of(item);
            this.need = need;
        }
    }

    static final class Order {
        final BlockPos controller;
        final List<Line> lines = new ArrayList<>();
        final long started = System.currentTimeMillis();
        IActionSource source;
        /** the linked network's node the order was made through (it outlives the player being online) */
        appeng.api.networking.IGridNode node;

        Order(BlockPos controller) {
            this.controller = controller.immutable();
        }
    }

    private static final Map<UUID, Order> ORDERS = new ConcurrentHashMap<>();
    private static final long FORGET_MS = 30 * 60 * 1000L;

    /** dev tests */
    public static int started, submitted;
    /** dev tests: put a bug back (what the network holds is not counted) */
    public static volatile boolean TEST_IGNORE_STOCK;

    private static int carried(ServerPlayer p, Item item) {
        long n = 0;
        for (ItemStack s : p.getInventory().items) if (s.is(item)) n += s.getCount();
        return (int) Math.min(Integer.MAX_VALUE, n);
    }

    /** starts an order for these missing blocks; returns a message for the player ("" = started) */
    public static String start(ServerPlayer player, BlockPos controller, Map<Item, Integer> needed) {
        ItemStack conf = StructureUpgrader.configurator(player);
        if (!ConfiguratorME.linked(conf)) return "Link the Configurator to an ME network first: sneak-use it on an ME block.";
        appeng.api.networking.IGridNode node = ConfiguratorME.node(conf, player.level());
        if (node == null) return "The linked ME network is offline, unloaded or in another dimension.";
        IGrid grid = node.getGrid();
        var storage = grid.getStorageService().getInventory();
        ICraftingService crafting = grid.getCraftingService();
        Order order = new Order(controller);
        order.source = IActionSource.ofPlayer(player);
        order.node = node;
        var stock = storage.getAvailableStacks();
        for (var e : needed.entrySet()) {
            Line l = new Line(e.getKey(), e.getValue());
            if (l.key == null) continue;
            l.carried = player.isCreative() ? l.need : carried(player, l.item);
            l.inMe = TEST_IGNORE_STOCK ? 0 : stock.get(l.key);
            long missing = l.need - l.carried - l.inMe;
            if (missing <= 0) l.state = State.STOCK;
            else if (!crafting.isCraftable(l.key)) l.state = State.NO_PATTERN;
            else {
                l.craft = missing;
                l.state = State.CALCULATING;
                // the requester must name a node of the network: AE2 only looks patterns up through it
                l.future = crafting.beginCraftingCalculation(player.level(), new appeng.api.networking.crafting.ICraftingSimulationRequester() {
                    @Override
                    public IActionSource getActionSource() {
                        return order.source;
                    }

                    @Override
                    public appeng.api.networking.IGridNode getGridNode() {
                        return node;
                    }
                }, l.key, missing, CalculationStrategy.REPORT_MISSING_ITEMS);
            }
            order.lines.add(l);
        }
        Order old = ORDERS.put(player.getUUID(), order);
        if (old != null) cancel(old);
        started++;
        return "";
    }

    private static void cancel(Order o) {
        for (Line l : o.lines) if (l.future != null && !l.future.isDone()) l.future.cancel(true);
    }

    /** finished calculations are submitted as crafting jobs (server tick) */
    public static void onTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || ORDERS.isEmpty()) return;
        long now = System.currentTimeMillis();
        for (var e : ORDERS.entrySet()) {
            Order o = e.getValue();
            if (now - o.started > FORGET_MS) {
                cancel(o);
                ORDERS.remove(e.getKey());
                continue;
            }
            for (Line l : o.lines) {
                if (l.state != State.CALCULATING || l.future == null || !l.future.isDone()) continue;
                ICraftingPlan plan;
                try {
                    plan = l.future.get();
                } catch (Throwable t) {
                    l.state = State.FAILED;
                    l.note = "the calculation failed";
                    continue;
                } finally {
                    l.future = null;
                }
                if (plan == null) {
                    l.state = State.FAILED;
                    l.note = "the calculation failed";
                } else if (plan.simulation()) {
                    l.state = State.MISSING;
                    l.note = missing(plan);
                } else {
                    IGrid grid = o.node == null || !o.node.isActive() ? null : o.node.getGrid();
                    if (grid == null) {
                        l.state = State.FAILED;
                        l.note = "the ME network went offline";
                        continue;
                    }
                    ICraftingSubmitResult r = grid.getCraftingService().submitJob(plan, null, null, false, o.source);
                    if (r.successful()) {
                        l.state = State.CRAFTING;
                        submitted++;
                    } else {
                        l.state = State.FAILED;
                        l.note = r.errorCode() == null ? "AE2 refused the job" : switch (r.errorCode()) {
                            case NO_CPU_FOUND -> "no crafting CPU";
                            case NO_SUITABLE_CPU_FOUND, CPU_TOO_SMALL -> "no crafting CPU big enough";
                            case CPU_BUSY -> "every crafting CPU is busy";
                            case CPU_OFFLINE -> "the crafting CPU is offline";
                            case MISSING_INGREDIENT -> "an ingredient went missing";
                            case INCOMPLETE_PLAN -> "the plan was incomplete";
                        };
                    }
                }
            }
        }
    }

    private static String missing(ICraftingPlan plan) {
        List<String> names = new ArrayList<>();
        long more = 0;
        for (var e : plan.missingItems()) {
            AEKey k = e.getKey();
            if (names.size() < 2) names.add(e.getLongValue() + " " + k.getDisplayName().getString());
            else more++;
        }
        return names.isEmpty() ? "ingredients missing" : "needs " + String.join(", ", names) + (more > 0 ? " and " + more + " more" : "");
    }

    public static void onStopped(ServerStoppedEvent event) {
        for (Order o : ORDERS.values()) cancel(o);
        ORDERS.clear();
    }

    /** the order of this player for this controller, for the Structure tab (null = none) */
    public static CompoundTag tag(ServerPlayer player, BlockPos controller) {
        Order o = ORDERS.get(player.getUUID());
        if (o == null || !o.controller.equals(controller)) return null;
        IGrid grid = ConfiguratorME.grid(StructureUpgrader.configurator(player), player.level());
        appeng.api.stacks.KeyCounter stock = grid == null ? null : grid.getStorageService().getCachedInventory();
        ICraftingService crafting = grid == null ? null : grid.getCraftingService();
        CompoundTag t = new CompoundTag();
        ListTag list = new ListTag();
        boolean pending = false;
        for (Line l : o.lines) {
            CompoundTag n = new CompoundTag();
            n.putString("item", BuiltInRegistries.ITEM.getKey(l.item).toString());
            n.putInt("need", l.need);
            long have = (player.isCreative() ? l.need : carried(player, l.item)) + (stock == null ? 0 : stock.get(l.key));
            n.putLong("have", have);
            n.putLong("craft", l.craft);
            n.putString("state", l.state.name());
            n.putString("note", l.note);
            long req = crafting == null ? 0 : crafting.getRequestedAmount(l.key);
            n.putLong("requested", req);
            if (l.state == State.CALCULATING || (l.state == State.CRAFTING && have < l.need && req > 0)) pending = true;
            list.add(n);
        }
        t.put("lines", list);
        t.putBoolean("pending", pending);
        return t;
    }

    /** dev tests: the state of each line of this player's order */
    public static Map<Item, State> states(UUID player) {
        Map<Item, State> m = new java.util.LinkedHashMap<>();
        Order o = ORDERS.get(player);
        if (o != null) for (Line l : o.lines) m.put(l.item, l.state);
        return m;
    }

    /** dev tests: is the network crafting this item right now */
    public static boolean requesting(ServerPlayer player, Item item) {
        IGrid grid = ConfiguratorME.grid(StructureUpgrader.configurator(player), player.level());
        return grid != null && grid.getCraftingService().isRequesting(AEItemKey.of(item));
    }

    static void log(String s, Object... a) {
        GTAA.LOGGER.debug("[meorder] " + s, a);
    }

    @SuppressWarnings("unused")
    private static final Actionable UNUSED = Actionable.SIMULATE;
}
