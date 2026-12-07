package com.omnicrox.gtaa.common.data;

import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.pattern.BlockPattern;
import com.gregtechceu.gtceu.api.pattern.FactoryBlockPattern;
import com.gregtechceu.gtceu.api.pattern.TraceabilityPredicate;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.omnicrox.gtaa.GTAA;
import com.omnicrox.gtaa.common.machine.multiblock.BeamCrafterMachine;
import com.omnicrox.gtaa.common.machine.multiblock.BeamMirrorMachine;
import com.omnicrox.gtaa.common.machine.multiblock.BeamSplitterMachine;
import com.omnicrox.gtaa.common.machine.multiblock.BeamStabilizerMachine;
import com.omnicrox.gtaa.common.machine.multiblock.LargeHadronColliderMachine;
import com.omnicrox.gtaa.common.machine.multiblock.LinacMachine;
import com.omnicrox.gtaa.common.machine.multiblock.SynchrotronMachine;
import com.omnicrox.gtaa.common.machine.multiblock.TargetChamberMachine;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static com.gregtechceu.gtceu.api.pattern.Predicates.*;
import static com.gregtechceu.gtceu.common.data.models.GTMachineModels.createWorkableCasingMachineModel;
import static com.omnicrox.gtaa.GTAA.REGISTRATE;

/** The accelerators of the beamline (Large Hadron Collider port). Structures are GT New Horizons' (gtnhlanth, LGPL-3.0). */
public final class GTAABeamlineMachines {

    private GTAABeamlineMachines() {}

    // ---- LINAC: slices front to back, rows top to bottom, exactly as in MTELINAC
    private static final String[][] LINAC_BASE = {
            { "ggggggg", "gbbbbbg", "gbbbbbg", "gbbibbg", "gbbbbbg", "gbbbbbg", "ggg~ggg" },
            { "ggggggg", "gcccccg", "gcccccg", "gcc-ccg", "gcccccg", "gcccccg", "ggggggg" },
            { "ccccccc", "cvvvvvc", "kvvvvvk", "kvv-vvk", "kvvvvvk", "cvvvvvc", "jcccccj" },
            { "cckkkcc", "cdddddc", "kdyyydk", "kdy-ydk", "kdyyydk", "cdddddc", "jcccccj" },
            { "cckkkcc", "cdvvvdc", "kvvvvvk", "kdv-vdk", "kvvvvvk", "cdvvvdc", "jcccccj" },
            { "cckkkcc", "cdddddc", "kdyyydk", "kdy-ydk", "kdyyydk", "cdddddc", "jcccccj" },
            { "cckkkcc", "cdvvvdc", "kvvvvvk", "kdv-vdk", "kvvvvvk", "cdvvvdc", "jcccccj" },
            { "cckhkcc", "cdddddc", "kdyyydk", "kdy-ydk", "kdyyydk", "cdddddc", "jcccccj" } };
    private static final String[][] LINAC_LAYER = {
            { "cckkkcc", "cdvvvdc", "kvvvvvk", "kdv-vdk", "kvvvvvk", "cdvvvdc", "ccccccc" },
            { "cckkkcc", "cdddddc", "kdyyydk", "kdy-ydk", "kdyyydk", "cdddddc", "ccccccc" } };
    private static final String[][] LINAC_END = {
            { "cckkkcc", "cdvvvdc", "kvvvvvk", "kdv-vdk", "kvvvvvk", "cdvvvdc", "ccccccc" },
            { "cckhkcc", "cdddddc", "kdyyydk", "kdy-ydk", "kdyyydk", "cdddddc", "ccccccc" },
            { "cckkkcc", "cdvvvdc", "kvvvvvk", "kdv-vdk", "kvvvvvk", "cdvvvdc", "ccccccc" },
            { "cckkkcc", "cdddddc", "kdyyydk", "kdy-ydk", "kdyyydk", "cdddddc", "ccccccc" },
            { "cckkkcc", "cdvvvdc", "kvvvvvk", "kdv-vdk", "kvvvvvk", "cdvvvdc", "ccccccc" },
            { "cckkkcc", "cdddddc", "kdyyydk", "kdy-ydk", "kdyyydk", "cdddddc", "ccccccc" },
            { "ccccccc", "cvvvvvc", "kvvvvvk", "kvv-vvk", "kvvvvvk", "cvvvvvc", "ccccccc" },
            { "ccccccc", "ccccccc", "ccccccc", "ccc-ccc", "ccccccc", "ccccccc", "ccccccc" },
            { "ccccccc", "cbbbbbc", "cbbbbbc", "cbbobbc", "cbbbbbc", "cbbbbbc", "ccccccc" } };

