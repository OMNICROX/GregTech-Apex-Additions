package com.omnicrox.gtaa.mixin;

import com.gregtechceu.gtceu.common.cover.FluidRegulatorCover;
import net.minecraftforge.fluids.capability.IFluidHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** "Transfer exact" adds what it saved up to this turn's limit; with the high-tier rates that sum no longer fits an int */
@Mixin(value = FluidRegulatorCover.class, remap = false)
public abstract class FluidRegulatorRateMixin {

    @Shadow
    protected int fluidTransferBuffered;

    @Inject(method = "transferExact", at = @At("HEAD"))
    private void gtaa$noOverflow(IFluidHandler source, IFluidHandler destination, int limit, CallbackInfoReturnable<Integer> cir) {
        fluidTransferBuffered = Math.min(fluidTransferBuffered, Integer.MAX_VALUE - Math.max(limit, 0));
    }
}
