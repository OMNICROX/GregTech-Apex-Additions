from pages_core import page

page('dimensions/dimensions-index.md', 'Dimensions', '''
# Dimensions

As in GT New Horizons, each world has its **own ore veins**, so you travel for the metals only it has. Portals and
rockets are how you get there; the ores and the worlds' own materials are why.

| World | How to get there | Why go |
|---|---|---|
| [Nether](nether.md) | Obsidian portal (steam age) | Sulfur, quartz, redstone, saltpeter, blaze rods |
| [Aether](aether.md) | Glowstone frame + water | Aluminium (bauxite), lithium, mica, topaz; gravitite, zanite |
| [Twilight Forest](twilight-forest.md) | Portal lit with an **HV Field Generator** | Sapphire and olivine (only here), nickel, molybdenum, galena; boss trophies |
| [Undergarden](undergarden.md) | Undergarden catalyst | Uranium, thorium, rare earths, tantalite; utherium, regalium |
| [The End](the-end.md) | Stronghold portal | Platinum line, naquadah, tungsten, chromite |
| [Space](space.md) | Ad Astra rockets (HV-UHV) | Planet ores (tungsten on Mars, then heavier metals) |
| [Personal dimension](personal-space.md) | GTNA | Your own world |

<SubPages />
''', pos=40, icon='minecraft:ender_eye')

def dim(path, title, pos, icon, body, items=None):
    page('dimensions/' + path, title, body, parent='dimensions/dimensions-index.md', pos=pos, icon=icon, items=items)

dim('nether.md', 'The Nether', 10, 'minecraft:netherrack', '''
# The Nether

Open it in the steam age. GregTech's Nether veins: **sulfur** (rubber, sulfuric acid), **nether quartz** and
**certus**, **redstone**, **saltpeter**, **tetrahedrite**, **beryllium**, **molybdenum**, **monazite**, **topaz**.
Blazes give blaze rods (needed for many things, including the Aether's glowstone portal via glowstone).
''')

dim('aether.md', 'The Aether', 20, 'aether:holystone', '''
# The Aether

A glowstone-framed portal (light it with water) leads to floating islands.

## GregTech ores (Aether holystone)

| Vein | Ores |
|---|---|
| Bauxite | Bauxite, ilmenite, **aluminium** |
| Mica | Kyanite, mica, pollucite |
| Lithium | Lepidolite, spodumene, lithium |
| Topaz | Blue topaz, topaz, chalcocite |

These are the richest aluminium source in the game, so the Aether is an **MV** destination.

## Aether materials in GregTech

* <ItemLink id="aether:zanite_gemstone" /> centrifuges into sapphire dust and a little titanium.
* <ItemLink id="aether:ambrosium_shard" /> centrifuges into glowstone and sulfur.
* <ItemLink id="aether:enchanted_gravitite" /> is the anti-gravity metal: the Ad Astra **gravity normalizer** and the
  **jet suit** need it, and so does the [Angel Ring](../items/angel-ring.md).
* Holystone macerates to stone dust. Golden aerclouds give helium-3.

<GTRecipesFor id="aether:zanite_gemstone" limit="1" type="gtceu:centrifuge" fallbackText="Zanite centrifuging: see JEI." />
''', items=['aether:zanite_gemstone', 'aether:ambrosium_shard', 'aether:enchanted_gravitite'])

dim('twilight-forest.md', 'The Twilight Forest', 30, 'twilightforest:twilight_portal_miniature_structure', '''
# The Twilight Forest

The portal (a pool of water ringed with flowers) is lit with an <ItemLink id="gtceu:hv_field_generator" />
instead of a diamond, so the Twilight Forest is an **HV** world. Exploring it is how you tier up to IV: its bosses'
trophies build the [Library of Ruina](../multiblocks/library_of_ruina.md), which then makes Twilight loot in bulk.

## GregTech ores (as in GT New Horizons)

| Vein | Ores |
|---|---|
| Sapphire | Almandine, pyrope, **sapphire**, green sapphire (only spawns here) |
| Olivine | Bentonite, magnesite, **olivine**, glauconite sand (only spawns here) |
| Galena | Galena, silver, lead |
| Nickel | Garnierite, nickel, cobaltite, pentlandite |
| Molybdenum | Wulfenite, molybdenite, molybdenum, powellite |

## Twilight materials in GregTech

* Ironwood and knightmetal macerate into iron / gold and steel dust; steeleaf centrifuges into steel and plant balls.
* Carminite centrifuges into redstone and ruby; fiery ingots into iron and blaze dust.
* Trophies (Naga, Lich, Hydra, Ur-Ghast and more) are ingredients for the Library of Ruina.
''')

