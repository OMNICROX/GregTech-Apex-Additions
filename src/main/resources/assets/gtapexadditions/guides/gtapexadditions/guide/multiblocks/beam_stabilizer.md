---
navigation:
  title: "Beam Stabilizer"
  parent: multiblocks/multiblocks-index.md
  position: 58
  icon: gtapexadditions:beam_stabilizer
categories:
- beamline
item_ids:
- gtapexadditions:beam_stabilizer
---

# Beam Stabilizer

<Multiblock id="gtapexadditions:beam_stabilizer" />

**Tier:** UEV · **Kind:** Beamline · **From:** GTNH

Stores the particles of one beam (up to 100,000) and lets them out at a steady amount you set in the controller. No power.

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

### Using the Beam Stabilizer

It needs no power. It stores up to 100,000 particles of one beam and lets them out at the steady amount you set in the
controller (shift: steps ten times as big). It only takes another kind once it is empty. Use it in front of machines
that need an even supply (the Target Chamber, the Collider).

## Reference

From the controller's tooltip:

* Beam Buffer
* Stores the particles of one beam (up to 100,000) and lets them out at a steady amount
* Set the amount in the controller; hold shift for steps ten times as big
* One particle at one energy at a time: another beam is only taken once the store is empty
* Needs no power
* 7 x 7 x 11. Ported from GT New Horizons

| | |
|---|---|
| Size (W x H x D) | 7x7x11 |

**Blocks**

| Block | Count |
|---|---|
| **Shielded Accelerator Casing** | 95 |
| <ItemLink id="gtceu:assembly_line_grating" /> | 15 |
| <ItemLink id="gtceu:tempered_glass" /> | 9 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): **Beam Input Hatch** x1, **Beam Output Hatch** x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:beam_stabilizer" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="288CF39F2EAA2805">Beam Stabilizer</QuestLink> (Particle Beams)
