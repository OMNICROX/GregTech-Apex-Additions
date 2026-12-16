package com.omnicrox.gtaa.mixin;

import com.gregtechceu.gtceu.api.pattern.BlockPattern;
import it.unimi.dsi.fastutil.ints.IntObjectPair;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;
import com.gregtechceu.gtceu.api.pattern.TraceabilityPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

import java.util.List;

@Mixin(value = BlockPattern.class, remap = false)
public interface BlockPatternInvoker {

    @Invoker(value = "getMatchStackWithHandler", remap = false)
    static IntObjectPair<IItemHandler> gtaa$match(List<ItemStack> candidates, LazyOptional<IItemHandler> cap) {
        throw new AssertionError();
    }

    @Accessor(value = "blockMatches", remap = false)
    TraceabilityPredicate[][][] gtaa$blockMatches();

    @Accessor(value = "fingerLength", remap = false)
    int gtaa$fingerLength();

    @Accessor(value = "thumbLength", remap = false)
    int gtaa$thumbLength();

    @Accessor(value = "palmLength", remap = false)
    int gtaa$palmLength();

    @Accessor(value = "centerOffset", remap = false)
    int[] gtaa$centerOffset();

    @Invoker(value = "setActualRelativeOffset", remap = false)
    BlockPos gtaa$offset(int x, int y, int z, Direction facing, Direction upwardsFacing, boolean isFlipped);
}
