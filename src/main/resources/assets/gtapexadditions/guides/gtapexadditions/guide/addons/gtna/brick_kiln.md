---
navigation:
  title: "Brick Kiln"
  parent: addons/gtna/gtna-index.md
  position: 4
  icon: gtna:brick_kiln
item_ids:
- gtna:brick_kiln
---

# Brick Kiln

<Multiblock id="gtna:brick_kiln" />

**From:** GTNA

**Runs:** Brick Furnace

## What it does

* Main Function: Ancient kiln, primitive craftsmanship.
* Fires bricks and ceramics from compressed clay and coal. No energy required.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 3 different items); products out through **Output Buses**.
4. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* - Main Function
* ∘ Fires bricks and ceramics from compressed clay and coal
* ∘ Runs without an energy hatch
* - Recipes Type : Brick Firing
* Source: GregTech Odyssey (GTO)

| | |
|---|---|
| Size (W x H x D) | 5x4x7 |
| Runs | Brick Firing (4 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="minecraft:bricks" /> | 57 |
| <ItemLink id="gtceu:firebricks" /> | 16 |
| <ItemLink id="minecraft:stone_bricks" /> | 11 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:brick_kiln" limit="1" fallbackText="See JEI for the controller recipe." />
