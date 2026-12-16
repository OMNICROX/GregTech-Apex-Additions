package com.omnicrox.gtaa.common.machine.multiblock.gtpp;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.modifier.ModifierFunction;
import com.gregtechceu.gtceu.api.recipe.modifier.ParallelLogic;
import com.gregtechceu.gtceu.api.recipe.content.ContentModifier;
import com.gregtechceu.gtceu.utils.GTUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * GT5U MTEIndustrialFishingPond ("Zhuhai - Fishing Port"): fishes with circuit 14 (fish), 15 (junk) or 16 (treasure)
 * from the fishing loot tables; parallels 2 x (energy tier + 1); GTCEu overclocks. Its pond (water or air when built)
 * fills itself with water.
 */
public class FishingPortMachine extends WorkableElectricMultiblockMachine {

    public static final String WATER = "GTAAPondWater";

    private final List<BlockPos> pond = new ArrayList<>();

    /** the pond: air or water when built; remembered in the match context so it can be filled with water */
    public static com.gregtechceu.gtceu.api.pattern.TraceabilityPredicate pondWater() {
        return new com.gregtechceu.gtceu.api.pattern.TraceabilityPredicate(s -> {
            var st = s.getBlockState();
            boolean ok = st.isAir() || st.getFluidState().is(net.minecraft.world.level.material.Fluids.WATER)
                    || st.getFluidState().is(net.minecraft.world.level.material.Fluids.FLOWING_WATER);
            if (ok) s.getMatchContext().<Set<Long>>getOrPut(WATER, new java.util.HashSet<>()).add(s.getPos().asLong());
            return ok;
        }, null);
    }

    public FishingPortMachine(IMachineBlockEntity holder) {
        super(holder);
    }

    @Override
    public void onStructureFormed() {
        super.onStructureFormed();
        pond.clear();
        if (getMultiblockState().getMatchContext().get(WATER) instanceof Set<?> set)
            for (Object o : set) pond.add(BlockPos.of((Long) o));
        var level = getLevel();
        if (level != null && !isRemote())
            for (BlockPos p : pond)
                if (level.getBlockState(p).isAir()) level.setBlock(p, Blocks.WATER.defaultBlockState(), Block.UPDATE_ALL);
    }

    public int parallels() {
        return 2 * (GTUtil.getTierByVoltage(getMaxVoltage()) + 1);
    }

    public static ModifierFunction recipeModifier(@NotNull MetaMachine machine, @NotNull GTRecipe recipe) {
        if (!(machine instanceof FishingPortMachine m)) return ModifierFunction.NULL;
        int p = ParallelLogic.getParallelAmount(m, recipe, m.parallels());
        if (p <= 0) return ModifierFunction.NULL;
        if (p == 1) return ModifierFunction.IDENTITY;
        return ModifierFunction.builder().modifyAllContents(ContentModifier.multiplier(p)).eutMultiplier(p).parallels(p).build();
    }

    @Override
    public void addDisplayText(List<Component> textList) {
        super.addDisplayText(textList);
        if (isFormed()) textList.add(Component.literal("Parallels: " + parallels()).withStyle(ChatFormatting.GRAY));
    }
}
