package com.omnicrox.gtaa.common.bottledchaos;

import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.api.recipe.ingredient.FluidIngredient;
import com.gregtechceu.gtceu.common.item.IntCircuitBehaviour;
import com.omnicrox.gtaa.GTAA;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The recipe chains behind the credential routes. As in the original ({@code BottledChaosRecipeCatalog}, Twist Space
 * Technology, GPL-3.0; Nxer and contributors) a chain is not a new recipe: each step names a machine's recipe type and
 * one input and one output that mark the recipe, and the real recipe is looked up when the recipes are loaded. So a
 * chain follows whatever the pack's recipes are, and it disappears (with a line in the log) if a step no longer exists.
 * <p>
 * Materials are keyed by {@link Item} or {@link Fluid}. Not ported yet: alternative chains, decomposition and synthesis
 * side steps, substituted inputs.
 */
public final class RouteCatalog {

    /** @param circuit the programmed circuit the recipe must ask for, -1 = any or none */
    public record Step(GTRecipeType pool, Object input, Object output, int circuit) {}

    /**
     * @param cost     capacity weight of the route
     * @param voltage  the voltage the chain is rated at (its recipes may be lower)
     * @param root     the raw input that starts the chain (shown on the credential recipe)
     * @param products what the chain is run for; a run is counted in rounds of its last step
     */
    public record ChainDef(String tag, int cost, long voltage, Object root, List<Object> products, List<Step> steps) {}

    /**
     * One resolved step. inputs are used up, catalysts must be present but stay, chanced outputs are left out (the
     * planner only promises what a recipe always gives).
     */
    public record Stage(GTRecipeType pool, ResourceLocation recipeId, Map<Object, Long> inputs, Map<Object, Long> outputs,
                        Map<Object, Long> catalysts, long eut, int duration, int tier, int blastTemperature) {}

    public record Chain(ChainDef def, List<Stage> stages) {}

    private static final List<ChainDef> DEFS = new ArrayList<>();
    private static volatile Map<String, List<Chain>> resolved = Map.of();

    private RouteCatalog() {}

    public static Step step(GTRecipeType pool, Object input, Object output, int circuit) {
        return new Step(pool, input, output, circuit);
    }

    public static void registerChain(String tag, int cost, long voltage, Object root, List<Object> products, Step... steps) {
        if (CredentialModel.indexForTag(tag) < 0) throw new IllegalArgumentException("unknown credential tag " + tag);
        List<Object> kept = new ArrayList<>();
        for (Object o : products) if (o != null) kept.add(o);
        if (kept.isEmpty() || root == null) {
            GTAA.LOGGER.warn("Bottled Chaos: route '{}' names a product or root that does not exist here", tag);
            return;
        }
        DEFS.add(new ChainDef(tag, cost, voltage, root, List.copyOf(kept), List.of(steps)));
    }

    public static List<Chain> chains(String tag) { return resolved.getOrDefault(tag, List.of()); }

    public static Map<String, List<Chain>> all() { return resolved; }

    /** looks every step up among the loaded recipes; routes whose chain resolved become bindable */
    public static void resolve(RecipeManager recipes) {
        Map<String, List<Chain>> out = new LinkedHashMap<>();
        int failed = 0;
        for (ChainDef def : DEFS) {
            List<Stage> stages = new ArrayList<>();
            String problem = null;
            for (Step step : def.steps()) {
                if (step.input() == null || step.output() == null || step.pool() == null) { problem = "a step names something that does not exist here"; break; }
                GTRecipe recipe = find(recipes, step);
                if (recipe == null) {
                    problem = "no " + step.pool().registryName + " recipe from " + name(step.input()) + " to " + name(step.output());
                    break;
                }
                stages.add(stage(recipe));
            }
            if (problem != null) {
                failed++;
                GTAA.LOGGER.warn("Bottled Chaos: route '{}' is not available: {}", def.tag(), problem);
                continue;
            }
            out.computeIfAbsent(def.tag(), k -> new ArrayList<>()).add(new Chain(def, List.copyOf(stages)));
            CredentialModel.publish(def.tag(), def.cost());
        }
        resolved = out;
        GTAA.LOGGER.info("Bottled Chaos: {} recipe chains resolved for {} routes, {} not available", DEFS.size() - failed, out.size(), failed);
    }

