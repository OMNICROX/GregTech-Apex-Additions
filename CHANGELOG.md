# Changelog

Versions are `main.update.bugfix`. Newest first.

## 0.2.2

### Added
- **Two new mobs in the Nether:** the **Staballoy Construct**, a golem of depleted uranium with 500 health that can't be
  burned or knocked back, and the **Infected Zealot**, a sick blaze that spits toxic balls. The Construct drops Staballoy ingots,
  the Zealot slimeballs. Both spawn anywhere in the Nether except Warped Forests, and both work in the Extreme Entity
  Crusher (spawn eggs, or data models with Hostile Neural Networks). Common config `mobs.toxicMobsSpawn`.
- **Staballoy**, GT++'s uranium and titanium alloy.
- **Elven Workshop** (EV, with Botania): a shrine of mana glass and pylons around a floating controller. It infuses items
  with mana, Terrasteel included, and engraves Botania's runes.
- **Industrial Apicultural Acclimatiser and Drone Domestication Station**, the Mega Apiary (LuV, with Forestry): one bee
  queen per LuV amp, each working 64 times as fast as in an apiary. Royal Jelly makes them give more.
- **Blood Soul Sacrificial Array** (UV, with Blood Magic): a temple of runes and ritual stones that does the work of the
  Blood Altar, the Alchemy Table and the meteor ritual. It uses no EU, only LP from your soul network.

### Changed
- **Multiblock Structure pages are sorted.** They were one long tab in random order. Now there are 12 tabs by what the
  machine does (Ores, Smelting, Chemistry, Power and so on), from low to high tier, each with a line on what it is for.
  Client config `multiblockPreview.tabPerJob` brings the single tab back.
- **Six creative tabs instead of one:** multiblocks, machines and hatches, casings and blocks, circuits and items,
  materials, fluids.

The three multiblocks only exist while their mod is installed. GTAA still runs without any of them.

## 0.2.1

### Added
- **Machine Control Unit** (IV, 2 x 2 x 3, no power needed): a small multiblock with a live wall of four Overview Screens. It
  switches your team's multiblocks on and off from afar: one by one, all machines of a type, or groups you make yourself.
  A machine you switch off finishes its run first. Its Power page shows what your multiblocks use and make, with a graph of
  the last hour and the biggest users. Common config `controlScreen`.
- **Five screen styles** for the machine screens, the Multiblock Configurator and the Machine Overview: Vanilla Plus,
  GregTech Steel, Apex Night, Phosphor Terminal and Blueprint. Switch them with the button in the bottom left corner
  (client config `guiStyle`, `styleButton`).
- **Overview Screen:** right-click a machine on it to open its page: status and what is wrong, a description, its hatches
  and buses with their contents, and its switch. A setting brings back the old click that only points to the machine.
  The Configurator's Machine Overview has a Control button that opens the same screen.
- **What's wrong?** Press N while you look at a multiblock: the overview opens on it with a plain list of its problems
  (structure, maintenance, power, full outputs, empty inputs).
- **Order missing from ME:** the Configurator's Structure tab counts what a structure still needs, takes what you carry and
  what the linked ME network has in stock, and sends the rest to autocrafting. "Place everything" then builds it from your
  inventory and the network. Needs Applied Energistics 2.
- **Big structure viewer:** the "+" on the Multiblock Structure page opens the machine full screen, with the whole block
  list, a slider for each block group that has tiers, a layer slider, and what fits any block you right-click.

### Changed
- **High-tier pumps, fluid regulators, conveyors and robot arms are faster.** GregTech stopped speeding them up at LuV. From
  ZPM on each tier is now 4x faster again, as in GT New Horizons: pumps and regulators from 262,144 mB/t (ZPM) to
  1,073,741,824 mB/t (OpV), conveyors and robot arms from 32,768 to 134,217,728 items/s. Covers that are already placed keep
  the rate they were set to: raise the number in their screen. Common config `covers.highTierSpeeds` (same value on server
  and clients).

