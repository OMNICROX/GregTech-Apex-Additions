---
navigation:
  title: "Water Purification Plant"
  parent: multiblocks/multiblocks-index.md
  position: 63
  icon: gtapexadditions:purification_plant
categories:
- processing
item_ids:
- gtapexadditions:purification_plant
- gtapexadditions:purification_unit_clarifier
- gtapexadditions:purification_unit_ozonation
- gtapexadditions:purification_unit_flocculation
- gtapexadditions:purification_unit_ph_adjustment
- gtapexadditions:purification_unit_plasma_heater
- gtapexadditions:purification_unit_uv_treatment
- gtapexadditions:purification_unit_degasser
- gtapexadditions:purification_unit_baryonic_perfection
---

# Water Purification Plant

<Multiblock id="gtapexadditions:purification_plant" />

**Tier:** UV · **Kind:** Processing · **From:** GT5-Unofficial

Main controller for the eight purification units (clarifier, ozonation, flocculation, pH adjustment, plasma heater, UV treatment, degasser, baryonic perfection). Every unit within 32 blocks links to it; each makes the next grade of purified water.

## Building it

In the 3D view, left drag rotates, the scroll wheel zooms and right or middle drag pans; right-click a block to see what
that spot accepts. The buttons beside it zoom, reset the view, switch between shapes, show where hatches can go and
list every block you need; the sliders under it pick a tier or show one layer at a time. The
[Multiblock Configurator](../items/structure-upgrader.md) builds it for you.

## How the Purification Plant works

Purified water (grades 1 to 8) is a GT New Horizons line: each grade is made by its own **purification unit** from
the grade below it, and a single **Water Purification Plant** powers them all.

### 1. The plant

Build the plant and give it **energy hatches**: it is the only thing that takes power. Every unit within **32
blocks** of it links on its own and draws from the plant's power. Units have no energy hatches.

### 2. The eight units

| Grade | Unit | What it uses (per cycle) | Chance |
|---|---|---|---|
| 1 | Clarifier | Activated Carbon Filter Mesh (one per cycle) | 70% |
| 2 | Ozonation | Ozone: 128k / 256k / 512k / 1M L | 20 / 40 / 60 / 80% |
| 3 | Flocculation | 100k L Polyaluminium Chloride | 90% (10% without) |
| 4 | pH Adjustment | Sodium Hydroxide and Hydrochloric Acid to balance it | 95% |
| 5 | Plasma Heater | Helium Plasma to heat, Liquid Helium to cool | 95% |
| 6 | UV Treatment | all 9 purification lenses in an input bus (not used up) | 95% |
| 7 | Degasser | noble gases and a superconductor | 95% |
| 8 | Baryonic Perfection | Quark Creation Catalysts and Molten Neutronium | 95% |

Each unit takes the previous grade's water (grade 1 takes plain water) through an input hatch and outputs its own
grade through an output hatch. JEI's pages for each grade show the exact amounts.

### 3. Things to know

* The **chance** is for the water output: a failed cycle uses the inputs and gives no water. Plan for it, or loop the
  failures' byproducts back.
* **Water boost:** keep a little of the **next** grade of water in a unit's input hatch: it uses 10% of the input
  amount of it and gets **+15% chance** (grades 1 to 7).
* Every unit runs up to **64 parallels**.
* Want it simpler? The [Super Water Purifier](super_water_purifier.md) (UHV) makes every grade in one machine.

## Reference

### Water Purification Plant

From the controller's tooltip:

* Machine Type: Water Purification Plant
* Main controller for the purification units
* Every purification unit within 32 blocks links to it automatically
* Powers all linked units from its own energy hatches
* Purified water grades 1-8 are made in the eight units
* Ported from GT New Horizons

| | |
|---|---|
| Size (W x H x D) | 7x9x8 |
| Runs | Water Purification Plant |

**Blocks**

| Block | Count |
|---|---|
| **Reinforced Sterile Water Plant Casing** | 77 |
| **Industrial Water Plant Casing** | 72 |
| **Industrial Strength Concrete** | 56 |
| <ItemLink id="gtceu:tungsten_frame" /> | 30 |
| <ItemLink id="gtapexadditions:borosilicate_glass" /> | 6 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Clarifier Purification Unit

