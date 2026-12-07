---
navigation:
  title: "Active Transformer"
  parent: gtmultis/gtmultis-index.md
  position: 41
  icon: gtceu:active_transformer
item_ids:
- gtceu:active_transformer
---

# Active Transformer

<Multiblock id="gtceu:active_transformer" />

**Unlocks:** IV

The **Active Transformer** combines **any number of Energy Hatches** (inputs) into **any number of Dynamo Hatches**
(outputs), at any tiers, and works with **laser hatches** to send huge amounts of power over long distances through
laser pipes.

* Typical uses: turn many amps of one voltage into fewer amps of a higher one, or feed a laser line.
* In Apex the "harmless active transformers" option is off: a formed transformer holding energy explodes if its
  structure breaks. Empty it before you change it.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Transform energy:** any energy or laser input hatches in, any dynamo or laser output hatches out; it passes all power through. Empty it before you break it: in Apex a charged transformer explodes if its structure breaks.
3. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Transformers: Lasers in Disguise
* Can combine any number of Energy Inputs into any number of Energy Outputs.
* Can transmit power at incredible distance with Lasers.

| | |
|---|---|
| Size (W x H x D) | 3x3x3 |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:high_power_casing" /> | 18 |
| <ItemLink id="gtceu:superconducting_coil" /> | 1 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_energy_output_hatch" /> x2, <ItemLink id="gtceu:iv_substation_output_hatch_64a" /> x1, <ItemLink id="gtmthings:iv_256a_wireless_laser_source_hatch" /> x1, <ItemLink id="gtceu:iv_substation_input_hatch_64a" /> x1, <ItemLink id="gtmthings:iv_256a_wireless_laser_target_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtceu:active_transformer" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="158EEF40E4B5628E">Laser Hatches</QuestLink> (Tier 6 - LuV)
