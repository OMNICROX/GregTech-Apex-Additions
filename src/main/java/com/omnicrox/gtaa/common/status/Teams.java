package com.omnicrox.gtaa.common.status;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.common.machine.owner.MachineOwner;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/** Which team a machine or a player belongs to (GregTech's machine owner: the FTB team, else the player). */
public final class Teams {

    private Teams() {}

    /** the team a machine belongs to: its owner's team (or the owner), null if nobody placed it */
    @Nullable
    public static UUID networkOf(MetaMachine machine) {
        UUID player = machine.getOwnerUUID();
        if (player == null) return null;
        return networkOfPlayer(player);
    }

    @Nullable
    public static UUID networkOfPlayer(UUID player) {
        if (player == null) return null;
        try {
            MachineOwner owner = MachineOwner.getOwner(player);
            UUID team = owner == null ? null : owner.getUUID();
            // FTB Teams answers the nil UUID for a player it doesn't know: never pool those players together
            if (team != null && !team.equals(net.minecraft.Util.NIL_UUID)) return team;
        } catch (Throwable ignored) {}
        return player;
    }
}
