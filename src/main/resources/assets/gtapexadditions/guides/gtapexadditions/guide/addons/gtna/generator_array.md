---
navigation:
  title: "Generator Array"
  parent: addons/gtna/gtna-index.md
  position: 19
  icon: gtna:generator_array
item_ids:
- gtna:generator_array
---

# Generator Array

<Multiblock id="gtna:generator_array" />

**From:** GTNA

**Runs:** Steam Turbine, Gas Turbine, Combustion Generator

## What it does

* Main Function: Runs matching GTCEu generators using their normal fuel recipes.
* Generator limit: 4 of the same type and tier, in the controller slot or input bus.
* Generation multiplier: 1.3× per installed generator; fuel use rises with output.
* Fuel enters through fluid hatches; energy exits through the dynamo hatch.
* Wireless mode: sends energy to the owner's Nexus Flux Matrix using its configured loss policy.
* Supported generators: Steam Turbine, Gas Turbine, Combustion Generator.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Take the power out.** This multiblock makes EU: put **Dynamo Hatches** (or laser source hatches) on it and cable them to your network. A dynamo of a higher tier carries more per amp; if power has nowhere to go, the machine stops or wastes it.
3. **Connect inputs and outputs:** fluids in through **Input Hatches** (up to 1 fluid per recipe); fluid products out through **Output Hatches**.
4. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
5. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* - Main Function
* ∘ Runs up to four generators of the same type and tier
* ∘ Generation scales by 1.3x per installed generator; fuel use scales with output
* ∘ Supported generators: Steam Turbine, Gas Turbine, Combustion Generator
* ∘ Wireless output sends energy to the owner's Nexus Flux Matrix with 5% loss
* - Recipes Type : Steam Turbine, Gas Turbine, Combustion Generator
* Source: GregTech Odyssey (GTO)

| | |
|---|---|
| Size (W x H x D) | 3x3x3 |
| Runs | Steam Turbine (3 recipes), Gas Turbine (20 recipes), Combustion Generator (17 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:solid_machine_casing" /> | 14 |
| <ItemLink id="gtceu:tempered_glass" /> | 8 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_output_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:generator_array" limit="1" fallbackText="See JEI for the controller recipe." />
