---
navigation:
  title: "Extreme Entity Crusher"
  parent: multiblocks/multiblocks-index.md
  position: 12
  icon: gtapexadditions:extreme_entity_crusher
categories:
- farming
item_ids:
- gtapexadditions:extreme_entity_crusher
---

# Extreme Entity Crusher

<Multiblock id="gtapexadditions:extreme_entity_crusher" />

**Tier:** MV · **Kind:** Farming · **From:** KubaTech (GTNH)

A mob farm. Put a spawn egg or a Hostile Neural Networks data model in an input bus (not used up) and a sword (for looting) if you like: every cycle rolls the mob's loot many times in parallel. Power scales with the mob's health. Bosses work only from their own data model (not a spawn egg), up to 16 at once, and are never infernal. A data model's tier adds bonus loot rolls. Hostile mobs can roll as infernal (sigils raise the odds).

## Building it

In the 3D view, left drag rotates, the scroll wheel zooms and right or middle drag pans; right-click a block to see what
that spot accepts. The buttons beside it zoom, reset the view, switch between shapes, show where hatches can go and
list every block you need; the sliders under it pick a tier or show one layer at a time. The
[Multiblock Configurator](../items/structure-upgrader.md) builds it for you.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it** with Energy Hatches (its tooltip and JEI show what it needs).
3. **Glass sets the energy tier.** Its glass caps the energy hatch tier; see [Glass tiers](../gregtech/glass-tiers.md).
4. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Machine Type: Mob Farm
* Put a Spawn Egg or Hostile Neural Networks Data Model in an input bus (not used up)
* Data model tier adds bonus loot rolls: Basic 5% .. Self Aware 99.5%
* A sword in an input bus adds its Looting level (max 4)
* Rolls the mob's loot every 5 seconds
* Uses 4 EU/t per point of mob health (at least LV) per mob
* Extra power runs more mobs at once, up to 256
* Hostile mobs can be infernal (1 in 20, like in the world) and drop infernal loot
* Sigils make every mob infernal: Rare normal odds, Ultra / Infernal better rank odds
* Bosses only from their own Data Model (not a spawn egg), up to 16 at once
* Idea from GT New Horizons (KubaTech)

| | |
|---|---|
| Size (W x H x D) | 5x7x5 |
| Runs | Extreme Entity Crusher |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtapexadditions:borosilicate_glass" /> | 60 |
| <ItemLink id="gtceu:solid_machine_casing" /> | 45 |
| <ItemLink id="gtceu:steel_frame" /> | 20 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:extreme_entity_crusher" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="019484B8547C1E4A">Extreme Entity Crusher</QuestLink> (Kill All the Things)
