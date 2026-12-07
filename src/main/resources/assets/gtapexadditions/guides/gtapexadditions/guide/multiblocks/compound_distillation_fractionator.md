---
navigation:
  title: "Compound Distillation Fractionator"
  parent: multiblocks/multiblocks-index.md
  position: 93
  icon: gtapexadditions:compound_distillation_fractionator
categories:
- processing
item_ids:
- gtapexadditions:compound_distillation_fractionator
---

# Compound Distillation Fractionator

<Multiblock id="gtapexadditions:compound_distillation_fractionator" />

**Tier:** UEV · **Kind:** Processing · **From:** GT-Not-Leisure

Endgame mass production for the distillation tower and distillery: 8 parallels at 500% speed and 60% EU, and a Parallel Hatch multiplies its parallels by 16 and cuts time 25% and EU 2 points per hatch tier. Give it an output hatch for every fluid a recipe makes. Part of the [endgame production line](../lines/endgame-line.md).

## Building it

In the 3D view, left drag rotates, the scroll wheel zooms and right or middle drag pans; right-click a block to see what
that spot accepts. The buttons beside it zoom, reset the view, switch between shapes, show where hatches can go and
list every block you need; the sliders under it pick a tier or show one layer at a time. The
[Multiblock Configurator](../items/structure-upgrader.md) builds it for you.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV to UHV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses**; fluids in through **Input Hatches** (up to 1 fluid per recipe); products out through **Output Buses**; fluid products out through **Output Hatches** (up to 11).
4. **Set the programmed circuit.** Most of its recipes (253 of 320) are picked by a [programmed circuit](../gregtech/programmed-circuits.md): set it in the input bus's circuit slot; JEI shows the number for each recipe.
5. **Make it fast.** Out of the box it has 8 parallels, 500% speed and 60% EU. A **Parallel Hatch** gives 16x its parallels, and every voltage tier of that hatch cuts time by 25% more. Multi-amp, laser and wireless energy hatches all work.
6. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
7. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Machine Type: Distillation Tower / Distillery
* 8 Parallels, 500% Speed, 60% EU Usage
* A Parallel Hatch gives 16x its parallels, and per hatch voltage tier:
* -25% time (compounding), -2% EU
* Supports Multi-Amp, Laser and Wireless Energy Hatches!
* Ported from GT-Not-Leisure (GTNH addon)
* Add Mod: GT Not Leisure: 犰狳重工 GT-Odyssey

| | |
|---|---|
| Size (W x H x D) | 27x38x11 |
| Runs | Distillation Tower (67 recipes), Distillery (253 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:clean_machine_casing" /> | 664 |
| **Industrial Water Plant Casing** | 607 |
| **Wash Plant Casing** | 604 |
| **Reinforced Sterile Water Plant Casing (Flocculation)** | 383 |
| **Naquadah Reinforced Water Plant Casing** | 325 |
| <ItemLink id="gtceu:black_steel_frame" /> | 264 |
| **Naquadria-Reinforced Water Plant Casing** | 262 |
| **Neutron Pipe Block** | 186 |
| <ItemLink id="gtceu:tungsten_carbide_frame" /> | 162 |
| <ItemLink id="gtceu:uhv_machine_casing" /> | 99 |
| **Reinforced Fusion Glass** | 96 |
| <ItemLink id="gtceu:neutronium_frame" /> | 56 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:iv_parallel_hatch" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:compound_distillation_fractionator" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="765CF0F5A17557C3">Compound Distillation Fractionator</QuestLink> (Tier 10 - UEV)
