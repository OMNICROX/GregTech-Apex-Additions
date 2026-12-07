---
navigation:
  title: "Large Hadron Collider"
  parent: multiblocks/multiblocks-index.md
  position: 60
  icon: gtapexadditions:large_hadron_collider
categories:
- beamline
item_ids:
- gtapexadditions:large_hadron_collider
---

# Large Hadron Collider

<Multiblock id="gtapexadditions:large_hadron_collider" />

**Tier:** UIV · **Kind:** Beamline · **From:** GTNH

A 109 x 13 x 122 ring that accelerates a beam cycle by cycle, then collides it with itself. Each of its four optional modules gives the particles of one fundamental force.

## What you need before you start

1. **The ring**: 5,664 Collider Casings, 73 neonite, 20 Shielded Accelerator Glass, 16 Shielded Accelerator Casings. Hatches
   go in place of any Collider Casing.
2. **One Beam Input Hatch** at the ring's entrance (the 3D view shows the spot), fed by a line of Beam Pipes.
3. **Exactly one energy or laser hatch.** With two the machine refuses to run. It needs a big one: see the power table.
4. **A steady beam of charged particles**: protons from a [Source Chamber](source_chamber.md) are the usual choice
   (amount 40). Electrons, alpha particles and omega work too. Neutrons and photons do not.
5. **At least one module**, or nothing comes out. CMS is the first; its casing only needs electrons.
6. An input hatch, only if you use a booster.

## Running it, step by step

1. Open the controller. Set **Cycles** and **Target energy** with the buttons (see the next two sections for what to pick).
2. Turn the beam on. The first packet is taken into the ring and the machine starts counting cycles, one a second.
3. Leave the beam on. The same beam must keep arriving every second for the whole run.
4. After the last cycle the mode changes to **Collider** by itself. From then on every filtered hatch of every module
   sends out one particle type each second.
5. Point each module hatch's beam at a [Beam Crafter](beam_crafter.md) (or a Beam Stabilizer first, to even it out).
6. To change the settings, press **dump beam** and start again: a run keeps the settings it started with.

The controller shows the beam in the ring, the power being drawn, a forecast of where the run will end, and for each
module the chance of every particle at that energy.

## Choosing the cycles: energy

Each cycle adds energy to every particle: about **1.05 MeV x (cycle number)²**. Added up from a cold start:

| Cycles | Energy gained | Collision energy | What that reaches |
|---|---|---|---|
| 10 | 0.40 GeV | 0.81 GeV | muons, pions, eta |
| 14 | 1.06 GeV | 2.1 GeV | protons, neutrons, lambda, omega, **tau** |
| 20 | 3.0 GeV | 6.0 GeV | J/psi, glueballs |
| 30 | 9.9 GeV | 19.8 GeV | upsilon |
| 49 | 42.4 GeV | 84.8 GeV | **W boson** |
| 51 | 47.7 GeV | 95.5 GeV | **Z boson** |
| 56 | 63.0 GeV | 126 GeV | **Higgs** |
| 142 | 1 TeV (the limit) | 2 TeV | everything |

A beam that arrives with energy already starts that much higher: a Source Chamber run well above ZPM gives protons
of up to 1 GeV. Photons and gravitons have no mass and only need a collision of 0.5 MeV.

## Choosing the target: energy or amount

A cycle does one of two things. While the beam is **below the target energy** it gains energy. Once it is **at or
above** the target, the cycle multiplies the **amount** by 1.3 instead.

So: set the target to the energy you need, and give the run more cycles than it takes to get there. The spare cycles
all go into amount. Ten spare cycles turn an amount of 40 into about 550. Past 15,000 the growth slows right down
unless a booster is running.

## Power

The ring draws **1 A of UV (524,288 EU/t) x the amount x (cycles done + 1)²**, every tick, and the collider keeps
drawing what its last cycle cost for as long as it collides.

| Cycles done | EU/t for each particle | For a beam of 40 |
|---|---|---|
| 0 (just injected) | 524,288 | 21 million |
| 10 | 63 million | 2.5 billion |
| 14 | 118 million | 4.7 billion |
| 20 | 231 million | 9.2 billion |
| 56 | 1.7 billion | 68 billion |

The last cycle is the one to plan for, and growing the amount makes it dearer still. A thin beam taken to a high energy
is far cheaper than a thick one; use a [Beam Splitter](beam_splitter.md) or a weaker source to thin it.
**If the power falls short for one tick, the beam in the ring is lost** and the run starts over.

## Modules

Each module is 15 x 11 x 11 or 11 x 11 x 15 and sits on the ring: CMS at the far side from the controller, ATLAS at the
near side, ALICE and LHCb on the two flanks. Use the shape button on the 3D view to see the ring with all four. Each has
two Filtered Beam Output Hatches on its inner side. A module built after the ring formed is picked up within ten seconds.

| Module | Casing | Its casing is made from | Its particles |
|---|---|---|---|
| CMS | 148 CMS Casings | electrons | photon, W, electron, muon, tau, proton, omega |
| ATLAS | 160 ATLAS Casings | tau (from CMS, 14+ cycles) | Z, W, Higgs, electron, muon, tau, three neutrinos, proton, neutron, lambda, omega, eta, J/psi, upsilon, pion |
| ALICE | 158 ALICE Casings | muon neutrinos (from ATLAS) | proton, neutron, lambda, omega, eta, J/psi, upsilon, pion, glueball |
| LHCb | 144 LHCb Casings | glueballs and omega (from ALICE) | Higgs, graviton |

