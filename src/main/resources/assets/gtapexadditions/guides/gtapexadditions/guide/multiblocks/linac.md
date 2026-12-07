---
navigation:
  title: "Linear Accelerator"
  parent: multiblocks/multiblocks-index.md
  position: 53
  icon: gtapexadditions:linac
categories:
- beamline
item_ids:
- gtapexadditions:linac
---

# Linear Accelerator

<Multiblock id="gtapexadditions:linac" />

**Tier:** ZPM · **Kind:** Beamline · **From:** GTNH (gtnhlanth)

Raises the energy of a beam of charged particles. 19 to 83 blocks long; longer and better powered means more energy, longer and warmer means less focus. Needs coolant below 200 K.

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

### Running the Linac

1. Beam in at one end, out at the other; it raises the energy once a second.
2. **Length** (19 to 83 blocks, always odd) and power raise the energy (with the cube root of power); input energy
   above 7,500 keV adds nothing more. Longer lines lose **focus**.
3. **Coolant:** 1,000 L per block of length every second, colder than 200 K (liquid oxygen, nitrogen or helium; the gas
   comes back to recycle). Colder coolant keeps more focus.
4. One energy hatch gives 1 A of its voltage; two hatches give all they can take.

## Reference

From the controller's tooltip:

* Particle Accelerator
* Raises the energy of a beam of charged particles, once a second
* Energy grows with the machine's length and the cube root of its power;
* input energy above 7,500 keV adds nothing more
* Focus falls with length and with warmer coolant
* Coolant: 1,000 L per block of length each second, colder than 200 K
* (liquid oxygen, liquid nitrogen or liquid helium; the gas comes back)
* One energy hatch: 1 A of its voltage. Two: all they can take
* Length 19 to 83 blocks, always odd
* Ported from GT New Horizons (gtnhlanth)

| | |
|---|---|
| Size (W x H x D) | 7x7x19 |

**Blocks**

| Block | Count |
|---|---|
| **Shielded Accelerator Casing** | 326 |
| **Electrode Casing** | 156 |
| **Coolant Delivery Casing** | 148 |
| **Shielded Accelerator Glass** | 127 |
| <ItemLink id="gtceu:superconducting_coil" /> | 56 |
| <ItemLink id="gtceu:fusion_glass" /> | 48 |
| <ItemLink id="gtceu:assembly_line_grating" /> | 47 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_hatch" /> x2, **Beam Input Hatch** x1, **Beam Output Hatch** x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:linac" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="63FA89A5CA367259">Linear Accelerator</QuestLink> (Particle Beams)
