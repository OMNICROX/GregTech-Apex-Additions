package com.omnicrox.gtaa.client.preview;

import com.omnicrox.gtaa.common.xei.MultiblockPages;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.registry.GTRegistries;

import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * The Multiblock Structure pages, shared by the JEI and EMI plugins: one per multiblock (minus those turned off in
 * config/gtapexadditions-machines.toml), with the blocks it is built from so the page shows up as a "use" of any of
 * them. Neither viewer's classes are touched here.
 */
public final class PreviewRecipes {

    private PreviewRecipes() {}

    public record Entry(MultiblockMachineDefinition def, List<ItemStack> parts) {}

    public static boolean enabled() {
        try {
            return com.omnicrox.gtaa.config.GTAAClientConfig.PREVIEW_ENABLED.get();
        } catch (Throwable t) {
            return true;
        }
    }

    public static boolean hideGregTech() {
        try {
            return com.omnicrox.gtaa.config.GTAAClientConfig.PREVIEW_HIDE_GREGTECH.get();
        } catch (Throwable t) {
            return true;
        }
    }

    public static Entry entry(MultiblockMachineDefinition def) {
        List<ItemStack> parts;
        try {
            com.omnicrox.gtaa.common.glass.GTAAGlass.previewedLimit = -1;
            var shapes = def.getMatchingShapes();
            com.omnicrox.gtaa.client.GTAABlockTooltips.index(def, shapes);   // the tooltips' "Used in", from the same pass
            parts = shapes.isEmpty() ? List.of(def.asStack()) : MultiblockPreview.parts(shapes.get(0), def.get().self());
        } catch (Throwable t) {
            parts = List.of(def.asStack());
        }
        return new Entry(def, parts);
    }

    private static List<Entry> cache;

    /** every page, tab by tab and by tier inside a tab; worked out once and shared when both JEI and EMI ask */
    public static synchronized List<Entry> all() {
        if (cache != null) return cache;
        List<Entry> out = new ArrayList<>();
        for (var def : GTRegistries.MACHINES.values())
            if (def instanceof MultiblockMachineDefinition m && !com.omnicrox.gtaa.config.MachineToggles.isDisabled(def.getId()))
                out.add(entry(m));
        out.sort(java.util.Comparator.comparing(Entry::def, MultiblockPages.ORDER)); // GregTech's registry has no order
        cache = out;
        return out;
    }

    /** the pages of one of {@link MultiblockPages#viewerTabs()} */
    public static List<Entry> of(MultiblockPages.Tab tab) {
        if (tab == MultiblockPages.ALL) return all();
        return all().stream().filter(e -> MultiblockPages.tab(e.def()) == tab).toList();
    }

    /** stop GregTech building its own 3D page for every multiblock (most of its viewer start-up time) */
    public static void skipGregTechPages() {
        if (!enabled() || !hideGregTech()) return;
        for (var def : GTRegistries.MACHINES.values())
            if (def instanceof MultiblockMachineDefinition m) m.setRenderXEIPreview(false);
    }

    /** draws the page at the pose's origin (both viewers translate to the page first) */
    public static void draw(MultiblockMachineDefinition def, net.minecraft.client.gui.GuiGraphics g, int mouseX, int mouseY) {
        MultiblockPreview p = MultiblockPreview.of(def);
        PreviewInput.drawn(p, g);
        PreviewPanel.draw(p, g, mouseX, mouseY);
    }
}
