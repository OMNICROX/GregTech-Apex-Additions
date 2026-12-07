---
navigation:
  title: "Tegmark® Forge"
  parent: addons/gtca/gtca-index.md
  position: 33
  icon: gtca:tegmark_forge
item_ids:
- gtca:tegmark_forge
---

# Tegmark® Forge

<Multiblock id="gtca:tegmark_forge" />

**From:** GTCA

**Runs:** Tegmark® Forge

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **ZPM**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 7 different items); fluids in through **Input Hatches** (up to 1 fluid per recipe); products out through **Output Buses**.
4. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
5. **Data:** it reads research data (data sticks / orbs in a data access hatch) or computation (CWU from an HPCA or data bank network), as its recipes say.
6. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Available Recipe Types: Tegmark Forge
* Protons goes BRRRRRR
* Allows the creation of ethereal materials by combining protons, electrons and protons in the right ratio. Accepts only 2 Energy Hatches, 8 ULV Buses, 2 Fluid Hatches.

| | |
|---|---|
| Size (W x H x D) | 29x7x24 |
| Runs | Tegmark® Forge (3 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtca:p_n_casing" /> | 337 |
| <ItemLink id="gtca:u_i_casing" /> | 140 |
| <ItemLink id="gtca:mar_ce_m_200_frame" /> | 128 |
| <ItemLink id="gtca:p_n_e_capacitor" /> | 96 |
| <ItemLink id="gtca:borsilicate_reinforced_iridium_glass" /> | 84 |
| <ItemLink id="gtca:p_n_e_laser_activator" /> | 64 |
| <ItemLink id="gtca:stabilized_transmutation_core" /> | 32 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_bus" /> x8, <ItemLink id="gtceu:ulv_input_hatch" /> x2, <ItemLink id="gtceu:basic_data_access_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtca:tegmark_forge" limit="1" fallbackText="See JEI for the controller recipe." />
