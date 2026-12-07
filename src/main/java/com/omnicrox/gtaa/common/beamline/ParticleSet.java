package com.omnicrox.gtaa.common.beamline;

import java.util.List;

import static com.omnicrox.gtaa.common.beamline.Particle.*;

/**
 * Which particles each fundamental force's detector passes. Ported from GT New Horizons ({@code LHCModule} and
 * {@code MTEBeamMultiBase.FundamentalForce}, GT5-Unofficial, LGPL-3.0): the lists are the original's.
 */
public enum ParticleSet {

    EM(PHOTON, WBOSON, ELECTRON, MUON, TAU, PROTON, OMEGA),
    WEAK(ZBOSON, WBOSON, HIGGS, ELECTRON, MUON, TAU, ELECTRONNEUTRINO, MUONNEUTRINO, TAUNEUTRINO, PROTON, NEUTRON, LAMBDA,
            OMEGA, ETA, JPSI, UPSILON, PION),
    STRONG(PROTON, NEUTRON, LAMBDA, OMEGA, ETA, JPSI, UPSILON, PION, GLUEBALL),
    GRAVITY(HIGGS, GRAVITON),
    ALL(PHOTON, WBOSON, ELECTRON, MUON, TAU, PROTON, OMEGA, ZBOSON, HIGGS, ELECTRONNEUTRINO, MUONNEUTRINO, TAUNEUTRINO,
            NEUTRON, LAMBDA, ETA, JPSI, UPSILON, GRAVITON, PION, GLUEBALL);

    public static final ParticleSet[] VALUES = values();

    public final List<Particle> particles;
    /** bit n set: the particle with id n is in the set */
    public final int mask;

    ParticleSet(Particle... particles) {
        this.particles = List.of(particles);
        int m = 0;
        for (Particle p : particles) m |= 1 << p.getId();
        this.mask = m;
    }
}
