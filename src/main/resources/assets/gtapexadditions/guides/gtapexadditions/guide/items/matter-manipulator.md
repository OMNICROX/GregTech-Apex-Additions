---
navigation:
  title: "Matter Manipulator"
  parent: items/items-index.md
  position: 9
  icon: modern_manipulator:matter_manipulator_mk1
item_ids:
- modern_manipulator:prototype_matter_manipulator
- modern_manipulator:matter_manipulator_mk1
- modern_manipulator:matter_manipulator_mk2
- modern_manipulator:matter_manipulator_mk3
- modern_manipulator:me_downlink
- modern_manipulator:mm_uplink
---

# Matter Manipulator

<ItemImage id="modern_manipulator:matter_manipulator_mk1" scale="2" />

The Matter Manipulator is GT New Horizons' building tool, ported to this pack (Modern Manipulator). It places, copies,
moves, swaps and removes blocks in bulk, takes the blocks from your inventory or straight from your **ME network**, and
at MKIII it is powered and supplied by a multiblock. It is the tool that makes the late game buildable.

## When you get it

| Manipulator | Made at | Range | Can do |
|---|---|---|---|
| <ItemLink id="modern_manipulator:prototype_matter_manipulator" /> | **HV** | 32 | Geometry only (the Excavation Upgrade adds removing) |
| <ItemLink id="modern_manipulator:matter_manipulator_mk1" /> | **IV** | 64 | + removing, exchanging, cables, AE2 link, block configuring |
| <ItemLink id="modern_manipulator:matter_manipulator_mk2" /> | **IV** | 128 | + **copying** and **moving** |
| <ItemLink id="modern_manipulator:matter_manipulator_mk3" /> | **LuV** | unlimited | + Quantum Uplink and smart copy |
| <ItemLink id="modern_manipulator:me_downlink" /> | IV | | Upgrade: links a manipulator to an AE2 network |
| <ItemLink id="modern_manipulator:mm_uplink" /> | LuV | | Multiblock that powers and supplies an MKIII anywhere |

Higher marks also place more blocks per tick and hold far more charge (10M EU for the Prototype up to 10G EU for the
MKIII); each charges at its own voltage (Prototype HV, MKI IV, MKII LuV, MKIII ZPM).

Each manipulator is assembled from a **power core, computer core, teleporter core, frame and lens assembly** of its
mark; make the parts first (JEI: press U on the manipulator). Upgrades are crafted together with the manipulator.

* **Excavation Upgrade:** lets the Prototype remove blocks.
* **Auxiliary Teleporter Upgrade** (EV): doubles the place rate.
* **Adaptive Wiring Harness** (MV): halves the power it uses.
* **ME Downlink** (IV): pull blocks from and put removed blocks into your ME network.
* **Energy Tunnel** (LuV, MKIII only): draws power from laser target or multi-amp hatches on a Quantum Uplink.

It runs on **EU**: charge it in a GregTech charger or battery buffer of its tier. The tooltip shows its charge,
mode, coordinates and upgrades (hold shift).

## Using it

* **Right-click in the air:** opens the **radial menu** (mode, shape, remove mode, coordinates, planning...).
* **Right-click a block:** sets **coordinate A** there (on the face you hit; sneak to use the block itself) and lets
  you drag out the region; **right-click again** to fix coordinate B.
* **Sneak + hold right-click in the air:** **build**: the manipulator places (or removes, moves, copies) while you
  hold it, at its place rate.
* **Middle-click a block:** picks it: in Geometry it becomes the block for the part you are setting, in Exchanging it
  is the block to replace with (**sneak + middle-click** adds it to the replace whitelist), in Cables it picks the cable.

It has five modes:

### Geometry

Build shapes. Set **corner A** and **corner B** (Set Corners / Move Coords), pick a shape (**line, cube, sphere,
cylinder**), then choose the block for each part: **corners, edges, faces and volume** can each be a different block
(Select Blocks). A hollow box of casings with glass faces is one operation. **Remove mode** decides what happens to
blocks already there: remove none, remove replaceable (grass, water) or remove all.

### Copying

**MKII and up.** Copy a build and paste it, as many times as you like. **Mark Copy** (two corners), then **Mark Paste** (where it goes).
**Edit Transform** rotates and flips the copy; **stacking** repeats it in a row, so one marked machine becomes a line of
eight. With an ME link, **Plan (Missing)** shows what you are short of and can order an **autocraft** of all of it.
**Smart Copy** (MKIII) turns copied crafting input buses into proxies and interfaces into P2P automatically, so a copied
AE2 setup works on its own.

### Moving

**MKII and up.** Cut a region and move it somewhere else (**Mark Cut**, then **Mark Paste**). Machines keep their contents.

### Exchanging

Replace blocks inside a region: add the blocks to replace to the **whitelist**, set the **block to replace with**, run.
This is how you swap every coil of a big multi to the next tier.

### Cables

Lays GregTech cables, pipes and AE2 cables along a line between A and B (Set Cable picks the one you hold).

## Keys

**Controls → Matter Manipulator** has keys for **Mark Copy**, **Mark Cut**, **Mark Paste**, **Reset Coords** and a
**Control** modifier, so you can mark regions without opening the menu.

## Tips

* Pair it with the [Multiblock Configurator](structure-upgrader.md): the Configurator knows a multi's blueprint and
  tiers, the Manipulator copies and moves what you already built.
* Copying a finished multiblock line and pasting it with **Plan (Missing, Auto)** is the fastest way to double a line
  in the late game.
* Protected areas (claims) are skipped; the manipulator reports every block it could not place.

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="154BC2BC2CA4E160">ME Downlink</QuestLink> (Tier 5 - IV)
* <QuestLink id="2549EAC7969F8F21">Matter Manipulator MKII</QuestLink> (Tier 5 - IV)
* <QuestLink id="2FA53EC59FCDF6CA">Quantum Uplink</QuestLink> (Tier 6 - LuV)
* <QuestLink id="3EFA0DF669614842">Prototype Matter Manipulator</QuestLink> (Tier 3 - HV)
* <QuestLink id="69740F158899DEAC">Matter Manipulator MKIII</QuestLink> (Tier 6 - LuV)
* <QuestLink id="6B97E01BAD38B6C4">Matter Manipulator MKI</QuestLink> (Tier 5 - IV)
