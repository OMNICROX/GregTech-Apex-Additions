package com.omnicrox.gtaa.client;

import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.config.GTAAClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;

/**
 * NEI Rewrite builds its item list on the first inventory open and reads every recipe from JEI on the first recipe
 * lookup: with this pack's ~76,000 items and ~280,000 recipes that is a freeze of a few seconds and of ~20 seconds in
 * the middle of play. This runs both right after JEI has started (still part of joining the world) through NEI's own
 * public entry points, so the first E / U / R opens at once. Nothing happens without NEI or with the option off; if
 * NEI changes those methods it simply falls back to building them lazily as before.
 */
@Mod.EventBusSubscriber(modid = GTAA.MOD_ID, value = Dist.CLIENT)
public final class RecipeViewerWarmup {

    private static volatile boolean pending;

    private RecipeViewerWarmup() {}

    /** JEI's runtime is ready (world join or /reload): warm NEI up on the next client tick */
    public static void schedule() {
        try {
            if (GTAAClientConfig.WARM_UP_NEI.get() && ModList.get().isLoaded("notenoughitems")) pending = true;
        } catch (Throwable ignored) {}
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        if (!pending || event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        pending = false;
        long t0 = System.nanoTime();
        try {
            Class<?> items = Class.forName("codechicken.nei.ItemList");
            if (!(Boolean) items.getMethod("isLoaded").invoke(null)) items.getMethod("load").invoke(null);
            long t1 = System.nanoTime();
            Object views = Class.forName("codechicken.nei.recipe.RecipeIndex").getMethod("totalViews").invoke(null);
            GTAA.LOGGER.info("[GTAA] NEI warmed up while joining: item list {} ms, {} recipe views indexed in {} ms",
                    (t1 - t0) / 1_000_000, views, (System.nanoTime() - t1) / 1_000_000);
        } catch (Throwable t) {
            GTAA.LOGGER.warn("[GTAA] NEI warm-up skipped (NEI builds its lists on first use instead): {}", t.toString());
        }
    }
}
