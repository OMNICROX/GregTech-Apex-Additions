---
navigation:
  title: "GCYM Large Machines"
  parent: gtmultis/gtmultis-index.md
  position: 35
  icon: gtceu:large_mixer
item_ids:
- gtceu:large_maceration_tower
- gtceu:large_chemical_bath
- gtceu:large_centrifuge
- gtceu:large_mixer
- gtceu:large_electrolyzer
- gtceu:large_electromagnet
- gtceu:large_packer
- gtceu:large_assembler
- gtceu:large_circuit_assembler
- gtceu:large_arc_smelter
- gtceu:large_engraving_laser
- gtceu:large_sifting_funnel
- gtceu:large_autoclave
- gtceu:large_material_press
- gtceu:large_brewer
- gtceu:large_cutter
- gtceu:large_distillery
- gtceu:large_extractor
- gtceu:large_extruder
- gtceu:large_solidifier
- gtceu:large_wiremill
- gtceu:mega_blast_furnace
- gtceu:mega_vacuum_freezer
---

# GCYM Large Machines

GCYM (GregicalityMultiblocks, part of GTCEu) adds a large multiblock for almost every single-block machine. They all
work the same way:

* They take a **Parallel Control Hatch** (IV: 4, LuV: 16, ZPM: 64, UV: 256 parallels).
* Normal overclocks with subtick parallels, and batch mode.
* Most have a few recipe modes; switch with the button in the controller.
* Most can be built from IV, and the casings, pipe and gearbox blocks are made in the Assembler.

| Machine | Replaces |
|---|---|
| <ItemLink id="gtceu:large_maceration_tower" /> | Macerator |
| <ItemLink id="gtceu:large_chemical_bath" /> | Chemical Bath / Ore Washer |
| <ItemLink id="gtceu:large_centrifuge" /> | Centrifuge / Thermal Centrifuge |
| <ItemLink id="gtceu:large_mixer" /> | Mixer |
| <ItemLink id="gtceu:large_electrolyzer" /> | Electrolyzer |
| <ItemLink id="gtceu:large_electromagnet" /> | Electromagnetic Separator / Polarizer |
| <ItemLink id="gtceu:large_packer" /> | Packer |
| <ItemLink id="gtceu:large_assembler" /> | Assembler |
| <ItemLink id="gtceu:large_circuit_assembler" /> | Circuit Assembler |
| <ItemLink id="gtceu:large_arc_smelter" /> | Arc Furnace |
| <ItemLink id="gtceu:large_engraving_laser" /> | Laser Engraver |
| <ItemLink id="gtceu:large_sifting_funnel" /> | Sifter |
| <ItemLink id="gtceu:large_autoclave" /> | Autoclave |
| <ItemLink id="gtceu:large_material_press" /> | Bender / Compressor / Forge Hammer / Forming Press |
| <ItemLink id="gtceu:large_brewer" /> | Brewery / Fermenter / Fluid Heater |
| <ItemLink id="gtceu:large_cutter" /> | Cutter / Lathe |
| <ItemLink id="gtceu:large_distillery" /> | Distillery / Distillation Tower |
| <ItemLink id="gtceu:large_extractor" /> | Extractor / Canner |
| <ItemLink id="gtceu:large_extruder" /> | Extruder |
| <ItemLink id="gtceu:large_solidifier" /> | Fluid Solidifier |
| <ItemLink id="gtceu:large_wiremill" /> | Wiremill |
| <ItemLink id="gtceu:mega_blast_furnace" /> | Electric Blast Furnace (Rotary Hearth Furnace) |
| <ItemLink id="gtceu:mega_vacuum_freezer" /> | Vacuum Freezer (Bulk Blast Chiller) |

<Multiblock id="gtceu:large_mixer" />

## Running them

#### Running the Large Maceration Tower

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV to UIV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses**; products out through **Output Buses**.
4. **Optional: a Parallel Hatch** runs several recipes at once; see [Parallels](../gregtech/oc/parallels.md).
5. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
6. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

