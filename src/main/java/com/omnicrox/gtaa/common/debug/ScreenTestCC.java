package com.omnicrox.gtaa.common.debug;

import com.omnicrox.gtaa.common.status.screen.OverviewScreenBlockEntity;

import dan200.computercraft.api.peripheral.IPeripheral;
import net.minecraft.core.Direction;

import java.util.List;
import java.util.Map;

/** ScreenTest's CC: Tweaked part (only loaded with computercraft): asks the screen's peripheral like a computer would. */
final class ScreenTestCC {

    private ScreenTestCC() {}

    static void run(OverviewScreenBlockEntity be, ScreenTest.Checker c) {
        var lo = com.omnicrox.gtaa.integration.cc.OverviewScreenPeripheral.lookup(be.getLevel(), be.getBlockPos(), Direction.NORTH);
        c.check(lo.isPresent(), "the peripheral provider answers for the screen: {}", lo.map(IPeripheral::getType).orElse("-"));
        try {
            var p = new com.omnicrox.gtaa.common.status.screen.OverviewScreenBlockEntity[] { be };
            var periph = newPeripheral(p[0]);
            c.check("gtaa_overview".equals(periph.getType()), "peripheral type {}", periph.getType());
            var m = periph.getClass();
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> machines = (List<Map<String, Object>>) m.getMethod("getMachines").invoke(periph);
            c.check(!machines.isEmpty() && machines.get(0).containsKey("state") && machines.get(0).containsKey("uptime"),
                    "getMachines(): {} machines, first {}", machines.size(), machines.isEmpty() ? "-" : machines.get(0));
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> problems = (List<Map<String, Object>>) m.getMethod("getProblems").invoke(periph);
            Object count = m.getMethod("count").invoke(periph);
            Object[] vals = (Object[]) count.getClass().getMethod("getResult").invoke(count);
            c.check(vals.length == 3 && ((Number) vals[2]).intValue() == problems.size(), "count() = {} {} {}, getProblems() {}",
                    vals[0], vals[1], vals[2], problems.size());
            Object hl = m.getMethod("highlight", int.class).invoke(periph, 1);
            c.check(hl instanceof Boolean, "highlight(1) = {}", hl);
        } catch (Throwable e) {
            c.check(false, "peripheral call failed: {}", e.toString());
        }
    }

    private static IPeripheral newPeripheral(OverviewScreenBlockEntity be) throws Exception {
        var ctor = com.omnicrox.gtaa.integration.cc.OverviewScreenPeripheral.class.getDeclaredConstructor(OverviewScreenBlockEntity.class);
        ctor.setAccessible(true);
        return ctor.newInstance(be);
    }
}
