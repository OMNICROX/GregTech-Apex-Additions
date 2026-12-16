package com.omnicrox.gtaa.mixin;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.omnicrox.gtaa.common.status.MachineTracker;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** tells {@link MachineTracker} when a structure forms or breaks */
@Mixin(value = MultiblockControllerMachine.class, remap = false)
public abstract class StructureTrackMixin {

    @Inject(method = "onStructureFormed", at = @At("TAIL"), remap = false)
    private void gtaa$formed(CallbackInfo ci) {
        MachineTracker.changed((MetaMachine) (Object) this);
    }

    @Inject(method = "onStructureInvalid", at = @At("TAIL"), remap = false)
    private void gtaa$broken(CallbackInfo ci) {
        MachineTracker.changed((MetaMachine) (Object) this);
    }
}