#### Running the Large Chemical Bath

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV to UV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 2 different items); fluids in through **Input Hatches** (up to 1 fluid per recipe); products out through **Output Buses**; fluid products out through **Output Hatches**.
4. **Set the programmed circuit.** Most of its recipes (604 of 1063) are picked by a [programmed circuit](../gregtech/programmed-circuits.md): set it in the input bus's circuit slot; JEI shows the number for each recipe.
5. **Optional: a Parallel Hatch** runs several recipes at once; see [Parallels](../gregtech/oc/parallels.md).
6. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
7. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

#### Running the Large Centrifugal Unit

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV to UXV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 2 different items); fluids in through **Input Hatches** (up to 1 fluid per recipe); products out through **Output Buses**; fluid products out through **Output Hatches** (up to 2).
4. Some recipes (2) need a [programmed circuit](../gregtech/programmed-circuits.md): JEI shows the number.
5. **Optional: a Parallel Hatch** runs several recipes at once; see [Parallels](../gregtech/oc/parallels.md).
6. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
7. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

#### Running the Large Mixing Vessel

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV to UXV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 8 different items); fluids in through **Input Hatches** (up to 5 fluids per recipe); products out through **Output Buses**; fluid products out through **Output Hatches**. With this many ingredients an ME Input Bus / Hatch or an ME Pattern Buffer saves a lot of piping.
4. **Set the programmed circuit.** Most of its recipes (99 of 223) are picked by a [programmed circuit](../gregtech/programmed-circuits.md): set it in the input bus's circuit slot; JEI shows the number for each recipe.
5. **Optional: a Parallel Hatch** runs several recipes at once; see [Parallels](../gregtech/oc/parallels.md).
6. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
7. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

#### Running the Large Electrolysis Chamber

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV to UV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses**; fluids in through **Input Hatches** (up to 1 fluid per recipe); products out through **Output Buses**; fluid products out through **Output Hatches** (up to 3).
4. **Optional: a Parallel Hatch** runs several recipes at once; see [Parallels](../gregtech/oc/parallels.md).
5. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
6. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

#### Running the Large Electromagnet

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV to UEV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses**; products out through **Output Buses**.
4. **Optional: a Parallel Hatch** runs several recipes at once; see [Parallels](../gregtech/oc/parallels.md).
5. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
6. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

#### Running the Large Packaging Machine

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 2 different items); products out through **Output Buses**.
4. **Set the programmed circuit.** Most of its recipes (2961 of 3163) are picked by a [programmed circuit](../gregtech/programmed-circuits.md): set it in the input bus's circuit slot; JEI shows the number for each recipe.
5. **Optional: a Parallel Hatch** runs several recipes at once; see [Parallels](../gregtech/oc/parallels.md).
6. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
7. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

#### Running the Large Assembling Factory

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV to MAX**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 10 different items); fluids in through **Input Hatches** (up to 2 fluids per recipe); products out through **Output Buses**. With this many ingredients an ME Input Bus / Hatch or an ME Pattern Buffer saves a lot of piping.
4. **Set the programmed circuit.** Most of its recipes (1104 of 2952) are picked by a [programmed circuit](../gregtech/programmed-circuits.md): set it in the input bus's circuit slot; JEI shows the number for each recipe.
5. **Optional: a Parallel Hatch** runs several recipes at once; see [Parallels](../gregtech/oc/parallels.md).
6. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
7. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

#### Running the Large Circuit Assembling Facility

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV to OpV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 6 different items); fluids in through **Input Hatches** (up to 1 fluid per recipe); products out through **Output Buses**.
4. **Optional: a Parallel Hatch** runs several recipes at once; see [Parallels](../gregtech/oc/parallels.md).
5. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
6. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

#### Running the Large Arc Smelter

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses**; fluids in through **Input Hatches** (up to 1 fluid per recipe); products out through **Output Buses**.
4. **Optional: a Parallel Hatch** runs several recipes at once; see [Parallels](../gregtech/oc/parallels.md).
5. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
6. **Muffler:** its muffler hatch must face open air (nothing in front of it), or the machine stops.
7. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

