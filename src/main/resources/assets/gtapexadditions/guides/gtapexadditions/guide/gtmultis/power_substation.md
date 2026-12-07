---
navigation:
  title: "Power Substation"
  parent: gtmultis/gtmultis-index.md
  position: 40
  icon: gtceu:power_substation
item_ids:
- gtceu:power_substation
---

# Power Substation

<Multiblock id="gtceu:power_substation" />

**Unlocks:** EV

The **Power Substation** (PSS) stores huge amounts of EU in layers of **capacitor blocks**.

* Build it taller with more capacitor layers (up to the number in the tooltip). Capacitors don't have to be the same
  tier; empty capacitors fill unused spots.
* Charge it through Energy Hatches (or 64 A substation and laser hatches) and draw from it through Dynamo Hatches.
* It loses 1% of its stored energy every 24 hours, capped per capacitor block.

Point a Jade or a Portable Scanner at it, or open the controller, to see the average input and output.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network. It has 10 shapes (sizes or variants): the shape button flips through them.
2. **Store energy:** fill it with capacitor blocks (the tiers add up); EU goes in through energy / laser input hatches and out through dynamo / laser output hatches. It loses a little per day.
3. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
4. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* The heart of a centralized power grid
* Capacitors do not need to be all the same tier.
* Allows up to 18 Capacitor Layers.
* Loses energy equal to 1% of total capacity every 24 hours.
* Capped at 100 kEU/t passive loss per Capacitor Block.
* Can use Laser Hatches.

| | |
|---|---|
| Size (W x H x D) | 5x5x5 |
| Shapes | 10 (sizes or variants: the shape button in the 3D view switches) |

**Blocks (smallest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:laminated_glass" /> | 57 |
| <ItemLink id="gtceu:palladium_substation" /> | 44 |
| <ItemLink id="gtceu:ev_lapotronic_battery" /> | 18 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:hv_energy_input_hatch" /> x1, <ItemLink id="gtceu:ev_substation_input_hatch_64a" /> x1, <ItemLink id="gtceu:maintenance_hatch" /> x1, <ItemLink id="gtceu:hv_energy_output_hatch" /> x1, <ItemLink id="gtceu:ev_substation_output_hatch_64a" /> x1

**Blocks (largest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:laminated_glass" /> | 57 |
| <ItemLink id="gtceu:palladium_substation" /> | 44 |
| <ItemLink id="gtceu:uhv_ultimate_battery" /> | 18 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:hv_energy_input_hatch" /> x1, <ItemLink id="gtceu:ev_substation_input_hatch_64a" /> x1, <ItemLink id="gtceu:maintenance_hatch" /> x1, <ItemLink id="gtceu:hv_energy_output_hatch" /> x1, <ItemLink id="gtceu:ev_substation_output_hatch_64a" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtceu:power_substation" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="5A8DD8B2F88A3C37">Power Substation</QuestLink> (Tier 5 - IV)
