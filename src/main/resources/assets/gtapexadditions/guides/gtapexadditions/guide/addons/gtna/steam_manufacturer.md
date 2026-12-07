---
navigation:
  title: "Steam Manufacturer"
  parent: addons/gtna/gtna-index.md
  position: 60
  icon: gtna:steam_manufacturer
item_ids:
- gtna:steam_manufacturer
---

# Steam Manufacturer

<Multiblock id="gtna:steam_manufacturer" />

**From:** GTNA

**Runs:** Hydraulic Manufacturing

## What it does

* Main Function: Main Function: Advanced Hydraulic Assembly Line.
* Max Parallel: 16
* Recipe Type: Hydraulic Manufacturing

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Feed it steam.** It runs on steam, not EU: pipe steam into its steam input hatch (boilers, or the wireless steam network where it has a wireless steam hatch).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 8 different items); fluids in through **Input Hatches** (up to 3 fluids per recipe); products out through **Output Buses**.
4. Some recipes (7) need a [programmed circuit](../../gregtech/programmed-circuits.md): JEI shows the number.
5. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

| | |
|---|---|
| Size (W x H x D) | 9x7x7 |
| Runs | Hydraulic Manufacturing (36 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtna:breel_plated_casing" /> | 74 |
| <ItemLink id="gtna:breel_pipe_casing" /> | 20 |
| <ItemLink id="gtceu:steel_frame" /> | 16 |
| <ItemLink id="gtceu:steel_gearbox" /> | 16 |
| <ItemLink id="gtna:hydraulic_assembler_casing" /> | 9 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtna:wireless_steam_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:steam_manufacturer" limit="1" fallbackText="See JEI for the controller recipe." />
