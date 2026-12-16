package com.omnicrox.gtaa.mixin;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.omnicrox.gtaa.common.status.MachineTracker;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** tells {@link MachineTracker} when a multiblock controller loads, unloads or changes owner */
@Mixin(value = MetaMachine.class, remap = false)
public abstract class MachineTrackMixin {

    @Inject(method = "onLoad", at = @At("TAIL"), remap = false)
    private void gtaa$load(CallbackInfo ci) {
        MachineTracker.load((MetaMachine) (Object) this);
    }

    @Inject(method = "setOwnerUUID", at = @At("TAIL"), remap = false)
    private void gtaa$owner(java.util.UUID owner, CallbackInfo ci) {
        MachineTracker.ownerChanged((MetaMachine) (Object) this);
    }

    @Inject(method = "onUnload", at = @At("HEAD"), remap = false)
    private void gtaa$unload(CallbackInfo ci) {
        MachineTracker.unload((MetaMachine) (Object) this);
    }
}
