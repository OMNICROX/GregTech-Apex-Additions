---
navigation:
  title: "Kerr-Newman Homogenizer"
  parent: multiblocks/multiblocks-index.md
  position: 65
  icon: gtapexadditions:kerr_newman_homogenizer
categories:
- processing
item_ids:
- gtapexadditions:kerr_newman_homogenizer
---

# Kerr-Newman Homogenizer

<Multiblock id="gtapexadditions:kerr_newman_homogenizer" />

**Tier:** UIV · **Kind:** Processing · **From:** GT-Not-Leisure

Endgame mass production for the mixer: 8 parallels at 500% speed and 60% EU; a Parallel Hatch multiplies its parallels by 16. Part of the [endgame production line](../lines/endgame-line.md).

## Building it

In the 3D view, left drag rotates, the scroll wheel zooms and right or middle drag pans; right-click a block to see what
that spot accepts. The buttons beside it zoom, reset the view, switch between shapes, show where hatches can go and
list every block you need; the sliders under it pick a tier or show one layer at a time. The
[Multiblock Configurator](../items/structure-upgrader.md) builds it for you.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV to UXV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 8 different items); fluids in through **Input Hatches** (up to 5 fluids per recipe); products out through **Output Buses**; fluid products out through **Output Hatches**. With this many ingredients an ME Input Bus / Hatch or an ME Pattern Buffer saves a lot of piping.
4. **Set the programmed circuit.** Most of its recipes (99 of 223) are picked by a [programmed circuit](../gregtech/programmed-circuits.md): set it in the input bus's circuit slot; JEI shows the number for each recipe.
5. **Make it fast.** Out of the box it has 8 parallels, 500% speed and 60% EU. A **Parallel Hatch** gives 16x its parallels, and every voltage tier of that hatch cuts time by 25% more. Multi-amp, laser and wireless energy hatches all work.
6. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
7. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Machine Type: Mixer
* 8 Parallels, 500% Speed, 60% EU Usage
* A Parallel Hatch gives 16x its parallels, and per hatch voltage tier:
* -25% time (compounding), -2% EU
* Supports Multi-Amp, Laser and Wireless Energy Hatches!
* Ported from GT-Not-Leisure (GTNH addon)
* Add Mod: GT Not Leisure: 犰狳重工 GT-Odyssey

| | |
|---|---|
| Size (W x H x D) | 83x36x83 |
| Runs | Mixer (223 recipes) |

**Blocks**

| Block | Count |
|---|---|
| **Naquadah Reinforced Water Plant Casing** | 2220 |
| <ItemLink id="gtna:pressure_containment_casing" /> | 2009 |
| **Advanced Iridium Plated Machine Casing** | 1861 |
| **Bulk Production Frame** | 1130 |
| **Fusion Machine Casing MK IV** | 1040 |
| **Radiation Proof Machine Casing** | 896 |
| **PBI Pipe Casing** | 608 |
| **Advanced Fusion Coil** | 566 |
| **Dyson Swarm Energy Receiver Dish Block** | 544 |
| <ItemLink id="gtceu:fusion_casing_mk3" /> | 538 |
| **Naquadah Alloy Fusion Casing** | 505 |
| **Background Radiation Absorbent Casing** | 472 |
| <ItemLink id="gtna:hastelloy_n_frame" /> | 468 |
| **Gravity Stabilization Casing** | 385 |
| **Extreme Density Space-Bending Casing** | 320 |
| **Osmium Item Pipe Casing** | 288 |
| <ItemLink id="gtceu:naquadah_alloy_frame" /> | 272 |
| **Reinforced SC Turbine Casing** | 256 |
| **Shielded Accelerator Casing** | 224 |
| **Tinted Industrial Glass (Light Gray)** | 187 |
| **Hastelloy-X Structural Block** | 172 |
| <ItemLink id="gtca:heat_resistant_trinium_plated_casing" /> | 168 |
| **Neutron Gearbox Casing** | 112 |
| **Active Neutronium Casing** | 104 |
| ...and 5 more | |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x4, <ItemLink id="gtceu:ulv_output_hatch" /> x4, <ItemLink id="gtceu:ulv_input_bus" /> x4, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x4, <ItemLink id="gtceu:iv_parallel_hatch" /> x4, <ItemLink id="gtceu:ulv_input_hatch" /> x4, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x4

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:kerr_newman_homogenizer" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="353EA487680400C2">Kerr-Newman Homogenizer</QuestLink> (Tier 11 - UIV)
