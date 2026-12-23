package com.omnicrox.gtaa.client.status.screen;

import com.omnicrox.gtaa.common.status.MachineState;
import com.omnicrox.gtaa.common.status.MachineStatus;
import com.omnicrox.gtaa.common.status.screen.OverviewScreenBlockEntity;
import com.omnicrox.gtaa.common.status.screen.ScreenLayout;
import com.omnicrox.gtaa.common.status.screen.ScreenSettings;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.ArrayList;
import java.util.List;

/**
 * The client's copy of what an Overview Screen shows, parsed once per packet. Everything that only changes with the
 * data, the group size or the settings (fitted strings, wrapped lines, icons) is worked out here and kept until one of
 * those changes, so a frame only reads fields. Running rows advance their progress on the client between packets.
 */
@OnlyIn(Dist.CLIENT)
public final class ScreenView {

    public static final class Row {
        BlockPos pos;
        String dim;
        ItemStack icon;
        String name;
        MachineState state;
        String reason;
        int progress, duration;
        // fitted for the current layout
        String nameFit = "", coordFit = "", stateFit = "", reasonFit = "";
        String timeText = "";
        int lastSecs = Integer.MIN_VALUE;
    }

    int total, running, problems, page, pages = 1;
    final List<Row> rows = new ArrayList<>();
    MachineStatus one;
    ItemStack oneIcon = ItemStack.EMPTY;
    String message;
    long receivedAt;
    /** a key of what the fitted strings were made for; -1 = make them again */
    int layoutKey = -1;
    ScreenLayout layout;
    // single machine, fitted
    String oneName = "", oneCoords = "", oneState = "", oneParallel = "", oneEu = "", uptime = "";
    List<String> oneReason = List.of();
    List<String> messageLines = List.of();
    String header = "", headerRun = "", headerProb = "", pageText = "";
    int lastOneSecs = Integer.MIN_VALUE;
    /** list rows: width of the name column; single view: fluid colours of the recipe */
    int nameW;
    int[] fluidIn = new int[0], fluidOut = new int[0];
    String oneTime = "";

