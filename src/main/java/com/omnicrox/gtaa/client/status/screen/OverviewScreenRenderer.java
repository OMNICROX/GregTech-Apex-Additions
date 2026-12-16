package com.omnicrox.gtaa.client.status.screen;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.omnicrox.gtaa.common.status.MachineState;
import com.omnicrox.gtaa.common.status.screen.OverviewScreenBlockEntity;
import com.omnicrox.gtaa.common.status.screen.ScreenFrame;
import com.omnicrox.gtaa.common.status.screen.ScreenLayout;
import com.omnicrox.gtaa.config.GTAAClientConfig;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * Draws an Overview Screen group from its origin block: a panel just in front of the face, full bright (it glows like a
 * screen, also under shaders), text with the sign renderer's polygon offset, items flattened onto the panel.
 * Level of detail: within the text distance (client config, 24) everything; up to the draw distance (64) the panel,
 * the header bar and one coloured state light per row; further only the panel. Nothing is formatted or allocated per
 * frame: the strings come fitted from {@link ScreenView}.
 */
@OnlyIn(Dist.CLIENT)
public class OverviewScreenRenderer implements BlockEntityRenderer<OverviewScreenBlockEntity> {

    private static final int LIGHT = LightTexture.FULL_BRIGHT;
    /** canvas -> block space for each frame (columns right, -up, normal), and the item normal matrix (right, up, normal) */
    private static final Matrix4f[] ROT = new Matrix4f[12];
    private static final Matrix3f[] NRM = new Matrix3f[12];
    private final Matrix3f scratchN = new Matrix3f();

    static {
        for (Direction f : Direction.Plane.HORIZONTAL)
            for (ScreenFrame.Orientation o : ScreenFrame.Orientation.values()) {
                ScreenFrame fr = ScreenFrame.of(f, o);
                Direction r = fr.right(), u = fr.up(), n = fr.normal();
                int i = idx(f, o);
                ROT[i] = new Matrix4f(r.getStepX(), r.getStepY(), r.getStepZ(), 0, -u.getStepX(), -u.getStepY(), -u.getStepZ(), 0,
                        n.getStepX(), n.getStepY(), n.getStepZ(), 0, 0, 0, 0, 1);
                NRM[i] = new Matrix3f(r.getStepX(), r.getStepY(), r.getStepZ(), u.getStepX(), u.getStepY(), u.getStepZ(),
                        n.getStepX(), n.getStepY(), n.getStepZ());
            }
    }

    private static int idx(Direction f, ScreenFrame.Orientation o) {
        return f.get2DDataValue() * 3 + o.ordinal();
    }

    /** bg, border, header, alternate row, text, dim text, bar background; shadow = text shadow */
    record Theme(int bg, int border, int header, int alt, int text, int dim, int barBg, boolean shadow) {}

    static final Theme[] THEMES = {
            new Theme(0xFF0B0F1A, 0xFF2C3766, 0xFF161C36, 0x18FFFFFF, 0xFFEEE8D8, 0xFF8C93B8, 0xFF05070D, false),
            new Theme(0xFF3B3B3B, 0xFF8B8B8B, 0xFF555555, 0x14FFFFFF, 0xFFFFFFFF, 0xFFB8B8B8, 0xFF1E1E1E, false),
            new Theme(0x00000000, 0x00000000, 0x70000000, 0x00000000, 0xFFFFFFFF, 0xFFD0D0D0, 0x90000000, true) };

    public OverviewScreenRenderer(BlockEntityRendererProvider.Context ctx) {}

    @Override
    public boolean shouldRenderOffScreen(OverviewScreenBlockEntity be) {
        return be.isOrigin() && (be.groupWidth() > 1 || be.groupHeight() > 1);
    }

    @Override
    public int getViewDistance() {
        return 128;
    }

    private static int cfg(java.util.function.Supplier<Integer> s, int def) {
        try {
            return s.get();
        } catch (Throwable t) {
            return def;
        }
    }

