---
navigation:
  title: "Bose-Einstein Condensate Entanglement Apparatus"
  parent: multiblocks/multiblocks-index.md
  position: 69
  icon: gtapexadditions:bec_entanglement_apparatus
categories:
- processing
item_ids:
- gtapexadditions:bec_entanglement_apparatus
---

# Bose-Einstein Condensate Entanglement Apparatus

<Multiblock id="gtapexadditions:bec_entanglement_apparatus" />

**Tier:** UXV · **Kind:** Processing · **From:** GT5-Unofficial (TecTech)

Turns molten metals into Entangled condensates, 1 L for 1 L, and sends them into its condensate network. See [Bose-Einstein Condensates](../lines/bec.md).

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

### This machine: the Entanglement Apparatus

* Pipe the source fluid into its input hatches (JEI's Condensate Entangling page lists them: e.g. 144 mB of a molten metal
  becomes 144 L of condensate). It makes condensate **even if no storage has room**, so build Containment Fields first.
* It uses as much fluid as the supplied EU/t allows, and the run lasts as long as the slowest condensate being made.
  More amps (multi-amp or laser hatches) = more condensate per run.
* Its BEC Hatch connects it to the conduits.

## Reference

From the controller's tooltip:

* Machine Type: BEC Generator, Condensate Entangler, Input Hatch
* Converts fluids into Entangled Condensate
* Entangled Condensate can only be moved by a Bose-Einstein Condensate Conduit
* Condensate is made even if there is no space in the network
* Condensate can only be stored in a Bose-Einstein Condensate Containment Field
* Performs complex parallels: uses as much fluid as the supplied EU/t allows
* Processing time is the longest of all the condensates being made
* Supports Multi-Amp and Laser Hatches!
* Ported from GT5-Unofficial / TecTech (GTNH)

| | |
|---|---|
| Size (W x H x D) | 19x19x34 |
| Runs | Condensate Entangling (15 recipes) |

**Blocks**

| Block | Count |
|---|---|
| **Conflict Inducement Casing** | 236 |
| **Fine-Structure Constant Manipulator** | 232 |
| **Coherence-Preserving Plasma Conduit** | 216 |
| **Peace Enforcement Casing** | 184 |
| **Electromagnetically-Isolated Casing** | 157 |
| **Electromagnetic Waveguide** | 148 |
| **Condensate Transformative Coil** | 101 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_bus" /> x1, **Bose-Einstein Condensate Hatch** x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:bec_entanglement_apparatus" limit="1" fallbackText="See JEI for the controller recipe." />
