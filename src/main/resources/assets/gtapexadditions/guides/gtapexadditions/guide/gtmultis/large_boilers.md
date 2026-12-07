---
navigation:
  title: "Large Boilers"
  parent: gtmultis/gtmultis-index.md
  position: 4
  icon: gtceu:steel_large_boiler
item_ids:
- gtceu:bronze_large_boiler
- gtceu:steel_large_boiler
- gtceu:titanium_large_boiler
- gtceu:tungstensteel_large_boiler
---

# Large Boilers

<Multiblock id="gtceu:bronze_large_boiler" />

**Unlocks:** Steam age to EV

The **Large Boilers** burn solid or liquid fuel and make a lot of steam for steam turbines and steam multis.

| Boiler | Max temperature | Notes |
|---|---|---|
| <ItemLink id="gtceu:bronze_large_boiler" /> | 800 K | Steam age |
| <ItemLink id="gtceu:steel_large_boiler" /> | 1,800 K | LV |
| <ItemLink id="gtceu:titanium_large_boiler" /> | 3,200 K | EV |
| <ItemLink id="gtceu:tungstensteel_large_boiler" /> | 6,400 K | IV, heats up twice as fast |

* They need a while to heat up; steam output grows with temperature.
* Each mB of water becomes 160 mB of steam (pack setting). **Never let a hot boiler run dry**: refilling it with water
  while hot makes it explode. Keep the water supply steady.
* The throttle button in the controller lowers fuel use and output.

## Running them

#### Running the Large Bronze Boiler

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Water in, steam out.** Feed water (distilled water is best) through an Input Hatch and burn fuel (solid fuel in an Input Bus, liquid fuel in an Input Hatch; a solar boiler needs sun). Steam comes out of the Output Hatch.
3. **Keep the water coming.** Letting a hot boiler run dry is dangerous: put water first, then fuel. The GUI throttle lowers output and fuel use.
4. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
5. **Muffler:** its muffler hatch must face open air (nothing in front of it), or the machine stops.
6. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

#### Running the Large Steel Boiler

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Water in, steam out.** Feed water (distilled water is best) through an Input Hatch and burn fuel (solid fuel in an Input Bus, liquid fuel in an Input Hatch; a solar boiler needs sun). Steam comes out of the Output Hatch.
3. **Keep the water coming.** Letting a hot boiler run dry is dangerous: put water first, then fuel. The GUI throttle lowers output and fuel use.
4. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
5. **Muffler:** its muffler hatch must face open air (nothing in front of it), or the machine stops.
6. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

#### Running the Large Titanium Boiler

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Water in, steam out.** Feed water (distilled water is best) through an Input Hatch and burn fuel (solid fuel in an Input Bus, liquid fuel in an Input Hatch; a solar boiler needs sun). Steam comes out of the Output Hatch.
3. **Keep the water coming.** Letting a hot boiler run dry is dangerous: put water first, then fuel. The GUI throttle lowers output and fuel use.
4. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
5. **Muffler:** its muffler hatch must face open air (nothing in front of it), or the machine stops.
6. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

#### Running the Large Tungstensteel Boiler

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Water in, steam out.** Feed water (distilled water is best) through an Input Hatch and burn fuel (solid fuel in an Input Bus, liquid fuel in an Input Hatch; a solar boiler needs sun). Steam comes out of the Output Hatch.
3. **Keep the water coming.** Letting a hot boiler run dry is dangerous: put water first, then fuel. The GUI throttle lowers output and fuel use.
4. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
5. **Muffler:** its muffler hatch must face open air (nothing in front of it), or the machine stops.
6. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

### Large Bronze Boiler

From the controller's tooltip:

* Max Temperature: 1074K, Steam Production: 800mB/t
* Takes 40 seconds to boiling up
* Will explode if provided Fuel with no Water

| | |
|---|---|
| Size (W x H x D) | 3x4x3 |
| Runs | Large Boiler (130 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:steam_machine_casing" /> | 23 |
| <ItemLink id="gtceu:bronze_firebox_casing" /> | 5 |
| <ItemLink id="gtceu:bronze_pipe_casing" /> | 2 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:iv_muffler_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:ulv_output_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Large Steel Boiler

From the controller's tooltip:

* Max Temperature: 2074K, Steam Production: 1800mB/t
* Takes 90 seconds to boiling up
* Will explode if provided Fuel with no Water

| | |
|---|---|
| Size (W x H x D) | 3x4x3 |
| Runs | Large Boiler (130 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:solid_machine_casing" /> | 23 |
| <ItemLink id="gtceu:steel_firebox_casing" /> | 5 |
| <ItemLink id="gtceu:steel_pipe_casing" /> | 2 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:iv_muffler_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:ulv_output_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Large Titanium Boiler

From the controller's tooltip:

* Max Temperature: 3474K, Steam Production: 3200mB/t
* Takes 160 seconds to boiling up
* Will explode if provided Fuel with no Water

| | |
|---|---|
| Size (W x H x D) | 3x4x3 |
| Runs | Large Boiler (130 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:stable_machine_casing" /> | 23 |
| <ItemLink id="gtceu:titanium_firebox_casing" /> | 5 |
| <ItemLink id="gtceu:titanium_pipe_casing" /> | 2 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:iv_muffler_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:ulv_output_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Large Tungstensteel Boiler

From the controller's tooltip:

* Max Temperature: 6674K, Steam Production: 6400mB/t
* Takes 160 seconds to boiling up
* Will explode if provided Fuel with no Water

| | |
|---|---|
| Size (W x H x D) | 3x4x3 |
| Runs | Large Boiler (130 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:robust_machine_casing" /> | 23 |
| <ItemLink id="gtceu:tungstensteel_firebox_casing" /> | 5 |
| <ItemLink id="gtceu:tungstensteel_pipe_casing" /> | 2 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:iv_muffler_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:ulv_output_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtceu:bronze_large_boiler" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="4FE1AFB64870D223">Large Bronze Boiler</QuestLink> (Tier 1 - LV)