dim('undergarden.md', 'The Undergarden', 40, 'undergarden:depthrock', '''
# The Undergarden

A dark world below the world, reached with the Undergarden catalyst.

## GregTech ores (depthrock)

| Vein | Ores |
|---|---|
| Uranium | Pitchblende, uraninite, thorium |
| Rare earth | Bastnasite, monazite, neodymium |
| Tantalite | Tantalite, pyrolusite, pyrochlore |
| Cinnabar | Cinnabar, redstone, ruby |

Nuclear materials and rare earths make it an **EV** destination.

## Undergarden materials in GregTech

* <ItemLink id="undergarden:utherium_crystal" /> and utheric shards centrifuge into uranium-238 and thorium.
* <ItemLink id="undergarden:regalium_crystal" /> gives gold and diamond dust; cloggrum and froststeel macerate into
  iron / tin and steel.
''')

dim('the-end.md', 'The End', 50, 'minecraft:end_stone', '''
# The End

GregTech's End veins hold the **platinum line** (sheldonite / cooperite), **naquadah**, **scheelite / tungstate**,
**bauxite**, **chromite** and **pitchblende**. You'll want it by EV-IV for tungsten and platinum.
The Ender Dragon and End cities are also where elytra, shulker shells and dragon's breath come from.
''')

dim('space.md', 'Space (Ad Astra)', 60, 'ad_astra:launch_pad', '''
# Space

Ad Astra's rockets, launch pad, NASA workbench and machines are made in GregTech assemblers at these tiers:

| Destination | Rocket | Tier |
|---|---|---|
| Moon | Tier 1 (steel) | HV |
| Mars | Tier 2 (desh) | EV |
| Venus, Mercury | Tier 3 (ostrum) | IV |
| Glacio | Tier 4 (calorite) | LuV |
| Jupiter and moons | Tier 5 | ZPM |
| Saturn | Tier 6 | UV |
| Uranus, Neptune | Tier 7 | UHV |

* Rocket fuel comes from GregTech (Ad Astra's oil refining is removed).
* GTNA adds GregTech ore veins in the planets' stones; tungsten is on Mars, and each step out has heavier metals.
* Desh, ostrum and calorite plates come from the GregTech bender or forge hammer.
* The gravity normalizer and jet suit need Aether gravitite.
* Stargate Journey's worlds are reachable as Ad Astra destinations (its own gates are turned off for now).
''')

dim('personal-space.md', 'Personal Dimension', 70, 'minecraft:ender_pearl', '''
# Personal Dimension

GT: New Age (GTNA) has its own personal dimension, which Apex uses. Look up its items in JEI.
(Apex's own GTNH-style Personal Space portal is turned off in the config.)
''')

# ------------------------------------------------------------------ magic
page('magic/magic-index.md', 'Magic', '''
# Magic

Magic mods follow the voltage tiers too.

<SubPages />
''', pos=50, icon='bloodmagic:weakbloodorb')

