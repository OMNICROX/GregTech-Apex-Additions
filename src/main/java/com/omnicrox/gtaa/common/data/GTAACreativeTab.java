package com.omnicrox.gtaa.common.data;

import com.gregtechceu.gtceu.common.data.GTCreativeModeTabs;
import com.omnicrox.gtaa.GTAA;
import com.tterrag.registrate.util.entry.RegistryEntry;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import static com.omnicrox.gtaa.GTAA.REGISTRATE;

public class GTAACreativeTab {

    public static final RegistryEntry<CreativeModeTab> MAIN = REGISTRATE.defaultCreativeTab("main",
            b -> b.displayItems(hiding(new GTCreativeModeTabs.RegistrateDisplayItemsGenerator("main", REGISTRATE)))
                    .icon(() -> new ItemStack(Items.NETHER_STAR))
                    .title(REGISTRATE.addLang("itemGroup", GTAA.id("main"), GTAA.NAME))
                    .build())
            .register();

    static {
        REGISTRATE.creativeModeTab(() -> MAIN);
    }

    public static void init() {}

    /** leaves out multiblocks turned off in config/gtapexadditions-machines.toml */
    private static CreativeModeTab.DisplayItemsGenerator hiding(CreativeModeTab.DisplayItemsGenerator inner) {
        return (params, out) -> inner.accept(params, (stack, vis) -> {
            if (!com.omnicrox.gtaa.config.MachineToggles.isDisabled(stack)) out.accept(stack, vis);
        });
    }
}
