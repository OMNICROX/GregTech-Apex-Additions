package com.omnicrox.gtaa.common.block;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.omnicrox.gtaa.common.bec.BecNetwork;
import com.omnicrox.gtaa.common.machine.part.bec.BecHatchPartMachine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Map;

/**
 * Bose-Einstein Condensate Conduit and Conduit Casing, ported from GT5-Unofficial ({@code MTEPipeBEC},
 * {@code MTEPipeBECBlock}, TecTech). They join BEC multiblocks (through their BEC Hatches) into one network, can split
 * and turn, and only connect to conduits and hatches of the same colour. Right-click with a dye to paint one;
 * sneak-right-click with an empty hand to clear the paint. The casing is a full, explosion-proof block.
 */
public class BecConduitBlock extends Block {

    /** dye colour 0-15, 16 = unpainted */
    public static final IntegerProperty COLOR = IntegerProperty.create("color", 0, 16);
    public static final int UNPAINTED = 16;
    public static final Map<Direction, BooleanProperty> SIDES = Map.of(
            Direction.NORTH, BlockStateProperties.NORTH, Direction.SOUTH, BlockStateProperties.SOUTH,
            Direction.EAST, BlockStateProperties.EAST, Direction.WEST, BlockStateProperties.WEST,
            Direction.UP, BlockStateProperties.UP, Direction.DOWN, BlockStateProperties.DOWN);

    private static final VoxelShape CORE = Block.box(5, 5, 5, 11, 11, 11);
    private static final Map<Direction, VoxelShape> ARMS = Map.of(
            Direction.NORTH, Block.box(5, 5, 0, 11, 11, 5), Direction.SOUTH, Block.box(5, 5, 11, 11, 11, 16),
            Direction.WEST, Block.box(0, 5, 5, 5, 11, 11), Direction.EAST, Block.box(11, 5, 5, 16, 11, 11),
            Direction.DOWN, Block.box(5, 0, 5, 11, 5, 11), Direction.UP, Block.box(5, 11, 5, 11, 16, 11));

    public final boolean full;

    public BecConduitBlock(Properties properties, boolean full) {
        super(properties);
        this.full = full;
        BlockState s = stateDefinition.any().setValue(COLOR, UNPAINTED);
        if (!full) for (BooleanProperty p : SIDES.values()) s = s.setValue(p, false);
        registerDefaultState(s);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(COLOR);
        // both variants share the class: the side flags are only meaningful (and only shown) on the thin conduit
        builder.add(BlockStateProperties.NORTH, BlockStateProperties.SOUTH, BlockStateProperties.EAST,
                BlockStateProperties.WEST, BlockStateProperties.UP, BlockStateProperties.DOWN);
    }

    // ---------------- connections (rendering only; the network walks the conduits itself) ----------------

    private boolean connects(BlockGetter level, BlockPos pos, int color, Direction d) {
        BlockPos q = pos.relative(d);
        BlockState s = level.getBlockState(q);
        if (s.getBlock() instanceof BecConduitBlock) return s.getValue(COLOR) == color;
        return MetaMachine.getMachine(level, q) instanceof BecHatchPartMachine h && h.becColor() == color
                && h.getFrontFacing() == d.getOpposite();
    }

    private BlockState withConnections(BlockGetter level, BlockPos pos, BlockState state) {
        if (full) return state;
        int color = state.getValue(COLOR);
        for (var e : SIDES.entrySet()) state = state.setValue(e.getValue(), connects(level, pos, color, e.getKey()));
        return state;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return withConnections(ctx.getLevel(), ctx.getClickedPos(), defaultBlockState());
    }

    @Override
    public BlockState updateShape(BlockState state, Direction dir, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (full) return state;
        return state.setValue(SIDES.get(dir), connects(level, pos, state.getValue(COLOR), dir));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        if (full) return Shapes.block();
        VoxelShape shape = CORE;
        for (var e : SIDES.entrySet()) if (state.getValue(e.getValue())) shape = Shapes.or(shape, ARMS.get(e.getKey()));
        return shape;
    }

    // ---------------- network changes ----------------

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
        super.onPlace(state, level, pos, old, moving);
        if (!level.isClientSide && (old.getBlock() != this || old.getValue(COLOR) != state.getValue(COLOR))) BecNetwork.invalidate();
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!level.isClientSide && newState.getBlock() != this) BecNetwork.invalidate();
        super.onRemove(state, level, pos, newState, moving);
    }

    // ---------------- painting ----------------

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        int color = -1;
        if (held.getItem() instanceof DyeItem dye) color = dye.getDyeColor().getId();
        else if (held.isEmpty() && player.isShiftKeyDown()) color = UNPAINTED;
        if (color < 0 || color == state.getValue(COLOR)) return InteractionResult.PASS;
        if (!level.isClientSide) {
            BlockState painted = withConnections(level, pos, state.setValue(COLOR, color));
            level.setBlock(pos, painted, Block.UPDATE_ALL);
            // neighbours re-check whether they still join this one
            for (Direction d : Direction.values()) {
                BlockPos q = pos.relative(d);
                BlockState n = level.getBlockState(q);
                if (n.getBlock() instanceof BecConduitBlock b && !b.full)
                    level.setBlock(q, b.withConnections(level, q, n), Block.UPDATE_CLIENTS);
            }
            BecNetwork.invalidate();
            player.displayClientMessage(Component.literal(color == UNPAINTED ? "Conduit paint cleared" :
                    "Conduit painted " + DyeColor.byId(color).getName().replace('_', ' ')), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** the render colour: GT5U's light grey bars when unpainted, else the dye */
    public static int tint(int color) {
        if (color < 0 || color >= UNPAINTED) return 0xDEE6E6;
        return DyeColor.byId(color).getTextColor();
    }
}
