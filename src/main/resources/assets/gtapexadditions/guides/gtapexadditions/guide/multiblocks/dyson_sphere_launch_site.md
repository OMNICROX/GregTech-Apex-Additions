---
navigation:
  title: "Dyson Sphere Module Launch Site"
  parent: multiblocks/multiblocks-index.md
  position: 67
  icon: gtapexadditions:dyson_sphere_launch_site
categories:
- power
item_ids:
- gtapexadditions:dyson_sphere_launch_site
---

# Dyson Sphere Module Launch Site

<Multiblock id="gtapexadditions:dyson_sphere_launch_site" />

**Tier:** UIV · **Kind:** Power · **From:** Twist Space Technology

Launches Solar Sails and Small Launch Vehicles into your own Dyson Sphere. See [The Dyson Sphere](../lines/dyson-sphere.md).

## Building it

In the 3D view, left drag rotates, the scroll wheel zooms and right or middle drag pans; right-click a block to see what
that spot accepts. The buttons beside it zoom, reset the view, switch between shapes, show where hatches can go and
list every block you need; the sliders under it pick a tier or show one layer at a time. The
[Multiblock Configurator](../items/structure-upgrader.md) builds it for you.

## How the Dyson Sphere works

Two machines and one invisible thing: the **Launch Site** builds a Dyson Sphere around your star system's star, the
**[Ray Receiving Station](dyson_sphere_ray_receiving_station.md)** takes its power back down. Every player has their
own sphere per star system (the Overworld's system is one, Proxima Centauri's planets another).

### Building the sphere (this machine)

1. Build the Launch Site and give it power: energy hatches, or none at all, in which case it pays each launch up front
   from your **wireless EU network**.
2. Feed it **Solar Sails** (120 s each at UHV) and **Small Launch Vehicles** (900 s each at UXV). A sail adds a sail; a
   vehicle adds a **node**. The Empty Small Launch Vehicle comes back 99% of the time, so loop it back to its recipe.
3. A sphere holds **2,048 sails + 256 per node**. Sails above that are slowly lost, so launch nodes as well as sails.
4. It does not overclock or parallel. What speeds it up:
   * **Space Elevator Motors** in its structure: time is divided by the motor tier.
   * **Space Warpers**: used up the moment they go in, each one gives 15 minutes of **overload** that speeds launches
     up much further (the longer the overload runs, the stronger it gets).

The controller shows the sphere's sails, nodes and how much power it can give.

## Reference

From the controller's tooltip:

* Machine Type: Dyson Sphere Program: Launch Site
* "Low altitude flight..."
* Launches Dyson Sphere components into orbit to build a Dyson Sphere
* around this star system's star; every player has their own sphere per star system
* Solar Sail: one more sail; 120 s at UHV
* Small Launch Vehicle: one more node; 900 s at UXV;
* the Empty Small Launch Vehicle comes back 99% of the time
* No overclock and no parallels
* Speed: Time / Space Elevator Motor tier
* Space Warpers are used up as soon as they're put in: 15 minutes of overload each
* Overload: time / (m × 30 × motor tier), m = 1 + t^(1 / (900 × 1000 / t + 5)), t = overload seconds
* Without an energy hatch it pays each launch up front from the wireless EU network
* A sphere holds 2,048 sails + 256 per node; extra sails are slowly lost
* Ported from Twist Space Technology (GTNH addon)

| | |
|---|---|
| Size (W x H x D) | 57x66x45 |
| Runs | Dyson Sphere Program: Launch Site (2 recipes) |

**Blocks**

| Block | Count |
|---|---|
| **Ultra High Strength Concrete Floor** | 7347 |
| **Space Elevator Support Structure** | 6364 |
| **Space Elevator Base Casing** | 2009 |
| **Space Elevator Internal Structure** | 788 |
| **Space Elevator Motor MK-I** | 426 |
| **Advanced Iridium Plated Machine Casing** | 354 |
| <ItemLink id="gtca:cosmic_neutronium_frame" /> | 2 |
| <ItemLink id="gtceu:high_power_casing" /> | 1 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:dyson_sphere_launch_site" limit="1" fallbackText="See JEI for the controller recipe." />