    @Override
    public void render(OverviewScreenBlockEntity be, float pt, PoseStack pose, MultiBufferSource buf, int light, int overlay) {
        if (!be.isOrigin() || be.getLevel() == null) return;
        Minecraft mc = Minecraft.getInstance();
        Font font = mc.font;
        var st = be.getBlockState();
        if (!(st.getBlock() instanceof com.omnicrox.gtaa.common.status.screen.OverviewScreenBlock)) return;
        Direction facing = st.getValue(com.omnicrox.gtaa.common.status.screen.OverviewScreenBlock.FACING);
        ScreenFrame.Orientation orient = st.getValue(com.omnicrox.gtaa.common.status.screen.OverviewScreenBlock.ORIENTATION);
        ScreenFrame f = ScreenFrame.of(facing, orient);
        int i = idx(facing, orient);
        Vec3 cam = mc.gameRenderer.getMainCamera().getPosition();
        Vec3 tl = be.topLeft();
        Direction n = f.normal();
        // seen from behind: nothing to draw
        if ((cam.x - tl.x) * n.getStepX() + (cam.y - tl.y) * n.getStepY() + (cam.z - tl.z) * n.getStepZ() < 0) return;
        double dist = cam.distanceTo(be.center());
        int drawDist = cfg(() -> GTAAClientConfig.OVERVIEW_DRAW_DISTANCE.get(), 64);
        int textDist = cfg(() -> GTAAClientConfig.OVERVIEW_TEXT_DISTANCE.get(), 24);
        int ppb = be.settings.pixelsPerBlock();
        int W = be.groupWidth() * ppb, H = be.groupHeight() * ppb;
        Theme th = THEMES[Math.min(THEMES.length - 1, be.settings.theme)];
        BlockPos bp = be.getBlockPos();

        pose.pushPose();
        double eps = 0.004;
        pose.translate(tl.x - bp.getX() + n.getStepX() * eps, tl.y - bp.getY() + n.getStepY() * eps, tl.z - bp.getZ() + n.getStepZ() * eps);
        scratchN.set(pose.last().normal()).mul(NRM[i]);
        pose.last().pose().mul(ROT[i]).scale(1f / ppb);
        Matrix4f m = pose.last().pose();

        ScreenView v = be.clientView instanceof ScreenView sv ? sv : null;
        long now = be.getLevel().getGameTime();
        int level = dist > drawDist ? 0 : dist > textDist ? 1 : 2;
        if (v != null) v.prepare(be, font);

        // pass 1: quads
        VertexConsumer q = buf.getBuffer(RenderType.textBackground());
        if ((th.bg >>> 24) != 0) rect(q, m, 0, 0, W, H, 0, th.bg);
        if ((th.border >>> 24) != 0) {
            rect(q, m, 0, 0, W, 1, 0.1f, th.border);
            rect(q, m, 0, H - 1, W, H, 0.1f, th.border);
            rect(q, m, 0, 0, 1, H, 0.1f, th.border);
            rect(q, m, W - 1, 0, W, H, 0.1f, th.border);
        }
        // one machine: the content grows with the screen (ScreenView fits its strings to the zoomed size)
        if (v != null && v.one != null && level > 0) {
            float z = ScreenView.zoom(W, H);
            m.scale(z, z, 1);
            W = Math.round(W / z);
            H = Math.round(H / z);
        }
        if (level > 0 && v != null) {
            if (v.one != null) quadsSingle(q, m, v, th, W, H, now, level);
            else if (v.message == null) quadsList(q, m, v, th, now, level);
        }
        if (level == 2) {
            // pass 2: text, one pixel in front of every quad
            m.translate(0, 0, 1f);
            if (v == null) text(font, buf, m, "Waiting for data…", 4, 4, th.dim, th);
            else if (v.message != null) {
                int y = 4;
                for (String line : v.messageLines) {
                    if (y + 9 > H) break;
                    text(font, buf, m, line, 6, y, th.text, th);
                    y += 10;
                }
            } else if (v.one != null) textSingle(font, buf, m, v, th, W, H, now);
            else textList(font, buf, m, v, th, now);
            // pass 3: items (the text pass moved the pose 1 px forward; items add their own depth)
            if (v != null && v.message == null) items(mc, pose, buf, be, v, W, H);
        }
        pose.popPose();
    }

    // ---------------------------------------------------------------- list

