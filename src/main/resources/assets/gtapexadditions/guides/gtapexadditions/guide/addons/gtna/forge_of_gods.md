---
navigation:
  title: "Forge of the Gods"
  parent: addons/gtna/gtna-index.md
  position: 18
  icon: gtna:forge_of_gods
item_ids:
- gtna:forge_of_gods
---

# Forge of the Gods

<Multiblock id="gtna:forge_of_gods" />

**From:** GTNA

## What it does

* Machine Type: Stellar Forge
* Also known as Godforge or Gorge for short
* various processing speed bonuses. These upgrades can be unlocked by reaching
* certain milestones and/or spending materials
* Clicking on the logo in the controller gui opens an extensive information window,
* explaining everything there is to know about this multiblock
* A massive structure harnessing the thermal, gravitational and
* kinetic energy of a stabilized neutron star for material processing
* This multiblock can house up to 16 modules which utilize the star to energize materials
* to varying degrees, ranging from regular smelting to matter degeneration
* EU requirements for all modules are handled via wireless energy directly
* This multiblock has an extensive upgrade tree which influences all of its functions,
* such as unlocking new module types, increasing heat levels and granting

## How the Forge of the Gods works

If you played GT New Horizons: this is the same Godforge, with the same upgrade tree, milestones and modules.
It is the biggest machine in the pack and nothing about it is automatic, so here is all of it, in order.

The controller GUI has a **logo button** that opens the Forge's own manual, and a button for the **upgrade tree**,
**milestones**, **fuel configuration** and **statistics**. Use them; this page explains what they mean.

### 1. Build the ring and the modules

The Forge is a ring structure around a neutron star. It does nothing itself: the work is done by **modules**, separate
multiblocks built into the ring at their marked spots (use the 3D view above and the hatch button to find them):

| Module | What it does | Base parallel | Unlocked by |
|---|---|---|---|
| [Helioflare Power Forge](godforge_smelting_module.md) | Blast furnace beyond the Exothermic Hearth, plus a Furnace Mode (a huge multi smelter) | 1024 | available from the start |
| [Helioflux Melting Core](godforge_molten_module.md) | Blast furnace recipes that come out **molten** | 512 | *Fluid Dynamics Integration Module* |
| [Heliothermal Plasma Fabricator](godforge_plasma_module.md) | Turns materials straight into plasma (fusion tier and step limits) | | *Gravitational Plasma Containment Inductor* |
| [Heliofusion Exoticizer](godforge_exotic_module.md) | Quark-Gluon Plasma, later Magmatter | 64 | *Quark-Gluon Plasma Isolation Unit* |

