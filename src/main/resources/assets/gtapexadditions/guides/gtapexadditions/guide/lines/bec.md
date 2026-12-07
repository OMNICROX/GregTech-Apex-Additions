---
navigation:
  title: "Bose-Einstein Condensates"
  parent: lines/lines-index.md
  position: 94
  icon: gtapexadditions:bec_teleportation_node
---

# Bose-Einstein Condensates (UXV)

GT New Horizons' condensate machines (TecTech). Molten metals become **Entangled** condensates, which flow through a
network of hatches and conduits to the machines that build with them.

## The network

* Every BEC machine has **BEC hatches**. Hatches connect through **BEC Conduits** of the same colour (right-click a
  conduit with a dye to paint it, sneak-right-click with an empty hand to clear it), or by facing each other directly.
* Colours must match exactly; an unpainted conduit only joins unpainted ones.
* The [Maxwell Gate](../multiblocks/bec_maxwell_gate.md) passes condensate one way between two networks, and only the
  kinds its input hatches allow.

## The machines

1. [Entanglement Apparatus](../multiblocks/bec_entanglement_apparatus.md): molten metal in, the same amount of its
   condensate out into the network.
2. [Containment Field](../multiblocks/bec_containment_field.md): stores condensate. Set its field strength in the GUI:
   that is both its capacity (L) and its EU/t. Overfilled, the contents decay; without power, they are voided.
   Condensate Detector hatches give a redstone signal from what it holds.
3. [Observation Array](../multiblocks/bec_observation_array.md): holds nanites in its Nanite Containment Buses (they
   are never used up) and powers Teleportation Nodes it can see through Line of Sight hatches.
4. [Teleportation Node](../multiblocks/bec_teleportation_node.md): runs the Condensate Assembly recipes, which need
   nanites of a tier in the array and condensates from the network. Node Controller hatches pause it by redstone.

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="782A8623A03E0670">Bose-Einstein Condensates</QuestLink> (Tier 12 - UXV)
