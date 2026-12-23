package com.omnicrox.gtaa.common.gui.gtnh;

import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.util.ClickData;
import com.lowdragmc.lowdraglib.gui.widget.Widget;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/**
 * A GTNH-style square button: background (standard / pressed / disabled), an overlay icon that can change with the
 * machine's state, a tooltip that can change too, and two click handlers. {@link #onServer} runs on the server (the
 * click is sent there with its mouse button and shift / ctrl state); {@link #onClient} runs only in the screen, for
 * things like opening a popup. Overlay, tooltip, pressed and enabled are read on the client only, from the client copy
 * of the machine (its synced fields).
 */
public class GtnhButton extends Widget {

    protected IGuiTexture background = GtnhTex.BUTTON, pressedBackground = GtnhTex.BUTTON_PRESSED,
            disabledBackground = GtnhTex.BUTTON_DISABLED;
    protected Supplier<IGuiTexture> overlay = () -> IGuiTexture.EMPTY;
    protected int overlayInset = 1;
    protected Supplier<List<Component>> tooltip;
    protected BooleanSupplier pressed = () -> false, enabled = () -> true;
    protected Consumer<ClickData> onServer, onClient;
    protected boolean hoverHighlight = true;
    /** a value computed on the server and kept in step with the client (see {@link #sync}) */
    protected IntSupplier serverState;
    protected int state;
    /** a value picked in the screen (which upgrade, which fuel) that goes to the server with the click */
    protected IntSupplier payload;
    protected BiConsumer<ClickData, Integer> onServerPayload;
    /** a text picked in the screen (a typed name, an imported colour) that goes to the server with the click */
    protected Supplier<String> textPayload;
    protected BiConsumer<ClickData, String> onServerText;
    protected Supplier<Component> label;
    protected float labelScale = 0.8f;
    protected int labelColor = 0xFFFFFF;

    public GtnhButton(int x, int y, int w, int h) {
        super(x, y, w, h);
    }

    public static GtnhButton of(int x, int y) {
        return new GtnhButton(x, y, 18, 18);
    }

    public GtnhButton background(IGuiTexture normal, IGuiTexture pressed) {
        this.background = normal;
        this.pressedBackground = pressed;
        this.disabledBackground = normal;
        return this;
    }

    public GtnhButton background(IGuiTexture normal) {
        return background(normal, normal);
    }

    public GtnhButton overlay(IGuiTexture tex) {
        this.overlay = () -> tex;
        return this;
    }

    public GtnhButton overlay(Supplier<IGuiTexture> tex) {
        this.overlay = tex;
        return this;
    }

    public GtnhButton overlayInset(int inset) {
        this.overlayInset = inset;
        return this;
    }

    public GtnhButton tooltip(Supplier<List<Component>> tooltip) {
        this.tooltip = tooltip;
        return this;
    }

    public GtnhButton tooltip(String... lines) {
        List<Component> list = new java.util.ArrayList<>();
        for (String l : lines) list.add(Component.literal(l));
        this.tooltip = () -> list;
        return this;
    }

    public GtnhButton pressed(BooleanSupplier pressed) {
        this.pressed = pressed;
        return this;
    }

    public GtnhButton enabled(BooleanSupplier enabled) {
        this.enabled = enabled;
        return this;
    }

    public GtnhButton onServer(Consumer<ClickData> action) {
        this.onServer = action;
        return this;
    }

    public GtnhButton onServer(IntSupplier clientPayload, BiConsumer<ClickData, Integer> action) {
        this.payload = clientPayload;
        this.onServerPayload = action;
        return this;
    }

    /** like {@link #onServer(IntSupplier, BiConsumer)} with a text (at most 4000 characters) */
    public GtnhButton onServerText(Supplier<String> clientPayload, BiConsumer<ClickData, String> action) {
        this.textPayload = clientPayload;
        this.onServerText = action;
        return this;
    }

    public GtnhButton label(Supplier<Component> label, float scale, int color) {
        this.label = label;
        this.labelScale = scale;
        this.labelColor = color;
        return this;
    }

    public GtnhButton onClient(Consumer<ClickData> action) {
        this.onClient = action;
        return this;
    }

    /**
     * Keeps an int worked out on the server (a toggle, a mode, a tier) in step with the screen, for machines whose
     * fields are not synced. Read it on the client with {@link #state()}.
     */
    public GtnhButton sync(IntSupplier server) {
        this.serverState = server;
        return this;
    }

