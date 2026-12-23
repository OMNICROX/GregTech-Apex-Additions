package com.omnicrox.gtaa.common.gui.gtnh;

import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.texture.ResourceBorderTexture;
import com.lowdragmc.lowdraglib.gui.texture.ResourceTexture;

/**
 * GT New Horizons GUI textures (GT5-Unofficial, LGPL-3.0: assets/gregtech and assets/tectech textures/gui), copied into
 * {@code assets/gtapexadditions/textures/gui/gtnh/{gregtech,tectech}/}. Sizes and nine-slice borders as GT5U's
 * GTGuiTextures declares them ("adaptable" = border width).
 */
public final class GtnhTex {

    private GtnhTex() {}

    private static final String ROOT = "gtapexadditions:textures/gui/gtnh/";

    public static ResourceTexture tex(String path) {
        return new ResourceTexture(ROOT + path + ".png");
    }

    public static ResourceBorderTexture border(String path, int w, int h, int corner) {
        return new ResourceBorderTexture(ROOT + path + ".png", w, h, corner, corner);
    }

    // panels
    // GregTech's own textures; the fields without _GT draw in the player's GUI style (SkinnedTexture)
    public static final ResourceBorderTexture PANEL_GT = border("gregtech/background/singleblock_default", 176, 166, 4);
    public static final ResourceBorderTexture POPUP_GT = border("gregtech/background/popup", 195, 136, 4);
    public static final ResourceBorderTexture TERMINAL_GT_RAW = border("gregtech/background/terminal", 142, 28, 4);
    public static final IGuiTexture PANEL = new SkinnedTexture("panel", PANEL_GT);
    public static final IGuiTexture POPUP = new SkinnedTexture("popup", POPUP_GT);
    public static final IGuiTexture TERMINAL_GT = new SkinnedTexture("terminal", TERMINAL_GT_RAW);
    public static final ResourceBorderTexture SCREEN_TT = border("tectech/background/screen_blue", 90, 72, 2);
    public static final ResourceBorderTexture TEXT_FIELD = border("gregtech/background/text_field", 61, 12, 1);
    public static final ResourceTexture STAR = tex("tectech/background/star");
    public static final ResourceTexture SPACE = tex("tectech/background/space");

    // buttons
    public static final ResourceBorderTexture BUTTON_GT = border("gregtech/button/standard", 18, 18, 1);
    public static final ResourceBorderTexture BUTTON_PRESSED_GT = border("gregtech/button/standard_pressed", 18, 18, 1);
    public static final ResourceBorderTexture BUTTON_DISABLED_GT = border("gregtech/button/standard_disabled", 18, 18, 1);
    public static final IGuiTexture BUTTON = new SkinnedTexture("button", BUTTON_GT);
    public static final IGuiTexture BUTTON_PRESSED = new SkinnedTexture("button_pressed", BUTTON_PRESSED_GT);
    public static final IGuiTexture BUTTON_DISABLED = new SkinnedTexture("button_disabled", BUTTON_DISABLED_GT);
    public static final ResourceBorderTexture BUTTON_TT = border("tectech/button/standard_16x16", 16, 16, 1);
    public static final ResourceBorderTexture BUTTON_TT_LIGHT = border("tectech/button/standard_light_16x16", 16, 16, 1);
    public static final ResourceTexture CELESTIAL = tex("tectech/button/celestial");
    public static final ResourceBorderTexture PURPLE = border("tectech/button/purple", 32, 16, 2);
    public static final ResourceBorderTexture PURPLE_PRESSED = border("tectech/button/purple_pressed", 32, 16, 2);
    public static final ResourceTexture CLOSE = tex("tectech/button/transparent_x_10x10");
    public static final ResourceTexture CHECK_BOX = tex("tectech/button/boxed_checkmark");
    public static final ResourceTexture EXCLAMATION_BOX = tex("tectech/button/boxed_exclamation_point");

    // slots
    public static final IGuiTexture SLOT = new SkinnedTexture("slot", border("gregtech/slot/item_standard", 18, 18, 1));
    public static final IGuiTexture SLOT_FLUID = new SkinnedTexture("slot_fluid", border("gregtech/slot/fluid_standard", 18, 18, 1));
    public static final ResourceTexture SLOT_MESH = tex("tectech/overlay_slot/mesh");
    public static final ResourceTexture HEAT_SINK = tex("tectech/picture/heat_sink_small");
    public static final ResourceTexture HEAT_SINK_16x8 = tex("tectech/picture/heat_sink_16x8");

    // logos
    public static final ResourceTexture LOGO_GT = tex("gregtech/picture/gt_logo_17x17_transparent");
    public static final ResourceTexture LOGO_TT = tex("tectech/picture/tectech_logo");
    public static final ResourceTexture LOGO_GORGE = tex("tectech/picture/gorge_logo");

    // GT5U's steam texture set (bronze / steel by the machine's casings)
    public static final ResourceBorderTexture PANEL_BRONZE = border("gregtech/background/popup_bronze", 195, 136, 4);
    public static final ResourceBorderTexture PANEL_STEEL = border("gregtech/background/popup_steel", 195, 136, 4);
    public static final ResourceBorderTexture SLOT_BRONZE = border("gregtech/slot/item_bronze", 18, 18, 1);
    public static final ResourceBorderTexture SLOT_STEEL = border("gregtech/slot/item_steel", 18, 18, 1);
    public static final ResourceTexture LOGO_BRONZE = tex("gregtech/picture/gt_logo_17x17_transparent_bronze");
    public static final ResourceTexture LOGO_STEEL = tex("gregtech/picture/gt_logo_17x17_transparent_steel");

    /** bronze or steel, picked when drawn from a tier the screen keeps in step with the server (2 = steel) */
    public static IGuiTexture steam(IGuiTexture bronze, IGuiTexture steel, java.util.function.IntSupplier tier) {
        return new SteamTexture(bronze, steel, tier);
    }

    /** a named class, not a lambda: IGuiTexture.draw only exists on the client */
    private static final class SteamTexture implements IGuiTexture {
        private final IGuiTexture bronze, steel;
        private final java.util.function.IntSupplier tier;

        SteamTexture(IGuiTexture bronze, IGuiTexture steel, java.util.function.IntSupplier tier) {
            this.bronze = bronze;
            this.steel = steel;
            this.tier = tier;
        }

        @Override
        @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
        public void draw(net.minecraft.client.gui.GuiGraphics g, int mouseX, int mouseY, float x, float y, int width, int height) {
            (tier.getAsInt() == 2 ? steel : bronze).draw(g, mouseX, mouseY, x, y, width, height);
        }
    }

    // GregTech multiblock overlay buttons
    public static ResourceTexture gt(String name) {
        return tex("gregtech/overlay_button/" + name);
    }

    // TecTech overlay buttons
    public static ResourceTexture tt(String name) {
        return tex("tectech/overlay_button/" + name);
    }

    public static ResourceTexture ttPicture(String name) {
        return tex("tectech/picture/" + name);
    }

    public static ResourceTexture ttBar(String name) {
        return tex("tectech/progressbar/" + name);
    }

    public static ResourceTexture ttBackground(String name) {
        return tex("tectech/background/" + name);
    }
}
