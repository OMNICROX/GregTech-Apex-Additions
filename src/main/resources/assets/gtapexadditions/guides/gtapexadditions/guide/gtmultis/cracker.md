---
navigation:
  title: "Oil Cracking Unit"
  parent: gtmultis/gtmultis-index.md
  position: 17
  icon: gtceu:cracker
item_ids:
- gtceu:cracker
---

# Oil Cracking Unit

<Multiblock id="gtceu:cracker" />

**Unlocks:** HV

The **Oil Cracking Unit** cracks heavy fuels and gases with **steam** or **hydrogen** into lighter, more useful
products (for example heavy fuel into light fuel and naphtha, ethane into ethylene). Cracked products then go into the
[Distillation Tower](distillation_tower.md).

* Coils lower its energy use: each coil tier above Cupronickel saves 10%.
* See the [oil processing](../lines/oil.md) line for which cracked products to make.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network. It has 10 shapes (sizes or variants): the shape button flips through them.
2. **Power it.** Its recipes run from **MV to UV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses**; fluids in through **Input Hatches** (up to 2 fluids per recipe); fluid products out through **Output Hatches**.
4. **Set the programmed circuit.** Most of its recipes (38 of 38) are picked by a [programmed circuit](../gregtech/programmed-circuits.md): set it in the input bus's circuit slot; JEI shows the number for each recipe.
5. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
6. **Muffler:** its muffler hatch must face open air (nothing in front of it), or the machine stops.
7. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Every coil after Cupronickel reduces energy usage by 10%.
* Makes Oil useful

| | |
|---|---|
| Size (W x H x D) | 5x3x3 |
| Shapes | 10 (sizes or variants: the shape button in the 3D view switches) |
| Runs | Cracker (38 recipes) |

**Blocks (smallest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:clean_machine_casing" /> | 18 |
| <ItemLink id="gtceu:cupronickel_coil_block" /> | 16 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:lv_energy_input_hatch" /> x2, <ItemLink id="gtceu:lv_input_hatch" /> x1, <ItemLink id="gtceu:lv_input_bus" /> x1, <ItemLink id="gtceu:lv_muffler_hatch" /> x1, <ItemLink id="gtceu:maintenance_hatch" /> x1, <ItemLink id="gtceu:lv_output_hatch" /> x1

**Blocks (largest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:clean_machine_casing" /> | 18 |
| <ItemLink id="gtna:eternal_coil" /> | 16 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:lv_energy_input_hatch" /> x2, <ItemLink id="gtceu:lv_input_hatch" /> x1, <ItemLink id="gtceu:lv_input_bus" /> x1, <ItemLink id="gtceu:lv_muffler_hatch" /> x1, <ItemLink id="gtceu:maintenance_hatch" /> x1, <ItemLink id="gtceu:lv_output_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtceu:cracker" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="5D6460664D4AD597">Cracker</QuestLink> (Tier 3 - HV)