    private static void quadsList(VertexConsumer q, Matrix4f m, ScreenView v, Theme th, long now, int level) {
        ScreenLayout lay = v.layout;
        int M = ScreenLayout.MARGIN;
        rect(q, m, M, M, lay.w - M, M + ScreenLayout.HEADER, 0.2f, th.header);
        for (int k = 0; k < v.rows.size() && k < lay.perPage; k++) {
            ScreenView.Row r = v.rows.get(k);
            int x = lay.colX(k / lay.rowsPerCol), y = lay.rowY(k % lay.rowsPerCol);
            if ((k & 1) == 1 && (th.alt >>> 24) != 0) rect(q, m, x, y, x + lay.colW, y + ScreenLayout.ROW, 0.2f, th.alt);
            if (level == 2) light(q, m, x + 2, y + 3, r.state, 5);
            else rect(q, m, x + 1, y + 1, x + lay.colW - 1, y + ScreenLayout.ROW - 1, 0.3f, 0xA0000000 | r.state.color);
            if (r.state == MachineState.RUNNING && r.duration > 0) {
                int sx = x + 21 + v.nameW + 4;
                int ex = x + lay.colW - 30;
                if (level < 2) {
                    sx = x + 12;
                    ex = x + lay.colW - 2;
                }
                if (ex - sx > 6) {
                    float fr = ScreenView.progressNow(r.progress, r.duration, r.state, v.receivedAt, now) / (float) r.duration;
                    rect(q, m, sx, y + 4, ex, y + 8, 0.3f, th.barBg);
                    rect(q, m, sx, y + 4, sx + Math.round((ex - sx) * fr), y + 8, 0.4f, 0xFF000000 | r.state.color);
                }
            }
        }
    }

    private static void textList(Font font, MultiBufferSource buf, Matrix4f m, ScreenView v, Theme th, long now) {
        ScreenLayout lay = v.layout;
        int M = ScreenLayout.MARGIN;
        int x = M + 3, y = M + 2;
        text(font, buf, m, v.header, x, y, th.text, th);
        x += font.width(v.header) + 8;
        if (lay.w > 120) {
            text(font, buf, m, v.headerRun, x, y, 0xFF000000 | MachineState.RUNNING.color, th);
            x += font.width(v.headerRun) + 8;
            if (v.problems > 0 || lay.w > 200)
                text(font, buf, m, v.headerProb, x, y, v.problems > 0 ? 0xFFFF5555 : th.dim, th);
        }
        if (!v.pageText.isEmpty()) text(font, buf, m, v.pageText, lay.w - M - 3 - font.width(v.pageText), y, th.dim, th);
        if (v.rows.isEmpty()) {
            text(font, buf, m, v.total == 0 ? "No machines to show" : "", M + 3, lay.rowY(0) + 2, th.dim, th);
            return;
        }
        for (int k = 0; k < v.rows.size() && k < lay.perPage; k++) {
            ScreenView.Row r = v.rows.get(k);
            int cx = lay.colX(k / lay.rowsPerCol), cy = lay.rowY(k % lay.rowsPerCol) + 2;
            int nameW = v.nameW;
            text(font, buf, m, r.nameFit, cx + 21, cy, th.text, th);
            if (!r.coordFit.isEmpty()) text(font, buf, m, r.coordFit, cx + 21 + font.width(r.nameFit), cy, th.dim, th);
            int sx = cx + 21 + nameW + 4;
            if (r.state == MachineState.RUNNING && r.duration > 0) {
                String t = v.timeLeft(r, now);
                text(font, buf, m, t, cx + lay.colW - 2 - font.width(t), cy, th.text, th);
            } else {
                text(font, buf, m, r.stateFit, sx, cy, 0xFF000000 | r.state.color, th);
                if (!r.reasonFit.isEmpty()) text(font, buf, m, r.reasonFit, sx + font.width(r.stateFit) + 4, cy, th.dim, th);
            }
        }
    }

    // ---------------------------------------------------------------- single machine

    /** where the single view's parts sit (shared by the quad and text passes) */
    private static int barY(ScreenView v) {
        return 33 + v.oneReason.size() * 10 + 2;
    }

