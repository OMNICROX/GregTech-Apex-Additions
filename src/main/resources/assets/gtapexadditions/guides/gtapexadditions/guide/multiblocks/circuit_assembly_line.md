---
navigation:
  title: "Circuit Assembly Line"
  parent: multiblocks/multiblocks-index.md
  position: 22
  icon: gtapexadditions:circuit_assembly_line
categories:
- assembly
item_ids:
- gtapexadditions:circuit_assembly_line
---

# Circuit Assembly Line

<Multiblock id="gtapexadditions:circuit_assembly_line" />

**Tier:** LuV · **Kind:** Assembly · **From:** GT++ / GTNH

Circuits in bulk. Imprinted by the first circuit it makes (imprints are permanent), it then makes that circuit from its parts much cheaper.

## Building it

In the 3D view, left drag rotates, the scroll wheel zooms and right or middle drag pans; right-click a block to see what
that spot accepts. The buttons beside it zoom, reset the view, switch between shapes, show where hatches can go and
list every block you need; the sliders under it pick a tier or show one layer at a time. The
[Multiblock Configurator](../items/structure-upgrader.md) builds it for you.

## Running the Circuit Assembly Line

It has two modes; **screwdriver the controller** to switch.

**Circuit Assembly Line mode** (the cheap one):

1. The first circuit it makes **imprints** it: from then on it only makes that circuit, from cheaper GT++ recipes.
   Imprints are permanent; break and replace the controller to clear one.
2. Its length is **5 to 16 slices** (the shapes in the 3D view): **4 parallels per slice**.

**Circuit Assembler mode:** any circuit, up to one tier below its energy hatch tier.

Both modes do 4/4 perfect overclocks.

## Reference

From the controller's tooltip:

* Machine Type: Circuit Assembler
* Circuit Assembly Line mode:
* - Imprinted by the first circuit it makes; imprints are permanent
* - Only makes that circuit, 4 parallels per slice (5-16 slices)
* Circuit Assembler mode: any circuit, recipe tier up to energy hatch tier - 1
* Screwdriver the controller to change mode
* Performs 4/4 perfect overclocks
* Break and replace the controller to clear the imprint
* Ported from GT New Horizons

| | |
|---|---|
| Size (W x H x D) | 5x3x3 up to 16x3x3 |
| Shapes | 12 (sizes or variants: the shape button in the 3D view switches) |
| Runs | Circuit Assembler (107 recipes) |

**Blocks (smallest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:solid_machine_casing" /> | 17 |
| <ItemLink id="gtapexadditions:borosilicate_glass" /> | 9 |
| <ItemLink id="gtceu:assembly_line_unit" /> | 5 |
| <ItemLink id="gtceu:assembly_line_casing" /> | 5 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_bus" /> x4, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1

**Blocks (largest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:solid_machine_casing" /> | 61 |
| <ItemLink id="gtapexadditions:borosilicate_glass" /> | 31 |
| <ItemLink id="gtceu:assembly_line_unit" /> | 16 |
| <ItemLink id="gtceu:assembly_line_casing" /> | 16 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_bus" /> x15, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:circuit_assembly_line" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="2BF98E1D590187B8">Circuit Assembly Line</QuestLink> (Tier 6 - LuV)
