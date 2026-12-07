---
navigation:
  title: "Vacuum Freezer"
  parent: gtmultis/gtmultis-index.md
  position: 10
  icon: gtceu:vacuum_freezer
item_ids:
- gtceu:vacuum_freezer
---

# Vacuum Freezer

<Multiblock id="gtceu:vacuum_freezer" />

**Unlocks:** HV

The **Vacuum Freezer** cools **hot ingots** from the Electric Blast Furnace into normal ingots, and freezes gases
and fluids (water into ice, air into liquid air, and so on). Anything hotter than 1,750 K leaves the EBF as a hot
ingot, so from stainless steel and titanium on you need one.

* A 3x3x3 of **Frost Proof Machine Casings** with the controller in the middle of one side.
* Buses and hatches replace casings anywhere. Normal overclocking, with subtick parallels.

The GCYM **Bulk Blast Chiller** is the large version, with parallels (see [GCYM Large Machines](gcym.md)).

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network.
2. **Power it.** Its recipes run from **LV to UXV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses**; fluids in through **Input Hatches** (up to 2 fluids per recipe); products out through **Output Buses**; fluid products out through **Output Hatches**.
4. **Maintenance:** it needs a maintenance hatch. A configurable or auto-maintenance hatch saves you fixing it by hand.
5. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

| | |
|---|---|
| Size (W x H x D) | 3x3x3 |
| Runs | Vacuum Freezer (224 recipes) |

**Blocks**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:frostproof_machine_casing" /> | 19 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_output_hatch" /> x1, <ItemLink id="gtceu:ulv_input_bus" /> x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:cleaning_maintenance_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtceu:vacuum_freezer" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="26339FB63FAAB754">Vacuum Freezer</QuestLink> (Tier 3 - HV)