    private static void quadsSingle(VertexConsumer q, Matrix4f m, ScreenView v, Theme th, int W, int H, long now, int level) {
        var s = v.one;
        if (level < 2) {
            rect(q, m, 3, 3, W - 3, 30, 0.3f, 0xA0000000 | s.state().color);
            return;
        }
        light(q, m, 5, 24, s.state(), 6);
        int by = barY(v);
        if (by + 6 <= H - 2) {
            float fr = s.duration() <= 0 ? 0 : ScreenView.progressNow(s.progress(), s.duration(), s.state(), v.receivedAt, now) / (float) s.duration();
            rect(q, m, 5, by, W - 5, by + 6, 0.3f, th.barBg);
            rect(q, m, 5, by, 5 + Math.round((W - 10) * fr), by + 6, 0.4f, 0xFF000000 | s.state().color);
        }
        // recipe arrow
        int ry = by + 20;
        if (ry + 12 <= H - 2 && hasRecipe(v)) {
            int ax = arrowX(v, W);
            float fr = s.duration() <= 0 ? 0 : ScreenView.progressNow(s.progress(), s.duration(), s.state(), v.receivedAt, now) / (float) s.duration();
            rect(q, m, ax, ry + 5, ax + 14, ry + 8, 0.3f, th.barBg);
            rect(q, m, ax, ry + 5, ax + Math.round(14 * fr), ry + 8, 0.4f, 0xFF000000 | s.state().color);
            rect(q, m, ax + 14, ry + 3, ax + 16, ry + 10, 0.4f, fr >= 1 ? 0xFF000000 | s.state().color : th.barBg);
            int inN = inCount(v, W), outN = slots(v, W) - inN;
            for (int k = 0; k < v.fluidIn.length; k++) {
                int slot = s.inputs().size() + k;
                if (slot >= inN) break;
                fluid(q, m, 5 + slot * (ICON + 1), ry, v.fluidIn[k], th);
            }
            for (int k = 0; k < v.fluidOut.length; k++) {
                int slot = s.outputs().size() + k;
                if (slot >= outN) break;
                fluid(q, m, ax + 20 + slot * (ICON + 1), ry, v.fluidOut[k], th);
            }
        }
        // uptime graph
        int gy = graphY(v, H);
        if (gy > 0) {
            int gh = H - 4 - gy;
            rect(q, m, 5, gy, W - 5, gy + gh, 0.3f, th.barBg);
            float[] u = s.stats().uptimeHistory;
            float bw = (W - 10) / (float) u.length;
            for (int k = 0; k < u.length; k++) {
                int bh = Math.round(gh * Math.max(0, Math.min(1, u[k])));
                if (bh <= 0) continue;
                int x0 = 5 + Math.round(k * bw), x1 = Math.max(x0 + 1, 5 + Math.round((k + 1) * bw) - 1);
                rect(q, m, x0, gy + gh - bh, x1, gy + gh, 0.4f, 0xFF55AAFF);
            }
        }
    }

    /** a fluid of the recipe: a square of its colour in a dark frame */
    private static void fluid(VertexConsumer q, Matrix4f m, int x, int y, int color, Theme th) {
        rect(q, m, x, y, x + ICON, y + ICON, 0.3f, th.barBg);
        rect(q, m, x + 1, y + 1, x + ICON - 1, y + ICON - 1, 0.4f, color);
        rect(q, m, x + 1, y + 1, x + ICON - 1, y + 3, 0.5f, 0x40FFFFFF);
    }

    private static boolean hasRecipe(ScreenView v) {
        var s = v.one;
        return !(s.inputs().isEmpty() && s.fluidInputs().isEmpty() && s.outputs().isEmpty() && s.fluidOutputs().isEmpty());
    }

    private static final int ICON = 12;

    private static int slots(ScreenView v, int W) {
        return Math.max(1, (W - 10 - 20) / (ICON + 1));
    }

    private static int inCount(ScreenView v, int W) {
        int n = v.one.inputs().size() + v.one.fluidInputs().size();
        return Math.min(n, Math.max(1, slots(v, W) / 2));
    }

    private static int arrowX(ScreenView v, int W) {
        return 5 + inCount(v, W) * (ICON + 1) + 2;
    }

    /** the uptime graph's top, or -1 when there is no room */
    private static int graphY(ScreenView v, int H) {
        int y = barY(v) + 20 + (hasRecipe(v) ? 16 : 0) + 12;
        return H - 4 - y >= 10 ? y : -1;
    }

