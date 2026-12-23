package com.omnicrox.gtaa.common.cover;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.cover.CoverDefinition;
import com.gregtechceu.gtceu.api.item.IComponentItem;
import com.gregtechceu.gtceu.common.cover.ConveyorCover;
import com.gregtechceu.gtceu.common.cover.PumpCover;
import com.gregtechceu.gtceu.common.data.GTCovers;
import com.gregtechceu.gtceu.common.item.CoverPlaceBehavior;
import com.gregtechceu.gtceu.utils.FormattingUtil;
import com.omnicrox.gtaa.config.GTAACommonConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * How fast GTCEu's tiered covers are. GTCEu makes a pump, fluid regulator, conveyor and robot arm 4x faster per tier
 * but stops at LuV, so ZPM to OpV are all as fast as LuV. GT5U goes on 4x per tier (MetaGeneratedItem01: pumps 32 L/t
 * at LV to 2,147,483,647 at MAX); with config covers.highTierSpeeds so do these. LV to LuV are untouched.
 */
public final class CoverRates {

    private CoverRates() {}

    private static final String FLUID_LINE = "gtceu.universal.tooltip.fluid_transfer_rate";
    private static final String ITEM_LINE = "gtceu.universal.tooltip.item_transfer_rate";
    private static final String STACK_LINE = "gtceu.universal.tooltip.item_transfer_rate_stacks";

    /** GTCEu's rate at LuV, 4x per tier above it (at most what an int holds) */
    public static int above(int tier, int gtceuRate) {
        if (tier <= GTValues.LuV || !GTAACommonConfig.highTierCoverSpeeds()) return gtceuRate;
        return (int) Math.min(Integer.MAX_VALUE, (long) gtceuRate << (2 * (tier - GTValues.LuV)));
    }

    /** puts the cover's real rate into its item's tooltip (GTCEu's text is wrong for most conveyors and robot arms too) */
    public static void fixTooltip(ItemStack stack, List<Component> lines) {
        if (!(stack.getItem() instanceof IComponentItem item)) return;
        for (var component : item.getComponents()) {
            if (!(component instanceof CoverPlaceBehavior place)) continue;
            Component line = rateLine(place.coverDefinition());
            if (line == null) return;
            for (int i = 0; i < lines.size(); i++) {
                if (lines.get(i).getContents() instanceof TranslatableContents t && (FLUID_LINE.equals(t.getKey()) ||
                        ITEM_LINE.equals(t.getKey()) || STACK_LINE.equals(t.getKey())))
                    lines.set(i, line);
            }
            return;
        }
    }

    private static Component rateLine(CoverDefinition cover) {
        int tier = Math.max(tierOf(GTCovers.PUMPS, cover), tierOf(GTCovers.FLUID_REGULATORS, cover));
        if (tier > 0)
            return Component.translatable(FLUID_LINE, FormattingUtil.formatNumbers(PumpCover.PUMP_SCALING.applyAsInt(tier)));
        tier = Math.max(tierOf(GTCovers.CONVEYORS, cover), tierOf(GTCovers.ROBOT_ARMS, cover));
        if (tier > 0)
            return Component.translatable(ITEM_LINE, FormattingUtil.formatNumbers(ConveyorCover.CONVEYOR_SCALING.applyAsInt(tier)));
        return null;
    }

    /** the arrays start at LV; 0 = not in it */
    private static int tierOf(CoverDefinition[] covers, CoverDefinition cover) {
        for (int i = 0; i < covers.length; i++) if (covers[i] == cover) return GTCovers.ALL_TIERS[i];
        return 0;
    }
}
