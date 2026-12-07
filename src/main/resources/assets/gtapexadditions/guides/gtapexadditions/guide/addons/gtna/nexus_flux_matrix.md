---
navigation:
  title: "Nexus Flux Matrix"
  parent: addons/gtna/gtna-index.md
  position: 40
  icon: gtna:nexus_flux_matrix
item_ids:
- gtna:nexus_flux_matrix
---

# Nexus Flux Matrix

<Multiblock id="gtna:nexus_flux_matrix" />

**From:** GTNA

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network. It has 29 shapes (sizes or variants): the shape button flips through them.
2. **How it works:** it has no normal recipe list; it does its job directly, through its controller GUI and the rules in the description and tooltip on this page.
3. **Glass sets the energy tier.** Its glass caps the energy hatch tier; see [Glass tiers](../../gregtech/glass-tiers.md).
4. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Main Function: Massive wireless energy storage and distribution hub.
* Generates a global energy network accessible from anywhere.
* 750 MAX capacitors unlock unlimited storage and network transfer. Deposited energy remains the balance.

| | |
|---|---|
| Size (W x H x D) | 7x4x7 up to 7x32x7 |
| Shapes | 29 (sizes or variants: the shape button in the 3D view switches) |

**Blocks (smallest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:solid_machine_casing" /> | 103 |
| <ItemLink id="gtna:borosilicate_glass" /> | 40 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_energy_output_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1

**Blocks (largest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtna:borosilicate_glass" /> | 600 |
| <ItemLink id="gtceu:solid_machine_casing" /> | 215 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_energy_output_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:nexus_flux_matrix" limit="1" fallbackText="See JEI for the controller recipe." />