    private static final BlockPattern[] LINAC_PATTERNS = new BlockPattern[LinacMachine.MAX_PAIRS + 1];
    public static MultiblockMachineDefinition LINAC;
    public static MultiblockMachineDefinition SYNCHROTRON;
    public static MultiblockMachineDefinition TARGET_CHAMBER;
    public static MultiblockMachineDefinition BEAM_MIRROR;
    public static MultiblockMachineDefinition BEAM_SPLITTER;
    public static MultiblockMachineDefinition BEAM_STABILIZER;
    public static MultiblockMachineDefinition BEAM_CRAFTER;
    public static MultiblockMachineDefinition LARGE_HADRON_COLLIDER;

    /** tiered glass of LuV or better, as the original demands; the lowest tier found limits the energy hatch as usual */
    private static TraceabilityPredicate glass() {
        return glass(com.gregtechceu.gtceu.api.GTValues.LuV);
    }

    /** tiered glass of at least this tier; with a tier the lowest glass found limits the energy hatches, 0 means any glass and no limit */
    private static TraceabilityPredicate glass(int minTier) {
        return new TraceabilityPredicate(s -> {
            int t = com.omnicrox.gtaa.common.glass.GTAAGlass.tierOf(s.getBlockState().getBlock());
            if (t < minTier) return false;
            if (minTier <= 0) return true;   // "any glass": decoration, it does not limit the energy hatches
            int[] min = s.getMatchContext().getOrPut(com.omnicrox.gtaa.common.glass.GTAAGlass.CTX, new int[] { Integer.MAX_VALUE });
            min[0] = Math.min(min[0], t);
            return true;
        }, () -> {
            if (minTier > 0) com.omnicrox.gtaa.common.glass.GTAAGlass.previewedLimit = Math.max(com.omnicrox.gtaa.common.glass.GTAAGlass.previewedLimit, minTier);
            return com.omnicrox.gtaa.common.glass.GTAAGlass.tiers().entrySet().stream()
                    .filter(e -> e.getValue() >= minTier)
                    .sorted(java.util.Map.Entry.comparingByValue())
                    .map(e -> com.lowdragmc.lowdraglib.utils.BlockInfo.fromBlockState(e.getKey().defaultBlockState()))
                    .toArray(com.lowdragmc.lowdraglib.utils.BlockInfo[]::new);
        });
    }

    public static BlockPattern linacPattern(int pairs) {
        pairs = Math.max(LinacMachine.MIN_PAIRS, Math.min(LinacMachine.MAX_PAIRS, pairs));
        BlockPattern p = LINAC_PATTERNS[pairs];
        if (p != null) return p;
        List<String[]> slices = new ArrayList<>(List.of(LINAC_BASE));
        for (int i = 0; i < pairs; i++) slices.addAll(List.of(LINAC_LAYER));
        slices.addAll(List.of(LINAC_END));
        Collections.reverse(slices);                     // GTCEu aisles run back to front
        FactoryBlockPattern b = FactoryBlockPattern.start();
        for (String[] slice : slices) {
            String[] rows = new String[slice.length];
            for (int y = 0; y < slice.length; y++) rows[y] = slice[slice.length - 1 - y];   // and bottom to top
            b.aisle(rows);
        }
        var casing = blocks(GTAABlocks.SHIELDED_ACCELERATOR_CASING.get());
        p = b.where('~', controller(blocks(LINAC.get())))
                .where('c', casing)
                .where('g', blocks(GTBlocks.CASING_GRATE.get()))
                .where('b', glass())
                .where('v', blocks(GTAABlocks.ELECTRODE_CASING.get()))
                .where('k', blocks(GTAABlocks.SHIELDED_ACCELERATOR_GLASS.get()))
                .where('d', blocks(GTAABlocks.COOLANT_DELIVERY_CASING.get()))
                .where('y', blocks(GTBlocks.SUPERCONDUCTING_COIL.get()))
                .where('i', abilities(GTAAMachines.BEAM_INPUT_ABILITY))
                .where('o', abilities(GTAAMachines.BEAM_OUTPUT_ABILITY))
                .where('h', abilities(PartAbility.IMPORT_FLUIDS).or(abilities(PartAbility.EXPORT_FLUIDS)))
                .where('j', casing.or(abilities(PartAbility.INPUT_ENERGY).setMinGlobalLimited(1).setMaxGlobalLimited(2).setPreviewCount(1))
                        .or(abilities(PartAbility.MAINTENANCE).setMaxGlobalLimited(1)))
                .where('-', air())
                .build();
        return LINAC_PATTERNS[pairs] = p;
    }