    public static void receive(BlockPos pos, CompoundTag data) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || data == null) return;
        if (mc.level.getBlockEntity(pos) instanceof OverviewScreenBlockEntity be) be.clientView = parse(data, mc.level.getGameTime());
    }

    public static void invalidate(Object view) {
        if (view instanceof ScreenView v) v.layoutKey = -1;
    }

    static ScreenView parse(CompoundTag d, long now) {
        ScreenView v = new ScreenView();
        v.receivedAt = now;
        if (d.contains("msg")) v.message = d.getString("msg");
        if (d.contains("one")) {
            v.one = MachineStatus.load(d.getCompound("one"));
            v.oneIcon = icon(v.one.itemId());
        }
        v.total = d.getInt("total");
        v.running = d.getInt("run");
        v.problems = d.getInt("prob");
        v.page = d.getByte("page");
        v.pages = Math.max(1, d.getByte("pages"));
        ListTag rows = d.getList("rows", Tag.TAG_COMPOUND);
        for (int i = 0; i < rows.size(); i++) {
            CompoundTag t = rows.getCompound(i);
            Row r = new Row();
            r.pos = BlockPos.of(t.getLong("p"));
            r.dim = t.contains("d") ? new ResourceLocation(t.getString("d")).getPath() : null;
            r.icon = icon(t.getString("i"));
            r.name = text(t.getString("n"));
            r.state = MachineState.byId(t.getByte("s"));
            r.reason = t.contains("r") ? text(t.getString("r")) : "";
            r.progress = t.getInt("pr");
            r.duration = t.getInt("du");
            v.rows.add(r);
        }
        return v;
    }

    private static ItemStack icon(String id) {
        var rl = ResourceLocation.tryParse(id);
        return rl == null ? ItemStack.EMPTY : new ItemStack(BuiltInRegistries.ITEM.get(rl));
    }

    private static String text(String json) {
        try {
            Component c = Component.Serializer.fromJson(json);
            return c == null ? "" : c.getString();
        } catch (Exception e) {
            return "";
        }
    }

    // ---------------------------------------------------------------- fitting

    static String fit(Font font, String s, int w) {
        if (w <= 0 || s.isEmpty()) return "";
        if (font.width(s) <= w) return s;
        int ew = font.width("…");
        if (w <= ew) return "";
        return font.plainSubstrByWidth(s, w - ew) + "…";
    }

    /** makes the fitted strings again if the group size or settings changed since last time */
    void prepare(OverviewScreenBlockEntity be, Font font) {
        ScreenSettings s = be.settings;
        int key = be.groupWidth() * 31 * 31 * 31 + be.groupHeight() * 31 * 31 + s.scale * 31 + (s.coords ? 1 : 0) + 7;
        if (key == layoutKey) return;
        layoutKey = key;
        layout = ScreenLayout.of(be.groupWidth(), be.groupHeight(), s);
        int W = layout.w, H = layout.h;
        if (one != null) {
            float z = zoom(W, H);
            W = Math.round(W / z);
            H = Math.round(H / z);
        }
        if (message != null) {
            messageLines = new ArrayList<>();
            for (var line : font.getSplitter().splitLines(FormattedText.of(message), W - 12, net.minecraft.network.chat.Style.EMPTY))
                ((List<String>) messageLines).add(line.getString());
        }
        if (one != null) {
            oneName = fit(font, one.name().getString(), W - 30);
            oneCoords = fit(font, one.pos().toShortString() + (one.dimension().equals(currentDim()) ? "" : "  " + one.dimension().getPath()), W - 30);
            oneState = one.state().label;
            oneParallel = one.parallels() > 1 ? "x" + StatusNum.num(one.parallels()) : "";
            oneEu = one.eut() == 0 ? "" : (one.eut() < 0 ? "+" : "") + StatusNum.num(Math.abs(one.eut())) + " EU/t " + StatusNum.tier(Math.abs(one.eut()));
            List<String> rl = new ArrayList<>();
            if (one.state() != MachineState.RUNNING) {
                String reason = one.reason().getString();
                if (!reason.isEmpty() && !reason.equals(one.state().label))
                    for (var line : font.getSplitter().splitLines(FormattedText.of(reason), W - 12, net.minecraft.network.chat.Style.EMPTY)) {
                        if (rl.size() == 3) break;
                        rl.add(line.getString());
                    }
            }
            oneReason = rl;
            fluidIn = colours(one.fluidInputs());
            fluidOut = colours(one.fluidOutputs());
            uptime = "Uptime " + Math.round(one.stats().uptime * 100) + "%  ·  " + StatusNum.num(one.stats().itemsPerMinute) + " items/min";
            uptime = fit(font, uptime, W - 12);
            lastOneSecs = Integer.MIN_VALUE;
        }
        header = total + (total == 1 ? " machine" : " machines");
        headerRun = running + " running";
        headerProb = problems + (problems == 1 ? " problem" : " problems");
        pageText = pages > 1 ? (page + 1) + "/" + pages + " ◀▶" : "";
        // a narrow screen: shorter words, so the header never runs over the edge
        int room = layout.w - 2 * ScreenLayout.MARGIN - 6 - (pageText.isEmpty() ? 0 : font.width(pageText) + 8);
        if (layout.w > 120 && headerWidth(font) > room) header = Integer.toString(total);
        if (layout.w > 120 && headerWidth(font) > room) headerRun = Integer.toString(running);
        if (layout.w > 120 && headerWidth(font) > room) headerProb = Integer.toString(problems);
        int colW = layout.colW;
        int nameW = Math.max(20, (int) ((colW - 21) * (s.coords ? 0.55 : 0.45)));
        this.nameW = nameW;
        int stateW = colW - 21 - nameW - 6;
        for (Row r : rows) {
            String coords = s.coords ? " " + r.pos.getX() + "," + r.pos.getY() + "," + r.pos.getZ() + (r.dim != null ? " " + r.dim : "") : "";
            int cw = Math.min(font.width(coords), nameW / 2);
            r.coordFit = fit(font, coords, cw);
            r.nameFit = fit(font, r.name, nameW - font.width(r.coordFit));
            r.stateFit = fit(font, r.state.label, stateW);
            int rest = stateW - font.width(r.stateFit) - 4;
            r.reasonFit = r.reason.isEmpty() || r.reason.equals(r.state.label) ? "" : fit(font, r.reason, rest);
            r.lastSecs = Integer.MIN_VALUE;
        }
    }

    private int headerWidth(net.minecraft.client.gui.Font font) {
        return font.width(header) + 8 + font.width(headerRun) + (problems > 0 || layout.w > 200 ? 8 + font.width(headerProb) : 0);
    }

    private static int[] colours(List<net.minecraftforge.fluids.FluidStack> fl) {
        int[] c = new int[fl.size()];
        for (int i = 0; i < c.length; i++) {
            try {
                c[i] = 0xFF000000 | net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions.of(fl.get(i).getFluid())
                        .getTintColor(fl.get(i));
                if ((c[i] & 0xFFFFFF) == 0xFFFFFF) c[i] = 0xFF3F76E4;
            } catch (Throwable t) {
                c[i] = 0xFF3F76E4;
            }
        }
        return c;
    }

    /** the single-machine view is laid out for about 180 x 130 canvas pixels and scaled up to fill bigger screens */
    static float zoom(int W, int H) {
        return Math.max(1f, Math.min(W / 180f, H / 130f));
    }

    private static ResourceLocation currentDim() {
        var l = Minecraft.getInstance().level;
        return l == null ? new ResourceLocation("overworld") : l.dimension().location();
    }

    /** progress now, counting the ticks since the packet for running machines */
    static int progressNow(int progress, int duration, MachineState s, long receivedAt, long now) {
        if (s != MachineState.RUNNING || duration <= 0) return progress;
        return (int) Math.min(duration, progress + Math.max(0, now - receivedAt));
    }

    /** "12s" left; the string is only rebuilt when the second changes */
    String timeLeft(Row r, long now) {
        int p = progressNow(r.progress, r.duration, r.state, receivedAt, now);
        int secs = (r.duration - p + 19) / 20;
        if (secs != r.lastSecs) {
            r.lastSecs = secs;
            r.timeText = StatusNum.time(r.duration - p);
        }
        return r.timeText;
    }

    String oneTimeLeft(long now) {
        int p = progressNow(one.progress(), one.duration(), one.state(), receivedAt, now);
        int secs = (one.duration() - p + 19) / 20;
        if (secs != lastOneSecs) {
            lastOneSecs = secs;
            int pct = one.duration() <= 0 ? 0 : Math.round(100f * p / one.duration());
            oneTime = one.state() == MachineState.RUNNING ? pct + "%  ·  " + StatusNum.time(one.duration() - p) + " left" : pct + "%";
        }
        return oneTime;
    }

    /** number helpers without GuiGraphics (StatusDraw's, kept here so a frame never formats twice) */
    static final class StatusNum {
        static String num(double v) {
            return com.omnicrox.gtaa.client.status.StatusDraw.num(v);
        }

        static String time(int ticks) {
            return com.omnicrox.gtaa.client.status.StatusDraw.time(ticks);
        }

        static String tier(long eut) {
            int t = com.gregtechceu.gtceu.utils.GTUtil.getTierByVoltage(eut);
            return com.gregtechceu.gtceu.api.GTValues.VNF[Math.min(t, com.gregtechceu.gtceu.api.GTValues.VNF.length - 1)];
        }
    }
}
