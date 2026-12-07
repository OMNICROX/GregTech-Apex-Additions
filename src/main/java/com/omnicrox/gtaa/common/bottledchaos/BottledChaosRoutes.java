package com.omnicrox.gtaa.common.bottledchaos;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.omnicrox.gtaa.GTAA;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.registries.ForgeRegistries;
import com.omnicrox.gtaa.common.data.GTAARecipeTypes;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import static com.omnicrox.gtaa.common.bottledchaos.RouteCatalog.list;
import static com.omnicrox.gtaa.common.bottledchaos.RouteCatalog.step;

/**
 * The chains this pack offers, written against its own recipes (the original's pools are GT New Horizons recipes:
 * {@code BottledChaos*Recipes}, Twist Space Technology, GPL-3.0; Nxer and contributors). Tag, capacity cost and rated
 * voltage of each chain are the original's.
 */
@Mod.EventBusSubscriber(modid = GTAA.MOD_ID)
public final class BottledChaosRoutes {

    private static boolean registered;

    private BottledChaosRoutes() {}

    private static Item dust(Material m) { return item(TagPrefix.dust, m); }

    private static Item item(TagPrefix prefix, Material m) {
        Item i = ChemicalHelper.get(prefix, m).getItem();
        return i == Items.AIR ? null : i;
    }

    /** an item by id, null when that mod or item is not here */
    private static Item I(String id) {
        Item i = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
        return i == null || i == Items.AIR ? null : i;
    }

    /** a fluid by id, null when it is not here */
    private static Fluid F(String id) {
        Fluid f = ForgeRegistries.FLUIDS.getValue(new ResourceLocation(id));
        return f == null || f == Fluids.EMPTY ? null : f;
    }

    private static Fluid fluid(Material m) {
        try { return m.getFluid(); } catch (Throwable t) { return null; }
    }

    /** the client's JEI pages resolve the same chains against the recipes it received */
    public static void ensureRegistered() { register(); }