page('magic/blood-magic.md', 'Blood Magic', '''
# Blood Magic

Blood Magic is gated by GregTech the GT New Horizons way.

## Blood Orbs

The altar doesn't soak the raw item any more: first make a **Raw Blood Orb** in a GregTech assembler, then soak it.

| Orb | Raw orb | Tier |
|---|---|---|
| Weak | <ItemLink id="gtapexadditions:raw_blood_orb_1" /> (diamond core) | LV |
| Apprentice | <ItemLink id="gtapexadditions:raw_blood_orb_2" /> (redstone block) | MV |
| Magician | <ItemLink id="gtapexadditions:raw_blood_orb_3" /> (gold block) | HV |
| Master | <ItemLink id="gtapexadditions:raw_blood_orb_4" /> (weak blood shard) | EV |
| Archmage | <ItemLink id="gtapexadditions:raw_blood_orb_5" /> (dungeon metal) | IV |

<GTRecipesFor id="gtapexadditions:raw_blood_orb_1" limit="1" />

## Runes and rituals

Every Blood Magic recipe that needs an orb (runes, ritual stones, the master ritual stone, incense altar, lava
crystal...) is made in the **assembler** at that orb's tier. The orb stays in the machine; any orb of that tier or
higher works. Speed / capacity / displacement runes are MV, the tier-2 runes IV, the Blood Altar itself LV.

## Bloody Hell

The IV [Bloody Hell](../multiblocks/bloody_hell.md) runs every altar, alchemy table and binding ritual recipe in bulk
from a pool of Life Essence.
''', parent='magic/magic-index.md', pos=10, icon='bloodmagic:weakbloodorb', items=['gtapexadditions:raw_blood_orb_1', 'gtapexadditions:raw_blood_orb_2', 'gtapexadditions:raw_blood_orb_3', 'gtapexadditions:raw_blood_orb_4', 'gtapexadditions:raw_blood_orb_5'])

page('magic/botania.md', 'Botania', '''
# Botania

Botania is paced like GT New Horizons: basics through LV-HV, the Gaia Guardian around HV / EV, post-Gaia crafting on
the IV [Alfheim Teleportation Array](../multiblocks/alfheim_teleportation_array.md).

| Tier | Botania |
|---|---|
| Steam | Pure Daisy, Petal Apothecary, Mana Pool, spreaders, generating flowers, Manasteel (from steel) |
| LV | Runic Altar, Mechanical Daisy / Apothecary |
| MV | Terrestrial Agglomeration Plate, Alfheim Portal, mechanical mana pool / runic altar |
| HV | Gaia Pylon, Mana Battery, Alfheim Market, mana infuser, agglomeration factory |
| EV | Alfsteel Pylon, Elven Altar, Dreaming Mana Pool |
| IV | Gaia Agglomeration Plate, Mana Tesseract, Terra Catalyst, Gaiasteel Pylon (post-Gaia, with the Array) |

* After the Gaia Guardian, recipes with Gaia Spirit are made on the Alfheim Teleportation Array.
* Removed exploits: Orechid (stone to ores) and the Elven Mana Fluxfield (mana to FE).
* Terrasteel blocks are part of Avaritia's neutronium compressor; the Infinity Catalyst needs Botania's top materials.
''', parent='magic/magic-index.md', pos=20, icon='botania:mana_pool')

page('magic/mystical-agriculture.md', 'Mystical Agriculture and GT Crops', '''
# Mystical Agriculture and GT Crops

* Mystical Agriculture's crops grow as usual; essence crafting has a few changes (fire essence melts into lava in a
  GT extractor instead of crafting lava buckets).
* **GT crops** (CropsNH-style): seeds for GregTech metals come only from the **Seed Synthesizer**, and they grow in the
  [Mystical Cultivation Array](../multiblocks/mystical_cultivation_array.md). 24 essence -> 1 dust in a GT extractor.
''', parent='magic/magic-index.md', pos=30, icon='mysticalagriculture:inferium_essence')

# ------------------------------------------------------------------ automation
page('automation/automation-index.md', 'Automation', '''
# Automation

<SubPages />
''', pos=60, icon='ae2:controller')

