package com.omnicrox.gtaa.common.machine.multiblock.tst;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.pattern.TraceabilityPredicate;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.ContentModifier;
import com.gregtechceu.gtceu.api.recipe.modifier.ModifierFunction;
import com.gregtechceu.gtceu.api.recipe.modifier.ParallelLogic;
import com.gregtechceu.gtceu.common.data.GTRecipeModifiers;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import com.omnicrox.apexlib.multiblock.ApexModifiers;
import com.omnicrox.gtaa.common.machine.multiblock.QuantumForceTransformerMachine;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * Crystalline Infinitier (Twist Space Technology "GTCM_CrystallineInfinitier"): autoclave and chemical bath.
 * Field generator tier F (Containment Field Generator = 1, Ultimate Containment Field Generator = 2, Stabilisation
 * Field Generators T0-T8 = 3-11, as in TST): parallels = F x (voltage tier)^2 (voltage stands in for
 * TST's glass tier), EU / F, perfect overclocks from F 3. Autoclave runs 4x faster, chemical bath 16x.
 * Switch modes in the controller GUI.
 */
public class CrystallineInfinitierMachine extends WorkableElectricMultiblockMachine {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            CrystallineInfinitierMachine.class, WorkableElectricMultiblockMachine.MANAGED_FIELD_HOLDER);
    public static final String CTX = "CIFieldGenerator";

    @DescSynced protected int fieldTier;

    public CrystallineInfinitierMachine(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    /** Index + 1 is the field tier; each tier lists the blocks it accepts (GTAA's own Field Generator first). */
    public static Block[][] fieldTiers() {
        List<Block[]> out = new ArrayList<>();
        List<Block> one = new ArrayList<>();
        add(one, "gtna:containment_field_generator");
        out.add(one.toArray(Block[]::new));
        one.clear();
        add(one, "gtapexadditions:ultimate_containment_field_generator");
        out.add(one.toArray(Block[]::new));
        for (int i = 0; i <= 8; i++) out.add(com.omnicrox.gtaa.common.data.GTAACasings.fieldGenerator(1, i));
        return out.toArray(Block[][]::new);
    }

    /** The block shown for each tier (index + 1 is the field tier). */
    public static Block[] fieldBlocks() {
        return java.util.Arrays.stream(fieldTiers()).map(t -> t[0]).toArray(Block[]::new);
    }

    private static void add(List<Block> out, String id) {
        Block b = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(id));
        out.add(b == null ? Blocks.BEDROCK : b);
    }

    public static TraceabilityPredicate fieldGenerators() {
        return QuantumForceTransformerMachine.tieredAny(CTX, CrystallineInfinitierMachine::fieldTiers, "Field generators");
    }

    @Override
    public void onStructureFormed() {
        super.onStructureFormed();
        Object c = getMultiblockState().getMatchContext().get(CTX);
        int idx = c instanceof Integer i ? i : 0;
        fieldTier = Math.max(0, idx);
    }

    @Override
    public void onStructureInvalid() {
        super.onStructureInvalid();
        fieldTier = 0;
    }

    public int maxParallel() {
        int v = Math.max(1, ApexModifiers.tier(this));
        return (int) Math.min(Integer.MAX_VALUE, (long) Math.max(1, fieldTier) * v * v);
    }

    public static ModifierFunction recipeModifier(@NotNull MetaMachine machine, @NotNull GTRecipe recipe) {
        if (!(machine instanceof CrystallineInfinitierMachine m)) return ModifierFunction.NULL;
        int cap = com.omnicrox.gtaa.common.machine.multiblock.PowerCap.of(machine, recipe, m.maxParallel(), 1.0 / Math.max(1, m.fieldTier));
        if (cap <= 0) return ModifierFunction.NULL;
        int parallels = ParallelLogic.getParallelAmount(machine, recipe, cap);
        if (parallels <= 0) return ModifierFunction.NULL;
        double speed = m.getRecipeType() == GTRecipeTypes.CHEMICAL_BATH_RECIPES ? 1.0 / 16 : 1.0 / 4;
        ModifierFunction base = ModifierFunction.builder()
                .modifyAllContents(ContentModifier.multiplier(parallels)).parallels(parallels)
                .durationMultiplier(speed).eutMultiplier((double) parallels / Math.max(1, m.fieldTier)).build();
        GTRecipe scaled = base.apply(recipe);
        if (scaled == null) return ModifierFunction.NULL;
        var oc = m.fieldTier >= 3 ? GTRecipeModifiers.OC_PERFECT_SUBTICK : GTRecipeModifiers.OC_NON_PERFECT_SUBTICK;
        return base.andThen(oc.getModifier(machine, scaled));
    }

    @Override
    public void addDisplayText(List<Component> textList) {
        super.addDisplayText(textList);
        if (!isFormed()) return;
        textList.add(Component.literal("Field generator tier " + fieldTier + "  |  " + maxParallel() + " parallels  |  EU / " +
                Math.max(1, fieldTier)).withStyle(ChatFormatting.AQUA));
        if (fieldTier >= 3) textList.add(Component.literal("Perfect overclocks").withStyle(ChatFormatting.LIGHT_PURPLE));
        Block[] all = fieldBlocks();
        if (fieldTier >= 1 && fieldTier < all.length && all[fieldTier] != Blocks.BEDROCK)
            textList.add(Component.literal("Next field tier (" + (fieldTier + 1) + " / " + all.length + "): ")
                    .withStyle(ChatFormatting.GRAY).append(all[fieldTier].getName().copy().withStyle(ChatFormatting.YELLOW)));
    }
}
