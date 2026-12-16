package com.omnicrox.gtaa.common.status.screen;

/**
 * Where things sit on an Overview Screen, in canvas pixels (pixelsPerBlock per block). Server and client use the same
 * numbers: the server pages the list by {@link #perPage} and turns a click on the face into a row.
 */
public final class ScreenLayout {

    public static final int MARGIN = 3, HEADER = 12, ROW = 12, MIN_COL = 150, GAP = 6;
    /** hit results that are not rows */
    public static final int HIT_NONE = -1, HIT_NEXT_PAGE = -2, HIT_PREV_PAGE = -3;

    public final int w, h, ppb, cols, colW, rowsPerCol, perPage;

    private ScreenLayout(int w, int h, int ppb) {
        this.w = w;
        this.h = h;
        this.ppb = ppb;
        int inner = w - 2 * MARGIN;
        this.cols = Math.max(1, (inner + GAP) / (MIN_COL + GAP));
        this.colW = (inner - (cols - 1) * GAP) / cols;
        this.rowsPerCol = Math.max(1, (h - 2 * MARGIN - HEADER - 2) / ROW);
        this.perPage = cols * rowsPerCol;
    }

    public static ScreenLayout of(int widthBlocks, int heightBlocks, ScreenSettings s) {
        int ppb = s.pixelsPerBlock();
        return new ScreenLayout(Math.max(1, widthBlocks) * ppb, Math.max(1, heightBlocks) * ppb, ppb);
    }

    public int rowY(int row) {
        return MARGIN + HEADER + 2 + row * ROW;
    }

    public int colX(int col) {
        return MARGIN + col * (colW + GAP);
    }

    /**
     * What a point of the canvas (pixels from the top left) is in team-list mode: a row index on this page, or one of
     * the HIT_ values. The right half of the header turns the page forward, the left half back.
     */
    public int hit(double px, double py) {
        if (px < 0 || py < 0 || px > w || py > h) return HIT_NONE;
        if (py < MARGIN + HEADER + 1) return px >= w / 2.0 ? HIT_NEXT_PAGE : HIT_PREV_PAGE;
        int row = (int) Math.floor((py - rowY(0)) / ROW);
        if (row < 0 || row >= rowsPerCol) return HIT_NONE;
        int col = (int) Math.floor((px - MARGIN) / (colW + GAP));
        if (col < 0 || col >= cols || px - colX(col) > colW) return HIT_NONE;
        return col * rowsPerCol + row;
    }
}
