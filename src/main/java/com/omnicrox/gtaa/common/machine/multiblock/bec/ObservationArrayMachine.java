package com.omnicrox.gtaa.common.machine.multiblock.bec;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.gregtechceu.gtceu.utils.FormattingUtil;
import com.omnicrox.gtaa.common.bec.BecNetwork;
import com.omnicrox.gtaa.common.bec.NaniteTier;
import com.omnicrox.gtaa.common.machine.part.bec.LosHatchPartMachine;
import com.omnicrox.gtaa.common.machine.part.bec.NaniteBusPartMachine;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Bose-Einstein Condensate Observation Array, ported from GT5-Unofficial ({@code MTEBECAssembler}, TecTech). Supplies
 * nanites, power and condensate to the Teleportation Nodes linked to it through Line-of-Sight Connector Hatches.
 * Nanites sit in Nanite Containment Buses; mixed kinds count as the lowest tier present, and at most 30,720 are used.
 * A node that asks for more power than the array can give stalls.
 */
public class ObservationArrayMachine extends BecMultiblockMachine {

    public static final int MAX_NANITES = 30720;

    private final List<NaniteBusPartMachine> naniteBuses = new ArrayList<>();
    private final List<LosHatchPartMachine> losHatches = new ArrayList<>();
    private boolean nanitesDirty = true;
    @Nullable
    private NaniteTier naniteTier;
    private int availableNanites;
    private long lastDrawn;

    public ObservationArrayMachine(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
    }

    @Override
    protected void collectParts() {
        naniteBuses.clear();
        losHatches.clear();
        for (IMultiPart p : getParts()) {
            if (p instanceof NaniteBusPartMachine n) naniteBuses.add(n);
            else if (p instanceof LosHatchPartMachine l) losHatches.add(l);
        }
        nanitesDirty = true;
    }

    public void markNanitesDirty() {
        nanitesDirty = true;
    }

    private void updateNanites() {
        if (!nanitesDirty) return;
        nanitesDirty = false;
        naniteTier = null;
        long count = 0;
        for (NaniteBusPartMachine bus : naniteBuses) {
            NaniteTier t = bus.getTier();
            int n = bus.getNanites().getCount();
            if (t == null || n <= 0) continue;
            if (naniteTier == null || t.ordinal() < naniteTier.ordinal()) naniteTier = t;
            count += n;
        }
        availableNanites = (int) Math.min(MAX_NANITES, count);
    }

    @Nullable
    public NaniteTier getNaniteTier() {
        updateNanites();
        return naniteTier;
    }

    public int getAvailableNanites() {
        updateNanites();
        return availableNanites;
    }

    /** the array is up: formed and switched on */
    public boolean isOnline() {
        return isFormed() && isWorkingEnabled();
    }

    public List<TeleportationNodeMachine> nodes() {
        List<TeleportationNodeMachine> out = new ArrayList<>();
        for (LosHatchPartMachine los : losHatches) {
            LosHatchPartMachine other = los.getConnectedHatch();
            if (other != null && other.owner() instanceof TeleportationNodeMachine n && !out.contains(n)) out.add(n);
        }
        return out;
    }

    @Override
    protected void becTick() {
        List<TeleportationNodeMachine> nodes = nodes();
        long budget = isOnline() ? maxInputEu() : 0;
        long total = 0;
        List<TeleportationNodeMachine> powered = new ArrayList<>();
        for (TeleportationNodeMachine node : nodes) {
            node.setPowered(false);
            long request = node.getAssemblerEUt();
            if (request <= 0 || budget < request) continue;
            budget -= request;
            total += request;
            powered.add(node);
        }
        if (total > 0 && !drawEnergy(total)) powered.clear();
        for (TeleportationNodeMachine node : powered) node.setPowered(true);
        lastDrawn = powered.isEmpty() ? 0 : total;
        setWorking(isOnline() && !nodes.isEmpty());
    }

    public long drainCondensate(Fluid condensate, long amount) {
        return BecNetwork.drain(this, condensate, amount);
    }

    public int getSlowdowns(Collection<Fluid> wanted) {
        return BecNetwork.slowdowns(this, wanted);
    }

    @Override
    public void addDisplayText(List<Component> textList) {
        super.addDisplayText(textList);
        if (!isFormed()) return;
        NaniteTier t = getNaniteTier();
        textList.add(Component.literal("Nanites: " + (t == null ? "none" : FormattingUtil.formatNumbers(getAvailableNanites()) +
                " x " + t.displayName + " (tier " + t.tier + ")")).withStyle(t == null ? ChatFormatting.RED : ChatFormatting.AQUA));
        textList.add(Component.literal("Linked nodes: " + nodes().size() + ", drawing " + FormattingUtil.formatNumbers(lastDrawn) + " EU/t")
                .withStyle(ChatFormatting.GRAY));
        var stored = BecNetwork.storedAll(this);
        textList.add(Component.literal("Condensate in reach: " + stored.size() + " kind(s)").withStyle(ChatFormatting.GRAY));
        int shown = 0;
        for (var e : stored.object2LongEntrySet()) {
            if (shown++ >= 6) break;
            textList.add(Component.literal(" ").append(new net.minecraftforge.fluids.FluidStack(e.getKey(), 1).getDisplayName())
                    .append(": " + FormattingUtil.formatNumbers(e.getLongValue()) + " L").withStyle(ChatFormatting.GRAY));
        }
    }
}
