---
navigation:
  title: "Implosion Compressor"
  parent: gtmultis/gtmultis-index.md
  position: 14
  icon: gtceu:implosion_compressor
item_ids:
- gtceu:implosion_compressor
---

# Implosion Compressor

<Multiblock id="gtceu:implosion_compressor" />

**Unlocks:** HV

The **Implosion Compressor** turns gem dust into gems using explosives (TNT, dynamite, powderbarrels or Industrial
TNT). It is the main way to make many gems, flawless gems for lenses, and some late-game materials.

* A 3x3x3 of **Solid Steel Machine Casings** with a Muffler Hatch.
* The explosive is used up each recipe; JEI shows which ones each recipe accepts.

Apex's [Electric Implosion Compressor](../multiblocks/electric_implosion_compressor.md) does the same job without
explosives, later.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 3 different items); products out through **Output Buses**.
4. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
5. **Muffler:** its muffler hatch must face open air (nothing in front of it), or the machine stops.
6. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

| | |
|---|---|
| Size (W x H x D) | 3x3x3 |
| Runs | Implosion Compressor (190 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:solid_machine_casing" /> | 20 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:iv_muffler_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtceu:implosion_compressor" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="33976BB0485E9B4A">Implosion Compressor</QuestLink> (Tier 4 - EV)
