package com.omnicrox.gtaa.client;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.block.IMachineBlock;
import com.gregtechceu.gtceu.api.item.MetaMachineItem;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.lowdragmc.lowdraglib.utils.BlockInfo;
import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.common.block.BottledChaosCapacityBlock;
import com.omnicrox.gtaa.common.glass.GTAAGlass;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Tooltips for the structure blocks of this mod: what tier a block is, what the tier does, what it is for, which
 * multiblocks it is built into and where it comes from.
 * <p>
 * "Used in" is not written by hand: it is read from the multiblocks' own structures, one machine per client tick after
 * joining a world, so it follows every change of a structure. It also counts for other mods' blocks that this mod's
 * multiblocks are built from.
 */
@Mod.EventBusSubscriber(modid = GTAA.MOD_ID, value = Dist.CLIENT)
public final class GTAABlockTooltips {

    private record Family(Pattern id, Tier tier, String text, String source) {}

    private interface Tier {
        /** the tier line for a block id match, null if this block has none */
        String line(Matcher m, Block block);
    }

    private static final List<Family> FAMILIES = new ArrayList<>();
    private static final String[] ROMAN = { "", "I", "II", "III", "IV", "V", "VI" };
    private static final String GTNH = "GT New Horizons", GTPP = "GT++ (GT New Horizons)", TECTECH = "TecTech (GT New Horizons)",
            GG = "GoodGenerator (GT New Horizons)", GTNL = "GT-Not-Leisure (GTNH addon)", TST = "Twist Space Technology (GTNH addon)",
            LANTH = "gtnhlanth (GT New Horizons)", SE = "GTNH Intergalactic (GT New Horizons)";

    private static void family(String idRegex, Tier tier, String text, String source) {
        FAMILIES.add(new Family(Pattern.compile(idRegex), tier, text, source));
    }

    private static String tier(String label, int n, int max) {
        return "§6" + label + ": §e" + n + " §7/ " + max;
    }

    private static int voltage(String name) {
        for (int i = 0; i < GTValues.VN.length; i++) if (GTValues.VN[i].equalsIgnoreCase(name)) return i;
        return -1;
    }

