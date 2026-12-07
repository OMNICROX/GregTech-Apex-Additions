---
navigation:
  title: "Chemical Reaction Chamber"
  parent: addons/gtca/gtca-index.md
  position: 2
  icon: gtca:mega_lcr
item_ids:
- gtca:mega_lcr
---

# Chemical Reaction Chamber

<Multiblock id="gtca:mega_lcr" />

**From:** GTCA

**Runs:** Large Chemical Reactor

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV to UEV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 4 different items); fluids in through **Input Hatches** (up to 5 fluids per recipe); products out through **Output Buses**; fluid products out through **Output Hatches** (up to 3). With this many ingredients an ME Input Bus / Hatch or an ME Pattern Buffer saves a lot of piping.
4. **Set the programmed circuit.** Most of its recipes (223 of 482) are picked by a [programmed circuit](../../gregtech/programmed-circuits.md): set it in the input bus's circuit slot; JEI shows the number for each recipe.
5. **Optional: a Parallel Hatch** runs several recipes at once; see [Parallels](../../gregtech/oc/parallels.md).
6. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
7. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Can parallelize with Parallel Control Hatches.
* Available Recipe Types: Chemical Reactor / LCR

| | |
|---|---|
| Size (W x H x D) | 5x5x9 |
| Runs | Large Chemical Reactor (482 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:inert_machine_casing" /> | 106 |
| <ItemLink id="gtceu:laminated_glass" /> | 48 |
| <ItemLink id="gtceu:cupronickel_coil_block" /> | 14 |
| <ItemLink id="gtceu:ptfe_pipe_casing" /> | 7 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:iv_parallel_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtca:mega_lcr" limit="1" fallbackText="See JEI for the controller recipe." />
