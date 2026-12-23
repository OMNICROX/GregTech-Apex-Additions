package com.omnicrox.gtaa.common.gui.gtnh;

import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.gui.UITemplate;
import com.gregtechceu.gtceu.api.machine.feature.IOverclockMachine;
import com.gregtechceu.gtceu.api.machine.feature.IVoidable;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableMultiblockMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;

import com.lowdragmc.lowdraglib.gui.modular.ModularUI;
import com.lowdragmc.lowdraglib.gui.texture.ColorRectTexture;
import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.util.ClickData;
import com.lowdragmc.lowdraglib.gui.widget.ComponentPanelWidget;
import com.lowdragmc.lowdraglib.gui.widget.DraggableScrollableWidgetGroup;
import com.lowdragmc.lowdraglib.gui.widget.ImageWidget;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * GT New Horizons' multiblock screen (GT5U MTEMultiBlockBaseGui / TecTech TTMultiblockBaseGui) for GTCEu machines:
 * a 198 x 203 panel with a terminal of 190 x 94 on top, the gap row of 18 px buttons under it (voiding, batch, mode
 * on the left; machine specific ones on the right), the player inventory with a button column on its right (power
 * switch above the controller slot), buttons outside the panel's right edge, and popups.
 *
 * <p>Build the same way on both sides (the server and the screen each build their own copy and match them widget by
 * widget): never branch on the side while adding widgets.
 */
public class GtnhMachineUI {

    public enum Style {
        /** GregTech: grey panel, black terminal, GT logo */
        GT,
        /** TecTech: grey panel, blue screen, TecTech logo, TecTech buttons */
        TT,
        /** Forge of the Gods (GT5U's GORGE theme): TecTech with the celestial buttons and the gorge logo */
        GORGE,
        /** GT5U's steam multiblocks: bronze or steel panel, slots and logo (by the casings' tier) */
        STEAM
    }

    public static final int W = 198, H = 203, TERMINAL_W = 190, TERMINAL_H = 94, GAP_Y = 98, INV_Y = 120;

    public final WorkableMultiblockMachine machine;
    /** the same machine when it runs on EU (batch mode and the overclock panel need it), else null */
    @org.jetbrains.annotations.Nullable
    public final WorkableElectricMultiblockMachine electric;
    public final Player player;
    public final Style style;
    private final WidgetGroup root = new WidgetGroup(0, 0, W, H);
    private final List<Widget> late = new ArrayList<>();
    private int gapLeftX = 4, gapRightX = W - 4, columnY = INV_Y + 76, outsideY = 4, gapSpacing, columnSpacing;
    private boolean logo = true;
    private boolean inventory = true, muffle = true;
    /** what the machine is doing (MachineStatus under "s"), every half second while the screen is open */
    public final GtnhData statusData;
    public final GtnhStatusStrip strip;
    private final java.util.Map<Integer, GtnhButton> keys = new java.util.LinkedHashMap<>();

    /** the panel, popup, slot and logo textures of this screen (steam: bronze or steel) */
    private final IGuiTexture panelTex, popupTex, slotTex, logoTex;

