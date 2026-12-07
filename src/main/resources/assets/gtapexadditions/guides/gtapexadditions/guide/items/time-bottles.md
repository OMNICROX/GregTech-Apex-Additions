---
navigation:
  title: "Time Bottles"
  parent: items/items-index.md
  position: 25
  icon: gtapexadditions:time_in_a_bottle
item_ids:
- gtapexadditions:time_in_a_bottle
- gtapexadditions:eternity_bottle
---

# Time in a Bottle and Eternity Bottle

<ItemImage id="gtapexadditions:time_in_a_bottle" scale="2" /> <ItemImage id="gtapexadditions:eternity_bottle" scale="2" />

Two bottles that make a block run faster: a machine, a furnace, a crop, anything that ticks. They work like the Time
Vial and Eternity Vial of GT New Horizons (NH-Utilities).

## Time in a Bottle (late LV)

While it is in your inventory it collects time: one second for every second you play.

Use it on a block and the block runs faster for 30 seconds. Use it again while that runs and the speed doubles for the
time that is left.

| Use | Speed | Costs at most |
|---|---|---|
| 1 | 4x | 2 min |
| 2 | 8x | 2 min |
| 3 | 16x | 4 min |
| 4 | 32x | 8 min |
| 5 | 64x | 16 min |
| 6 | 128x | 32 min |

A doubling costs the current speed times the time left, so doubling late is cheap and short. The turning circle on the
block grows with the speed.

**Sneak + use** on an accelerated block stops it and puts the unused time back into the bottle.

Carry one bottle. Every 30 seconds the time of several bottles is added to the fullest one, and the others are left at
-11 hours -45 minutes -14 seconds and stop collecting.

<GTRecipesFor id="gtapexadditions:time_in_a_bottle" limit="1" />

## GregTech machines

By default the bottle adds its speed x 0.8 to the progress of the running recipe every tick. That costs the server
nothing and the machine draws no extra power for it; a machine that is not running gains nothing. A multiblock is
accelerated at its controller.

Sneak on the **first** use and the machine gets plain extra ticks instead, like any other block. Use that for
generators and other machines that do not run recipes.

## Eternity Bottle (UV)

Never runs out and never pays. Its recipe takes a Time in a Bottle that holds at least a day of stored time.

<GTRecipesFor id="gtapexadditions:eternity_bottle" limit="1" />

## Automation

A dispenser facing a block uses the bottle in it on that block and keeps the bottle, once per redstone pulse. With an
Eternity Bottle and a slow redstone clock a machine stays accelerated for as long as the clock runs. A Time in a
Bottle in a dispenser spends its stored time the same way.

## Settings

`config/gtapexadditions-common.toml`, section `timeBottles`, has NH-Utilities' options: 8x to 256x instead of 4x to
128x, the price discount, the GregTech progress factor, crops and other random-tick blocks, merging of several
bottles, the note's volume, plus dispensers and the hours the Eternity Bottle's recipe asks for. The client file can
swap the turning circle for the speed as a number.
