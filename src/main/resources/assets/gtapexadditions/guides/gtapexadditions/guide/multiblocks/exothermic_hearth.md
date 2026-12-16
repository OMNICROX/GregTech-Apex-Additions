---
navigation:
  title: "Exothermic Hearth"
  parent: multiblocks/multiblocks-index.md
  position: 28
  icon: gtapexadditions:exothermic_hearth
categories:
- processing
item_ids:
- gtapexadditions:exothermic_hearth
---

# Exothermic Hearth

<Multiblock id="gtapexadditions:exothermic_hearth" />

**Tier:** ZPM · **Kind:** Processing · **From:** GT5-Unofficial

A huge blast furnace that heats itself.

## Building it

In the 3D view, left drag rotates, the scroll wheel zooms and right or middle drag pans; right-click a block to see what
that spot accepts. The buttons beside it zoom, reset the view, switch between shapes, show where hatches can go and
list every block you need; the sliders under it pick a tier or show one layer at a time. The
[Multiblock Configurator](../items/structure-upgrader.md) builds it for you.

## Running the Exothermic Hearth

A huge Electric Blast Furnace (256 parallels).

1. **Heat** = its coils' temperature + 100 K for every voltage tier past MV. Every 900 K above a recipe's heat: -5% EU;
   every 1,800 K: one **perfect** overclock.
2. **It heats up while running:** parallels grow up to x2 over 30 minutes of constant work, and cool fast when it stops.
   Keep it busy. **Molten Blaze** (250-500 mB/s) makes it heat up 6x faster.
3. Multi-amp and laser hatches work.

## Reference

From the controller's tooltip:

* Machine Type: Blast Furnace, ExH, MEBF, MBF
* Parallels: 256
* -5% EU Usage per 900 K above the recipe requirement
* Never one...
* Increases Heat by +100 K for every Voltage Tier past MV
* Every 1,800 K over the recipe requirement grants 1 Perfect Overclock
* While active, the machine heats up and multiplies its parallels up to 2x
* Takes 30 minutes of constant running to reach the maximum multiplier
* While not running, the machine rapidly cools down
* Optionally, supply 250-500 mB/s of Molten Blaze to speed up heating by 6x
* Supports Multi-Amp and Laser Hatches!
* Ported from GT5-Unofficial (GT New Horizons)

| | |
|---|---|
| Size (W x H x D) | 23x43x23 |
| Runs | Electric Blast Furnace (346 recipes) |

**Blocks**

| Block | Count |
|---|---|
| **Hearth Casing** | 1899 |
| <ItemLink id="gtceu:heatproof_machine_casing" /> | 937 |
| <ItemLink id="gtceu:cupronickel_coil_block" /> | 864 |
| **Thermal Containment Casing** | 780 |
| <ItemLink id="gtapexadditions:radiant_naquadah_alloy_casing" /> | 428 |
| <ItemLink id="gtapexadditions:borosilicate_glass" /> | 332 |
| **Black Plutonium Item Pipe Casing** | 308 |
| **Blast Smelter Heat Containment Coil** | 280 |
| <ItemLink id="gtceu:tungstensteel_pipe_casing" /> | 131 |
| **Prismatic Naquadah Frame** | 56 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:iv_muffler_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:exothermic_hearth" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="3AE4F15F94500B17">Exothermic Hearth</QuestLink> (Tier 7 - ZPM)
