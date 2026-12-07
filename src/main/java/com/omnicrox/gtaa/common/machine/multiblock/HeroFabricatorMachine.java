package com.omnicrox.gtaa.common.machine.multiblock;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.pattern.BlockPattern;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.modifier.ModifierFunction;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import com.omnicrox.apexlib.multiblock.ApexModifiers;
import com.omnicrox.gtaa.common.data.GTAAHeroFabricator;
import com.omnicrox.gtaa.config.GTAACommonConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Hero Fabricator: the Hero Tower. Five structure tiers, each a taller tower of better casings; the highest tier
 * that is fully built is the one that counts (like Twist's Bloody Hell). A suit recipe needs at least its tier;
 * every tier above it makes suits faster, and parallels double per tier.
 */
public class HeroFabricatorMachine extends WorkableElectricMultiblockMachine
        implements com.omnicrox.apexlib.multiblock.IStagedMulti {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            HeroFabricatorMachine.class, WorkableElectricMultiblockMachine.MANAGED_FIELD_HOLDER);

    public static final String TIER = "hf_tier";
    public static final int MAX_TIER = 5;
    public static final String[] TIER_NAMES = { "", "Steel Booth", "Workshop", "Armory", "Hall of Heroes", "Ascension Forge" };
    public static final int[] TIER_VOLTAGE = { 0, GTValues.MV, GTValues.EV, GTValues.LuV, GTValues.UV, GTValues.UEV };

    @DescSynced private int tier;
    private int matched = 1;

    public HeroFabricatorMachine(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    public int tier() {
        return tier;
    }

    @Override
    public boolean checkPattern() {
        for (int t = MAX_TIER; t >= 1; t--) {
            BlockPattern p = GTAAHeroFabricator.pattern(getDefinition(), t);
            if (p != null && p.checkPatternAt(getMultiblockState(), false)) {
                matched = t;
                return true;
            }
        }
        return false;
    }

    @Override
    public BlockPattern getPattern() {
        return GTAAHeroFabricator.pattern(getDefinition(), matched);
    }

    @Override
    public void onStructureFormed() {
        super.onStructureFormed();
        tier = matched;
    }

    @Override
    public void onStructureInvalid() {
        super.onStructureInvalid();
        tier = 0;
    }

    private double durationMultiplier(int recipeTier) {
        return Math.pow(GTAACommonConfig.HERO_FAB_SPEED_PER_TIER.get(), Math.max(0, tier - recipeTier));
    }

    public static ModifierFunction recipeModifier(@NotNull MetaMachine machine, @NotNull GTRecipe recipe) {
        if (!(machine instanceof HeroFabricatorMachine hf) || hf.tier <= 0) return ModifierFunction.NULL;
        int need = Math.max(1, recipe.data.getInt(TIER));
        if (need > hf.tier)
            return ModifierFunction.cancel(Component.literal("Needs a tier " + need + " Hero Tower (" + TIER_NAMES[need] + ")"));
        int t = hf.tier;
        double dur = hf.durationMultiplier(need);
        return ApexModifiers.parallel(m -> 1 << (t - 1), m -> dur, 1.0).getModifier(machine, recipe);
    }

    @Override
    public void addDisplayText(List<Component> textList) {
        super.addDisplayText(textList);
        if (!isFormed()) return;
        textList.add(Component.literal("Tower tier " + tier + ": " + TIER_NAMES[tier]).withStyle(ChatFormatting.GOLD));
        textList.add(Component.literal("Makes suits up to tier " + tier + ", " + (1 << (tier - 1)) + " at a time")
                .withStyle(ChatFormatting.GRAY));
    }

    // ---- Multiblock Configurator: the five tower tiers ----
    @Override public int stageCount() { return MAX_TIER; }
    @Override public int currentStage() { return isFormed() ? tier : 0; }
    @Override public BlockPattern stagePattern(int stage) { return GTAAHeroFabricator.pattern(getDefinition(), stage); }
    @Override public String stageName(int stage) { return "Tier " + stage + ": " + TIER_NAMES[stage]; }
    @Override public String stageAdds(int stage) {
        int par = 1 << (stage - 1);
        return "tier " + stage + " suits, " + par + (par == 1 ? " parallel" : " parallels");
    }
}