    public GtnhMachineUI(WorkableMultiblockMachine machine, Player player, Style style) {
        this.machine = machine;
        this.electric = machine instanceof WorkableElectricMultiblockMachine e ? e : null;
        this.player = player;
        this.style = style;
        if (style == Style.STEAM) {
            // the casings' tier (1 bronze, 2 steel) is worked out on the server: keep it in step with the screen
            GtnhButton tier = GtnhButton.of(0, 0);
            tier.sync(() -> GtnhScreens.steamTier(machine));
            tier.setVisible(false);
            root.addWidget(tier);
            java.util.function.IntSupplier steel = tier::state;
            panelTex = new SkinnedTexture("panel", GtnhTex.steam(GtnhTex.PANEL_BRONZE, GtnhTex.PANEL_STEEL, steel));
            popupTex = new SkinnedTexture("popup", GtnhTex.steam(GtnhTex.PANEL_BRONZE, GtnhTex.PANEL_STEEL, steel));
            slotTex = new SkinnedTexture("slot", GtnhTex.steam(GtnhTex.SLOT_BRONZE, GtnhTex.SLOT_STEEL, steel));
            logoTex = GtnhTex.steam(GtnhTex.LOGO_BRONZE, GtnhTex.LOGO_STEEL, steel);
        } else {
            panelTex = GtnhTex.PANEL;
            popupTex = GtnhTex.POPUP;
            slotTex = GtnhTex.SLOT;
            logoTex = style == Style.GORGE ? GtnhTex.LOGO_GORGE : style == Style.TT ? GtnhTex.LOGO_TT : GtnhTex.LOGO_GT;
        }
        root.addWidget(new ImageWidget(0, 0, W, H, panelTex));
        statusData = new GtnhData(() -> {
            net.minecraft.nbt.CompoundTag t = new net.minecraft.nbt.CompoundTag();
            t.put("s", com.omnicrox.gtaa.common.status.MachineStatus.of(machine).save());
            return t;
        }, 10);
        root.addWidget(statusData);
        strip = new GtnhStatusStrip(5, 4 + TERMINAL_H - STRIP_H - 1, TERMINAL_W - 2, STRIP_H, statusData);
    }

    /** height of the status strip at the bottom of the terminal */
    public static final int STRIP_H = 18;

    /** binds a key (GLFW code) to a button: GTNH screens' shortcuts (client config screenShortcuts) */
    public GtnhMachineUI key(int glfwKey, GtnhButton b) {
        keys.putIfAbsent(glfwKey, b);
        return this;
    }

    public boolean tt() {
        return style == Style.TT || style == Style.GORGE;
    }

    /** the slot background of this screen (bronze / steel for steam machines) */
    public IGuiTexture slotTexture() {
        return slotTex;
    }

    /** the background of this style's 18 px buttons */
    public IGuiTexture buttonBackground() {
        return style == Style.GORGE ? GtnhTex.CELESTIAL : GtnhTex.BUTTON;
    }

    public IGuiTexture buttonPressed() {
        return style == Style.GORGE ? GtnhTex.CELESTIAL : GtnhTex.BUTTON_PRESSED;
    }

    public GtnhButton button() {
        GtnhButton b = GtnhButton.of(0, 0).background(buttonBackground(), buttonPressed());
        if (style == Style.GORGE) b.overlayInset(1);
        return b;
    }

    // ---------------- terminal ----------------

    /** the terminal with the machine's own display text (server side, synced) and its clickable [buttons] */
    public GtnhMachineUI terminal(Consumer<List<Component>> text, BiConsumer<String, ClickData> click) {
        DraggableScrollableWidgetGroup screen = new DraggableScrollableWidgetGroup(4, 4, TERMINAL_W, TERMINAL_H - STRIP_H)
                .setYScrollBarWidth(2)
                .setYBarStyle(null, new ColorRectTexture(tt() ? 0x8844AAFF : 0x88FFFFFF));
        ComponentPanelWidget panel = new ComponentPanelWidget(4, 4, text)
                .textSupplier(machine.isRemote() ? null : text)
                .setMaxWidthLimit(TERMINAL_W - 14)
                .clickHandler(click);
        screen.addWidget(panel);
        // the terminal's background under the strip too
        root.addWidget(new ImageWidget(4, 4 + TERMINAL_H - STRIP_H, TERMINAL_W, STRIP_H, tt() ? GtnhTex.SCREEN_TT : GtnhTex.TERMINAL_GT));
        root.addWidget(new ImageWidget(4, 4, TERMINAL_W, TERMINAL_H - STRIP_H, tt() ? GtnhTex.SCREEN_TT : GtnhTex.TERMINAL_GT));
        if (logo) {
            // dimmed logo in the terminal's bottom right corner, above the status strip and behind the text (long lines reach it)
            int lx = 4 + TERMINAL_W - 6 - 18, ly = 4 + TERMINAL_H - STRIP_H - 4 - 18;
            root.addWidget(new ImageWidget(lx, ly, 18, 18, logoTex));
            root.addWidget(new ImageWidget(lx, ly, 18, 18, new ColorRectTexture(0x90000000)));
        }
        root.addWidget(screen);
        root.addWidget(strip);
        return this;
    }

