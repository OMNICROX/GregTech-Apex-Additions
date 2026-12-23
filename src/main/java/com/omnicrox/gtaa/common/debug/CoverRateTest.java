package com.omnicrox.gtaa.common.debug;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.cover.CoverBehavior;
import com.gregtechceu.gtceu.api.cover.CoverDefinition;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.common.cover.PumpCover;
import com.gregtechceu.gtceu.common.data.GTCovers;
import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.common.cover.CoverRates;
import com.omnicrox.gtaa.config.GTAACommonConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * GTAA_COVERRATETEST=1 on the dev server: a pump, regulator, conveyor and robot arm of every tier between two OpV Super
 * Tanks / Chests; measures what each really moves in a second (OpV pumps: half a second, the tank holds no more) and
 * reads the item's tooltip. Then: a UIV regulator on "transfer exact" with a huge amount, and the same limits with
 * config covers.highTierSpeeds off. Logs "[coverrate] FAIL" per difference, "[coverrate] done, N failures" at the end.
 */
@Mod.EventBusSubscriber(modid = GTAA.MOD_ID)
public final class CoverRateTest {

    private CoverRateTest() {}

    private static final BlockPos BASE = new BlockPos(31000, 70, 0);
    private static final String[] KINDS = { "electric_pump", "fluid_regulator", "conveyor_module", "robot_arm" };
    private static final int EXACT = 1_500_000_000;
    private static int t = -1, failures;

    @SubscribeEvent
    public static void onStarted(ServerStartedEvent event) {
        if (System.getenv("GTAA_COVERRATETEST") != null) t = 0;
    }

    private static void log(String s, Object... args) {
        GTAA.LOGGER.info("[coverrate] " + s, args);
    }

    private static void check(boolean ok, String what) {
        if (!ok) failures++;
        log("{} {}", ok ? "ok  " : "FAIL", what);
    }

    private static CoverDefinition[] covers(int kind) {
        return switch (kind) {
            case 0 -> GTCovers.PUMPS;
            case 1 -> GTCovers.FLUID_REGULATORS;
            case 2 -> GTCovers.CONVEYORS;
            default -> GTCovers.ROBOT_ARMS;
        };
    }

    private static BlockPos at(int kind, int index) {
        return BASE.offset(kind * 4, 0, index * 2);
    }

    /** per second; written out so that a wrong formula in CoverRates shows */
    private static long expected(int kind, int tier, boolean fast) {
        long steps = fast ? tier : Math.min(tier, GTValues.LuV);
        return kind < 2 ? 20 * 64 * (long) Math.pow(4, steps - 1) : 2 * (long) Math.pow(4, steps);
    }

    private static Object get(Object o, String field) throws ReflectiveOperationException {
        return field(o, field).get(o);
    }

    private static Field field(Object o, String name) throws ReflectiveOperationException {
        for (Class<?> c = o.getClass(); c != null; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {}
        }
        throw new NoSuchFieldException(name);
    }

    private static void fill(ServerLevel level, BlockPos pos, boolean fluid, boolean full) throws ReflectiveOperationException {
        MetaMachine m = MetaMachine.getMachine(level, pos);
        field(m, "stored").set(m, fluid ? full ? new FluidStack(Fluids.WATER, 1000) : FluidStack.EMPTY :
                full ? new ItemStack(Items.COBBLESTONE) : ItemStack.EMPTY);
        field(m, "storedAmount").set(m, full ? (long) get(m, "maxAmount") : 0L);
    }

    private static long stored(ServerLevel level, BlockPos pos) throws ReflectiveOperationException {
        return (long) get(MetaMachine.getMachine(level, pos), "storedAmount");
    }

    private static CoverBehavior place(ServerLevel level, int kind, int index) {
        var holder = MetaMachine.getMachine(level, at(kind, index)).getCoverContainer();
        if (holder.getCoverAtSide(Direction.EAST) != null) holder.removeCover(false, Direction.EAST, null);
        if (!holder.placeCoverOnSide(Direction.EAST, ItemStack.EMPTY, covers(kind)[index], null)) return null;
        return holder.getCoverAtSide(Direction.EAST);
    }

    private static void reset(ServerLevel level, boolean opv) throws ReflectiveOperationException {
        int last = GTCovers.PUMPS.length - 1;
        for (int kind = 0; kind < 4; kind++) for (int i = 0; i <= last; i++) {
            if (opv != (kind < 2 && i == last)) continue;
            fill(level, at(kind, i), kind < 2, true);
            fill(level, at(kind, i).east(), kind < 2, false);
        }
    }

    private static void measure(ServerLevel level, boolean fast, boolean opv) throws ReflectiveOperationException {
        int last = GTCovers.PUMPS.length - 1;
        for (int kind = 0; kind < 4; kind++) for (int i = 0; i <= last; i++) {
            if (opv != (kind < 2 && i == last)) continue;
            int tier = GTCovers.ALL_TIERS[i];
            long moved = stored(level, at(kind, i).east()), want = expected(kind, tier, fast) / (opv && fast ? 2 : 1);
            check(moved == want, GTValues.VN[tier] + " " + KINDS[kind] + (fast ? "" : " (config off)") + ": moved " + moved +
                    ", expected " + want);
        }
    }

