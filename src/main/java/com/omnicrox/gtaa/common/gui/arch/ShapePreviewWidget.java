package com.omnicrox.gtaa.common.gui.arch;

import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.omnicrox.gtaa.common.arch.ArchShapes;
import com.omnicrox.gtaa.common.gui.gtnh.GtnhData;
import com.omnicrox.gtaa.common.machine.multiblock.ArchitectureFabricatorMachine;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Supplier;

/**
 * The elevation view: the picked shape (or Chipped variant) turning slowly, drawn large in the material the machine is
 * about to cut, inside a drafting frame with centre lines and a dimension line. Drag it to turn it by hand; it keeps
 * turning from there a moment later. Under it the title block: the shape's name, the sawbench ratio and what the
 * machine makes of it right now (parallels and speed from the server).
 */
public class ShapePreviewWidget extends Widget {

    public static final int VIEW_H = 76;

    private final ArchitectureFabricatorMachine machine;
    private final Supplier<BlockState> material;
    private final GtnhData data;

    private float yawOffset;
    private long heldUntil;
    private boolean dragging;
    private ItemStack cached = ItemStack.EMPTY;
    private int cachedShape = Integer.MIN_VALUE;
    private Object cachedKey;

    public ShapePreviewWidget(int x, int y, int w, int h, ArchitectureFabricatorMachine machine, Supplier<BlockState> material, GtnhData data) {
        super(x, y, w, h);
        this.machine = machine;
        this.material = material;
        this.data = data;
    }

    private ItemStack target() {
        int s = machine.shape();
        if (s >= 0) {
            BlockState m = material.get();
            if (s != cachedShape || m != cachedKey) {
                cachedShape = s;
                cachedKey = m;
                cached = ArchShapes.result(s, m, 1);
            }
            return cached;
        }
        cachedShape = Integer.MIN_VALUE;
        return machine.variant();
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0 && mx >= getPositionX() && mx < getPositionX() + getSizeWidth() && my >= getPositionY()
                && my < getPositionY() + VIEW_H && com.omnicrox.gtaa.common.gui.gtnh.GtnhPopup.reachable(this)) {
            dragging = true;
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (!dragging) return false;
        yawOffset += (float) dx * 3f;
        heldUntil = System.currentTimeMillis() + 1500;
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        boolean was = dragging;
        dragging = false;
        return was;
    }

    @Override
    @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
    public void drawInBackground(GuiGraphics g, int mx, int my, float pt) {
        int x = getPositionX(), y = getPositionY(), w = getSizeWidth();
        long now = System.currentTimeMillis();
        if (!dragging && now > heldUntil) yawOffset += 0.6f * net.minecraft.client.Minecraft.getInstance().getDeltaFrameTime();

        // drafting frame
        int cx = x + w / 2, cy = y + VIEW_H / 2 - 2;
        for (int i = x + 4; i < x + w - 4; i += 4) g.fill(i, cy, i + 2, cy + 1, 0xFF173A63);
        for (int i = y + 4; i < y + VIEW_H - 12; i += 4) g.fill(cx, i, cx + 1, i + 2, 0xFF173A63);
        Blueprint.label(g, "ELEVATION", x + 3, y + 3, 0.5f, Blueprint.TEXT_DIM);
        String scale = "SCALE 3:1";
        Blueprint.label(g, scale, x + w - Blueprint.width(scale, 0.5f) - 3, y + 3, 0.5f, Blueprint.TEXT_DIM);
        Blueprint.dimension(g, cx - 24, cx + 24, y + VIEW_H - 7, "1 BLOCK");

        ItemStack st = target();
        if (st.isEmpty()) {
            String a = "NO TARGET";
            Blueprint.label(g, a, cx - Blueprint.width(a, 0.8f) / 2f, cy - 8, 0.8f, Blueprint.AMBER);
            String b = "pick a shape on the left";
            Blueprint.label(g, b, cx - Blueprint.width(b, 0.6f) / 2f, cy + 4, 0.6f, Blueprint.TEXT_DIM);
        } else {
            drawModel(g, st, cx, cy + 1, 66f, yawOffset);
        }
        drawSpec(g, x, y + VIEW_H + 2, w);
    }

