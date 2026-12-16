package com.omnicrox.gtaa.common.gui.arch;

import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.gui.UITemplate;
import com.gregtechceu.gtceu.api.machine.feature.IVoidable;
import com.lowdragmc.lowdraglib.gui.modular.ModularUI;
import com.gregtechceu.gtceu.api.gui.widget.PhantomSlotWidget;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import com.omnicrox.gtaa.common.arch.ArchShapes;
import com.omnicrox.gtaa.common.gui.gtnh.GtnhButton;
import com.omnicrox.gtaa.common.gui.gtnh.GtnhData;
import com.omnicrox.gtaa.common.gui.gtnh.GtnhKeys;
import com.omnicrox.gtaa.common.gui.gtnh.GtnhPartsList;
import com.omnicrox.gtaa.common.gui.gtnh.GtnhPopup;
import com.omnicrox.gtaa.common.gui.gtnh.GtnhStatsView;
import com.omnicrox.gtaa.common.gui.gtnh.GtnhStatusStrip;
import com.omnicrox.gtaa.common.gui.gtnh.GtnhTex;
import com.omnicrox.gtaa.common.machine.multiblock.ArchitectureFabricatorMachine;
import com.omnicrox.gtaa.common.status.MachineStatus;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import static com.gregtechceu.gtceu.api.GTValues.VNF;

/**
 * The Architecture Fabricator's own screen, a drafting sheet instead of GregTech's generic panel:
 * <pre>
 *  +- ARCHITECTURE FABRICATOR ------------------------- DWG AF-01 -+
 *  | [tabs: one per sawbench page + Chipped] |  ELEVATION           |
 *  | [search all shapes      ]              |   (turning model)    |
 *  | [8 x 4 grid of shapes in the material] |  title block / rate  |
 *  | [status strip: state, recipe, time left                     ] |
 *  | [player inventory]                      | buttons | spec card  |
 *  +---------------------------------------------------------------+
 * </pre>
 * Built the same way on both sides; everything that only the screen needs (tab, search, rotation) stays client side.
 */
public final class ArchitectureFabricatorUI {

    private ArchitectureFabricatorUI() {}

    public static final int W = 280, H = 238;
    private static final int CAT_X = 9, CAT_Y = 22, PREV_X = 166, PREV_Y = 22, PREV_W = 105, PREV_H = 106,
            STRIP_Y = 133, INV_Y = 156, SIDE_X = 176;

    /** what the screen needs from the server, every second while it is open */
    private static CompoundTag serverData(ArchitectureFabricatorMachine m) {
        CompoundTag t = new CompoundTag();
        ItemStack mat = m.previewMaterial();
        if (!mat.isEmpty()) {
            t.putString("mat", BuiltInRegistries.ITEM.getKey(mat.getItem()).toString());
            t.putString("matName", mat.getHoverName().getString());
            t.putBoolean("slab", ArchShapes.isSlab(mat));
        }
        t.putBoolean("formed", m.isFormed());
        if (m.isFormed()) {
            t.putInt("par", m.maxParallel());
            t.putInt("pipe", m.itemPipeTier());
            t.putInt("tier", m.energyTier());
            var last = m.getRecipeLogic().getLastRecipe();
            if (m.getRecipeLogic().isWorking() && last != null) t.putInt("now", last.parallels);
        }
        return t;
    }