From the controller's tooltip:

* Machine Type: Purification Unit (Grade 1)
* Filters water through Activated Carbon Filter Meshes (used up 1 per cycle)
* Base success chance 70%
* Must be within 32 blocks of a Water Purification Plant, which powers it
* Water boost: keep some Grade 2 water in the input for +15% success
* Up to 64 parallels
* Ported from GT New Horizons

| | |
|---|---|
| Size (W x H x D) | 11x4x12 |
| Runs | Purification: Clarifier (1 recipes) |

**Blocks**

| Block | Count |
|---|---|
| **Reinforced Sterile Water Plant Casing** | 129 |
| <ItemLink id="gtceu:assembly_line_grating" /> | 21 |
| <ItemLink id="gtceu:iridium_frame" /> | 12 |
| <ItemLink id="gtceu:steel_frame" /> | 12 |
| <ItemLink id="gtceu:ptfe_pipe_casing" /> | 3 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:ulv_output_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Ozonation Purification Unit

From the controller's tooltip:

* Machine Type: Purification Unit (Grade 2)
* Uses Ozone: 128k / 256k / 512k / 1M L per cycle for 20 / 40 / 60 / 80%
* Must be within 32 blocks of a Water Purification Plant, which powers it
* Water boost: keep some Grade 3 water in the input for +15% success
* Up to 64 parallels
* Ported from GT New Horizons

| | |
|---|---|
| Size (W x H x D) | 9x10x5 |
| Runs | Purification: Ozonation (4 recipes) |

**Blocks**

| Block | Count |
|---|---|
| **Ozonation Casing** | 100 |
| **High Pressure Resistant Casing** | 28 |
| <ItemLink id="gtapexadditions:borosilicate_glass" /> | 9 |
| <ItemLink id="gtceu:tungsten_steel_frame" /> | 6 |
| <ItemLink id="gtceu:ptfe_pipe_casing" /> | 3 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:ulv_output_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Flocculation Purification Unit

From the controller's tooltip:

* Machine Type: Purification Unit (Grade 3)
* Uses 100k L Polyaluminium Chloride per cycle for 90% (10% without)
* Must be within 32 blocks of a Water Purification Plant, which powers it
* Water boost: keep some Grade 4 water in the input for +15% success
* Up to 64 parallels
* Ported from GT New Horizons

| | |
|---|---|
| Size (W x H x D) | 9x5x8 |
| Runs | Purification: Flocculation (2 recipes) |

**Blocks**

| Block | Count |
|---|---|
| **Reinforced Sterile Water Plant Casing (Flocculation)** | 63 |
| **Industrial Water Plant Casing** | 30 |
| **Reinforced Sterile Water Plant Casing** | 16 |
| <ItemLink id="gtceu:neutronium_frame" /> | 12 |
| <ItemLink id="gtceu:assembly_line_grating" /> | 9 |
| <ItemLink id="gtapexadditions:borosilicate_glass" /> | 6 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### pH Neutralization Purification Unit

From the controller's tooltip:

* Machine Type: Purification Unit (Grade 4)
* Balances the water with Sodium Hydroxide and Hydrochloric Acid for 95%
* Must be within 32 blocks of a Water Purification Plant, which powers it
* Water boost: keep some Grade 5 water in the input for +15% success
* Up to 64 parallels
* Ported from GT New Horizons

| | |
|---|---|
| Size (W x H x D) | 15x6x5 |
| Runs | Purification: pH Adjustment (1 recipes) |

**Blocks**

| Block | Count |
|---|---|
| **Extreme Corrosion Resistant Casing** | 134 |
| <ItemLink id="gtceu:naquadah_alloy_frame" /> | 48 |
| **Naquadah Reinforced Water Plant Casing** | 19 |
| **pH-Resistant Glass** | 18 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Extreme Temperature Fluctuation Purification Unit

From the controller's tooltip:

* Machine Type: Purification Unit (Grade 5)
* Heats with Helium Plasma and cools with Liquid Helium for 95%
* Must be within 32 blocks of a Water Purification Plant, which powers it
* Water boost: keep some Grade 6 water in the input for +15% success
* Up to 64 parallels
* Ported from GT New Horizons

