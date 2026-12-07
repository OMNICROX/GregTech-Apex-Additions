---
navigation:
  title: "Target Chamber"
  parent: multiblocks/multiblocks-index.md
  position: 55
  icon: gtapexadditions:target_chamber
categories:
- beamline
item_ids:
- gtapexadditions:target_chamber
---

# Target Chamber

<Multiblock id="gtapexadditions:target_chamber" />

**Tier:** ZPM · **Kind:** Beamline · **From:** GTNH (gtnhlanth)

Shines a beam through a mask onto wafers or chips: one mask engraves a whole stack. The beam must be the right particle, inside an energy window, with enough focus.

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

### Running the Target Chamber

1. **Masks** go in the bus above the Focus Holder (front), **targets** (wafers) in the bus above the Target Holder (back).
2. The beam must be the right **particle**, have an energy **inside the recipe's window**, and enough focus (JEI shows all
   three). While it doesn't fit, work stops and keeps its progress.
3. Time = particles needed / beam amount x 5 s; no overclocking. One mask is used per batch.
4. Outputs come by the stack: an ME Output Bus helps.

## Reference

From the controller's tooltip:

* Collision Chamber
* Shines a beam through a mask onto a target: chips by the stack
* A recipe needs the right particle, an energy inside its window and enough focus
* Time = particles needed / beam amount x 5 seconds; no overclocking
* Work stops, and keeps its progress, while the beam does not fit
* Masks: the bus above the Focus Holder (front). Targets: the bus above the Target Holder (back)
* One mask is used up per batch. Outputs are large: an ME output bus helps
* Glass: LuV or better
* 5 x 5 x 6. Ported from GT New Horizons (gtnhlanth)

| | |
|---|---|
| Size (W x H x D) | 5x5x6 |
| Runs | Target Chamber (51 recipes) |

**Blocks**

| Block | Count |
|---|---|
| **Shielded Accelerator Glass** | 34 |
| <ItemLink id="gtceu:assembly_line_grating" /> | 30 |
| **Shielded Accelerator Casing** | 28 |
| <ItemLink id="gtceu:fusion_glass" /> | 16 |
| **Focus Manipulator** | 4 |
| **Target Receptacle** | 4 |
| **Focus Holder** | 1 |
| **Target Holder** | 1 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_bus" /> x2, **Beam Input Hatch** x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:target_chamber" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="06DDC2FD7324D99F">Target Chamber</QuestLink> (Particle Beams)
