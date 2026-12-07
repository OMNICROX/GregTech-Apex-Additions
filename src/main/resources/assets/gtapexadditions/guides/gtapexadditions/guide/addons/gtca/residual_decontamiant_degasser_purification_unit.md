---
navigation:
  title: "Residual Decontamiant Degasser Purification Unit"
  parent: addons/gtca/gtca-index.md
  position: 20
  icon: gtca:residual_decontamiant_degasser_purification_unit
item_ids:
- gtca:residual_decontamiant_degasser_purification_unit
---

# Residual Decontamiant Degasser Purification Unit

<Multiblock id="gtca:residual_decontamiant_degasser_purification_unit" />

**From:** GTCA

**Runs:** Residual Decontamiant Degasser Purification Unit

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it** with Energy Hatches (its tooltip and JEI show what it needs).
3. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
4. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Available Recipe Types: Purification Unit
* gtca.machine.residual_decontamiant_degasser_purification_unit_desc.tooltip
* gtca.machine.residual_decontamiant_degasser_purification_unit1_desc.tooltip
* gtca.machine.residual_decontamiant_degasser_purification_unit3_desc.tooltip
* gtca.machine.residual_decontamiant_degasser_purification_unit4_desc.tooltip

| | |
|---|---|
| Size (W x H x D) | 17x25x17 |
| Runs | Residual Decontamiant Degasser Purification Unit |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtca:heat_resistant_trinium_plated_casing" /> | 794 |
| <ItemLink id="gtca:omni_purpose_infinity_fused_glass" /> | 621 |
| <ItemLink id="gtca:celestial_tungsten_frame" /> | 124 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtca:residual_decontamiant_degasser_purification_unit" limit="1" fallbackText="See JEI for the controller recipe." />
