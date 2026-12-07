package com.omnicrox.gtaa.common.machine.multiblock;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.pattern.BlockPattern;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import com.omnicrox.gtaa.common.beamline.BeamInformation;
import com.omnicrox.gtaa.common.data.GTAABeamlineMachines;
import com.omnicrox.gtaa.common.machine.part.BeamHatchPartMachine;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * Beam Mirror. Ported from GT New Horizons ({@code MTEBeamMirror}, GT5-Unofficial, LGPL-3.0). Passes a beam on unchanged
 * in a new direction, with no power. Two shapes: the small one turns the beam upward, the tall one sends it back the way
 * it came, four blocks higher. The machine turns its two hatches the right way round itself.
 */
public class BeamMirrorMachine extends BeamlineMachine {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            BeamMirrorMachine.class, BeamlineMachine.MANAGED_FIELD_HOLDER);

    /** 1: turns the beam upward; 2: turns it back */
    @Persisted @DescSynced private int tier = 1;

    public BeamMirrorMachine(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    @Override
    public BlockPattern getPattern() {
        return GTAABeamlineMachines.mirrorPattern(tier);
    }

    @Override
    public boolean checkPattern() {
        int known = tier;
        if (getPattern().checkPatternAt(getMultiblockState(), false)) return true;
        tier = known == 2 ? 1 : 2;
        if (getPattern().checkPatternAt(getMultiblockState(), false)) return true;
        tier = known;
        return false;
    }

    @Override
    public void onStructureFormed() {
        super.onStructureFormed();
        if (isRemote()) return;
        BeamHatchPartMachine in = beamHatch(IO.IN), out = beamHatch(IO.OUT);
        Direction front = getFrontFacing();
        if (in != null && in.getFrontFacing() != front) in.setFrontFacing(front);
        Direction outDir = tier == 2 ? front : Direction.UP;
        if (out != null && out.getFrontFacing() != outDir) out.setFrontFacing(outDir);
    }

    @Override
    protected void cycle() {
        BeamHatchPartMachine in = beamHatch(IO.IN);
        BeamInformation beam = in == null ? BeamInformation.NONE : in.takeBeam();
        if (beam.isEmpty()) { clear(IDLE); return; }
        outEnergy = beam.energy();
        outFocus = beam.focus();
        outRate = beam.rate();
        send(beam.particle());
    }

    @Override
    public String debugStatus() {
        return "tier=" + tier + " " + super.debugStatus();
    }

    @Override
    public void addDisplayText(List<Component> text) {
        if (!isFormed()) { super.addDisplayText(text); return; }
        text.add(Component.literal(tier == 2 ? "§7Turns the beam §eback§7, four blocks higher" : "§7Turns the beam §eupward"));
        if (status == RUNNING) beamText(text, "Reflecting");
        else text.add(Component.literal("§7Waiting for a beam"));
    }
}
