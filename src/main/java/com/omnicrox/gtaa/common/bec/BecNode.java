package com.omnicrox.gtaa.common.bec;

import com.omnicrox.gtaa.common.machine.part.bec.BecHatchPartMachine;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;

import java.util.List;

/** A Bose-Einstein Condensate multiblock on a network (GT5U's NotableBECFactoryElement). */
public interface BecNode {

    Level becLevel();

    boolean isBecFormed();

    /** the BEC Hatches routing goes out of (all of them; the Maxwell Gate: only its input hatch, and only while running) */
    List<BecHatchPartMachine> routingSeeds();

    /** false: the node blocks the network (a Maxwell Gate that is not running) */
    default boolean isRoutingNode() {
        return true;
    }

    /** false: this condensate is not let through (a Maxwell Gate filter) */
    default boolean allowsCondensate(Fluid condensate) {
        return true;
    }
}
