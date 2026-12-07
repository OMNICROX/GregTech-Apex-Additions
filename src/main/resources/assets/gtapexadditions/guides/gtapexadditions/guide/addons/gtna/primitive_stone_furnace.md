---
navigation:
  title: "Primitive Stone Furnace"
  parent: addons/gtna/gtna-index.md
  position: 43
  icon: gtna:primitive_stone_furnace
item_ids:
- gtna:primitive_stone_furnace
---

# Primitive Stone Furnace

<Multiblock id="gtna:primitive_stone_furnace" />

**From:** GTNA

**Runs:** Electric Furnace

## What it does

* Main Function: A primitive furnace carved from stone: smelts like a furnace, with no energy required.
* Feed items in and take the smelted results out; no power hatch is needed.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **EV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses**; products out through **Output Buses**.
4. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

| | |
|---|---|
| Size (W x H x D) | 3x3x3 |
| Runs | Electric Furnace (1 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="minecraft:stone" /> | 20 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:ulv_output_hatch" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:primitive_stone_furnace" limit="1" fallbackText="See JEI for the controller recipe." />
