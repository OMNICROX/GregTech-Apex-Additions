---
navigation:
  title: "Distillation Tower"
  parent: gtmultis/gtmultis-index.md
  position: 12
  icon: gtceu:distillation_tower
item_ids:
- gtceu:distillation_tower
---

# Distillation Tower

<Multiblock id="gtceu:distillation_tower" />

**Unlocks:** HV

The **Distillation Tower** splits a fluid into all its fractions at once: oil into fuels and gases, wood tar, liquid
air and many more. A Distillery only gives one output per recipe; the tower gives all of them.

* Built from **Clean Stainless Steel Casings**. The bottom layer holds the controller, the Input Hatch, an Output
  Bus (for solid outputs) and the Energy Hatch.
* Each layer above holds **exactly one Output Hatch**. Outputs go up the tower in the order JEI lists them: the
  first output in the first layer above the bottom, and so on. A recipe with 6 fluid outputs needs 6 layers.
* Normal overclocking, with subtick parallels.

See the [oil processing](../lines/oil.md) line for what to do with each fraction.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network. It has 11 shapes (sizes or variants): the shape button flips through them.
2. **Power it.** Its recipes run from **MV to UHV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** fluids in through **Input Hatches** (up to 1 fluid per recipe); products out through **Output Buses**; fluid products out through **Output Hatches** (up to 11).
4. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
5. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

| | |
|---|---|
| Size (W x H x D) | 3x3x3 up to 3x13x3 |
| Shapes | 11 (sizes or variants: the shape button in the 3D view switches) |
| Runs | Distillation Tower (67 recipes) |

**Blocks (smallest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:clean_machine_casing" /> | 19 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:hv_output_hatch" /> x2, <ItemLink id="gtceu:hv_output_bus" /> x1, <ItemLink id="gtceu:maintenance_hatch" /> x1, <ItemLink id="gtceu:hv_energy_input_hatch" /> x1, <ItemLink id="gtceu:hv_input_hatch" /> x1

**Blocks (largest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:clean_machine_casing" /> | 89 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:hv_output_hatch" /> x12, <ItemLink id="gtceu:hv_output_bus" /> x1, <ItemLink id="gtceu:maintenance_hatch" /> x1, <ItemLink id="gtceu:hv_energy_input_hatch" /> x1, <ItemLink id="gtceu:hv_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtceu:distillation_tower" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="114B377496C3DCC0">Distillation Tower</QuestLink> (Tier 3 - HV)
