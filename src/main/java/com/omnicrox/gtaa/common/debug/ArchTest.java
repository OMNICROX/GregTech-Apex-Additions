package com.omnicrox.gtaa.common.debug;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.machine.multiblock.part.EnergyHatchPartMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ItemBusPartMachine;
import com.lowdragmc.lowdraglib.utils.BlockInfo;
import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.common.arch.ArchShapes;
import com.omnicrox.gtaa.common.data.GTAAGTPPMachines;
import com.omnicrox.gtaa.common.machine.multiblock.ArchitectureFabricatorMachine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * GTAA_ARCHTEST=1 on the dev server (needs RE:Architecture Craft + Chipped in devmods): builds the Architecture Fabricator
 * with an ME Pattern Buffer under the controller, then 1) shape target: oak planks, stone, oak slabs in the bus; 2) Chipped
 * target: oak planks -> a Chipped oak plank variant; 3) no target, a processing pattern "4 stone -> shape" pushed into the
 * pattern buffer. Logs what comes out.
 */
@Mod.EventBusSubscriber(modid = GTAA.MOD_ID)
public final class ArchTest {

    private ArchTest() {}

    private static int t = -1;
    private static BlockPos pos;

    @SubscribeEvent
    public static void onStarted(ServerStartedEvent event) {
        if (System.getenv("GTAA_ARCHTEST") != null) t = 0;
    }

    private static void log(String s, Object... args) {
        GTAA.LOGGER.info("[archtest] " + s, args);
    }

    private static ItemStack item(String id, int n) {
        var i = BuiltInRegistries.ITEM.get(new ResourceLocation(id));
        return i == Items.AIR ? ItemStack.EMPTY : new ItemStack(i, n);
    }

    private static ItemBusPartMachine bus(ArchitectureFabricatorMachine m, IO io) {
        for (IMultiPart p : m.getParts())
            if (p instanceof ItemBusPartMachine b && b.getInventory().handlerIO == io && b.getClass() == ItemBusPartMachine.class) return b;
        return null;
    }

