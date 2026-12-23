package com.omnicrox.gtaa.common.status;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Recipe lock (GTNH's "lock to single recipe"): a locked machine only ever tries that one recipe, so it can't pick up
 * the wrong one from shared inputs, and it skips GTCEu's recipe search entirely (faster on busy buses). Stored in the
 * RecipeLogic's saved data by {@code RecipeLogicTrackMixin}.
 */
public final class RecipeLock {

    private RecipeLock() {}

    /** what the mixin adds to RecipeLogic */
    public interface Holder {
        @Nullable
        ResourceLocation gtaa$lock();

        void gtaa$setLock(@Nullable ResourceLocation id);

        @Nullable
        GTRecipe gtaa$lockedRecipe();

        void gtaa$setLockedRecipe(@Nullable GTRecipe recipe);

        /** the recipe it runs, else the last one it finished */
        @Nullable
        ResourceLocation gtaa$lastRun();

        /** GTCEu suspended it for lack of power (saved with the machine) */
        boolean gtaa$powerFailed();
    }

    /** what "lock" would lock to right now */
    @Nullable
    public static ResourceLocation current(@Nullable RecipeLogic logic) {
        return logic instanceof Holder h ? h.gtaa$lastRun() : null;
    }

    private static final Map<Class<?>, Boolean> SUPPORTED = new ConcurrentHashMap<>();

    @Nullable
    public static ResourceLocation get(@Nullable RecipeLogic logic) {
        return logic instanceof Holder h ? h.gtaa$lock() : null;
    }

    /** machines that build their recipes themselves (raw recipes) can't be locked */
    public static boolean supported(@Nullable RecipeLogic logic) {
        if (!(logic instanceof Holder)) return false;
        return SUPPORTED.computeIfAbsent(logic.getClass(), c -> {
            try {
                return c.getMethod("searchRecipe").getDeclaringClass() == RecipeLogic.class;
            } catch (Throwable t) {
                return false;
            }
        });
    }

    public static boolean supported(MetaMachine machine) {
        return machine instanceof IRecipeLogicMachine r && supported(r.getRecipeLogic());
    }

    /** locks to the recipe it runs (or ran last); false when there is none or it isn't a stored recipe */
    public static boolean lockCurrent(MetaMachine machine) {
        if (!(machine instanceof IRecipeLogicMachine rlm) || !supported(rlm.getRecipeLogic())) return false;
        ResourceLocation id = current(rlm.getRecipeLogic());
        return id != null && lock(machine, id);
    }

    public static boolean lock(MetaMachine machine, @Nullable ResourceLocation id) {
        if (!(machine instanceof IRecipeLogicMachine rlm) || !(rlm.getRecipeLogic() instanceof Holder h)) return false;
        if (id == null) {
            h.gtaa$setLock(null);
            h.gtaa$setLockedRecipe(null);
        } else {
            GTRecipe r = find(machine.getLevel(), id, rlm);
            if (r == null) return false;
            h.gtaa$setLock(id);
            h.gtaa$setLockedRecipe(r);
        }
        rlm.getRecipeLogic().markLastRecipeDirty();
        rlm.getRecipeLogic().updateTickSubscription();
        machine.markDirty();
        MachineTracker.changed(machine);
        return true;
    }

    public static void unlock(MetaMachine machine) {
        lock(machine, null);
    }

    /** the stored recipe with that id, if this machine can run its type */
    @Nullable
    public static GTRecipe find(@Nullable Level level, ResourceLocation id, IRecipeLogicMachine machine) {
        if (level == null) return null;
        var r = level.getRecipeManager().byKey(id).orElse(null);
        if (!(r instanceof GTRecipe gt)) return null;
        for (GTRecipeType type : machine.getRecipeTypes()) if (type == gt.recipeType) return gt;
        return null;
    }

    /** the name players see: the recipe's first output, else its id */
    public static String describe(@Nullable Level level, @Nullable ResourceLocation id) {
        if (id == null) return "none";
        if (level != null && level.getRecipeManager().byKey(id).orElse(null) instanceof GTRecipe gt) {
            var outs = com.gregtechceu.gtceu.api.recipe.RecipeHelper.getOutputItems(gt);
            if (!outs.isEmpty()) return outs.get(0).getHoverName().getString();
            var fl = com.gregtechceu.gtceu.api.recipe.RecipeHelper.getOutputFluids(gt);
            if (!fl.isEmpty()) return fl.get(0).getDisplayName().getString();
        }
        return id.getPath();
    }
}
