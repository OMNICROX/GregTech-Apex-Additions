---
navigation:
  title: "Rocket Large Turbine"
  parent: addons/gtna/gtna-index.md
  position: 44
  icon: gtna:rocket_large_turbine
item_ids:
- gtna:rocket_large_turbine
---

# Rocket Large Turbine

<Multiblock id="gtna:rocket_large_turbine" />

**From:** GTNA

**Runs:** Rocket Engine

## What it does

* Main Function: An EV rocket turbine that burns rocket fuel and converts rotor power into EU.
* Base production: 5120 EU/t. An installed rotor is required; output scales with the Rotor Holder.
* Each Rotor Holder tier above EV adds 10% efficiency and doubles the output. The rocket engine module adds 2x output, +20% efficiency and a 2x rotor damage multiplier.
* High-Speed Mode multiplies output by 3 but wears the rotor 10x faster. Only GTCEu Rocket Fuel is ported; GTO's other rocket fuels are not.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network. It has 2 shapes (sizes or variants): the shape button flips through them.
2. **Rotor first.** Put a **turbine rotor** in the Rotor Holder: the rotor material sets power, efficiency and how long it lasts; a better Rotor Holder adds efficiency.
3. **Fuel in, power out.** Pipe the fuel (steam, gas, plasma...) into the Input Hatch and take EU out of the **Dynamo Hatch**; the turbine spins up over time and runs best at full speed.
4. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
5. **Muffler:** its muffler hatch must face open air (nothing in front of it), or the machine stops.
6. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* - Main Function
* ∘ Base Production EUt: 5120
* ∘ Each Rotor Holder tier above EV adds 10% efficiency and multiplies EU/t by 2
* ∘ High-Speed Mode triples output and increases rotor wear tenfold
* ∘ The rocket engine module doubles output and adds 20% efficiency
* - Recipes Type : Rocket Engine
* Source: GregTech Odyssey (GTO)
* - Auxiliary Module: ✔
* Rocket engine module: 2x output, +20% efficiency, 2x rotor damage multiplier and up to three extra Energy Output Hatches.

| | |
|---|---|
| Size (W x H x D) | 4x3x3 up to 7x4x5 |
| Shapes | 2 (sizes or variants: the shape button in the 3D view switches) |
| Runs | Rocket Engine (1 recipes) |

**Blocks (smallest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:titanium_turbine_casing" /> | 28 |
| <ItemLink id="gtceu:titanium_gearbox" /> | 2 |
| <ItemLink id="gtceu:iv_rotor_holder" /> | 1 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_energy_output_hatch" /> x1, <ItemLink id="gtceu:iv_muffler_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1

**Blocks (largest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:stable_machine_casing" /> | 49 |
| <ItemLink id="gtceu:titanium_turbine_casing" /> | 24 |
| <ItemLink id="gtceu:engine_intake_casing" /> | 7 |
| <ItemLink id="gtceu:blue_steel_frame" /> | 3 |

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:rocket_large_turbine" limit="1" fallbackText="See JEI for the controller recipe." />
