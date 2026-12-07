---
navigation:
  title: "Extreme Heat Exchanger"
  parent: addons/gtca/gtca-index.md
  position: 5
  icon: gtca:extreme_heat_exchanger
item_ids:
- gtca:extreme_heat_exchanger
---

# Extreme Heat Exchanger

<Multiblock id="gtca:extreme_heat_exchanger" />

**From:** GTCA

**Runs:** Extreme Heat Exchanger

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** fluids in through **Input Hatches** (up to 2 fluids per recipe); fluid products out through **Output Hatches** (up to 3).
4. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
5. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Available Recipe Types: Heat Exchanger
* Accepts hot fluid like lava, or plasma.
* Output: SC Steam/SH Steam/Steam. Check EMI/REI/JEI for more info.

| | |
|---|---|
| Size (W x H x D) | 5x6x11 |
| Runs | Extreme Heat Exchanger (10 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:robust_machine_casing" /> | 122 |
| <ItemLink id="gtca:reinforced_glass" /> | 72 |
| <ItemLink id="gtceu:tungstensteel_pipe_casing" /> | 60 |
| <ItemLink id="gtca:pressure_resistant_wall" /> | 48 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtca:extreme_heat_exchanger" limit="1" fallbackText="See JEI for the controller recipe." />
