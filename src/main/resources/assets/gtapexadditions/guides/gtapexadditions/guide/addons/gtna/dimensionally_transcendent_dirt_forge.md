---
navigation:
  title: "Dimensionally Transcendent Dirt Forge"
  parent: addons/gtna/gtna-index.md
  position: 10
  icon: gtna:dimensionally_transcendent_dirt_forge
item_ids:
- gtna:dimensionally_transcendent_dirt_forge
---

# Dimensionally Transcendent Dirt Forge

<Multiblock id="gtna:dimensionally_transcendent_dirt_forge" />

**From:** GTNA

**Runs:** Primitive Blast Furnace

## What it does

* Absurd primitive forge shell, repurposed for massive primitive blast throughput.
* Parallel: Processes up to 524288 primitive blast recipes.
* Structure: DTPF shell using primitive bricks, bricks, dirt, and stone bricks.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 2 different items); products out through **Output Buses**.
4. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

| | |
|---|---|
| Size (W x H x D) | 33x24x27 |
| Runs | Primitive Blast Furnace (18 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="minecraft:stone_bricks" /> | 1691 |
| <ItemLink id="minecraft:dirt" /> | 1608 |
| <ItemLink id="minecraft:bricks" /> | 972 |
| <ItemLink id="gtceu:firebricks" /> | 141 |

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:dimensionally_transcendent_dirt_forge" limit="1" fallbackText="See JEI for the controller recipe." />