    private static synchronized void register() {
        if (registered) return;
        registered = true;
        BottledChaosMoreRoutes.register();
        BottledChaosPortedRoutes.register();
        // Titanium (original: BottledChaosTitaniumRecipes, final stage): chlorinate rutile, reduce the chloride with
        // magnesium in a blast furnace, cool the hot ingot.
        RouteCatalog.registerChain("titanium", 1, GTValues.V[GTValues.IV], dust(GTMaterials.Rutile),
                list(item(TagPrefix.ingot, GTMaterials.Titanium)),
                step(GTRecipeTypes.LARGE_CHEMICAL_RECIPES, dust(GTMaterials.Rutile), fluid(GTMaterials.TitaniumTetrachloride), -1),
                step(GTRecipeTypes.BLAST_RECIPES, fluid(GTMaterials.TitaniumTetrachloride), item(TagPrefix.ingotHot, GTMaterials.Titanium), -1),
                step(GTRecipeTypes.VACUUM_RECIPES, item(TagPrefix.ingotHot, GTMaterials.Titanium), item(TagPrefix.ingot, GTMaterials.Titanium), -1));
        // Tungsten (original cost 1, LuV): leach scheelite in hydrochloric acid, split the tungstic acid.
        RouteCatalog.registerChain("tungsten", 1, GTValues.V[GTValues.LuV], dust(GTMaterials.Scheelite),
                list(dust(GTMaterials.Tungsten)),
                step(GTRecipeTypes.CHEMICAL_BATH_RECIPES, dust(GTMaterials.Scheelite), dust(GTMaterials.TungsticAcid), -1),
                step(GTRecipeTypes.ELECTROLYZER_RECIPES, dust(GTMaterials.TungsticAcid), dust(GTMaterials.Tungsten), -1));
        // Indium (1, LuV): dissolve purified sphalerite and galena, reduce the concentrate with aluminium.
        Item sphalerite = item(TagPrefix.crushedPurified, GTMaterials.Sphalerite);
        RouteCatalog.registerChain("indium", 1, GTValues.V[GTValues.LuV], sphalerite,
                list(dust(GTMaterials.Indium)),
                step(GTRecipeTypes.MIXER_RECIPES, sphalerite, fluid(GTMaterials.IndiumConcentrate), -1),
                step(GTRecipeTypes.LARGE_CHEMICAL_RECIPES, fluid(GTMaterials.IndiumConcentrate), dust(GTMaterials.Indium), -1));
        // Platinum and palladium (2, ZPM): split platinum group sludge in aqua regia, then refine the raw dust.
        Item pgs = dust(GTMaterials.PlatinumGroupSludge);
        RouteCatalog.registerChain("platinum_metallic_powder", 2, GTValues.V[GTValues.ZPM], pgs,
                list(dust(GTMaterials.Platinum)),
                step(GTRecipeTypes.CENTRIFUGE_RECIPES, pgs, dust(GTMaterials.PlatinumRaw), -1),
                step(GTRecipeTypes.ELECTROLYZER_RECIPES, dust(GTMaterials.PlatinumRaw), dust(GTMaterials.Platinum), -1));
        RouteCatalog.registerChain("palladium_metallic_powder", 2, GTValues.V[GTValues.ZPM], pgs,
                list(dust(GTMaterials.Palladium)),
                step(GTRecipeTypes.CENTRIFUGE_RECIPES, pgs, dust(GTMaterials.PalladiumRaw), -1),
                step(GTRecipeTypes.LARGE_CHEMICAL_RECIPES, dust(GTMaterials.PalladiumRaw), dust(GTMaterials.Palladium), -1));
        // Lanthanides (monazite and bastnasite 6, cerium and samarium 2; UV). In this pack monazite gives rare earth,
        // bastnasite gives cerium, and samarium comes from GTCA's samarium residue.
        RouteCatalog.registerChain("monazite", 6, GTValues.V[GTValues.UV], dust(GTMaterials.Monazite),
                list(dust(GTMaterials.RareEarth), dust(GTMaterials.Phosphate)),
                step(GTRecipeTypes.ELECTROLYZER_RECIPES, dust(GTMaterials.Monazite), dust(GTMaterials.RareEarth), -1));
        Item impureBastnasite = item(TagPrefix.dustImpure, GTMaterials.Bastnasite);
        RouteCatalog.registerChain("bastnasite", 6, GTValues.V[GTValues.UV], impureBastnasite,
                list(dust(GTMaterials.Cerium), dust(GTMaterials.Neodymium)),
                step(GTRecipeTypes.CENTRIFUGE_RECIPES, impureBastnasite, dust(GTMaterials.Bastnasite), -1),
                step(GTRecipeTypes.ELECTROLYZER_RECIPES, dust(GTMaterials.Bastnasite), dust(GTMaterials.Cerium), -1));
        RouteCatalog.registerChain("cerium", 2, GTValues.V[GTValues.UV], dust(GTMaterials.Bastnasite),
                list(dust(GTMaterials.Cerium)),
                step(GTRecipeTypes.ELECTROLYZER_RECIPES, dust(GTMaterials.Bastnasite), dust(GTMaterials.Cerium), -1));
        Item smtb = I("gtca:nitrogenated_samarium_terbium_mixture_dust"), smResidue = I("gtca:samarium_residue_dust");
        RouteCatalog.registerChain("samarium", 2, GTValues.V[GTValues.UV], smtb,
                list(dust(GTMaterials.Samarium)),
                step(GTRecipeTypes.LARGE_CHEMICAL_RECIPES, smtb, smResidue, -1),
                step(GTRecipeTypes.SIFTER_RECIPES, smResidue, dust(GTMaterials.Samarium), -1));
        // Naquadah (16 / 48 / 64, UHV): this pack mines the dusts directly, so the chain is the blast and the cooling.
        naquadah("naquadah", 16, GTMaterials.Naquadah);
        naquadah("enriched_naquadah", 48, GTMaterials.NaquadahEnriched);
        naquadah("naquadria", 64, GTMaterials.Naquadria);
        // Petrochemistry (2, EV): distil crude oil, take the sulfur out of each cut.
        Fluid oil = fluid(GTMaterials.RawOil);
        refine(oil, GTMaterials.SulfuricLightFuel, GTMaterials.LightFuel);
        refine(oil, GTMaterials.SulfuricNaphtha, GTMaterials.Naphtha);
        refine(oil, GTMaterials.SulfuricHeavyFuel, GTMaterials.HeavyFuel);
        RouteCatalog.registerChain("petroleum_cracking", 2, GTValues.V[GTValues.EV], fluid(GTMaterials.Naphtha),
                list(fluid(GTMaterials.Benzene), fluid(GTMaterials.Propene), fluid(GTMaterials.Butadiene)),
                step(GTRecipeTypes.CRACKING_RECIPES, fluid(GTMaterials.Naphtha), fluid(GTMaterials.LightlySteamCrackedNaphtha), -1),
                step(GTRecipeTypes.DISTILLATION_RECIPES, fluid(GTMaterials.LightlySteamCrackedNaphtha), fluid(GTMaterials.Benzene), -1));
        RouteCatalog.registerChain("diesel_blending", 1, GTValues.V[GTValues.HV], fluid(GTMaterials.LightFuel),
                list(fluid(GTMaterials.Diesel)),
                step(GTRecipeTypes.MIXER_RECIPES, fluid(GTMaterials.LightFuel), fluid(GTMaterials.Diesel), -1));
        // Wood chemistry (1, HV): pyrolyse logs, distil the tar or the vinegar.
        RouteCatalog.registerChain("wood_distillation", 1, GTValues.V[GTValues.HV], Items.DARK_OAK_LOG,
                list(fluid(GTMaterials.Benzene), fluid(GTMaterials.Phenol), fluid(GTMaterials.Creosote), Items.CHARCOAL),
                step(GTRecipeTypes.PYROLYSE_RECIPES, Items.DARK_OAK_LOG, fluid(GTMaterials.WoodTar), -1),
                step(GTRecipeTypes.DISTILLATION_RECIPES, fluid(GTMaterials.WoodTar), fluid(GTMaterials.Phenol), -1));
        RouteCatalog.registerChain("wood_oxygenates", 1, GTValues.V[GTValues.HV], Items.DARK_OAK_LOG,
                list(fluid(GTMaterials.AceticAcid), fluid(GTMaterials.Methanol), fluid(GTMaterials.Acetone), Items.CHARCOAL),
                step(GTRecipeTypes.PYROLYSE_RECIPES, Items.DARK_OAK_LOG, fluid(GTMaterials.WoodVinegar), -1),
                step(GTRecipeTypes.DISTILLATION_RECIPES, fluid(GTMaterials.WoodVinegar), fluid(GTMaterials.Methanol), -1));
        // Purified water (grade g costs g): our purification units, grade 1 up to the grade asked for.
        int[] waterTier = {0, GTValues.ZPM, GTValues.ZPM, GTValues.UV, GTValues.UV, GTValues.UHV, GTValues.UHV, GTValues.UEV, GTValues.UIV};
        for (int g = 1; g <= 8; g++) {
            RouteCatalog.Step[] steps = new RouteCatalog.Step[g];
            Object prev = Fluids.WATER;
            for (int k = 1; k <= g; k++) {
                Fluid next = F("gtca:purified_water_grade_" + k);
                if (next == null) next = F("gtapexadditions:grade_" + k + "_purified_water");
                GTRecipeType pool = GTAARecipeTypes.PURIFICATION[k];
                steps[k - 1] = step(pool, prev, next, -1);
                prev = next;
            }
            RouteCatalog.registerChain("purified_water_" + g, g, GTValues.V[waterTier[g]], Fluids.WATER, list(prev), steps);
        }
    }

