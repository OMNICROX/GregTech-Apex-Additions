---
navigation:
  title: "Universal Factory"
  parent: addons/gtna/gtna-index.md
  position: 78
  icon: gtna:universal_factory
item_ids:
- gtna:universal_factory
---

# Universal Factory

<Multiblock id="gtna:universal_factory" />

**From:** GTNA

**Runs:** Bender, Compressor, Forge Hammer, Cutter, Extruder, Lathe, Wiremill, Forming Press, Polarizer, Laser Engraver, Fluid Solidifier, Assembler, Arc Furnace, Circuit Assembler, Canner, Centrifuge, Thermal Centrifuge, Electrolyzer, Sifter, Macerator, Extractor, Chemical Reactor, Mixer, Chemical Bath, Ore Washer, Large Chemical Reactor, Packer, Distillery, Autoclave, Fluid Heater, Brewery, Fermenter

## What it does

* Main Function: Processes many different recipes at once with cross-recipe parallelism and threads.
* Threads and parallel follow the selected balance mode and operating voltage tier.
* Legacy mode supports thermal warmup and batch; shared budget divides capacity among threads.
* The machine UI shows effective capacity. Special hatches require enabling them in balance config.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV to MAX**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 10 different items); fluids in through **Input Hatches** (up to 5 fluids per recipe); products out through **Output Buses**; fluid products out through **Output Hatches** (up to 3). With this many ingredients an ME Input Bus / Hatch or an ME Pattern Buffer saves a lot of piping.
4. Some recipes (6688) need a [programmed circuit](../../gregtech/programmed-circuits.md): JEI shows the number.
5. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
6. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

| | |
|---|---|
| Size (W x H x D) | 3x3x3 |
| Runs | Bender (1059 recipes), Compressor (775 recipes), Forge Hammer (3555 recipes), Cutter (2831 recipes), Extruder (1904 recipes), Lathe (454 recipes), Wiremill (339 recipes), Forming Press (93 recipes), Polarizer (35 recipes), Laser Engraver (296 recipes), Fluid Solidifier (1869 recipes), Assembler (2952 recipes), Arc Furnace (4638 recipes), Circuit Assembler (107 recipes), Canner (41 recipes), Centrifuge (494 recipes), Thermal Centrifuge (302 recipes), Electrolyzer (234 recipes), Sifter (40 recipes), Macerator (9297 recipes), Extractor (3696 recipes), Chemical Reactor (341 recipes), Mixer (223 recipes), Chemical Bath (308 recipes), Ore Washer (755 recipes), Large Chemical Reactor (482 recipes), Packer (3163 recipes), Distillery (253 recipes), Autoclave (55 recipes), Fluid Heater (9 recipes), Brewery (30 recipes), Fermenter (1 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtna:universal_factory_casing" /> | 19 |
| <ItemLink id="gtceu:steel_frame" /> | 1 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:universal_factory" limit="1" fallbackText="See JEI for the controller recipe." />
