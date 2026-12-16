package com.omnicrox.gtaa.common.status;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.IHasCircuitSlot;
import com.gregtechceu.gtceu.api.machine.feature.IMufflableMachine;
import com.gregtechceu.gtceu.api.machine.feature.IOverclockMachine;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.feature.IVoidable;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.common.item.IntCircuitBehaviour;


import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * A multiblock's player settings as one thing to copy and paste (the Multiblock Configurator's clipboard): batch mode,
 * voiding, overclock tier, muffling, and for the same machine type its mode, recipe lock and input bus circuit.
 */
public final class MachineSettings {

    private MachineSettings() {}

    public static CompoundTag copy(MetaMachine m) {
        CompoundTag t = new CompoundTag();
        t.putString("Machine", m.getDefinition().getId().toString());
        t.putString("Name", m.getDefinition().getBlock().getName().getString());
        if (m instanceof WorkableElectricMultiblockMachine w) {
            t.putBoolean("Batch", w.isBatchEnabled());
            t.putInt("Mode", w.getActiveRecipeType());
        }
        if (m instanceof IVoidable v) t.putInt("Voiding", v.getVoidingMode().ordinal());
        if (m instanceof IOverclockMachine o) t.putInt("Overclock", o.getOverclockTier());
        if (m instanceof IMufflableMachine mu) t.putBoolean("Muffled", mu.isMuffled());
        if (m instanceof IRecipeLogicMachine r) {
            ResourceLocation lock = RecipeLock.get(r.getRecipeLogic());
            if (lock != null) t.putString("Lock", lock.toString());
        }
        if (m instanceof IMultiController c) {
            int circuit = circuitState(c);
            if (circuit >= 0) t.putInt("Circuit", circuit);
        }
        return t;
    }

    /** true when anything was applied */
    public static boolean paste(CompoundTag t, MetaMachine m) {
        boolean same = t.getString("Machine").equals(m.getDefinition().getId().toString());
        boolean any = false;
        if (m instanceof WorkableElectricMultiblockMachine w) {
            if (t.contains("Batch")) {
                w.setBatchEnabled(t.getBoolean("Batch"));
                any = true;
            }
            if (same && t.contains("Mode") && !w.getRecipeLogic().isWorking() && t.getInt("Mode") < w.getRecipeTypes().length) {
                w.setActiveRecipeType(t.getInt("Mode"));
                any = true;
            }
        }
        if (m instanceof IVoidable v && t.contains("Voiding")) {
            IVoidable.VoidingMode[] modes = IVoidable.VoidingMode.values();
            int i = t.getInt("Voiding");
            if (i >= 0 && i < modes.length) {
                v.setVoidingMode(modes[i]);
                any = true;
            }
        }
        if (m instanceof IOverclockMachine o && t.contains("Overclock")) {
            o.setOverclockTier(Math.max(o.getMinOverclockTier(), Math.min(o.getMaxOverclockTier(), t.getInt("Overclock"))));
            any = true;
        }
        if (m instanceof IMufflableMachine mu && t.contains("Muffled")) {
            mu.setMuffled(t.getBoolean("Muffled"));
            any = true;
        }
        if (same) {
            if (t.contains("Lock")) any |= RecipeLock.lock(m, ResourceLocation.tryParse(t.getString("Lock")));
            else if (m instanceof IRecipeLogicMachine r && RecipeLock.get(r.getRecipeLogic()) != null) RecipeLock.unlock(m);
            if (t.contains("Circuit") && m instanceof IMultiController c) {
                setCircuit(c, t.getInt("Circuit"));
                any = true;
            }
        }
        if (any) MachineTracker.changed(m);
        return any;
    }

    /** -1 = no input bus takes a circuit, -2 = they differ, else the number (0 = none) */
    public static int circuitState(IMultiController c) {
        int found = -1;
        for (IMultiPart part : c.getParts()) {
            if (!(part instanceof IHasCircuitSlot cs) || !cs.isCircuitSlotEnabled() || cs.getCircuitInventory() == null
                    || cs.getCircuitInventory().getSlots() < 1) continue;
            ItemStack st = cs.getCircuitInventory().getStackInSlot(0);
            int n = IntCircuitBehaviour.isIntegratedCircuit(st) ? IntCircuitBehaviour.getCircuitConfiguration(st) : 0;
            if (found == -1) found = n;
            else if (found != n) return -2;
        }
        return found;
    }

    public static void setCircuit(IMultiController c, int n) {
        for (IMultiPart part : c.getParts()) {
            if (!(part instanceof IHasCircuitSlot cs) || !cs.isCircuitSlotEnabled() || cs.getCircuitInventory() == null
                    || cs.getCircuitInventory().getSlots() < 1) continue;
            cs.getCircuitInventory().setStackInSlot(0, n <= 0 ? ItemStack.EMPTY : IntCircuitBehaviour.stack(n));
        }
        if (c instanceof IRecipeLogicMachine r) r.getRecipeLogic().markLastRecipeDirty();
    }

    /** the team's other machines of the same type within 64 blocks (for "paste to all") */
    public static List<MetaMachine> sameNearby(ServerPlayer player, MetaMachine m) {
        List<MetaMachine> out = new ArrayList<>();
        var team = Teams.networkOfPlayer(player.getUUID());
        for (MetaMachine o : MachineTracker.machines(team)) {
            if (o == m || o.getLevel() != m.getLevel() || o.getDefinition() != m.getDefinition()) continue;
            if (o.getPos().distSqr(m.getPos()) <= 64 * 64) out.add(o);
        }
        return out;
    }
}
