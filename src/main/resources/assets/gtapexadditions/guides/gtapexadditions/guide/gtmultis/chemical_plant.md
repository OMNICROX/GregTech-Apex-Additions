---
navigation:
  title: "Chemical Plant"
  parent: gtmultis/gtmultis-index.md
  position: 32
  icon: gtna:chemical_plant
item_ids:
- gtna:chemical_plant
---

# Chemical Plant

<Multiblock id="gtna:chemical_plant" />

**Unlocks:** IV

The **Chemical Plant** (GTNA, ported from GTNH) runs **Large Chemical Reactor** recipes with a Parallel Hatch and
**perfect overclocks**.

* Every coil tier above Cupronickel cuts energy and duration by 5%.
* The Parallel Hatch multiplies the batch; the controller shows the current multipliers.
* GTNH's catalyst hatch is not part of this port.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV to UEV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 4 different items); fluids in through **Input Hatches** (up to 5 fluids per recipe); products out through **Output Buses**; fluid products out through **Output Hatches** (up to 3). With this many ingredients an ME Input Bus / Hatch or an ME Pattern Buffer saves a lot of piping.
4. **Set the programmed circuit.** Most of its recipes (223 of 482) are picked by a [programmed circuit](../gregtech/programmed-circuits.md): set it in the input bus's circuit slot; JEI shows the number for each recipe.
5. **Optional: a Parallel Hatch** runs several recipes at once; see [Parallels](../gregtech/oc/parallels.md).
6. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
7. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* In the world of chemistry, every molecule tells its own story
* The chairman holds an electron microscope, attempting to unravel the secrets of elements
* But his subordinates know he's just posing for the camera
* - Coil Efficiency Bonus
* ∘ Each coil tier above Cupronickel, Reduces energy consumption and duration by 5%
* - Running Requirements
* ∘ Parallel Control Hatch sets the batch size
* ∘ Perfect overclock: duration is divided by 4 per voltage tier
* - Recipes Type : Large Chemical Reactor
* Source: GregTech Odyssey (GTO)

| | |
|---|---|
| Size (W x H x D) | 5x5x5 |
| Runs | Large Chemical Reactor (482 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:inert_machine_casing" /> | 66 |
| <ItemLink id="gtceu:cupronickel_coil_block" /> | 15 |
| <ItemLink id="gtceu:ptfe_pipe_casing" /> | 12 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:iv_parallel_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:chemical_plant" limit="1" fallbackText="See JEI for the controller recipe." />
