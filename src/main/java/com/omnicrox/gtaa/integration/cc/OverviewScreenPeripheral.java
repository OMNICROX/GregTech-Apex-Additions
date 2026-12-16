package com.omnicrox.gtaa.integration.cc;

import com.omnicrox.gtaa.common.status.MachineState;
import com.omnicrox.gtaa.common.status.MachineStatus;
import com.omnicrox.gtaa.common.status.screen.OverviewScreenBlockEntity;

import dan200.computercraft.api.ForgeComputerCraftAPI;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.LuaFunction;
import dan200.computercraft.api.lua.MethodResult;
import dan200.computercraft.api.peripheral.IPeripheral;
import net.minecraftforge.common.util.LazyOptional;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * CC: Tweaked peripheral "gtaa_overview" on every Overview Screen block: the machines the screen lists (same filter and
 * order, all pages). Only loaded when computercraft is (see {@link #register()}). Every method runs on the main thread.
 */
public final class OverviewScreenPeripheral implements IPeripheral {

    private final OverviewScreenBlockEntity block;

    private OverviewScreenPeripheral(OverviewScreenBlockEntity block) {
        this.block = block;
    }

    public static void register() {
        ForgeComputerCraftAPI.registerPeripheralProvider(OverviewScreenPeripheral::lookup);
    }

    /** the provider: one peripheral per screen block, made once and dropped with the block */
    public static LazyOptional<IPeripheral> lookup(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos,
                                                   net.minecraft.core.Direction side) {
        if (!(level.getBlockEntity(pos) instanceof OverviewScreenBlockEntity be)) return LazyOptional.empty();
        if (!(be.peripheral instanceof LazyOptional<?> lo) || !lo.isPresent()) be.peripheral = LazyOptional.of(() -> new OverviewScreenPeripheral(be));
        @SuppressWarnings("unchecked")
        LazyOptional<IPeripheral> out = (LazyOptional<IPeripheral>) be.peripheral;
        return out;
    }

    @Override
    public String getType() {
        return "gtaa_overview";
    }

    @Override
    public boolean equals(@Nullable IPeripheral other) {
        return other instanceof OverviewScreenPeripheral o && o.block == block;
    }

    @Override
    public Object getTarget() {
        return block;
    }

    private OverviewScreenBlockEntity origin() throws LuaException {
        if (block.isRemoved()) throw new LuaException("The screen is gone");
        return block.origin();
    }

    static Map<String, Object> table(MachineStatus s) {
        Map<String, Object> t = new HashMap<>();
        t.put("name", s.name().getString());
        t.put("id", s.machineId());
        t.put("x", s.pos().getX());
        t.put("y", s.pos().getY());
        t.put("z", s.pos().getZ());
        t.put("dimension", s.dimension().toString());
        t.put("state", s.state().name().toLowerCase(java.util.Locale.ROOT));
        t.put("stateLabel", s.state().label);
        t.put("problem", s.state().problem);
        t.put("reason", s.reason().getString());
        t.put("progress", s.progress());
        t.put("duration", s.duration());
        t.put("eut", s.eut());
        t.put("parallels", s.parallels());
        t.put("uptime", (double) s.stats().uptime);
        t.put("itemsPerMinute", (double) s.stats().itemsPerMinute);
        t.put("recipesDone", s.stats().recipesDone);
        return t;
    }

    /** every listed machine (1-based list) */
    @LuaFunction(mainThread = true)
    public final List<Map<String, Object>> getMachines() throws LuaException {
        List<Map<String, Object>> out = new ArrayList<>();
        for (MachineStatus s : origin().listed()) out.add(table(s));
        return out;
    }

    /** the listed machines with a problem the player has to fix */
    @LuaFunction(mainThread = true)
    public final List<Map<String, Object>> getProblems() throws LuaException {
        List<Map<String, Object>> out = new ArrayList<>();
        for (MachineStatus s : origin().listed()) if (s.state().problem) out.add(table(s));
        return out;
    }

    /** total, running, problems */
    @LuaFunction(mainThread = true)
    public final MethodResult count() throws LuaException {
        int run = 0, prob = 0;
        List<MachineStatus> l = origin().listed();
        for (MachineStatus s : l) {
            if (s.state() == MachineState.RUNNING) run++;
            if (s.state().problem) prob++;
        }
        return MethodResult.of(l.size(), run, prob);
    }

    /** points every online player of the screen's team to the index-th machine of getMachines() (1-based) for 30 s */
    @LuaFunction(mainThread = true)
    public final boolean highlight(int index) throws LuaException {
        List<MachineStatus> l = origin().listed();
        if (index < 1 || index > l.size()) throw new LuaException("index out of range (1-" + l.size() + ")");
        return origin().highlightForTeam(l.get(index - 1));
    }
}