    static {
        // the first family that matches wins
        family("(energy_sustainment_matrix|bc_stabilisation_field_generator)_([a-z]+)", (m, b) -> {
            int i = java.util.Arrays.asList(com.omnicrox.gtaa.common.data.GTAABlocks.BC_CORE_TIERS).indexOf(m.group(2));
            return i < 0 ? null : tier("Core Tier", i + 1, 5) + " §7(" + GTValues.VNF[GTValues.UHV + i] + "§7)";
        }, "The core of Bottled Chaos: one Energy Sustainment Matrix and one Stabilisation Field Generator of the same tier set the highest recipe voltage. Glass must be at least this tier.", TST);
        family("high_power_radiation_proof_casing|reinforced_bedrock_casing|cryogenic_cooling_casing|energy_conduction_glass", null,
                "Builds Bottled Chaos.", TST);
        family("containment_field_machine_casing", null, "A late-game structure casing.", "GT5-Unofficial (GT New Horizons)");
        family("(.*_reinforced_)?borosilicate_glass", (m, b) -> {
                    int t = GTAAGlass.tierOf(b);
                    return t < 0 ? null : "§6Glass Tier: " + GTValues.VNF[t];
                }, "Tiered glass. A multiblock built with tiered glass takes energy hatches up to the glass's tier; mixed tiers count as the lowest.",
                "bartworks (GT New Horizons)");
        family("compact_fusion_coil_mk([1-5])", (m, b) -> tier("Coil Tier", Integer.parseInt(m.group(1)), 5),
                "The coil of the Compact Fusion Reactor of the same mark.", GG);
        family("fusion_(casing|coil)_mk([45])", (m, b) -> "§6Fusion Tier: §eMK " + ROMAN[Integer.parseInt(m.group(2))]
                + " §7(" + GTValues.VNF[m.group(2).equals("4") ? GTValues.UHV : GTValues.UEV] + "§7)",
                "Builds the fusion reactor of that mark.", GTPP);
        family("component_assembly_line_casing_([a-z]+)", (m, b) -> {
                    int v = voltage(m.group(1));
                    return v < 0 ? null : "§6Casing Tier: " + GTValues.VNF[v];
                }, "Sets the highest component tier the Component Assembly Line can make. Each tier above the recipe halves its time.", GG);
        family("defc_core_t([1-4])", (m, b) -> tier("Core Tier", Integer.parseInt(m.group(1)), 4),
                "Sets the highest recipe tier of the Draconic Fusion Crafting multiblock; each tier above the recipe halves its time, tier 4 gives perfect overclocks.", GTNL);
        family("field_restriction_coil_t([1-4])", (m, b) -> tier("Coil Tier", Integer.parseInt(m.group(1)), 4),
                "Sets the fuel tier of the Naquadah Fuel Refinery and the Fuel Refining Complex: 4 parallels per tier, a perfect overclock per tier above the recipe. All coils must match.", GG);
        family("qft_manipulator_t([1-4])", (m, b) -> tier("Manipulator Tier", Integer.parseInt(m.group(1)), 4),
                "Sets the crafting tier of the Quantum Force Transformer: which recipes it can run.", GTPP);
        family("qft_shielding_t([1-4])", (m, b) -> tier("Shielding Tier", Integer.parseInt(m.group(1)), 4),
                "Sets the focus tier of the Quantum Force Transformer: stronger output boosts, and more plasma used.", GTPP);
        family("space_elevator_motor_mk([1-5])", (m, b) -> {
                    int t = Integer.parseInt(m.group(1));
                    return tier("Motor Tier", t, 5) + " §7- up to §a" + new int[] { 6, 12, 15, 18, 24 }[t - 1] + "§7 modules";
                }, "Limits the tier and the number of modules of the Space Elevator. From MK-III the structure can be extended.", SE);
        family("superconducting_magnet_solenoid_([a-z]+)", (m, b) -> {
                    int v = voltage(m.group(1));
                    return v < 0 ? null : "\u00a76Magnet Tier: " + GTValues.VNF[v];
                }, "Not a structure block: four go into each casing of a Large Hadron Collider module, made in the Beam Crafter (UV: CMS, UHV: ATLAS, UEV: ALICE, UIV: LHCb).", GTNH);
        family("antenna_casing_t([12])", (m, b) -> tier("Antenna Tier", Integer.parseInt(m.group(1)), 2),
                "Sets the tier of the Synchrotron: a higher tier gives photons of more energy from the same beam.", LANTH);
        family("bottled_chaos_capacity_block_([1-5])", (m, b) -> b instanceof BottledChaosCapacityBlock c
                        ? tier("Capacity Tier", c.tier(), 5) + " §7- §a" + c.capacity() + "§7 capacity per region" : null,
                "Fills one of the four capacity regions of Bottled Chaos (a region is empty or one tier). Capacity pays for the routes that run.", TST);
        family("personal_space_portal", null, "", "");
        family("nac_module_.*", null, "A module for the 3x3 bay on the roof of the Nanochip Assembly Complex: unlocks a circuit family and adds 32 parallels.", GTNH);
        family("nanochip_.*", null, "Builds the Nanochip Assembly Complex. A Firewall Projection Casing marks an empty module slot.", GTNH);
        family("pur_.*", null, "Builds the Water Purification Plant's units.", GTNH);
        family("space_elevator_.*|ultra_high_strength_concrete_floor", null, "Builds the Space Elevator.", SE);
        family("(alice|atlas|cms|lhcb)_casing", null, "Builds one detector module of the Large Hadron Collider; the module decides which particles come out.", GTNH);
        family("collider_casing", null, "Builds the ring of the Large Hadron Collider. Hatches go in place of any of them.", GTNH);
        family("shielded_accelerator_(casing|glass)|electrode_casing|coolant_delivery_casing|niobium_cavity_casing|focus_.*|target_.*|beamline_pipe",
                null, "A part of the particle beamline machines.", LANTH);
        family("antimatter_.*|protomatter_activation_coil", null, "Builds the antimatter machines.", GTNH);
        family("qft_.*", null, "Builds the Quantum Force Transformer.", GTPP);
        family("defc_casing", null, "Builds the Draconic Fusion Crafting multiblock.", GTNL);
        family("field_restriction_(casing|glass)|naquadah_(reactor|fuel_refinery)_casing|europium_radiation_proof_casing|radiation_proof_steel_frame",
                null, "Builds the naquadah fuel machines.", GG);
        family("spacetime_altering_casing|teleportation_casing|ultimate_.*|tesla_.*|quantum_glass", null, "A late-game structure casing.", TECTECH);
        family("advanced_cryogenic_casing|incoloy_ds_fluid_containment_block|blast_smelter_heat_containment_coil|structural_solar_casing|thermally_insulated_casing|turbine_shaft|force_field_glass",
                null, "A structure casing.", GTPP);
        family("dimensionally_stable_casing|pressure_balanced_casing|hyper_core|gaia_glass|terra_glass|gtnl_fusion_glass|fortify_glowstone",
                null, "A structure casing.", GTNL);
        family("gore_casing|ichor_draconic_block|reinforced_stone_brick_casing|bloody_.*|mechanically_enhanced_obsidian|iridium_reinforced_neutronium_casing|neutronium_load_bearing_casing",
                null, "A structure casing.", TST);
        family(".*", null, "A structure casing.", GTNH);
    }

