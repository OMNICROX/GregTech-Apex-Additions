package com.omnicrox.gtaa.common.debug;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.feature.IUIMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.machine.multiblock.part.EnergyHatchPartMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.FluidHatchPartMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ItemBusPartMachine;
import com.lowdragmc.lowdraglib.utils.BlockInfo;
import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.common.data.GTAABlocks;
import com.omnicrox.gtaa.common.glass.GTAAGlass;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.TreeMap;

/**
 * Checks of the multiblocks that need another mod (dev server with -Pdevmods). GTAA_DTEST=run builds them, runs their
 * recipes, checks what they refuse, switches them off and breaks them mid-run, builds their screens server-side and leaves
 * the "reload" machines in the middle of a run; then it saves and stops the server. GTAA_DTEST=reload (same world, next
 * start) checks those kept their progress and contents. Every check logs "[dtest] PASS" or "[dtest] FAIL"; the summary line
 * counts them. The Forestry machine is in compat/forestry/ForestryDTest.
 */
@Mod.EventBusSubscriber(modid = GTAA.MOD_ID)
public final class DTest {

    private DTest() {}

    public static final String MODE = System.getenv("GTAA_DTEST");
    private static final int END = MODE == null ? 0 : "reload".equals(MODE) ? 900 : 1745;
    private static int t = -1;
    private static int pass, fail;
    public static final Properties STATE = new Properties();
    private static final Path STATE_FILE = Path.of("gtaa_dtest_state.properties");
    private static final List<Scenario> SCENARIOS = new ArrayList<>();

    /** one machine under test: placed at tick 40, ticked from tick 200 (s = ticks since 200) */
    public abstract static class Scenario {
        public final String name;
        public BlockPos pos;

        protected Scenario(String name) {
            this.name = name;
        }

        public abstract void place(ServerLevel level);

        public abstract void tick(ServerLevel level, int s);

        /** the run phase ends: write what the reload phase needs */
        public void save(Properties p) {}

        /** the reload phase (s = ticks since the start of that phase) */
        public void reload(ServerLevel level, int s, Properties p) {}

        public boolean reloads() {
            return false;
        }

        public String key(String k) {
            return name + "." + k;
        }
    }

    @SubscribeEvent
    public static void onStarted(ServerStartedEvent event) {
        if (MODE == null) return;
        t = 0;
        SCENARIOS.clear();
        SCENARIOS.add(new Crusher("staballoy_construct", "gtapexadditions:staballoy_ingot", 0));
        SCENARIOS.add(new Crusher("infected_zealot", "minecraft:slime_ball", 1));
        if (ModList.get().isLoaded("botania")) SCENARIOS.add(new ModdedDTest.Elven());
        if (ModList.get().isLoaded("bloodmagic")) for (int kind = 0; kind < 4; kind++) SCENARIOS.add(new ModdedDTest.Array(kind));
        if (ModList.get().isLoaded("forestry")) com.omnicrox.gtaa.common.compat.forestry.ForestryDTest.add(SCENARIOS);
        // GTAA_DTEST_ONLY=name,name: only those scenarios (a name or the start of one)
        String only = System.getenv("GTAA_DTEST_ONLY");
        if (only != null) SCENARIOS.removeIf(sc -> java.util.Arrays.stream(only.split(",")).noneMatch(o -> sc.name.startsWith(o.trim())));
        if ("reload".equals(MODE)) {
            try (Reader r = Files.newBufferedReader(STATE_FILE)) {
                STATE.load(r);
            } catch (Exception e) {
                log("FAIL no state file from the run phase: {}", e.toString());
            }
        }
    }

    public static void log(String s, Object... args) {
        GTAA.LOGGER.info("[dtest] " + s, args);
    }

