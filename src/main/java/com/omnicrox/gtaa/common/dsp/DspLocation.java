package com.omnicrox.gtaa.common.dsp;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.Map;

/**
 * Dyson Sphere Program star systems and planets, after Twist Space Technology's DSP_Galaxy / DSP_Planet (GPL-3.0,
 * by Nxer). The coefficients are TST's; the planets are mapped onto the pack's Ad Astra dimensions. Like TST's
 * personal dimensions, any dimension not listed here counts as the Overworld.
 */
public final class DspLocation {

    public enum Galaxy {
        SOLAR_SYSTEM("Solar System", 1.0),
        CENTAURI_B("Proxima Centauri", 2.3);

        public final String displayName;
        public final double stellarCoefficient;

        Galaxy(String displayName, double stellarCoefficient) {
            this.displayName = displayName;
            this.stellarCoefficient = stellarCoefficient;
        }
    }

    public record Planet(String displayName, double planetaryCoefficient, Galaxy galaxy) {}

    public static final Planet OVERWORLD = new Planet("Overworld", 1.0, Galaxy.SOLAR_SYSTEM);
    private static final Map<ResourceLocation, Planet> PLANETS = new HashMap<>();

    private static void put(String id, Planet p) {
        PLANETS.put(new ResourceLocation(id), p);
    }

    private static void planet(String id, String name, double coefficient, Galaxy galaxy) {
        Planet p = new Planet(name, coefficient, galaxy);
        String[] parts = id.split(":");
        put(id, p);
        put(parts[0] + ":" + parts[1] + "_orbit", p);
    }

    static {
        put("minecraft:overworld", OVERWORLD);
        put("ad_astra:earth_orbit", OVERWORLD);
        put("minecraft:the_end", new Planet("The End", 1.07, Galaxy.SOLAR_SYSTEM));
        put("twilightforest:twilight_forest", new Planet("Twilight Forest", 1.0, Galaxy.SOLAR_SYSTEM));
        planet("ad_astra:moon", "Moon", 1.3, Galaxy.SOLAR_SYSTEM);
        planet("ad_astra:mars", "Mars", 1.01, Galaxy.SOLAR_SYSTEM);
        planet("ad_astra:venus", "Venus", 1.6, Galaxy.SOLAR_SYSTEM);
        planet("ad_astra:mercury", "Mercury", 2.3, Galaxy.SOLAR_SYSTEM);
        planet("adastraextra:phobos", "Phobos", 1.01, Galaxy.SOLAR_SYSTEM);
        planet("adastraextra:deimos", "Deimos", 1.01, Galaxy.SOLAR_SYSTEM);
        // gas giants take the coefficient of the moon TST uses for them
        planet("adastraextra:jupiter", "Jupiter", 0.66, Galaxy.SOLAR_SYSTEM);
        planet("adastraextra:metis", "Metis", 0.66, Galaxy.SOLAR_SYSTEM);
        planet("adastraextra:adrastea", "Adrastea", 0.66, Galaxy.SOLAR_SYSTEM);
        planet("adastraextra:amalthea", "Amalthea", 0.66, Galaxy.SOLAR_SYSTEM);
        planet("adastraextra:thebe", "Thebe", 0.66, Galaxy.SOLAR_SYSTEM);
        planet("adastraextra:saturn", "Saturn", 0.56, Galaxy.SOLAR_SYSTEM);
        planet("adastraextra:uranus", "Uranus", 0.44, Galaxy.SOLAR_SYSTEM);
        planet("adastraextra:neptune", "Neptune", 0.35, Galaxy.SOLAR_SYSTEM);
        // Glacio orbits Proxima Centauri: TST's Centauri Bb
        planet("ad_astra:glacio", "Glacio", 2.2, Galaxy.CENTAURI_B);
    }

    private DspLocation() {}

    public static Planet of(ResourceKey<Level> dimension) {
        return PLANETS.getOrDefault(dimension.location(), OVERWORLD);
    }

    public static double coefficient(ResourceKey<Level> dimension) {
        Planet p = of(dimension);
        return p.planetaryCoefficient() * p.galaxy().stellarCoefficient;
    }
}
