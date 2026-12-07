package com.omnicrox.gtaa.common.machine.multiblock.bottledchaos;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;

/**
 * Recipe Chain Validation Prototype: the small Bottled Chaos of Twist Space Technology (BottledChaosPrototypeStructure,
 * GPL-3.0). Recipes up to UV, no core blocks, 3 groups (4 / 5 with a ZPM / UV Parallel Hatch), energy hatches up to
 * 64A and no lasers, one capacity segment of 48 Capacity Blocks I or II. Everything else (modules, packaging,
 * credentials) works as on the full machine.
 * Different here: the original converts a Bottled Chaos controller with a protocol item and stacks up to four
 * capacity segments; this one is its own controller with one segment. Its blocks are the original's (the germanium
 * frame, the compact fusion coil and TST's casings, all ported).
 */
public class BottledChaosPrototypeMachine extends BottledChaosMachine {

    public BottledChaosPrototypeMachine(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
    }

    @Override
    public boolean isPrototype() {
        return true;
    }
}
