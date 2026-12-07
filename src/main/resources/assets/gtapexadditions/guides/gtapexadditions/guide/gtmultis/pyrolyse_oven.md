---
navigation:
  title: "Pyrolyse Oven"
  parent: gtmultis/gtmultis-index.md
  position: 13
  icon: gtceu:pyrolyse_oven
item_ids:
- gtceu:pyrolyse_oven
---

# Pyrolyse Oven

<Multiblock id="gtceu:pyrolyse_oven" />

**Unlocks:** MV

The **Pyrolyse Oven** is an electric coke oven: it turns **logs** into **charcoal** and wood gases or creosote, and
**coal** into **coke**, with programmed circuits choosing the products. It is an early source of methane and benzene
precursors.

* Coils set the speed: **Cupronickel** coils are 25% slower, **Kanthal** is normal speed, and each coil tier after
  Kanthal adds 50% speed.
* Needs a Muffler Hatch.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network. It has 10 shapes (sizes or variants): the shape button flips through them.
2. **Power it.** Its recipes run from **LV to UV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 2 different items); fluids in through **Input Hatches** (up to 1 fluid per recipe); products out through **Output Buses**; fluid products out through **Output Hatches**.
4. **Set the programmed circuit.** Most of its recipes (27 of 27) are picked by a [programmed circuit](../gregtech/programmed-circuits.md): set it in the input bus's circuit slot; JEI shows the number for each recipe.
5. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
6. **Muffler:** its muffler hatch must face open air (nothing in front of it), or the machine stops.
7. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Cupronickel coils are 25% slower. Every coil after Kanthal increases speed by 50%.
* Electric Coke Oven

| | |
|---|---|
| Size (W x H x D) | 3x3x4 |
| Shapes | 10 (sizes or variants: the shape button in the 3D view switches) |
| Runs | Pyrolyse Oven (27 recipes) |

**Blocks (smallest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:cupronickel_coil_block" /> | 16 |
| <ItemLink id="gtceu:ulv_machine_casing" /> | 9 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:lv_energy_input_hatch" /> x2, <ItemLink id="gtceu:lv_input_bus" /> x1, <ItemLink id="gtceu:lv_input_hatch" /> x1, <ItemLink id="gtceu:lv_muffler_hatch" /> x1, <ItemLink id="gtceu:maintenance_hatch" /> x1, <ItemLink id="gtceu:lv_output_bus" /> x1, <ItemLink id="gtceu:lv_output_hatch" /> x1

**Blocks (largest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtna:eternal_coil" /> | 16 |
| <ItemLink id="gtceu:ulv_machine_casing" /> | 9 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:lv_energy_input_hatch" /> x2, <ItemLink id="gtceu:lv_input_bus" /> x1, <ItemLink id="gtceu:lv_input_hatch" /> x1, <ItemLink id="gtceu:lv_muffler_hatch" /> x1, <ItemLink id="gtceu:maintenance_hatch" /> x1, <ItemLink id="gtceu:lv_output_bus" /> x1, <ItemLink id="gtceu:lv_output_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtceu:pyrolyse_oven" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="212D8D6B76C42322">Pyrolyse Oven</QuestLink> (Tier 2 - MV)
