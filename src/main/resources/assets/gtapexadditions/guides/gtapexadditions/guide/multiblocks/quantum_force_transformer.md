---
navigation:
  title: "Quantum Force Transformer"
  parent: multiblocks/multiblocks-index.md
  position: 37
  icon: gtapexadditions:quantum_force_transformer
categories:
- processing
item_ids:
- gtapexadditions:quantum_force_transformer
---

# Quantum Force Transformer

<Multiblock id="gtapexadditions:quantum_force_transformer" />

**Tier:** UHV · **Kind:** Processing · **From:** GT++ (GTNH)

Whole processing lines in one step. Every recipe needs a catalyst in an input bus (not consumed).

## Building it

In the 3D view, left drag rotates, the scroll wheel zooms and right or middle drag pans; right-click a block to see what
that spot accepts. The buttons beside it zoom, reset the view, switch between shapes, show where hatches can go and
list every block you need; the sliders under it pick a tier or show one layer at a time. The
[Multiblock Configurator](../items/structure-upgrader.md) builds it for you.

## Running the Quantum Force Transformer

It runs whole GT++ processing chains in one step (the rare earths, the platinum group, nuclear lines...).

1. **Catalysts:** every recipe needs its catalyst in an input bus. It is not used up, and **the number of catalysts
   sets the maximum parallels**, so put in a stack.
2. **Manipulators** in the structure set the **crafting tier** (which recipes it can run); **Shielding Cores** set the
   **focus tier** (how strong the boosts are). Every Manipulator must be the same tier, and every Shielding Core; the Configurator upgrades them all at once.
3. **Outputs:** each recipe has several outputs with an equal chance each. Two plasmas change that:
   * **Neptunium Plasma + a programmed circuit** focuses one output (circuit 0 = the first output in JEI).
   * **Fermium Plasma** raises the chance of every output.
   * Plasma use: focus tier x 4 x sqrt(parallels) L/s. **Running out voids the run**, so keep both stocked.
4. Power with energy hatches; JEI shows each recipe's tier.

## Reference

From the controller's tooltip:

* Machine Type: Quantum Force Transformer
* Allows complex processing lines to be performed instantly in one step
* Every recipe requires a catalyst in an input bus; it is not consumed
* The number of catalysts sets the maximum parallels
* Each output has an equal chance; higher focus tiers make the boosts stronger
* Neptunium Plasma + a Programmed Circuit focuses one output (circuit 0 = first output)
* Fermium Plasma raises the chance of every output
* Plasma use: focus tier × 4 × √parallels L/s; running out voids the run
* Manipulators set the crafting tier, Shielding Cores set the focus tier
* Ported from GT New Horizons (GT++)

| | |
|---|---|
| Size (W x H x D) | 15x21x15 |
| Runs | Quantum Force Transformer (12 recipes) |

**Blocks**

| Block | Count |
|---|---|
| **Neutron Pulse Manipulator** | 236 |
| **Force Field Glass** | 224 |
| **Quantum Force Conductor** | 177 |
| **Particle Containment Casing** | 151 |
| **Neutron Shielding Core** | 142 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:quantum_force_transformer" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="04783DD3CA5C7092">Infinity Infused Manipulator</QuestLink> (Tier 11 - UIV)
* <QuestLink id="34880A6A2BC1FC95">Cosmic Fabric Manipulator</QuestLink> (Tier 10 - UEV)
* <QuestLink id="4C74B65EF71F8365">Catalysts</QuestLink> (Tier 9 - UHV)
* <QuestLink id="4DF897746D26126B">SpaceTime Continuum Ripper</QuestLink> (Tier 12 - UXV)
* <QuestLink id="54344366EFEABF73">Quantum Force Transformer</QuestLink> (Tier 9 - UHV)