page('automation/ae2.md', 'AE2 in Apex', '''
# AE2 in Apex

AE2's own guide (hold G over any AE2 item) explains how AE2 works. In Apex its crafting recipes move into the
GregTech assembler at a tier (same ingredients + soldering alloy):

| Tier | AE2 |
|---|---|
| LV | Network basics, 1k storage, buses, terminals. **No autocrafting.** |
| MV | 4k / 16k cells, autocrafting (crafting CPU, pattern provider, molecular assembler, interface), P2P |
| HV | Everything else (the default) |
| EV | Quantum link / ring, spatial, big crafting accelerators, assembler matrix |
| IV | AdvancedAE quantum computer and quantum armor, very large cells |
| ZPM | MEGA Cells (1M-16M, MEGA crafting CPU, MEGA interface / pattern provider) |
| UV | MEGA 64M / 256M; InsaneAE basics |
| UHV-UIV | InsaneAE T / P / E cells, quantum CPU, top energy cells |

InsaneAE's machine acceleration cards are disabled. GregTech machines connect to AE2 with ME input / output buses
and hatches; the [Extreme Craft Center](../multiblocks/extreme_craft_center.md) is an ME crafting provider with pattern magnification.

![An ME drive subnet: a separate cable line with its own drives, linked to the main network](../assets/images/ae2_subnet.png)
''', parent='automation/automation-index.md', pos=10, icon='ae2:controller')

page('automation/hostile-neural-networks.md', 'Hostile Neural Networks', '''
# Hostile Neural Networks

* **Data models** are attuned per dimension: Apex's blank models (Overworld, Nether, End, Twilight, Undergarden,
  Boss, Master) replace HNN's single blank model, so you train models for the mobs of the world you visit.
* The **Simulation Chamber** (MV) trains models and makes **predictions**; it uses an eighth of HNN's usual power.
* Put a **prediction** in a GregTech **Extractor** with a **Programmed Circuit**: circuit 1 gives the first drop the model lists, circuit 2 the second, and so on (MV, 4 s; JEI shows one recipe per drop, and the prediction's tooltip says how many there are). A **Large Extractor** also takes circuit 32: every drop at once from one prediction. The Loot Fabricator is removed.
* A trained model also works in the [Extreme Entity Crusher](../multiblocks/extreme_entity_crusher.md): its tier adds bonus loot rolls.
''', parent='automation/automation-index.md', pos=20, icon='hostilenetworks:sim_chamber')

page('automation/infernal-mobs.md', 'Infernal Mobs', '''
# Infernal Mobs

Hostile mobs have a chance to spawn as **Elite**, **Ultra** or **Infernal**, with 1-several of 21 modifiers
(more health, regeneration, lifesteal, explosions, webs...). They drop much better loot.
The [Extreme Entity Crusher](../multiblocks/extreme_entity_crusher.md) rolls infernal loot too, and **sigils** raise
the odds.
''', parent='automation/automation-index.md', pos=30, icon='minecraft:zombie_head')

# ------------------------------------------------------------------ items
page('items/items-index.md', 'Items and Tools', '''
# Items and Tools

<SubPages />
''', pos=80, icon='gtapexadditions:structure_upgrader')

page('items/structure-upgrader.md', 'Multiblock Configurator', '''
# Multiblock Configurator

<ItemImage id="gtapexadditions:structure_upgrader" scale="2" />

**When: MV** (assembler). A digital wrench that knows every GregTech multiblock's blueprint.

**Right-click a multiblock controller** to open it. The window has tabs:

* **Overview:** whether the multi is formed, what it is short of, and one-click actions: **build it** (place every
  missing block), **build the next stage** of a staged multi, **upgrade everything** to the best tier you carry, and
  **upgrade all hatches**.
* **Blocks:** every tiered part (coils, glass, casings, generator tiers) with the tier it is now and the tiers above
  it. Each tile shows how many of that block you have against how many the multi needs, and what the upgrade unlocks
  (+N recipes, a star for the best you can afford). Click a tile to swap the whole family.
* **Hatches:** every hatch with the next tier up; red rows are the ones holding recipes back.
* **Growth:** for staged multis (Miracle Top, Bloody Hell, Hero Tower, Mega Distillation Tower...) the stages and what
  each adds; click a stage to build it.

Swapped-out blocks go back into your inventory.

## With AE2

**Sneak + right-click an ME block** (a controller, interface, wireless access point...) to link the Configurator to
that network. From then on it counts, takes and returns blocks through the network as well as your inventory, and
GregTech's own auto-build (the build buttons) pulls from it too. Same dimension only, and the network must be powered.
Sneak + right-click in the air removes the link. The header shows where blocks come from.
''', parent='items/items-index.md', pos=10, icon='gtapexadditions:structure_upgrader', items=['gtapexadditions:structure_upgrader'])

