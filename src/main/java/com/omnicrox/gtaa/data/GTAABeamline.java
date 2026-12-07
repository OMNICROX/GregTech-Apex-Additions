package com.omnicrox.gtaa.data;

import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;
import com.omnicrox.gtaa.common.beamline.Mask;
import com.omnicrox.gtaa.common.beamline.Particle;
import com.omnicrox.gtaa.common.data.GTAABlocks;
import com.omnicrox.gtaa.common.data.GTAAItems;
import com.omnicrox.gtaa.common.machine.multiblock.BeamCrafterMachine;
import com.omnicrox.gtaa.common.machine.multiblock.TargetChamberMachine;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import com.omnicrox.gtaa.common.data.GTAARecipeTypes;
import com.omnicrox.gtaa.common.machine.multiblock.SourceChamberMachine;
import net.minecraft.data.recipes.FinishedRecipe;

import java.util.function.Consumer;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;

/**
 * Beamline recipes, ported from GT New Horizons (gtnhlanth {@code BeamlineRecipeLoader}, LGPL-3.0): same particles, rates,
 * energies, focus and voltages. Where the original's input does not exist in this pack the nearest material that does is
 * used, and the comment says which.
 */
public final class GTAABeamline {

    private GTAABeamline() {}

    public static void init(Consumer<FinishedRecipe> provider) {
        // ELECTRON
        source(provider, "electron_tungsten", Particle.ELECTRON, 20, 1000, 0.1f, 98, IV).inputItems(rod, GTMaterials.Tungsten).save(provider);
        // original: long Lanthanum Hexaboride rod; this pack has no LaB6, a long lanthanum rod (or dust) stands in
        withItem(source(provider, "electron_lanthanum", Particle.ELECTRON, 60, 5000, 0.3f, 99, IV), GTMaterials.Lanthanum, rodLong, rod, dust).save(provider);
        // NEUTRON
        // original: Californium dust; not an item here, Americium dust stands in
        withItem(source(provider, "neutron_americium", Particle.NEUTRON, 10, 9000, 999, 95, EV), GTMaterials.Americium, dust).save(provider);
        withItem(source(provider, "neutron_beryllium", Particle.NEUTRON, 10, 100_000, 999, 95, LuV), GTMaterials.Beryllium, rodLong, rod, dust).save(provider);
        // ALPHA: uranium decays; the original leaves Thorium-234 dust, here plain thorium
        source(provider, "alpha_uranium", Particle.ALPHA, 1, 4270, 999, 90, HV)
                .inputItems(dust, GTMaterials.Uranium238).outputItems(dust, GTMaterials.Thorium).save(provider);
        // PROTON
        source(provider, "proton_hydrogen", Particle.PROTON, 40, 1_000_000, 0.3f, 99, ZPM)
                .inputFluids(GTMaterials.Hydrogen.getFluid(1000)).save(provider);
        targetChamber(provider);
        beamCrafter(provider);
        beamCrafterItems(provider);
        collider(provider);
        // OMEGA: the original's "Unstable" material is Extra Utilities' unstable ingot
        var unstable = modItem("extrautilitiesreborn:unstable_ingot");
        if (unstable != Items.AIR) {
            source(provider, "omega_unstable", Particle.OMEGA, 60, 1_700_000, 0.3f, 99, UHV)
                    .inputItems(unstable).chancedOutput(dust, GTMaterials.Ash, 500, 0).save(provider);
            // NewHorizonsCoreMod: the unstable ingot itself, from the weak bosons
            crafter("unstable_ingot", Particle.ZBOSON, 5, Particle.WBOSON, 5, 20, ZPM)
                    .inputItems(ingot, GTMaterials.Iron).inputItems(gem, GTMaterials.Diamond)
                    .outputItems(unstable).save(provider);
        }
    }

