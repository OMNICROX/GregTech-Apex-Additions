---
navigation:
  title: "Blaze Blast Furnace"
  parent: addons/gtna/gtna-index.md
  position: 3
  icon: gtna:blaze_blast_furnace
item_ids:
- gtna:blaze_blast_furnace
---

# Blaze Blast Furnace

<Multiblock id="gtna:blaze_blast_furnace" />

**From:** GTNA

**Runs:** Electric Blast Furnace

## What it does

* Main Function: Runs Electric Blast Furnace recipes in up to 64 parallel at half duration.
* Consumes molten Blaze when a recipe starts and every second while working.
* Heating coil temperature must meet the recipe requirement.
* Blaze Casings use a Large Chemical Reactor recipe with the original ingredients.

> A new Tinkers' Construct employee kept a blaze spawner among the furnaces. The furnaces gained a coat of blaze residue and suddenly ran twice as fast. They could also process 64 items in a batch. The spawner was removed, but blaze acceleration stayed.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV to UXV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 3 different items); fluids in through **Input Hatches** (up to 1 fluid per recipe); products out through **Output Buses**; fluid products out through **Output Hatches**.
4. **Set the programmed circuit.** Most of its recipes (284 of 346) are picked by a [programmed circuit](../../gregtech/programmed-circuits.md): set it in the input bus's circuit slot; JEI shows the number for each recipe.
5. **Coils set the heat.** Its hottest recipe needs **21,800 K**. Better coils unlock hotter recipes and run cooler ones faster; see [EBF and coils](../../gregtech/ebf-and-coils.md).
6. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
7. **Muffler:** its muffler hatch must face open air (nothing in front of it), or the machine stops.
8. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* A new employee transferred from Tinker's Construct seems particularly fond of blazes, keeping a blaze spawner in the company's electric furnace array
* After a day, all furnaces were coated with scalding blaze residue, and strangely all machines suddenly doubled their speed
* These blaze-coated furnaces also gained 64-item batch processing capability, with efficiency growing exponentially
* The spawner was later ordered removed, but this blaze acceleration technology was widely adopted across the company
* - Running Requirements
* ∘ Requires to provide  2^(Voltage tier - 2 ) * 10mb/s of Liquid  Blaze
* # Consumes Liquid Blaze once immediately when the recipe starts
* - Time Cost Multiply : 0.5
* - Parallel Number : 64
* - Recipes Type : Electric Blast Furnace
* Source: GregTech Odyssey (GTO)

| | |
|---|---|
| Size (W x H x D) | 7x6x7 |
| Runs | Electric Blast Furnace (346 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:high_temperature_smelting_casing" /> | 66 |
| <ItemLink id="gtna:blaze_casing" /> | 37 |
| <ItemLink id="gtceu:cupronickel_coil_block" /> | 24 |
| <ItemLink id="gtceu:tungstensteel_pipe_casing" /> | 9 |
| <ItemLink id="gtceu:heat_vent" /> | 6 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:iv_muffler_hatch" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:blaze_blast_furnace" limit="1" fallbackText="See JEI for the controller recipe." />
