package com.omnicrox.gtaa.integration.emi;

import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.common.arch.ArchShapes;
import com.omnicrox.gtaa.common.data.GTAAGTPPMachines;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

import java.util.LinkedHashSet;
import java.util.Set;

/** EMI's copy of the Architecture Fabricator's shape pages (JEI's cycle through blocks; EMI has no focus link, so oak). */
public final class ArchitectureShapesEmi {

    private ArchitectureShapesEmi() {}

    public static final EmiRecipeCategory CATEGORY = new EmiRecipeCategory(GTAA.id("architecture_shapes_emi"),
            EmiStack.of(GTAAGTPPMachines.ARCHITECTURE_FABRICATOR.asStack()));

    static final class Page extends BasicEmiRecipe {
        private final int shape;

        Page(int shape) {
            super(CATEGORY, GTAA.id("/architecture_shape/" + shape), 150, 50);
            this.shape = shape;
            int used = ArchShapes.used(shape, false), made = ArchShapes.made(shape);
            inputs.add(EmiStack.of(new ItemStack(Blocks.OAK_PLANKS, used)));
            outputs.add(EmiStack.of(ArchShapes.result(shape, Blocks.OAK_PLANKS.defaultBlockState(), made)));
            catalysts.add(EmiStack.of(GTAAGTPPMachines.ARCHITECTURE_FABRICATOR.asStack()));
        }

        @Override
        public void addWidgets(WidgetHolder w) {
            w.addText(Component.literal(ArchShapes.title(shape)), 0, 2, 0x404040, false);
            w.addSlot(catalysts.get(0), 0, 17).catalyst(true);
            w.addSlot(inputs.get(0), 22, 17);
            w.addTexture(EmiTexture.EMPTY_ARROW, 48, 18);
            w.addSlot(outputs.get(0), 80, 17).recipeContext(this);
            w.addText(Component.literal("Any block; slabs x2"), 0, 41, 0x707070, false);
        }
    }

    public static void register(EmiRegistry registry) {
        if (!ArchShapes.available()) return;
        registry.addCategory(CATEGORY);
        registry.addWorkstation(CATEGORY, EmiStack.of(GTAAGTPPMachines.ARCHITECTURE_FABRICATOR.asStack()));
        Set<Integer> seen = new LinkedHashSet<>();
        for (int[] page : ArchShapes.pages())
            for (int s : page) if (ArchShapes.used(s, false) > 0 && seen.add(s)) registry.addRecipe(new Page(s));
        // no doubles: EMI's copy of the JEI pages when JEI is installed too
        registry.removeRecipes(r -> r.getCategory() != CATEGORY && r.getCategory().getId().getNamespace().equals(GTAA.MOD_ID)
                && r.getCategory().getId().getPath().equals("architecture_shapes"));
    }
}
