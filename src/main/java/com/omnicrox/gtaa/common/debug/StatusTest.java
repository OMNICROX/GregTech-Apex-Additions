package com.omnicrox.gtaa.common.debug;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.common.status.MachineSettings;
import com.omnicrox.gtaa.common.status.MachineState;
import com.omnicrox.gtaa.common.status.MachineStatus;
import com.omnicrox.gtaa.common.status.MachineTracker;
import com.omnicrox.gtaa.common.status.RecipeLock;
import com.omnicrox.gtaa.common.status.Teams;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;
import java.util.UUID;

/**
 * Dev only: GTAA_STATUSTEST=1 with GTAA_FORMTEST="<id>;owner;..." machines: logs the tracker's view of the team's
 * machines, locks their recipes, copies settings from one to the others, switches one off.
 */
@Mod.EventBusSubscriber(modid = GTAA.MOD_ID)
public final class StatusTest {

    private static final boolean ON = System.getenv("GTAA_STATUSTEST") != null;
    private static final UUID OWNER = UUID.fromString("00000000-0000-0000-0000-00000000a11e");
    private static int t;

    private static void log(String f, Object... a) {
        GTAA.LOGGER.info("[statustest] " + f, a);
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent e) {
        if (!ON || e.phase != TickEvent.Phase.END) return;
        t++;
        UUID team = Teams.networkOfPlayer(OWNER);
        if (t == 300) {
            log("classify EU {}", MachineStatus.classify(Component.translatable("gtceu.recipe_logic.insufficient_in").append(": ")
                    .append(Component.translatable("recipe.capability.eu.name")), MachineState.WAITING));
            log("classify out {}", MachineStatus.classify(Component.translatable("gtceu.recipe_logic.insufficient_out"), MachineState.WAITING));
        }
        if (t >= 300 && t % 50 == 0 && t <= 650) {
            List<MachineStatus> all = MachineTracker.statuses(team);
            log("tracker: {} (team {})", MachineTracker.debug(), team);
            log("t={} team version {} machines {}", t, MachineTracker.version(team), all.size());
            for (MachineStatus s : all)
                log("  {} {} '{}' {}/{} eut={} par={} lock={} uptime={} recipes={}", s.name().getString(), s.state(), s.reason().getString(),
                        s.progress(), s.duration(), s.eut(), s.parallels(), s.locked(), s.stats().uptime, s.stats().recipesDone);
        }
        List<MetaMachine> ms = MachineTracker.machines(team);
        if (t == 420) for (MetaMachine m : ms) {
            boolean ok = RecipeLock.lockCurrent(m);
            var logic = ((IRecipeLogicMachine) m).getRecipeLogic();
            int n = 0;
            for (var it = logic.searchRecipe(); it.hasNext(); it.next()) n++;
            CompoundTag tag = new CompoundTag();
            logic.saveCustomPersistedData(tag, false);
            log("lock {}: {} -> {} search gives {} saved {}", m.getDefinition().getId(), ok, RecipeLock.get(logic), n, tag.getString("gtaa_lock"));
        }
        if (t == 440 && ms.size() > 1) {
            CompoundTag clip = MachineSettings.copy(ms.get(0));
            log("copy {}", clip);
            for (int i = 1; i < ms.size(); i++) log("paste -> {}: {}", ms.get(i).getPos(), MachineSettings.paste(clip, ms.get(i)));
        }
        if (t == 460 && !ms.isEmpty()) {
            ((IRecipeLogicMachine) ms.get(0)).getRecipeLogic().setWorkingEnabled(false);
            RecipeLock.unlock(ms.get(0));
            log("switched off + unlocked {}", ms.get(0).getPos());
        }
    }
}
