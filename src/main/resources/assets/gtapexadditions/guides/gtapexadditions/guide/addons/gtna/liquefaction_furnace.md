---
navigation:
  title: "Liquefaction Furnace"
  parent: addons/gtna/gtna-index.md
  position: 36
  icon: gtna:liquefaction_furnace
item_ids:
- gtna:liquefaction_furnace
---

# Liquefaction Furnace

<Multiblock id="gtna:liquefaction_furnace" />

**From:** GTNA

**Runs:** Liquefaction Furnace

## What it does

* Main Function: Melts items into fluids using the heat of its coils.
* The recipe's temperature sets the minimum coil tier, like the EBF.
* Attach the stainless-steel extension tower to add Parallel and Accelerate hatches.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network. It has 2 shapes (sizes or variants): the shape button flips through them.
2. **Power it.** Its recipes run from **LV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses**; fluid products out through **Output Hatches**.
4. **Coils set the heat.** Its hottest recipe needs **13,080 K**. Better coils unlock hotter recipes and run cooler ones faster; see [EBF and coils](../../gregtech/ebf-and-coils.md).
5. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
6. **Muffler:** its muffler hatch must face open air (nothing in front of it), or the machine stops.
7. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* - Running Requirements
* ∘ Melts items into fluids when the coils meet the recipe temperature
* ∘ The stainless-steel extension tower accepts Parallel and Accelerate Hatches
* - Recipes Type : Liquefaction
* Source: GregTech Odyssey (GTO)
* - Auxiliary Module: ✔
* Allows the expansion of structures to improve machine efficiency.
* Expansion structures can install additional hatches to bring additional bonuses.
* Hatch types unlocked by installing auxiliary modules : Parallel Hatch, Accelerate Hatch

| | |
|---|---|
| Size (W x H x D) | 5x3x5 up to 7x3x7 |
| Shapes | 2 (sizes or variants: the shape button in the 3D view switches) |
| Runs | Liquefaction (3504 recipes) |

**Blocks (smallest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:heatproof_machine_casing" /> | 32 |
| <ItemLink id="gtceu:cupronickel_coil_block" /> | 16 |
| <ItemLink id="gtceu:solid_machine_casing" /> | 8 |
| <ItemLink id="gtceu:steel_pipe_casing" /> | 1 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:iv_muffler_hatch" /> x1

**Blocks (largest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:stainless_steel_turbine_casing" /> | 28 |
| <ItemLink id="gtceu:heatproof_machine_casing" /> | 18 |
| <ItemLink id="gtceu:clean_machine_casing" /> | 12 |
| <ItemLink id="gtceu:stainless_steel_frame" /> | 6 |
| <ItemLink id="gtceu:titanium_pipe_casing" /> | 2 |
| <ItemLink id="gtceu:stainless_steel_gearbox" /> | 2 |

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:liquefaction_furnace" limit="1" fallbackText="See JEI for the controller recipe." />
