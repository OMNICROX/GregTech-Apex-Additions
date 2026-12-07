---
navigation:
  title: "Artificial Star"
  parent: addons/gtna/gtna-index.md
  position: 2
  icon: gtna:annihilate_generator
item_ids:
- gtna:annihilate_generator
---

# Artificial Star

<Multiblock id="gtna:annihilate_generator" />

**From:** GTNA

**Runs:** Annihilation Generator

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Take the power out.** This multiblock makes EU: put **Dynamo Hatches** (or laser source hatches) on it and cable them to your network. A dynamo of a higher tier carries more per amp; if power has nowhere to go, the machine stops or wastes it.
3. **Connect inputs and outputs:** items in through **Input Buses**; products out through **Output Buses**.
4. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Does not lose energy efficiency when overclocked.
* Supports Laser or up to 16 Wireless Dynamos. Infinity supports one Nexus Network Output Terminal or 16 MAX 1,048,576A dynamos at base speed.
* Available Recipe Types: Annihilation Generator
* Artificial Star
* Recipe Types: Annihilation Generator
* ──────────────────────────────
* Source: GregTech Odyssey (GTO)

| | |
|---|---|
| Size (W x H x D) | 121x112x109 |
| Runs | Annihilation Generator (7 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtna:hyper_mechanical_casing" /> | 17604 |
| <ItemLink id="gtna:naquadah_alloy_casing" /> | 11539 |
| <ItemLink id="gtna:graviton_field_constraint_casing" /> | 2839 |
| <ItemLink id="gtna:dyson_receiver_casing" /> | 1336 |
| <ItemLink id="gtna:degenerate_rhenium_constrained_casing" /> | 1021 |
| <ItemLink id="gtna:annihilate_core" /> | 977 |
| <ItemLink id="gtna:dyson_control_casing" /> | 628 |
| <ItemLink id="gtna:hollow_casing" /> | 555 |
| <ItemLink id="gtceu:fusion_glass" /> | 253 |
| <ItemLink id="gtna:dyson_control_toroid" /> | 213 |
| <ItemLink id="gtna:rhenium_reinforced_energy_glass" /> | 152 |
| <ItemLink id="gtceu:high_power_casing" /> | 25 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_energy_output_hatch" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtna:annihilate_generator" limit="1" fallbackText="See JEI for the controller recipe." />
