---
navigation:
  title: "Primitive Distillation Tower"
  parent: addons/gtna/gtna-index.md
  position: 42
  icon: gtna:primitive_distillation_tower
item_ids:
- gtna:primitive_distillation_tower
---

# Primitive Distillation Tower

<Multiblock id="gtna:primitive_distillation_tower" />

**From:** GTNA

**Runs:** Distillation Tower

## What it does

* Machine Type: Distillation Tower. Can only output 6 types of fluids.
* Consumes only 75% of the normal steam requirement. Can only process MV tier recipes or lower.
* Structure: primitive tower: 3x3 steel firebox base, five hollow steel hull layers, and a closed top layer.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Feed it steam.** It runs on steam, not EU: pipe steam into its steam input hatch (boilers, or the wireless steam network where it has a wireless steam hatch).
3. **Connect inputs and outputs:** fluids in through **Input Hatches** (up to 1 fluid per recipe); products out through **Output Buses**; fluid products out through **Output Hatches** (up to 11).
4. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

| | |
|---|---|
| Size (W x H x D) | 3x7x3 |
| Runs | Distillation Tower (67 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:steel_machine_casing" /> | 43 |
| <ItemLink id="gtceu:steel_firebox_casing" /> | 7 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:lv_output_hatch" /> x6, <ItemLink id="gtceu:steam_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:primitive_distillation_tower" limit="1" fallbackText="See JEI for the controller recipe." />
