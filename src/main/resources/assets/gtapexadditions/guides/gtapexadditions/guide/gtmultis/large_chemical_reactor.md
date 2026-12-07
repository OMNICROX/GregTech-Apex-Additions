---
navigation:
  title: "Large Chemical Reactor"
  parent: gtmultis/gtmultis-index.md
  position: 11
  icon: gtceu:large_chemical_reactor
item_ids:
- gtceu:large_chemical_reactor
---

# Large Chemical Reactor

<Multiblock id="gtceu:large_chemical_reactor" />

**Unlocks:** HV

The **Large Chemical Reactor** (LCR) runs every Chemical Reactor recipe plus many recipes no single block can do.
It uses **perfect overclocks** (4x power, 4x speed), so it never wastes energy by running at a higher tier.

* A 3x3x3 of **Chemically Inert Machine Casings** around **PTFE Pipe Casings**, with exactly one
  **Cupronickel Coil Block** in the middle.
* Many recipes need several fluids and up to 6 outputs: give it enough hatches.
* Use [distinct buses](../gregtech/multiblock-basics.md) and programmed circuits to keep similar recipes apart.

Apex's pack setting makes multiblocks follow cleanroom rules: for cleanroom recipes, give it a **Cleaning
Maintenance Hatch** or build it inside a [Cleanroom](../gregtech/cleanroom.md).

The GTNA [Chemical Plant](chemical_plant.md) runs the same recipes with parallels.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network. It has 5 shapes (sizes or variants): the shape button flips through them.
2. **Power it.** Its recipes run from **LV to UEV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 4 different items); fluids in through **Input Hatches** (up to 5 fluids per recipe); products out through **Output Buses**; fluid products out through **Output Hatches** (up to 3). With this many ingredients an ME Input Bus / Hatch or an ME Pattern Buffer saves a lot of piping.
4. **Set the programmed circuit.** Most of its recipes (223 of 482) are picked by a [programmed circuit](../gregtech/programmed-circuits.md): set it in the input bus's circuit slot; JEI shows the number for each recipe.
5. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
6. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

| | |
|---|---|
| Size (W x H x D) | 3x3x3 |
| Shapes | 5 (sizes or variants: the shape button in the 3D view switches) |
| Runs | Large Chemical Reactor (482 recipes) |

**Blocks (smallest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:inert_machine_casing" /> | 18 |
| <ItemLink id="gtceu:ptfe_pipe_casing" /> | 1 |
| <ItemLink id="gtceu:cupronickel_coil_block" /> | 1 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:hv_input_bus" /> x1, <ItemLink id="gtceu:hv_input_hatch" /> x1, <ItemLink id="gtceu:hv_energy_input_hatch" /> x1, <ItemLink id="gtceu:maintenance_hatch" /> x1, <ItemLink id="gtceu:hv_output_bus" /> x1, <ItemLink id="gtceu:hv_output_hatch" /> x1

**Blocks (largest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:inert_machine_casing" /> | 18 |
| <ItemLink id="gtceu:ptfe_pipe_casing" /> | 1 |
| <ItemLink id="gtceu:cupronickel_coil_block" /> | 1 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:hv_input_bus" /> x1, <ItemLink id="gtceu:hv_input_hatch" /> x1, <ItemLink id="gtceu:hv_energy_input_hatch" /> x1, <ItemLink id="gtceu:maintenance_hatch" /> x1, <ItemLink id="gtceu:hv_output_bus" /> x1, <ItemLink id="gtceu:hv_output_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtceu:large_chemical_reactor" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="6EFD43406980BC16">Large Chemical Reactor</QuestLink> (Tier 3 - HV)
