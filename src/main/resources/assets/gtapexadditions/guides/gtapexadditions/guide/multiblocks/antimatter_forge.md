---
navigation:
  title: "SASS (Antimatter Forge)"
  parent: multiblocks/multiblocks-index.md
  position: 44
  icon: gtapexadditions:antimatter_forge
categories:
- power
item_ids:
- gtapexadditions:antimatter_forge
---

# SASS (Antimatter Forge)

<Multiblock id="gtapexadditions:antimatter_forge" />

**Tier:** UEV · **Kind:** Power · **From:** GTNH

The Semi-Stable Antimatter Stabilization Sequencer converts protomatter into antimatter.

## Building it

In the 3D view, left drag rotates, the scroll wheel zooms and right or middle drag pans; right-click a block to see what
that spot accepts. The buttons beside it zoom, reset the view, switch between shapes, show where hatches can go and
list every block you need; the sliders under it pick a tier or show one layer at a time. The
[Multiblock Configurator](../items/structure-upgrader.md) builds it for you.

## How the Antimatter Forge works

GoodGenerator's Antimatter Forge turns **protomatter into antimatter**, and it is a gamble you tune.

1. **Power** is a constant drain: 10,000,000 + (antimatter x 1000)^(1.5 - M) EU/t passively, plus (antimatter x
   10,000)^(1.5 - G) EU per cycle to produce. It decays 1% a tick when empty. Feed it a lot.
2. **Protomatter** in its input hatch; antimatter collects in its **16 antimatter hatches**.
3. Every second (one cycle) each hatch gains (1/16) x antimatter^(0.5 + C), multiplied by a random number around
   0.2 + A. **The gain can be negative.** Then all hatches above the lowest one lose half the difference, so keep them even.
4. Running out of power or protomatter mid-cycle voids 10% of the antimatter.

### Stabilisation fluids (the letters above)

Each kind takes one fluid at a time; better fluids give a bigger number:

* **Magnetic (M):** Molten Purified Tengam 0.1, Tachyon Rich Temporal Fluid 0.2, Molten Magmatter 0.3 (uses antimatter^0.5 L a cycle)
* **Gravity (G):** Molten SpaceTime 0.05, Spatially Enlarged Fluid 0.10, Molten Eternity 0.15 (antimatter^0.5 L)
* **Containment (C):** Molten Shirabon 0.05, Molten Magnetohydrodynamically Constrained Star Matter 0.10 (antimatter^(2/7) L)
* **Activation (A):** depleted Naquadah Fuel MkV 0.05, MkVI 0.10 (antimatter^(1/3) L)

Start small and add stabilisers one at a time; watch the controller to see whether the antimatter grows.
The antimatter goes to the [Antimatter Generator](antimatter_generator.md).

## Reference

From the controller's tooltip:

* Machine Type: Antimatter Forge, SSASS
* Dimensions not included!
* Converts protomatter into antimatter
* Passively consumes 10,000,000 + (Antimatter × 1000)^(1.5 - M) EU/t
* The consumption decays by 1% every tick when empty
* Actively uses (Antimatter × 10,000)^(1.5 - G) EU per cycle to produce antimatter
* Cycles every second
* Every cycle, the lowest amount of antimatter in the 16 antimatter hatches is recorded
* All hatches with more than the lowest amount lose half the difference!
* Voids 10% of antimatter if it runs out of energy/protomatter during a cycle
* Base production per hatch is (1/16) × (Antimatter^(0.5 + C)) of antimatter each cycle
* Each hatch multiplies the base production per hatch with a random number pulled from
* a normal distribution with a mean of 0.2 + A and a variance of 1
* The total gain of antimatter can be negative!

| | |
|---|---|
| Size (W x H x D) | 53x53x47 |

**Blocks**

| Block | Count |
|---|---|
| **Magnetic Flux Casing** | 2274 |
| **Gravity Stabilization Casing** | 637 |
| **Antimatter Containment Casing** | 514 |
| **Protomatter Activation Coil** | 126 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): **Antimatter Hatch** x16, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:antimatter_forge" limit="1" fallbackText="See JEI for the controller recipe." />
