package com.omnicrox.gtaa.common.compat;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.fml.ModList;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Blood Magic's own recipes and soul networks, read by reflection (no compile dependency; GTAA runs without Blood Magic),
 * for GT-Not-Leisure's Blood Soul Sacrificial Array. Its three modes are GTNL's: Blood Demon Injection = the Blood Altar's
 * recipes (orb charging left out, as GTNL does) and the binding (alchemy array) recipes; Alchemic Chemistry = the Alchemy
 * Table's recipes; GT Falling Tower = the meteor rituals (GTNL MeteorRecipeData: each block of the meteor's layers as its
 * expected count, fixed amounts, time = total / 2). Based on GT-Not-Leisure (HFstudio, LineBroke and contributors); see
 * licenses/GT-Not-Leisure.
 */
public final class BloodMagicRecipes {

    private BloodMagicRecipes() {}

    /** one recipe of a mode: what it takes (one ingredient per entry, count = the entry's count), what it gives, its LP */
    public record Entry(String id, List<Ingredient> inputs, List<Integer> counts, List<ItemStack> outputs, int lp, int duration,
                        int circuit) {}

    public static final int MODE_BLOOD_DEMON = 0, MODE_FALLING_TOWER = 1, MODE_ALCHEMIC = 2;

    private static final Map<RecipeManager, List<List<Entry>>> CACHE = Collections.synchronizedMap(new IdentityHashMap<>());

    public static boolean loaded() {
        return ModList.get().isLoaded("bloodmagic");
    }

