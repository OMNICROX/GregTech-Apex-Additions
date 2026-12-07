---
navigation:
  title: "Thermal Reaction Chamber"
  parent: addons/gtca/gtca-index.md
  position: 34
  icon: gtca:thermal_reactor
item_ids:
- gtca:thermal_reactor
---

# Thermal Reaction Chamber

<Multiblock id="gtca:thermal_reactor" />

**From:** GTCA

**Runs:** Thermal Reaction Chamber

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network. It has 10 shapes (sizes or variants): the shape button flips through them.
2. **Power it.** Its recipes run from **HV to ZPM**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses**; fluids in through **Input Hatches** (up to 1 fluid per recipe); products out through **Output Buses**; fluid products out through **Output Hatches** (up to 2).
4. Some recipes (1) need a [programmed circuit](../../gregtech/programmed-circuits.md): JEI shows the number.
5. **Coils set the heat.** Its hottest recipe needs **7,500 K**. Better coils unlock hotter recipes and run cooler ones faster; see [EBF and coils](../../gregtech/ebf-and-coils.md).
6. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
7. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Available Recipe Types: Thermal Catalyst Reactor

| | |
|---|---|
| Size (W x H x D) | 5x10x5 |
| Shapes | 10 (sizes or variants: the shape button in the 3D view switches) |
| Runs | Thermal Reaction Chamber (14 recipes) |

**Blocks (smallest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtca:nimonic80a_casing" /> | 51 |
| <ItemLink id="gtceu:tungsten_carbide_frame" /> | 28 |
| <ItemLink id="gtceu:cupronickel_coil_block" /> | 12 |
| <ItemLink id="gtceu:titanium_pipe_casing" /> | 7 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:lv_input_bus" /> x1, <ItemLink id="gtceu:lv_output_bus" /> x1, <ItemLink id="gtceu:maintenance_hatch" /> x1, <ItemLink id="gtceu:lv_energy_input_hatch" /> x1, <ItemLink id="gtceu:lv_input_hatch" /> x1, <ItemLink id="gtceu:lv_output_hatch" /> x1

**Blocks (largest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtca:nimonic80a_casing" /> | 51 |
| <ItemLink id="gtceu:tungsten_carbide_frame" /> | 28 |
| <ItemLink id="gtna:eternal_coil" /> | 12 |
| <ItemLink id="gtceu:titanium_pipe_casing" /> | 7 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:lv_input_bus" /> x1, <ItemLink id="gtceu:lv_output_bus" /> x1, <ItemLink id="gtceu:maintenance_hatch" /> x1, <ItemLink id="gtceu:lv_energy_input_hatch" /> x1, <ItemLink id="gtceu:lv_input_hatch" /> x1, <ItemLink id="gtceu:lv_output_hatch" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtca:thermal_reactor" limit="1" fallbackText="See JEI for the controller recipe." />
