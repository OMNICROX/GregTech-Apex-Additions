---
navigation:
  title: "Real Annihilation Generator"
  parent: multiblocks/multiblocks-index.md
  position: 51
  icon: gtapexadditions:real_annihilation_generator
categories:
- power
item_ids:
- gtapexadditions:real_annihilation_generator
---

# Real Annihilation Generator

<Multiblock id="gtapexadditions:real_annihilation_generator" />

**Tier:** UXV · **Kind:** Power · **From:** GT-Not-Leisure

GT-Not-Leisure's wireless version of the [Artificial Star](../lines/dyson-sphere.md): same shape family, different machine. The Artificial Star burns one fuel rod at a time and outputs through dynamo hatches; this one burns everything in its hatches every 5 seconds and sends it all to the wireless network. Fuels: Antimatter, Antimatter Fuel Rods and Strange Annihilation Fuel Rods (the same EU each as in the Artificial Star) in input buses, and liquid antimatter in input hatches (1e12 EU per mB). Output x(1 + field generator tiers / 9), and up to x2 more while it never runs dry. Burnt rods can come back as Stellar Construction Frame Material: time x spacetime x stabilisation tier / 1000 chance.

## Building it

In the 3D view, left drag rotates, the scroll wheel zooms and right or middle drag pans; right-click a block to see what
that spot accepts. The buttons beside it zoom, reset the view, switch between shapes, show where hatches can go and
list every block you need; the sliders under it pick a tier or show one layer at a time. The
[Multiblock Configurator](../items/structure-upgrader.md) builds it for you.

## Running the Real Annihilation Generator

1. **Fuel:** every 5 s it burns every Antimatter, Antimatter Fuel Rod and Strange Annihilation Fuel Rod in its input
   buses (each rod gives what it gives in the Artificial Star) and all liquid antimatter in its hatches (1e12 EU per mB).
2. **Power goes straight to your wireless EU network**; no dynamo hatches.
3. **Field generators** (time, spacetime, stabilisation) multiply output: x(1 + tiers / 9). **Running without a break**
   raises output up to x2.
4. Burnt rods can come back as Stellar Construction Frame Material (time x spacetime x stabilisation tier / 1000), so
   keep an output bus.

## Reference

From the controller's tooltip:

* Machine Type: Real · Annihilation Generator
* You only need to let the proton and antiproton beams pass quietly from both ends
* Through the magnetic field into the containment sphere, easy and pleasant!
* Its simple appearance is due to the elegance of the theory.
* Every 5 s it burns every Antimatter, Antimatter Fuel Rod and Strange Annihilation Fuel Rod in its buses
* (the Artificial Star's EU for each) and all liquid Antimatter in its hatches (1e12 EU per mB)
* Burnt rods can come back as Stellar Construction Frame Material (time x spacetime x stabilisation tier / 1000)
* The actual energy production is affected by three levels of blocks
* (time, spacetime and stabilisation field generators): x(1 + tiers / 9)
* Maintaining continuous operation will also increase energy output (up to x2).
* Energy will be output directly to the wireless EU network.
* Ported from GT-Not-Leisure (GTNH addon)
* Add Mod: GT Not Leisure: Structural Replacement Plan

| | |
|---|---|
| Size (W x H x D) | 121x112x109 |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtapexadditions:radiant_naquadah_alloy_casing" /> | 17604 |
| **Extreme Density Space-Bending Casing** | 11539 |
| **Shielded Accelerator Casing** | 2839 |
| <ItemLink id="gtna:dyson_receiver_casing" /> | 1336 |
| **Compact Fusion Coil Mk-II Finaltype** | 1021 |
| <ItemLink id="gtapexadditions:spacetime_compression_field_generator_tier_0" /> | 977 |
| <ItemLink id="gtna:dyson_control_casing" /> | 628 |
| <ItemLink id="gtapexadditions:stabilisation_field_generator_tier_0" /> | 555 |
| **Quantum Glass** | 253 |
| <ItemLink id="gtna:dyson_control_toroid" /> | 213 |
| <ItemLink id="gtapexadditions:time_acceleration_field_generator_tier_0" /> | 152 |
| <ItemLink id="gtapexadditions:dimensionally_transcendent_casing" /> | 23 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:real_annihilation_generator" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="31B3429625E8CFC8">Real Annihilation Generator</QuestLink> (Tier 12 - UXV)
