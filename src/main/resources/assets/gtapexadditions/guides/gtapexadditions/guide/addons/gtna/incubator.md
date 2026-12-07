---
navigation:
  title: "Incubator"
  parent: addons/gtna/gtna-index.md
  position: 27
  icon: gtna:incubator
item_ids:
- gtna:incubator
---

# Incubator

<Multiblock id="gtna:incubator" />

**From:** GTNA

**Runs:** Incubator

## What it does

* Cultivates vein essences from seeds, ore samples, Biomass and Milk. World data is reusable.
* Cultivates vein essences from seeds and ore samples.
* Consumes 10,000 mB each of Biomass and Milk per culture; produces 64 essences.
* World and planet data is reusable. Culture time is configurable and reduced by overclock.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **HV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 6 different items); fluids in through **Input Hatches** (up to 2 fluids per recipe); products out through **Output Buses**.
4. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
5. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

| | |
|---|---|
| Size (W x H x D) | 5x5x5 |
| Runs | Incubator (45 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:plascrete" /> | 50 |
| <ItemLink id="gtceu:cleanroom_glass" /> | 32 |
| <ItemLink id="minecraft:sponge" /> | 9 |
| <ItemLink id="gtceu:filter_casing" /> | 9 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:incubator" limit="1" fallbackText="See JEI for the controller recipe." />
