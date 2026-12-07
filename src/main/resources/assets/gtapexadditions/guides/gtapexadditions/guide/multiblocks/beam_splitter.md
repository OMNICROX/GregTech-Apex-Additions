---
navigation:
  title: "Beam Splitter"
  parent: multiblocks/multiblocks-index.md
  position: 57
  icon: gtapexadditions:beam_splitter
categories:
- beamline
item_ids:
- gtapexadditions:beam_splitter
---

# Beam Splitter

<Multiblock id="gtapexadditions:beam_splitter" />

**Tier:** UHV · **Kind:** Beamline · **From:** GTNH

Shares one beam between its four Filtered Beam Output Hatches; each hatch that passes the particle gets an equal part of the amount. No power.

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

### Using the Beam Splitter

It needs no power. One beam in, four **Filtered Beam Output Hatches** out: every hatch whose filter passes the beam's
particle gets an equal share of the amount; energy and focus stay the same.

## Reference

From the controller's tooltip:

* Beam Divider
* Shares one beam between its four Filtered Beam Output Hatches
* Every hatch that passes the beam's particle gets an equal part of the amount
* Energy and focus stay as they are. Needs no power
* 9 x 3 x 9. Ported from GT New Horizons

| | |
|---|---|
| Size (W x H x D) | 9x3x9 |

**Blocks**

| Block | Count |
|---|---|
| **Shielded Accelerator Casing** | 42 |
| <ItemLink id="gtceu:assembly_line_grating" /> | 27 |
| <ItemLink id="gtceu:tempered_glass" /> | 9 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): **Filtered Beam Output Hatch** x4, **Beam Input Hatch** x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:beam_splitter" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="72F3F5208A55248C">Beam Splitter</QuestLink> (Particle Beams)
