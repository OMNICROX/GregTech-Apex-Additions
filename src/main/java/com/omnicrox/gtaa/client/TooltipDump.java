package com.omnicrox.gtaa.client;

import com.omnicrox.gtaa.GTAA;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Dev only. GTAA_TOOLTIPDUMP=1 on runClient: at the title screen writes every GTAA item's tooltip, colours kept as
 * section-sign codes, to run/gtaa_tooltips.tsv (id, name, lines joined by " | "), then quits. For checking that every
 * description matches what the thing does and follows the same colour scheme.
 */
@Mod.EventBusSubscriber(modid = GTAA.MOD_ID, value = Dist.CLIENT)
public final class TooltipDump {

    private static boolean done;

    private TooltipDump() {}

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        if (done || event.phase != TickEvent.Phase.END || System.getenv("GTAA_TOOLTIPDUMP") == null) return;
        Minecraft mc = Minecraft.getInstance();
        if (!(mc.screen instanceof TitleScreen) || mc.getOverlay() != null) return;
        done = true;
        List<String> out = new ArrayList<>();
        int n = 0;
        for (var e : BuiltInRegistries.ITEM.entrySet()) {
            var id = e.getKey().location();
            if (!id.getNamespace().equals(GTAA.MOD_ID)) continue;
            StringBuilder sb = new StringBuilder(id.toString());
            try {
                List<Component> lines = new ItemStack(e.getValue()).getTooltipLines(null, TooltipFlag.NORMAL);
                for (int i = 0; i < lines.size(); i++) sb.append(i == 0 ? "\t" : " | ").append(codes(lines.get(i)));
            } catch (Throwable t) {
                sb.append("\tERROR ").append(t);
            }
            out.add(sb.toString().replace('\n', ' '));
            n++;
        }
        try {
            Files.write(Path.of("gtaa_tooltips.tsv"), out, StandardCharsets.UTF_8);
            GTAA.LOGGER.info("[tooltipdump] {} items", n);
        } catch (Exception ex) {
            GTAA.LOGGER.warn("[tooltipdump] failed", ex);
        }
        Runtime.getRuntime().halt(0); // dev only: mc.stop() hangs at the title screen
    }

    /** a component as text with section-sign codes for its colours and styles */
    static String codes(Component c) {
        StringBuilder sb = new StringBuilder();
        c.visit((Style style, String text) -> {
            if (text.isEmpty()) return Optional.empty();
            TextColor col = style.getColor();
            sb.append('§').append(col == null ? 'r' : code(col));
            if (style.isBold()) sb.append("§l");
            if (style.isItalic()) sb.append("§o");
            if (style.isObfuscated()) sb.append("§k");
            sb.append(text);
            return Optional.<FormattedText>empty();
        }, Style.EMPTY);
        return sb.toString();
    }

    private static char code(TextColor col) {
        int v = col.getValue();
        for (ChatFormatting f : ChatFormatting.values())
            if (f.isColor() && f.getColor() != null && f.getColor() == v) return f.getChar();
        return '#';
    }
}
