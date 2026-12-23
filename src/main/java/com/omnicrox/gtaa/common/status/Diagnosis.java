package com.omnicrox.gtaa.common.status;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMaintenanceMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMufflerMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.omnicrox.gtaa.common.item.StructureScan;

import java.util.ArrayList;
import java.util.List;

/**
 * "What's wrong?" for one multiblock: everything that can stop it, worked out on the server, worst first. Each line
 * starts with a severity letter the screen colours: E = stops it, W = slows it or will stop it, I = good to know,
 * O = all fine.
 */
public final class Diagnosis {

    private Diagnosis() {}

    public static List<String> of(MetaMachine machine) {
        List<String> e = new ArrayList<>(), w = new ArrayList<>(), i = new ArrayList<>();
        IMultiController ctrl = machine instanceof IMultiController c ? c : null;
        MachineStatus st = MachineStatus.of(machine);

        if (ctrl != null && !ctrl.isFormed()) {
            try {
                StructureScan scan = StructureScan.of(ctrl);
                int missing = 0, wrong = 0;
                for (StructureScan.Spot s : scan.spots) if (s.missing()) missing++; else wrong++;
                if (missing + wrong > 0) {
                    e.add("E The structure isn't complete: " + missing + " spot" + (missing == 1 ? "" : "s") + " empty, " + wrong
                            + " with the wrong block.");
                    StructureScan.Spot first = scan.spots.get(0);
                    var p = first.pos();
                    e.add("I First one at " + p.getX() + ", " + p.getY() + ", " + p.getZ() + (first.want().isEmpty() ? ""
                            : ": wants " + first.want().getHoverName().getString()) + ".");
                    i.add("I Sneak-use the Configurator on the controller: the Structure tab lists every spot and can build them.");
                } else {
                    e.add("E The structure isn't formed. Its blocks are all there: check the hatch counts in the controller's tooltip.");
                }
            } catch (Throwable t) {
                e.add("E The structure isn't complete. Sneak-use the Configurator on the controller to see what's missing.");
            }
        } else {
            if (ctrl != null) {
                for (IMultiPart part : ctrl.getParts()) {
                    if (part instanceof IMaintenanceMachine m && m.hasMaintenanceProblems())
                        e.add("E Maintenance: " + m.getNumMaintenanceProblems() + " problem" + (m.getNumMaintenanceProblems() == 1 ? "" : "s")
                                + ". Fix them at the maintenance hatch with the tools it asks for (or use an auto-maintenance hatch).");
                    if (part instanceof IMufflerMachine mu && !mu.isFrontFaceFree())
                        e.add("E The muffler hatch is blocked: the block in front of it must be air.");
                }
            }
            if (machine instanceof IRecipeLogicMachine rlm && rlm.getRecipeLogic() != null) {
                RecipeLogic logic = rlm.getRecipeLogic();
                if (!logic.isWorkingEnabled()) {
                    MachineTracker.Entry entry = MachineTracker.entry(machine);
                    if ((entry != null && entry.powerFailed) || (logic instanceof RecipeLock.Holder h && h.gtaa$powerFailed()))
                        e.add("E It ran out of power and switched itself off. Fix the power, then switch it back on.");
                    else if (st.state() == MachineState.RUNNING) i.add("I It is switched off: it finishes this run, then stops.");
                    else if (st.state() != MachineState.STOPPED) e.add("E It is switched off: press the power button in its screen.");
                }
            }
            switch (st.state()) {
                case NO_POWER, LOW_VOLTAGE -> e.add("E " + st.reason().getString());
                case OUTPUT_FULL -> e.add("E Its outputs are full: empty the output buses or hatches, or give them somewhere to go.");
                case STOPPED -> e.add("E " + st.reason().getString());
                case NO_INPUT -> w.add("W " + st.reason().getString());
                case WAITING -> w.add("W " + st.reason().getString());
                default -> {}
            }
            if (machine instanceof WorkableElectricMultiblockMachine wm && wm.isFormed()) {
                try {
                    var energy = wm.getEnergyContainer();
                    long cap = energy == null ? 0 : energy.getEnergyCapacity();
                    if (wm.getMaxVoltage() <= 0 && !(machine instanceof IStatusSource))
                        w.add("W It gets no voltage: check its energy hatches, and that its glass tier allows them.");
                    else if (cap > 0 && energy.getEnergyStored() < cap / 50 && st.state() != MachineState.RUNNING && st.eut() >= 0)
                        w.add("W Its energy hatches are nearly empty (" + com.omnicrox.apexlib.util.ApexFormat.num(energy.getEnergyStored())
                                + " of " + com.omnicrox.apexlib.util.ApexFormat.num(cap) + " EU).");
                } catch (Throwable ignored) {}
            }
            if (st.locked() != null && st.state() != MachineState.RUNNING)
                i.add("I Its recipe is locked: it only runs that one recipe (Machine tab of the Configurator).");
            if (st.state() == MachineState.IDLE && e.isEmpty() && w.isEmpty())
                i.add("I Nothing to do: none of its recipes has all its inputs in the buses and hatches.");
        }
        List<String> out = new ArrayList<>(e);
        out.addAll(w);
        out.addAll(i);
        if (e.isEmpty() && w.isEmpty())
            out.add(0, st.state() == MachineState.RUNNING ? "O Nothing is wrong: " + lower(st.reason().getString()) + "."
                    : "O Nothing is wrong with it.");
        return out;
    }

    private static String lower(String s) {
        if (s.isEmpty()) return s;
        s = s.endsWith(".") ? s.substring(0, s.length() - 1) : s;
        return Character.toLowerCase(s.charAt(0)) + s.substring(1);
    }
}