page('items/angel-ring.md', 'Angel Ring', '''
# Angel Ring

<ItemImage id="gtapexadditions:angel_ring" scale="2" />

Creative flight while worn (Curios). Made with Aether gravitite.

<GTRecipesFor id="gtapexadditions:angel_ring" limit="1" />
''', parent='items/items-index.md', pos=20, icon='gtapexadditions:angel_ring', items=['gtapexadditions:angel_ring'])

# ------------------------------------------------------------------ building tools (2026-12-01)
page('items/building-tools.md', 'Building Tools', '''
# Building Tools

GregTech multiblocks are big, and Apex has four tools that build them for you. Each comes at its own tier:

| Tool | Tier | What it is for |
|---|---|---|
| [Construction Wands](construction-wands.md) | Stone Age / LV | Extend a wall or floor by a whole face at once |
| [Vajra](vajra.md) | MV | Mines anything fast, wrench and wire cutter in one |
| [Building Gadgets](building-gadgets.md) | HV / EV | Walls, floors, swaps, copy-paste of whole builds |
| [Matter Manipulator](matter-manipulator.md) | HV to LuV | GT New Horizons' builder: shapes, copy, move, swap, cables, straight from your ME network |
| [Multiblock Configurator](structure-upgrader.md) | MV | Builds and upgrades GregTech multiblocks from their blueprint |

A good order: a stone wand in the Stone Age, an iron wand at LV, the Vajra and the Configurator at MV, Building
Gadgets at HV, the Prototype Matter Manipulator at HV and the real Matter Manipulators from IV.
''', parent='items/items-index.md', pos=5, icon='buildinggadgets2:gadget_building')

page('items/construction-wands.md', 'Construction Wands', '''
# Construction Wands

<ItemImage id="constructionwand:iron_wand" scale="2" />

**When:** a stone wand in the Stone Age, iron and better from **LV** (assembler). Cores at **MV**.

A wand places blocks on the side of a build that faces you: click the top of a 5x5 floor and a whole new 5x5 layer
goes on it, using blocks from your inventory (shulker boxes, bundles and many mod containers count too). Better wands
place more blocks per click and last longer; the tooltip shows the exact numbers, and the Infinity Wand never wears
out. Blocks in your **off-hand** are placed instead of the block you look at.

## Controls

* **Sneak + scroll:** change the restriction (horizontal, vertical, north/south, east/west, none).
* **Sneak + right-click** (with the wand's option key, shown in its tooltip): the **option screen**: restriction,
  direction (face the player or copy the target's facing), matching (exact, similar, any), random blocks from your
  hotbar, and the active core.
* **Undo:** hold **sneak** and the undo key while looking at the blocks you just placed (they get a green border),
  then right-click one of them: everything comes back.

## Cores (MV)

Craft a core together with the wand to install it; switch cores in the option screen.

* **Angel Core:** places a block on the far side of the block you face, or in mid-air (block in your off-hand).
* **Destruction Core:** removes the face of blocks toward you (no machines or other tile entities); the drops go to
  your inventory or an active Void Sack. Undo restores them.
* **Exchange Core:** replaces the face toward you with the block in your off-hand.
* **Void Sack:** catches picked-up items in its own 16 slots or a container you link to it.

Wands are best for the plain parts of a multiblock: casing walls, floors, glass faces, coil rings.

<GTRecipesFor id="constructionwand:iron_wand" limit="1" fallbackText="See JEI for the wand recipes." />
''', parent='items/items-index.md', pos=6, icon='constructionwand:iron_wand',
     items=['constructionwand:stone_wand', 'constructionwand:iron_wand', 'constructionwand:diamond_wand', 'constructionwand:netherite_wand', 'constructionwand:infinity_wand', 'constructionwand:core_angel', 'constructionwand:core_destruction', 'constructionwand:core_exchange'])

