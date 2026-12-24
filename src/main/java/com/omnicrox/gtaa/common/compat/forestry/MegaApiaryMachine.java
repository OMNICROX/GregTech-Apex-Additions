package com.omnicrox.gtaa.common.compat.forestry;

import com.google.common.collect.Iterators;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableItemStackHandler;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.pattern.TraceabilityPredicate;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;
import com.lowdragmc.lowdraglib.utils.BlockInfo;
import com.omnicrox.apexlib.util.ApexFormat;
import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.common.data.GTAAModdedTypes;
import forestry.api.apiculture.genetics.IBee;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * kubatech's Industrial Apicultural Acclimatiser and Drone Domestication Station ("Mega Apiary",
 * kubatech.tileentity.gregtech.multiblock.MTEMegaIndustrialApiary). Screwdriver: Input (queens from the input buses
 * into its storage) / Output (back into the output buses) / Operating; sneak + screwdriver with an empty storage: Normal /
 * Swarmer. Normal: one queen per LuV amp of its energy hatches (total EU/t / V[LuV]), 100 tick runs at 99 % of that
 * power; each queen makes 64 x 100 ticks of bee work per run (kubatech BEE_ACCELERATION), every product line
 * at GTNH Forestry's effective chance with t = the exact voltage tier (log4(total EU/t / 8)) and the production modifier
 * of 8 GT production upgrades (17.2); up to beeCount x 40 Royal Jelly from the input buses raises that by up to +200 %.
 * Fractions carry over between runs. Every queen's flower must stand on one of the structure's flower spots. Swarmer: one
 * queen, 100 Royal Jelly per run, 1200 ticks at IV (overclocked) -> an ignoble princess copy of it.
 * Queens are kept when the controller is broken. Not ported: the bee particles, the screen's bee list (the display shows
 * it), Forestry beekeeping-mode modifiers (Forestry CE has none).
 * Based on kubatech (kuba6000, LGPL-3.0), part of GT5-Unofficial.
 */
