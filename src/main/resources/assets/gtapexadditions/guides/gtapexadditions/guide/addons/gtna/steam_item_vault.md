---
navigation:
  title: "Steam Item Vault"
  parent: addons/gtna/gtna-index.md
  position: 58
  icon: gtna:steam_item_vault
item_ids:
- gtna:steam_item_vault
---

# Steam Item Vault

<Multiblock id="gtna:steam_item_vault" />

**From:** GTNA

## What it does

* Access the stored items through the structure's item buses.
* Capacity: 256 types x 64,000 items each.
* Main Function: steam item vault: a very large item storage for the steam era.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Use it.** It is bulk item storage: put items in and take them out through its input and output buses. It needs no power.
3. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

| | |
|---|---|
| Size (W x H x D) | 7x11x7 |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtna:vibration_safe_casing" /> | 219 |
| <ItemLink id="gtna:hyper_pressure_breel_casing" /> | 125 |
| <ItemLink id="minecraft:glass" /> | 120 |
| <ItemLink id="gtceu:steel_frame" /> | 24 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtna:wireless_steam_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:steam_item_vault" limit="1" fallbackText="See JEI for the controller recipe." />
