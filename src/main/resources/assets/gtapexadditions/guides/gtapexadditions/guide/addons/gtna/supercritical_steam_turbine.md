---
navigation:
  title: "Supercritical Steam Turbine"
  parent: addons/gtna/gtna-index.md
  position: 75
  icon: gtna:supercritical_steam_turbine
item_ids:
- gtna:supercritical_steam_turbine
---

# Supercritical Steam Turbine

<Multiblock id="gtna:supercritical_steam_turbine" />

**From:** GTNA

**Runs:** Supercritical Steam Turbine

## What it does

* Main Function: An IV turbine that expands supercritical steam through a rotor into EU.
* Base production: 16384 EU/t. An installed rotor is required; output scales with the Rotor Holder.
* Each Rotor Holder tier above IV adds 10% efficiency and doubles the output. The supercritical module adds 2x output, +20% efficiency and a 2x rotor damage multiplier.
* Consumes Dense Supercritical Steam in place of GTO's Supercritical Steam; the fuel recipe keeps GTO's 80 mB → 8 mB distilled water numbers.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network. It has 2 shapes (sizes or variants): the shape button flips through them.
2. **Rotor first.** Put a **turbine rotor** in the Rotor Holder: the rotor material sets power, efficiency and how long it lasts; a better Rotor Holder adds efficiency.
3. **Fuel in, power out.** Pipe the fuel (steam, gas, plasma...) into the Input Hatch and take EU out of the **Dynamo Hatch**; the turbine spins up over time and runs best at full speed.
4. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
5. **Muffler:** its muffler hatch must face open air (nothing in front of it), or the machine stops.
6. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* - Power Generation Efficiency
* ∘ Base Production EUt: 16384
* ∘ Each Rotor Holder tier above IV adds 10% efficiency and multiplies EU/t by 2
* - After Module Installation
* ∘ Gains 2x speed
* ∘ Gains additional 20% turbine efficiency
* ∘ Rotor wear rate becomes 2x
* - High-Speed Mode
* ∘ High-speed mode can further increase operating speed, multiplied with modules
* - Recipes Type : Supercritical Steam Turbine
* Source: GregTech Odyssey (GTO)
* - Auxiliary Module: ✔
* Supercritical module: 2x output, +20% efficiency, 2x rotor damage multiplier and up to three extra Energy Output Hatches.

| | |
|---|---|
| Size (W x H x D) | 4x3x3 up to 7x4x5 |
| Shapes | 2 (sizes or variants: the shape button in the 3D view switches) |
| Runs | Supercritical Steam Turbine (1 recipes) |

**Blocks (smallest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtna:supercritical_turbine_casing" /> | 27 |
| <ItemLink id="gtceu:tungstensteel_gearbox" /> | 2 |
| <ItemLink id="gtceu:iv_rotor_holder" /> | 1 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_energy_output_hatch" /> x1, <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:iv_muffler_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1

**Blocks (largest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:high_temperature_smelting_casing" /> | 49 |
| <ItemLink id="gtna:supercritical_turbine_casing" /> | 24 |
| <ItemLink id="gtceu:electrolytic_cell" /> | 7 |
| <ItemLink id="gtceu:tungsten_steel_frame" /> | 3 |

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:supercritical_steam_turbine" limit="1" fallbackText="See JEI for the controller recipe." />