    private static void textSingle(Font font, MultiBufferSource buf, Matrix4f m, ScreenView v, Theme th, int W, int H, long now) {
        var s = v.one;
        text(font, buf, m, v.oneName, 24, 4, th.text, th);
        text(font, buf, m, v.oneCoords, 24, 13, th.dim, th);
        text(font, buf, m, v.oneState, 14, 23, 0xFF000000 | s.state().color, th);
        int rx = W - 5;
        if (!v.oneParallel.isEmpty()) {
            rx -= font.width(v.oneParallel);
            text(font, buf, m, v.oneParallel, rx, 23, th.dim, th);
            rx -= 6;
        }
        if (!v.oneEu.isEmpty() && rx - font.width(v.oneEu) > 14 + font.width(v.oneState) + 6)
            text(font, buf, m, v.oneEu, rx - font.width(v.oneEu), 23, th.text, th);
        int y = 34;
        for (String line : v.oneReason) {
            if (y + 9 > H) break;
            text(font, buf, m, line, 5, y, th.dim, th);
            y += 10;
        }
        int by = barY(v);
        if (by + 16 <= H) {
            String t = v.oneTimeLeft(now);
            text(font, buf, m, t, 5, by + 8, th.text, th);
        }
        int gy = graphY(v, H);
        if (gy > 0) text(font, buf, m, v.uptime, 5, gy - 10, th.dim, th);
    }

    // ---------------------------------------------------------------- items

    private void items(Minecraft mc, PoseStack pose, MultiBufferSource buf, OverviewScreenBlockEntity be, ScreenView v, int W, int H) {
        var ir = mc.getItemRenderer();
        if (v.one != null) {
            item(ir, pose, buf, be, v.oneIcon, 4, 3, 16);
            int ry = barY(v) + 20;
            if (ry + ICON <= H - 2 && hasRecipe(v)) {
                int inN = inCount(v, W), total = slots(v, W);
                int x = 5;
                int k = 0;
                for (ItemStack s : v.one.inputs()) {
                    if (k++ >= inN) break;
                    item(ir, pose, buf, be, s, x, ry, ICON);
                    x += ICON + 1;
                }
                x = arrowX(v, W) + 20;
                int outN = total - inN;
                k = 0;
                for (ItemStack s : v.one.outputs()) {
                    if (k++ >= outN) break;
                    item(ir, pose, buf, be, s, x, ry, ICON);
                    x += ICON + 1;
                }
            }
            return;
        }
        ScreenLayout lay = v.layout;
        for (int k = 0; k < v.rows.size() && k < lay.perPage; k++) {
            ScreenView.Row r = v.rows.get(k);
            item(ir, pose, buf, be, r.icon, lay.colX(k / lay.rowsPerCol) + 9, lay.rowY(k % lay.rowsPerCol) + 1, 10);
        }
    }

    private void item(net.minecraft.client.renderer.entity.ItemRenderer ir, PoseStack pose, MultiBufferSource buf,
                      OverviewScreenBlockEntity be, ItemStack s, float x, float y, float size) {
        if (s.isEmpty()) return;
        pose.pushPose();
        pose.last().pose().translate(x + size / 2, y + size / 2, 1.5f).scale(size, -size, size * 0.12f);
        pose.last().normal().set(scratchN);
        ir.renderStatic(s, ItemDisplayContext.GUI, LIGHT, OverlayTexture.NO_OVERLAY, pose, buf, be.getLevel(), 0);
        pose.popPose();
    }

    // ---------------------------------------------------------------- primitives

    private static void light(VertexConsumer q, Matrix4f m, int x, int y, MachineState s, int size) {
        int c = 0xFF000000 | s.color;
        if (s.problem) {
            float t = (System.currentTimeMillis() % 1000) / 1000f;
            int a = (int) (150 + 105 * Math.sin(t * Math.PI * 2));
            c = (a << 24) | s.color;
        }
        rect(q, m, x + 1, y, x + size - 1, y + size, 0.5f, c);
        rect(q, m, x, y + 1, x + size, y + size - 1, 0.5f, c);
    }

    static void rect(VertexConsumer q, Matrix4f m, float x0, float y0, float x1, float y1, float z, int argb) {
        int a = argb >>> 24, r = (argb >> 16) & 255, g = (argb >> 8) & 255, b = argb & 255;
        q.vertex(m, x0, y0, z).color(r, g, b, a).uv2(LIGHT).endVertex();
        q.vertex(m, x0, y1, z).color(r, g, b, a).uv2(LIGHT).endVertex();
        q.vertex(m, x1, y1, z).color(r, g, b, a).uv2(LIGHT).endVertex();
        q.vertex(m, x1, y0, z).color(r, g, b, a).uv2(LIGHT).endVertex();
    }

    private static void text(Font font, MultiBufferSource buf, Matrix4f m, String s, float x, float y, int color, Theme th) {
        if (s == null || s.isEmpty()) return;
        font.drawInBatch(s, x, y, color, th.shadow, m, buf, Font.DisplayMode.POLYGON_OFFSET, 0, LIGHT);
    }
}
