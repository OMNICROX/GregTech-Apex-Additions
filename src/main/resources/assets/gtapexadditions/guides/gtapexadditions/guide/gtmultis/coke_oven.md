---
navigation:
  title: "Coke Oven"
  parent: gtmultis/gtmultis-index.md
  position: 1
  icon: gtceu:coke_oven
item_ids:
- gtceu:coke_oven
---

# Coke Oven

<Multiblock id="gtceu:coke_oven" />

**Unlocks:** Steam age

The **Coke Oven** bakes coal into **coke** and logs into **charcoal**, giving **creosote** as a by-product. It needs
no fuel and no power.

* A 3x3x3 cube of **Coke Oven Bricks** with the controller in the middle of one side. It is hollow.
* Put items into the controller (or a **Coke Oven Hatch** in the wall, which also lets pipes and hoppers in and out).
* It holds 32 buckets of creosote. Pump creosote out through a hatch, or the oven stops when the tank is full.

Coke burns longer than coal and is what the [Primitive Blast Furnace](primitive_blast_furnace.md) likes best.
Creosote fuels a steam boiler or treats wood.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses**; products out through **Output Buses**; fluid products out through **Output Hatches**.
4. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

| | |
|---|---|
| Size (W x H x D) | 3x3x3 |
| Runs | Coke Oven (3 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:coke_oven_bricks" /> | 25 |

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtceu:coke_oven" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="655C44DA4C464D73">Coke Oven</QuestLink> (Tier 0 - Stone Age)