    /** all antenna casings of one tier; the tier found goes into the match context */
    private static TraceabilityPredicate antenna() {
        return new TraceabilityPredicate(s -> {
            var block = s.getBlockState().getBlock();
            int t = block == GTAABlocks.ANTENNA_CASING_T1.get() ? 1 : block == GTAABlocks.ANTENNA_CASING_T2.get() ? 2 : 0;
            if (t == 0) return false;
            int[] tier = s.getMatchContext().getOrPut(SynchrotronMachine.ANTENNA, new int[] { 0 });
            if (tier[0] == 0) tier[0] = t;
            return tier[0] == t;
        }, () -> new com.lowdragmc.lowdraglib.utils.BlockInfo[] {
                com.lowdragmc.lowdraglib.utils.BlockInfo.fromBlockState(GTAABlocks.ANTENNA_CASING_T1.get().defaultBlockState()),
                com.lowdragmc.lowdraglib.utils.BlockInfo.fromBlockState(GTAABlocks.ANTENNA_CASING_T2.get().defaultBlockState()) });
    }

    /** turns the original's slices (front to back, rows top to bottom) into GTCEu aisles (back to front, bottom to top) */
    private static FactoryBlockPattern aisles(String[][] frontToBack) {
        FactoryBlockPattern b = FactoryBlockPattern.start();
        for (int z = frontToBack.length - 1; z >= 0; z--) {
            String[] slice = frontToBack[z];
            String[] rows = new String[slice.length];
            for (int y = 0; y < slice.length; y++) rows[y] = slice[slice.length - 1 - y];
            b.aisle(rows);
        }
        return b;
    }

    // ---- Beam Crafter group: slices front to back, rows top to bottom, as in the originals
    private static final String[][] MIRROR_T1 = {
            { "   ", "   ", "   ", "ECE", "E~E" },
            { "   ", "   ", "   ", "BAB", "BBB" },
            { "   ", "   ", "   ", "BAB", "BBB" },
            { "EDE", "BAB", "BAB", "BAB", "BBB" },
            { "EEE", "BBB", "BBB", "BBB", "BBB" } };
    private static final String[][] MIRROR_T2 = {
            { "EEE", "EDE", "   ", "   ", "ECE", "E~E" },
            { "BBB", "BAB", "   ", "   ", "BAB", "BBB" },
            { "BBB", "BAB", "   ", "   ", "BAB", "BBB" },
            { "BBB", "BAB", "BAB", "BAB", "BAB", "BBB" },
            { "BBB", "BBB", "BBB", "BBB", "BBB", "BBB" } };
    private static final String[][] SPLITTER = {
            { "   EEE   ", "   ECE   ", "   E~E   " },
            { "    B    ", "   B B   ", "    B    " },
            { "    B    ", "   A A   ", "    B    " },
            { "    B    ", "   A A   ", "    B    " },
            { "    B    ", "   B B   ", "    B    " },
            { "   BAB   ", "  B   B  ", "   BBB   " },
            { "   BAB   ", " BB   BB ", "   BBB   " },
            { "  BAAAB  ", "BB     BB", "  BBBBB  " },
            { "EEEEEEEEE", "EDBDBDBDE", "EEEEEEEEE" } };
    private static final String[][] STABILIZER = {
            { "       ", "       ", "  EEE  ", "  ECE  ", "  E~E  ", "       ", "       " },
            { "       ", "       ", "  BAB  ", "  B B  ", "  BBB  ", "       ", "       " },
            { "       ", "       ", "  BAB  ", "  B B  ", "  BBB  ", "       ", "       " },
            { "       ", "  BBB  ", " BBABB ", " BB BB ", " BBBBB ", "  BBB  ", "       " },
            { "       ", "       ", "  BAB  ", "  B B  ", "  BBB  ", "       ", "       " },
            { "       ", "       ", "  BAB  ", "  B B  ", "  BBB  ", "       ", "       " },
            { "       ", "       ", "  BAB  ", "  B B  ", "  BBB  ", "       ", "       " },
            { "  BBB  ", " B B B ", "B BAB B", "BBB BBB", "B BBB B", " B B B ", "  BBB  " },
            { "       ", "       ", "  BAB  ", "  B B  ", "  BBB  ", "       ", "       " },
            { "       ", "       ", "  BAB  ", "  B B  ", "  BBB  ", "       ", "       " },
            { "       ", "       ", "  EEE  ", "  EDE  ", "  EEE  ", "       ", "       " } };
    private static final String[][] CRAFTER = {
            { "                 ", " DDD         DDD ", " DCD         DCD ", " DDD         DDD ", "                 " },
            { " BBB         BBB ", "B   B       B   B", "B   B       B   B", "B   B       B   B", " BBB         BBB " },
            { " BBB         BBB ", "B   B       B   B", "B   A       A   B", "B   B       B   B", " BBB         BBB " },
            { " BBB         BBB ", "B   B       B   B", "B   A       A   B", "B   B       B   B", " BBB         BBB " },
            { " BBB         BBB ", "B   BB     BB   B", "B   AA     AA   B", "B   BB     BB   B", " BBB         BBB " },
            { "  BBB       BBB  ", " B   BB   BB   B ", " A   AA   AA   A ", " B   BB   BB   B ", "  BBB       BBB  " },
            { "  BBBB     BBBB  ", " B    BBBBB    B ", " A    AB~BA    A ", " B    BBBBB    B ", "  BBBB     BBBB  " },
            { "   BBBBBBBBBBB   ", "  B           B  ", "  A           A  ", "  B           B  ", "   BBBBBBBBBBB   " },
            { "    BBBBBBBBB    ", "   B         B   ", "   A         A   ", "   B         B   ", "    BBBBBBBBB    " },
            { "      BBBBB      ", "    BB     BB    ", "    AA     AA    ", "    BB     BB    ", "      BBBBB      " },
            { "                 ", "      BBBBB      ", "      BBBBB      ", "      BBBBB      ", "                 " } };

