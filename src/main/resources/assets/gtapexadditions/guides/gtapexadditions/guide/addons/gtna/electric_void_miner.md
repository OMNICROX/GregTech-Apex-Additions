---
navigation:
  title: "Electric Void Miner"
  parent: addons/gtna/gtna-index.md
  position: 14
  icon: gtna:electric_void_miner
item_ids:
- gtna:electric_void_miner
---

# Electric Void Miner

<Multiblock id="gtna:electric_void_miner" />

**From:** GTNA

**Runs:** Electric Void Mining, Random Void Mining

## What it does

* Main Function: Mines vein programs for Raw Ores using energy and Drilling Fluid.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **EV to ZPM**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 2 different items); fluids in through **Input Hatches** (up to 1 fluid per recipe); products out through **Output Buses**.
4. **Set the programmed circuit.** Most of its recipes (45 of 50) are picked by a [programmed circuit](../../gregtech/programmed-circuits.md): set it in the input bus's circuit slot; JEI shows the number for each recipe.
5. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
6. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Precise mode consumes a vein essence. Cultivate essences in the Incubator using scanned world data. Terrestrial: circuit 1 = EV basics, circuit 2 = LuV/ZPM veins.
* Main Function: Mines vein programs for Raw Ores using energy and Drilling Fluid.
* Requires: Drilling Fluid per operation; each program declares its own volume.
* Random mode consumes Drilling Fluid with no essence and takes longer. Switch mode in the machine UI; circuit 1 = EV basics, circuit 2 = full ZPM pool. Allow enough output space.
* One program per machine; EV has no parallel. From IV a Parallel Control Hatch adds parallelism up to the configured cap.
* ──────────────────────────────
* Source: GregTech Leisure (GTL)

| | |
|---|---|
| Size (W x H x D) | 3x3x3 |
| Runs | Precise Void Mining (48 recipes), Random Void Mining (2 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:stable_machine_casing" /> | 21 |
| <ItemLink id="gtceu:titanium_frame" /> | 1 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:electric_void_miner" limit="1" fallbackText="See JEI for the controller recipe." />