    /** the machine's name on top (white), then its display text */
    public GtnhMachineUI terminal() {
        var display = machine instanceof com.gregtechceu.gtceu.api.machine.feature.multiblock.IDisplayUIMachine d ? d : null;
        return terminal(list -> {
            list.add(Component.translatable(machine.getBlockState().getBlock().getDescriptionId()).withStyle(ChatFormatting.WHITE));
            if (display != null) display.addDisplayText(list);
        }, (id, click) -> {
            if (display != null) display.handleDisplayClick(id, click);
        });
    }

    /** the power switch in the button column (GT5U's default column) */
    public GtnhMachineUI powerColumn() {
        GtnhButton p = powerSwitch();
        key(org.lwjgl.glfw.GLFW.GLFW_KEY_P, p);
        return column(p);
    }

    // ---------------- button placement ----------------

    /** left part of the gap row under the terminal, left to right */
    public GtnhMachineUI gapLeft(Widget w) {
        w.setSelfPosition(gapLeftX, GAP_Y + 2);
        gapLeftX += w.getSizeWidth() + gapSpacing;
        root.addWidget(w);
        return this;
    }

    /** right part of the gap row, right to left */
    public GtnhMachineUI gapRight(Widget w) {
        gapRightX -= w.getSizeWidth();
        w.setSelfPosition(gapRightX, GAP_Y + 2);
        gapRightX -= gapSpacing;
        root.addWidget(w);
        return this;
    }

    /** the column right of the inventory, bottom up */
    public GtnhMachineUI column(Widget w) {
        columnY -= w.getSizeHeight();
        w.setSelfPosition(W - 4 - 18 + (18 - w.getSizeWidth()) / 2, columnY);
        columnY -= columnSpacing;
        root.addWidget(w);
        return this;
    }

    /** space between gap row buttons, and where the row starts */
    public GtnhMachineUI gapRow(int startX, int spacing) {
        gapLeftX = startX;
        gapSpacing = spacing;
        return this;
    }

    /** where the button column ends at the bottom, and the space between its buttons */
    public GtnhMachineUI columnLayout(int bottomY, int spacing) {
        columnY = bottomY;
        columnSpacing = spacing;
        return this;
    }

    /** no logo in the terminal's corner (the machine puts its own button there) */
    public GtnhMachineUI noLogo() {
        logo = false;
        return this;
    }

    public GtnhMachineUI columnGap(int px) {
        columnY -= px;
        return this;
    }

    /** buttons outside the panel's right edge, top down (GT5U's Forge of the Gods column) */
    public GtnhMachineUI outside(Widget w) {
        w.setSelfPosition(W + 2, outsideY);
        outsideY += w.getSizeHeight() + 2;
        root.addWidget(w);
        return this;
    }

    public GtnhMachineUI add(Widget w) {
        root.addWidget(w);
        return this;
    }

    /** popups go on top of everything else, whenever they are added */
    public <T extends GtnhPopup> T popup(T p) {
        if (style == Style.STEAM) p.panel(popupTex);
        late.add(p);
        return p;
    }

    public GtnhMachineUI noMuffle() {
        muffle = false;
        return this;
    }

    public GtnhMachineUI noInventory() {
        inventory = false;
        return this;
    }

    // ---------------- standard GTNH buttons ----------------

    public GtnhButton powerSwitch() {
        GtnhButton b = button();
        b.sync(() -> machine.isWorkingEnabled() ? 1 : 0)
                .overlay(() -> tt() ? GtnhTex.tt(b.state() == 1 ? "power_switch_on" : "power_switch_off")
                        : GtnhTex.gt(b.state() == 1 ? "power_switch_on" : "power_switch_off"))
                .tooltip(() -> List.of(Component.literal(b.state() == 1 ? "Machine on: click to stop it" : "Machine off: click to start it")))
                .onServer(c -> machine.setWorkingEnabled(!machine.isWorkingEnabled()));
        return b;
    }

