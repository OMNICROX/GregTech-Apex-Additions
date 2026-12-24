# Credits

GregTech Apex Additions is licensed under the **GNU GPL-3.0-or-later** (see `LICENSE`). It was LGPL-3.0 up to 0.1.0 and
moved to GPL-3.0 to include ports from Twist Space Technology and 123Technology, which are GPL-3.0 (LGPL-3.0 code
from GT5-Unofficial and others may be redistributed under the GPL).

Several machines are ports of machines from **GT5-Unofficial / GT New Horizons**
(https://github.com/GTNewHorizons/GT5-Unofficial, LGPL-3.0). Their logic, numbers and structures are
re-implemented for GregTech CEu Modern; textures marked below are taken from that repository.

| GTAA content | Original (GT5-Unofficial) | Original authors / license |
| --- | --- | --- |
| Fusion Reactor MK IV / MK V, Fusion Casing MK IV/V, Advanced/Ultimate Fusion Coil textures | GT++ `MTEAdvFusionMk4`, `MTEAdvFusionMk5`, `miscutils` casing textures | GT++ (Alkalus & GTNH team), LGPL-3.0 via GT5-Unofficial |
| Compact Fusion Computer MK I-V | GoodGenerator `MTELargeFusionComputer1-5` | GlodBlock, MIT (`licenses/GoodGenerator-MIT.txt`) |
| SASS / SLAM antimatter, Antimatter Hatch, antimatter casing textures | GoodGenerator `AntimatterForge`, `AntimatterGenerator` | GlodBlock / GTNH team, MIT + LGPL-3.0 |
| Draconic Fusion Crafter | KubaTech `MTEDEFusionCrafter` | kuba6000 / GTNH team, LGPL-3.0 via GT5-Unofficial |
| Space Elevator, Space Assembler modules, cable + climber render, elevator textures and climber model | GTNH-Intergalactic (minecraft7771, BlueWeabo; design Sampsa, Jimbno, Adam, Baunti) | Johann Bernhardt, MIT (`licenses/GTNH-Intergalactic-MIT.txt`) |

Texture credit from GT5-Unofficial: Jimbno (UU-Tex contributions to the GTNH base pack) and the GTNH texture
artists. GTAA does **not** use the separate UU-Tex resource pack.

Built on [GregTech CEu Modern](https://github.com/GregTechCEu/GregTech-Modern) (LGPL-3.0).

## GT5-Unofficial machines (LGPL-3.0)

| Exothermic Hearth | GT5-Unofficial `MTEExothermicHearth` (structure, numbers; molten Blaze replaces Blazing Pyrotheum) |
| Spinmatron-2737 | GT5-Unofficial `MTESpinmatron` (standard mode; Diesel replaces Kerosene) |
| --- | --- |

## Twist Space Technology and 123Technology

Machines ported from these GTNH addons are re-implemented for GregTech CEu Modern; their structures, numbers and
marked textures follow the originals.

| GTAA content | Original | Original authors / license |
| --- | --- | --- |
| Silicon Rock Synthesizer | TST `TST_MegaStoneBreaker` | Nxer and contributors, GPL-3.0 |
| Super Water Purifier | TST `TST_SuperWaterPurifier` | Nxer and contributors, GPL-3.0 |
| Miracle Top | TST `GT_TileEntity_MiracleTop` | Nxer and contributors, GPL-3.0 |
| Extreme Craft Center | TST `TST_MegaCraftingCenter` | Shordinger (author), Nxer (maintainer), GPL-3.0 |
| Crystalline Infinitier | TST `GTCM_CrystallineInfinitier` | Nxer and contributors, GPL-3.0 |
| General Ore Processing Factory | TST `TST_OreProcessingFactory` | Nxer and contributors, GPL-3.0 |
| Integrated Assembly Matrix | TST `TST_IntegratedAssemblyMatrix` | Nxer and contributors, GPL-3.0 |
| Nether Interface | TST `TST_NetherInterface` (outputs remade for vanilla nether items) | Nxer and contributors, GPL-3.0 |
| Micro SpaceTime Fabricatorio | TST `TST_MicroSpaceTimeFabricatorio` | Nxer and contributors, GPL-3.0 |
| Bloody Hell | TST `TST_BloodyHell` (Blood Magic 1.20 altar / alchemy table / array recipes) | Taskeren, Goderium, GPL-3.0 |
| Laser Meteor Miner | TST `TST_LaserMeteorMiner` (mines Blood Magic 1.20 meteors) | Totto, GPL-3.0 |
| Strange Matter Aggregator | TST `TST_StrangeMatterAggregator` (adapted: breeds GTAA antimatter) | Nxer and contributors, GPL-3.0 |
| Mass Fabricator Genesis | TST `MM_MassFabricatorGenesis` (parallel hatches for the modular controllers) | Nxer and contributors, GPL-3.0 |
| Dyson Sphere Module Launch Site, Dyson Sphere Ray Receiving Station, the Dyson Sphere data (sails, nodes, power points, sail decay), star system / planet coefficients, Solar Sail, Dyson Sphere Frame Component, Small Launch Vehicle (+ Empty), Critical Photon, Stellar Construction Frame Material, Gravitational Lens, Antimatter, Antimatter Fuel Rod, Strange Annihilation Fuel Rod, Core Element, Energy Shard, Matter Recombinator, Quantum Inversion recipes, the Strange Matter Aggregator's fuel-rod recipe, and their recipes | TST `TST_DSPLauncher`, `TST_DSPReceiver`, `DSP_DataCell`, `DSP_SolarSailDecreaser`, `DSP_Galaxy`, `DSP_Planet`, `DSPRecipePool`; item textures `MetaItem01/9-14,16-18,25,27-29.png`; controller overlay GT5U `OVERLAY_DTPF`/`OVERLAY_FUSION1_GLOW` | Nxer and contributors, GPL-3.0 (GT5U overlays: GregTech 5 Unofficial, LGPL-3.0) |
| Divine Isa Forge | 123Technology `OTEMegaIsaForge` (runs the IsaMill lists and the Space Assembler) | newmaa / CallmeSHaobe and contributors, GPL-3.0 |
| (filled in as machines are ported) | 123Technology (https://github.com/CallmeSHaobe/123Technology) | CallmeSHaobe and contributors, GPL-3.0 |


## GT-Not-Leisure

Contains code from GT-Not-Leisure (https://github.com/GTNotLeisure/GT-Not-Leisure), GPL-3.0 with additional terms
under section 7(b): **Based on code from GT-Not-Leisure. Original project authors include HFstudio, LineBroke and other
contributors.** The additional terms are shipped in `licenses/GT-Not-Leisure/` (also inside the jar), and each ported
machine keeps its original author line in its tooltip. Ported files carry the note "This file is subject to the
additional terms in LICENSE-ADDITIONAL-TERMS.md".

| GTAA content | Original | Author line kept |
| --- | --- | --- |
| Alfheim Teleportation Array | GTNL `TeleportationArrayToAlfheim` | GT Not Leisure: 年轮新城计划 by 咸到老时变成鱼 |
| Draconic Fusion Crafting | GTNL `DraconicFusionCrafting` | GT Not Leisure: 年轮新城计划 by 咸到老时变成鱼 |
| Matter Fabricator | GTNL `MatterFabricator` | GT Not Leisure: 犰狳重工 GT-Odyssey |
| Neutronium Wire Cutter | GTNL `NeutroniumWireCutting` (structure, numbers, casing textures `meta_casing/2,4,5`) | GT Not Leisure: 犰狳重工 GT-Odyssey |
| GT-Not-Leisure endgame line: Mega Wiremill, Engraving Laser Plant, Integrated Assembly Facility, Aetron Pressor, Heavy Rolling, Superconducting Magnetic Presser, Field Forge Press, High Energy Laser Lathe, Gemini Containment System, Mega Canner, Phase Change Cube, Extreme Electric Furnace, Magnetic Energy Reaction Furnace, Giant Electrochemical Workstation, Superconducting Electromagnetism, Smart Sifting Hub, Mega Bath Tank, Mega Brewer, Molten Core, Compound Distillation Fractionator, Nano Phagocytosis Plant, Vortex Matter Centrifuge, Chemical Complex, Cracker Hub, Compound Extreme Cooling Unit, Crystal Builder, Horizontal Compressor | GTNL classes of the same names in `common/machine/multiblock/wireless` (structures from `multiblock/*.mb`, wireless-machine numbers and each machine's coil / glass / casing / voltage bonus); casing textures `meta_casing/6, 7, 8, 19` (Laser Cooling, Antifreeze Heatproof, Molybdenum Disilicide Coil, Chemically Resistant) | GT Not Leisure: 犰狳重工 GT-Odyssey |
| Kerr-Newman Homogenizer | GTNL `KerrNewmanHomogenizer` (structure, wireless-machine numbers) | GT Not Leisure: 犰狳重工 GT-Odyssey |
| Eye of Harmony Injector | GTNL `EyeOfHarmonyInjector` (structure, linking, auto fill amounts) | GT Not Leisure ("Love from Korosensei") |
| Eden Garden | GTNL `EdenGarden` (runs GTNA's greenhouse list) | GT Not Leisure X 伊甸生态园 by 荻角 |
| Real · Annihilation Generator | GTNL `RealArtificialStar` (burns GTAA antimatter) | GT Not Leisure: Structural Replacement Plan |
| Library of Ruina | GTNL `LibraryOfRuina` (boss trophies instead of GTNL's books) | GT Not Leisure: 年轮新城计划 by 咸到老时变成鱼 |
| Singularity Data Hub | GTNL `SingularityDataHub` (controller mounted as AE2 storage instead of a vault port hatch) | GT Not Leisure: 年轮新城计划 by 咸到老时变成鱼 |

## Textures from GT5-Unofficial (LGPL-3.0)

- `item/nuclear_star.png` - GT5-Unofficial `gt.metaitem.03/230.png` (Nuclear Star).
- `item/max_universal_circuit.png` - redrawn from Extended Features' OpV universal circuit, red "MA" lettering.

## Casings shared with GT: Nexus (2026-12-12)

GTAA has its own Molecular, Red Steel, Radiant Naquadah Alloy, Dimensionally Transcendent and Infinite Spacetime Energy
Boundary Casings and its own 27 Field Generators (Spacetime Compression, Stabilisation, Time Acceleration, tiers 0-8),
so its multiblocks work without GT: Nexus (structures also accept the Nexus blocks). The textures are
GT: New Horizons' originals from GT5-Unofficial (https://github.com/GTNewHorizons/GT5-Unofficial, LGPL-3.0), unchanged:

| GTAA texture | GT5-Unofficial file |
|---|---|
| `casing/molecular_casing` | `gregtech/textures/blocks/iconsets/EM_CASING.png` (TecTech Molecular Casing) |
| `casing/red_steel_casing` | `miscutils/textures/blocks/TileEntities/MACHINE_CASING_STABLE_RED_STEEL.png` (GT++ Thermal Processing Casing) |
| `casing/radiant_naquadah_alloy_casing` | `gregtech/textures/blocks/iconsets/MACHINE_CASING_RADIANT_NAQUADAH_ALLOY.png` |
| `casing/dimensionally_transcendent_casing` | `gregtech/textures/blocks/iconsets/MACHINE_DIM_TRANS_CASING.png` |
| `casing/infinite_spacetime_energy_boundary_casing` | `gregtech/textures/blocks/iconsets/EM_POWER_INFINITE.png` (TecTech) |
| `casing/spacetime_compression_field_generator_tier_0..8` | `gregtech/textures/blocks/iconsets/EM_DIM_0..8.png` (+ `.mcmeta`, TecTech Spacetime Compression Field Generators) |
| `casing/stabilisation_field_generator_tier_0..8` | `gregtech/textures/blocks/iconsets/STABILITY_CASING_0..8.png` (+ `.mcmeta`, TecTech Stabilisation Field Generators) |
| `casing/time_acceleration_field_generator_tier_0..8` | `gregtech/textures/blocks/iconsets/EM_FIELD_0..8.png` (+ `.mcmeta`, TecTech Time Acceleration Field Generators) |

## Fluid textures from GT: New Horizons (2026-12-12)

These GTAA fluids use GT: New Horizons' own fluid textures from GT5-Unofficial
(https://github.com/GTNewHorizons/GT5-Unofficial, LGPL-3.0), unchanged, with their animation files
(`gregtech/textures/blocks/fluids/`): Antimatter (`fluid.antimatter`), Protomatter (`fluid.protomatter`), Molten
SpaceTime (`fluid.molten.spacetime`), Spatially Enlarged Fluid (`fluid.spatialfluid`), Tachyon Rich Temporal Fluid
(`fluid.temporalfluid`), Boundless and Inactive Cosmic Solder (`fluid.boundlesscosmicsolder`,
`fluid.inactivecosmicsolder`) and Prismatic Acid (`fluid.fluid.prismaticacid`).

## Textures from GregTech CEu Modern (LGPL-3.0)

- `item/cosmic_*.png`, `item/transcendent_*.png` (circuit board, processor, assembly, computer, mainframe) - the shapes
  of GregTech CEu Modern's wetware circuit textures (`wetware_printed_circuit_board`, `wetware_processor`,
  `wetware_processor_assembly`, `wetware_processor_computer`, `wetware_processor_mainframe`, first frame), recoloured
  and given our own animated core by `tools/textures/apex_circuits.py`. Copies of the five source frames are in
  `tools/textures/gtceu_circuit_shapes/`. (Until 2026-12-02 these items used GT5-Unofficial's textures.)

## Textures from GTOCore (LGPL-3.0)

GT Nexus Addon (gtna) 0.5.2 points the connected textures of some of its casings (Accelerator, Neutronium Stable,
Containment Field Generator, Fusion MK4, ...) at `gtocore:` textures it doesn't ship, so those blocks showed up
magenta. GTAA ships the 30 missing `*_ctm` textures under `assets/gtocore/textures/`, unchanged, from GTOCore
(https://github.com/GregTech-Odyssey/GTOCore, GregTech Odyssey team, LGPL-3.0).

## Bloody Hell casings

- `gore_casing`, `ichor_draconic_block` (animated), `reinforced_stone_brick_casing`: Twist Space Technology
  `MetaBlockCasing02/0, 1` and `MetaBlockCasing01/9` (GPL-3.0).
- `bloody_ichorium_block`, `bloody_thaumium_block`, `bloody_void_block`: GT New Horizons NewHorizonsCoreMod
  `dreamcraft:blockBloody*` (GPL-3.0).

## Tiered borosilicate glass
Textures for the eleven Borosilicate Glass blocks (HV to UXV) come from BartWorks in
[GT5-Unofficial](https://github.com/GTNewHorizons/GT5-Unofficial) (LGPL-3.0); the tier rule (energy hatch no higher
than the glass) follows GT New Horizons.

## Apex Guide
A separate mod, `apex-guide/` (`apexguide`), licensed LGPL-3.0:
- engine forked from [GuideME](https://github.com/AppliedEnergistics/GuideME) 20.1 (LGPL-3.0, shartte and the AE2 team);
- window, navigation tree, home page, bookmarks/history and icon atlas ported from
  [GuideNH](https://github.com/GTNewHorizons/GuideNH) (LGPL-3.0, HFstudio);
- bundles Apache Lucene, SnakeYAML and directory-watcher (Apache-2.0), relocated.

The guide's own pages (written for this pack, `tools/guide/`) list these credits on their first page (index.md,
"Credits") instead of in a footer on every page.

## Maxwell step item textures
| GTAA item | Original | Authors / license |
|---|---|---|
| Space Warper, Concentrated Effort (the UEV Flask art), Proof of Heroes (animation scaled to 64 px) | Twist Space Technology `MetaItem01/1.png`, `MetaItemFlask/9.png`, `ProofOfHeroes.png` | Nxer and contributors, GPL-3.0 |
| Giga Chad Token (animated) | GT5-Unofficial `gt.metaitem.01/416.png` | GTNH team, LGPL-3.0 |

## Beamline (in progress)
| GTAA content | Original | Authors / license |
|---|---|---|
| `common/beamline/Particle`, `BeamInformation` | gtnhlanth `Particle`, `BeamInformation`, `BeamLinePacket` (GT5-Unofficial) | GTNH team, LGPL-3.0 |
| Beam Input / Output Hatch, Beam Pipe, Source Chamber, Linear Accelerator, their recipes, Coolant Delivery Casing, Shielded Accelerator Casing / Glass, Electrode Casing and all textures in `textures/block/beamline/` | gtnhlanth `MTEHatch*Beamline`, `MTEBeamlinePipe`, `MTESourceChamber`, `MTELINAC`, `BeamlineRecipeLoader`, block textures (GT5-Unofficial) | GTNH team, LGPL-3.0 |
| Synchrotron, Target Chamber, photolithographic masks (`common/beamline/Mask`, `photomask_*`), mask intermediates, particle items, Antenna / Niobium Cavity / Focus Manipulator / Focus Holder / Target Receptacle / Target Holder blocks, and the textures in `textures/item/photomask/`, `textures/item/particle/` | gtnhlanth `MTESynchrotron`, `MTETargetChamber`, `MaskList`, `ItemPhotolithographicMask`, `ItemParticle`, `TargetChamberMetadata`, item and block textures (GT5-Unofficial) | GTNH team, LGPL-3.0 |
| Beam Crafter, Beam Mirror, Beam Splitter, Beam Stabilizer, Filtered Beam Output Hatch, `common/beamline/ParticleSet`, Beam Crafter recipes, the controller overlays in `textures/block/multiblock/beam_*`, Unknown Particle (item and texture, from GT++) | `MTEBeamCrafter`, `MTEBeamMirror`, `MTEBeamSplitter`, `MTEBeamStabilizer`, `MTEHatchAdvancedOutputBeamline`, `LHCModule`, `BeamCrafterRecipes`, `OVERLAY_FRONT_BEAM*` textures, `miscutils` particle texture (GT5-Unofficial) | GTNH team, LGPL-3.0 |
| Large Hadron Collider (machine, `structures/lhc.json`, overlays), Collider / CMS / ATLAS / ALICE / LHCb casings, Superconducting Magnet Solenoids, quark catalysts and housing, stable containment units, Pseudo Star, and their textures | `MTELargeHadronCollider`, `LHCStructureString`, `LHCModule`, `LargeHadronColliderRecipes`, `BeamCrafterRecipes`, `gt.metaitem.03` and iconset textures (GT5-Unofficial) | GTNH team, LGPL-3.0 |
| Beamline crafting recipes, Mu-metal, Permalloy, Capillary Exchange, Mu-metal Lattice, the spin-up sound, the Energised Tesseract frames | gtnhlanth `RecipeLoader`, tectech `ResearchStationAssemblyLine`, NewHorizonsCoreMod `AssemblerRecipes` / `AssemblingLineRecipes` / `BeamcraftingRecipes` (GPL-3.0), `LHCSpinUp.ogg`, `WireFrameTesseractRenderer` (GT5-Unofficial) | GTNH team, LGPL-3.0 / GPL-3.0 |

## Casings of the ported GTNH multis (2026-11-29)
The ported multis are built from the same casings as their originals. Blocks that did not exist in the pack were added
with the original textures (`textures/block/casing/`); their recipes (`data/GTAAPortedCasingRecipes`) are Apex's own.

| Block | Texture source | Authors / licence |
|---|---|---|
| Neutronium Pipe Casing, Active Neutronium Casing (animated), Electric Compressor Casing, Compression Pipe Casing, Hearth Casing, Black Plutonium Item Pipe Casing, Processor Machine Casing, Advanced Filter Casing, Chamber Grate, PBI Pipe Casing, Turbine Shaft, Quantum Glass | GT5-Unofficial `gregtech/textures/blocks/iconsets/` (`MACHINE_CASING_PIPE_NEUTRONIUM`, `NEUTRONIUM_ACTIVE_CASING`, `COMPRESSOR_CASING`, `COMPRESSOR_PIPE_CASING[_TOP]`, `MACHINE_CASING_HEARTH_*`, `MACHINE_CASING_ITEM_PIPE_BLACK_PLUTONIUM`, `MACHINE_CASING_PROCESSOR`, `MACHINE_CASING_VENT_T2`, `SPINMATRON_GRATE`, `MACHINE_CASING_PIPE_POLYBENZIMIDAZOLE`, `CASING_REDOX_EV`), `tectech/textures/blocks/blockQuantumGlass` | GTNH team, LGPL-3.0 |
| Advanced Cryogenic Casing, Incoloy-DS Fluid Containment Block, Blast Smelter Heat Containment Coil | GT++ in GT5-Unofficial, `miscutils/textures/blocks/TileEntities/` (`MACHINE_CASING_ADVANCED_CRYOGENIC`, `MACHINE_CASING_FLUID_INCOLOY_DS`, `MACHINE_CASING_FIREBOX_STABALLOY`) | Alkalus and the GTNH team, LGPL-3.0 |
| Dimensionally Stable Casing, Pressure Balanced Casing, Hyper Core, Gaia Glass, Terra Glass, Reinforced Fusion Glass, Reinforced Glowstone Casing | GT-Not-Leisure `sciencenotleisure/textures/blocks/` (`meta_casing/13, 14, 18`, `meta_block_glass/0, 1, 2`, `meta_block_glow/0`) | HFstudio, LineBroke and contributors, GPL-3.0 with the additional terms in `licenses/GT-Not-Leisure/` |
| Mechanically Enhanced Obsidian | Twist Space Technology `MetaBlockCasing02/5.png` | Nxer and contributors, GPL-3.0 |
| High Power Radiation Proof Casing, Load-Bearing Concrete Casing, Cryogenic Cooling Casing, Energy Conduction Glass | Twist Space Technology `MetaBlockCasing01/1.png`, `14.png`, `MetaBlockCasing02/7.png`, `MetaBlockGlass01/0.png` | Nxer and contributors, GPL-3.0 |
| Energy Sustainment Matrix, Stabilisation Field Generator (Bottled Chaos core, five tiers each) | Twist Space Technology `EnergySustainmentMatrix/0-4.png`, `StabilisationFieldGenerator/0-4.png` | Nxer and contributors, GPL-3.0 |
| Containment Field Machine Casing | GT5-Unofficial `MACHINE_CASING_CONTAINMENT_FIELD.png` | GT New Horizons team, LGPL-3.0 |
| Spacetime Altering Casing, Teleportation Casing, Ultimate Molecular Casing, Ultimate Advanced Molecular Casing, Ultimate Containment Field Generator, Tesla Base Casing, Tesla Toroid Casing, IV Superconductor Primary Tesla Windings, Mining Neutronium Casing, Mining Black Plutonium Casing, Infinity Cooled Casing | GT5-Unofficial (TecTech and GregTech) `gregtech/textures/blocks/iconsets/` (`EM_TIMESPACE`, `EM_TELE`, `EM_ULTIMATE_CASING`, `EM_ULTIMATE_FIELD_CASING`, `EM_ULTIMATE_FIELD`, `TM_TESLA_*`, `MACHINE_CASING_MINING_*`, `INFINITY_COOLED_CASING`) | GTNH team, LGPL-3.0 |
| Structural Solar Casing, Thermally Insulated Casing | GT++ in GT5-Unofficial `miscutils/textures/blocks/TileEntities/` (`MACHINE_CASING_STABLE_MARAGINGSTEEL`, `machine_top`) | Alkalus and the GTNH team, LGPL-3.0 |
| Iridium-Reinforced Neutronium Casing, Neutronium Load-Bearing Casing | Twist Space Technology `MetaBlockCasing02/2.png`, `8.png` | Nxer and contributors, GPL-3.0 |

## Bottled Chaos (in progress)
Port of Twist Space Technology's Bottled Chaos (https://github.com/Nxer/Twist-Space-Technology-Mod, GPL-3.0; Nxer and
contributors), commit `655267dc`.

| Here | Original |
|---|---|
| `common/bottledchaos/CredentialModel`, `ModuleStacking` | `BottledChaosRecipeResources.CredentialModel`, `BottledChaosModuleStacking` |
| `BottledChaosCredentialItem`, `BottledChaosMachineModuleItem`, `BottledChaosCapacityBlock` and the textures in `textures/item/bottled_chaos/`, `textures/block/bottled_chaos/` | `ItemBottledChaosCredential`, `ItemBottledChaosMachineModule`, `BottledChaosCapacityBlock`, `textures/items/BottledChaosCredential/`, `.../BottledChaosMachineModule/`, `textures/blocks/BottledChaosCapacity/` |
| `common/bottledchaos/SupportedMachines`, `MachineProfile`, `StructureCatalog`, `Packaging`, `RouteCatalog`, `ChainPlanner`, `RouteProcessor`, `BottledChaosRoutes` | `BottledChaosSupportedMachine`, `BottledChaosMachineParameters`, `BottledChaosStructureCatalog`, `BottledChaosStructurePackaging`, `BottledChaosRecipeCatalog`, `BottledChaosChainPlanner`, `BottledChaosRecipeProcessor`, `BottledChaosOverclock`, `BottledChaosTitaniumRecipes`: the mechanics; machine values and recipes are this pack's |

## Bose-Einstein Condensate (GT5-Unofficial / TecTech)

The BEC system is ported from GT5-Unofficial (LGPL-3.0, GT New Horizons team): `CondensateType`, `NaniteTier`,
`BECFactoryNetwork` routing, `MTEBECGenerator`, `MTEBECStorage`, `MTEBECAssembler`, `MTEBECIONode`, `MTEBECDiode`,
`MTEHatchBEC`, `MTEHatchNanite`, `MTEHatchLoS`, `MTEHatchCondensateDetector`, `MTEHatchNaniteDetector`,
`MTEHatchIONodeController`, `MTEPipeBEC(Block)`, the structures in `BECStructureDefinitions` and the BEC textures.
Code lives in `common/bec`, `common/machine/part/bec`, `common/machine/multiblock/bec`, `data/GTAABecRecipes`.

## Casings added for the GT-Not-Leisure endgame line (2026-11-30)

| GTAA block | Texture source | License |
| --- | --- | --- |
| Data Drive / Assembler / Motor Machine Casing, Mining Osmiridium Casing, Hermetic Casing VIII-X, Basic / Reinforced Photolithographic Framework Casing, MagTech Casing, Laser Containment Casing, Graphite Moderator Casing, Naquadah Reinforced Block, Inconel Reinforced Casing, Molecular Containment Casing | GregTech 5 Unofficial `gregtech/textures/blocks/iconsets/` | LGPL-3.0 |
| Volcanus Casing, Rugged Botmium Machine Casing, Wash Plant Casing (Stable Grisium) | GT++ (in GT5U) `miscutils/textures/blocks/TileEntities/` | GPL-3.0 |
| Speeding Pipe Casing | GoodGenerator (in GT5U) `goodgenerator/textures/blocks/speedingPipe_*` | GPL-3.0 |
| Laser Cooling Casing, Antifreeze Heatproof Machine Casing, Molybdenum Disilicide Coil Block, Chemically Resistant Casing | GT-Not-Leisure `meta_casing/6, 7, 8, 19` | GPL-3.0 with the additional terms in `licenses/GT-Not-Leisure/` |

## Time in a Bottle and Eternity Bottle (from NH-Utilities, GPL-3.0)
Port of the Time Vial and Eternity Vial of [NH-Utilities](https://github.com/Keriils/NH-Utilities) by Keriils
(GPL-3.0) to Minecraft 1.20.1 and GTCEu Modern: the rules and numbers of `TimeVial`, `EternityVial`,
`EntityTimeAccelerator`, `RenderTimeAccelerator` and its GregTech progress acceleration
(`common/timebottle/`, `client/TimeAcceleratorRenderer`), and its textures (`textures/item/time_in_a_bottle.png`,
`eternity_bottle.png`, `eternity_bottle_mask.png`, `textures/entity/time_accelerator/`). NH-Utilities credits Random
Things (lumien) for the notes. The Eternity Bottle's starfield is drawn by Avaritia's cosmic model loader when
Re-Avaritia is installed. Added here: dispenser use, the recipes.

## Mobs and mod multiblocks (0.2.2)

| Content | Source | License |
| --- | --- | --- |
| Staballoy Construct, Infected Zealot (Sick Blaze), their textures, the Staballoy alloy | GT++ `EntityStaballoyConstruct`, `EntitySickBlaze`, `golemStaballoy.png`, `sickBlaze.png` (in GT5-Unofficial) | LGPL-3.0 |
| Elven Workshop (only with Botania): structure, recipe list and yields | TST `GTCM_ElvenWorkshop` | The__Flames (author), Nxer and contributors, GPL-3.0 |
| Blood Soul Sacrificial Array, Rune of Quickness, Crystal Cluster, Blood Lamp, LP Materializer, Life Infuser (only with Blood Magic) | GTNL `BloodSoulSacrificialArray` (structure `multiblock/blood_soul_sacrificial_array.mbs`, three modes, LP discount, parallels), `MeteorRecipeData`, `AssemblyLineRecipes`; Rune of Quickness and Crystal Cluster textures from GT New Horizons' Blood Magic fork (`QuicknessRune`, `ShardCluster`, CC BY 4.0); Blood Lamp, LP Materializer and Life Infuser are own art (GTCEu shapes recoloured) | GT Not Leisure, GPL-3.0 with the additional terms in `licenses/GT-Not-Leisure/` |
| Matter Fabricator Casing texture | GT++ in GT5-Unofficial `miscutils/textures/blocks/TileEntities/` | LGPL-3.0 |
| Mega Apiary ("Industrial Apicultural Acclimatiser and Drone Domestication Station", only with Forestry) | kubatech `MTEMegaIndustrialApiary` (in GT5-Unofficial: structure, logic, numbers, controller recipe); bee finishing chances from GTNH's Forestry fork (`Bee.getFinalChance`). Forestry is only called, nothing of it is copied | LGPL-3.0 |
