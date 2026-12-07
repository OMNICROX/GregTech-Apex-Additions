package com.omnicrox.gtaa.data;

import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;
import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.common.bec.CondensateType;
import com.omnicrox.gtaa.common.bec.NaniteTier;
import com.omnicrox.gtaa.common.data.GTAABecMachines;
import com.omnicrox.gtaa.common.data.GTAABlocks;
import com.omnicrox.gtaa.common.data.GTAAItems;
import com.omnicrox.gtaa.common.data.GTAARecipeTypes;
import com.omnicrox.gtaa.common.machine.multiblock.bec.TeleportationNodeMachine;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;

import java.util.function.Consumer;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.ASSEMBLER_RECIPES;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.ASSEMBLY_LINE_RECIPES;

/**
 * Bose-Einstein Condensate recipes. GT5-Unofficial's tiers are kept (casings and hatches at UIV, controllers at GTNH's
 * UMV = UXV here); GTNH-only materials (Tairitsu, Churitsu, Shijima, Proto-Halkonite, MetaMaterials) are replaced by
 * this pack's late-game materials, picked at load time from GTNA / GTCA when they are installed.
 */
public final class GTAABecRecipes {

    private GTAABecRecipes() {}

    private static ResourceLocation id(String path) {
        return GTAA.id("bec/" + path);
    }

    /** the first of these materials that exists (GTNA / GTCA ids, then GTCEu) */
    static Material mat(String... ids) {
        for (String s : ids) {
            Material m = GTCEuAPI.materialManager.getMaterial(s);
            if (m != null && !m.isNull()) return m;
        }
        return GTMaterials.Neutronium;
    }

    /** prefix item of the first material that has it, else the fallback stack */
    static ItemStack part(TagPrefix prefix, int count, ItemStack fallback, String... materials) {
        for (String s : materials) {
            Material m = GTCEuAPI.materialManager.getMaterial(s);
            if (m == null || m.isNull()) continue;
            ItemStack st = ChemicalHelper.get(prefix, m, count);
            if (!st.isEmpty()) return st;
        }
        return fallback;
    }

    private static final String[] FALLBACK = { "gtceu:neutronium", "gtceu:tritanium", "gtceu:naquadah_alloy", "gtceu:tungsten_steel", "gtceu:iron" };

    /** the part from the first material (of these, then GTCEu's late metals) that has it: never empty */
    static ItemStack p(TagPrefix prefix, int count, String... materials) {
        for (String[] list : new String[][] { materials, FALLBACK })
            for (String s : list) {
                Material m = GTCEuAPI.materialManager.getMaterial(s);
                if (m == null || m.isNull()) continue;
                ItemStack st = ChemicalHelper.get(prefix, m, count);
                if (!st.isEmpty()) return st;
            }
        return new ItemStack(Items.IRON_INGOT, count);
    }

    private static final String[] INF = { "gtna:infinity" };
    private static final String[] CN = { "gtca:cosmic_neutronium", "gtna:cosmic_neutronium" };
    private static final String[] TM = { "gtna:transcendent_metal", "gtceu:tritanium" };
    private static final String[] NT = { "gtceu:neutronium" };

    static FluidStack fluid(int amount, Material fallback, String... materials) {
        for (String s : materials) {
            Material m = GTCEuAPI.materialManager.getMaterial(s);
            if (m != null && !m.isNull() && m.hasFluid()) return m.getFluid(amount);
        }
        return fallback.getFluid(amount);
    }

    static ItemStack modItem(String id, int count, ItemStack fallback) {
        var item = BuiltInRegistries.ITEM.get(new ResourceLocation(id));
        return item == Items.AIR ? fallback : new ItemStack(item, count);
    }

    private static FluidStack condensate(CondensateType t, int amount) {
        Fluid f = t.entangledFluid();
        return f == null ? FluidStack.EMPTY : new FluidStack(f, amount);
    }

    private static int[] nanites(int... recipeTiers) {
        int[] out = new int[recipeTiers.length];
        for (int i = 0; i < out.length; i++) out[i] = NaniteTier.RECIPE_TIER[recipeTiers[i] - 1].ordinal();
        return out;
    }

