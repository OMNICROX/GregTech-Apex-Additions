---
navigation:
  title: "Transcendent Plasma Mixer"
  parent: addons/gtna/gtna-index.md
  position: 77
  icon: gtna:transcendent_plasma_mixer
item_ids:
- gtna:transcendent_plasma_mixer
---

# Transcendent Plasma Mixer

<Multiblock id="gtna:transcendent_plasma_mixer" />

**From:** GTNA

**Runs:** Transcendent Plasma Mixer

## What it does

* Machine Type: Transcendent Mixer, TPM
* Assisting in all your DTPF needs!
* Set the amount of parallels with a Parallel Hatch
* All inputs scale, except time...
* Power is only pulled from wireless networks
* Cost per parallel: EU multiplier (10) × EU/t × duration, paid when the recipe starts

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power comes wirelessly.** It draws EU from your wireless network instead of energy hatches; see [Wireless energy](../../gregtech/wireless-energy.md). Bind it to your network as its tooltip says.
3. **Connect inputs and outputs:** items in through **Input Buses**; fluids in through **Input Hatches** (up to 20 fluids per recipe); fluid products out through **Output Hatches**. With this many ingredients an ME Input Bus / Hatch or an ME Pattern Buffer saves a lot of piping.
4. **Set the programmed circuit.** Most of its recipes (8 of 8) are picked by a [programmed circuit](../../gregtech/programmed-circuits.md): set it in the input bus's circuit slot; JEI shows the number for each recipe.
5. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

| | |
|---|---|
| Size (W x H x D) | 5x7x5 |
| Runs | Transcendent Plasma Mixer (8 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtapexadditions:dimensionally_transcendent_casing" /> | 48 |
| <ItemLink id="gtna:dimension_injection_casing" /> | 33 |
| <ItemLink id="gtna:plasma_forge_bridge_casing" /> | 16 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_hatch" /> x2, <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:transcendent_plasma_mixer" limit="1" fallbackText="See JEI for the controller recipe." />
