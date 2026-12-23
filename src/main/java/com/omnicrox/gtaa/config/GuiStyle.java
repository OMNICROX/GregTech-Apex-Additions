package com.omnicrox.gtaa.config;

/** The look of GTAA's machine screens, the Multiblock Configurator and the Machine Overview (client config guiStyle). */
public enum GuiStyle {

    VANILLA_PLUS("Vanilla Plus"),
    GREGTECH_STEEL("GregTech Steel"),
    APEX_NIGHT("Apex Night"),
    PHOSPHOR("Phosphor Terminal"),
    BLUEPRINT("Blueprint");

    public final String title;

    GuiStyle(String title) {
        this.title = title;
    }
}
