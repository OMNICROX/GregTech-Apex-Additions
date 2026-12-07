---
navigation:
  title: "Industrial Coke Oven"
  parent: gtmultis/gtmultis-index.md
  position: 15
  icon: gtca:industrial_coke_oven
item_ids:
- gtca:industrial_coke_oven
---

# Industrial Coke Oven

<Multiblock id="gtca:industrial_coke_oven" />

**Unlocks:** MV

The **Industrial Coke Oven** (from GTCA) is an electric, multi-recipe coke oven: coal into coke, logs into charcoal
and creosote, faster and in bulk. Use it once the brick [Coke Oven](coke_oven.md) can't keep up. Its controller
tooltip and JEI page list its exact speed and recipes.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV to HV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 2 different items); fluids in through **Input Hatches** (up to 1 fluid per recipe); products out through **Output Buses**; fluid products out through **Output Hatches**.
4. **Set the programmed circuit.** Most of its recipes (22 of 23) are picked by a [programmed circuit](../gregtech/programmed-circuits.md): set it in the input bus's circuit slot; JEI shows the number for each recipe.
5. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
6. **Muffler:** its muffler hatch must face open air (nothing in front of it), or the machine stops.
7. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

| | |
|---|---|
| Size (W x H x D) | 3x3x3 |
| Runs | Industrial Coke Oven (23 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtca:tantalloy61_casing" /> | 10 |
| <ItemLink id="gtceu:tungstensteel_firebox_casing" /> | 8 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:iv_muffler_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtca:industrial_coke_oven" limit="1" fallbackText="See JEI for the controller recipe." />
