---
navigation:
  title: "Recipe Chain Validation Prototype"
  parent: multiblocks/multiblocks-index.md
  position: 61
  icon: gtapexadditions:bottled_chaos_prototype
categories:
- automation
item_ids:
- gtapexadditions:bottled_chaos_prototype
---

# Recipe Chain Validation Prototype

<Multiblock id="gtapexadditions:bottled_chaos_prototype" />

**Tier:** UV · **Kind:** Automation · **From:** Twist Space Technology

The small [Bottled Chaos](bottled_chaos.md): recipes up to UV, no core blocks, 3 Credential Hatches (4 / 5 with a ZPM / UV Parallel Hatch), energy hatches up to 64A and no lasers. Its capacity segment is empty (1) or holds 48 Capacity Blocks I (4) or II (16). Modules, packaging and credentials work exactly as on the full machine.

## How it works

1. **Machines: Structure Modules.** Craft a blank Structure Module. Open the controller, go to the **Packaging** tab, put
   the module in the first slot and the machine's controller plus every block of its structure in the other slots (JEI
   shows the exact list under *Bottled Chaos Packaging*; press U on a module or a controller). Press **Pack**. N
   controllers with N times the blocks pack N machines into one module, which runs faster. A Parallel Hatch packed with
   it (one per machine) gives its parallels; programmed circuits are handed back. **Unpack** gives everything back.
2. **Install modules** in the **Structure Modules** tab. You have 6 slots, and 6 more for every level of Parallel Hatch
   in the controller's own structure (IV = level 1).
3. **Routes: Credentials.** Craft a Credential Frame (capacity 1, 4, 16, 64, 256 or 1024). In the **Credentials** tab put
   the frame in the first slot, click the routes you want, put the payment in the slots on the right and press
   **Write**. Each new route costs 64 of its raw input (when that is an item) and circuits of its rated tier. **Read**
   loads the routes already on a frame. Every route has a capacity cost; the frame must hold their sum.
4. **Groups: Credential Hatches.** Each hatch is one processing group: put the written credential in it (its GUI, or
   right-click). The inputs under a hatch belong to that group only; the central inputs are shared. Its GUI pauses the
   group and shows what it is doing.
5. **Capacity.** The controller's capacity regions hold Capacity Blocks; groups spend capacity in hatch order. Groups
   with identical credentials share one job.

A group takes a route's raw input, plans the whole chain with the modules you installed (each step needs a module
whose machine runs that recipe type and tier) and runs it as one job. Every route and its steps are in JEI under
*Bottled Chaos Routes*, resolved from this pack's own recipes.

## Routes in Apex

All of the original's routes except three: titanium, tungsten, indium, the platinum group and its four residues,
monazite, bastnasite, cerium, samarium, the IsaMill flotation lines (eleven minerals, GTCA's and GT: New Age's
machines), naquadah (three grades) and the naquadah fuel precursors and fuels III to VI, crude oil refining, cracking,
diesel, gasoline and ethanol gasoline, wood distillation, purified water grades 1 to 8, fusion, the crystal cycle,
growth medium, stem cells, seaweed broth, Tau Ceti E seaweed extract, bio catalyst medium and bio cells, the radox
line, Kevlar, netherite, prismatic acid, Ce:LuAG, the lanthanide nano resins, the tesseract, eternity and the phonon
medium. Not here: honeycomb (this pack has no bee combs), magmatter and quark-gluon plasma (the godforge makes them in
its own code).

Kevlar, radox, netherite, prismatic acid, the bio media, Ce:LuAG and the nano resins are GT New Horizons chains that
Apex did not have; GTAA ports them for these routes, with their own items and fluids and recipes in the usual
machines (JEI shows each).

## Building it

In the 3D view, left drag rotates, the scroll wheel zooms and right or middle drag pans; right-click a block to see what
that spot accepts. The buttons beside it zoom, reset the view, switch between shapes, show where hatches can go and
list every block you need; the sliders under it pick a tier or show one layer at a time. The
[Multiblock Configurator](../items/structure-upgrader.md) builds it for you.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **How it works:** it has no normal recipe list; it does its job directly, through its controller GUI and the rules in the description and tooltip on this page.
3. **Glass sets the energy tier.** Its glass caps the energy hatch tier; see [Glass tiers](../gregtech/glass-tiers.md).
4. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Machine Type: Modularized Machine - Production Chain Processor
* A first step towards unattended production.
* The small Bottled Chaos: recipes up to UV, no core blocks
* 3 Credential Hatches; a ZPM / UV Parallel Hatch raises it to 4 / 5
* Energy hatches up to 64A, no laser hatches
* Capacity segment: empty (1) or 48 Capacity Blocks I (4) or II (16)
* Modules, packaging and credentials work as on Bottled Chaos (see its GUI tabs)
* Ported from Twist Space Technology

| | |
|---|---|
| Size (W x H x D) | 14x6x11 |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtapexadditions:radiant_naquadah_alloy_casing" /> | 128 |
| **Reinforced Bedrock Casing** | 91 |
| **Advanced Iridium Plated Machine Casing** | 57 |
| <ItemLink id="gtapexadditions:borosilicate_glass" /> | 38 |
| <ItemLink id="gtceu:germanium_frame" /> | 16 |
| <ItemLink id="gtceu:high_power_casing" /> | 14 |
| <ItemLink id="gtceu:steel_frame" /> | 6 |
| **Iridium-Reinforced Neutronium Casing** | 3 |
| **Compact Fusion Coil** | 1 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:ulv_output_hatch" /> x1, **Bottled Chaos Credential Hatch** x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:bottled_chaos_prototype" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="7FF229789082BD2C">Recipe Chain Validation Prototype</QuestLink> (Bottled Chaos)
