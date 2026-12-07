---
navigation:
  title: "Space Elevator"
  parent: addons/gtca/gtca-index.md
  position: 24
  icon: gtca:space_elevator
item_ids:
- gtca:space_elevator
---

# Space Elevator

<Multiblock id="gtca:space_elevator" />

**From:** GTCA

**Runs:** Space Elevator

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it** with Energy Hatches (its tooltip and JEI show what it needs).
3. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Available Recipe Types: Space Elevator
* gtca.machine.space_elevator_desc.tooltip
* gtca.machine.space_elevator1_desc.tooltip
* gtca.machine.space_elevator2_desc.tooltip
* gtca.machine.space_elevator3_desc.tooltip

| | |
|---|---|
| Size (W x H x D) | 35x43x35 |
| Runs | Space Elevator |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtca:ultra_high_strength_concrete_floor" /> | 800 |
| <ItemLink id="gtca:space_elevator_support_structure" /> | 672 |
| <ItemLink id="gtca:space_elevator_base_casing" /> | 668 |
| <ItemLink id="gtca:space_elevator_internal_structure" /> | 360 |
| <ItemLink id="gtca:space_elevator_motor_mk_1" /> | 88 |
| <ItemLink id="gtceu:neutronium_frame" /> | 56 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtca:space_elevator" limit="1" fallbackText="See JEI for the controller recipe." />
