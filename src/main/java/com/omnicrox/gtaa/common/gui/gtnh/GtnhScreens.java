package com.omnicrox.gtaa.common.gui.gtnh;

import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.lowdragmc.lowdraglib.gui.modular.ModularUI;
import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.config.GTAAServerConfig;

import net.minecraft.world.entity.player.Player;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Picks the GTNH-style screen for plain multiblocks (see {@link GTAAServerConfig}): a machine qualifies when no class
 * between it and GregTech's WorkableElectricMultiblockMachine adds screen extras (configurators, side tabs, its own
 * main page or screen), because those only exist in GregTech Modern's screen.
 */
public final class GtnhScreens {

    private GtnhScreens() {}

    private static final Map<Class<?>, Boolean> PLAIN = new ConcurrentHashMap<>();
    private static final String[] EXTRAS = { "attachConfigurators", "attachSideTabs", "createMainPage", "createUIWidget", "createUI" };

    static boolean plain(Class<?> type) {
        return PLAIN.computeIfAbsent(type, t -> {
            for (Class<?> c = t; c != null && c != WorkableElectricMultiblockMachine.class; c = c.getSuperclass())
                for (var m : c.getDeclaredMethods())
                    for (String e : EXTRAS) if (m.getName().equals(e)) return false;
            return true;
        });
    }

    /** the casing look of a steam machine's screen: 1 bronze, 2 steel (no steel steam multiblocks in this version) */
    public static int steamTier(com.gregtechceu.gtceu.api.machine.MetaMachine m) {
        return 1;
    }

    /** the GTNH-style screen for this machine, or null for GregTech Modern's */
    public static ModularUI screenFor(WorkableElectricMultiblockMachine m, Player player) {
        GTAAServerConfig.Screens mode = GTAAServerConfig.screens();
        if (mode == GTAAServerConfig.Screens.OFF) return null;
        if (mode == GTAAServerConfig.Screens.GTAA && !GTAA.MOD_ID.equals(m.getDefinition().getId().getNamespace())) return null;
        if (!plain(m.getClass())) return null;
        return new GtnhMachineUI(m, player, GtnhMachineUI.Style.GT).terminal().standardGapRow().powerColumn().build();
    }
}