    // materials used throughout (GT5U names in comments)
    private static Material infinity() { return mat("gtna:infinity"); }
    private static Material cosmicNeutronium() { return mat("gtca:cosmic_neutronium", "gtna:cosmic_neutronium"); }
    private static Material transcendent() { return mat("gtna:transcendent_metal", "gtceu:tritanium"); }

    public static void init(Consumer<FinishedRecipe> provider) {
        entangling(provider);
        bootstrapCasings(provider);
        bulkCasings(provider);
        hatchesAndConduits(provider);
        controllers(provider);
        nanites(provider);
    }

    // ---------------- Entanglement Apparatus: one unit of source -> one unit of condensate ----------------

    private static void entangling(Consumer<FinishedRecipe> provider) {
        for (CondensateType t : CondensateType.VALUES) {
            Fluid source = t.sourceFluid();
            Fluid out = t.entangledFluid();
            if (source == null || out == null) continue;
            GTAARecipeTypes.CONDENSATE_GENERATOR.recipeBuilder(id("entangle_" + t.id))
                    .inputFluids(new FluidStack(source, t.unit)).outputFluids(new FluidStack(out, t.unit))
                    .duration(t.duration).EUt(VA[t.voltageTier]).save(provider);
        }
    }

    // ---------------- first casings: GT5U's research assembly lines (UIV) ----------------

