---
navigation:
  title: "Advanced Fusion Reactor MK-I"
  parent: addons/gtna/gtna-index.md
  position: 0
  icon: gtna:advanced_fusion_reactor
item_ids:
- gtna:advanced_fusion_reactor
---

# Advanced Fusion Reactor MK-I

<Multiblock id="gtna:advanced_fusion_reactor" />

**From:** GTNA

**Runs:** Fusion Reactor

## What it does

* Runs every Fusion Reactor recipe with Parallel, Accelerate, Thread and Overclock hatches.
* Starts at LuV; each extension structure built in order raises the tier by one, up to UEV.
* Energy buffer: energy inputs × 2^(tier − LuV) × 10,000,000 EU; a recipe needs its start energy to fit.
* Accepts up to 16 laser and 16 energy (including wireless) hatches.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network. It has 6 shapes (sizes or variants): the shape button flips through them.
2. **Power it.** Its recipes run from **IV to UEV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** fluids in through **Input Hatches** (up to 2 fluids per recipe); fluid products out through **Output Hatches**.
4. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* It simulates the eternal light
* Plasma spins at light speed within magnetic constraints recreating cosmic creation energy density
* Deuterium-tritium fusion generates enough energy to power entire cities yet remains silent as a sleeping infant
* Reactor core exceeds 100 million degrees Celsius humanity's closest creation to a star
* Millions of fusion reactions per second prove civilization's technological pinnacle to the cosmos
* Imprisoning stellar power within steel civilization
* - Main Function
* # There are two types of modules: high-energy modules and overclock modules
* ∘ For each additional high-energy module installed, the reactor's heat capacity is doubled
* ∘ High-energy modules must be installed in order and the same module cannot be installed repeatedly
* ∘ High-energy modules can increase heat capacity a total of four times
* ∘ Overclock modules allow the installation of Overclock/Thread Hatches
* ∘ Only one overclock module is allowed to be installed
* # If a high-energy module conflicts with the overclock module, install the high-energy module first

| | |
|---|---|
| Size (W x H x D) | 39x17x39 up to 41x15x19 |
| Shapes | 6 (sizes or variants: the shape button in the 3D view switches) |
| Runs | Fusion Reactor (62 recipes) |

**Blocks (smallest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:fusion_casing" /> | 1534 |
| <ItemLink id="gtna:pbi_radiation_resistant_mechanical_enclosure" /> | 1012 |
| <ItemLink id="gtna:strengthen_the_base_block" /> | 940 |
| <ItemLink id="gtceu:nonconducting_casing" /> | 819 |
| <ItemLink id="gtna:improved_superconductor_coil" /> | 584 |
| <ItemLink id="gtna:fission_reactor_casing" /> | 584 |
| <ItemLink id="gtna:high_strength_concrete" /> | 396 |
| <ItemLink id="gtceu:naquadah_alloy_frame" /> | 237 |
| <ItemLink id="gtceu:tungsten_frame" /> | 164 |
| <ItemLink id="gtceu:fusion_glass" /> | 80 |
| <ItemLink id="gtceu:electrolytic_cell" /> | 60 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtmthings:iv_256a_wireless_laser_target_hatch" /> x16, <ItemLink id="gtceu:ulv_input_hatch" /> x16, <ItemLink id="gtceu:ulv_output_hatch" /> x16

**Blocks (largest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:computer_casing" /> | 237 |
| <ItemLink id="gtceu:nonconducting_casing" /> | 168 |
| <ItemLink id="gtceu:high_power_casing" /> | 96 |
| <ItemLink id="gtceu:palladium_substation" /> | 84 |
| <ItemLink id="gtceu:fusion_casing" /> | 79 |
| <ItemLink id="gtna:machining_control_casing_mk2" /> | 57 |
| <ItemLink id="gtceu:computer_heat_vent" /> | 32 |
| <ItemLink id="gtceu:tritanium_frame" /> | 15 |

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:advanced_fusion_reactor" limit="1" fallbackText="See JEI for the controller recipe." />
