package com.omnicrox.gtaa.mixin;

import com.gregtechceu.gtceu.api.recipe.ingredient.SizedIngredient;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;
import com.omnicrox.gtaa.GTAA;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * GTCEu 7.5.3's chancedOutput(ItemStack, chance, boost) wraps the stack in Ingredient.of(stack), which forgets its
 * count and NBT: "14 Green Algae Biomass at 90%" gives one, and a StandIns placeholder loses its "waits for" mark (so
 * the recipe was kept with a barrier output). GTNH's chanced outputs keep their amounts, so for GTAA's own recipes (id
 * namespace gtapexadditions) the stack stays whole; other mods' recipes are left as GTCEu makes them.
 */
@Mixin(value = GTRecipeBuilder.class, remap = false)
public abstract class ChancedOutputCountMixin {

    @Shadow
    public ResourceLocation id;

    @Inject(method = "chancedOutput(Lnet/minecraft/world/item/ItemStack;II)Lcom/gregtechceu/gtceu/data/recipe/builder/GTRecipeBuilder;",
            at = @At("HEAD"), cancellable = true)
    private void gtaa$keepCount(ItemStack stack, int chance, int tierChanceBoost, CallbackInfoReturnable<GTRecipeBuilder> cir) {
        if (!stack.isEmpty() && id != null && GTAA.MOD_ID.equals(id.getNamespace()))
            cir.setReturnValue(((GTRecipeBuilder) (Object) this).chancedOutput(SizedIngredient.create(stack), chance, tierChanceBoost));
    }
}
