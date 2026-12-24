# GregTech Apex Additions

[![Discord](https://img.shields.io/badge/Discord-Nation%20of%20Awesome-5865F2?logo=discord&logoColor=white)](https://discord.gg/a8VRt3jmuT)

GTNH-style late-game multiblocks, systems and progression for **GregTech CEu Modern** (Minecraft 1.20.1, Forge).
Made for the [Apex Ascension](https://www.curseforge.com/minecraft/modpacks/apex-ascension) modpack, but every
machine is a real Java multiblock, so any GTCEu pack can use it. Recipes are normal GT recipes, so packs can change
them with KubeJS. Machines that need another mod (Draconic Evolution, Mystical Agriculture, Blood Magic, Botania, AE2,
the Aether) only get their recipes when that mod is installed.

## Multiblocks

| Machine | Tier | Kind | Notes |
| --- | --- | --- | --- |
| Hero Fabricator | MV | Assembly |  |
| Mystical Cultivation Array | LV | Farming | Needs Mystical Agriculture; tiered soil and glass, fixed hatch layout, up to 2 Seed Hatches (16-50 seed types, 256 each), ME Output Bus support |
| Extreme Entity Crusher | MV | Farming | Mob farm from a spawn egg or Hostile Neural Networks data model (tier = bonus loot); hostile mobs roll infernal like in the world, Rare / Ultra / Infernal Sigils make every mob infernal with better rank odds |
| Industrial Rock Breaker | MV | Processing | GT++: cobble / stone / obsidian / basalt / deepslate / netherrack / end stone by circuit, 8 parallels per tier |
| Industrial Maceration Stack | EV | Processing | GT++: macerator, 2 parallels per voltage tier, 60% faster |
| Library of Ruina | IV | Farming |  |
| Bloody Hell | IV | Magic |  |
| Alfheim Teleportation Array | IV | Magic |  |
| Component Assembly Line | IV | Assembly | Tiered casings, makes GT components in bulk |
| Large Naquadah Reactor | IV | Power | Burns the naquadah, uranium, thorium and plutonium liquid fuels |
| Extreme Craft Center | IV | Automation |  |
| Nether Interface | IV | Processing |  |
| Silicon Rock Synthesizer | IV | Processing |  |
| Amazon Warehousing Depot | IV | Processing | GT++: packer, 16 parallels per voltage tier, +100% speed per Item Pipe Casing tier |
| Industrial Wire Factory | IV | Processing | GT++: wiremill, 4 parallels per voltage tier, +50% speed per Item Pipe Casing tier |
| Zhuhai - Fishing Port | IV | Farming | GT++: fishes in its own pond (circuit 14 fish, 15 junk, 16 treasure) |
| Architecture Fabricator | IV | Automation | Needs RE:Architecture Craft: mass-produces its shapes and Chipped variants from any block, by pattern from an ME Pattern Buffer; one recipe viewer page per shape |
| Circuit Assembly Line | LuV | Assembly | GTNH: imprinted to one circuit (4 parallels per slice) or Circuit Assembler mode; perfect overclocks |
| Draconic Fusion Crafting | LuV | Magic | Needs Draconic Evolution; tiered DE cores |
| Lightning Spire | LuV | Power | After Twist Space Technology: up to 512 Spire Lightning Rods, 28M EU per rod every 12.8 s; coolant + molten iron per strike |
| Laser Meteor Miner | LuV | Processing |  |
| General Ore Processing Factory | LuV | Processing |  |
| Matter Fabricator | ZPM | Processing |  |
| Exothermic Hearth | ZPM | Processing |  |
| Mega Distillation Tower | ZPM | Processing |  |
| Eden Garden | ZPM | Farming |  |
| Spinmatron-2737 | UV | Processing |  |
| Electric Implosion Compressor | UV | Processing | GTNH: implosion recipes without explosives; containment block = 1-256 parallels |
| Nanochip Assembly Complex | UV | Assembly | GTNH 2.9 (condensed): all circuit recipes; 9 roof modules unlock circuit families, 32 parallels each |
| Integrated Assembly Matrix | UV | Assembly |  |
| Naquadah Fuel Refinery | UV | Power | Makes Naquadah Based Liquid Fuel MkI-VI |
| Space Elevator | UHV | Space | Motors MK-I to V, extendable to 24 modules, cable and climber render |
| Quantum Force Transformer | UHV | Processing | Tiered manipulators and shielding |
| Pseudostable Black Hole Containment Field | UHV | Processing | GTNH 2.9 Black Hole Compressor: compressor + Avaritia neutronium compressor, black hole stability / spacetime |
| Miracle Top | UHV | Assembly | TST: circuit assembler, 2-16 rings, 128 parallels and +400% speed per ring |
| Super Water Purifier | UHV | Processing |  |
| Singularity Data Hub | UHV | Automation |  |
| Crystalline Infinitier | UHV | Processing |  |
| Fuel Refining Complex | UHV | Power | After GT Not Leisure: bulk Naquadah Fuel MkI-MkVI from light / heavy naquadah fuel + atomic separation catalyst; heating coils (EBF heat) + Field Restriction Coils |
| SASS (Antimatter Forge) | UEV | Power |Antimatter Forge with GoodGenerator's animated antimatter core render |
| SLAM (Antimatter Generator) | UEV | Power |Antimatter generator: antimatter + one matter (Molten Copper, Superconductor Base UIV / UMV) in its 2 fluid hatches, burst every 5 s; screwdriver for wireless mode (GTM Things, UMV base, capped by hatch capacity, ignores the wireless rate limit); full burst readout in the UI. GTAA makes the UIV / UMV base fluids in the EBF |
| DTPF Prototype MK-II | UEV | Processing | TST: runs DTPF recipes, up to 75% catalyst discount after 24 h of running |
| Micro SpaceTime Fabricatorio | UIV | Processing |  |
| Strange Matter Aggregator | UIV | Power |  |
| Mass Fabricator Genesis | UIV | Processing |  |
| Divine Isa Forge | UXV | Processing |  |
| Real Annihilation Generator | UXV | Power |  |
| Source Chamber | ZPM | Beamline |  |
| Linear Accelerator | ZPM | Beamline |  |
| Synchrotron | ZPM | Beamline |  |
| Target Chamber | ZPM | Beamline |  |
| Beam Mirror | UEV | Beamline |  |
| Beam Splitter | UHV | Beamline |  |
| Beam Stabilizer | UEV | Beamline |  |
| Beam Crafter | UHV | Beamline |  |
| Large Hadron Collider | UIV | Beamline |  |
| Recipe Chain Validation Prototype | UV | Automation |  |
| Bottled Chaos | UHV | Automation |  |
| Water Purification Plant | UV | Processing |Clarifier, Ozonation, Flocculation, pH Neutralization, Plasma Heater, UV Treatment, Degasser, Baryonic Perfection; Grade 1-8 purified water (GTCA's when installed) |
| Neutronium Wire Cutter | UHV | Processing |  |
| Kerr-Newman Homogenizer | UIV | Processing |  |
| Eye of Harmony Injector | UXV | Automation |  |
| Dyson Sphere Module Launch Site | UIV | Power | Launches Dyson Swarm Modules |
| Dyson Sphere Ray Receiving Station | UIV | Power |  |
| Bose-Einstein Condensate Entanglement Apparatus | UXV | Processing |  |
| Bose-Einstein Condensate Containment Field | UXV | Processing |  |
| Bose-Einstein Condensate Observation Array | UXV | Processing |  |
| Bose-Einstein Condensate Teleportation Node | UXV | Processing |  |
| Maxwell Gate | UXV | Processing |  |
| Mega Wiremill | UEV | Processing |  |
| Engraving Laser Plant | UEV | Processing |  |
| Integrated Assembly Facility | UIV | Processing |  |
| Aetron Pressor | UEV | Processing |  |
| Heavy Rolling | UEV | Processing |  |
| Superconducting Magnetic Presser | UEV | Processing |  |
| Field Forge Press | UEV | Processing |  |
| High Energy Laser Lathe | UEV | Processing |  |
| Gemini Containment System | UEV | Processing |  |
| Mega Canner | UEV | Processing |  |
| Phase Change Cube | UIV | Processing |  |
| Extreme Electric Furnace | UEV | Processing |  |
| Magnetic Energy Reaction Furnace | UEV | Processing |  |
| Giant Electrochemical Workstation | UEV | Processing |  |
| Superconducting Electromagnetism | UEV | Processing |  |
| Smart Sifting Hub | UEV | Processing |  |
| Mega Bath Tank | UEV | Processing |  |
| Mega Brewer | UEV | Processing |  |
| Molten Core | UEV | Processing |  |
| Compound Distillation Fractionator | UEV | Processing |  |
| Nano Phagocytosis Plant | UEV | Processing |  |
| Vortex Matter Centrifuge | UEV | Processing |  |
| Chemical Complex | UEV | Processing |  |
| Cracker Hub | UEV | Processing |  |
| Compound Extreme Cooling Unit | UEV | Processing |  |
| Crystal Builder | UIV | Processing |  |
| Horizontal Compressor | UIV | Processing |  |
| Elven Workshop | EV | Magic | Only with Botania. Twist Space Technology: Terrasteel and mana infusions, and Botania's runes |
| Mega Apiary | LuV | Farming | Only with Forestry. kubatech: one bee queen per LuV amp, each 64x as fast |
| Blood Soul Sacrificial Array | UV | Magic | Only with Blood Magic. GT Not Leisure: Blood Altar, Alchemy Table and meteor recipes for LP, no EU |
| Fusion Reactor Computer MK IV / MK V | UHV / UEV | Power | GTCEu's fusion ring with GTNH energy buffers (320M / 1.28B EU per hatch) and perfect overclocks |
| Compact Fusion Computer MK I-V | LuV-UEV | Power | GoodGenerator's compact fusion, one controller per tier |
| Hyper / Advanced Hyper Naquadah Reactor | UHV / UIV | Power | After GT Not Leisure: naquadah fuel + catalyst reactions with a fixed EU/t per parallel (UV for MkI + hydrogen up to 64x MAX for MkVI + quark-gluon plasma); 4 / 16 parallels, x4 with Naquadah Gas / SpaceTime boost (plus x8 / x16 power, x4 speed) |
| Space Assembler Module Mk-I / II / III | UHV / UIV / UXV | Space | Space Elevator module |
| Space Mining Module Mk-I / II / III | UV-UXV | Space | Space Elevator module |
| Space Pumping Module Mk-I / II / III | UV-UXV | Space | Space Elevator module |
| Resource Collection Module | UIV | Space | Space Elevator module |
| Space Drill MK-123 | UXV | Space | Space Elevator module |

Most machines have a page in the in-game guide ([Apex Guide](https://github.com/OMNICROX/ApexGuide)).

## Systems and items

- **Nether mobs**: GT++'s Staballoy Construct (a golem of depleted uranium) and Infected Zealot (a sick blaze). Both work
  in the Extreme Entity Crusher.
- **Time in a Bottle and Eternity Bottle**: ported from NH-Utilities. The bottle collects time while you carry it
  and spends it to run a block 4x to 128x as fast; GregTech machines gain recipe progress directly. The Eternity
  Bottle (UV) never runs out, and both work from a dispenser.
- **Stargate Journey**: a data pack inside the jar turns its recipes off and makes its planets Ad Astra destinations
  (Milky Way worlds: tier 5 rocket, Pegasus worlds: tier 6). Built by `tools/gen_apex_stargate_pack.py`.
- **Infernal mobs** (GT New Horizons parity): 1 in 20 hostile spawns rolls 2-5 of the 27 classic modifiers
  (1 in 10 of those 5-10, 1 in 7 of those 8-15); blazes, ghasts, magma cubes and witches always do. Rank by count:
  Rare / Ultra / Infernal. Health = base x modifiers x 1.8. Look at one for its boss bar (title + modifier list);
  they trail spell particles and drop 25 xp plus one enchanted item per 5 modifiers. Ender, Lifesteal, Ninja,
  Rust and Sticky are off like in GTNH. Config: `gtapexadditions-infernal.toml`. Ops:
  `/gtapexadditions infernal rare|ultra|infernal` or `... infernal mods Choke Storm Vengeance`.
- **GT crops**: 125 CropsNH-style GregTech material crops (Mystical Customization files in `tools/mysticalcustomization`).
  Seeds come only from the **Seed Synthesizer** (LV-UHV): 32 blocks of the material at the crop's tier, halving
  per Synthesizer tier above (floor 1/8). 24 essence -> 1 dust in a GT extractor.
- **Machine screens**: GTNH-style screens for GTAA's multiblocks (server config `gui.gtnhScreens`), with a status line
  that says what the machine is doing or why it stopped, a recipe lock, a parts list, statistics, copy/paste of
  settings and alerts when a machine stops.
- **Overview Screen**: an in-world screen block that lists your team's machines and their state; screens placed side by
  side join into one, and it gives a redstone signal while a machine has a problem. CC: Tweaked can read it.
- **Multiblock Configurator**: shift-use a formed controller to swap every coil or tiered casing at once, and hatches
  you carry better versions of. On the Space Elevator it also swaps motors, places module controllers you carry into
  free slots (facing the right way, frame built from your inventory) and upgrades modules to the next Mk.
  Right-click air for a list of your team's machines; its Machine / Parts / Structure tabs show every missing or wrong
  block of a structure. The Remote Access upgrade opens machine screens from across your base (as far as you can see chunks).
- **Forge of the Gods** (GT Nexus Additions): boots on Re-Avaritia's Star Fuel (GTAA makes it from Neutronium Blocks
  in an assembler); Star Fuel also extracts into Raw Star Matter, its second running fuel.
- **Angel Ring**: flight from the Aether (enchanted gravitite, golden feather) and an Extra Utilities angel block.
- **Aether**: aerclouds centrifuge into helium and helium-3; enchanted gravitite doubles Gravi Stars.
- Own animated textures for every GTAA fluid; uses GT Nexus Additions and GTCA materials when those are installed.

## Pack scripts

`tools/kubejs` holds the KubeJS scripts Apex Ascension ships with this mod: Ad Astra
gated by GT tiers (Moon HV, Mars EV, Venus/Mercury IV, Glacio LuV, GT rocket fuel), purified water in high-tier
wafers, Extra Utilities generators off, Botania gated LV-LuV (Orechid and the mana->FE Fluxfield removed), Avaritia neutronium / infinity unified with GregTech's, Tinkers' Avaritia as
the one Avaritia Tinkers material set.

## Requirements
- Minecraft 1.20.1, Forge 47.4+
- GregTech CEu Modern 7.5.3+
- [Apex Lib](https://github.com/OMNICROX/ApexLib) 0.1.0+
- Applied Energistics 2 15.4+
- Optional: [Apex Guide](https://github.com/OMNICROX/ApexGuide) shows the in-game guide pages this mod ships

## Building
```
./gradlew build
```
Needs JDK 17. The jar ends up in `build/libs`. Apex Lib and Apex Guide are downloaded from their GitHub releases
(versions in `gradle.properties`); to build against a local jar instead, put it in `libs/` under its release name,
for example `libs/apexlib-1.20.1-0.1.0.jar`.

## Versions
`main.update.bugfix`: 1.0.0 is a main release, 1.1.0 an update with new content, 1.1.1 bug fixes only. Versions
below 1.0.0 are betas. Every version is a [release](../../releases) with its jar and its changes; all changes are
also in [CHANGELOG.md](CHANGELOG.md).

## License
GPL-3.0-or-later (LGPL-3.0 up to 0.1.0; it moved to the GPL to include ports from GPL-3.0 mods). Ported content keeps its original credits and, for GT-Not-Leisure, its additional terms; see [CREDITS.md](CREDITS.md) and `licenses/`.

## Community
Questions, bug reports, suggestions and the Apex Ascension server all live on the Discord: [join here](https://discord.gg/a8VRt3jmuT).
Bug reports are also welcome as GitHub issues.

## The Apex mods

| Mod | Job |
| --- | --- |
| [Apex Lib](https://github.com/OMNICROX/ApexLib) | Shared code for the mods below. Does nothing on its own. |
| **GregTech Apex Additions** | GregTech content: machines, materials, GTNH-style multiblocks. |
| [Apex Core](https://github.com/OMNICROX/ApexCore) | The pack's own recipe changes and integrations, moved out of KubeJS. |
| [Apex Guide](https://github.com/OMNICROX/ApexGuide) | The in-game guidebook. |
| [RE:Architecture Craft](https://github.com/OMNICROX/RE-Architecture-Craft) | ArchitectureCraft, rebuilt: Sawbench shapes for building (Forge, NeoForge, Fabric). |
