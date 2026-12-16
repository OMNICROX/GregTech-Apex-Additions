package com.omnicrox.gtaa.common.gui.gtnh;

import com.lowdragmc.lowdraglib.gui.widget.Widget;

import java.util.Map;

/** keyboard shortcuts for a GTNH screen's buttons (only with no popup open, client config screenShortcuts) */
public class GtnhKeys extends Widget {

    private final Map<Integer, GtnhButton> keys;

    public GtnhKeys(Map<Integer, GtnhButton> keys) {
        super(0, 0, 0, 0);
        this.keys = keys;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (GtnhPopup.top() != null) return false;
        try {
            if (!com.omnicrox.gtaa.config.GTAAClientConfig.SCREEN_SHORTCUTS.get()) return false;
        } catch (Throwable ignored) {}
        if (modifiers != 0 && modifiers != 1) return false; // plain or shift only
        GtnhButton b = keys.get(keyCode);
        return b != null && b.press();
    }
}