#### Running the Large Engraving Laser

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV to OpV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 2 different items); fluids in through **Input Hatches** (up to 1 fluid per recipe); products out through **Output Buses**; fluid products out through **Output Hatches**.
4. **Optional: a Parallel Hatch** runs several recipes at once; see [Parallels](../gregtech/oc/parallels.md).
5. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
6. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

#### Running the Large Sifting Funnel

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV to EV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses**; products out through **Output Buses**.
4. **Optional: a Parallel Hatch** runs several recipes at once; see [Parallels](../gregtech/oc/parallels.md).
5. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
6. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

#### Running the Large Crystallization Chamber

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV to UXV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 2 different items); fluids in through **Input Hatches** (up to 1 fluid per recipe); products out through **Output Buses**.
4. **Optional: a Parallel Hatch** runs several recipes at once; see [Parallels](../gregtech/oc/parallels.md).
5. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
6. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

#### Running the Large Material Press

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV to MAX**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 4 different items); products out through **Output Buses**.
4. Some recipes (1050) need a [programmed circuit](../gregtech/programmed-circuits.md): JEI shows the number.
5. **Optional: a Parallel Hatch** runs several recipes at once; see [Parallels](../gregtech/oc/parallels.md).
6. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
7. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

#### Running the Large Brewing Vat

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV to LuV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses**; fluids in through **Input Hatches** (up to 1 fluid per recipe); fluid products out through **Output Hatches**.
4. Some recipes (7) need a [programmed circuit](../gregtech/programmed-circuits.md): JEI shows the number.
5. **Optional: a Parallel Hatch** runs several recipes at once; see [Parallels](../gregtech/oc/parallels.md).
6. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
7. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

#### Running the Large Cutting Saw

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV to UEV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses**; fluids in through **Input Hatches** (up to 1 fluid per recipe); products out through **Output Buses**.
4. **Optional: a Parallel Hatch** runs several recipes at once; see [Parallels](../gregtech/oc/parallels.md).
5. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
6. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

#### Running the Large Fractionating Distillery

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network. It has 12 shapes (sizes or variants): the shape button flips through them.
2. **Power it.** Its recipes run from **LV to UHV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses**; fluids in through **Input Hatches** (up to 1 fluid per recipe); products out through **Output Buses**; fluid products out through **Output Hatches** (up to 11).
4. **Set the programmed circuit.** Most of its recipes (253 of 320) are picked by a [programmed circuit](../gregtech/programmed-circuits.md): set it in the input bus's circuit slot; JEI shows the number for each recipe.
5. **Optional: a Parallel Hatch** runs several recipes at once; see [Parallels](../gregtech/oc/parallels.md).
6. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
7. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

#### Running the Large Extraction Machine

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV to UEV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 2 different items); fluids in through **Input Hatches** (up to 1 fluid per recipe); products out through **Output Buses**; fluid products out through **Output Hatches**.
4. **Optional: a Parallel Hatch** runs several recipes at once; see [Parallels](../gregtech/oc/parallels.md).
5. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
6. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

#### Running the Large Extrusion Machine

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV to OpV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 2 different items); products out through **Output Buses**.
4. **Optional: a Parallel Hatch** runs several recipes at once; see [Parallels](../gregtech/oc/parallels.md).
5. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
6. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

#### Running the Large Solidification Array

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV to UXV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses**; fluids in through **Input Hatches** (up to 1 fluid per recipe); products out through **Output Buses**.
4. **Optional: a Parallel Hatch** runs several recipes at once; see [Parallels](../gregtech/oc/parallels.md).
5. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
6. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

#### Running the Large Wire Factory

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV to MV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 2 different items); products out through **Output Buses**.
4. **Set the programmed circuit.** Most of its recipes (269 of 339) are picked by a [programmed circuit](../gregtech/programmed-circuits.md): set it in the input bus's circuit slot; JEI shows the number for each recipe.
5. **Optional: a Parallel Hatch** runs several recipes at once; see [Parallels](../gregtech/oc/parallels.md).
6. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
7. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

