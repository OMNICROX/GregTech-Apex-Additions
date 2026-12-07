---
navigation:
  title: "Dimensionally Transcendent Steam Boiler"
  parent: addons/gtna/gtna-index.md
  position: 12
  icon: gtna:dimensionally_transcendent_steam_boiler
item_ids:
- gtna:dimensionally_transcendent_steam_boiler
---

# Dimensionally Transcendent Steam Boiler

<Multiblock id="gtna:dimensionally_transcendent_steam_boiler" />

**From:** GTNA

**Runs:** Large Boiler

## What it does

* Absurd late-game boiler that bends dimensional space into steam throughput.
* Output: 4,096,000 L of steam per cycle.
* Structure: DTPF shell with robust tungstensteel, heatproof casings, coils, and boiler pipes.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Water in, steam out.** Feed water (distilled water is best) through an Input Hatch and burn fuel (solid fuel in an Input Bus, liquid fuel in an Input Hatch; a solar boiler needs sun). Steam comes out of the Output Hatch.
3. **Keep the water coming.** Letting a hot boiler run dry is dangerous: put water first, then fuel. The GUI throttle lowers output and fuel use.
4. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

| | |
|---|---|
| Size (W x H x D) | 33x24x27 |
| Runs | Large Boiler (130 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:robust_machine_casing" /> | 1742 |
| <ItemLink id="gtceu:molybdenum_disilicide_coil_block" /> | 1608 |
| <ItemLink id="gtceu:heatproof_machine_casing" /> | 972 |
| <ItemLink id="gtceu:tungstensteel_pipe_casing" /> | 90 |

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:dimensionally_transcendent_steam_boiler" limit="1" fallbackText="See JEI for the controller recipe." />
