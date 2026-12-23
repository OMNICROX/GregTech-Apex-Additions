package com.omnicrox.gtaa.common.debug;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableMultiblockMachine;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.item.IntCircuitBehaviour;
import com.gregtechceu.gtceu.common.machine.multiblock.part.EnergyHatchPartMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.FluidHatchPartMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ItemBusPartMachine;
import com.lowdragmc.lowdraglib.utils.BlockInfo;
import com.omnicrox.gtaa.GTAA;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * GTAA_FORMTEST="<id>[;feed][,<id>...]" on the dev server: builds each multiblock from its first preview 100 blocks apart
 * (UV hatches, auto maintenance, mufflers turned to open air) and logs whether it forms. A feed after the id runs one
 * recipe: "<id>;items=ns:item*n+ns:item*n;fluids=ns:fluid*mB;circuit=n" or ";auto=<recipe id part>" and the output is logged
 * for 20 s. ";swap=ns:block>ns:block+..." replaces preview blocks before placing; ";mode=<n>" picks the n-th recipe type,
 * ";modeat=<tick>:<n>" switches to it later.
 * ";rotor=<material>" puts a turbine rotor of that material in a GTNH turbine's controller slot; ";rotors=<material>[*n]" puts n (12)
 * rotors in the input bus. ";fluids=" fills the input hatches' tanks in part order (spilling over into the next hatch).
 * ";set=field:value+..." sets controller fields by reflection; ";slot=ns:item" fills the controller slot; ";refill" sets the ";fluids=" again every 20 ticks (generators);
 * ";ordered=<recipe id part>" feeds an assembly line recipe input i into bus/hatch i; laser target hatches are kept full too.
 * ";shape=<n>" builds the n-th preview shape (n-th repetition count) instead of the first.
 * GTAA_FORMTEST_CREATIVE_DATA=1 places creative data access hatches; GTAA_FORMTEST_MAP=1 logs the blocks around an unformed controller.
 * GTAA_FORMTEST_IO=1 logs inputs, outputs and the slice/parallel display lines every 20 ticks.
 * ";owner" gives the controller to WirelessTest's team (wireless network machines).
 * GTAA_FORMTEST_DISPLAY=1 logs the controller's display text every 100 ticks. Air intakes are turned to open air like mufflers.
 */
@Mod.EventBusSubscriber(modid = GTAA.MOD_ID)
public final class FormTest {

    private FormTest() {}

    private static int t = -1;
    /** GTAA_FORMTEST_TICKS=n: last tick logged (default 600) */
    private static final int END = System.getenv("GTAA_FORMTEST_TICKS") == null ? 600 : Integer.parseInt(System.getenv("GTAA_FORMTEST_TICKS"));

