package com.omnicrox.gtaa.common.beamline;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

import static com.gregtechceu.gtceu.api.GTValues.*;

/**
 * Photolithographic masks for the Target Chamber. Ported from GT New Horizons (gtnhlanth {@code MaskList}, LGPL-3.0):
 * the same uses, photon energies (keV), focus and photon amounts. Products are this pack's wafers and chips; masks whose
 * product does not exist here (Quantum and Femto power ICs, Advanced and Living crystal chips) are left out.
 * <p>
 * {@code lens}: the colour of the lens that engraves the mask from its precursor, a special lens name, or null for a mask
 * that is prepared chemically. {@code firstWafer}: the lowest wafer tier the mask accepts (1 silicon, 2 phosphorus,
 * 3 naquadah, 4 neutronium).
 */
public enum Mask {

    BLANK1("blank1", "T1 Blank", 0, "VISIBLE", null, null, 0, 0, 0, 0, 0, null, 0, null, 1),
    BLANK2("blank2", "T2 Blank", 0, "UV", null, null, 0, 0, 0, 0, 0, null, 0, null, 1),
    BLANK3("blank3", "T3 Blank", 0, "X-RAY", null, null, 0, 0, 0, 0, 0, null, 0, null, 1),
    CBLANK("cblank", "Crystal", 0, "X-RAY", null, null, 0, 0, 0, 0, 0, null, 0, null, 1),
    ILC("ilc", "Logic IC", 100, "", BLANK1, "red", VA[MV], 0.5e-3f, 4e-3f, 35, 1, "gtceu:ilc_wafer", 1, null, 1),
    RAM("ram", "Random Access Memory", 200, "", BLANK1, "cyan", VA[MV], 2e-3f, 4e-3f, 40, 2, "gtceu:ram_wafer", 1, null, 2),
    NAND("nand", "NAND", 200, "", BLANK2, "ender_pearl", VA[HV], 7e-3f, 12e-3f, 40, 1, "gtceu:nand_memory_wafer", 1, null, 2),
    NOR("nor", "NOR", 100, "", BLANK2, "ender_eye", VA[HV], 8e-3f, 10e-3f, 40, 1, "gtceu:nor_memory_wafer", 1, null, 3),
    CPU("cpu", "Central Processing Unit", 100, "", BLANK2, "white", VA[MV], 6e-3f, 12e-3f, 45, 2, "gtceu:cpu_wafer", 1, null, 1),
    PRCPU("prcpu", "Prepared Central Processing Unit", 0, "", CPU, null, VA[EV], 0, 0, 0, 0, null, 0, null, 1),
    SOC("soc", "SoC", 150, "", BLANK2, "yellow", VA[EV], 3e-3f, 10e-3f, 45, 2, "gtceu:soc_wafer", 1, null, 3),
    ASOC("asoc", "Advanced SoC", 120, "", BLANK2, "green", VA[EV], 100e-3f, 200e-3f, 50, 2, "gtceu:advanced_soc_wafer", 1, null, 3),
    // GTCEu calls the plain Power IC "MPIC"
    PIC("pic", "Power IC", 100, "", BLANK2, "blue", VA[HV], 5e-3f, 10e-3f, 50, 4, "gtceu:mpic_wafer", 1, null, 2),
    PRPIC("prpic", "Prepared Power IC", 0, "", PIC, null, VA[IV], 0, 0, 0, 0, null, 0, null, 1),
    HPIC("hpic", "High Power IC", 80, "", PRPIC, "blue", VA[IV], 100e-3f, 200e-3f, 50, 6, "gtceu:hpic_wafer", 1, null, 2),
    PRHPIC("prhpic", "Prepared High Power IC", 0, "", HPIC, null, VA[LuV], 0, 0, 0, 0, null, 0, null, 1),
    NCPU("ncpu", "NanoCPU", 60, "", PRCPU, "white", VA[EV], 5e-3f, 10e-3f, 50, 4, "gtceu:nano_cpu_wafer", 1, null, 2),
    PRNCPU("prncpu", "Prepared NanoCPU", 0, "", NCPU, null, VA[EV], 0, 0, 0, 0, null, 0, null, 1),
    QBIT("qbit", "QBit", 50, "", PRNCPU, "white", VA[EV], 3e-3f, 10e-3f, 50, 4, "gtceu:qbit_cpu_wafer", 1, null, 2),
    UHPIC("uhpic", "Ultra High Power IC", 60, "", PRHPIC, "blue", VA[LuV], 190e-3f, 400e-3f, 50, 8, "gtceu:uhpic_wafer", 1, null, 3),
    SSOC("ssoc", "Simple SoC", 150, "", BLANK1, "orange", VA[MV], 2e-3f, 4e-3f, 25, 1, "gtceu:simple_soc_wafer", 1, null, 1),
    ULPIC("ulpic", "Ultra Low Power IC", 200, "", BLANK1, "green", VA[LV], 2e-3f, 4e-3f, 30, 1, "gtceu:ulpic_wafer", 1, null, 1),
    LPIC("lpic", "Low Power IC", 150, "", BLANK1, "yellow", VA[MV], 2e-3f, 4e-3f, 30, 2, "gtceu:lpic_wafer", 1, null, 1),
    NPIC("npic", "Nano Power IC", 70, "", BLANK2, "red", VA[LuV], 1, 4, 50, 4, "gtca:npic_wafer", 1, null, 4),
    PRNPIC("prnpic", "Prepared Nano Power IC", 0, "", NPIC, null, VA[ZPM], 0, 0, 0, 0, null, 0, null, 1),
    PPIC("ppic", "Piko Power IC", 50, "", PRNPIC, "red", VA[ZPM], 1.5f, 10, 50, 6, "gtca:ppic_wafer", 1, null, 4),
    // crystal chips: one target item per use, four products each
    CCPU("ccpu", "Crystal Central Processing Unit", 100, "", CBLANK, "green", 10_000, 1, 3, 50, 6,
            "gtceu:crystal_cpu", 1, "gtceu:engraved_crystal_chip", 1),
    ELC("elc", "Engraved Lapotron Chip", 120, "", CBLANK, "cyan", 10_000, 1, 3, 50, 3,
            "gtceu:engraved_lapotron_crystal_chip", 4, "gtceu:lapotron_crystal", 1),
    CSOC("csoc", "Crystal SoC", 100, "", CBLANK, "blue", 40_000, 2, 7, 50, 8, "gtceu:crystal_soc", 1, "gtceu:crystal_cpu", 1);