| | |
|---|---|
| Size (W x H x D) | 23x15x15 |
| Runs | Purification: Extreme Temperature Fluctuation (1 recipes) |

**Blocks**

| Block | Count |
|---|---|
| **Reinforced Sterile Water Plant Casing** | 673 |
| <ItemLink id="gtapexadditions:borosilicate_glass" /> | 64 |
| **Plasma Heating Casing** | 54 |
| <ItemLink id="gtceu:naquadah_alloy_frame" /> | 40 |
| <ItemLink id="gtceu:superconducting_coil" /> | 9 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### High Energy Laser Purification Unit

From the controller's tooltip:

* Machine Type: Purification Unit (Grade 6)
* Needs all 9 purification lenses in an input bus (not used up) for 95%
* Must be within 32 blocks of a Water Purification Plant, which powers it
* Water boost: keep some Grade 7 water in the input for +15% success
* Up to 64 parallels
* Ported from GT New Horizons

| | |
|---|---|
| Size (W x H x D) | 13x9x9 |
| Runs | Purification: High Energy Laser Purification (1 recipes) |

**Blocks**

| Block | Count |
|---|---|
| **Naquadria-Reinforced Water Plant Casing** | 155 |
| **Neutronium-Coated UV-Resistant Glass** | 144 |
| <ItemLink id="gtceu:tritanium_frame" /> | 56 |
| **UV Backlight Sterilizer Casing** | 29 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:ulv_output_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Residual Decontaminant Degasser Purification Unit

From the controller's tooltip:

* Machine Type: Purification Unit (Grade 7)
* Flushes out residual gases with noble gases and a superconductor for 95%
* Must be within 32 blocks of a Water Purification Plant, which powers it
* Water boost: keep some Grade 8 water in the input for +15% success
* Up to 64 parallels
* Ported from GT New Horizons

| | |
|---|---|
| Size (W x H x D) | 17x25x17 |
| Runs | Purification: Residual Decontaminant Degasser (1 recipes) |

**Blocks**

| Block | Count |
|---|---|
| **Plasma Heating Casing** | 801 |
| **Omni-Purpose Infinity Fused Glass** | 621 |
| <ItemLink id="gtceu:neutronium_frame" /> | 124 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Absolute Baryonic Perfection Purification Unit

From the controller's tooltip:

* Machine Type: Purification Unit (Grade 8)
* Uses Quark Creation Catalysts and Molten Neutronium for 95%
* Must be within 32 blocks of a Water Purification Plant, which powers it
* Water boost: keep some Grade 9 water in the input for +15% success
* Up to 64 parallels
* Ported from GT New Horizons

| | |
|---|---|
| Size (W x H x D) | 17x17x17 |
| Runs | Purification: Absolute Baryonic Perfection (1 recipes) |

**Blocks**

| Block | Count |
|---|---|
| **Femtometer-Calibrated Particle Beam Casing** | 341 |
| **Quark Containment Glass** | 240 |
| <ItemLink id="gtceu:neutronium_frame" /> | 108 |
| **Quark Release Chamber** | 96 |
| **Quark Exclusion Casing** | 37 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:purification_plant" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="02997F79AF293504">Grade 4 Purified Water</QuestLink> (Tier 7 - ZPM)
* <QuestLink id="1CA71D0F416A4A64">Grade 6 Purified Water</QuestLink> (Tier 8 - UV)
* <QuestLink id="24AF7285EBDFF7C6">Grade 1 Purified Water</QuestLink> (Tier 6 - LuV)
* <QuestLink id="265B817DF7D23C4A">Grade 2 Purified Water</QuestLink> (Tier 6 - LuV)
* <QuestLink id="26898F725011800D">Grade 8 Purified Water</QuestLink> (Tier 10 - UEV)
* <QuestLink id="28CCFAB026BDDBC2">Grade 7 Purified Water</QuestLink> (Tier 9 - UHV)
* <QuestLink id="520601BEE8CB6C22">Grade 3 Purified Water</QuestLink> (Tier 7 - ZPM)
* <QuestLink id="60241284C189AB35">Grade 5 Purified Water</QuestLink> (Tier 8 - UV)
* <QuestLink id="74889725FE75A85B">Water Purification Plant</QuestLink> (Tier 6 - LuV)
