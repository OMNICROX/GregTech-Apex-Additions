---
navigation:
  title: "Multi Smelter"
  parent: gtmultis/gtmultis-index.md
  position: 16
  icon: gtceu:multi_smelter
item_ids:
- gtceu:multi_smelter
---

# Multi Smelter

<Multiblock id="gtceu:multi_smelter" />

**Unlocks:** MV

The **Multi Smelter** smelts many items at once in normal furnace recipes (and alloy smelter recipes in its second
mode). Its **coils** set how many items it handles per run: hotter coils, more parallel smelting. It uses very little
power per item, so it is the best bulk furnace of the mid game.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network. It has 10 shapes (sizes or variants): the shape button flips through them.
2. **Power it.** Its recipes run from **LV to EV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 2 different items); products out through **Output Buses**.
4. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
5. **Muffler:** its muffler hatch must face open air (nothing in front of it), or the machine stops.
6. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Available Recipe Types: Electric Furnace, Alloy Smelter

| | |
|---|---|
| Size (W x H x D) | 3x3x3 |
| Shapes | 10 (sizes or variants: the shape button in the 3D view switches) |
| Runs | Electric Furnace (1 recipes), Alloy Smelter (1344 recipes) |

**Blocks (smallest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:heatproof_machine_casing" /> | 11 |
| <ItemLink id="gtceu:cupronickel_coil_block" /> | 8 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:lv_energy_input_hatch" /> x2, <ItemLink id="gtceu:lv_input_bus" /> x1, <ItemLink id="gtceu:maintenance_hatch" /> x1, <ItemLink id="gtceu:lv_muffler_hatch" /> x1, <ItemLink id="gtceu:lv_output_bus" /> x1

**Blocks (largest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:heatproof_machine_casing" /> | 11 |
| <ItemLink id="gtna:eternal_coil" /> | 8 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:lv_energy_input_hatch" /> x2, <ItemLink id="gtceu:lv_input_bus" /> x1, <ItemLink id="gtceu:maintenance_hatch" /> x1, <ItemLink id="gtceu:lv_muffler_hatch" /> x1, <ItemLink id="gtceu:lv_output_bus" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtceu:multi_smelter" limit="1" fallbackText="See JEI for the controller recipe." />