public class MegaApiaryMachine extends WorkableElectricMultiblockMachine
        implements com.gregtechceu.gtceu.api.machine.feature.IMachineLife {

    public static final int BEE_ACCELERATION = 64, SWARMER_JELLY = 100, NORMAL_TICKS = 100, SWARMER_TICKS = 1200;
    public static final float MAX_PRODUCTION_FROM_UPGRADES = 17.19926784f;   // 4 x 1.2^8
    private static final String FLOWERS = "mega_apiary_flowers", WATER = "mega_apiary_water";

    private int primary = 0, secondary = 0;   // 0 input / 1 output / 2 operating; 0 normal / 1 swarmer
    private final Map<String, Group> groups = new LinkedHashMap<>();
    private final Map<String, Double> progress = new LinkedHashMap<>();
    private final Map<String, ItemStack> protos = new LinkedHashMap<>();
    @Nullable private Map<String, Double> pendingProgress;
    private final List<BlockPos> flowerSpots = new ArrayList<>();
    private final List<String> missingFlowers = new ArrayList<>();

    public MegaApiaryMachine(IMachineBlockEntity holder) {
        super(holder);
    }

    // ---------------- structure ----------------

    /** 'F': anything; the spot is remembered, the queens' flowers must stand on these spots */
    @SuppressWarnings("unchecked")
    public static TraceabilityPredicate flowerSpot() {
        return new TraceabilityPredicate(s -> {
            s.getMatchContext().getOrCreate(FLOWERS, ArrayList::new);
            ((List<BlockPos>) s.getMatchContext().get(FLOWERS)).add(s.getPos().immutable());
            return true;
        }, () -> new BlockInfo[] { BlockInfo.fromBlockState(Blocks.AIR.defaultBlockState()) });
    }

    /** 'W': water or air; its place is remembered and the controller fills it */
    @SuppressWarnings("unchecked")
    public static TraceabilityPredicate water() {
        return new TraceabilityPredicate(s -> {
            var st = s.getBlockState();
            boolean water = st.getFluidState().is(net.minecraft.world.level.material.Fluids.WATER) && st.getFluidState().isSource();
            if (!water && !st.isAir()) return false;
            s.getMatchContext().getOrCreate(WATER, ArrayList::new);
            ((List<BlockPos>) s.getMatchContext().get(WATER)).add(s.getPos().immutable());
            return true;
        }, () -> new BlockInfo[] { BlockInfo.fromBlockState(Blocks.WATER.defaultBlockState()) });
    }

    @Override
    public void onStructureFormed() {
        super.onStructureFormed();
        flowerSpots.clear();
        if (!(getLevel() instanceof ServerLevel level)) return;
        Object f = getMultiblockState().getMatchContext().get(FLOWERS);
        if (f instanceof List<?> l) for (Object o : l) if (o instanceof BlockPos p) flowerSpots.add(p);
        Object w = getMultiblockState().getMatchContext().get(WATER);
        if (w instanceof List<?> l) for (Object o : l)
            if (o instanceof BlockPos p && level.getBlockState(p).isAir()) level.setBlockAndUpdate(p, Blocks.WATER.defaultBlockState());
    }

    // ---------------- storage ----------------

    /** identical queens: one queen stack, a count, the product lines */
    static final class Group {
        final ItemStack queen;
        int count;
        float beeSpeed;
        String flowerType = "";
        final List<Bees.Drop> drops = new ArrayList<>();

        Group(ItemStack queen) {
            this.queen = queen.copyWithCount(1);
        }

        boolean generate() {
            drops.clear();
            IBee bee = Bees.bee(queen);
            if (bee == null || !Bees.isQueen(queen)) return false;
            beeSpeed = Bees.speed(bee);
            flowerType = Bees.flowerTypeId(bee);
            drops.addAll(Bees.drops(bee));
            return true;
        }

        CompoundTag save() {
            CompoundTag t = new CompoundTag();
            t.put("queen", queen.save(new CompoundTag()));
            t.putInt("count", count);
            return t;
        }
    }

    private static String key(ItemStack s) {
        return s.getItem() + "|" + s.getTag();
    }

    public int beeCount() {
        int n = 0;
        for (Group g : groups.values()) n += g.count;
        return n;
    }

    private boolean addQueens(ItemStack queen, int count) {
        if (count <= 0 || !Bees.isQueen(queen)) return false;
        Group g = groups.get(key(queen));
        if (g == null) {
            g = new Group(queen);
            if (!g.generate()) return false;
            groups.put(key(queen), g);
        }
        g.count += count;
        return true;
    }

    /** the total EU/t its energy hatches can give (GT5U getMaxInputEu: voltage x amperage summed) */
    private long maxInputEu() {
        var e = getEnergyContainer();
        return e == null ? 0 : e.getInputVoltage() * e.getInputAmperage();
    }

    public int maxSlots() {
        long v = maxInputEu();
        if (v < GTValues.V[GTValues.LuV]) return 0;
        return secondary == 0 ? (int) Math.min(Integer.MAX_VALUE, v / GTValues.V[GTValues.LuV]) : 1;
    }

    private double voltageTierExact() {
        return Math.log((double) Math.max(8, maxInputEu()) / 8d) / Math.log(4d) + 1e-8d;
    }

    private List<NotifiableItemStackHandler> buses(IO io) {
        List<NotifiableItemStackHandler> out = new ArrayList<>();
        for (IMultiPart part : getParts())
            for (var list : part.getRecipeHandlers()) {
                if (list.getHandlerIO() != io) continue;
                for (var h : list.getCapability(ItemRecipeCapability.CAP))
                    if (h instanceof NotifiableItemStackHandler n && !out.contains(n)) out.add(n);
            }
        return out;
    }

    private boolean inputQueens() {
        boolean moved = false;
        int max = maxSlots();
        for (NotifiableItemStackHandler bus : buses(IO.IN))
            for (int i = bus.getSlots() - 1; i >= 0; i--) {
                int room = max - beeCount();
                if (room <= 0) return moved;
                ItemStack st = bus.getStackInSlot(i);
                if (st.isEmpty() || !Bees.isQueen(st)) continue;
                int n = Math.min(room, st.getCount());
                if (addQueens(st, n)) {
                    bus.extractItemInternal(i, n, false);
                    moved = true;
                }
            }
        return moved;
    }

    private boolean outputQueens() {
        boolean moved = false;
        for (Iterator<Group> it = groups.values().iterator(); it.hasNext();) {
            Group g = it.next();
            for (NotifiableItemStackHandler bus : buses(IO.OUT)) {
                while (g.count > 0) {
                    ItemStack st = g.queen.copyWithCount(Math.min(g.count, g.queen.getMaxStackSize()));
                    ItemStack left = st;
                    for (int i = 0; i < bus.getSlots() && !left.isEmpty(); i++) left = bus.insertItemInternal(i, left, false);
                    int put = st.getCount() - left.getCount();
                    if (put <= 0) break;
                    g.count -= put;
                    moved = true;
                }
            }
            if (g.count <= 0) it.remove();
        }
        return moved;
    }

    private void checkFlowers() {
        missingFlowers.clear();
        Map<String, Group> byType = new LinkedHashMap<>();
        for (Group g : groups.values()) if (!g.flowerType.isEmpty()) byType.putIfAbsent(g.flowerType, g);
        for (var e : byType.entrySet()) {
            IBee bee = Bees.bee(e.getValue().queen);
            boolean found = false;
            if (bee != null) for (BlockPos p : flowerSpots) {
                if (getLevel().isEmptyBlock(p)) continue;
                if (Bees.isFlower(bee, getLevel(), p)) { found = true; break; }
            }
            if (!found) missingFlowers.add(e.getKey());
        }
    }

    // ---------------- runs (kubatech checkProcessing) ----------------

    @Nullable
    GTRecipe build() {
        if (!(getLevel() instanceof ServerLevel)) return null;
        int max = maxSlots();
        if (primary < 2) {
            boolean moved = primary == 0 ? beeCount() < max && inputQueens() : beeCount() > 0 && outputQueens();
            if (!moved) return null;
            return GTAAModdedTypes.APIARY_RUN.recipeBuilder(GTAA.id("mega_apiary/setup")).duration(10).buildRawRecipe();
        }
        int bees = beeCount();
        if (max <= 0 || bees <= 0) return null;
        if (secondary == 0) {
            if (bees > max) return null;
            checkFlowers();
            if (!missingFlowers.isEmpty()) return null;
            // up to 40 Royal Jelly per bee: x(1 + 2 * used / max)
            int maxJelly = bees * 40, jelly = 0;
            ItemStack jellyStack = Bees.royalJelly(1);
            for (NotifiableItemStackHandler bus : buses(IO.IN))
                for (int i = 0; i < bus.getSlots() && jelly < maxJelly; i++) {
                    ItemStack st = bus.getStackInSlot(i);
                    if (ItemStack.isSameItemSameTags(st, jellyStack)) jelly += Math.min(st.getCount(), maxJelly - jelly);
                }
            double boosted = 1d + (double) jelly / maxJelly * 2d;
            float tier = (float) voltageTierExact();
            Map<String, Double> next = new LinkedHashMap<>(progress);
            for (Group g : groups.values()) {
                double work = 64_00d * boosted * g.count / 550d;
                for (Bees.Drop d : g.drops) {
                    String k = key(d.stack());
                    protos.putIfAbsent(k, d.stack().copyWithCount(1));
                    next.merge(k, Bees.finalChance(d.chance(), g.beeSpeed, MAX_PRODUCTION_FROM_UPGRADES, tier) * d.stack().getCount() * work, Double::sum);
                }
            }
            GTRecipeBuilder rb = GTAAModdedTypes.APIARY_RUN.recipeBuilder(GTAA.id("mega_apiary/run"));
            if (jelly > 0) rb.inputItems(jellyStack.copyWithCount(jelly));
            for (var e : next.entrySet()) {
                long whole = (long) Math.floor(e.getValue());
                if (whole < 1) continue;   // kubatech: only whole items above 1 come out
                e.setValue(e.getValue() - whole);
                ItemStack proto = protos.get(e.getKey());
                if (proto == null) continue;
                int stack = proto.getMaxStackSize();
                while (whole > 0) {
                    int c = (int) Math.min(stack, whole);
                    rb.outputItems(proto.copyWithCount(c));
                    whole -= c;
                }
            }
            pendingProgress = next;
            return rb.duration(NORMAL_TICKS).EUt((long) (GTValues.V[GTValues.LuV] * 0.99d), max).buildRawRecipe();
        }
        // swarmer
        Group first = groups.values().iterator().next();
        long eut = GTValues.V[GTValues.IV] - 2L;
        int dur = SWARMER_TICKS;
        long v = getEnergyContainer() == null ? 0 : getEnergyContainer().getInputVoltage();
        while (eut * 4 <= v && dur > 1) {
            eut *= 4;
            dur /= 2;
        }
        return GTAAModdedTypes.APIARY_RUN.recipeBuilder(GTAA.id("mega_apiary/swarmer"))
                .inputItems(Bees.royalJelly(SWARMER_JELLY))
                .outputItems(Bees.ignoblePrincess(first.queen))
                .duration(dur).EUt(eut).buildRawRecipe();
    }

    @Override
    protected @NotNull RecipeLogic createRecipeLogic(Object... args) {
        return new Logic(this);
    }

    @Override
    public boolean beforeWorking(@Nullable GTRecipe recipe) {
        if (!super.beforeWorking(recipe)) return false;
        if (pendingProgress != null) {
            progress.clear();
            progress.putAll(pendingProgress);
            pendingProgress = null;
        }
        return true;
    }

    @Override
    public void afterWorking() {
        super.afterWorking();
        getRecipeLogic().markLastRecipeDirty();
    }

    @Override
    public boolean keepSubscribing() {
        return true;
    }

    public static class Logic extends RecipeLogic {

        public Logic(MegaApiaryMachine machine) {
            super(machine);
        }

        @Override
        public @NotNull Iterator<GTRecipe> searchRecipe() {
            GTRecipe r = ((MegaApiaryMachine) machine).build();
            return r == null ? Collections.emptyIterator() : Iterators.singletonIterator(r);
        }
    }

    // ---------------- modes ----------------

    @Override
    protected InteractionResult onScrewdriverClick(Player player, InteractionHand hand, Direction gridSide, BlockHitResult hit) {
        if (isRemote()) return InteractionResult.SUCCESS;
        if (getRecipeLogic().isWorking()) {
            player.sendSystemMessage(Component.literal("Can't change the mode while it is running").withStyle(ChatFormatting.RED));
            return InteractionResult.SUCCESS;
        }
        if (!player.isShiftKeyDown()) {
            primary = (primary + 1) % 3;
            player.sendSystemMessage(Component.literal("Mode: " + modeName()).withStyle(ChatFormatting.GOLD));
        } else {
            if (beeCount() != 0) {
                player.sendSystemMessage(Component.literal("Take the bees out first (Output mode)").withStyle(ChatFormatting.RED));
                return InteractionResult.SUCCESS;
            }
            secondary = 1 - secondary;
            player.sendSystemMessage(Component.literal("Operating mode: " + (secondary == 0 ? "Normal" : "Swarmer")).withStyle(ChatFormatting.GOLD));
        }
        getRecipeLogic().markLastRecipeDirty();
        getRecipeLogic().updateTickSubscription();
        markDirty();
        return InteractionResult.SUCCESS;
    }

    public String modeName() {
        return primary == 0 ? "Input" : primary == 1 ? "Output" : secondary == 0 ? "Operating (Normal)" : "Operating (Swarmer)";
    }

    /** test hook: 0 input, 1 output, 2 operating */
    public void setModes(int primary, int secondary) {
        this.primary = primary;
        this.secondary = secondary;
        getRecipeLogic().markLastRecipeDirty();
    }

    @Override
    public void addDisplayText(List<Component> text) {
        super.addDisplayText(text);
        if (!isFormed()) return;
        int bees = beeCount(), max = maxSlots();
        text.add(Component.literal("Mode: " + modeName()).withStyle(ChatFormatting.GOLD));
        text.add(Component.literal("Bees: " + bees + " / " + max).withStyle(bees > max ? ChatFormatting.DARK_RED : ChatFormatting.GOLD));
        if (max == 0) text.add(Component.literal("Needs at least a LuV energy hatch").withStyle(ChatFormatting.RED));
        Map<String, Integer> shown = new LinkedHashMap<>();
        for (Group g : groups.values()) shown.merge(g.queen.getHoverName().getString() + " (" + g.flowerType + ")", g.count, Integer::sum);
        shown.forEach((name, n) -> text.add(Component.literal("x" + n + ": " + name).withStyle(ChatFormatting.GRAY)));
        for (String f : missingFlowers) text.add(Component.literal("Missing flower: " + f).withStyle(ChatFormatting.RED));
        if (primary == 2 && secondary == 0 && bees > 0)
            text.add(Component.literal("Exact voltage tier: " + String.format("%.2f", voltageTierExact())).withStyle(ChatFormatting.GRAY));
    }

    // ---------------- save ----------------

    @Override
    public void saveCustomPersistedData(@NotNull CompoundTag tag, boolean forDrop) {
        super.saveCustomPersistedData(tag, forDrop);
        tag.putInt("apiaryPrimary", primary);
        tag.putInt("apiarySecondary", secondary);
        ListTag l = new ListTag();
        for (Group g : groups.values()) l.add(g.save());
        tag.put("apiaryGroups", l);
        ListTag p = new ListTag();
        for (var e : progress.entrySet()) {
            ItemStack proto = protos.get(e.getKey());
            if (proto == null) continue;
            CompoundTag c = new CompoundTag();
            c.put("item", proto.save(new CompoundTag()));
            c.putDouble("progress", e.getValue());
            p.add(c);
        }
        tag.put("apiaryProgress", p);
    }

    @Override
    public void loadCustomPersistedData(@NotNull CompoundTag tag) {
        super.loadCustomPersistedData(tag);
        primary = tag.getInt("apiaryPrimary");
        secondary = tag.getInt("apiarySecondary");
        groups.clear();
        for (Tag t : tag.getList("apiaryGroups", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            ItemStack q = ItemStack.of(c.getCompound("queen"));
            if (q.isEmpty()) continue;
            Group g = new Group(q);
            g.count = c.getInt("count");
            g.generate();
            groups.put(key(q), g);
        }
        progress.clear();
        for (Tag t : tag.getList("apiaryProgress", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            ItemStack s = ItemStack.of(c.getCompound("item"));
            if (s.isEmpty()) continue;
            protos.put(key(s), s);
            progress.put(key(s), c.getDouble("progress"));
        }
    }

    /** queens are kept when the controller is broken: they come out with it */
    @Override
    public void onMachineRemoved() {
        if (getLevel() == null) return;
        for (Group g : groups.values()) {
            int n = g.count;
            while (n > 0) {
                int c = Math.min(n, g.queen.getMaxStackSize());
                Block.popResource(getLevel(), getPos(), g.queen.copyWithCount(c));
                n -= c;
            }
        }
        groups.clear();
    }

    public String summary() {
        return "bees " + beeCount() + "/" + maxSlots() + " mode " + modeName() + " tier " + String.format("%.2f", voltageTierExact())
                + " missing " + missingFlowers + " carry " + ApexFormat.num(progress.size());
    }
}
