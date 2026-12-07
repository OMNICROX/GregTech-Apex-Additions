---
navigation:
  title: "Space Pump MK III"
  parent: addons/gtca/gtca-index.md
  position: 30
  icon: gtca:space_pump_mkiii
item_ids:
- gtca:space_pump_mkiii
---

# Space Pump MK III

<Multiblock id="gtca:space_pump_mkiii" />

**From:** GTCA

**Runs:** Space Pump

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LuV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses**; fluid products out through **Output Hatches**.
4. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Available Recipe Types: Space Pump Module
* gtca.machine.space_pump_desc.tooltip

| | |
|---|---|
| Size (W x H x D) | 1x5x2 |
| Runs | Space Pump (1 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtca:space_elevator_base_casing" /> | 9 |

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtca:space_pump_mkiii" limit="1" fallbackText="See JEI for the controller recipe." />
