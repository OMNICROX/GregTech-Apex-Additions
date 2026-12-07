package com.omnicrox.gtaa.common.data;

import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;
import com.gregtechceu.gtceu.api.fluids.FluidBuilder;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKey;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys;
import com.omnicrox.gtaa.GTAA;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Gives every GTAA fluid its own animated texture instead of GregTech's tinted default. The textures are made by
 * tools/fluid_textures.py, which also writes the list of the fluids it made (assets/gtapexadditions/fluid_textures.txt);
 * any GTAA fluid on that list is switched to its custom texture here, before GregTech registers the fluids.
 * GTAA_FLUIDDUMP=1 writes every GTAA fluid (name, colour, kind) to run/gtaa_fluids.tsv for the script.
 */
public final class GTAAFluidTextures {

    private GTAAFluidTextures() {}

    private static final FluidStorageKey[] KEYS = {FluidStorageKeys.LIQUID, FluidStorageKeys.GAS, FluidStorageKeys.MOLTEN, FluidStorageKeys.PLASMA};

    public static void apply() {
        Set<String> made = made();
        List<String> dump = System.getenv("GTAA_FLUIDDUMP") != null ? new ArrayList<>() : null;
        int n = 0;
        for (Material m : GTCEuAPI.materialManager.getRegisteredMaterials()) {
            if (!GTAA.MOD_ID.equals(m.getModid()) || !m.hasProperty(PropertyKey.FLUID)) continue;
            var storage = m.getProperty(PropertyKey.FLUID).getStorage();
            for (FluidStorageKey key : KEYS) {
                FluidBuilder b;
                try {
                    b = storage.getQueuedBuilder(key);
                } catch (Throwable t) {
                    continue;
                }
                if (b == null) continue;
                String name = key.getRegistryNameFor(m);
                if (dump != null) dump.add(name + "\t" + String.format("%06X", m.getMaterialRGB() & 0xFFFFFF) + "\t" + key);
                if (made.contains(name) && !hasCustomStill(b)) {
                    b.customStill();
                    n++;
                }
            }
        }
        if (n > 0) GTAA.LOGGER.info("[GTAA] {} fluids use their own animated texture", n);
        if (dump != null) {
            try {
                Files.write(Path.of("gtaa_fluids.tsv"), dump, StandardCharsets.UTF_8);
                GTAA.LOGGER.info("[fluiddump] {} fluids", dump.size());
            } catch (Exception e) {
                GTAA.LOGGER.warn("[fluiddump] failed", e);
            }
        }
    }

    private static boolean hasCustomStill(FluidBuilder b) {
        try {
            var f = FluidBuilder.class.getDeclaredField("hasCustomStill");
            f.setAccessible(true);
            return f.getBoolean(b);
        } catch (Throwable t) {
            return true; // can't tell: leave it as it is
        }
    }

    private static Set<String> made() {
        Set<String> s = new HashSet<>();
        try (InputStream in = GTAAFluidTextures.class.getResourceAsStream("/assets/gtapexadditions/fluid_textures.txt")) {
            if (in == null) return s;
            new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8)).lines()
                    .map(String::trim).filter(l -> !l.isEmpty()).forEach(s::add);
        } catch (Exception e) {
            GTAA.LOGGER.warn("[GTAA] could not read the fluid texture list", e);
        }
        return s;
    }
}
