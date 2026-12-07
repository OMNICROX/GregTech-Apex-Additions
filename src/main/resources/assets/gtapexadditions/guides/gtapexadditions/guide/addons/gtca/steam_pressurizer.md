---
navigation:
  title: "Steam Pressurizer"
  parent: addons/gtca/gtca-index.md
  position: 31
  icon: gtca:steam_pressurizer
item_ids:
- gtca:steam_pressurizer
---

# Steam Pressurizer

<Multiblock id="gtca:steam_pressurizer" />

**From:** GTCA

**Runs:** Steam Pressurizer

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Feed it steam.** It runs on steam, not EU: pipe steam into its steam input hatch (boilers, or the wireless steam network where it has a wireless steam hatch).
3. **Connect inputs and outputs:** fluids in through **Input Hatches** (up to 1 fluid per recipe); fluid products out through **Output Hatches**.
4. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

| | |
|---|---|
| Size (W x H x D) | 5x2x2 |
| Runs | Steam Pressurizer (1 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:solid_machine_casing" /> | 10 |
| <ItemLink id="gtceu:tempered_glass" /> | 3 |
| <ItemLink id="gtceu:steel_pipe_casing" /> | 3 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtca:steam_pressurizer" limit="1" fallbackText="See JEI for the controller recipe." />
