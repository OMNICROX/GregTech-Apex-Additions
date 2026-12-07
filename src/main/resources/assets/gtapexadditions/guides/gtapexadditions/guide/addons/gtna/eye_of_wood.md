---
navigation:
  title: "Eye of Wood"
  parent: addons/gtna/gtna-index.md
  position: 16
  icon: gtna:eye_of_wood
item_ids:
- gtna:eye_of_wood
---

# Eye of Wood

<Multiblock id="gtna:eye_of_wood" />

**From:** GTNA

## What it does

* Main Function: Overworld-only ore condenser based on the original Twist Space Technology machine.
* Constantly consumes Water and Lava from input hatches and stores both inside the machine.
* Peak success rate: 75% when stored Water and Lava are both exactly 256,000 mB.
* Success falls off as either stored fluid drifts away from the 256,000 mB target.
* Each run takes a fixed 60 seconds.
* Success outputs large Overworld ore bundles.
* Failure vents a huge amount of Steam, up to 270,000,000 mB.
* Structure: iconic 33x33x33 Eye of Wood using bricks, planks, bookshelves, lapis, cracked stone bricks, and steel casings.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **How it works:** it has no normal recipe list; it does its job directly, through its controller GUI and the rules in the description and tooltip on this page.
3. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

| | |
|---|---|
| Size (W x H x D) | 33x33x33 |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="minecraft:bricks" /> | 896 |
| <ItemLink id="minecraft:oak_planks" /> | 534 |
| <ItemLink id="minecraft:lapis_block" /> | 168 |
| <ItemLink id="minecraft:bookshelf" /> | 138 |
| <ItemLink id="minecraft:cracked_stone_bricks" /> | 48 |
| <ItemLink id="gtceu:steam_machine_casing" /> | 36 |

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:eye_of_wood" limit="1" fallbackText="See JEI for the controller recipe." />
