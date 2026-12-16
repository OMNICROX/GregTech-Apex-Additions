---
navigation:
  title: "Laser Meteor Miner"
  parent: multiblocks/multiblocks-index.md
  position: 25
  icon: gtapexadditions:laser_meteor_miner
categories:
- processing
item_ids:
- gtapexadditions:laser_meteor_miner
---

# Laser Meteor Miner

<Multiblock id="gtapexadditions:laser_meteor_miner" />

**Tier:** LuV · **Kind:** Processing · **From:** Twist Space Technology

Mines a meteor (or anything) far above it with a laser. Tier 1 mines one block, tier 2 a row, tier 3 a layer. A Botania Terra Shatterer in the input bus gives fortune.

## Building it

In the 3D view, left drag rotates, the scroll wheel zooms and right or middle drag pans; right-click a block to see what
that spot accepts. The buttons beside it zoom, reset the view, switch between shapes, show where hatches can go and
list every block you need; the sliders under it pick a tier or show one layer at a time. The
[Multiblock Configurator](../items/structure-upgrader.md) builds it for you.

## Running the Laser Meteor Miner

It mines the meteor Blood Magic's **Mark of the Falling Tower** ritual calls down.

1. Put the ritual's **Master Ritual Stone in the laser's column below the machine**, and a block **48 blocks above the
   top of the machine**, right over the beacon, to catch the meteor.
2. Three tiers (the 3D view's shapes): one block per cycle (with the fortune of the pickaxe in the first input bus),
   one row (Fortune III), or one layer (Fortune IV).
3. Cycles take 2 s at MV and overclock with power. Careful: **everything within 40 blocks** of the meteor's centre is
   mined, not only the meteor.

## Reference

From the controller's tooltip:

* Machine Type: Meteor Miner
* Who needs a pickaxe when you have a laser?
* Mines the Blood Magic meteor called down by the Mark of the Falling Tower:
* put the ritual's Master Ritual Stone in the laser's column below the machine, and a block
* 48 blocks above the top of the machine, right over the beacon, to catch the meteor
* 3 tiers: one block (fortune of the pickaxe in the first input bus), one row (Fortune III)
* or one layer (Fortune IV) per cycle
* Cycles take 2 s at MV and overclock (x4 power, x1.41 speed) with a 16x voltage margin
* Everything within 40 blocks of the meteor center is mined, not only the meteor
* Ported from Twist Space Technology (GTNH addon)
* Author: Totto, added by Twist Space Technology

| | |
|---|---|
| Size (W x H x D) | 19x19x19 up to 19x22x19 |
| Shapes | 3 (sizes or variants: the shape button in the 3D view switches) |
| Runs | Laser Meteor Miner |

**Blocks (smallest shape)**

| Block | Count |
|---|---|
| **Thermally Insulated Casing** | 156 |
| **Structural Solar Casing** | 151 |
| <ItemLink id="gtceu:stainless_steel_frame" /> | 129 |
| <ItemLink id="gtceu:tempered_glass" /> | 24 |
| <ItemLink id="gtceu:naquadah_coil_block" /> | 24 |
| <ItemLink id="gtceu:superconducting_coil" /> | 19 |
| <ItemLink id="minecraft:beacon" /> | 1 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1

**Blocks (largest shape)**

| Block | Count |
|---|---|
| **Mining Black Plutonium Casing** | 593 |
| <ItemLink id="gtapexadditions:radiant_naquadah_alloy_casing" /> | 215 |
| **Neutronium Load-Bearing Casing** | 154 |
| **Iridium-Reinforced Neutronium Casing** | 102 |
| <ItemLink id="gtceu:neutronium_frame" /> | 44 |
| **Compact Fusion Coil Mk-II Prototype** | 40 |
| **Block of Bloody Ichorium** | 36 |
| **Block of Bloody Thaumium** | 28 |
| <ItemLink id="gtca:borsilicate_reinforced_iridium_glass" /> | 24 |
| <ItemLink id="gtceu:trinium_frame" /> | 20 |
| <ItemLink id="gtca:heat_resistant_trinium_plated_casing" /> | 18 |
| <ItemLink id="gtceu:superconducting_coil" /> | 13 |
| <ItemLink id="gtapexadditions:borosilicate_glass" /> | 6 |
| <ItemLink id="minecraft:beacon" /> | 1 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:laser_meteor_miner" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="4E767FBEC4A790E9">Laser Meteor Miner</QuestLink> (Tier 6 - LuV)
