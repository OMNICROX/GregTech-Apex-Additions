---
navigation:
  title: "Infernal Coke Oven"
  parent: addons/gtna/gtna-index.md
  position: 30
  icon: gtna:infernal_coke_oven
item_ids:
- gtna:infernal_coke_oven
---

# Infernal Coke Oven

<Multiblock id="gtna:infernal_coke_oven" />

**From:** GTNA

**Runs:** Infernal Coke

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Feed it steam.** It runs on steam, not EU: pipe steam into its steam input hatch (boilers, or the wireless steam network where it has a wireless steam hatch).
3. **Connect inputs and outputs:** items in through **Input Buses**; products out through **Output Buses**; fluid products out through **Output Hatches**.
4. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Main Function: Hellish efficiency for coal processing.
* Ramps up speed by 1% every 5s (max 1000%). Decays 5% every 5s when idle.
* Stage Bonus: +16 Parallels & +1600 L/s Steam every 10 min.
* Dynamic Parallel: starts at 8 (max 256).
* Steam Cost: starts at 6400 L/s. Increases with stage.
* Structure: 3x3x3 Hollow Nether Bricks.
* ──────────────────────────────
* Source: GT: Not Leisure (GTNL)

| | |
|---|---|
| Size (W x H x D) | 5x5x5 |
| Runs | Infernal Coke Processing (3 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtna:stronze_wrapped_casing" /> | 50 |
| <ItemLink id="minecraft:nether_bricks" /> | 26 |
| <ItemLink id="gtna:breel_plated_casing" /> | 16 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtna:wireless_steam_input_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:infernal_coke_oven" limit="1" fallbackText="See JEI for the controller recipe." />
