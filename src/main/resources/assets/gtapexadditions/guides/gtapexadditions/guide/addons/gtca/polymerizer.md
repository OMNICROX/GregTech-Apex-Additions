---
navigation:
  title: "Polymerizer"
  parent: addons/gtca/gtca-index.md
  position: 19
  icon: gtca:polymerizer
item_ids:
- gtca:polymerizer
---

# Polymerizer

<Multiblock id="gtca:polymerizer" />

**From:** GTCA

**Runs:** Polymerizer

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV to HV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 2 different items); fluids in through **Input Hatches** (up to 3 fluids per recipe); products out through **Output Buses**; fluid products out through **Output Hatches**.
4. **Set the programmed circuit.** Most of its recipes (14 of 14) are picked by a [programmed circuit](../../gregtech/programmed-circuits.md): set it in the input bus's circuit slot; JEI shows the number for each recipe.
5. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
6. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Available Recipe Types: Polymerizer

| | |
|---|---|
| Size (W x H x D) | 5x5x3 |
| Runs | Polymerizer (14 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtca:dural_casing" /> | 55 |
| <ItemLink id="gtceu:laminated_glass" /> | 6 |
| <ItemLink id="gtceu:hv_hermetic_casing" /> | 4 |
| <ItemLink id="gtceu:steel_pipe_casing" /> | 3 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtca:polymerizer" limit="1" fallbackText="See JEI for the controller recipe." />
