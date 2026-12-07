package com.omnicrox.gtaa.common.bottledchaos;

/**
 * What one packaged machine can do for one source recipe, before the stacking speed of the module is applied.
 * After Twist Space Technology's {@code BottledChaosMachineParameters.Profile} (GPL-3.0; Nxer and contributors).
 *
 * @param parallel             recipes run side by side
 * @param euMultiplier         multiplies the recipe's EU/t
 * @param timeMultiplier       multiplies the recipe's duration
 * @param overclockDivisor     duration divisor per overclock: 2 normal, 4 perfect
 * @param maximumRecipeTier    highest recipe voltage tier it may run, -1 = whatever the host can
 * @param heat                 blast temperature it reaches (0 = none)
 * @param glassTier            lowest glass tier in the structure, -1 = no glass
 * @param maximumOverclocks    -1 = unlimited
 * @param heatDiscount         coil machines: the EU/t multiplier per 900 K above the recipe (0.95), else 1
 * @param heatPerfectOverclock coil machines: every 1800 K above the recipe turns one overclock into a perfect one
 */
public record MachineProfile(long parallel, double euMultiplier, double timeMultiplier, double overclockDivisor,
                             int maximumRecipeTier, long heat, int glassTier, int maximumOverclocks, double heatDiscount,
                             boolean heatPerfectOverclock) {

    public static Builder builder() { return new Builder(); }

    public static final class Builder {
        long parallel = 1;
        double eu = 1, time = 1, divisor = 2, heatDiscount = 1;
        int maxTier = -1, glass = -1, maxOverclocks = -1;
        long heat;
        boolean heatPerfect;

        public Builder set(long parallel, double eu, double time) {
            this.parallel = Math.max(1, parallel);
            this.eu = eu;
            this.time = time;
            return this;
        }
        public Builder parallel(long v) { parallel = Math.max(1, v); return this; }
        public Builder eu(double v) { eu = v; return this; }
        public Builder time(double v) { time = v; return this; }
        public Builder perfect() { divisor = 4; return this; }
        public Builder maxTier(int v) { maxTier = v; return this; }
        public Builder heat(long v) { heat = v; return this; }
        public Builder glass(int v) { glass = v; return this; }
        public Builder maxOverclocks(int v) { maxOverclocks = v; return this; }
        public Builder coilHeatRules() { heatDiscount = 0.95; heatPerfect = true; return this; }

        public MachineProfile build() {
            return new MachineProfile(parallel, eu, time, divisor, maxTier, heat, glass, maxOverclocks, heatDiscount, heatPerfect);
        }
    }
}
