---
navigation:
  title: "Steam Woodcutter"
  parent: addons/gtna/gtna-index.md
  position: 72
  icon: gtna:steam_woodcutter
item_ids:
- gtna:steam_woodcutter
---

# Steam Woodcutter

<Multiblock id="gtna:steam_woodcutter" />

**From:** GTNA

**Runs:** Woodcutter

## What it does

* Main Function: Main Function: Industrial Tree Processor.
* Processes saplings consuming only Steam.
* Max Parallel: 64
* Steam Consumption: 1200 L/s

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Feed it steam.** It runs on steam, not EU: pipe steam into its steam input hatch (boilers, or the wireless steam network where it has a wireless steam hatch).
3. **Connect inputs and outputs:** items in through **Input Buses**; products out through **Output Buses**.
4. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

| | |
|---|---|
| Size (W x H x D) | 7x7x7 |
| Runs | Woodcutter (9 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="minecraft:glass" /> | 60 |
| <ItemLink id="gtna:bronze_reinforced_wood" /> | 44 |
| <ItemLink id="gtna:iron_reinforced_wood" /> | 12 |
| <ItemLink id="minecraft:dirt" /> | 9 |
| <ItemLink id="gtna:steel_reinforced_wood" /> | 5 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:steam_output_bus" /> x1, <ItemLink id="gtmthings:ulv_huge_item_import_bus" /> x1, <ItemLink id="gtna:wireless_steam_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:steam_woodcutter" limit="1" fallbackText="See JEI for the controller recipe." />
