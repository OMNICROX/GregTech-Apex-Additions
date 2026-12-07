---
navigation:
  title: "Network Switch"
  parent: gtmultis/gtmultis-index.md
  position: 200
  icon: gtceu:network_switch
item_ids:
- gtceu:network_switch
---

# Network Switch

<Multiblock id="gtceu:network_switch" />

**Tier:** ZPM

Routes computation (CWU) from any number of computation reception hatches to any number of transmission hatches: one research station or assembly line can draw from several data banks and HPCAs, or one HPCA can feed many machines. It uses a little EU per data hatch.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Route computation:** add Computation Data Reception Hatches (in) and Transmission Hatches (out) and connect them with optical cables; it passes CWU from all inputs to all outputs. A little EU per hatch.
3. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
4. **Data:** it reads research data (data sticks / orbs in a data access hatch) or computation (CWU from an HPCA or data bank network), as its recipes say.
5. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Ethernet Hub
* Used to route and distribute Computation.
* Can combine any number of Computation Receivers into any number of Computation Transmitters.
* Uses 7,680 EU/t per Computation Data Hatch.

| | |
|---|---|
| Size (W x H x D) | 3x3x3 |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:computer_casing" /> | 19 |
| <ItemLink id="gtceu:advanced_computer_casing" /> | 1 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:computation_transmitter_hatch" /> x3, <ItemLink id="gtceu:maintenance_hatch" /> x1, <ItemLink id="gtceu:luv_energy_input_hatch" /> x1, <ItemLink id="gtceu:computation_receiver_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtceu:network_switch" limit="1" fallbackText="See JEI for the controller recipe." />
