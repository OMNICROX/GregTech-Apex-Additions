package com.omnicrox.gtaa;

import com.gregtechceu.gtceu.api.addon.GTAddon;
import com.gregtechceu.gtceu.api.addon.IGTAddon;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.omnicrox.gtaa.data.GTAARecipes;
import net.minecraft.data.recipes.FinishedRecipe;

import java.util.function.Consumer;

@GTAddon
public class GTAAAddon implements IGTAddon {

    @Override
    public GTRegistrate getRegistrate() {
        return GTAA.REGISTRATE;
    }

    @Override
    public void initializeAddon() {
        GTAA.LOGGER.info("{} loaded", GTAA.NAME);
    }

    @Override
    public String addonModId() {
        return GTAA.MOD_ID;
    }

    @Override
    public boolean requiresHighTier() {
        return true; // UHV+ machines and hatches
    }

    @Override
    public void registerTagPrefixes() {
        com.omnicrox.gtaa.common.worldgen.GTAADimensionOres.registerTagPrefixes();
    }

    @Override
    public void registerWorldgenLayers() {
        com.omnicrox.gtaa.common.worldgen.GTAADimensionOres.registerWorldgenLayers();
    }

    @Override
    public void registerOreVeins() {
        com.omnicrox.gtaa.common.worldgen.GTAADimensionOres.registerOreVeins();
    }

    @Override
    public void addRecipes(Consumer<FinishedRecipe> unfiltered) {
        // recipes that make a multiblock turned off in config/gtapexadditions-machines.toml are dropped
        Consumer<FinishedRecipe> provider = com.omnicrox.gtaa.config.MachineToggles.filter(unfiltered);
        GTAARecipes.init(provider);
        com.omnicrox.gtaa.data.GTAAArmorRecipes.add(provider);
    }

    @Override
    public void removeRecipes(Consumer<net.minecraft.resources.ResourceLocation> consumer) {
        com.omnicrox.gtaa.data.GTAAArmorRecipes.remove(consumer);
    }
}
