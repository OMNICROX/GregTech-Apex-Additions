---
navigation:
  title: "Advanced Integrated Ore Processor"
  parent: addons/gtna/gtna-index.md
  position: 1
  icon: gtna:advanced_integrated_ore_processor
item_ids:
- gtna:advanced_integrated_ore_processor
---

# Advanced Integrated Ore Processor

<Multiblock id="gtna:advanced_integrated_ore_processor" />

**From:** GTNA

**Runs:** Ore Processing

## What it does

* Main Function: Max Parallel: 2147483647

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 2 different items); fluids in through **Input Hatches** (up to 1 fluid per recipe); products out through **Output Buses**.
4. **Set the programmed circuit.** Most of its recipes (1112 of 1112) are picked by a [programmed circuit](../../gregtech/programmed-circuits.md): set it in the input bus's circuit slot; JEI shows the number for each recipe.
5. **Glass sets the energy tier.** Its glass caps the energy hatch tier; see [Glass tiers](../../gregtech/glass-tiers.md).
6. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Main Function: Complete ore processing in one step.
* Main Function: Max Parallel: 2147483647
* Only accepts Laser Energy Hatches.
* Processes multiple different recipes at the same time.
* Available Recipe Types: Integrated Ore Processing
* ──────────────────────────────
* Source: GregTech Leisure (GTL)

| | |
|---|---|
| Size (W x H x D) | 15x12x32 |
| Runs | Integrated Ore Processing (1112 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:robust_machine_casing" /> | 1325 |
| <ItemLink id="gtceu:tungstensteel_gearbox" /> | 512 |
| <ItemLink id="gtceu:tungstensteel_pipe_casing" /> | 259 |
| <ItemLink id="gtceu:hsss_frame" /> | 256 |
| <ItemLink id="gtceu:sturdy_machine_casing" /> | 140 |
| <ItemLink id="gtceu:assembly_line_grating" /> | 128 |
| <ItemLink id="gtna:borosilicate_glass" /> | 36 |
| <ItemLink id="gtna:restraint_device" /> | 32 |

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:advanced_integrated_ore_processor" limit="1" fallbackText="See JEI for the controller recipe." />
