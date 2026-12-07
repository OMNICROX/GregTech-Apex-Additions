---
navigation:
  title: "Industrial Flotation Cell"
  parent: addons/gtna/gtna-index.md
  position: 28
  icon: gtna:industrial_flotation_cell
item_ids:
- gtna:industrial_flotation_cell
---

# Industrial Flotation Cell

<Multiblock id="gtna:industrial_flotation_cell" />

**From:** GTNA

**Runs:** Flotating Beneficiation

## What it does

* Main Function: Froth-floats a MILLED ore with an ethylxanthate reagent and turpentine into an ore foam with a perfect overclock.
* Inputs: 32 ethylxanthate dust (sodium or potassium), 64 Milled ore and turpentine; output: 1000 mB of the matching ore foam.
* Milled ore comes from the ISA Mill; a Parallel Hatch multiplies the batch. Each recipe runs at its own Voltage tier.
* GTO's metal-compound-particle recipe is not ported (it needs GTO space-era materials), so only the twelve ore foams are available.

> The Isa U-276 ore separator is a mature purification machine. Pine oil flotation leaves the workshop smelling of essential balm. At least mosquitoes rarely bite anyone working here. Safety first; stay alert around the machinery!

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **IV to UV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 2 different items); fluids in through **Input Hatches** (up to 1 fluid per recipe); fluid products out through **Output Hatches**.
4. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
5. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* As a general purification process this Isa U-276 ore separator has become quite mature
* Using pine oil flotation the workshop always smells like essential balm
* Regardless working here does mean fewer mosquito bites
* Tips: Safe production, alarm ringing!
* Industrial Flotation Mining Pool
* - Running Requirements
* ∘ Consumes Milled ore, ethylxanthate and turpentine to produce matching ore foam
* ∘ Parallel Control Hatch sets the batch size
* ∘ Perfect overclock: duration is divided by 4 per voltage tier
* - Recipes Type : Flotating Beneficiation
* Source: GregTech Odyssey (GTO)

| | |
|---|---|
| Size (W x H x D) | 7x9x7 |
| Runs | Flotating Beneficiation (12 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtna:hastelloy_n_75_casing" /> | 60 |
| <ItemLink id="gtna:flotation_cell" /> | 48 |
| <ItemLink id="gtna:hastelloy_n_75_gearbox" /> | 13 |
| <ItemLink id="gtna:hastelloy_n_75_pipe" /> | 6 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:industrial_flotation_cell" limit="1" fallbackText="See JEI for the controller recipe." />
