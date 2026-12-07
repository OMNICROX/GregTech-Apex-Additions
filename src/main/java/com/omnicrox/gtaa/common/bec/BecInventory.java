package com.omnicrox.gtaa.common.bec;

import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import net.minecraft.world.level.material.Fluid;

/** Something on a BEC network that holds condensate (the Containment Field). */
public interface BecInventory {

    Object2LongOpenHashMap<Fluid> becContents();

    double becCapacity();

    /** takes all of it (whatever goes over capacity decays later) */
    void addCondensate(Fluid condensate, long amount);

    /** returns how much was taken */
    long removeCondensate(Fluid condensate, long amount);
}
