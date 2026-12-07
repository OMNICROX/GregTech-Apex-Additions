---
navigation:
  title: "Lightning Spire"
  parent: multiblocks/multiblocks-index.md
  position: 24
  icon: gtapexadditions:lightning_spire
categories:
- power
item_ids:
- gtapexadditions:lightning_spire
---

# Lightning Spire

<Multiblock id="gtapexadditions:lightning_spire" />

**Tier:** LuV · **Kind:** Power · **From:** Apex

Holds up to 512 Spire Lightning Rods (feed them through an input bus). Every 12.8 s each rod adds 28,000,000 EU to its buffer, which drains through dynamo hatches.

## Building it

In the 3D view, left drag rotates, the scroll wheel zooms and right or middle drag pans; right-click a block to see what
that spot accepts. The buttons beside it zoom, reset the view, switch between shapes, show where hatches can go and
list every block you need; the sliders under it pick a tier or show one layer at a time. The
[Multiblock Configurator](../items/structure-upgrader.md) builds it for you.

## Running the Lightning Spire

1. Feed **Spire Lightning Rods** through its input bus; it holds up to **512**. Breaking the controller drops them.
2. Every 12.8 s every rod strikes: **28,000,000 EU per rod** into the buffer (the buffer holds 280,000,000 EU per rod).
   Weather does not matter.
3. Each strike costs **128 L coolant** (Cryotheum, or Liquid Helium) and **72 L Molten Iron** per rod, in its input
   hatches. No coolant or iron, no strike.
4. The buffer empties into **Dynamo or Laser Source hatches**: size them for 28M EU per rod every 12.8 s
   (about 109,000 EU/t per rod on average).
5. Screwdriver toggles the lightning visuals.

## Reference

From the controller's tooltip:

* Machine Type: Lightning Generator
* "Thunder is God's cannon. But now we will control the thunder."
* Holds up to 512 Spire Lightning Rods (feed them through an input bus)
* Every 12.8 s: 28,000,000 EU per rod into its buffer (280,000,000 EU per rod)
* Each strike costs 128 L coolant (Cryotheum, else Liquid Helium) + 72 L Molten Iron per rod
* The buffer empties into Dynamo / Laser hatches. Weather doesn't matter
* Breaking the controller drops its rods. Screwdriver: lightning visuals on/off
* After Twist Space Technology (GTNH addon)

| | |
|---|---|
| Size (W x H x D) | 11x23x11 |

**Blocks**

| Block | Count |
|---|---|
| **Tesla Toroid Casing** | 177 |
| **Tesla Base Casing** | 144 |
| **Tesla Secondary Windings** | 17 |
| **IV Superconductor Primary Tesla Windings** | 16 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_output_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:lightning_spire" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="3287894507A3671F">Lightning Spire</QuestLink> (Tier 6 - LuV)