    public static final Mask[] VALUES = values();
    /** wafer tiers, lowest first; the index + 1 is the tier used in the formulas */
    public static final String[] WAFERS = { "gtceu:silicon_wafer", "gtceu:phosphorus_wafer", "gtceu:naquadah_wafer", "gtceu:neutronium_wafer" };

    public final String id, englishName, spectrum, lens;
    public final int maxUses, baselineAmount, productCount, firstWafer;
    public final Mask precursor;
    public final long engraverEUt;
    public final float minEnergy, maxEnergy, minFocus;
    private final String product, target;

    Mask(String id, String englishName, int maxUses, String spectrum, Mask precursor, String lens, long engraverEUt,
         float minEnergy, float maxEnergy, float minFocus, int baselineAmount, String product, int productCount,
         String target, int firstWafer) {
        this.id = id; this.englishName = englishName; this.maxUses = maxUses; this.spectrum = spectrum;
        this.precursor = precursor; this.lens = lens; this.engraverEUt = engraverEUt;
        this.minEnergy = minEnergy; this.maxEnergy = maxEnergy; this.minFocus = minFocus;
        this.baselineAmount = baselineAmount; this.product = product; this.productCount = productCount;
        this.target = target; this.firstWafer = firstWafer;
    }

    public String itemId() { return "photomask_" + id; }

    public boolean isBlank() { return precursor == null; }

    /** a mask the Target Chamber can use (not a blank and not a "prepared" in-between) */
    public boolean hasRecipe() { return product != null; }

    public boolean usesWafers() { return product != null && target == null; }

    private static Item item(String id) {
        if (id == null) return Items.AIR;
        Item i = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
        return i == null ? Items.AIR : i;
    }

    /** AIR when the product's mod is not installed */
    public Item product() { return item(product); }

    public Item target() { return item(target); }

    public static Item wafer(int tier) { return item(WAFERS[tier - 1]); }
}
