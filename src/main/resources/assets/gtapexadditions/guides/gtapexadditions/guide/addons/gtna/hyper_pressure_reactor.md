---
navigation:
  title: "Hyper Pressure Reactor"
  parent: addons/gtna/gtna-index.md
  position: 25
  icon: gtna:hyper_pressure_reactor
item_ids:
- gtna:hyper_pressure_reactor
---

# Hyper Pressure Reactor

<Multiblock id="gtna:hyper_pressure_reactor" />

**From:** GTNA

**Runs:** High Pressure Reactor

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV to HV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** fluids in through **Input Hatches** (up to 2 fluids per recipe); fluid products out through **Output Hatches**.
4. **Glass sets the energy tier.** Its glass caps the energy hatch tier; see [Glass tiers](../../gregtech/glass-tiers.md).
5. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Main Function: Pressure-based fluid reaction chamber.
* Requires no Energy or Steam to operate (logic only).
* Max Parallel: Max Parallel: 1
* ──────────────────────────────
* Source: GT: Not Leisure (GTNL)

| | |
|---|---|
| Size (W x H x D) | 15x3x15 |
| Runs | Hyper Pressure Reactor (4 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtna:hyper_pressure_breel_casing" /> | 78 |
| <ItemLink id="gtna:borosilicate_glass" /> | 45 |
| <ItemLink id="gtna:breel_pipe_casing" /> | 32 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_output_hatch" /> x2, <ItemLink id="gtceu:ulv_input_hatch" /> x2

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:hyper_pressure_reactor" limit="1" fallbackText="See JEI for the controller recipe." />
