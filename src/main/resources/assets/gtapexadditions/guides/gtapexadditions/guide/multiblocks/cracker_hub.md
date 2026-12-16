---
navigation:
  title: "Cracker Hub"
  parent: multiblocks/multiblocks-index.md
  position: 97
  icon: gtapexadditions:cracker_hub
categories:
- processing
item_ids:
- gtapexadditions:cracker_hub
---

# Cracker Hub

<Multiblock id="gtapexadditions:cracker_hub" />

**Tier:** UEV · **Kind:** Processing · **From:** GT-Not-Leisure

Endgame mass production for the cracker: 8 parallels at 500% speed and 60% EU, and a Parallel Hatch multiplies its parallels by 16 and cuts time 25% and EU 2 points per hatch tier. Every glass tier: 5% less time and EU. Part of the [endgame production line](../lines/endgame-line.md).

## Building it

In the 3D view, left drag rotates, the scroll wheel zooms and right or middle drag pans; right-click a block to see what
that spot accepts. The buttons beside it zoom, reset the view, switch between shapes, show where hatches can go and
list every block you need; the sliders under it pick a tier or show one layer at a time. The
[Multiblock Configurator](../items/structure-upgrader.md) builds it for you.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **MV to UV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses**; fluids in through **Input Hatches** (up to 2 fluids per recipe); fluid products out through **Output Hatches**.
4. **Set the programmed circuit.** Most of its recipes (38 of 38) are picked by a [programmed circuit](../gregtech/programmed-circuits.md): set it in the input bus's circuit slot; JEI shows the number for each recipe.
5. **Glass sets the energy tier.** Its glass caps the energy hatch tier; see [Glass tiers](../gregtech/glass-tiers.md).
6. **Make it fast.** Out of the box it has 8 parallels, 500% speed and 60% EU. A **Parallel Hatch** gives 16x its parallels, and every voltage tier of that hatch cuts time by 25% more. It also gets faster with better **glass** (each tier: less time and EU). Multi-amp, laser and wireless energy hatches all work.
7. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
8. **Muffler:** its muffler hatch must face open air (nothing in front of it), or the machine stops.
9. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Machine Type: Cracker
* 8 Parallels, 500% Speed, 60% EU Usage
* Every glass tier: -5% time and -5% EU (compounding)
* A Parallel Hatch gives 16x its parallels, and per hatch voltage tier:
* -25% time (compounding), -2% EU
* Supports Multi-Amp, Laser and Wireless Energy Hatches!
* Ported from GT-Not-Leisure (GTNH addon)
* Add Mod: GT Not Leisure: 犰狳重工 GT-Odyssey

| | |
|---|---|
| Size (W x H x D) | 15x23x25 |
| Runs | Cracker (38 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:ultimet_frame" /> | 403 |
| <ItemLink id="gtapexadditions:radiant_naquadah_alloy_casing" /> | 395 |
| **Naquadah Reinforced Block** | 360 |
| <ItemLink id="gtceu:hsss_frame" /> | 317 |
| <ItemLink id="gtceu:clean_machine_casing" /> | 310 |
| <ItemLink id="gtceu:stainless_steel_frame" /> | 286 |
| **Tesla Base Casing** | 286 |
| <ItemLink id="gtna:pressure_containment_casing" /> | 286 |
| <ItemLink id="gtceu:tungstensteel_pipe_casing" /> | 281 |
| **Ultra High Strength Concrete Floor** | 146 |
| <ItemLink id="gtceu:cupronickel_coil_block" /> | 120 |
| <ItemLink id="gtapexadditions:borosilicate_glass" /> | 96 |
| <ItemLink id="gtceu:assembly_line_grating" /> | 92 |
| <ItemLink id="gtceu:stainless_steel_turbine_casing" /> | 84 |
| <ItemLink id="gtceu:tungstensteel_turbine_casing" /> | 52 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:iv_muffler_hatch" /> x16, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:iv_parallel_hatch" /> x1, <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:cracker_hub" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="47F25768A9D16797">Cracker Hub</QuestLink> (Tier 10 - UEV)
