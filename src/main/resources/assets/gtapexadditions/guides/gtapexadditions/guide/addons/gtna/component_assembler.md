---
navigation:
  title: "Component Assembler"
  parent: addons/gtna/gtna-index.md
  position: 8
  icon: gtna:component_assembler
item_ids:
- gtna:component_assembler
---

# Component Assembler

<Multiblock id="gtna:component_assembler" />

**From:** GTNA

**Runs:** Component Assembly

## What it does

* Main Function: Assembles batches of 16 electric components from materials and circuits.
* The tier of every component casing must match.
* The base structure supports recipes up to IV; a formed extension raises the cap to UV.
* Each batch needs the casing tier shown in its recipe and a numbered circuit.

> GTO's gift to new employees makes assembly feel like building blocks. The base handles recipes through IV; its extension reaches UV. Treat it well: your first salary may cost less than one of its parts.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network. It has 3 shapes (sizes or variants): the shape button flips through them.
2. **Power it.** Its recipes run from **LV to UV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 7 different items); fluids in through **Input Hatches** (up to 6 fluids per recipe); products out through **Output Buses**. With this many ingredients an ME Input Bus / Hatch or an ME Pattern Buffer saves a lot of piping.
4. **Set the programmed circuit.** Most of its recipes (64 of 64) are picked by a [programmed circuit](../../gregtech/programmed-circuits.md): set it in the input bus's circuit slot; JEI shows the number for each recipe.
5. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
6. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* GTO Group's thoughtful gift for rookie employees, making assembly as easy as building blocks
* Supports up to IV tier recipes, effectively reducing early-stage component processing costs
* Friendly reminder from the chairman: Treat it well, your first salary might not even cover one of its parts
* - Running Requirements
* ∘ Can only run IV-tier and below recipes
* ∘ After upgrading the structure, it supports tier UV, and allows installing Accelerate Hatches
* ∘ After upgrading the structure again, it supports Parallel Control Hatch and Laser Hatch
* - Recipes Type : Component Assembly
* Source: GregTech Odyssey (GTO)
* - Auxiliary Module: ✔
* Allows the expansion of structures to improve machine efficiency.
* Expansion structures can install additional hatches to bring additional bonuses.
* Hatch types unlocked by installing auxiliary modules : Laser Hatch, Parallel Hatch, Accelerate Hatch

| | |
|---|---|
| Size (W x H x D) | 7x5x5 up to 29x6x20 |
| Shapes | 3 (sizes or variants: the shape button in the 3D view switches) |
| Runs | Component Assembly (64 recipes) |

**Blocks (smallest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:solid_machine_casing" /> | 61 |
| <ItemLink id="gtna:component_assembly_casing_lv" /> | 18 |
| <ItemLink id="gtceu:assembly_line_grating" /> | 18 |
| <ItemLink id="gtceu:tempered_glass" /> | 18 |
| <ItemLink id="gtna:multi_functional_casing" /> | 14 |
| <ItemLink id="gtceu:steel_machine_casing" /> | 9 |
| <ItemLink id="minecraft:iron_bars" /> | 4 |
| <ItemLink id="gtceu:steel_frame" /> | 2 |
| <ItemLink id="gtceu:steel_gearbox" /> | 2 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1

**Blocks (largest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtna:three_proof_computer_casing" /> | 332 |
| <ItemLink id="gtceu:nonconducting_casing" /> | 212 |
| <ItemLink id="gtna:carbon_fiber_polyphenylene_sulfide_composite_frame" /> | 90 |
| <ItemLink id="gtceu:palladium_substation" /> | 86 |
| <ItemLink id="gtna:electric_power_transmission_casing" /> | 47 |
| <ItemLink id="gtna:machining_control_casing_mk2" /> | 32 |
| <ItemLink id="gtna:energy_control_casing_mk2" /> | 32 |
| <ItemLink id="gtceu:solid_machine_casing" /> | 6 |

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:component_assembler" limit="1" fallbackText="See JEI for the controller recipe." />
