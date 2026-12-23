package com.omnicrox.gtaa.common.status.screen;

import com.gregtechceu.gtceu.api.item.tool.GTToolType;
import com.gregtechceu.gtceu.api.item.tool.ToolHelper;
import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.common.data.GTAABlocks;
import com.omnicrox.gtaa.common.item.StructureUpgrader;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * The Overview Screen: a status monitor for the team's multiblocks, joined with its neighbours into one display like a
 * CC: Tweaked monitor. See {@link OverviewScreenBlockEntity} for what it shows and what it costs.
 */
public class OverviewScreenBlock extends BaseEntityBlock {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<ScreenFrame.Orientation> ORIENTATION = EnumProperty.create("orientation", ScreenFrame.Orientation.class);
    /** the configurator tag that remembers a controller for the screen */
    public static final String BIND_TAG = "OverviewBind";

    public OverviewScreenBlock(Properties props) {
        super(props);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(ORIENTATION, ScreenFrame.Orientation.FRONT));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(FACING, ORIENTATION);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction facing = ctx.getHorizontalDirection().getOpposite();
        float pitch = ctx.getPlayer() == null ? 0 : ctx.getPlayer().getXRot();
        ScreenFrame.Orientation o = pitch > 50 ? ScreenFrame.Orientation.UP : pitch < -50 ? ScreenFrame.Orientation.DOWN
                : ScreenFrame.Orientation.FRONT;
        return defaultBlockState().setValue(FACING, facing).setValue(ORIENTATION, o);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rot) {
        return state.setValue(FACING, rot.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new OverviewScreenBlockEntity(GTAABlocks.OVERVIEW_SCREEN_BE.get(), pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, GTAABlocks.OVERVIEW_SCREEN_BE.get(), OverviewScreenBlockEntity::serverTick);
    }

    // ---------------------------------------------------------------- groups

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
        super.onPlace(state, level, pos, old, moving);
        // placed, or turned where it stands
        if (!level.isClientSide && !ScreenGroups.same(old, state)) ScreenGroups.rebuild(level, pos, state, null);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && placer instanceof Player p && level.getBlockEntity(pos) instanceof OverviewScreenBlockEntity be) {
            if (be.owner() == null) be.setOwner(p.getUUID());
            OverviewScreenBlockEntity o = be.origin();
            if (o.owner() == null) o.setOwner(p.getUUID());
            o.forceRefresh();
            o.sync();
        }
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (state.is(newState.getBlock()) && state.getValue(FACING) == newState.getValue(FACING)
                && state.getValue(ORIENTATION) == newState.getValue(ORIENTATION)) {
            super.onRemove(state, level, pos, newState, moving);
            return;
        }
        CompoundTag snap = null;
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof OverviewScreenBlockEntity be && be.isOrigin()) {
            snap = new CompoundTag();
            be.snapshot(snap);
        }
        super.onRemove(state, level, pos, newState, moving);
        if (!level.isClientSide) ScreenGroups.rebuild(level, pos, state, snap);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean moving) {
        super.neighborChanged(state, level, pos, block, from, moving);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof OverviewScreenBlockEntity be) be.origin().neighbourChanged();
    }

    // ---------------------------------------------------------------- redstone: from the back while a listed machine has a problem

    @Override
    public boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    @SuppressWarnings("deprecation")
    public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction dir) {
        // dir points from the asking block to this one: the block behind asks with the face's normal
        if (dir != ScreenFrame.of(state).normal()) return 0;
        return level.getBlockEntity(pos) instanceof OverviewScreenBlockEntity be && be.origin().problem() ? 15 : 0;
    }

    @Override
    @SuppressWarnings("deprecation")
    public int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction dir) {
        return getSignal(state, level, pos, dir);
    }

    // ---------------------------------------------------------------- interaction

    static boolean screwdriver(ItemStack s) {
        return ToolHelper.is(s, GTToolType.SCREWDRIVER) || ToolHelper.is(s, GTToolType.SCREWDRIVER_LV);
    }

    @Override
    @SuppressWarnings("deprecation")
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND || !(level.getBlockEntity(pos) instanceof OverviewScreenBlockEntity be)) return InteractionResult.PASS;
        OverviewScreenBlockEntity origin = be.origin();
        ItemStack held = player.getMainHandItem();
        boolean configurator = held.getItem() instanceof StructureUpgrader;
        if (player.isSecondaryUseActive()) {
            if (configurator && held.hasTag() && held.getTag().contains(BIND_TAG)) {
                if (player instanceof ServerPlayer sp) {
                    CompoundTag t = held.getTag().getCompound(BIND_TAG);
                    ResourceLocation dim = ResourceLocation.tryParse(t.getString("dim"));
                    if (dim != null && origin.bind(sp, dim, BlockPos.of(t.getLong("pos")))) held.getTag().remove(BIND_TAG);
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
            if (held.isEmpty() || configurator || screwdriver(held)) {
                if (player instanceof ServerPlayer sp) origin.openSettings(sp);
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
            return InteractionResult.PASS;
        }
        if (hit.getDirection() != ScreenFrame.of(state).normal()) return InteractionResult.PASS;
        if (player instanceof ServerPlayer sp) origin.click(sp, hit.getLocation());
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable BlockGetter level, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.literal("Shows your team's multiblocks: state, why they stopped, progress").withStyle(ChatFormatting.GRAY));
        tip.add(Component.literal("Screens side by side join into one display (up to " + maxW() + " x " + maxH() + ")").withStyle(ChatFormatting.GRAY));
        tip.add(Component.literal("Against a controller it shows that machine large; elsewhere the team list").withStyle(ChatFormatting.GRAY));
        tip.add(Component.literal("Right-click a machine: its page, with details, on / off and power").withStyle(ChatFormatting.DARK_AQUA));
        tip.add(Component.literal("Right-click the header: next / previous page").withStyle(ChatFormatting.DARK_AQUA));
        tip.add(Component.literal("Sneak + right-click (empty hand or screwdriver): settings").withStyle(ChatFormatting.DARK_AQUA));
        tip.add(Component.literal("Multiblock Configurator: sneak + right-click a controller, then the screen, to show that one")
                .withStyle(ChatFormatting.DARK_AQUA));
        tip.add(Component.literal("Gives a redstone signal from its back while a listed machine has a problem").withStyle(ChatFormatting.DARK_GRAY));
        if (net.minecraftforge.fml.ModList.get().isLoaded("computercraft"))
            tip.add(Component.literal("CC: Tweaked peripheral \"gtaa_overview\"").withStyle(ChatFormatting.DARK_GRAY));
    }

    public static int maxW() {
        try {
            return com.omnicrox.gtaa.config.GTAACommonConfig.SCREEN_MAX_WIDTH.get();
        } catch (Throwable t) {
            return 8;
        }
    }

    public static int maxH() {
        try {
            return com.omnicrox.gtaa.config.GTAACommonConfig.SCREEN_MAX_HEIGHT.get();
        } catch (Throwable t) {
            return 6;
        }
    }

    /**
     * Sneaking with a held item normally skips the block: let the screwdriver and the Configurator reach the screen
     * (and keep the Configurator's own sneak-use from firing on it).
     */
    @Mod.EventBusSubscriber(modid = GTAA.MOD_ID)
    public static final class Events {
        private Events() {}

        @SubscribeEvent
        public static void onRightClick(PlayerInteractEvent.RightClickBlock e) {
            if (e.getHand() != InteractionHand.MAIN_HAND || !e.getEntity().isSecondaryUseActive()) return;
            if (!(e.getLevel().getBlockState(e.getPos()).getBlock() instanceof OverviewScreenBlock)) return;
            ItemStack held = e.getItemStack();
            if (held.getItem() instanceof StructureUpgrader || screwdriver(held)) {
                e.setUseBlock(Event.Result.ALLOW);
                e.setUseItem(Event.Result.DENY);
            }
        }
    }

    /** server helper for tests */
    public static void rebuildAt(ServerLevel level, BlockPos pos) {
        ScreenGroups.rebuild(level, pos, level.getBlockState(pos), null);
    }
}
