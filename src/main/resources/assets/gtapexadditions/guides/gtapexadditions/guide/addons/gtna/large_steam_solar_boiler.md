---
navigation:
  title: "Large Steam Solar Boiler"
  parent: addons/gtna/gtna-index.md
  position: 33
  icon: gtna:large_steam_solar_boiler
item_ids:
- gtna:large_steam_solar_boiler
---

# Large Steam Solar Boiler

<Multiblock id="gtna:large_steam_solar_boiler" />

**From:** GTNA

## What it does

* Main Function: Expandable solar steam field using solar boiling cells.
* Structure expands backward and sideways as long as cells remain sunlit.
* Steam Output scales with the number of sunlit cells.
* Structure: starts at 5x1x5 and expands horizontally.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network. It has 2 shapes (sizes or variants): the shape button flips through them.
2. **Water in, steam out.** Feed water (distilled water is best) through an Input Hatch and burn fuel (solid fuel in an Input Bus, liquid fuel in an Input Hatch; a solar boiler needs sun). Steam comes out of the Output Hatch.
3. **Keep the water coming.** Letting a hot boiler run dry is dangerous: put water first, then fuel. The GUI throttle lowers output and fuel use.
4. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

| | |
|---|---|
| Size (W x H x D) | 5x1x5 up to 127x1x127 |
| Shapes | 2 (sizes or variants: the shape button in the 3D view switches) |

**Blocks (smallest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:steel_machine_casing" /> | 13 |
| <ItemLink id="gtna:solar_boiling_cell" /> | 9 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:lv_input_hatch" /> x1, <ItemLink id="gtceu:lv_output_hatch" /> x1

**Blocks (largest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtna:solar_boiling_cell" /> | 15625 |
| <ItemLink id="gtceu:steel_machine_casing" /> | 503 |

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:large_steam_solar_boiler" limit="1" fallbackText="See JEI for the controller recipe." />
