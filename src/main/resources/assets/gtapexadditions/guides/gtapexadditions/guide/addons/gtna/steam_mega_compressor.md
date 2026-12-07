---
navigation:
  title: "Steam Supercompressor"
  parent: addons/gtna/gtna-index.md
  position: 68
  icon: gtna:steam_mega_compressor
item_ids:
- gtna:steam_mega_compressor
---

# Steam Supercompressor

<Multiblock id="gtna:steam_mega_compressor" />

**From:** GTNA

**Runs:** Compressor

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Feed it steam.** It runs on steam, not EU: pipe steam into its steam input hatch (boilers, or the wireless steam network where it has a wireless steam hatch).
3. **Connect inputs and outputs:** items in through **Input Buses**; products out through **Output Buses**.
4. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
5. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Machine Type: Compressor
* Supercompressor: impossible jets of steam compress material.
* Parallel: processes up to 256 recipes.
* Speed: 100% faster than singleblock.
* Crafted inside the Steam Manufacturer from 64 large steam compressors.
* ──────────────────────────────
* Source: GT: Not Leisure (GTNL)

| | |
|---|---|
| Size (W x H x D) | 35x33x35 |
| Runs | Compressor (775 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:steam_machine_casing" /> | 4657 |
| <ItemLink id="gtceu:bronze_frame" /> | 144 |
| <ItemLink id="minecraft:glass" /> | 64 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtna:wireless_steam_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:steam_mega_compressor" limit="1" fallbackText="See JEI for the controller recipe." />