    private static void bootstrapCasings(Consumer<FinishedRecipe> provider) {
        FluidStack chrono = fluid(55296, GTMaterials.SolderingAlloy, "gtna:chronomatic_glass");
        ItemStack hypogenScrew = part(screw, 48, ChemicalHelper.get(screw, GTMaterials.Neutronium, 48), "gtna:hypogen");
        ItemStack spcScrew = part(screw, 48, ChemicalHelper.get(screw, GTMaterials.Tritanium, 48), "gtna:six_phased_copper");

        // Peace Enforcement / Conflict Inducement: GT5U's forming press recipes (frame + item casings + molten metal)
        ASSEMBLER_RECIPES.recipeBuilder(id("peace_enforcement_casing"))
                .inputItems(p(frameGt, 1, INF)).inputItems(p(plate, 2, CN)).inputFluids(fluid(288, GTMaterials.Tritanium, TM)).circuitMeta(4)
                .outputItems(GTAABlocks.BEC_PEACE_ENFORCEMENT_CASING.asStack()).duration(200).EUt(VA[UEV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("conflict_inducement_casing"))
                .inputItems(p(frameGt, 1, TM)).inputItems(p(plate, 2, INF)).inputFluids(fluid(288, GTMaterials.Neutronium, CN)).circuitMeta(5)
                .outputItems(GTAABlocks.BEC_CONFLICT_INDUCEMENT_CASING.asStack()).duration(200).EUt(VA[UEV]).save(provider);

        al("electromagnetically_isolated_casing", GTAABlocks.BEC_ELECTROMAGNETICALLY_ISOLATED_CASING.asStack(16), 600, provider, b -> b
                .inputItems(GTAABlocks.PUR_QUARK_CONTAINMENT.asStack(6))
                .inputItems(p(frameGt, 24, INF)).inputItems(p(frameGt, 24, CN)).inputItems(p(frameGt, 24, TM))
                .inputItems(p(plateDense, 16, NT)).inputItems(p(plate, 8, TM))
                .inputItems(GTItems.FIELD_GENERATOR_UEV, 2).inputItems(spcScrew).inputItems(hypogenScrew)
                .inputFluids(chrono).inputFluids(fluid(6912, GTMaterials.Neutronium, INF))
                .inputFluids(fluid(6912, GTMaterials.Neutronium, "gtna:celestial_tungsten", "gtca:celestial_tungsten"))
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(2304)));
        al("coherence_preserving_plasma_conduit", GTAABlocks.BEC_COHERENCE_PRESERVING_PLASMA_CONDUIT.asStack(8), 1200, provider, b -> b
                .inputItems(GTAABlocks.PUR_QUARK_PIPE.asStack(2)).inputItems(GTAABlocks.BEC_PEACE_ENFORCEMENT_CASING.asStack(12))
                .inputItems(p(pipeHugeFluid, 6, NT)).inputItems(GTItems.ELECTRIC_PUMP_UIV, 3)
                .inputItems(p(rotor, 6, NT)).inputItems(p(foil, 16, CN)).inputItems(p(screw, 32, TM))
                .inputFluids(chrono).inputFluids(fluid(6912, GTMaterials.Neutronium, INF))
                .inputFluids(fluid(6912, GTMaterials.Neutronium, "gtna:celestial_tungsten", "gtca:celestial_tungsten"))
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(2304)));
        al("fine_structure_constant_manipulator", GTAABlocks.BEC_FINE_STRUCTURE_CONSTANT_MANIPULATOR.asStack(8), 1200, provider, b -> b
                .inputItems(GTAABlocks.BEC_CONFLICT_INDUCEMENT_CASING.asStack(12)).inputItems(GTAABlocks.BEC_ELECTROMAGNETICALLY_ISOLATED_CASING.asStack(3))
                .inputItems(GTAABlocks.COMPACT_FUSION_COIL_MK3.asStack(4)).inputItems(p(rodLong, 4, TM)).inputItems(p(ring, 8, TM))
                .inputItems(p(gearSmall, 6, NT)).inputItems(GTItems.SENSOR_UIV, 2).inputItems(GTItems.EMITTER_UIV, 2)
                .inputFluids(chrono).inputFluids(fluid(6912, GTMaterials.Neutronium, INF))
                .inputFluids(fluid(6912, GTMaterials.Neutronium, "gtna:celestial_tungsten", "gtca:celestial_tungsten"))
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(2304)));
        al("condensate_guidance_coil", GTAABlocks.BEC_CONDENSATE_GUIDANCE_COIL.asStack(), 300, provider, b -> b
                .inputItems(GTAABlocks.COMPACT_FUSION_COIL_MK3.asStack(2)).inputItems(p(frameGt, 2, INF)).inputItems(p(frameGt, 2, CN))
                .inputItems(p(frameGt, 2, TM)).inputItems(p(rodLong, 2, TM)).inputItems(p(foil, 8, CN)).inputItems(p(wireFine, 12, NT))
                .inputFluids(chrono).inputFluids(fluid(3456, GTMaterials.Neutronium, INF))
                .inputFluids(fluid(3456, GTMaterials.Neutronium, "gtna:celestial_tungsten", "gtca:celestial_tungsten"))
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(3456)));
        al("condensate_transformative_coil", GTAABlocks.BEC_CONDENSATE_TRANSFORMATIVE_COIL.asStack(), 600, provider, b -> b
                .inputItems(GTAABlocks.BEC_CONDENSATE_GUIDANCE_COIL.asStack()).inputItems(GTAABlocks.COMPACT_FUSION_COIL_MK4.asStack(2))
                .inputItems(wireGtDouble, GTMaterials.RutheniumTriniumAmericiumNeutronate, 6).inputItems(GTItems.EMITTER_UHV, 4)
                .inputItems(GTItems.SENSOR_UHV, 4).inputItems(GTItems.FIELD_GENERATOR_UHV, 2).inputItems(p(rodLong, 4, INF))
                .inputFluids(chrono).inputFluids(fluid(3456, GTMaterials.Neutronium, INF))
                .inputFluids(fluid(3456, GTMaterials.Neutronium, "gtna:celestial_tungsten", "gtca:celestial_tungsten"))
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(3456)));
        al("electromagnetic_waveguide", GTAABlocks.BEC_ELECTROMAGNETIC_WAVEGUIDE.asStack(8), 2400, provider, b -> b
                .inputItems(GTAABlocks.ANTIMATTER_CONTAINMENT_CASING.asStack(6)).inputItems(GTAABlocks.COMPACT_FUSION_COIL_MK3.asStack(2))
                .inputItems(p(rodLong, 2, TM)).inputItems(p(foil, 8, CN)).inputItems(GTItems.FIELD_GENERATOR_UEV, 2)
                .inputFluids(fluid(110592, GTMaterials.SolderingAlloy, "gtna:chronomatic_glass")).inputFluids(fluid(1728, GTMaterials.Neutronium, INF))
                .inputFluids(fluid(1728, GTMaterials.Neutronium, "gtna:celestial_tungsten", "gtca:celestial_tungsten"))
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(576)));
    }

    private static void al(String name, ItemStack out, int duration, Consumer<FinishedRecipe> provider,
                           java.util.function.UnaryOperator<GTRecipeBuilder> inputs) {
        inputs.apply(ASSEMBLY_LINE_RECIPES.recipeBuilder(id(name))).outputItems(out).duration(duration).EUt(VA[UIV]).save(provider);
    }

    // ---------------- the same casings, in bulk, from a Teleportation Node (GT5U BECRecipes) ----------------

    private static void bulk(String name, ItemStack out, int[] nanites, FluidStack[] condensates, int duration, int tier,
                             Consumer<FinishedRecipe> provider, java.util.function.UnaryOperator<GTRecipeBuilder> inputs) {
        GTRecipeBuilder b = inputs.apply(GTAARecipeTypes.CONDENSATE_ASSEMBLY.recipeBuilder(id("node/" + name)));
        for (FluidStack c : condensates) {
            if (c.isEmpty()) return;   // a condensate this pack cannot make: leave the recipe out
            b.inputFluids(c);
        }
        CompoundTagHolder.put(b, nanites);
        b.outputItems(out).duration(duration).EUt(VA[tier]).save(provider);
    }

    /** recipe data: the nanite tier of each item slot */
    private static final class CompoundTagHolder {
        static void put(GTRecipeBuilder b, int[] nanites) {
            b.addData(TeleportationNodeMachine.NANITES_KEY, new net.minecraft.nbt.IntArrayTag(nanites));
        }
    }

    private static void bulkCasings(Consumer<FinishedRecipe> provider) {
        FluidStack[] std = { condensate(CondensateType.CHROMATIC_GLASS, 36864), condensate(CondensateType.INFINITY, 4608),
                condensate(CondensateType.CELESTIAL_TUNGSTEN, 4608) };
        FluidStack[] coil = { condensate(CondensateType.CHROMATIC_GLASS, 36864), condensate(CondensateType.INFINITY, 2304),
                condensate(CondensateType.CELESTIAL_TUNGSTEN, 2304) };
        bulk("electromagnetically_isolated_casing", GTAABlocks.BEC_ELECTROMAGNETICALLY_ISOLATED_CASING.asStack(16),
                nanites(4, 1, 1, 1, 3, 2, 1, 1), std, 24000, UIV, provider, b -> b
                        .inputItems(GTAABlocks.PUR_QUARK_CONTAINMENT.asStack(4)).inputItems(p(frameGt, 16, INF)).inputItems(p(frameGt, 16, CN))
                        .inputItems(p(frameGt, 16, TM)).inputItems(p(plateDense, 8, NT)).inputItems(GTItems.FIELD_GENERATOR_UEV)
                        .inputItems(p(screw, 32, TM)).inputItems(p(screw, 32, NT)));
        bulk("coherence_preserving_plasma_conduit", GTAABlocks.BEC_COHERENCE_PRESERVING_PLASMA_CONDUIT.asStack(8),
                nanites(4, 1, 1, 2, 1, 3, 1, 1), std, 24000, UIV, provider, b -> b
                        .inputItems(GTAABlocks.PUR_QUARK_PIPE.asStack()).inputItems(GTAABlocks.BEC_PEACE_ENFORCEMENT_CASING.asStack(8))
                        .inputItems(p(pipeHugeFluid, 4, NT)).inputItems(GTAABlocks.GRAVITY_STABILIZATION_CASING.asStack())
                        .inputItems(p(foil, 4, CN)).inputItems(GTItems.ELECTRIC_PUMP_UIV, 2).inputItems(p(rotor, 4, NT))
                        .inputItems(p(rotor, 4, TM)));
        bulk("fine_structure_constant_manipulator", GTAABlocks.BEC_FINE_STRUCTURE_CONSTANT_MANIPULATOR.asStack(8),
                nanites(3, 4, 1, 1, 3, 2, 1, 1), std, 12000, UIV, provider, b -> b
                        .inputItems(GTAABlocks.BEC_CONFLICT_INDUCEMENT_CASING.asStack(8)).inputItems(GTAABlocks.BEC_ELECTROMAGNETICALLY_ISOLATED_CASING.asStack(2))
                        .inputItems(p(foil, 4, INF)).inputItems(p(foil, 4, CN)).inputItems(GTItems.SENSOR_UIV).inputItems(GTItems.EMITTER_UIV)
                        .inputItems(p(gearSmall, 4, NT)).inputItems(p(gearSmall, 4, TM)));
        bulk("condensate_guidance_coil", GTAABlocks.BEC_CONDENSATE_GUIDANCE_COIL.asStack(),
                nanites(3, 1, 1, 1, 4, 2, 1, 1), coil, 3000, UIV, provider, b -> b
                        .inputItems(GTAABlocks.COMPACT_FUSION_COIL_MK3.asStack()).inputItems(p(frameGt, 1, INF)).inputItems(p(frameGt, 1, CN))
                        .inputItems(p(frameGt, 1, TM)).inputItems(p(foil, 2, INF)).inputItems(p(foil, 4, CN)).inputItems(p(wireFine, 8, NT))
                        .inputItems(p(wireFine, 8, TM)));
        bulk("condensate_transformative_coil", GTAABlocks.BEC_CONDENSATE_TRANSFORMATIVE_COIL.asStack(),
                nanites(2, 1, 2, 1, 3, 3, 4), coil, 6000, UIV, provider, b -> b
                        .inputItems(GTAABlocks.COMPACT_FUSION_COIL_MK4.asStack()).inputItems(p(frameGt, 4, INF))
                        .inputItems(wireGtDouble, GTMaterials.RutheniumTriniumAmericiumNeutronate, 4).inputItems(CustomTags.UHV_CIRCUITS, 4)
                        .inputItems(GTItems.SENSOR_UHV, 2).inputItems(GTItems.EMITTER_UHV, 2).inputItems(GTItems.FIELD_GENERATOR_UHV, 2));
        bulk("electromagnetic_waveguide", GTAABlocks.BEC_ELECTROMAGNETIC_WAVEGUIDE.asStack(8),
                nanites(3, 4, 1, 1), new FluidStack[] { condensate(CondensateType.CHROMATIC_GLASS, 73728),
                        condensate(CondensateType.INFINITY, 1152), condensate(CondensateType.CELESTIAL_TUNGSTEN, 1152) },
                4800, UIV, provider, b -> b
                        .inputItems(GTAABlocks.ANTIMATTER_CONTAINMENT_CASING.asStack(4)).inputItems(p(foil, 2, TM))
                        .inputItems(p(plate, 4, CN)).inputItems(GTItems.FIELD_GENERATOR_UEV));
    }

    // ---------------- hatches and conduits (UIV) ----------------

    private static void hatchesAndConduits(Consumer<FinishedRecipe> provider) {
        ASSEMBLER_RECIPES.recipeBuilder(id("conduit"))
                .inputItems(p(pipeSmallFluid, 2, NT)).inputItems(p(foil, 4, TM)).inputItems(p(wireFine, 8, INF))
                .inputFluids(fluid(144, GTMaterials.Neutronium, CN)).circuitMeta(2)
                .outputItems(GTAABlocks.BEC_CONDUIT.asStack(4)).duration(200).EUt(VA[UEV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("conduit_casing"))
                .inputItems(GTAABlocks.BEC_CONDUIT.asStack(4)).inputItems(p(frameGt, 1, TM)).inputItems(p(plate, 6, CN))
                .circuitMeta(3)
                .outputItems(GTAABlocks.BEC_CONDUIT_CASING.asStack(4)).duration(200).EUt(VA[UEV]).save(provider);
        hatch("bec_hatch", GTAABecMachines.BEC_HATCH.asStack(), provider, b -> b
                .inputItems(GTMachines.HULL[UIV].asStack()).inputItems(GTAABlocks.BEC_CONDUIT_CASING.asStack(8))
                .inputItems(GTItems.FIELD_GENERATOR_UEV, 2).inputItems(GTItems.ELECTRIC_PUMP_UIV, 2).inputItems(CustomTags.UIV_CIRCUITS, 2));
        hatch("nanite_containment_bus", GTAABecMachines.NANITE_CONTAINMENT_BUS.asStack(), provider, b -> b
                .inputItems(GTMachines.HULL[UIV].asStack()).inputItems(GTMachines.SUPER_CHEST[EV].asStack())
                .inputItems(GTItems.CONVEYOR_MODULE_UIV, 2).inputItems(GTItems.ROBOT_ARM_UIV, 2).inputItems(CustomTags.UIV_CIRCUITS, 2));
        hatch("los_connector_hatch", GTAABecMachines.LOS_CONNECTOR_HATCH.asStack(), provider, b -> b
                .inputItems(GTMachines.HULL[UIV].asStack()).inputItems(GTItems.EMITTER_UIV, 4).inputItems(GTItems.SENSOR_UIV, 4)
                .inputItems(lens, GTMaterials.Diamond, 4).inputItems(CustomTags.UIV_CIRCUITS, 2));
        hatch("condensate_detector_hatch", GTAABecMachines.CONDENSATE_DETECTOR_HATCH.asStack(), provider, b -> b
                .inputItems(GTAABecMachines.BEC_HATCH.asStack()).inputItems(GTItems.SENSOR_UIV, 2)
                .inputItems(new ItemStack(Items.COMPARATOR, 4)).inputItems(CustomTags.UIV_CIRCUITS, 2));
        hatch("nanite_detector_hatch", GTAABecMachines.NANITE_DETECTOR_HATCH.asStack(), provider, b -> b
                .inputItems(GTMachines.HULL[UIV].asStack()).inputItems(GTItems.SENSOR_UIV, 2)
                .inputItems(new ItemStack(Items.COMPARATOR, 4)).inputItems(CustomTags.UIV_CIRCUITS, 2));
        hatch("node_controller_hatch", GTAABecMachines.NODE_CONTROLLER_HATCH.asStack(), provider, b -> b
                .inputItems(GTMachines.HULL[UIV].asStack()).inputItems(GTItems.ROBOT_ARM_UIV, 2)
                .inputItems(new ItemStack(Items.LEVER, 4)).inputItems(CustomTags.UIV_CIRCUITS, 2));
    }

    private static void hatch(String name, ItemStack out, Consumer<FinishedRecipe> provider,
                              java.util.function.UnaryOperator<GTRecipeBuilder> inputs) {
        inputs.apply(ASSEMBLY_LINE_RECIPES.recipeBuilder(id(name)))
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(2304)).inputFluids(fluid(1152, GTMaterials.Neutronium, INF))
                .outputItems(out).duration(600).EUt(VA[UIV]).save(provider);
    }

    // ---------------- controllers (GTNH UMV = UXV here) ----------------

    private static void controllers(Consumer<FinishedRecipe> provider) {
        controller("bec_entanglement_apparatus", GTAABecMachines.ENTANGLEMENT_APPARATUS.asStack(), 3000, provider, b -> b
                .inputItems(GTAABlocks.BEC_CONDENSATE_TRANSFORMATIVE_COIL.asStack(16)).inputItems(GTAABlocks.BEC_ELECTROMAGNETICALLY_ISOLATED_CASING.asStack(32))
                .inputItems(GTItems.ELECTRIC_PUMP_UXV, 16).inputItems(GTItems.FIELD_GENERATOR_UXV, 8).inputItems(CustomTags.UXV_CIRCUITS, 16)
                .inputItems(p(plateDense, 16, TM)));
        controller("bec_containment_field", GTAABecMachines.CONTAINMENT_FIELD.asStack(), 6000, provider, b -> b
                .inputItems(GTAABlocks.BEC_CONDENSATE_GUIDANCE_COIL.asStack(32)).inputItems(GTAABlocks.BEC_ELECTROMAGNETIC_WAVEGUIDE.asStack(64))
                .inputItems(GTItems.FIELD_GENERATOR_UXV, 32).inputItems(CustomTags.UXV_CIRCUITS, 32).inputItems(p(plateDense, 32, INF)));
        controller("bec_observation_array", GTAABecMachines.OBSERVATION_ARRAY.asStack(), 3000, provider, b -> b
                .inputItems(GTAABlocks.BEC_FINE_STRUCTURE_CONSTANT_MANIPULATOR.asStack(32)).inputItems(GTAABlocks.BEC_COHERENCE_PRESERVING_PLASMA_CONDUIT.asStack(32))
                .inputItems(GTItems.SENSOR_UXV, 16).inputItems(GTItems.EMITTER_UXV, 16).inputItems(GTItems.ROBOT_ARM_UXV, 16)
                .inputItems(CustomTags.UXV_CIRCUITS, 16));
        controller("bec_teleportation_node", GTAABecMachines.TELEPORTATION_NODE.asStack(), 3000, provider, b -> b
                .inputItems(GTAABlocks.BEC_COHERENCE_PRESERVING_PLASMA_CONDUIT.asStack(16)).inputItems(GTAABecMachines.LOS_CONNECTOR_HATCH.asStack(2))
                .inputItems(GTItems.CONVEYOR_MODULE_UXV, 16).inputItems(GTItems.ROBOT_ARM_UXV, 16).inputItems(CustomTags.UXV_CIRCUITS, 8));
        controller("bec_maxwell_gate", GTAABecMachines.MAXWELL_GATE.asStack(), 1500, provider, b -> b
                .inputItems(GTAABlocks.BEC_PEACE_ENFORCEMENT_CASING.asStack(16)).inputItems(GTAABlocks.BEC_CONFLICT_INDUCEMENT_CASING.asStack(16))
                .inputItems(GTAABecMachines.BEC_HATCH.asStack(2)).inputItems(GTItems.FIELD_GENERATOR_UXV, 4).inputItems(CustomTags.UXV_CIRCUITS, 8));
    }

    private static void controller(String name, ItemStack out, int duration, Consumer<FinishedRecipe> provider,
                                   java.util.function.UnaryOperator<GTRecipeBuilder> inputs) {
        inputs.apply(ASSEMBLY_LINE_RECIPES.recipeBuilder(id(name)))
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(18432)).inputFluids(fluid(9216, GTMaterials.Neutronium, INF))
                .inputFluids(fluid(9216, GTMaterials.Tritanium, TM))
                .outputItems(out).duration(duration).EUt(VA[UXV]).save(provider);
    }

    // ---------------- MagMatter nanites (GT5U NaniteChain: universium nanites + magmatter blocks, QGP, phonons) ----------------

    private static void nanites(Consumer<FinishedRecipe> provider) {
        ItemStack universium = modItem("gtna:universium_nanites", 4, ItemStack.EMPTY);
        Material magmatter = GTCEuAPI.materialManager.getMaterial("gtna:magmatter");
        if (universium.isEmpty() || magmatter == null || magmatter.isNull()) return;
        ItemStack blocks = ChemicalHelper.get(block, magmatter, 8);
        if (blocks.isEmpty()) blocks = ChemicalHelper.get(ingot, magmatter, 72);
        if (blocks.isEmpty()) return;
        ItemStack mb = blocks;
        ASSEMBLY_LINE_RECIPES.recipeBuilder(id("magmatter_nanites"))
                .inputItems(universium).inputItems(mb).inputItems(CustomTags.UXV_CIRCUITS, 4).inputItems(GTItems.FIELD_GENERATOR_UXV, 2)
                .inputFluids(fluid(100000, GTMaterials.Neutronium, "gtna:quark_gluon_plasma"))
                .inputFluids(fluid(64000, GTMaterials.Neutronium, "gtna:phonon_medium"))
                .outputItems(GTAAItems.MAGMATTER_NANITES.asStack()).duration(3750).EUt(VA[OpV]).save(provider);
    }
}
