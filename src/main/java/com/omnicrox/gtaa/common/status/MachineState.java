package com.omnicrox.gtaa.common.status;

/**
 * What a multiblock is doing, as the status screens show it. Worked out from GTCEu's RecipeLogic status and the reason
 * it is waiting, so "waiting" splits into the cases a player acts on differently (no power, output full, no inputs).
 */
public enum MachineState {
    RUNNING("Running", 0x55FF55, false),
    IDLE("Idle", 0xAAAAAA, false),
    NO_INPUT("Waiting for inputs", 0xFFAA00, false),
    OUTPUT_FULL("Output full", 0xFF5555, true),
    NO_POWER("Not enough power", 0xFF5555, true),
    LOW_VOLTAGE("Voltage too low", 0xFF5555, true),
    WAITING("Waiting", 0xFFAA00, false),
    OFF("Switched off", 0x5555FF, false),
    UNFORMED("Structure incomplete", 0xFF5555, true),
    /** a self-run machine stopped itself (IStatusSource): containment failed, ran out of fuel ... (keep last: ids are saved) */
    STOPPED("Stopped", 0xFF5555, true);

    public final String label;
    public final int color;
    /** a stop the player has to fix (alerts, the "problems only" filters) */
    public final boolean problem;

    MachineState(String label, int color, boolean problem) {
        this.label = label;
        this.color = color;
        this.problem = problem;
    }

    public static MachineState byId(int id) {
        MachineState[] v = values();
        return id >= 0 && id < v.length ? v[id] : IDLE;
    }
}
