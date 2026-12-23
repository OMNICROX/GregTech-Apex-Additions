package com.omnicrox.gtaa.common.gui.gtnh;

import com.gregtechceu.gtceu.api.gui.fancy.IFancyConfigurator;
import com.gregtechceu.gtceu.api.machine.fancyconfigurator.FancyInvConfigurator;

import net.minecraftforge.items.IItemHandlerModifiable;

/**
 * A multiblock with GT5U's controller slot (a turbine rotor, a nanite ...): its GTNH-style screen gets the slot in the
 * button column. Such a machine may still add a configurator holding the same slot for GregTech Modern's screen; the
 * GTNH screen leaves that one out (see {@link #gtnhSlotConfigurator}).
 */
public interface GtnhControllerSlot {

    IItemHandlerModifiable gtnhControllerSlot();

    /**
     * Whether this configurator (for GregTech Modern's screen) only holds the controller slot, so the GTNH screen's slot
     * replaces it. Default: GregTech's inventory configurator over that same slot. Machines whose slot configurator is
     * their own class say so here.
     */
    default boolean gtnhSlotConfigurator(IFancyConfigurator c) {
        if (!(c instanceof FancyInvConfigurator)) return false;
        try {
            var f = FancyInvConfigurator.class.getDeclaredField("inventory");
            f.setAccessible(true);
            return f.get(c) == gtnhControllerSlot();
        } catch (Throwable t) {
            return false;
        }
    }
}
