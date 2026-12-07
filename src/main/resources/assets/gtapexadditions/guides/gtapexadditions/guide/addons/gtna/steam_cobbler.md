---
navigation:
  title: "Steam Cobbler"
  parent: addons/gtna/gtna-index.md
  position: 45
  icon: gtna:steam_cobbler
item_ids:
- gtna:steam_cobbler
---

# Steam Cobbler

<Multiblock id="gtna:steam_cobbler" />

**From:** GTNA

**Runs:** Rock Breaker

## What it does

* Steam Consumption: 1200 L/s (60 L/t)
* Main Function: Advanced Steam Rock Generator.
* Generates various stones based on Programmed Circuits.
* Max Parallel: 16 operations.
* Structure: 3x3x3 Cube with Bronze Pipe center.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Feed it steam.** It runs on steam, not EU: pipe steam into its steam input hatch (boilers, or the wireless steam network where it has a wireless steam hatch).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 2 different items); products out through **Output Buses**.
4. **Set the programmed circuit.** Most of its recipes (6 of 17) are picked by a [programmed circuit](../../gregtech/programmed-circuits.md): set it in the input bus's circuit slot; JEI shows the number for each recipe.
5. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

| | |
|---|---|
| Size (W x H x D) | 11x6x11 |
| Runs | Rock Breaker (17 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:steam_machine_casing" /> | 152 |
| <ItemLink id="minecraft:magma_block" /> | 42 |
| <ItemLink id="gtceu:bronze_pipe_casing" /> | 25 |
| <ItemLink id="minecraft:cobblestone" /> | 12 |
| <ItemLink id="minecraft:iron_block" /> | 8 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:steam_output_bus" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtna:wireless_steam_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:steam_cobbler" limit="1" fallbackText="See JEI for the controller recipe." />
