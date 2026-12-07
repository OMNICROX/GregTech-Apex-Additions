---
navigation:
  title: "Maxwell Gate"
  parent: multiblocks/multiblocks-index.md
  position: 73
  icon: gtapexadditions:bec_maxwell_gate
categories:
- processing
item_ids:
- gtapexadditions:bec_maxwell_gate
---

# Maxwell Gate

<Multiblock id="gtapexadditions:bec_maxwell_gate" />

**Tier:** UXV · **Kind:** Processing · **From:** GT5-Unofficial (TecTech)

A one-way router between two condensate networks. See [Bose-Einstein Condensates](../lines/bec.md).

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

### This machine: the Maxwell Gate

* Two BEC hatches: condensate on the **left** network becomes visible to the **right** network, never back. An Apparatus
  can only push from right to left; an Observation Array can only pull from left to right.
* Filters: one slot per condensate type in its GUI (none = everything passes). Fluids in its input hatches set the
  filter to their condensates.
* Switch the flow with a Machine Controller Cover or the power button. It uses 1 A UIV while on.

## Reference

From the controller's tooltip:

* Machine Type: BEC Diode, Storage Bus
* Maxwell's Demon's Big Brother
* Controls the visibility and flow of condensate in the network
* Condensate on the left hatch's network is exposed to the right hatch's network, not back:
* an Entanglement Apparatus can only push condensate from the right hatch to the left
* an Observation Array can only pull condensate from the left hatch to the right
* One filter slot per condensate type in the UI; no filters set: everything passes
* Fluid input hatches override the filters with the condensates of their fluids
* Use a Machine Controller Cover (or the power button) to switch the flow
* Uses 1A UIV while active, whatever either network does
* Supports Multi-Amp and Laser Hatches!
* Ported from GT5-Unofficial / TecTech (GTNH)

| | |
|---|---|
| Size (W x H x D) | 17x11x11 |

**Blocks**

| Block | Count |
|---|---|
| **Coherence-Preserving Plasma Conduit** | 148 |
| **Conflict Inducement Casing** | 92 |
| **Electromagnetically-Isolated Casing** | 89 |
| **Fine-Structure Constant Manipulator** | 84 |
| **Electromagnetic Waveguide** | 70 |
| **Peace Enforcement Casing** | 68 |
| **Condensate Transformative Coil** | 40 |
| **Condensate Guidance Coil** | 24 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): **Bose-Einstein Condensate Hatch** x2, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:bec_maxwell_gate" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="1A1D9CE6B4A21EAD">Maxwell Gate</QuestLink> (Tier 12 - UXV)
