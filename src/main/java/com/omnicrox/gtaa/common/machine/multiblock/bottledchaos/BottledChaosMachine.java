package com.omnicrox.gtaa.common.machine.multiblock.bottledchaos;

import com.omnicrox.gtaa.common.bottledchaos.Workspace;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.feature.IInteractedMachine;
import com.gregtechceu.gtceu.api.machine.feature.IMachineLife;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.TieredPartMachine;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableFluidTank;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableItemStackHandler;
import com.gregtechceu.gtceu.api.machine.trait.RecipeHandlerList;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.pattern.TraceabilityPredicate;
import com.gregtechceu.gtceu.api.pattern.util.RelativeDirection;
import com.gregtechceu.gtceu.api.transfer.item.CustomItemStackHandler;
import com.gregtechceu.gtceu.common.machine.multiblock.part.EnergyHatchPartMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.LaserHatchPartMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ParallelHatchPartMachine;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import com.lowdragmc.lowdraglib.utils.BlockInfo;
import com.omnicrox.gtaa.common.block.BottledChaosCapacityBlock;
import com.omnicrox.gtaa.common.bottledchaos.ChainPlanner;
import com.omnicrox.gtaa.common.bottledchaos.CredentialModel;
import com.omnicrox.gtaa.common.bottledchaos.RouteCatalog;
import com.omnicrox.gtaa.common.bottledchaos.RouteProcessor;
import com.omnicrox.gtaa.common.bottledchaos.SupportedMachines;
import com.omnicrox.gtaa.common.data.GTAABlocks;
import com.omnicrox.gtaa.common.glass.GTAAGlass;
import com.omnicrox.gtaa.common.item.BottledChaosCredentialItem;
import com.omnicrox.gtaa.common.item.BottledChaosMachineModuleItem;
import com.omnicrox.gtaa.common.machine.part.CredentialHatchPartMachine;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Bottled Chaos, the production chain processor of Twist Space Technology (MM_BottledChaos, BottledChaosMachineBase,
 * BottledChaosStandardStructure; GPL-3.0, see CREDITS.md). Structure modules give it machines, credentials in
 * Credential Hatches choose the routes; each hatch is one processing group that turns a route's raw input into its
 * product in one job, intermediates never leaving the machine.
 *
 * Kept from the original: the structure, the core tier (Energy Sustainment Matrix + Stabilisation Field Generator of
 * one tier, UHV upward), the shaft glass rule (one tier, at least the machine's, energy hatches no higher), the four
 * capacity regions, 15 group positions with two dedicated inputs under each, 1 group and 6 module slots plus 2 and 6
 * per parallel level, identical credentials sharing a group, stacking speed.
 * Different here (see docs/PORT_LHC_AND_BOTTLED_CHAOS.md): the parallel level comes from a GTCEu Parallel Hatch in a
 * module-slot position (IV = level 1); no wireless mode; energy is first come, first served between groups instead
 * of the original's power allocator; no upkeep fluids yet. The GUI has tabs for the module slots, packaging and
 * writing credentials (BottledChaosUI).
 */
public class BottledChaosMachine extends WorkableElectricMultiblockMachine implements IInteractedMachine, IMachineLife {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            BottledChaosMachine.class, WorkableElectricMultiblockMachine.MANAGED_FIELD_HOLDER);

    public static final int GROUPS = 15;
    public static final int BASE_MODULE_SLOTS = 6, MODULE_SLOTS_PER_LEVEL = 6, MAX_PARALLEL_LEVEL = 7;
    public static final int MODULE_SLOTS = BASE_MODULE_SLOTS + MAX_PARALLEL_LEVEL * MODULE_SLOTS_PER_LEVEL;
    public static final int REGIONS = 4, REGION_BLOCKS = 64;
    /** a job is cut to about this long, so a group reacts to new input and other routes get a turn */
    public static final long MAX_JOB_TICKS = 6000;
    public static final long MAX_ROUNDS = 1L << 20;

    public static final String CTX_MATRIX = "BCMatrix", CTX_FIELD = "BCField", CTX_GLASS = "BCGlass", CTX_CAPACITY = "BCCapacity";

    @Persisted protected final CustomItemStackHandler modules = new CustomItemStackHandler(MODULE_SLOTS) {
        @Override public boolean isItemValid(int slot, ItemStack stack) {
            return BottledChaosMachineModuleItem.isPacked(stack) && slot < (isFormed() ? moduleSlotLimit() : BASE_MODULE_SLOTS);
        }
        @Override public int getSlotLimit(int slot) { return 1; }
    };
    /** GUI workbenches: packaging (module + 36 inputs) and credentials (frame + 9 payment) */
    @Persisted protected final CustomItemStackHandler packing = new CustomItemStackHandler(37);
    @Persisted protected final CustomItemStackHandler credentialWork = new CustomItemStackHandler(10);
    @DescSynced private long selectedMask;
    @DescSynced private String uiMessage = "";
    @DescSynced private String uiPrice = "";
    /** per route "cost:tier," as the server resolved them, for the GUI's route list */
    @DescSynced private String routeInfo = "";
    @Persisted private CompoundTag jobData = new CompoundTag();
    @DescSynced private int coreLevel = -1, glassTier = -1, capacity, usedCapacity, parallelLevel, hatchCount;
    @DescSynced private String problem = "";
    @DescSynced private String groupLines = "";

    private final CredentialHatchPartMachine[] hatches = new CredentialHatchPartMachine[GROUPS];
    private final List<List<IMultiPart>> dedicated = new ArrayList<>();
    private final List<IMultiPart> central = new ArrayList<>();
    private final Job[] jobs = new Job[GROUPS];
    private final boolean[] enabled = new boolean[GROUPS];
    private final String[] reasons = new String[GROUPS];
    private final int[] lastRoute = new int[GROUPS];
    private boolean jobsLoaded;
    private TickableSubscription tickSub;

    public BottledChaosMachine(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
        for (int i = 0; i < GROUPS; i++) dedicated.add(new ArrayList<>());
        Arrays.fill(lastRoute, -1);
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    // ---------------------------------------------------------------- structure predicates

    private static Block[] matrixBlocks() {
        return Arrays.stream(GTAABlocks.ENERGY_SUSTAINMENT_MATRIX).map(b -> (Block) b.get()).toArray(Block[]::new);
    }

    private static Block[] fieldBlocks() {
        return Arrays.stream(GTAABlocks.BC_STABILISATION_FIELD_GENERATOR).map(b -> (Block) b.get()).toArray(Block[]::new);
    }

    public static TraceabilityPredicate matrix() {
        return com.omnicrox.gtaa.common.machine.multiblock.QuantumForceTransformerMachine.tiered(CTX_MATRIX, BottledChaosMachine::matrixBlocks, "Energy Sustainment Matrices");
    }

    public static TraceabilityPredicate fieldGenerator() {
        return com.omnicrox.gtaa.common.machine.multiblock.QuantumForceTransformerMachine.tiered(CTX_FIELD, BottledChaosMachine::fieldBlocks, "Stabilisation Field Generators");
    }

    /** shaft and capacity-region glass: any tiered glass; lowest and highest tier go into the context */
    public static TraceabilityPredicate upgradeGlass() {
        return new TraceabilityPredicate(s -> {
            int t = GTAAGlass.tierOf(s.getBlockState().getBlock());
            if (t < 0) return false;
            int[] range = s.getMatchContext().getOrPut(CTX_GLASS, new int[] { Integer.MAX_VALUE, -1 });
            range[0] = Math.min(range[0], t);
            range[1] = Math.max(range[1], t);
            return true;
        }, () -> {
            GTAAGlass.previewedLimit = Math.max(GTAAGlass.previewedLimit, GTValues.UHV);
            // the preview shows the lowest glass the lowest core tier accepts
            return GTAAGlass.family().stream().skip(GTValues.UHV - GTValues.HV).flatMap(List::stream)
                    .map(b -> BlockInfo.fromBlockState(b.defaultBlockState())).toArray(BlockInfo[]::new);
        });
    }

    /** the outer glass: any tiered glass, no rule */
    public static TraceabilityPredicate anyGlass() {
        return new TraceabilityPredicate(s -> GTAAGlass.tierOf(s.getBlockState().getBlock()) >= 0,
                () -> GTAAGlass.family().stream().flatMap(List::stream)
                        .map(b -> BlockInfo.fromBlockState(b.defaultBlockState())).toArray(BlockInfo[]::new));
    }

    /** a capacity-region position: air or a Capacity Block; the blocks found are judged when the structure forms */
    public static TraceabilityPredicate capacityRegion() {
        return new TraceabilityPredicate(s -> {
            BlockState state = s.getBlockState();
            if (state.isAir()) return true;
            if (!(state.getBlock() instanceof BottledChaosCapacityBlock block)) return false;
            Map<BlockPos, Integer> found = s.getMatchContext().getOrPut(CTX_CAPACITY, new LinkedHashMap<BlockPos, Integer>());
            found.put(s.getPos().immutable(), block.tier());
            return true;
        }, () -> {
            // air first: previews and auto-builders leave the regions empty
            List<BlockInfo> out = new ArrayList<>();
            out.add(BlockInfo.fromBlockState(Blocks.AIR.defaultBlockState()));
            GTAABlocks.BOTTLED_CHAOS_CAPACITY.forEach(b -> out.add(BlockInfo.fromBlockState(b.get().defaultBlockState())));
            return out.toArray(BlockInfo[]::new);
        });
    }

    // ---------------------------------------------------------------- forming

    @Override
    public void onStructureFormed() {
        super.onStructureFormed();
        Arrays.fill(hatches, null);
        for (List<IMultiPart> l : dedicated) l.clear();
        central.clear();
        List<String> problems = new ArrayList<>();
        var ctx = getMultiblockState().getMatchContext();

        if (isPrototype()) {
            // the prototype has no core and no glass rule: it runs recipes up to UV
            coreLevel = 0;
            glassTier = -1;
        } else {
            int matrix = ctx.get(CTX_MATRIX) instanceof Integer i ? i : 0, field = ctx.get(CTX_FIELD) instanceof Integer i ? i : 0;
            coreLevel = matrix > 0 && matrix == field ? matrix - 1 : -1;
            if (coreLevel < 0) problems.add("The Energy Sustainment Matrix and the Stabilisation Field Generator must be the same tier");

            int[] glass = ctx.get(CTX_GLASS) instanceof int[] a ? a : new int[] { -1, -1 };
            glassTier = glass[0] == Integer.MAX_VALUE ? -1 : glass[0];
            if (coreLevel >= 0 && (glass[0] != glass[1] || glassTier < machineTier()))
                problems.add("Shaft and capacity-region glass must share one tier, at least " + GTValues.VN[machineTier()]);
        }

        capacity = readCapacity(ctx.get(CTX_CAPACITY), problems);

        Direction front = getFrontFacing(), back = front.getOpposite();
        Direction left = RelativeDirection.LEFT.getRelative(front, getUpwardsFacing(), isFlipped());
        parallelLevel = 0;
        hatchCount = 0;
        Map<BlockPos, Integer> hatchAt = new LinkedHashMap<>();
        for (IMultiPart part : getParts()) {
            if (part instanceof CredentialHatchPartMachine hatch) {
                BlockPos rel = hatch.getPos().subtract(getPos());
                int slot = slotOf(dot(rel, left), dot(rel, back));
                if (slot < 0 || hatches[slot] != null) { problems.add("A Credential Hatch is not in a group position"); continue; }
                hatches[slot] = hatch;
                hatchAt.put(hatch.getPos(), slot);
                hatchCount++;
            } else if (part instanceof ParallelHatchPartMachine parallel) {
                parallelLevel = Math.max(parallelLevel, Math.min(MAX_PARALLEL_LEVEL, parallel.getTier() - GTValues.IV + 1));
            } else if (isPrototype() && part instanceof LaserHatchPartMachine) {
                problems.add("The prototype takes no laser hatches");
            } else if (isPrototype() && part instanceof EnergyHatchPartMachine energy
                    && energy.energyContainer.getInputAmperage() > 64) {
                problems.add("The prototype takes energy hatches up to 64A");
            } else if ((part instanceof EnergyHatchPartMachine || part instanceof LaserHatchPartMachine)
                    && part instanceof TieredPartMachine tiered && glassTier >= 0 && tiered.getTier() > glassTier) {
                problems.add("Energy hatches must not be above the glass tier (" + GTValues.VN[glassTier] + ")");
            }
        }
        for (IMultiPart part : getParts()) {
            if (part instanceof CredentialHatchPartMachine || !hasInput(part)) continue;
            BlockPos p = part.self().getPos();
            Integer slot = hatchAt.get(p.above());
            if (slot == null) slot = hatchAt.get(p.above(2));
            if (slot != null) dedicated.get(slot).add(part);
            else if (isGroupColumn(p, left, back)) problems.add("An input under a group position needs a Credential Hatch above it");
            else central.add(part);
        }
        if (hatchCount > hatchLimit())
            problems.add(hatchCount + " Credential Hatches, but this controller runs " + hatchLimit() + " (a better Parallel Hatch adds 2 per tier)");
        problem = String.join("; ", problems);
        loadJobs();
        refreshGroups();
        if (!isRemote()) tickSub = subscribeServerTick(tickSub, this::chaosTick);
    }

    @Override
    public void onStructureInvalid() {
        super.onStructureInvalid();
        saveJobs();
        coreLevel = -1;
        Arrays.fill(hatches, null);
        if (tickSub != null) {
            tickSub.unsubscribe();
            tickSub = null;
        }
    }

    private static int dot(BlockPos rel, Direction d) {
        return rel.getX() * d.getStepX() + rel.getY() * d.getStepY() + rel.getZ() * d.getStepZ();
    }

    /** TST's layout seen from above with the controller's front up: right 1-5, rear 6-10, left 11-15 (here 0-14) */
    public static int groupSlot(int relativeLeft, int relativeBack) {
        if (relativeLeft == -10 && relativeBack >= 0 && relativeBack <= 4) return relativeBack;
        if (relativeBack == 12 && relativeLeft >= -2 && relativeLeft <= 2) return relativeLeft + 7;
        if (relativeLeft == 10 && relativeBack >= 0 && relativeBack <= 4) return 14 - relativeBack;
        return -1;
    }

    /** TST's prototype: five group positions in the front row, three left of the controller and two right */
    public static int prototypeSlot(int relativeLeft, int relativeBack) {
        if (relativeBack != 0) return -1;
        if (relativeLeft >= -6 && relativeLeft <= -4) return relativeLeft + 6;
        return relativeLeft >= 4 && relativeLeft <= 5 ? relativeLeft - 1 : -1;
    }

    protected int slotOf(int relativeLeft, int relativeBack) {
        return isPrototype() ? prototypeSlot(relativeLeft, relativeBack) : groupSlot(relativeLeft, relativeBack);
    }

    /** the Recipe Chain Validation Prototype (a subclass) */
    public boolean isPrototype() {
        return false;
    }

    private boolean isGroupColumn(BlockPos p, Direction left, Direction back) {
        BlockPos rel = p.subtract(getPos());
        return slotOf(dot(rel, left), dot(rel, back)) >= 0;
    }

    /** the prototype's single capacity segment: empty (1), or 48 Capacity Blocks I (4) or II (16) */
    private int readPrototypeCapacity(Object found, List<String> problems) {
        int[] counts = new int[6];
        if (found instanceof Map<?, ?> map)
            for (Object tier : map.values()) counts[Math.max(1, Math.min(5, (Integer) tier))]++;
        int selected = 0;
        boolean bad = false;
        for (int tier = 1; tier <= 5; tier++) {
            if (counts[tier] == 0) continue;
            if (selected > 0 || tier > 2 || counts[tier] != 48) bad = true;
            selected = tier;
        }
        if (bad) problems.add("Leave the capacity segment empty or fill it with 48 Capacity Blocks I or II");
        return bad ? 0 : 1 << (2 * selected);
    }

    private int readCapacity(Object found, List<String> problems) {
        if (isPrototype()) return readPrototypeCapacity(found, problems);
        int[][] counts = new int[REGIONS][6];
        if (found instanceof Map<?, ?> map) {
            Direction front = getFrontFacing(), back = front.getOpposite();
            Direction left = RelativeDirection.LEFT.getRelative(front, getUpwardsFacing(), isFlipped());
            for (Map.Entry<?, ?> e : map.entrySet()) {
                BlockPos rel = ((BlockPos) e.getKey()).subtract(getPos());
                // the four columns sit left / right of the controller, in front of / behind it
                int region = (dot(rel, left) > 0 ? 1 : 0) + (dot(rel, back) > 0 ? 2 : 0);
                int tier = Math.max(1, Math.min(5, (Integer) e.getValue()));
                counts[region][tier]++;
            }
        }
        int total = 0;
        boolean bad = false;
        for (int region = 0; region < REGIONS; region++) {
            int selected = 0;
            for (int tier = 1; tier <= 5; tier++) {
                if (counts[region][tier] == 0) continue;
                if (selected > 0 || counts[region][tier] != REGION_BLOCKS) bad = true;
                selected = tier;
            }
            total += 1 << (2 * selected);
        }
        if (bad) problems.add("Leave each capacity region empty or fill it with 64 Capacity Blocks of one tier");
        return bad ? 0 : total;
    }

    // ---------------------------------------------------------------- numbers

    /** voltage tier of the core: UHV for the frameworks, one more per tier */
    public int machineTier() {
        return isPrototype() ? GTValues.UV : GTValues.UHV + Math.max(0, coreLevel);
    }

    /** the highest recipe tier a step may have; the best core runs everything */
    public int recipeTier() {
        return !isPrototype() && coreLevel >= 4 ? GTValues.MAX : machineTier();
    }

    public int hatchLimit() {
        // prototype: 3 groups, a ZPM / UV Parallel Hatch raises it to 4 / 5
        if (isPrototype()) return Math.min(5, 3 + Math.max(0, Math.min(2, parallelLevel - 2)));
        return Math.min(GROUPS, 1 + parallelLevel * 2);
    }

    public int moduleSlotLimit() {
        return BASE_MODULE_SLOTS + parallelLevel * MODULE_SLOTS_PER_LEVEL;
    }

    public int getCapacity() { return capacity; }

    public int getUsedCapacity() { return usedCapacity; }

    public int getCoreLevel() { return coreLevel; }

    public String getProblem() { return problem; }

    public CredentialHatchPartMachine hatch(int slot) { return slot >= 0 && slot < GROUPS ? hatches[slot] : null; }

    public List<ItemStack> installedModules() {
        List<ItemStack> out = new ArrayList<>();
        int limit = moduleSlotLimit();
        for (int i = 0; i < limit; i++) {
            ItemStack s = modules.getStackInSlot(i);
            if (BottledChaosMachineModuleItem.isPacked(s)) out.add(s);
        }
        return out;
    }

    /** puts a packed module into the first free slot; false when there is none */
    public boolean installModule(ItemStack module) {
        if (!BottledChaosMachineModuleItem.isPacked(module)) return false;
        int limit = isFormed() ? moduleSlotLimit() : BASE_MODULE_SLOTS;
        for (int i = 0; i < limit; i++) {
            if (modules.getStackInSlot(i).isEmpty()) {
                modules.setStackInSlot(i, module.copyWithCount(1));
                markDirty();
                return true;
            }
        }
        return false;
    }

    private ItemStack removeLastModule() {
        for (int i = MODULE_SLOTS - 1; i >= 0; i--) {
            ItemStack s = modules.getStackInSlot(i);
            if (!s.isEmpty()) {
                modules.setStackInSlot(i, ItemStack.EMPTY);
                markDirty();
                return s;
            }
        }
        return ItemStack.EMPTY;
    }

    // ---------------------------------------------------------------- groups

    /** which groups may run: capacity is spent in slot order; a group with the same credential as an earlier one waits */
    private void refreshGroups() {
        int used = 0;
        for (int slot = 0; slot < GROUPS; slot++) {
            enabled[slot] = false;
            CredentialHatchPartMachine hatch = hatches[slot];
            if (hatch == null) { reasons[slot] = null; continue; }
            ItemStack credential = hatch.getCredential();
            long mask = hatch.routeMask();
            if (credential.isEmpty() || mask == 0) { reasons[slot] = "no credential"; continue; }
            int twin = -1;
            for (int other = 0; other < slot; other++)
                if (enabled[other] && BottledChaosCredentialItem.sameCredential(hatches[other].getCredential(), credential)) { twin = other; break; }
            if (twin >= 0) { reasons[slot] = "same credential as group " + (twin + 1) + ": it runs there"; continue; }
            int cost = CredentialModel.requiredWeight(mask);
            if (used + cost > capacity) { reasons[slot] = "needs " + cost + " capacity, " + (capacity - used) + " left"; continue; }
            used += cost;
            enabled[slot] = true;
            if (reasons[slot] != null && (reasons[slot].startsWith("no credential") || reasons[slot].startsWith("same credential") || reasons[slot].startsWith("needs "))) reasons[slot] = "";
        }
        usedCapacity = used;
    }

    private void chaosTick() {
        if (!isFormed() || coreLevel < 0) return;
        long time = getOffsetTimer();
        if (time % 20 == 0) refreshGroups();
        if (time % 100 == 0) refreshRouteInfo();
        boolean working = false;
        if (problem.isEmpty()) {
            for (int slot = 0; slot < GROUPS; slot++) {
                CredentialHatchPartMachine hatch = hatches[slot];
                if (hatch == null) continue;
                Job job = jobs[slot];
                boolean may = enabled[slot] && hatch.isExecutionEnabled() && isWorkingEnabled();
                if (job != null) {
                    if (!may) { hatch.setStatus("paused: " + (reasons[slot] == null || reasons[slot].isEmpty() ? "switched off" : reasons[slot])); continue; }
                    if (job.progress < job.duration) {
                        if (drainEnergy(job.eut)) {
                            job.progress++;
                            working = true;
                            if (job.progress % 20 == 0) hatch.setStatus(describe(job));
                        } else hatch.setStatus("not enough energy: " + job.eut + " EU/t for " + job.name());
                    }
                    if (job.progress >= job.duration && (job.progress == job.duration || time % 20 == slot)) {
                        job.progress = job.duration + 1;
                        if (deliver(slot, job)) {
                            jobs[slot] = null;
                            hatch.setStatus("finished " + job.name());
                            saveJobs();
                        } else hatch.setStatus("output full: " + job.name() + " (" + job.outputs.keySet().stream()
                                .map(com.omnicrox.gtaa.common.bottledchaos.RouteCatalog::name).collect(java.util.stream.Collectors.joining(", ")) + ")");
                    }
                } else if (may && (time + slot * 3L) % 20 == 0) {
                    tryStart(slot);
                } else if (!may && time % 20 == 0) {
                    hatch.setStatus(reasons[slot] == null || reasons[slot].isEmpty() ? "paused" : reasons[slot]);
                }
            }
        }
        if (time % 20 == 0) {
            groupLines = groupSummary();
            if (time % 200 == 0) saveJobs();
        }
        RecipeLogic.Status want = working ? RecipeLogic.Status.WORKING : RecipeLogic.Status.IDLE;
        if (recipeLogic.getStatus() != want) recipeLogic.setStatus(want);
    }

    private boolean drainEnergy(long amount) {
        if (amount <= 0) return true;
        if (energyContainer == null || energyContainer.getEnergyStored() < amount) return false;
        energyContainer.removeEnergy(amount);
        return true;
    }

    /** dev test only: fills the energy hatches */
    public void debugAddEnergy(long amount) {
        if (energyContainer != null) energyContainer.changeEnergy(amount);
    }

    public String debugState() {
        StringBuilder sb = new StringBuilder("core=" + coreLevel + " glass=" + glassTier + " capacity=" + usedCapacity + "/" + capacity
                + " parallelLevel=" + parallelLevel + " hatches=" + hatchCount + "/" + hatchLimit() + " modules=" + installedModules().size() + "/" + moduleSlotLimit()
                + " central=" + central.size() + " maxEUt=" + maxEut() + " problem='" + problem + "'");
        for (int slot = 0; slot < GROUPS; slot++)
            if (hatches[slot] != null) sb.append(" | group ").append(slot + 1).append(" dedicated=").append(dedicated.get(slot).size())
                    .append(" enabled=").append(enabled[slot]).append(" [").append(hatches[slot].getStatus()).append("] buffer=").append(names(hatches[slot].bufferContents()));
        return sb.toString();
    }

    public static String names(Map<Object, Long> map) {
        StringBuilder sb = new StringBuilder();
        map.forEach((k, v) -> sb.append(sb.length() == 0 ? "" : ", ").append(v).append(" ").append(RouteCatalog.name(k)));
        return sb.toString();
    }

    private long maxEut() {
        return energyContainer == null ? 0 : Math.max(0, energyContainer.getInputVoltage() * Math.max(1, energyContainer.getInputAmperage()));
    }

    private void tryStart(int slot) {
        CredentialHatchPartMachine hatch = hatches[slot];
        long mask = hatch.routeMask();
        List<ItemStack> installed = installedModules();
        SupportedMachines.Host host = new SupportedMachines.Host(recipeTier(), machineTier());
        Map<Object, Long> stock = stock(slot);
        int routes = CredentialModel.routeCount();
        String reason = "nothing to do";
        for (int step = 1; step <= routes; step++) {
            int index = Math.floorMod(lastRoute[slot] + step, routes);
            if ((mask & (1L << index)) == 0) continue;
            CredentialModel.Route route = CredentialModel.route(index);
            List<RouteCatalog.Chain> chains = RouteCatalog.chains(route.tag());
            if (chains.isEmpty()) { reason = route.english() + ": no recipe chain in this pack yet"; continue; }
            for (RouteCatalog.Chain chain : chains) {
                ChainPlanner.Plan plan = ChainPlanner.plan(chain, stock, MAX_ROUNDS);
                if (plan.rounds() <= 0) {
                    reason = route.english() + ": waiting for " + (plan.missing() == null ? "input" : RouteCatalog.name(plan.missing()));
                    continue;
                }
                RouteProcessor.Work work = RouteProcessor.work(chain, plan, installed, host);
                if (!work.ok()) { reason = route.english() + ": " + work.blocked(); continue; }
                if (work.ticks() > MAX_JOB_TICKS && plan.rounds() > 1) {
                    long fewer = Math.max(1, (long) (plan.rounds() * (double) MAX_JOB_TICKS / work.ticks()));
                    ChainPlanner.Plan smaller = ChainPlanner.plan(chain, stock, fewer);
                    RouteProcessor.Work smallerWork = smaller.rounds() > 0 ? RouteProcessor.work(chain, smaller, installed, host) : null;
                    if (smallerWork != null && smallerWork.ok()) { plan = smaller; work = smallerWork; }
                }
                long limit = maxEut();
                if (limit <= 0) { reason = "no energy hatch"; continue; }
                long duration = Math.max(1, work.ticks());
                long eut = (long) Math.ceil(work.energy() / (double) duration);
                if (eut > limit) {
                    // not enough amperage for the modules' speed: the job takes longer, the energy stays the same
                    duration = (long) Math.ceil(work.energy() / (double) limit);
                    eut = (long) Math.ceil(work.energy() / (double) duration);
                }
                if (!consume(slot, plan.consumed())) { reason = route.english() + ": inputs changed"; continue; }
                Job job = new Job();
                job.tag = route.tag();
                job.duration = duration;
                job.eut = eut;
                job.rounds = plan.rounds();
                Map<Object, Boolean> isIntermediate = new LinkedHashMap<>();
                for (RouteCatalog.Stage stage : chain.stages()) for (Object in : stage.inputs().keySet()) isIntermediate.put(in, true);
                for (Object product : chain.def().products()) isIntermediate.remove(product);
                plan.produced().forEach((key, amount) -> (isIntermediate.containsKey(key) ? job.leftovers : job.outputs).merge(key, amount, Long::sum));
                jobs[slot] = job;
                lastRoute[slot] = index;
                reasons[slot] = "";
                hatch.setStatus(describe(job));
                saveJobs();
                return;
            }
        }
        reasons[slot] = reason;
        hatch.setStatus(reason);
    }

    private String describe(Job job) {
        return job.name() + " x" + job.rounds + ": " + (job.duration == 0 ? 100 : Math.min(100, job.progress * 100 / job.duration)) + "% of "
                + String.format("%.1f", job.duration / 20.0) + " s, " + job.eut + " EU/t";
    }

    private String groupSummary() {
        StringBuilder sb = new StringBuilder();
        for (int slot = 0; slot < GROUPS; slot++) {
            if (hatches[slot] == null) continue;
            if (sb.length() > 0) sb.append('\n');
            sb.append(slot + 1).append(": ").append(hatches[slot].getStatus());
        }
        return sb.toString();
    }

    // ---------------------------------------------------------------- inputs and outputs

    private static boolean hasInput(IMultiPart part) {
        return itemHandler(part, IO.IN) != null || !tanks(part, IO.IN).isEmpty();
    }

    /** the main inventory of a bus (its programmed-circuit slot is a smaller handler and is left alone) */
    private static NotifiableItemStackHandler itemHandler(IMultiPart part, IO io) {
        NotifiableItemStackHandler biggest = null;
        for (RecipeHandlerList list : part.getRecipeHandlers()) {
            if (!list.isValid(io)) continue;
            for (Object h : list.getCapability(ItemRecipeCapability.CAP))
                if (h instanceof NotifiableItemStackHandler inv && inv.getHandlerIO() == io && (biggest == null || inv.getSlots() > biggest.getSlots())) biggest = inv;
        }
        return biggest;
    }

    private static List<NotifiableFluidTank> tanks(IMultiPart part, IO io) {
        List<NotifiableFluidTank> out = new ArrayList<>();
        for (RecipeHandlerList list : part.getRecipeHandlers()) {
            if (!list.isValid(io)) continue;
            for (Object h : list.getCapability(FluidRecipeCapability.CAP))
                if (h instanceof NotifiableFluidTank tank && tank.getHandlerIO() == io) out.add(tank);
        }
        return out;
    }

    private List<IMultiPart> sources(int slot) {
        List<IMultiPart> out = new ArrayList<>(dedicated.get(slot));
        out.addAll(central);
        return out;
    }

    /** what the group can use: its buffer, its two dedicated inputs, the shared central inputs */
    public Map<Object, Long> stock(int slot) {
        Map<Object, Long> stock = new LinkedHashMap<>(hatches[slot].bufferContents());
        for (IMultiPart part : sources(slot)) {
            NotifiableItemStackHandler inv = itemHandler(part, IO.IN);
            if (inv != null) for (int i = 0; i < inv.getSlots(); i++) {
                ItemStack s = inv.getStackInSlot(i);
                if (!s.isEmpty()) stock.merge(s.getItem(), (long) s.getCount(), Long::sum);
            }
            for (NotifiableFluidTank tank : tanks(part, IO.IN)) for (int i = 0; i < tank.getTanks(); i++) {
                FluidStack f = tank.getFluidInTank(i);
                if (!f.isEmpty()) stock.merge(f.getFluid(), (long) f.getAmount(), Long::sum);
            }
        }
        return stock;
    }

    private boolean consume(int slot, Map<Object, Long> need) {
        Map<Object, Long> have = stock(slot);
        for (Map.Entry<Object, Long> e : need.entrySet()) if (have.getOrDefault(e.getKey(), 0L) < e.getValue()) return false;
        CredentialHatchPartMachine hatch = hatches[slot];
        for (Map.Entry<Object, Long> e : need.entrySet()) {
            Object key = e.getKey();
            long left = e.getValue();
            long fromBuffer = Math.min(left, hatch.buffered(key));
            if (fromBuffer > 0) { hatch.addToBuffer(key, -fromBuffer); left -= fromBuffer; }
            for (IMultiPart part : sources(slot)) {
                if (left <= 0) break;
                if (key instanceof Item item) {
                    NotifiableItemStackHandler inv = itemHandler(part, IO.IN);
                    if (inv == null) continue;
                    for (int i = 0; i < inv.getSlots() && left > 0; i++) {
                        ItemStack s = inv.getStackInSlot(i);
                        if (s.isEmpty() || s.getItem() != item) continue;
                        left -= inv.extractItemInternal(i, (int) Math.min(left, s.getCount()), false).getCount();
                    }
                } else if (key instanceof Fluid fluid) {
                    for (NotifiableFluidTank tank : tanks(part, IO.IN)) {
                        if (left <= 0) break;
                        left -= tank.drainInternal(new FluidStack(fluid, (int) Math.min(left, Integer.MAX_VALUE)), IFluidHandler.FluidAction.EXECUTE).getAmount();
                    }
                }
            }
        }
        return true;
    }

    /** products and byproducts to the output hatches, left-over intermediates to the group's buffer; false while something does not fit */
    private boolean deliver(int slot, Job job) {
        job.leftovers.forEach((key, amount) -> hatches[slot].addToBuffer(key, amount));
        job.leftovers.clear();
        var it = job.outputs.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Object, Long> e = it.next();
            long left = e.getValue();
            for (IMultiPart part : getParts()) {
                if (left <= 0) break;
                if (e.getKey() instanceof Item item) {
                    NotifiableItemStackHandler inv = itemHandler(part, IO.OUT);
                    if (inv == null) continue;
                    for (int i = 0; i < inv.getSlots() && left > 0; i++) {
                        ItemStack stack = new ItemStack(item, (int) Math.min(left, item.getMaxStackSize()));
                        left -= stack.getCount() - inv.insertItemInternal(i, stack, false).getCount();
                    }
                } else if (e.getKey() instanceof Fluid fluid) {
                    for (NotifiableFluidTank tank : tanks(part, IO.OUT)) {
                        if (left <= 0) break;
                        left -= tank.fillInternal(new FluidStack(fluid, (int) Math.min(left, Integer.MAX_VALUE)), IFluidHandler.FluidAction.EXECUTE);
                    }
                }
            }
            if (left > 0 && System.getenv("GTAA_BCCTEST") != null) {
                StringBuilder dbg = new StringBuilder();
                for (IMultiPart part : getParts()) {
                    NotifiableItemStackHandler inv = itemHandler(part, IO.OUT);
                    dbg.append(part.self().getDefinition().getId().getPath()).append(inv == null ? ":none " : ":" + inv.getSlots() + "slots ");
                    if (inv != null && e.getKey() instanceof Item item) {
                        ItemStack probe = new ItemStack(item, 1);
                        dbg.append("[0:").append(inv.getStackInSlot(0)).append(" sim->").append(inv.insertItemInternal(0, probe, true))
                                .append(" 1:").append(inv.getStackInSlot(1)).append(" sim->").append(inv.insertItemInternal(Math.min(1, inv.getSlots() - 1), probe, true)).append("] ");
                    }
                }
                com.omnicrox.gtaa.GTAA.LOGGER.info("[bcctest] deliver stuck {} x{} key={} : {}", RouteCatalog.name(e.getKey()), left, e.getKey().getClass().getSimpleName(), dbg);
            }
            if (left <= 0) it.remove(); else e.setValue(left);
        }
        return job.outputs.isEmpty();
    }

    // ---------------------------------------------------------------- jobs

    /** one group's running chain */
    private static final class Job {
        String tag = "";
        long progress, duration, eut, rounds;
        final Map<Object, Long> outputs = new LinkedHashMap<>(), leftovers = new LinkedHashMap<>();

        String name() {
            CredentialModel.Route r = CredentialModel.route(CredentialModel.indexForTag(tag));
            return r == null ? tag : r.english();
        }

        CompoundTag save() {
            CompoundTag t = new CompoundTag();
            t.putString("tag", tag);
            t.putLong("progress", progress);
            t.putLong("duration", duration);
            t.putLong("eut", eut);
            t.putLong("rounds", rounds);
            t.put("outputs", write(outputs));
            t.put("leftovers", write(leftovers));
            return t;
        }

        static Job load(CompoundTag t) {
            Job j = new Job();
            j.tag = t.getString("tag");
            j.progress = t.getLong("progress");
            j.duration = t.getLong("duration");
            j.eut = t.getLong("eut");
            j.rounds = t.getLong("rounds");
            read(t.getCompound("outputs"), j.outputs);
            read(t.getCompound("leftovers"), j.leftovers);
            return j;
        }

        private static CompoundTag write(Map<Object, Long> map) {
            CompoundTag t = new CompoundTag();
            map.forEach((k, v) -> t.putLong((k instanceof Fluid ? "f|" : "i|") + RouteCatalog.name(k), v));
            return t;
        }

        private static void read(CompoundTag t, Map<Object, Long> map) {
            for (String k : t.getAllKeys()) {
                ResourceLocation id = ResourceLocation.tryParse(k.substring(2));
                if (id == null) continue;
                Object key = k.startsWith("f|") ? ForgeRegistries.FLUIDS.getValue(id) : ForgeRegistries.ITEMS.getValue(id);
                if (key != null) map.put(key, t.getLong(k));
            }
        }
    }

    private void saveJobs() {
        if (!jobsLoaded) return;
        ListTag list = new ListTag();
        for (int slot = 0; slot < GROUPS; slot++) {
            if (jobs[slot] == null) continue;
            CompoundTag t = jobs[slot].save();
            t.putInt("slot", slot);
            list.add(t);
        }
        CompoundTag data = new CompoundTag();
        data.put("jobs", list);
        jobData = data;
        markDirty();
    }

    private void loadJobs() {
        if (jobsLoaded) return;
        jobsLoaded = true;
        ListTag list = jobData.getList("jobs", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag t = list.getCompound(i);
            int slot = t.getInt("slot");
            if (slot >= 0 && slot < GROUPS) jobs[slot] = Job.load(t);
        }
    }

    // ---------------------------------------------------------------- GUI

    @Override
    public List<com.gregtechceu.gtceu.api.gui.fancy.IFancyUIProvider> getSubTabs() {
        if (!isRemote()) refreshRouteInfo();
        List<com.gregtechceu.gtceu.api.gui.fancy.IFancyUIProvider> tabs = new ArrayList<>(super.getSubTabs());
        tabs.addAll(0, BottledChaosUI.pages(this));
        return tabs;
    }

    public long getSelectedMask() { return selectedMask; }

    public String getUiMessage() { return uiMessage; }

    /** server side: weight and price of the selection against the frame in the workspace */
    public String getUiPrice() {
        if (isRemote()) return uiPrice;
        long old = BottledChaosCredentialItem.getRouteMask(credentialWork.getStackInSlot(0));
        int weight = CredentialModel.requiredWeight(selectedMask);
        int cap = BottledChaosCredentialItem.getCapacity(credentialWork.getStackInSlot(0));
        uiPrice = "Weight " + (weight == Integer.MAX_VALUE ? "-" : weight) + (cap > 0 ? " / " + cap : "") + ", cost: "
                + Workspace.describe(Workspace.price(old, selectedMask));
        return uiPrice;
    }

    private int[] routeNumbers(int index) {
        String[] parts = routeInfo.split(",");
        if (index >= parts.length || parts[index].isEmpty()) return new int[] {0, 0};
        String[] ct = parts[index].split(":");
        try { return new int[] {Integer.parseInt(ct[0]), Integer.parseInt(ct[1])}; } catch (Exception e) { return new int[] {0, 0}; }
    }

    public int routeCost(int index) { return isRemote() ? routeNumbers(index)[0] : CredentialModel.cost(index); }

    public int routeTier(int index) { return isRemote() ? routeNumbers(index)[1] : Workspace.routeTier(index); }

    private void refreshRouteInfo() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < CredentialModel.routeCount(); i++) {
            if (i > 0) sb.append(',');
            if (CredentialModel.isAvailable(i)) sb.append(CredentialModel.cost(i)).append(':').append(Workspace.routeTier(i));
        }
        String now = sb.toString();
        if (!now.equals(routeInfo)) routeInfo = now;
    }

    void uiPack() {
        uiMessage = Workspace.pack(packing).getString();
    }

    void uiUnpack() {
        uiMessage = Workspace.unpack(packing, this::spill).getString();
    }

    void uiReadFrame() {
        ItemStack frame = credentialWork.getStackInSlot(0);
        if (BottledChaosCredentialItem.getCapacity(frame) == 0) { uiMessage = "Put one Credential frame into the first slot"; return; }
        selectedMask = BottledChaosCredentialItem.getRouteMask(frame);
        uiMessage = "Read the frame's routes";
    }

    void uiWriteFrame() {
        uiMessage = Workspace.write(credentialWork, selectedMask).getString();
    }

    void uiToggleRoute(int index, boolean on) {
        if (on && !CredentialModel.isAvailable(index)) { uiMessage = "That route has no recipe chain in this pack"; return; }
        selectedMask = on ? selectedMask | (1L << index) : selectedMask & ~(1L << index);
    }

    /** what does not fit back into a workspace: dropped on the controller */
    private void spill(ItemStack stack) {
        if (getLevel() != null && !stack.isEmpty()) Block.popResource(getLevel(), getPos().above(), stack);
    }

    // ---------------------------------------------------------------- player

    @Override
    public InteractionResult onUse(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        if (BottledChaosMachineModuleItem.isModule(held)) {
            if (world.isClientSide) return InteractionResult.SUCCESS;
            if (!BottledChaosMachineModuleItem.isPacked(held)) {
                player.displayClientMessage(Component.literal("Pack a machine into the module first"), true);
            } else if (installModule(held)) {
                held.shrink(1);
                player.displayClientMessage(Component.literal("Module installed (" + installedModules().size() + " / " + moduleSlotLimit() + ")"), true);
            } else {
                player.displayClientMessage(Component.literal("All " + moduleSlotLimit() + " module slots are in use"), true);
            }
            return InteractionResult.SUCCESS;
        }
        if (held.isEmpty() && player.isShiftKeyDown()) {
            if (world.isClientSide) return InteractionResult.SUCCESS;
            ItemStack module = removeLastModule();
            if (module.isEmpty()) return InteractionResult.PASS;
            if (!player.getInventory().add(module)) Block.popResource(world, pos.above(), module);
            player.displayClientMessage(Component.literal("Module removed"), true);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    public void onMachineRemoved() {
        if (getLevel() == null) return;
        for (int i = 0; i < MODULE_SLOTS; i++) {
            ItemStack s = modules.getStackInSlot(i);
            if (!s.isEmpty()) Block.popResource(getLevel(), getPos(), s);
            modules.setStackInSlot(i, ItemStack.EMPTY);
        }
        for (CustomItemStackHandler inv : List.of(packing, credentialWork))
            for (int i = 0; i < inv.getSlots(); i++) {
                spill(inv.getStackInSlot(i));
                inv.setStackInSlot(i, ItemStack.EMPTY);
            }
    }

    @Override
    public void addDisplayText(List<Component> textList) {
        super.addDisplayText(textList);
        if (!isFormed()) return;
        if (!problem.isEmpty()) {
            for (String p : problem.split("; ")) textList.add(Component.literal(p).withStyle(ChatFormatting.RED));
            return;
        }
        textList.add(Component.literal("Core: " + GTValues.VNF[machineTier()] + "§r, recipes up to " + GTValues.VNF[recipeTier()]).withStyle(ChatFormatting.AQUA));
        textList.add(Component.literal("Capacity " + usedCapacity + " / " + capacity + "   Groups " + hatchCount + " / " + hatchLimit()).withStyle(ChatFormatting.GOLD));
        int installed = 0;
        for (int i = 0; i < MODULE_SLOTS; i++) if (!modules.getStackInSlot(i).isEmpty()) installed++;
        textList.add(Component.literal("Structure modules " + installed + " / " + moduleSlotLimit() + " (right-click the controller with one; sneak + empty hand removes)")
                .withStyle(ChatFormatting.GRAY));
        if (!groupLines.isEmpty())
            for (String line : groupLines.split("\n")) textList.add(Component.literal("Group " + line).withStyle(ChatFormatting.WHITE));
    }
}
