package com.omnicrox.gtaa.common.machine.multiblock;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.ContentModifier;
import com.gregtechceu.gtceu.api.recipe.modifier.ModifierFunction;
import com.gregtechceu.gtceu.api.recipe.modifier.ParallelLogic;
import com.gregtechceu.gtceu.utils.GTUtil;
import com.lowdragmc.lowdraglib.gui.util.ClickData;
import com.lowdragmc.lowdraglib.gui.widget.ComponentPanelWidget;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import com.omnicrox.gtaa.common.beamline.BeamInformation;
import com.omnicrox.gtaa.common.beamline.Particle;
import com.omnicrox.gtaa.common.machine.part.BeamHatchPartMachine;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Beam Crafter. Ported from GT New Horizons ({@code MTEBeamCrafter}, GT5-Unofficial, LGPL-3.0). Every particle that
 * arrives in its two beam hatches goes into a buffer for that kind of particle (up to 2,000,000,000 each); energy and
 * focus do not matter. A recipe needs set amounts of two particles: it moves on as fast as the buffers can feed it and
 * waits, still drawing power, when they are empty. Up to 1,024 at once; no overclocking.
 */
public class BeamCrafterMachine extends WorkableElectricMultiblockMachine {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            BeamCrafterMachine.class, WorkableElectricMultiblockMachine.MANAGED_FIELD_HOLDER);

    public static final int MAX_BUFFER = 2_000_000_000;
    public static final int MAX_PARALLEL = 1024;
    /** recipe data keys */
    public static final String PARTICLE_A = "bc_particle_a", PARTICLE_B = "bc_particle_b", AMOUNT_A = "bc_amount_a",
            AMOUNT_B = "bc_amount_b";

    @Persisted @DescSynced private int[] buffer = new int[Particle.VALUES.length];
    @Persisted private int currentA, currentB, maxA, maxB;
    @Persisted @DescSynced private int particleA, particleB;
    private TickableSubscription absorbSub;

    public BeamCrafterMachine(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    private int[] buffer() {
        if (buffer == null || buffer.length != Particle.VALUES.length) {
            int[] b = new int[Particle.VALUES.length];
            if (buffer != null) System.arraycopy(buffer, 0, b, 0, Math.min(buffer.length, b.length));
            buffer = b;
        }
        return buffer;
    }

    public int buffered(Particle particle) {
        return buffer()[particle.getId()];
    }

    @Override
    public void onStructureFormed() {
        super.onStructureFormed();
        if (!isRemote()) absorbSub = subscribeServerTick(absorbSub, this::absorb);
    }

    @Override
    public void onStructureInvalid() {
        super.onStructureInvalid();
        if (absorbSub != null) { absorbSub.unsubscribe(); absorbSub = null; }
    }

    /** every packet in every beam hatch goes into the buffers */
    private void absorb() {
        if (!isFormed()) return;
        for (IMultiPart part : getParts())
            if (part instanceof BeamHatchPartMachine hatch && hatch.getIo() == IO.IN) {
                BeamInformation beam = hatch.takeBeam();
                if (beam.isEmpty()) continue;
                int[] b = buffer();
                int id = beam.particle().getId();
                b[id] = (int) Math.min((long) b[id] + beam.rate(), MAX_BUFFER);
                buffer = b.clone();   // a new array, so the change is saved and sent
            }
    }

    public static ModifierFunction recipeModifier(@NotNull MetaMachine machine, @NotNull GTRecipe recipe) {
        if (!(machine instanceof BeamCrafterMachine bc) || !recipe.data.contains(PARTICLE_A)) return ModifierFunction.NULL;
        int idA = recipe.data.getInt(PARTICLE_A), idB = recipe.data.getInt(PARTICLE_B);
        int amountA = recipe.data.getInt(AMOUNT_A), amountB = recipe.data.getInt(AMOUNT_B);
        if (amountA + amountB <= 0) return ModifierFunction.NULL;
        int parallels = ParallelLogic.getParallelAmount(machine, recipe, MAX_PARALLEL);
        if (parallels < 1) return ModifierFunction.NULL;
        int[] b = bc.buffer();
        double byBeam = idA == idB ? b[idA] / (double) (amountA + amountB)
                : Math.min(amountA == 0 ? Double.MAX_VALUE : b[idA] / (double) amountA, amountB == 0 ? Double.MAX_VALUE : b[idB] / (double) amountB);
        // it may start with the items and fluids alone and wait for the beam
        parallels = (int) Math.max(1, Math.min(parallels, byBeam));
        return ModifierFunction.builder()
                .inputModifier(ContentModifier.multiplier(parallels))
                .outputModifier(ContentModifier.multiplier(parallels))
                .durationMultiplier(parallels)
                .parallels(parallels)
                .build();
    }

    @Override
    public boolean beforeWorking(@Nullable GTRecipe recipe) {
        if (recipe == null || !recipe.data.contains(PARTICLE_A)) return false;
        if (!super.beforeWorking(recipe)) return false;
        particleA = recipe.data.getInt(PARTICLE_A);
        particleB = recipe.data.getInt(PARTICLE_B);
        int amountA = recipe.data.getInt(AMOUNT_A), amountB = recipe.data.getInt(AMOUNT_B);
        int n = Math.max(1, recipe.duration / Math.max(1, amountA + amountB));   // the recipe's time is its particle count
        maxA = amountA * n;
        maxB = amountB * n;
        currentA = 0;
        currentB = 0;
        return true;
    }

    /** takes what the buffers have towards the running recipe; returns how many particles that was */
    private int contribute() {
        int[] b = buffer();
        int consumeA = Math.min(b[particleA], maxA - currentA);
        b[particleA] -= consumeA;
        int consumeB = Math.min(b[particleB], maxB - currentB);
        b[particleB] -= consumeB;
        currentA += consumeA;
        currentB += consumeB;
        if (consumeA + consumeB > 0) buffer = b.clone();
        return consumeA + consumeB;
    }

    @Override
    protected RecipeLogic createRecipeLogic(Object... args) {
        return new RecipeLogic(this) {

            @Override
            public void handleRecipeWorking() {
                if (lastRecipe == null) return;
                var result = handleTickRecipe(lastRecipe);   // the power is drawn whether or not particles arrive
                if (!result.isSuccess()) {
                    setWaiting(result.reason());
                    return;
                }
                setStatus(Status.WORKING);
                progress = Math.min(duration, progress + contribute());
                totalContinuousRunningTime++;
            }
        };
    }

    /** for the structure test and tooling */
    public String debugStatus() {
        StringBuilder sb = new StringBuilder("working=" + getRecipeLogic().isWorking() + " status=" + getRecipeLogic().getStatus()
                + " progress=" + getRecipeLogic().getProgress() + "/" + getRecipeLogic().getDuration() + " buffers:");
        for (Particle p : Particle.VALUES) if (buffer()[p.getId()] > 0) sb.append(' ').append(p.getName()).append('=').append(buffer()[p.getId()]);
        sb.append(" | failures:");
        for (var e : getRecipeLogic().getFailureReasonMap().entrySet()) sb.append(' ').append(e.getKey().id).append('=').append(e.getValue().getString());
        sb.append(" | volt=").append(getMaxVoltage());
        return sb.toString();
    }

    public void debugAddEnergy(long eu) {
        if (energyContainer != null) energyContainer.changeEnergy(eu);
    }

    @Override
    public void addDisplayText(List<Component> text) {
        super.addDisplayText(text);
        if (!isFormed()) return;
        text.add(Component.literal("§7Input: §e" + GTValues.VNF[GTUtil.getTierByVoltage(getMaxVoltage())]));
        if (getRecipeLogic().getLastRecipe() != null && getRecipeLogic().getDuration() > 0)
            text.add(Component.literal("§7Particles: §a" + String.format("%,d", getRecipeLogic().getProgress()) + "§7 / "
                    + String.format("%,d", getRecipeLogic().getDuration())));
        boolean any = false;
        for (Particle p : Particle.VALUES) {
            int n = buffer()[p.getId()];
            if (n <= 0) continue;
            if (!any) text.add(Component.literal("§7Buffers:"));
            any = true;
            text.add(Component.literal(" §6").append(Component.translatable(p.translationKey())).append(Component.literal(
                    " §7" + p.getShortName() + ": §b" + String.format("%,d", n) + " "))
                    .append(ComponentPanelWidget.withButton(Component.literal("§c[empty]"), "void" + p.getId())));
        }
        if (!any) text.add(Component.literal("§7Buffers empty"));
    }

    @Override
    public void handleDisplayClick(String componentData, ClickData clickData) {
        if (!clickData.isRemote && componentData.startsWith("void")) {
            try {
                int id = Integer.parseInt(componentData.substring(4));
                if (id >= 0 && id < Particle.VALUES.length) {
                    int[] b = buffer().clone();
                    b[id] = 0;
                    buffer = b;
                }
            } catch (NumberFormatException ignored) {}
            return;
        }
        super.handleDisplayClick(componentData, clickData);
    }
}
