package com.omnicrox.gtaa.common.block;

import net.minecraft.world.level.block.RotatedPillarBlock;

/**
 * Beam Pipe: a beam travels along its axis, hatch to hatch, in a straight line. GT New Horizons' {@code MTEBeamlinePipe}
 * (gtnhlanth, LGPL-3.0) as a plain axis block: the Beam Output Hatch walks the line itself, so the pipe needs no logic.
 */
public class BeamlinePipeBlock extends RotatedPillarBlock {

    public BeamlinePipeBlock(Properties properties) {
        super(properties);
    }
}