    private static final BlockPattern[] MIRROR_PATTERNS = new BlockPattern[3];

    /** the letters the Beam Crafter group's structures share; spaces are free */
    private static FactoryBlockPattern relay(String[][] slices, MultiblockMachineDefinition self, TraceabilityPredicate output) {
        FactoryBlockPattern b = aisles(slices)
                .where('~', controller(blocks(self.get())))
                .where('B', blocks(GTAABlocks.SHIELDED_ACCELERATOR_CASING.get()))
                .where('A', glass(0))
                .where('C', abilities(GTAAMachines.BEAM_INPUT_ABILITY))
                .where('E', blocks(GTBlocks.CASING_GRATE.get()))
                .where(' ', any());
        return output == null ? b : b.where('D', output);
    }

    public static BlockPattern mirrorPattern(int tier) {
        tier = tier == 2 ? 2 : 1;
        if (MIRROR_PATTERNS[tier] == null)
            MIRROR_PATTERNS[tier] = relay(tier == 2 ? MIRROR_T2 : MIRROR_T1, BEAM_MIRROR, abilities(GTAAMachines.BEAM_OUTPUT_ABILITY)).build();
        return MIRROR_PATTERNS[tier];
    }

    private static com.gregtechceu.gtceu.api.registry.registrate.MultiblockMachineBuilder relayMachine(
            String id, String name, java.util.function.Function<com.gregtechceu.gtceu.api.machine.IMachineBlockEntity, com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine> factory,
            Component... tooltips) {
        return REGISTRATE.multiblock(id, factory)
                .langValue(name)
                .rotationState(RotationState.NON_Y_AXIS)
                .recipeType(GTRecipeTypes.DUMMY_RECIPES)
                .tooltips(tooltips)
                .appearanceBlock(GTAABlocks.SHIELDED_ACCELERATOR_CASING)
                .modelProperty(GTMachineModelProperties.RECIPE_LOGIC_STATUS, RecipeLogic.Status.IDLE)
                .model(createWorkableCasingMachineModel(GTAA.id("block/beamline/shielded_accelerator"), GTAA.id("block/multiblock/" + id)));
    }

    // ---- Large Hadron Collider: the ring and four optional modules, merged into one pattern per combination
    private static final BlockPattern[] LHC_PATTERNS = new BlockPattern[16];
    private static final String[] LHC_MODULES = { "em", "weak", "strong", "grav" };
    /** where each module's piece sits in the merged grid (x, row, slice); the ring itself sits at x 3 */
    private static final int[][] LHC_OFFSETS = { { 50, 5, 114 }, { 50, 5, 10 }, { 0, 5, 60 }, { 104, 5, 60 } };
    private static final int LHC_WIDTH = 115, LHC_ROWS = 16, LHC_SLICES = 125;

    private static void lhcPut(char[][][] grid, String[][] piece, int x0, int y0, int z0) {
        for (int z = 0; z < piece.length; z++)
            for (int y = 0; y < piece[z].length; y++) {
                String row = piece[z][y];
                for (int x = 0; x < row.length(); x++) if (row.charAt(x) != ' ') grid[z0 + z][y0 + y][x0 + x] = row.charAt(x);
            }
    }

