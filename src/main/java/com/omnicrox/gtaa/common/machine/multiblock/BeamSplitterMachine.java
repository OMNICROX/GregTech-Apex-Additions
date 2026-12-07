package com.omnicrox.gtaa.common.machine.multiblock;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import com.omnicrox.gtaa.common.beamline.BeamInformation;
import com.omnicrox.gtaa.common.beamline.ParticleSet;
import com.omnicrox.gtaa.common.machine.part.AdvancedBeamOutputHatchPartMachine;
import com.omnicrox.gtaa.common.machine.part.BeamHatchPartMachine;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Beam Splitter. Ported from GT New Horizons ({@code MTEBeamSplitter}, GT5-Unofficial, LGPL-3.0). Shares one beam out
 * between its four filtered output hatches: every hatch that passes the beam's particle gets an equal part of the
 * amount (rounded down); energy and focus are unchanged. No power.
 */
public class BeamSplitterMachine extends BeamlineMachine {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            BeamSplitterMachine.class, BeamlineMachine.MANAGED_FIELD_HOLDER);

    @Persisted @DescSynced private int outputs;

    public BeamSplitterMachine(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    private List<AdvancedBeamOutputHatchPartMachine> filtered() {
        List<AdvancedBeamOutputHatchPartMachine> out = new ArrayList<>();
        for (IMultiPart part : getParts()) if (part instanceof AdvancedBeamOutputHatchPartMachine a) out.add(a);
        return out;
    }

    @Override
    public void onStructureFormed() {
        super.onStructureFormed();
        if (!isRemote()) for (var hatch : filtered()) hatch.setInitialParticles(ParticleSet.ALL);
    }

    @Override
    protected void cycle() {
        BeamHatchPartMachine in = beamHatch(IO.IN);
        BeamInformation beam = in == null ? BeamInformation.NONE : in.takeBeam();
        if (beam.isEmpty()) { clear(IDLE); return; }
        List<AdvancedBeamOutputHatchPartMachine> valid = new ArrayList<>();
        for (var hatch : filtered()) if (hatch.accepts(beam.particle())) valid.add(hatch);
        outputs = valid.size();
        outEnergy = beam.energy();
        outFocus = beam.focus();
        outRate = valid.isEmpty() ? 0 : beam.rate() / valid.size();
        outParticle = beam.particle().getId();
        status = RUNNING;
        if (outRate > 0)
            for (var hatch : valid) hatch.setBeam(new BeamInformation(outEnergy, outRate, beam.particle(), outFocus));
    }

    @Override
    public String debugStatus() {
        return "outputs=" + outputs + " " + super.debugStatus();
    }

    @Override
    public void addDisplayText(List<Component> text) {
        if (!isFormed()) { super.addDisplayText(text); return; }
        if (status != RUNNING) { text.add(Component.literal("§7Waiting for a beam")); return; }
        if (outputs == 0) text.add(Component.literal("§cNo output hatch passes this particle: the beam is lost"));
        else {
            beamText(text, "Splitting");
            text.add(Component.literal("§7Into §e" + outputs + "§7 beam" + (outputs == 1 ? "" : "s") + " of that amount each"));
        }
    }
}
