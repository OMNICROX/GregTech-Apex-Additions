---
navigation:
  title: "Machine Screens"
  parent: gregtech/gregtech-index.md
  position: 101
  icon: gtceu:large_chemical_reactor
---

# Machine Screens

GTAA's multiblocks open a GT New Horizons-style screen: the terminal with the machine's text on top, a row of buttons
under it, your inventory with the power switch next to it. (Server config `gui.gtnhScreens`: `GTAA` for GTAA's
machines, `ALL` for every GregTech multiblock, `OFF` for GregTech's own screens.)

## The status strip

The bottom line of the terminal always says what the machine is doing. While it runs: the recipe's inputs, an arrow
that fills up, the outputs and the time left. When it stops: why, in plain words (waiting for inputs, output full, not
enough power, voltage too low, switched off, structure incomplete), with a coloured light. Hover the items for their
names and amounts.

## The buttons

| Button | Key | What it does |
|---|---|---|
| Voiding | V | What to void when the output is full (nothing, items, fluids, both) |
| Batch mode | B | Runs a recipe several times in one go when it is short |
| Mode | M | The machine's recipe type, for machines with several |
| Recipe lock | L | Locks the machine to the recipe it runs: no wrong recipes from shared inputs, and no recipe search (faster) |
| Circuit | | Sets the programmed circuit of every input bus at once |
| Statistics | S | Uptime, items and fluid per minute, average power, with graphs of the last ten minutes |
| Hatches and buses | H | Every hatch with what's in it; click one to open it, the eye to outline it in the world |
| Power panel | | The overclock tier |
| Power switch | P | On / off |

Keys work when no popup is open (client config `machineStatus.screenShortcuts`).

## Seeing all your machines

The [Multiblock Configurator](../items/structure-upgrader.md) lists every multiblock of your team (right-click in the
air), and alerts you when one stops for something you have to fix.
