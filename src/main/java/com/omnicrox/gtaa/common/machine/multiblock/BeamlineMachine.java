package com.omnicrox.gtaa.common.machine.multiblock;

import com.gregtechceu.gtceu.api.capability.IEnergyContainer;
import com.gregtechceu.gtceu.api.capability.recipe.EURecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableFluidTank;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import com.omnicrox.gtaa.common.beamline.BeamInformation;
import com.omnicrox.gtaa.common.beamline.Particle;
import com.omnicrox.gtaa.common.machine.part.BeamHatchPartMachine;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

import java.util.ArrayList;
import java.util.List;

/**
 * What the accelerators of the beamline share (Linear Accelerator, Synchrotron). They have no recipes: once a second
 * the machine reads the beam in its input hatch, works out the beam it sends on, and from then on draws its power every
 * tick. If the power fails the beam stops.
 */
public abstract class BeamlineMachine extends WorkableElectricMultiblockMachine {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            BeamlineMachine.class, WorkableElectricMultiblockMachine.MANAGED_FIELD_HOLDER);

    /** coolant must be colder than this (K), as in the original */
    public static final int MAX_COOLANT_TEMP = 200;

    public static final int IDLE = 0, RUNNING = 1, NO_COOLANT = 2, NO_CHARGE = 3, NO_POWER = 4, LOW_FOCUS = 5,
            BAD_HATCHES = 6, LOW_VOLTAGE = 7;

    @Persisted @DescSynced protected float outEnergy;
    @Persisted @DescSynced protected int outRate;
    @Persisted @DescSynced protected int outParticle;
    @Persisted @DescSynced protected float outFocus;
    @Persisted @DescSynced protected int coolantTemp;
    @Persisted @DescSynced protected int status;
    /** EU drawn every tick while a beam is being made */
    @Persisted @DescSynced protected long drain;
    private TickableSubscription tickSub;

    public BeamlineMachine(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    @Override
    public void onStructureFormed() {
        super.onStructureFormed();
        if (!isRemote()) tickSub = subscribeServerTick(tickSub, this::beamTick);
    }

    @Override
    public void onStructureInvalid() {
        super.onStructureInvalid();
        if (tickSub != null) { tickSub.unsubscribe(); tickSub = null; }
        clear(IDLE);
    }

    protected void clear(int why) {
        outEnergy = 0; outRate = 0; outFocus = 0; drain = 0; status = why;
    }

    private void beamTick() {
        if (!isFormed()) return;
        if (drain > 0) {
            if (energyContainer == null || energyContainer.getEnergyStored() < drain) clear(NO_POWER);
            else energyContainer.removeEnergy(drain);
        }
        if (getOffsetTimer() % 20 != 0) return;
        if (!getRecipeLogic().isWorkingEnabled()) { clear(IDLE); return; }
        cycle();
    }

    /** once a second: read the input beam and set the output, the drain and the status */
    protected abstract void cycle();

    protected BeamHatchPartMachine beamHatch(IO io) {
        for (IMultiPart part : getParts())
            if (part instanceof BeamHatchPartMachine b && b.getIo() == io) return b;
        return null;
    }

    /** every energy or laser hatch of the structure */
    protected List<IEnergyContainer> energyHatches() {
        List<IEnergyContainer> out = new ArrayList<>();
        for (IMultiPart part : getParts())
            for (var list : part.getRecipeHandlers()) {
                if (!list.isValid(IO.IN)) continue;
                for (Object h : list.getCapability(EURecipeCapability.CAP))
                    if (h instanceof IEnergyContainer e && e.getInputVoltage() > 0) out.add(e);
            }
        return out;
    }

    /** true once the power for this second's first tick is there */
    protected boolean hasPower(long perTick) {
        return energyContainer != null && energyContainer.getEnergyStored() >= perTick;
    }

    /** the coolant in the input hatches: the first fluid found, as in the original */
    protected record Coolant(List<AntimatterMachineHelper.StoredFluid> fluids, FluidStack stack, Fluid warm, int temp) {

        public boolean usable(int amount) {
            return warm != null && temp <= MAX_COOLANT_TEMP && AntimatterMachineHelper.amountOf(fluids, stack.getFluid()) >= amount;
        }
    }

    protected Coolant coolant() {
        List<AntimatterMachineHelper.StoredFluid> fluids = AntimatterMachineHelper.inputFluids(this);
        if (fluids.isEmpty()) return null;
        FluidStack stack = fluids.get(0).stack();
        return new Coolant(fluids, stack, warmed(stack.getFluid()), stack.getFluid().getFluidType().getTemperature(stack));
    }

    /** uses the coolant up and returns it warm */
    protected void useCoolant(Coolant c, int amount) {
        AntimatterMachineHelper.deplete(c.fluids(), c.stack().getFluid(), amount);
        outputFluid(new FluidStack(c.warm(), amount));
        coolantTemp = c.temp();
    }

    /** what the used coolant comes back as; null: not a coolant */
    public static Fluid warmed(Fluid coolant) {
        if (coolant == GTMaterials.Oxygen.getFluid(FluidStorageKeys.LIQUID)) return GTMaterials.Oxygen.getFluid();
        if (coolant == GTMaterials.Helium.getFluid(FluidStorageKeys.LIQUID)) return GTMaterials.Helium.getFluid();
        if (coolant == GTMaterials.Nitrogen.getFluid(FluidStorageKeys.LIQUID)) return GTMaterials.Nitrogen.getFluid();
        return null;
    }

    protected void outputFluid(FluidStack stack) {
        for (IMultiPart part : getParts())
            for (var list : part.getRecipeHandlers()) {
                if (!list.isValid(IO.OUT)) continue;
                for (Object h : list.getCapability(FluidRecipeCapability.CAP))
                    if (h instanceof NotifiableFluidTank tank && tank.getHandlerIO() == IO.OUT) {
                        stack.shrink(tank.fillInternal(stack.copy(), IFluidHandler.FluidAction.EXECUTE));
                        if (stack.isEmpty()) return;
                    }
            }
    }

    protected void send(Particle particle) {
        outParticle = particle.getId();
        status = RUNNING;
        BeamHatchPartMachine out = beamHatch(IO.OUT);
        if (out != null) out.setBeam(new BeamInformation(outEnergy, outRate, particle, outFocus));
    }

    /** the lines every accelerator shows for its output beam */
    protected void beamText(List<Component> text, String verb) {
        Particle p = Particle.byId(outParticle);
        text.add(Component.literal("§a" + verb + " §6").append(Component.translatable(p.translationKey()))
                .append(Component.literal(" §7" + p.getShortName())));
        text.add(Component.literal("§7Energy: §a" + (outEnergy < 1 ? String.format("%,.2f eV", outEnergy * 1000) : String.format("%,.1f keV", outEnergy))));
        text.add(Component.literal("§7Focus: §b" + String.format("%.1f", outFocus) + "§7   Amount: §b" + outRate));
        text.add(Component.literal("§7Coolant: §b" + coolantTemp + " K§7   Power: §e" + String.format("%,d", drain) + " EU/t"));
    }

    /** for the structure test and tooling */
    public String debugStatus() {
        return "status=" + status + " out=" + outEnergy + "keV rate=" + outRate + " particle=" + outParticle + " focus=" + outFocus
                + " coolant=" + coolantTemp + "K drain=" + drain + " stored=" + (energyContainer == null ? -1 : energyContainer.getEnergyStored());
    }

    public void debugAddEnergy(long eu) {
        if (energyContainer != null) energyContainer.changeEnergy(eu);
    }
}
