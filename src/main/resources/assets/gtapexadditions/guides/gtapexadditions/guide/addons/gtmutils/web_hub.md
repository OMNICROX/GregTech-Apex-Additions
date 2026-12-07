---
navigation:
  title: "Wireless Energy Bridge Hub"
  parent: addons/gtmutils/gtmutils-index.md
  position: 0
  icon: gtmutils:web_hub
item_ids:
- gtmutils:web_hub
---

# Wireless Energy Bridge Hub

<Multiblock id="gtmutils:web_hub" />

**From:** GTMUtils

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **How it works:** it has no normal recipe list; it does its job directly, through its controller GUI and the rules in the description and tooltip on this page.
3. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* tooltip.web_hub_machine.purpose
* Can combine any number of Energy Inputs into any number of Energy Outputs.
* tooltip.web_hub_machine.frequencies

| | |
|---|---|
| Size (W x H x D) | 9x8x9 |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:high_power_casing" /> | 58 |
| <ItemLink id="gtceu:palladium_substation" /> | 37 |
| <ItemLink id="gtceu:superconducting_coil" /> | 27 |
| <ItemLink id="gtceu:neutronium_frame" /> | 24 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtmthings:iv_256a_wireless_laser_target_hatch" /> x1, <ItemLink id="gtceu:iv_substation_input_hatch_64a" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtmutils:web_hub" limit="1" fallbackText="See JEI for the controller recipe." />
