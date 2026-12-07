---
navigation:
  title: "Evaporation Plant"
  parent: addons/gtna/gtna-index.md
  position: 15
  icon: gtna:evaporation_plant
item_ids:
- gtna:evaporation_plant
---

# Evaporation Plant

<Multiblock id="gtna:evaporation_plant" />

**From:** GTNA

**Runs:** Evaporation

## What it does

* Main Function: Evaporates brine and other fluids in a tall processing tower.
* The stainless tower accepts up to 5 repeated evaporation stages.
* Base: exactly one non-steam fluid input hatch (any tier) and 1–2 energy input hatches. Each tower stage accepts one fluid output hatch.
* Auxiliary Module: Titanium tower enables Parallel and Accelerate hatches.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network. It has 2 shapes (sizes or variants): the shape button flips through them.
2. **Power it.** Its recipes run from **LV to HV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** fluids in through **Input Hatches** (up to 1 fluid per recipe); fluid products out through **Output Hatches**.
4. **Muffler:** its muffler hatch must face open air (nothing in front of it), or the machine stops.
5. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* - Main Function
* ∘ Evaporates brine and other fluids in up to five tower stages
* - Running Requirements
* ∘ The base requires one non-steam fluid input; each stage has a fluid output
* ∘ The auxiliary tower accepts Parallel and Accelerate Hatches in its stainless evaporation casings or exposed titanium shell
* ∘ An IV Parallel Hatch provides 4 parallel recipes
* - Recipes Type : Evaporation
* Source: GregTech Odyssey (GTO)
* - Auxiliary Module: ✔
* Allows the expansion of structures to improve machine efficiency.
* Expansion structures can install additional hatches to bring additional bonuses.
* Hatch types unlocked by installing auxiliary modules : Parallel Hatch, Accelerate Hatch

| | |
|---|---|
| Size (W x H x D) | 3x8x3 up to 7x5x5 |
| Shapes | 2 (sizes or variants: the shape button in the 3D view switches) |
| Runs | Evaporation (2 recipes) |

**Blocks (smallest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtna:stainless_evaporation_casing" /> | 55 |
| <ItemLink id="gtceu:aluminium_frame" /> | 4 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1

**Blocks (largest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:stable_machine_casing" /> | 62 |
| <ItemLink id="gtna:stainless_evaporation_casing" /> | 21 |
| <ItemLink id="gtceu:titanium_pipe_casing" /> | 8 |
| <ItemLink id="gtceu:titanium_firebox_casing" /> | 6 |
| <ItemLink id="gtceu:aluminium_frame" /> | 2 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:iv_muffler_hatch" /> x2

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:evaporation_plant" limit="1" fallbackText="See JEI for the controller recipe." />
