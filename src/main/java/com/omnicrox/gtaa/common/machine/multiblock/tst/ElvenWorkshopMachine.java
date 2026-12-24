package com.omnicrox.gtaa.common.machine.multiblock.tst;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.omnicrox.gtaa.common.machine.multiblock.gtnl.AlfheimTeleportationArrayMachine;

/**
 * Twist Space Technology's Elven Workshop (GTCM_ElvenWorkshop, by The__Flames): Botania's runes and mana infusions, one
 * recipe at a time with perfect overclocks. Mana comes in and is stored as in the Alfheim Teleportation Array, without that
 * machine's portal (no upkeep, no bread). Twist took liquid mana as an ordinary recipe fluid; here Mana Hatches count too.
 */
public class ElvenWorkshopMachine extends AlfheimTeleportationArrayMachine {

    /** enough for 20 Terrasteel */
    private static final long CAPACITY = 10_000_000L;

    public ElvenWorkshopMachine(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
    }

    @Override
    protected long capacity() {
        return CAPACITY;
    }

    @Override
    protected boolean hasPortal() {
        return false;
    }

    @Override
    protected int maxRuns() {
        return 1;
    }
}