    public static boolean check(String what, boolean ok, String detail, Object... args) {
        if (ok) pass++;
        else fail++;
        GTAA.LOGGER.info("[dtest] " + (ok ? "PASS " : "FAIL ") + what + ": " + detail, args);
        return ok;
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent event) {
        if (t < 0 || event.phase != TickEvent.Phase.END) return;
        t++;
        MinecraftServer server = event.getServer();
        ServerLevel level = server.overworld();
        try {
            if ("reload".equals(MODE)) {
                if (t == 1) {
                    // the run phase forced these chunks; check they came back forced, and force them again either way
                    int lost = 0;
                    for (Scenario sc : SCENARIOS) {
                        String x = STATE.getProperty(sc.key("x"));
                        if (x == null) continue;
                        BlockPos p = BlockPos.of(Long.parseLong(x));
                        if (!level.getForcedChunks().contains(new net.minecraft.world.level.ChunkPos(p).toLong())) lost++;
                        force(level, p, 40);
                    }
                    log("{} reload spots had lost their forced chunks", lost);
                }
                for (Scenario sc : new ArrayList<>(SCENARIOS)) if (sc.reloads() && STATE.getProperty(sc.key("x")) != null) {
                    if (sc.pos == null) sc.pos = BlockPos.of(Long.parseLong(STATE.getProperty(sc.key("x"))));
                    try {
                        sc.reload(level, t, STATE);
                    } catch (Throwable e) {
                        failed(sc, e);
                    }
                }
                if (t == END) finish(server);
                return;
            }
            if (t == 5) {
                for (String c : new String[] { "gamerule doDaylightCycle false", "time set 6000", "gamerule doWeatherCycle false",
                        "weather clear 1000000", "difficulty peaceful", "gamerule doMobSpawning false" })
                    server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), c);
            } else if (t == 40) {
                for (Scenario sc : SCENARIOS) {
                    sc.place(level);
                    log("{} placed at {}", sc.name, sc.pos);
                }
            } else if (t >= 200 && t < END) {
                for (Scenario sc : new ArrayList<>(SCENARIOS)) {
                    try {
                        sc.tick(level, t - 200);
                    } catch (Throwable e) {
                        failed(sc, e);
                    }
                }
            } else if (t == END) {
                for (Scenario sc : new ArrayList<>(SCENARIOS)) if (sc.reloads()) {
                    STATE.setProperty(sc.key("x"), Long.toString(sc.pos.asLong()));
                    try {
                        sc.save(STATE);
                    } catch (Throwable e) {
                        failed(sc, e);
                    }
                }
                try (Writer w = Files.newBufferedWriter(STATE_FILE)) {
                    STATE.store(w, "GTAA_DTEST run phase");
                }
                finish(server);
            }
        } catch (Throwable e) {
            log("FAIL exception {}", e.toString());
            for (var el : e.getStackTrace()) if (el.getClassName().contains("omnicrox") || el.getClassName().contains("gtceu")) log("  at {}", el);
            fail++;
            finish(server);
        }
    }

    /** a scenario that throws fails once and is left alone from then on */
    private static void failed(Scenario sc, Throwable e) {
        check(sc.name + " threw", false, "{}", e.toString());
        for (var el : e.getStackTrace()) if (el.getClassName().contains("omnicrox") || el.getClassName().contains("gtceu")) log("  at {}", el);
        SCENARIOS.remove(sc);
    }

    private static void finish(MinecraftServer server) {
        log("SUMMARY {} phase: {} passed, {} failed", MODE, pass, fail);
        t = -1;
        server.halt(false);
    }

    /** the Extreme Entity Crusher with one of GTAA's own spawn eggs: names the mob and fills its bus with the drop */
    private static final class Crusher extends Scenario {

        private final String mob, drop;
        private final int spot;

        Crusher(String mob, String drop, int spot) {
            super("crusher_" + mob);
            this.mob = mob;
            this.drop = drop;
            this.spot = spot;
        }

        @Override
        public void place(ServerLevel level) {
            pos = DTest.place(level, com.omnicrox.gtaa.common.data.GTAAMachines.EXTREME_ENTITY_CRUSHER, 0, new BlockPos(41000 + spot * 200, 100, 0), GTValues.LuV);
        }

        @Override
        public void tick(ServerLevel level, int s) {
            WorkableMultiblockMachine m = MetaMachine.getMachine(level, pos) instanceof WorkableMultiblockMachine w ? w : null;
            if (s == 0) {
                if (check(name + " forms", m != null && m.isFormed(), "controller {}", pos))
                    give(m, new ItemStack(BuiltInRegistries.ITEM.get(GTAA.id(mob + "_spawn_egg"))));
                return;
            }
            if (m == null || !m.isFormed()) return;
            power(m);
            if (s != 1000) return;
            long got = items(m, IO.OUT).getOrDefault(drop, 0L);
            check(name + " crushes the mob", got > 0, "{} {}, showing \"{}\"", got, drop, get(m, "mobName"));
        }
    }

    // ---------------- helpers ----------------

    /** forced chunks around a spot (a building plus its surroundings) */
    public static void force(ServerLevel level, BlockPos at, int size) {
        for (int cx = (at.getX() - 16) >> 4; cx <= (at.getX() + size + 16) >> 4; cx++)
            for (int cz = (at.getZ() - 16) >> 4; cz <= (at.getZ() + size + 16) >> 4; cz++) level.setChunkForced(cx, cz, true);
    }

    /**
     * Builds a multiblock from its n-th preview: glass becomes the top borosilicate (the glass rule never caps the hatches),
     * energy hatches the given tier (2 A), dynamos IV, buses / hatches UV, maintenance auto; wireless / pipeless parts are
     * replaced by plain ones. Returns the controller.
     */
    public static BlockPos place(ServerLevel level, MultiblockMachineDefinition md, int shape, BlockPos at, int energyTier) {
        force(level, at, 40);
        var shapes = md.getMatchingShapes();
        BlockInfo[][][] blocks = shapes.get(Math.min(shape, shapes.size() - 1)).getBlocks();
        BlockState glass = GTAABlocks.TIERED_GLASS[GTAABlocks.TIERED_GLASS.length - 1].get().defaultBlockState();
        BlockPos controller = null;
        for (int x = 0; x < blocks.length; x++)
            for (int y = 0; y < blocks[x].length; y++)
                for (int z = 0; z < blocks[x][y].length; z++) {
                    BlockInfo info = blocks[x][y][z];
                    if (info == null) continue;
                    BlockState state = info.getBlockState();
                    if (state == null || state.isAir()) continue;
                    String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
                    if (GTAAGlass.tierOf(state.getBlock()) >= 0) state = glass;
                    else if (path.contains("pipeless_steam_vent") || (path.contains("wireless") && path.contains("output")))
                        state = GTMachines.FLUID_EXPORT_HATCH[GTValues.UV].getBlock().defaultBlockState();
                    else if (path.contains("pipeless_") && path.endsWith("_hatch")) state = GTMachines.STEAM_HATCH.getBlock().defaultBlockState();
                    else if (path.contains("energy_input_hatch")) state = GTMachines.ENERGY_INPUT_HATCH[energyTier].getBlock().defaultBlockState();
                    else if (path.contains("energy_output_hatch") || path.contains("dynamo"))
                        state = GTMachines.ENERGY_OUTPUT_HATCH[GTValues.IV].getBlock().defaultBlockState();
                    else if (path.contains("maintenance_hatch")) state = GTMachines.AUTO_MAINTENANCE_HATCH.getBlock().defaultBlockState();
                    else if (path.endsWith("input_hatch") && !path.contains("steam"))
                        state = GTMachines.FLUID_IMPORT_HATCH_4X[GTValues.UV].getBlock().defaultBlockState();
                    else if ((path.endsWith("input_bus") || path.endsWith("item_import_bus")) && !path.contains("steam"))
                        state = GTMachines.ITEM_IMPORT_BUS[GTValues.UV].getBlock().defaultBlockState();
                    else if ((path.endsWith("output_bus") || path.endsWith("item_export_bus")) && !path.contains("steam"))
                        state = GTMachines.ITEM_EXPORT_BUS[GTValues.UV].getBlock().defaultBlockState();
                    else if (path.endsWith("output_hatch") && !path.contains("steam"))
                        state = GTMachines.FLUID_EXPORT_HATCH[GTValues.UV].getBlock().defaultBlockState();
                    if (state.getBlock() != info.getBlockState().getBlock()) {
                        BlockState from = info.getBlockState();
                        for (var prop : from.getProperties()) state = copy(from, state, prop);
                    }
                    level.setBlock(at.offset(x, y, z), state, Block.UPDATE_ALL);
                    if (state.getBlock() == md.getBlock()) controller = at.offset(x, y, z);
                }
        return controller;
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    private static BlockState copy(BlockState from, BlockState to, net.minecraft.world.level.block.state.properties.Property prop) {
        return to.hasProperty(prop) ? to.setValue(prop, from.getValue(prop)) : to;
    }

    /** mufflers that face a block are turned to open air, or swapped with a casing that has open air beside it */
    public static void freeMufflers(ServerLevel level, BlockPos from, BlockPos to) {
        Map<Block, Integer> count = new HashMap<>();
        List<BlockPos> mufflers = new ArrayList<>();
        for (BlockPos p : BlockPos.betweenClosed(from, to)) {
            BlockState s = level.getBlockState(p);
            if (s.isAir()) continue;
            String path = BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath();
            if (path.contains("muffler")) mufflers.add(p.immutable());
            else if (MetaMachine.getMachine(level, p) == null) count.merge(s.getBlock(), 1, Integer::sum);
        }
        Block casing = count.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse(Blocks.AIR);
        for (BlockPos m : mufflers) {
            Direction open = null;
            for (Direction d : Direction.values()) if (d != Direction.DOWN && level.isEmptyBlock(m.relative(d))) open = d;
            BlockPos at = m;
            if (open == null) {
                for (BlockPos p : BlockPos.betweenClosed(from, to)) {
                    if (level.getBlockState(p).getBlock() != casing) continue;
                    for (Direction d : Direction.values())
                        if (d != Direction.DOWN && level.isEmptyBlock(p.relative(d))) open = d;
                    if (open != null) {
                        BlockState ms = level.getBlockState(m), cs = level.getBlockState(p);
                        level.setBlock(m, cs, Block.UPDATE_ALL);
                        level.setBlock(p, ms, Block.UPDATE_ALL);
                        at = p.immutable();
                        break;
                    }
                }
            }
            MetaMachine mm = MetaMachine.getMachine(level, at);
            if (mm != null && open != null) mm.setFrontFacing(open);
        }
    }

    public static void power(WorkableMultiblockMachine m) {
        for (IMultiPart p : m.getParts())
            if (p instanceof EnergyHatchPartMachine e && e.energyContainer.getHandlerIO() == IO.IN)
                e.energyContainer.setEnergyStored(e.energyContainer.getEnergyCapacity());
    }

    /** EU in the dynamos, emptied */
    public static long drainDynamos(WorkableMultiblockMachine m) {
        long sum = 0;
        for (IMultiPart p : m.getParts())
            if (p instanceof EnergyHatchPartMachine e && e.energyContainer.getHandlerIO() == IO.OUT) {
                sum += e.energyContainer.getEnergyStored();
                e.energyContainer.setEnergyStored(0);
            }
        return sum;
    }

    public static List<ItemBusPartMachine> buses(WorkableMultiblockMachine m, IO io) {
        List<ItemBusPartMachine> out = new ArrayList<>();
        for (IMultiPart p : m.getParts())
            if (p instanceof ItemBusPartMachine b && b.getInventory().handlerIO == io) out.add(b);
        return out;
    }

    public static List<FluidHatchPartMachine> hatches(WorkableMultiblockMachine m, IO io) {
        List<FluidHatchPartMachine> out = new ArrayList<>();
        for (IMultiPart p : m.getParts())
            if (p instanceof FluidHatchPartMachine h && h.tank.getHandlerIO() == io) out.add(h);
        return out;
    }

    public static void give(WorkableMultiblockMachine m, ItemStack stack) {
        ItemStack left = stack.copy();
        for (ItemBusPartMachine b : buses(m, IO.IN))
            for (int i = 0; i < b.getInventory().getSlots() && !left.isEmpty(); i++)
                left = b.getInventory().storage.insertItem(i, left, false);
        if (!left.isEmpty()) log("  could not put {} into {}", left, m.getDefinition().getId());
    }

    /** item counts (by id + nbt flag) of the output buses, or the input buses */
    public static Map<String, Long> items(WorkableMultiblockMachine m, IO io) {
        Map<String, Long> sum = new TreeMap<>();
        for (ItemBusPartMachine b : buses(m, io))
            for (int k = 0; k < b.getInventory().getSlots(); k++) {
                ItemStack st = b.getInventory().getStackInSlot(k);
                if (!st.isEmpty()) sum.merge(BuiltInRegistries.ITEM.getKey(st.getItem()).toString(), (long) st.getCount(), Long::sum);
            }
        return sum;
    }

    public static long fluid(WorkableMultiblockMachine m, IO io, net.minecraft.world.level.material.Fluid f) {
        long n = 0;
        for (FluidHatchPartMachine h : hatches(m, io))
            for (var s : h.tank.getStorages()) if (s.getFluid().getFluid() == f) n += s.getFluidAmount();
        return n;
    }

    /** every input hatch tank filled to the brim with the fluid; returns how much was added */
    public static long fill(WorkableMultiblockMachine m, FluidStack f) {
        long added = 0;
        for (FluidHatchPartMachine h : hatches(m, IO.IN)) {
            for (var s : h.tank.getStorages()) {
                int before = s.getFluid().getFluid() == f.getFluid() ? s.getFluidAmount() : 0;
                s.setFluid(new FluidStack(f.getFluid(), s.getCapacity()));
                added += s.getCapacity() - before;
            }
            h.tank.onContentsChanged();
        }
        return added;
    }

    public static long emptyOutputs(WorkableMultiblockMachine m, net.minecraft.world.level.material.Fluid f) {
        long n = 0;
        for (FluidHatchPartMachine h : hatches(m, IO.OUT))
            for (var s : h.tank.getStorages())
                if (s.getFluid().getFluid() == f) {
                    n += s.getFluidAmount();
                    s.setFluid(FluidStack.EMPTY);
                }
        return n;
    }

    public static void setProgress(RecipeLogic rl, int p) {
        set(rl, "progress", p);
    }

    public static Object get(Object o, String field) {
        try {
            for (Class<?> c = o.getClass(); c != null; c = c.getSuperclass())
                try {
                    var f = c.getDeclaredField(field);
                    f.setAccessible(true);
                    return f.get(o);
                } catch (NoSuchFieldException ignored) {}
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
        throw new IllegalStateException("no field " + field + " in " + o.getClass());
    }

    public static void set(Object o, String field, Object value) {
        try {
            for (Class<?> c = o.getClass(); c != null; c = c.getSuperclass())
                try {
                    var f = c.getDeclaredField(field);
                    f.setAccessible(true);
                    f.set(o, value);
                    return;
                } catch (NoSuchFieldException ignored) {}
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
        throw new IllegalStateException("no field " + field + " in " + o.getClass());
    }

    /** the machine's screen, built on the server side the way a player opening it would */
    public static void screen(ServerLevel level, MetaMachine m, String what) {
        try {
            var fp = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);
            if (!(m instanceof IUIMachine ui)) {
                check(what + " screen", false, "not a UI machine");
                return;
            }
            var mui = ui.createUI(fp);
            mui.initWidgets();
            check(what + " screen", mui.getFlatWidgetCollection().size() > 0, "{} widgets", mui.getFlatWidgetCollection().size());
        } catch (Throwable e) {
            check(what + " screen", false, "threw {}", e.toString());
            for (var el : e.getStackTrace()) if (el.getClassName().contains("omnicrox") || el.getClassName().contains("gtceu") || el.getClassName().contains("lowdrag")) log("  at {}", el);
        }
    }

    /** item entities lying around a spot, by item id */
    public static Map<String, Long> dropped(ServerLevel level, BlockPos at, int r) {
        Map<String, Long> sum = new TreeMap<>();
        for (ItemEntity e : level.getEntitiesOfClass(ItemEntity.class, new AABB(at).inflate(r)))
            sum.merge(BuiltInRegistries.ITEM.getKey(e.getItem().getItem()).toString(), (long) e.getItem().getCount(), Long::sum);
        return sum;
    }

    private static ServerLevel levelOf() {
        return net.minecraftforge.server.ServerLifecycleHooks.getCurrentServer().overworld();
    }

    public static ServerLevel level() {
        return levelOf();
    }
}