    public int state() {
        return state;
    }

    /** a broken state reader must never stop the screen from opening */
    private int safeState() {
        try {
            return serverState.getAsInt();
        } catch (Throwable t) {
            return state;
        }
    }

    @Override
    public void writeInitialData(FriendlyByteBuf buf) {
        super.writeInitialData(buf);
        if (serverState != null) {
            state = safeState();
            buf.writeVarInt(state);
        }
    }

    @Override
    public void readInitialData(FriendlyByteBuf buf) {
        super.readInitialData(buf);
        if (serverState != null) state = buf.readVarInt();
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        if (serverState == null) return;
        int v = safeState();
        if (v != state) {
            state = v;
            writeUpdateInfo(2, b -> b.writeVarInt(v));
        }
    }

    @Override
    public void readUpdateInfo(int id, FriendlyByteBuf buf) {
        if (id == 2) state = buf.readVarInt();
        else super.readUpdateInfo(id, buf);
    }

    public GtnhButton noHighlight() {
        this.hoverHighlight = false;
        return this;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!isVisible() || !isActive() || !isMouseOverElement(mouseX, mouseY) || !GtnhPopup.reachable(this)) return false;
        if (!enabled.getAsBoolean()) return true;
        press();
        return true;
    }

    /** does what a click does (keyboard shortcuts); false when the button is hidden or disabled */
    public boolean press() {
        if (!isVisible() || !enabled.getAsBoolean()) return false;
        ClickData click = new ClickData();
        if (onClient != null) onClient.accept(click);
        if (onServer != null) writeClientAction(1, click::writeToBuf);
        if (onServerPayload != null) {
            int value = payload.getAsInt();
            writeClientAction(3, b -> {
                click.writeToBuf(b);
                b.writeVarInt(value);
            });
        }
        if (onServerText != null) {
            String text = textPayload.get();
            String sent = text == null ? "" : text.length() > 4000 ? text.substring(0, 4000) : text;
            writeClientAction(4, b -> {
                click.writeToBuf(b);
                b.writeUtf(sent, 4000);
            });
        }
        GtnhClient.clickSound();
        return true;
    }

    @Override
    public void handleClientAction(int id, FriendlyByteBuf buf) {
        if (id == 1 && onServer != null) onServer.accept(ClickData.readFromBuf(buf));
        else if (id == 3 && onServerPayload != null) {
            ClickData c = ClickData.readFromBuf(buf);
            onServerPayload.accept(c, buf.readVarInt());
        }
        else if (id == 4 && onServerText != null) {
            ClickData c = ClickData.readFromBuf(buf);
            onServerText.accept(c, buf.readUtf(4000));
        }
        else super.handleClientAction(id, buf);
    }

    @Override

    @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
    public void drawInBackground(GuiGraphics g, int mouseX, int mouseY, float partialTicks) {
        int x = getPositionX(), y = getPositionY(), w = getSizeWidth(), h = getSizeHeight();
        boolean on = enabled.getAsBoolean();
        IGuiTexture bg = !on ? disabledBackground : pressed.getAsBoolean() ? pressedBackground : background;
        if (bg != null) bg.draw(g, mouseX, mouseY, x, y, w, h);
        IGuiTexture ov = overlay.get();
        if (ov != null) ov.draw(g, mouseX, mouseY, x + overlayInset, y + overlayInset, w - 2 * overlayInset, h - 2 * overlayInset);
        if (label != null) {
            Component l = label.get();
            if (l != null) {
                var font = GtnhClient.font();
                g.pose().pushPose();
                g.pose().translate(x + w / 2f, y + (h - font.lineHeight * labelScale) / 2f + 0.5f, 0);
                g.pose().scale(labelScale, labelScale, 1);
                g.drawString(font, l, -font.width(l) / 2, 0, on ? labelColor : 0x808080, false);
                g.pose().popPose();
            }
        }
        if (hoverHighlight && on && isMouseOverElement(mouseX, mouseY) && GtnhPopup.reachable(this))
            g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0x30FFFFFF);
    }

    @Override

    @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
    public void drawInForeground(GuiGraphics g, int mouseX, int mouseY, float partialTicks) {
        if (tooltip != null && isMouseOverElement(mouseX, mouseY) && GtnhPopup.reachable(this)) {
            List<Component> lines = tooltip.get();
            if (lines != null && !lines.isEmpty()) GtnhClient.tooltip(gui, lines);
        }
    }
}
