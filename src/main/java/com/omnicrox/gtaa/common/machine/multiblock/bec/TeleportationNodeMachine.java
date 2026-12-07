package com.omnicrox.gtaa.common.machine.multiblock.bec;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.recipe.EURecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.gui.fancy.ConfiguratorPanel;
import com.gregtechceu.gtceu.api.gui.fancy.IFancyConfigurator;
import com.gregtechceu.gtceu.api.gui.widget.IntInputWidget;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.api.recipe.content.ContentModifier;
import com.gregtechceu.gtceu.api.recipe.modifier.ParallelLogic;
import com.gregtechceu.gtceu.utils.FormattingUtil;
import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.widget.LabelWidget;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import com.omnicrox.gtaa.common.bec.NaniteTier;
import com.omnicrox.gtaa.common.data.GTAARecipeTypes;
import com.omnicrox.gtaa.common.machine.part.bec.LosHatchPartMachine;
import com.omnicrox.gtaa.common.machine.part.bec.NaniteDetectorHatchPartMachine;
import com.omnicrox.gtaa.common.machine.part.bec.NodeControllerHatchPartMachine;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Bose-Einstein Condensate Teleportation Node, ported from GT5-Unofficial ({@code MTEBECIONode}, TecTech). Crafts
 * Condensate Assembly recipes: items come in and out through its own buses; nanites, power and condensate come from the
 * Observation Array it is linked to through its Line-of-Sight Connector Hatch.
 * <ul>
 * <li>Each item slot of a recipe has a nanite tier; the recipe's time is split evenly between them, and the node only
 * progresses through a step while the array provides that tier or higher. A higher tier slows that step down by
 * 2^(provided - requested).</li>
 * <li>Speed: every tick the progress gains (nanites provided) / (parallels x 2^tier difference x max(1 + contaminants,
 * speed divisor)) ticks.</li>
 * <li>Condensate is drawn from the network while crafting; the recipe fails if it is not all there by the end.
 * Condensate the recipe does not ask for slows it down; more than 3 kinds of it fail the craft at once.</li>
 * <li>The node itself uses no power: the array pays the recipe's EU/t, constant even while stalled. No overclocking;
 * each parallel adds its EU/t.</li>
 * </ul>
 */
