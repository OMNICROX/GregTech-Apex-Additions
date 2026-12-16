---
navigation:
  title: "Multiblock Configurator"
  parent: items/items-index.md
  position: 10
  icon: gtapexadditions:structure_upgrader
item_ids:
- gtapexadditions:structure_upgrader
---

# Multiblock Configurator

<ItemImage id="gtapexadditions:structure_upgrader" scale="2" />

**When: MV** (assembler). A digital wrench that knows every GregTech multiblock's blueprint.

**Sneak + right-click a multiblock controller** to open it. The window has tabs:

* **Structure** (when it isn't formed): every empty spot and every block that doesn't fit, not just the first one,
  with what each spot needs and where it is. **What to bring** lists the blocks with how many you have. **Build
  missing blocks** places them, **Swap wrong blocks** takes out the ones that don't fit (they go back to you) and builds
  the right ones, and **Show in world** outlines every problem spot through walls for a minute (blue: empty, red: wrong).
* **Overview:** whether the multi is formed, what it is short of, and one-click actions: **build it** (place every
  missing block), **build the next stage** of a staged multi, **upgrade everything** to the best tier you carry, and
  **upgrade all hatches**.
* **Machine:** what it is doing and why (running, waiting for inputs, output full, out of power...), the recipe it runs
  with time left, power, parallels and its uptime over the last ten minutes. Here you also
  * **lock the recipe**: the machine then only runs that recipe, so shared inputs can't start the wrong one, and it
    skips GregTech's recipe search (faster);
  * **set the circuit** of every input bus at once;
  * **copy and paste settings** (batch mode, voiding, overclock tier, muffling; for the same machine type also its
    mode, recipe lock and circuit), to this machine or to every machine of that type of your team within 64 blocks.
* **Parts:** every hatch and bus with what's in it. **Open** opens its own screen, **Show** outlines it in the world.
* **Blocks:** every tiered part (coils, glass, casings, generator tiers) with the tier it is now and the tiers above
  it. Each tile shows how many of that block you have against how many the multi needs, and what the upgrade unlocks
  (+N recipes, a star for the best you can afford). Click a tile to swap the whole family.
* **Hatches:** every hatch with the next tier up; red rows are the ones holding recipes back.
* **Growth:** for staged multis (Miracle Top, Bloody Hell, Hero Tower, Mega Distillation Tower...) the stages and what
  each adds; click a stage to build it.

Swapped-out blocks go back into your inventory.

## Machine overview

**Right-click in the air** with the Configurator: a list of every multiblock your team has loaded, problems first.
Each row says what the machine is doing (or why it stopped) with its progress. Click one for its recipe, power, uptime
graph and where it is, and to point to it: a beam and an outline show it in the world. Filter by problems, running or
idle, or search by name.

**Remote Access** (crafted in: Configurator + HV Emitter + HV Sensor + Eye of Ender; the Configurator glints) adds
**Open** to the overview, and shift-click on a row: the machine's own screen opens from wherever you are, as long as
it is within your view distance.

## Alerts

When a multiblock of your team stops for something you have to fix (out of power, output full, voltage too low,
structure broken) a notice pops up in the corner with the machine and where it is. Waiting for inputs doesn't count.
Once a minute at most per machine; switch them (and their sound) off in the client config, section `machineStatus`.

## With AE2

**Sneak + right-click an ME block** (a controller, interface, wireless access point...) to link the Configurator to
that network. From then on it counts, takes and returns blocks through the network as well as your inventory, and
GregTech's own auto-build (the build buttons) pulls from it too. Same dimension only, and the network must be powered.
Sneak + right-click in the air removes the link. The header shows where blocks come from.

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="7BDDCE0C1E830762">Multiblock Configurator</QuestLink> (AE2 and Automation)
* <QuestLink id="7F4AB82EFE8CA52F">Multiblock Configurator</QuestLink> (Tier 2 - MV)
