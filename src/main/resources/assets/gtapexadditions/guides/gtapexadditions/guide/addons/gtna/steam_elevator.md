---
navigation:
  title: "Steam Elevator"
  parent: addons/gtna/gtna-index.md
  position: 47
  icon: gtna:steam_elevator
item_ids:
- gtna:steam_elevator
---

# Steam Elevator

<Multiblock id="gtna:steam_elevator" />

**From:** GTNA

## What it does

* Main Function: A modular steam-powered elevator.
* Install up to 12 modules in the module slots: flight, weather, greenhouse, apiary, bee breeding, oil drill, entity crusher, ore processor, monster repellent, beacon.
* 35x43x35; steel reinforced wood shell, steam compact pipe casing, solid steel machine casing.
* Set out button: opens the Ad Astra planet selection, like a rocket launch.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Steam in.** It runs on steam and powers the modules built into its slots; each module adds its own job (flight, mob repellent, crusher, greenhouse, oil drill...).
3. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

| | |
|---|---|
| Size (W x H x D) | 35x43x35 |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="minecraft:stone_bricks" /> | 800 |
| <ItemLink id="gtceu:solid_machine_casing" /> | 742 |
| <ItemLink id="minecraft:bricks" /> | 620 |
| <ItemLink id="gtceu:steam_machine_casing" /> | 349 |
| <ItemLink id="gtna:steam_compact_pipe_casing" /> | 88 |
| <ItemLink id="gtceu:steel_frame" /> | 67 |
| <ItemLink id="gtna:steel_reinforced_wood" /> | 16 |
| <ItemLink id="gtceu:steel_firebox_casing" /> | 15 |

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:steam_elevator" limit="1" fallbackText="See JEI for the controller recipe." />
