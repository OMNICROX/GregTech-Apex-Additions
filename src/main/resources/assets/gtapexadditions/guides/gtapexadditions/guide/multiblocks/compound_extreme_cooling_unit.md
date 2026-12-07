---
navigation:
  title: "Compound Extreme Cooling Unit"
  parent: multiblocks/multiblocks-index.md
  position: 98
  icon: gtapexadditions:compound_extreme_cooling_unit
categories:
- processing
item_ids:
- gtapexadditions:compound_extreme_cooling_unit
---

# Compound Extreme Cooling Unit

<Multiblock id="gtapexadditions:compound_extreme_cooling_unit" />

**Tier:** UEV · **Kind:** Processing · **From:** GT-Not-Leisure

Endgame mass production for the vacuum freezer: 8 parallels at 500% speed and 60% EU, and a Parallel Hatch multiplies its parallels by 16 and cuts time 25% and EU 2 points per hatch tier. Every glass tier: 5% less time and EU. Part of the [endgame production line](../lines/endgame-line.md).

## Building it

In the 3D view, left drag rotates, the scroll wheel zooms and right or middle drag pans; right-click a block to see what
that spot accepts. The buttons beside it zoom, reset the view, switch between shapes, show where hatches can go and
list every block you need; the sliders under it pick a tier or show one layer at a time. The
[Multiblock Configurator](../items/structure-upgrader.md) builds it for you.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV to UXV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses**; fluids in through **Input Hatches** (up to 2 fluids per recipe); products out through **Output Buses**; fluid products out through **Output Hatches**.
4. **Glass sets the energy tier.** Its glass caps the energy hatch tier; see [Glass tiers](../gregtech/glass-tiers.md).
5. **Make it fast.** Out of the box it has 8 parallels, 500% speed and 60% EU. A **Parallel Hatch** gives 16x its parallels, and every voltage tier of that hatch cuts time by 25% more. It also gets faster with better **glass** (each tier: less time and EU). Multi-amp, laser and wireless energy hatches all work.
6. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
7. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Machine Type: Vacuum Freezer
* 8 Parallels, 500% Speed, 60% EU Usage
* Every glass tier: -5% time and -5% EU (compounding)
* A Parallel Hatch gives 16x its parallels, and per hatch voltage tier:
* -25% time (compounding), -2% EU
* Supports Multi-Amp, Laser and Wireless Energy Hatches!
* Ported from GT-Not-Leisure (GTNH addon)
* Add Mod: GT Not Leisure: 犰狳重工 GT-Odyssey

| | |
|---|---|
| Size (W x H x D) | 31x9x13 |
| Runs | Vacuum Freezer (224 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:frostproof_machine_casing" /> | 1235 |
| **Antifreeze Heatproof Machine Casing** | 230 |
| <ItemLink id="gtceu:tungstensteel_pipe_casing" /> | 208 |
| <ItemLink id="gtceu:neutronium_frame" /> | 120 |
| <ItemLink id="gtceu:high_power_casing" /> | 80 |
| <ItemLink id="gtna:hollow_casing" /> | 56 |
| **Neutron Pipe Block** | 40 |
| **Reinforced Fusion Glass** | 36 |
| <ItemLink id="gtceu:filter_casing" /> | 20 |
| <ItemLink id="gtapexadditions:borosilicate_glass" /> | 20 |
| **Laser Containment Casing** | 10 |
| **Laser Cooling Casing** | 8 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:iv_parallel_hatch" /> x1, <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:compound_extreme_cooling_unit" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="63CD84458481A72F">Compound Extreme Cooling Unit</QuestLink> (Tier 10 - UEV)
