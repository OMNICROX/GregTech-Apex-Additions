package com.omnicrox.gtaa.common.timebottle;

import com.omnicrox.gtaa.common.entity.GTAAEntities;
import com.omnicrox.gtaa.config.GTAACommonConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockSource;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.util.FakePlayer;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Time in a Bottle and Eternity Bottle: a port of NH-Utilities' TimeVial and EternityVial (Keriils, GPL-3.0; the idea
 * goes back to Random Things by lumien) to 1.20.1. Numbers, rules, sounds and textures are the original's:
 * <ul>
 * <li>the bottle gains 20 ticks every 20 ticks in a player's inventory;</li>
 * <li>use on a block: 4x for 600 ticks, costing 4 x 600 x 0.9965 ticks; use again: the speed doubles (up to 128x) for
 * the time left, costing speed x time left x 0.9965;</li>
 * <li>sneak + use on an accelerated block: the acceleration ends and its unused time goes back into the bottle;</li>
 * <li>sneak + first use: GregTech machines get plain extra ticks instead of progress (see TimeAcceleratorEntity);</li>
 * <li>every 30 seconds several bottles in one inventory are merged into the fullest; the others show -11:45:14.</li>
 * </ul>
 * The Eternity Bottle is the same and never pays. Added here: both work from a dispenser.
 */
public class TimeBottleItem extends Item {

    public static final String STORED = "StoredTicks";
    // referenced RandomThings
    private static final float[] SOUND_ARRAY_F = { 0.749154F, 0.793701F, 0.890899F, 1.059463F, 0.943874F, 0.890899F, 0.690899F };
    /** what an emptied duplicate holds: ha,.... 114514 */
    public static final long NUMBER_EER = -846280;

    private final boolean eternal;

    public TimeBottleItem(Properties properties, boolean eternal) {
        super(properties.stacksTo(1).rarity(eternal ? Rarity.EPIC : Rarity.COMMON).fireResistant());
        this.eternal = eternal;
    }

    public boolean isEternal() {
        return eternal;
    }

    public static long stored(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag == null ? 0 : tag.getLong(STORED);
    }

    public static void setStored(ItemStack stack, long ticks) {
        stack.getOrCreateTag().putLong(STORED, ticks);
    }

    private boolean consume(ItemStack stack, long ticks) {
        if (eternal) return true;
        long have = stored(stack);
        if (have < ticks) return false;
        setStored(stack, have - ticks);
        return true;
    }

