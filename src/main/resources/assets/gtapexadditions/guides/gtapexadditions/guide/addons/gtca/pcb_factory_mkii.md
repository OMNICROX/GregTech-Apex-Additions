---
navigation:
  title: "PCB Factory MKII"
  parent: addons/gtca/gtca-index.md
  position: 16
  icon: gtca:pcb_factory_mkii
item_ids:
- gtca:pcb_factory_mkii
---

# PCB Factory MKII

<Multiblock id="gtca:pcb_factory_mkii" />

**From:** GTCA

**Runs:** PCB Factory

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV to UHV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 5 different items); fluids in through **Input Hatches** (up to 3 fluids per recipe); products out through **Output Buses**.
4. **Set the programmed circuit.** Most of its recipes (90 of 90) are picked by a [programmed circuit](../../gregtech/programmed-circuits.md): set it in the input bus's circuit slot; JEI shows the number for each recipe.
5. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
6. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Available Recipe Types: Circuit Factory Board
* Machine tier determines available recipes. Recipe tiers (I - III) are shown in EMI/JEI/REI GUI. Each tier requires new tier of controller block and additional structures

| | |
|---|---|
| Size (W x H x D) | 11x7x11 |
| Runs | PCB Factory (90 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtca:reinforced_rpp_casing" /> | 158 |
| <ItemLink id="gtca:bpf_casing" /> | 72 |
| <ItemLink id="gtca:neutronex_frame" /> | 40 |
| <ItemLink id="gtceu:duranium_frame" /> | 34 |
| <ItemLink id="gtceu:plascrete" /> | 25 |
| <ItemLink id="gtca:reinforced_glass" /> | 25 |
| <ItemLink id="gtceu:assembly_line_grating" /> | 12 |
| <ItemLink id="gtca:incoloy_903_frame" /> | 9 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtca:pcb_factory_mkii" limit="1" fallbackText="See JEI for the controller recipe." />
