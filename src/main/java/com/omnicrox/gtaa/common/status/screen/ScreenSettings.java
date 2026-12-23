package com.omnicrox.gtaa.common.status.screen;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;

import org.jetbrains.annotations.Nullable;

/** What an Overview Screen shows and how; kept on the screen's origin block and synced to clients. */
public final class ScreenSettings {

    public static final String[] MODES = { "Automatic", "Team list", "Single machine" };
    public static final String[] FILTERS = { "All machines", "Problems only", "Running only", "One machine type",
            "Within range", "This dimension" };
    public static final String[] SORTS = { "Problems first", "Name", "Distance", "Machine type" };
    public static final String[] SCALES = { "Small", "Normal", "Large" };
    public static final String[] THEMES = { "Dark", "GTNH grey", "Transparent" };
    public static final int[] RANGES = { 16, 32, 64, 128, 256 };

    public static final int MODE_AUTO = 0, MODE_LIST = 1, MODE_SINGLE = 2;
    public static final int F_ALL = 0, F_PROBLEMS = 1, F_RUNNING = 2, F_TYPE = 3, F_RANGE = 4, F_DIMENSION = 5;
    public static final int S_PROBLEMS = 0, S_NAME = 1, S_DISTANCE = 2, S_TYPE = 3;

    public int mode = MODE_AUTO;
    public int filter = F_ALL;
    public String filterType = "";
    public int range = 64;
    public int sort = S_PROBLEMS;
    public boolean coords;
    public int scale = 1;
    public int theme;
    public boolean redstone = true;
    /** a click on a machine: false = opens its page in the control screen, true = only points to it */
    public boolean clickPoints;
    @Nullable
    public ResourceLocation boundDim;
    @Nullable
    public BlockPos boundPos;

    public CompoundTag save() {
        CompoundTag t = new CompoundTag();
        t.putByte("mode", (byte) mode);
        t.putByte("filter", (byte) filter);
        if (!filterType.isEmpty()) t.putString("type", filterType);
        t.putShort("range", (short) range);
        t.putByte("sort", (byte) sort);
        t.putBoolean("coords", coords);
        t.putByte("scale", (byte) scale);
        t.putByte("theme", (byte) theme);
        t.putBoolean("redstone", redstone);
        t.putBoolean("points", clickPoints);
        if (boundDim != null && boundPos != null) {
            t.putString("bdim", boundDim.toString());
            t.putLong("bpos", boundPos.asLong());
        }
        return t;
    }

    public static ScreenSettings load(CompoundTag t) {
        ScreenSettings s = new ScreenSettings();
        if (t.isEmpty()) return s;
        s.mode = clamp(t.getByte("mode"), 2);
        s.filter = clamp(t.getByte("filter"), FILTERS.length - 1);
        s.filterType = t.getString("type");
        s.range = t.contains("range") ? Math.max(1, t.getShort("range")) : 64;
        s.sort = clamp(t.getByte("sort"), SORTS.length - 1);
        s.coords = t.getBoolean("coords");
        s.scale = t.contains("scale") ? clamp(t.getByte("scale"), 2) : 1;
        s.theme = clamp(t.getByte("theme"), THEMES.length - 1);
        s.redstone = !t.contains("redstone") || t.getBoolean("redstone");
        s.clickPoints = t.getBoolean("points");
        if (t.contains("bdim")) {
            s.boundDim = ResourceLocation.tryParse(t.getString("bdim"));
            s.boundPos = BlockPos.of(t.getLong("bpos"));
        }
        return s;
    }

    public ScreenSettings copy() {
        return load(save());
    }

    private static int clamp(int v, int max) {
        return Math.max(0, Math.min(max, v));
    }

    /** canvas pixels per block (font pixels are canvas pixels): small text = more pixels per block */
    public int pixelsPerBlock() {
        return scale == 0 ? 96 : scale == 2 ? 48 : 64;
    }
}
