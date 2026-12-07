---
navigation:
  title: "Helioflare Power Forge"
  parent: addons/gtna/gtna-index.md
  position: 21
  icon: gtna:godforge_smelting_module
item_ids:
- gtna:godforge_smelting_module
---

# Helioflare Power Forge

<Multiblock id="gtna:godforge_smelting_module" />

**From:** GTNA

**Runs:** Electric Blast Furnace, Electric Furnace

## What it does

* Machine Type: Blast Furnace, Furnace
* This is a module of the Godforge
* Must be part of a Godforge to function
* Used for basic smelting operations at various temperatures
* As the first of the Godforge modules, this module performs the most basic
* thermal processing, namely smelting materials identically to a furnace or blast furnace
* The desired method of processing can be selected in the gui
* This module is specialized towards speed and high heat levels

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV to UXV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 3 different items); fluids in through **Input Hatches** (up to 1 fluid per recipe); products out through **Output Buses**; fluid products out through **Output Hatches**.
4. **Set the programmed circuit.** Most of its recipes (284 of 347) are picked by a [programmed circuit](../../gregtech/programmed-circuits.md): set it in the input bus's circuit slot; JEI shows the number for each recipe.
5. **Coils set the heat.** Its hottest recipe needs **21,800 K**. Better coils unlock hotter recipes and run cooler ones faster; see [EBF and coils](../../gregtech/ebf-and-coils.md).
6. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

| | |
|---|---|
| Size (W x H x D) | 7x7x13 |
| Runs | Electric Blast Furnace (346 recipes), Electric Furnace (1 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtna:singularity_reinforced_stellar_shielding_casing" /> | 36 |
| <ItemLink id="gtna:transcendentally_amplified_magnetic_confinement_casing" /> | 21 |
| <ItemLink id="gtna:boundless_gravitationally_severed_structure_casing" /> | 20 |
| <ItemLink id="gtna:hypogen_coil" /> | 5 |
| <ItemLink id="gtna:celestial_matter_guidance_casing" /> | 5 |
| <ItemLink id="gtna:stellar_energy_siphon_casing" /> | 1 |

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:godforge_smelting_module" limit="1" fallbackText="See JEI for the controller recipe." />