    public GtnhButton batchMode() {
        WorkableElectricMultiblockMachine machine = electric;
        GtnhButton b = button();
        b.sync(() -> machine.isBatchEnabled() ? 1 : 0)
                .pressed(() -> b.state() == 1)
                .overlay(() -> tt() ? GtnhTex.tt(b.state() == 1 ? "batch_mode_on" : "batch_mode_off")
                        : GtnhTex.gt(b.state() == 1 ? "batch_mode_on" : "batch_mode_off"))
                .tooltip(() -> List.of(Component.literal("Batch mode: " + (b.state() == 1 ? "on" : "off")),
                        Component.literal("Runs a recipe several times in one go when it is short").withStyle(ChatFormatting.GRAY)))
                .onServer(c -> machine.setBatchEnabled(!machine.isBatchEnabled()));
        return b;
    }

    public boolean canVoid() {
        return machine.canVoidRecipeOutputs(ItemRecipeCapability.CAP) || machine.canVoidRecipeOutputs(FluidRecipeCapability.CAP);
    }

    public GtnhButton voiding() {
        GtnhButton b = button();
        IVoidable.VoidingMode[] modes = IVoidable.VoidingMode.values();
        b.sync(() -> machine.getVoidingMode().ordinal())
                .overlay(() -> {
                    IVoidable.VoidingMode m = modes[Math.min(b.state(), modes.length - 1)];
                    String n = switch (m) {
                        case VOID_NONE -> "none";
                        case VOID_ITEMS -> "item";
                        case VOID_FLUIDS -> "fluid";
                        case VOID_ITEMS_FLUIDS -> "all";
                    };
                    return GtnhTex.gt("void_excess_" + n);
                })
                .tooltip(() -> {
                    IVoidable.VoidingMode m = modes[Math.min(b.state(), modes.length - 1)];
                    String n = switch (m) {
                        case VOID_NONE -> "nothing: the machine waits for room";
                        case VOID_ITEMS -> "items that don't fit";
                        case VOID_FLUIDS -> "fluids that don't fit";
                        case VOID_ITEMS_FLUIDS -> "everything that doesn't fit";
                    };
                    return List.of(Component.literal("Voids " + n), Component.literal("Click to change").withStyle(ChatFormatting.GRAY));
                })
                .onServer(c -> {
                    IVoidable.VoidingMode now = machine.getVoidingMode();
                    for (int i = 1; i <= modes.length; i++) {
                        IVoidable.VoidingMode next = modes[(now.ordinal() + (c.button == 1 ? -i + modes.length : i)) % modes.length];
                        boolean ok = switch (next) {
                            case VOID_NONE -> true;
                            case VOID_ITEMS -> machine.canVoidRecipeOutputs(ItemRecipeCapability.CAP);
                            case VOID_FLUIDS -> machine.canVoidRecipeOutputs(FluidRecipeCapability.CAP);
                            case VOID_ITEMS_FLUIDS -> machine.canVoidRecipeOutputs(ItemRecipeCapability.CAP)
                                    && machine.canVoidRecipeOutputs(FluidRecipeCapability.CAP);
                        };
                        if (ok) {
                            machine.setVoidingMode(next);
                            return;
                        }
                    }
                });
        return b;
    }

    public static Component typeName(GTRecipeType type) {
        return Component.translatable(type.registryName.toLanguageKey());
    }

    /** cycles the machine's recipe types (GTNH machine mode); right click goes back */
    public GtnhButton modeSwitch() {
        GtnhButton b = button();
        GTRecipeType[] types = machine.getRecipeTypes();
        b.sync(machine::getActiveRecipeType)
                .overlay(() -> GtnhTex.gt("machine_mode_default"))
                .tooltip(() -> {
                    List<Component> l = new ArrayList<>();
                    l.add(Component.literal("Mode: ").append(typeName(types[Math.min(b.state(), types.length - 1)])));
                    for (int i = 0; i < types.length; i++)
                        l.add(Component.literal(i == b.state() ? " > " : "   ").append(typeName(types[i]))
                                .withStyle(i == b.state() ? ChatFormatting.AQUA : ChatFormatting.GRAY));
                    l.add(Component.literal("Click: next, right click: back").withStyle(ChatFormatting.DARK_GRAY));
                    return l;
                })
                .onServer(c -> {
                    if (machine.getRecipeLogic().isWorking()) return;
                    int n = types.length;
                    machine.setActiveRecipeType((machine.getActiveRecipeType() + (c.button == 1 ? n - 1 : 1)) % n);
                });
        return b;
    }