    /** the original's pieces (slices front to back, rows top to bottom) laid over each other at the original's offsets */
    private static String[][] lhcSlices(int mask) {
        char[][][] grid = new char[LHC_SLICES][LHC_ROWS][LHC_WIDTH];
        for (char[][] slice : grid) for (char[] row : slice) java.util.Arrays.fill(row, ' ');
        lhcPut(grid, com.omnicrox.gtaa.api.GTAAStructures.get("lhc", "main"), 3, 0, 0);
        for (int i = 0; i < 4; i++)
            if ((mask >> i & 1) != 0)
                lhcPut(grid, com.omnicrox.gtaa.api.GTAAStructures.get("lhc", LHC_MODULES[i]), LHC_OFFSETS[i][0], LHC_OFFSETS[i][1], LHC_OFFSETS[i][2]);
        String[][] out = new String[LHC_SLICES][LHC_ROWS];
        for (int z = 0; z < LHC_SLICES; z++) for (int y = 0; y < LHC_ROWS; y++) out[z][y] = new String(grid[z][y]);
        return out;
    }

    /** mask: bit 0 CMS (electromagnetic), 1 ATLAS (weak), 2 ALICE (strong), 3 LHCb (gravity) */
    public static BlockPattern lhcPattern(int mask) {
        mask &= 15;
        if (LHC_PATTERNS[mask] != null) return LHC_PATTERNS[mask];
        var casing = blocks(GTAABlocks.COLLIDER_CASING.get());
        var filtered = abilities(GTAAMachines.BEAM_FILTERED_OUTPUT_ABILITY);
        // the original asks for any Chisel neonite; this pack's neonite is GT Community Additions'
        var neonite = blocks(GTAAGTNHMachines.modBlockOr("gtca:neonite", GTBlocks.CASING_GRATE::get));
        return LHC_PATTERNS[mask] = aisles(lhcSlices(mask))
                .where('~', controller(blocks(LARGE_HADRON_COLLIDER.get())))
                .where('C', casing
                        .or(abilities(PartAbility.INPUT_ENERGY).setMaxGlobalLimited(1).setPreviewCount(1))
                        .or(abilities(PartAbility.INPUT_LASER).setMaxGlobalLimited(1))
                        .or(abilities(PartAbility.IMPORT_FLUIDS).setMaxGlobalLimited(2).setPreviewCount(1)))
                .where('A', blocks(GTAABlocks.SHIELDED_ACCELERATOR_CASING.get()))
                .where('D', blocks(GTAABlocks.SHIELDED_ACCELERATOR_GLASS.get()))
                .where('E', neonite)
                .where('F', abilities(GTAAMachines.BEAM_INPUT_ABILITY))
                .where('1', filtered).where('2', filtered).where('3', filtered).where('4', filtered)
                .where('B', blocks(GTAABlocks.CMS_CASING.get()))
                .where('K', blocks(GTAABlocks.ATLAS_CASING.get()))
                .where('I', blocks(GTAABlocks.ALICE_CASING.get()))
                .where('O', blocks(GTAABlocks.LHCB_CASING.get()))
                .where(' ', any())
                .build();
    }

    private static final String[][] TARGET_CHAMBER_SLICES = {
            { "ggggg", "gjjjg", "gjbjg", "gjjjg", "ff~ff" },
            { "cslsc", "s-r-s", "srhrs", "s-r-s", "ccccc" },
            { "csssc", "s---s", "s---s", "s---s", "ccccc" },
            { "csssc", "s---s", "s---s", "s---s", "ccccc" },
            { "cstsc", "s-u-s", "suius", "s-u-s", "ccccc" },
            { "ggggg", "gjjjg", "gjojg", "gjjjg", "ggggg" } };

