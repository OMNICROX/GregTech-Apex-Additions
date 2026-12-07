---
navigation:
  title: "Integrated Ore Processor"
  parent: addons/gtna/gtna-index.md
  position: 31
  icon: gtna:integrated_ore_processor
item_ids:
- gtna:integrated_ore_processor
---

# Integrated Ore Processor

<Multiblock id="gtna:integrated_ore_processor" />

**From:** GTNA

**Runs:** Ore Processing

## What it does

* Main Function: Complete ore processing in one step.
* Available circuits:
* Circuit 1: Grinding-Grinding-Centrifuge
* Circuit 2: Grinding-Ore Wash-Thermal Centrifuge-Grinding
* Circuit 3: Grinding-Ore Wash-Grinding-Centrifuge
* Circuit 4: Grinding-Ore Wash-Sifting-Centrifuge
* Circuit 5: Grinding-Chemical Bath-Thermal Centrifuge-Grinding
* Circuit 6: Grinding-Chemical Bath-Grinding-Centrifuge
* Circuit 7: Grinding-Chemical Bath-Sifting-Centrifuge

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 2 different items); fluids in through **Input Hatches** (up to 1 fluid per recipe); products out through **Output Buses**.
4. **Set the programmed circuit.** Most of its recipes (1112 of 1112) are picked by a [programmed circuit](../../gregtech/programmed-circuits.md): set it in the input bus's circuit slot; JEI shows the number for each recipe.
5. **Optional: a Parallel Hatch** runs several recipes at once; see [Parallels](../../gregtech/oc/parallels.md).
6. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
7. **Muffler:** its muffler hatch must face open air (nothing in front of it), or the machine stops.
8. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

| | |
|---|---|
| Size (W x H x D) | 11x12x6 |
| Runs | Integrated Ore Processing (1112 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:sturdy_machine_casing" /> | 128 |
| <ItemLink id="gtceu:clean_machine_casing" /> | 93 |
| <ItemLink id="gtceu:laminated_glass" /> | 48 |
| <ItemLink id="gtceu:tungstensteel_pipe_casing" /> | 34 |
| <ItemLink id="gtceu:blue_steel_frame" /> | 16 |
| <ItemLink id="gtceu:tungstensteel_gearbox" /> | 16 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:iv_parallel_hatch" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:zpm_muffler_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtna:thread_hatch_zpm" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:integrated_ore_processor" limit="1" fallbackText="See JEI for the controller recipe." />
