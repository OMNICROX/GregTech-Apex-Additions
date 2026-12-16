---
navigation:
  title: "Vacuum Drying Furnace"
  parent: addons/gtna/gtna-index.md
  position: 79
  icon: gtna:vacuum_drying_furnace
item_ids:
- gtna:vacuum_drying_furnace
---

# Vacuum Drying Furnace

<Multiblock id="gtna:vacuum_drying_furnace" />

**From:** GTNA

**Runs:** Vacuum Drying, Dehydrator

## What it does

* Main Function: Dries flotation ore foams back into GTCEu dusts, Red Mud and Water, or runs the Dehydrator family.
* Vacuum Drying mode: 4000 mB ore foam → six dust stacks + 200 mB Red Mud + 2000 mB Water. Coil temperature must reach the recipe temperature.
* Dehydrator mode: every 900K of coil temperature doubles the parallel count (2^(temperature / 900)); the Vacuum Drying mode stays serial.
* Red Mud is neutralised with hydrochloric acid in a Mixer. GTO's Mega Vacuum Drying Furnace and its trinium-compound recipe are not ported.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV to UV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** fluids in through **Input Hatches** (up to 1 fluid per recipe); products out through **Output Buses**; fluid products out through **Output Hatches** (up to 2).
4. **Coils set the heat.** Its hottest recipe needs **9,500 K**. Better coils unlock hotter recipes and run cooler ones faster; see [EBF and coils](../../gregtech/ebf-and-coils.md).
5. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
6. **Muffler:** its muffler hatch must face open air (nothing in front of it), or the machine stops.
7. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* - Main Function
* ∘ Vacuum Drying returns flotation ore foams to dusts, Red Mud and Water
* - Running Requirements
* ∘ Heating coil temperature must meet the Vacuum Drying recipe requirement
* ∘ Select Dehydrator mode to run the separate Dehydrator recipe family
* ∘ Dehydrator parallel doubles every 900K of coil temperature; Vacuum Drying stays serial
* - Recipes Type : Vacuum Drying, Dehydrator
* Source: GregTech Odyssey (GTO)

| | |
|---|---|
| Size (W x H x D) | 3x5x3 |
| Runs | Vacuum Drying (12 recipes), Dehydrator (1 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:cupronickel_coil_block" /> | 24 |
| <ItemLink id="gtapexadditions:red_steel_casing" /> | 10 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:iv_muffler_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:ulv_output_hatch" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:vacuum_drying_furnace" limit="1" fallbackText="See JEI for the controller recipe." />
