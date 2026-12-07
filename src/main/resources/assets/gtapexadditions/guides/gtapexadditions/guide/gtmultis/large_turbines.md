---
navigation:
  title: "Large Turbines and Combustion Engines"
  parent: gtmultis/gtmultis-index.md
  position: 5
  icon: gtceu:steam_large_turbine
item_ids:
- gtceu:steam_large_turbine
- gtceu:gas_large_turbine
- gtceu:plasma_large_turbine
- gtceu:large_combustion_engine
- gtceu:extreme_combustion_engine
---

# Large Turbines and Combustion Engines

<Multiblock id="gtceu:steam_large_turbine" />

**Unlocks:** HV to LuV

The big generators of the mid game. All output through a **Dynamo Hatch**.

| Generator | Fuel |
|---|---|
| <ItemLink id="gtceu:steam_large_turbine" /> | Steam |
| <ItemLink id="gtceu:gas_large_turbine" /> | Gas fuels (methane, natural gas, ...) |
| <ItemLink id="gtceu:plasma_large_turbine" /> | Plasma from fusion |
| <ItemLink id="gtceu:large_combustion_engine" /> | Liquid fuels (diesel, gasoline...); oxygen boosts it |
| <ItemLink id="gtceu:extreme_combustion_engine" /> | Liquid fuels; liquid oxygen boosts it |

## Turbines

* A turbine needs a **turbine rotor** in its **Rotor Holder**. The rotor's material sets efficiency, power and
  durability; the rotor wears out and must be replaced.
* A higher-tier Rotor Holder spins faster and gives more power.
* Turbines take time to spin up and spin down.

## Combustion engines

* Need **lubricant** as well as fuel. Adding oxygen (or liquid oxygen for the Extreme engine) boosts output.
* The intake side must face open air.

## Running them

#### Running the Large Steam Turbine

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Rotor first.** Put a **turbine rotor** in the Rotor Holder: the rotor material sets power, efficiency and how long it lasts; a better Rotor Holder adds efficiency.
3. **Fuel in, power out.** Pipe the fuel (steam, gas, plasma...) into the Input Hatch and take EU out of the **Dynamo Hatch**; the turbine spins up over time and runs best at full speed.
4. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
5. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

#### Running the Large Gas Turbine

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Rotor first.** Put a **turbine rotor** in the Rotor Holder: the rotor material sets power, efficiency and how long it lasts; a better Rotor Holder adds efficiency.
3. **Fuel in, power out.** Pipe the fuel (steam, gas, plasma...) into the Input Hatch and take EU out of the **Dynamo Hatch**; the turbine spins up over time and runs best at full speed.
4. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
5. **Muffler:** its muffler hatch must face open air (nothing in front of it), or the machine stops.
6. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

#### Running the Large Plasma Turbine

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Rotor first.** Put a **turbine rotor** in the Rotor Holder: the rotor material sets power, efficiency and how long it lasts; a better Rotor Holder adds efficiency.
3. **Fuel in, power out.** Pipe the fuel (steam, gas, plasma...) into the Input Hatch and take EU out of the **Dynamo Hatch**; the turbine spins up over time and runs best at full speed.
4. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
5. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

#### Running the Large Combustion Engine

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Take the power out.** This multiblock makes EU: put **Dynamo Hatches** (or laser source hatches) on it and cable them to your network. A dynamo of a higher tier carries more per amp; if power has nowhere to go, the machine stops or wastes it.
3. **Connect inputs and outputs:** fluids in through **Input Hatches** (up to 1 fluid per recipe).
4. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
5. **Muffler:** its muffler hatch must face open air (nothing in front of it), or the machine stops.
6. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

#### Running the Extreme Combustion Engine

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Take the power out.** This multiblock makes EU: put **Dynamo Hatches** (or laser source hatches) on it and cable them to your network. A dynamo of a higher tier carries more per amp; if power has nowhere to go, the machine stops or wastes it.
3. **Connect inputs and outputs:** fluids in through **Input Hatches** (up to 1 fluid per recipe).
4. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
5. **Muffler:** its muffler hatch must face open air (nothing in front of it), or the machine stops.
6. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

### Large Steam Turbine

From the controller's tooltip:

* Base Production: 1024 EU/t
* Each Rotor Holder above HV adds 10% efficiency and multiplies EU/t by 2.

| | |
|---|---|
| Size (W x H x D) | 4x3x3 |
| Runs | Steam Turbine (3 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:steel_turbine_casing" /> | 28 |
| <ItemLink id="gtceu:steel_gearbox" /> | 2 |
| <ItemLink id="gtceu:iv_rotor_holder" /> | 1 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_energy_output_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Large Gas Turbine

From the controller's tooltip:

* Base Production: 4096 EU/t
* Each Rotor Holder above EV adds 10% efficiency and multiplies EU/t by 2.

| | |
|---|---|
| Size (W x H x D) | 4x3x3 |
| Runs | Gas Turbine (20 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:stainless_steel_turbine_casing" /> | 28 |
| <ItemLink id="gtceu:stainless_steel_gearbox" /> | 2 |
| <ItemLink id="gtceu:iv_rotor_holder" /> | 1 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_energy_output_hatch" /> x1, <ItemLink id="gtceu:iv_muffler_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Large Plasma Turbine

From the controller's tooltip:

* Base Production: 16384 EU/t
* Each Rotor Holder above IV adds 10% efficiency and multiplies EU/t by 2.

| | |
|---|---|
| Size (W x H x D) | 4x3x3 |
| Runs | Plasma Generator (24 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:tungstensteel_turbine_casing" /> | 28 |
| <ItemLink id="gtceu:tungstensteel_gearbox" /> | 2 |
| <ItemLink id="gtceu:iv_rotor_holder" /> | 1 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_energy_output_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Large Combustion Engine

From the controller's tooltip:

* Base Production: 2048 EU/t
* Fuel Ignition Chamber
* Uses 1000 mB/hr of Lubricant while working
* Supply 20 mB/s of Oxygen to produce up to 6144 EU/t at 2x fuel consumption.

| | |
|---|---|
| Size (W x H x D) | 3x3x4 |
| Runs | Combustion Generator (17 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:stable_machine_casing" /> | 21 |
| <ItemLink id="gtceu:engine_intake_casing" /> | 8 |
| <ItemLink id="gtceu:titanium_gearbox" /> | 2 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtna:wireless_dynamo_hatch_1024a_iv" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:iv_muffler_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Extreme Combustion Engine

From the controller's tooltip:

* Base Production: 8192 EU/t
* Extreme Chemical Energy Releaser
* Uses 1000 mB/hr of Lubricant while working
* Supply 80 mB/s of Liquid Oxygen to produce up to 32768 EU/t at 2x fuel consumption.

| | |
|---|---|
| Size (W x H x D) | 3x3x4 |
| Runs | Combustion Generator (17 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:robust_machine_casing" /> | 21 |
| <ItemLink id="gtceu:extreme_engine_intake_casing" /> | 8 |
| <ItemLink id="gtceu:tungstensteel_gearbox" /> | 2 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtna:wireless_dynamo_hatch_1024a_iv" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:iv_muffler_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtceu:steam_large_turbine" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="67110AC24B25E49A">Large Steam Turbine</QuestLink> (Tier 3 - HV)
* <QuestLink id="7C367A13D3B92127">Plasma Power</QuestLink> (Tier 6 - LuV)
* <QuestLink id="7EA44250F64E3941">Large Gas Turbine</QuestLink> (Tier 4 - EV)
