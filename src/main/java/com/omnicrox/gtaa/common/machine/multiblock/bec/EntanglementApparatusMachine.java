package com.omnicrox.gtaa.common.machine.multiblock.bec;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableFluidTank;
import com.gregtechceu.gtceu.utils.FormattingUtil;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import com.omnicrox.apexlib.multiblock.ApexHatches;
import com.omnicrox.gtaa.common.bec.BecNetwork;
import com.omnicrox.gtaa.common.bec.CondensateType;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Bose-Einstein Condensate Entanglement Apparatus, ported from GT5-Unofficial ({@code MTEBECGenerator}, TecTech).
 * Turns fluids into entangled condensate and puts it into the BEC network's Containment Fields (even when they are full:
 * the overflow decays there). Complex parallels: it takes every condensate source in its input hatches at once and
 * shares the available EU/t between them, as much as the inputs allow; the operation lasts as long as the longest of
 * the condensates being made.
 */
public class EntanglementApparatusMachine extends BecMultiblockMachine {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            EntanglementApparatusMachine.class, BecMultiblockMachine.MANAGED_FIELD_HOLDER);

    @Persisted @DescSynced
    protected int progress, maxProgress;
    @Persisted @DescSynced
    protected long eut;
    /** what the running operation will put into the network */
    protected final Map<Fluid, Long> outputs = new LinkedHashMap<>();

    public EntanglementApparatusMachine(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    @Override
    protected void becTick() {
        if (maxProgress > 0) {
            if (drawEnergy(eut)) progress++;
            setWorking(true);
            if (progress >= maxProgress) {
                outputs.forEach((f, amount) -> BecNetwork.inject(this, f, amount));
                outputs.clear();
                progress = maxProgress = 0;
                eut = 0;
            }
            return;
        }
        setWorking(false);
        if (getOffsetTimer() % 20 == 0 && isWorkingEnabled()) tryStart();
    }

    private record Candidate(CondensateType type, Fluid fluid, int perParallel, long eut, int maxByInput) {}

    private void tryStart() {
        long maxPower = maxInputEu();
        if (maxPower <= 0) return;
        Map<Fluid, Long> combined = new LinkedHashMap<>();
        for (NotifiableFluidTank tank : ApexHatches.fluidTanks(this, IO.IN))
            for (int t = 0; t < tank.getTanks(); t++) {
                FluidStack s = tank.getFluidInTank(t);
                if (!s.isEmpty()) combined.merge(s.getFluid(), (long) s.getAmount(), Long::sum);
            }
        List<Candidate> candidates = new ArrayList<>();
        for (var e : combined.entrySet()) {
            CondensateType type = CondensateType.bySource(e.getKey());
            if (type == null || type.entangledFluid() == null) continue;
            long max = e.getValue() / type.unit;
            if (max <= 0) continue;
            candidates.add(new Candidate(type, e.getKey(), type.unit, GTValues.VA[type.voltageTier], (int) Math.min(Integer.MAX_VALUE, max)));
        }
        if (candidates.isEmpty()) return;
        // GT5U: share the power out evenly, cheapest first, then hand out what is left
        candidates.sort(Comparator.comparingDouble(c -> (double) c.maxByInput * c.eut));
        int[] parallels = new int[candidates.size()];
        double power = maxPower;
        for (int i = 0; i < candidates.size(); i++) {
            Candidate c = candidates.get(i);
            double share = power / (candidates.size() - i);
            parallels[i] = (int) Math.min(c.maxByInput, share / c.eut);
            power -= (double) parallels[i] * c.eut;
        }
        for (int i = 0; i < candidates.size(); i++) {
            Candidate c = candidates.get(i);
            int added = (int) Math.min(c.maxByInput - parallels[i], power / c.eut);
            if (added <= 0) continue;
            parallels[i] += added;
            power -= (double) added * c.eut;
        }
        long totalEut = 0;
        int duration = 0;
        for (int i = 0; i < candidates.size(); i++) {
            Candidate c = candidates.get(i);
            if (parallels[i] <= 0) continue;
            long drained = drain(c.fluid, (long) parallels[i] * c.perParallel);
            int actual = (int) (drained / c.perParallel);
            if (actual <= 0) continue;
            outputs.merge(c.type.entangledFluid(), (long) actual * c.type.unit, Long::sum);
            totalEut += (long) actual * c.eut;
            duration = Math.max(duration, c.type.duration);
        }
        if (outputs.isEmpty() || duration <= 0) {
            outputs.clear();
            return;
        }
        progress = 0;
        maxProgress = duration;
        eut = totalEut;
        setWorking(true);
    }

    /** drains a whole number of units' worth of the fluid from the input hatches */
    private long drain(Fluid fluid, long amount) {
        long done = 0;
        for (NotifiableFluidTank tank : ApexHatches.fluidTanks(this, IO.IN)) {
            for (int t = 0; t < tank.getTanks() && done < amount; t++) {
                FluidStack in = tank.getFluidInTank(t);
                if (in.isEmpty() || in.getFluid() != fluid) continue;
                int want = (int) Math.min(Integer.MAX_VALUE, amount - done);
                done += tank.getStorages()[t].drain(want, IFluidHandler.FluidAction.EXECUTE).getAmount();
            }
            if (done >= amount) break;
        }
        return done;
    }

    @Override
    protected void onStopped() {
        outputs.clear();
        progress = maxProgress = 0;
        eut = 0;
    }

    // ---------------- saving ----------------

    @Override
    public void saveCustomPersistedData(@NotNull CompoundTag tag, boolean forDrop) {
        super.saveCustomPersistedData(tag, forDrop);
        CompoundTag out = new CompoundTag();
        outputs.forEach((f, a) -> out.putLong(BuiltInRegistries.FLUID.getKey(f).toString(), a));
        tag.put("becOutputs", out);
    }

    @Override
    public void loadCustomPersistedData(@NotNull CompoundTag tag) {
        super.loadCustomPersistedData(tag);
        outputs.clear();
        CompoundTag out = tag.getCompound("becOutputs");
        for (String k : out.getAllKeys()) {
            Fluid f = BuiltInRegistries.FLUID.get(new ResourceLocation(k));
            if (f != null) outputs.put(f, out.getLong(k));
        }
    }

    // ---------------- display ----------------

    @Override
    public void addDisplayText(List<Component> textList) {
        super.addDisplayText(textList);
        if (!isFormed()) return;
        int storages = 0;
        for (var n : BecNetwork.reachable(this)) if (n instanceof com.omnicrox.gtaa.common.bec.BecInventory) storages++;
        textList.add(Component.literal("BEC network: " + storages + " containment field(s) reachable")
                .withStyle(storages == 0 ? ChatFormatting.RED : ChatFormatting.AQUA));
        if (maxProgress > 0) {
            textList.add(Component.literal(String.format("Entangling: %d / %d s, %s EU/t", progress / 20, maxProgress / 20,
                    FormattingUtil.formatNumbers(eut))).withStyle(ChatFormatting.GRAY));
            outputs.forEach((f, a) -> textList.add(Component.literal(" ").append(new FluidStack(f, 1).getDisplayName())
                    .append(": " + FormattingUtil.formatNumbers(a) + " L").withStyle(ChatFormatting.GRAY)));
        }
    }
}
