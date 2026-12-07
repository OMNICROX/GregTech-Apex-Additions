package com.omnicrox.gtaa.common.machine.multiblock;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableItemStackHandler;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.ContentModifier;
import com.gregtechceu.gtceu.api.recipe.modifier.ModifierFunction;
import com.gregtechceu.gtceu.api.recipe.modifier.ParallelLogic;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.utils.GTUtil;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import com.omnicrox.gtaa.common.beamline.BeamInformation;
import com.omnicrox.gtaa.common.beamline.Particle;
import com.omnicrox.gtaa.common.data.GTAAItems;
import com.omnicrox.gtaa.common.machine.part.BeamHatchPartMachine;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Target Chamber. Ported from GT New Horizons (gtnhlanth {@code MTETargetChamber}, LGPL-3.0). A beam shines through a
 * mask onto a target. A recipe needs the right particle with an energy inside its window and enough focus; it then needs
 * a set amount of particles, so the time it takes is amount / beam amount x 5 seconds. Work only moves on while the beam
 * still fits. Masks go in the bus above the focus holder (front), targets in the bus above the target holder (back).
 */
public class TargetChamberMachine extends WorkableElectricMultiblockMachine {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            TargetChamberMachine.class, WorkableElectricMultiblockMachine.MANAGED_FIELD_HOLDER);

    /** recipe data keys */
    public static final String PARTICLE = "tc_particle", AMOUNT = "tc_amount", MIN_ENERGY = "tc_min_energy",
            MAX_ENERGY = "tc_max_energy", MIN_FOCUS = "tc_min_focus", RECIPE_EUT = "tc_recipe_eut";

    @Persisted private int lastRate;
    @Persisted private float lastMinFocus;
    @Persisted private float lastMinEnergy;
    @Persisted private float lastMaxEnergy;
    @Persisted @DescSynced private int lastParticle = -1;

    public TargetChamberMachine(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    /** the original formula: 5 seconds per multiple of the beam's amount, in ticks */
    public static float progressTime(int particleAmount, int particleRate) {
        return (float) particleAmount / particleRate * 5 * 20;
    }

    public BeamInformation beam() {
        for (IMultiPart part : getParts())
            if (part instanceof BeamHatchPartMachine b && b.getIo() == IO.IN) return b.liveBeam();
        return BeamInformation.NONE;
    }

    // ---- the two input buses: the one nearer the controller holds masks, the other targets
    private static Set<Item> masks;

    public static boolean isMask(ItemStack stack) {
        if (masks == null) {
            Set<Item> set = new HashSet<>();
            for (var e : GTAAItems.PHOTOMASKS.values()) set.add(e.get());
            masks = set;
        }
        return masks.contains(stack.getItem());
    }

    /** the stacks of each input bus, nearest the controller first */
    private List<List<ItemStack>> busContents() {
        List<IMultiPart> buses = new ArrayList<>();
        List<List<ItemStack>> contents = new ArrayList<>();
        for (IMultiPart part : getParts()) {
            List<ItemStack> stacks = new ArrayList<>();
            boolean bus = false;
            for (var list : part.getRecipeHandlers()) {
                if (!list.isValid(IO.IN)) continue;
                for (Object h : list.getCapability(ItemRecipeCapability.CAP))
                    if (h instanceof NotifiableItemStackHandler inv && inv.getHandlerIO() == IO.IN) {
                        bus = true;
                        for (int i = 0; i < inv.getSlots(); i++) {
                            ItemStack s = inv.getStackInSlot(i);
                            if (!s.isEmpty() && !s.is(GTItems.PROGRAMMED_CIRCUIT.get())) stacks.add(s);
                        }
                    }
            }
            if (!bus) continue;
            int at = 0;
            while (at < buses.size() && buses.get(at).self().getPos().distSqr(getPos()) <= part.self().getPos().distSqr(getPos())) at++;
            buses.add(at, part);
            contents.add(at, stacks);
        }
        return contents;
    }

    /** masks only in the mask bus, and nothing else in it; null when the buses are in order */
    private @Nullable String busProblem(int[] maskCount) {
        List<List<ItemStack>> buses = busContents();
        if (buses.size() != 2) return "Needs exactly two input buses";
        for (ItemStack s : buses.get(0)) {
            if (!isMask(s)) return "Only masks go in the front bus";
            maskCount[0] += s.getCount();
        }
        for (ItemStack s : buses.get(1)) if (isMask(s)) return "Masks go in the front bus";
        return null;
    }

    public static ModifierFunction recipeModifier(@NotNull MetaMachine machine, @NotNull GTRecipe recipe) {
        if (!(machine instanceof TargetChamberMachine tc) || !recipe.data.contains(PARTICLE)) return ModifierFunction.NULL;
        BeamInformation beam = tc.beam();
        if (beam.isEmpty()) return ModifierFunction.cancel(Component.literal("No beam"));
        if (beam.particle().getId() != recipe.data.getInt(PARTICLE)) return ModifierFunction.cancel(Component.literal("Wrong particle"));
        if (beam.energy() < recipe.data.getFloat(MIN_ENERGY)) return ModifierFunction.cancel(Component.literal("Beam energy too low"));
        if (beam.energy() > recipe.data.getFloat(MAX_ENERGY)) return ModifierFunction.cancel(Component.literal("Beam energy too high"));
        if (beam.focus() < recipe.data.getFloat(MIN_FOCUS)) return ModifierFunction.cancel(Component.literal("Beam focus too low"));
        int[] maskLimit = { 0 };
        String problem = tc.busProblem(maskLimit);
        if (problem != null) return ModifierFunction.cancel(Component.literal(problem));

        // 5 seconds per multiple of the beam amount; a beam strong enough to finish inside a tick does several at once
        float progress = progressTime(recipe.data.getInt(AMOUNT), beam.rate());
        int batch = 1;
        if (progress < 1) {
            batch = Math.round(1f / progress);
            if (batch > maskLimit[0]) batch = maskLimit[0];
            progress = 1;
            if (batch > 0 && batch < maskLimit[0]) {
                int ratio = Math.min(maskLimit[0] / batch, 128);
                batch *= ratio;
                progress = ratio;
            }
        }
        if (batch <= 0) return ModifierFunction.NULL;
        int parallels = batch == 1 ? 1 : ParallelLogic.getParallelAmount(machine, recipe, batch);
        if (parallels <= 0) return ModifierFunction.NULL;
        // the machine always draws its hatch's voltage, whatever the recipe's own
        long eut = Math.max(1, recipe.data.getLong(RECIPE_EUT));
        double eutMult = Math.max(1.0, (tc.getMaxVoltage() * 15 / 16) / (double) eut);
        return ModifierFunction.builder()
                .inputModifier(ContentModifier.multiplier(parallels))
                .outputModifier(ContentModifier.multiplier(parallels))
                .durationMultiplier(Math.max(1, (int) progress))
                .eutMultiplier(eutMult)
                .parallels(parallels)
                .build();
    }

    @Override
    public boolean beforeWorking(@Nullable GTRecipe recipe) {
        if (recipe == null || !recipe.data.contains(PARTICLE)) return false;
        if (!super.beforeWorking(recipe)) return false;
        lastParticle = recipe.data.getInt(PARTICLE);
        lastMinEnergy = recipe.data.getFloat(MIN_ENERGY);
        lastMaxEnergy = recipe.data.getFloat(MAX_ENERGY);
        lastMinFocus = recipe.data.getFloat(MIN_FOCUS);
        lastRate = beam().rate();
        return true;
    }

    /** the beam must stay as good as it was when the recipe began */
    public boolean beamStillFits() {
        if (lastParticle < 0) return true;
        BeamInformation beam = beam();
        return !beam.isEmpty() && beam.energy() >= lastMinEnergy && beam.energy() <= lastMaxEnergy
                && beam.focus() >= lastMinFocus && beam.particle().getId() == lastParticle && beam.rate() >= lastRate;
    }

    @Override
    protected RecipeLogic createRecipeLogic(Object... args) {
        return new RecipeLogic(this) {

            @Override
            public void handleRecipeWorking() {
                if (!beamStillFits()) {
                    setWaiting(Component.literal("The beam no longer fits the recipe"));
                    return;
                }
                super.handleRecipeWorking();
            }
        };
    }

    /** for the structure test and tooling */
    public String debugStatus() {
        BeamInformation b = beam();
        return "working=" + getRecipeLogic().isWorking() + " status=" + getRecipeLogic().getStatus() + " progress="
                + getRecipeLogic().getProgress() + "/" + getRecipeLogic().getDuration() + " beam=" + (b.isEmpty() ? "none" : b.toString())
                + " stored=" + (energyContainer == null ? -1 : energyContainer.getEnergyStored());
    }

    public void debugAddEnergy(long eu) {
        if (energyContainer != null) energyContainer.changeEnergy(eu);
    }

    @Override
    public void addDisplayText(List<Component> text) {
        super.addDisplayText(text);
        if (!isFormed()) return;
        text.add(Component.literal("§7Input: §e" + GTValues.VNF[GTUtil.getTierByVoltage(getMaxVoltage())]));
        BeamInformation b = beam();
        if (b.isEmpty()) { text.add(Component.literal("§7No beam")); return; }
        Particle p = b.particle();
        text.add(Component.literal("§7Beam: §6").append(Component.translatable(p.translationKey())).append(Component.literal(" §7" + p.getShortName())));
        text.add(Component.literal("§7Energy: §a" + GTAAItems.ev(b.energy()) + "§7   Focus: §b" + String.format("%.1f", b.focus())
                + "§7   Amount: §b" + b.rate()));
        if (getRecipeLogic().isWaiting() || (getRecipeLogic().getLastRecipe() != null && !beamStillFits()))
            text.add(Component.literal("§cThe beam no longer fits the recipe: waiting"));
    }
}
