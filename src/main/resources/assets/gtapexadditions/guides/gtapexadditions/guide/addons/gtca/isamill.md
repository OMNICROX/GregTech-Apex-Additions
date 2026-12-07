---
navigation:
  title: "IsaMill Grinding Machine"
  parent: addons/gtca/gtca-index.md
  position: 11
  icon: gtca:isamill
item_ids:
- gtca:isamill
---

# IsaMill Grinding Machine

<Multiblock id="gtca:isamill" />

**From:** GTCA

**Runs:** IsaMill

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **EV to ZPM**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 3 different items); products out through **Output Buses**.
4. **Set the programmed circuit.** Most of its recipes (44 of 44) are picked by a [programmed circuit](../../gregtech/programmed-circuits.md): set it in the input bus's circuit slot; JEI shows the number for each recipe.
5. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
6. **Muffler:** its muffler hatch must face open air (nothing in front of it), or the machine stops.
7. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Available Recipe Types: Grinding Machine
* Controller Block of Large Grinding Machine. Grind ores.

| | |
|---|---|
| Size (W x H x D) | 7x3x3 |
| Runs | IsaMill (44 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtca:isa_mill_casing" /> | 43 |
| <ItemLink id="gtca:isa_mill_airintake" /> | 9 |
| <ItemLink id="gtca:isa_mill_gearbox" /> | 5 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:iv_muffler_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtca:isamill" limit="1" fallbackText="See JEI for the controller recipe." />
