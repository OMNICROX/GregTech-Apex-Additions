---
navigation:
  title: "Super Critical Steam Turbine"
  parent: addons/gtca/gtca-index.md
  position: 32
  icon: gtca:shd_turbine
item_ids:
- gtca:shd_turbine
---

# Super Critical Steam Turbine

<Multiblock id="gtca:shd_turbine" />

**From:** GTCA

**Runs:** Super Critical Turbine

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Rotor first.** Put a **turbine rotor** in the Rotor Holder: the rotor material sets power, efficiency and how long it lasts; a better Rotor Holder adds efficiency.
3. **Fuel in, power out.** Pipe the fuel (steam, gas, plasma...) into the Input Hatch and take EU out of the **Dynamo Hatch**; the turbine spins up over time and runs best at full speed.
4. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
5. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Base Production: 65536 EU/t
* Each Rotor Holder above LuV adds 10% efficiency and multiplies EU/t by 2.
* Needs a rotor. Uses Supercritical steam to generate power.
* 1mB SuperCritical steam = 103 EU

| | |
|---|---|
| Size (W x H x D) | 4x3x3 |
| Runs | Super Critical Turbine (1 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtca:shd_casing" /> | 28 |
| <ItemLink id="gtca:shd_gearbox" /> | 2 |
| <ItemLink id="gtceu:iv_rotor_holder" /> | 1 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_energy_output_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtca:shd_turbine" limit="1" fallbackText="See JEI for the controller recipe." />
