---
navigation:
  title: "Beam Crafter"
  parent: multiblocks/multiblocks-index.md
  position: 59
  icon: gtapexadditions:beam_crafter
categories:
- beamline
item_ids:
- gtapexadditions:beam_crafter
---

# Beam Crafter

<Multiblock id="gtapexadditions:beam_crafter" />

**Tier:** UHV · **Kind:** Beamline · **From:** GTNH

Collects particles from two beams into buffers and spends them on recipes: the collider's module casings, quark catalysts, containment units. Up to 1,024 at once.

## Building it

In the 3D view, left drag rotates, the scroll wheel zooms and right or middle drag pans; right-click a block to see what
that spot accepts. The buttons beside it zoom, reset the view, switch between shapes, show where hatches can go and
list every block you need; the sliders under it pick a tier or show one layer at a time. The
[Multiblock Configurator](../items/structure-upgrader.md) builds it for you.

## Where this fits in the beamline

A **beam** is one particle type with an **amount**, an **energy** (keV) and a **focus**. It travels through beam
hatches and **Beamline Pipes** (straight lines; mirrors turn it). The usual line:

**[Source Chamber](source_chamber.md)** (makes the beam from a material) -> **[Linac](linac.md)** (raises energy) ->
optional **[Synchrotron](synchrotron.md)** (turns it into photons) -> **[Target Chamber](target_chamber.md)** (chips) or
**[Beam Crafter](beam_crafter.md)** / **[Large Hadron Collider](large_hadron_collider.md)**.
Helpers: **[Beam Mirror](beam_mirror.md)** (turn), **[Beam Splitter](beam_splitter.md)** (share),
**[Beam Stabilizer](beam_stabilizer.md)** (buffer). Particle details: [Particle beams](../lines/beamline.md).

### Running the Beam Crafter

1. Two beam input hatches: every particle that arrives is banked in a buffer for its kind (up to 2 billion each); energy
   and focus don't matter here.
2. A recipe needs set amounts of two particles plus items / fluids; it starts on the items alone and waits for the
   beams (still drawing power), then goes as fast as the buffers allow, up to 1,024 at once. No overclocking.

## Reference

From the controller's tooltip:

* Particle Assembler
* Every particle that reaches its two beam hatches goes into a buffer for its kind
* (up to 2,000,000,000 each); energy and focus do not matter
* A recipe needs set amounts of two particles and moves on as fast as the buffers feed it
* It starts on items and fluids alone and waits for the beam, still drawing power
* Up to 1,024 at once. No overclocking
* 17 x 5 x 11. Any tiered glass. Ported from GT New Horizons

| | |
|---|---|
| Size (W x H x D) | 17x5x11 |
| Runs | Beam Crafter (22 recipes) |

**Blocks**

| Block | Count |
|---|---|
| **Shielded Accelerator Casing** | 226 |
| <ItemLink id="gtceu:tempered_glass" /> | 26 |
| <ItemLink id="gtceu:assembly_line_grating" /> | 16 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): **Beam Input Hatch** x2, <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:beam_crafter" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="43CE65D72A7B218D">Beam Crafter</QuestLink> (Particle Beams)
