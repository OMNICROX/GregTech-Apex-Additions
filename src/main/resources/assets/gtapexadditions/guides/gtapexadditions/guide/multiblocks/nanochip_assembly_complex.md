---
navigation:
  title: "Nanochip Assembly Complex"
  parent: multiblocks/multiblocks-index.md
  position: 33
  icon: gtapexadditions:nanochip_assembly_complex
categories:
- assembly
item_ids:
- gtapexadditions:nanochip_assembly_complex
---

# Nanochip Assembly Complex

<Multiblock id="gtapexadditions:nanochip_assembly_complex" />

**Tier:** UV · **Kind:** Assembly · **From:** GTNH

Every circuit recipe from the circuit assembler and the assembly line (circuits only), in bulk.

## Building it

In the 3D view, left drag rotates, the scroll wheel zooms and right or middle drag pans; right-click a block to see what
that spot accepts. The buttons beside it zoom, reset the view, switch between shapes, show where hatches can go and
list every block you need; the sliders under it pick a tier or show one layer at a time. The
[Multiblock Configurator](../items/structure-upgrader.md) builds it for you.

## Running the Nanochip Assembly Complex

It makes **every circuit**: the Circuit Assembler's recipes and the Assembly Line's circuit recipes.

1. **Modules** go in the **3x3 bay on the roof**. A Firewall Projection Casing marks an empty spot. The
   **Assembly Matrix** module is required; the others each unlock a family of circuits (the controller lists which
   module each recipe needs): Board Processor, Cutting Chamber, Wire Tracer, Etching Array, Biological Coordination,
   Optical Organizer, Encasement Wrapper, Part Processor.
2. **32 parallels per installed module**, and perfect overclocks: more modules = faster everything.
3. Power, input buses (an ME bus or pattern buffer suits it), input hatches for solder, output bus.
4. Assembly Line circuits still need their **research data**, as in the normal Assembly Line.

## Reference

From the controller's tooltip:

* Machine Type: Nanochip Assembly Complex
* Handles all your circuit assembling needs: every circuit recipe from the
* Circuit Assembler and the Assembly Line (circuits only)
* Install modules in the 3x3 bay on the roof (Firewall Casing = empty):
* Assembly Matrix (required), Board Processor, Cutting Chamber, Wire Tracer,
* Etching Array, Biological Coordination, Optical Organizer, Encasement Wrapper,
* Part Processor - each unlocks a circuit family (see the controller)
* 32 parallels per installed module, perfect overclocks
* Ported from GT New Horizons 2.9 (condensed)

| | |
|---|---|
| Size (W x H x D) | 63x63x80 |
| Runs | Circuit Assembler (107 recipes), Assembly Line (453 recipes) |

**Blocks**

| Block | Count |
|---|---|
| **Nanochip Reinforcement Casing** | 3958 |
| <ItemLink id="gtapexadditions:borosilicate_glass" /> | 2226 |
| **Nanochip Mesh Interface Casing** | 1670 |
| **Nanochip Computational Matrix Casing** | 721 |
| <ItemLink id="gtceu:naquadah_frame" /> | 53 |
| **Nanochip Module: Assembly Matrix** | 48 |
| **Nanochip Firewall Projection Casing** | 32 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:basic_data_access_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:nanochip_assembly_complex" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="03EECD4278ED6707">Nanochip Assembly Complex</QuestLink> (Tier 8 - UV)
* <QuestLink id="671ADED46280F76C">Nanochip Modules</QuestLink> (Tier 8 - UV)
