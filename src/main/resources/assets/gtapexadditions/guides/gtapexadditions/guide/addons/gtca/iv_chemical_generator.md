---
navigation:
  title: "Chemical Combustion Engine"
  parent: addons/gtca/gtca-index.md
  position: 1
  icon: gtca:iv_chemical_generator
item_ids:
- gtca:iv_chemical_generator
---

# Chemical Combustion Engine

<Multiblock id="gtca:iv_chemical_generator" />

**From:** GTCA

**Runs:** Chemical Combustion Engine

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Take the power out.** This multiblock makes EU: put **Dynamo Hatches** (or laser source hatches) on it and cable them to your network. A dynamo of a higher tier carries more per amp; if power has nowhere to go, the machine stops or wastes it.
3. **Connect inputs and outputs:** fluids in through **Input Hatches** (up to 1 fluid per recipe).
4. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
5. **Muffler:** its muffler hatch must face open air (nothing in front of it), or the machine stops.
6. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Base Production: 8192 EU/t
* Supply 80 mB/s of Liquid Oxygen to produce up to 32768 EU/t at 2x fuel consumption.

| | |
|---|---|
| Size (W x H x D) | 3x3x6 |
| Runs | Chemical Combustion Engine (13 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtca:inconel718_casing" /> | 33 |
| <ItemLink id="gtceu:inert_machine_casing" /> | 8 |
| <ItemLink id="gtceu:tungstensteel_firebox_casing" /> | 2 |
| <ItemLink id="gtceu:cupronickel_coil_block" /> | 2 |
| <ItemLink id="gtceu:tungstensteel_gearbox" /> | 1 |
| <ItemLink id="gtceu:tungstensteel_pipe_casing" /> | 1 |
| <ItemLink id="gtceu:ptfe_pipe_casing" /> | 1 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:iv_muffler_hatch" /> x1, <ItemLink id="gtna:wireless_dynamo_hatch_1024a_iv" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtca:iv_chemical_generator" limit="1" fallbackText="See JEI for the controller recipe." />
