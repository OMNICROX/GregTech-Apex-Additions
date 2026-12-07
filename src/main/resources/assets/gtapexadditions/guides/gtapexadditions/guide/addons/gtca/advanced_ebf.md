---
navigation:
  title: "Volcanus"
  parent: addons/gtca/gtca-index.md
  position: 35
  icon: gtca:advanced_ebf
item_ids:
- gtca:advanced_ebf
---

# Volcanus

<Multiblock id="gtca:advanced_ebf" />

**From:** GTCA

**Runs:** Electric Blast Furnace

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network. It has 10 shapes (sizes or variants): the shape button flips through them.
2. **Power it.** Its recipes run from **LV to UXV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 3 different items); fluids in through **Input Hatches** (up to 1 fluid per recipe); products out through **Output Buses**; fluid products out through **Output Hatches**.
4. **Set the programmed circuit.** Most of its recipes (284 of 346) are picked by a [programmed circuit](../../gregtech/programmed-circuits.md): set it in the input bus's circuit slot; JEI shows the number for each recipe.
5. **Coils set the heat.** Its hottest recipe needs **21,800 K**. Better coils unlock hotter recipes and run cooler ones faster; see [EBF and coils](../../gregtech/ebf-and-coils.md).
6. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
7. **Muffler:** its muffler hatch must face open air (nothing in front of it), or the machine stops.
8. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Can parallelize with Parallel Control Hatches.
* Available Recipe Types: Electric Blast Furnace
* All recipes are 50% faster!

| | |
|---|---|
| Size (W x H x D) | 7x9x7 |
| Shapes | 10 (sizes or variants: the shape button in the 3D view switches) |
| Runs | Electric Blast Furnace (346 recipes) |

**Blocks (smallest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtca:casing_aebf" /> | 163 |
| <ItemLink id="gtceu:cupronickel_coil_block" /> | 64 |
| <ItemLink id="gtceu:tungsten_frame" /> | 36 |
| <ItemLink id="gtceu:heat_vent" /> | 12 |
| <ItemLink id="gtceu:extreme_engine_intake_casing" /> | 4 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:lv_muffler_hatch" /> x5, <ItemLink id="gtceu:lv_input_bus" /> x1, <ItemLink id="gtceu:lv_output_bus" /> x1, <ItemLink id="gtceu:maintenance_hatch" /> x1, <ItemLink id="gtceu:lv_energy_input_hatch" /> x1, <ItemLink id="gtceu:lv_input_hatch" /> x1, <ItemLink id="gtceu:lv_output_hatch" /> x1

**Blocks (largest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtca:casing_aebf" /> | 163 |
| <ItemLink id="gtna:eternal_coil" /> | 64 |
| <ItemLink id="gtceu:tungsten_frame" /> | 36 |
| <ItemLink id="gtceu:heat_vent" /> | 12 |
| <ItemLink id="gtceu:extreme_engine_intake_casing" /> | 4 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:lv_muffler_hatch" /> x5, <ItemLink id="gtceu:lv_input_bus" /> x1, <ItemLink id="gtceu:lv_output_bus" /> x1, <ItemLink id="gtceu:maintenance_hatch" /> x1, <ItemLink id="gtceu:lv_energy_input_hatch" /> x1, <ItemLink id="gtceu:lv_input_hatch" /> x1, <ItemLink id="gtceu:lv_output_hatch" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtca:advanced_ebf" limit="1" fallbackText="See JEI for the controller recipe." />
