package com.omnicrox.gtaa.common.status;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;
import com.gregtechceu.gtceu.api.recipe.ingredient.EnergyStack;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * A snapshot of one multiblock for the status screens (machine screen, Multiblock Configurator, Overview Screen):
 * where it is, what it is, what it is doing and why, the recipe it runs and how it has been doing. Built on the server
 * from the machine and {@link MachineTracker}'s numbers, and sent to clients as NBT.
 */
public record MachineStatus(BlockPos pos, ResourceLocation dimension, String machineId, String itemId, Component name,
                            MachineState state, Component reason, int progress, int duration,
                            List<ItemStack> inputs, List<ItemStack> outputs, List<FluidStack> fluidInputs,
                            List<FluidStack> fluidOutputs, long eut, long maxVoltage, int parallels,
                            @Nullable ResourceLocation locked, MachineTracker.Stats stats) {

    public static final int MAX_STACKS = 6;

    public float progressFraction() {
        return duration <= 0 ? 0 : Math.min(1f, progress / (float) duration);
    }

    /** ticks left in the current run (0 when not running) */
    public int ticksLeft() {
        return state == MachineState.RUNNING ? Math.max(0, duration - progress) : 0;
    }

    // ---------------------------------------------------------------- building

    public static MachineStatus of(MetaMachine machine) {
        IMultiController controller = machine instanceof IMultiController c ? c : null;
        MachineTracker.Entry entry = MachineTracker.entry(machine);
        String id = machine.getDefinition().getId().toString();
        String item = BuiltInRegistries.ITEM.getKey(machine.getDefinition().getItem()).toString();
        Component name = machine.getDefinition().getBlock().getName();
        MachineState state = MachineState.IDLE;
        Component reason = Component.empty();
        int progress = 0, duration = 0, parallels = 0;
        long eut = 0, maxV = 0;
        List<ItemStack> in = new ArrayList<>(), out = new ArrayList<>();
        List<FluidStack> fin = new ArrayList<>(), fout = new ArrayList<>();
        ResourceLocation locked = null;

        if (machine instanceof WorkableElectricMultiblockMachine w) {
            try {
                maxV = w.isFormed() ? w.getMaxVoltage() : 0;
            } catch (Throwable ignored) {}
        }
        IStatusSource.Report own = null;
        if (machine instanceof IStatusSource src && (controller == null || controller.isFormed())) {
            try {
                own = src.statusReport();
            } catch (Throwable ignored) {}
        }
        if (controller != null && !controller.isFormed()) {
            state = MachineState.UNFORMED;
            reason = Component.literal("Sneak-use a Configurator on it to see what's missing");
        } else if (own != null) {
            state = own.state();
            reason = own.reason();
            eut = own.eut();
            if (machine instanceof IRecipeLogicMachine rlm && rlm.getRecipeLogic() != null) locked = RecipeLock.get(rlm.getRecipeLogic());
        } else if (machine instanceof IRecipeLogicMachine rlm && rlm.getRecipeLogic() != null) {
            RecipeLogic logic = rlm.getRecipeLogic();
            locked = RecipeLock.get(logic);
            GTRecipe recipe = logic.getLastRecipe();
            switch (logic.getStatus()) {
                case WORKING -> {
                    state = MachineState.RUNNING;
                    reason = Component.literal("Running");
                }
                case SUSPEND -> {
                    if ((entry != null && entry.powerFailed) || (logic instanceof RecipeLock.Holder h && h.gtaa$powerFailed())) {
                        state = MachineState.NO_POWER;
                        reason = Component.literal("Stopped: it ran out of power. Fix the power, then switch it back on.");
                    } else {
                        state = MachineState.OFF;
                        reason = Component.literal("Switched off");
                    }
                }
                case WAITING -> {
                    Component r = logic.getWaitingReason();
                    state = classify(r, MachineState.WAITING);
                    reason = r != null ? r : Component.literal("Waiting");
                }
                case IDLE -> {
                    List<Component> fails = logic.getFailureReasons();
                    if (fails != null && !fails.isEmpty()) {
                        Component r = fails.get(0);
                        // a condition it can't meet (coil heat, cleanroom, dimension) stays "Waiting" with GTCEu's reason
                        state = classify(r, MachineState.WAITING);
                        reason = r;
                    } else if (mufflerBlocked(machine)) { // GTCEu refuses every recipe then and says nothing
                        state = MachineState.WAITING;
                        reason = Component.literal("Muffler blocked: the block in front of it must be air");
                    } else {
                        state = MachineState.IDLE;
                        reason = Component.literal(locked != null ? "Waiting for the inputs of its locked recipe" : "Nothing to do");
                    }
                }
            }
            if (recipe != null && (state == MachineState.RUNNING || state == MachineState.WAITING ||
                    state == MachineState.NO_POWER || state == MachineState.OUTPUT_FULL || state == MachineState.LOW_VOLTAGE)) {
                progress = logic.getProgress();
                duration = logic.getDuration();
                parallels = Math.max(1, recipe.parallels) * Math.max(1, recipe.batchParallels);
                eut = eut(recipe);
                try {
                    for (ItemStack s : RecipeHelper.getInputItems(recipe)) if (in.size() < MAX_STACKS && !s.isEmpty()) in.add(s.copy());
                    for (ItemStack s : RecipeHelper.getOutputItems(recipe)) if (out.size() < MAX_STACKS && !s.isEmpty()) out.add(s.copy());
                    for (FluidStack f : RecipeHelper.getInputFluids(recipe)) if (fin.size() < 4 && !f.isEmpty()) fin.add(f.copy());
                    for (FluidStack f : RecipeHelper.getOutputFluids(recipe)) if (fout.size() < 4 && !f.isEmpty()) fout.add(f.copy());
                } catch (Throwable ignored) {}
            }
        }
        if (state == MachineState.RUNNING && machine instanceof IRecipeLogicMachine rlm && rlm.getRecipeLogic() != null
                && rlm.getRecipeLogic().isSuspendAfterFinish())
            reason = Component.literal("Running; switches off after this run");
        ResourceLocation dim = machine.getLevel() == null ? new ResourceLocation("overworld") : machine.getLevel().dimension().location();
        return new MachineStatus(machine.getPos(), dim, id, item, name, state, reason, progress, duration, in, out, fin, fout,
                eut, maxV, parallels, locked, entry == null ? new MachineTracker.Stats() : entry.stats.copy(machine));
    }

    /** EU per tick a recipe takes (positive) or makes (negative) */
    private static long eut(GTRecipe recipe) {
        try {
            var eio = RecipeHelper.getRealEUtWithIO(recipe);
            EnergyStack e = eio.stack();
            return eio.isOutput() ? -e.getTotalEU() : e.getTotalEU();
        } catch (Throwable t) {
            return 0;
        }
    }

    /** the same for what a running machine does now, without building a whole snapshot */
    public static long eut(MetaMachine machine) {
        if (machine instanceof IStatusSource src) {
            try {
                IStatusSource.Report r = src.statusReport();
                if (r != null) return r.eut();
            } catch (Throwable ignored) {}
        }
        GTRecipe recipe = machine instanceof IRecipeLogicMachine rlm && rlm.getRecipeLogic() != null ? rlm.getRecipeLogic().getLastRecipe() : null;
        return recipe == null ? 0 : eut(recipe);
    }

    /** sorts a GTCEu reason into the cases the screens tell apart, by its translation keys */
    public static MachineState classify(@Nullable Component reason, MachineState fallback) {
        if (reason == null) return fallback;
        Set<String> keys = new java.util.HashSet<>();
        collectKeys(reason, keys, 0);
        String text = reason.getString().toLowerCase(java.util.Locale.ROOT);
        boolean eu = keys.stream().anyMatch(k -> k.contains("capability.eu")) || text.contains("energy") || text.contains(" eu");
        if (keys.contains("gtceu.recipe_logic.insufficient_out") || text.contains("insufficient output")) return MachineState.OUTPUT_FULL;
        if (keys.contains("gtceu.recipe_modifier.insufficient_voltage") || text.contains("voltage")) return MachineState.LOW_VOLTAGE;
        if ((keys.contains("gtceu.recipe_logic.insufficient_in") || text.contains("insufficient input")) && eu) return MachineState.NO_POWER;
        if (keys.contains("gtceu.recipe_logic.insufficient_in") || keys.contains("gtceu.recipe_logic.insufficient_fuel")
                || text.contains("insufficient")) return MachineState.NO_INPUT;
        return fallback;
    }

    private static void collectKeys(Component c, Set<String> keys, int depth) {
        if (c == null || depth > 6) return;
        if (c.getContents() instanceof TranslatableContents t) {
            keys.add(t.getKey());
            for (Object a : t.getArgs()) if (a instanceof Component ac) collectKeys(ac, keys, depth + 1);
        }
        for (Component s : c.getSiblings()) collectKeys(s, keys, depth + 1);
    }

    // ---------------------------------------------------------------- NBT

    public CompoundTag save() {
        CompoundTag t = new CompoundTag();
        t.putLong("pos", pos.asLong());
        t.putString("dim", dimension.toString());
        t.putString("id", machineId);
        t.putString("item", itemId);
        t.putString("name", Component.Serializer.toJson(name));
        t.putByte("state", (byte) state.ordinal());
        t.putString("reason", Component.Serializer.toJson(reason));
        t.putInt("p", progress);
        t.putInt("d", duration);
        t.put("in", items(inputs));
        t.put("out", items(outputs));
        t.put("fin", fluids(fluidInputs));
        t.put("fout", fluids(fluidOutputs));
        t.putLong("eut", eut);
        t.putLong("maxv", maxVoltage);
        t.putInt("par", parallels);
        if (locked != null) t.putString("lock", locked.toString());
        t.put("stats", stats.save());
        return t;
    }

    public static MachineStatus load(CompoundTag t) {
        Component name, reason;
        try {
            name = Component.Serializer.fromJson(t.getString("name"));
            reason = Component.Serializer.fromJson(t.getString("reason"));
        } catch (Exception e) {
            name = Component.literal("?");
            reason = Component.empty();
        }
        return new MachineStatus(BlockPos.of(t.getLong("pos")), new ResourceLocation(t.getString("dim")), t.getString("id"),
                t.getString("item"), name == null ? Component.literal("?") : name, MachineState.byId(t.getByte("state")),
                reason == null ? Component.empty() : reason, t.getInt("p"), t.getInt("d"),
                items(t.getList("in", Tag.TAG_COMPOUND)), items(t.getList("out", Tag.TAG_COMPOUND)),
                fluids(t.getList("fin", Tag.TAG_COMPOUND)), fluids(t.getList("fout", Tag.TAG_COMPOUND)),
                t.getLong("eut"), t.getLong("maxv"), t.getInt("par"),
                t.contains("lock") ? new ResourceLocation(t.getString("lock")) : null,
                MachineTracker.Stats.load(t.getCompound("stats")));
    }

    private static ListTag items(List<ItemStack> list) {
        ListTag l = new ListTag();
        for (ItemStack s : list) {
            CompoundTag c = new CompoundTag();
            c.putString("id", BuiltInRegistries.ITEM.getKey(s.getItem()).toString());
            c.putInt("n", s.getCount());
            // small tags only (shapes, variants): they decide what the item looks like; big ones would bloat every update
            if (s.hasTag() && s.getTag().sizeInBytes() < 4096) c.put("tag", s.getTag().copy());
            l.add(c);
        }
        return l;
    }

    private static List<ItemStack> items(ListTag l) {
        List<ItemStack> out = new ArrayList<>();
        for (int i = 0; i < l.size(); i++) {
            CompoundTag c = l.getCompound(i);
            var item = BuiltInRegistries.ITEM.get(new ResourceLocation(c.getString("id")));
            ItemStack s = new ItemStack(item);
            s.setCount(Math.max(1, c.getInt("n")));
            if (c.contains("tag")) s.setTag(c.getCompound("tag"));
            out.add(s);
        }
        return out;
    }

    private static ListTag fluids(List<FluidStack> list) {
        ListTag l = new ListTag();
        for (FluidStack f : list) {
            CompoundTag c = new CompoundTag();
            c.putString("id", BuiltInRegistries.FLUID.getKey(f.getFluid()).toString());
            c.putInt("n", f.getAmount());
            l.add(c);
        }
        return l;
    }

    private static List<FluidStack> fluids(ListTag l) {
        List<FluidStack> out = new ArrayList<>();
        for (int i = 0; i < l.size(); i++) {
            CompoundTag c = l.getCompound(i);
            var fluid = BuiltInRegistries.FLUID.get(new ResourceLocation(c.getString("id")));
            out.add(new FluidStack(fluid, Math.max(1, c.getInt("n"))));
        }
        return out;
    }

    private static boolean mufflerBlocked(MetaMachine machine) {
        if (!(machine instanceof com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController c) || !c.isFormed()) return false;
        for (var part : c.getParts())
            if (part instanceof com.gregtechceu.gtceu.api.machine.feature.multiblock.IMufflerMachine m && !m.isFrontFaceFree()) return true;
        return false;
    }
}
