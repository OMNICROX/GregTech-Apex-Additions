package com.omnicrox.gtaa.common.machine.multiblock.bottledchaos;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.gui.fancy.FancyMachineUIWidget;
import com.gregtechceu.gtceu.api.gui.fancy.IFancyUIProvider;
import com.gregtechceu.gtceu.api.gui.widget.SlotWidget;
import com.lowdragmc.lowdraglib.gui.texture.ColorRectTexture;
import com.lowdragmc.lowdraglib.gui.texture.GuiTextureGroup;
import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.texture.ItemStackTexture;
import com.lowdragmc.lowdraglib.gui.texture.TextTexture;
import com.lowdragmc.lowdraglib.gui.widget.ButtonWidget;
import com.lowdragmc.lowdraglib.gui.widget.DraggableScrollableWidgetGroup;
import com.lowdragmc.lowdraglib.gui.widget.LabelWidget;
import com.lowdragmc.lowdraglib.gui.widget.SwitchWidget;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import com.omnicrox.gtaa.common.bottledchaos.CredentialModel;
import com.omnicrox.gtaa.common.data.GTAAItems;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.items.IItemHandlerModifiable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * The controller's extra GUI pages (the original has a module page, a packaging workspace and a credential
 * workspace on its controller). Each is a tab next to GTCEu's own display page.
 */
final class BottledChaosUI {

    private BottledChaosUI() {}

    static final int W = 176, H = 132;

    record Page(Component title, IGuiTexture icon, Supplier<Widget> body) implements IFancyUIProvider {
        @Override public Widget createMainPage(FancyMachineUIWidget widget) { return body.get(); }
        @Override public IGuiTexture getTabIcon() { return icon; }
        @Override public Component getTitle() { return title; }
        @Override public boolean hasPlayerInventory() { return true; }
    }

    static List<IFancyUIProvider> pages(BottledChaosMachine m) {
        List<IFancyUIProvider> out = new ArrayList<>();
        out.add(new Page(Component.literal("Structure Modules"), new ItemStackTexture(GTAAItems.BOTTLED_CHAOS_MODULE.get()), () -> modules(m)));
        out.add(new Page(Component.literal("Packaging"), new ItemStackTexture(Items.CHEST), () -> packaging(m)));
        out.add(new Page(Component.literal("Credentials"), new ItemStackTexture(Items.WRITABLE_BOOK), () -> credentials(m)));
        return out;
    }

    private static WidgetGroup frame() {
        WidgetGroup g = new WidgetGroup(0, 0, W, H);
        g.setBackground(GuiTextures.BACKGROUND_INVERSE);
        return g;
    }

    private static void grid(WidgetGroup g, IItemHandlerModifiable inv, int from, int to, int x, int y, int perRow) {
        for (int i = from; i < to; i++) {
            int k = i - from;
            g.addWidget(new SlotWidget(inv, i, x + (k % perRow) * 18, y + (k / perRow) * 18, true, true)
                    .setBackgroundTexture(GuiTextures.SLOT));
        }
    }

    private static ButtonWidget button(int x, int y, int w, String text, Consumer<Boolean> serverAction) {
        ButtonWidget b = new ButtonWidget(x, y, w, 16, new GuiTextureGroup(GuiTextures.BUTTON, new TextTexture(text)),
                click -> { if (!click.isRemote) serverAction.accept(click.isShiftClick); });
        return b;
    }

    // ---------------------------------------------------------------- modules

    private static Widget modules(BottledChaosMachine m) {
        WidgetGroup g = frame();
        g.addWidget(new LabelWidget(6, 5, () -> "Modules: " + m.installedModules().size() + " / " + m.moduleSlotLimit()
                + "  (more slots per parallel level)"));
        grid(g, m.modules, 0, BottledChaosMachine.MODULE_SLOTS, 7, 18, 9);
        // the slots past the limit are shaded; the handler refuses them anyway
        for (int i = 0; i < BottledChaosMachine.MODULE_SLOTS; i++) {
            final int slot = i;
            Widget shade = new Widget(7 + (i % 9) * 18, 18 + (i / 9) * 18, 18, 18) {
                @Override public boolean isVisible() { return slot >= m.moduleSlotLimit(); }
            };
            shade.setBackground(new ColorRectTexture(0x90200000));
            g.addWidget(shade);
        }
        return g;
    }

