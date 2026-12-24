package com.omnicrox.gtaa.common.machine.multiblock.c3;

import com.gregtechceu.gtceu.api.capability.IParallelHatch;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.TieredPartMachine;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableItemStackHandler;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.ingredient.SizedIngredient;
import com.gregtechceu.gtceu.common.item.IntCircuitBehaviour;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;
import com.google.common.collect.Iterators;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.common.compat.BloodMagicRecipes;
import com.omnicrox.gtaa.common.data.GTAAModdedTypes;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * GT-Not-Leisure BloodSoulSacrificialArray ("Blood Soul Sacrificial Array"; GT-Not-Leisure, GT New Horizons): Blood Magic's
 * recipes without the altar, the alchemy table or the meteor ritual, paid with LP from the owner's soul network. Modes
 * (GTNL): Blood Demon Injection (altar + binding recipes), GT Falling Tower (meteors), Alchemic Chemistry (alchemy table).
 * No EU. Parallels: 8 without a Parallel Hatch; with one of voltage tier T GTNL's 4^(T-2) x 4 (GT Falling Tower: / 4).
 * Recipe time and LP x (1 - T / 50). No maintenance. Not ported: GTNL's creative orb (Avaritia's Armok orb in the
 * controller slot runs without LP), the falling-meteor render, the bound orb in the controller slot choosing the network
 * (the machine's owner pays here). Based on GT-Not-Leisure (HFstudio, LineBroke and contributors); see
 * licenses/GT-Not-Leisure.
 */
public class BloodSoulSacrificialArrayMachine extends WorkableElectricMultiblockMachine {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            BloodSoulSacrificialArrayMachine.class, WorkableElectricMultiblockMachine.MANAGED_FIELD_HOLDER);

    @Persisted @DescSynced private int currentEssence;
    @DescSynced private String problem = "";
    private int pendingLP;
    private com.gregtechceu.gtceu.api.machine.TickableSubscription lpWatch;

    public BloodSoulSacrificialArrayMachine(IMachineBlockEntity holder) {
        super(holder);
    }

    // The soul network is not one of the machine's inputs, so GregTech would not look for a recipe again when it fills
    // up: every 2 s an idle array reads it, and a change wakes the recipe search (GTNL checks every cycle).
    @Override
    public void onStructureFormed() {
        super.onStructureFormed();
        if (!isRemote()) lpWatch = subscribeServerTick(lpWatch, this::watchLP);
    }

    @Override
    public void onStructureInvalid() {
        super.onStructureInvalid();
        if (lpWatch != null) {
            lpWatch.unsubscribe();
            lpWatch = null;
        }
    }

    private void watchLP() {
        if (getOffsetTimer() % 40 != 0 || getRecipeLogic().isWorking()) return;
        int now = BloodMagicRecipes.essence(getOwnerUUID());
        if (now == currentEssence) return;
        currentEssence = now;
        getRecipeLogic().markLastRecipeDirty();
        getRecipeLogic().updateTickSubscription();
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    @Override
    protected @NotNull RecipeLogic createRecipeLogic(Object... args) {
        return new BssaLogic(this);
    }

    /** GTNL's machine mode = GTAA's recipe type index: 0 Blood Demon Injection, 1 GT Falling Tower, 2 Alchemic Chemistry */
    public int mode() {
        return Math.max(0, getActiveRecipeType());
    }

    public int parallelTier() {
        for (IMultiPart part : getParts())
            if (part instanceof IParallelHatch && part instanceof TieredPartMachine t) return t.getTier();
        return 0;
    }

    /** GTNL getMaxParallelRecipes */
    public int maxParallel() {
        int tier = parallelTier();
        if (tier <= 1) return 8;
        int base = 1 << Math.min(30, 2 * (tier - 2));
        return mode() == BloodMagicRecipes.MODE_FALLING_TOWER ? Math.max(1, base / 4) : (int) Math.min(Integer.MAX_VALUE, base * 4L);
    }

    private List<NotifiableItemStackHandler> inputBuses() {
        List<NotifiableItemStackHandler> out = new ArrayList<>();
        for (IMultiPart part : getParts())
            for (var list : part.getRecipeHandlers()) {
                if (list.getHandlerIO() != IO.IN) continue;
                for (var h : list.getCapability(ItemRecipeCapability.CAP))
                    if (h instanceof NotifiableItemStackHandler n && !out.contains(n)) out.add(n);
            }
        return out;
    }

    /** one raw recipe: the first Blood Magic recipe of the mode the buses can run, as many times as items, LP and parallels allow */
    GTRecipe build() {
        if (getLevel() == null || getLevel().isClientSide) return null;
        problem = "";
        List<ItemStack> stock = new ArrayList<>();
        int circuit = 0;
        for (NotifiableItemStackHandler bus : inputBuses())
            for (int i = 0; i < bus.getSlots(); i++) {
                ItemStack s = bus.getStackInSlot(i);
                if (s.isEmpty()) continue;
                if (IntCircuitBehaviour.isIntegratedCircuit(s)) circuit = IntCircuitBehaviour.getCircuitConfiguration(s);
                else stock.add(s);
            }
        if (stock.isEmpty()) return null;
        int tier = parallelTier();
        double factor = 1 - tier / 50.0;
        currentEssence = BloodMagicRecipes.essence(getOwnerUUID());
        for (BloodMagicRecipes.Entry e : BloodMagicRecipes.of(getLevel(), mode())) {
            if (e.circuit() > 0 && e.circuit() != circuit) continue;
            long times = Long.MAX_VALUE;
            for (int k = 0; k < e.inputs().size(); k++) {
                Ingredient ing = e.inputs().get(k);
                long have = 0;
                for (ItemStack s : stock) if (ing.test(s)) have += s.getCount();
                times = Math.min(times, have / e.counts().get(k));
            }
            if (times <= 0) continue;
            int need = (int) (e.lp() * factor);
            // GTNL validateRecipe: the network must hold more than the recipe's full LP
            if (currentEssence <= e.lp()) {
                problem = String.format("Needs more LP: %,d (soul network holds %,d)", e.lp(), currentEssence);
                continue;
            }
            long par = Math.min(Math.min(times, maxParallel()), need <= 0 ? Long.MAX_VALUE : currentEssence / need);
            if (par <= 0) continue;
            GTRecipeBuilder b = mode() == BloodMagicRecipes.MODE_FALLING_TOWER
                    ? GTAAModdedTypes.BSSA_FALLING_TOWER.recipeBuilder(GTAA.id("bssa/run"))
                    : mode() == BloodMagicRecipes.MODE_ALCHEMIC ? GTAAModdedTypes.BSSA_ALCHEMIC.recipeBuilder(GTAA.id("bssa/run"))
                    : GTAAModdedTypes.BSSA_BLOOD_DEMON.recipeBuilder(GTAA.id("bssa/run"));
            for (int k = 0; k < e.inputs().size(); k++)
                b.inputItems(SizedIngredient.create(e.inputs().get(k), (int) (e.counts().get(k) * par)));
            for (ItemStack o : e.outputs()) {
                long n = o.getCount() * par;
                while (n > 0) {
                    int c = (int) Math.min(o.getMaxStackSize(), n);
                    b.outputItems(o.copyWithCount(c));
                    n -= c;
                }
            }
            b.duration(Math.max(1, (int) Math.ceil(e.duration() * factor)));
            GTRecipe r = b.buildRawRecipe();
            r.parallels = (int) par;
            pendingLP = (int) Math.min(Integer.MAX_VALUE, need * par);
            return r;
        }
        return null;
    }

    @Override
    public boolean beforeWorking(GTRecipe recipe) {
        // only a check here: GTCEu calls beforeWorking BEFORE it takes the inputs, so the LP is paid in
        // BssaLogic.setupRecipe once the inputs are really gone (else a failed start would cost LP)
        if (pendingLP > 0 && BloodMagicRecipes.essence(getOwnerUUID()) < pendingLP) {
            problem = "The soul network no longer holds the LP";
            return false;
        }
        return super.beforeWorking(recipe);
    }

    /** pays the run's LP (GTNL: at the start of the run); false = the network no longer holds it */
    private boolean payLP() {
        boolean ok = pendingLP <= 0 || BloodMagicRecipes.take(getOwnerUUID(), pendingLP);
        pendingLP = 0;
        currentEssence = BloodMagicRecipes.essence(getOwnerUUID());
        return ok;
    }

    @Override
    public void afterWorking() {
        super.afterWorking();
        getRecipeLogic().markLastRecipeDirty();
    }

    @Override
    public void addDisplayText(List<Component> text) {
        super.addDisplayText(text);
        if (!isFormed()) return;
        String[] modes = { "Blood Demon Injection", "GT Falling Tower", "Alchemic Chemistry" };
        text.add(Component.literal("Mode: " + modes[Math.min(2, mode())]).withStyle(ChatFormatting.AQUA));
        text.add(Component.literal(String.format("LP network stored quantity: %,d LP", currentEssence)).withStyle(ChatFormatting.RED));
        text.add(Component.literal(String.format("Max parallel: %,d", maxParallel())).withStyle(ChatFormatting.GRAY));
        if (!BloodMagicRecipes.loaded()) text.add(Component.literal("Blood Magic is not installed").withStyle(ChatFormatting.RED));
        if (!problem.isEmpty()) text.add(Component.literal(problem).withStyle(ChatFormatting.RED));
    }

    public static class BssaLogic extends RecipeLogic {

        public BssaLogic(BloodSoulSacrificialArrayMachine machine) {
            super(machine);
        }

        @Override
        public @NotNull Iterator<GTRecipe> searchRecipe() {
            GTRecipe r = ((BloodSoulSacrificialArrayMachine) machine).build();
            return r == null ? Collections.emptyIterator() : Iterators.singletonIterator(r);
        }

        @Override
        public void setupRecipe(GTRecipe recipe) {
            super.setupRecipe(recipe);
            // the inputs were taken and the run started: now the LP is paid
            if (isWorking() && getLastRecipe() == recipe) ((BloodSoulSacrificialArrayMachine) machine).payLP();
        }
    }
}
