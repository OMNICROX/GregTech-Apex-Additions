---
navigation:
  title: "Primitive Blast Furnace"
  parent: gtmultis/gtmultis-index.md
  position: 2
  icon: gtceu:primitive_blast_furnace
item_ids:
- gtceu:primitive_blast_furnace
---

# Primitive Blast Furnace

<Multiblock id="gtceu:primitive_blast_furnace" />

**Unlocks:** Steam age

The **Primitive Blast Furnace** (PBF) makes your **first steel** from iron, before you have electricity. It is slow,
so most players build several.

* 3 wide, 3 deep, 4 tall, made of **Firebricks**, with the controller in the bottom layer. The middle is hollow
  and the top is open.
* Put iron ingots (or iron dust, wrought iron) in, plus fuel: **coke** is fastest, coal and charcoal work too.
  Each batch also gives a little ash.
* Firebricks come from **fireclay** (clay plus brick dust); bake them in a furnace.

The [Electric Blast Furnace](../gregtech/ebf-and-coils.md) replaces it, but a few PBFs left running keep steel
coming for free while the EBF does other metals.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 2 different items); products out through **Output Buses**.
4. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

| | |
|---|---|
| Size (W x H x D) | 3x4x3 |
| Runs | Primitive Blast Furnace (18 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:firebricks" /> | 32 |

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtceu:primitive_blast_furnace" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="49B1EB40F8824DCB">Primitive Blast Furnace</QuestLink> (Tier 0.5 - Steam Age)