    public static List<Entry> of(Level level, int mode) {
        if (!loaded() || level == null) return List.of();
        RecipeManager rm = level.getRecipeManager();
        List<List<Entry>> all = CACHE.get(rm);
        if (all == null) {
            CACHE.clear();
            all = List.of(bloodDemon(rm), fallingTower(rm, level), alchemic(rm));
            CACHE.put(rm, all);
        }
        return all.get(Math.max(0, Math.min(2, mode)));
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    private static List<Recipe<?>> recipes(RecipeManager rm, String type) {
        RecipeType t = BuiltInRegistries.RECIPE_TYPE.get(new ResourceLocation(type));
        if (t == null) return List.of();
        return new ArrayList<>(rm.getAllRecipesFor(t));
    }

    private static Object call(Object o, String name) {
        try {
            Method m = o.getClass().getMethod(name);
            return m.invoke(o);
        } catch (Throwable e) {
            return null;
        }
    }

    private static int intOf(Object o, String name) {
        Object v = call(o, name);
        return v instanceof Integer i ? i : 0;
    }

    /** GTNL BloodDemonInjectionRecipes: altar (input -> result, LP = the altar's whole syphon, 128 ticks); binding = the
     * alchemy array's two inputs, 30,000 LP, circuit 11 */
    private static List<Entry> bloodDemon(RecipeManager rm) {
        List<Entry> out = new ArrayList<>();
        for (Recipe<?> r : recipes(rm, "bloodmagic:altar")) {
            Object in = call(r, "getInput");
            Object res = call(r, "getOutput");
            if (!(in instanceof Ingredient ing) || !(res instanceof ItemStack st) || st.isEmpty() || ing.isEmpty()) continue;
            out.add(new Entry(r.getId().toString(), List.of(ing), List.of(1), List.of(st.copy()), intOf(r, "getSyphon"), 128, 0));
        }
        for (Recipe<?> r : recipes(rm, "bloodmagic:array")) {
            Object base = call(r, "getBaseInput"), added = call(r, "getAddedInput"), res = call(r, "getOutput");
            if (!(base instanceof Ingredient b) || !(added instanceof Ingredient a) || !(res instanceof ItemStack st) || st.isEmpty()
                    || b.isEmpty())
                continue;
            List<Ingredient> ins = a.isEmpty() ? List.of(b) : List.of(b, a);
            List<Integer> cs = a.isEmpty() ? List.of(1) : List.of(1, 1);
            out.add(new Entry(r.getId().toString(), ins, cs, List.of(st.copy()), 30000, 128, 11));
        }
        return out;
    }

    /** GTNL AlchemicChemistrySetRecipes: the table's inputs -> result, twice its LP (GTNL: amountNeeded x 2), 128 ticks */
    @SuppressWarnings("unchecked")
    private static List<Entry> alchemic(RecipeManager rm) {
        List<Entry> out = new ArrayList<>();
        for (Recipe<?> r : recipes(rm, "bloodmagic:alchemytable")) {
            Object in = call(r, "getInput");
            Object res = call(r, "getOutput");
            if (!(in instanceof List<?> list) || !(res instanceof ItemStack st) || st.isEmpty()) continue;
            // the same ingredient twice is one entry with count 2
            List<Ingredient> ins = new ArrayList<>();
            List<Integer> cs = new ArrayList<>();
            for (Object o : list) {
                if (!(o instanceof Ingredient ing) || ing.isEmpty()) continue;
                int found = -1;
                for (int i = 0; i < ins.size(); i++) if (ins.get(i).toJson().equals(ing.toJson())) found = i;
                if (found >= 0) cs.set(found, cs.get(found) + 1);
                else {
                    ins.add(ing);
                    cs.add(1);
                }
            }
            if (ins.isEmpty()) continue;
            out.add(new Entry(r.getId().toString(), ins, cs, List.of(st.copy()), intOf(r, "getSyphon") * 2, 128, 0));
        }
        return out;
    }

    /** GTNL FallingTowerRecipes / MeteorRecipeData on Blood Magic 1.20's layered meteors */
    private static List<Entry> fallingTower(RecipeManager rm, Level level) {
        List<Entry> out = new ArrayList<>();
        RandomSource rand = RandomSource.create(0x4d455445L);
        for (Recipe<?> r : recipes(rm, "bloodmagic:meteor")) {
            try {
                Object in = call(r, "getInput");
                if (!(in instanceof Ingredient ing) || ing.isEmpty()) continue;
                // GTNL leaves out the meteors called by explosives (IC2 Nuke, Blood TNT)
                boolean explosive = false;
                for (ItemStack s : ing.getItems()) explosive |= s.is(Items.TNT);
                if (explosive) continue;
                Field lf = r.getClass().getDeclaredField("layerList");
                lf.setAccessible(true);
                List<?> layers = new ArrayList<>((List<?>) lf.get(r));
                layers.sort((a, b) -> Integer.compare(radius(a), radius(b)));
                Map<Block, Double> expected = new LinkedHashMap<>();
                int prev = -1;
                for (Object layer : layers) {
                    int rad = radius(layer);
                    expect(layer, rad, prev, rand, level, expected);
                    prev = rad;
                }
                List<ItemStack> outs = new ArrayList<>();
                int total = 0;
                for (var e : expected.entrySet()) {
                    int n = (int) Math.ceil(e.getValue());
                    if (n <= 0 || e.getKey().asItem() == Items.AIR) continue;
                    total += n;
                    outs.add(new ItemStack(e.getKey().asItem(), n));
                }
                if (outs.isEmpty()) continue;
                out.add(new Entry(r.getId().toString(), List.of(ing), List.of(1), outs, intOf(r, "getSyphon"), Math.max(1, total / 2), 0));
            } catch (Throwable e) {
                com.omnicrox.gtaa.GTAA.LOGGER.debug("[GTAA] meteor {} left out: {}", r.getId(), e.toString());
            }
        }
        return out;
    }

    private static int radius(Object layer) {
        try {
            return layer.getClass().getField("layerRadius").getInt(layer);
        } catch (Throwable e) {
            return 0;
        }
    }

    /** counts the layer's blocks like MeteorLayer.buildLayer and shares them by weight (fill block = what is left) */
    private static void expect(Object layer, int rad, int empty, RandomSource rand, Level level, Map<Block, Double> into) throws Exception {
        Class<?> c = layer.getClass();
        Method sphere = c.getMethod("checkIfSphere", float.class, float.class, float.class, float.class);
        Method shell = c.getMethod("checkIfSphereShell", int.class, int.class, int.class, int.class);
        Object shellBlock = c.getField("shellBlock").get(layer);
        Object fillBlock = c.getField("fillBlock").get(layer);
        int shellCount = 0, inner = 0;
        for (int i = -rad; i <= rad; i++)
            for (int j = -rad; j <= rad; j++)
                for (int k = -rad; k <= rad; k++) {
                    if (empty >= 0 && (Boolean) sphere.invoke(layer, (float) empty, (float) i, (float) j, (float) k)) continue;
                    if (!(Boolean) sphere.invoke(layer, (float) rad, (float) i, (float) j, (float) k)) continue;
                    if (shellBlock != null && (Boolean) shell.invoke(layer, rad, i, j, k)) shellCount++;
                    else inner++;
                }
        if (shellBlock != null && shellCount > 0) {
            Block b = block(shellBlock, rand, level);
            if (b != null) into.merge(b, (double) shellCount, Double::sum);
        }
        if (inner <= 0) return;
        c.getMethod("recalculateMaxWeight", RandomSource.class, Level.class).invoke(layer, rand, level);
        int totalWeight = c.getField("totalMaxWeight").getInt(layer);
        @SuppressWarnings("unchecked")
        List<org.apache.commons.lang3.tuple.Pair<Object, Integer>> weights =
                (List<org.apache.commons.lang3.tuple.Pair<Object, Integer>>) c.getField("weightList").get(layer);
        double used = 0;
        if (totalWeight > 0) {
            for (var p : weights) {
                Block b = block(p.getKey(), rand, level);
                if (b == null) continue;
                double share = (double) p.getValue() / totalWeight;
                used += share;
                into.merge(b, inner * share, Double::sum);
            }
        }
        if (used < 1 && fillBlock != null) {
            Block b = block(fillBlock, rand, level);
            if (b != null) into.merge(b, inner * (1 - used), Double::sum);
        }
    }

    private static Block block(Object container, RandomSource rand, Level level) {
        try {
            Object b = container.getClass().getMethod("getRandomBlock", RandomSource.class, Level.class).invoke(container, rand, level);
            return b instanceof Block bl ? bl : null;
        } catch (Throwable e) {
            return null;
        }
    }

    // ---------------- soul networks ----------------

    private static Method soulNetwork, currentEssence, setEssence;
    private static boolean triedNet;

    private static boolean initNet() {
        if (triedNet) return soulNetwork != null;
        triedNet = true;
        if (!loaded()) return false;
        try {
            soulNetwork = Class.forName("wayoftime.bloodmagic.util.helper.NetworkHelper").getMethod("getSoulNetwork", UUID.class);
            Class<?> net = Class.forName("wayoftime.bloodmagic.core.data.SoulNetwork");
            currentEssence = net.getMethod("getCurrentEssence");
            setEssence = net.getMethod("setCurrentEssence", int.class);
            return true;
        } catch (ReflectiveOperationException e) {
            com.omnicrox.gtaa.GTAA.LOGGER.warn("[GTAA] Blood Magic found, but its soul network classes are not as expected: {}", e.toString());
            soulNetwork = null;
            return false;
        }
    }

    /** LP in this player's soul network (0 without Blood Magic) */
    public static int essence(UUID player) {
        if (player == null || !initNet()) return 0;
        try {
            Object net = soulNetwork.invoke(null, player);
            return net == null ? 0 : (Integer) currentEssence.invoke(net);
        } catch (Throwable e) {
            warnOnce(e);
            return 0;
        }
    }

    /** GTNL SoulNetworkHandler.setCurrentEssence(owner, current - cost): false (nothing taken) when it holds less */
    public static boolean take(UUID player, int lp) {
        if (player == null || !initNet()) return false;
        try {
            Object net = soulNetwork.invoke(null, player);
            if (net == null) return false;
            int have = (Integer) currentEssence.invoke(net);
            if (have < lp) return false;
            setEssence.invoke(net, have - lp);
            return true;
        } catch (Throwable e) {
            warnOnce(e);
            return false;
        }
    }

    private static boolean warned;

    private static void warnOnce(Throwable e) {
        if (warned) return;
        warned = true;
        Throwable c = e instanceof java.lang.reflect.InvocationTargetException i && i.getCause() != null ? i.getCause() : e;
        com.omnicrox.gtaa.GTAA.LOGGER.warn("[GTAA] Blood Magic soul network call failed: {}", c.toString());
    }

    /** dev tests only: sets the LP of a player's soul network */
    public static void debugSetEssence(UUID player, int lp) {
        if (player == null || !initNet()) return;
        try {
            Object net = soulNetwork.invoke(null, player);
            if (net != null) setEssence.invoke(net, lp);
        } catch (Throwable e) {
            warnOnce(e);
        }
    }
}