### Fixed
- **Worlds no longer fail to load with "Cannot create a fluidstack from a null fluid"** (GitHub issue #2). It happened when
  another add-on's material had no plasma; the recipes that need that plasma are now left out.
- **Multiblock Structure page:** big block counts no longer spill out of their slot (1.2k, 64k), and a long block list scrolls.
- Compact Fusion Reactors that were switched off while heating up now stop after the run they already paid for.
- A switched-off machine whose last run was lost (structure broken, run stopped) started new runs and took their inputs. It
  now stays off.
- A GregTech machine whose run was stopped partway handed out that run's outputs at once. A stopped run is now lost, as in
  GT New Horizons.
- A machine that ran out of power showed "Switched off" after a reload instead of "Not enough power".
- GregTech's tooltips showed the wrong speed for most conveyors and robot arms (HV and up), and for ZPM pumps and up.

## 0.2.0

### Added
- **EMI:** the Multiblock Structure page now shows in EMI as its own page (GitHub issue #1). It replaces GregTech's
  multiblock page there too (client config `multiblockPreview.hideGregTechPage`).
- **Machine screens:** the bottom line of the terminal always says what the machine is doing: while it runs, the
  recipe with an arrow that fills up and the time left; when it stops, why (waiting for inputs, output full, not enough
  power, voltage too low, switched off, structure incomplete).
- New buttons in the machine screens: **recipe lock** (the machine only runs that recipe and skips the recipe search),
  **circuit** (sets every input bus at once), **statistics** (uptime, items and fluid per minute, average power, graphs
  of the last ten minutes) and **hatches and buses** (what's in each one; click to open it, or outline it in the world).
  Keyboard shortcuts: P power, B batch, V voiding, M mode, L lock, S statistics, H hatches.
- **Multiblock Configurator:**
  - **Structure** tab for multiblocks that aren't formed: every empty spot and wrong block (not just the first one),
    what to bring with how many you have, build, swap the wrong blocks, and outline them all in the world.
  - **Machine** tab: status, recipe, uptime, recipe lock, circuit for every input bus, and copy / paste settings to
    one machine or to every machine of that type within 64 blocks.
  - **Parts** tab: every hatch and bus with its contents; open or outline each one.
  - **Machine overview:** right-click in the air for every multiblock of your team, problems first, with what each is
    doing. Click one to point to it with a beam.
  - **Remote Access** upgrade (Configurator + HV Emitter + HV Sensor + Eye of Ender): opens your machines' screens
    from the overview, within view distance.
- **Overview Screen** (LV assembler, 2 per craft): an in-world screen block. Screens placed side by side join into one
  display up to 8 x 6 blocks. It lists every multiblock of your team with what each is doing, or, placed against a
  controller (or bound to one with the Configurator), shows that one machine large with its recipe, progress and uptime.
  Right-click a row to point to that machine; sneak + right-click for settings (mode, filter, sort, theme, text size).
  Gives a redstone signal from its back while a listed machine has a problem. With CC: Tweaked installed it is also a
  peripheral (`gtaa_overview`: getMachines, getProblems, count, highlight). Costs nothing while nobody is near it.
- **Alerts:** a notice pops up when a multiblock of your team stops for something you have to fix (out of power, output
  full, voltage too low, structure broken). Client config `machineStatus.alerts`.
- New multiblocks from GT++ / GregTech 5 Unofficial (GT New Horizons):
  - **Industrial Maceration Stack** (EV): macerator, 2 parallels per voltage tier, 60% faster.
  - **Amazon Warehousing Depot** (IV): packer, 16 parallels per voltage tier, +100% speed per Item Pipe Casing tier.
  - **Industrial Wire Factory** (IV): wiremill, 4 parallels per voltage tier, +50% speed per Item Pipe Casing tier.
  - **Zhuhai - Fishing Port** (IV): fishes in its own pond (circuit 14 fish, 15 junk, 16 treasure), 2 x (energy tier
    + 1) parallels.
- **Architecture Fabricator** (IV, GTAA's own): mass-produces RE:Architecture Craft shapes and Chipped variants from
  the blocks in its input buses, or per pattern from an ME Pattern Buffer. Built as three fluted,
  twisting spires round a domed workshop on a lit plaza, from LV to IV casings. Its own drafting-sheet screen: a searchable shape
  catalogue drawn in the block it is cutting, a turning 3D view of the picked shape, its output per second, status,
  statistics and parts. JEI / NEI / EMI get one page per shape (cycling through common blocks in JEI) that
  can be moved into an AE2 Pattern Encoding Terminal. Like AE2's facades, looking up any other block in JEI or NEI
  shows its shapes, and looking up a shape shows its page; no recipes are added and the item list stays as it is.
  Needs RE:Architecture Craft.
- New blocks for them: Supply Depot Casing, Wire Factory Casing, Tin / Brass / Electrum / Platinum Item Pipe Casings,
  Aquatic Casing, Stainless Steel Sheetmetal, Steel Bars and the **Fish Trap** (catches fish by itself next to water).
- Every GTAA multiblock can be turned off in `config/gtapexadditions-machines.toml`: it leaves the creative tab and
  the recipe viewers, and its controller recipe is dropped.
- GT New Horizons' look for GregTech's steam-age casings and hulls, with Wrought Iron named Cast Iron as in GTNH
  (client config `looks.gtnhSteamAge`).
- New fluid textures: GTAA's fluids and GregTech's look like what they are (molten metals glow, acids fizz, oils have
  a rainbow film, gases drift, plasmas shine).
- Numbers and voltage tiers in GTAA's tooltips are coloured like GT New Horizons' (client config
  `tooltips.highlightNumbers`).

### Fixed
- Aether ores (bauxite, mica, lithium and topaz veins in holystone) showed the missing-texture pattern instead of
  holystone.
- The Quantum Force Transformer handed out the outputs of a run it voided when it ran out of plasma.
- Chanced outputs of more than one item in GTAA recipes paid out only one.
- In casing-or-hatch spots of some multiblocks any block was accepted.
- The Crystalline Infinitier, Exothermic Hearth and Alfheim Teleportation Array ran their parallels for the power of
  one; they now pay for each parallel and only run as many as their energy hatches can power.
- The Energy Sustainment Matrices and Stabilisation Field Generators of the Bottled Chaos had recipes so close to the
  Field Generators' that GregTech dropped six of the Time Acceleration Field Generator recipes. Each now takes its own
  programmed circuit (10 and 11).
- The Multiblock Configurator's guide page said right-click a controller; it is sneak + right-click.
- GregTech's own multiblock pages are switched off before any recipe viewer loads (when GTAA's page is on). In EMI
  they were built for every multiblock anyway, which cost a lot of memory and load time.

## 0.1.4

### Fixed
- Field Generators: within each voltage band the three tiers had recipes that differed only in how many parts they
  take, so GregTech kept one of them and dropped the other two (18 of the 27 had no working recipe). Each tier in a
  band now takes its own programmed circuit: 1, 2 or 3.

### Changed
- The Real Annihilation Generator, Divine Isa Forge, Micro SpaceTime Fabricatorio and Crystalline Infinitier accept
  GTAA's own Field Generators in their structures, and GregTech: Nexus's of the same name when Nexus is installed, so
  structures already built from Nexus's keep working.
- The Real Annihilation Generator, Micro SpaceTime Fabricatorio and Divine Isa Forge controller recipes ask for GTAA's
  own Field Generators instead of GregTech: Nexus's. The Divine Isa Forge still needs Nexus's Isa Mill, and all three
  still take Nuclear Stars, which are made with GregTech: Nexus's molten Infinity.

## 0.1.3

### Added
- Five casings of GTAA's own, so the multiblocks that were built from GregTech: Nexus casings no longer need Nexus:
  Red Steel Casing, Radiant Naquadah Alloy Casing, Molecular Casing, Dimensionally Transcendent Casing and
  Infinite Spacetime Energy Boundary Casing. Each is made in the Assembler (LV, IV, ZPM, UV and UHV) and gives 2.
  Their textures are the GregTech: New Horizons originals (LGPL-3.0), credited in CREDITS.md.
- 27 Field Generators of GTAA's own (Spacetime Compression, Stabilisation and Time Acceleration, Crude to Gallifreyan),
  the ring blocks of the Strange Matter Aggregator, so it can be built without GregTech: Nexus. Made in the Assembler
  (tiers 0-2 at UHV, 3-5 at UEV, 6-8 at UIV), 2 per craft, with the GregTech: New Horizons textures. Nexus's Field
  Generators still work in its rings.

### Changed
- Antimatter, Protomatter, Molten SpaceTime, Spatially Enlarged Fluid, Tachyon Rich Temporal Fluid, Boundless and
  Inactive Cosmic Solder and Prismatic Acid now use GregTech: New Horizons' own animated fluid textures.
- Those multiblocks accept GTAA's casing, and also the GregTech: Nexus casing of the same name when Nexus is
  installed, so structures already built from Nexus casings keep working.
- Their controllers now always show GTAA's casing texture.
- The Crystalline Infinitier and Micro Spacetime Fabricatorio controller recipes now ask for GTAA's Molecular and
  Dimensionally Transcendent Casings.
- Without GregTech: Nexus, these structures used to accept a GregTech casing as a stand-in (for example Fusion Machine Casing
  MK III). They now need GTAA's casing: if you built one that way, swap those blocks for the new casing.

### Fixed
- Missing (purple and black) textures when GTAA was installed without Athena or GregTech: Nexus, on 23 glass blocks
  (the reinforced borosilicate glasses, Terra, Gaia, Hawking, PUR and others) and on 19 multiblock controllers
  (Divine Isa Forge, Crystal Builder, Hyper Naquadah Reactor and more). GTAA now works on its own, and Athena and
  GregTech: Nexus are both optional:
  - Without Athena the glass uses its plain texture. With Athena installed, connected glass switches on by itself.
  - The controllers use GTAA's own casing textures, with or without Nexus.
- The Strange Matter Aggregator could be crafted without GregTech: Nexus but never built or run: its rings needed
  Nexus's Field Generators and every maintenance fluid came from Nexus. It now uses GTAA's Field Generators, and
  without Nexus it runs on GTAA's Molten SpaceTime.
- Strange Matter Aggregator: the two input slots beside the controller take a bus or a hatch, so it forms whichever way
  round it is built.
- Laser Meteor Miner did not form with GregTech's Tempered Glass (the glass its own preview shows). It now takes
  GregTech's tempered, laminated and fusion glass, GTAA's glass and any other glass.
- Guide: the Extreme Entity Crusher page now says bosses can be farmed from their own data model (up to 16 at once),
  matching how the machine works since 0.1.2. The guide pages for these multiblocks now show GTAA's casings.

## 0.1.2
New
- Matter Fabricator: real recipes that show in NEI/JEI. Ingots, gems and blocks become AE2 Matter Balls (circuit 1) or
  UU Matter Amplifier (circuit 2), and 1,000 Matter Balls become an AE2 Singularity (circuit 3).
- Matter Fabricator: a second mode runs Avaritia's singularity compressor recipes at UV.
- Mass Fabricator Genesis runs both Matter Fabricator modes, 4x faster and with 64 extra parallels on top of its
  Parallel Hatches.
- Extreme Entity Crusher farms bosses, when the boss comes from its own Hostile Neural Networks data model (spawn eggs
  still won't work). Up to 16 at once, and bosses never roll as infernal.

Changed
- Draconic Fusion Crafting can be built at LuV: Background Radiation Absorbent Casings are an LuV assembler recipe
  (was UHV), and the controller takes superconducting coils instead of ZPM fusion coils.

Fixed
- Multiblock preview tooltips show with NEI Rewrite 1.4.0 (NEI hides every other tooltip while its recipe window is
  open, so the preview hands its tooltip to NEI there).

## 0.1.1
- The Eternity Bottle shows its starry texture in the hand, on the ground and in item frames. With Re-Avaritia
  installed it was a dark blank there; the cosmic look is kept in inventories and the hotbar.

## 0.1.0
First public version. See the [README](README.md) for the full list of machines and systems.
- GTNH-style late-game multiblocks for GregTech CEu Modern: Fusion MK IV / V, compact fusion, naquadah reactors and
  fuel refining, antimatter (SASS / SLAM), Space Elevator with its modules, Dyson Sphere launch site, Component and
  Circuit Assembly Lines, Nanochip Assembly Complex, water purification, and more.
- Machines for other mods when they are installed: Draconic Fusion Crafting, Mystical Cultivation Array, Bloody Hell,
  Alfheim Teleportation Array, Hero Fabricator.
- Infernal mobs, GT crops, the Multiblock Configurator.
- Cosmic and Transcendent circuit lines.
- Time in a Bottle and Eternity Bottle, ported from NH-Utilities.
- A guide for [Apex Guide](https://github.com/OMNICROX/ApexGuide); new players get the quest book on first join.