All modules take their power **wirelessly** from the Forge; they have no energy hatches. Once built they connect
by themselves (or press the refresh button in the Forge's GUI).

### 2. Start the star: Star Fuel, then liquid fuel

Forming the structure is not enough. Put **Star Fuel** (the item) in an input bus: the Forge eats it until it has
enough to ignite, which depends on the fuel factor you set (Star Fuel needed = factor x 25 x 1.2^factor). Once lit,
the Forge turns that into stored Stellar Fuel and from then on burns one of three **liquid fuels**, picked in the fuel
menu:

* Dimensionally Transcendent Residue (factor x 300 x 1.15^factor per second)
* Condensed Raw Stellar Plasma Mixture (factor x 2 x 1.08^factor per second)
* Magnetohydrodynamically Constrained Star Matter (factor / 25 per second)

If the input hatch runs dry, stored fuel drains and at zero the Forge goes back to "off" and needs Star Fuel again.
**Battery Charging** doubles fuel use but banks half of it, a buffer for when supply hiccups.

The **fuel factor** is the main dial: it sets fuel use and the Forge's **heat** (heat = log1.5(factor) x 1000 + 12,601 K).
It starts capped at 5; upgrades raise the cap.

### 3. Earn Graviton Shards (milestones)

Upgrades cost **Graviton Shards**, and shards come from **milestones**: four counters, seven tiers each. Tier 1 gives 1
shard, tier 2 gives 2, and so on.

| Milestone | Counts | Tier 1 at | Each tier after |
|---|---|---|---|
| Charge | EU used by all modules | 1e15 EU | x9 |
| Conversion | recipes processed (not furnace mode) | 10 million | x4 |
| Catalyst | Stellar Fuel units burned | 10,000 | x3 |
| Composition | the structure: one level per unique module type, and more for extra modules | | |

When all four reach tier 7, **inversion** starts: milestones keep going forever (linear instead of exponential) and
keep paying shards.

### 4. Spend them in the upgrade tree

Each upgrade needs the one before it and enough shards; some also need materials (a window shows what to insert).
The tree in order of what matters most:

* **Forge of the Gods** (the first node): 8 module slots, 1 ring, the Power Forge, 2 billion EU/t, 15,000 K bonus cap.
* Speed and parallel: *Improved Gravitational Convection Coils* (heat makes recipes faster), *Superluminal
  Amplifier* (parallel from fuel), *Closed Timelike Curve Disruption Device* (x2 parallel), *Extreme Pulsar Exposure
  Chambers* (parallel from heat), *Parity of Singularity* (parallel from upgrades bought).
* Fuel and heat: *Spacetime Topology Expansion Modulator* (fuel x0.8), *Cosmic Fuel Chamber Expansion* (fuel cap
  x1.2), *Graviton Entanglement Modulator* (+1 fuel cap per upgrade), *Singularity Exposure Fuel Compression Process*
  (better heat formula), *Transfinite Stellar Existence* (uncaps fuel).
* Power: *Graviton-Induced Superconductivity System* (+voltage from fuel), *Null-Gravity Modulation Sheath* (x4
  voltage per ring), *The Boundless Flow* (uncaps voltage; set it in each module).
* Modules: *Fluid Dynamics Integration Module* (Melting Core), *Gravitational Plasma Containment Inductor* (Plasma
  Fabricator, 1-step plasmas up to T3 fusion), *Temporal Plasma Transformation Process* (multi-step plasmas),
  *Synthetic Element Decay Stabilization* (T5 plasmas), *Quark-Gluon Plasma Isolation Unit* (Exoticizer),
  *Effortless Existence* (Magmatter and exotic plasmas).

### 5. The rings grow with the upgrades

This is the part GTNH players remember: the Forge gets **bigger as you upgrade it**.

* You start with **one ring** and 8 module slots.
* *Cosmically Duplicate* lets you **build the second ring**: 4 more module slots.
* *Orion's Arm Genesis Schema*, the last upgrade, lets you **build the third ring**: 4 more module slots (16 in all)
  and Graviton Shard ejection and injection.

Build each new ring once its upgrade is bought; the controller shows the number of active rings, and the module
slots on the new ring connect like the first ones.

### 6. The Exoticizer's automation puzzle

The Heliofusion Exoticizer works backwards: at the start of a cycle it **outputs** materials and waits for you to send
back the matching inputs. In Quark-Gluon Plasma mode it outputs up to 7 fluids and dusts, and wants their **plasmas**
back (a bucket of plasma per L of fluid, nine ingots' worth per dust). In Magmatter mode it outputs Tachyon Rich
Temporal Fluid, Spatially Enlarged Fluid and a dust, and wants those fluids plus that much plasma back. Keep **two
Exoticizers**, one locked to each mode, and loop their outputs through Plasma Fabricators with an ME setup.

## Reference

| | |
|---|---|
| Size (W x H x D) | 127x29x187 |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtna:transcendentally_amplified_magnetic_confinement_casing" /> | 3949 |
| <ItemLink id="gtna:singularity_reinforced_stellar_shielding_casing" /> | 2816 |
| <ItemLink id="gtna:remote_graviton_flow_modulator" /> | 345 |
| <ItemLink id="gtna:celestial_matter_guidance_casing" /> | 272 |
| <ItemLink id="gtna:boundless_gravitationally_severed_structure_casing" /> | 130 |
| <ItemLink id="gtna:stellar_energy_siphon_casing" /> | 36 |
| <ItemLink id="gtna:spatially_transcendent_gravitational_lens" /> | 9 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:ulv_output_bus" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:forge_of_gods" limit="1" fallbackText="See JEI for the controller recipe." />
