package com.omnicrox.gtaa.data;

import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.common.data.GTAARecipeTypes;
import com.omnicrox.gtaa.common.machine.multiblock.HeroFabricatorMachine;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.function.Consumer;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.omnicrox.gtaa.data.GTAABecRecipes.fluid;
import static com.omnicrox.gtaa.data.GTAABecRecipes.modItem;
import static com.omnicrox.gtaa.data.GTAABecRecipes.p;

/**
 * Hero Fabricator suits: Satsu's Iron Man marks (with War Machine and Iron Heart) and Powerborne's hero suits, laddered
 * over the five Hero Tower tiers. Each tier has a GregTech parts kit; each hero family adds its own parts.
 * Suits whose mod is missing are skipped.
 */
public final class GTAAHeroRecipes {

    private GTAAHeroRecipes() {}

    private record Suit(String id, int tier, String family) {}

    private static final Suit[] SUITS = {
            new Suit("satsu_iron_man_addon:marks/mark_01/mark_01_chest", 1, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_01/mark_01_feet", 1, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_01/mark_01_head", 1, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_01/mark_01_legs", 1, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_02/mark_02_black_suit", 1, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_03/mark_03_black_suit", 1, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_04/mark_04_black_suit", 1, "ironman"),
            new Suit("satsu_iron_man_addon:prototype_suit/prototype_suit_chest", 1, "ironman"),
            new Suit("satsu_iron_man_addon:prototype_suit/prototype_suit_feet", 1, "ironman"),
            new Suit("satsu_iron_man_addon:war_machine/marks/mark_01/mark_01_black_suit", 1, "warmachine"),
            new Suit("powerborne:captain_america_suit", 2, "cap"),
            new Suit("powerborne:spiderman_suit", 2, "spider"),
            new Suit("satsu_iron_man_addon:iron_heart/marks/mark_01/main", 2, "ironheart"),
            new Suit("satsu_iron_man_addon:marks/mark_05/briefcase", 2, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_06/mark_06_black_suit", 2, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_07/bracelet", 2, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_08/bracelet", 2, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_09/bracelet", 2, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_10/bracelet", 2, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_11/bracelet", 2, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_12/bracelet", 2, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_13/bracelet", 2, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_14/bracelet", 2, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_15/bracelet", 2, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_16/bracelet", 2, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_17/bracelet", 2, "ironman"),
            new Suit("satsu_iron_man_addon:prototype_suit_advanced/chest", 2, "ironman"),
            new Suit("satsu_iron_man_addon:prototype_suit_advanced/feet", 2, "ironman"),
            new Suit("satsu_iron_man_addon:war_machine/marks/mark_02/main", 2, "warmachine"),
            new Suit("satsu_iron_man_addon:blue_tuxedo_with_weapons", 3, "ironman"),
            new Suit("satsu_iron_man_addon:marks/iron_legion_prototype/bracelet", 3, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_18/bracelet", 3, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_19/bracelet", 3, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_20/bracelet", 3, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_21/bracelet", 3, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_22/bracelet", 3, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_23/bracelet", 3, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_24/bracelet", 3, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_25/bracelet", 3, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_26/bracelet", 3, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_27/bracelet", 3, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_28/bracelet", 3, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_29/bracelet", 3, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_30/bracelet", 3, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_31/bracelet", 3, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_32/bracelet", 3, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_33/bracelet", 3, "ironman"),
            new Suit("satsu_iron_man_addon:marks/modular_armor/main", 3, "ironman"),
            new Suit("satsu_iron_man_addon:prehensyle_suit/main", 3, "ironman"),
            new Suit("satsu_iron_man_addon:war_machine/marks/mark_03/main", 3, "warmachine"),
            new Suit("satsu_iron_man_addon:war_machine/marks/mark_04/main", 3, "warmachine"),
            new Suit("powerborne:superman_suit", 4, "super"),
            new Suit("powerborne:thor_suit", 4, "thor"),
            new Suit("satsu_iron_man_addon:iron_heart/marks/mark_03/main", 4, "ironheart"),
            new Suit("satsu_iron_man_addon:marks/mark_34/bracelet", 4, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_35/bracelet", 4, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_36/bracelet", 4, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_37/bracelet", 4, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_38/bracelet", 4, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_39/bracelet", 4, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_40/bracelet", 4, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_41/bracelet", 4, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_42/bracelet", 4, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_43/bracelet", 4, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_44/bracelet", 4, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_45/bracelet", 4, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_46/briefcase", 4, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_47/briefcase", 4, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_49/bracelet", 4, "ironman"),
            new Suit("satsu_iron_man_addon:marks/model_37_iron_destroyer/main", 4, "ironman"),
            new Suit("satsu_iron_man_addon:marks/model_72/bracelet", 4, "ironman"),
            new Suit("satsu_iron_man_addon:marks/model_75/bracelet", 4, "ironman"),
            new Suit("satsu_iron_man_addon:marks/model_nil/briefcase", 4, "ironman"),
            new Suit("satsu_iron_man_addon:war_machine/marks/mark_05/main", 4, "warmachine"),
            new Suit("satsu_iron_man_addon:war_machine/marks/mark_06/main", 4, "warmachine"),
            new Suit("powerborne:sentry_suit", 5, "super"),
            new Suit("satsu_iron_man_addon:clothes/quantum_suit", 5, "ironman"),
            new Suit("satsu_iron_man_addon:marks/infamous/main", 5, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_1873_nano/main", 5, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_50/main", 5, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_80/main", 5, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_81/main", 5, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_82/main", 5, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_85/main", 5, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_86/main", 5, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_blooded/main", 5, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_extremis/main", 5, "ironman"),
            new Suit("satsu_iron_man_addon:marks/mark_taken/main", 5, "ironman"),
            new Suit("satsu_iron_man_addon:marks/model_50/main", 5, "ironman"),
            new Suit("satsu_iron_man_addon:marks/model_prime/main", 5, "ironman")
    };

    private static final String[] VN = { "", "mv", "ev", "luv", "uv", "uev" };
    private static final String[] PLATE = { "", "gtceu:steel", "gtceu:titanium", "gtceu:rhodium_plated_palladium", "gtceu:naquadah_alloy", "gtceu:neutronium" };
    private static final int[] DURATION = { 0, 600, 900, 1200, 1600, 2400 };

    private static TagKey<Item> circuits(int t) {
        return switch (t) {
            case 1 -> CustomTags.MV_CIRCUITS;
            case 2 -> CustomTags.EV_CIRCUITS;
            case 3 -> CustomTags.LuV_CIRCUITS;
            case 4 -> CustomTags.UV_CIRCUITS;
            default -> CustomTags.UEV_CIRCUITS;
        };
    }

    private static ItemStack gt(String id, int n) {
        return modItem("gtceu:" + id, n, ItemStack.EMPTY);
    }

    private static Item item(String id) {
        Item i = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
        return i == null || i == Items.AIR ? null : i;
    }

    public static void init(Consumer<FinishedRecipe> provider) {
        // the controller: the tower's first tier runs at MV
        com.gregtechceu.gtceu.common.data.GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(GTAA.id("hero_fabricator"))
                .inputItems(com.gregtechceu.gtceu.common.data.GTMachines.HULL[com.gregtechceu.gtceu.api.GTValues.MV].asStack())
                .inputItems(com.gregtechceu.gtceu.data.recipe.CustomTags.MV_CIRCUITS, 4)
                .inputItems(com.gregtechceu.gtceu.common.data.GTItems.ROBOT_ARM_MV.asStack(2))
                .inputItems(com.gregtechceu.gtceu.common.data.GTItems.ELECTRIC_MOTOR_MV.asStack(2))
                .inputItems(com.gregtechceu.gtceu.common.data.GTItems.SENSOR_MV.asStack())
                .inputItems(plate, GTMaterials.Aluminium, 8)
                .outputItems(com.omnicrox.gtaa.common.data.GTAAHeroFabricator.HERO_FABRICATOR.asStack())
                .duration(600).EUt(VA[com.gregtechceu.gtceu.api.GTValues.MV]).save(provider);
        GTRecipeType type = GTAARecipeTypes.HERO_FABRICATION;
        for (Suit s : SUITS) {
            Item out = item(s.id());
            if (out == null) continue;
            int t = s.tier();
            String v = VN[t];
            var b = type.recipeBuilder(GTAA.id("hero_fabrication/" + s.id().replace(':', '/')))
                    .inputItems(p(plate, 8 + 4 * t, PLATE[t]))
                    .inputItems(circuits(t), 1 + t)
                    .inputItems(gt(v + "_electric_motor", t))
                    .inputItems(gt(v + "_sensor", Math.max(1, t - 1)));
            if (t >= 2) b.inputItems(gt(v + "_emitter", t - 1));
            if (t >= 3) b.inputItems(gt(v + "_field_generator", t - 2));
            if (t == 5) b.inputItems(gt("gravi_star", 1));
            switch (s.family()) {
                case "ironman", "warmachine", "ironheart" -> {
                    if (t == 1) {
                        b.inputItems(gt("mv_battery_hull", 1));                  // the cave-built Mark 1 runs on a battery
                        b.inputItems(modItem("satsu_iron_man_addon:repulsor", 1, gt("mv_emitter", 1)));
                    } else if (t < 5) {
                        b.inputItems(modItem("satsu_iron_man_addon:arc_reactor", 1, gt(v + "_battery_hull", 1)));
                        b.inputItems(modItem("satsu_iron_man_addon:repulsor", 2, gt(v + "_emitter", 1)));
                    } else {
                        b.inputItems(modItem("satsu_iron_man_addon:nano_circuit", 4, gt("uev_emitter", 2)));
                        b.inputItems(modItem("satsu_iron_man_addon:nanoparticle", 8, p(dust, 8, "gtceu:neutronium")));
                    }
                    if (s.family().equals("warmachine")) b.inputItems(p(rodLong, 4 * t, PLATE[t]));
                }
                case "spider" -> b.inputItems(modItem("powerborne:web_shooters", 2, gt("mv_conveyor_module", 2)));
                case "thor" -> b.inputItems(modItem("powerborne:uru_ingot", 16, p(ingot, 16, "gtceu:osmiridium")));
                case "cap" -> b.inputItems(p(plateDouble, 8, "gtceu:titanium"));
                case "super" -> b.inputItems(gt(t >= 5 ? "quantum_star" : "gravi_star", 2));
                default -> {}
            }
            b.inputFluids(switch (t) {
                case 1 -> GTMaterials.SolderingAlloy.getFluid(288);
                case 2 -> GTMaterials.SolderingAlloy.getFluid(576);
                case 3 -> GTMaterials.StyreneButadieneRubber.getFluid(1152);
                case 4 -> GTMaterials.Polybenzimidazole.getFluid(2304);
                default -> fluid(4608, GTMaterials.SolderingAlloy, "gtna:mutated_living_solder");
            });
            b.outputItems(new ItemStack(out))
                    .addData(HeroFabricatorMachine.TIER, t)
                    .duration(DURATION[t]).EUt(VA[HeroFabricatorMachine.TIER_VOLTAGE[t]])
                    .save(provider);
        }
    }
}
