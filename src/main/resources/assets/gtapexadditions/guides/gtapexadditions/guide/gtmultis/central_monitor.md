---
navigation:
  title: "Central Monitor"
  parent: gtmultis/gtmultis-index.md
  position: 200
  icon: gtceu:central_monitor
item_ids:
- gtceu:central_monitor
---

# Central Monitor

<Multiblock id="gtceu:central_monitor" />

**Tier:** HV

A wall of screens that shows the fluids, items, energy and state of machines. Split the screens into groups (left click to select, then Create group), put a module in each group in its settings page, and right-click a component to set the group's target. For a target outside the structure, put a wireless transmitter cover on it, right-click the cover with a data stick and put the stick in a data access hatch in the monitor. It costs a little EU per screen; the screen can be 3x2 up to a large wall (set its height in the GUI before forming).

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Group the screens** (left-click to select, then Create group), put a **module** in each group from its settings page, and right-click a component to set what the group watches. It uses a little EU per screen.
3. **Data:** it reads research data (data sticks / orbs in a data access hatch) or computation (CWU from an HPCA or data bank network), as its recipes say.
4. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

| | |
|---|---|
| Size (W x H x D) | 3x4x1 |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:frostproof_machine_casing" /> | 9 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:basic_data_access_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtceu:central_monitor" limit="1" fallbackText="See JEI for the controller recipe." />
