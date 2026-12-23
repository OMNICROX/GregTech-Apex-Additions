---
navigation:
  title: "Machine Control Unit"
  parent: multiblocks/multiblocks-index.md
  position: 105
  icon: gtapexadditions:machine_control_unit
categories:
- automation
item_ids:
- gtapexadditions:machine_control_unit
---

# Machine Control Unit

<Multiblock id="gtapexadditions:machine_control_unit" />

**Tier:** IV · **Kind:** Automation · **From:** GTAA

A small computer cabinet that shows every loaded multiblock of your team and switches them from afar, in any dimension.
Right-click its controller. It needs no power and has no hatches.

It is 2 wide, 2 deep and 3 high:

- **front:** the controller and a High Power Casing, with four [Overview Screens](../items/overview-screen.md) above them. The
  screens turn the right way by themselves and join into one live display of your machines;
- **back:** two High Power Casings, two Computer Heat Vents and two Computer Casings, from the bottom up.

**Recipe (IV assembler):** an IV machine hull, an Overview Screen, an IV sensor, an IV emitter and 4 IV circuits.

The same screen opens when you right-click a machine on an [Overview Screen](../items/overview-screen.md), or with the Control
button of the Multiblock Configurator's machine overview. From the Configurator, machines more than 48 blocks away need
its Remote Access upgrade.

## Machines

Machines of the same type stand together under one heading.

- **The switch on a row** turns that machine on or off.
- **On / Off on a heading** switches every machine of that type.
- **Click a machine** for its page:
  - **Status:** what it is doing, what is wrong with it, its recipe, power, and the last ten minutes.
  - **About:** what the machine does.
  - **Parts:** its hatches and buses and what is in them. Click one for its details.
- **Find** marks the machine in the world, **Open** opens its own screen (within view distance), **Lock** makes it run
  only its current recipe, **3D** shows its structure.

A machine you switch off finishes the run it is in first, so no items or fluids are lost.

## Groups

Put the machines of one production line in a group and switch them together: press **New group**, tick the machines
(the box of a type takes all of them) and press **Done**. Groups belong to your team and are saved with the world. Machines in
unloaded chunks can't be switched; the screen says how many were left out.

## Power

What your multiblocks use and make right now, a graph of up to the last hour, and which machine types use the most.
Click one to see its machines. Only multiblocks count, not single-block machines. The graph starts over when the world
is reloaded.

The control screen can be switched off in `gtapexadditions-common.toml` (`controlScreen`).
