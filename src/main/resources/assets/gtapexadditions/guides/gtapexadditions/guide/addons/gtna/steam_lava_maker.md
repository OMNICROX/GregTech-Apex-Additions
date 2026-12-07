---
navigation:
  title: "Steam Lava Maker"
  parent: addons/gtna/gtna-index.md
  position: 59
  icon: gtna:steam_lava_maker
item_ids:
- gtna:steam_lava_maker
---

# Steam Lava Maker

<Multiblock id="gtna:steam_lava_maker" />

**From:** GTNA

**Runs:** Lava Maker

## What it does

* Main Function: steam lava maker: melts stone into lava.
* Efficiency: runs on steam instead of EU.
* Parallel: Processes up to 16 recipes.
* Speed: 1 second per stone block.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Feed it steam.** It runs on steam, not EU: pipe steam into its steam input hatch (boilers, or the wireless steam network where it has a wireless steam hatch).
3. **Connect inputs and outputs:** items in through **Input Buses**; fluid products out through **Output Hatches**.
4. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

| | |
|---|---|
| Size (W x H x D) | 3x5x3 |
| Runs | Lava Maker (1 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtna:stronze_wrapped_casing" /> | 28 |
| <ItemLink id="minecraft:glass" /> | 12 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtna:wireless_steam_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:steam_lava_maker" limit="1" fallbackText="See JEI for the controller recipe." />
