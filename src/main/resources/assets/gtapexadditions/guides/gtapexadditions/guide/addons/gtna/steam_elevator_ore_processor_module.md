---
navigation:
  title: "Steam Ore Processing Module"
  parent: addons/gtna/gtna-index.md
  position: 67
  icon: gtna:steam_elevator_ore_processor_module
item_ids:
- gtna:steam_elevator_ore_processor_module
---

# Steam Ore Processing Module

<Multiblock id="gtna:steam_elevator_ore_processor_module" />

**From:** GTNA

**Runs:** Ore Processing

## What it does

* High-efficiency steam ore processor.
* Adds ore processing module to the Steam Stairway
* Do all ore processing in one step
* Can process up to 16 ores at a time
* Every ore costs 128L Steam/t and the washing fluid of the selected circuit (circuit 1 needs none)
* Processing time depends on the current mode
* Set circuit to double both parallel and EU consumption
* Use a screwdriver to switch mode
* Sneak click with screwdriver to void the stone dust

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Part of the Steam Elevator.** Build it in one of the Steam Elevator's module slots; it works on the elevator's steam and only while the elevator is formed and running.
3. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

| | |
|---|---|
| Size (W x H x D) | 1x5x2 |
| Runs | Integrated Ore Processing (1112 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:solid_machine_casing" /> | 9 |

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:steam_elevator_ore_processor_module" limit="1" fallbackText="See JEI for the controller recipe." />