    public GtnhButton muffle() {
        // on a button of its own: the bare icon was black on a dark world
        GtnhButton b = button();
        b.setSize(14, 14);
        b.overlayInset(1)
                .sync(() -> machine.isMuffled() ? 1 : 0)
                .overlay(() -> GtnhTex.tt(b.state() == 1 ? "sound_off" : "sound_on")) // TecTech's blue ones: GT5U's are black, unseen in the dark styles
                .tooltip(() -> List.of(Component.literal(b.state() == 1 ? "Muffled: click to hear the machine" : "Click to muffle the machine")))
                .onServer(c -> machine.setMuffled(!machine.isMuffled()));
        return b;
    }

    /** GTNH's power panel: the overclock tier (GTCEu's voltage limit for its overclocks) */
    public GtnhButton overclockPanel() {
        if (!(machine instanceof IOverclockMachine oc)) return null;
        GtnhPopup p = popup(new GtnhPopup((W - 120) / 2, 40, 120, 58)).title("Overclock tier", 0x404040);
        GtnhButton tier = GtnhButton.of(0, 0);
        tier.sync(oc::getOverclockTier);
        tier.setVisible(false);
        p.addWidget(tier);
        p.addWidget(new GtnhText(4, 22, 112, 10, () -> {
            int t = Math.max(0, Math.min(tier.state(), GTValues.VNF.length - 1));
            return Component.literal("Up to ").append(Component.literal(GTValues.VNF[t]));
        }).center());
        p.addWidget(GtnhButton.of(10, 34).overlay(GtnhTex.gt("minus_large")).tooltip("One tier lower")
                .onServer(c -> oc.setOverclockTier(Math.max(oc.getMinOverclockTier(), oc.getOverclockTier() - 1))));
        p.addWidget(GtnhButton.of(92, 34).overlay(GtnhTex.gt("plus_large")).tooltip("One tier higher")
                .onServer(c -> oc.setOverclockTier(Math.min(oc.getMaxOverclockTier(), oc.getOverclockTier() + 1))));
        GtnhButton b = button();
        b.overlay(() -> tt() ? GtnhTex.tt("power_panel") : GtnhTex.gt("power_panel"))
                .tooltip("Power panel: the overclock tier")
                .onClient(c -> p.toggle());
        return b;
    }

    /** the usual gap row for a GTCEu workable multiblock: voiding, batch, mode switch, power panel */
    public GtnhMachineUI standardGapRow() {
        if (canVoid()) {
            GtnhButton v = voiding();
            key(org.lwjgl.glfw.GLFW.GLFW_KEY_V, v);
            gapLeft(v);
        }
        if (electric != null) {
            GtnhButton b = batchMode();
            key(org.lwjgl.glfw.GLFW.GLFW_KEY_B, b);
            gapLeft(b);
        }
        if (machine.getRecipeTypes().length > 1) {
            GtnhButton m = modeSwitch();
            key(org.lwjgl.glfw.GLFW.GLFW_KEY_M, m);
            gapLeft(m);
        }
        GtnhButton oc = overclockPanel();
        if (oc != null) gapRight(oc);
        return toolsGapRow();
    }

    /** the QoL buttons on the right of the gap row: parts, statistics, circuit, recipe lock */
    public GtnhMachineUI toolsGapRow() {
        GtnhButton parts = partsPanel();
        key(org.lwjgl.glfw.GLFW.GLFW_KEY_H, parts);
        gapRight(parts);
        GtnhButton stats = statsPanel();
        key(org.lwjgl.glfw.GLFW.GLFW_KEY_S, stats);
        gapRight(stats);
        gapRight(circuitPanel());
        if (com.omnicrox.gtaa.common.status.RecipeLock.supported(machine)) {
            GtnhButton lock = recipeLock();
            key(org.lwjgl.glfw.GLFW.GLFW_KEY_L, lock);
            gapRight(lock);
        }
        return this;
    }

