---
navigation:
  title: "Compact Fusion Computers"
  parent: multiblocks/multiblocks-index.md
  position: 200
  icon: gtapexadditions:compact_fusion_mk1
item_ids:
- gtapexadditions:compact_fusion_mk1
- gtapexadditions:compact_fusion_mk2
- gtapexadditions:compact_fusion_mk3
- gtapexadditions:compact_fusion_mk4
- gtapexadditions:compact_fusion_mk5
---

# Compact Fusion Computers

<Multiblock id="gtapexadditions:compact_fusion_mk1" />

**Tier:** LuV-UEV

GoodGenerator's Compact Fusion Computers MK-I to MK-V (GT New Horizons): fusion in a much smaller, much faster package. Each runs fusion recipes up to its own tier with 64 parallels plus 64 for every tier above the recipe, and perfect overclocks (2/2 up to MK-III, 4/4 from MK-IV). Like a normal fusion reactor it needs a start-up charge: every energy hatch adds to the buffer, and the total must beat the recipe's start cost. MK-I is LuV, each mark one tier higher.

## Running a Compact Fusion Computer

1. Pick the mark for your fusion tier: MK-I runs LuV recipes and below, MK-II ZPM, MK-III UV, MK-IV UHV, MK-V UEV.
2. **Energy hatches** (up to 32, of the mark's tier or better) do two jobs: power, and **start-up buffer**. Each hatch
   adds its capacity (MK-I 5M EU each, up to MK-V 640M), and the total must be **more than a recipe's start-up EU**
   (JEI shows it) or that recipe never ignites.
3. **Parallels:** 64 + 64 for every tier the machine is above the recipe.
4. Overclocks are perfect: 2/2 for MK-I to III, 4/4 for MK-IV and V.
5. Two fluid input hatches (the two fusion inputs) and an output hatch, as on a normal fusion reactor.

## Reference

### Compact Fusion Computer MK-I

From the controller's tooltip:

* Machine Type: Fusion Reactor
* 64 + (Machine Tier - Recipe Tier) * 64 Parallels
* 65,536 EU/t and 5,000,000 EU capacity per Energy Hatch
* The total combined EU capacity must be greater than the recipe start cost to ignite
* Can only run LuV recipes and below
* Up to 32 Energy Hatches (LuV or better): 160,000,000 EU total
* Performs 2/2 Perfect Overclocks
* Ported from GT New Horizons (GoodGenerator)

| | |
|---|---|
| Size (W x H x D) | 47x7x47 |
| Runs | Fusion Reactor (62 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:fusion_casing" /> | 1664 |
| **Compact Fusion Coil** | 560 |
| <ItemLink id="gtceu:naquadah_alloy_frame" /> | 128 |
| <ItemLink id="gtceu:fusion_glass" /> | 64 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtmthings:zpm_4a_wireless_energy_input_hatch" /> x32, <ItemLink id="gtceu:ulv_input_hatch" /> x16, <ItemLink id="gtceu:ulv_output_hatch" /> x15

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Compact Fusion Computer MK-II

From the controller's tooltip:

* Machine Type: Fusion Reactor
* 64 + (Machine Tier - Recipe Tier) * 64 Parallels
* 524,288 EU/t and 10,000,000 EU capacity per Energy Hatch
* The total combined EU capacity must be greater than the recipe start cost to ignite
* Can only run ZPM recipes and below
* Up to 32 Energy Hatches (ZPM or better): 320,000,000 EU total
* Performs 2/2 Perfect Overclocks
* Ported from GT New Horizons (GoodGenerator)

| | |
|---|---|
| Size (W x H x D) | 47x7x47 |
| Runs | Fusion Reactor (62 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:fusion_casing_mk2" /> | 1664 |
| **Advanced Compact Fusion Coil** | 560 |
| <ItemLink id="gtceu:duranium_frame" /> | 128 |
| <ItemLink id="gtceu:fusion_glass" /> | 64 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtmthings:zpm_4a_wireless_energy_input_hatch" /> x32, <ItemLink id="gtceu:ulv_input_hatch" /> x16, <ItemLink id="gtceu:ulv_output_hatch" /> x15

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Compact Fusion Computer MK-III

From the controller's tooltip:

* Machine Type: Fusion Reactor
* 64 + (Machine Tier - Recipe Tier) * 64 Parallels
* 3,145,728 EU/t and 20,000,000 EU capacity per Energy Hatch
* The total combined EU capacity must be greater than the recipe start cost to ignite
* Can only run UV recipes and below
* Up to 32 Energy Hatches (UV or better): 640,000,000 EU total
* Performs 2/2 Perfect Overclocks
* Ported from GT New Horizons (GoodGenerator)

| | |
|---|---|
| Size (W x H x D) | 47x7x47 |
| Runs | Fusion Reactor (62 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:fusion_casing_mk3" /> | 1664 |
| **Compact Fusion Coil Mk-II Prototype** | 560 |
| <ItemLink id="gtceu:neutronium_frame" /> | 128 |
| <ItemLink id="gtceu:fusion_glass" /> | 64 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtna:wireless_energy_hatch_65536a_uev" /> x32, <ItemLink id="gtceu:ulv_input_hatch" /> x16, <ItemLink id="gtceu:ulv_output_hatch" /> x15

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Compact Fusion Computer MK-IV

From the controller's tooltip:

* Machine Type: Fusion Reactor
* 64 + (Machine Tier - Recipe Tier) * 64 Parallels
* 16,777,216 EU/t and 160,000,000 EU capacity per Energy Hatch
* The total combined EU capacity must be greater than the recipe start cost to ignite
* Can only run UHV recipes and below
* Up to 32 Energy Hatches (UHV or better): 5.12E9 EU total
* Performs 4/4 Perfect Overclocks
* Ported from GT New Horizons (GoodGenerator)

| | |
|---|---|
| Size (W x H x D) | 47x7x47 |
| Runs | Fusion Reactor (62 recipes) |

**Blocks**

| Block | Count |
|---|---|
| **Fusion Machine Casing MK IV** | 1664 |
| **Compact Fusion Coil Mk-II** | 560 |
| <ItemLink id="gtceu:tritanium_frame" /> | 128 |
| <ItemLink id="gtceu:fusion_glass" /> | 64 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtna:wireless_energy_hatch_65536a_uev" /> x32, <ItemLink id="gtceu:ulv_input_hatch" /> x16, <ItemLink id="gtceu:ulv_output_hatch" /> x15

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Compact Fusion Computer MK-V

From the controller's tooltip:

* Machine Type: Fusion Reactor
* 64 + (Machine Tier - Recipe Tier) * 64 Parallels
* 83,886,080 EU/t and 640,000,000 EU capacity per Energy Hatch
* The total combined EU capacity must be greater than the recipe start cost to ignite
* Can only run UEV recipes and below
* Up to 32 Energy Hatches (UEV or better): 2.05E10 EU total
* Performs 4/4 Perfect Overclocks
* Ported from GT New Horizons (GoodGenerator)

| | |
|---|---|
| Size (W x H x D) | 47x7x47 |
| Runs | Fusion Reactor (62 recipes) |

**Blocks**

| Block | Count |
|---|---|
| **Fusion Machine Casing MK V** | 1664 |
| **Compact Fusion Coil Mk-II Finaltype** | 560 |
| <ItemLink id="gtna:infinity_frame" /> | 128 |
| <ItemLink id="gtceu:fusion_glass" /> | 64 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtna:wireless_energy_hatch_65536a_uev" /> x32, <ItemLink id="gtceu:ulv_input_hatch" /> x16, <ItemLink id="gtceu:ulv_output_hatch" /> x15

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:compact_fusion_mk1" limit="1" fallbackText="See JEI for the controller recipe." />
<GTRecipesFor id="gtapexadditions:compact_fusion_mk2" limit="1" fallbackText="See JEI for the controller recipe." />
<GTRecipesFor id="gtapexadditions:compact_fusion_mk3" limit="1" fallbackText="See JEI for the controller recipe." />
<GTRecipesFor id="gtapexadditions:compact_fusion_mk4" limit="1" fallbackText="See JEI for the controller recipe." />
<GTRecipesFor id="gtapexadditions:compact_fusion_mk5" limit="1" fallbackText="See JEI for the controller recipe." />
