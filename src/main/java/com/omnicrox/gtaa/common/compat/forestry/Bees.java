package com.omnicrox.gtaa.common.compat.forestry;

import forestry.api.IForestryApi;
import forestry.api.apiculture.IApiaristTracker;
import forestry.api.apiculture.IBeeHousing;
import forestry.api.apiculture.genetics.BeeLifeStage;
import forestry.api.apiculture.genetics.IBee;
import forestry.api.apiculture.genetics.IBeeSpecies;
import forestry.api.apiculture.genetics.IBeeSpeciesType;
import forestry.api.core.IProduct;
import forestry.api.genetics.ForestrySpeciesTypes;
import forestry.api.genetics.ILifeStage;
import forestry.api.genetics.alleles.BeeChromosomes;
import forestry.api.genetics.capability.IIndividualHandlerItem;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * The few Forestry CE calls GTAA's bee machines share. Only loaded with Forestry installed.
 */
public final class Bees {

    private Bees() {}

    @Nullable
    public static ILifeStage stage(ItemStack stack) {
        IIndividualHandlerItem h = IIndividualHandlerItem.get(stack);
        return h == null ? null : h.getStage();
    }

    public static boolean isQueen(ItemStack s) {
        return stage(s) == BeeLifeStage.QUEEN;
    }

    public static boolean isPrincess(ItemStack s) {
        return stage(s) == BeeLifeStage.PRINCESS;
    }

    public static boolean isDrone(ItemStack s) {
        return stage(s) == BeeLifeStage.DRONE;
    }

    @Nullable
    public static IBee bee(ItemStack s) {
        return IIndividualHandlerItem.getIndividual(s) instanceof IBee b ? b : null;
    }

    public static IBeeSpeciesType type() {
        return IForestryApi.INSTANCE.getGeneticManager().getSpeciesType(ForestrySpeciesTypes.BEE, IBeeSpeciesType.class);
    }

    @Nullable
    public static IApiaristTracker tracker(IBeeHousing housing) {
        try {
            return housing.getWorldObj() == null ? null : type().getBreedingTracker(housing.getWorldObj(), housing.getOwner());
        } catch (RuntimeException e) {
            return null;
        }
    }

    public static float speed(IBee bee) {
        return bee.getGenome().getActiveValue(BeeChromosomes.SPEED);
    }

    /**
     * GTNH Forestry Bee.getFinalChance: chance (0..1) -> effective chance (as a fraction) = 2.8 x (100 b)^0.52 x
     * (p + t)^0.52 x s^0.37 / 100 (b base chance, p production modifier, t the machine's term, s the bee's speed).
     */
    public static float finalChance(float chance, float beeSpeed, float productionModifier, float t) {
        if (productionModifier + t <= 0f) return 0f;
        chance *= 100f;
        return (float) (2.8 * Math.pow(chance, 0.52) * Math.pow(productionModifier + t, 0.52) * Math.pow(beeSpeed, 0.37)) / 100f;
    }

    /** one product line of a queen: its item, and the base chance (the secondary species' at half, like Forestry) */
    public record Drop(ItemStack stack, float chance, boolean special) {}

    /** GT5U / kubatech: primary products, secondary products at half chance, primary specialties (jubilance is not asked) */
    public static List<Drop> drops(IBee bee) {
        List<Drop> out = new ArrayList<>();
        IBeeSpecies primary = bee.getSpecies(), secondary = bee.getInactiveSpecies();
        for (IProduct p : primary.getProducts()) out.add(new Drop(p.createStack(), p.chance(), false));
        for (IProduct p : secondary.getProducts()) out.add(new Drop(p.createStack(), p.chance() / 2f, false));
        for (IProduct p : primary.getSpecialties()) out.add(new Drop(p.createStack(), p.chance(), true));
        return out;
    }

    /** the queen's primary + secondary species and speed: queens that share it produce the same */
    public static String speciesKey(IBee bee) {
        return bee.getSpecies().id() + "\0" + bee.getInactiveSpecies().id() + "\0" + speed(bee);
    }

    /** a princess copy of a queen, not pristine any more (kubatech createIgnobleCopy / GTNL Steam Bee Breeding) */
    public static ItemStack ignoblePrincess(ItemStack queen) {
        IBee b = bee(queen);
        if (b == null) return ItemStack.EMPTY;
        IBee copy = b.copy();
        copy.setPristine(false);
        return copy.createStack(BeeLifeStage.PRINCESS);
    }

    /** whether the queen's flower type has an accepted flower at pos */
    public static boolean isFlower(IBee bee, Level level, BlockPos pos) {
        try {
            return bee.getGenome().getActiveValue(BeeChromosomes.FLOWER_TYPE).isAcceptableFlower(level, pos);
        } catch (RuntimeException e) {
            return false;
        }
    }

    public static String flowerTypeId(IBee bee) {
        return bee.getGenome().getActiveAllele(BeeChromosomes.FLOWER_TYPE).alleleId().toString();
    }

    public static Item item(String id) {
        Item i = ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation(id));
        return i == null ? net.minecraft.world.item.Items.AIR : i;
    }

    public static ItemStack royalJelly(int n) {
        return new ItemStack(item("forestry:royal_jelly"), n);
    }
}
