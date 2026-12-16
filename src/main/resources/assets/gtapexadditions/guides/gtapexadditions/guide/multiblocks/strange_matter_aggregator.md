---
navigation:
  title: "Strange Matter Aggregator"
  parent: multiblocks/multiblocks-index.md
  position: 48
  icon: gtapexadditions:strange_matter_aggregator
categories:
- power
item_ids:
- gtapexadditions:strange_matter_aggregator
---

# Strange Matter Aggregator

<Multiblock id="gtapexadditions:strange_matter_aggregator" />

**Tier:** UIV · **Kind:** Power · **From:** Twist Space Technology

Breeds antimatter. 3-8 rings of Field Generators set its tier; feed hydrogen plasma, Nuclear Star constrainers and Stellar Alloy frames. With Antimatter items (from Critical Photons) in its buses it runs Twist Space Technology's own recipe instead and makes Antimatter Fuel Rods (see [The Dyson Sphere](../lines/dyson-sphere.md)).

## Building it

In the 3D view, left drag rotates, the scroll wheel zooms and right or middle drag pans; right-click a block to see what
that spot accepts. The buttons beside it zoom, reset the view, switch between shapes, show where hatches can go and
list every block you need; the sliders under it pick a tier or show one layer at a time. The
[Multiblock Configurator](../items/structure-upgrader.md) builds it for you.

## How the Strange Matter Aggregator works

It breeds **Semi-Stable Antimatter** and makes the fuel rods for the annihilation generators.

1. **Rings:** behind the main section go 3 to 8 rings, at least one of each kind, built from Field Generators
   (GTAA's own, or GT: Nexus's when it is installed): Spacetime Compression = **Oscillator**, Stabilisation =
   **Constraintor**, Time Acceleration = **Merger**. Generator tier 0-2 / 3-5 / 6-8 = ring tier 1 / 2 / 3. The 3D
   view's shapes show the ring counts. GTAA's generators are made in the Assembler (tiers 0-2 at UHV, 3-5 at UEV,
   6-8 at UIV).
2. **Power** comes from the wireless EU network (no energy hatch).
3. Each parallel takes (256 / sqrt(Oscillator rings)) mB of antimatter + hydrogen plasma and gives 1 L, plus 1 L more
   for every consecutive run (up to 24 / 144 / 384 runs by Merger tier). **Keep it running** for the bonus.
4. A **maintenance fluid** every run: SpaceTime, Universium or Magnetohydrodynamically Constrained Star Matter; better
   ones give more rods per Nuclear Star, need less plasma, and give byproducts. Without GT: Nexus only SpaceTime
   (GTAA's Molten SpaceTime, from the fusion reactor) is available.
5. It also eats Stellar Alloy Frames (1 per L), Tesseracts and Nuclear Stars; an Exquisite Strange Crystal doubles the byproducts.

## Reference

From the controller's tooltip:

* Machine Type: Antimatter Breeder
* Matter is just energy that forgot how to move.
* Breeds Semi-Stable Antimatter for the Shielded Lagrangian Annihilation Matrix
* Each parallel: (256 / sqrt(Oscillator rings)) mB of antimatter + hydrogen plasma in,
* 1 L + 1 L per consecutive run out (up to 24 / 144 / 384 runs by Merger tier)
* Uses a maintenance fluid every run: SpaceTime, Universium or Magnetohydrodynamically
* Constrained Star Matter (better ones: more rods per Nuclear Star, less plasma, byproducts)
* Also eats Stellar Alloy Frames (1 per L), Tesseracts and Nuclear Stars;
* an Exquisite Strange Crystal doubles the byproducts
* 3-8 rings behind the main section, at least one of each kind, ring blocks = the
* Field Generators (Spacetime Compression = Oscillator, Stabilisation =
* Constraintor, Time Acceleration = Merger; generator tier 0-2/3-5/6-8 = ring tier 1/2/3)
* No energy hatch: the run's power comes from the wireless network
* Adapted: Twist's machine makes fuel rods for its Dyson Sphere line

| | |
|---|---|
| Size (W x H x D) | 35x35x56 up to 35x35x136 |
| Shapes | 3 (sizes or variants: the shape button in the 3D view switches) |
| Runs | Strange Matter Aggregator |

**Blocks (smallest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtna:reinforced_temporal_structure_casing" /> | 1992 |
| <ItemLink id="gtna:reinforced_spatial_structure_casing" /> | 1702 |
| **Quantum Glass** | 1632 |
| <ItemLink id="gtapexadditions:infinite_spacetime_energy_boundary_casing" /> | 1427 |
| **Spacetime Altering Casing** | 164 |
| <ItemLink id="gtapexadditions:spacetime_compression_field_generator_tier_0" /> | 144 |
| **Teleportation Casing** | 111 |
| **Ultimate Containment Field Generator** | 80 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_bus" /> x2, <ItemLink id="gtceu:ulv_input_hatch" /> x2, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_output_hatch" /> x1

**Blocks (largest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtna:reinforced_temporal_structure_casing" /> | 5192 |
| **Quantum Glass** | 4192 |
| <ItemLink id="gtna:reinforced_spatial_structure_casing" /> | 3862 |
| <ItemLink id="gtapexadditions:infinite_spacetime_energy_boundary_casing" /> | 3287 |
| **Spacetime Altering Casing** | 424 |
| <ItemLink id="gtapexadditions:spacetime_compression_field_generator_tier_0" /> | 384 |
| **Teleportation Casing** | 291 |
| **Ultimate Containment Field Generator** | 160 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_bus" /> x2, <ItemLink id="gtceu:ulv_input_hatch" /> x2, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_output_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:strange_matter_aggregator" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="3903A2D3D24853BF">Strange Matter Aggregator</QuestLink> (Tier 11 - UIV)
