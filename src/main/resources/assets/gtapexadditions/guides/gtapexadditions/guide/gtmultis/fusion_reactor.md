---
navigation:
  title: "Fusion Reactors"
  parent: gtmultis/gtmultis-index.md
  position: 42
  icon: gtceu:luv_fusion_reactor
item_ids:
- gtceu:luv_fusion_reactor
- gtceu:zpm_fusion_reactor
- gtceu:uv_fusion_reactor
- gtapexadditions:uhv_fusion_reactor
- gtapexadditions:uev_fusion_reactor
---

# Fusion Reactors

<Multiblock id="gtceu:luv_fusion_reactor" />

**Unlocks:** LuV to UV

The **Fusion Reactors** (MK I at LuV, MK II at ZPM, MK III at UV) fuse light elements into heavy ones and make
plasma for the Plasma Turbine. Each recipe needs a burst of **startup energy** stored in the reactor's own buffer, so
a reactor needs many Energy Hatches of its tier.

The full walkthrough is on the [Fusion](../lines/fusion.md) page; Apex adds Fusion MK IV and MK V and compact fusion
computers on top (see [Apex Multiblocks](../multiblocks/multiblocks-index.md)).

## Running them

#### Running the Fusion Reactor Computer MK I

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network. It has 2 shapes (sizes or variants): the shape button flips through them.
2. **Power it.** Its recipes run from **IV to UEV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** fluids in through **Input Hatches** (up to 2 fluids per recipe); fluid products out through **Output Hatches**.
4. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

#### Running the Fusion Reactor Computer MK II

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network. It has 2 shapes (sizes or variants): the shape button flips through them.
2. **Power it.** Its recipes run from **IV to UEV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** fluids in through **Input Hatches** (up to 2 fluids per recipe); fluid products out through **Output Hatches**.
4. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

#### Running the Fusion Reactor Computer MK III

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network. It has 2 shapes (sizes or variants): the shape button flips through them.
2. **Power it.** Its recipes run from **IV to UEV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** fluids in through **Input Hatches** (up to 2 fluids per recipe); fluid products out through **Output Hatches**.
4. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

#### Running the Fusion Reactor Computer MK IV

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **IV to UEV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** fluids in through **Input Hatches** (up to 2 fluids per recipe); fluid products out through **Output Hatches**.
4. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

#### Running the Fusion Reactor Computer MK V

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **IV to UEV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** fluids in through **Input Hatches** (up to 2 fluids per recipe); fluid products out through **Output Hatches**.
4. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

### Fusion Reactor Computer MK I

From the controller's tooltip:

* Maximum Energy Storage: 160M EU
* Overclocks double energy and halve duration.
* The Fusion Reactor MK 1 is a large multiblock structure used for fusing elements into heavier ones. It can only use LuV, ZPM, and UV Energy Hatches. For every Hatch it has, its buffer increases by 10M EU, and has a maximum of 160M.

| | |
|---|---|
| Size (W x H x D) | 15x3x15 |
| Shapes | 2 (sizes or variants: the shape button in the 3D view switches) |
| Runs | Fusion Reactor (62 recipes) |