    @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
    private static void drawModel(GuiGraphics g, ItemStack st, float cx, float cy, float size, float yaw) {
        var mc = net.minecraft.client.Minecraft.getInstance();
        var ir = mc.getItemRenderer();
        var model = ir.getModel(st, mc.level, mc.player, 0);
        var ps = g.pose();
        ps.pushPose();
        ps.translate(cx, cy, 150);
        ps.scale(size, -size, size);
        ps.mulPose(com.mojang.math.Axis.XP.rotationDegrees(25));
        ps.mulPose(com.mojang.math.Axis.YP.rotationDegrees(yaw + 45));
        boolean flat = !model.usesBlockLight();
        if (flat) com.mojang.blaze3d.platform.Lighting.setupForFlatItems();
        else com.mojang.blaze3d.platform.Lighting.setupFor3DItems();
        com.mojang.blaze3d.systems.RenderSystem.enableDepthTest();
        var buf = mc.renderBuffers().bufferSource();
        ir.render(st, net.minecraft.world.item.ItemDisplayContext.FIXED, false, ps, buf, 0xF000F0,
                net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, model);
        buf.endBatch();
        if (flat) com.mojang.blaze3d.platform.Lighting.setupFor3DItems();
        ps.popPose();
    }

    @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
    private void drawSpec(GuiGraphics g, int x, int y, int w) {
        var t = data.tag();
        int s = machine.shape();
        ItemStack v = machine.variant();
        String title;
        int used, made, ticks;
        if (s >= 0) {
            title = ArchShapes.title(s);
            boolean slab = t.getBoolean("slab");
            used = ArchShapes.used(s, slab);
            made = ArchShapes.made(s);
            ticks = ArchitectureFabricatorMachine.SHAPE_TICKS;
        } else if (!v.isEmpty()) {
            title = v.getHoverName().getString();
            used = 1;
            made = 1;
            ticks = ArchitectureFabricatorMachine.CHISEL_TICKS;
        } else {
            title = "—";
            used = made = ticks = 0;
        }
        g.fill(x, y, x + w, y + 1, Blueprint.INK_DIM);
        Blueprint.label(g, cut(title.toUpperCase(java.util.Locale.ROOT), w - 4, 0.75f), x + 2, y + 4, 0.75f,
                s >= 0 || !v.isEmpty() ? Blueprint.AMBER : Blueprint.TEXT_DIM);
        String mat = t.getString("matName");
        if (used > 0) {
            Blueprint.label(g, used + " × " + (mat.isEmpty() ? "any block" : cut(mat, w - 40, 0.6f)) + "  →  " + made, x + 2, y + 14, 0.6f,
                    Blueprint.TEXT);
            int par = Math.max(1, t.getInt("par")), now = t.getInt("now"), pipe = t.getInt("pipe");
            double secs = ticks / (double) (pipe + 1) / 20.0;
            double rate = (now > 0 ? now : par) * made / secs;
            String r = !t.getBoolean("formed") ? "not built"
                    : "\u2248 " + fmt(rate) + " / s   " + (now > 0 ? now + " of " + par + " parallel" : par + "\u00d7 parallel");
            Blueprint.label(g, r, x + 2, y + 22, 0.6f, Blueprint.TEXT_DIM);
        } else {
            Blueprint.label(g, "Pick a shape or a Chipped variant", x + 2, y + 14, 0.6f, Blueprint.TEXT_DIM);
        }
    }

    private static String fmt(double v) {
        return v >= 100 ? String.format("%,d", Math.round(v)) : String.format("%.1f", v);
    }

    @net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
    private static String cut(String text, int width, float scale) {
        var font = net.minecraft.client.Minecraft.getInstance().font;
        int max = (int) (width / scale);
        if (font.width(text) <= max) return text;
        return font.plainSubstrByWidth(text, max - font.width("…")) + "…";
    }
}
