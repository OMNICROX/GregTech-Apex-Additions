package com.omnicrox.gtaa.mixin;

import com.gregtechceu.gtceu.common.cover.ConveyorCover;
import com.omnicrox.gtaa.common.cover.CoverRates;
import it.unimi.dsi.fastutil.ints.Int2IntFunction;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** config covers.highTierSpeeds: conveyors and robot arms above LuV go on getting 4x faster per tier ({@link CoverRates}) */
@Mixin(value = ConveyorCover.class, remap = false)
public abstract class ConveyorRateMixin {

    @Mutable
    @Shadow
    @Final
    public static Int2IntFunction CONVEYOR_SCALING;

    @Shadow
    @Final
    public int maxItemTransferRate;
    @Shadow
    protected int transferRate;

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void gtaa$highTiers(CallbackInfo ci) {
        Int2IntFunction gtceu = CONVEYOR_SCALING;
        CONVEYOR_SCALING = tier -> CoverRates.above(tier, gtceu.applyAsInt(tier));
    }

    @Inject(method = "update", at = @At("HEAD"))
    private void gtaa$keepLimit(CallbackInfo ci) {
        // saved with a higher limit than there is now (config switched off)
        if (transferRate > maxItemTransferRate) transferRate = maxItemTransferRate;
    }
}
