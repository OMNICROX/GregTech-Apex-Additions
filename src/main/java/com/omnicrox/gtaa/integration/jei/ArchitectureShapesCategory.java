package com.omnicrox.gtaa.integration.jei;

import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.common.arch.ArchShapes;
import com.omnicrox.gtaa.common.data.GTAAGTPPMachines;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.jetbrains.annotations.Nullable;

/**
 * The Architecture Fabricator's shapes in JEI: one page per sawbench shape instead of a recipe per block and shape
 * (that would be tens of thousands). The input and output slots cycle through a set of common blocks in step (a
 * focus link), so "uses of Block of Quartz" finds the shapes in quartz, and moving a page into an AE2 Pattern
 * Encoding Terminal encodes the block shown; the machine makes any block's shape from such a pattern. Any other
 * block gets its pages only when it is looked up, like AE2's facades ({@link ArchitectureShapesLookup}).
 */
public class ArchitectureShapesCategory implements IRecipeCategory<ArchitectureShapesCategory.Shape> {

    /** a shape page: {@code material} null = the page that cycles through {@link #MATERIALS} (registered, browsable);
     *  otherwise a page made on demand for one looked-up block or shape item ({@link ArchitectureShapesLookup}) */
    public record Shape(int id, @Nullable Block material) {}

    public static final RecipeType<Shape> TYPE = RecipeType.create(GTAA.MOD_ID, "architecture_shapes", Shape.class);
    static final int W = 150, H = 50;

    /** the blocks the pages cycle through */
    static final Block[] MATERIALS = { Blocks.OAK_PLANKS, Blocks.STONE_BRICKS, Blocks.QUARTZ_BLOCK, Blocks.SMOOTH_STONE, Blocks.SPRUCE_PLANKS,
            Blocks.DEEPSLATE_BRICKS, Blocks.SANDSTONE, Blocks.WHITE_CONCRETE, Blocks.POLISHED_ANDESITE, Blocks.BRICKS, Blocks.DARK_OAK_PLANKS,
            Blocks.PRISMARINE_BRICKS, Blocks.GLASS, Blocks.COBBLESTONE, Blocks.BLACKSTONE, Blocks.CHERRY_PLANKS };

    private final IDrawable icon, background, arrow;

    public ArchitectureShapesCategory(IGuiHelper gui) {
        icon = gui.createDrawableItemStack(GTAAGTPPMachines.ARCHITECTURE_FABRICATOR.asStack());
        background = gui.createBlankDrawable(W, H);
        arrow = gui.getRecipeArrow();
    }

    public static List<Shape> all() {
        List<Shape> out = new ArrayList<>();
        if (!ArchShapes.available()) return out;
        Set<Integer> seen = new LinkedHashSet<>();
        for (int[] page : ArchShapes.pages()) for (int s : page) if (ArchShapes.used(s, false) > 0 && seen.add(s)) out.add(new Shape(s, null));
        return out;
    }

    @Override public RecipeType<Shape> getRecipeType() { return TYPE; }
    @Override public Component getTitle() { return Component.literal("Architecture Fabricator"); }
    @Override public int getWidth() { return W; }
    @Override public int getHeight() { return H; }
    @Override public IDrawable getIcon() { return icon; }
    @Override @SuppressWarnings("removal") public IDrawable getBackground() { return background; }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, Shape r, IFocusGroup focuses) {
        int made = ArchShapes.made(r.id());
        List<ItemStack> ins = new ArrayList<>(), outs = new ArrayList<>();
        for (Block b : r.material() != null ? new Block[] { r.material() } : MATERIALS) {
            ItemStack in = new ItemStack(b);
            ItemStack out = ArchShapes.result(r.id(), ArchShapes.stateOf(in), made);
            if (out.isEmpty()) continue;
            in.setCount(ArchShapes.used(r.id(), ArchShapes.isSlab(in)));
            ins.add(in);
            outs.add(out);
        }
        var in = builder.addSlot(RecipeIngredientRole.INPUT, 22, 18).addItemStacks(ins);
        var out = builder.addSlot(RecipeIngredientRole.OUTPUT, 84, 18).addItemStacks(outs);
        builder.createFocusLink(in, out);
        builder.addSlot(RecipeIngredientRole.CATALYST, 1, 18).addItemStack(GTAAGTPPMachines.ARCHITECTURE_FABRICATOR.asStack());
    }

    @Override
    public void draw(Shape r, IRecipeSlotsView slots, GuiGraphics g, double mouseX, double mouseY) {
        var font = Minecraft.getInstance().font;
        g.drawString(font, ArchShapes.title(r.id()), 0, 2, 0xFF404040, false);
        arrow.draw(g, 50, 18);
        g.pose().pushPose();
        g.pose().translate(0, 41, 0);
        g.pose().scale(0.6f, 0.6f, 1);
        String note = r.material() == null ? "Any block works; slabs take twice as many"
                : r.material() instanceof net.minecraft.world.level.block.SlabBlock ? "Slabs take twice as many" : "";
        g.drawString(font, note, 0, 0, 0xFF707070, false);
        g.pose().popPose();
    }

    @Override
    public ResourceLocation getRegistryName(Shape r) {
        if (r.material() == null) return GTAA.id("architecture_shape/" + r.id());
        ResourceLocation b = BuiltInRegistries.BLOCK.getKey(r.material());
        return GTAA.id("architecture_shape/" + r.id() + "/" + b.getNamespace() + "/" + b.getPath());
    }
}
