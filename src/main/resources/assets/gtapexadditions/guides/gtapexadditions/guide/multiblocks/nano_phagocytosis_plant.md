---
navigation:
  title: "Nano Phagocytosis Plant"
  parent: multiblocks/multiblocks-index.md
  position: 94
  icon: gtapexadditions:nano_phagocytosis_plant
categories:
- processing
item_ids:
- gtapexadditions:nano_phagocytosis_plant
---

# Nano Phagocytosis Plant

<Multiblock id="gtapexadditions:nano_phagocytosis_plant" />

**Tier:** UEV · **Kind:** Processing · **From:** GT-Not-Leisure

Endgame mass production for the macerator and IsaMill: 8 parallels at 500% speed and 60% EU, and a Parallel Hatch multiplies its parallels by 16 and cuts time 25% and EU 2 points per hatch tier. Every voltage tier of its energy hatches: 25% less time and EU. Part of the [endgame production line](../lines/endgame-line.md).

## Building it

In the 3D view, left drag rotates, the scroll wheel zooms and right or middle drag pans; right-click a block to see what
that spot accepts. The buttons beside it zoom, reset the view, switch between shapes, show where hatches can go and
list every block you need; the sliders under it pick a tier or show one layer at a time. The
[Multiblock Configurator](../items/structure-upgrader.md) builds it for you.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV to UIV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 3 different items); fluids in through **Input Hatches** (up to 1 fluid per recipe); products out through **Output Buses**.
4. Some recipes (92) need a [programmed circuit](../gregtech/programmed-circuits.md): JEI shows the number.
5. **Make it fast.** Out of the box it has 8 parallels, 500% speed and 60% EU. A **Parallel Hatch** gives 16x its parallels, and every voltage tier of that hatch cuts time by 25% more. It also gets faster with a higher **energy hatch tier** (less time and EU). Multi-amp, laser and wireless energy hatches all work.
6. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
7. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Machine Type: Macerator / IsaMill
* 8 Parallels, 500% Speed, 60% EU Usage
* Every voltage tier of the energy hatches: -25% time and -25% EU (compounding)
* A Parallel Hatch gives 16x its parallels, and per hatch voltage tier:
* -25% time (compounding), -2% EU
* Supports Multi-Amp, Laser and Wireless Energy Hatches!
* Ported from GT-Not-Leisure (GTNH addon)
* Add Mod: GT Not Leisure: 犰狳重工 GT-Odyssey

| | |
|---|---|
| Size (W x H x D) | 21x24x38 |
| Runs | Macerator (9297 recipes), IsaMill (44 recipes), ISA Mill (48 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtapexadditions:radiant_naquadah_alloy_casing" /> | 806 |
| <ItemLink id="gtna:pressure_containment_casing" /> | 492 |
| **Basic Photolithographic Framework Casing** | 477 |
| <ItemLink id="gtceu:nonconducting_casing" /> | 475 |
| **Advanced Iridium Plated Machine Casing** | 280 |
| <ItemLink id="gtceu:assembly_line_grating" /> | 177 |
| **Naquadria-Reinforced Water Plant Casing** | 172 |
| <ItemLink id="gtceu:high_power_casing" /> | 152 |
| <ItemLink id="gtceu:tungstensteel_turbine_casing" /> | 133 |
| **Active Neutronium Casing** | 127 |
| **Shielded Accelerator Casing** | 72 |
| <ItemLink id="gtna:containment_field_generator" /> | 60 |
| **Neutron Pipe Block** | 59 |
| <ItemLink id="gtceu:superconducting_coil" /> | 52 |
| <ItemLink id="gtceu:titanium_turbine_casing" /> | 46 |
| <ItemLink id="gtceu:neutronium_frame" /> | 40 |
| <ItemLink id="gtceu:magnetic_neodymium_block" /> | 20 |
| **Quantum Glass** | 20 |
| **UV Backlight Sterilizer Casing** | 16 |
| **Hyper Core** | 16 |
| **Heat Sink** | 9 |
| <ItemLink id="gtna:neutronium_stable_casing" /> | 9 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:iv_parallel_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:ulv_output_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:nano_phagocytosis_plant" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="50C52EFE74302EC6">Nano Phagocytosis Plant</QuestLink> (Tier 10 - UEV)
