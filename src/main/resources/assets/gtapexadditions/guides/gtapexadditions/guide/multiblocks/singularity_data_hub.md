---
navigation:
  title: "Singularity Data Hub"
  parent: multiblocks/multiblocks-index.md
  position: 41
  icon: gtapexadditions:singularity_data_hub
categories:
- automation
item_ids:
- gtapexadditions:singularity_data_hub
---

# Singularity Data Hub

<Multiblock id="gtapexadditions:singularity_data_hub" />

**Tier:** UHV · **Kind:** Automation · **From:** GT-Not-Leisure

Bulk item storage on your AE2 network. Its vault survives being broken (saved with the controller). Runs on wireless power if it has no energy hatch.

## Building it

In the 3D view, left drag rotates, the scroll wheel zooms and right or middle drag pans; right-click a block to see what
that spot accepts. The buttons beside it zoom, reset the view, switch between shapes, show where hatches can go and
list every block you need; the sliders under it pick a tier or show one layer at a time. The
[Multiblock Configurator](../items/structure-upgrader.md) builds it for you.

## Setting up the Singularity Data Hub

1. It stores **unlimited types and amounts** of items and fluids.
2. **Connect the controller to an ME network:** the hub becomes storage on it, like a giant drive.
3. While running it also pulls everything out of its own input buses and hatches.
4. Power: 98,304 EU/t (1/20 of UHV) from an energy hatch, or from your wireless network if it has none. **The storage
   is locked while it is not running**, so keep it powered.
5. Broken, the controller keeps its contents (pick it up and place it again).

## Reference

From the controller's tooltip:

* Machine Type: Item / Fluid Vault
* Infinite storage at your fingertips.
* Stores unlimited types and amounts of items and fluids
* While running it pulls everything out of its input buses and hatches
* Connect the controller to an ME network: the hub is mounted as storage on it
* Uses 1/20 of UHV (98,304 EU/t); with no energy hatch it draws from the wireless network
* The storage is locked while the hub is not running
* Broken, the controller keeps its contents
* Ported from GT-Not-Leisure (GTNH addon)
* Add Mod: GT Not Leisure: 年轮新城计划 by 咸到老时变成鱼

| | |
|---|---|
| Size (W x H x D) | 15x31x15 |
| Runs | Singularity Data Hub |

**Blocks**

| Block | Count |
|---|---|
| **Quantum Glass** | 252 |
| <ItemLink id="gtapexadditions:molecular_casing" /> | 229 |
| **Advanced Cryogenic Casing** | 66 |
| **Active Neutronium Casing** | 54 |
| <ItemLink id="gtna:containment_field_generator" /> | 33 |
| <ItemLink id="gtceu:high_power_casing" /> | 18 |
| <ItemLink id="gtna:hollow_casing" /> | 8 |
| **Hyper Core** | 1 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:singularity_data_hub" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="108642CA9F41E1A0">One Type per Cell</QuestLink> (Tier 9 - UHV)
* <QuestLink id="59841907ECC75747">Singularity Data Hub</QuestLink> (AE2 and Automation)
* <QuestLink id="737D7C701B1ECF89">Singularity Data Hub</QuestLink> (Tier 9 - UHV)