    // ---------------- QoL tools ----------------

    /** GTNH's recipe lock: locks the machine to the recipe it runs (or ran last); click again to unlock */
    public GtnhButton recipeLock() {
        GtnhButton b = button();
        b.sync(() -> com.omnicrox.gtaa.common.status.RecipeLock.get(machine.getRecipeLogic()) != null ? 1 : 0)
                .pressed(() -> b.state() == 1)
                .overlay(() -> tt() ? GtnhTex.tt(b.state() == 1 ? "recipe_locked" : "recipe_unlocked")
                        : GtnhTex.gt(b.state() == 1 ? "recipe_locked" : "recipe_unlocked"))
                .tooltip(() -> {
                    List<Component> l = new ArrayList<>();
                    var s = strip.status();
                    if (b.state() == 1) {
                        String what = s == null || s.locked() == null ? "?" :
                                com.omnicrox.gtaa.common.status.RecipeLock.describe(GtnhClient.level(), s.locked());
                        l.add(Component.literal("Recipe locked: ").append(Component.literal(what).withStyle(ChatFormatting.AQUA)));
                        l.add(Component.literal("Only this recipe runs, and the recipe search is skipped").withStyle(ChatFormatting.GRAY));
                        l.add(Component.literal("Click to unlock").withStyle(ChatFormatting.DARK_GRAY));
                    } else {
                        l.add(Component.literal("Recipe lock: off"));
                        l.add(Component.literal("Click to lock the machine to the recipe it runs (or ran last):").withStyle(ChatFormatting.GRAY));
                        l.add(Component.literal("no wrong recipes from shared inputs, and a faster machine").withStyle(ChatFormatting.GRAY));
                    }
                    return l;
                })
                .onServer(c -> {
                    if (com.omnicrox.gtaa.common.status.RecipeLock.get(machine.getRecipeLogic()) != null)
                        com.omnicrox.gtaa.common.status.RecipeLock.unlock(machine);
                    else if (!com.omnicrox.gtaa.common.status.RecipeLock.lockCurrent(machine))
                        player.displayClientMessage(Component.literal("Nothing to lock yet: let it run the recipe once, then lock it.")
                                .withStyle(ChatFormatting.YELLOW), true);
                });
        return b;
    }

    private int circuitState() {
        return com.omnicrox.gtaa.common.status.MachineSettings.circuitState(machine);
    }

    private void setCircuit(int n) {
        com.omnicrox.gtaa.common.status.MachineSettings.setCircuit(machine, n);
    }

    private static com.lowdragmc.lowdraglib.gui.texture.IGuiTexture[] circuitTextures;

    /** the programmed circuit n (0 = a faded circuit), made once */
    private static com.lowdragmc.lowdraglib.gui.texture.IGuiTexture circuitTexture(int n) {
        if (circuitTextures == null) {
            circuitTextures = new com.lowdragmc.lowdraglib.gui.texture.IGuiTexture[33];
            circuitTextures[0] = new com.lowdragmc.lowdraglib.gui.texture.ItemStackTexture(
                    com.gregtechceu.gtceu.common.item.IntCircuitBehaviour.stack(1)).setColor(0x60FFFFFF);
            for (int i = 1; i <= 32; i++) circuitTextures[i] = new com.lowdragmc.lowdraglib.gui.texture.ItemStackTexture(
                    com.gregtechceu.gtceu.common.item.IntCircuitBehaviour.stack(i));
        }
        return circuitTextures[Math.max(0, Math.min(32, n))];
    }

