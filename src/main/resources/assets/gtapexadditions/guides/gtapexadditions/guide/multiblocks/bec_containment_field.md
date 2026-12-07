---
navigation:
  title: "Bose-Einstein Condensate Containment Field"
  parent: multiblocks/multiblocks-index.md
  position: 70
  icon: gtapexadditions:bec_containment_field
categories:
- processing
item_ids:
- gtapexadditions:bec_containment_field
---

# Bose-Einstein Condensate Containment Field

<Multiblock id="gtapexadditions:bec_containment_field" />

**Tier:** UXV · **Kind:** Processing · **From:** GT5-Unofficial (TecTech)

Stores condensate for its network. See [Bose-Einstein Condensates](../lines/bec.md).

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

### This machine: the Containment Field

* Set the **field strength** in the GUI = how many litres it holds; it costs that many EU/t all the time.
* Never let it lose power or structure: contents are voided the moment it shuts down.
* A **Condensate Detector Hatch** outputs a redstone level from what is stored (for automation).

## Reference

From the controller's tooltip:

* Machine Type: BEC Storage, Entangled Condensate Storage
* Contained condensate is exposed to all Observation Arrays on its network
* Condensate routing can be controlled with a Bose-Einstein Condensate Maxwell Gate
* Storage capacity is the field strength, set in the UI:
* 1 unit of field strength stores 1 L of condensate and uses 1 EU/t
* Several fields on one network split injected condensate by capacity
* Overfilled: 1/10 of its condensate is deleted every second
* If the field shuts down at any point, its contents are voided
* The Bose-Einstein Condensate Detector Hatch reads stored condensate levels
* Supports Multi-Amp and Laser Hatches!
* Ported from GT5-Unofficial / TecTech (GTNH)

| | |
|---|---|
| Size (W x H x D) | 45x17x45 |

**Blocks**

| Block | Count |
|---|---|
| **Electromagnetic Waveguide** | 1236 |
| **Coherence-Preserving Plasma Conduit** | 1045 |
| **Conflict Inducement Casing** | 896 |
| **Peace Enforcement Casing** | 568 |
| **Condensate Guidance Coil** | 508 |
| **Fine-Structure Constant Manipulator** | 442 |
| **Electromagnetically-Isolated Casing** | 342 |
| **Condensate Transformative Coil** | 292 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): **Bose-Einstein Condensate Hatch** x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, **Bose-Einstein Condensate Detector Hatch** x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:bec_containment_field" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="0FE30D8F669A5BF9">Containment Field</QuestLink> (Tier 12 - UXV)
