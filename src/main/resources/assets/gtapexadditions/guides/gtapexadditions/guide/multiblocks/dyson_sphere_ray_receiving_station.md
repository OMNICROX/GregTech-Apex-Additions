---
navigation:
  title: "Dyson Sphere Ray Receiving Station"
  parent: multiblocks/multiblocks-index.md
  position: 68
  icon: gtapexadditions:dyson_sphere_ray_receiving_station
categories:
- power
item_ids:
- gtapexadditions:dyson_sphere_ray_receiving_station
---

# Dyson Sphere Ray Receiving Station

<Multiblock id="gtapexadditions:dyson_sphere_ray_receiving_station" />

**Tier:** UIV · **Kind:** Power · **From:** Twist Space Technology

Turns your Dyson Sphere's power points into EU, or into Critical Photons. See [The Dyson Sphere](../lines/dyson-sphere.md).

## Building it

In the 3D view, left drag rotates, the scroll wheel zooms and right or middle drag pans; right-click a block to see what
that spot accepts. The buttons beside it zoom, reset the view, switch between shapes, show where hatches can go and
list every block you need; the sliders under it pick a tier or show one layer at a time. The
[Multiblock Configurator](../items/structure-upgrader.md) builds it for you.

## How the Ray Receiving Station works

It pulls power from the Dyson Sphere your [Launch Site](dyson_sphere_launch_site.md) built around this star system's star.

1. Build it in the star system whose sphere you want (the planet matters, see below).
2. Pick the output in its GUI:
   * **EU mode:** power goes into **Dynamo or Laser Source hatches**, or straight into your **wireless EU network** if
     there are none.
   * **Critical Photon mode:** one Critical Photon per 2,147,483,647 EU instead of power.
3. **EU/t = power points used x planet coefficient x star coefficient.** Planets: Overworld 1.0, End 1.07, Mars
   1.01, Moon 1.3, Venus 1.6, Mercury 2.3, Glacio 2.2; Proxima Centauri's star multiplies by 2.3 again. A dimension
   with no planet counts as the Overworld.
4. It takes at most 2.2e12 power points (1,024 A of MAX). **Astral Array Fabricators** in the controller slot raise
   that limit (n^2 x 2 times as many for n arrays).
5. Several stations can share one sphere: the **request limit** in the GUI caps how much of it each one takes.
6. **Gravitational Lenses** are used up as soon as they go in: x4 output for 10 minutes each.

If it gives nothing: check the sphere has sails (the Launch Site's controller), that you are in the right star
system, and that the hatches or wireless network can take the power.

## Reference

From the controller's tooltip:

* Machine Type: Dyson Sphere Program: Ray Receiving Station
* You hold in your hands the true power of Master Nebula ...
* Receives the high-energy rays sent back by your Dyson Sphere of this star system
* EU/t = power points used × planet coefficient × star coefficient
* Takes at most 2.20E12 power points (1,024 A of MAX)
* Astral Array Fabricators in the controller slot (GUI): n² × 2 times as many
* A request limit (GUI) caps the share of the sphere it takes
* Gravitational Lenses are used up as soon as they're put in: ×4 output for 10 minutes each
* Mode EU: into Dynamo / Laser Source hatches, or the wireless EU network without one
* Mode Critical Photons: one Critical Photon per 2,147,483,647 EU
* Overworld 1.0, End 1.07, Moon 1.3, Mars 1.01, Venus 1.6, Mercury 2.3, Glacio 2.2 × 2.3 (Proxima Centauri)
* Dimensions without a planet count as the Overworld
* Ported from Twist Space Technology (GTNH addon)

| | |
|---|---|
| Size (W x H x D) | 47x54x47 |

**Blocks**

| Block | Count |
|---|---|
| **Ultra High Strength Concrete Floor** | 2115 |
| **Dyson Swarm Energy Receiver Dish Block** | 1785 |
| **Space Elevator Support Structure** | 1441 |
| **Mining Neutronium Casing** | 959 |
| **Quantum Glass** | 392 |
| <ItemLink id="gtceu:naquadah_alloy_frame" /> | 324 |
| <ItemLink id="gtapexadditions:radiant_naquadah_alloy_casing" /> | 317 |
| <ItemLink id="gtna:molecular_coil" /> | 309 |
| **Space Elevator Base Casing** | 296 |
| <ItemLink id="gtna:plasma_forge_bridge_casing" /> | 240 |
| <ItemLink id="gtceu:high_power_casing" /> | 224 |
| **Quantum Force Conductor** | 128 |
| **Space Elevator Internal Structure** | 96 |
| **Containment Field Machine Casing** | 24 |
| <ItemLink id="gtna:containment_field_generator" /> | 13 |
| **Spacetime Altering Casing** | 1 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_energy_output_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:dyson_sphere_ray_receiving_station" limit="1" fallbackText="See JEI for the controller recipe." />
