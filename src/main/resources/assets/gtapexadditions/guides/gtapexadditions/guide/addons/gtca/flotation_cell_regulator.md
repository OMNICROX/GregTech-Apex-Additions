---
navigation:
  title: "Flotation Cell Regulator"
  parent: addons/gtca/gtca-index.md
  position: 8
  icon: gtca:flotation_cell_regulator
item_ids:
- gtca:flotation_cell_regulator
---

# Flotation Cell Regulator

<Multiblock id="gtca:flotation_cell_regulator" />

**From:** GTCA

**Runs:** Flotation Cell Regulator

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **EV to LuV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 5 different items); fluids in through **Input Hatches** (up to 1 fluid per recipe); fluid products out through **Output Hatches**.
4. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
5. **Muffler:** its muffler hatch must face open air (nothing in front of it), or the machine stops.
6. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Available Recipe Types: Flotation cell
* Process that milled ore!

| | |
|---|---|
| Size (W x H x D) | 7x9x7 |
| Runs | Flotation Cell Regulator (11 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtca:flcr_casing_type_ii" /> | 72 |
| <ItemLink id="gtca:flcr_casing_type_i" /> | 52 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:iv_muffler_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtca:flotation_cell_regulator" limit="1" fallbackText="See JEI for the controller recipe." />
