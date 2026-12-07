---
navigation:
  title: "Heliothermal Plasma Fabricator"
  parent: addons/gtna/gtna-index.md
  position: 24
  icon: gtna:godforge_plasma_module
item_ids:
- gtna:godforge_plasma_module
---

# Heliothermal Plasma Fabricator

<Multiblock id="gtna:godforge_plasma_module" />

**From:** GTNA

**Runs:** Godforge Plasma

## What it does

* Machine Type: Plasma Fabricator
* This is a module of the Godforge
* Must be part of a Godforge to function
* Used for extreme temperature matter ionization
* The third module of the Godforge, this module infuses materials with extreme amounts
* of heat, ionizing and turning them into plasma directly. Not all plasmas can be produced
* right away, some of them require certain upgrades to be unlocked
* This module is specialized towards energy and overclock efficiency

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **UXV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses**; fluids in through **Input Hatches** (up to 1 fluid per recipe); fluid products out through **Output Hatches**.
4. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

| | |
|---|---|
| Size (W x H x D) | 7x7x13 |
| Runs | Godforge Plasma (159 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtna:singularity_reinforced_stellar_shielding_casing" /> | 36 |
| <ItemLink id="gtna:transcendentally_amplified_magnetic_confinement_casing" /> | 21 |
| <ItemLink id="gtna:boundless_gravitationally_severed_structure_casing" /> | 20 |
| <ItemLink id="gtna:harmonic_phonon_transmission_conduit" /> | 5 |
| <ItemLink id="gtna:celestial_matter_guidance_casing" /> | 5 |
| <ItemLink id="gtna:stellar_energy_siphon_casing" /> | 1 |

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:godforge_plasma_module" limit="1" fallbackText="See JEI for the controller recipe." />
