---
navigation:
  title: "Ozonation Purification Unit"
  parent: addons/gtca/gtca-index.md
  position: 14
  icon: gtca:ozonation_purification_unit
item_ids:
- gtca:ozonation_purification_unit
---

# Ozonation Purification Unit

<Multiblock id="gtca:ozonation_purification_unit" />

**From:** GTCA

**Runs:** Ozonation Purification Unit

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** fluids in through **Input Hatches** (up to 1 fluid per recipe); fluid products out through **Output Hatches**.
4. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
5. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Available Recipe Types: Purification Unit
* gtca.machine.ozonation_purification_unit_desc.tooltip
* gtca.machine.ozonation_purification_unit1_desc.tooltip
* gtca.machine.ozonation_purification_unit2_desc.tooltip
* gtca.machine.ozonation_purification_unit3_desc.tooltip

| | |
|---|---|
| Size (W x H x D) | 9x11x5 |
| Runs | Ozonation Purification Unit (1 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtca:inert_filtration_casing" /> | 101 |
| <ItemLink id="gtca:reactive_gas_contantment_casing" /> | 28 |
| <ItemLink id="gtca:borsilicate_yttrium_thorium_glass" /> | 9 |
| <ItemLink id="gtceu:tungsten_steel_frame" /> | 6 |
| <ItemLink id="gtceu:ptfe_pipe_casing" /> | 3 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtca:ozonation_purification_unit" limit="1" fallbackText="See JEI for the controller recipe." />
