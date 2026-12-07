---
navigation:
  title: "Research and Data"
  parent: gtmultis/gtmultis-index.md
  position: 21
  icon: gtceu:research_station
item_ids:
- gtceu:research_station
- gtceu:high_performance_computation_array
- gtceu:data_bank
---

# Research and Data

<Multiblock id="gtceu:research_station" />

**Unlocks:** LuV

Late Assembly Line recipes need research done in the **Research Station**, which needs **computation** (CWU/t)
from a **High Performance Computation Array**.

## Research Station

<ItemLink id="gtceu:research_station" /> scans an item onto a **Data Orb** or **Data Module**. It needs a steady
supply of computation through an **Optical Data Reception Hatch**; more computation finishes the research faster.

## High Performance Computation Array (HPCA)

<Multiblock id="gtceu:high_performance_computation_array" />

The <ItemLink id="gtceu:high_performance_computation_array" /> produces computation. Fill its 3x3 component grid:

* **Computation components** produce CWU/t (and heat).
* **Cooling components**: heat sinks are passive; active coolers need **PCB Coolant** through an Input Hatch.
* **Bridges** let several HPCAs pass computation through one another.

If the array gets too hot, components take damage. Send the computation out through an **Optical Data
Transmission Hatch** and optical cables to the Research Station.

## Data Bank

<Multiblock id="gtceu:data_bank" />

The <ItemLink id="gtceu:data_bank" /> stores research data orbs and modules in **Data Access Hatches** and shares
them with many Assembly Lines over optical cables. Data Banks can be chained. It uses a small amount of power per
hatch.

## Running them

#### Running the Research Station

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 2 different items); products out through **Output Buses**.
4. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
5. **Data:** it reads research data (data sticks / orbs in a data access hatch) or computation (CWU from an HPCA or data bank network), as its recipes say.
6. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

#### Running the High Performance Computation Array (HPCA)

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network. It has 4 shapes (sizes or variants): the shape button flips through them.
2. **Make computation (CWU):** fill its grid with HPCA components (computation, cooling, bridge), give it coolant and power, and send the CWU out through a Computation Transmission Hatch.
3. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
4. **Data:** it reads research data (data sticks / orbs in a data access hatch) or computation (CWU from an HPCA or data bank network), as its recipes say.
5. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

#### Running the Data Bank

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Store research:** data sticks / orbs in its Data Access Hatches, and an Optical Data Hatch linking it to assembly lines; it shares the research with all of them. EU per hatch.
3. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
4. **Data:** it reads research data (data sticks / orbs in a data access hatch) or computation (CWU from an HPCA or data bank network), as its recipes say.
5. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

### Research Station

| | |
|---|---|
| Size (W x H x D) | 3x7x7 |
| Runs | Research Station (316 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:computer_casing" /> | 58 |
| <ItemLink id="gtceu:advanced_computer_casing" /> | 23 |
| <ItemLink id="gtceu:computer_heat_vent" /> | 14 |
| <ItemLink id="gtceu:object_holder" /> | 1 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:computation_receiver_hatch" /> x1, <ItemLink id="gtceu:luv_energy_input_hatch" /> x1, <ItemLink id="gtceu:maintenance_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### High Performance Computation Array (HPCA)

| | |
|---|---|
| Size (W x H x D) | 2x5x5 |
| Shapes | 4 (sizes or variants: the shape button in the 3D view switches) |

**Blocks (smallest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:computer_heat_vent" /> | 15 |
| <ItemLink id="gtceu:advanced_computer_casing" /> | 13 |
| <ItemLink id="gtceu:computer_casing" /> | 8 |
| <ItemLink id="gtceu:hpca_empty_component" /> | 6 |
| <ItemLink id="gtceu:hpca_heat_sink_component" /> | 2 |
| <ItemLink id="gtceu:hpca_computation_component" /> | 1 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:luv_energy_input_hatch" /> x1, <ItemLink id="gtceu:maintenance_hatch" /> x1, <ItemLink id="gtceu:computation_transmitter_hatch" /> x1, <ItemLink id="gtceu:lv_input_hatch" /> x1

**Blocks (largest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:computer_heat_vent" /> | 15 |
| <ItemLink id="gtceu:advanced_computer_casing" /> | 13 |
| <ItemLink id="gtceu:computer_casing" /> | 8 |
| <ItemLink id="gtceu:hpca_heat_sink_component" /> | 4 |
| <ItemLink id="gtceu:hpca_advanced_computation_component" /> | 2 |
| <ItemLink id="gtceu:hpca_active_cooler_component" /> | 2 |
| <ItemLink id="gtceu:hpca_bridge_component" /> | 1 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:luv_energy_input_hatch" /> x1, <ItemLink id="gtceu:maintenance_hatch" /> x1, <ItemLink id="gtceu:computation_transmitter_hatch" /> x1, <ItemLink id="gtceu:lv_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Data Bank

From the controller's tooltip:

* Your Personal NAS
* Bulk Data Storage. Transfer with Optical Cables.
* Data Banks can be chained together.
* Uses 1,920 EU/t per Data/Optical Hatch normally.
* Uses 30,720 EU/t per Data/Optical Hatch when chained.

| | |
|---|---|
| Size (W x H x D) | 5x3x3 |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:computer_heat_vent" /> | 18 |
| <ItemLink id="gtceu:computer_casing" /> | 13 |
| <ItemLink id="gtceu:high_power_casing" /> | 6 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:basic_data_access_hatch" /> x3, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:data_receiver_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:data_transmitter_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtceu:research_station" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="0EC324E604C3E039">Research Station</QuestLink> (Tier 7 - ZPM)
* <QuestLink id="1AFA5529A58B0003">Research Data</QuestLink> (Tier 5 - IV)
* <QuestLink id="55518BC71F8EB28C">High Performance Computation Array</QuestLink> (Tier 7 - ZPM)
* <QuestLink id="66375A050802CCB4">Data Bank</QuestLink> (Tier 6 - LuV)
