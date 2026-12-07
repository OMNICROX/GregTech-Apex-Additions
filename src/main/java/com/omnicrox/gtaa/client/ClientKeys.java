package com.omnicrox.gtaa.client;

import net.minecraft.client.gui.screens.Screen;

/** Client-only key state, kept apart so common classes never load a client class on a server. */
public final class ClientKeys {

    private ClientKeys() {}

    public static boolean shiftDown() {
        return Screen.hasShiftDown();
    }
}
