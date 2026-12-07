package com.omnicrox.gtaa.client;

import com.omnicrox.gtaa.GTAA;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

/**
 * GTAA_ATLASTEST=1 on the dev client: draws every GTAA item and block (icon, name and id) in pages on the title screen
 * and screenshots them to screenshots/atlas_N.png, for checking textures by eye; then quits.
 */
@Mod.EventBusSubscriber(modid = GTAA.MOD_ID, value = Dist.CLIENT)
public final class ItemAtlasTest {

    private ItemAtlasTest() {}

    private static final int COLS = 10, ROWS = 6;
    private static int t = -1, page = 0;
    private static List<Item> items;

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END || System.getenv("GTAA_ATLASTEST") == null) return;
        Minecraft mc = Minecraft.getInstance();
        if (t < 0) {
            if (!(mc.screen instanceof net.minecraft.client.gui.screens.TitleScreen) || mc.getOverlay() != null) return;
            items = new ArrayList<>();
            for (var en : ForgeRegistries.ITEMS.getEntries())
                if (en.getKey().location().getNamespace().equals(GTAA.MOD_ID)) items.add(en.getValue());
            items.sort((a, b) -> ForgeRegistries.ITEMS.getKey(a).getPath().compareTo(ForgeRegistries.ITEMS.getKey(b).getPath()));
            GTAA.LOGGER.info("[atlas] {} items", items.size());
            t = 0;
        }
        t++;
        int pages = (items.size() + COLS * ROWS - 1) / (COLS * ROWS);
        if (t == 60) mc.setScreen(new Page(0));   // after the title screen has settled
        if (t <= 60) return;
        if ((t - 60) % 25 == 12) {
            int p = page;
            Screenshot.grab(mc.gameDirectory, "atlas_" + (p < 10 ? "0" : "") + p + ".png", mc.getMainRenderTarget(), m -> {});
        }
        if ((t - 60) % 25 == 0) {
            page++;
            if (page >= pages) {
                GTAA.LOGGER.info("[atlas] done, {} pages", pages);
                mc.stop();
                return;
            }
            mc.setScreen(new Page(page));
        }
    }

    private static final class Page extends Screen {
        private final int p;

        Page(int p) {
            super(Component.literal("atlas"));
            this.p = p;
        }

        @Override
        public void render(GuiGraphics g, int mx, int my, float pt) {
            g.fill(0, 0, width, height, 0xFF6E7A6E);
            int cw = width / COLS, ch = height / ROWS;
            for (int i = 0; i < COLS * ROWS; i++) {
                int idx = p * COLS * ROWS + i;
                if (idx >= items.size()) break;
                Item it = items.get(idx);
                int x = (i % COLS) * cw, y = (i / COLS) * ch;
                g.fill(x + 1, y + 1, x + cw - 1, y + ch - 1, (i + i / COLS) % 2 == 0 ? 0xFF5A645A : 0xFF4E584E);
                g.pose().pushPose();
                g.pose().translate(x + cw / 2f - 16, y + 3, 0);
                g.pose().scale(2, 2, 1);
                g.renderItem(new ItemStack(it), 0, 0);
                g.pose().popPose();
                String name = new ItemStack(it).getHoverName().getString();
                String id = ForgeRegistries.ITEMS.getKey(it).getPath();
                g.pose().pushPose();
                g.pose().translate(x + 2, y + 38, 0);
                g.pose().scale(0.5f, 0.5f, 1);
                int w2 = (cw - 4) * 2;
                g.drawString(font, font.plainSubstrByWidth(name, w2), 0, 0, 0xFFFFFFFF, false);
                g.drawString(font, font.plainSubstrByWidth(id.length() > 0 ? id : "", w2), 0, 10, 0xFFFFE08A, false);
                if (font.width(id) > w2)
                    g.drawString(font, font.plainSubstrByWidth(id.substring(font.plainSubstrByWidth(id, w2).length()), w2), 0, 20, 0xFFFFE08A, false);
                g.pose().popPose();
            }
            g.drawString(font, "page " + (p + 1), 2, height - 9, 0xFFFFFFFF, true);
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }
    }
}
