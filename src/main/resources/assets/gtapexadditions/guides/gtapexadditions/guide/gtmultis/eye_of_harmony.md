---
navigation:
  title: "Eye of Harmony"
  parent: gtmultis/gtmultis-index.md
  position: 50
  icon: gtna:eye_of_harmony
item_ids:
- gtna:eye_of_harmony
---

# Eye of Harmony

<Multiblock id="gtna:eye_of_harmony" />

**Unlocks:** UXV

The **Eye of Harmony** (GTNA, ported from GTNH) creates a miniature universe and pulls whole planets' worth of
items and fluids out of it, returning a huge amount of EU to your wireless network. The walkthrough below covers
the ports (ME only), the field generators, planets, gas and circuits.

## How the Eye of Harmony works

If you played GT New Horizons: same idea, a pocket universe that turns hydrogen and helium into a planet's worth of
resources and a mountain of EU. GTNA's version has its own rules, all of which are below. The controller GUI has a
two-page manual (press **Z** for the next page).

### Ports: ME only

The structure takes **exactly one ME item input bus, two ME fluid input hatches, one ME item output bus and one ME
fluid output hatch**. Normal buses, stocking buses, crafting buffers, dual hatches and energy hatches are rejected.
Energy comes from your **GTNA wireless network**: bind the owner by right-clicking the controller with a Data Stick.

### The three field families

The structure holds 138 **Spacetime Compression**, 168 **Time Acceleration** and 48 **Stabilisation** field
generators, each in 9 tiers. Every block of one family must be the **same tier**; the three families can differ.

* **Compression** decides which planets you can run (each planet has a minimum) and makes each tier above it 3% faster.
* **Acceleration**: each tier above the first halves the time and costs 9.25 points of success chance.
* **Stabilisation**: each tier above the first adds 5 points of success chance and takes 5 points of yield. The first
  tier also cuts the EU you get back by 40%; each higher tier gives back 5 points of that.

### Planets

Put a **Planet Block** in the controller's slot: Overworld, Nether, End, Moon, Mars, Venus, Mercury or Glacio (the space
planets need Ad Astra, which this pack has). Higher planets need more gas, more time and better compression. The
Overworld needs **1,000,000 buckets each of hydrogen and helium**; JEI's Eye of Harmony page lists every planet's gas,
time, EU and outputs.

### Running a cycle

* While idle and enabled the Eye pulls in hydrogen and helium once a second. **Starting a cycle uses all stored
  gas**, extra included, and too much is as bad as too little: overflow above the requirement lowers both chance and
  yield (penalty = 1 - e^-(30 x overflow)^2). Feed it the exact amount.
* A programmed circuit **0 to 24** sets speed: circuit k makes the cycle 2^k times faster and costs 4^k times the EU.
  The EU you get back and the products don't change.
* A **success** gives the planet's items and fluids and returns EU to the network (minus Nexus losses). A
  **failure** gives molten SpaceTime (chance x 28,800 mB) instead, and still returns the EU. Repeated failures at the
  same chance build up toward a guaranteed success.
* Outputs wait if the ME outputs or the network are full.

Pair it with the [Eye of Harmony Injector](../multiblocks/eye_of_harmony_injector.md), which tops up any number of
Eyes with exactly the gas each one's planet needs.

## Reference

From the controller's tooltip:

* Main Function: Creates a miniature universe and extracts its resources.
* Startup power comes directly from the GTNA wireless network.
* ──────────────────────────────
* Source: GT: New Horizons (GTNH)

| | |
|---|---|
| Size (W x H x D) | 33x33x33 |
| Runs | Cosmos Simulation (3 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtna:reinforced_spatial_structure_casing" /> | 896 |
| <ItemLink id="gtna:reinforced_temporal_structure_casing" /> | 534 |
| <ItemLink id="gtna:time_acceleration_field_generator_tier_0" /> | 168 |
| <ItemLink id="gtna:spacetime_compression_field_generator_tier_0" /> | 138 |
| <ItemLink id="gtna:stabilisation_field_generator_tier_0" /> | 48 |
| <ItemLink id="gtapexadditions:infinite_spacetime_energy_boundary_casing" /> | 31 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:me_input_hatch" /> x2, <ItemLink id="gtceu:me_output_hatch" /> x1, <ItemLink id="gtceu:me_output_bus" /> x1, <ItemLink id="gtceu:me_input_bus" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:eye_of_harmony" limit="1" fallbackText="See JEI for the controller recipe." />
