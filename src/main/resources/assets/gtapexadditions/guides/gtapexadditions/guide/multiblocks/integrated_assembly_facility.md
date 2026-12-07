---
navigation:
  title: "Integrated Assembly Facility"
  parent: multiblocks/multiblocks-index.md
  position: 76
  icon: gtapexadditions:integrated_assembly_facility
categories:
- processing
item_ids:
- gtapexadditions:integrated_assembly_facility
---

# Integrated Assembly Facility

<Multiblock id="gtapexadditions:integrated_assembly_facility" />

**Tier:** UIV · **Kind:** Processing · **From:** GT-Not-Leisure

Endgame mass production for the assembler and Component Assembly Line: 8 parallels at 500% speed and 60% EU, and a Parallel Hatch multiplies its parallels by 16 and cuts time 25% and EU 2 points per hatch tier. Every glass tier and every Component Assembly Line Casing tier: 5% less time and EU. Component Assembly Line recipes get 1/16 of the parallels. Part of the [endgame production line](../lines/endgame-line.md).

## Building it

In the 3D view, left drag rotates, the scroll wheel zooms and right or middle drag pans; right-click a block to see what
that spot accepts. The buttons beside it zoom, reset the view, switch between shapes, show where hatches can go and
list every block you need; the sliders under it pick a tier or show one layer at a time. The
[Multiblock Configurator](../items/structure-upgrader.md) builds it for you.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV to MAX**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 10 different items); fluids in through **Input Hatches** (up to 4 fluids per recipe); products out through **Output Buses**. With this many ingredients an ME Input Bus / Hatch or an ME Pattern Buffer saves a lot of piping.
4. **Set the programmed circuit.** Most of its recipes (1104 of 3035) are picked by a [programmed circuit](../gregtech/programmed-circuits.md): set it in the input bus's circuit slot; JEI shows the number for each recipe.
5. **Glass sets the energy tier.** Its glass caps the energy hatch tier; see [Glass tiers](../gregtech/glass-tiers.md).
6. **Make it fast.** Out of the box it has 8 parallels, 500% speed and 60% EU. A **Parallel Hatch** gives 16x its parallels, and every voltage tier of that hatch cuts time by 25% more. It also gets faster with better **glass** (each tier: less time and EU), better **Component Assembly Line Casings**. Multi-amp, laser and wireless energy hatches all work.
7. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
8. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Machine Type: Assembler / Component Assembly Line
* 8 Parallels, 500% Speed, 60% EU Usage
* Every glass tier and every Component Assembly Line Casing tier:
* -5% time and -5% EU (compounding)
* Component Assembly Line recipes get 1/16 of the parallels
* A Parallel Hatch gives 16x its parallels, and per hatch voltage tier:
* -25% time (compounding), -2% EU
* Supports Multi-Amp, Laser and Wireless Energy Hatches!
* Ported from GT-Not-Leisure (GTNH addon)
* Add Mod: GT Not Leisure: 犰狳重工 GT-Odyssey

| | |
|---|---|
| Size (W x H x D) | 47x13x19 |
| Runs | Assembler (2952 recipes), Component Assembly Line (83 recipes) |

**Blocks**

| Block | Count |
|---|---|
| **Advanced Iridium Plated Machine Casing** | 1313 |
| **Shielded Accelerator Casing** | 1073 |
| **Extreme Density Space-Bending Casing** | 459 |
| **Space Elevator Support Structure** | 428 |
| **Advanced Filter Casing** | 329 |
| <ItemLink id="gtca:cosmic_neutronium_frame" /> | 301 |
| <ItemLink id="gtapexadditions:borosilicate_glass" /> | 256 |
| <ItemLink id="gtceu:neutronium_frame" /> | 198 |
| **Neutron Gearbox Casing** | 79 |
| **Neutron Pipe Block** | 64 |
| <ItemLink id="gtceu:white_lamp" /> | 40 |
| **Component Assembly Line Casing (LV)** | 37 |
| **Reinforced Photolithographic Framework Casing** | 32 |
| **Coolant Delivery Casing** | 26 |
| **Hermetic Casing IX** | 24 |
| <ItemLink id="gtceu:assembly_line_unit" /> | 24 |
| **Niobium Cavity Casing** | 12 |
| **Processor Machine Casing** | 2 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:iv_parallel_hatch" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:integrated_assembly_facility" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="5DAD9929D876FB0C">Integrated Assembly Facility</QuestLink> (Tier 11 - UIV)
