package com.omnicrox.gtaa.common.status.screen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Joins neighbouring Overview Screens (same facing, same plane) into rectangles, like CC: Tweaked monitors: the
 * connected screens are cut into rectangles from the bottom-left (as seen from the front), each as wide as it can be
 * (up to maxWidth) and then as tall (up to maxHeight). Runs only when a screen is placed or removed. The settings and
 * owner of a group stay with it when its origin moves (the old origin's are copied over).
 */
final class ScreenGroups {

    private ScreenGroups() {}

    /** a component bigger than this is not joined further (cells past it keep their old groups) */
    private static final int MAX_CELLS = 4096;

    static boolean same(BlockState a, BlockState b) {
        return a.getBlock() instanceof OverviewScreenBlock && b.getBlock() instanceof OverviewScreenBlock
                && a.getValue(OverviewScreenBlock.FACING) == b.getValue(OverviewScreenBlock.FACING)
                && a.getValue(OverviewScreenBlock.ORIENTATION) == b.getValue(OverviewScreenBlock.ORIENTATION);
    }

    /**
     * @param frameState the state of the changed block (for a removal: its old state)
     * @param removedSnapshot settings + owner of a removed origin
     */
    static void rebuild(Level level, BlockPos changed, BlockState frameState, @Nullable CompoundTag removedSnapshot) {
        if (!(frameState.getBlock() instanceof OverviewScreenBlock)) return;
        ScreenFrame f = ScreenFrame.of(frameState);
        Direction[] plane = { f.right(), f.right().getOpposite(), f.up(), f.up().getOpposite() };
        List<BlockPos> seeds = new ArrayList<>();
        if (same(level.getBlockState(changed), frameState)) seeds.add(changed);
        else for (Direction d : plane) if (same(level.getBlockState(changed.relative(d)), frameState)) seeds.add(changed.relative(d));
        Set<BlockPos> seen = new HashSet<>();
        for (BlockPos seed : seeds) {
            if (seen.contains(seed)) continue;
            // the connected screens of the same frame
            List<BlockPos> comp = new ArrayList<>();
            ArrayDeque<BlockPos> q = new ArrayDeque<>();
            q.add(seed);
            seen.add(seed);
            while (!q.isEmpty() && comp.size() < MAX_CELLS) {
                BlockPos p = q.poll();
                comp.add(p);
                for (Direction d : plane) {
                    BlockPos n = p.relative(d);
                    if (!seen.contains(n) && level.isLoaded(n) && same(level.getBlockState(n), frameState)) {
                        seen.add(n);
                        q.add(n);
                    }
                }
            }
            partition(level, f, seed, comp, changed, removedSnapshot);
        }
    }

    private static long key(int a, int b) {
        return ((long) a << 32) | (b & 0xFFFFFFFFL);
    }

    private static void partition(Level level, ScreenFrame f, BlockPos base, List<BlockPos> comp, BlockPos removedAt,
                                  @Nullable CompoundTag removedSnapshot) {
        int maxW = Math.max(1, OverviewScreenBlock.maxW()), maxH = Math.max(1, OverviewScreenBlock.maxH());
        Map<Long, OverviewScreenBlockEntity> cells = new HashMap<>();
        Map<BlockPos, CompoundTag> oldOrigins = new HashMap<>();
        Map<Long, BlockPos> oldOriginOf = new HashMap<>();
        for (BlockPos p : comp) {
            if (!(level.getBlockEntity(p) instanceof OverviewScreenBlockEntity be)) continue;
            long k = key(f.a(base, p), f.b(base, p));
            cells.put(k, be);
            oldOriginOf.put(k, be.originPos());
            if (be.isOrigin()) {
                CompoundTag t = new CompoundTag();
                be.snapshot(t);
                oldOrigins.put(p, t);
            }
        }
        if (removedSnapshot != null) oldOrigins.put(removedAt, removedSnapshot);
        List<Long> order = new ArrayList<>(cells.keySet());
        order.sort(Comparator.<Long>comparingInt(k -> (int) (long) k).thenComparingInt(k -> (int) (k >> 32)));
        Set<Long> taken = new HashSet<>();
        for (long k0 : order) {
            if (taken.contains(k0)) continue;
            int a0 = (int) (k0 >> 32), b0 = (int) k0;
            int w = 1;
            while (w < maxW && cells.containsKey(key(a0 + w, b0)) && !taken.contains(key(a0 + w, b0))) w++;
            int h = 1;
            grow:
            while (h < maxH) {
                for (int i = 0; i < w; i++) {
                    long k = key(a0 + i, b0 + h);
                    if (!cells.containsKey(k) || taken.contains(k)) break grow;
                }
                h++;
            }
            OverviewScreenBlockEntity origin = cells.get(k0);
            BlockPos originPos = origin.getBlockPos();
            // settings: the new origin's own if it was one, else those of an old origin of a member
            CompoundTag src = oldOrigins.get(originPos);
            if (src == null)
                for (int j = 0; j < h && src == null; j++)
                    for (int i = 0; i < w && src == null; i++) src = oldOrigins.get(oldOriginOf.get(key(a0 + i, b0 + j)));
            boolean originChanged = false;
            for (int j = 0; j < h; j++)
                for (int i = 0; i < w; i++) {
                    long k = key(a0 + i, b0 + j);
                    taken.add(k);
                    OverviewScreenBlockEntity be = cells.get(k);
                    boolean wasOrigin = be.isOrigin();
                    if (be.setGroup(i, j, w, h)) {
                        if (be == origin) originChanged = true;
                        if (be == origin && !wasOrigin && src != null) be.restore(src);
                        be.sync();
                    }
                }
            if (originChanged || src == null) {
                origin.forceRefresh();
                origin.sync();
            }
        }
    }
}
