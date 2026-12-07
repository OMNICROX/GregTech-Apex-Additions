---
navigation:
  title: "ME Storage"
  parent: addons/gtna/gtna-index.md
  position: 37
  icon: gtna:me_storage
item_ids:
- gtna:me_storage
---

# ME Storage

<Multiblock id="gtna:me_storage" />

**From:** GTNA

## What it does

* Expandable ME storage multiblock.
* Repeat the core slice to install up to 128 storage sections.
* Requires exactly one ME Storage Access, Big Storage Access, or IO Port Hatch.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network. It has 128 shapes (sizes or variants): the shape button flips through them.
2. **How it works:** it has no normal recipe list; it does its job directly, through its controller GUI and the rules in the description and tooltip on this page.
3. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

| | |
|---|---|
| Size (W x H x D) | 5x5x3 up to 132x5x3 |
| Shapes | 128 (sizes or variants: the shape button in the 3D view switches) |

**Blocks (smallest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:computer_casing" /> | 45 |
| <ItemLink id="gtceu:computer_heat_vent" /> | 12 |
| <ItemLink id="gtna:t1_me_storage_core" /> | 6 |
| <ItemLink id="gtna:abs_black_casing" /> | 4 |
| <ItemLink id="gtceu:high_power_casing" /> | 3 |
| <ItemLink id="gtna:lithium_oxide_ceramic_heat_resistant_shock_resistant_mechanical_cube" /> | 3 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtna:me_big_storage_access_hatch" /> x1

**Blocks (largest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtna:t1_me_storage_core" /> | 768 |
| <ItemLink id="gtna:abs_black_casing" /> | 512 |
| <ItemLink id="gtna:lithium_oxide_ceramic_heat_resistant_shock_resistant_mechanical_cube" /> | 384 |
| <ItemLink id="gtceu:computer_casing" /> | 299 |
| <ItemLink id="gtceu:computer_heat_vent" /> | 12 |
| <ItemLink id="gtceu:high_power_casing" /> | 3 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtna:me_big_storage_access_hatch" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:me_storage" limit="1" fallbackText="See JEI for the controller recipe." />
