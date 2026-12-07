---
navigation:
  title: "SLAM (Antimatter Generator)"
  parent: multiblocks/multiblocks-index.md
  position: 45
  icon: gtapexadditions:antimatter_generator
categories:
- power
item_ids:
- gtapexadditions:antimatter_generator
---

# SLAM (Antimatter Generator)

<Multiblock id="gtapexadditions:antimatter_generator" />

**Tier:** UEV · **Kind:** Power · **From:** GTNH

The Shielded Lagrangian Annihilation Matrix generates energy by reacting semi-stable antimatter with matter.

## Building it

In the 3D view, left drag rotates, the scroll wheel zooms and right or middle drag pans; right-click a block to see what
that spot accepts. The buttons beside it zoom, reset the view, switch between shapes, show where hatches can go and
list every block you need; the sliders under it pick a tier or show one layer at a time. The
[Multiblock Configurator](../items/structure-upgrader.md) builds it for you.

## How the Antimatter Generator works

1. **Two fluid input hatches** on the two side spots: Semi-Stable **Antimatter** in one, a **matter** fluid in the other.
2. Each cycle (1 tick, inputs checked every 5 s) it burns **everything** in them: equal amounts react, and any
   imbalance lowers efficiency (efficiency = the smaller of antimatter/matter and matter/antimatter). Invalid fluids are voided.
3. Energy = A x antimatter^E per cycle, 1e12 EU per L of antimatter at the base; the matter fluid sets the boost
   (Molten Copper 1.00, Molten Superconductor Base UIV 1.02, UMV 1.03).
4. Each burst goes into the **dynamo / laser hatches over the next 5 seconds**; what they cannot take by then is lost,
   so give it big hatches. Max 9.22e18 EU a cycle.
5. **Wireless:** a screwdriver switches the output to your wireless EU network (needs Superconductor Base UMV as the
   matter; still limited by the hatches).

Antimatter comes from the [Antimatter Forge](antimatter_forge.md) or the [Strange Matter Aggregator](strange_matter_aggregator.md).

## Reference

From the controller's tooltip:

* Machine Type: Antimatter Generator, SLAM
* Annihilating Antimatter like it's 2205!
* Generates energy by reacting Semi-Stable Antimatter with Matter
* Annihilation uses an equal amount of Antimatter and Matter
* Consumes all inputs every processing cycle
* Voids any invalid fluid!
* A cycle lasts 1 tick; inputs are automatically checked every 5 seconds
* An imbalance between Antimatter and Matter decreases efficiency!
* Efficiency formula: Min(Antimatter/Matter, Matter/Antimatter)
* Each burst is released into the hatches over the next 5 s; what they can't take by then is voided!
* Cannot produce more than 9.22e18 EU per cycle
* Energy production formula: A × (Antimatter ^ E) EU/Cycle
* Antimatter energy base value: 1.00e12 EU/L
* Energy production boost:

| | |
|---|---|
| Size (W x H x D) | 35x43x35 |

**Blocks**

| Block | Count |
|---|---|
| **Magnetic Flux Casing** | 4127 |
| **Gravity Stabilization Casing** | 2544 |
| **Transcendentally Reinforced Borosilicate Glass Block** | 1008 |
| **Antimatter Annihilation Matrix** | 600 |
| <ItemLink id="gtceu:naquadria_frame" /> | 292 |
| **Advanced Filter Casing** | 209 |
| **Protomatter Activation Coil** | 32 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_hatch" /> x2, <ItemLink id="gtmthings:iv_256a_wireless_laser_source_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:antimatter_generator" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="1AF40F6B81871464">Antimatter Power</QuestLink> (Tier 10 - UEV)
