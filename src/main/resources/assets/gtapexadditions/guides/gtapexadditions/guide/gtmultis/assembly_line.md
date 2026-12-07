---
navigation:
  title: "Assembly Line"
  parent: gtmultis/gtmultis-index.md
  position: 20
  icon: gtceu:assembly_line
item_ids:
- gtceu:assembly_line
---

# Assembly Line

<Multiblock id="gtceu:assembly_line" />

**Unlocks:** IV

The **Assembly Line** makes the big components of the late game: LuV and higher motors, pumps, field generators,
fusion parts, high-tier circuits and machine hulls. Every recipe needs **research data** first.

## Research

* Early recipes are researched in a **Scanner**: put the item (shown in JEI) and an empty **Data Stick** in.
* Later recipes need a **Data Orb** or **Data Module** and the [Research Station](research.md).
* The finished data goes into a **Data Access Hatch** on the Assembly Line (or, for many recipes, a
  [Data Bank](research.md) connected with optical cables).

## Building it

* 5 to 16 slices long. Each slice holds one **Input Bus** at the bottom; the first slice holds the controller.
* **Item order matters in Apex**: the first ingredient goes in the first bus (next to the controller), the second in
  the second, and so on. **Fluids are ordered too**: put each fluid in the hatches in the order JEI lists them.
* Energy Hatches go on the top; the Output Bus is at the far end.
* Normal overclocks, no subtick parallels.

Use [distinct buses](../gregtech/multiblock-basics.md) only where needed; with ordered inputs the Assembly Line
already reads each bus by position. Many players feed each bus from its own ME Input Bus or interface.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network. It has 13 shapes (sizes or variants): the shape button flips through them.
2. **Power it.** Its recipes run from **LV to MAX**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 15 different items); fluids in through **Input Hatches** (up to 4 fluids per recipe); products out through **Output Buses**. With this many ingredients an ME Input Bus / Hatch or an ME Pattern Buffer saves a lot of piping.
4. Some recipes (6) need a [programmed circuit](../gregtech/programmed-circuits.md): JEI shows the number.
5. **Data:** it reads research data (data sticks / orbs in a data access hatch) or computation (CWU from an HPCA or data bank network), as its recipes say.
6. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

| | |
|---|---|
| Size (W x H x D) | 5x4x3 up to 17x4x3 |
| Shapes | 13 (sizes or variants: the shape button in the 3D view switches) |
| Runs | Assembly Line (453 recipes) |

**Blocks (smallest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:solid_machine_casing" /> | 14 |
| <ItemLink id="gtceu:laminated_glass" /> | 10 |
| <ItemLink id="gtceu:assembly_line_grating" /> | 8 |
| <ItemLink id="gtceu:assembly_line_unit" /> | 5 |
| <ItemLink id="gtceu:assembly_line_casing" /> | 5 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_bus" /> x4, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:basic_data_access_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1

**Blocks (largest shape)**

| Block | Count |
|---|---|
| <ItemLink id="gtceu:solid_machine_casing" /> | 50 |
| <ItemLink id="gtceu:laminated_glass" /> | 34 |
| <ItemLink id="gtceu:assembly_line_grating" /> | 32 |
| <ItemLink id="gtceu:assembly_line_unit" /> | 17 |
| <ItemLink id="gtceu:assembly_line_casing" /> | 17 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_input_bus" /> x16, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1, <ItemLink id="gtceu:basic_data_access_hatch" /> x1, <ItemLink id="gtmthings:ulv_huge_item_export_bus" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtceu:assembly_line" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="4C0004B8AC067C32">Assembly Line</QuestLink> (Tier 5 - IV)
* <QuestLink id="734D5E2C8E00EF74">LuV Components</QuestLink> (Tier 6 - LuV)
