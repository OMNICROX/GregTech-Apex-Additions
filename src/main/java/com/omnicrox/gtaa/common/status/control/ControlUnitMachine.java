package com.omnicrox.gtaa.common.status.control;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import com.omnicrox.gtaa.common.status.screen.OverviewScreenBlock;
import com.omnicrox.gtaa.common.status.screen.OverviewScreenBlockEntity;
import com.omnicrox.gtaa.common.status.screen.ScreenFrame;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.util.List;

/**
 * The Machine Control Unit: a 2x2x3 computer cabinet whose front is a wall of four Overview Screens. Built, its
 * controller opens the control screen ({@link ControlCenter}) for the team of whoever clicks it. It needs no power, has no
 * hatches and does not list itself.
 */
public class ControlUnitMachine extends MultiblockControllerMachine {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            ControlUnitMachine.class, MultiblockControllerMachine.MANAGED_FIELD_HOLDER);

    /** its display was set to small text once (2 x 2 blocks are little room for names); later the player's setting counts */
    @Persisted
    private boolean displaySet;

    public ControlUnitMachine(IMachineBlockEntity holder) {
        super(holder);
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    /** the four screens join into one display: turn them the way the controller faces and give them its owner */
    @Override
    public void onStructureFormed() {
        super.onStructureFormed();
        Level level = getLevel();
        if (level == null || level.isClientSide) return;
        for (BlockPos p : List.copyOf(getMultiblockState().getCache())) {
            BlockState s = level.getBlockState(p);
            if (!(s.getBlock() instanceof OverviewScreenBlock)) continue;
            BlockState want = s.setValue(OverviewScreenBlock.FACING, getFrontFacing())
                    .setValue(OverviewScreenBlock.ORIENTATION, ScreenFrame.Orientation.FRONT);
            if (want != s) level.setBlock(p, want, 3);
            if (level.getBlockEntity(p) instanceof OverviewScreenBlockEntity be && be.owner() == null && getOwnerUUID() != null) {
                be.setOwner(getOwnerUUID());
                be.origin().forceRefresh();
            }
        }
        if (displaySet) return;
        displaySet = true;
        for (BlockPos p : List.copyOf(getMultiblockState().getCache()))
            if (level.getBlockEntity(p) instanceof OverviewScreenBlockEntity be && be.isOrigin()) be.setTextScale(0);
    }

    @Override
    public InteractionResult onUse(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!isFormed()) return super.onUse(state, world, pos, player, hand, hit);
        if (player instanceof ServerPlayer sp && hand == InteractionHand.MAIN_HAND) {
            if (ControlCenter.enabled()) ControlCenter.open(sp, pos, null);
            else sp.displayClientMessage(Component.literal("The control screen is switched off in this pack's config.")
                    .withStyle(ChatFormatting.RED), true);
        }
        return InteractionResult.sidedSuccess(world.isClientSide);
    }
}
