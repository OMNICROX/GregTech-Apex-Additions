package com.omnicrox.gtaa.common.guide;

import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.config.GTAACommonConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/** the quest book (and optionally the Apex Guide) on a player's first join (gtapexadditions-common.toml: guide) */
@Mod.EventBusSubscriber(modid = GTAA.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class GuideGift {

    private GuideGift() {}

    private static final String TAG = "gtapexadditions_guide_given";
    private static final String QUEST_TAG = "gtapexadditions_quest_book_given";

    public static ItemStack guide() {
        Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation("apexguide", "guide"));
        if (item == null) return ItemStack.EMPTY;
        ItemStack s = new ItemStack(item);
        CompoundTag t = new CompoundTag();
        t.putString("guideId", GTAA.id("guide").toString());
        s.setTag(t);
        return s;
    }

    /** books from before the Apex Guide became its own mod (GuideME items pointing at our guide) become Apex Guides */
    private static void swapOldBooks(Player p) {
        ItemStack fresh = guide();
        if (fresh.isEmpty()) return;
        var inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (s.isEmpty() || s.getTag() == null) continue;
            var key = ForgeRegistries.ITEMS.getKey(s.getItem());
            if (key != null && key.getNamespace().equals("guideme")
                    && GTAA.id("guide").toString().equals(s.getTag().getString("guideId"))) {
                inv.setItem(i, fresh.copy());
            }
        }
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        Player p = e.getEntity();
        if (p.level().isClientSide) return;
        swapOldBooks(p);
        CompoundTag data = p.getPersistentData();
        CompoundTag keep = data.getCompound(Player.PERSISTED_NBT_TAG);
        if (GTAACommonConfig.GIVE_QUEST_BOOK.get() && !keep.getBoolean(QUEST_TAG)) {
            Item book = ForgeRegistries.ITEMS.getValue(new ResourceLocation("ftbquests", "book"));
            if (book != null && book != net.minecraft.world.item.Items.AIR) {
                give(p, new ItemStack(book));
                keep.putBoolean(QUEST_TAG, true);
            }
        }
        if (GTAACommonConfig.GIVE_GUIDE.get() && !keep.getBoolean(TAG)) {
            ItemStack g = guide();
            if (!g.isEmpty()) {
                give(p, g);
                keep.putBoolean(TAG, true);
            }
        }
        data.put(Player.PERSISTED_NBT_TAG, keep);
    }

    private static void give(Player p, ItemStack s) {
        if (!p.getInventory().add(s)) p.drop(s, false);
    }
}
