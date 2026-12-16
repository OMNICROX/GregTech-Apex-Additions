package com.omnicrox.gtaa.integration.emi;

import com.omnicrox.gtaa.config.MachineToggles;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;

/** EMI: the Multiblock Structure page, and hides multiblocks turned off in config/gtapexadditions-machines.toml. */
@EmiEntrypoint
public class GTAAEmiPlugin implements EmiPlugin {

    @Override
    public void register(EmiRegistry registry) {
        registry.removeEmiStacks(s -> MachineToggles.isDisabled(s.getItemStack()));
        try {
            MultiblockPreviewEmi.register(registry);
        } catch (Throwable t) {
            com.omnicrox.gtaa.GTAA.LOGGER.error("[GTAA] Multiblock Structure page for EMI failed to register", t);
        }
        try {
            ArchitectureShapesEmi.register(registry);
        } catch (Throwable t) {
            com.omnicrox.gtaa.GTAA.LOGGER.error("[GTAA] Architecture Fabricator pages for EMI failed to register", t);
        }
    }
}
