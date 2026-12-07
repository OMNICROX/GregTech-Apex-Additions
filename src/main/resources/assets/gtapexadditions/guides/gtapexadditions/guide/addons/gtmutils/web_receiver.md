---
navigation:
  title: "Wireless Energy Bridge Receiver"
  parent: addons/gtmutils/gtmutils-index.md
  position: 1
  icon: gtmutils:web_receiver
item_ids:
- gtmutils:web_receiver
---

# Wireless Energy Bridge Receiver

<Multiblock id="gtmutils:web_receiver" />

**From:** GTMUtils

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **How it works:** it has no normal recipe list; it does its job directly, through its controller GUI and the rules in the description and tooltip on this page.
3. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* tooltip.web_receiver_machine.purpose
* Can combine any number of Energy Inputs into any number of Energy Outputs.
* tooltip.web_receiver_machine.frequencies

| | |
|---|---|
| Size (W x H x D) | 5x8x5 |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:high_power_casing" /> | 24 |
| <ItemLink id="gtceu:naquadah_alloy_frame" /> | 16 |
| <ItemLink id="gtceu:superconducting_coil" /> | 14 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_energy_output_hatch" /> x2, <ItemLink id="gtmthings:iv_256a_wireless_laser_source_hatch" /> x1, <ItemLink id="gtceu:iv_substation_output_hatch_64a" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtmutils:web_receiver" limit="1" fallbackText="See JEI for the controller recipe." />