    // ---- collecting time ----

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (eternal || level.isClientSide || !(entity instanceof Player player) || player instanceof FakePlayer) return;
        long time = level.getGameTime();
        if (GTAACommonConfig.TIME_BOTTLE_LIMIT_ONE.get() && time % 600 == 0) merge(player, stack);
        if (stack.getTag() == null || !stack.getTag().contains(STORED)) {
            setStored(stack, 0);
        } else if (time % 20 == 0) {
            long t = stored(stack);
            if (t == NUMBER_EER) return;
            setStored(stack, t + 20);
        }
    }

    private void merge(Player player, ItemStack stack) {
        for (ItemStack other : player.getInventory().items) {
            if (other.getItem() == this && other != stack) {
                long mine = stored(stack), theirs = stored(other);
                if (theirs >= 0 && mine >= theirs) {
                    setStored(stack, mine + theirs);
                    setStored(other, NUMBER_EER);
                }
            }
        }
    }

    // ---- spending it ----

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext ctx) {
        if (!GTAACommonConfig.TIME_BOTTLES.get()) return InteractionResult.PASS;
        Level level = ctx.getLevel();
        if (level.isClientSide) return InteractionResult.SUCCESS;
        Player player = ctx.getPlayer();
        apply((ServerLevel) level, ctx.getClickedPos(), stack, player != null && player.isShiftKeyDown());
        return InteractionResult.SUCCESS;
    }

    /** one use of the bottle on a block */
    public void apply(ServerLevel level, BlockPos pos, ItemStack stack, boolean sneaking) {
        TimeAcceleratorEntity eta = find(level, pos);
        double discount = GTAACommonConfig.TIME_BOTTLE_DISCOUNT.get();
        if (eta != null) {
            if (sneaking) {
                // take the unused time back
                if (!eternal && stack.getTag() != null) setStored(stack, stored(stack) + (long) eta.getTimeRate() * eta.getRemainingTime());
                eta.discard();
            } else {
                int rate = eta.getTimeRate();
                if (rate < TimeAcceleratorEntity.maxRate()) {
                    long remained = (long) rate * eta.getRemainingTime();
                    boolean reset = GTAACommonConfig.TIME_BOTTLE_RESET_TIME.get();
                    long needed = reset ? (long) ((2L * rate * TimeAcceleratorEntity.ACCELERATION_TICK - remained) * discount)
                            : (long) (remained * discount);
                    if (consume(stack, needed)) {
                        eta.setTimeRate(rate * 2);
                        if (reset) eta.setRemainingTime(TimeAcceleratorEntity.ACCELERATION_TICK);
                    }
                }
            }
        } else {
            eta = GTAAEntities.TIME_ACCELERATOR.get().create(level);
            if (eta == null) return;
            eta.setPos(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
            eta.setTimeRate(TimeAcceleratorEntity.initialRate());
            if (consume(stack, (long) (TimeAcceleratorEntity.initialRate() * 600 * discount))) {
                if (sneaking && !GTAACommonConfig.TIME_BOTTLE_NO_SHIFT.get()) eta.setMachineMode(false);
                level.addFreshEntity(eta);
            }
        }
        int i = eta.step();
        if (i >= SOUND_ARRAY_F.length) i = 0;
        level.playSound(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.NOTE_BLOCK_HARP.value(),
                SoundSource.BLOCKS, GTAACommonConfig.TIME_BOTTLE_VOLUME.get().floatValue(), SOUND_ARRAY_F[i]);
    }

    @Nullable
    public static TimeAcceleratorEntity find(Level level, BlockPos pos) {
        double x = pos.getX() + 0.5, y = pos.getY() + 0.5, z = pos.getZ() + 0.5, h = 0.01;
        List<TimeAcceleratorEntity> list = level.getEntitiesOfClass(TimeAcceleratorEntity.class,
                new AABB(x - h, y - h, z - h, x + h, y + h, z + h));
        return list.isEmpty() ? null : list.get(0);
    }

    /** not in the original: a dispenser uses the bottle on the block in front of it and keeps the bottle */
    public static final DispenseItemBehavior DISPENSE = (BlockSource source, ItemStack stack) -> {
        if (GTAACommonConfig.TIME_BOTTLES.get() && GTAACommonConfig.TIME_BOTTLE_DISPENSER.get()
                && stack.getItem() instanceof TimeBottleItem bottle) {
            Direction facing = source.getBlockState().getValue(DispenserBlock.FACING);
            bottle.apply(source.getLevel(), source.getPos().relative(facing), stack, false);
        }
        return stack;
    };

    // ---- the item on the ground does not go away ----

    @Override
    public boolean hasCustomEntity(ItemStack stack) {
        return true;
    }

    @Override
    public Entity createEntity(Level level, Entity location, ItemStack stack) {
        if (location instanceof ItemEntity item) {
            item.setUnlimitedLifetime();
            item.setInvulnerable(true);
        }
        return null;   // keep the entity that is there, now immortal
    }

    // ---- display ----

    private static MutableComponent time(ItemStack stack) {
        long seconds = stored(stack) / 20;
        return Component.literal("time: ").withStyle(ChatFormatting.WHITE)
                .append(Component.literal(seconds / 3600 + " hours ").withStyle(ChatFormatting.GOLD))
                .append(Component.literal(seconds % 3600 / 60 + " minutes ").withStyle(ChatFormatting.LIGHT_PURPLE))
                .append(Component.literal(seconds % 60 + " seconds").withStyle(ChatFormatting.GREEN));
    }

    /** "Eternity" in colours that run through the word */
    private static MutableComponent eternity() {
        String word = "Eternity";
        MutableComponent out = Component.empty();
        float base = (System.currentTimeMillis() % 3000L) / 3000f;
        for (int i = 0; i < word.length(); i++) {
            int rgb = Mth.hsvToRgb((base + i * 0.06f) % 1f, 0.75f, 1f);
            out.append(Component.literal(String.valueOf(word.charAt(i))).withStyle(Style.EMPTY.withColor(rgb)));
        }
        return out;
    }

    /** the name above the hotbar carries the time; the item's real name does not, or it would pop up every second */
    @Override
    public Component getHighlightTip(ItemStack stack, Component displayName) {
        MutableComponent name = displayName.copy().append(" ");
        return eternal ? name.append(Component.literal("time: ").withStyle(ChatFormatting.WHITE)).append(eternity())
                : name.append(time(stack));
    }

    /** the stored time changes every second: that must not replay the "item raised" animation in the hand */
    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || oldStack.getItem() != newStack.getItem();
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tip, TooltipFlag flag) {
        tip.add(eternal ? eternity() : time(stack));
        if (!com.omnicrox.gtaa.client.ClientKeys.shiftDown()) {
            tip.add(Component.literal("Hold Shift for details").withStyle(ChatFormatting.DARK_GRAY));
            return;
        }
        boolean boost = GTAACommonConfig.TIME_BOTTLE_BOOST.get();
        String line = "------------------------------";
        ChatFormatting g = ChatFormatting.GRAY;
        tip.add(Component.literal(line).withStyle(ChatFormatting.DARK_GRAY));
        tip.add(Component.literal("Use on a block to accelerate it for 30 seconds.").withStyle(g));
        tip.add(Component.literal("Possesses 6 acceleration gradients: " + (boost ? "[8->256]" : "[4->128]") + ". Each further use doubles it.").withStyle(g));
        tip.add(Component.literal("Sneak + use on an accelerated block: stop, and take the unused time back.").withStyle(g));
        if (!eternal) {
            tip.add(Component.literal(line).withStyle(ChatFormatting.DARK_GRAY));
            tip.add(Component.literal("Collects a second every second while you carry it.").withStyle(g));
            tip.add(Component.literal("Checks every 30 seconds if you carry several bottles:").withStyle(g));
            tip.add(Component.literal("their time is added to the fullest one, and the others are set to").withStyle(g));
            tip.add(Component.literal("Uh...114514.   -11 hours -45 minutes -14 seconds.").withStyle(g));
        }
        tip.add(Component.literal(line).withStyle(ChatFormatting.DARK_GRAY));
        tip.add(Component.literal("The rules for GT machine acceleration are as follows:").withStyle(g));
        tip.add(Component.literal("By default the working time of the running recipe is added to directly:").withStyle(g));
        tip.add(Component.literal("time + acceleration multiplier * "
                + GTAACommonConfig.TIME_BOTTLE_GT_DISCOUNT.get().floatValue() + " every tick. The recipe must take >= 2 ticks.").withStyle(g));
        tip.add(Component.literal("Sneak on the first use and the machine gets plain extra ticks instead.").withStyle(g));
        tip.add(Component.literal(line).withStyle(ChatFormatting.DARK_GRAY));
    }
}
