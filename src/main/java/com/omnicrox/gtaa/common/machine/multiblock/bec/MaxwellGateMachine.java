package com.omnicrox.gtaa.common.machine.multiblock.bec;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.gui.fancy.ConfiguratorPanel;
import com.gregtechceu.gtceu.api.gui.fancy.IFancyConfigurator;
import com.gregtechceu.gtceu.api.gui.widget.PhantomFluidWidget;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableFluidTank;
import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.widget.LabelWidget;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import com.omnicrox.apexlib.multiblock.ApexHatches;
import com.omnicrox.gtaa.common.bec.BecNetwork;
import com.omnicrox.gtaa.common.bec.CondensateType;
import com.omnicrox.gtaa.common.machine.part.bec.BecHatchPartMachine;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Bose-Einstein Condensate Maxwell Gate, ported from GT5-Unofficial ({@code MTEBECDiode}, TecTech). Condensate on the
 * network of its input (left) hatch is exposed to the network of its output (right) hatch, not the other way round:
 * an Entanglement Apparatus on the right can only push to the left, an Observation Array on the right can pull from the
 * left. One filter slot per condensate type (none set = everything passes); fluid input hatches override the filters
 * with the condensates of the fluids they hold. Draws 1A UIV while running; a stopped gate blocks the network.
 */
