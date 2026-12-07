package com.omnicrox.gtaa.common.machine.multiblock.dsp;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.misc.EnergyContainerList;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import com.omnicrox.apexlib.compat.ApexWireless;
import com.omnicrox.apexlib.util.ApexFormat;
import com.omnicrox.gtaa.common.data.GTAAItems;
import com.omnicrox.gtaa.common.dsp.DspData;
import com.omnicrox.gtaa.common.machine.multiblock.elevator.SpaceElevatorPredicates;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;

import java.util.List;

/**
 * Dyson Sphere Module Launch Site, ported from Twist Space Technology's TST_DSPLauncher (GPL-3.0, by Nxer).
 * <ul>
 * <li>Launching a Solar Sail adds a sail to the owner's Dyson Sphere of this star system: 120 s at UHV</li>
 * <li>Launching a Small Launch Vehicle adds a node: 900 s at UXV; 99% of the time the Empty Small Launch Vehicle
 * comes back</li>
 * <li>Time / Space Elevator Motor tier. Space Warpers are used up as soon as they are put in, for 15 minutes of
 * overload each: time / (m x 30 x motor tier), m = 1 + t^(1 / (5 + 900 x 1000 / t)), t = overload seconds left</li>
 * <li>Without an energy hatch it pays the whole launch up front from the wireless EU network</li>
 * </ul>
 */
public class DspLauncherMachine extends DspMultiblockMachine {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            DspLauncherMachine.class, DspMultiblockMachine.MANAGED_FIELD_HOLDER);

    public static final int SAIL_TICKS = 120 * 20;
    public static final int NODE_TICKS = 900 * 20;
    public static final long SAIL_EUT = GTValues.VA[GTValues.UHV];
    public static final long NODE_EUT = GTValues.VA[GTValues.UXV];
    public static final int WARPER_SECONDS = 900;
    public static final int OVERLOAD_MULTIPLIER = 30;
    public static final int OVERLOAD_PARAMETER = 1000;

    /** 0 idle, 1 sail, 2 node */
    @Persisted @DescSynced private int launching;
    @Persisted @DescSynced private int progress;
    @Persisted @DescSynced private int maxProgress;
    @Persisted private long eut;
    @Persisted private boolean paidUpFront;
    @Persisted private boolean pendingEmptyVehicle;
    @Persisted @DescSynced private long overloadTicks;
    @DescSynced private int motorTier;
    @DescSynced private boolean wireless;
    @DescSynced private String problem = "";

    public DspLauncherMachine(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    @Override
    public void onStructureFormed() {
        super.onStructureFormed();
        motorTier = getMultiblockState().getMatchContext().getOrDefault(SpaceElevatorPredicates.CTX_MOTOR, 0);
        EnergyContainerList e = getEnergyContainer();
        wireless = e == null || e.getEnergyCapacity() <= 0;
    }

    public double speedUp() {
        if (overloadTicks < 1) return Math.max(1, motorTier);
        long s = overloadTicks / 20;
        if (s <= 1) return OVERLOAD_MULTIPLIER;
        double i = 1.0 / (5.0 + 900.0 * OVERLOAD_PARAMETER / s);
        double m = 1.0 + Math.pow(s, i);
        return m * OVERLOAD_MULTIPLIER * Math.max(1, motorTier);
    }

    @Override
    protected void dspTick() {
        if (overloadTicks > 0) overloadTicks--;
        long t = getOffsetTimer();
        if (t % 20 == 0) {
            syncSphere(sphere(), "");
            long warpers = count(GTAAItems.SPACE_WARPER.get());
            if (warpers > 0) overloadTicks += 20L * WARPER_SECONDS * take(GTAAItems.SPACE_WARPER.get(), warpers);
        }
        if (pendingEmptyVehicle && output(GTAAItems.EMPTY_SMALL_LAUNCH_VEHICLE.get(), 1) == 1) pendingEmptyVehicle = false;

        if (launching == 0) {
            setWorking(false);
            if (t % 20 == 0 && enabled() && !pendingEmptyVehicle) tryStart();
            return;
        }
        if (!paidUpFront) {
            EnergyContainerList e = getEnergyContainer();
            if (e == null || e.getEnergyStored() < eut) {
                problem = "Not enough energy: needs " + ApexFormat.num(eut) + " EU/t";
                setWorking(false);
                return;
            }
            e.changeEnergy(-eut);
        }
        problem = "";
        setWorking(true);
        if (++progress >= maxProgress) finish();
    }

    private void tryStart() {
        if (getOwnerUUID() == null) {
            problem = "This controller has no owner: break and place it yourself";
            return;
        }
        int kind;
        if (count(GTAAItems.SOLAR_SAIL.get()) > 0) kind = 1;
        else if (count(GTAAItems.SMALL_LAUNCH_VEHICLE.get()) > 0) kind = 2;
        else {
            problem = "";
            return;
        }
        int ticks = kind == 1 ? SAIL_TICKS : NODE_TICKS;
        long need = kind == 1 ? SAIL_EUT : NODE_EUT;
        if (wireless) {
            long total = need * ticks;
            if (ApexWireless.drawEU(getOwnerUUID(), total) < total) {
                problem = "Not enough EU in the wireless network: needs " + ApexFormat.num(total) + " EU";
                return;
            }
            paidUpFront = true;
        } else {
            EnergyContainerList e = getEnergyContainer();
            long max = e == null ? 0 : e.getInputVoltage() * e.getInputAmperage();
            if (max < need) {
                problem = "Energy hatches too weak: needs " + ApexFormat.num(need) + " EU/t";
                return;
            }
            paidUpFront = false;
        }
        var server = ((ServerLevel) getLevel()).getServer();
        DspData.Sphere s = sphere();
        if (kind == 1) {
            take(GTAAItems.SOLAR_SAIL.get(), 1);
            DspData.addSails(server, s, 1);
        } else {
            take(GTAAItems.SMALL_LAUNCH_VEHICLE.get(), 1);
            DspData.addNodes(server, s, 1);
        }
        launching = kind;
        eut = need;
        progress = 0;
        maxProgress = (int) Math.max(1, ticks / speedUp());
        syncSphere(s, "");
        problem = "";
        setWorking(true);
    }

    private void finish() {
        if (launching == 2 && getLevel().getRandom().nextInt(100) != 0) pendingEmptyVehicle = true;
        launching = 0;
        progress = maxProgress = 0;
        eut = 0;
        paidUpFront = false;
    }

    @Override
    protected void addDspText(List<Component> textList) {
        textList.add(Component.literal("Motor tier: " + motorTier + (wireless ? ", using the wireless EU network" : ""))
                .withStyle(ChatFormatting.GRAY));
        if (overloadTicks > 0)
            textList.add(Component.literal("Overload: " + ApexFormat.num(overloadTicks / 20) + " s left").withStyle(ChatFormatting.LIGHT_PURPLE));
        textList.add(Component.literal("Launch speed: ×" + String.format("%.2f", speedUp())).withStyle(ChatFormatting.GRAY));
        if (launching != 0)
            textList.add(Component.literal("Launching " + (launching == 1 ? "a Solar Sail" : "a Small Launch Vehicle") + ": " +
                    (progress * 100L / Math.max(1, maxProgress)) + "% (" + ApexFormat.num((maxProgress - progress) / 20) + " s left)")
                    .withStyle(ChatFormatting.GREEN));
        addSphereText(textList);
        if (!problem.isEmpty()) textList.add(Component.literal(problem).withStyle(ChatFormatting.RED));
    }
}
