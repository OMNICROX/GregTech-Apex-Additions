package com.omnicrox.gtaa.common.machine.part;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.lowdragmc.lowdraglib.gui.texture.ColorRectTexture;
import com.lowdragmc.lowdraglib.gui.texture.GuiTextureGroup;
import com.lowdragmc.lowdraglib.gui.texture.ItemStackTexture;
import com.lowdragmc.lowdraglib.gui.widget.LabelWidget;
import com.lowdragmc.lowdraglib.gui.widget.SwitchWidget;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import com.omnicrox.gtaa.common.beamline.Particle;
import com.omnicrox.gtaa.common.beamline.ParticleSet;
import com.omnicrox.gtaa.common.data.GTAAItems;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.BlockPos;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Filtered Beam Output Hatch. Ported from GT New Horizons ({@code MTEHatchAdvancedOutputBeamline}, GT5-Unofficial,
 * LGPL-3.0). The machine it belongs to decides which particles it may pass at all (the Beam Splitter: every particle; a
 * collider module: its force's); the player switches each of those on or off in the hatch.
 */
public class AdvancedBeamOutputHatchPartMachine extends BeamHatchPartMachine {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            AdvancedBeamOutputHatchPartMachine.class, BeamHatchPartMachine.MANAGED_FIELD_HOLDER);

    /** bit n: the particle with id n may be chosen here */
    @Persisted @DescSynced private int allowed;
    /** bit n: the particle with id n is switched on */
    @Persisted @DescSynced private int accepted;
    /** ordinal of the ParticleSet that set this hatch up, -1 for a fresh hatch */
    @Persisted @DescSynced private int force = -1;

    public AdvancedBeamOutputHatchPartMachine(IMachineBlockEntity holder) {
        super(holder, IO.OUT);
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    /** called when the structure forms: a fresh hatch passes everything, a used one keeps its switches */
    public void setInitialParticles(ParticleSet set) {
        if (force < 0) {
            allowed = set.mask;
            accepted = set.mask;
            force = set.ordinal();
        } else if (force == set.ordinal()) {
            allowed = set.mask;
            accepted &= set.mask;
        }
        // a hatch set up for another force keeps its own list, as in the original
    }

    public boolean accepts(Particle particle) {
        return (accepted >> particle.getId() & 1) != 0;
    }

    public void setAccepted(Particle particle, boolean on) {
        if ((allowed >> particle.getId() & 1) == 0) return;
        if (on) accepted |= 1 << particle.getId();
        else accepted &= ~(1 << particle.getId());
    }

    public List<Particle> allowedParticles() {
        List<Particle> out = new ArrayList<>();
        for (Particle p : Particle.VALUES) if ((allowed >> p.getId() & 1) != 0) out.add(p);
        out.sort(Comparator.comparingInt(Particle::getId));
        return out;
    }

    @Override
    public InteractionResult onUse(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand,
                                   BlockHitResult hit) {
        return InteractionResult.PASS;   // open the filter instead of reading the beam
    }

    @Override
    public Widget createUIWidget() {
        List<Particle> list = allowedParticles();
        int perRow = 7, rows = Math.max(1, (list.size() + perRow - 1) / perRow);
        WidgetGroup group = new WidgetGroup(0, 0, 8 + perRow * 20 + 6, 22 + rows * 20 + 6);
        group.addWidget(new LabelWidget(6, 6, list.isEmpty() ? "Put me in a machine first" : "Particles this hatch passes"));
        for (int i = 0; i < list.size(); i++) {
            Particle p = list.get(i);
            ItemStackTexture icon = new ItemStackTexture(GTAAItems.PARTICLES[p.getId()].get());
            SwitchWidget toggle = new SwitchWidget(7 + (i % perRow) * 20, 20 + (i / perRow) * 20, 18, 18,
                    (click, on) -> setAccepted(p, on));
            toggle.setTexture(new GuiTextureGroup(GuiTextures.SLOT, icon, new ColorRectTexture(0xB0202020)),
                    new GuiTextureGroup(GuiTextures.SLOT, icon));
            toggle.setSupplier(() -> accepts(p));
            toggle.setPressed(accepts(p));
            toggle.setHoverTooltips(Component.translatable(p.translationKey()).append(Component.literal(" " + p.getShortName())),
                    Component.literal("§7Click to switch on or off"));
            group.addWidget(toggle);
        }
        return group;
    }
}
