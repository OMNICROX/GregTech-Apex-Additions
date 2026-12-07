package com.omnicrox.gtaa.client;

import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.common.network.GTAANetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

/**
 * GTAA_UITEST=1 on the dev client: opens the Multiblock Configurator screen with sample data on the title screen,
 * screenshots every tab into screenshots/configurator_*.png, then quits.
 */
@Mod.EventBusSubscriber(modid = GTAA.MOD_ID, value = Dist.CLIENT)
public final class ConfiguratorUiTest {

    private ConfiguratorUiTest() {}

    private static int t = -1;
    private static StructureUpgraderScreen screen;

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END || System.getenv("GTAA_UITEST") == null) return;
        Minecraft mc = Minecraft.getInstance();
        if (t < 0) {
            if (mc.screen instanceof net.minecraft.client.gui.screens.TitleScreen) t = 0;
            return;
        }
        t++;
        if (t == 40) {
            screen = new StructureUpgraderScreen(sample());
            mc.setScreen(screen);
        }
        int shots = 5;   // tabs beyond the screen's own count are skipped
        for (int i = 0; i < shots; i++) {
            if (t == 60 + i * 30) screen.selectTab(i);
            if (t == 75 + i * 30 && i < screen.tabCount())
                Screenshot.grab(mc.gameDirectory, "configurator_" + i + ".png", mc.getMainRenderTarget(), m -> GTAA.LOGGER.info("[uitest] {}", m.getString()));
        }
        // then the guide page of the tallest structure, at its top tier (the camera has to fit it)
        int g0 = 60 + shots * 30 + 20;
        if (t == g0) {
            var def = (com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition) com.gregtechceu.gtceu.api.registry.GTRegistries.MACHINES
                    .get(GTAA.id("hero_fabricator"));
            var p = com.omnicrox.gtaa.client.preview.MultiblockPreview.of(def);
            p.page = Math.max(0, p.pages() - 1);
            p.markDirty();
            com.omnicrox.gtaa.client.guide.ApexGuide.openPage("multiblocks/hero_fabricator.md");
        }
        if (t == g0 + 400)
            Screenshot.grab(mc.gameDirectory, "configurator_guide.png", mc.getMainRenderTarget(), m -> GTAA.LOGGER.info("[uitest] {}", m.getString()));
        if (t == g0 + 440) mc.stop();
    }

    private static GTAANetwork.UpgraderScreenPacket sample() {
        String b = "/gtapexadditions upgrade 0 64 0";
        var status = new GTAANetwork.Row("Status", "", "", List.of(), List.of(
                "38 recipes in this machine; your energy hatches give up to EV.",
                "21 of them need more power than that."), 2,
                "To unlock locked recipes: Energy hatches.").kind("status");
        var all = new GTAANetwork.Row("Everything", "best you can afford", "", List.of(new GTAANetwork.Choice("Upgrade all to max",
                b + " max", "Every tiered block family goes to the highest tier you carry enough of, then every hatch.", true, "", "★")),
                List.of(), 1, "").kind("all");
        var stage = new GTAANetwork.Row("Growth stage", "2/5 Workshop", "", List.of(
                new GTAANetwork.Choice("Build Tier 3: Armory", b + " stage 3", "Stage 3 adds tier 3 suits, 4 parallels.", true, "", "★"),
                new GTAANetwork.Choice("Build Tier 4: Hall of Heroes", b + " stage 4", "Stage 4 adds tier 4 suits, 8 parallels.", true, "", ""),
                new GTAANetwork.Choice("Build Tier 5: Ascension Forge", b + " stage 5", "Stage 5 adds tier 5 suits, 16 parallels.", true, "", "")),
                List.of("1. Tier 1: Steel Booth: tier 1 suits, 1 parallel", "2. Tier 2: Workshop: tier 2 suits, 2 parallels",
                        "3. Tier 3: Armory: tier 3 suits, 4 parallels", "4. Tier 4: Hall of Heroes: tier 4 suits, 8 parallels",
                        "5. Tier 5: Ascension Forge: tier 5 suits, 16 parallels"), 1,
                "Each stage raises what it can do.").kind("stage");
        var coils = new GTAANetwork.Row("Heating Coils ×224", "Cupronickel Coil Block", "gtceu:cupronickel_coil_block", List.of(
                new GTAANetwork.Choice("Kanthal Coil Block", b + " family coil 2", "+1 heat tier: 12 more recipes", true, "gtceu:kanthal_coil_block", "+12").counts(320, 224),
                new GTAANetwork.Choice("Nichrome Coil Block", b + " family coil 3", "+2 heat tiers", false, "gtceu:nichrome_coil_block", "★").counts(96, 224),
                new GTAANetwork.Choice("RTM Alloy Coil Block", b + " family coil 4", "", false, "gtceu:rtm_alloy_coil_block", "").counts(0, 224),
                new GTAANetwork.Choice("HSS-G Coil Block", b + " family coil 5", "", false, "gtceu:hssg_coil_block", "").counts(0, 224)),
                List.of("Coils set the heat: hotter coils unlock hotter recipes and overclock better."), 2,
                "12 recipes need a hotter coil.").kind("family");
        var glass = new GTAANetwork.Row("Glass ×396", "Tempered Glass", "gtceu:tempered_glass", List.of(
                new GTAANetwork.Choice("Laminated Glass", b + " family glass 2", "Raises the energy hatch cap to IV.", true, "gtceu:laminated_glass", "").counts(512, 396),
                new GTAANetwork.Choice("Fusion Glass", b + " family glass 3", "", false, "gtceu:fusion_glass", "").counts(40, 396)),
                List.of("Glass caps the energy hatch tier."), 1, "Optional: lets you use better energy hatches.").kind("family");
        var hatch = new GTAANetwork.Row("Hatch", "EV Energy Hatch", "gtceu:ev_energy_input_hatch", List.of(
                new GTAANetwork.Choice("IV Energy Hatch", b + " hatch 1 64 0", "Unlocks 21 recipes.", true, "gtceu:iv_energy_input_hatch", "+21")),
                List.of("Powers the machine."), 2, "21 recipes need IV").kind("hatch");
        var bus = new GTAANetwork.Row("Hatch", "LV Input Bus", "gtceu:lv_input_bus", List.of(
                new GTAANetwork.Choice("MV Input Bus", b + " hatch 2 64 0", "More slots.", true, "gtceu:mv_input_bus", "")),
                List.of("Holds the inputs."), 1, "More slots").kind("hatch");
        var allh = new GTAANetwork.Row("All hatches", "2 upgradable", "", List.of(new GTAANetwork.Choice("Upgrade all 2", b + " hatches",
                "Replace every hatch with the best one you carry.", true, "", "")), List.of(), 1, "").kind("allhatches");
        return new GTAANetwork.UpgraderScreenPacket("Hero Fabricator", "gtapexadditions:hero_fabricator", "Inventory + ME network",
                List.of(status, stage, all, coils, glass, hatch, bus, allh), b);
    }
}