    public static ModularUI create(ArchitectureFabricatorMachine machine, Player player) {
        WidgetGroup root = new WidgetGroup(0, 0, W, H);
        root.addWidget(new Blueprint.Sheet(W, H, "ARCHITECTURE FABRICATOR", "DWG AF-01 · SHEET 1",
                new int[] { CAT_X - 3, CAT_Y - 3, ShapeCatalogWidget.COLS * ShapeCatalogWidget.CELL + 8,
                        ShapeCatalogWidget.GRID_Y + ShapeCatalogWidget.ROWS * ShapeCatalogWidget.CELL + 5 },
                new int[] { PREV_X, PREV_Y - 3, PREV_W, PREV_H + 5 },
                new int[] { 6, STRIP_Y - 2, W - 12, 21 }));

        GtnhData data = new GtnhData(() -> serverData(machine), 20);
        root.addWidget(data);
        GtnhData statusData = new GtnhData(() -> {
            CompoundTag t = new CompoundTag();
            t.put("s", MachineStatus.of(machine).save());
            return t;
        }, 10);
        root.addWidget(statusData);

        // the preview material: the first block in the input buses (client side, from the synced id), else oak planks
        Supplier<BlockState> material = new Supplier<>() {
            private String key;
            private BlockState state = Blocks.OAK_PLANKS.defaultBlockState();

            @Override
            public BlockState get() {
                String id = data.tag().getString("mat");
                if (!id.equals(key)) {
                    key = id;
                    var item = id.isEmpty() ? null : BuiltInRegistries.ITEM.get(new ResourceLocation(id));
                    state = item instanceof BlockItem bi ? bi.getBlock().defaultBlockState() : Blocks.OAK_PLANKS.defaultBlockState();
                }
                return state;
            }
        };

        // Chipped ghost slot (shown on the Chipped tab only)
        PhantomSlotWidget chipped = new PhantomSlotWidget(machine.variantHandler(), 0,
                CAT_X + ShapeCatalogWidget.COLS * ShapeCatalogWidget.CELL - 20, CAT_Y + ShapeCatalogWidget.GRID_Y + 2);
        chipped.setBackgroundTexture(Blueprint.SLOT);
        root.addWidget(new ShapeCatalogWidget(CAT_X, CAT_Y, machine, material, chipped));
        root.addWidget(chipped);
        root.addWidget(new ShapePreviewWidget(PREV_X, PREV_Y, PREV_W, PREV_H, machine, material, data));

        GtnhStatusStrip strip = new GtnhStatusStrip(7, STRIP_Y, W - 14, 18, statusData);
        root.addWidget(strip);

        // inventory
        root.addWidget(new Divider(6, INV_Y - 3, 166));
        root.addWidget(UITemplate.bindPlayerInventory(player.getInventory(), Blueprint.SLOT, 7, INV_Y, true));

        // buttons, then the spec card
        List<GtnhPopup> popups = new ArrayList<>();
        Map<Integer, GtnhButton> keys = new LinkedHashMap<>();
        int bx = SIDE_X, by = INV_Y;
        GtnhButton power = button(bx, by);
        power.sync(() -> machine.isWorkingEnabled() ? 1 : 0)
                .pressed(() -> power.state() == 1)
                .overlay(() -> GtnhTex.gt(power.state() == 1 ? "power_switch_on" : "power_switch_off"))
                .tooltip(() -> List.of(Component.literal(power.state() == 1 ? "Running: click to stop" : "Stopped: click to start")))
                .onServer(c -> machine.setWorkingEnabled(!machine.isWorkingEnabled()));
        root.addWidget(power);
        keys.put(org.lwjgl.glfw.GLFW.GLFW_KEY_P, power);

        GtnhButton voiding = button(bx + 20, by);
        IVoidable.VoidingMode[] modes = IVoidable.VoidingMode.values();
        voiding.sync(() -> machine.getVoidingMode().ordinal())
                .pressed(() -> voiding.state() != 0)
                .overlay(() -> GtnhTex.gt(voiding.state() == 0 ? "void_excess_none" : "void_excess_item"))
                .tooltip(() -> List.of(Component.literal(voiding.state() == 0 ? "Keeps everything: waits for room in the output buses"
                        : "Voids shapes that don't fit"), Component.literal("Click to change").withStyle(ChatFormatting.GRAY)))
                .onServer(c -> machine.setVoidingMode(machine.getVoidingMode() == IVoidable.VoidingMode.VOID_NONE
                        && machine.canVoidRecipeOutputs(ItemRecipeCapability.CAP) ? IVoidable.VoidingMode.VOID_ITEMS : IVoidable.VoidingMode.VOID_NONE));
        root.addWidget(voiding);
        keys.put(org.lwjgl.glfw.GLFW.GLFW_KEY_V, voiding);

        GtnhButton batch = button(bx + 40, by);
        batch.sync(() -> machine.isBatchEnabled() ? 1 : 0)
                .pressed(() -> batch.state() == 1)
                .overlay(() -> GtnhTex.gt(batch.state() == 1 ? "batch_mode_on" : "batch_mode_off"))
                .tooltip(() -> List.of(Component.literal("Batch mode: " + (batch.state() == 1 ? "on" : "off")),
                        Component.literal("Runs several crafts in one go when the input is short of a full batch").withStyle(ChatFormatting.GRAY)))
                .onServer(c -> machine.setBatchEnabled(!machine.isBatchEnabled()));
        root.addWidget(batch);
        keys.put(org.lwjgl.glfw.GLFW.GLFW_KEY_B, batch);

        GtnhPopup statsPopup = new GtnhPopup((W - 150) / 2, 40, 150, 132).panel(Blueprint.POPUP).title("Statistics", 0xBDEBFF);
        statsPopup.addWidget(new GtnhStatsView(8, 20, 134, 106, strip).colors(0x86B3D6, 0xE4F5FF));
        popups.add(statsPopup);
        GtnhButton stats = button(bx + 60, by);
        stats.overlay(GtnhTex.tt("statistics")).tooltip("Statistics: uptime, output and power (last 10 minutes)")
                .onClient(c -> statsPopup.toggle());
        root.addWidget(stats);
        keys.put(org.lwjgl.glfw.GLFW.GLFW_KEY_S, stats);

        GtnhData parts = new GtnhData(() -> GtnhPartsList.tag(machine), 20);
        root.addWidget(parts);
        GtnhPopup partsPopup = new GtnhPopup((W - 186) / 2, 30, 186, 172).panel(Blueprint.POPUP).title("Hatches and buses", 0xBDEBFF);
        partsPopup.addWidget(new GtnhPartsList(6, 20, 174, 146, parts, machine, player));
        popups.add(partsPopup);
        GtnhButton partsBtn = button(bx + 80, by);
        partsBtn.overlay(GtnhTex.gt("highlight_block")).tooltip("Hatches and buses: what's in them; click one to open it")
                .onClient(c -> partsPopup.toggle());
        root.addWidget(partsBtn);
        keys.put(org.lwjgl.glfw.GLFW.GLFW_KEY_H, partsBtn);

        root.addWidget(new SpecCard(SIDE_X - 2, INV_Y + 22, W - SIDE_X - 6, H - INV_Y - 28, data));

        root.addWidget(new GtnhKeys(keys));
        for (GtnhPopup p : popups) root.addWidget(p);
        return new ModularUI(W, H, machine, player).widget(root);
    }

