---
navigation:
  title: "Mega Alloy Blast Smelter"
  parent: gtmultis/gtmultis-index.md
  position: 31
  icon: gtna:mega_alloy_blast_smelter
item_ids:
- gtna:mega_alloy_blast_smelter
---

# Mega Alloy Blast Smelter

<Multiblock id="gtna:mega_alloy_blast_smelter" />

**Unlocks:** UV

The **Mega Alloy Blast Smelter** (GTNA, ported from GTNH) runs Alloy Blast Smelter recipes in bulk:

* Uses **80% of the recipe's EU** and **60% of its time**.
* The coil temperature must meet the recipe's heat.
* Takes a **Parallel Control Hatch** for more parallels.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV to UXV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 9 different items); fluids in through **Input Hatches** (up to 3 fluids per recipe); fluid products out through **Output Hatches**.
4. **Set the programmed circuit.** Most of its recipes (218 of 220) are picked by a [programmed circuit](../gregtech/programmed-circuits.md): set it in the input bus's circuit slot; JEI shows the number for each recipe.
5. **Coils set the heat.** Its hottest recipe needs **15,000 K**. Better coils unlock hotter recipes and run cooler ones faster; see [EBF and coils](../gregtech/ebf-and-coils.md).
6. **Optional: a Parallel Hatch** runs several recipes at once; see [Parallels](../gregtech/oc/parallels.md).
7. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
8. **Muffler:** its muffler hatch must face open air (nothing in front of it), or the machine stops.
9. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* - Running Requirements
* ∘ Runs Alloy Blast Smelter recipes with heating coils and a Parallel Hatch
* - Energy Cost Multiply : 0.8
* - Time Cost Multiply : 0.6
* - Recipes Type : Alloy Blast Smelter
* Source: GregTech Odyssey (GTO)

| | |
|---|---|
| Size (W x H x D) | 11x18x11 |
| Runs | Alloy Blast Smelter (220 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:high_temperature_smelting_casing" /> | 306 |
| <ItemLink id="gtceu:tempered_glass" /> | 264 |
| <ItemLink id="gtceu:cupronickel_coil_block" /> | 240 |
| <ItemLink id="gtceu:heat_vent" /> | 160 |
| <ItemLink id="gtceu:steel_firebox_casing" /> | 24 |
| <ItemLink id="gtceu:titanium_firebox_casing" /> | 24 |
| <ItemLink id="gtceu:tungstensteel_firebox_casing" /> | 24 |
| <ItemLink id="gtceu:extreme_engine_intake_casing" /> | 20 |
| <ItemLink id="gtceu:tungstensteel_pipe_casing" /> | 15 |
| <ItemLink id="gtceu:tungsten_steel_frame" /> | 1 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:iv_parallel_hatch" /> x1, <ItemLink id="gtceu:iv_muffler_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:mega_alloy_blast_smelter" limit="1" fallbackText="See JEI for the controller recipe." />
