package com.omnicrox.gtaa.integration.emi;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.common.xei.MultiblockPages;
import com.omnicrox.gtaa.client.preview.PreviewPanel;
import com.omnicrox.gtaa.client.preview.PreviewRecipes;

import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The Multiblock Structure pages as native EMI recipes (GitHub issue #1): the same tabs and 3D page the JEI / NEI version
 * draws, found from the controller (recipes) and from every block it is built from (uses).
 */
public final class MultiblockPreviewEmi {

    private MultiblockPreviewEmi() {}

    private static EmiRecipeCategory category(MultiblockPages.Tab tab) {
        return new EmiRecipeCategory(GTAA.id("multiblock_structure" + (tab == MultiblockPages.ALL ? "" : "_" + tab.key())), EmiStack.of(tab.icon())) {
            @Override
            public Component getName() {
                return Component.literal(tab.title());
            }
        };
    }

    public static final class Page implements EmiRecipe {
        private final EmiRecipeCategory category;
        private final MultiblockMachineDefinition def;
        private final ResourceLocation id;
        private final List<EmiIngredient> inputs;
        private final List<EmiStack> outputs;

        Page(EmiRecipeCategory category, PreviewRecipes.Entry e) {
            this.category = category;
            this.def = e.def();
            this.id = GTAA.id("/multiblock_structure/" + e.def().getId().getNamespace() + "/" + e.def().getId().getPath());
            List<EmiIngredient> in = new ArrayList<>();
            for (ItemStack s : e.parts()) if (!s.isEmpty()) in.add(EmiStack.of(s));
            this.inputs = in;
            this.outputs = List.of(EmiStack.of(e.def().asStack()));
        }

        @Override
        public EmiRecipeCategory getCategory() {
            return category;
        }

        @Override
        public ResourceLocation getId() {
            return id;
        }

        @Override
        public List<EmiIngredient> getInputs() {
            return inputs;
        }

        @Override
        public List<EmiStack> getOutputs() {
            return outputs;
        }

        @Override
        public int getDisplayWidth() {
            return PreviewPanel.W;
        }

        @Override
        public int getDisplayHeight() {
            return PreviewPanel.H;
        }

        @Override
        public boolean supportsRecipeTree() {
            return false;
        }

        @Override
        public void addWidgets(WidgetHolder widgets) {
            widgets.addDrawable(0, 0, PreviewPanel.W, PreviewPanel.H, (g, mx, my, delta) -> PreviewRecipes.draw(def, g, mx, my));
            // the controller, so its recipes and uses are a click away (the panel leaves this corner free, as in JEI)
            widgets.addSlot(outputs.get(0), PreviewPanel.W - 18, -2).drawBack(false).recipeContext(this);
        }
    }

    static void register(dev.emi.emi.api.EmiRegistry registry) {
        if (!PreviewRecipes.enabled()) return;
        PreviewRecipes.skipGregTechPages();
        Map<MultiblockPages.Tab, EmiRecipeCategory> categories = new LinkedHashMap<>();
        for (var tab : MultiblockPages.viewerTabs()) categories.put(tab, category(tab));
        categories.values().forEach(registry::addCategory);
        registry.addDeferredRecipes(add -> {
            categories.forEach((tab, category) -> {
                for (PreviewRecipes.Entry e : PreviewRecipes.of(tab)) add.accept(new Page(category, e));
            });
            GTAA.LOGGER.info("[GTAA] EMI: {} Multiblock Structure pages", PreviewRecipes.all().size());
        });
        // no doubles: EMI's copy of our JEI page (JEI installed too), and GregTech's own page when that is hidden
        boolean hideGt = PreviewRecipes.hideGregTech();
        registry.removeRecipes(r -> {
            ResourceLocation cat = r.getCategory().getId();
            if (r instanceof Page) return false;
            if (cat.getNamespace().equals(GTAA.MOD_ID) && cat.getPath().contains("multiblock_preview")) return true;
            return hideGt && cat.getNamespace().equals("gtceu") && cat.getPath().contains("multiblock_info");
        });
        // the panel's part list: left click = recipes, right click = uses, through EMI when it is the viewer
        com.omnicrox.gtaa.client.preview.PreviewPanel.SHOW_RECIPES = (stack, uses) -> {
            try {
                if (uses) dev.emi.emi.api.EmiApi.displayUses(EmiStack.of(stack));
                else dev.emi.emi.api.EmiApi.displayRecipes(EmiStack.of(stack));
            } catch (Throwable ignored) {}
        };
    }
}
