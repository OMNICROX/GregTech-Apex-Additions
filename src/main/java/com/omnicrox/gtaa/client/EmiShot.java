package com.omnicrox.gtaa.client;

/** dev only (GuiShotTest "emi" step): opens EMI's recipes or uses of an item; only loaded when EMI is installed */
final class EmiShot {
    private EmiShot() {}

    static void show(String itemId, boolean uses) {
        var item = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(new net.minecraft.resources.ResourceLocation(itemId));
        var stack = dev.emi.emi.api.stack.EmiStack.of(new net.minecraft.world.item.ItemStack(item));
        if (uses) dev.emi.emi.api.EmiApi.displayUses(stack);
        else dev.emi.emi.api.EmiApi.displayRecipes(stack);
    }
}
