package com.omnicrox.gtaa.common.machine.multiblock;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.lowdragmc.lowdraglib.gui.util.ClickData;
import com.lowdragmc.lowdraglib.gui.widget.ComponentPanelWidget;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import com.omnicrox.gtaa.common.beamline.BeamInformation;
import com.omnicrox.gtaa.common.beamline.Particle;
import com.omnicrox.gtaa.common.machine.part.BeamHatchPartMachine;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * Beam Stabilizer. Ported from GT New Horizons ({@code MTEBeamStabilizer}, GT5-Unofficial, LGPL-3.0). Collects the
 * particles of one beam (up to 100,000) and lets them out at a steady amount the player sets. It keeps one particle at
 * one energy at a time: a different beam is only taken once the store is empty. No power.
 */
public class BeamStabilizerMachine extends BeamlineMachine {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            BeamStabilizerMachine.class, BeamlineMachine.MANAGED_FIELD_HOLDER);

    public static final int MAX_STORED_PARTICLES = 100_000;

    @Persisted @DescSynced private int targetRate = 100;
    @Persisted @DescSynced private int storedParticle;
    @Persisted @DescSynced private float storedEnergy;
    @Persisted @DescSynced private float storedFocus;
    @Persisted @DescSynced private int stored;

    public BeamStabilizerMachine(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    public void setTargetRate(int rate) {
        targetRate = Math.max(1, Math.min(MAX_STORED_PARTICLES, rate));
    }

    private void collect(BeamInformation in) {
        if (in.isEmpty() || in.energy() == 0) return;
        if (storedEnergy == in.energy() && storedParticle == in.particle().getId()) {
            stored = Math.min(stored + in.rate(), MAX_STORED_PARTICLES);
        } else if (stored == 0) {
            storedEnergy = in.energy();
            storedFocus = in.focus();
            storedParticle = in.particle().getId();
            stored = Math.min(in.rate(), MAX_STORED_PARTICLES);
        }
    }

    @Override
    protected void cycle() {
        BeamHatchPartMachine in = beamHatch(IO.IN);
        if (in != null) collect(in.takeBeam());
        if (stored <= 0) { clear(IDLE); return; }
        if (beamHatch(IO.OUT) == null) { status = IDLE; return; }
        outEnergy = storedEnergy;
        outFocus = storedFocus;
        outRate = Math.min(targetRate, stored);
        stored = Math.max(0, stored - targetRate);
        send(Particle.byId(storedParticle));
    }

    @Override
    public String debugStatus() {
        return "target=" + targetRate + " stored=" + stored + " " + super.debugStatus();
    }

    @Override
    public void addDisplayText(List<Component> text) {
        if (!isFormed()) { super.addDisplayText(text); return; }
        text.add(Component.literal("§7Output amount: §e" + String.format("%,d", targetRate) + " "));
        text.add(ComponentPanelWidget.withButton(Component.literal("§c[-100]"), "-100").copy().append(" ")
                .append(ComponentPanelWidget.withButton(Component.literal("§c[-10]"), "-10")).append(" ")
                .append(ComponentPanelWidget.withButton(Component.literal("§c[-1]"), "-1")).append(" ")
                .append(ComponentPanelWidget.withButton(Component.literal("§a[+1]"), "1")).append(" ")
                .append(ComponentPanelWidget.withButton(Component.literal("§a[+10]"), "10")).append(" ")
                .append(ComponentPanelWidget.withButton(Component.literal("§a[+100]"), "100")));
        text.add(Component.literal("§7Stored: §b" + String.format("%,d", stored) + "§7 / " + String.format("%,d", MAX_STORED_PARTICLES)));
        if (status == RUNNING) beamText(text, "Sending");
        else text.add(Component.literal("§7Waiting for a beam"));
    }

    @Override
    public void handleDisplayClick(String componentData, ClickData clickData) {
        if (clickData.isRemote) return;
        try {
            int step = Integer.parseInt(componentData);
            setTargetRate(targetRate + step * (clickData.isShiftClick ? 10 : 1));
        } catch (NumberFormatException e) {
            super.handleDisplayClick(componentData, clickData);
        }
    }
}
