---
navigation:
  title: "Stone SuperHeater"
  parent: addons/gtna/gtna-index.md
  position: 74
  icon: gtna:stone_superheater
item_ids:
- gtna:stone_superheater
---

# Stone SuperHeater

<Multiblock id="gtna:stone_superheater" />

**From:** GTNA

**Runs:** Super Heater

## What it does

* Main Function: Extreme heat stone melting.
* Max Parallel: 32
* Steam Cost: 640 L/s per active recipe.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Feed it steam.** It runs on steam, not EU: pipe steam into its steam input hatch (boilers, or the wireless steam network where it has a wireless steam hatch).
3. **Connect inputs and outputs:** items in through **Input Buses**; fluid products out through **Output Hatches**.
4. **Glass sets the energy tier.** Its glass caps the energy hatch tier; see [Glass tiers](../../gregtech/glass-tiers.md).
5. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

| | |
|---|---|
| Size (W x H x D) | 3x5x3 |
| Runs | Super Heating (4 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtna:stronze_wrapped_casing" /> | 26 |
| <ItemLink id="gtna:borosilicate_glass" /> | 12 |
| <ItemLink id="minecraft:magma_block" /> | 3 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtna:wireless_steam_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:stone_superheater" limit="1" fallbackText="See JEI for the controller recipe." />
