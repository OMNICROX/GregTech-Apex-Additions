package com.omnicrox.gtaa.integration.jei;

import com.omnicrox.gtaa.common.arch.ArchShapes;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.recipe.IFocus;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.advanced.IRecipeManagerPlugin;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.List;

/**
 * Architecture Fabricator pages made on demand, the way AE2 shows facades: looking up the uses of any block the
 * sawbench takes lists every shape in that block, and looking up the recipe of a shape item shows its page. Nothing
 * is registered, nothing is added to the item list, and browsing the category only shows the cycling pages; the
 * 16 blocks those pages already cycle through are left to them so a lookup never shows a page twice.
 * NEI Rewrite asks JEI's recipe manager on lookups too, so these pages show up there as well.
 */
public class ArchitectureShapesLookup implements IRecipeManagerPlugin {

    private static final RecipeType<ArchitectureShapesCategory.Shape> TYPE = ArchitectureShapesCategory.TYPE;

    @Override
    public <V> List<RecipeType<?>> getRecipeTypes(IFocus<V> focus) {
        return shapes(focus).isEmpty() ? List.of() : List.of(TYPE);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T, V> List<T> getRecipes(IRecipeCategory<T> category, IFocus<V> focus) {
        if (!TYPE.equals(category.getRecipeType())) return List.of();
        return (List<T>) shapes(focus);
    }

    /** browsing the category: the registered cycling pages only */
    @Override
    public <T> List<T> getRecipes(IRecipeCategory<T> category) {
        return List.of();
    }

    private static List<ArchitectureShapesCategory.Shape> shapes(IFocus<?> focus) {
        try {
            if (!ArchShapes.available()) return List.of();
            ItemStack stack = focus.checkedCast(VanillaTypes.ITEM_STACK).map(f -> f.getTypedValue().getIngredient()).orElse(ItemStack.EMPTY);
            if (stack.isEmpty()) return List.of();
            RecipeIngredientRole role = focus.getRole();
            if (role == RecipeIngredientRole.INPUT) return uses(stack);
            if (role == RecipeIngredientRole.OUTPUT) return made(stack);
        } catch (RuntimeException ignored) {
            // a lookup must never break the recipe screen
        }
        return List.of();
    }

    /** every shape in a looked-up block */
    private static List<ArchitectureShapesCategory.Shape> uses(ItemStack stack) {
        if (!(stack.getItem() instanceof BlockItem bi) || !ArchShapes.acceptable(stack)) return List.of();
        Block block = bi.getBlock();
        if (cycled(block)) return List.of();
        List<ArchitectureShapesCategory.Shape> out = new ArrayList<>();
        for (ArchitectureShapesCategory.Shape s : ArchitectureShapesCategory.all()) out.add(new ArchitectureShapesCategory.Shape(s.id(), block));
        return out;
    }

    /** the page of a looked-up shape or Face Panel */
    private static List<ArchitectureShapesCategory.Shape> made(ItemStack stack) {
        int shape = ArchShapes.shapeOf(stack);
        if (shape < 0 || !ArchShapes.valid(shape)) return List.of();
        Block base = ArchShapes.baseOf(stack);
        if (base == null || cycled(base) || !ArchShapes.acceptable(new ItemStack(base))) return List.of();
        return List.of(new ArchitectureShapesCategory.Shape(shape, base));
    }

    private static boolean cycled(Block block) {
        for (Block b : ArchitectureShapesCategory.MATERIALS) if (b == block) return true;
        return false;
    }
}