    public static void init() {
        LINAC = REGISTRATE
                .multiblock("linac", LinacMachine::new)
                .langValue("Linear Accelerator")
                .rotationState(RotationState.NON_Y_AXIS)
                .recipeType(GTRecipeTypes.DUMMY_RECIPES)
                .tooltips(
                        Component.literal("§eParticle Accelerator"),
                        Component.literal("§7Raises the energy of a beam of §bcharged§7 particles, once a second"),
                        Component.literal("§7Energy grows with the machine's §elength§7 and the cube root of its §epower§7;"),
                        Component.literal("§7input energy above 7,500 keV adds nothing more"),
                        Component.literal("§7Focus falls with length and with warmer coolant"),
                        Component.literal("§7Coolant: §b1,000 L§7 per block of length each second, colder than 200 K"),
                        Component.literal("§7(liquid oxygen, liquid nitrogen or liquid helium; the gas comes back)"),
                        Component.literal("§7One energy hatch: 1 A of its voltage. Two: all they can take"),
                        Component.literal("§7Length §e19 to 83§7 blocks, always odd"),
                        Component.literal("§8Ported from GT New Horizons (gtnhlanth)"))
                .appearanceBlock(GTAABlocks.SHIELDED_ACCELERATOR_CASING)
                .pattern(definition -> linacPattern(LinacMachine.MIN_PAIRS))
                .modelProperty(GTMachineModelProperties.RECIPE_LOGIC_STATUS, RecipeLogic.Status.IDLE)
                .model(createWorkableCasingMachineModel(new net.minecraft.resources.ResourceLocation("gtceu", "block/casings/pipe/machine_casing_grate"),
                        new net.minecraft.resources.ResourceLocation("gtceu", "block/multiblock/cracking_unit")))
                .register();

        SYNCHROTRON = REGISTRATE
                .multiblock("synchrotron", SynchrotronMachine::new)
                .langValue("Synchrotron")
                .rotationState(RotationState.NON_Y_AXIS)
                .recipeType(GTRecipeTypes.DUMMY_RECIPES)
                .tooltips(
                        Component.literal("§eParticle Accelerator"),
                        Component.literal("§7Bends a beam of §bcharged§7 particles round a ring and sends on the light it gives off:"),
                        Component.literal("§7the output is always §6photons"),
                        Component.literal("§7Photon energy rises steeply with the input beam's energy and the §eantenna tier"),
                        Component.literal("§7The amount of photons rises with the square root of the power"),
                        Component.literal("§7Input focus must be §b25§7 or better; colder coolant keeps more of it"),
                        Component.literal("§7Coolant: §b32,000 L§7 each second, colder than 200 K"),
                        Component.literal("§7(liquid oxygen, liquid nitrogen or liquid helium; the gas comes back)"),
                        Component.literal("§7Exactly §efour§7 energy hatches of one voltage and amperage (or four laser hatches)"),
                        Component.literal("§7All antenna casings must be the same tier. Glass: LuV or better"),
                        Component.literal("§736 x 7 x 34. §8Ported from GT New Horizons (gtnhlanth)"))
                .appearanceBlock(GTAABlocks.SHIELDED_ACCELERATOR_CASING)
                .pattern(definition -> {
                    var casing = blocks(GTAABlocks.SHIELDED_ACCELERATOR_CASING.get());
                    return aisles(SynchrotronStructure.SLICES)
                            .where('~', controller(blocks(definition.get())))
                            .where('c', casing)
                            .where('k', blocks(GTBlocks.SUPERCONDUCTING_COIL.get()))
                            .where('d', blocks(GTAABlocks.COOLANT_DELIVERY_CASING.get()))
                            .where('n', blocks(GTAABlocks.NIOBIUM_CAVITY_CASING.get()))
                            .where('a', antenna())
                            .where('e', abilities(PartAbility.INPUT_ENERGY).or(abilities(PartAbility.INPUT_LASER)))
                            .where('i', abilities(PartAbility.IMPORT_FLUIDS))
                            .where('o', abilities(PartAbility.EXPORT_FLUIDS))
                            .where('v', abilities(GTAAMachines.BEAM_INPUT_ABILITY))
                            .where('b', abilities(GTAAMachines.BEAM_OUTPUT_ABILITY))
                            .where('g', glass())
                            .where('j', casing.or(abilities(PartAbility.MAINTENANCE).setMaxGlobalLimited(1)))
                            .where('-', air())
                            .where(' ', any())
                            .build();
                })
                .modelProperty(GTMachineModelProperties.RECIPE_LOGIC_STATUS, RecipeLogic.Status.IDLE)
                .model(createWorkableCasingMachineModel(GTAA.id("block/beamline/shielded_accelerator"),
                        new net.minecraft.resources.ResourceLocation("gtceu", "block/multiblock/cracking_unit")))
                .register();

        TARGET_CHAMBER = REGISTRATE
                .multiblock("target_chamber", TargetChamberMachine::new)
                .langValue("Target Chamber")
                .rotationState(RotationState.NON_Y_AXIS)
                .recipeType(GTAARecipeTypes.TARGET_CHAMBER)
                .recipeModifier(TargetChamberMachine::recipeModifier)
                .tooltips(
                        Component.literal("§eCollision Chamber"),
                        Component.literal("§7Shines a beam through a §emask§7 onto a target: chips by the stack"),
                        Component.literal("§7A recipe needs the right particle, an energy inside its window and enough focus"),
                        Component.literal("§7Time = particles needed / beam amount x 5 seconds; no overclocking"),
                        Component.literal("§7Work stops, and keeps its progress, while the beam does not fit"),
                        Component.literal("§7Masks: the bus above the §eFocus Holder§7 (front). Targets: the bus above the §eTarget Holder§7 (back)"),
                        Component.literal("§7One mask is used up per batch. Outputs are large: an ME output bus helps"),
                        Component.literal("§7Glass: LuV or better"),
                        Component.literal("§75 x 5 x 6. §8Ported from GT New Horizons (gtnhlanth)"))
                .appearanceBlock(GTBlocks.CASING_GRATE)
                .pattern(definition -> {
                    var grate = blocks(GTBlocks.CASING_GRATE.get());
                    return aisles(TARGET_CHAMBER_SLICES)
                            .where('~', controller(blocks(definition.get())))
                            .where('g', grate)
                            .where('f', grate.or(abilities(PartAbility.INPUT_ENERGY).setMinGlobalLimited(1).setMaxGlobalLimited(2).setPreviewCount(1))
                                    .or(abilities(PartAbility.MAINTENANCE).setMaxGlobalLimited(1)))
                            .where('j', glass())
                            .where('b', abilities(GTAAMachines.BEAM_INPUT_ABILITY))
                            .where('c', blocks(GTAABlocks.SHIELDED_ACCELERATOR_CASING.get()))
                            .where('l', abilities(PartAbility.IMPORT_ITEMS))
                            .where('t', abilities(PartAbility.IMPORT_ITEMS))
                            .where('s', blocks(GTAABlocks.SHIELDED_ACCELERATOR_GLASS.get()))
                            .where('r', blocks(GTAABlocks.FOCUS_MANIPULATION_CASING.get()))
                            .where('h', blocks(GTAABlocks.FOCUS_HOLDER.get()))
                            .where('u', blocks(GTAABlocks.TARGET_RECEPTACLE_CASING.get()))
                            .where('i', blocks(GTAABlocks.TARGET_HOLDER.get()))
                            .where('o', abilities(PartAbility.EXPORT_ITEMS))
                            .where('-', air())
                            .build();
                })
                .modelProperty(GTMachineModelProperties.RECIPE_LOGIC_STATUS, RecipeLogic.Status.IDLE)
                .model(createWorkableCasingMachineModel(new net.minecraft.resources.ResourceLocation("gtceu", "block/casings/pipe/machine_casing_grate"),
                        new net.minecraft.resources.ResourceLocation("gtceu", "block/multiblock/cracking_unit")))
                .register();
        BEAM_MIRROR = relayMachine("beam_mirror", "Beam Mirror", BeamMirrorMachine::new,
                Component.literal("§eBeam Redirector"),
                Component.literal("§7Passes a beam on unchanged in a new direction. Needs no power"),
                Component.literal("§7Small shape (3 x 5 x 5): turns the beam §eupward"),
                Component.literal("§7Tall shape (3 x 6 x 5): sends it §eback§7 the way it came, four blocks higher"),
                Component.literal("§7It turns its two beam hatches the right way round itself"),
                Component.literal("§8Ported from GT New Horizons"))
                .pattern(definition -> mirrorPattern(1))
                .shapeInfos(definition -> GTAAGTNHMachines.variantShapes(mirrorPattern(1), mirrorPattern(2)))
                .register();

        BEAM_SPLITTER = relayMachine("beam_splitter", "Beam Splitter", BeamSplitterMachine::new,
                Component.literal("§eBeam Divider"),
                Component.literal("§7Shares one beam between its four §eFiltered Beam Output Hatches"),
                Component.literal("§7Every hatch that passes the beam's particle gets an equal part of the amount"),
                Component.literal("§7Energy and focus stay as they are. Needs no power"),
                Component.literal("§79 x 3 x 9. §8Ported from GT New Horizons"))
                .pattern(definition -> relay(SPLITTER, BEAM_SPLITTER, abilities(GTAAMachines.BEAM_FILTERED_OUTPUT_ABILITY)).build())
                .register();

        BEAM_STABILIZER = relayMachine("beam_stabilizer", "Beam Stabilizer", BeamStabilizerMachine::new,
                Component.literal("§eBeam Buffer"),
                Component.literal("§7Stores the particles of one beam (up to §b100,000§7) and lets them out at a steady amount"),
                Component.literal("§7Set the amount in the controller; hold shift for steps ten times as big"),
                Component.literal("§7One particle at one energy at a time: another beam is only taken once the store is empty"),
                Component.literal("§7Needs no power"),
                Component.literal("§77 x 7 x 11. §8Ported from GT New Horizons"))
                .pattern(definition -> relay(STABILIZER, BEAM_STABILIZER, abilities(GTAAMachines.BEAM_OUTPUT_ABILITY)).build())
                .register();

        BEAM_CRAFTER = REGISTRATE
                .multiblock("beam_crafter", BeamCrafterMachine::new)
                .langValue("Beam Crafter")
                .rotationState(RotationState.NON_Y_AXIS)
                .recipeType(GTAARecipeTypes.BEAM_CRAFTER)
                .recipeModifier(BeamCrafterMachine::recipeModifier)
                .tooltips(
                        Component.literal("§eParticle Assembler"),
                        Component.literal("§7Every particle that reaches its two beam hatches goes into a buffer for its kind"),
                        Component.literal("§7(up to §b2,000,000,000§7 each); energy and focus do not matter"),
                        Component.literal("§7A recipe needs set amounts of two particles and moves on as fast as the buffers feed it"),
                        Component.literal("§7It starts on items and fluids alone and waits for the beam, still drawing power"),
                        Component.literal("§7Up to §e1,024§7 at once. No overclocking"),
                        Component.literal("§717 x 5 x 11. Any tiered glass. §8Ported from GT New Horizons"))
                .appearanceBlock(GTAABlocks.SHIELDED_ACCELERATOR_CASING)
                .pattern(definition -> aisles(CRAFTER)
                        .where('~', controller(blocks(definition.get())))
                        .where('B', blocks(GTAABlocks.SHIELDED_ACCELERATOR_CASING.get())
                                .or(abilities(PartAbility.INPUT_ENERGY).setMinGlobalLimited(1).setPreviewCount(1))
                                .or(abilities(PartAbility.INPUT_LASER))
                                .or(abilities(PartAbility.IMPORT_ITEMS).setPreviewCount(1))
                                .or(abilities(PartAbility.IMPORT_FLUIDS).setPreviewCount(1))
                                .or(abilities(PartAbility.EXPORT_ITEMS).setPreviewCount(1))
                                .or(abilities(PartAbility.EXPORT_FLUIDS).setPreviewCount(1))
                                .or(abilities(PartAbility.MAINTENANCE).setMaxGlobalLimited(1)))
                        .where('A', glass(0))
                        .where('C', abilities(GTAAMachines.BEAM_INPUT_ABILITY))
                        .where('D', blocks(GTBlocks.CASING_GRATE.get()))
                        .where(' ', any())
                        .build())
                .modelProperty(GTMachineModelProperties.RECIPE_LOGIC_STATUS, RecipeLogic.Status.IDLE)
                .model(createWorkableCasingMachineModel(GTAA.id("block/beamline/shielded_accelerator"), GTAA.id("block/multiblock/beam_crafter")))
                .register();
        LARGE_HADRON_COLLIDER = REGISTRATE
                .multiblock("large_hadron_collider", LargeHadronColliderMachine::new)
                .langValue("Large Hadron Collider")
                .rotationState(RotationState.NON_Y_AXIS)
                .recipeType(GTAARecipeTypes.LARGE_HADRON_COLLIDER)
                .tooltips(
                        Component.literal("§eParticle Collider"),
                        Component.literal("§bAccelerator§7: takes a beam of charged particles into the ring; each second is one cycle"),
                        Component.literal("§7Below the target energy a cycle adds energy (§a0.1 eV per EU§7); above it, it multiplies the amount by §b1.3"),
                        Component.literal("§7(past 15,000 only by the gain to the power 0.5; 0.7 with Quark-Gluon Plasma, 0.9 with Molten Magmatter)"),
                        Component.literal("§7A cycle costs §e1 A UV x amount x (cycle number)²§7 each tick. Up to §a1 TeV§7 per particle"),
                        Component.literal("§dCollider§7: after the set cycles the beam collides with itself at twice its energy"),
                        Component.literal("§7Each filtered output hatch of each module gives one of its force's particles whose rest mass"),
                        Component.literal("§7the collision energy reaches. Modules: §eCMS§7 (electromagnetic), §eATLAS§7 (weak), §eALICE§7 (strong), §eLHCb§7 (gravity)"),
                        Component.literal("§7A booster starts the run at full energy for 1 L per particle each cycle"),
                        Component.literal("§7The input beam must not change during a run. Exactly one energy or laser hatch"),
                        Component.literal("§7109 x 13 x 122 without modules; any of the four modules may be left out"),
                        Component.literal("§8Ported from GT New Horizons"))
                .appearanceBlock(GTAABlocks.COLLIDER_CASING)
                .pattern(definition -> lhcPattern(0))
                .shapeInfos(definition -> GTAAGTNHMachines.variantShapes(lhcPattern(0), lhcPattern(15)))
                .modelProperty(GTMachineModelProperties.RECIPE_LOGIC_STATUS, RecipeLogic.Status.IDLE)
                .model(createWorkableCasingMachineModel(GTAA.id("block/beamline/collider_casing"), GTAA.id("block/multiblock/large_hadron_collider")))
                .register();
    }
}
