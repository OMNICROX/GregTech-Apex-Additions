package com.omnicrox.gtaa.common.data;

import com.omnicrox.gtaa.GTAA;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** The mod's own sounds. */
public final class GTAASounds {

    private GTAASounds() {}

    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, GTAA.MOD_ID);

    /** the Large Hadron Collider taking a beam into its ring (GT New Horizons' LHCSpinUp, GT5-Unofficial) */
    public static final RegistryObject<SoundEvent> LHC_SPIN_UP = SOUNDS.register("lhc_spin_up",
            () -> SoundEvent.createVariableRangeEvent(GTAA.id("lhc_spin_up")));

    public static void register(IEventBus bus) {
        SOUNDS.register(bus);
    }
}