**Blocks (smallest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:fusion_casing" /> | 79 |
| <ItemLink id="gtceu:superconducting_coil" /> | 4 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:luv_output_hatch" /> x16, <ItemLink id="gtceu:luv_input_hatch" /> x16, <ItemLink id="gtceu:luv_energy_input_hatch" /> x16

**Blocks (largest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:fusion_casing" /> | 48 |
| <ItemLink id="gtceu:fusion_glass" /> | 31 |
| <ItemLink id="gtceu:superconducting_coil" /> | 4 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:luv_output_hatch" /> x16, <ItemLink id="gtceu:luv_input_hatch" /> x16, <ItemLink id="gtceu:luv_energy_input_hatch" /> x16

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Fusion Reactor Computer MK II

From the controller's tooltip:

* Maximum Energy Storage: 320M EU
* Overclocks double energy and halve duration.
* The Fusion Reactor MK 2 is a large multiblock structure used for fusing elements into heavier ones. It can only use ZPM and UV Energy Hatches. For every Hatch it has, its buffer increases by 20M EU, and has a maximum of 320M.

| | |
|---|---|
| Size (W x H x D) | 15x3x15 |
| Shapes | 2 (sizes or variants: the shape button in the 3D view switches) |
| Runs | Fusion Reactor (62 recipes) |

**Blocks (smallest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:fusion_casing_mk2" /> | 79 |
| <ItemLink id="gtceu:fusion_coil" /> | 4 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:zpm_output_hatch" /> x16, <ItemLink id="gtceu:zpm_input_hatch" /> x16, <ItemLink id="gtceu:zpm_energy_input_hatch" /> x16

**Blocks (largest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:fusion_casing_mk2" /> | 48 |
| <ItemLink id="gtceu:fusion_glass" /> | 31 |
| <ItemLink id="gtceu:fusion_coil" /> | 4 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:zpm_output_hatch" /> x16, <ItemLink id="gtceu:zpm_input_hatch" /> x16, <ItemLink id="gtceu:zpm_energy_input_hatch" /> x16

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Fusion Reactor Computer MK III

From the controller's tooltip:

* Maximum Energy Storage: 640M EU
* Overclocks double energy and halve duration.
* The Fusion Reactor MK 3 is a large multiblock structure used for fusing elements into heavier ones. It can only use UV Energy Hatches. For every Hatch it has, its buffer increases by 40M EU, and has a maximum of 640M.

| | |
|---|---|
| Size (W x H x D) | 15x3x15 |
| Shapes | 2 (sizes or variants: the shape button in the 3D view switches) |
| Runs | Fusion Reactor (62 recipes) |

**Blocks (smallest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:fusion_casing_mk3" /> | 79 |
| <ItemLink id="gtceu:fusion_coil" /> | 4 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:uv_output_hatch" /> x16, <ItemLink id="gtceu:uv_input_hatch" /> x16, <ItemLink id="gtceu:uv_energy_input_hatch" /> x16

**Blocks (largest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:fusion_casing_mk3" /> | 48 |
| <ItemLink id="gtceu:fusion_glass" /> | 31 |
| <ItemLink id="gtceu:fusion_coil" /> | 4 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:uv_output_hatch" /> x16, <ItemLink id="gtceu:uv_input_hatch" /> x16, <ItemLink id="gtceu:uv_energy_input_hatch" /> x16

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Fusion Reactor Computer MK IV

From the controller's tooltip:

* Runs fusion recipes up to UHV, with perfect overclocks
* 320,005,000 EU buffer per Energy Hatch (max 16: 5.12E9 EU)
* Ported from GT New Horizons (GT++)

| | |
|---|---|
| Size (W x H x D) | 15x3x15 |
| Runs | Fusion Reactor (62 recipes) |

**Blocks**

| Block | Count |
|---|---|
| **Fusion Machine Casing MK IV** | 78 |
| <ItemLink id="gtceu:fusion_glass" /> | 31 |
| **Advanced Fusion Coil** | 4 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtna:wireless_energy_hatch_65536a_uev" /> x16, <ItemLink id="gtceu:ulv_input_hatch" /> x2

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Fusion Reactor Computer MK V

From the controller's tooltip:

* Runs fusion recipes up to UEV, with perfect overclocks
* 1.28E9 EU buffer per Energy Hatch (max 16: 2.05E10 EU)
* Ported from GT New Horizons (GT++)

| | |
|---|---|
| Size (W x H x D) | 15x3x15 |
| Runs | Fusion Reactor (62 recipes) |

**Blocks**

| Block | Count |
|---|---|
| **Fusion Machine Casing MK V** | 78 |
| <ItemLink id="gtceu:fusion_glass" /> | 31 |
| **Ultimate Fusion Coil** | 4 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtna:wireless_energy_hatch_65536a_uev" /> x16, <ItemLink id="gtceu:ulv_input_hatch" /> x2

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtceu:luv_fusion_reactor" limit="1" fallbackText="See JEI for the controller recipe." />