    /** a popup with circuits 0-32 that sets every input bus's circuit slot at once */
    public GtnhButton circuitPanel() {
        GtnhPopup p = popup(new GtnhPopup((W - 172) / 2, 30, 172, 104)).title("Circuit for every input bus", 0x404040);
        GtnhButton b = button();
        b.sync(this::circuitState).enabled(() -> b.state() != -1);
        for (int i = 0; i <= 32; i++) {
            final int n = i;
            GtnhButton c = GtnhButton.of(4 + (i % 9) * 18, 20 + (i / 9) * 18);
            c.background(slotTex, slotTex)
                    .pressed(() -> b.state() == n)
                    .overlay(() -> n == 0 ? GtnhTex.gt("cross") : circuitTexture(n))
                    .tooltip(n == 0 ? "No circuit" : "Circuit " + n)
                    .onServer(cl -> setCircuit(n))
                    .onClient(cl -> p.close());
            p.addWidget(c);
        }
        b.overlay(() -> circuitTexture(Math.max(0, b.state()))).tooltip(() -> {
            int st = b.state();
            List<Component> l = new ArrayList<>();
            l.add(Component.literal(st == -1 ? "No input bus with a circuit slot"
                    : st == -2 ? "Input buses use different circuits" : st == 0 ? "Input buses: no circuit" : "Input buses: circuit " + st));
            if (st != -1) l.add(Component.literal("Click to set the circuit of every input bus").withStyle(ChatFormatting.GRAY));
            return l;
        }).onClient(c -> p.toggle());
        return b;
    }

    public GtnhButton statsPanel() {
        GtnhPopup p = popup(new GtnhPopup((W - 150) / 2, 24, 150, 132)).title("Statistics", 0x404040);
        p.addWidget(new GtnhStatsView(8, 20, 134, 106, strip));
        GtnhButton b = button();
        b.overlay(GtnhTex.tt("statistics"))
                .tooltip("Statistics: uptime, output and power (last 10 minutes)")
                .onClient(c -> p.toggle());
        return b;
    }

    public GtnhButton partsPanel() {
        GtnhData parts = new GtnhData(() -> GtnhPartsList.tag(machine), 20);
        root.addWidget(parts);
        GtnhPopup p = popup(new GtnhPopup((W - 186) / 2, 14, 186, 172)).title("Hatches and buses", 0x404040);
        p.addWidget(new GtnhPartsList(6, 20, 174, 146, parts, machine, player));
        GtnhButton b = button();
        b.overlay(GtnhTex.gt("highlight_block"))
                .tooltip("Hatches and buses: what's in them; click one to open it")
                .onClient(c -> p.toggle());
        return b;
    }

    /** a slot in the button column (GT5U's controller slot); TecTech draws a mesh and a heat sink under it */
    public GtnhMachineUI controllerSlot(net.minecraftforge.items.IItemHandlerModifiable handler, int index) {
        columnGap(2);
        if (tt()) {
            columnY -= 6;
            root.addWidget(new ImageWidget(W - 4 - 18, columnY, 18, 6, GtnhTex.HEAT_SINK));
        }
        com.gregtechceu.gtceu.api.gui.widget.SlotWidget slot = new com.gregtechceu.gtceu.api.gui.widget.SlotWidget(handler, index, 0, 0, true, true);
        slot.setBackgroundTexture(tt() ? new com.lowdragmc.lowdraglib.gui.texture.GuiTextureGroup(slotTex, GtnhTex.SLOT_MESH) : slotTex);
        return column(slot);
    }

    // ---------------- build ----------------

    public ModularUI build() {
        if (inventory) root.addWidget(UITemplate.bindPlayerInventory(player.getInventory(), slotTex, 7, INV_Y + 1, true));
        if (muffle) {
            GtnhButton m = muffle();
            if (outsideY > 4) m.setSelfPosition(W + 5, outsideY + 2);
            else m.setSelfPosition(W + 1, 0);
            root.addWidget(m);
        }
        root.addWidget(new GtnhStyleDeco(strip)); // the style's trimmings (drawing only, same on both sides)
        root.addWidget(new GtnhKeys(keys));
        for (Widget w : late) root.addWidget(w);
        return new ModularUI(W, H, (com.lowdragmc.lowdraglib.gui.modular.IUIHolder) machine, player).widget(root);
    }
}
