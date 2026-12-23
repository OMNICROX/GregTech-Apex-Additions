package com.omnicrox.gtaa.common.gui.gtnh;

import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

/**
 * A GTNH-style popup panel (GT5U's ModularPanel popups): opens over the machine screen, the rest of the screen is dimmed
 * and does not react while it is open, a click outside or Escape closes it, and a small X closes it too. Popups can open
 * on top of each other (the upgrade tree opens an upgrade's own panel). Open / closed is client-side only: the widgets
 * inside exist on both sides like every other widget, so their server actions work whether the popup is open or not.
 */
public class GtnhPopup extends WidgetGroup {

    /** every popup open in the current screen, top last (client) */
    private static final List<GtnhPopup> OPEN = new ArrayList<>();

    protected IGuiTexture panel = GtnhTex.POPUP;
    protected Supplier<Component> title;
    protected int titleColor = 0x404040;
    protected boolean dim = true, closeButton = true;
    private final List<Runnable> onOpen = new ArrayList<>();

    public GtnhPopup(int x, int y, int w, int h) {
        super(x, y, w, h);
        setVisible(false);
    }

    public GtnhPopup panel(IGuiTexture panel) {
        this.panel = panel;
        return this;
    }

    public GtnhPopup title(Supplier<Component> title, int color) {
        this.title = title;
        this.titleColor = color;
        return this;
    }

    public GtnhPopup title(String title, int color) {
        Component c = Component.literal(title);
        return title(() -> c, color);
    }

    public GtnhPopup noDim() {
        this.dim = false;
        return this;
    }

    public GtnhPopup noCloseButton() {
        this.closeButton = false;
        return this;
    }

    public GtnhPopup onOpen(Runnable r) {
        onOpen.add(r);
        return this;
    }

    public boolean isOpen() {
        return isVisible() && OPEN.contains(this);
    }

    public void open() {
        if (isOpen()) return;
        OPEN.remove(this);
        OPEN.add(this);
        setVisible(true);
        onOpen.forEach(Runnable::run);
    }

    public void close() {
        setVisible(false);
        OPEN.remove(this);
    }

    public void toggle() {
        if (isOpen()) close();
        else open();
    }

    @Override
    public void setGui(com.lowdragmc.lowdraglib.gui.modular.ModularUI gui) {
        super.setGui(gui);
        if (gui != null && gui.holder != null && gui.holder.isRemote()) gui.registerCloseListener(OPEN::clear);
    }

    /** the top popup, or null */
    public static GtnhPopup top() {
        return OPEN.isEmpty() ? null : OPEN.get(OPEN.size() - 1);
    }

    /** whether a widget can be hovered / clicked now: nothing is open, or it sits in the top popup */
    public static boolean reachable(Widget w) {
        GtnhPopup top = top();
        if (top == null) return true;
        for (Widget p = w; p != null; p = p.getParent()) if (p == top) return true;
        return false;
    }

    // ---------------- input: modal while open ----------------

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!isVisible()) return false;
        if (top() != this) return false;
        if (closeButton && overClose(mouseX, mouseY)) {
            GtnhClient.clickSound();
            close();
            return true;
        }
        if (!isMouseOverElement(mouseX, mouseY)) {
            close();
            return true;
        }
        super.mouseClicked(mouseX, mouseY, button);
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (!isVisible() || top() != this) return false;
        super.mouseReleased(mouseX, mouseY, button);
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (!isVisible() || top() != this) return false;
        super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
        return true;
    }

    @Override
    public boolean mouseWheelMove(double mouseX, double mouseY, double wheelDelta) {
        if (!isVisible() || top() != this) return false;
        super.mouseWheelMove(mouseX, mouseY, wheelDelta);
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!isVisible() || top() != this) return false;
        if (keyCode == 256) { // Escape closes the popup, not the screen
            close();
            return true;
        }
        super.keyPressed(keyCode, scanCode, modifiers);
        return keyCode != 69; // E would close the whole screen
    }

    private boolean overClose(double mx, double my) {
        int x = getPositionX() + getSizeWidth() - 13, y = getPositionY() + 3;
        return mx >= x && mx < x + 10 && my >= y && my < y + 10;
    }

    // ---------------- drawing: above the screen ----------------

    private int depth() {
        int i = OPEN.indexOf(this);
        return 200 + 30 * Math.max(0, i); // above the screen's items (~170), under tooltips (400)
    }

    @Override

    @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
    public void drawInBackground(GuiGraphics g, int mouseX, int mouseY, float partialTicks) {
        if (!isVisible()) return;
        g.pose().pushPose();
        g.pose().translate(0, 0, depth());
        if (dim) g.fill(-4000, -4000, 8000, 8000, 0x90000000);
        int x = getPositionX(), y = getPositionY(), w = getSizeWidth(), h = getSizeHeight();
        if (panel != null) panel.draw(g, mouseX, mouseY, x, y, w, h);
        if (title != null) {
            Component t = title.get();
            var font = GtnhClient.font();
            g.drawString(font, t, x + (w - font.width(t)) / 2, y + 6, com.omnicrox.gtaa.client.status.GuiSkin.current().onWindow(titleColor), false);
        }
        super.drawInBackground(g, mouseX, mouseY, partialTicks);
        if (closeButton) {
            int cx = x + w - 13, cy = y + 3;
            GtnhTex.CLOSE.draw(g, mouseX, mouseY, cx, cy, 10, 10);
            if (overClose(mouseX, mouseY)) g.fill(cx, cy, cx + 10, cy + 10, 0x40FFFFFF);
        }
        g.pose().popPose();
    }

    @Override

    @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
    public void drawInForeground(GuiGraphics g, int mouseX, int mouseY, float partialTicks) {
        if (!isVisible()) return;
        if (top() == this) GtnhClient.tooltip(gui, Collections.emptyList()); // nothing underneath shows its tooltip
        g.pose().pushPose();
        g.pose().translate(0, 0, depth());
        super.drawInForeground(g, mouseX, mouseY, partialTicks);
        if (closeButton && top() == this && overClose(mouseX, mouseY)) GtnhClient.tooltip(gui, List.of(Component.literal("Close")));
        g.pose().popPose();
    }
}
