---
navigation:
  title: "Beam Mirror"
  parent: multiblocks/multiblocks-index.md
  position: 56
  icon: gtapexadditions:beam_mirror
categories:
- beamline
item_ids:
- gtapexadditions:beam_mirror
---

# Beam Mirror

<Multiblock id="gtapexadditions:beam_mirror" />

**Tier:** UEV · **Kind:** Beamline · **From:** GTNH

Passes a beam on unchanged in a new direction, with no power. The small shape turns it upward, the tall shape sends it back four blocks higher. Use the shape button to see both.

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

### Using the Beam Mirror

It needs no power. The **small shape** turns the beam upward; the **tall shape** sends it back the way it came, four
blocks higher. It turns its two beam hatches the right way itself; just line the pipes up.

## Reference

From the controller's tooltip:

* Beam Redirector
* Passes a beam on unchanged in a new direction. Needs no power
* Small shape (3 x 5 x 5): turns the beam upward
* Tall shape (3 x 6 x 5): sends it back the way it came, four blocks higher
* It turns its two beam hatches the right way round itself
* Ported from GT New Horizons

| | |
|---|---|
| Size (W x H x D) | 3x5x5 up to 3x6x5 |
| Shapes | 2 (sizes or variants: the shape button in the 3D view switches) |

**Blocks (smallest shape)**

| Block | Count |
|---|---|
| **Shielded Accelerator Casing** | 31 |
| <ItemLink id="gtceu:assembly_line_grating" /> | 9 |
| <ItemLink id="gtceu:tempered_glass" /> | 5 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): **Beam Input Hatch** x1, **Beam Output Hatch** x1

**Blocks (largest shape)**

| Block | Count |
|---|---|
| **Shielded Accelerator Casing** | 52 |
| <ItemLink id="gtceu:assembly_line_grating" /> | 9 |
| <ItemLink id="gtceu:tempered_glass" /> | 8 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): **Beam Input Hatch** x1, **Beam Output Hatch** x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:beam_mirror" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="2B59DD23C9D7F693">Beam Mirror</QuestLink> (Particle Beams)
