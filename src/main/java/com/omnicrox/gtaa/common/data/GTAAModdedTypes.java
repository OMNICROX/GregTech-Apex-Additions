package com.omnicrox.gtaa.common.data;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.recipe.GTRecipeSerializer;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.lowdragmc.lowdraglib.gui.texture.ProgressTexture;
import com.omnicrox.apexlib.util.ApexFormat;
import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.common.machine.multiblock.gtnl.AlfheimTeleportationArrayMachine;
import net.minecraft.core.registries.BuiltInRegistries;

/** Recipe types of the multiblocks that work with another mod ({@link GTAAModdedMachines}). */
public final class GTAAModdedTypes {

    private GTAAModdedTypes() {}

    /** Twist Space Technology's Elven Workshop: Rune Engraver and Mana Infuser */
    public static GTRecipeType RUNE_ENGRAVER, MANA_INFUSER;
    /** GT-Not-Leisure's Blood Soul Sacrificial Array: read live from Blood Magic, so they have no pages of their own */
    public static GTRecipeType BSSA_BLOOD_DEMON, BSSA_FALLING_TOWER, BSSA_ALCHEMIC;
    /** kubatech's Mega Apiary (worked out by the machine from its bees) */
    public static GTRecipeType APIARY_RUN;

    public static void init() {
        RUNE_ENGRAVER = mana(register("rune_engraver", "Rune Engraver").setMaxIOSize(6, 1, 1, 0));
        MANA_INFUSER = mana(register("mana_infuser", "Mana Infuser").setMaxIOSize(4, 2, 1, 0));
        BSSA_BLOOD_DEMON = register("blood_demon_injection", "Blood Demon Injection").setMaxIOSize(2, 16, 0, 0);
        BSSA_FALLING_TOWER = register("falling_tower", "GT Falling Tower").setMaxIOSize(1, 16, 0, 0);
        BSSA_ALCHEMIC = register("alchemic_chemistry", "Alchemic Chemistry").setMaxIOSize(6, 16, 0, 0);
        APIARY_RUN = register("apiary_run", "Apiary").setMaxIOSize(9, 81, 0, 0);
    }

    private static GTRecipeType mana(GTRecipeType type) {
        return type.addDataInfo(d -> {
            long mana = d.getLong(AlfheimTeleportationArrayMachine.MANA);
            return mana > 0 ? "Mana: " + ApexFormat.num(mana) : "";
        });
    }

    private static GTRecipeType register(String name, String english) {
        GTAA.REGISTRATE.addRawLang(GTAA.MOD_ID + "." + name, english);
        var type = new GTRecipeType(GTAA.id(name), "multiblock");
        GTRegistries.register(BuiltInRegistries.RECIPE_TYPE, type.registryName, type);
        GTRegistries.register(BuiltInRegistries.RECIPE_SERIALIZER, type.registryName, new GTRecipeSerializer());
        GTRegistries.RECIPE_TYPES.register(type.registryName, type);
        return type.setEUIO(IO.IN).setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, ProgressTexture.FillDirection.LEFT_TO_RIGHT);
    }
}
