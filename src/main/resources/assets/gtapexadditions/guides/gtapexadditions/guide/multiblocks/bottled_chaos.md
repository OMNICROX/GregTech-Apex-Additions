---
navigation:
  title: "Bottled Chaos"
  parent: multiblocks/multiblocks-index.md
  position: 62
  icon: gtapexadditions:bottled_chaos
categories:
- automation
item_ids:
- gtapexadditions:bottled_chaos
---

# Bottled Chaos

<Multiblock id="gtapexadditions:bottled_chaos" />

**Tier:** UHV · **Kind:** Automation · **From:** Twist Space Technology

Runs whole production chains in one machine: a route's raw input goes in, its product comes out, and every intermediate stays inside. Machines come from Structure Modules (a real multiblock packed into an item), routes from Credentials in Credential Hatches.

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
4. **Optional: a Parallel Hatch** runs several recipes at once; see [Parallels](../gregtech/oc/parallels.md).
5. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Machine Type: Modularized Machine - Production Chain Processor
* Countless processes, one bottle.
* Runs whole production chains: raw input in, product out, intermediates stay inside
* Structure modules (a packed machine) give it machines; credentials in Credential Hatches choose the routes
* Core: Energy Sustainment Matrix + Stabilisation Field Generator of one tier, Framework = UHV
* Shaft and capacity-region glass: one tier, at least the core's; energy hatches no higher than the glass
* Four capacity regions: empty (1) or 64 Capacity Blocks of one tier (4 - 1024); a group spends its routes' weight
* 1 group and 6 module slots; a Parallel Hatch in a module-slot position adds 2 groups and 6 slots per tier (IV = 1)
* Groups with the same credential share one job
* Right-click the controller with a packed module to install it; sneak + empty hand removes the last one
* Ported from Twist Space Technology

| | |
|---|---|
| Size (W x H x D) | 29x41x29 |

**Blocks**

| Block | Count |
|---|---|
| **Reinforced Bedrock Casing** | 2464 |
| **Advanced Iridium Plated Machine Casing** | 2382 |
| **Iridium-Reinforced Neutronium Casing** | 1392 |
| <ItemLink id="gtapexadditions:borosilicate_glass" /> | 1342 |
| <ItemLink id="gtapexadditions:radiant_naquadah_alloy_casing" /> | 1115 |
| **Neutronium Load-Bearing Casing** | 1057 |
| **Containment Field Machine Casing** | 813 |
| **Neutronium Reinforced Borosilicate Glass Block** | 676 |
| **Cryogenic Cooling Casing** | 500 |
| <ItemLink id="gtceu:neutronium_frame" /> | 376 |
| **High Power Radiation Proof Casing** | 250 |
| <ItemLink id="gtceu:superconducting_coil" /> | 225 |
| **Advanced Filter Casing** | 156 |
| <ItemLink id="gtceu:naquadah_alloy_frame" /> | 152 |
| <ItemLink id="minecraft:iron_bars" /> | 144 |
| <ItemLink id="gtceu:high_power_casing" /> | 117 |
| **Energy Conduction Glass** | 19 |
| **Neutronium Pipe Casing** | 18 |
| **Energy Sustainment Matrix Framework** | 1 |
| **Stabilisation Field Generator Framework** | 1 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:iv_parallel_hatch" /> x1, **Bottled Chaos Credential Hatch** x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:bottled_chaos" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="0849130CEB27C639">Credential Frame</QuestLink> (Bottled Chaos)
* <QuestLink id="167CDBF42D7A2816">Credential Hatch</QuestLink> (Bottled Chaos)
* <QuestLink id="2C5CE5367B8054D1">Bottled Chaos</QuestLink> (Bottled Chaos)
* <QuestLink id="605E1DB99FF9FB7F">Capacity Blocks</QuestLink> (Bottled Chaos)
* <QuestLink id="6119F22876766A30">Better Cores</QuestLink> (Bottled Chaos)
* <QuestLink id="63A1D69E6C368EF0">Structure Module</QuestLink> (Bottled Chaos)
