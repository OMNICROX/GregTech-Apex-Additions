---
navigation:
  title: "Synchrotron"
  parent: multiblocks/multiblocks-index.md
  position: 54
  icon: gtapexadditions:synchrotron
categories:
- beamline
item_ids:
- gtapexadditions:synchrotron
---

# Synchrotron

<Multiblock id="gtapexadditions:synchrotron" />

**Tier:** ZPM · **Kind:** Beamline · **From:** GTNH (gtnhlanth)

Bends a charged beam round a ring and sends on the light it gives off: the output is always photons, for the Target Chamber. Four energy hatches of one kind; antenna casings set its tier.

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

### Running the Synchrotron

1. A charged beam goes in; **photons** always come out (it sends on the light the beam gives off).
2. Photon energy rises steeply with the input energy and the **antenna casing** tier (all antennas the same tier);
   the photon amount rises with the square root of power.
3. Input focus must be **25 or better**. Coolant: 32,000 L a second, colder than 200 K (the gas comes back).
4. Exactly **four energy hatches** of one voltage and amperage (or four laser hatches). Glass LuV or better.

## Reference

From the controller's tooltip:

* Particle Accelerator
* Bends a beam of charged particles round a ring and sends on the light it gives off:
* the output is always photons
* Photon energy rises steeply with the input beam's energy and the antenna tier
* The amount of photons rises with the square root of the power
* Input focus must be 25 or better; colder coolant keeps more of it
* Coolant: 32,000 L each second, colder than 200 K
* (liquid oxygen, liquid nitrogen or liquid helium; the gas comes back)
* Exactly four energy hatches of one voltage and amperage (or four laser hatches)
* All antenna casings must be the same tier. Glass: LuV or better
* 36 x 7 x 34. Ported from GT New Horizons (gtnhlanth)

| | |
|---|---|
| Size (W x H x D) | 36x7x34 |

**Blocks**

| Block | Count |
|---|---|
| **Shielded Accelerator Casing** | 1691 |
| <ItemLink id="gtceu:superconducting_coil" /> | 90 |
| **Niobium Cavity Casing** | 64 |
| **Coolant Delivery Casing** | 28 |
| <ItemLink id="gtceu:fusion_glass" /> | 16 |
| **Antenna Casing T1** | 4 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_energy_input_hatch" /> x4, <ItemLink id="gtceu:ulv_output_hatch" /> x2, <ItemLink id="gtceu:ulv_input_hatch" /> x2, **Beam Output Hatch** x1, **Beam Input Hatch** x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:synchrotron" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="3560064FE79F350C">Synchrotron</QuestLink> (Particle Beams)