    private static GTRecipe find(RecipeManager recipes, Step step) {
        List<GTRecipe> hits = new ArrayList<>();
        for (GTRecipe r : recipes.getAllRecipesFor(step.pool())) {
            if (!contains(r, step.input(), true) || !contains(r, step.output(), false)) continue;
            if (step.circuit() >= 0 && circuitOf(r) != step.circuit()) continue;
            hits.add(r);
        }
        if (hits.isEmpty()) return null;
        // several recipes can share the two markers: take the cheapest, then the first by id, so the choice is stable
        hits.sort(Comparator.<GTRecipe>comparingLong(r -> RecipeHelper.getRealEUt(r).getTotalEU()).thenComparing(r -> r.id.toString()));
        return hits.get(0);
    }

    private static int circuitOf(GTRecipe r) {
        for (Content c : r.getInputContents(ItemRecipeCapability.CAP)) {
            ItemStack[] items = ItemRecipeCapability.CAP.of(c.content).getItems();
            if (items.length > 0 && IntCircuitBehaviour.isIntegratedCircuit(items[0])) return IntCircuitBehaviour.getCircuitConfiguration(items[0]);
        }
        return -1;
    }

    private static boolean contains(GTRecipe r, Object key, boolean input) {
        if (key instanceof Item item) {
            for (Content c : input ? r.getInputContents(ItemRecipeCapability.CAP) : r.getOutputContents(ItemRecipeCapability.CAP))
                for (ItemStack s : ItemRecipeCapability.CAP.of(c.content).getItems()) if (s.getItem() == item) return true;
        } else if (key instanceof Fluid fluid) {
            for (Content c : input ? r.getInputContents(FluidRecipeCapability.CAP) : r.getOutputContents(FluidRecipeCapability.CAP))
                for (FluidStack s : FluidRecipeCapability.CAP.of(c.content).getStacks()) if (s.getFluid() == fluid) return true;
        }
        return false;
    }

    private static Stage stage(GTRecipe r) {
        Map<Object, Long> in = new LinkedHashMap<>(), out = new LinkedHashMap<>(), cat = new LinkedHashMap<>();
        for (Content c : r.getInputContents(ItemRecipeCapability.CAP)) {
            Ingredient ing = ItemRecipeCapability.CAP.of(c.content);
            ItemStack[] items = ing.getItems();
            if (items.length == 0 || IntCircuitBehaviour.isIntegratedCircuit(items[0])) continue;
            // an ingredient with several choices is keyed by its first: chains should mark recipes with fixed inputs
            (c.chance == 0 ? cat : in).merge(items[0].getItem(), (long) items[0].getCount(), Long::sum);
        }
        for (Content c : r.getInputContents(FluidRecipeCapability.CAP)) {
            FluidIngredient ing = FluidRecipeCapability.CAP.of(c.content);
            FluidStack[] stacks = ing.getStacks();
            if (stacks.length == 0) continue;
            (c.chance == 0 ? cat : in).merge(stacks[0].getFluid(), (long) ing.getAmount(), Long::sum);
        }
        for (Content c : r.getOutputContents(ItemRecipeCapability.CAP)) {
            if (c.chance < c.maxChance) continue;
            ItemStack[] items = ItemRecipeCapability.CAP.of(c.content).getItems();
            if (items.length > 0) out.merge(items[0].getItem(), (long) items[0].getCount(), Long::sum);
        }
        for (Content c : r.getOutputContents(FluidRecipeCapability.CAP)) {
            if (c.chance < c.maxChance) continue;
            FluidIngredient ing = FluidRecipeCapability.CAP.of(c.content);
            FluidStack[] stacks = ing.getStacks();
            if (stacks.length > 0) out.merge(stacks[0].getFluid(), (long) ing.getAmount(), Long::sum);
        }
        int temp = r.data.contains("ebf_temp") ? r.data.getInt("ebf_temp") : 0;
        return new Stage(r.recipeType, r.id, in, out, cat, RecipeHelper.getRealEUt(r).getTotalEU(), r.duration, RecipeHelper.getRecipeEUtTier(r), temp);
    }

    public static String name(Object key) {
        if (key instanceof Item item) return String.valueOf(ForgeRegistries.ITEMS.getKey(item));
        if (key instanceof Fluid fluid) return String.valueOf(ForgeRegistries.FLUIDS.getKey(fluid));
        return String.valueOf(key);
    }

    public static List<Object> list(Object... keys) { return Arrays.asList(keys); }
}