    private static GtnhButton button(int x, int y) {
        return GtnhButton.of(x, y).background(Blueprint.BUTTON, Blueprint.BUTTON_ON);
    }

    /** a thin ink line with a label, above the inventory */
    private static class Divider extends Widget {

        Divider(int x, int y, int w) {
            super(x, y, w, 1);
        }

        @Override
        @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
        public void drawInBackground(GuiGraphics g, int mx, int my, float pt) {
            int x = getPositionX(), y = getPositionY(), w = getSizeWidth();
            for (int i = x; i < x + w; i += 3) g.fill(i, y, i + 2, y + 1, Blueprint.INK_DIM);
        }
    }

    /** the machine's numbers: voltage tier, parallels, pipe tier and speed, EU */
    private static class SpecCard extends Widget {

        private final GtnhData data;

        SpecCard(int x, int y, int w, int h, GtnhData data) {
            super(x, y, w, h);
            this.data = data;
        }

        @Override
        @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
        public void drawInBackground(GuiGraphics g, int mx, int my, float pt) {
            int x = getPositionX(), y = getPositionY(), w = getSizeWidth(), h = getSizeHeight();
            Blueprint.well(g, x, y, w, h);
            var t = data.tag();
            Blueprint.label(g, "SPECIFICATION", x + 3, y + 3, 0.5f, Blueprint.TEXT_DIM);
            if (!t.getBoolean("formed")) {
                Blueprint.label(g, "Structure", x + 3, y + 13, 0.7f, Blueprint.RED);
                Blueprint.label(g, "not complete", x + 3, y + 21, 0.7f, Blueprint.RED);
                Blueprint.label(g, "Preview it in JEI or EMI", x + 3, y + 33, 0.5f, Blueprint.TEXT_DIM);
                return;
            }
            int tier = Math.max(0, Math.min(VNF.length - 1, t.getInt("tier"))), pipe = t.getInt("pipe");
            String[] pipes = { "-", "Tin", "Brass", "Electrum", "Platinum", "Osmium", "Quantium", "Fluxed El.", "Black Plut." };
            row(g, x, y + 12, w, "Voltage", VNF[tier]);
            row(g, x, y + 21, w, "Parallels", t.getInt("par") + "×");
            row(g, x, y + 30, w, "Pipe ring", pipe < pipes.length ? pipes[pipe] : "T" + pipe);
            row(g, x, y + 39, w, "Speed", "×" + (pipe + 1));
            row(g, x, y + 48, w, "Energy", "75%");
        }

        @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
        private static void row(GuiGraphics g, int x, int y, int w, String k, String v) {
            Blueprint.label(g, k, x + 3, y, 0.6f, Blueprint.TEXT_DIM);
            var font = net.minecraft.client.Minecraft.getInstance().font;
            Component c = Component.literal(v);
            float s = 0.6f;
            g.pose().pushPose();
            g.pose().translate(x + w - 3 - font.width(c) * s, y, 0);
            g.pose().scale(s, s, 1);
            g.drawString(font, c, 0, 0, Blueprint.TEXT, false);
            g.pose().popPose();
        }
    }
}
