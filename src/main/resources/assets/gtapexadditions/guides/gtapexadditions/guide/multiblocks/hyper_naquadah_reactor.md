---
navigation:
  title: "Hyper Naquadah Reactors"
  parent: multiblocks/multiblocks-index.md
  position: 200
  icon: gtapexadditions:hyper_naquadah_reactor
item_ids:
- gtapexadditions:hyper_naquadah_reactor
- gtapexadditions:advanced_hyper_naquadah_reactor
---

# Hyper Naquadah Reactors

<Multiblock id="gtapexadditions:hyper_naquadah_reactor" />

**Tier:** UHV

GT-Not-Leisure's reactors for the naquadah fuels: each Hyper reaction burns naquadah fuel with a catalyst for a fixed EU/t per parallel. The Hyper reactor runs the MkI-MkIV reactions; the Advanced one runs all of them, MkV and MkVI included. A boost fluid raises the parallels, power and speed (see the tooltip numbers below). Power the dynamo hatches cannot take is lost, so give it enough dynamos.

## Running the Hyper Naquadah Reactors

1. Each **Hyper reaction** burns Naquadah Fuel with a catalyst (JEI's Hyper Naquadah Reaction page) for a fixed EU/t per
   parallel. The Hyper reactor runs MkI-MkIV reactions; the **Advanced** one runs all of them.
2. **Parallels:** Hyper 4, or **16** with 50 L/s Naquadah Gas at the start of a run (and x8 power, x4 speed);
   Advanced 16, or **64** with 100 L/s Molten SpaceTime (x16 power, x4 speed).
3. Power goes out through **dynamo / laser hatches**. Power they can't take is lost, so size them for the boosted output.

## Reference

### Hyper Naquadah Reactor

From the controller's tooltip:

* Machine Type: Naquadah Reactor
* Burns Naquadah Fuel with a catalyst for a fixed EU/t per parallel
* Runs MkI-MkIV reactions; MkV / MkVI need the Advanced reactor
* Parallels: 4, or 16 with 50 L/s Naquadah Gas at the start of a run
* Boost also gives x8 power and x4 speed
* Power the hatches can't take is lost
* After GT Not Leisure (GTNH addon), tuned for Apex

| | |
|---|---|
| Size (W x H x D) | 27x21x21 |
| Runs | Hyper Naquadah Reaction (12 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtapexadditions:molecular_casing" /> | 674 |
| <ItemLink id="gtapexadditions:radiant_naquadah_alloy_casing" /> | 598 |
| **Space Elevator Base Casing** | 400 |
| <ItemLink id="gtceu:neutronium_frame" /> | 44 |
| **Reinforced Fusion Glass** | 30 |
| <ItemLink id="gtceu:high_power_casing" /> | 24 |
| <ItemLink id="gtna:containment_field_generator" /> | 8 |
| **Hyper Core** | 7 |
| **Neutron Pipe Block** | 4 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_output_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Advanced Hyper Naquadah Reactor

From the controller's tooltip:

* Machine Type: Naquadah Reactor
* Burns Naquadah Fuel with a catalyst for a fixed EU/t per parallel
* Runs every Hyper reaction (MkI-MkVI)
* Parallels: 16, or 64 with 100 L/s Molten SpaceTime at the start of a run
* Boost also gives x16 power and x4 speed
* Power the hatches can't take is lost
* After GT Not Leisure (GTNH addon), tuned for Apex

| | |
|---|---|
| Size (W x H x D) | 35x19x36 |
| Runs | Hyper Naquadah Reaction (12 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtapexadditions:dimensionally_transcendent_casing" /> | 880 |
| **Magnetic Flux Casing** | 772 |
| <ItemLink id="gtca:high_energy_ultraviolet_emitter_casing" /> | 489 |
| **Hyper Core** | 278 |
| <ItemLink id="gtna:dyson_receiver_casing" /> | 144 |
| <ItemLink id="gtceu:naquadria_frame" /> | 108 |
| <ItemLink id="gtna:containment_field_generator" /> | 32 |
| <ItemLink id="gtna:plasma_forge_bridge_casing" /> | 12 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_energy_output_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtceu:ulv_output_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:hyper_naquadah_reactor" limit="1" fallbackText="See JEI for the controller recipe." />
<GTRecipesFor id="gtapexadditions:advanced_hyper_naquadah_reactor" limit="1" fallbackText="See JEI for the controller recipe." />