    /**
     * TARGET CHAMBER: one mask does {@code maxUses} wafers. As in the original, a better wafer gives twice the chips per
     * tier and needs sqrt(2) times the photons; the chip masks give four chips per target.
     */
    private static void targetChamber(Consumer<FinishedRecipe> provider) {
        for (Mask mask : Mask.VALUES) {
            if (!mask.hasRecipe() || mask.product() == Items.AIR) continue;
            ItemStack focus = new ItemStack(GTAAItems.PHOTOMASKS.get(mask).get());
            if (mask.usesWafers()) {
                for (int tier = mask.firstWafer; tier <= Mask.WAFERS.length; tier++) {
                    if (Mask.wafer(tier) == Items.AIR) continue;
                    int amount = (int) Math.round(mask.baselineAmount * Math.sqrt(1 << (tier - 1)) * mask.maxUses);
                    target(mask, mask.id + "_wafer" + tier, amount, EV)
                            .inputItems(focus)
                            .inputItems(new ItemStack(Mask.wafer(tier), mask.maxUses))
                            .outputItems(new ItemStack(mask.product(), (1 << (tier + 2)) * mask.maxUses))
                            .save(provider);
                }
            } else if (mask.target() != Items.AIR) {
                target(mask, mask.id, mask.baselineAmount * mask.maxUses, LuV)
                        .inputItems(focus)
                        .inputItems(new ItemStack(mask.target(), mask.maxUses))
                        .outputItems(new ItemStack(mask.product(), 4 * mask.maxUses))
                        .save(provider);
            }
        }
    }

