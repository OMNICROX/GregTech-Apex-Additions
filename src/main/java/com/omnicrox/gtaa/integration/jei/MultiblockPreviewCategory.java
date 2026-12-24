package com.omnicrox.gtaa.integration.jei;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.common.xei.MultiblockPages;
import com.omnicrox.gtaa.client.preview.PreviewPanel;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** GT New Horizons-style multiblock structure pages, replacing GregTech's static JEI multiblock page: one tab per job */
public class MultiblockPreviewCategory implements IRecipeCategory<MultiblockPreviewCategory.Recipe> {

    /** MultiblockPreviewEmi drops EMI's copies of these pages by the "multiblock_preview" in the path */
    public static RecipeType<Recipe> type(MultiblockPages.Tab tab) {
        return RecipeType.create(GTAA.MOD_ID, "multiblock_preview" + (tab == MultiblockPages.ALL ? "" : "_" + tab.key()), Recipe.class);
    }

    public record Recipe(MultiblockMachineDefinition def, List<ItemStack> parts) {}

    private static final int OUT_OF_VIEW = -10000;

    private final MultiblockPages.Tab tab;
    private final RecipeType<Recipe> type;
    private final IDrawable background, icon;

    public MultiblockPreviewCategory(IGuiHelper gui, MultiblockPages.Tab tab) {
        this.tab = tab;
        type = type(tab);
        background = gui.createBlankDrawable(PreviewPanel.W, PreviewPanel.H);
        icon = gui.createDrawableItemStack(tab.icon());
    }

    static Recipe recipe(com.omnicrox.gtaa.client.preview.PreviewRecipes.Entry e) {
        return new Recipe(e.def(), e.parts());
    }

    @Override
    public RecipeType<Recipe> getRecipeType() {
        return type;
    }

    @Override
    public Component getTitle() {
        return Component.literal(tab.title());
    }

    @Override
    @SuppressWarnings("removal")
    public IDrawable getBackground() {
        return background;
    }

    @Override
    public int getWidth() {
        return PreviewPanel.W;
    }

    @Override
    public int getHeight() {
        return PreviewPanel.H;
    }

    /** the page draws its own frame; JEI's would make it wider than NEI Rewrite's 176 px window */
    @Override
    public boolean needsRecipeBorder() {
        return false;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, Recipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.OUTPUT, PreviewPanel.CONTROLLER_X, 0).addItemStack(recipe.def.asStack());
        // The panel draws the part list itself (counts follow the shape / tier); these are so the page is found from any part.
        // NEI doesn't look at invisible ingredients, and draws counts over a slot whatever its renderer: so real slots, out of view
        for (ItemStack part : recipe.parts) builder.addSlot(RecipeIngredientRole.INPUT, 0, OUT_OF_VIEW).addItemStack(part);
    }

    @Override
    public void draw(Recipe recipe, IRecipeSlotsView slots, GuiGraphics g, double mouseX, double mouseY) {
        com.omnicrox.gtaa.client.preview.PreviewRecipes.draw(recipe.def, g, (int) mouseX, (int) mouseY);
    }

    @Override
    public ResourceLocation getRegistryName(Recipe recipe) {
        return recipe.def.getId();
    }
}
