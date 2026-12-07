---
navigation:
  title: "ISA Mill"
  parent: addons/gtna/gtna-index.md
  position: 26
  icon: gtna:isa_mill
item_ids:
- gtna:isa_mill
---

# ISA Mill

<Multiblock id="gtna:isa_mill" />

**From:** GTNA

**Runs:** Isa Mill

## What it does

* Main Function: Wet-grinds ores and raw ores into Milled products with a Perfect Overclock (duration ÷4 per voltage tier).
* A Ball Hatch with a matching grinding ball is required; every operation consumes ball durability.
* Soapstone balls (tier 1) process ore blocks; Aluminium balls (tier 2) halve the duration and yield fewer Milled products.
* Circuit 1 selects the tier-1 mode and circuit 10 selects the tier-2 mode.

> The Isa 1672N mill is green on the outside, but hardly eco-friendly. Its exhaust smells strange, and few workers want to touch the messy output. Wet ball milling crushes ores with remarkable efficiency. The scientists reluctantly admit that brute force sometimes works.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **EV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 2 different items); fluids in through **Input Hatches** (up to 1 fluid per recipe); products out through **Output Buses**.
4. **Set the programmed circuit.** Most of its recipes (48 of 48) are picked by a [programmed circuit](../../gregtech/programmed-circuits.md): set it in the input bus's circuit slot; JEI shows the number for each recipe.
5. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
6. **Muffler:** its muffler hatch must face open air (nothing in front of it), or the machine stops.
7. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* This Isa 1672N grinder, despite its green appearance, is actually not eco-friendly at all
* The exhaust fan always emits strange odors, and few employees want to touch the messy output
* It violently crushes all ores through wet ball milling, but its efficiency is surprisingly high
* Lab scientists have to admit while holding their noses: sometimes brute force does solve problems
* - Running Requirements
* ∘ Requires a Grinding Ball Hatch with the ball tier specified by the recipe
* ∘ Soapstone processes circuit 1 recipes; Aluminium processes circuit 10 recipes
* # Each started recipe consumes grinding ball durability
* - Parallel Number : 2
* ∘ Perfect overclock: duration is divided by 4 per voltage tier
* - Recipes Type : ISA Mill
* Source: GregTech Odyssey (GTO)

| | |
|---|---|
| Size (W x H x D) | 7x3x3 |
| Runs | ISA Mill (48 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtna:inconel_625_casing" /> | 42 |
| <ItemLink id="gtna:inconel_625_pipe" /> | 8 |
| <ItemLink id="gtna:inconel_625_gearbox" /> | 5 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:iv_muffler_hatch" /> x1, <ItemLink id="gtna:grind_ball_hatch" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:isa_mill" limit="1" fallbackText="See JEI for the controller recipe." />