    // ---------------------------------------------------------------- packaging

    private static Widget packaging(BottledChaosMachine m) {
        WidgetGroup g = frame();
        g.addWidget(new LabelWidget(6, 5, "Module"));
        g.addWidget(new SlotWidget(m.packing, 0, 7, 16, true, true).setBackgroundTexture(GuiTextures.SLOT));
        g.addWidget(button(30, 17, 40, "Pack", shift -> m.uiPack()));
        g.addWidget(button(74, 17, 44, "Unpack", shift -> m.uiUnpack()));
        g.addWidget(new LabelWidget(6, 38, "Controller, blocks, hatch, circuits:"));
        grid(g, m.packing, 1, m.packing.getSlots(), 7, 48, 9);
        g.addWidget(new LabelWidget(6, 122, m::getUiMessage).setTextColor(0xFFFFAA00));
        return g;
    }

    // ---------------------------------------------------------------- credentials

    private static String label(BottledChaosMachine m, int index, CredentialModel.Route r) {
        int cost = m.routeCost(index);
        return cost <= 0 ? r.english() + " (-)" : r.english() + " (" + cost + ", " + GTValues.VN[m.routeTier(index)] + ")";
    }

    private static Widget credentials(BottledChaosMachine m) {
        WidgetGroup g = frame();
        g.addWidget(new LabelWidget(6, 5, "Frame"));
        g.addWidget(new SlotWidget(m.credentialWork, 0, 7, 16, true, true).setBackgroundTexture(GuiTextures.SLOT));
        g.addWidget(button(30, 17, 40, "Read", shift -> m.uiReadFrame()));
        g.addWidget(button(74, 17, 40, "Write", shift -> m.uiWriteFrame()));
        g.addWidget(new LabelWidget(120, 5, "Payment"));
        grid(g, m.credentialWork, 1, m.credentialWork.getSlots(), 120, 16, 3);
        g.addWidget(new LabelWidget(6, 38, m::getUiPrice));
        DraggableScrollableWidgetGroup list = new DraggableScrollableWidgetGroup(6, 50, 110, 70);
        list.setYScrollBarWidth(4);
        list.setYBarStyle(null, new ColorRectTexture(0xFF888888));
        // every route gets a row on both sides (the widget lists must match); the server sends what each costs
        for (int i = 0; i < CredentialModel.routeCount(); i++) {
            final int index = i;
            CredentialModel.Route r = CredentialModel.route(i);
            SwitchWidget toggle = new SwitchWidget(0, i * 12, 104, 11, (click, on) -> { if (!click.isRemote) m.uiToggleRoute(index, on); });
            Supplier<String> off = () -> (m.routeCost(index) > 0 ? "§7" : "§8") + label(m, index, r);
            Supplier<String> on = () -> "§f" + label(m, index, r);
            toggle.setTexture(new GuiTextureGroup(new ColorRectTexture(0x40000000), new TextTexture(off).setWidth(104).setType(TextTexture.TextType.LEFT)),
                    new GuiTextureGroup(new ColorRectTexture(0x8040A040), new TextTexture(on).setWidth(104).setType(TextTexture.TextType.LEFT)));
            toggle.setSupplier(() -> (m.getSelectedMask() & (1L << index)) != 0);
            toggle.setHoverTooltips(Component.literal(r.english()),
                    Component.literal("§7(capacity cost, rated voltage); grey = no recipe chain in this pack"),
                    Component.literal("§7a new route costs 64 of its raw input (when an item) and circuits of its tier"));
            list.addWidget(toggle);
        }
        g.addWidget(list);
        g.addWidget(new LabelWidget(6, 122, m::getUiMessage).setTextColor(0xFFFFAA00));
        return g;
    }
}
