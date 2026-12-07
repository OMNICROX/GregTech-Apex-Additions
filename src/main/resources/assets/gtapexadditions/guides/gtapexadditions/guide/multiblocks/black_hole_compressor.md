---
navigation:
  title: "Pseudostable Black Hole Containment Field"
  parent: multiblocks/multiblocks-index.md
  position: 38
  icon: gtapexadditions:black_hole_compressor
categories:
- processing
item_ids:
- gtapexadditions:black_hole_compressor
---

# Pseudostable Black Hole Containment Field

<Multiblock id="gtapexadditions:black_hole_compressor" />

**Tier:** UHV · **Kind:** Processing · **From:** GTNH

A compressor and neutronium compressor powered by a black hole. Insert a Black Hole Seed to open it at 100 stability; stability drops over time; a Black Hole Collapser closes it.

## Building it

In the 3D view, left drag rotates, the scroll wheel zooms and right or middle drag pans; right-click a block to see what
that spot accepts. The buttons beside it zoom, reset the view, switch between shapes, show where hatches can go and
list every block you need; the sliders under it pick a tier or show one layer at a time. The
[Multiblock Configurator](../items/structure-upgrader.md) builds it for you.

## Running the Black Hole Compressor

1. As a plain **Compressor** it works like any mega compressor (8 parallels per voltage tier, 500% speed).
2. **Open a black hole:** put a **Black Hole Seed** in. Stability starts at 100 and falls 1 per second; at 0 it voids
   outputs and closes a minute later.
3. **Feed Spacetime** to stop the decay: 1 L/s, doubling every 30 s you hold it.
4. Low stability is a bonus: parallels x2 below 50, x4 below 20 (and the compressor uncapped below 20).
5. **Neutronium Compressor mode** (Avaritia singularities) needs an open black hole. A **Black Hole Collapser** closes it
   on purpose; open a new one to reset.

## Reference

From the controller's tooltip:

* Machine Type: Compressor, Neutronium Compressor
* Uses the immense power of the event horizon to compress things
* Insert a Black Hole Seed to open a black hole at 100 stability
* Stability decays 1/s; at 0 it voids outputs and closes after a minute
* Feed Spacetime to halt decay: 1 L/s, doubling every 30 s it is held
* A Black Hole Collapser closes it (open a new one to reset)
* Neutronium Compressor mode (Avaritia singularities) needs an open black hole
* 8 parallels per voltage tier, 500% speed, 70% EU
* Parallels x2 / x4 below 50 / 20 stability (compressor uncapped below 20)
* Ported from GT New Horizons

| | |
|---|---|
| Size (W x H x D) | 35x33x35 |
| Runs | Compressor (775 recipes), Neutronium Compressor (1 recipes) |

**Blocks**

| Block | Count |
|---|---|
| **Background Radiation Absorbent Casing** | 3670 |
| **Extreme Density Space-Bending Casing** | 983 |
| <ItemLink id="gtceu:naquadah_alloy_frame" /> | 144 |
| **Hawking Radiation Realignment Focus** | 64 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_hatch" /> x2, <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:black_hole_compressor" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="0585EEE56FD42B0E">Black Hole Collapser</QuestLink> (Tier 8 - UV)
* <QuestLink id="12F97A3E49D8DB06">Black Hole Compressor</QuestLink> (Tier 9 - UHV)
* <QuestLink id="200F028C50BC4306">Black Hole Seed</QuestLink> (Tier 9 - UHV)
