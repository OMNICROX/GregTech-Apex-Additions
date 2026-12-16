---
navigation:
  title: "Component Assembly Line"
  parent: addons/gtna/gtna-index.md
  position: 9
  icon: gtna:component_assembly_line
item_ids:
- gtna:component_assembly_line
---

# Component Assembly Line

<Multiblock id="gtna:component_assembly_line" />

**From:** GTNA

**Runs:** Component Assembly

## What it does

* Main Function: Runs the component assembly batches as a tier-cased line with a Parallel Hatch.
* Every component assembly line casing must share one tier; a batch cannot start above that tier.
* The line handles the LV–IV batches plus the eight LuV, ZPM and UV batches of the Component Assembler extension.
* GTNA ports the LV–UV casing tiers; UHV and above are documented as out of scope. GTO's cross-recipe threads are not ported.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV to UV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 7 different items); fluids in through **Input Hatches** (up to 6 fluids per recipe); products out through **Output Buses**. With this many ingredients an ME Input Bus / Hatch or an ME Pattern Buffer saves a lot of piping.
4. **Set the programmed circuit.** Most of its recipes (64 of 64) are picked by a [programmed circuit](../../gregtech/programmed-circuits.md): set it in the input bus's circuit slot; JEI shows the number for each recipe.
5. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
6. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Culmination of GTO Cosmic GregTech's years of effort, milestone in industrial automation
* Integrating complex component assembly into perfectly synchronized production line artistry
* Beneath iridium shells, thousands of precision servo motors dance in perfect harmony
* Though construction costs are staggering, the efficiency gains make it worth every penny
* From screws to chips, all basic components can be efficiently produced here
* The chairman once said: This is industry's closest approximation to divine creation
* Maintenance costs are equally high, but a necessary burden for the future
* Ushering in a new era of basic component manufacturing
* - Running Requirements
* ∘ All component assembly casings must have the same tier
* ∘ The casing tier limits which recipes can start
* ∘ A Parallel Hatch sets the batch size
* - Recipes Type : Component Assembly
* Source: GregTech Odyssey (GTO)

| | |
|---|---|
| Size (W x H x D) | 31x15x47 |
| Runs | Component Assembly (64 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtna:iridium_casing" /> | 3184 |
| <ItemLink id="gtna:naquadah_alloy_casing" /> | 1376 |
| <ItemLink id="gtceu:nonconducting_casing" /> | 1014 |
| <ItemLink id="gtna:oxidation_resistant_hastelloy_n_mechanical_casing" /> | 862 |
| <ItemLink id="gtna:precision_processing_mechanical_casing" /> | 564 |
| <ItemLink id="gtna:titanium_nitride_ceramic_impact_resistant_mechanical_block" /> | 464 |
| <ItemLink id="gtceu:cleanroom_glass" /> | 428 |
| <ItemLink id="gtna:boron_carbide_ceramic_radiation_resistant_mechanical_cube" /> | 414 |
| <ItemLink id="gtna:hastelloy_n_frame" /> | 364 |
| <ItemLink id="gtna:chemical_corrosion_resistant_pipe_casing" /> | 262 |
| <ItemLink id="gtna:pressure_containment_casing" /> | 244 |
| <ItemLink id="gtceu:filter_casing" /> | 208 |
| <ItemLink id="gtceu:hsla_steel_frame" /> | 200 |
| <ItemLink id="gtceu:ptfe_pipe_casing" /> | 178 |
| <ItemLink id="gtna:zirconia_ceramic_high_strength_bending_resistance_mechanical_block" /> | 130 |
| <ItemLink id="gtna:machine_casing_circuit_assembly_line" /> | 116 |
| <ItemLink id="gtceu:luv_hermetic_casing" /> | 96 |
| <ItemLink id="gtna:advanced_assembly_line_unit" /> | 96 |
| <ItemLink id="gtceu:naquadria_frame" /> | 90 |
| <ItemLink id="gtceu:extreme_engine_intake_casing" /> | 80 |
| <ItemLink id="gtceu:assembly_line_unit" /> | 78 |
| <ItemLink id="gtceu:white_lamp" /> | 65 |
| <ItemLink id="gtapexadditions:molecular_casing" /> | 64 |
| <ItemLink id="gtna:component_assembly_line_casing_lv" /> | 63 |
| ...and 2 more | |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:component_assembly_line" limit="1" fallbackText="See JEI for the controller recipe." />
