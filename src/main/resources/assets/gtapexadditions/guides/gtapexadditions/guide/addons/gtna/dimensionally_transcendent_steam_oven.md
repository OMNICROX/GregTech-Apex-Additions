---
navigation:
  title: "Dimensionally Transcendent Steam Oven"
  parent: addons/gtna/gtna-index.md
  position: 13
  icon: gtna:dimensionally_transcendent_steam_oven
item_ids:
- gtna:dimensionally_transcendent_steam_oven
---

# Dimensionally Transcendent Steam Oven

<Multiblock id="gtna:dimensionally_transcendent_steam_oven" />

**From:** GTNA

**Runs:** Electric Furnace

## What it does

* A steam oven pushed far beyond sane thermal engineering limits.
* Parallel: Processes up to 524288 recipes.
* Speed: 9900% faster than a standard furnace recipe.
* Structure: DTPF shell using bronze bricks, bricks, deepslate, and stone bricks.
* Threads: 2 fixed recipe threads, allowing two different furnace recipes at the same time.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Feed it steam.** It runs on steam, not EU: pipe steam into its steam input hatch (boilers, or the wireless steam network where it has a wireless steam hatch).
3. **Connect inputs and outputs:** items in through **Input Buses**; products out through **Output Buses**.
4. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

| | |
|---|---|
| Size (W x H x D) | 33x24x27 |
| Runs | Electric Furnace (1 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="minecraft:stone_bricks" /> | 1691 |
| <ItemLink id="minecraft:deepslate" /> | 1608 |
| <ItemLink id="minecraft:bricks" /> | 972 |
| <ItemLink id="gtceu:steam_machine_casing" /> | 140 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtna:wireless_steam_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:dimensionally_transcendent_steam_oven" limit="1" fallbackText="See JEI for the controller recipe." />