#### Running the Rotary Hearth Furnace

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network. It has 10 shapes (sizes or variants): the shape button flips through them.
2. **Power it.** Its recipes run from **LV to UXV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 3 different items); fluids in through **Input Hatches** (up to 1 fluid per recipe); products out through **Output Buses**; fluid products out through **Output Hatches**.
4. **Set the programmed circuit.** Most of its recipes (284 of 346) are picked by a [programmed circuit](../gregtech/programmed-circuits.md): set it in the input bus's circuit slot; JEI shows the number for each recipe.
5. **Coils set the heat.** Its hottest recipe needs **21,800 K**. Better coils unlock hotter recipes and run cooler ones faster; see [EBF and coils](../gregtech/ebf-and-coils.md).
6. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
7. **Muffler:** its muffler hatch must face open air (nothing in front of it), or the machine stops.
8. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

#### Running the Bulk Blast Chiller

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV to UXV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses**; fluids in through **Input Hatches** (up to 2 fluids per recipe); products out through **Output Buses**; fluid products out through **Output Hatches**.
4. **Optional: a Parallel Hatch** runs several recipes at once; see [Parallels](../gregtech/oc/parallels.md).
5. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
6. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

### Large Maceration Tower

From the controller's tooltip:

* Can parallelize with Parallel Control Hatches.
* Available Recipe Types: Macerator

