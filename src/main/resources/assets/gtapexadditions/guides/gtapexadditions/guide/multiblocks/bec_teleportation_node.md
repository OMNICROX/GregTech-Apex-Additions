---
navigation:
  title: "Bose-Einstein Condensate Teleportation Node"
  parent: multiblocks/multiblocks-index.md
  position: 72
  icon: gtapexadditions:bec_teleportation_node
categories:
- processing
item_ids:
- gtapexadditions:bec_teleportation_node
---

# Bose-Einstein Condensate Teleportation Node

<Multiblock id="gtapexadditions:bec_teleportation_node" />

**Tier:** UXV · **Kind:** Processing · **From:** GT5-Unofficial (TecTech)

Assembles with condensates and nanites: casings and parts in bulk. See [Bose-Einstein Condensates](../lines/bec.md).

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

### This machine: the Teleportation Node

* It is the input / output of the factory: items in its input bus, products out of its output bus; nanites, power and
  condensate come from the linked Observation Array.
* Each item slot of a recipe needs nanites of its tier or higher; more nanites craft faster, but a tier above the
  requested one slows that slot by 2^(difference).
* It does not overclock; its EU/t stays the same even while it waits. Set min / max parallels and a speed divisor in
  its GUI; the Nanite Tier Detector Hatch reads what it asks for, the Node Controller Hatch pauses it.

## Reference

From the controller's tooltip:

* Machine Type: BEC I/O Node, Input Bus, Output Bus
* Teleports items into and out of the Bose-Einstein Condensate Observation Array
* Link it to an Observation Array with a Line-Of-Sight Connector Hatch
* Each item slot of a recipe has a nanite tier; to get through that slot it needs a
* nanite of the same or a higher tier. More nanites craft faster (linearly);
* a higher tier than requested slows that slot down by 2^(provided - requested)
* The EU/t stays constant even when paused, stalled or slowed; each parallel adds its EU/t
* This multiblock does not overclock
* Min / max parallels and a Speed Divisor can be set in the UI
* The Nanite Tier Detector Hatch reads the requested nanites;
* the Teleportation Node Controller Hatch pauses the node
* Ported from GT5-Unofficial / TecTech (GTNH)

| | |
|---|---|
| Size (W x H x D) | 7x23x13 |
| Runs | Condensate Assembly (6 recipes) |

**Blocks**

| Block | Count |
|---|---|
| **Coherence-Preserving Plasma Conduit** | 94 |
| **Conflict Inducement Casing** | 88 |
| **Electromagnetic Waveguide** | 56 |
| **Electromagnetically-Isolated Casing** | 46 |
| **Fine-Structure Constant Manipulator** | 44 |
| **Condensate Transformative Coil** | 44 |
| **Peace Enforcement Casing** | 32 |
| **Condensate Guidance Coil** | 20 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, **Line-Of-Sight Connector Hatch** x1, **Teleportation Node Controller Hatch** x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, **Nanite Tier Detector Hatch** x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:bec_teleportation_node" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="7407EFFD87FAD53F">Teleportation Node</QuestLink> (Tier 12 - UXV)