public class MaxwellGateMachine extends BecMultiblockMachine {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            MaxwellGateMachine.class, BecMultiblockMachine.MANAGED_FIELD_HOLDER);

    /** match-context key holding the position of the input BEC Hatch (the structure's '1') */
    public static final String INPUT_CTX = "bec_gate_input";

    /** filter condensate registry names ("" = empty slot), saved by hand */
    protected final String[] filters = new String[CondensateType.VALUES.length];
    @DescSynced
    protected boolean running;
    private BecHatchPartMachine inputHatch;

    public MaxwellGateMachine(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
        java.util.Arrays.fill(filters, "");
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    @Override
    protected void collectParts() {
        inputHatch = null;
        Object o = getMultiblockState().getMatchContext().get(INPUT_CTX);
        if (o instanceof Set<?> set)
            for (BecHatchPartMachine h : becHatches) if (set.contains(h.getPos().asLong())) inputHatch = h;
    }

    @Override
    protected void becTick() {
        boolean now = isWorkingEnabled() && drawEnergy(GTValues.VA[GTValues.UIV]);
        if (now != running) {
            running = now;
            BecNetwork.invalidate();
        }
        setWorking(running);
        if (getOffsetTimer() % 20 == 0) deriveFiltersFromHatches();
    }

    @Override
    protected void onStopped() {
        if (running) BecNetwork.invalidate();
        running = false;
    }

    /** GT5U: fluids in the input hatches set the filters (their source or entangled condensate) */
    private void deriveFiltersFromHatches() {
        List<NotifiableFluidTank> tanks = ApexHatches.fluidTanks(this, IO.IN);
        if (tanks.isEmpty()) return;
        Set<CondensateType> present = new LinkedHashSet<>();
        for (NotifiableFluidTank tank : tanks)
            for (int t = 0; t < tank.getTanks(); t++) {
                FluidStack s = tank.getFluidInTank(t);
                if (s.isEmpty()) continue;
                CondensateType type = CondensateType.bySource(s.getFluid());
                if (type == null) type = CondensateType.byEntangled(s.getFluid());
                if (type != null) present.add(type);
            }
        int slot = 0;
        boolean changed = false;
        for (CondensateType type : present) {
            String id = BuiltInRegistries.FLUID.getKey(type.entangledFluid()).toString();
            if (!filters[slot].equals(id)) { filters[slot] = id; changed = true; }
            slot++;
        }
        for (; slot < filters.length; slot++) if (!filters[slot].isEmpty()) { filters[slot] = ""; changed = true; }
        if (changed) BecNetwork.invalidate();
    }

    private Fluid filterAt(int i) {
        if (filters[i] == null || filters[i].isEmpty()) return Fluids.EMPTY;
        Fluid f = BuiltInRegistries.FLUID.get(new ResourceLocation(filters[i]));
        return f == null ? Fluids.EMPTY : f;
    }

    // ---------------- network ----------------

    @Override
    public List<BecHatchPartMachine> routingSeeds() {
        return running && inputHatch != null ? List.of(inputHatch) : List.of();
    }

    @Override
    public boolean isRoutingNode() {
        return running;
    }

    @Override
    public boolean allowsCondensate(Fluid condensate) {
        boolean hasFilter = false;
        for (int i = 0; i < filters.length; i++) {
            Fluid f = filterAt(i);
            if (f == Fluids.EMPTY) continue;
            if (f == condensate) return true;
            hasFilter = true;
        }
        return !hasFilter;
    }

    // ---------------- UI ----------------

    @Override
    public void attachConfigurators(ConfiguratorPanel panel) {
        super.attachConfigurators(panel);
        panel.attachConfigurators(new IFancyConfigurator() {

            @Override
            public Component getTitle() {
                return Component.literal("Condensate Filters");
            }

            @Override
            public IGuiTexture getIcon() {
                return GuiTextures.BUTTON_ITEM_OUTPUT;
            }

            @Override
            public Widget createConfigurator() {
                int n = filters.length;
                WidgetGroup g = new WidgetGroup(0, 0, 4 + 7 * 20, 16 + ((n + 6) / 7) * 20);
                g.addWidget(new LabelWidget(4, 2, "None set = all pass"));
                for (int i = 0; i < n; i++) {
                    final int slot = i;
                    g.addWidget(new PhantomFluidWidget(null, 0, 4 + (i % 7) * 20, 14 + (i / 7) * 20, 18, 18,
                            () -> filterAt(slot) == Fluids.EMPTY ? FluidStack.EMPTY : new FluidStack(filterAt(slot), 1),
                            fs -> {
                                filters[slot] = fs == null || fs.isEmpty() ? "" : BuiltInRegistries.FLUID.getKey(fs.getFluid()).toString();
                                BecNetwork.invalidate();
                            }).setShowAmount(false).setBackground(GuiTextures.FLUID_SLOT));
                }
                return g;
            }
        });
    }

    @Override
    public void addDisplayText(List<Component> textList) {
        super.addDisplayText(textList);
        if (!isFormed()) return;
        textList.add(Component.literal(running ? "Gate open (1A UIV)" : "Gate closed: no power, the network is blocked here")
                .withStyle(running ? ChatFormatting.AQUA : ChatFormatting.RED));
        if (inputHatch == null) textList.add(Component.literal("No input BEC Hatch found").withStyle(ChatFormatting.RED));
        List<String> names = new ArrayList<>();
        for (int i = 0; i < filters.length; i++) if (filterAt(i) != Fluids.EMPTY)
            names.add(new FluidStack(filterAt(i), 1).getDisplayName().getString());
        textList.add(Component.literal("Filters: " + (names.isEmpty() ? "none (everything passes)" : String.join(", ", names)))
                .withStyle(ChatFormatting.GRAY));
    }

    /** structure predicate for the input hatch: a BEC Hatch whose position is remembered */
    public static boolean recordInput(com.gregtechceu.gtceu.api.pattern.MultiblockState state) {
        if (!(com.gregtechceu.gtceu.api.machine.MetaMachine.getMachine(state.getWorld(), state.getPos()) instanceof BecHatchPartMachine)) return false;
        Set<Long> set = state.getMatchContext().getOrPut(INPUT_CTX, new java.util.HashSet<Long>());
        set.add(state.getPos().asLong());
        return true;
    }

    @Override
    public void saveCustomPersistedData(@org.jetbrains.annotations.NotNull net.minecraft.nbt.CompoundTag tag, boolean forDrop) {
        super.saveCustomPersistedData(tag, forDrop);
        tag.putString("becFilters", String.join(";", filters));
    }

    @Override
    public void loadCustomPersistedData(@org.jetbrains.annotations.NotNull net.minecraft.nbt.CompoundTag tag) {
        super.loadCustomPersistedData(tag);
        java.util.Arrays.fill(filters, "");
        String[] parts = tag.getString("becFilters").split(";", -1);
        for (int i = 0; i < parts.length && i < filters.length; i++) filters[i] = parts[i];
    }
}