Every second each hatch rolls **one** particle among those its module can make at that energy, weighted (common ones
like photons and electrons come up far more often than a tau or a Higgs). Open a hatch to switch particles off: a
switched-off particle that is rolled is simply lost, it does not roll again. So to collect one kind, switch the others
off in that hatch and accept that it only fires some of the time.

## Boosters

Put **Quark-Gluon Plasma** or **Molten Magmatter** in an input hatch and pick it with the booster button. The run then
starts at the full 1 TeV, so every cycle goes into amount, and the amount keeps growing faster past 15,000. It costs
1 L per particle every cycle, and running out loses the beam.

## When it does not work

| The controller says | Why |
|---|---|
| Needs exactly one energy or laser hatch | There are none, or more than one. |
| No beam is arriving | The source stopped, a pipe is missing or turned, or the input hatch faces the wrong way. |
| The input beam changed or the power failed | The source's voltage or recipe changed mid-run, or the power dipped. |
| This particle has no charge | Neutrons, photons and neutrinos cannot be accelerated. |
| Not enough booster fluid | 1 L per particle each cycle. |
| Collider mode, "Last second: nothing" | The collision energy is below every particle's mass, or every roll hit a switched-off particle. |

## Building it

In the 3D view, left drag rotates, the scroll wheel zooms and right or middle drag pans; right-click a block to see what
that spot accepts. The buttons beside it zoom, reset the view, switch between shapes, show where hatches can go and
list every block you need; the sliders under it pick a tier or show one layer at a time. The
[Multiblock Configurator](../items/structure-upgrader.md) builds it for you.

## Running it

1. **Build it.** Follow the 3D view above layer by layer (the layer slider) or let the [Multiblock Configurator](../items/structure-upgrader.md) place it from your inventory or ME network. It has 2 shapes (sizes or variants): the shape button flips through them.
2. **Power it.** Its recipes run from **UV**. Put an **Energy Hatch** of at least the tier of the recipe you want: one hatch gives 1 amp, two hatches 2 amps, and a hatch above the recipe's tier overclocks it (each tier: twice as fast for four times the power; see [Overclocking](../gregtech/oc/overclocking-rules.md)).
3. **Connect inputs and outputs:** items in through **Input Buses** (a recipe uses up to 2 different items); products out through **Output Buses**.
4. **Set the programmed circuit.** Most of its recipes (7 of 7) are picked by a [programmed circuit](../gregtech/programmed-circuits.md): set it in the input bus's circuit slot; JEI shows the number for each recipe.
5. **Beams:** it takes or sends a particle beam through beam hatches; see [Particle beams](../lines/beamline.md).
6. **Check it.** Right-click the controller: it says what is missing if it will not form, and while it runs it shows progress, parallels and power. The Multiblock Configurator's advisor tells you which part is holding it back.

## Reference

From the controller's tooltip:

* Particle Collider
* Accelerator: takes a beam of charged particles into the ring; each second is one cycle
* Below the target energy a cycle adds energy (0.1 eV per EU); above it, it multiplies the amount by 1.3
* (past 15,000 only by the gain to the power 0.5; 0.7 with Quark-Gluon Plasma, 0.9 with Molten Magmatter)
* A cycle costs 1 A UV x amount x (cycle number)² each tick. Up to 1 TeV per particle
* Collider: after the set cycles the beam collides with itself at twice its energy
* Each filtered output hatch of each module gives one of its force's particles whose rest mass
* the collision energy reaches. Modules: CMS (electromagnetic), ATLAS (weak), ALICE (strong), LHCb (gravity)
* A booster starts the run at full energy for 1 L per particle each cycle
* The input beam must not change during a run. Exactly one energy or laser hatch
* 109 x 13 x 122 without modules; any of the four modules may be left out
* Ported from GT New Horizons

| | |
|---|---|
| Size (W x H x D) | 115x16x125 |
| Shapes | 2 (sizes or variants: the shape button in the 3D view switches) |
| Runs | Large Hadron Collider (7 recipes) |

**Blocks (smallest shape)**

| Block | Count |
|---|---|
| **Collider Casing** | 5664 |
| <ItemLink id="gtca:neonite" /> | 73 |
| **Shielded Accelerator Glass** | 20 |
| **Shielded Accelerator Casing** | 16 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): **Beam Input Hatch** x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1

**Blocks (largest shape)**

| Block | Count |
|---|---|
| **Collider Casing** | 7730 |
| **Shielded Accelerator Glass** | 538 |
| **ATLAS Casing** | 160 |
| **ALICE Casing** | 158 |
| **CMS Casing** | 148 |
| **LHCb Casing** | 144 |
| <ItemLink id="gtca:neonite" /> | 125 |
| **Shielded Accelerator Casing** | 16 |

Hatches in the preview (examples: any tier that fits the spot works; the hatch button in the 3D view shows where they can go): **Filtered Beam Output Hatch** x8, **Beam Input Hatch** x1, <ItemLink id="gtceu:ulv_input_hatch" /> x1, <ItemLink id="gtceu:ulv_energy_input_hatch" /> x1

New to multiblocks? See [Multiblock basics](../gregtech/multiblock-basics.md).

## Controller recipe

<GTRecipesFor id="gtapexadditions:large_hadron_collider" limit="1" fallbackText="See JEI for the controller recipe." />

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="548A70760DFDF653">Large Hadron Collider</QuestLink> (Particle Beams)
