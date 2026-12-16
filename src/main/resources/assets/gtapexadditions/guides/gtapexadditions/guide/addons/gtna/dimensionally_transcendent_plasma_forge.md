---
navigation:
  title: "Dimensionally Transcendent Plasma Forge"
  parent: addons/gtna/gtna-index.md
  position: 11
  icon: gtna:dimensionally_transcendent_plasma_forge
item_ids:
- gtna:dimensionally_transcendent_plasma_forge
---

# Dimensionally Transcendent Plasma Forge

<Multiblock id="gtna:dimensionally_transcendent_plasma_forge" />

**From:** GTNA

**Runs:** Plasma Forge

## What it does

* Machine Type: Plasma Forge, DTPF
* Transcending Dimensional Boundaries.
* Takes 8 hours of continuous run time to fully breach dimensional
* but the extra power cost is instead added in form of increased catalyst amounts
* At least 1250 Dimensional Injection Casings; up to 2 energy hatches or 1 laser
* boundaries and achieve maximum efficiency, reducing fuel consumption by up to 50%
* When no recipe is running, fuel discount decays x100 as fast as it builds up, draining
* the total amount of stored runtime
* Multidimensional spaces can be perfectly aligned and synchronized in this state,
* allowing Dimensional Convergence to occur. To reach the required stability threshold,
* a Transdimensional Alignment Matrix must be placed in the controller (not ported yet)
* When Convergence is active, it allows the forge to perform Perfect Overclocks,

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV to OpV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 3 different items); fluids in through **Input Hatches** (up to 6 fluids per recipe); products out through **Output Buses**; fluid products out through **Output Hatches** (up to 2). With this many ingredients an ME Input Bus / Hatch or an ME Pattern Buffer saves a lot of piping.
4. **Coils set the heat.** Its hottest recipe needs **13,500 K**. Better coils unlock hotter recipes and run cooler ones faster; see [EBF and coils](../../gregtech/ebf-and-coils.md).
5. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

| | |
|---|---|
| Size (W x H x D) | 33x24x33 |
| Runs | Plasma Forge (15 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtapexadditions:dimensionally_transcendent_casing" /> | 2121 |
| <ItemLink id="gtceu:cupronickel_coil_block" /> | 2112 |
| <ItemLink id="gtna:dimension_injection_casing" /> | 1268 |
| <ItemLink id="gtna:plasma_forge_bridge_casing" /> | 120 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:dimensionally_transcendent_plasma_forge" limit="1" fallbackText="See JEI for the controller recipe." />
