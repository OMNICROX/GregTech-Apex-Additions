---
navigation:
  title: "Thermal Power Pump"
  parent: addons/gtna/gtna-index.md
  position: 76
  icon: gtna:thermal_power_pump
item_ids:
- gtna:thermal_power_pump
---

# Thermal Power Pump

<Multiblock id="gtna:thermal_power_pump" />

**From:** GTNA

## What it does

* Main Function: Condenses steam back into water using the ambient biome.
* Oceans and rivers produce the most, the Nether produces nothing; rain boosts the output by 50%.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **How it works:** it has no normal recipe list; it does its job directly, through its controller GUI and the rules in the description and tooltip on this page.
3. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
4. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* - Main Function
* ∘ Condenses steam into water according to the surrounding biome
* ∘ Oceans and rivers produce the most; the Nether produces nothing
* ∘ Rain increases output by 50%
* - Recipes Type : Dummy
* Source: GregTech Odyssey (GTO)

| | |
|---|---|
| Size (W x H x D) | 3x3x8 |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtna:brass_reinforced_wooden_casing" /> | 25 |
| <ItemLink id="gtna:bronze_reinforced_wood" /> | 17 |
| <ItemLink id="gtceu:steam_machine_casing" /> | 12 |
| <ItemLink id="gtceu:bronze_pipe_casing" /> | 5 |
| <ItemLink id="gtceu:treated_wood_frame" /> | 4 |
| <ItemLink id="gtceu:bronze_gearbox" /> | 4 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:thermal_power_pump" limit="1" fallbackText="See JEI for the controller recipe." />
