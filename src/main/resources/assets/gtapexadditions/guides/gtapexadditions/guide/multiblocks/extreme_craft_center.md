---
navigation:
  title: "Extreme Craft Center"
  parent: multiblocks/multiblocks-index.md
  position: 19
  icon: gtapexadditions:extreme_craft_center
categories:
- automation
item_ids:
- gtapexadditions:extreme_craft_center
---

# Extreme Craft Center

<Multiblock id="gtapexadditions:extreme_craft_center" />

**Tier:** IV · **Kind:** Automation · **From:** Twist Space Technology

An ME crafting provider: crafting patterns run inside it with pattern magnification, so it acts like a huge set of molecular assemblers on your AE2 network.

## Building it

In the 3D view, left drag rotates, the scroll wheel zooms and right or middle drag pans; right-click a block to see what
that spot accepts. The buttons beside it zoom, reset the view, switch between shapes, show where hatches can go and
list every block you need; the sliders under it pick a tier or show one layer at a time. The
[Multiblock Configurator](../items/structure-upgrader.md) builds it for you.

## Setting up the Extreme Craft Center

It replaces walls of Molecular Assemblers: crafting patterns run inside it, results go straight to ME.

1. Connect an **ME cable to the controller's face**. It shows up as a crafting provider on that network.
2. Put **encoded patterns** in its input bus: crafting, smithing and stonecutting patterns. They are pulled inside
   (up to 1,024); anything else goes to the output bus.
3. **Extreme Crafting Table recipes:** encode them as *processing* patterns using JEI's Extreme Crafting page; the
   inputs must add up to the recipe exactly. Other processing patterns are not accepted.
4. It uses **no EU** and no assemblers. **Screwdriver** changes the **magnification**: each pattern crafts x1 up to
   x1,048,576 per push. Sneak + screwdriver takes the patterns back out.

## Reference

From the controller's tooltip:

* Machine Type: Molecular Assembler | Extreme Crafting Table
* Goodbye, all crafting lag.
* An ME crafting provider: connect an ME cable to the controller face
* Put encoded crafting, smithing or stonecutting patterns into an input bus;
* Extreme Crafting Table recipes: encode them as processing patterns (see the
* Extreme Crafting page in JEI); inputs must add up to the recipe exactly
* they are pulled inside (up to 1024). Other items go to the output bus
* Uses no EU and no assemblers; results go straight into the ME network
* Every pattern crafts x magnification per push (x1 up to x1,048,576)
* Screwdriver: change magnification. Sneak + screwdriver: take patterns out
* Other processing patterns are not accepted
* Ported from Twist Space Technology (GTNH addon)

| | |
|---|---|
| Size (W x H x D) | 7x7x7 |
| Runs | Extreme Crafting |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtapexadditions:borosilicate_glass" /> | 149 |
| <ItemLink id="gtceu:high_power_casing" /> | 66 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:extreme_craft_center" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="1DFAFA2042E8456C">Extreme Craft Center</QuestLink> (Tier 5 - IV)
* <QuestLink id="5BBB1BCB038C2D6B">Extreme Craft Center</QuestLink> (AE2 and Automation)
