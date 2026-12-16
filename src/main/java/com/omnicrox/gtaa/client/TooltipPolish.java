package com.omnicrox.gtaa.client;

import com.gregtechceu.gtceu.api.GTValues;
import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.config.GTAAClientConfig;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * One colour scheme for every GTAA description (V, Dec 15: "colored texts in different areas need work"): inside the
 * plain grey text of a GTAA item's tooltip, numbers (counts, percentages, multipliers, amounts with their unit) turn
 * aqua and voltage tier names (LV, LuV, UXV ...) take their GregTech tier colour, the way GT: New Horizons writes its
 * tooltips. Only grey runs are touched, so lines that already carry their own colours keep them. Client config
 * tooltips.highlightNumbers.
 */
@Mod.EventBusSubscriber(modid = GTAA.MOD_ID, value = Dist.CLIENT)
public final class TooltipPolish {

    private TooltipPolish() {}

    private static final String TIERS = "ULV|LV|MV|HV|EV|IV|LuV|ZPM|UV|UHV|UEV|UIV|UXV|OpV|MAX";
    /** a number with its unit / multiplier sign, or a tier name (not after "Mk", where it is a roman numeral) */
    private static final Pattern TOKEN = Pattern.compile(
            "\\d+\\^\\([^)]*\\)|(?<![\\w.^])(?<!\\^\\()(?:[x×]\\s?)?[-+]?\\d(?:[\\d,]*\\d)?(?:\\.\\d+)?(?:\\s?(?:%|x\\b|EU/t|EU\\b|mB/s|mB\\b|L/s|L\\b|A\\b|ticks?\\b|t\\b|s\\b|K\\b|min\\b|h\\b))?" +
                    "|(?<!Mk[- ]|MK[- ])\\b(?:" + TIERS + ")\\b");

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onTooltip(ItemTooltipEvent event) {
        if (!GTAAClientConfig.TOOLTIP_HIGHLIGHT.get()) return;
        var key = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(event.getItemStack().getItem());
        if (key == null || !GTAA.MOD_ID.equals(key.getNamespace())) return;
        List<Component> lines = event.getToolTip();
        for (int i = 1; i < lines.size(); i++) {
            String coded = TooltipDump.codes(lines.get(i));
            if (coded.indexOf('#') >= 0 && coded.contains("§#")) continue;     // a colour with no legacy code: leave it
            String polished = polish(coded);
            if (!polished.equals(coded)) lines.set(i, Component.literal(polished));
        }
    }

    /** highlight numbers and tier names inside the grey (section-sign 7) runs of a coded line */
    static String polish(String s) {
        StringBuilder out = new StringBuilder();
        char colour = 'r';
        int i = 0;
        while (i < s.length()) {
            char ch = s.charAt(i);
            if (ch == '§' && i + 1 < s.length()) {
                char c = Character.toLowerCase(s.charAt(i + 1));
                if ("0123456789abcdefr".indexOf(c) >= 0) colour = c;
                out.append(ch).append(s.charAt(i + 1));
                i += 2;
                continue;
            }
            int j = s.indexOf('§', i);
            if (j < 0) j = s.length();
            String run = s.substring(i, j);
            out.append(colour == '7' ? highlight(run) : run);
            i = j;
        }
        return out.toString();
    }

    private static String highlight(String run) {
        Matcher m = TOKEN.matcher(run);
        StringBuilder sb = new StringBuilder();
        int last = 0;
        while (m.find()) {
            String tok = m.group();
            if (tok.isBlank()) continue;
            sb.append(run, last, m.start());
            int tier = tierOf(tok);
            sb.append(tier >= 0 ? GTValues.VNF[tier] : "§b" + tok).append("§7");
            last = m.end();
        }
        sb.append(run.substring(last));
        return sb.toString();
    }

    private static int tierOf(String tok) {
        for (int t = 0; t < GTValues.VN.length; t++) if (GTValues.VN[t].equals(tok)) return t;
        return -1;
    }
}
