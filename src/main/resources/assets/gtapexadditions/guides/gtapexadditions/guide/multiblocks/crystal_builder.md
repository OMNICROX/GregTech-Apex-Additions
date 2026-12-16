---
navigation:
  title: "Crystal Builder"
  parent: multiblocks/multiblocks-index.md
  position: 99
  icon: gtapexadditions:crystal_builder
categories:
- processing
item_ids:
- gtapexadditions:crystal_builder
---

# Crystal Builder

<Multiblock id="gtapexadditions:crystal_builder" />

**Tier:** UIV · **Kind:** Processing · **From:** GT-Not-Leisure

Endgame mass production for the autoclave: 8 parallels at 500% speed and 60% EU, and a Parallel Hatch multiplies its parallels by 16 and cuts time 25% and EU 2 points per hatch tier. Every heating coil tier: 15% less time. Part of the [endgame production line](../lines/endgame-line.md).

## Building it

In the 3D view, left drag rotates, the scroll wheel zooms and right or middle drag pans; right-click a block to see what
that spot accepts. The buttons beside it zoom, reset the view, switch between shapes, show where hatches can go and
list every block you need; the sliders under it pick a tier or show one layer at a time. The
[Multiblock Configurator](../items/structure-upgrader.md) builds it for you.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV to UXV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 2 different items); fluids in through **Input Hatches** (up to 1 fluid per recipe); products out through **Output Buses**.
4. **Make it fast.** Out of the box it has 8 parallels, 500% speed and 60% EU. A **Parallel Hatch** gives 16x its parallels, and every voltage tier of that hatch cuts time by 25% more. It also gets faster with better **heating coils** (each tier: less time). Multi-amp, laser and wireless energy hatches all work.
5. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
6. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Machine Type: Autoclave
* 8 Parallels, 500% Speed, 60% EU Usage
* Every heating coil tier: -15% time (compounding)
* A Parallel Hatch gives 16x its parallels, and per hatch voltage tier:
* -25% time (compounding), -2% EU
* Supports Multi-Amp, Laser and Wireless Energy Hatches!
* Ported from GT-Not-Leisure (GTNH addon)
* Add Mod: GT Not Leisure: 犰狳重工 GT-Odyssey

| | |
|---|---|
| Size (W x H x D) | 23x34x20 |
| Runs | Autoclave (55 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtapexadditions:molecular_casing" /> | 1463 |
| **Reinforced Fusion Glass** | 896 |
| <ItemLink id="gtceu:high_power_casing" /> | 749 |
| <ItemLink id="gtna:pressure_containment_casing" /> | 388 |
| **Ultra High Strength Concrete Floor** | 332 |
| **Naquadria-Reinforced Water Plant Casing** | 180 |
| <ItemLink id="gtceu:cupronickel_coil_block" /> | 176 |
| **Mining Osmiridium Casing** | 173 |
| <ItemLink id="gtceu:nonconducting_casing" /> | 134 |
| **Quantum Glass** | 88 |
| **Hyper Core** | 61 |
| **Femtometer-Calibrated Particle Beam Casing** | 52 |
| **Electrode Casing** | 44 |
| <ItemLink id="gtna:containment_field_generator" /> | 32 |
| <ItemLink id="gtceu:assembly_line_grating" /> | 24 |
| <ItemLink id="gtna:molecular_coil" /> | 9 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:iv_parallel_hatch" /> x1, <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:crystal_builder" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="06DD2C4F14BE33E5">Crystal Builder</QuestLink> (Tier 11 - UIV)
