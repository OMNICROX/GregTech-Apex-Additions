package com.omnicrox.gtaa.common.bec;

import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.fluids.FluidBuilder;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys;
import com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialIconSet;
import com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags;
import com.omnicrox.gtaa.GTAA;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fml.ModList;
import org.jetbrains.annotations.Nullable;

import static com.gregtechceu.gtceu.api.GTValues.*;

/**
 * The Bose-Einstein Condensate types, ported from GT5-Unofficial ({@code gregtech.api.enums.CondensateType}, TecTech).
 * Each one is made from its source fluid in the Entanglement Apparatus: one unit of source (144 mB of a molten metal,
 * 1000 mB of a fluid) becomes the same amount of entangled condensate. GTNH voltages are mapped to this pack's
 * (GTNH UMV = UXV here, GTNH UXV = OpV here). A type is only registered when its source material's mod is installed;
 * Time, Space and Boundless Cosmic Solder have no source in this pack, so they are left out.
 */
public enum CondensateType {

    NEUTRONIUM("neutronium", "Neutronium", 0xFAFAFA, 144, 800, UHV, "gtceu:neutronium"),
    COSMIC_NEUTRONIUM("cosmicneutronium", "Cosmic Neutronium", 0x323232, 144, 800, UHV, "gtca:cosmic_neutronium", "gtna:cosmic_neutronium"),
    BEDROCKIUM("bedrockium", "Bedrockium", 0x272727, 144, 800, UHV, "gtca:bedrockium", "gtna:bedrockium"),
    CHROMATIC_GLASS("chromaticglass", "Chromatic Glass", 0xDCF4FF, 144, 800, UEV, "gtna:chronomatic_glass"),
    CELESTIAL_TUNGSTEN("celestialtungsten", "Celestial Tungsten", 0x323232, 144, 800, UEV, "gtna:celestial_tungsten", "gtca:celestial_tungsten"),
    INFINITY("infinity", "Infinity", 0xFFFFFF, 144, 800, UIV, "gtna:infinity"),
    HYPOGEN("hypogen", "Hypogen", 0xDC784B, 144, 1600, UXV, "gtna:hypogen"),
    TRANSCENDENT_METAL("transcendentmetal", "Transcendent Metal", 0x323232, 144, 1600, UXV, "gtna:transcendent_metal"),
    DIMENSIONALLY_SHIFTED_SUPERFLUID("dimshiftedsuperfluid", "Dimensionally Shifted Superfluid", 0x0F3E44, 1000, 1600, UIV, "gtna:dimensionally_shifted_superfluid"),
    PHONON_MEDIUM("phononmedium", "Phonon Medium", 0x3C5ADC, 1000, 2400, UIV, "gtna:phonon_medium"),
    QUARK_GLUON_PLASMA("quarkgluonplasma", "Quark Gluon Plasma", 0x8A00FF, 1000, 3200, UIV, "gtna:quark_gluon_plasma"),
    SPACETIME("spacetime", "SpaceTime", 0xFFFFFF, 144, 3200, UXV, "gtna:space_time"),
    TIME("time", "Time", 0x2D8AE6, 144, 3200, UXV),
    SPACE("space", "Space", 0x5A2DE6, 144, 3200, UXV),
    BOUNDLESS_COSMIC_SOLDER("cosmicsolder", "Boundless Cosmic Solder", 0xB4B4FF, 1000, 3200, UXV),
    MHDCSM("mhdcsm", "Magnetohydrodynamically Constrained Star Matter", 0xFFFFFF, 144, 4800, OpV,
            "gtna:magnetohydrodynamically_constrained_star_matter"),
    MAGMATTER("magmatter", "MagMatter", 0xAAAAAA, 144, 4800, OpV, "gtna:magmatter"),
    UNIVERSIUM("universium", "Universium", 0x26208E, 144, 4800, OpV, "gtna:universium"),
    ETERNITY("eternity", "Eternity", 0xFF00FF, 144, 4800, OpV, "gtna:eternity");

    public static final CondensateType[] VALUES = values();

    public final String id;
    public final String displayName;
    public final int color;
    /** source mB that becomes this much condensate in one Entanglement Apparatus operation */
    public final int unit;
    public final int duration;
    public final int voltageTier;
    private final String[] sources;
    @Nullable
    private Material entangled;

    CondensateType(String id, String displayName, int color, int unit, int duration, int voltageTier, String... sources) {
        this.id = id;
        this.displayName = displayName;
        this.color = color;
        this.unit = unit;
        this.duration = duration;
        this.voltageTier = voltageTier;
        this.sources = sources;
    }

    /** the source material's mod is installed (decided at material registration) */
    public boolean sourceModLoaded() {
        for (String s : sources) {
            String ns = s.substring(0, s.indexOf(':'));
            if (ns.equals("gtceu") || ModList.get().isLoaded(ns)) return true;
        }
        return false;
    }

    /** the source material, looked up when recipes load */
    @Nullable
    public Material sourceMaterial() {
        for (String s : sources) {
            Material m = GTCEuAPI.materialManager.getMaterial(s);
            if (m != null && !m.isNull() && m.hasFluid()) return m;
        }
        return null;
    }

    /** the source fluid: molten form first (metals), else the material's main fluid */
    @Nullable
    public Fluid sourceFluid() {
        Material m = sourceMaterial();
        if (m == null) return null;
        Fluid molten = m.getFluid(FluidStorageKeys.MOLTEN);
        if (molten != null) return molten;
        return m.getFluid();
    }

    @Nullable
    public Material entangledMaterial() {
        return entangled;
    }

    @Nullable
    public Fluid entangledFluid() {
        return entangled == null ? null : entangled.getFluid();
    }

    public static void registerMaterials() {
        for (CondensateType t : VALUES) {
            if (t.sources.length == 0 || !t.sourceModLoaded()) continue;
            t.entangled = new Material.Builder(GTAA.id("entangled_" + t.id)).langValue("Entangled " + t.displayName)
                    .gas(new FluidBuilder().temperature(1)).color(t.color).iconSet(MaterialIconSet.FLUID)
                    .flags(MaterialFlags.DISABLE_DECOMPOSITION).buildAndRegister();
        }
    }

    @Nullable
    public static CondensateType byEntangled(Fluid fluid) {
        for (CondensateType t : VALUES) if (t.entangled != null && t.entangled.getFluid() == fluid) return t;
        return null;
    }

    @Nullable
    public static CondensateType bySource(Fluid fluid) {
        for (CondensateType t : VALUES) if (t.entangled != null && t.sourceFluid() == fluid) return t;
        return null;
    }
}
