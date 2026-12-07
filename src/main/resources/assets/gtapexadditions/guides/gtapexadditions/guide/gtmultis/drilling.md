---
navigation:
  title: "Fluid Drilling Rigs and Large Miners"
  parent: gtmultis/gtmultis-index.md
  position: 18
  icon: gtceu:mv_fluid_drilling_rig
item_ids:
- gtceu:mv_fluid_drilling_rig
- gtceu:ev_large_miner
- gtceu:hv_fluid_drilling_rig
- gtceu:ev_fluid_drilling_rig
- gtceu:iv_large_miner
- gtceu:luv_large_miner
---

# Fluid Drilling Rigs and Large Miners

<Multiblock id="gtceu:mv_fluid_drilling_rig" />

**Unlocks:** MV to LuV

## Fluid Drilling Rig

The <ItemLink id="gtceu:mv_fluid_drilling_rig" /> (and its HV and EV versions) pumps **bedrock fluid veins**: oil,
natural gas, salt water, lava and more, depending on the area. Every chunk group has one hidden fluid vein; a
**Prospector** in fluid mode shows what is under you and how much. Veins slowly deplete down to a minimum rate;
higher-tier rigs pump more and deplete veins slower.

## Large Miner

<Multiblock id="gtceu:ev_large_miner" />

The <ItemLink id="gtceu:ev_large_miner" /> (and IV and LuV versions) mines a large area below it chunk by chunk,
doubling or tripling ore output with **drilling fluid**. It needs fluid input and power, and replaces mined blocks
with cobblestone in this pack.

## Running them

#### Running the Advanced Fluid Drilling Rig

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Find a fluid vein first.** Bedrock fluid veins (oil, natural gas, lava, salt water...) are found with a prospector; the rig pumps the vein in the chunk it stands in.
3. **Power it** with Energy Hatches and give it an **Output Hatch**; veins slowly deplete and higher-tier rigs pump more and deplete slower.
4. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

#### Running the Advanced Large Miner III

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power and fluid.** Energy Hatches for EU and an Input Hatch of **Drilling Fluid**; without fluid it stops.
3. **Set the area** in its GUI (radius in chunks) and start it: it mines every ore below it, layer by layer, and crushes them into the output bus. Leave room in the output bus or it pauses ("Inventory Full").
4. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

#### Running the Advanced Fluid Drilling Rig II

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Find a fluid vein first.** Bedrock fluid veins (oil, natural gas, lava, salt water...) are found with a prospector; the rig pumps the vein in the chunk it stands in.
3. **Power it** with Energy Hatches and give it an **Output Hatch**; veins slowly deplete and higher-tier rigs pump more and deplete slower.
4. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

#### Running the Advanced Fluid Drilling Rig III

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Find a fluid vein first.** Bedrock fluid veins (oil, natural gas, lava, salt water...) are found with a prospector; the rig pumps the vein in the chunk it stands in.
3. **Power it** with Energy Hatches and give it an **Output Hatch**; veins slowly deplete and higher-tier rigs pump more and deplete slower.
4. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

#### Running the Elite Large Miner

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power and fluid.** Energy Hatches for EU and an Input Hatch of **Drilling Fluid**; without fluid it stops.
3. **Set the area** in its GUI (radius in chunks) and start it: it mines every ore below it, layer by layer, and crushes them into the output bus. Leave room in the output bus or it pauses ("Inventory Full").
4. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

#### Running the Elite Large Miner II

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power and fluid.** Energy Hatches for EU and an Input Hatch of **Drilling Fluid**; without fluid it stops.
3. **Set the area** in its GUI (radius in chunks) and start it: it mines every ore below it, layer by layer, and crushes them into the output bus. Leave room in the output bus or it pauses ("Inventory Full").
4. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

### Advanced Fluid Drilling Rig

From the controller's tooltip:

* Drills fluids from veins under bedrock.
* Oil Extraction Pump
* Depletion Rate: 100%
* Allowed Voltage Tiers: MV - HV
* Production Multiplier: 1x, 1.5x overclocked

| | |
|---|---|
| Size (W x H x D) | 3x7x3 |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:steel_frame" /> | 15 |
| <ItemLink id="gtceu:solid_machine_casing" /> | 8 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_energy_input_hatch" /> x2, <ItemLink id="gtceu:ulv_output_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Advanced Large Miner III

From the controller's tooltip:

* Digging Ore instead of You
* A multiblock mining machine that covers a large area and produces huge quantity of ore.
* Has Silk Touch and Chunk Aligned Modes.
* Produces 3x more crushed ore than a Macerator.
* Uses 9 mB/t of Drilling Fluid, doubled per overclock.
* Working Area: 3x3 Chunks
* Allowed Voltage Tiers: EV - IV

| | |
|---|---|
| Size (W x H x D) | 3x7x3 |
| Runs | Macerator (9297 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:steel_frame" /> | 15 |
| <ItemLink id="gtceu:solid_machine_casing" /> | 8 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Advanced Fluid Drilling Rig II

From the controller's tooltip:

* Drills fluids from veins under bedrock.
* Does not perform Fracking
* Depletion Rate: 50%
* Allowed Voltage Tiers: HV - EV
* Production Multiplier: 16x, 24x overclocked

| | |
|---|---|
| Size (W x H x D) | 3x7x3 |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:titanium_frame" /> | 15 |
| <ItemLink id="gtceu:stable_machine_casing" /> | 8 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_energy_input_hatch" /> x2, <ItemLink id="gtceu:ulv_output_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Advanced Fluid Drilling Rig III

From the controller's tooltip:

* Drills fluids from veins under bedrock.
* Well Drainer
* Depletion Rate: 12.5%
* Allowed Voltage Tiers: EV - IV
* Production Multiplier: 64x, 96x overclocked

| | |
|---|---|
| Size (W x H x D) | 3x7x3 |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:tungsten_steel_frame" /> | 15 |
| <ItemLink id="gtceu:robust_machine_casing" /> | 8 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_energy_input_hatch" /> x2, <ItemLink id="gtceu:ulv_output_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Elite Large Miner

From the controller's tooltip:

* Biome Excavator
* A multiblock mining machine that covers a large area and produces huge quantity of ore.
* Has Silk Touch and Chunk Aligned Modes.
* Produces 3x more crushed ore than a Macerator.
* Uses 8 mB/t of Drilling Fluid, doubled per overclock.
* Working Area: 5x5 Chunks
* Allowed Voltage Tiers: IV - LuV

| | |
|---|---|
| Size (W x H x D) | 3x7x3 |
| Runs | Macerator (9297 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:titanium_frame" /> | 15 |
| <ItemLink id="gtceu:stable_machine_casing" /> | 8 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Elite Large Miner II

From the controller's tooltip:

* Terrestrial Harvester
* A multiblock mining machine that covers a large area and produces huge quantity of ore.
* Has Silk Touch and Chunk Aligned Modes.
* Produces 3x more crushed ore than a Macerator.
* Uses 7 mB/t of Drilling Fluid, doubled per overclock.
* Working Area: 7x7 Chunks
* Allowed Voltage Tiers: LuV - ZPM

| | |
|---|---|
| Size (W x H x D) | 3x7x3 |
| Runs | Macerator (9297 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:tungsten_steel_frame" /> | 15 |
| <ItemLink id="gtceu:robust_machine_casing" /> | 8 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtceu:mv_fluid_drilling_rig" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="147825E819947CF9">Large Miner</QuestLink> (Tier 4 - EV)