public class TeleportationNodeMachine extends BecMultiblockMachine {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            TeleportationNodeMachine.class, BecMultiblockMachine.MANAGED_FIELD_HOLDER);

    public static final String NANITES_KEY = "nanites";

    public enum State { IDLE, UNPOWERED, ASSEMBLER_OFFLINE, NANITE_TIER_TOO_LOW, PAUSED_STEP, PAUSED_IMMEDIATE, CRAFTING, NO_ASSEMBLER }

    @Persisted @DescSynced protected int minParallel = 1, maxParallel = 1, speedDivisor = 1;
    @Persisted @DescSynced protected int progress, maxProgress, parallels, subtick, slowdowns;
    @Persisted @DescSynced protected long assemblerEUt;
    @Persisted @DescSynced protected int state = State.IDLE.ordinal();
    @Persisted @DescSynced protected int requiredTier = -1, providedTier = -1;
    @Persisted @Nullable protected ResourceLocation recipeId;
    @Nullable private GTRecipe scaled;
    private int[] stepTiers = new int[0];
    private final Object2LongOpenHashMap<Fluid> required = new Object2LongOpenHashMap<>();
    private final Object2LongOpenHashMap<Fluid> consumed = new Object2LongOpenHashMap<>();
    private boolean powered;
    private final List<NaniteDetectorHatchPartMachine> detectors = new ArrayList<>();
    private final List<NodeControllerHatchPartMachine> controllers = new ArrayList<>();
    @Nullable private LosHatchPartMachine los;

    public TeleportationNodeMachine(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    // the node is not on a BEC network: the array does the network side
    @Override
    public List<com.omnicrox.gtaa.common.machine.part.bec.BecHatchPartMachine> routingSeeds() {
        return List.of();
    }

    @Override
    public boolean isRoutingNode() {
        return false;
    }

    @Override
    protected void collectParts() {
        detectors.clear();
        controllers.clear();
        los = null;
        for (IMultiPart p : getParts()) {
            if (p instanceof NaniteDetectorHatchPartMachine d) detectors.add(d);
            else if (p instanceof NodeControllerHatchPartMachine c) controllers.add(c);
            else if (p instanceof LosHatchPartMachine l) los = l;
        }
    }

    public void setPowered(boolean powered) {
        this.powered = powered;
    }

    public long getAssemblerEUt() {
        return assemblerEUt;
    }

    @Nullable
    private ObservationArrayMachine assembler() {
        if (los == null) return null;
        LosHatchPartMachine other = los.getConnectedHatch();
        return other != null && other.owner() instanceof ObservationArrayMachine a ? a : null;
    }

    private State st() {
        return State.values()[Math.max(0, Math.min(State.values().length - 1, state))];
    }

    private void setState(State s) {
        state = s.ordinal();
    }

    // ---------------- recipes ----------------

    /** the recipe with its condensate (fluid inputs) and EU taken out: what the node's own buses handle */
    private static GTRecipe itemsOnly(GTRecipe r) {
        Map<com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability<?>, List<Content>> in = new HashMap<>(r.inputs);
        in.remove(FluidRecipeCapability.CAP);
        Map<com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability<?>, List<Content>> tickIn = new HashMap<>(r.tickInputs);
        tickIn.remove(EURecipeCapability.CAP);
        return new GTRecipe(r.recipeType, r.id, in, new HashMap<>(r.outputs), tickIn, new HashMap<>(r.tickOutputs),
                new HashMap<>(r.inputChanceLogics), new HashMap<>(r.outputChanceLogics), new HashMap<>(r.tickInputChanceLogics),
                new HashMap<>(r.tickOutputChanceLogics), new ArrayList<>(r.conditions), r.ingredientActions, r.data, r.duration,
                r.recipeCategory, r.groupColor);
    }

    private static long recipeEUt(GTRecipe r) {
        return RecipeHelper.getRealEUt(r).getTotalEU();
    }

    private static Map<Fluid, Long> condensate(GTRecipe r) {
        Map<Fluid, Long> out = new HashMap<>();
        for (Content c : r.getInputContents(FluidRecipeCapability.CAP)) {
            var ing = FluidRecipeCapability.CAP.of(c.content);
            FluidStack[] stacks = ing.getStacks();
            if (stacks.length > 0 && !stacks[0].isEmpty()) out.merge(stacks[0].getFluid(), (long) stacks[0].getAmount(), Long::sum);
        }
        return out;
    }

    private static int[] nanites(GTRecipe r) {
        int[] t = r.data.getIntArray(NANITES_KEY);
        return t.length == 0 ? new int[] { NaniteTier.CARBON.ordinal() } : t;
    }

    private void tryStart(ObservationArrayMachine assembler) {
        var level = getLevel();
        if (level == null) return;
        long voltage = assembler.maxInputEu();
        if (voltage <= 0) return;
        // GT5U: available voltage rounded up to a tier, 1 amp, no overclocks, unlimited tier skips
        long cap = GTValues.V[GTValues.MAX];
        for (long v : GTValues.V) if (v >= voltage) { cap = v; break; }
        for (GTRecipe r : level.getRecipeManager().getAllRecipesFor(GTAARecipeTypes.CONDENSATE_ASSEMBLY)) {
            long eut = recipeEUt(r);
            if (eut > cap) continue;
            GTRecipe items = itemsOnly(r);
            if (!RecipeHelper.matchContents(this, items).isSuccess()) continue;
            int byPower = eut <= 0 ? maxParallel : (int) Math.max(1, Math.min(maxParallel, cap / eut));
            int p = ParallelLogic.getParallelAmountWithoutEU(this, items, Math.max(1, byPower));
            if (p < Math.max(1, minParallel)) continue;
            GTRecipe sc = p == 1 ? items : items.copy(ContentModifier.multiplier(p), false);
            if (!RecipeHelper.handleRecipeIO(this, sc, IO.IN, getRecipeLogic().getChanceCaches()).isSuccess()) continue;
            begin(r, sc, p);
            return;
        }
    }

    private void begin(GTRecipe recipe, GTRecipe sc, int p) {
        recipeId = recipe.id;
        scaled = sc;
        parallels = p;
        required.clear();
        consumed.clear();
        condensate(recipe).forEach((f, a) -> required.put(f, a * p));
        stepTiers = nanites(recipe);
        progress = 0;
        subtick = 0;
        maxProgress = Math.max(1, recipe.duration);
        assemblerEUt = recipeEUt(recipe) * p;
        setState(State.CRAFTING);
    }

    private void clear() {
        recipeId = null;
        scaled = null;
        parallels = 0;
        required.clear();
        consumed.clear();
        stepTiers = new int[0];
        progress = maxProgress = subtick = 0;
        assemblerEUt = 0;
        setRequiredTier(-1);
        setState(State.IDLE);
    }

    /** the step containing progress p: GT5U splits the duration evenly between the nanite slots */
    private int stepAt(int p) {
        int n = stepTiers.length;
        for (int i = 0; i < n; i++) if (p < stepEnd(i)) return i;
        return n - 1;
    }

    private int stepStart(int i) {
        return (int) ((long) maxProgress * i / stepTiers.length);
    }

    private int stepEnd(int i) {
        return (int) ((long) maxProgress * (i + 1) / stepTiers.length);
    }

    private NaniteTier stepTier(int i) {
        int o = stepTiers[Math.max(0, Math.min(stepTiers.length - 1, i))];
        return NaniteTier.VALUES[Math.max(0, Math.min(NaniteTier.VALUES.length - 1, o))];
    }

    private void setRequiredTier(int tier) {
        requiredTier = tier;
        NaniteTier t = tier < 0 ? null : NaniteTier.VALUES[Math.max(0, Math.min(NaniteTier.VALUES.length - 1, tier))];
        for (NaniteDetectorHatchPartMachine d : detectors) d.setRequiredTier(t);
    }

    // ---------------- ticking ----------------

    @Override
    protected void becTick() {
        ObservationArrayMachine assembler = assembler();
        if (scaled == null && recipeId != null) restore();
        if (scaled == null) {
            setWorking(false);
            if (assembler == null) setState(State.NO_ASSEMBLER);
            else if (st() == State.NO_ASSEMBLER) setState(State.IDLE);
            if (assembler != null && isWorkingEnabled() && getOffsetTimer() % 20 == 0) tryStart(assembler);
            return;
        }
        setWorking(true);
        craft(assembler);
    }

    private void craft(@Nullable ObservationArrayMachine assembler) {
        int step = stepAt(progress);
        NaniteTier stepT = stepTier(step);
        if (requiredTier != stepT.ordinal()) setRequiredTier(stepT.ordinal());
        if (assembler == null || !assembler.isOnline()) { setState(State.ASSEMBLER_OFFLINE); return; }
        if (!powered) { setState(State.UNPOWERED); return; }
        NaniteTier provided = assembler.getNaniteTier();
        providedTier = provided == null ? -1 : provided.tier;
        if (provided == null || provided.tier < stepT.tier) { setState(State.NANITE_TIER_TOO_LOW); return; }
        for (NodeControllerHatchPartMachine c : controllers)
            if (!c.pausesOnStep() && c.receivingSignal()) { setState(State.PAUSED_IMMEDIATE); return; }

        slowdowns = assembler.getSlowdowns(required.keySet());
        int divisor = mulSafe(mulSafe(Math.max(1, parallels), 1 << Math.min(30, Math.abs(stepT.tier - provided.tier))),
                Math.max(slowdowns + 1, Math.max(1, speedDivisor)));
        subtick += assembler.getAvailableNanites();
        int full = subtick / divisor;
        subtick -= full * divisor;
        int next = progress + full;
        State newState = State.CRAFTING;
        // a later step needing a higher tier than provided is a gate the progress cannot pass
        for (int i = step + 1; i < stepTiers.length; i++) {
            if (stepTier(i).tier > provided.tier) {
                if (next >= stepStart(i)) { next = stepStart(i); newState = State.NANITE_TIER_TOO_LOW; }
                break;
            }
        }
        boolean pauseStep = false;
        for (NodeControllerHatchPartMachine c : controllers) if (c.pausesOnStep() && c.receivingSignal()) pauseStep = true;
        if (pauseStep && next >= stepEnd(step)) {
            if (progress >= stepEnd(step) - 1 || step == stepTiers.length - 1) { setState(State.PAUSED_STEP); return; }
            next = stepEnd(step) - 1;
            newState = State.PAUSED_STEP;
        }
        if (slowdowns > 3) {
            fail("Clogged: more than 3 unrequested condensates on the network");
            return;
        }
        for (var e : required.object2LongEntrySet()) {
            long left = e.getLongValue() - consumed.getLong(e.getKey());
            if (left <= 0) continue;
            long got = assembler.drainCondensate(e.getKey(), left);
            if (got > 0) consumed.addTo(e.getKey(), got);
        }
        progress = next;
        setState(newState);
        if (progress >= maxProgress) finish();
    }

    private static int mulSafe(int a, int b) {
        long r = (long) a * b;
        return r > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) r;
    }

    private void finish() {
        for (var e : required.object2LongEntrySet()) {
            if (consumed.getLong(e.getKey()) < e.getLongValue()) {
                fail("Missing condensate: " + new FluidStack(e.getKey(), 1).getDisplayName().getString());
                return;
            }
        }
        if (scaled != null) RecipeHelper.handleRecipeIO(this, scaled, IO.OUT, getRecipeLogic().getChanceCaches());
        clear();
    }

    @Nullable private String lastFailure;

    private void fail(String why) {
        lastFailure = why;
        clear();
    }

    /** after loading: rebuild the running recipe from its id */
    private void restore() {
        var level = getLevel();
        if (level == null || recipeId == null) return;
        var r = level.getRecipeManager().byKey(recipeId).orElse(null);
        if (!(r instanceof GTRecipe gt) || parallels <= 0) {
            clear();
            return;
        }
        GTRecipe items = itemsOnly(gt);
        scaled = parallels == 1 ? items : items.copy(ContentModifier.multiplier(parallels), false);
        stepTiers = nanites(gt);
        if (required.isEmpty()) condensate(gt).forEach((f, a) -> required.put(f, a * parallels));
    }

    @Override
    protected void onStopped() {
        clear();
    }

    // ---------------- saving ----------------

    @Override
    public void saveCustomPersistedData(@NotNull CompoundTag tag, boolean forDrop) {
        super.saveCustomPersistedData(tag, forDrop);
        CompoundTag req = new CompoundTag(), con = new CompoundTag();
        for (var e : required.object2LongEntrySet()) req.putLong(BuiltInRegistries.FLUID.getKey(e.getKey()).toString(), e.getLongValue());
        for (var e : consumed.object2LongEntrySet()) con.putLong(BuiltInRegistries.FLUID.getKey(e.getKey()).toString(), e.getLongValue());
        tag.put("becRequired", req);
        tag.put("becConsumed", con);
    }

    @Override
    public void loadCustomPersistedData(@NotNull CompoundTag tag) {
        super.loadCustomPersistedData(tag);
        required.clear();
        consumed.clear();
        CompoundTag req = tag.getCompound("becRequired"), con = tag.getCompound("becConsumed");
        for (String k : req.getAllKeys()) {
            Fluid f = BuiltInRegistries.FLUID.get(new ResourceLocation(k));
            if (f != null) required.put(f, req.getLong(k));
        }
        for (String k : con.getAllKeys()) {
            Fluid f = BuiltInRegistries.FLUID.get(new ResourceLocation(k));
            if (f != null) consumed.put(f, con.getLong(k));
        }
        scaled = null;
    }

    // ---------------- UI ----------------

    @Override
    public void attachConfigurators(ConfiguratorPanel panel) {
        super.attachConfigurators(panel);
        panel.attachConfigurators(new IFancyConfigurator() {

            @Override
            public Component getTitle() {
                return Component.literal("Parallels and Speed");
            }

            @Override
            public IGuiTexture getIcon() {
                return GuiTextures.BUTTON_MACHINE;
            }

            @Override
            public Widget createConfigurator() {
                WidgetGroup g = new WidgetGroup(0, 0, 160, 110);
                g.addWidget(new LabelWidget(4, 4, "Min parallels (sets of ingredients):"));
                g.addWidget(new IntInputWidget(4, 16, 152, 18, () -> minParallel, v -> minParallel = Math.max(1, v)).setMin(1));
                g.addWidget(new LabelWidget(4, 38, "Max parallels:"));
                g.addWidget(new IntInputWidget(4, 50, 152, 18, () -> maxParallel, v -> maxParallel = Math.max(1, v)).setMin(1));
                g.addWidget(new LabelWidget(4, 72, "Speed divisor (slows progress):"));
                g.addWidget(new IntInputWidget(4, 84, 152, 18, () -> speedDivisor, v -> speedDivisor = Math.max(1, v)).setMin(1));
                return g;
            }
        });
    }

    @Override
    public void addDisplayText(List<Component> textList) {
        super.addDisplayText(textList);
        if (!isFormed()) return;
        State s = st();
        textList.add(Component.literal("State: " + s.name().toLowerCase().replace('_', ' '))
                .withStyle(s == State.CRAFTING ? ChatFormatting.GREEN : s == State.IDLE ? ChatFormatting.GRAY : ChatFormatting.YELLOW));
        if (lastFailure != null && scaled == null) textList.add(Component.literal("Last craft failed: " + lastFailure).withStyle(ChatFormatting.RED));
        if (maxProgress > 0) {
            textList.add(Component.literal(String.format("Progress: %,d / %,d (%.1f%%), %d parallel(s)", progress, maxProgress,
                    100.0 * progress / maxProgress, parallels)).withStyle(ChatFormatting.GRAY));
            textList.add(Component.literal("Nanites: needs tier " + (requiredTier < 0 ? "-" : NaniteTier.VALUES[requiredTier].tier + " (" + NaniteTier.VALUES[requiredTier].displayName + ")") +
                    ", provided " + (providedTier < 0 ? "-" : providedTier)).withStyle(ChatFormatting.GRAY));
            textList.add(Component.literal("Array power: " + FormattingUtil.formatNumbers(assemblerEUt) + " EU/t, contaminants: " + slowdowns)
                    .withStyle(slowdowns > 0 ? ChatFormatting.YELLOW : ChatFormatting.GRAY));
            for (var e : required.object2LongEntrySet())
                textList.add(Component.literal(" ").append(new FluidStack(e.getKey(), 1).getDisplayName())
                        .append(": " + FormattingUtil.formatNumbers(consumed.getLong(e.getKey())) + " / " +
                                FormattingUtil.formatNumbers(e.getLongValue()) + " L").withStyle(ChatFormatting.GRAY));
        }
    }
}
