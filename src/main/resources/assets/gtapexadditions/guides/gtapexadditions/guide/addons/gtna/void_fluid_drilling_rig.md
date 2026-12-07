---
navigation:
  title: "Void Fluid Drilling Rig"
  parent: addons/gtna/gtna-index.md
  position: 80
  icon: gtna:void_fluid_drilling_rig
item_ids:
- gtna:void_fluid_drilling_rig
---

# Void Fluid Drilling Rig

<Multiblock id="gtna:void_fluid_drilling_rig" />

**From:** GTNA

**Runs:** Void Fluid Drilling

## What it does

* Produces a fluid after its natural deposit has been extracted and recorded.
* EV entry; requires reusable Deposit Data and Drilling Fluid.
* Initially operates in the origin dimension; remote production requires the corresponding upgrade.
* Parallel scales energy, reagents and output. Full output pauses the paid cycle.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Find a fluid vein first.** Bedrock fluid veins (oil, natural gas, lava, salt water...) are found with a prospector; the rig pumps the vein in the chunk it stands in.
3. **Power it** with Energy Hatches and give it an **Output Hatch**; veins slowly deplete and higher-tier rigs pump more and deplete slower.
4. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
5. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

| | |
|---|---|
| Size (W x H x D) | 3x7x3 |
| Runs | Void Fluid Drilling (6 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:steel_frame" /> | 15 |
| <ItemLink id="gtceu:stable_machine_casing" /> | 6 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:void_fluid_drilling_rig" limit="1" fallbackText="See JEI for the controller recipe." />