    private static String dump(ItemBusPartMachine b) {
        StringBuilder s = new StringBuilder();
        if (b == null) return "no bus";
        for (int k = 0; k < b.getInventory().getSlots(); k++) {
            ItemStack st = b.getInventory().getStackInSlot(k);
            if (st.isEmpty()) continue;
            int shape = ArchShapes.shapeOf(st);
            s.append(st.getCount()).append("x ").append(BuiltInRegistries.ITEM.getKey(st.getItem()));
            if (shape >= 0) s.append("[").append(ArchShapes.title(shape)).append(" of ").append(ArchShapes.baseOf(st)).append("]");
            s.append("; ");
        }
        return s.toString();
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent event) {
        if (t < 0 || event.phase != TickEvent.Phase.END) return;
        t++;
        var server = event.getServer();
        ServerLevel level = server.overworld();
        try {
            if (t == 20) {
                for (int cx = -1; cx <= 2; cx++) for (int cz = -1; cz <= 2; cz++) level.setChunkForced(13000 / 16 + cx, cz, true);
            } else if (t == 60) {
                var def = GTAAGTPPMachines.ARCHITECTURE_FABRICATOR;
                pos = place(level, def.getMatchingShapes().get(0).getBlocks(), new BlockPos(13000, 70, 0), def.getBlock());
                if (com.gregtechceu.gtceu.common.data.machines.GTAEMachines.ME_PATTERN_BUFFER != null)
                    level.setBlock(pos.below(), com.gregtechceu.gtceu.common.data.machines.GTAEMachines.ME_PATTERN_BUFFER.getBlock().defaultBlockState(),
                            Block.UPDATE_ALL);
                log("RE:Arch available={} pages={} chipped variant test item={}", ArchShapes.available(), ArchShapes.pages().length,
                        item("chipped:oak_planks_mosaic", 1));
            } else if (t == 200 || t == 500 || t == 800) {
                var m = (ArchitectureFabricatorMachine) MetaMachine.getMachine(level, pos);
                log("t{} formed={} parts={}", t, m != null && m.isFormed(), m == null ? 0 : m.getParts().size());
                if (m == null || !m.isFormed()) return;
                var in = bus(m, IO.IN);
                var out = bus(m, IO.OUT);
                if (t > 200) log("   result of step {}: out=[{}] left=[{}]", t == 500 ? 1 : 2, dump(out), dump(in));
                for (int k = 0; k < out.getInventory().getSlots(); k++) out.getInventory().setStackInSlot(k, ItemStack.EMPTY);
                for (int k = 0; k < in.getInventory().getSlots(); k++) in.getInventory().setStackInSlot(k, ItemStack.EMPTY);
                if (t == 200) {
                    int shape = ArchShapes.pages()[0][0];
                    m.setShape(shape);
                    in.getInventory().setStackInSlot(0, new ItemStack(Items.OAK_PLANKS, 64));
                    in.getInventory().setStackInSlot(1, new ItemStack(Items.STONE, 32));
                    in.getInventory().setStackInSlot(2, new ItemStack(Items.OAK_SLAB, 16));
                    log("   step 1: shape {} '{}' used {} made {} (slab used {})", shape, ArchShapes.title(shape), ArchShapes.used(shape, false),
                            ArchShapes.made(shape), ArchShapes.used(shape, true));
                } else if (t == 500) {
                    ItemStack v = item("chipped:oak_planks_mosaic", 1);
                    m.setShape(-1);
                    var f = ArchitectureFabricatorMachine.class.getDeclaredField("variant");
                    f.setAccessible(true);
                    ((com.gregtechceu.gtceu.api.transfer.item.CustomItemStackHandler) f.get(m)).setStackInSlot(0, v);
                    in.getInventory().setStackInSlot(0, new ItemStack(Items.OAK_PLANKS, 32));
                    in.getInventory().setStackInSlot(1, new ItemStack(Items.STONE, 8));
                    log("   step 2: variant {} target text set", v);
                } else {
                    m.setShape(-1);
                    var f = ArchitectureFabricatorMachine.class.getDeclaredField("variant");
                    f.setAccessible(true);
                    ((com.gregtechceu.gtceu.api.transfer.item.CustomItemStackHandler) f.get(m)).setStackInSlot(0, ItemStack.EMPTY);
                    patternStep(m);
                }
                m.getRecipeLogic().markLastRecipeDirty();
                m.getRecipeLogic().updateTickSubscription();
            } else if (t > 200 && t < 1100) {
                var m = (ArchitectureFabricatorMachine) MetaMachine.getMachine(level, pos);
                if (m != null && m.isFormed()) {
                    for (IMultiPart p : m.getParts())
                        if (p instanceof EnergyHatchPartMachine e && e.energyContainer.getHandlerIO() == IO.IN)
                            e.energyContainer.setEnergyStored(e.energyContainer.getEnergyCapacity());
                    if (t % 50 == 0) {
                        var rl = m.getRecipeLogic();
                        var last = rl.getLastRecipe();
                        log("   t{} status={} progress={}/{} parallels={} out=[{}]", t, rl.getStatus(), rl.getProgress(), rl.getMaxProgress(),
                                last == null ? 0 : last.parallels, dump(bus(m, IO.OUT)));
                    }
                }
            } else if (t >= 1100) {
                var m = (ArchitectureFabricatorMachine) MetaMachine.getMachine(level, pos);
                if (m != null) log("   result of step 3: out=[{}]", dump(bus(m, IO.OUT)));
                t = 4000;
            }
        } catch (Throwable e) {
            log("FAIL {}", e.toString());
            for (var el : e.getStackTrace()) if (el.getClassName().contains("omnicrox")) log("  at {}", el);
            t = 4000;
        }
        if (t >= 4000) {
            log("end");
            t = -1;
            server.halt(false);
        }
    }

