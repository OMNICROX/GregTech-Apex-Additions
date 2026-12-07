---
navigation:
  title: "Cactus Wonder"
  parent: addons/gtna/gtna-index.md
  position: 5
  icon: gtna:steam_cactus_wonder
item_ids:
- gtna:steam_cactus_wonder
---

# Cactus Wonder

<Multiblock id="gtna:steam_cactus_wonder" />

**From:** GTNA

**Runs:** Cactus Wonder

## What it does

* Main Function: cactus-fueled steam generator.
* Steam per fuel (GTNL values): coal/charcoal 8000 mB, their blocks 90000 mB, coke 16000 mB, coke block 180000 mB.
* Burns cactus-era carbon fuels and returns their value as steam blessings.
* Requires fully grown cacti on the sand floor to form.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Feed it steam.** It runs on steam, not EU: pipe steam into its steam input hatch (boilers, or the wireless steam network where it has a wireless steam hatch).
3. **Connect inputs and outputs:** items in through **Input Buses**; fluid products out through **Output Hatches**.
4. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

| | |
|---|---|
| Size (W x H x D) | 9x11x9 |
| Runs | Cactus Wonder (6 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:bronze_firebox_casing" /> | 127 |
| <ItemLink id="minecraft:glass" /> | 71 |
| <ItemLink id="minecraft:cactus" /> | 64 |
| <ItemLink id="gtceu:bronze_frame" /> | 44 |
| <ItemLink id="gtceu:bronze_pipe_casing" /> | 18 |
| <ItemLink id="minecraft:sand" /> | 16 |

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:steam_cactus_wonder" limit="1" fallbackText="See JEI for the controller recipe." />
