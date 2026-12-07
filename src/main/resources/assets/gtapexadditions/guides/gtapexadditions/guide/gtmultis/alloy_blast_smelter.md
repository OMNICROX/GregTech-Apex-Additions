---
navigation:
  title: "Alloy Blast Smelter"
  parent: gtmultis/gtmultis-index.md
  position: 30
  icon: gtceu:alloy_blast_smelter
item_ids:
- gtceu:alloy_blast_smelter
---

# Alloy Blast Smelter

<Multiblock id="gtceu:alloy_blast_smelter" />

**Unlocks:** EV

The **Alloy Blast Smelter** (ABS, from GCYM) melts the dusts of an alloy straight into the **molten alloy**,
skipping the Mixer and the EBF. Cool the molten metal in a Vacuum Freezer or Fluid Solidifier.

* Uses **heating coils** like the EBF, and the same bonuses: 5% less energy per 900 K above the recipe, a perfect
  overclock per 1,800 K, +100 K per Energy Hatch tier above MV.
* Takes a **Parallel Control Hatch** for 4 to 256 parallels.
* Many ABS recipes use programmed circuits; use one distinct Input Bus per circuit.

The GTNA [Mega Alloy Blast Smelter](mega_alloy_blast_smelter.md) is the late upgrade.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network. It has 10 shapes (sizes or variants): the shape button flips through them.
2. **Power it.** Its recipes run from **LV to UXV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 9 different items); fluids in through **Input Hatches** (up to 3 fluids per recipe); fluid products out through **Output Hatches**.
4. **Set the programmed circuit.** Most of its recipes (218 of 220) are picked by a [programmed circuit](../gregtech/programmed-circuits.md): set it in the input bus's circuit slot; JEI shows the number for each recipe.
5. **Coils set the heat.** Its hottest recipe needs **15,000 K**. Better coils unlock hotter recipes and run cooler ones faster; see [EBF and coils](../gregtech/ebf-and-coils.md).
6. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
7. **Muffler:** its muffler hatch must face open air (nothing in front of it), or the machine stops.
8. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Available Recipe Types: Alloy Blast Smelter
* For every 900K above the recipe temperature, a multiplicative 95% energy multiplier is applied pre-overclocking.
* For every 1800K above the recipe temperature, one overclock becomes 100% efficient (perfect overclock).
* For every voltage tier above MV, temperature is increased by 100K.

| | |
|---|---|
| Size (W x H x D) | 5x5x5 |
| Shapes | 10 (sizes or variants: the shape button in the 3D view switches) |
| Runs | Alloy Blast Smelter (220 recipes) |

**Blocks (smallest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:high_temperature_smelting_casing" /> | 34 |
| <ItemLink id="gtceu:cupronickel_coil_block" /> | 24 |
| <ItemLink id="gtceu:heat_vent" /> | 12 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:lv_energy_input_hatch" /> x2, <ItemLink id="gtceu:lv_input_bus" /> x1, <ItemLink id="gtceu:lv_input_hatch" /> x1, <ItemLink id="gtceu:maintenance_hatch" /> x1, <ItemLink id="gtceu:lv_muffler_hatch" /> x1, <ItemLink id="gtceu:lv_output_hatch" /> x1

**Blocks (largest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:high_temperature_smelting_casing" /> | 34 |
| <ItemLink id="gtna:eternal_coil" /> | 24 |
| <ItemLink id="gtceu:heat_vent" /> | 12 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:lv_energy_input_hatch" /> x2, <ItemLink id="gtceu:lv_input_bus" /> x1, <ItemLink id="gtceu:lv_input_hatch" /> x1, <ItemLink id="gtceu:maintenance_hatch" /> x1, <ItemLink id="gtceu:lv_muffler_hatch" /> x1, <ItemLink id="gtceu:lv_output_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtceu:alloy_blast_smelter" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="2E187C9F4A160184">Alloy Blast Smelter</QuestLink> (Tier 4 - EV)
