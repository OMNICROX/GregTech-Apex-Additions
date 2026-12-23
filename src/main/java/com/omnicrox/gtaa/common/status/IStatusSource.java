package com.omnicrox.gtaa.common.status;

import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/**
 * A multiblock that works from its own tick instead of GTCEu's recipe logic (generators, boilers, the antimatter
 * forge): its recipe logic sits "idle" while it runs, so it says what it is really doing here. The status strip, the
 * Configurator overview, the Overview Screen and the alerts all read this first. The tracker asks every second.
 */
public interface IStatusSource {

    /** what the machine is doing now, or null to fall back to its recipe logic */
    @Nullable
    Report statusReport();

    /**
     * @param eut EU per tick it takes (positive) or makes (negative), 0 when it doesn't deal in EU
     */
    record Report(MachineState state, Component reason, long eut) {

        public static Report running(String what, long eut) {
            return new Report(MachineState.RUNNING, Component.literal(what), eut);
        }

        public static Report generating(long euPerTick) {
            return new Report(MachineState.RUNNING,
                    Component.literal("Generating " + com.omnicrox.apexlib.util.ApexFormat.num(euPerTick) + " EU/t"), -euPerTick);
        }

        /** stopped by something the player has to fix (shown red, alerts go out) */
        public static Report stopped(String why) {
            return new Report(MachineState.STOPPED, Component.literal(why), 0);
        }

        public static Report waiting(String why) {
            return new Report(MachineState.WAITING, Component.literal(why), 0);
        }

        public static Report off() {
            return new Report(MachineState.OFF, Component.literal("Switched off"), 0);
        }
    }
}
