---
navigation:
  title: "Particle Beams and the Collider"
  parent: lines/lines-index.md
  position: 200
  icon: gtapexadditions:large_hadron_collider
---

# Particle Beams and the Large Hadron Collider

Ported from GT New Horizons. A beam is not an item or a fluid: it is a packet sent once a second from a
**Beam Output Hatch** straight ahead, through up to 128
**Beam Pipe**, into a **Beam Input Hatch** that faces it.
Beams cannot bend or cross; only a [Beam Mirror](../multiblocks/beam_mirror.md) turns one. Right-click a beam hatch with an
empty hand to read what is in it.

Every beam has four numbers:

| | |
|---|---|
| **Particle** | what it is made of. Only charged particles can be accelerated. |
| **Energy** | in keV. What a recipe or a collision needs. |
| **Amount** | particles per second. Sets how fast recipes go. |
| **Focus** | 0 to 100. Falls along the line; recipes need a minimum. |

## 1. Make a beam: the Source Chamber

The [Source Chamber](../multiblocks/source_chamber.md) turns a material into a beam. Each recipe takes one second.
Energy grows with the voltage **above** the recipe's own, up to the particle's limit; nothing is ever sped up.

| Input | Particle | Tier | Amount | Energy up to | Focus |
|---|---|---|---|---|---|
| Tungsten rod | electron | IV | 20 | 1,000 keV | 98 |
| Long lanthanum rod | electron | IV | 60 | 5,000 keV | 99 |
| Americium dust | neutron | EV | 10 | 9,000 keV | 95 |
| Long beryllium rod | neutron | LuV | 10 | 15,000 keV | 95 |
| Uranium-238 dust | alpha | HV | 1 | 4,270 keV | 90 |
| 1,000 L hydrogen | proton | ZPM | 40 | 1,000,000 keV | 99 |
| Unstable ingot | omega | UHV | 60 | 1,700,000 keV | 99 |

A tungsten rod at LuV gives 918.5 keV electrons.

## 2. Give it energy: the Linear Accelerator

The [Linear Accelerator](../multiblocks/linac.md) is 19 to 83 blocks long (always odd). It needs 1,000 L of coolant per
block of length every second: liquid oxygen, liquid nitrogen or liquid helium, and the gas comes back.

* Energy out rises with its **length** and the cube root of its **power**. Input energy above 7,500 keV adds nothing
  more, so chaining them does not pay.
* Focus falls with length and with warmer coolant.
* One energy hatch: it uses 1 A of the hatch's voltage. Two: everything they can take.

The shortest one at LuV on liquid oxygen turns 1,000 keV electrons into 2,282 keV, and focus 98 into 63.

## 3. Turn it into light: the Synchrotron

The [Synchrotron](../multiblocks/synchrotron.md) takes a charged beam (focus 25 or better) and sends out **photons**.
Photon energy rises steeply with the input energy and with the tier of its four
**Antenna Casing T1**; the amount of photons rises with the square root of the power.
It needs 32,000 L of coolant a second and exactly four energy hatches of one voltage and amperage (or four laser hatches).

With LuV hatches and tier 1 antennas, 25,000 keV electrons (amount 20, focus 63) come out as 2.33 eV photons, amount 1,
focus 47. More power is how you get the amount back.

## 4. Use the light: the Target Chamber

The [Target Chamber](../multiblocks/target_chamber.md) engraves through a **mask**. Masks go in the input bus above the
Focus Holder (front), wafers or chips in the bus above the Target Holder (back). One mask does a whole batch:

* a wafer mask: every wafer becomes 8 engraved wafers on silicon, 16 on phosphorus-doped, 32 on naquadah-doped and
  64 on neutronium-doped wafers;
* a chip mask (crystal CPU, lapotron chip, crystal SoC): four chips for each one put in.

Each mask's tooltip gives the photon energy window and the focus it needs. The time is the photons needed divided by
the beam's amount, times five seconds, and work stops (keeping its progress) while the beam does not fit. A finished
batch is thousands of items: use an ME output bus.

Masks start from an **T1 Blank Mask** and are engraved with a coloured lens in a clean
room; the higher blanks and the "prepared" masks are steps on the way to the better chips. JEI has every step.

## 5. Shape the line

* [Beam Mirror](../multiblocks/beam_mirror.md): turns a beam up, or back on itself four blocks higher.
* [Beam Splitter](../multiblocks/beam_splitter.md): shares a beam between up to four
  **Filtered Beam Output Hatch**. Open a hatch to choose which particles it passes.
