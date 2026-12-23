package com.omnicrox.gtaa.mixin;

import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.omnicrox.gtaa.common.status.MachineState;
import com.omnicrox.gtaa.common.status.MachineStatus;
import com.omnicrox.gtaa.common.status.MachineTracker;
import com.omnicrox.gtaa.common.status.RecipeLock;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * Feeds {@link MachineTracker} (status changes, waiting reasons, finished recipes) and adds the recipe lock to every
 * GTCEu RecipeLogic: a locked logic returns only its recipe from searchRecipe, and the lock is saved with the machine.
 */
@Mixin(value = RecipeLogic.class, remap = false)
public abstract class RecipeLogicTrackMixin implements RecipeLock.Holder {

    @Shadow
    private RecipeLogic.Status status;
    @Shadow
    protected GTRecipe lastRecipe;
    @Shadow
    protected GTRecipe lastOriginRecipe;
    @Shadow
    @Final
    public IRecipeLogicMachine machine;

    @Shadow
    @Nullable
    private Component waitingReason;

    @Shadow
    protected boolean suspendAfterFinish;

    @Shadow
    public abstract void setStatus(RecipeLogic.Status status);

    /**
     * GTCEu lets a switched-off machine finish the run it paid for (suspendAfterFinish), then stops. When that run is gone
     * before it finished (structure broken, run interrupted or voided), the logic is IDLE with the flag still set and its
     * next search started a NEW run, taking inputs while switched off. No run is left to finish, so it stops now.
     */
    @Inject(method = "setupRecipe", at = @At("HEAD"), cancellable = true, remap = false)
    private void gtaa$offStartsNothing(GTRecipe recipe, CallbackInfo ci) {
        // a suspended logic sets nothing up (checkMatchedRecipeAvailable goes on trying the other matches of a search)
        if (status == RecipeLogic.Status.SUSPEND) {
            ci.cancel();
            return;
        }
        if (!suspendAfterFinish) return;
        setStatus(RecipeLogic.Status.SUSPEND);
        ci.cancel();
    }

    /** GTCEu switched it off because it ran out of power (saved, so the screens still say so after a reload) */
    @Unique
    private boolean gtaa$powerFailed;

    @Override
    public boolean gtaa$powerFailed() {
        return gtaa$powerFailed;
    }

    @Unique
    private ResourceLocation gtaa$lock;
    @Unique
    private GTRecipe gtaa$lockedRecipe;
    @Unique
    private ResourceLocation gtaa$lastRun;

    @Override
    public @Nullable ResourceLocation gtaa$lastRun() {
        if (lastOriginRecipe != null && lastOriginRecipe.id != null) return lastOriginRecipe.id;
        return gtaa$lastRun;
    }

    @Override
    public @Nullable ResourceLocation gtaa$lock() {
        return gtaa$lock;
    }

    @Override
    public void gtaa$setLock(@Nullable ResourceLocation id) {
        gtaa$lock = id;
    }

    @Override
    public @Nullable GTRecipe gtaa$lockedRecipe() {
        return gtaa$lockedRecipe;
    }

    @Override
    public void gtaa$setLockedRecipe(@Nullable GTRecipe recipe) {
        gtaa$lockedRecipe = recipe;
    }

    @Inject(method = "setStatus", at = @At("HEAD"), remap = false)
    private void gtaa$status(RecipeLogic.Status to, CallbackInfo ci) {
        if (status != to) {
            // GTCEu's power-fail stop: WAITING for EU, then SUSPEND (same rule as MachineTracker, but saved)
            if (to == RecipeLogic.Status.SUSPEND) {
                if (status == RecipeLogic.Status.WAITING &&
                        MachineStatus.classify(waitingReason, MachineState.WAITING) == MachineState.NO_POWER)
                    gtaa$powerFailed = true;
            } else gtaa$powerFailed = false;
        }
        if (status != to && !machine.self().isRemote()) MachineTracker.status((RecipeLogic) (Object) this, status, to);
    }

    @Inject(method = "setWaiting", at = @At("TAIL"), remap = false)
    private void gtaa$waiting(@Nullable Component reason, CallbackInfo ci) {
        if (!machine.self().isRemote()) MachineTracker.waiting((RecipeLogic) (Object) this, reason);
    }

    @Shadow
    protected int duration;

    /**
     * GTCEu's handleRecipeWorking calls interruptRecipe() when onWorking() says no (progress and duration go to 0, status
     * IDLE), and serverTick then sees progress >= duration in the same tick and ran onRecipeFinish: the interrupted run's
     * outputs were handed out at once. A run that was interrupted is lost (GT5U stopMachine); it pays nothing.
     */
    @Inject(method = "onRecipeFinish", at = @At("HEAD"), cancellable = true, remap = false)
    private void gtaa$interruptedPaysNothing(CallbackInfo ci) {
        if (lastRecipe != null && duration <= 0 && status != RecipeLogic.Status.WORKING) ci.cancel();
    }

    @Inject(method = "onRecipeFinish", at = @At("HEAD"), remap = false)
    private void gtaa$finish(CallbackInfo ci) {
        GTRecipe r = lastOriginRecipe != null ? lastOriginRecipe : lastRecipe;
        if (r != null && r.id != null) gtaa$lastRun = r.id;
        if (!machine.self().isRemote()) MachineTracker.finished((RecipeLogic) (Object) this, lastRecipe);
    }

    @Inject(method = "searchRecipe", at = @At("HEAD"), cancellable = true, remap = false)
    private void gtaa$locked(CallbackInfoReturnable<Iterator<GTRecipe>> cir) {
        if (gtaa$lock == null) return;
        if (gtaa$lockedRecipe == null) {
            gtaa$lockedRecipe = RecipeLock.find(machine.self().getLevel(), gtaa$lock, machine);
            if (gtaa$lockedRecipe == null) return; // recipe gone (datapack change): search normally, keep the lock
        }
        if (gtaa$lockedRecipe.recipeType != machine.getRecipeType()) {
            cir.setReturnValue(Collections.emptyIterator()); // locked recipe belongs to another mode
            return;
        }
        cir.setReturnValue(List.of(gtaa$lockedRecipe).iterator());
    }

    @Inject(method = "saveCustomPersistedData", at = @At("TAIL"), remap = false)
    private void gtaa$save(CompoundTag tag, boolean forDrop, CallbackInfo ci) {
        if (gtaa$lock != null) tag.putString("gtaa_lock", gtaa$lock.toString());
        if (gtaa$powerFailed) tag.putBoolean("gtaa_powerfail", true);
    }

    @Inject(method = "loadCustomPersistedData", at = @At("TAIL"), remap = false)
    private void gtaa$load(CompoundTag tag, CallbackInfo ci) {
        gtaa$lock = tag.contains("gtaa_lock") ? ResourceLocation.tryParse(tag.getString("gtaa_lock")) : null;
        gtaa$lockedRecipe = null;
        gtaa$powerFailed = tag.getBoolean("gtaa_powerfail");
    }
}
