package com.omnicrox.gtaa.common.beamline;

import net.minecraft.nbt.CompoundTag;

/**
 * What travels down a beamline each second: a particle, its energy (keV), how many (rate) and how tight the beam is
 * (focus, 0-100). Ported from GT New Horizons (gtnhlanth {@code BeamInformation} and {@code BeamLinePacket}, LGPL-3.0);
 * the NBT keys are the originals.
 */
public record BeamInformation(float energy, int rate, Particle particle, float focus) {

    public static final BeamInformation NONE = new BeamInformation(0, 0, Particle.PHOTON, 0);

    public boolean isEmpty() { return rate <= 0; }

    public CompoundTag toNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putFloat("energy", energy);
        tag.putInt("rate", rate);
        tag.putInt("particleId", particle.getId());
        tag.putFloat("focus", focus);
        return tag;
    }

    public static BeamInformation fromNBT(CompoundTag tag) {
        int id = tag.getInt("particleId");
        if (id < 0 || id >= Particle.VALUES.length) return NONE;
        return new BeamInformation(tag.getFloat("energy"), tag.getInt("rate"), Particle.VALUES[id], tag.getFloat("focus"));
    }

    @Override
    public String toString() {
        return "Energy=" + energy + ",Rate=" + rate + ",Particle=" + particle + "(" + particle.getId() + "),Focus=" + focus;
    }
}