    private static void tooltips(boolean fast) {
        for (int kind = 0; kind < 4; kind++) for (int i = 0; i < GTCovers.PUMPS.length; i++) {
            int tier = GTCovers.ALL_TIERS[i];
            var item = ForgeRegistries.ITEMS.getValue(new ResourceLocation("gtceu", GTValues.VN[tier].toLowerCase(Locale.ROOT) + "_" + KINDS[kind]));
            ItemStack stack = new ItemStack(item);
            List<Component> lines = new ArrayList<>();
            item.appendHoverText(stack, null, lines, net.minecraft.world.item.TooltipFlag.NORMAL);
            String before = lines.stream().map(Component::getString).filter(s -> s.contains("Rate")).toList().toString();
            CoverRates.fixTooltip(stack, lines);
            String after = lines.stream().map(Component::getString).filter(s -> s.contains("Rate")).toList().toString();
            long want = expected(kind, tier, fast) / (kind < 2 ? 20 : 1);
            check(after.contains(" §f" + String.format(Locale.ROOT, "%,d", want) + (kind < 2 ? " mB/t" : " items/s")), stack.getHoverName().getString() + " tooltip " + before + " -> " + after);
        }
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent event) {
        if (t < 0 || event.phase != TickEvent.Phase.END) return;
        t++;
        ServerLevel level = event.getServer().overworld();
        int last = GTCovers.PUMPS.length - 1, uiv = GTValues.UIV - GTValues.LV;
        try {
            if (t == 20) {
                GTAACommonConfig.HIGH_TIER_COVER_SPEEDS.set(true);     // set() also writes the file
                for (int x = 0; x <= 16; x += 16) for (int z = 0; z <= 32; z += 16)
                    level.setChunkForced((BASE.getX() + x) >> 4, (BASE.getZ() + z) >> 4, true);
            } else if (t == 40) {
                check(covers(0).length == GTValues.OpV, "covers go up to OpV");
                for (int kind = 0; kind < 4; kind++) {
                    var block = GTRegistries.MACHINES.get(new ResourceLocation("gtceu", kind < 2 ? "opv_quantum_tank" : "opv_quantum_chest")).getBlock();
                    for (int i = 0; i <= last; i++) {
                        level.setBlockAndUpdate(at(kind, i), block.defaultBlockState());
                        level.setBlockAndUpdate(at(kind, i).east(), block.defaultBlockState());
                    }
                }
            } else if (t == 60 || t == 200) {
                if (t == 200) GTAACommonConfig.HIGH_TIER_COVER_SPEEDS.set(false);
                for (int kind = 0; kind < 4; kind++) for (int i = 0; i <= last; i++) {
                    CoverBehavior cover = place(level, kind, i);
                    if (cover == null) check(false, "could not place " + KINDS[kind] + " " + i);
                    // its screen builds with these limits
                    else if (cover instanceof com.gregtechceu.gtceu.api.cover.IUICover ui) ui.createUIWidget();
                }
                // a cover saved with the high limit, loaded with the config off
                if (t == 200) field(MetaMachine.getMachine(level, at(0, last)).getCoverContainer().getCoverAtSide(Direction.EAST), "transferRate")
                        .set(MetaMachine.getMachine(level, at(0, last)).getCoverContainer().getCoverAtSide(Direction.EAST), 1 << 30);
                tooltips(t == 60);
                // let them run first: a cover that had nothing to move still has its last second's budget
                reset(level, false);
                reset(level, true);
            } else if (t == 100 || t == 240) {
                reset(level, false);
                if (t == 240) reset(level, true);
            } else if (t == 120 || t == 260) {
                measure(level, t == 120, false);
                if (t == 260) measure(level, false, true);
                else reset(level, true);
            } else if (t == 130) {
                measure(level, true, true);
                // transfer exact, more than one second's worth of a UIV regulator
                var cover = MetaMachine.getMachine(level, at(1, uiv)).getCoverContainer().getCoverAtSide(Direction.EAST);
                field(cover, "transferMode").set(cover, com.gregtechceu.gtceu.common.cover.data.TransferMode.TRANSFER_EXACT);
                field(cover, "globalTransferLimit").set(cover, EXACT);
                fill(level, at(1, uiv), true, true);
                fill(level, at(1, uiv).east(), true, false);
            } else if (t == 190) {
                long moved = stored(level, at(1, uiv).east()), most = 4L * 20 * PumpCover.PUMP_SCALING.applyAsInt(GTValues.UIV);
                check(moved >= EXACT && moved % EXACT == 0 && moved <= most, "UIV regulator, transfer exact " + EXACT + ": moved " + moved + " in 3 s");
            } else if (t == 270) {
                GTAACommonConfig.HIGH_TIER_COVER_SPEEDS.set(true);
                log("done, {} failures", failures);
                t = -1;
                event.getServer().halt(false);
            }
        } catch (Throwable e) {
            log("FAIL {}", e.toString());
            for (var el : e.getStackTrace()) log("  at {}", el);
            t = -1;
            event.getServer().halt(false);
        }
    }
}