    /** GTAA_FORMTEST_HATCH=lv..uv: energy hatch tier (glass limits it in glass multis); default UV */
    private static final int HATCH = System.getenv("GTAA_FORMTEST_HATCH") == null ? GTValues.UV
            : java.util.stream.IntStream.range(0, GTValues.VN.length).filter(i -> GTValues.VN[i].equalsIgnoreCase(System.getenv("GTAA_FORMTEST_HATCH"))).findFirst().orElse(GTValues.UV);
    private static final List<String[]> SPECS = new ArrayList<>();
    static final List<BlockPos> CTRL = new ArrayList<>();
    private static final int SPACING = System.getenv("GTAA_FORMTEST_SPACING") == null ? 100 : Integer.parseInt(System.getenv("GTAA_FORMTEST_SPACING"));
    private static final java.lang.reflect.Field RMF;
    static {
        try {
            RMF = com.gregtechceu.gtceu.api.recipe.modifier.RecipeModifierList.class.getDeclaredField("modifiers");
            RMF.setAccessible(true);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    static final Map<WorkableMultiblockMachine, com.gregtechceu.gtceu.api.recipe.GTRecipe> FED = new java.util.HashMap<>();

    @SubscribeEvent
    public static void onStarted(ServerStartedEvent event) {
        String env = System.getenv("GTAA_FORMTEST");
        if (env == null) return;
        for (String s : env.split(",")) SPECS.add(s.trim().split(";"));
        t = 0;
    }

    private static void log(String s, Object... args) {
        GTAA.LOGGER.info("[formtest] " + s, args);
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent event) {
        if (t < 0 || event.phase != TickEvent.Phase.END) return;
        t++;
        ServerLevel level = event.getServer().overworld();
        try {
            if (t == 20) {
                // force the chunks under every structure: its own size (the Forge of the Gods is 187 blocks long)
                for (int i = 0; i < SPECS.size(); i++) {
                    int size = 40;
                    if (GTRegistries.MACHINES.get(new ResourceLocation(SPECS.get(i)[0])) instanceof MultiblockMachineDefinition md0) {
                        var sh = md0.getMatchingShapes();
                        int longest = 0;          // any preview shape can be the one that is built
                        for (var one : sh) {
                            var b = one.getBlocks();
                            longest = Math.max(longest, Math.max(b.length, Math.max(b[0].length, b[0][0].length)));
                        }
                        if (longest > 0) size = longest + 8;
                    }
                    int x0 = 20000 + SPACING * i;
                    for (int cx = (x0 - 16) >> 4; cx <= (x0 + size) >> 4; cx++)
                        for (int cz = -1; cz <= size >> 4; cz++) level.setChunkForced(cx, cz, true);
                }
            } else if (t == 60) {
                for (int i = 0; i < SPECS.size(); i++) {
                    MachineDefinition d = GTRegistries.MACHINES.get(new ResourceLocation(SPECS.get(i)[0]));
                    if (!(d instanceof MultiblockMachineDefinition md)) {
                        log("{}: not a multiblock", SPECS.get(i)[0]);
                        CTRL.add(null);
                        continue;
                    }
                    BlockPos at = new BlockPos(20000 + SPACING * i, 70, 0);
                    Map<Block, Block> swap = new java.util.HashMap<>();
                    for (String part : SPECS.get(i))
                        if (part.startsWith("swap="))
                            for (String one : part.substring(5).split("\\+")) {
                                String[] ab = one.split(">");
                                swap.put(ForgeRegistries.BLOCKS.getValue(new ResourceLocation(ab[0])), ForgeRegistries.BLOCKS.getValue(new ResourceLocation(ab[1])));
                            }
                    int shape = 0;
                    for (String part : SPECS.get(i)) if (part.startsWith("shape=")) shape = Integer.parseInt(part.substring(6));
                    var shapes = md.getMatchingShapes();
                    CTRL.add(place(level, shapes.get(Math.min(shape, shapes.size() - 1)).getBlocks(), at, md.getBlock(), swap));
                }
            } else if (t == 80) {
                for (int i = 0; i < SPECS.size(); i++) {
                    BlockPos at = new BlockPos(20000 + SPACING * i, 70, 0);
                    for (BlockPos p : BlockPos.betweenClosed(at.offset(-1, -1, -1), at.offset(40, 40, 40)))
                        if (BuiltInRegistries.BLOCK.getKey(level.getBlockState(p).getBlock()).getPath().contains("muffler")
                                || BuiltInRegistries.BLOCK.getKey(level.getBlockState(p).getBlock()).getPath().contains("air_intake")) {
                            var mm = MetaMachine.getMachine(level, p);
                            for (Direction d : Direction.values())
                                if (mm != null && level.isEmptyBlock(p.relative(d))) {
                                    mm.setFrontFacing(d);
                                    break;
                                }
                        }
                }
            } else if (t == 200) {
                for (int i = 0; i < SPECS.size(); i++) {
                    if (CTRL.get(i) == null) continue;
                    var m = MetaMachine.getMachine(level, CTRL.get(i));
                    boolean formed = m instanceof WorkableMultiblockMachine w && w.isFormed();
                    log("{}: formed={}", SPECS.get(i)[0], formed);
                    if (!formed && m instanceof com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController mc) {
                        var err = mc.getMultiblockState().error;
                        if (err != null) {
                            BlockPos ep = null;
                            try { ep = err.getPos(); } catch (Throwable ignored) {}
                            log("  error: {} at {} ({})", err.getErrorInfo().getString(), ep,
                                    ep == null ? "-" : BuiltInRegistries.BLOCK.getKey(level.getBlockState(ep).getBlock()));
                            log("  controller at {} facing {} up {} flip {}", CTRL.get(i), m.getFrontFacing(), m.getUpwardsFacing(), mc.self().isFlipped());
                            if (System.getenv("GTAA_FORMTEST_MAP") != null) {
                                BlockPos c0 = CTRL.get(i);
                                for (int dy = 3; dy >= -3; dy--)
                                    for (int dz = -3; dz <= 3; dz++) {
                                        StringBuilder row = new StringBuilder();
                                        for (int dx = -2; dx <= 5; dx++) {
                                            String id = BuiltInRegistries.BLOCK.getKey(level.getBlockState(c0.offset(dx, dy, dz)).getBlock()).getPath();
                                            row.append(String.format("%-22.22s", id.equals("air") ? "." : id));
                                        }
                                        if (!row.toString().isBlank() && !row.toString().matches("[. ]*")) log("    map y{} z{}: {}", dy, dz, row);
                                    }
                            }
                            for (boolean fl : new boolean[] { false, true }) {
                                var st = mc.getMultiblockState();
                                boolean ok = mc.getPattern().checkPatternAt(st, CTRL.get(i), m.getFrontFacing(), m.getUpwardsFacing(), fl, false);
                                var e2 = st.error;
                                BlockPos p2 = null;
                                try { p2 = e2 == null ? null : e2.getPos(); } catch (Throwable ignored) {}
                                log("  flip={} ok={} error {} {} at {}", fl, ok, e2 == null ? "-" : e2.getClass().getSimpleName(),
                                        e2 == null ? "" : e2.getErrorInfo().getString(), p2);
                            }
                        }
                    }
                    // ";owner": the controller belongs to WirelessTest's team (wireless network machines)
                    if (formed && java.util.Arrays.asList(SPECS.get(i)).contains("owner"))
                        m.setOwnerUUID(java.util.UUID.fromString("00000000-0000-0000-0000-00000000a11e"));
                    if (formed && SPECS.get(i).length > 1) feed((WorkableMultiblockMachine) m, SPECS.get(i));
                }
            } else if (t > 200 && t <= END) {
                for (int i = 0; i < SPECS.size(); i++) {
                    if (CTRL.get(i) == null || SPECS.get(i).length < 2) continue;
                    if (!(MetaMachine.getMachine(level, CTRL.get(i)) instanceof WorkableMultiblockMachine m) || !m.isFormed()) continue;
                    power(m);
                    if (t % 20 == 0 && java.util.Arrays.asList(SPECS.get(i)).contains("refill")) refill(m, SPECS.get(i));
                    for (String opt : SPECS.get(i)) {
                        // ";modeat=<tick>:<n>": switch to the n-th recipe type at that tick (greenhouse input -> operating)
                        if (!opt.startsWith("modeat=")) continue;
                        String[] tn = opt.substring(7).split(":");
                        if (t == Integer.parseInt(tn[0])) {
                            m.setActiveRecipeType(Integer.parseInt(tn[1]));
                            m.getRecipeLogic().markLastRecipeDirty();
                            log("  {}: mode {} at t{}", SPECS.get(i)[0], tn[1], t);
                        }
                    }
                    if (t % 100 == 0 && System.getenv("GTAA_FORMTEST_DISPLAY") != null) {
                        List<net.minecraft.network.chat.Component> lines = new ArrayList<>();
                        if (m instanceof com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine e) e.addDisplayText(lines);
                        for (var l : lines) log("    | {}", l.getString());
                    }
                    if (t == 210 && FED.containsKey(m)) {
                        var r = FED.get(m);
                        var res = com.gregtechceu.gtceu.api.recipe.RecipeHelper.matchRecipe(m, r);
                        var cond = com.gregtechceu.gtceu.api.recipe.RecipeHelper.checkConditions(r, m.getRecipeLogic());
                        var mod = m.getDefinition().getRecipeModifier().getModifier(m, r);
                        var mods = m.getDefinition().getRecipeModifier();
                        if (mods instanceof com.gregtechceu.gtceu.api.recipe.modifier.RecipeModifierList list)
                            for (var one : (com.gregtechceu.gtceu.api.recipe.modifier.RecipeModifier[]) RMF.get(list)) {
                                var f = one.getModifier(m, r);
                                log("    modifier {} -> {}", one, f == com.gregtechceu.gtceu.api.recipe.modifier.ModifierFunction.NULL ? "NULL" : "ok");
                            }
                        if (m instanceof com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine e)
                            log("    max voltage {} tier {}", e.getMaxVoltage(), e.getTier());
                        for (var part : m.getParts()) {
                            var mr = part.modifyRecipe(r);
                            if (mr == null) log("    part {} refuses the recipe", part.getClass().getSimpleName());
                        }
                        log("    logic available {} state error {} suspend {} working-enabled {}", m.isRecipeLogicAvailable(),
                                m.getMultiblockState().hasError() ? m.getMultiblockState().error.getErrorInfo().getString() : "-",
                                m.getRecipeLogic().isSuspend(), m.isWorkingEnabled());
                        log("  {} match={} {} conditions={} modifier={}", SPECS.get(i)[0], res.isSuccess(), res.reason(), cond.isSuccess(), mod == com.gregtechceu.gtceu.api.recipe.modifier.ModifierFunction.NULL ? "NULL" : mod.apply(r) == null ? "cancel" : "ok");
                    }
                    if (t % 20 == 0 && System.getenv("GTAA_FORMTEST_IO") != null) {
                        List<net.minecraft.network.chat.Component> lines = new ArrayList<>();
                        if (m instanceof com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine e) e.addDisplayText(lines);
                        log("  {} t{} in={} out={} | {}", SPECS.get(i)[0], t, inputs(m), outputs(m),
                                lines.stream().map(net.minecraft.network.chat.Component::getString).filter(x -> x.startsWith("Slices") || x.startsWith("Parallels")).toList());
                    }
                    if (t % 100 == 0) {
                        var last = m.getRecipeLogic().getLastRecipe();
                        log("  {} t{} {} {}/{} parallels {} eut {} out={}", SPECS.get(i)[0], t, m.getRecipeLogic().getStatus(),
                                m.getRecipeLogic().getProgress(), m.getRecipeLogic().getMaxProgress(), last == null ? 0 : last.parallels,
                                last == null ? 0 : last.getInputEUt(), outputs(m));
                        var st = com.omnicrox.gtaa.common.status.MachineStatus.of(m);
                        if (st != null) log("  {} t{} shown as {}: {} ({} EU/t)", SPECS.get(i)[0], t, st.state(), st.reason().getString(), st.eut());
                    }
                }
            } else if (t == END + 1) {
                log("done");
                t = 100000;
                event.getServer().halt(false);
            }
        } catch (Throwable e) {
            log("FAIL {}", e.toString());
            for (var el : e.getStackTrace()) if (el.getClassName().contains("omnicrox") || el.getClassName().contains("gtceu")) log("  at {}", el);
            t = 100000;
            event.getServer().halt(false);
        }
    }

    private static void feed(WorkableMultiblockMachine m, String[] spec) {
        ItemBusPartMachine in = null;
        FluidHatchPartMachine fin = null;
        for (IMultiPart p : m.getParts()) {
            if (p instanceof ItemBusPartMachine b && b.getInventory().handlerIO == IO.IN && in == null && (b.getClass() == ItemBusPartMachine.class || b.getClass().getSimpleName().contains("Steam"))) in = b;
            if (p instanceof FluidHatchPartMachine h && h.tank.getHandlerIO() == IO.IN && fin == null
                    && !h.getClass().getSimpleName().contains("AirIntake") && !h.getClass().getSimpleName().contains("Steam")) fin = h;
        }
        if (System.getenv("GTAA_FORMTEST_DISPLAY") != null)
            log("  {}: parts {}", spec[0], m.getParts().stream().map(p -> p.self().getDefinition().getId().getPath()).toList());
        // turbines: a Neutronium rotor in every empty rotor holder
        for (IMultiPart p : m.getParts())
            if (p instanceof com.gregtechceu.gtceu.common.machine.multiblock.part.RotorHolderPartMachine rh && rh.inventory.getStackInSlot(0).isEmpty()) {
                ItemStack rotor = com.gregtechceu.gtceu.common.data.GTItems.TURBINE_ROTOR.asStack();
                if (rotor.getItem() instanceof com.gregtechceu.gtceu.api.item.ComponentItem ci)
                    for (var c : ci.getComponents())
                        if (c instanceof com.gregtechceu.gtceu.common.item.TurbineRotorBehaviour t)
                            for (var mat : new com.gregtechceu.gtceu.api.data.chemical.material.Material[] {
                                    com.gregtechceu.gtceu.common.data.GTMaterials.Neutronium, com.gregtechceu.gtceu.common.data.GTMaterials.Tritanium,
                                    com.gregtechceu.gtceu.common.data.GTMaterials.NaquadahAlloy, com.gregtechceu.gtceu.common.data.GTMaterials.HSSS,
                                    com.gregtechceu.gtceu.common.data.GTMaterials.TungstenSteel })
                                if (mat.hasProperty(com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey.ROTOR)) {
                                    t.setPartMaterial(rotor, mat);
                                    break;
                                }
                rh.inventory.setStackInSlot(0, rotor);
                log("  {}: rotor put in ({} power, tier {})", spec[0], rh.inventory.getStackInSlot(0).getHoverName().getString(), rh.getTier());
            }
        for (int k = 1; k < spec.length; k++) {
            String[] kv = spec[k].split("=", 2);
            if (kv[0].equals("mode")) m.setActiveRecipeType(Integer.parseInt(kv[1]));
            if (kv[0].equals("auto")) {
                String want = kv.length > 1 ? kv[1] : "";
                var type = m.getRecipeType();
                com.gregtechceu.gtceu.api.recipe.GTRecipe pick = null;
                for (var r : m.getLevel().getRecipeManager().getAllRecipesFor(type)) {
                    if (!r.getId().toString().contains(want)) continue;
                    if (pick == null || r.getInputEUt().getTotalEU() < pick.getInputEUt().getTotalEU()) pick = r;
                }
                if (pick == null) { log("  {}: no recipe matching {}", spec[0], want); continue; }
                log("  {}: feeding {} ({} EU/t, {} t) items {} fluids {}", spec[0], pick.getId(), pick.getInputEUt(), pick.duration,
                        com.gregtechceu.gtceu.api.recipe.RecipeHelper.getInputItems(pick), com.gregtechceu.gtceu.api.recipe.RecipeHelper.getInputFluids(pick));
                FED.put(m, pick);
                int slot = 0;
                for (var c : pick.inputs.getOrDefault(com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability.CAP, List.of())) {
                    var ing = com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability.CAP.of(c.content);
                    var items = ing.getItems();
                    if (items.length == 0) continue;
                    ItemStack s = items[0].copy();
                    if (in == null) continue;
                    if (s.getItem() == com.gregtechceu.gtceu.common.data.GTItems.PROGRAMMED_CIRCUIT.get()) {
                        in.getCircuitInventory().storage.setStackInSlot(0, s);
                        continue;
                    }
                    int n = s.getCount() * 2;
                    while (n > 0 && slot < in.getInventory().getSlots()) {
                        int cnt = Math.min(s.getMaxStackSize(), n);
                        ItemStack put = s.copy();
                        put.setCount(cnt);
                        in.getInventory().setStackInSlot(slot++, put);
                        n -= cnt;
                    }
                }
                if (fin != null) {
                    // every tank of every input hatch, the first hatch first
                    List<com.gregtechceu.gtceu.api.machine.trait.NotifiableFluidTank> tanks = new ArrayList<>(List.of(fin.tank));
                    for (IMultiPart p : m.getParts())
                        if (p instanceof FluidHatchPartMachine h && h != fin && h.tank.getHandlerIO() == IO.IN
                                && !h.getClass().getSimpleName().contains("AirIntake") && !h.getClass().getSimpleName().contains("Steam")) tanks.add(h.tank);
                    int tank = 0;
                    for (var c : pick.inputs.getOrDefault(com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability.CAP, List.of())) {
                        var f = com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability.CAP.of(c.content);
                        var st = f.getStacks()[0].copy();
                        st.setAmount(st.getAmount() * 2);
                        int slotK = tank++;
                        for (var t : tanks) {
                            if (slotK < t.getStorages().length) { t.getStorages()[slotK].setFluid(st); break; }
                            slotK -= t.getStorages().length;
                        }
                    }
                }
            }
            if (kv[0].equals("set")) setFields(m, kv[1]);
            if (kv[0].equals("slot")) { // ";slot=ns:item": the controller slot (getControllerSlot(), e.g. Nano Forge, Infinite Driller)
                try {
                    var h = (com.gregtechceu.gtceu.api.transfer.item.CustomItemStackHandler) m.getClass().getMethod("getControllerSlot").invoke(m);
                    h.setStackInSlot(0, new net.minecraft.world.item.ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation(kv[1]))));
                    log("  controller slot = {}", h.getStackInSlot(0));
                } catch (Exception e) {
                    log("  slot failed: {}", e.toString());
                }
            }
            if (kv[0].equals("rotor") && m instanceof com.omnicrox.gtaa.common.gui.gtnh.GtnhControllerSlot cs) {
                // ";rotor=<material>": a GregTech turbine rotor of that material in the controller slot (GTNH turbines)
                var stack = com.gregtechceu.gtceu.common.data.GTItems.TURBINE_ROTOR.asStack();
                var mat = com.gregtechceu.gtceu.api.GTCEuAPI.materialManager.getMaterial(kv[1]);
                com.gregtechceu.gtceu.common.item.TurbineRotorBehaviour.getBehaviour(stack).setPartMaterial(stack, mat);
                cs.gtnhControllerSlot().setStackInSlot(0, stack);
                log("  controller rotor = {} ({})", stack, mat);
            }
            if (kv[0].equals("rotors") && in != null) {
                // ";rotors=<material>[*n]": n (12) GregTech turbine rotors into the input bus (XL Turbo turbines take them in)
                String[] a = kv[1].split("\\*");
                var mat = com.gregtechceu.gtceu.api.GTCEuAPI.materialManager.getMaterial(a[0]);
                int n = a.length > 1 ? Integer.parseInt(a[1]) : 12;
                for (int r = 0; r < n && r < in.getInventory().getSlots(); r++) {
                    var stack = com.gregtechceu.gtceu.common.data.GTItems.TURBINE_ROTOR.asStack();
                    com.gregtechceu.gtceu.common.item.TurbineRotorBehaviour.getBehaviour(stack).setPartMaterial(stack, mat);
                    in.getInventory().setStackInSlot(r, stack);
                }
                log("  {}: {} {} rotors in the input bus", spec[0], n, mat);
            }
            if (kv[0].equals("ordered")) feedOrdered(m, spec[0], kv.length > 1 ? kv[1] : "");
            if (kv[0].equals("circuit") && in != null) in.getCircuitInventory().storage.setStackInSlot(0, IntCircuitBehaviour.stack(Integer.parseInt(kv[1])));
            if (kv[0].equals("items") && in != null) {
                int slot = 0;
                for (String it : kv[1].split("\\+")) {
                    String[] a = it.split("\\*");
                    var item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(a[0]));
                    int n = a.length > 1 ? Integer.parseInt(a[1]) : 1;
                    while (n > 0) {
                        int c = Math.min(64, n);
                        in.getInventory().setStackInSlot(slot++, new ItemStack(item, c));
                        n -= c;
                    }
                }
            }
            if (kv[0].equals("fluids") && fin != null) feedFluidsOnly(m, new String[] { spec[0], spec[k] });
        }
        if (in == null) log("  {}: no input bus", spec[0]);
        if (fin == null) log("  {}: no input hatch", spec[0]);
        log("  {}: inputs {}", spec[0], inputs(m));
        power(m);
        m.getRecipeLogic().markLastRecipeDirty();
        m.getRecipeLogic().updateTickSubscription();
    }

    /**
     * ";ordered=<recipe id part>": assembly-line style feeding of the matching recipe with the fewest item inputs that
     * fits the machine: item input i (x4) into input bus i and fluid i (x4) into input hatch i, in the machine's part order
     */
    private static void feedOrdered(WorkableMultiblockMachine m, String name, String want) {
        List<ItemBusPartMachine> buses = new ArrayList<>();
        List<FluidHatchPartMachine> hatches = new ArrayList<>();
        for (IMultiPart p : m.getParts()) {
            if (p instanceof ItemBusPartMachine b && b.getInventory().handlerIO == IO.IN) buses.add(b);
            if (p instanceof FluidHatchPartMachine h && h.tank.getHandlerIO() == IO.IN) hatches.add(h);
        }
        com.gregtechceu.gtceu.api.recipe.GTRecipe pick = null;
        for (var r : m.getLevel().getRecipeManager().getAllRecipesFor(m.getRecipeType())) {
            if (!r.getId().toString().contains(want)) continue;
            int n = r.inputs.getOrDefault(com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability.CAP, List.of()).size();
            int f = r.inputs.getOrDefault(com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability.CAP, List.of()).size();
            if (n > buses.size() || f > hatches.size()) continue;
            if (pick == null || r.getInputEUt().getTotalEU() < pick.getInputEUt().getTotalEU()) pick = r;
        }
        log("  {}: ordered feed, {} buses {} hatches, recipe {}", name, buses.size(), hatches.size(), pick == null ? "none" : pick.getId());
        if (pick == null) return;
        FED.put(m, pick);
        var items = pick.inputs.getOrDefault(com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability.CAP, List.of());
        for (int i = 0; i < items.size(); i++) {
            var ing = com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability.CAP.of(items.get(i).content);
            if (ing.getItems().length == 0) continue;
            ItemStack s = ing.getItems()[0].copy();
            s.setCount(Math.min(s.getMaxStackSize(), s.getCount() * 4));
            buses.get(i).getInventory().setStackInSlot(0, s);
        }
        var fluids = pick.inputs.getOrDefault(com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability.CAP, List.of());
        for (int i = 0; i < fluids.size(); i++) {
            var f = com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability.CAP.of(fluids.get(i).content);
            var st = f.getStacks()[0].copy();
            st.setAmount(f.getAmount() * 4);
            hatches.get(i).tank.getStorages()[0].setFluid(st);
        }
        log("  {}: inputs {}", name, inputs(m));
    }

    /** ";refill" next to ";fluids=": the fluids are set again every 20 ticks (generators that burn a steady flow) */
    private static void refill(WorkableMultiblockMachine m, String[] spec) {
        for (String part : spec)
            if (part.startsWith("fluids=")) {
                String[] keep = { spec[0], part };
                feedFluidsOnly(m, keep);
            }
    }

    /** the fluids go into the input hatches' tanks in part order, spilling over into the next hatch (multi-fluid generators) */
    private static void feedFluidsOnly(WorkableMultiblockMachine m, String[] spec) {
        List<net.minecraftforge.fluids.FluidStack> want = new ArrayList<>();
        for (String f : spec[1].substring(7).split("\\+")) {
            String[] a = f.split("\\*");
            want.add(new net.minecraftforge.fluids.FluidStack(ForgeRegistries.FLUIDS.getValue(new ResourceLocation(a[0])), Integer.parseInt(a[1])));
        }
        int next = 0;
        for (IMultiPart p : m.getParts())
            if (p instanceof FluidHatchPartMachine h && h.tank.getHandlerIO() == IO.IN && !h.getClass().getSimpleName().contains("AirIntake")
                    && !h.getClass().getSimpleName().contains("Steam")) {
                var storages = h.tank.getStorages();
                for (int tank = 0; tank < storages.length && next < want.size(); tank++) {
                    var st = want.get(next++).copy();
                    st.setAmount((int) Math.min(st.getAmount(), storages[tank].getCapacity()));
                    storages[tank].setFluid(st);
                }
                h.tank.onContentsChanged();
                if (next >= want.size()) return;
            }
    }

    /** ";set=field:value+field:value": sets fields of the controller (its class or a superclass) by reflection */
    private static void setFields(WorkableMultiblockMachine m, String list) {
        for (String one : list.split("\\+")) {
            String[] kv = one.split(":", 2);
            try {
                java.lang.reflect.Field f = null;
                for (Class<?> c = m.getClass(); c != null && f == null; c = c.getSuperclass())
                    try { f = c.getDeclaredField(kv[0]); } catch (NoSuchFieldException ignored) {}
                if (f == null) { log("  set: no field {}", kv[0]); continue; }
                f.setAccessible(true);
                Class<?> t = f.getType();
                if (t == double.class) f.setDouble(m, Double.parseDouble(kv[1]));
                else if (t == int.class) f.setInt(m, Integer.parseInt(kv[1]));
                else if (t == long.class) f.setLong(m, Long.parseLong(kv[1]));
                else if (t == boolean.class) f.setBoolean(m, Boolean.parseBoolean(kv[1]));
                else f.set(m, kv[1]);
                log("  set {} = {}", kv[0], kv[1]);
            } catch (Exception e) {
                log("  set {} failed: {}", kv[0], e.toString());
            }
        }
    }

    private static String inputs(WorkableMultiblockMachine m) {
        Map<String, Long> sum = new TreeMap<>();
        for (IMultiPart p : m.getParts()) {
            if (p instanceof ItemBusPartMachine b && b.getInventory().handlerIO == IO.IN)
                for (int k = 0; k < b.getInventory().getSlots(); k++) {
                    ItemStack st = b.getInventory().getStackInSlot(k);
                    if (!st.isEmpty()) sum.merge(BuiltInRegistries.ITEM.getKey(st.getItem()).toString(), (long) st.getCount(), Long::sum);
                }
            if (p instanceof FluidHatchPartMachine h && h.tank.getHandlerIO() == IO.IN)
                for (var s : h.tank.getStorages())
                    if (!s.getFluid().isEmpty())
                        sum.merge(BuiltInRegistries.FLUID.getKey(s.getFluid().getFluid()).toString(), (long) s.getFluidAmount(), Long::sum);
        }
        return sum.toString();
    }

    private static String outputs(WorkableMultiblockMachine m) {
        Map<String, Long> sum = new TreeMap<>();
        for (IMultiPart p : m.getParts()) {
            if (p instanceof ItemBusPartMachine b && b.getInventory().handlerIO == IO.OUT)
                for (int k = 0; k < b.getInventory().getSlots(); k++) {
                    ItemStack st = b.getInventory().getStackInSlot(k);
                    if (!st.isEmpty()) sum.merge(BuiltInRegistries.ITEM.getKey(st.getItem()).getPath(), (long) st.getCount(), Long::sum);
                }
            if (p instanceof FluidHatchPartMachine h && h.tank.getHandlerIO() == IO.OUT)
                for (var s : h.tank.getStorages())
                    if (!s.getFluid().isEmpty())
                        sum.merge(BuiltInRegistries.FLUID.getKey(s.getFluid().getFluid()).getPath(), (long) s.getFluidAmount(), Long::sum);
        }
        return sum.toString();
    }

    static void power(WorkableMultiblockMachine m) {
        for (IMultiPart p : m.getParts())
            if (p instanceof EnergyHatchPartMachine e && e.energyContainer.getHandlerIO() == IO.IN)
                e.energyContainer.setEnergyStored(e.energyContainer.getEnergyCapacity());
            else if (p instanceof com.gregtechceu.gtceu.common.machine.multiblock.part.LaserHatchPartMachine l) {
                try {
                    var f = l.getClass().getDeclaredField("buffer");
                    f.setAccessible(true);
                    var b = (com.gregtechceu.gtceu.api.machine.trait.NotifiableLaserContainer) f.get(l);
                    if (b.getHandlerIO() == IO.IN) b.setEnergyStored(b.getEnergyCapacity());
                } catch (ReflectiveOperationException ignored) {}
            } else if (p instanceof FluidHatchPartMachine h && h.getClass().getSimpleName().contains("Steam") && h.tank.getStorages().length > 0)
                h.tank.getStorages()[0].setFluid(com.gregtechceu.gtceu.common.data.GTMaterials.Steam.getFluid(h.tank.getTankCapacity(0)));
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    private static BlockState copyProp(BlockState from, BlockState to, net.minecraft.world.level.block.state.properties.Property prop) {
        return to.hasProperty(prop) ? to.setValue(prop, from.getValue(prop)) : to;
    }

    private static int meInHatches;
    static BlockPos place(ServerLevel level, BlockInfo[][][] blocks, BlockPos at, Block controllerBlock, Map<Block, Block> swap) {
        BlockPos controller = null;
        meInHatches = 0;
        for (int x = 0; x < blocks.length; x++)
            for (int y = 0; y < blocks[x].length; y++)
                for (int z = 0; z < blocks[x][y].length; z++) {
                    BlockInfo info = blocks[x][y][z];
                    if (info == null) continue;
                    BlockState state = info.getBlockState();
                    if (state == null || state.isAir()) continue;
                    boolean swapped = swap.containsKey(state.getBlock());
                    if (swapped) {
                        BlockState to = swap.get(state.getBlock()).defaultBlockState();
                        for (var prop : state.getProperties()) to = copyProp(state, to, prop); // keep facing etc.
                        state = to;
                    }
                    String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
                    // the preview may pick GTAA's wireless / pipeless parts; only keep them when asked for with swap=
                    if (!swapped && path.contains("pipeless_steam_vent")) path = "output_hatch";
                    if (!swapped && path.contains("pipeless_") && path.endsWith("_hatch")) {
                        state = GTMachines.STEAM_HATCH.getBlock().defaultBlockState();
                        path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
                    }
                    if (path.contains("energy_input_hatch") && !path.contains("_4a") && !path.contains("_16a") && !(swapped && path.contains("wireless")))
                        state = GTMachines.ENERGY_INPUT_HATCH[HATCH].getBlock().defaultBlockState();
                    else if (path.contains("data_access_hatch") && System.getenv("GTAA_FORMTEST_CREATIVE_DATA") != null)
                        state = com.gregtechceu.gtceu.common.data.machines.GTResearchMachines.CREATIVE_DATA_ACCESS_HATCH.getBlock().defaultBlockState();
                    else if (path.contains("maintenance_hatch")) state = GTMachines.AUTO_MAINTENANCE_HATCH.getBlock().defaultBlockState();
                    else if (path.endsWith("input_hatch") && !path.contains("steam") && !path.contains("energy") && System.getenv("GTAA_FORMTEST_MEIN") != null) {
                        // ME input parts; GTAA_FORMTEST_MEIN=one keeps only the first input hatch and fills the rest with GTAA_FORMTEST_MEIN_FILL
                        if ("one".equals(System.getenv("GTAA_FORMTEST_MEIN")) && meInHatches++ > 0)
                            state = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(System.getenv("GTAA_FORMTEST_MEIN_FILL"))).defaultBlockState();
                        else state = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("gtceu", "me_input_hatch")).defaultBlockState();
                    }
                    else if ((path.endsWith("input_bus") || path.endsWith("item_import_bus")) && !path.contains("steam") && System.getenv("GTAA_FORMTEST_MEIN") != null)
                        state = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("gtceu", "me_input_bus")).defaultBlockState();
                    else if (path.endsWith("input_hatch") && !path.contains("steam") && !path.contains("energy")) state = (System.getenv("GTAA_FORMTEST_HATCH9") != null
                            ? GTMachines.FLUID_IMPORT_HATCH_9X : GTMachines.FLUID_IMPORT_HATCH_4X)[GTValues.UV].getBlock().defaultBlockState();
                    else if ((path.endsWith("input_bus") || path.endsWith("item_import_bus")) && !path.contains("steam")) state = GTMachines.ITEM_IMPORT_BUS[GTValues.UV].getBlock().defaultBlockState();
                    else if ((path.endsWith("output_bus") || path.endsWith("item_export_bus")) && !path.contains("steam")) state = System.getenv("GTAA_FORMTEST_ME") != null
                            ? ForgeRegistries.BLOCKS.getValue(new ResourceLocation("gtceu", "me_output_bus")).defaultBlockState()
                            : GTMachines.ITEM_EXPORT_BUS[GTValues.UV].getBlock().defaultBlockState();
                    else if (path.endsWith("output_hatch") && !path.contains("steam") && !path.contains("energy") && !path.contains("dynamo"))
                        state = System.getenv("GTAA_FORMTEST_ME") != null
                                ? ForgeRegistries.BLOCKS.getValue(new ResourceLocation("gtceu", "me_output_hatch")).defaultBlockState()
                                : GTMachines.FLUID_EXPORT_HATCH[GTValues.UV].getBlock().defaultBlockState();
                    level.setBlock(at.offset(x, y, z), state, Block.UPDATE_ALL);
                    if (state.getBlock() == controllerBlock) controller = at.offset(x, y, z);
                }
        return controller;
    }
}
