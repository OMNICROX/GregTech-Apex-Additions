---
navigation:
  title: "Nexus Assembly Forge"
  parent: addons/gtna/gtna-index.md
  position: 39
  icon: gtna:nexus_molecular_forge
item_ids:
- gtna:nexus_molecular_forge
---

# Nexus Assembly Forge

<Multiblock id="gtna:nexus_molecular_forge" />

**From:** GTNA

## What it does

* Main Function: Ultra-fast AE2 mass crafting forge.
* Queues jobs from Nexus Craft Pattern Hatches and materializes them in giant batches.
* Parallel crafting follows the AE2 CPU and is optimized for extreme throughput.
* Each operation materializes every queued craft output at once.
* Queued crafts do not consume physical ingredients.
* Power Cost: 1 EU per crafted item, compressed into batch EU/t.
* HUD shows pattern hatches, loaded patterns, queued outputs, active batch, and forge ceiling.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **How it works:** it has no normal recipe list; it does its job directly, through its controller GUI and the rules in the description and tooltip on this page.
3. **Glass sets the energy tier.** Its glass caps the energy hatch tier; see [Glass tiers](../../gregtech/glass-tiers.md).
4. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

| | |
|---|---|
| Size (W x H x D) | 9x11x9 |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtna:zirconia_ceramic_high_strength_bending_resistance_mechanical_block" /> | 96 |
| <ItemLink id="gtna:oxidation_resistant_hastelloy_n_mechanical_casing" /> | 55 |
| <ItemLink id="gtna:hastelloy_n_frame" /> | 50 |
| <ItemLink id="gtna:naquadah_borosilicate_glass" /> | 40 |
| <ItemLink id="gtceu:high_power_casing" /> | 32 |
| <ItemLink id="gtna:process_machine_casing" /> | 24 |
| <ItemLink id="gtna:magtech_casing" /> | 20 |
| <ItemLink id="gtceu:assembly_line_unit" /> | 18 |
| <ItemLink id="gtna:compressor_controller_casing" /> | 18 |
| <ItemLink id="gtceu:europium_frame" /> | 8 |
| <ItemLink id="gtna:extreme_density_casing" /> | 5 |

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:nexus_molecular_forge" limit="1" fallbackText="See JEI for the controller recipe." />
