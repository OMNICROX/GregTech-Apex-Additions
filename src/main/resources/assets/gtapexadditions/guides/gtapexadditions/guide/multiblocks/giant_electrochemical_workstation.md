---
navigation:
  title: "Giant Electrochemical Workstation"
  parent: multiblocks/multiblocks-index.md
  position: 87
  icon: gtapexadditions:giant_electrochemical_workstation
categories:
- processing
item_ids:
- gtapexadditions:giant_electrochemical_workstation
---

# Giant Electrochemical Workstation

<Multiblock id="gtapexadditions:giant_electrochemical_workstation" />

**Tier:** UEV · **Kind:** Processing · **From:** GT-Not-Leisure

Endgame mass production for the electrolyzer: 8 parallels at 500% speed and 60% EU, and a Parallel Hatch multiplies its parallels by 16 and cuts time 25% and EU 2 points per hatch tier. Every heating coil tier: 15% less time. Part of the [endgame production line](../lines/endgame-line.md).

## Building it

In the 3D view, left drag rotates, the scroll wheel zooms and right or middle drag pans; right-click a block to see what
that spot accepts. The buttons beside it zoom, reset the view, switch between shapes, show where hatches can go and
list every block you need; the sliders under it pick a tier or show one layer at a time. The
[Multiblock Configurator](../items/structure-upgrader.md) builds it for you.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV to UV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses**; fluids in through **Input Hatches** (up to 1 fluid per recipe); products out through **Output Buses**; fluid products out through **Output Hatches** (up to 3).
4. **Make it fast.** Out of the box it has 8 parallels, 500% speed and 60% EU. A **Parallel Hatch** gives 16x its parallels, and every voltage tier of that hatch cuts time by 25% more. It also gets faster with better **heating coils** (each tier: less time). Multi-amp, laser and wireless energy hatches all work.
5. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
6. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Machine Type: Electrolyzer
* 8 Parallels, 500% Speed, 60% EU Usage
* Every heating coil tier: -15% time (compounding)
* A Parallel Hatch gives 16x its parallels, and per hatch voltage tier:
* -25% time (compounding), -2% EU
* Supports Multi-Amp, Laser and Wireless Energy Hatches!
* Ported from GT-Not-Leisure (GTNH addon)
* Add Mod: GT Not Leisure: 犰狳重工 GT-Odyssey

| | |
|---|---|
| Size (W x H x D) | 45x13x15 |
| Runs | Electrolyzer (234 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:nonconducting_casing" /> | 1240 |
| **Space Elevator Base Casing** | 451 |
| **Advanced Iridium Plated Machine Casing** | 378 |
| **Compression Pipe Casing** | 338 |
| <ItemLink id="gtceu:ptfe_pipe_casing" /> | 230 |
| **Naquadah Reinforced Water Plant Casing** | 192 |
| <ItemLink id="gtceu:polytetrafluoroethylene_frame" /> | 160 |
| **Electrode Casing** | 112 |
| **Hermetic Casing IX** | 96 |
| <ItemLink id="gtceu:cupronickel_coil_block" /> | 80 |
| <ItemLink id="gtna:neutronium_stable_casing" /> | 64 |
| <ItemLink id="gtceu:neutronium_frame" /> | 60 |
| **Tinted Industrial Glass (Light Gray)** | 20 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:iv_parallel_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:giant_electrochemical_workstation" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="66203346C028786A">Giant Electrochemical Workstation</QuestLink> (Tier 10 - UEV)
