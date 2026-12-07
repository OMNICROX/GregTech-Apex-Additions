---
navigation:
  title: "Large Naquadah Reactor"
  parent: multiblocks/multiblocks-index.md
  position: 18
  icon: gtapexadditions:large_naquadah_reactor
categories:
- power
item_ids:
- gtapexadditions:large_naquadah_reactor
---

# Large Naquadah Reactor

<Multiblock id="gtapexadditions:large_naquadah_reactor" />

**Tier:** IV · **Kind:** Power · **From:** GoodGenerator (GTNH)

Generates power from liquid nuclear fuel or liquid naquadah fuel. It needs liquid air every second or it voids the fuel; boosting fluids raise its output.

## Building it

In the 3D view, left drag rotates, the scroll wheel zooms and right or middle drag pans; right-click a block to see what
that spot accepts. The buttons beside it zoom, reset the view, switch between shapes, show where hatches can go and
list every block you need; the sliders under it pick a tier or show one layer at a time. The
[Multiblock Configurator](../items/structure-upgrader.md) builds it for you.

## Running the Large Naquadah Reactor

1. **Fuel:** Liquid Nuclear Fuel or Liquid Naquadah Fuel (MkI-MkVI) in an input hatch.
2. **Liquid Air, 2,400 L/s, always.** Without it the reactor **voids the fuel** and makes nothing.
3. **Coolant (optional, efficiency):** Liquid Nitrogen 1,000 L/s 150%, Liquid Helium 1,000 L/s 275%, Tachyon Rich
   Temporal Fluid 20 L/s 500%.
4. **Booster (optional, more power and more fuel):** Molten Caesium x2, Molten Uranium-235 x3 (180 L/s), Molten
   Naquadah x4, Molten Atomic Separation Catalyst x16, Spatially Enlarged Fluid x64 (20 L/s).
5. Exactly **one Dynamo or Laser Source hatch**, big enough for what you boost it to.

## Reference

From the controller's tooltip:

* Machine Type: Naquadah Reactor
* Generates power from Liquid Nuclear Fuel or Liquid Naquadah Fuel
* Requires 2400 L/s Liquid Air to run, otherwise it voids the fuel
* Optionally supply a Coolant to increase Efficiency:
* 20 L/s of Tachyon Rich Temporal Fluid : 500%
* 1000 L/s of Liquid Helium : 275%
* 1000 L/s of Liquid Nitrogen : 150%
* Optionally supply a Booster to increase Output Power and Fuel Usage:
* 180 L/s of Molten Caesium : 2x
* 180 L/s of Molten Uranium-235 : 3x
* 20 L/s of Molten Naquadah : 4x
* 20 L/s of Molten Atomic Separation Catalyst : 16x
* 20 L/s of Spatially Enlarged Fluid : 64x
* Needs one Dynamo Hatch or Laser Source Hatch

| | |
|---|---|
| Size (W x H x D) | 7x11x7 |
| Runs | Large Naquadah Reactor (9 recipes) |

**Blocks**

| Block | Count |
|---|---|
| **Naquadah Reactor Casing** | 130 |
| **Field Restriction Casing** | 81 |
| **Radiation Proof Steel Frame Box** | 32 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_hatch" /> x13, <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_output_hatch" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:large_naquadah_reactor" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="529BC3CF47BCAFA6">Large Naquadah Reactor</QuestLink> (Tier 5 - IV)