* [Beam Stabilizer](../multiblocks/beam_stabilizer.md): stores up to 100,000 particles and lets them out evenly.

None of them needs power.

## 6. Build with particles: the Beam Crafter

The [Beam Crafter](../multiblocks/beam_crafter.md) keeps a buffer for every kind of particle (up to 2,000,000,000 each)
and fills them from its two beam hatches; energy and focus do not matter here. A recipe needs set amounts of two
particles and moves on as fast as the buffers feed it. It starts on items and fluids alone and then waits for the
beam, still drawing power. Buffers are shown in the controller and can be emptied there.

## 7. The Large Hadron Collider

<Multiblock id="gtapexadditions:large_hadron_collider" />

The [collider](../multiblocks/large_hadron_collider.md) takes one beam of charged particles and exactly one energy or
laser hatch. Its settings are buttons in the controller.

**Accelerator mode.** Every second is one cycle.

* While the beam is below the **target energy**, a cycle adds energy: 0.1 eV for every EU spent on one particle.
* Once it is there, a cycle multiplies the **amount** by 1.3 instead (past 15,000 it grows far more slowly).
* A cycle costs 1 A of UV x the amount x (cycle number)², every tick. The tenth cycle of a beam of 100 costs 100 times
  what its first did, so plan the power for the last cycle.
* The energy tops out at 1 TeV per particle.

**Collider mode.** After the set number of cycles the beam is split and collided at twice its energy. Every filtered
hatch of every module then gives one particle each second, at the beam's amount: one of those its module's force can
make and whose rest mass the collision energy reaches (massless ones need 0.5 MeV). A particle you switched off in the
hatch is lost when it is rolled.

The input beam must stay exactly the same through a whole run. If it changes, the power fails or the machine is
switched off, the beam in the ring is lost. The controller shows a forecast of the run and each module's chances.

**Boosters.** With Quark-Gluon Plasma or Molten Magmatter in an input hatch (1 L per particle each cycle) a run starts
at full energy, and the amount keeps growing faster past 15,000.

### Modules

The ring works with none of them, but then nothing comes out. Each module is built from its own casing, and each casing
needs particles the module before it makes:

| Module | Force | Casing needs | Gives (among others) |
|---|---|---|---|
| CMS | electromagnetic | 3,000 + 3,000 electrons (a Source Chamber is enough) | photon, muon, tau, proton, omega, W |
| ATLAS | weak | 900 + 900 tau | Z, W, Higgs, the neutrinos, eta, J/psi, upsilon, pion |
| ALICE | strong | 450 + 450 muon neutrinos | neutron, lambda, eta, J/psi, upsilon, pion, glueball |
| LHCb | gravity | 750 glueballs + 750 omega | Higgs, graviton |

A module built after the ring has formed is noticed within ten seconds. Heavy particles need energy: a tau needs a
collision of 1.78 GeV, a W boson 80.4 GeV, a Higgs 125 GeV.

### What it is all for

In the Beam Crafter: the six quark releasing catalysts, the stable containment units, the Energised Tesseract,
excited plutonium fuel, Boundless Cosmic Solder, the Quantum Anomaly from an Unknown Particle, and the module casings
themselves.

## Recipes

The accelerators and the Target Chamber are ZPM machines. The collider is much later: its parts are made on the Assembly
Line with research from UHV to UIV, liquid hydrogen and the Pseudo Star come from the plasma forge, and the controller
needs a Beam Crafter and eight CMS casings.

## Quests

These quests cover this page. Click one to open it in the quest book.

* <QuestLink id="1CC146BBA26A247B">The CMS Module</QuestLink> (Particle Beams)
* <QuestLink id="3816C382AC5210C9">The ALICE Module</QuestLink> (Particle Beams)
* <QuestLink id="4E5F30BB13FB6DC1">Shielded Accelerator Casing</QuestLink> (Particle Beams)
* <QuestLink id="53995F5A95D1D085">Beam Hatches</QuestLink> (Particle Beams)
* <QuestLink id="60E1CE0BBFEBCF27">CMS Casing</QuestLink> (Particle Beams)
* <QuestLink id="6464C78E29B30462">Filtered Beam Output Hatch</QuestLink> (Particle Beams)
* <QuestLink id="67F42C68BB460066">The ATLAS Module</QuestLink> (Particle Beams)
* <QuestLink id="68BBFCCCE3EF4352">Beam Pipe</QuestLink> (Particle Beams)
* <QuestLink id="6F27A34493EF981A">The LHCb Module</QuestLink> (Particle Beams)
