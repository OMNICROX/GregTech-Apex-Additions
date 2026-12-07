---
navigation:
  title: "Large Greenhouse"
  parent: addons/gtna/gtna-index.md
  position: 32
  icon: gtna:large_greenhouse
item_ids:
- gtna:large_greenhouse
---

# Large Greenhouse

<Multiblock id="gtna:large_greenhouse" />

**From:** GTNA

**Runs:** Greenhouse, Tree Growth Simulator

## What it does

* Main Function: Grows crops and trees in two selectable recipe modes.
* Running Requirements: Can cultivate trees and general crops.
* Can operate without sunlight.
* Tree recipes retain the sapling and use water; fertilizer speeds growth.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV to MV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 3 different items); fluids in through **Input Hatches** (up to 1 fluid per recipe); products out through **Output Buses**.
4. **Set the programmed circuit.** Most of its recipes (122 of 122) are picked by a [programmed circuit](../../gregtech/programmed-circuits.md): set it in the input bus's circuit slot; JEI shows the number for each recipe.
5. **Optional: a Parallel Hatch** runs several recipes at once; see [Parallels](../../gregtech/oc/parallels.md).
6. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
7. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* - Running Requirements
* ∘ Can cultivate trees and general crops
* ∘ Can operate without sunlight
* ∘ Select the tree or crop recipe mode at the controller
* - Recipes Type : Greenhouse, Tree Growth Simulator
* Source: GregTech Odyssey (GTO)

| | |
|---|---|
| Size (W x H x D) | 9x10x9 |
| Runs | Greenhouse (104 recipes), Tree Growth Simulator (18 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:clean_machine_casing" /> | 194 |
| <ItemLink id="gtceu:tempered_glass" /> | 144 |
| <ItemLink id="minecraft:mud" /> | 49 |
| <ItemLink id="gtceu:assembly_line_grating" /> | 49 |
| <ItemLink id="gtceu:stainless_steel_frame" /> | 37 |
| <ItemLink id="gtceu:ptfe_pipe_casing" /> | 36 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:iv_parallel_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:large_greenhouse" limit="1" fallbackText="See JEI for the controller recipe." />
