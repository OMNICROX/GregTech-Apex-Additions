package com.omnicrox.gtaa.mixin;

import com.gregtechceu.gtceu.api.capability.ICoverable;
import com.gregtechceu.gtceu.api.cover.CoverBehavior;
import com.gregtechceu.gtceu.api.cover.CoverDefinition;
import com.gregtechceu.gtceu.api.machine.ConditionalSubscriptionHandler;
import com.gregtechceu.gtceu.common.cover.PumpCover;
import com.omnicrox.gtaa.common.cover.CoverRates;
import it.unimi.dsi.fastutil.ints.Int2IntFunction;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * config covers.highTierSpeeds: pumps and fluid regulators above LuV go on getting 4x faster per tier ({@link CoverRates}).
 * GTCEu counts what is left of a second in an int, which UXV and OpV overflow, so those get their share every 5 ticks.
 */
@Mixin(value = PumpCover.class, remap = false)
public abstract class PumpRateMixin extends CoverBehavior {

    @Mutable
    @Shadow
    @Final
    public static Int2IntFunction PUMP_SCALING;

    @Shadow
    @Final
    public int maxFluidTransferRate;
    @Shadow
    protected int transferRate;
    @Shadow
    @Final
    protected ConditionalSubscriptionHandler subscriptionHandler;

    private PumpRateMixin(CoverDefinition definition, ICoverable coverHolder, Direction attachedSide) {
        super(definition, coverHolder, attachedSide);
    }

    @Shadow
    private int doTransferFluids(int platformTransferLimit) {
        throw new AssertionError();
    }

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void gtaa$highTiers(CallbackInfo ci) {
        Int2IntFunction gtceu = PUMP_SCALING;
        PUMP_SCALING = tier -> CoverRates.above(tier, gtceu.applyAsInt(tier));
    }

    @Inject(method = "update", at = @At("HEAD"), cancellable = true)
    private void gtaa$fastPump(CallbackInfo ci) {
        // saved with a higher limit than there is now (config switched off)
        if (transferRate > maxFluidTransferRate) transferRate = maxFluidTransferRate;
        if (transferRate <= Integer.MAX_VALUE / 20) return;
        ci.cancel();
        if (coverHolder.getOffsetTimer() % 5 != 0) return;
        long left = transferRate * 5L;
        while (left > 0) {
            int moved = doTransferFluids((int) Math.min(left, Integer.MAX_VALUE));
            if (moved <= 0) break;
            left -= moved;
        }
        subscriptionHandler.updateSubscription();
    }
}
