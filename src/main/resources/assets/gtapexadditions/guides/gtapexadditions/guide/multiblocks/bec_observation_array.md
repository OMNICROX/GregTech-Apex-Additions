---
navigation:
  title: "Bose-Einstein Condensate Observation Array"
  parent: multiblocks/multiblocks-index.md
  position: 71
  icon: gtapexadditions:bec_observation_array
categories:
- processing
item_ids:
- gtapexadditions:bec_observation_array
---

# Bose-Einstein Condensate Observation Array

<Multiblock id="gtapexadditions:bec_observation_array" />

**Tier:** UXV · **Kind:** Processing · **From:** GT5-Unofficial (TecTech)

Holds the nanites and powers Teleportation Nodes over line of sight. See [Bose-Einstein Condensates](../lines/bec.md).

## Building it

In the 3D view, left drag rotates, the scroll wheel zooms and right or middle drag pans; right-click a block to see what
that spot accepts. The buttons beside it zoom, reset the view, switch between shapes, show where hatches can go and
list every block you need; the sliders under it pick a tier or show one layer at a time. The
[Multiblock Configurator](../items/structure-upgrader.md) builds it for you.

## The BEC network in one page

The five BEC machines (GT New Horizons' TecTech) work together as one network:

1. **[Entanglement Apparatus](bec_entanglement_apparatus.md)** turns a fluid (molten neutronium, infinity, spacetime...)
   into **Entangled Condensate**. It uses as much fluid as its EU allows (more power = more condensate at once).
2. **Bose-Einstein Condensate Conduits** (or conduit casings) carry condensate between the machines' **BEC Hatches**.
   Only conduits of the **same colour** connect (right-click with a dye to paint; sneak + empty hand clears it), so
   colours let you run separate networks side by side.
3. **[Containment Field](bec_containment_field.md)** stores condensate. Its capacity is the **field strength** you set
   in its GUI: 1 L per unit, costing 1 EU/t per unit. Overfilled, it deletes a tenth a second; **if it ever shuts down
   its contents are gone**, so give it steady power. Several fields share what comes in by capacity.
4. **[Maxwell Gate](bec_maxwell_gate.md)** is a one-way valve between two networks with per-condensate filters.
5. **[Observation Array](bec_observation_array.md)** + **[Teleportation Nodes](bec_teleportation_node.md)** are the
   factory: the array holds the nanites, power and condensate; nodes linked to it (Line-Of-Sight Connector Hatches)
   run the BEC assembly recipes.

A recipe on a node asks for: items (each slot needs **nanites** of at least its tier in the array's Nanite
Containment Bus), EU, and **condensate**, which can arrive any time while it crafts. Missing condensate at the end
fails the craft; condensate it did not ask for slows it, and more than 3 unrequested kinds fail it at once, so keep
condensates you don't need for that recipe out of the array's network (that is what the Maxwell Gate is for).

### This machine: the Observation Array

* Put **nanites** in its Nanite Containment Bus: mixed nanites count as the lowest tier, and only 30,720 count at once.
* Give it enough EU for all its nodes: nodes stall when they ask for more power than the array has.
* Link each [Teleportation Node](bec_teleportation_node.md) with a Line-Of-Sight Connector Hatch pair (they need a clear line).

## Reference

From the controller's tooltip:

* Machine Type: BEC Assembler, Observation Array
* Supplies nanites, power and condensate to Bose-Einstein Condensate Teleportation Nodes
* Nanites must be stored in a Nanite Containment Bus
* Mixed nanites count as the lowest tier of them all
* Only 30,720 nanites can be provided at once; the rest are ignored
* Nodes stall if they request more power than the array can provide
* A recipe's condensate can arrive any time while it crafts; missing at the end, the craft fails
* Condensate the recipe does not ask for slows crafting down
* More than 3 unrequested condensates while a node runs: the craft fails at once
* Supports Multi-Amp and Laser Hatches!
* Ported from GT5-Unofficial / TecTech (GTNH)

| | |
|---|---|
| Size (W x H x D) | 61x31x31 |
| Runs | Condensate Assembly (6 recipes) |

**Blocks**

| Block | Count |
|---|---|
| **Fine-Structure Constant Manipulator** | 1700 |
| **Coherence-Preserving Plasma Conduit** | 1515 |
| **Electromagnetically-Isolated Casing** | 1458 |
| **Conflict Inducement Casing** | 838 |
| **Peace Enforcement Casing** | 790 |
| **Electromagnetic Waveguide** | 664 |
| **Condensate Transformative Coil** | 560 |
| **Condensate Guidance Coil** | 464 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): **Nanite Containment Bus** x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, **Line-Of-Sight Connector Hatch** x1, **Bose-Einstein Condensate Hatch** x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:bec_observation_array" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="3E97105A9258A9A5">Observation Array</QuestLink> (Tier 12 - UXV)
