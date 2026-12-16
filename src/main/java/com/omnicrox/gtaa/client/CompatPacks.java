package com.omnicrox.gtaa.client;

import com.omnicrox.gtaa.GTAA;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.fml.ModList;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * GTAA's own textures work without other mods. When an optional mod is installed, a built-in
 * resource pack switches the affected blocks to that mod's look:
 * <ul>
 *   <li>{@code gtaa_athena}: connected glass textures (needs Athena's model loader)</li>
 *   <li>{@code gtaa_gtnh_steam}: GT: New Horizons' textures on GregTech's steam-age casings and hulls, and Wrought Iron
 *       named Cast Iron as in GTNH (client config looks.gtnhSteamAge; GregTech is always there)</li>
 * </ul>
 *   <li>{@code gtaa_gtnh_fluids}: GT: New Horizons' fluid textures for every GregTech fluid (tools/textures/gtnh_fluids.py)</li>
 * The packs are required and pinned on top, so players never have to enable them.
 */
public final class CompatPacks {

    private CompatPacks() {}

    public static void onAddPackFinders(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.CLIENT_RESOURCES) return;
        add(event, "athena", "gtaa_athena", "GTAA connected glass (Athena)", true);
        add(event, "gtceu", "gtaa_gtnh_steam", "GTAA: GT New Horizons steam age look",
                configOn(com.omnicrox.gtaa.config.GTAAClientConfig.GTNH_STEAM_AGE));
        // always on: GregTech's fluids point at GTNH's textures from the common side (GTAAFluidTextures)
        add(event, "gtceu", "gtaa_gtnh_fluids", "GTAA: GT New Horizons fluids", true);
    }

    /** the config value, or its default if the client config is not loaded yet when the pack finders run */
    private static boolean configOn(net.minecraftforge.common.ForgeConfigSpec.BooleanValue v) {
        try {
            return v.get();
        } catch (IllegalStateException notLoaded) {
            return v.getDefault();
        }
    }

    private static void add(AddPackFindersEvent event, String modId, String folder, String title, boolean enabled) {
        if (!enabled || !ModList.get().isLoaded(modId)) return;
        Path root = ModList.get().getModFileById(GTAA.MOD_ID).getFile().findResource("resourcepacks", folder);
        if (!Files.exists(root)) {
            GTAA.LOGGER.warn("GTAA compat pack {} is missing from the jar", folder);
            return;
        }
        String id = GTAA.MOD_ID + ":" + folder;
        Pack pack = Pack.readMetaAndCreate(id, Component.literal(title), true,
                name -> new PathPackResources(name, root, true),
                PackType.CLIENT_RESOURCES, Pack.Position.TOP, PackSource.BUILT_IN);
        if (pack != null) {
            event.addRepositorySource(consumer -> consumer.accept(pack));
            GTAA.LOGGER.info("GTAA: {} installed, enabled built-in pack {}", modId, folder);
        }
    }
}
