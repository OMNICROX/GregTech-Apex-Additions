package com.omnicrox.gtaa.common.machine.part;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.feature.IInteractedMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import com.omnicrox.gtaa.common.beamline.BeamInformation;
import com.omnicrox.gtaa.common.beamline.Particle;
import com.omnicrox.gtaa.common.block.BeamlinePipeBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Beam Input / Output Hatch. Ported from GT New Horizons (gtnhlanth {@code MTEHatchInputBeamline},
 * {@code MTEHatchOutputBeamline}, {@code MTEHatchBeamlineConnector}; LGPL-3.0).
 * A machine puts a beam into its output hatch; once a second the hatch sends it straight ahead, through up to 128 Beam
 * Pipes laid along that line, into an input hatch that faces it. Beams cannot bend or cross. What does not arrive is lost.
 */
public class BeamHatchPartMachine extends MultiblockPartMachine implements IInteractedMachine {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            BeamHatchPartMachine.class, MultiblockPartMachine.MANAGED_FIELD_HOLDER);

    public static final int MAX_PIPES = 128;

    private final IO io;
    @Persisted @DescSynced private float energy;
    @Persisted @DescSynced private int rate;
    @Persisted @DescSynced private int particleId;
    @Persisted @DescSynced private float focus;
    /** game time of the last packet: an input hatch's beam fades if nothing arrives for two seconds */
    @Persisted private long stamp;
    private TickableSubscription sender;

    public BeamHatchPartMachine(IMachineBlockEntity holder, IO io) {
        super(holder);
        this.io = io;
    }

    public static BeamHatchPartMachine input(IMachineBlockEntity holder) { return new BeamHatchPartMachine(holder, IO.IN); }

    public static BeamHatchPartMachine output(IMachineBlockEntity holder) { return new BeamHatchPartMachine(holder, IO.OUT); }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    public IO getIo() { return io; }

    public BeamInformation getBeam() {
        if (rate <= 0 || particleId < 0 || particleId >= Particle.VALUES.length) return BeamInformation.NONE;
        return new BeamInformation(energy, rate, Particle.VALUES[particleId], focus);
    }

    public void setBeam(BeamInformation beam) {
        energy = beam.energy();
        rate = beam.rate();
        particleId = beam.particle().getId();
        focus = beam.focus();
        if (getLevel() != null) stamp = getLevel().getGameTime();
    }

    /** the beam, if a packet arrived within the last two seconds; reading it does not use it up */
    public BeamInformation liveBeam() {
        if (getLevel() == null || getLevel().getGameTime() - stamp > 40) return BeamInformation.NONE;
        return getBeam();
    }

    /** the machine reads its input hatch: the beam is used up */
    public BeamInformation takeBeam() {
        BeamInformation beam = getBeam();
        rate = 0;
        return beam;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (io == IO.OUT && getLevel() != null && !getLevel().isClientSide)
            sender = subscribeServerTick(sender, this::send);
    }

    @Override
    public void onUnload() {
        super.onUnload();
        if (sender != null) { sender.unsubscribe(); sender = null; }
    }

    private void send() {
        if (getOffsetTimer() % 20 != 0 || rate <= 0) return;
        Level level = getLevel();
        Direction front = getFrontFacing();
        BlockPos pos = getPos();
        for (int d = 1; d <= MAX_PIPES + 1; d++) {
            BlockPos p = pos.relative(front, d);
            if (!level.isLoaded(p)) break;
            BlockState state = level.getBlockState(p);
            if (state.getBlock() instanceof BeamlinePipeBlock) {
                if (state.getValue(BeamlinePipeBlock.AXIS) != front.getAxis()) break;   // a pipe lying across: no bends
                continue;
            }
            if (MetaMachine.getMachine(level, p) instanceof BeamHatchPartMachine in && in.io == IO.IN
                    && in.getFrontFacing() == front.getOpposite())
                in.setBeam(getBeam());
            break;
        }
        rate = 0;   // sent or lost, the packet is gone
    }

    @Override
    public InteractionResult onUse(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand,
                                   BlockHitResult hit) {
        if (!world.isClientSide && player.getItemInHand(hand).isEmpty()) {
            BeamInformation b = getBeam();
            player.displayClientMessage(b.isEmpty() ? Component.literal("No beam")
                    : Component.translatable(b.particle().translationKey()).append(Component.literal(
                            " " + b.particle().getShortName() + ": " + b.energy() + " keV, rate " + b.rate() + ", focus " + b.focus())), true);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
}
