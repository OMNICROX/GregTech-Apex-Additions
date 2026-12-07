---
navigation:
  title: "Cold Ice Freezer"
  parent: addons/gtna/gtna-index.md
  position: 6
  icon: gtna:cold_ice_freezer
item_ids:
- gtna:cold_ice_freezer
---

# Cold Ice Freezer

<Multiblock id="gtna:cold_ice_freezer" />

**From:** GTNA

**Runs:** Vacuum Freezer, Atomization Condensation

## What it does

* Main Function: Runs Vacuum Freezer recipes in up to 64 parallel at half duration.
* Consumes liquid Ice when a recipe starts and every second while working.
* Liquid Ice upkeep is 2^(voltage tier - 2) × 10 mB per payment.
* The base structure only runs Vacuum Freezer recipes; the Naquadah Alloy auxiliary tower unlocks the Atomization Condensation recipes plus one Accelerate Hatch and up to six extra Energy Hatches.

> A liquid ice leak led to the discovery of this cryogenic machine. The ice reacted with the aluminium frame to create a stable superconducting space. Tungsten steel pipes circulate the cold in a vortex and freeze 64 samples at once. The employee behind the accident vanished, but the chairman treasures the machine.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network. It has 2 shapes (sizes or variants): the shape button flips through them.
2. **Power it.** Its recipes run from **LV to UXV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses**; fluids in through **Input Hatches** (up to 3 fluids per recipe); products out through **Output Buses**; fluid products out through **Output Hatches** (up to 3).
4. Some recipes (130) need a [programmed circuit](../../gregtech/programmed-circuits.md): JEI shows the number.
5. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
6. **Muffler:** its muffler hatch must face open air (nothing in front of it), or the machine stops.
7. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* A liquid ice leak accident unexpectedly led to the birth of this cryogenic device
* Liquid ice seems to have reacted strangely with the aluminum frame of the cryo control room, apparently creating a stable superconducting environment
* Tungsten steel pipes' high thermal conductivity creates vortex circulation, freezing 64 samples in one rotation cycle
* The employee responsible for the accident has disappeared, but the chairman treasures this machine like a precious jewel
* - Running Requirements
* ∘ Requires to provide  2^(Voltage tier - 2 ) * 10mb/s of Liquid Ice
* # Consumes Liquid Ice once immediately when the recipe starts
* - Time Cost Multiply : 0.5
* - Parallel Number : 64
* - Recipes Type : Vacuum Freezer, Atomization Condensation
* Source: GregTech Odyssey (GTO)
* - Auxiliary Module: ✔
* Allows the expansion of structures to improve machine efficiency.
* Expansion structures can install additional hatches to bring additional bonuses.

| | |
|---|---|
| Size (W x H x D) | 5x5x9 up to 7x7x9 |
| Shapes | 2 (sizes or variants: the shape button in the 3D view switches) |
| Runs | Vacuum Freezer (224 recipes), Atomization Condensation (357 recipes) |

**Blocks (smallest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:frostproof_machine_casing" /> | 75 |
| <ItemLink id="gtna:cold_ice_casing" /> | 48 |
| <ItemLink id="gtceu:aluminium_frame" /> | 24 |
| <ItemLink id="gtceu:tungstensteel_pipe_casing" /> | 12 |
| <ItemLink id="gtceu:tempered_glass" /> | 6 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:iv_muffler_hatch" /> x2, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1

**Blocks (largest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtna:cold_ice_casing" /> | 98 |
| <ItemLink id="gtna:naquadah_alloy_casing" /> | 24 |
| <ItemLink id="gtceu:frostproof_machine_casing" /> | 18 |
| <ItemLink id="gtceu:tungstensteel_pipe_casing" /> | 18 |
| <ItemLink id="gtceu:naquadah_frame" /> | 18 |
| <ItemLink id="gtceu:heat_vent" /> | 6 |

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:cold_ice_freezer" limit="1" fallbackText="See JEI for the controller recipe." />
