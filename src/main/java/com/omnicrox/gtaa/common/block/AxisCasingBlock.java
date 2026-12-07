package com.omnicrox.gtaa.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A casing drawn as a line (a conduit or pipe): its texture runs along an axis, and it turns itself to follow the line
 * it is part of. The axis with the most neighbours of the same block wins; with none, it keeps the axis it was placed
 * with. Works for hand placing, the Multiblock Configurator / auto-build and the multiblock previews (which call
 * {@link #align}).
 */
public class AxisCasingBlock extends RotatedPillarBlock {

    public AxisCasingBlock(Properties properties) {
        super(properties);
    }

    /** the axis this block should lie along at pos, or the state's own when no neighbour decides it */
    public Direction.Axis bestAxis(BlockGetter level, BlockPos pos, Direction.Axis current) {
        Direction.Axis best = current;
        int bestN = 0;
        // check the current axis first so that a tie keeps it
        Direction.Axis[] order = current == Direction.Axis.X ? new Direction.Axis[]{Direction.Axis.X, Direction.Axis.Z, Direction.Axis.Y}
                : current == Direction.Axis.Z ? new Direction.Axis[]{Direction.Axis.Z, Direction.Axis.X, Direction.Axis.Y}
                : new Direction.Axis[]{Direction.Axis.Y, Direction.Axis.X, Direction.Axis.Z};
        for (Direction.Axis a : order) {
            int n = 0;
            for (Direction.AxisDirection ad : Direction.AxisDirection.values())
                if (level.getBlockState(pos.relative(Direction.fromAxisAndDirection(a, ad))).is(this)) n++;
            if (n > bestN) {
                bestN = n;
                best = a;
            }
        }
        return best;
    }

    public BlockState align(BlockGetter level, BlockPos pos, BlockState state) {
        return state.setValue(AXIS, bestAxis(level, pos, state.getValue(AXIS)));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockState s = super.getStateForPlacement(ctx);
        return s == null ? null : align(ctx.getLevel(), ctx.getClickedPos(), s);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
        super.onPlace(state, level, pos, old, moving);
        // set straight into the world (auto-build, structure tools): line up now, the neighbours follow via updateShape
        if (!level.isClientSide && old.getBlock() != this) {
            BlockState a = align(level, pos, state);
            if (a != state) level.setBlock(pos, a, 3);
        }
    }

    @Override
    public BlockState updateShape(BlockState state, Direction dir, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return align(level, pos, state);
    }
}
