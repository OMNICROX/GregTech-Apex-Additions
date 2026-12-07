---
navigation:
  title: "Fuel Refining Complex"
  parent: multiblocks/multiblocks-index.md
  position: 43
  icon: gtapexadditions:fuel_refining_complex
categories:
- power
item_ids:
- gtapexadditions:fuel_refining_complex
---

# Fuel Refining Complex

<Multiblock id="gtapexadditions:fuel_refining_complex" />

**Tier:** UHV · **Kind:** Power · **From:** GoodGenerator (GTNH)

Refines light and heavy naquadah fuel and atomic separation catalyst straight into naquadah fuel MkI-MkVI.

## Building it

In the 3D view, left drag rotates, the scroll wheel zooms and right or middle drag pans; right-click a block to see what
that spot accepts. The buttons beside it zoom, reset the view, switch between shapes, show where hatches can go and
list every block you need; the sliders under it pick a tier or show one layer at a time. The
[Multiblock Configurator](../items/structure-upgrader.md) builds it for you.

## Running the Fuel Refining Complex

1. It refines Light + Heavy Naquadah Fuel and Atomic Separation Catalyst **straight into Naquadah Fuel MkI-MkVI**.
2. **Field Restriction Coils** set the fuel tier and give 4 parallels per tier (all the same tier).
3. **Heat** = coil temperature + 100 K per voltage tier above MV; every 900 K above a recipe's heat is one perfect overclock.

## Reference

From the controller's tooltip:

* Machine Type: Fuel Refinery
* Refines Light + Heavy Naquadah Fuel and Atomic Separation Catalyst
* straight into Naquadah Fuel MkI-MkVI
* Heat = coil temperature + 100 K per voltage tier above MV
* Every 900 K above a recipe's heat: one perfect overclock
* Field Restriction Coils set the fuel tier; 4 parallels per coil tier
* After GT Not Leisure (GTNH addon)

| | |
|---|---|
| Size (W x H x D) | 5x5x5 |
| Runs | Fuel Refining Complex (7 recipes) |

**Blocks**

| Block | Count |
|---|---|
| **Naquadah Fuel Refinery Casing** | 69 |
| **Field Restriction Glass** | 24 |
| <ItemLink id="gtceu:cupronickel_coil_block" /> | 24 |
| **Field Restriction Coil T1** | 3 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:ulv_output_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:fuel_refining_complex" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="273F992B1A559858">Fuel Refining Complex</QuestLink> (Tier 9 - UHV)
