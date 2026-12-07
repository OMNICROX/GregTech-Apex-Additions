---
navigation:
  title: "Steam Cracker"
  parent: addons/gtna/gtna-index.md
  position: 46
  icon: gtna:steam_cracking
item_ids:
- gtna:steam_cracking
---

# Steam Cracker

<Multiblock id="gtna:steam_cracking" />

**From:** GTNA

**Runs:** Cracker

## What it does

* Runs the native GTCEu cracking recipes using integrated circuits 1-3.
* Main Function: Steam cracker: thermally cracks sulfuric hydrocarbons.
* Parallel: 8 (bronze) / 16 (steel high pressure).
* Structure: large steam cracking shell. Check JEI for details.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Feed it steam.** It runs on steam, not EU: pipe steam into its steam input hatch (boilers, or the wireless steam network where it has a wireless steam hatch).
3. **Connect inputs and outputs:** items in through **Input Buses**; fluids in through **Input Hatches** (up to 2 fluids per recipe); fluid products out through **Output Hatches**.
4. **Set the programmed circuit.** Most of its recipes (38 of 38) are picked by a [programmed circuit](../../gregtech/programmed-circuits.md): set it in the input bus's circuit slot; JEI shows the number for each recipe.
5. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
6. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

| | |
|---|---|
| Size (W x H x D) | 7x4x4 |
| Runs | Cracker (38 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:steam_machine_casing" /> | 73 |
| <ItemLink id="gtceu:bronze_firebox_casing" /> | 16 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtna:wireless_steam_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:steam_cracking" limit="1" fallbackText="See JEI for the controller recipe." />
