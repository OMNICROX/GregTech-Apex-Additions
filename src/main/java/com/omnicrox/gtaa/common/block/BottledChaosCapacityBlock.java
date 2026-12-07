package com.omnicrox.gtaa.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * Bottled Chaos Capacity Block (tiers I-V: 4, 16, 64, 256, 1024 capacity per region). Each contiguous column picks its
 * side texture by height (16 layers), which the original does in a renderer and this port does with a block state.
 * Ported from Twist Space Technology (GPL-3.0), {@code BottledChaosCapacityBlock}; authors: Nxer and the Twist Space
 * Technology contributors.
 */
public class BottledChaosCapacityBlock extends Block {

    public static final IntegerProperty LAYER = IntegerProperty.create("layer", 0, 15);

    private final int tier;

    public BottledChaosCapacityBlock(Properties properties, int tier) {
        super(properties);
        this.tier = tier;
        registerDefaultState(stateDefinition.any().setValue(LAYER, 0));
    }

    /** 1 to 5 */
    public int tier() { return tier; }

    /** capacity one region of this tier gives: 4, 16, 64, 256, 1024 (an empty region gives 1) */
    public int capacity() { return 1 << (2 * tier); }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LAYER);
    }

    private int layerAt(BlockGetter level, BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        return below.getBlock() == this ? Math.min(15, below.getValue(LAYER) + 1) : 0;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(LAYER, layerAt(context.getLevel(), context.getClickedPos()));
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return direction == Direction.DOWN ? state.setValue(LAYER, layerAt(level, pos)) : state;
    }

    @Override
    public void onPlace(BlockState state, net.minecraft.world.level.Level level, BlockPos pos, BlockState old, boolean moving) {
        // blocks set by commands or structure tools skip getStateForPlacement
        int layer = layerAt(level, pos);
        if (state.getValue(LAYER) != layer) level.setBlock(pos, state.setValue(LAYER, layer), Block.UPDATE_ALL);
    }
}
