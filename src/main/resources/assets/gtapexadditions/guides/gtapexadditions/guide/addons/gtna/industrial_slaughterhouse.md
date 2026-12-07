---
navigation:
  title: "Industrial Slaughterhouse"
  parent: addons/gtna/gtna-index.md
  position: 29
  icon: gtna:industrial_slaughterhouse
item_ids:
- gtna:industrial_slaughterhouse
---

# Industrial Slaughterhouse

<Multiblock id="gtna:industrial_slaughterhouse" />

**From:** GTNA

**Runs:** Slaughterhouse

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **EV to ZPM**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses**.
4. **Set the programmed circuit.** Most of its recipes (4 of 4) are picked by a [programmed circuit](../../gregtech/programmed-circuits.md): set it in the input bus's circuit slot; JEI shows the number for each recipe.
5. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
6. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Main Function: High-tier industrial mob processing system.
* Scale drops based on voltage tier (virtual mode).
* Circuit 1: Passive Mobs (512 EU | Base LV | x2 drops/tier)
* Circuit 2: Hostile Mobs (2560 EU | Base MV | x2 drops/tier)
* Circuit 3: Bosses (32k EU | Base ZPM | x3 drops/tier)
* Circuit 4: Dragon (120k EU | Base UHV | x5 drops/tier)
* Recipe Types: Industrial Slaughter
* ──────────────────────────────
* Source: GregTech Odyssey (GTO)

| | |
|---|---|
| Size (W x H x D) | 7x10x7 |
| Runs | Industrial Slaughter (4 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:solid_machine_casing" /> | 148 |
| <ItemLink id="gtceu:tempered_glass" /> | 140 |
| <ItemLink id="minecraft:iron_bars" /> | 96 |
| <ItemLink id="gtceu:steel_gearbox" /> | 25 |
| <ItemLink id="gtceu:steel_firebox_casing" /> | 25 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:industrial_slaughterhouse" limit="1" fallbackText="See JEI for the controller recipe." />