    /**
     * BEAM CRAFTER. The original's first recipes; the rest are in {@link #beamCrafterItems}.
     */
    private static void beamCrafter(Consumer<FinishedRecipe> provider) {
        ItemStack unknown = new ItemStack(GTAAItems.UNKNOWN_PARTICLE.get());
        crafter("unknown_particle", Particle.PROTON, 120, Particle.ELECTRON, 720, 20, LuV)
                .inputFluids(GTMaterials.Hydrogen.getFluid(2000))
                .chancedOutput(unknown, 2085, 0)
                .save(provider);
        // the better recipe needs liquid hydrogen, which only exists if a mod gives hydrogen a liquid form
        if (GTMaterials.Hydrogen.getFluid(com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys.LIQUID) != null)
            crafter("unknown_particle_liquid", Particle.PROTON, 500, Particle.MUON, 300, 20, LuV)
                    .inputFluids(GTMaterials.Hydrogen.getFluid(com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys.LIQUID, 1000))
                    .chancedOutput(new ItemStack(GTAAItems.UNKNOWN_PARTICLE.get(), 64), 9900, 0)
                    .save(provider);
        var anomaly = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("gtca", "quantum_anomaly"));
        if (anomaly != null && anomaly != Items.AIR)
            crafter("quantum_anomaly", Particle.NEUTRON, 250, Particle.NEUTRON, 250, 20, UV)
                    .inputItems(unknown)
                    .inputFluids(GTMaterials.Duranium.getFluid(40))
                    .chancedOutput(new ItemStack(anomaly), 100, 0)
                    .save(provider);
    }

    /** LARGE HADRON COLLIDER: information pages, eight particles to a page, as in the original */
    private static void collider(Consumer<FinishedRecipe> provider) {
        Object[][] modules = { { "cms", GTAABlocks.CMS_CASING.get(), com.omnicrox.gtaa.common.beamline.ParticleSet.EM },
                { "atlas", GTAABlocks.ATLAS_CASING.get(), com.omnicrox.gtaa.common.beamline.ParticleSet.WEAK },
                { "alice", GTAABlocks.ALICE_CASING.get(), com.omnicrox.gtaa.common.beamline.ParticleSet.STRONG },
                { "lhcb", GTAABlocks.LHCB_CASING.get(), com.omnicrox.gtaa.common.beamline.ParticleSet.GRAVITY } };
        for (Object[] m : modules) {
            var particles = ((com.omnicrox.gtaa.common.beamline.ParticleSet) m[2]).particles;
            for (int from = 0, page = 1; from < particles.size(); from += 8, page++) {
                GTRecipeBuilder b = GTAARecipeTypes.LARGE_HADRON_COLLIDER.recipeBuilder("gtapexadditions:" + m[0] + "_" + page)
                        .notConsumable(new ItemStack((net.minecraft.world.level.block.Block) m[1]))
                        .circuitMeta(page)
                        .duration(20).EUt(VA[UV]);
                for (Particle p : particles.subList(from, Math.min(from + 8, particles.size())))
                    b.outputItems(GTAAItems.PARTICLES[p.getId()].get());
                b.save(provider);
            }
        }
    }

    /** an item of another mod, AIR when that mod is not installed */
    private static net.minecraft.world.item.Item modItem(String id) {
        var i = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation(id));
        return i == null ? Items.AIR : i;
    }

    /** the first of these fluids that exists, or null */
    private static net.minecraftforge.fluids.FluidStack modFluid(int amount, String... ids) {
        for (String id : ids) {
            var f = net.minecraftforge.registries.ForgeRegistries.FLUIDS.getValue(new net.minecraft.resources.ResourceLocation(id));
            if (f != null && f != net.minecraft.world.level.material.Fluids.EMPTY) return new net.minecraftforge.fluids.FluidStack(f, amount);
        }
        return null;
    }

    private static ItemStack fieldGenerator(int tier) {
        return new ItemStack(modItem("gtceu:" + VN[tier].toLowerCase(java.util.Locale.ROOT) + "_field_generator"));
    }

    /**
     * The rest of the original's Beam Crafter recipes: the same particles and amounts. GT New Horizons' UMV is this
     * pack's UXV. A recipe whose ingredient belongs to a mod that is not installed is left out.
     */
    private static void beamCrafterItems(Consumer<FinishedRecipe> provider) {
        // collider module casings: 4 solenoids + 4 field generators one tier lower + 64 ingots of molten metal
        Object[][] casings = {
                { "cms_casing", GTAABlocks.CMS_CASING.get(), "UV", ZPM, GTMaterials.Americium.getFluid(com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys.PLASMA, 9216),
                        Particle.ELECTRON, 3000, Particle.ELECTRON, 3000, UV },
                { "atlas_casing", GTAABlocks.ATLAS_CASING.get(), "UHV", UV, modFluid(9216, "gtna:advanced_nitinol", "gtca:advanced_nitinol"),
                        Particle.TAU, 900, Particle.TAU, 900, UHV },
                { "alice_casing", GTAABlocks.ALICE_CASING.get(), "UEV", UHV, com.omnicrox.gtaa.common.data.GTAAMaterials.ABYSSAL_ALLOY.getFluid(9216),
                        Particle.MUONNEUTRINO, 450, Particle.MUONNEUTRINO, 450, UEV },
                { "lhcb_casing", GTAABlocks.LHCB_CASING.get(), "UIV", UEV, modFluid(9216, "gtca:quantum_alloy", "gtca:molten_quantum_alloy"),
                        Particle.GLUEBALL, 750, Particle.OMEGA, 750, UIV } };
        for (Object[] c : casings) {
            var fluid = (net.minecraftforge.fluids.FluidStack) c[4];
            ItemStack generators = fieldGenerator((int) c[3]);
            if (fluid == null || generators.isEmpty()) continue;
            generators.setCount(4);
            crafter((String) c[0], (Particle) c[5], (int) c[6], (Particle) c[7], (int) c[8], 20, (int) c[9])
                    .inputItems(new ItemStack(GTAABlocks.MAGNET_SOLENOIDS.get((String) c[2]).get(), 4))
                    .inputItems(generators)
                    .inputFluids(fluid)
                    .outputItems(new ItemStack((net.minecraft.world.level.block.Block) c[1], 4))
                    .save(provider);
        }

        crafter("neptunium_238", Particle.NEUTRON, 250, Particle.NEUTRON, 250, 40, EV)
                .inputItems(dust, GTMaterials.Uranium238)
                .inputFluids(GTMaterials.Deuterium.getFluid(400))
                .chancedOutput(ChemicalHelper.get(dust, com.omnicrox.gtaa.common.data.GTAAMaterials.NEPTUNIUM_238), 500, 0)
                .save(provider);
        // original: Plutonium-238 dust and Thermal Foundation's ender fluid
        var ender = modFluid(1000, "gtca:ender_fluid", "thermal:ender");
        if (ender != null)
            crafter("deep_earth_reactor_fuel", Particle.NEUTRON, 250, Particle.NEUTRON, 250, 40, ZPM)
                    .inputItems(new ItemStack(GTAAItems.UNKNOWN_PARTICLE.get(), 8))
                    .inputItems(dust, GTMaterials.Plutonium239)
                    .inputFluids(ender)
                    .chancedOutput(ChemicalHelper.get(dust, com.omnicrox.gtaa.common.data.GTAAMaterials.DEEP_EARTH_REACTOR_FUEL), 2500, 0)
                    .save(provider);

        Object[][] quarks = {
                { "up", GTMaterials.Helium, Particle.PROTON, 1000, Particle.PION, 1000 },
                { "down", GTMaterials.Neon, Particle.NEUTRON, 1000, Particle.PION, 1000 },
                { "charm", GTMaterials.Argon, Particle.JPSI, 500, Particle.JPSI, 500 },
                { "strange", GTMaterials.Krypton, Particle.ETA, 1000, Particle.LAMBDA, 200 },
                { "bottom", GTMaterials.Xenon, Particle.UPSILON, 200, Particle.UPSILON, 200 },
                { "top", GTMaterials.Radon, Particle.HIGGS, 25, Particle.HIGGS, 25 } };
        for (Object[] q : quarks)
            crafter("quark_catalyst_" + q[0], (Particle) q[2], (int) q[3], (Particle) q[4], (int) q[5], 40, UXV)
                    .inputItems(GTAAItems.QUARK_CATALYST_HOUSING.get())
                    .inputFluids(((Material) q[1]).getFluid(1000))
                    .outputItems(GTAAItems.QUARK_CATALYSTS.get((String) q[0]).get())
                    .save(provider);

        Object[][] units = {
                { "baryon", GTAAItems.STABLE_BARYON_CONTAINMENT_UNIT.get(), GTMaterials.Helium, Particle.PROTON, Particle.NEUTRON, LuV },
                { "lepton", GTAAItems.STABLE_LEPTON_CONTAINMENT_UNIT.get(), GTMaterials.Neon, Particle.ELECTRON, Particle.ELECTRON, ZPM },
                { "meson", GTAAItems.STABLE_MESON_CONTAINMENT_UNIT.get(), GTMaterials.Argon, Particle.ETA, Particle.JPSI, UV },
                // the pack already has a Stable Boson Containment Unit (gtna)
                { "boson", modItem("gtna:stable_boson_containment_unit"), GTMaterials.Krypton, Particle.GRAVITON, Particle.GRAVITON, UHV } };
        for (Object[] u : units) {
            if (u[1] == Items.AIR) continue;
            crafter("containment_unit_" + u[0], (Particle) u[3], 20, (Particle) u[4], 20, 40, (int) u[5])
                    .inputItems(GTAAItems.STABLE_EMPTY_CONTAINMENT_UNIT.get())
                    .inputFluids(((Material) u[2]).getFluid(100))
                    .outputItems((net.minecraft.world.item.Item) u[1])
                    .save(provider);
        }

        if (modItem("gtna:tesseract") != Items.AIR)
            crafter("energised_tesseract", Particle.ELECTRONNEUTRINO, 50, Particle.TAUNEUTRINO, 30, 40, UIV)
                    .inputItems(modItem("gtna:tesseract"))
                    .outputItems(GTAAItems.ENERGISED_TESSERACT.get())
                    .save(provider);

        var fuel = modFluid(1000, "gtapexadditions:plutonium_based_liquid_fuel");
        var excited = modFluid(1000, "gtapexadditions:plutonium_based_liquid_fuel_excited");
        if (fuel != null && excited != null)
            crafter("plutonium_fuel_excited", Particle.ETA, 2, Particle.UPSILON, 2, 40, ZPM)
                    .inputFluids(fuel).outputFluids(excited).save(provider);

        var nanites = modItem("gtna:transcendent_metal_nanites");
        var spacetime = modFluid(16 * 144, "gtna:space_time", "gtapexadditions:space_time");
        if (nanites != Items.AIR && spacetime != null)
            crafter("boundless_cosmic_solder", Particle.GRAVITON, 50, Particle.HIGGS, 5, 40, UXV)
                    .inputItems(new ItemStack(GTAAItems.PSEUDO_STAR.get(), 64))
                    .inputItems(new ItemStack(nanites, 2))
                    .inputFluids(com.omnicrox.gtaa.common.data.GTAAMaterials.INACTIVE_COSMIC_SOLDER.getFluid(160_000))
                    .inputFluids(spacetime)
                    .chancedOutput(new ItemStack(nanites, 2), 8000, 0)
                    .outputFluids(com.omnicrox.gtaa.common.data.GTAAMaterials.BOUNDLESS_COSMIC_SOLDER.getFluid(160_000))
                    .save(provider);
    }

    private static GTRecipeBuilder crafter(String name, Particle a, int amountA, Particle b, int amountB, int ticks, int tier) {
        // the recipe's listed time is its particle count: the machine's progress counts particles, not ticks
        return GTAARecipeTypes.BEAM_CRAFTER.recipeBuilder("gtapexadditions:" + name)
                .addData(BeamCrafterMachine.PARTICLE_A, a.getId())
                .addData(BeamCrafterMachine.PARTICLE_B, b.getId())
                .addData(BeamCrafterMachine.AMOUNT_A, amountA)
                .addData(BeamCrafterMachine.AMOUNT_B, amountB)
                .duration(amountA + amountB).EUt(VA[tier]);
    }

    private static GTRecipeBuilder target(Mask mask, String name, int amount, int tier) {
        return GTAARecipeTypes.TARGET_CHAMBER.recipeBuilder("gtapexadditions:" + name)
                .addData(TargetChamberMachine.PARTICLE, Particle.PHOTON.getId())
                .addData(TargetChamberMachine.AMOUNT, amount)
                .addData(TargetChamberMachine.MIN_ENERGY, mask.minEnergy)
                .addData(TargetChamberMachine.MAX_ENERGY, mask.maxEnergy)
                .addData(TargetChamberMachine.MIN_FOCUS, mask.minFocus)
                .addData(TargetChamberMachine.RECIPE_EUT, (long) VA[tier])
                .duration(1).EUt(VA[tier]);
    }

    private static GTRecipeBuilder source(Consumer<FinishedRecipe> provider, String name, Particle particle, int rate,
                                          float maxEnergy, float energyRatio, float focus, int tier) {
        long eut = VA[tier];
        return GTAARecipeTypes.SOURCE_CHAMBER.recipeBuilder("gtapexadditions:" + name)
                .addData(SourceChamberMachine.PARTICLE, particle.getId())
                .addData(SourceChamberMachine.RATE, rate)
                .addData(SourceChamberMachine.MAX_ENERGY, maxEnergy)
                .addData(SourceChamberMachine.ENERGY_RATIO, energyRatio)
                .addData(SourceChamberMachine.FOCUS, focus)
                .addData(SourceChamberMachine.RECIPE_EUT, eut)
                .duration(20).EUt(eut);
    }

    /** the first of these forms of the material that exists */
    private static GTRecipeBuilder withItem(GTRecipeBuilder b, Material m, TagPrefix... forms) {
        for (TagPrefix p : forms)
            if (!ChemicalHelper.get(p, m).isEmpty()) return b.inputItems(p, m);
        return b.inputItems(dust, m);
    }
}
