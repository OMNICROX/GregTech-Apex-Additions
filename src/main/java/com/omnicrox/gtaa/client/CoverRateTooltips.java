package com.omnicrox.gtaa.client;

import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.common.cover.CoverRates;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** the real transfer rate on GTCEu's pumps, regulators, conveyors and robot arms */
@Mod.EventBusSubscriber(modid = GTAA.MOD_ID, value = Dist.CLIENT)
public final class CoverRateTooltips {

    private CoverRateTooltips() {}

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        CoverRates.fixTooltip(event.getItemStack(), event.getToolTip());
    }
}
