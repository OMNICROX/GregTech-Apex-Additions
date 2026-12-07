---
navigation:
  title: "Nano Forge"
  parent: addons/gtca/gtca-index.md
  position: 13
  icon: gtca:nano_forge
item_ids:
- gtca:nano_forge
---

# Nano Forge

<Multiblock id="gtca:nano_forge" />

**From:** GTCA

**Runs:** Nano Forge

## What it does

* Machine Type: Nanite Fabricator
* Requires insane amounts of power to create nanites
* Each tier requires some structural changes
* Machine tier depends on the Nanite in any input bus (GTNA: no controller slot)
* Carbon → T1, Neutronium → T2, Transcendent Metal → T3; the nanite is never consumed
* Tier 4 has additional mechanics (not ported yet)
* Performs perfect overclocks on lower-tier recipes

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV to UEV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 3 different items); fluids in through **Input Hatches** (up to 1 fluid per recipe); products out through **Output Buses**.
4. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
5. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Available Recipe Types: Nanite Fabricator
* Requires insane amounts of power and UU-matter to create nanites. Supports Multi-Amp energy hatches!

| | |
|---|---|
| Size (W x H x D) | 9x38x8 |
| Runs | Nano Forge (3 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtca:rnac_casing" /> | 426 |
| <ItemLink id="gtca:stellar_alloy_frame" /> | 170 |
| <ItemLink id="gtca:air_intake_rnac" /> | 64 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtca:nano_forge" limit="1" fallbackText="See JEI for the controller recipe." />