| | |
|---|---|
| Size (W x H x D) | 5x4x5 |
| Runs | Macerator (9297 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:secure_maceration_casing" /> | 67 |
| <ItemLink id="gtceu:crushing_wheels" /> | 18 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:iv_parallel_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Large Chemical Bath

From the controller's tooltip:

* Can parallelize with Parallel Control Hatches.
* Available Recipe Types: Ore Washer, Chemical Bath

| | |
|---|---|
| Size (W x H x D) | 5x3x7 |
| Runs | Chemical Bath (308 recipes), Ore Washer (755 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:watertight_casing" /> | 67 |
| <ItemLink id="gtceu:titanium_pipe_casing" /> | 6 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:iv_parallel_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Large Centrifugal Unit

From the controller's tooltip:

* Can parallelize with Parallel Control Hatches.
* Available Recipe Types: Centrifuge, Thermal Centrifuge

| | |
|---|---|
| Size (W x H x D) | 5x3x5 |
| Runs | Centrifuge (494 recipes), Thermal Centrifuge (302 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:vibration_safe_casing" /> | 50 |
| <ItemLink id="gtceu:steel_pipe_casing" /> | 4 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:iv_parallel_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Large Mixing Vessel

From the controller's tooltip:

* Can parallelize with Parallel Control Hatches.
* Available Recipe Types: Mixer

| | |
|---|---|
| Size (W x H x D) | 5x6x5 |
| Runs | Mixer (223 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:reaction_safe_mixing_casing" /> | 61 |
| <ItemLink id="gtceu:titanium_pipe_casing" /> | 11 |
| <ItemLink id="gtceu:hastelloy_x_frame" /> | 8 |
| <ItemLink id="gtceu:stainless_steel_gearbox" /> | 2 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:iv_parallel_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Large Electrolysis Chamber

From the controller's tooltip:

* Can parallelize with Parallel Control Hatches.
* Available Recipe Types: Electrolyzer

| | |
|---|---|
| Size (W x H x D) | 5x3x4 |
| Runs | Electrolyzer (234 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:nonconducting_casing" /> | 40 |
| <ItemLink id="gtceu:electrolytic_cell" /> | 12 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:iv_parallel_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Large Electromagnet

From the controller's tooltip:

* Can parallelize with Parallel Control Hatches.
* Available Recipe Types: Electromagnetic Separator, Polarizer

| | |
|---|---|
| Size (W x H x D) | 5x3x4 |
| Runs | Electromagnetic Separator (20 recipes), Polarizer (35 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:nonconducting_casing" /> | 42 |
| <ItemLink id="gtceu:electrolytic_cell" /> | 12 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:iv_parallel_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Large Packaging Machine

From the controller's tooltip:

* Can parallelize with Parallel Control Hatches.
* Available Recipe Types: Packer

| | |
|---|---|
| Size (W x H x D) | 3x3x6 |
| Runs | Packer (3163 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:robust_machine_casing" /> | 44 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:iv_parallel_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Large Assembling Factory

From the controller's tooltip:

* Can parallelize with Parallel Control Hatches.
* Available Recipe Types: Assembler
* Accepts Exactly One Energy Hatch.

| | |
|---|---|
| Size (W x H x D) | 9x3x3 |
| Runs | Assembler (2952 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:large_scale_assembler_casing" /> | 56 |
| <ItemLink id="gtceu:tempered_glass" /> | 9 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:iv_parallel_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Large Circuit Assembling Facility

From the controller's tooltip:

* Can parallelize with Parallel Control Hatches.
* Available Recipe Types: Circuit Assembler
* Accepts Exactly One Energy Hatch.

| | |
|---|---|
| Size (W x H x D) | 7x3x5 |
| Runs | Circuit Assembler (107 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:large_scale_assembler_casing" /> | 59 |
| <ItemLink id="gtceu:assembly_line_grating" /> | 10 |
| <ItemLink id="gtceu:tungstensteel_pipe_casing" /> | 6 |
| <ItemLink id="gtceu:tempered_glass" /> | 4 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:iv_parallel_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Large Arc Smelter

From the controller's tooltip:

* Can parallelize with Parallel Control Hatches.
* Available Recipe Types: Arc Furnace

| | |
|---|---|
| Size (W x H x D) | 5x4x5 |
| Runs | Arc Furnace (4638 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:high_temperature_smelting_casing" /> | 57 |
| <ItemLink id="gtceu:molybdenum_disilicide_coil_block" /> | 6 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:iv_muffler_hatch" /> x1, <ItemLink id="gtceu:iv_parallel_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Large Engraving Laser

From the controller's tooltip:

* Can parallelize with Parallel Control Hatches.
* Available Recipe Types: Laser Engraver

| | |
|---|---|
| Size (W x H x D) | 5x4x5 |
| Runs | Laser Engraver (296 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:laser_safe_engraving_casing" /> | 58 |
| <ItemLink id="gtceu:tempered_glass" /> | 8 |
| <ItemLink id="gtceu:assembly_line_grating" /> | 8 |
| <ItemLink id="gtceu:tungstensteel_pipe_casing" /> | 1 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:iv_parallel_hatch" /> x1, <ItemLink id="gtceu:ulv_output_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Large Sifting Funnel

From the controller's tooltip:

* Can parallelize with Parallel Control Hatches.
* Available Recipe Types: Sifter

| | |
|---|---|
| Size (W x H x D) | 5x5x5 |
| Runs | Sifter (40 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:vibration_safe_casing" /> | 63 |
| <ItemLink id="gtceu:assembly_line_grating" /> | 18 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:iv_parallel_hatch" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Large Crystallization Chamber

From the controller's tooltip:

* Can parallelize with Parallel Control Hatches.
* Available Recipe Types: Autoclave

| | |
|---|---|
| Size (W x H x D) | 3x3x5 |
| Runs | Autoclave (55 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:watertight_casing" /> | 34 |
| <ItemLink id="gtceu:steel_pipe_casing" /> | 3 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:iv_parallel_hatch" /> x1, <ItemLink id="gtceu:ulv_output_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Large Material Press

From the controller's tooltip:

* Can parallelize with Parallel Control Hatches.
* Available Recipe Types: Bender, Compressor, Forge Hammer, Forming Press

| | |
|---|---|
| Size (W x H x D) | 7x3x3 |
| Runs | Bender (1059 recipes), Compressor (775 recipes), Forge Hammer (3555 recipes), Forming Press (93 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:stress_proof_casing" /> | 50 |
| <ItemLink id="gtceu:tempered_glass" /> | 3 |
| <ItemLink id="gtceu:steel_gearbox" /> | 3 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:iv_parallel_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Large Brewing Vat

From the controller's tooltip:

* Can parallelize with Parallel Control Hatches.
* Available Recipe Types: Brewery, Fermenter, Fluid Heater

| | |
|---|---|
| Size (W x H x D) | 5x5x5 |
| Runs | Brewery (30 recipes), Fermenter (1 recipes), Fluid Heater (9 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:corrosion_proof_casing" /> | 58 |
| <ItemLink id="gtceu:molybdenum_disilicide_coil_block" /> | 8 |
| <ItemLink id="gtceu:steel_pipe_casing" /> | 3 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:iv_parallel_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Large Cutting Saw

From the controller's tooltip:

* Can parallelize with Parallel Control Hatches.
* Available Recipe Types: Cutter, Lathe

| | |
|---|---|
| Size (W x H x D) | 7x4x4 |
| Runs | Cutter (2831 recipes), Lathe (454 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:shock_proof_cutting_casing" /> | 77 |
| <ItemLink id="gtceu:tempered_glass" /> | 6 |
| <ItemLink id="gtceu:slicing_blades" /> | 6 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:iv_parallel_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Large Fractionating Distillery

From the controller's tooltip:

* Can parallelize with Parallel Control Hatches.
* Available Recipe Types: Distillation Tower, Distillery

| | |
|---|---|
| Size (W x H x D) | 5x4x5 up to 5x15x5 |
| Shapes | 12 (sizes or variants: the shape button in the 3D view switches) |
| Runs | Distillation Tower (67 recipes), Distillery (253 recipes) |

**Blocks (smallest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:watertight_casing" /> | 43 |
| <ItemLink id="gtceu:steel_pipe_casing" /> | 1 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:iv_input_hatch" /> x1, <ItemLink id="gtceu:maintenance_hatch" /> x1, <ItemLink id="gtceu:iv_energy_input_hatch" /> x1, <ItemLink id="gtceu:iv_output_hatch" /> x1, <ItemLink id="gtceu:iv_output_bus" /> x1, <ItemLink id="gtceu:iv_parallel_hatch" /> x1

**Blocks (largest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:watertight_casing" /> | 120 |
| <ItemLink id="gtceu:steel_pipe_casing" /> | 12 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:iv_output_hatch" /> x12, <ItemLink id="gtceu:iv_input_hatch" /> x1, <ItemLink id="gtceu:maintenance_hatch" /> x1, <ItemLink id="gtceu:iv_energy_input_hatch" /> x1, <ItemLink id="gtceu:iv_output_bus" /> x1, <ItemLink id="gtceu:iv_parallel_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Large Extraction Machine

From the controller's tooltip:

* Can parallelize with Parallel Control Hatches.
* Available Recipe Types: Extractor, Canner

| | |
|---|---|
| Size (W x H x D) | 5x3x3 |
| Runs | Extractor (3696 recipes), Canner (41 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:watertight_casing" /> | 34 |
| <ItemLink id="gtceu:steel_pipe_casing" /> | 2 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:iv_parallel_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Large Extrusion Machine

From the controller's tooltip:

* Can parallelize with Parallel Control Hatches.
* Available Recipe Types: Extruder

| | |
|---|---|
| Size (W x H x D) | 5x3x6 |
| Runs | Extruder (1904 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:stress_proof_casing" /> | 57 |
| <ItemLink id="gtceu:titanium_pipe_casing" /> | 4 |
| <ItemLink id="gtceu:tempered_glass" /> | 4 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:iv_parallel_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Large Solidification Array

From the controller's tooltip:

* Can parallelize with Parallel Control Hatches.
* Available Recipe Types: Fluid Solidifier

| | |
|---|---|
| Size (W x H x D) | 5x4x5 |
| Runs | Fluid Solidifier (1869 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:watertight_casing" /> | 59 |
| <ItemLink id="gtceu:steel_pipe_casing" /> | 8 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:iv_parallel_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Large Wire Factory

From the controller's tooltip:

* Can parallelize with Parallel Control Hatches.
* Available Recipe Types: Wiremill

| | |
|---|---|
| Size (W x H x D) | 5x3x3 |
| Runs | Wiremill (339 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:stress_proof_casing" /> | 32 |
| <ItemLink id="gtceu:titanium_gearbox" /> | 2 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:iv_parallel_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Rotary Hearth Furnace

From the controller's tooltip:

* Can parallelize with Parallel Control Hatches.
* Available Recipe Types: Electric Blast Furnace
* For every 900K above the recipe temperature, a multiplicative 95% energy multiplier is applied pre-overclocking.
* For every 1800K above the recipe temperature, one overclock becomes 100% efficient (perfect overclock).
* For every voltage tier above MV, temperature is increased by 100K.

| | |
|---|---|
| Size (W x H x D) | 13x17x13 |
| Shapes | 10 (sizes or variants: the shape button in the 3D view switches) |
| Runs | Electric Blast Furnace (346 recipes) |

**Blocks (smallest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:high_temperature_smelting_casing" /> | 382 |
| <ItemLink id="gtceu:naquadah_alloy_frame" /> | 132 |
| <ItemLink id="gtceu:cupronickel_coil_block" /> | 96 |
| <ItemLink id="gtceu:robust_machine_casing" /> | 88 |
| <ItemLink id="gtceu:tungstensteel_pipe_casing" /> | 72 |
| <ItemLink id="gtceu:extreme_engine_intake_casing" /> | 40 |
| <ItemLink id="gtceu:tungstensteel_firebox_casing" /> | 28 |
| <ItemLink id="gtceu:heat_vent" /> | 20 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:lv_energy_input_hatch" /> x2, <ItemLink id="gtceu:lv_output_bus" /> x1, <ItemLink id="gtceu:lv_output_hatch" /> x1, <ItemLink id="gtceu:maintenance_hatch" /> x1, <ItemLink id="gtceu:lv_muffler_hatch" /> x1, <ItemLink id="gtceu:lv_input_hatch" /> x1, <ItemLink id="gtceu:lv_input_bus" /> x1

**Blocks (largest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:high_temperature_smelting_casing" /> | 382 |
| <ItemLink id="gtceu:naquadah_alloy_frame" /> | 132 |
| <ItemLink id="gtna:eternal_coil" /> | 96 |
| <ItemLink id="gtceu:robust_machine_casing" /> | 88 |
| <ItemLink id="gtceu:tungstensteel_pipe_casing" /> | 72 |
| <ItemLink id="gtceu:extreme_engine_intake_casing" /> | 40 |
| <ItemLink id="gtceu:tungstensteel_firebox_casing" /> | 28 |
| <ItemLink id="gtceu:heat_vent" /> | 20 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:lv_energy_input_hatch" /> x2, <ItemLink id="gtceu:lv_output_bus" /> x1, <ItemLink id="gtceu:lv_output_hatch" /> x1, <ItemLink id="gtceu:maintenance_hatch" /> x1, <ItemLink id="gtceu:lv_muffler_hatch" /> x1, <ItemLink id="gtceu:lv_input_hatch" /> x1, <ItemLink id="gtceu:lv_input_bus" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Bulk Blast Chiller

From the controller's tooltip:

* Can parallelize with Parallel Control Hatches.
* Available Recipe Types: Vacuum Freezer

| | |
|---|---|
| Size (W x H x D) | 11x7x6 |
| Runs | Vacuum Freezer (224 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:frostproof_machine_casing" /> | 154 |
| <ItemLink id="gtceu:tungstensteel_pipe_casing" /> | 74 |
| <ItemLink id="gtceu:clean_machine_casing" /> | 36 |
| <ItemLink id="gtceu:heat_vent" /> | 26 |
| <ItemLink id="gtceu:tempered_glass" /> | 9 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:iv_parallel_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="08B42E20D7132FA1">Large Machines</QuestLink> (Tier 4 - EV)
