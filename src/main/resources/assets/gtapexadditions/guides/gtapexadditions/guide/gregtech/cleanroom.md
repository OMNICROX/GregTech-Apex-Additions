---
navigation:
  title: "Cleanroom"
  parent: gregtech/gregtech-index.md
  position: 80
  icon: gtceu:cleanroom
item_ids:
- gtceu:cleanroom
---

# Cleanroom

<Multiblock id="gtceu:cleanroom" />

Advanced circuits, wafers and many components need a **clean environment**. The <ItemLink id="gtceu:cleanroom" />
provides it to every machine built inside it. It doesn't process anything itself: the machines inside do, with their
own power and pipes.

| | |
|---|---|
| Unlocks | HV (it runs fine on LV power) |
| Size | 5x5x5 up to 15x15x15 (outside) |
| Power | 30 EU/t while dirty, 4 EU/t once clean; a higher Energy Hatch cleans faster |
| Inside | Any machines except generators, mufflers, drills and primitive machines |

## Building it

* Walls, floor and ceiling edge of <ItemLink id="gtceu:plascrete" /> (or <ItemLink id="gtceu:cleanroom_glass" />).
* The ceiling inside the edge is <ItemLink id="gtceu:filter_casing" />, with the controller in the middle of the
  ceiling. Sterile Filter Casings make a **sterile** cleanroom, needed for wetware and other late recipes.
* One Energy Hatch and one Maintenance Hatch in the walls.
* Up to **4 doors**. The room stays clean while a door is open.
* To bring power in, put **Machine Hulls** or **Diodes** in the walls. Hulls also pass items, fluids and up to 8 AE2
  channels.

## Running it

1. Fix the maintenance problems.
2. Power it and wait until the controller says it is **clean**.
3. Then start the machines inside. A recipe marked "Requires Cleanroom" in JEI won't start in a dirty room.

Keep it powered: if it loses power or the structure breaks, it gets dirty again.

## Multiblocks and cleanrooms

In Apex, **multiblocks follow cleanroom rules too** (the pack doesn't exempt them). Give a multiblock that runs
cleanroom recipes a **Cleaning Maintenance Hatch** (a small built-in cleanroom), or build it inside a cleanroom.

![A 5x5x5 cleanroom: plascrete walls, filter ceiling, iron door, cleanroom glass and an energy hatch](../assets/images/cleanroom.png)

<GTRecipesFor id="gtceu:cleanroom" limit="1" />

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network. It has 2 shapes (sizes or variants): the shape button flips through them.
2. **Make a clean area:** filter casings in the ceiling, a door, and power. Once it reaches 100% cleanliness every machine inside it can run cleanroom recipes. Pipes and cables come in through its walls (hatches or passthrough).
3. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
4. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Place machines inside to run cleanroom recipes.
* Keeping those pesky particles out
* Uses 30 EU/t when dirty, 4 EU/t when clean.
* Overclocking increases cleaning per cycle.
* Size: 5x5x5 to 15x15x15

| | |
|---|---|
| Size (W x H x D) | 5x5x5 |
| Shapes | 2 (sizes or variants: the shape button in the 3D view switches) |

**Blocks (smallest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:plascrete" /> | 75 |
| <ItemLink id="gtceu:filter_casing" /> | 8 |
| <ItemLink id="gtceu:cleanroom_glass" /> | 6 |
| <ItemLink id="minecraft:iron_door" /> | 2 |
| <ItemLink id="gtceu:hv_machine_hull" /> | 1 |
| <ItemLink id="gtceu:hv_diode" /> | 1 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:maintenance_hatch" /> x1, <ItemLink id="gtceu:lv_item_passthrough_hatch" /> x1, <ItemLink id="gtceu:lv_energy_input_hatch" /> x1, <ItemLink id="gtceu:lv_fluid_passthrough_hatch" /> x1

**Blocks (largest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:plascrete" /> | 75 |
| <ItemLink id="gtceu:sterilizing_filter_casing" /> | 8 |
| <ItemLink id="gtceu:cleanroom_glass" /> | 6 |
| <ItemLink id="minecraft:iron_door" /> | 2 |
| <ItemLink id="gtceu:hv_machine_hull" /> | 1 |
| <ItemLink id="gtceu:hv_diode" /> | 1 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:maintenance_hatch" /> x1, <ItemLink id="gtceu:lv_item_passthrough_hatch" /> x1, <ItemLink id="gtceu:lv_energy_input_hatch" /> x1, <ItemLink id="gtceu:lv_fluid_passthrough_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="0C5D349ECFADB3AD">Stem Cells</QuestLink> (Tier 6 - LuV)
* <QuestLink id="65DFA1E47A5DE093">Cleanroom</QuestLink> (Tier 3 - HV)
* <QuestLink id="7801C4021581AA0C">Cleaning Maintenance Hatch</QuestLink> (Tier 8 - UV)
