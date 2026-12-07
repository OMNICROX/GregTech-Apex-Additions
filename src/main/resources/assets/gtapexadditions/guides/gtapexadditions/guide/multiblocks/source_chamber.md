---
navigation:
  title: "Source Chamber"
  parent: multiblocks/multiblocks-index.md
  position: 52
  icon: gtapexadditions:source_chamber
categories:
- beamline
item_ids:
- gtapexadditions:source_chamber
---

# Source Chamber

<Multiblock id="gtapexadditions:source_chamber" />

**Tier:** ZPM · **Kind:** Beamline · **From:** GTNH (gtnhlanth)

Turns a material into a particle beam, one packet a second. More voltage gives a harder beam, not a faster one. See [Particle Beams](../lines/beamline.md).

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

### Running the Source Chamber

1. Power it and put the source material in its input bus (JEI's Source Chamber page: which material gives which particle).
2. It makes one packet a second; the beam leaves through the **Beam Output Hatch in the middle of the back**.
3. More voltage does **not** make it faster: it raises the beam's **energy**, up to what the material and particle allow.

## Reference

From the controller's tooltip:

* Particle Source
* Turns a material into a particle beam, one packet a second
* The beam leaves through the Beam Output Hatch in the middle of the back
* More voltage does not speed it up: it raises the beam's energy,
* up to the limit of the material and of the particle
* Ported from GT New Horizons (gtnhlanth)

| | |
|---|---|
| Size (W x H x D) | 5x5x6 |
| Runs | Source Chamber (6 recipes) |

**Blocks**

| Block | Count |
|---|---|
| **Shielded Accelerator Casing** | 57 |
| **Shielded Accelerator Glass** | 52 |
| **Electrode Casing** | 16 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, **Beam Output Hatch** x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:source_chamber" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="3224DD75A763BD55">Source Chamber</QuestLink> (Particle Beams)
