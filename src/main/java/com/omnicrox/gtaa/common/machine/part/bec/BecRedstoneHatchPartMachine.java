package com.omnicrox.gtaa.common.machine.part.bec;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.feature.IFancyUIMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import net.minecraft.core.Direction;

/** Base of the BEC detector hatches: a configurable comparison that drives a redstone output on every side. */
public abstract class BecRedstoneHatchPartMachine extends MultiblockPartMachine implements IFancyUIMachine {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            BecRedstoneHatchPartMachine.class, MultiblockPartMachine.MANAGED_FIELD_HOLDER);

    /** GT5U's Comparison / ComparisonWithAnalog */
    public enum Comparison {
        EQ("=") { public boolean test(long a, long b) { return a == b; } },
        NE("≠") { public boolean test(long a, long b) { return a != b; } },
        LT("<") { public boolean test(long a, long b) { return a < b; } },
        LE("≤") { public boolean test(long a, long b) { return a <= b; } },
        GT(">") { public boolean test(long a, long b) { return a > b; } },
        GE("≥") { public boolean test(long a, long b) { return a >= b; } },
        ANALOG("analog") { public boolean test(long a, long b) { return a > 0; } };

        public final String symbol;

        Comparison(String symbol) {
            this.symbol = symbol;
        }

        public abstract boolean test(long actual, long threshold);
    }

    @Persisted @DescSynced
    protected int comparison = Comparison.GE.ordinal();
    @Persisted @DescSynced
    protected long threshold = 1;
    @Persisted @DescSynced
    protected int output;

    protected BecRedstoneHatchPartMachine(IMachineBlockEntity holder) {
        super(holder);
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    public Comparison comparison() {
        return Comparison.values()[Math.max(0, Math.min(Comparison.values().length - 1, comparison))];
    }

    protected boolean allowAnalog() {
        return false;
    }

    public void cycleComparison() {
        int n = Comparison.values().length - (allowAnalog() ? 0 : 1);
        comparison = (comparison + 1) % n;
        refresh();
    }

    /** recompute the output from the current reading */
    public abstract void refresh();

    protected void setOutput(int signal) {
        signal = Math.max(0, Math.min(15, signal));
        if (signal != output) {
            output = signal;
            notifyBlockUpdate();
            updateSignal();
        }
    }

    @Override
    public boolean canShared() {
        return false;
    }

    @Override
    public boolean canConnectRedstone(Direction side) {
        return true;
    }

    @Override
    public int getOutputSignal(Direction side) {
        return output;
    }
}
