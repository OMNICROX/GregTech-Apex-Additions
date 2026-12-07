---
navigation:
  title: "Neutronium Wire Cutter"
  parent: multiblocks/multiblocks-index.md
  position: 64
  icon: gtapexadditions:neutronium_wire_cutter
categories:
- processing
item_ids:
- gtapexadditions:neutronium_wire_cutter
---

# Neutronium Wire Cutter

<Multiblock id="gtapexadditions:neutronium_wire_cutter" />

**Tier:** UHV · **Kind:** Processing · **From:** GT-Not-Leisure

Endgame mass production for the cutter: 8 parallels at 500% speed and 60% EU; a Parallel Hatch multiplies its parallels by 16. Every glass tier: 5% less time and EU. Part of the [endgame production line](../lines/endgame-line.md).

## Building it

In the 3D view, left drag rotates, the scroll wheel zooms and right or middle drag pans; right-click a block to see what
that spot accepts. The buttons beside it zoom, reset the view, switch between shapes, show where hatches can go and
list every block you need; the sliders under it pick a tier or show one layer at a time. The
[Multiblock Configurator](../items/structure-upgrader.md) builds it for you.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV to UEV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses**; fluids in through **Input Hatches** (up to 1 fluid per recipe); products out through **Output Buses**.
4. **Glass sets the energy tier.** Its glass caps the energy hatch tier; see [Glass tiers](../gregtech/glass-tiers.md).
5. **Make it fast.** Out of the box it has 8 parallels, 500% speed and 60% EU. A **Parallel Hatch** gives 16x its parallels, and every voltage tier of that hatch cuts time by 25% more. It also gets faster with better **glass** (each tier: less time and EU). Multi-amp, laser and wireless energy hatches all work.
6. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
7. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Machine Type: Cutter
* Neutron star matter cuts like butter.
* 8 Parallels, 500% Speed, 60% EU Usage
* Every glass tier: -5% time and -5% EU (compounding)
* A Parallel Hatch gives 16x its parallels, and per hatch voltage tier:
* -25% time (compounding), -2% EU
* Supports Multi-Amp, Laser and Wireless Energy Hatches!
* Ported from GT-Not-Leisure (GTNH addon)
* Add Mod: GT Not Leisure: 犰狳重工 GT-Odyssey

| | |
|---|---|
| Size (W x H x D) | 31x14x15 |
| Runs | Cutter (2831 recipes) |

**Blocks**

| Block | Count |
|---|---|
| **Naquadria-Reinforced Water Plant Casing** | 1027 |
| <ItemLink id="gtapexadditions:borosilicate_glass" /> | 324 |
| **Advanced Iridium Plated Machine Casing** | 256 |
| <ItemLink id="gtceu:stainless_steel_turbine_casing" /> | 216 |
| **Reinforced Sterile Water Plant Casing (Flocculation)** | 188 |
| <ItemLink id="gtna:hastelloy_n_frame" /> | 116 |
| <ItemLink id="gtceu:high_power_casing" /> | 115 |
| **Neutron Gearbox Casing** | 112 |
| **Industrial Strength Concrete** | 88 |
| **Active Neutronium Casing** | 80 |
| <ItemLink id="gtceu:filter_casing" /> | 70 |
| **Neutronium Casing** | 38 |
| <ItemLink id="gtceu:neutronium_frame" /> | 38 |
| **Neutron Pipe Block** | 38 |
| <ItemLink id="gtna:containment_field_generator" /> | 25 |
| **Heat Sink** | 18 |
| **Extreme Density Space-Bending Casing** | 16 |
| **Reinforced Glass** | 8 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:iv_parallel_hatch" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:neutronium_wire_cutter" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="29FA2EF95C866B34">Neutronium Wire Cutter</QuestLink> (Tier 9 - UHV)