    // ---- "Used in", read from the multiblocks themselves
    private static final Map<Block, List<MultiblockMachineDefinition>> USED_IN = new IdentityHashMap<>();
    /** per controller: what its structure asks for in tiered parts, shown on the controller item */
    private static final Map<Block, List<Component>> CONTROLLER_LINES = new IdentityHashMap<>();
    private static Iterator<MultiblockMachineDefinition> pending;

    /** families whose tier matters to the machine: first-tier id, how to say it */
    private static final String[][] TIERED_PARTS = {
            { "field_restriction_coil_t1", "Field Restriction Coils T1-T4" },
            { "qft_manipulator_t1", "Manipulators T1-T4" }, { "qft_shielding_t1", "Shielding Cores T1-T4" },
            { "space_elevator_motor_mk1", "Motors MK-I to MK-V" }, { "defc_core_t1", "Fusion Cores T1-T4" },
            { "component_assembly_line_casing_lv", "Component Assembly Line Casings LV-OpV" },
            { "antenna_casing_t1", "Antenna Casings T1-T2" }, { "compact_fusion_coil_mk1", "its own mark of Compact Fusion Coil" } };

    private static void describeController(MultiblockMachineDefinition def, java.util.Set<Block> seen) {
        List<Component> lines = new ArrayList<>();
        boolean coil = false;
        for (Block b : seen) if (b instanceof com.gregtechceu.gtceu.common.block.CoilBlock) coil = true;
        int limit = GTAAGlass.previewedLimit;
        if (limit == 0)
            lines.add(Component.literal("\u00a76Glass: \u00a77any tiered glass; energy hatches up to the \u00a7eglass tier"));
        else if (limit > 0)
            lines.add(Component.literal("\u00a76Glass: \u00a77" + GTValues.VNF[limit] + "\u00a77 or better; energy hatches up to the \u00a7eglass tier"));
        if (coil) lines.add(Component.literal("\u00a76Coils: \u00a77any heating coil, all the same"));
        StringBuilder parts = new StringBuilder();
        for (String[] p : TIERED_PARTS) {
            Block first = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(GTAA.MOD_ID, p[0]));
            if (first != null && seen.contains(first)) parts.append(parts.length() == 0 ? "" : ", ").append(p[1]);
        }
        if (parts.length() > 0) lines.add(Component.literal("\u00a76Tiered parts: \u00a77" + parts));
        if (!lines.isEmpty()) CONTROLLER_LINES.put(def.getBlock(), lines);
    }
    private static boolean scanned;

    private GTAABlockTooltips() {}

    private record Described(String tierLine, String text, String source) {}

    private static final Map<Block, Described> DESCRIBED = new IdentityHashMap<>();

    private static Described describe(Block block, String path) {
        for (Family f : FAMILIES) {
            Matcher m = f.id().matcher(path);
            if (m.matches()) return new Described(f.tier() == null ? null : f.tier().line(m, block), f.text(), f.source());
        }
        return new Described(null, "", "");
    }

    private static Block[][] FIELD = new Block[0][];

    /** Tier of a field generator in the Crystalline Infinitier / Micro SpaceTime Fabricatorio, 0 for other blocks. */
    private static int fieldTier(Block block) {
        if (FIELD.length == 0) FIELD = com.omnicrox.gtaa.common.machine.multiblock.tst.CrystallineInfinitierMachine.fieldTiers();
        if (block == net.minecraft.world.level.block.Blocks.BEDROCK) return 0;
        for (int i = 0; i < FIELD.length; i++) for (Block b : FIELD[i]) if (b == block) return i + 1;
        return 0;
    }

    private static final Map<Block, Block> FIRST_TIER = new IdentityHashMap<>();

    /** the id of the lowest tier of a tiered block's family (the id itself if it is not tiered) */
    private static String firstTier(String path) {
        if (path.endsWith("borosilicate_glass")) return "borosilicate_glass";
        if (path.startsWith("component_assembly_line_casing_")) return "component_assembly_line_casing_lv";
        if (path.startsWith("nac_module_")) return "nac_module_assembly_matrix";
        return path.replaceAll("_t[2-9]$", "_t1").replaceAll("_mk[2-9]$", "_mk1");
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || scanned) return;
        if (Minecraft.getInstance().level == null) { wait = START_AFTER; return; }
        // JEI builds the same previews while it starts and hands them to index(): give it time to, so this does nothing
        if (wait > 0) { wait--; return; }
        if (pending == null) {
            List<MultiblockMachineDefinition> all = new ArrayList<>();
            for (var def : GTRegistries.MACHINES)
                if (def instanceof MultiblockMachineDefinition m && GTAA.MOD_ID.equals(m.getId().getNamespace())) all.add(m);
            pending = all.iterator();
        }
        if (!pending.hasNext()) { scanned = true; pending = null; return; }
        MultiblockMachineDefinition def = pending.next();
        if (INDEXED.contains(def)) return;
        try {
            GTAAGlass.previewedLimit = -1;
            index(def, def.getMatchingShapes());
        } catch (Throwable t) {
            GTAA.LOGGER.debug("no shapes for {}: {}", def.getId(), t.toString());
        }
    }

    private static final int START_AFTER = 600;
    private static int wait = START_AFTER;
    private static final java.util.Set<MultiblockMachineDefinition> INDEXED = java.util.Collections.newSetFromMap(new IdentityHashMap<>());

    /**
     * Takes one multiblock's preview shapes into the "Used in" index. The JEI plugin builds every preview when a world
     * is joined and hands them over here, so the work is not done twice; the tick scan above only covers what JEI did
     * not (JEI missing or its preview page switched off). Reset {@link GTAAGlass#previewedLimit} to -1 before building
     * the shapes: it is read here.
     */
    public static void index(MultiblockMachineDefinition def, List<com.gregtechceu.gtceu.api.pattern.MultiblockShapeInfo> shapes) {
        if (!GTAA.MOD_ID.equals(def.getId().getNamespace()) || !INDEXED.add(def)) return;
        java.util.Set<Block> seen = java.util.Collections.newSetFromMap(new IdentityHashMap<>());
        for (var shape : shapes)
            for (BlockInfo[][] plane : shape.getBlocks())
                for (BlockInfo[] row : plane)
                    for (BlockInfo info : row) {
                        if (info == null || info.getBlockState() == null || info.getBlockState().isAir()) continue;
                        Block b = info.getBlockState().getBlock();
                        if (b instanceof IMachineBlock) continue;
                        if (seen.add(b)) USED_IN.computeIfAbsent(b, k -> new ArrayList<>()).add(def);
                    }
        describeController(def, seen);
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (com.omnicrox.gtaa.common.compat.HnnPredictionLogic.isPrediction(stack)) {
            int n = com.omnicrox.gtaa.common.compat.HnnPredictionLogic.dropCount(stack);
            if (n > 0) {
                event.getToolTip().add(Component.literal("\u00a76GregTech Extractor: \u00a77Programmed Circuit \u00a7e1" + (n > 1 ? "-" + n : "")
                        + "\u00a77 picks the drop (see JEI)"));
                event.getToolTip().add(Component.literal("\u00a77Large Extractor: circuit \u00a7e"
                        + com.omnicrox.gtaa.common.compat.HnnPredictionLogic.ALL_DROPS + "\u00a77 gives every drop at once"));
            }
            return;
        }
        if (stack.getItem() instanceof MetaMachineItem machine) {
            List<Component> extra = CONTROLLER_LINES.get(machine.getBlock());
            if (extra != null) {
                // under the machine's own tooltip, above the lines other mods add at the very end
                List<Component> tip = event.getToolTip();
                int at = tip.size();
                String modName = "GregTech Apex Additions";
                for (int i = tip.size() - 1; i >= 1; i--) if (tip.get(i).getString().contains(modName)) { at = i; break; }
                tip.addAll(at, extra);
            }
            return;
        }
        if (!(stack.getItem() instanceof BlockItem item)) return;
        Block block = item.getBlock();
        if (block instanceof IMachineBlock || block instanceof com.gregtechceu.gtceu.api.block.MaterialBlock) return;
        ResourceLocation id = ForgeRegistries.BLOCKS.getKey(block);
        if (id == null) return;
        boolean ours = GTAA.MOD_ID.equals(id.getNamespace());
        List<MultiblockMachineDefinition> users = USED_IN.get(block);
        boolean anyTier = false;
        if (users == null && ours) {
            // previews only show the first tier of a tiered part: the other tiers go where it goes
            Block first = FIRST_TIER.computeIfAbsent(block, b -> ForgeRegistries.BLOCKS.getValue(new ResourceLocation(GTAA.MOD_ID, firstTier(id.getPath()))));
            users = first == null || first == block ? null : USED_IN.get(first);
            anyTier = users != null;
        }
        int field = fieldTier(block);
        if (!ours && users == null && field == 0) return;
        List<Component> lines = new ArrayList<>();
        if (field > 0) {
            lines.add(Component.literal(tier("Field Generator Tier", field, FIELD.length)));
            lines.add(Component.literal("In the Crystalline Infinitier and Micro SpaceTime Fabricatorio: "
                    + (field >= 3 ? "perfect overclocks, " : "") + "more parallels and less energy per tier."
                    + (field < 3 ? " Perfect overclocks from tier 3." : "")).withStyle(ChatFormatting.GRAY));
        }
        Described described = null;
        if (ours) {
            // the tooltip event fires every frame while the item is hovered: match the families once per block
            described = DESCRIBED.computeIfAbsent(block, b -> describe(b, id.getPath()));
            if (described.text().isEmpty() && field == 0) return;
            if (described.tierLine() != null) lines.add(Component.literal(described.tierLine()));
            if (field == 0) lines.add(Component.literal(described.text()).withStyle(ChatFormatting.GRAY));
        } else {
            int glass = GTAAGlass.tierOf(block);
            if (glass >= 0) lines.add(Component.literal("§6Glass Tier: " + GTValues.VNF[glass] + " §7(in Apex multiblocks)"));
        }
        boolean details = GTAAKeys.held(GTAAKeys.BLOCK_DETAILS) || com.omnicrox.gtaa.config.GTAAClientConfig.TOOLTIP_DETAILS_ALWAYS.get();
        if (!details) {
            // keep tooltips short: the tier stays, the description, "Used in" and source come with the key
            if (ours) lines.removeIf(l -> l.getStyle().getColor() != null && l.getStyle().getColor().equals(net.minecraft.network.chat.TextColor.fromLegacyFormat(ChatFormatting.GRAY)));
            lines.add(Component.literal("Hold ").withStyle(ChatFormatting.DARK_GRAY)
                    .append(GTAAKeys.BLOCK_DETAILS.getTranslatedKeyMessage().copy().withStyle(ChatFormatting.GRAY))
                    .append(Component.literal(" for details and where it is used").withStyle(ChatFormatting.DARK_GRAY)));
            List<Component> tip = event.getToolTip();
            tip.addAll(Math.min(1, tip.size()), lines);
            return;
        }
        if (users != null && !users.isEmpty()) {
            MutableComponent used = Component.literal(anyTier ? "Used in (any tier fits): " : "Used in: ").withStyle(ChatFormatting.DARK_AQUA);
            int shown = Math.min(users.size(), net.minecraft.client.gui.screens.Screen.hasShiftDown() ? 40 : 4);
            for (int i = 0; i < shown; i++) {
                if (i > 0) used.append(Component.literal(", ").withStyle(ChatFormatting.DARK_GRAY));
                used.append(Component.translatable(users.get(i).getBlock().getDescriptionId()).withStyle(ChatFormatting.AQUA));
            }
            if (users.size() > shown)
                used.append(Component.literal(" +" + (users.size() - shown) + " more (Shift)").withStyle(ChatFormatting.DARK_GRAY));
            lines.add(used);
        }
        if (described != null)
            lines.add(Component.literal("Source: ").withStyle(ChatFormatting.DARK_GRAY)
                    .append(Component.literal(described.source()).withStyle(ChatFormatting.GRAY)));
        // after the name and before the mod name line other mods append
        List<Component> tip = event.getToolTip();
        tip.addAll(Math.min(1, tip.size()), lines);
    }
}
