package com.omnicrox.gtaa.common.status.screen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Which way an Overview Screen looks. facing = the horizontal direction its face points to (towards the player who
 * placed it); orientation = whether it stands (front), lies on the floor facing up or hangs from a ceiling facing down.
 * normal = out of the face, up = the text's up on the face, right = the viewer's right (up x normal).
 */
public record ScreenFrame(Direction normal, Direction up, Direction right) {

    public enum Orientation implements StringRepresentable {
        FRONT("front"), UP("up"), DOWN("down");

        private final String name;

        Orientation(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    private static final ScreenFrame[][] CACHE = new ScreenFrame[4][3];

    static {
        for (Direction f : Direction.Plane.HORIZONTAL)
            for (Orientation o : Orientation.values()) CACHE[f.get2DDataValue()][o.ordinal()] = compute(f, o);
    }

    public static ScreenFrame of(Direction facing, Orientation orientation) {
        return CACHE[facing.get2DDataValue()][orientation.ordinal()];
    }

    public static ScreenFrame of(BlockState state) {
        return of(state.getValue(OverviewScreenBlock.FACING), state.getValue(OverviewScreenBlock.ORIENTATION));
    }

    private static ScreenFrame compute(Direction facing, Orientation o) {
        Direction n = switch (o) {
            case FRONT -> facing;
            case UP -> Direction.UP;
            case DOWN -> Direction.DOWN;
        };
        Direction u = switch (o) {
            case FRONT -> Direction.UP;
            case UP -> facing.getOpposite();
            case DOWN -> facing;
        };
        // right = up x normal
        int x = u.getStepY() * n.getStepZ() - u.getStepZ() * n.getStepY();
        int y = u.getStepZ() * n.getStepX() - u.getStepX() * n.getStepZ();
        int z = u.getStepX() * n.getStepY() - u.getStepY() * n.getStepX();
        return new ScreenFrame(n, u, Direction.fromDelta(x, y, z));
    }

    /** the block a cells (a = steps right, b = steps up) away from p */
    public BlockPos offset(BlockPos p, int a, int b) {
        return p.relative(right, a).relative(up, b);
    }

    /** steps right of `from` */
    public int a(BlockPos from, BlockPos p) {
        return (p.getX() - from.getX()) * right.getStepX() + (p.getY() - from.getY()) * right.getStepY()
                + (p.getZ() - from.getZ()) * right.getStepZ();
    }

    /** steps up of `from` */
    public int b(BlockPos from, BlockPos p) {
        return (p.getX() - from.getX()) * up.getStepX() + (p.getY() - from.getY()) * up.getStepY()
                + (p.getZ() - from.getZ()) * up.getStepZ();
    }
}
