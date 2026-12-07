---
navigation:
  title: "Leap Forward One Blast Furnace"
  parent: addons/gtna/gtna-index.md
  position: 35
  icon: gtna:leap_forward_one_blast_furnace
item_ids:
- gtna:leap_forward_one_blast_furnace
---

# Leap Forward One Blast Furnace

<Multiblock id="gtna:leap_forward_one_blast_furnace" />

**From:** GTNA

**Runs:** Primitive Blast Furnace

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network. It has 15 shapes (sizes or variants): the shape button flips through them.
2. **Power it.** Its recipes run from **LV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 2 different items); products out through **Output Buses**.
4. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Main Function: A Leap Forward in Primitive Technology.
* Duration: 20s, +20s per layer.
* Parallel: doubles every layer (starts at 1x).
* Max Parallel: 32,000
* Trade-off: taller structure = more items but slower cycle.
* Recipe Types: Primitive Blast Furnace
* ──────────────────────────────
* Source: GregTech Odyssey (GTO)

| | |
|---|---|
| Size (W x H x D) | 15x13x15 up to 15x27x15 |
| Shapes | 15 (sizes or variants: the shape button in the 3D view switches) |
| Runs | Primitive Blast Furnace (18 recipes) |

**Blocks (smallest shape)**

| Block | Count |
|---|---|
| <ItemLink id="minecraft:stone_bricks" /> | 383 |
| <ItemLink id="gtceu:firebricks" /> | 329 |
| <ItemLink id="gtceu:steel_frame" /> | 68 |
| <ItemLink id="gtceu:steel_firebox_casing" /> | 24 |
| <ItemLink id="gtceu:steel_machine_casing" /> | 16 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1

**Blocks (largest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:firebricks" /> | 665 |
| <ItemLink id="minecraft:stone_bricks" /> | 439 |
| <ItemLink id="gtceu:steel_frame" /> | 96 |
| <ItemLink id="gtceu:steel_firebox_casing" /> | 24 |
| <ItemLink id="gtceu:steel_machine_casing" /> | 16 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:leap_forward_one_blast_furnace" limit="1" fallbackText="See JEI for the controller recipe." />