    private static void naquadah(String tag, int cost, Material m) {
        RouteCatalog.registerChain(tag, cost, GTValues.V[GTValues.UHV], dust(m),
                list(item(TagPrefix.ingot, m)),
                step(GTRecipeTypes.BLAST_RECIPES, dust(m), item(TagPrefix.ingotHot, m), -1),
                step(GTRecipeTypes.VACUUM_RECIPES, item(TagPrefix.ingotHot, m), item(TagPrefix.ingot, m), -1));
    }

    private static void refine(Fluid oil, Material sulfuric, Material clean) {
        RouteCatalog.registerChain("petroleum_refining", 2, GTValues.V[GTValues.EV], oil,
                list(fluid(clean)),
                step(GTRecipeTypes.DISTILLATION_RECIPES, oil, fluid(sulfuric), -1),
                step(GTRecipeTypes.LARGE_CHEMICAL_RECIPES, fluid(sulfuric), fluid(clean), -1));
    }

    @SubscribeEvent
    public static void onStarted(ServerStartedEvent event) {
        register();
        RouteCatalog.resolve(event.getServer().getRecipeManager());
    }

    /** fires for every player after /reload too: the recipes may have changed */
    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent event) {
        if (event.getPlayer() != null) return;
        register();
        RouteCatalog.resolve(event.getPlayerList().getServer().getRecipeManager());
    }
}
