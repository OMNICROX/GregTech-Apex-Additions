package com.omnicrox.gtaa.common.status;

import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.block.ICoilType;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;
import com.gregtechceu.gtceu.api.machine.multiblock.CoilWorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;

/**
 * The few numbers a look at a multiblock controller needs (Jade's lines): its state and why, progress, parallels and
 * coil heat. Worked out on the server from {@link MachineStatus} (the same state the screens and alerts show) and
 * written into a small tag; kept free of Jade so tests and other overlays can use it.
 */
public final class MachineInfo {

    private MachineInfo() {}

    public static final String KEY = "gtaa_status";

    /** whether the machine gets lines at all: GregTech multiblock controllers only (GTAA's and GTCEu's) */
    public static boolean applies(MetaMachine machine) {
        return machine instanceof IMultiController;
    }

    /** writes the tag for one controller; nothing for other machines */
    public static void write(CompoundTag into, MetaMachine machine) {
        if (!applies(machine)) return;
        IMultiController ctrl = (IMultiController) machine;
        CompoundTag t = new CompoundTag();
        if (!ctrl.isFormed()) {
            // GregTech's own line says the structure is incomplete; nothing to add
            t.putByte("s", (byte) MachineState.UNFORMED.ordinal());
            into.put(KEY, t);
            return;
        }
        MachineStatus st = MachineStatus.of(machine);
        t.putByte("s", (byte) st.state().ordinal());
        if (st.state() != MachineState.RUNNING || !st.reason().getString().equals("Running"))
            t.putString("r", Component.Serializer.toJson(st.reason()));
        if (st.duration() > 0) {
            t.putInt("p", st.progress());
            t.putInt("d", st.duration());
        }
        if (st.parallels() > 1) t.putInt("par", st.parallels());
        if (machine instanceof CoilWorkableElectricMultiblockMachine coil) {
            try {
                ICoilType type = coil.getCoilType();
                if (type != null) {
                    t.putInt("coil", type.getCoilTemperature());
                    var block = GTCEuAPI.HEATING_COILS.get(type);
                    t.putString("coilName", Component.Serializer.toJson(block != null ? block.get().getName()
                            : Component.literal(type.getName())));
                    // GregTech's blast furnace rule: +100 K for every voltage tier above MV
                    if (runsBlast(machine))
                        t.putInt("heat", type.getCoilTemperature() + 100 * Math.max(0, coil.getTier() - GTValues.MV));
                }
            } catch (Throwable ignored) {}
        }
        into.put(KEY, t);
    }

    private static boolean runsBlast(MetaMachine machine) {
        GTRecipeType[] types = machine.getDefinition().getRecipeTypes();
        if (types == null) return false;
        for (GTRecipeType type : types) if (type == GTRecipeTypes.BLAST_RECIPES) return true;
        return false;
    }

    /** the tag written by {@link #write}, read back */
    public record Data(MachineState state, Component reason, int progress, int duration, int parallels, int coil,
                       Component coilName, int heat) {

        public static Data read(CompoundTag from) {
            if (from == null || !from.contains(KEY)) return null;
            CompoundTag t = from.getCompound(KEY);
            return new Data(MachineState.byId(t.getByte("s")), json(t, "r"), t.getInt("p"), t.getInt("d"),
                    Math.max(1, t.getInt("par")), t.getInt("coil"), json(t, "coilName"), t.getInt("heat"));
        }

        private static Component json(CompoundTag t, String key) {
            if (!t.contains(key)) return null;
            try {
                return Component.Serializer.fromJson(t.getString(key));
            } catch (Exception e) {
                return null;
            }
        }
    }
}