page('items/vajra.md', 'Vajra', '''
# Vajra

<ItemImage id="gtna:echoite_vajra" scale="2" />

**When: MV**, in the assembler (echoite plates, a hydraulic motor and steam jet from the steam age, a good circuit,
an MV battery and an MV emitter). Echoite comes from GTNA's steam line.

The Vajra is an electric omnitool. One item is:

* a **pickaxe, shovel, axe, hoe and sword** that breaks almost anything very fast (10 attack damage),
* a GregTech **wrench** (rotate and pick up machines, set their output side) and **wire cutter** (cables),
* an **axe that fells whole trees**, strips logs and scrapes or un-waxes copper,
* and it makes paths in grass.

**Sneak + right-click** switches its tool mode (like GregTech's own tools). It runs on EU: charge it in a battery
buffer or charger. When it runs flat it does not break, it just stops working until recharged.

Carry it instead of a full toolbar while you build and take apart machines from MV on.

<GTRecipesFor id="gtna:echoite_vajra" limit="1" fallbackText="See JEI for the Vajra recipe." />
''', parent='items/items-index.md', pos=7, icon='gtna:echoite_vajra', items=['gtna:echoite_vajra'])

page('items/building-gadgets.md', 'Building Gadgets', '''
# Building Gadgets

<ItemImage id="buildinggadgets2:gadget_building" scale="2" />

**When: HV** (Building, Exchanging, Cut-Paste and Destruction gadgets), **EV** (Copy-Paste gadget and the Template
Manager). They run on power (FE): charge them in any charger that takes FE, or a GregTech battery buffer with a
converter.

## The gadgets

* **Building Gadget:** places a shape of one block: a surface (match the face you look at), a wall, a column, a row,
  a grid, stairs. Pick the block with **sneak + right-click** on it. Undo the last placement from its menu.
* **Exchanging Gadget:** swaps the blocks of a surface for the block you picked, keeping the old ones. Perfect for
  upgrading a whole wall of casings or glass by hand.
* **Destruction Gadget:** removes a box of blocks in front of you (set its depth and size); undo puts them back.
* **Copy-Paste Gadget:** marks two corners of a build, copies it and pastes it somewhere else using blocks from your
  inventory (or a linked chest). Templates can be saved and shared with the **Template Manager**.
* **Cut-Paste Gadget:** like copy-paste but moves the original.

## Controls

* **Right-click:** use. **Sneak + right-click** on a block: pick that block.
* The **menu key** (Controls, under *Building Gadgets*; if it shares **G** with the Apex Guide, rebind one of them)
  opens the radial menu: mode, range, undo, place on top or inside, fuzzy mode, connected area.
* Gadgets pull blocks from your inventory and from any chest you link with the **link** option.

The copy-paste gadget is the fastest way to build a second copy of a line you already built.
''', parent='items/items-index.md', pos=8, icon='buildinggadgets2:gadget_building',
     items=['buildinggadgets2:gadget_building', 'buildinggadgets2:gadget_exchanging', 'buildinggadgets2:gadget_copy_paste', 'buildinggadgets2:gadget_cut_paste', 'buildinggadgets2:gadget_destruction', 'buildinggadgets2:template_manager'])

