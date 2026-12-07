---
navigation:
  title: "The Dyson Sphere"
  parent: lines/lines-index.md
  position: 92
  icon: gtapexadditions:solar_sail
---

# The Dyson Sphere (UIV and up)

Twist Space Technology's Dyson Sphere Program. Every player has their own Dyson Sphere around each star system's star,
saved with the world, and any number of machines can share it.

## Building the sphere

1. Make **Stellar Construction Frame Material** in the Space Assembler; almost everything below needs it.
2. Make **Solar Sails** (Space Assembler, from UXV) and **Small Launch Vehicles** (Dyson Sphere Frame Components in the
   assembler, inside an Empty Small Launch Vehicle).
3. Launch them from the [Launch Site](../multiblocks/dyson_sphere_launch_site.md):
   * a Solar Sail adds a sail (120 s at UHV),
   * a Small Launch Vehicle adds a node (900 s at UXV); the empty vehicle comes back 99% of the time.
   * Better Space Elevator Motors in its structure launch faster. Space Warpers give 15 minutes of overload each.
   * Without an energy hatch it pays each launch up front from your wireless EU network.
4. The sphere's **power points** = 524,288 x sails x (nodes + 1)^0.8. It holds 2,048 sails plus 256 per node; sails
   above that are slowly lost, so launch nodes too.

## Getting power out

The [Ray Receiving Station](../multiblocks/dyson_sphere_ray_receiving_station.md) takes up to 2,199,023,254,528 power
points (more with Astral Array Fabricators in its GUI) and turns them into EU/t:

* EU/t = power points x planet coefficient x star coefficient. Overworld 1.0, End 1.07, Moon 1.3, Mars 1.01, Venus 1.6,
  Mercury 2.3, Glacio 2.2 (Proxima Centauri x2.3). Dimensions without a planet count as the Overworld.
* A Gravitational Lens in its input bus gives x4 for 10 minutes.
* Mode EU: into Dynamo or Laser Source hatches, or your wireless network without one.
* Mode Critical Photons: one Critical Photon per 2,147,483,647 EU.

## The antimatter chain

1. **Critical Photons -> Antimatter**: two photons make one Antimatter in the
   [Miracle Top](../multiblocks/miracle_top.md)'s Quantum Inversion recipes.
2. **Antimatter Fuel Rods**: Space Assembler (2, 8 or 64 rods), or in bulk in the
   [Strange Matter Aggregator](../multiblocks/strange_matter_aggregator.md) with Antimatter in its buses. Core Elements
   (Quantum Inversion, with a Matter Recombinator from the Miracle Top) make it put out Strange Annihilation Fuel Rods.
3. **Burn them** in GTNA's Artificial Star: Antimatter Fuel Rods, Strange Annihilation Fuel Rods (32x a rod) and plain
   Antimatter. The rods sometimes give back Stellar Construction Frame Material.
4. Or burn them wireless in the [Real Annihilation Generator](../multiblocks/real_annihilation_generator.md), GT-Not-Leisure's
   upgrade of the Artificial Star. Its shape looks almost the same, but it burns everything in its hatches every 5 seconds,
   straight into the wireless network, with a bonus from its field generator tiers.

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="18D28B74D23147C7">Feeding the Artificial Star</QuestLink> (Tier 13 - OpV)
* <QuestLink id="1A132A1320A066D8">Critical Photons</QuestLink> (Tier 12 - UXV)
* <QuestLink id="276478D2AA22ED1C">Antimatter</QuestLink> (Tier 12 - UXV)
* <QuestLink id="4EB7E59F44F4B6CF">Strange Annihilation Fuel Rods</QuestLink> (Tier 14 - MAX)
* <QuestLink id="5A39EA30C9F68189">Antimatter Fuel Rods</QuestLink> (Tier 13 - OpV)
* <QuestLink id="6469FEC32C760464">Matter Recombinator</QuestLink> (Tier 13 - OpV)
* <QuestLink id="74241057CA9D8FF3">Small Launch Vehicle</QuestLink> (Tier 12 - UXV)
* <QuestLink id="7BA5EB86B7C1CFE9">Gravitational Lens</QuestLink> (Tier 11 - UIV)
* <QuestLink id="7FDC59DA1394A03D">Solar Sails</QuestLink> (Tier 12 - UXV)
