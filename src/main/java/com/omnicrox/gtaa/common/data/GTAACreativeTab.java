package com.omnicrox.gtaa.common.data;

import com.gregtechceu.gtceu.api.block.MetaMachineBlock;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.stack.MaterialEntry;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.common.data.GTCreativeModeTabs;
import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.common.xei.MultiblockPages;
import com.tterrag.registrate.util.entry.RegistryEntry;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Supplier;

import static com.omnicrox.gtaa.GTAA.REGISTRATE;

/**
 * GTAA's creative tabs. Everything is registered under MAIN (REGISTRATE.creativeModeTab); each tab then shows the part of
 * it that {@link #kind} gives it, so a new item never has to name its tab. JEI lists items in the order of these tabs.
 */
public class GTAACreativeTab {

    /** in the order of the tabs */
    private enum Kind {
        MULTIBLOCK("main"), MACHINE("machines"), BLOCK("blocks"), ITEM("items"), MATERIAL("materials"), FLUID("fluids");

        final String id;

        Kind(String id) {
            this.id = id;
        }
    }

    /** the multiblocks, in the order of their Multiblock Structure pages */
    public static final RegistryEntry<CreativeModeTab> MAIN = tab("GTAA Multiblocks", Kind.MULTIBLOCK, () -> new ItemStack(Items.NETHER_STAR));

    static {
        tab("GTAA Machines and Hatches", Kind.MACHINE, item("antimatter_hatch"));
        tab("GTAA Casings and Blocks", Kind.BLOCK, item("molybdenum_disilicide_coil"));
        tab("GTAA Circuits and Items", Kind.ITEM, item("transcendent_processor"));
        tab("GTAA Materials", Kind.MATERIAL, item("abyssal_alloy_ingot"));
        tab("GTAA Fluids", Kind.FLUID, item("boundless_cosmic_solder_bucket"));
        REGISTRATE.creativeModeTab(() -> MAIN);
    }

    public static void init() {}

    private static RegistryEntry<CreativeModeTab> tab(String title, Kind kind, Supplier<ItemStack> icon) {
        String id = kind.id;
        return REGISTRATE.defaultCreativeTab(id, b -> {
            b.displayItems(only(kind)).icon(icon).title(REGISTRATE.addLang("itemGroup", GTAA.id(id), title));
            // Forge sorts tabs by name unless they say what they come after
            if (kind != Kind.MULTIBLOCK) b.withTabsBefore(GTAA.id(Kind.values()[kind.ordinal() - 1].id));
        }).register();
    }

    /** by name, because this class is loaded before the items are */
    private static Supplier<ItemStack> item(String id) {
        return () -> new ItemStack(ForgeRegistries.ITEMS.getValue(GTAA.id(id)));
    }

    private static Kind kind(ItemStack stack) {
        if (stack.getItem() instanceof BucketItem) return Kind.FLUID;
        if (stack.getItem() instanceof BlockItem b && b.getBlock() instanceof MetaMachineBlock m)
            return m.getDefinition() instanceof MultiblockMachineDefinition ? Kind.MULTIBLOCK : Kind.MACHINE;
        MaterialEntry material = ChemicalHelper.getMaterialEntry(stack.getItem());
        if (material != null && !material.isEmpty()) return Kind.MATERIAL;
        return stack.getItem() instanceof BlockItem ? Kind.BLOCK : Kind.ITEM;
    }

    private static CreativeModeTab.DisplayItemsGenerator only(Kind kind) {
        return (params, out) -> {
            List<ItemStack> multiblocks = new ArrayList<>();
            hiding(new GTCreativeModeTabs.RegistrateDisplayItemsGenerator("main", REGISTRATE)).accept(params, (stack, vis) -> {
                if (kind(stack) != kind) return;
                if (kind == Kind.MULTIBLOCK) multiblocks.add(stack);
                else out.accept(stack, vis);
            });
            multiblocks.sort(Comparator.comparing(
                    s -> (MultiblockMachineDefinition) ((MetaMachineBlock) ((BlockItem) s.getItem()).getBlock()).getDefinition(), MultiblockPages.ORDER));
            out.acceptAll(multiblocks);
        };
    }

    /** leaves out multiblocks turned off in config/gtapexadditions-machines.toml, and Blood Magic blocks without Blood Magic */
    private static CreativeModeTab.DisplayItemsGenerator hiding(CreativeModeTab.DisplayItemsGenerator inner) {
        return (params, out) -> inner.accept(params, (stack, vis) -> {
            if (!com.omnicrox.gtaa.config.MachineToggles.isDisabled(stack) && !GTAAPortsC3Parts.isHidden(stack))
                out.accept(stack, vis);
        });
    }
}