page('items/matter-manipulator.md', 'Matter Manipulator', '''
# Matter Manipulator

<ItemImage id="modern_manipulator:matter_manipulator_mk1" scale="2" />

The Matter Manipulator is GT New Horizons' building tool, ported to this pack (Modern Manipulator). It places, copies,
moves, swaps and removes blocks in bulk, takes the blocks from your inventory or straight from your **ME network**, and
at MKIII it is powered and supplied by a multiblock. It is the tool that makes the late game buildable.

## When you get it

| Manipulator | Made at | Range | Can do |
|---|---|---|---|
| <ItemLink id="modern_manipulator:prototype_matter_manipulator" /> | **HV** | 32 | Geometry only (the Excavation Upgrade adds removing) |
| <ItemLink id="modern_manipulator:matter_manipulator_mk1" /> | **IV** | 64 | + removing, exchanging, cables, AE2 link, block configuring |
| <ItemLink id="modern_manipulator:matter_manipulator_mk2" /> | **IV** | 128 | + **copying** and **moving** |
| <ItemLink id="modern_manipulator:matter_manipulator_mk3" /> | **LuV** | unlimited | + Quantum Uplink and smart copy |
| <ItemLink id="modern_manipulator:me_downlink" /> | IV | | Upgrade: links a manipulator to an AE2 network |
| <ItemLink id="modern_manipulator:mm_uplink" /> | LuV | | Multiblock that powers and supplies an MKIII anywhere |

Higher marks also place more blocks per tick and hold far more charge (10M EU for the Prototype up to 10G EU for the
MKIII); each charges at its own voltage (Prototype HV, MKI IV, MKII LuV, MKIII ZPM).

Each manipulator is assembled from a **power core, computer core, teleporter core, frame and lens assembly** of its
mark; make the parts first (JEI: press U on the manipulator). Upgrades are crafted together with the manipulator.

* **Excavation Upgrade:** lets the Prototype remove blocks.
* **Auxiliary Teleporter Upgrade** (EV): doubles the place rate.
* **Adaptive Wiring Harness** (MV): halves the power it uses.
* **ME Downlink** (IV): pull blocks from and put removed blocks into your ME network.
* **Energy Tunnel** (LuV, MKIII only): draws power from laser target or multi-amp hatches on a Quantum Uplink.

It runs on **EU**: charge it in a GregTech charger or battery buffer of its tier. The tooltip shows its charge,
mode, coordinates and upgrades (hold shift).

## Using it

* **Right-click in the air:** opens the **radial menu** (mode, shape, remove mode, coordinates, planning...).
* **Right-click a block:** sets **coordinate A** there (on the face you hit; sneak to use the block itself) and lets
  you drag out the region; **right-click again** to fix coordinate B.
* **Sneak + hold right-click in the air:** **build**: the manipulator places (or removes, moves, copies) while you
  hold it, at its place rate.
* **Middle-click a block:** picks it: in Geometry it becomes the block for the part you are setting, in Exchanging it
  is the block to replace with (**sneak + middle-click** adds it to the replace whitelist), in Cables it picks the cable.

It has five modes:

### Geometry

Build shapes. Set **corner A** and **corner B** (Set Corners / Move Coords), pick a shape (**line, cube, sphere,
cylinder**), then choose the block for each part: **corners, edges, faces and volume** can each be a different block
(Select Blocks). A hollow box of casings with glass faces is one operation. **Remove mode** decides what happens to
blocks already there: remove none, remove replaceable (grass, water) or remove all.

### Copying

**MKII and up.** Copy a build and paste it, as many times as you like. **Mark Copy** (two corners), then **Mark Paste** (where it goes).
**Edit Transform** rotates and flips the copy; **stacking** repeats it in a row, so one marked machine becomes a line of
eight. With an ME link, **Plan (Missing)** shows what you are short of and can order an **autocraft** of all of it.
**Smart Copy** (MKIII) turns copied crafting input buses into proxies and interfaces into P2P automatically, so a copied
AE2 setup works on its own.

### Moving

**MKII and up.** Cut a region and move it somewhere else (**Mark Cut**, then **Mark Paste**). Machines keep their contents.

### Exchanging

Replace blocks inside a region: add the blocks to replace to the **whitelist**, set the **block to replace with**, run.
This is how you swap every coil of a big multi to the next tier.

### Cables

Lays GregTech cables, pipes and AE2 cables along a line between A and B (Set Cable picks the one you hold).

## Keys

**Controls → Matter Manipulator** has keys for **Mark Copy**, **Mark Cut**, **Mark Paste**, **Reset Coords** and a
**Control** modifier, so you can mark regions without opening the menu.

## Tips

* Pair it with the [Multiblock Configurator](structure-upgrader.md): the Configurator knows a multi's blueprint and
  tiers, the Manipulator copies and moves what you already built.
* Copying a finished multiblock line and pasting it with **Plan (Missing, Auto)** is the fastest way to double a line
  in the late game.
* Protected areas (claims) are skipped; the manipulator reports every block it could not place.
''', parent='items/items-index.md', pos=9, icon='modern_manipulator:matter_manipulator_mk1',
     items=['modern_manipulator:prototype_matter_manipulator', 'modern_manipulator:matter_manipulator_mk1', 'modern_manipulator:matter_manipulator_mk2', 'modern_manipulator:matter_manipulator_mk3', 'modern_manipulator:me_downlink', 'modern_manipulator:mm_uplink'])
