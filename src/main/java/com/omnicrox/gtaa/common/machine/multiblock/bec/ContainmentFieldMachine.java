package com.omnicrox.gtaa.common.machine.multiblock.bec;

import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.gui.fancy.ConfiguratorPanel;
import com.gregtechceu.gtceu.api.gui.fancy.IFancyConfigurator;
import com.gregtechceu.gtceu.api.gui.widget.LongInputWidget;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.gregtechceu.gtceu.utils.FormattingUtil;
import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.widget.LabelWidget;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import com.omnicrox.gtaa.common.bec.BecInventory;
import com.omnicrox.gtaa.common.machine.part.bec.CondensateDetectorHatchPartMachine;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * Bose-Einstein Condensate Containment Field, ported from GT5-Unofficial ({@code MTEBECStorage}, TecTech). Holds
 * condensate for every Observation Array on its network. The field strength (set in the UI) is both the capacity in L
 * and the EU/t it draws. Overfilled, it loses a tenth of its contents every second; if it shuts down (no power, or the
 * structure breaks) everything in it is voided. Condensate Detector Hatches read what it holds.
 */
public class ContainmentFieldMachine extends BecMultiblockMachine implements BecInventory {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            ContainmentFieldMachine.class, BecMultiblockMachine.MANAGED_FIELD_HOLDER);

    @Persisted @DescSynced
    protected long fieldStrength = 1;
    @Persisted @DescSynced
    protected boolean running;
    @DescSynced
    protected long totalStored;
    protected final Object2LongOpenHashMap<Fluid> contents = new Object2LongOpenHashMap<>();
    private boolean changed = true;
    private final List<CondensateDetectorHatchPartMachine> detectors = new ArrayList<>();

    public ContainmentFieldMachine(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    public long getFieldStrength() {
        return fieldStrength;
    }

    public void setFieldStrength(long v) {
        fieldStrength = Math.max(1, v);
    }

    @Override
    protected void collectParts() {
        detectors.clear();
        for (IMultiPart p : getParts()) if (p instanceof CondensateDetectorHatchPartMachine d) detectors.add(d);
        changed = true;
    }

    @Override
    protected void becTick() {
        boolean powered = isWorkingEnabled() && drawEnergy(fieldStrength);
        if (!powered) {
            if (running) stop();
            setWorking(false);
            return;
        }
        if (!running) {
            running = true;
            changed = true;
        }
        setWorking(true);
        if (getOffsetTimer() % 20 == 0 && total() > fieldStrength) {
            // GT5U: overfilled -> each condensate keeps 9/10
            for (var e : contents.object2LongEntrySet()) e.setValue(e.getLongValue() * 9 / 10);
            contents.object2LongEntrySet().removeIf(e -> e.getLongValue() <= 0);
            changed = true;
        }
        if (changed) {
            changed = false;
            totalStored = total();
            for (CondensateDetectorHatchPartMachine d : detectors) d.updateAmount(this);
        }
    }

    private void stop() {
        running = false;
        contents.clear();
        changed = true;
        totalStored = 0;
        for (CondensateDetectorHatchPartMachine d : detectors) d.updateAmount(this);
    }

    @Override
    protected void onStopped() {
        running = false;
        contents.clear();
        totalStored = 0;
    }

    private long total() {
        long s = 0;
        for (long v : contents.values()) s += v;
        return s;
    }

    // ---------------- BecInventory ----------------

    @Override
    public Object2LongOpenHashMap<Fluid> becContents() {
        return contents;
    }

    @Override
    public double becCapacity() {
        return fieldStrength;
    }

    @Override
    public void addCondensate(Fluid condensate, long amount) {
        changed = true;
        if (!running) {
            contents.clear();
            return;
        }
        contents.addTo(condensate, amount);
    }

    @Override
    public long removeCondensate(Fluid condensate, long amount) {
        changed = true;
        if (!running) {
            contents.clear();
            return 0;
        }
        long stored = contents.getLong(condensate);
        long take = Math.min(stored, amount);
        if (take <= 0) return 0;
        if (stored - take == 0) contents.removeLong(condensate);
        else contents.put(condensate, stored - take);
        return take;
    }

    // ---------------- saving ----------------

    @Override
    public void saveCustomPersistedData(@NotNull CompoundTag tag, boolean forDrop) {
        super.saveCustomPersistedData(tag, forDrop);
        CompoundTag c = new CompoundTag();
        for (var e : contents.object2LongEntrySet()) c.putLong(BuiltInRegistries.FLUID.getKey(e.getKey()).toString(), e.getLongValue());
        tag.put("condensate", c);
    }

    @Override
    public void loadCustomPersistedData(@NotNull CompoundTag tag) {
        super.loadCustomPersistedData(tag);
        contents.clear();
        CompoundTag c = tag.getCompound("condensate");
        for (String k : c.getAllKeys()) {
            Fluid f = BuiltInRegistries.FLUID.get(new ResourceLocation(k));
            if (f != null) contents.put(f, c.getLong(k));
        }
        changed = true;
    }

    // ---------------- UI ----------------

    @Override
    public void attachConfigurators(ConfiguratorPanel panel) {
        super.attachConfigurators(panel);
        panel.attachConfigurators(new IFancyConfigurator() {

            @Override
            public Component getTitle() {
                return Component.literal("Field Strength");
            }

            @Override
            public IGuiTexture getIcon() {
                return GuiTextures.BUTTON_POWER;
            }

            @Override
            public Widget createConfigurator() {
                WidgetGroup g = new WidgetGroup(0, 0, 150, 46);
                g.addWidget(new LabelWidget(4, 4, "Capacity (L) = EU/t drawn:"));
                g.addWidget(new LongInputWidget(4, 18, 142, 20, ContainmentFieldMachine.this::getFieldStrength,
                        ContainmentFieldMachine.this::setFieldStrength).setMin(1L).setMax(Long.MAX_VALUE));
                return g;
            }
        });
    }

    @Override
    public void addDisplayText(List<Component> textList) {
        super.addDisplayText(textList);
        if (!isFormed()) return;
        textList.add(Component.literal("Field strength: " + FormattingUtil.formatNumbers(fieldStrength) + " (EU/t and L)")
                .withStyle(ChatFormatting.AQUA));
        textList.add(Component.literal("Stored: " + FormattingUtil.formatNumbers(totalStored) + " / " +
                FormattingUtil.formatNumbers(fieldStrength) + " L" + (totalStored > fieldStrength ? " (overfilled: decaying)" : ""))
                .withStyle(totalStored > fieldStrength ? ChatFormatting.RED : ChatFormatting.GRAY));
        if (!running) textList.add(Component.literal("Field down: contents are voided").withStyle(ChatFormatting.RED));
        int shown = 0;
        for (var e : contents.object2LongEntrySet()) {
            if (shown++ >= 8) break;
            textList.add(Component.literal(" ").append(new FluidStack(e.getKey(), 1).getDisplayName())
                    .append(": " + FormattingUtil.formatNumbers(e.getLongValue()) + " L").withStyle(ChatFormatting.GRAY));
        }
    }
}
