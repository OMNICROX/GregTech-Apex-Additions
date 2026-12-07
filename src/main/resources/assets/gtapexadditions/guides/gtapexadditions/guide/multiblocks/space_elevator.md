---
navigation:
  title: "Space Elevator"
  parent: multiblocks/multiblocks-index.md
  position: 36
  icon: gtapexadditions:space_elevator
categories:
- space
item_ids:
- gtapexadditions:space_elevator
- gtapexadditions:space_assembler_module_mk1
- gtapexadditions:space_assembler_module_mk2
- gtapexadditions:space_assembler_module_mk3
- gtapexadditions:space_mining_module_mk1
- gtapexadditions:space_mining_module_mk2
- gtapexadditions:space_mining_module_mk3
- gtapexadditions:space_pumping_module_mk1
- gtapexadditions:space_pumping_module_mk2
- gtapexadditions:space_pumping_module_mk3
- gtapexadditions:space_drill_mk123
- gtapexadditions:resource_collection_module
---

# Space Elevator

<Multiblock id="gtapexadditions:space_elevator" />

**Tier:** UHV · **Kind:** Space · **From:** GTNH

Elevates to space. Up to 12 modules: mining drones, pumps and the Space Assembler (which makes UIV+ components and GTNA's capstones).

## Building it

In the 3D view, left drag rotates, the scroll wheel zooms and right or middle drag pans; right-click a block to see what
that spot accepts. The buttons beside it zoom, reset the view, switch between shapes, show where hatches can go and
list every block you need; the sliders under it pick a tier or show one layer at a time. The
[Multiblock Configurator](../items/structure-upgrader.md) builds it for you.

## How the Space Elevator works

The elevator itself makes nothing. It is a base station with **module slots**: every module is its own small
multiblock built into a slot, and the elevator feeds them all with power.

### 1. Build the base and the motors

* Build the elevator (the Multiblock Configurator places it, including the long cable). Its **Space Elevator Motors**
  must all be the same Mk; the motor sets how many modules it can run and which ones:

  | Motor | Module slots | Modules it can run |
  |---|---|---|
  | Mk-I | 6 | Mk-I modules |
  | Mk-II | 12 | + Mk-II modules |
  | Mk-III | 15 (24 with the extended base) | + Mk-III modules |
  | Mk-IV | 18 (24 extended) | + Mk-IV modules |
  | Mk-V | 24 | everything, incl. the Space Drill |

* From Motor Mk-III, **screwdriver the controller** to switch to the extended base with 24 slots.
* Power goes into **the elevator's own energy (or laser) hatches** only. Modules have no energy hatches; each
  module holds its own buffer (its "Capacity") and refills from the elevator.

### 2. Add modules

A module goes into a free slot of the base, **front facing the elevator**. The easiest way: hold the module's
controller, right-click the elevator with the Multiblock Configurator, open **Modules** and click *Place*; it puts
the module in the next free slot and builds its casing frame from your inventory. A module needing a better motor
than you have stays disconnected until you upgrade the motors.

Each module has its **own buses and hatches** for items and fluids, only power is shared.

| Module | What it does | Needs |
|---|---|---|
| Space Assembler Mk-I/II/III | Space Assembler recipes (UHV / UIV / UXV, 4 / 16 / 64 parallels) | Motor I / III / V |
| Space Mining Mk-I/II/III | Mines asteroids (UV / UHV / UEV, 2 / 4 / 8 parallels) | Motor I / II / III |
| Space Pumping Mk-I/II/III | Pumps planetary gases (UHV / UEV / UXV, 4 / 16 / 64 parallels) | Motor I / II / IV |
| Resource Collection | Mining **and** pumping (Mk-III recipes, UIV, 32 parallels), switch in its GUI | Motor IV |
| Space Drill Mk-123 | Every mining recipe incl. Mk-III asteroids, UXV, 256 parallels | Motor V |

### 3. Running the mining modules

Space Mining is the fiddly one:

* **Mining Drones** go into a normal input bus; they are not used up. The drone tier decides which asteroids you can mine.
* A **programmed circuit** picks the asteroid (JEI's Space Mining page lists each asteroid with its circuit, drone and plasma).
* A **plasma** is used every run: 825 L Helium, 550 L Nitrogen, 375 L Oxygen, 250 L Iron or 150 L Nickel. Better
  plasmas mean bigger asteroids and shorter runs.
* **Computation (CWU)** is used per parallel: connect an optical cable from your HPCA / network switch to the module.

Pumping modules only need a circuit for the gas (see JEI) and an output hatch.

### 4. Things that trip people up

* Turning the **elevator off pauses every module**.
* "Too many modules" means more modules than your motor allows: upgrade the motors (the Configurator's Blocks tab does it in one click).
* The Configurator's **Modules** tab shows used / free slots and upgrades installed modules to the next Mk.

## Reference

### Space Elevator

From the controller's tooltip:

* Machine Type: Space Elevator
* Elevates to space
* Can be equipped with up to 12 Space Elevator Modules
* Motor Tier limits module Tier and amount of possible modules
* Each module has its own space for IO, except energy
* Energy is supplied to this controller and gets distributed
* Starting from Motor Mk-III the structure can be expanded to fit 24 modules
* Max module amount is 6/912/15/18/24 for Mk-I/Mk-II/Mk-III/Mk-IV/Mk-V motors correspondingly
* Disabling this controller also pauses all modules
* Use a screwdriver on the controller to switch to the extended structure
* Supports Multi-Amp and Laser Hatches!
* Ported from GT New Horizons (GTNH-Intergalactic)

| | |
|---|---|
| Size (W x H x D) | 35x43x35 |

**Blocks**

| Block | Count |
|---|---|
| **Ultra High Strength Concrete Floor** | 800 |
| **Space Elevator Base Casing** | 784 |
| **Space Elevator Support Structure** | 620 |
| **Space Elevator Internal Structure** | 360 |
| **Space Elevator Motor MK-I** | 88 |
| <ItemLink id="gtceu:neutronium_frame" /> | 56 |
| **Space Elevator Cable** | 1 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Space Assembler Module Mk-I

From the controller's tooltip:

* Machine Type: Space Elevator Module, SPASS
* Module that adds the Space Assembler to the Space Elevator
* Why do I need to assemble stuff in space again?
* Runs at UHV with up to 4 parallels
* Needs at least Motor Mk-I to work
* Goes in a Space Elevator module slot, front facing the elevator
* (or let the Multiblock Configurator place it and build its frame)
* Capacity: 5.12E9 EU
* Ported from GT New Horizons (GTNH-Intergalactic)

| | |
|---|---|
| Size (W x H x D) | 1x5x2 |
| Runs | Space Assembler (52 recipes) |

**Blocks**

| Block | Count |
|---|---|
| **Space Elevator Base Casing** | 9 |

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Space Assembler Module Mk-II

From the controller's tooltip:

* Machine Type: Space Elevator Module, SPASS
* Module that adds the Space Assembler to the Space Elevator
* Is this really necessary?
* Runs at UIV at 150% speed with up to 16 parallels
* Needs at least Motor Mk-III to work
* Goes in a Space Elevator module slot, front facing the elevator
* (or let the Multiblock Configurator place it and build its frame)
* Capacity: 8.19E10 EU
* Ported from GT New Horizons (GTNH-Intergalactic)

| | |
|---|---|
| Size (W x H x D) | 1x5x2 |
| Runs | Space Assembler (52 recipes) |

**Blocks**

| Block | Count |
|---|---|
| **Space Elevator Base Casing** | 9 |

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Space Assembler Module Mk-III

From the controller's tooltip:

* Machine Type: Space Elevator Module, SPASS
* Module that adds the Space Assembler to the Space Elevator
* I guess we'll never know.
* Runs at UXV at 200% speed with up to 64 parallels
* Needs at least Motor Mk-V to work
* Goes in a Space Elevator module slot, front facing the elevator
* (or let the Multiblock Configurator place it and build its frame)
* Capacity: 6.55E11 EU
* Ported from GT New Horizons (GTNH-Intergalactic)

| | |
|---|---|
| Size (W x H x D) | 1x5x2 |
| Runs | Space Assembler (52 recipes) |

**Blocks**

| Block | Count |
|---|---|
| **Space Elevator Base Casing** | 9 |

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Space Mining Module Mk-I

From the controller's tooltip:

* Machine Type: Space Elevator Module
* Module that adds Space Mining Operations to the Space Elevator
* Great treasures beyond your imagination await!
* Doesn't use an energy hatch, instead receives energy from the Space Elevator
* Requires a plasma to operate (825L Helium / 550L Nitrogen / 375L Oxygen / 250L Iron / 150L Nickel).
* Higher tier plasmas increase the size of mined asteroids and reduce mining operation time.
* Needs to be fed with computation to work.
* Computation is consumed per parallel
* Mining Drones must be placed in a regular input bus (they are not used up).
* Pick the asteroid with a Programmed Circuit (see JEI).
* Runs at UV with up to 2 parallels
* Needs at least Motor Mk-I to work
* Goes in a Space Elevator module slot, front facing the elevator
* (or let the Multiblock Configurator place it and build its frame)

| | |
|---|---|
| Size (W x H x D) | 1x5x2 |
| Runs | Space Mining (110 recipes) |

**Blocks**

| Block | Count |
|---|---|
| **Space Elevator Base Casing** | 9 |

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Space Mining Module Mk-II

From the controller's tooltip:

* Machine Type: Space Elevator Module
* Module that adds Space Mining Operations to the Space Elevator
* Does this violate drone rights?
* Doesn't use an energy hatch, instead receives energy from the Space Elevator
* Requires a plasma to operate (825L Helium / 550L Nitrogen / 375L Oxygen / 250L Iron / 150L Nickel).
* Higher tier plasmas increase the size of mined asteroids and reduce mining operation time.
* Needs to be fed with computation to work.
* Computation is consumed per parallel
* Mining Drones must be placed in a regular input bus (they are not used up).
* Pick the asteroid with a Programmed Circuit (see JEI).
* Runs at UHV with up to 4 parallels
* Needs at least Motor Mk-II to work
* Goes in a Space Elevator module slot, front facing the elevator
* (or let the Multiblock Configurator place it and build its frame)

| | |
|---|---|
| Size (W x H x D) | 1x5x2 |
| Runs | Space Mining (110 recipes) |

**Blocks**

| Block | Count |
|---|---|
| **Space Elevator Base Casing** | 9 |

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Space Mining Module Mk-III

From the controller's tooltip:

* Machine Type: Space Elevator Module
* Module that adds Space Mining Operations to the Space Elevator
* This definitely violates drone rights.
* Doesn't use an energy hatch, instead receives energy from the Space Elevator
* Requires a plasma to operate (825L Helium / 550L Nitrogen / 375L Oxygen / 250L Iron / 150L Nickel).
* Higher tier plasmas increase the size of mined asteroids and reduce mining operation time.
* Needs to be fed with computation to work.
* Computation is consumed per parallel
* Mining Drones must be placed in a regular input bus (they are not used up).
* Pick the asteroid with a Programmed Circuit (see JEI).
* Runs at UEV with up to 8 parallels
* Needs at least Motor Mk-III to work
* Goes in a Space Elevator module slot, front facing the elevator
* (or let the Multiblock Configurator place it and build its frame)

| | |
|---|---|
| Size (W x H x D) | 1x5x2 |
| Runs | Space Mining (110 recipes) |

**Blocks**

| Block | Count |
|---|---|
| **Space Elevator Base Casing** | 9 |

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Space Pumping Module Mk-I

From the controller's tooltip:

* Machine Type: Space Elevator Module
* Module that adds Space Pumping Operations to the Space Elevator
* Pumping clouds of other worlds
* Doesn't use an energy hatch, instead receives energy from the Space Elevator
* Pumps gases from other planets. Pick the gas with a Programmed Circuit (see JEI).
* Gases: Hydrogen, Helium, Deuterium, Methane, Nitrogen
* Runs at UHV with up to 4 parallels
* Needs at least Motor Mk-I to work
* Goes in a Space Elevator module slot, front facing the elevator
* (or let the Multiblock Configurator place it and build its frame)
* Capacity: 5.12E9 EU
* Ported from GT New Horizons (GTNH-Intergalactic)

| | |
|---|---|
| Size (W x H x D) | 1x5x2 |
| Runs | Space Pumping (17 recipes) |

**Blocks**

| Block | Count |
|---|---|
| **Space Elevator Base Casing** | 9 |

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Space Pumping Module Mk-II

From the controller's tooltip:

* Machine Type: Space Elevator Module
* Module that adds Space Pumping Operations to the Space Elevator
* Gas giants are just big fuel tanks
* Doesn't use an energy hatch, instead receives energy from the Space Elevator
* Pumps gases from other planets. Pick the gas with a Programmed Circuit (see JEI).
* Gases: + Helium-3, Tritium, Neon, Argon, Krypton, Xenon, Radon, Oganesson
* Runs at UEV with up to 16 parallels
* Needs at least Motor Mk-II to work
* Goes in a Space Elevator module slot, front facing the elevator
* (or let the Multiblock Configurator place it and build its frame)
* Capacity: 4.10E10 EU
* Ported from GT New Horizons (GTNH-Intergalactic)

| | |
|---|---|
| Size (W x H x D) | 1x5x2 |
| Runs | Space Pumping (17 recipes) |

**Blocks**

| Block | Count |
|---|---|
| **Space Elevator Base Casing** | 9 |

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Space Pumping Module Mk-III

From the controller's tooltip:

* Machine Type: Space Elevator Module
* Module that adds Space Pumping Operations to the Space Elevator
* Is there anything left to pump?
* Doesn't use an energy hatch, instead receives energy from the Space Elevator
* Pumps gases from other planets. Pick the gas with a Programmed Circuit (see JEI).
* Gases: + Fluorine, Oxygen, Liquid Helium, Spatially Enlarged Fluid
* Runs at UXV with up to 64 parallels
* Needs at least Motor Mk-IV to work
* Goes in a Space Elevator module slot, front facing the elevator
* (or let the Multiblock Configurator place it and build its frame)
* Capacity: 6.55E11 EU
* Ported from GT New Horizons (GTNH-Intergalactic)

| | |
|---|---|
| Size (W x H x D) | 1x5x2 |
| Runs | Space Pumping (17 recipes) |

**Blocks**

| Block | Count |
|---|---|
| **Space Elevator Base Casing** | 9 |

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Space Drill MK-123

From the controller's tooltip:

* Machine Type: Space Elevator Module, Space Mining
* Drills straight through whole asteroids
* One, two, three... gone.
* Doesn't use an energy hatch, instead receives energy from the Space Elevator
* Runs every Space Mining recipe, including Mk-III asteroids
* Runs at UXV at 200% speed with up to 256 parallels
* Needs at least Motor Mk-V to work
* Goes in a Space Elevator module slot, front facing the elevator
* (or let the Multiblock Configurator place it and build its frame)
* Capacity: 2.62E12 EU
* Idea from 123Technology; GTAA's own implementation

| | |
|---|---|
| Size (W x H x D) | 1x5x2 |
| Runs | Space Mining (110 recipes) |

**Blocks**

| Block | Count |
|---|---|
| **Space Elevator Base Casing** | 9 |

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

### Resource Collection Module

From the controller's tooltip:

* Machine Type: Space Elevator Module, Space Mining / Space Pumping
* Mines asteroids and pumps planetary gases in one module
* Why build two when one will do?
* Doesn't use an energy hatch, instead receives energy from the Space Elevator
* Runs every Space Mining (Mk-III) and Space Pumping (Mk-III) recipe
* Switch between mining and pumping in the controller GUI
* Runs at UIV at 150% speed with up to 32 parallels
* Needs at least Motor Mk-IV to work
* Goes in a Space Elevator module slot, front facing the elevator
* (or let the Multiblock Configurator place it and build its frame)
* Capacity: 1.64E11 EU
* Idea from GT: Not Leisure (GTNL); GTAA's own implementation

| | |
|---|---|
| Size (W x H x D) | 1x5x2 |
| Runs | Space Mining (110 recipes), Space Pumping (17 recipes) |

**Blocks**

| Block | Count |
|---|---|
| **Space Elevator Base Casing** | 9 |

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:space_elevator" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="0F10170FF2A436FD">Space Mining Module</QuestLink> (Tier 8 - UV)
* <QuestLink id="3B0E297F7184F49C">Space Elevator Motor MK-II</QuestLink> (Tier 9 - UHV)
* <QuestLink id="40531365C60AE994">Space Elevator Motor MK-V</QuestLink> (Tier 12 - UXV)
* <QuestLink id="439E6492F409C138">Space Elevator Motor MK-I</QuestLink> (Tier 8 - UV)
* <QuestLink id="450D96AB634E7D8F">Space Elevator</QuestLink> (Tier 9 - UHV)
* <QuestLink id="4976FBBD58869C49">Space Mining Module</QuestLink> (Tier 9 - UHV)
* <QuestLink id="5EB8113C323CFBD5">UIV Emitter and Sensor</QuestLink> (Tier 11 - UIV)
* <QuestLink id="603DB9863686AE53">Space Pumping Module</QuestLink> (Tier 9 - UHV)
* <QuestLink id="680E31FFA2E82044">Space Elevator Motor MK-IV</QuestLink> (Tier 11 - UIV)
* <QuestLink id="69625471E6F4B8E6">Space Assembler Module</QuestLink> (Tier 9 - UHV)
* <QuestLink id="73F36F5D9B344821">Space Elevator Motor MK-III</QuestLink> (Tier 10 - UEV)
