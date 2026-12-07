---
navigation:
  title: "Mystical Cultivation Array"
  parent: multiblocks/multiblocks-index.md
  position: 11
  icon: gtapexadditions:mystical_cultivation_array
categories:
- farming
item_ids:
- gtapexadditions:mystical_cultivation_array
---

# Mystical Cultivation Array

<Multiblock id="gtapexadditions:mystical_cultivation_array" />

**Tier:** LV · **Kind:** Farming · **From:** Apex

A crop farm for Mystical Agriculture and the GregTech crops. Seeds go in its Seed Hatches (up to 2) and are never used up; each seed is one crop. Its output bus spot also takes an ME Output Bus.

## Building it

In the 3D view, left drag rotates, the scroll wheel zooms and right or middle drag pans; right-click a block to see what
that spot accepts. The buttons beside it zoom, reset the view, switch between shapes, show where hatches can go and
list every block you need; the sliders under it pick a tier or show one layer at a time. The
[Multiblock Configurator](../items/structure-upgrader.md) builds it for you.

## Running the Mystical Cultivation Array

1. **Seeds** go in its **Seed Hatches** (up to 2): each seed is one crop and is never used up. Mystical Agriculture seeds
   and normal crops both work.
2. **Soil:** dirt or farmland gives 4x a crop's drops; Mystical Agriculture farmland more (Inferium 5x, Prudentium 6x,
   Tertium 7x, Imperium 8x, Supremium 10x, Insanium 12x), all soil the same kind.
3. **Glass caps the voltage:** Glass HV, Tempered IV, Laminated LuV, Fusion Glass any.
4. It harvests every 5 s at LV, twice as fast each tier (0.25 s at LuV), with room for 64 crops at LV doubling each tier.
5. Water: 1 L per 4 crops a second. The output spot also takes an ME Output Bus.

## Reference

From the controller's tooltip:

* Machine Type: Crop Farm
* Put seeds in its Seed Hatches (up to 2): each seed is one crop and is never used up
* Output bus spot also takes an ME Output Bus
* Works with Mystical Agriculture seeds and any normal crop
* Every harvest gives 4x a normal crop's drops on dirt or farmland
* Mystical Agriculture farmland raises it: Inferium 5x, Prudentium 6x, Tertium 7x,
* Imperium 8x, Supremium 10x, Insanium 12x (all soil the same kind)
* Glass limits the voltage: Glass HV, Tempered IV, Laminated LuV, Fusion Glass any
* Harvests every 5 s at LV, twice as fast each tier, down to 0.25 s at LuV
* Room for 64 crops at LV, doubling each tier (max 8192)
* Uses 1 L of water per 4 crops each second
* Based on the GT New Horizons Extreme Industrial Greenhouse

| | |
|---|---|
| Size (W x H x D) | 7x7x9 |
| Runs | Mystical Cultivation Array (247 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="minecraft:glass" /> | 102 |
| <ItemLink id="gtceu:solid_machine_casing" /> | 86 |
| <ItemLink id="gtceu:steel_frame" /> | 33 |
| <ItemLink id="minecraft:farmland" /> | 21 |
| <ItemLink id="minecraft:redstone_lamp" /> | 3 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, **IV Seed Hatch** x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:mystical_cultivation_array" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="1388D269070E7307">Mystical Cultivation Array</QuestLink> (The Green Revolution)
* <QuestLink id="68DF90F37FAAC2F1">Mystical Cultivation Array</QuestLink> (Tier 1 - LV)
