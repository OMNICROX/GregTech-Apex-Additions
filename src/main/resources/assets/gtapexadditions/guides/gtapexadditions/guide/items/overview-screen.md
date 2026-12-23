---
navigation:
  title: "Overview Screen"
  parent: items/items-index.md
  position: 11
  icon: gtapexadditions:machine_overview_screen
item_ids:
- gtapexadditions:machine_overview_screen
---

# Overview Screen

<ItemImage id="gtapexadditions:machine_overview_screen" scale="2" />

A status display for your team's multiblocks, hung on a wall like a monitor. It shows what every machine is doing,
why a stopped one stopped, and how far the running ones are.

**Recipe (LV assembler):** 2 steel plates, 1 LV circuit, 4 glass panes and 1 redstone dust make 2 screens.

## Building a bigger display

Screens placed next to each other, facing the same way, join into one display (up to 8 x 6 blocks; the size can be
changed in `gtapexadditions-common.toml`, section `overviewScreen`). A bigger display shows more rows, and from about
two blocks wide it shows the list in several columns. Look down while placing to lay a screen on the floor, up to hang
it from a ceiling.

## What it shows

The screen picks by itself:

- **One machine, large**, when the screen touches a multiblock controller of your team, or when you bound it to one:
  name, state and reason, a big progress bar with the time left, the recipe (inputs, arrow, outputs), EU/t,
  parallels and how much it ran over the last ten minutes.
- **The team list** otherwise: every loaded multiblock of your team (FTB Teams party, or just you). Each row has a
  coloured state light, the machine's icon and name, and either a progress bar with the time left or the state and why
  it stopped. The header counts the running machines and the problems. When there are more machines than rows, the
  pages turn every 8 seconds.

| Light | Meaning |
|---|---|
| Green | Running |
| Orange | Waiting for inputs |
| Grey | Idle |
| Blue | Switched off |
| Red (blinking) | A problem to fix: no power, voltage too low, output full, structure incomplete |

Machines in unloaded chunks are not listed.

## Using it

- **Right-click a machine:** its page in the [control screen](../multiblocks/machine_control_unit.md): what it does, what is wrong with it,
  what is in its hatches and buses, and a switch to turn it on or off. "Find" there points to it with a light beam for
  30 seconds, even through walls. The setting "Click" makes a right-click only point to the machine instead.
- **Right-click the header:** the right half turns to the next page, the left half back.
- **Sneak + right-click** with an empty hand or a screwdriver: the settings.
- **Show one machine anywhere:** sneak + right-click its controller with the Multiblock Configurator, then sneak +
  right-click the screen with it. Or use "Bind to nearest controller" in the settings.

Only your team can change the settings, open its machines' pages and locate them.

## Settings

| Setting | Choices |
|---|---|
| Mode | Automatic, Team list, Single machine |
| Filter | All, Problems only, Running only, One machine type, Within range (16 to 256 blocks), This dimension |
| Sort | Problems first, Name, Distance, Machine type |
| Coordinates | Shown or hidden in the rows |
| Text size | Small, Normal, Large |
| Theme | Dark, GTNH grey, Transparent |
| Redstone | On a problem, or off |
| Click | Opens the machine's page, or only points to it |

## Redstone

While a listed machine has a problem, the screen gives a redstone signal of 15 from its back. This works with nobody
near the screen, so it can ring a bell or switch a lamp anywhere you wire it.

## Computers (CC: Tweaked)

With CC: Tweaked installed, a screen is a peripheral of type `gtaa_overview`:

| Method | Returns |
|---|---|
| `getMachines()` | a list of tables: name, id, x, y, z, dimension, state, stateLabel, problem, reason, progress, duration, eut, parallels, uptime, itemsPerMinute, recipesDone |
| `getProblems()` | the same, only machines with a problem |
| `count()` | total, running, problems |
| `highlight(index)` | points every online player of the team to that machine (1-based index of `getMachines()`) |

## Cost

A screen does nothing while no player is within 48 blocks (`updateRange`). With players near, it looks at its machines
once a second (`refreshTicks`) and sends new data only when something changed. Far away it draws only the panel
(client config `overviewScreenTextDistance` / `overviewScreenDrawDistance`).
