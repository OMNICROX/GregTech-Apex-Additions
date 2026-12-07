---
navigation:
  title: "Component Assembly Line"
  parent: multiblocks/multiblocks-index.md
  position: 17
  icon: gtapexadditions:component_assembly_line
categories:
- assembly
item_ids:
- gtapexadditions:component_assembly_line
---

# Component Assembly Line

<Multiblock id="gtapexadditions:component_assembly_line" />

**Tier:** IV · **Kind:** Assembly · **From:** GoodGenerator (GTNH)

Assembles basic components (motors, pumps, pistons, conveyors, robot arms, emitters, sensors, field generators) in large batches. Its Component Assembly Line Casing tier limits which tiers it can make.

## Building it

In the 3D view, left drag rotates, the scroll wheel zooms and right or middle drag pans; right-click a block to see what
that spot accepts. The buttons beside it zoom, reset the view, switch between shapes, show where hatches can go and
list every block you need; the sliders under it pick a tier or show one layer at a time. The
[Multiblock Configurator](../items/structure-upgrader.md) builds it for you.

## Running the Component Assembly Line

1. It assembles **components** (motors, pumps, pistons, conveyors, robot arms, emitters, sensors, field generators) in
   big batches from molten metals and parts.
2. The **Component Assembly Line Casing** tier limits what it can make: an IV casing makes IV components and below.
   Each casing tier above a recipe **halves its time**.
3. Normal overclocks with no tier-skip limit. Most recipes need many fluids: use several input hatches or an ME Input Hatch.

## Reference

From the controller's tooltip:

* Machine Type: Component Assembler
* Assembles basic components (motors, pumps, etc.) in large batches
* The Component Assembly Line Casing limits the recipes the machine can perform
* Using a higher tier casing than required halves the recipe time per tier
* Normal overclocks, no tier-skip limit
* Ported from GT New Horizons (GoodGenerator)

| | |
|---|---|
| Size (W x H x D) | 9x10x33 |
| Runs | Component Assembly Line (83 recipes) |

**Blocks**

| Block | Count |
|---|---|
| **Advanced Iridium Plated Machine Casing** | 646 |
| <ItemLink id="gtapexadditions:borosilicate_glass" /> | 280 |
| <ItemLink id="gtceu:ptfe_pipe_casing" /> | 126 |
| <ItemLink id="gtceu:assembly_line_grating" /> | 124 |
| <ItemLink id="gtceu:tungstensteel_gearbox" /> | 55 |
| **Component Assembly Line Casing (LV)** | 43 |
| <ItemLink id="gtceu:assembly_line_casing" /> | 30 |
| <ItemLink id="gtceu:tungsten_steel_frame" /> | 4 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:component_assembly_line" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="6CFAC747BCA04591">Component Assembly Line</QuestLink> (Tier 7 - ZPM)
