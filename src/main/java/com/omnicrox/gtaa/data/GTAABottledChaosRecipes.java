package com.omnicrox.gtaa.data;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.common.data.GTAABlocks;
import com.omnicrox.gtaa.common.data.GTAABottledChaosMachines;
import com.omnicrox.gtaa.common.data.GTAAItems;
import com.tterrag.registrate.util.entry.ItemEntry;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.function.Consumer;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.ASSEMBLER_RECIPES;

/**
 * Survival recipes for Bottled Chaos: the controller, the Credential Hatch, the structure's own blocks, the capacity
 * blocks, the credential frames and the blank structure module. The parts are Twist Space Technology's (GPL-3.0); the
 * recipes are Apex's own, priced by the core tier each block belongs to (UHV for the frame of the machine, one tier
 * more per core and capacity level).
 */
public final class GTAABottledChaosRecipes {

    private GTAABottledChaosRecipes() {}

    private static final int INGOT = 144;

    private static ResourceLocation id(String name) {
        return GTAA.id("bottled_chaos/" + name);
    }

    @SuppressWarnings("unchecked")
    private static final TagKey<Item>[] CIRCUITS = new TagKey[] {
            CustomTags.ULV_CIRCUITS, CustomTags.LV_CIRCUITS, CustomTags.MV_CIRCUITS, CustomTags.HV_CIRCUITS, CustomTags.EV_CIRCUITS,
            CustomTags.IV_CIRCUITS, CustomTags.LuV_CIRCUITS, CustomTags.ZPM_CIRCUITS, CustomTags.UV_CIRCUITS, CustomTags.UHV_CIRCUITS,
            CustomTags.UEV_CIRCUITS, CustomTags.UIV_CIRCUITS, CustomTags.UXV_CIRCUITS, CustomTags.OpV_CIRCUITS };

    private static final ItemEntry<?>[] FIELD = { null, GTItems.FIELD_GENERATOR_LV, GTItems.FIELD_GENERATOR_MV, GTItems.FIELD_GENERATOR_HV,
            GTItems.FIELD_GENERATOR_EV, GTItems.FIELD_GENERATOR_IV, GTItems.FIELD_GENERATOR_LuV, GTItems.FIELD_GENERATOR_ZPM,
            GTItems.FIELD_GENERATOR_UV, GTItems.FIELD_GENERATOR_UHV, GTItems.FIELD_GENERATOR_UEV, GTItems.FIELD_GENERATOR_UIV,
            GTItems.FIELD_GENERATOR_UXV, GTItems.FIELD_GENERATOR_OpV };
    private static final ItemEntry<?>[] EMITTER = { null, GTItems.EMITTER_LV, GTItems.EMITTER_MV, GTItems.EMITTER_HV, GTItems.EMITTER_EV,
            GTItems.EMITTER_IV, GTItems.EMITTER_LuV, GTItems.EMITTER_ZPM, GTItems.EMITTER_UV, GTItems.EMITTER_UHV, GTItems.EMITTER_UEV,
            GTItems.EMITTER_UIV, GTItems.EMITTER_UXV, GTItems.EMITTER_OpV };
    private static final ItemEntry<?>[] SENSOR = { null, GTItems.SENSOR_LV, GTItems.SENSOR_MV, GTItems.SENSOR_HV, GTItems.SENSOR_EV,
            GTItems.SENSOR_IV, GTItems.SENSOR_LuV, GTItems.SENSOR_ZPM, GTItems.SENSOR_UV, GTItems.SENSOR_UHV, GTItems.SENSOR_UEV,
            GTItems.SENSOR_UIV, GTItems.SENSOR_UXV, GTItems.SENSOR_OpV };

    private static ItemStack of(ItemEntry<?> e, int n) {
        return new ItemStack(e.get(), n);
    }

