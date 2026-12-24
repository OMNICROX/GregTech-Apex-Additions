package com.omnicrox.gtaa.integration.jei;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.omnicrox.gtaa.GTAA;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

@JeiPlugin
public class GTAAJeiPlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return GTAA.id("jei_plugin");
    }

    private static boolean on() {
        try {
            return com.omnicrox.gtaa.config.GTAAClientConfig.PREVIEW_ENABLED.get();
        } catch (Throwable t) {
            return true;
        }
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        var gui = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(new BottledChaosCategories.RouteCategory(gui), new BottledChaosCategories.PackCategory(gui));
        if (com.omnicrox.gtaa.common.arch.ArchShapes.available()) registration.addRecipeCategories(new ArchitectureShapesCategory(gui));
        if (!on()) return;
        for (var tab : com.omnicrox.gtaa.common.xei.MultiblockPages.viewerTabs())
            registration.addRecipeCategories(new MultiblockPreviewCategory(gui, tab));
        // our page replaces GregTech's, which builds a full 3D preview widget for every multiblock while JEI starts
        // (most of GregTech's ~15 s there): with its page hidden anyway, tell GregTech to skip them
        com.omnicrox.gtaa.client.preview.PreviewRecipes.skipGregTechPages();
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(BottledChaosCategories.RouteCategory.TYPE, BottledChaosCategories.routes());
        registration.addRecipes(BottledChaosCategories.PackCategory.TYPE, BottledChaosCategories.packs());
        if (com.omnicrox.gtaa.common.arch.ArchShapes.available())
            registration.addRecipes(ArchitectureShapesCategory.TYPE, ArchitectureShapesCategory.all());
        if (!on()) return;
        for (var tab : com.omnicrox.gtaa.common.xei.MultiblockPages.viewerTabs())
            registration.addRecipes(MultiblockPreviewCategory.type(tab),
                    com.omnicrox.gtaa.client.preview.PreviewRecipes.of(tab).stream().map(MultiblockPreviewCategory::recipe).toList());
    }

    @Override
    public void registerRecipeCatalysts(mezz.jei.api.registration.IRecipeCatalystRegistration registration) {
        var controller = com.omnicrox.gtaa.common.data.GTAABottledChaosMachines.BOTTLED_CHAOS.asStack();
        registration.addRecipeCatalyst(controller, BottledChaosCategories.RouteCategory.TYPE, BottledChaosCategories.PackCategory.TYPE);
        if (com.omnicrox.gtaa.common.arch.ArchShapes.available())
            registration.addRecipeCatalyst(com.omnicrox.gtaa.common.data.GTAAGTPPMachines.ARCHITECTURE_FABRICATOR.asStack(), ArchitectureShapesCategory.TYPE);
        bloodMagicCatalyst(registration);
    }

    /** the Blood Soul Sacrificial Array runs Blood Magic's own recipes, so it stands on Blood Magic's pages */
    private static void bloodMagicCatalyst(mezz.jei.api.registration.IRecipeCatalystRegistration registration) {
        var array = com.omnicrox.gtaa.common.data.GTAAModdedMachines.BLOOD_SOUL_SACRIFICIAL_ARRAY;
        if (array == null || com.omnicrox.gtaa.config.MachineToggles.isDisabled(array.getId())) return;
        for (String page : new String[] { "altar.BloodAltarRecipeCategory", "alchemytable.AlchemyTableRecipeCategory", "array.AlchemyArrayCraftingCategory" }) {
            try {
                Class<?> c = Class.forName("wayoftime.bloodmagic.compat.jei." + page);
                for (var f : c.getFields())
                    if (f.getType() == RecipeType.class) registration.addRecipeCatalyst(array.asStack(), (RecipeType<?>) f.get(null));
            } catch (Throwable t) {
                GTAA.LOGGER.debug("[GTAA] no Blood Magic page {}: {}", page, t.toString());
            }
        }
    }

    @Override
    public void registerAdvanced(mezz.jei.api.registration.IAdvancedRegistration registration) {
        // Architecture Fabricator pages for any looked-up block or shape item, made on demand like AE2's facades
        if (com.omnicrox.gtaa.common.arch.ArchShapes.available()) registration.addRecipeManagerPlugin(new ArchitectureShapesLookup());
    }

    private static IJeiRuntime runtime;

    /** dev only (GuiShotTest "jeishapes"): opens the Architecture Fabricator's shape pages */
    public static void showShapes() {
        if (runtime != null) runtime.getRecipesGui().showTypes(List.of(ArchitectureShapesCategory.TYPE));
    }

    /** dev only (GuiShotTest "jeiuses" / "jeishape"): shows the uses (or recipes) of a stack, as a player's lookup would */
    public static void showFocus(net.minecraft.world.item.ItemStack stack, boolean output) {
        if (runtime == null) return;
        var role = output ? mezz.jei.api.recipe.RecipeIngredientRole.OUTPUT : mezz.jei.api.recipe.RecipeIngredientRole.INPUT;
        runtime.getRecipesGui().show(runtime.getJeiHelpers().getFocusFactory().createFocus(role, mezz.jei.api.constants.VanillaTypes.ITEM_STACK, stack));
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        GTAAJeiPlugin.runtime = runtime;
        // multiblocks turned off in config/gtapexadditions-machines.toml leave JEI, and so do
        var off = new ArrayList<net.minecraft.world.item.ItemStack>();
        for (var id : com.omnicrox.gtaa.config.MachineToggles.disabled()) {
            var item = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(id);
            if (item != null && item != net.minecraft.world.item.Items.AIR) off.add(new net.minecraft.world.item.ItemStack(item));
        }
        if (!off.isEmpty()) runtime.getIngredientManager().removeIngredientsAtRuntime(mezz.jei.api.constants.VanillaTypes.ITEM_STACK, off);
        com.omnicrox.gtaa.client.RecipeViewerWarmup.schedule();
        com.omnicrox.gtaa.client.preview.PreviewPanel.SHOW_RECIPES = (stack, uses) -> {
            try {
                var focus = runtime.getJeiHelpers().getFocusFactory().createFocus(
                        uses ? mezz.jei.api.recipe.RecipeIngredientRole.INPUT : mezz.jei.api.recipe.RecipeIngredientRole.OUTPUT,
                        mezz.jei.api.constants.VanillaTypes.ITEM_STACK, stack);
                runtime.getRecipesGui().show(focus);
            } catch (Throwable ignored) {}
        };
        if (!on() || !com.omnicrox.gtaa.config.GTAAClientConfig.PREVIEW_HIDE_GREGTECH.get()) return;
        // GregTech's own (static under NEI) multiblock page goes away
        try {
            runtime.getRecipeManager().hideRecipeCategory(
                    com.gregtechceu.gtceu.integration.jei.multipage.MultiblockInfoCategory.RECIPE_TYPE);
        } catch (Throwable t) {
            try {
                var type = runtime.getRecipeManager().getRecipeType(new ResourceLocation("gtceu", "multiblock_info"));
                type.ifPresent(rt -> runtime.getRecipeManager().hideRecipeCategory((RecipeType<?>) rt));
            } catch (Throwable ignored) {}
        }
        com.omnicrox.gtaa.client.preview.MultiblockPreview.releaseAll();
    }
}
