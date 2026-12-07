package com.omnicrox.gtaa.common.beamline;

/**
 * The particles a beamline can carry. Ported from GT New Horizons (gtnhlanth {@code Particle}, GT5-Unofficial, LGPL-3.0):
 * same order, ids, rest masses, source energies and LHC weights, so recipes and probabilities carry over unchanged.
 * Rest mass is in MeV/c^2, the maximum source energy in keV.
 */
public enum Particle {

    // Bosons
    PHOTON(false, 0, 0, 0, "photon", "γ", 0, 1000),
    ZBOSON(false, 1, 91188.00f, 0, "zboson", "Z⁰", 0, 110),
    WBOSON(true, 2, 80369.20f, 0, "wboson", "W⁺", 1, 110),
    HIGGS(false, 3, 125110.00f, 0, "higgs", "H⁰", 0, 15),
    GRAVITON(false, 4, 0, 0, "graviton", "G", 0, 60),
    // Leptons
    ELECTRON(true, 5, 0.511f, 5000, "electron", "e⁻", -1, 800),
    MUON(true, 6, 105.66f, 0, "muon", "μ⁻", -1, 300),
    TAU(true, 7, 1776.89f, 0, "tau", "τ⁻", -1, 100),
    ELECTRONNEUTRINO(false, 8, 0, 0, "electron_neutrino", "ν e", 0, 250),
    MUONNEUTRINO(false, 9, 0, 0, "muon_neutrino", "ν μ", 0, 200),
    TAUNEUTRINO(false, 10, 0, 0, "tau_neutrino", "ν τ", 0, 150),
    // Baryons
    PROTON(true, 11, 938.27f, 1000000, "proton", "p⁺", 1, 600),
    NEUTRON(false, 12, 939.57f, 15000, "neutron", "n⁰", 0, 500),
    LAMBDA(false, 13, 1115.68f, 0, "lambda", "Λ⁰", 0, 80),
    OMEGA(true, 14, 1672.45f, 1700000, "omega", "Ω⁻", -1, 60),
    // Mesons
    ETA(false, 15, 547.86f, 0, "eta", "η", 0, 400),
    JPSI(false, 16, 3096.92f, 0, "jpsi", "J/ψ", 0, 50),
    UPSILON(false, 17, 9460.3f, 0, "upsilon", "Υ", 0, 40),
    // Nuclei
    ALPHA(true, 18, 3727.38f, 8000, "alpha", "α", 2, 0),
    // Appended to keep existing ids stable.
    GLUEBALL(false, 19, 2395.00f, 0, "glueball", "G", 0, 80),
    PION(false, 20, 134.97f, 0, "pion", "π⁰", 0, 80);

    public static final Particle[] VALUES = values();

    private final boolean canAccelerate;
    private final int id;
    private final float restMass;
    private final float maxSourceEnergy;
    private final String name;
    private final String shortName;
    private final float charge;
    private final int lhcWeight;

    Particle(boolean canAccelerate, int id, float restMass, float maxSourceEnergy, String name, String shortName,
             float charge, int lhcWeight) {
        this.canAccelerate = canAccelerate;
        this.id = id;
        this.restMass = restMass;
        this.maxSourceEnergy = maxSourceEnergy;
        this.name = name;
        this.shortName = shortName;
        this.charge = charge;
        this.lhcWeight = lhcWeight;
    }

    public int getId() { return id; }
    /** rest mass in MeV/c^2 */
    public float getMass() { return restMass; }
    /** in multiples of the elementary charge */
    public float getCharge() { return charge; }
    public int getLHCWeight() { return lhcWeight; }
    /** electrically neutral particles cannot be accelerated */
    public boolean canAccelerate() { return canAccelerate; }
    /** in keV */
    public float maxSourceEnergy() { return maxSourceEnergy; }
    public String getName() { return name; }
    public String getShortName() { return shortName; }
    public String translationKey() { return "gtapexadditions.particle." + name; }

    public static Particle byId(int id) {
        if (id < 0 || id >= VALUES.length) throw new IllegalArgumentException("Invalid particle id: " + id);
        return VALUES[id];
    }
}