    public static void init(Consumer<FinishedRecipe> provider) {
        Material frame = GTMaterials.Neutronium;

        // ---------------- controller and hatch
        ASSEMBLER_RECIPES.recipeBuilder(id("controller"))
                .inputItems(GTMachines.HULL[UHV].asStack()).inputItems(plateDense, frame, 8)
                .inputItems(of(FIELD[UHV], 4)).inputItems(of(EMITTER[UHV], 2)).inputItems(of(SENSOR[UHV], 2))
                .inputItems(GTItems.ROBOT_ARM_UHV.asStack(4)).inputItems(CIRCUITS[UEV], 4)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(32 * INGOT))
                .outputItems(GTAABottledChaosMachines.BOTTLED_CHAOS.asStack())
                .duration(2400).EUt(VA[UHV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("prototype_controller"))
                .inputItems(GTMachines.HULL[UV].asStack()).inputItems(plateDense, GTMaterials.NaquadahAlloy, 4)
                .inputItems(of(FIELD[UV], 2)).inputItems(of(EMITTER[UV], 1)).inputItems(of(SENSOR[UV], 1))
                .inputItems(GTItems.ROBOT_ARM_UV.asStack(2)).inputItems(CIRCUITS[UV], 4)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(16 * INGOT))
                .outputItems(GTAABottledChaosMachines.BOTTLED_CHAOS_PROTOTYPE.asStack())
                .duration(1200).EUt(VA[UV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("credential_hatch"))
                .inputItems(GTMachines.HULL[UV].asStack()).inputItems(of(EMITTER[UV], 1)).inputItems(of(SENSOR[UV], 1))
                .inputItems(CIRCUITS[UV], 2).inputItems(Items.CHEST)
                .outputItems(GTAABottledChaosMachines.CREDENTIAL_HATCH.asStack())
                .duration(600).EUt(VA[UV]).save(provider);

        // ---------------- structure blocks (frame of the machine)
        ASSEMBLER_RECIPES.recipeBuilder(id("containment_field_machine_casing"))
                .inputItems(frameGt, frame).inputItems(plate, GTMaterials.NaquadahAlloy, 4)
                .inputItems(of(FIELD[UV], 1)).inputItems(CIRCUITS[UV], 1).circuitMeta(6)
                .outputItems(GTAABlocks.CONTAINMENT_FIELD_MACHINE_CASING.asStack(2))
                .duration(400).EUt(VA[UV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("reinforced_bedrock_casing"))
                .inputItems(new ItemStack(Items.OBSIDIAN, 8)).inputItems(frameGt, GTMaterials.TungstenSteel, 2)
                .inputItems(plate, GTMaterials.Iridium, 4).circuitMeta(6)
                .outputItems(GTAABlocks.REINFORCED_BEDROCK_CASING.asStack(8))
                .duration(300).EUt(VA[IV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("high_power_radiation_proof_casing"))
                .inputItems(frameGt, frame).inputItems(plateDense, GTMaterials.Lead, 2).inputItems(plate, GTMaterials.Naquadria, 4)
                .circuitMeta(6)
                .outputItems(GTAABlocks.HIGH_POWER_RADIATION_PROOF_CASING.asStack(2))
                .duration(400).EUt(VA[UV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("cryogenic_cooling_casing"))
                .inputItems(frameGt, frame).inputItems(plate, GTMaterials.Tritanium, 4)
                .inputItems(pipeNormalFluid, GTMaterials.Duranium, 2).circuitMeta(6)
                .inputFluids(GTMaterials.Helium.getFluid(4000))
                .outputItems(GTAABlocks.CRYOGENIC_COOLING_CASING.asStack(2))
                .duration(400).EUt(VA[UV]).save(provider);
        ASSEMBLER_RECIPES.recipeBuilder(id("energy_conduction_glass"))
                .inputItems(new ItemStack(GTBlocks.FUSION_GLASS.get(), 2)).inputItems(foil, frame, 4)
                .inputItems(wireFine, GTMaterials.Europium, 8).circuitMeta(6)
                .outputItems(GTAABlocks.ENERGY_CONDUCTION_GLASS.asStack(2))
                .duration(400).EUt(VA[UV]).save(provider);

        // ---------------- the core: matrix and field generator, one of each per core tier (UHV framework .. OpV)
        for (int i = 0; i < 5; i++) {
            int t = UHV + i;
            ASSEMBLER_RECIPES.recipeBuilder(id("energy_sustainment_matrix_" + i))
                    .inputItems(frameGt, frame).inputItems(plateDense, frame, 2 + 2 * i)
                    .inputItems(of(FIELD[t], 2)).inputItems(of(EMITTER[t], 2)).inputItems(CIRCUITS[t], 4)
                    // own circuit numbers: without them GTCEu's lookup took these for the Time Acceleration / Stabilisation
                    // Field Generators (same frame, plates, field generators, emitters or sensors; circuits 1-3) and dropped those
                    .circuitMeta(10)
                    .outputItems(GTAABlocks.ENERGY_SUSTAINMENT_MATRIX[i].asStack())
                    .duration(800).EUt(VA[t]).save(provider);
            ASSEMBLER_RECIPES.recipeBuilder(id("stabilisation_field_generator_" + i))
                    .inputItems(frameGt, frame).inputItems(plateDense, frame, 2 + 2 * i)
                    .inputItems(of(FIELD[t], 4)).inputItems(of(SENSOR[t], 2)).inputItems(CIRCUITS[t], 2)
                    .circuitMeta(11)
                    .outputItems(GTAABlocks.BC_STABILISATION_FIELD_GENERATOR[i].asStack())
                    .duration(800).EUt(VA[t]).save(provider);
        }

        // ---------------- capacity blocks I..V (64 fill one region): eight of the lower tier make eight of the next
        for (int k = 0; k < GTAABlocks.BOTTLED_CHAOS_CAPACITY.size(); k++) {
            int t = UV + k;
            var b = ASSEMBLER_RECIPES.recipeBuilder(id("capacity_block_" + (k + 1)));
            if (k == 0) b.inputItems(GTAABlocks.IRIDIUM_REINFORCED_NEUTRONIUM_CASING.asStack(8));
            else b.inputItems(new ItemStack(GTAABlocks.BOTTLED_CHAOS_CAPACITY.get(k - 1).get(), 8));
            b.inputItems(of(FIELD[t], 1)).inputItems(CIRCUITS[t], 2).circuitMeta(12)
                    .outputItems(new ItemStack(GTAABlocks.BOTTLED_CHAOS_CAPACITY.get(k).get(), 8))
                    .duration(600).EUt(VA[t]).save(provider);
        }

        // ---------------- credential frames 1, 4, 16, 64, 256, 1024 (ZPM .. UXV); a frame is upgraded from the one below
        for (int k = 0; k < GTAAItems.BOTTLED_CHAOS_CREDENTIALS.size(); k++) {
            int t = ZPM + k;
            var b = ASSEMBLER_RECIPES.recipeBuilder(id("credential_frame_" + k));
            if (k == 0) b.inputItems(plate, GTMaterials.NaquadahAlloy, 4).inputItems(foil, GTMaterials.Gold, 8);
            else b.inputItems(GTAAItems.BOTTLED_CHAOS_CREDENTIALS.get(k - 1).asStack());
            b.inputItems(of(EMITTER[t], 1)).inputItems(CIRCUITS[t], 2).circuitMeta(3)
                    .outputItems(GTAAItems.BOTTLED_CHAOS_CREDENTIALS.get(k).asStack())
                    .duration(400).EUt(VA[t]).save(provider);
        }

        // ---------------- blank structure module (many are needed, so it stays cheap for the tier)
        ASSEMBLER_RECIPES.recipeBuilder(id("structure_module"))
                .inputItems(plate, GTMaterials.NaquadahAlloy, 2).inputItems(GTItems.ROBOT_ARM_ZPM.asStack())
                .inputItems(CIRCUITS[ZPM], 1).inputItems(Items.CHEST).circuitMeta(1)
                .outputItems(GTAAItems.BOTTLED_CHAOS_MODULE.asStack())
                .duration(200).EUt(VA[ZPM]).save(provider);
    }
}