    /** a processing pattern "4 stone -> <shape> of stone" in the buffer's first slot, then 4 stone pushed into it */
    private static void patternStep(ArchitectureFabricatorMachine m) {
        for (IMultiPart p : m.getParts()) {
            if (!(p instanceof com.gregtechceu.gtceu.integration.ae2.machine.MEPatternBufferPartMachine pb)) continue;
            int shape = ArchShapes.pages()[1][0];
            ItemStack target = ArchShapes.result(shape, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), ArchShapes.made(shape));
            var in = new appeng.api.stacks.GenericStack[] { new appeng.api.stacks.GenericStack(appeng.api.stacks.AEItemKey.of(Items.STONE), 4) };
            var outs = new appeng.api.stacks.GenericStack[] { new appeng.api.stacks.GenericStack(appeng.api.stacks.AEItemKey.of(target), target.getCount()) };
            ItemStack pattern = appeng.api.crafting.PatternDetailsHelper.encodeProcessingPattern(in, outs);
            pb.getTerminalPatternInventory().setItemDirect(0, pattern);
            var details = appeng.api.crafting.PatternDetailsHelper.decodePattern(pattern, m.getLevel());
            var kc = new appeng.api.stacks.KeyCounter();
            kc.add(appeng.api.stacks.AEItemKey.of(Items.STONE), 4);
            boolean pushed = false;
            try {
                var f = com.gregtechceu.gtceu.integration.ae2.machine.MEPatternBufferPartMachine.class.getDeclaredField("detailsSlotMap");
                f.setAccessible(true);
                @SuppressWarnings("unchecked")
                var map = (com.google.common.collect.BiMap<appeng.api.crafting.IPatternDetails,
                        com.gregtechceu.gtceu.integration.ae2.machine.MEPatternBufferPartMachine.InternalSlot>) f.get(pb);
                var slot = map.get(details);
                if (slot != null) {
                    slot.pushPattern(details, new appeng.api.stacks.KeyCounter[] { kc });
                    pushed = true;
                }
                log("   step 3: pattern '{}' of stone x{} (uses {} stone), slots mapped={}, pushed={}", ArchShapes.title(shape), target.getCount(),
                        ArchShapes.used(shape, false), map.size(), pushed);
            } catch (Exception e) {
                log("   step 3 failed: {}", e.toString());
            }
        }
    }

    private static BlockPos place(ServerLevel level, BlockInfo[][][] blocks, BlockPos at, Block controllerBlock) {
        BlockPos controller = null;
        for (int x = 0; x < blocks.length; x++)
            for (int y = 0; y < blocks[x].length; y++)
                for (int z = 0; z < blocks[x][y].length; z++) {
                    BlockInfo info = blocks[x][y][z];
                    if (info == null) continue;
                    BlockState state = info.getBlockState();
                    if (state == null || state.isAir()) continue;
                    var key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
                    String path = key.getPath();
                    if (path.contains("energy_input_hatch")) state = GTMachines.ENERGY_INPUT_HATCH[GTValues.IV].getBlock().defaultBlockState();
                    else if (path.contains("maintenance_hatch")) state = GTMachines.AUTO_MAINTENANCE_HATCH.getBlock().defaultBlockState();
                    else if (path.endsWith("input_bus")) state = GTMachines.ITEM_IMPORT_BUS[GTValues.IV].getBlock().defaultBlockState();
                    else if (path.endsWith("output_bus")) state = GTMachines.ITEM_EXPORT_BUS[GTValues.IV].getBlock().defaultBlockState();
                    level.setBlock(at.offset(x, y, z), state, Block.UPDATE_ALL);
                    if (state.getBlock() == controllerBlock) controller = at.offset(x, y, z);
                }
        return controller;
    }
}
