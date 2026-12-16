"""Full walkthroughs for the most involved multiblocks, inserted into their pages before the Reference section.
Facts come from the mods' own in-game manuals (GTNA's lang: gtna.godforge.*, gtna.eoh.*)."""

DEEP = {}

DEEP['addons/gtna/forge_of_gods.md'] = '''
## How the Forge of the Gods works

If you played GT New Horizons: this is the same Godforge, with the same upgrade tree, milestones and modules.
It is the biggest machine in the pack and nothing about it is automatic, so here is all of it, in order.

The controller GUI has a **logo button** that opens the Forge's own manual, and a button for the **upgrade tree**,
**milestones**, **fuel configuration** and **statistics**. Use them; this page explains what they mean.

### 1. Build the ring and the modules

The Forge is a ring structure around a neutron star. It does nothing itself: the work is done by **modules**, separate
multiblocks built into the ring at their marked spots (use the 3D view above and the hatch button to find them):

| Module | What it does | Base parallel | Unlocked by |
|---|---|---|---|
| [Helioflare Power Forge](godforge_smelting_module.md) | Blast furnace beyond the Exothermic Hearth, plus a Furnace Mode (a huge multi smelter) | 1024 | available from the start |
| [Helioflux Melting Core](godforge_molten_module.md) | Blast furnace recipes that come out **molten** | 512 | *Fluid Dynamics Integration Module* |
| [Heliothermal Plasma Fabricator](godforge_plasma_module.md) | Turns materials straight into plasma (fusion tier and step limits) | | *Gravitational Plasma Containment Inductor* |
| [Heliofusion Exoticizer](godforge_exotic_module.md) | Quark-Gluon Plasma, later Magmatter | 64 | *Quark-Gluon Plasma Isolation Unit* |

All modules take their power **wirelessly** from the Forge; they have no energy hatches. Once built they connect
by themselves (or press the refresh button in the Forge's GUI).

### 2. Start the star: Star Fuel, then liquid fuel

Forming the structure is not enough. Put **Star Fuel** (the item) in an input bus: the Forge eats it until it has
enough to ignite, which depends on the fuel factor you set (Star Fuel needed = factor x 25 x 1.2^factor). Once lit,
the Forge turns that into stored Stellar Fuel and from then on burns one of three **liquid fuels**, picked in the fuel
menu:

* Dimensionally Transcendent Residue (factor x 300 x 1.15^factor per second)
* Condensed Raw Stellar Plasma Mixture (factor x 2 x 1.08^factor per second)
* Magnetohydrodynamically Constrained Star Matter (factor / 25 per second)

If the input hatch runs dry, stored fuel drains and at zero the Forge goes back to "off" and needs Star Fuel again.
**Battery Charging** doubles fuel use but banks half of it, a buffer for when supply hiccups.

The **fuel factor** is the main dial: it sets fuel use and the Forge's **heat** (heat = log1.5(factor) x 1000 + 12,601 K).
It starts capped at 5; upgrades raise the cap.

### 3. Earn Graviton Shards (milestones)

Upgrades cost **Graviton Shards**, and shards come from **milestones**: four counters, seven tiers each. Tier 1 gives 1
shard, tier 2 gives 2, and so on.

| Milestone | Counts | Tier 1 at | Each tier after |
|---|---|---|---|
| Charge | EU used by all modules | 1e15 EU | x9 |
| Conversion | recipes processed (not furnace mode) | 10 million | x4 |
| Catalyst | Stellar Fuel units burned | 10,000 | x3 |
| Composition | the structure: one level per unique module type, and more for extra modules | | |

When all four reach tier 7, **inversion** starts: milestones keep going forever (linear instead of exponential) and
keep paying shards.

### 4. Spend them in the upgrade tree

Each upgrade needs the one before it and enough shards; some also need materials (a window shows what to insert).
The tree in order of what matters most:

* **Forge of the Gods** (the first node): 8 module slots, 1 ring, the Power Forge, 2 billion EU/t, 15,000 K bonus cap.
* Speed and parallel: *Improved Gravitational Convection Coils* (heat makes recipes faster), *Superluminal
  Amplifier* (parallel from fuel), *Closed Timelike Curve Disruption Device* (x2 parallel), *Extreme Pulsar Exposure
  Chambers* (parallel from heat), *Parity of Singularity* (parallel from upgrades bought).
* Fuel and heat: *Spacetime Topology Expansion Modulator* (fuel x0.8), *Cosmic Fuel Chamber Expansion* (fuel cap
  x1.2), *Graviton Entanglement Modulator* (+1 fuel cap per upgrade), *Singularity Exposure Fuel Compression Process*
  (better heat formula), *Transfinite Stellar Existence* (uncaps fuel).
* Power: *Graviton-Induced Superconductivity System* (+voltage from fuel), *Null-Gravity Modulation Sheath* (x4
  voltage per ring), *The Boundless Flow* (uncaps voltage; set it in each module).
* Modules: *Fluid Dynamics Integration Module* (Melting Core), *Gravitational Plasma Containment Inductor* (Plasma
  Fabricator, 1-step plasmas up to T3 fusion), *Temporal Plasma Transformation Process* (multi-step plasmas),
  *Synthetic Element Decay Stabilization* (T5 plasmas), *Quark-Gluon Plasma Isolation Unit* (Exoticizer),
  *Effortless Existence* (Magmatter and exotic plasmas).

### 5. The rings grow with the upgrades

This is the part GTNH players remember: the Forge gets **bigger as you upgrade it**.

* You start with **one ring** and 8 module slots.
* *Cosmically Duplicate* lets you **build the second ring**: 4 more module slots.
* *Orion's Arm Genesis Schema*, the last upgrade, lets you **build the third ring**: 4 more module slots (16 in all)
  and Graviton Shard ejection and injection.

Build each new ring once its upgrade is bought; the controller shows the number of active rings, and the module
slots on the new ring connect like the first ones.

### 6. The Exoticizer's automation puzzle

The Heliofusion Exoticizer works backwards: at the start of a cycle it **outputs** materials and waits for you to send
back the matching inputs. In Quark-Gluon Plasma mode it outputs up to 7 fluids and dusts, and wants their **plasmas**
back (a bucket of plasma per L of fluid, nine ingots' worth per dust). In Magmatter mode it outputs Tachyon Rich
Temporal Fluid, Spatially Enlarged Fluid and a dust, and wants those fluids plus that much plasma back. Keep **two
Exoticizers**, one locked to each mode, and loop their outputs through Plasma Fabricators with an ME setup.
'''

DEEP['gtmultis/eye_of_harmony.md'] = '''
## How the Eye of Harmony works

If you played GT New Horizons: same idea, a pocket universe that turns hydrogen and helium into a planet's worth of
resources and a mountain of EU. GTNA's version has its own rules, all of which are below. The controller GUI has a
two-page manual (press **Z** for the next page).

### Ports: ME only

The structure takes **exactly one ME item input bus, two ME fluid input hatches, one ME item output bus and one ME
fluid output hatch**. Normal buses, stocking buses, crafting buffers, dual hatches and energy hatches are rejected.
Energy comes from your **GTNA wireless network**: bind the owner by right-clicking the controller with a Data Stick.

### The three field families

The structure holds 138 **Spacetime Compression**, 168 **Time Acceleration** and 48 **Stabilisation** field
generators, each in 9 tiers. Every block of one family must be the **same tier**; the three families can differ.

* **Compression** decides which planets you can run (each planet has a minimum) and makes each tier above it 3% faster.
* **Acceleration**: each tier above the first halves the time and costs 9.25 points of success chance.
* **Stabilisation**: each tier above the first adds 5 points of success chance and takes 5 points of yield. The first
  tier also cuts the EU you get back by 40%; each higher tier gives back 5 points of that.

### Planets

Put a **Planet Block** in the controller's slot: Overworld, Nether, End, Moon, Mars, Venus, Mercury or Glacio (the space
planets need Ad Astra, which this pack has). Higher planets need more gas, more time and better compression. The
Overworld needs **1,000,000 buckets each of hydrogen and helium**; JEI's Eye of Harmony page lists every planet's gas,
time, EU and outputs.

### Running a cycle

* While idle and enabled the Eye pulls in hydrogen and helium once a second. **Starting a cycle uses all stored
  gas**, extra included, and too much is as bad as too little: overflow above the requirement lowers both chance and
  yield (penalty = 1 - e^-(30 x overflow)^2). Feed it the exact amount.
* A programmed circuit **0 to 24** sets speed: circuit k makes the cycle 2^k times faster and costs 4^k times the EU.
  The EU you get back and the products don't change.
* A **success** gives the planet's items and fluids and returns EU to the network (minus Nexus losses). A
  **failure** gives molten SpaceTime (chance x 28,800 mB) instead, and still returns the EU. Repeated failures at the
  same chance build up toward a guaranteed success.
* Outputs wait if the ME outputs or the network are full.

Pair it with the [Eye of Harmony Injector](../multiblocks/eye_of_harmony_injector.md), which tops up any number of
Eyes with exactly the gas each one's planet needs.
'''

# ---------------------------------------------------------------- Space Elevator and its modules
DEEP['multiblocks/space_elevator.md'] = '''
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
'''

# ---------------------------------------------------------------- Dyson Sphere
DEEP['multiblocks/dyson_sphere_launch_site.md'] = '''
## How the Dyson Sphere works

Two machines and one invisible thing: the **Launch Site** builds a Dyson Sphere around your star system's star, the
**[Ray Receiving Station](dyson_sphere_ray_receiving_station.md)** takes its power back down. Every player has their
own sphere per star system (the Overworld's system is one, Proxima Centauri's planets another).

### Building the sphere (this machine)

1. Build the Launch Site and give it power: energy hatches, or none at all, in which case it pays each launch up front
   from your **wireless EU network**.
2. Feed it **Solar Sails** (120 s each at UHV) and **Small Launch Vehicles** (900 s each at UXV). A sail adds a sail; a
   vehicle adds a **node**. The Empty Small Launch Vehicle comes back 99% of the time, so loop it back to its recipe.
3. A sphere holds **2,048 sails + 256 per node**. Sails above that are slowly lost, so launch nodes as well as sails.
4. It does not overclock or parallel. What speeds it up:
   * **Space Elevator Motors** in its structure: time is divided by the motor tier.
   * **Space Warpers**: used up the moment they go in, each one gives 15 minutes of **overload** that speeds launches
     up much further (the longer the overload runs, the stronger it gets).

The controller shows the sphere's sails, nodes and how much power it can give.
'''

DEEP['multiblocks/dyson_sphere_ray_receiving_station.md'] = '''
## How the Ray Receiving Station works

It pulls power from the Dyson Sphere your [Launch Site](dyson_sphere_launch_site.md) built around this star system's star.

1. Build it in the star system whose sphere you want (the planet matters, see below).
2. Pick the output in its GUI:
   * **EU mode:** power goes into **Dynamo or Laser Source hatches**, or straight into your **wireless EU network** if
     there are none.
   * **Critical Photon mode:** one Critical Photon per 2,147,483,647 EU instead of power.
3. **EU/t = power points used x planet coefficient x star coefficient.** Planets: Overworld 1.0, End 1.07, Mars
   1.01, Moon 1.3, Venus 1.6, Mercury 2.3, Glacio 2.2; Proxima Centauri's star multiplies by 2.3 again. A dimension
   with no planet counts as the Overworld.
4. It takes at most 2.2e12 power points (1,024 A of MAX). **Astral Array Fabricators** in the controller slot raise
   that limit (n^2 x 2 times as many for n arrays).
5. Several stations can share one sphere: the **request limit** in the GUI caps how much of it each one takes.
6. **Gravitational Lenses** are used up as soon as they go in: x4 output for 10 minutes each.

If it gives nothing: check the sphere has sails (the Launch Site's controller), that you are in the right star
system, and that the hatches or wireless network can take the power.
'''

# ---------------------------------------------------------------- Bose-Einstein Condensate network
BEC = '''
## The BEC network in one page

The five BEC machines (GT New Horizons' TecTech) work together as one network:

1. **[Entanglement Apparatus](bec_entanglement_apparatus.md)** turns a fluid (molten neutronium, infinity, spacetime...)
   into **Entangled Condensate**. It uses as much fluid as its EU allows (more power = more condensate at once).
2. **Bose-Einstein Condensate Conduits** (or conduit casings) carry condensate between the machines' **BEC Hatches**.
   Only conduits of the **same colour** connect (right-click with a dye to paint; sneak + empty hand clears it), so
   colours let you run separate networks side by side.
3. **[Containment Field](bec_containment_field.md)** stores condensate. Its capacity is the **field strength** you set
   in its GUI: 1 L per unit, costing 1 EU/t per unit. Overfilled, it deletes a tenth a second; **if it ever shuts down
   its contents are gone**, so give it steady power. Several fields share what comes in by capacity.
4. **[Maxwell Gate](bec_maxwell_gate.md)** is a one-way valve between two networks with per-condensate filters.
5. **[Observation Array](bec_observation_array.md)** + **[Teleportation Nodes](bec_teleportation_node.md)** are the
   factory: the array holds the nanites, power and condensate; nodes linked to it (Line-Of-Sight Connector Hatches)
   run the BEC assembly recipes.

A recipe on a node asks for: items (each slot needs **nanites** of at least its tier in the array's Nanite
Containment Bus), EU, and **condensate**, which can arrive any time while it crafts. Missing condensate at the end
fails the craft; condensate it did not ask for slows it, and more than 3 unrequested kinds fail it at once, so keep
condensates you don't need for that recipe out of the array's network (that is what the Maxwell Gate is for).
'''
for _m, _extra in {
    'bec_entanglement_apparatus': '''
### This machine: the Entanglement Apparatus

* Pipe the source fluid into its input hatches (JEI's Condensate Entangling page lists them: e.g. 144 mB of a molten metal
  becomes 144 L of condensate). It makes condensate **even if no storage has room**, so build Containment Fields first.
* It uses as much fluid as the supplied EU/t allows, and the run lasts as long as the slowest condensate being made.
  More amps (multi-amp or laser hatches) = more condensate per run.
* Its BEC Hatch connects it to the conduits.
''',
    'bec_containment_field': '''
### This machine: the Containment Field

* Set the **field strength** in the GUI = how many litres it holds; it costs that many EU/t all the time.
* Never let it lose power or structure: contents are voided the moment it shuts down.
* A **Condensate Detector Hatch** outputs a redstone level from what is stored (for automation).
''',
    'bec_maxwell_gate': '''
### This machine: the Maxwell Gate

* Two BEC hatches: condensate on the **left** network becomes visible to the **right** network, never back. An Apparatus
  can only push from right to left; an Observation Array can only pull from left to right.
* Filters: one slot per condensate type in its GUI (none = everything passes). Fluids in its input hatches set the
  filter to their condensates.
* Switch the flow with a Machine Controller Cover or the power button. It uses 1 A UIV while on.
''',
    'bec_observation_array': '''
### This machine: the Observation Array

* Put **nanites** in its Nanite Containment Bus: mixed nanites count as the lowest tier, and only 30,720 count at once.
* Give it enough EU for all its nodes: nodes stall when they ask for more power than the array has.
* Link each [Teleportation Node](bec_teleportation_node.md) with a Line-Of-Sight Connector Hatch pair (they need a clear line).
''',
    'bec_teleportation_node': '''
### This machine: the Teleportation Node

* It is the input / output of the factory: items in its input bus, products out of its output bus; nanites, power and
  condensate come from the linked Observation Array.
* Each item slot of a recipe needs nanites of its tier or higher; more nanites craft faster, but a tier above the
  requested one slows that slot by 2^(difference).
* It does not overclock; its EU/t stays the same even while it waits. Set min / max parallels and a speed divisor in
  its GUI; the Nanite Tier Detector Hatch reads what it asks for, the Node Controller Hatch pauses it.
''',
}.items():
    DEEP[f'multiblocks/{_m}.md'] = BEC + _extra

# ---------------------------------------------------------------- particle beamline (Large Hadron Collider has its own long page)
BEAM = '''
## Where this fits in the beamline

A **beam** is one particle type with an **amount**, an **energy** (keV) and a **focus**. It travels through beam
hatches and **Beamline Pipes** (straight lines; mirrors turn it). The usual line:

**[Source Chamber](source_chamber.md)** (makes the beam from a material) -> **[Linac](linac.md)** (raises energy) ->
optional **[Synchrotron](synchrotron.md)** (turns it into photons) -> **[Target Chamber](target_chamber.md)** (chips) or
**[Beam Crafter](beam_crafter.md)** / **[Large Hadron Collider](large_hadron_collider.md)**.
Helpers: **[Beam Mirror](beam_mirror.md)** (turn), **[Beam Splitter](beam_splitter.md)** (share),
**[Beam Stabilizer](beam_stabilizer.md)** (buffer). Particle details: [Particle beams](../lines/beamline.md).
'''
for _m, _extra in {
    'source_chamber': '''
### Running the Source Chamber

1. Power it and put the source material in its input bus (JEI's Source Chamber page: which material gives which particle).
2. It makes one packet a second; the beam leaves through the **Beam Output Hatch in the middle of the back**.
3. More voltage does **not** make it faster: it raises the beam's **energy**, up to what the material and particle allow.
''',
    'linac': '''
### Running the Linac

1. Beam in at one end, out at the other; it raises the energy once a second.
2. **Length** (19 to 83 blocks, always odd) and power raise the energy (with the cube root of power); input energy
   above 7,500 keV adds nothing more. Longer lines lose **focus**.
3. **Coolant:** 1,000 L per block of length every second, colder than 200 K (liquid oxygen, nitrogen or helium; the gas
   comes back to recycle). Colder coolant keeps more focus.
4. One energy hatch gives 1 A of its voltage; two hatches give all they can take.
''',
    'synchrotron': '''
### Running the Synchrotron

1. A charged beam goes in; **photons** always come out (it sends on the light the beam gives off).
2. Photon energy rises steeply with the input energy and the **antenna casing** tier (all antennas the same tier);
   the photon amount rises with the square root of power.
3. Input focus must be **25 or better**. Coolant: 32,000 L a second, colder than 200 K (the gas comes back).
4. Exactly **four energy hatches** of one voltage and amperage (or four laser hatches). Glass LuV or better.
''',
    'target_chamber': '''
### Running the Target Chamber

1. **Masks** go in the bus above the Focus Holder (front), **targets** (wafers) in the bus above the Target Holder (back).
2. The beam must be the right **particle**, have an energy **inside the recipe's window**, and enough focus (JEI shows all
   three). While it doesn't fit, work stops and keeps its progress.
3. Time = particles needed / beam amount x 5 s; no overclocking. One mask is used per batch.
4. Outputs come by the stack: an ME Output Bus helps.
''',
    'beam_crafter': '''
### Running the Beam Crafter

1. Two beam input hatches: every particle that arrives is banked in a buffer for its kind (up to 2 billion each); energy
   and focus don't matter here.
2. A recipe needs set amounts of two particles plus items / fluids; it starts on the items alone and waits for the
   beams (still drawing power), then goes as fast as the buffers allow, up to 1,024 at once. No overclocking.
''',
    'beam_mirror': '''
### Using the Beam Mirror

It needs no power. The **small shape** turns the beam upward; the **tall shape** sends it back the way it came, four
blocks higher. It turns its two beam hatches the right way itself; just line the pipes up.
''',
    'beam_splitter': '''
### Using the Beam Splitter

It needs no power. One beam in, four **Filtered Beam Output Hatches** out: every hatch whose filter passes the beam's
particle gets an equal share of the amount; energy and focus stay the same.
''',
    'beam_stabilizer': '''
### Using the Beam Stabilizer

It needs no power. It stores up to 100,000 particles of one beam and lets them out at the steady amount you set in the
controller (shift: steps ten times as big). It only takes another kind once it is empty. Use it in front of machines
that need an even supply (the Target Chamber, the Collider).
''',
}.items():
    DEEP[f'multiblocks/{_m}.md'] = BEAM + _extra

# ---------------------------------------------------------------- Water Purification Plant
DEEP['multiblocks/purification_plant.md'] = '''
## How the Purification Plant works

Purified water (grades 1 to 8) is a GT New Horizons line: each grade is made by its own **purification unit** from
the grade below it, and a single **Water Purification Plant** powers them all.

### 1. The plant

Build the plant and give it **energy hatches**: it is the only thing that takes power. Every unit within **32
blocks** of it links on its own and draws from the plant's power. Units have no energy hatches.

### 2. The eight units

| Grade | Unit | What it uses (per cycle) | Chance |
|---|---|---|---|
| 1 | Clarifier | Activated Carbon Filter Mesh (one per cycle) | 70% |
| 2 | Ozonation | Ozone: 128k / 256k / 512k / 1M L | 20 / 40 / 60 / 80% |
| 3 | Flocculation | 100k L Polyaluminium Chloride | 90% (10% without) |
| 4 | pH Adjustment | Sodium Hydroxide and Hydrochloric Acid to balance it | 95% |
| 5 | Plasma Heater | Helium Plasma to heat, Liquid Helium to cool | 95% |
| 6 | UV Treatment | all 9 purification lenses in an input bus (not used up) | 95% |
| 7 | Degasser | noble gases and a superconductor | 95% |
| 8 | Baryonic Perfection | Quark Creation Catalysts and Molten Neutronium | 95% |

Each unit takes the previous grade's water (grade 1 takes plain water) through an input hatch and outputs its own
grade through an output hatch. JEI's pages for each grade show the exact amounts.

### 3. Things to know

* The **chance** is for the water output: a failed cycle uses the inputs and gives no water. Plan for it, or loop the
  failures' byproducts back.
* **Water boost:** keep a little of the **next** grade of water in a unit's input hatch: it uses 10% of the input
  amount of it and gets **+15% chance** (grades 1 to 7).
* Every unit runs up to **64 parallels**.
* Want it simpler? The [Super Water Purifier](super_water_purifier.md) (UHV) makes every grade in one machine.
'''

# ---------------------------------------------------------------- antimatter and annihilation
DEEP['multiblocks/antimatter_forge.md'] = '''
## How the Antimatter Forge works

GoodGenerator's Antimatter Forge turns **protomatter into antimatter**, and it is a gamble you tune.

1. **Power** is a constant drain: 10,000,000 + (antimatter x 1000)^(1.5 - M) EU/t passively, plus (antimatter x
   10,000)^(1.5 - G) EU per cycle to produce. It decays 1% a tick when empty. Feed it a lot.
2. **Protomatter** in its input hatch; antimatter collects in its **16 antimatter hatches**.
3. Every second (one cycle) each hatch gains (1/16) x antimatter^(0.5 + C), multiplied by a random number around
   0.2 + A. **The gain can be negative.** Then all hatches above the lowest one lose half the difference, so keep them even.
4. Running out of power or protomatter mid-cycle voids 10% of the antimatter.

### Stabilisation fluids (the letters above)

Each kind takes one fluid at a time; better fluids give a bigger number:

* **Magnetic (M):** Molten Purified Tengam 0.1, Tachyon Rich Temporal Fluid 0.2, Molten Magmatter 0.3 (uses antimatter^0.5 L a cycle)
* **Gravity (G):** Molten SpaceTime 0.05, Spatially Enlarged Fluid 0.10, Molten Eternity 0.15 (antimatter^0.5 L)
* **Containment (C):** Molten Shirabon 0.05, Molten Magnetohydrodynamically Constrained Star Matter 0.10 (antimatter^(2/7) L)
* **Activation (A):** depleted Naquadah Fuel MkV 0.05, MkVI 0.10 (antimatter^(1/3) L)

Start small and add stabilisers one at a time; watch the controller to see whether the antimatter grows.
The antimatter goes to the [Antimatter Generator](antimatter_generator.md).
'''

DEEP['multiblocks/antimatter_generator.md'] = '''
## How the Antimatter Generator works

1. **Two fluid input hatches** on the two side spots: Semi-Stable **Antimatter** in one, a **matter** fluid in the other.
2. Each cycle (1 tick, inputs checked every 5 s) it burns **everything** in them: equal amounts react, and any
   imbalance lowers efficiency (efficiency = the smaller of antimatter/matter and matter/antimatter). Invalid fluids are voided.
3. Energy = A x antimatter^E per cycle, 1e12 EU per L of antimatter at the base; the matter fluid sets the boost
   (Molten Copper 1.00, Molten Superconductor Base UIV 1.02, UMV 1.03).
4. Each burst goes into the **dynamo / laser hatches over the next 5 seconds**; what they cannot take by then is lost,
   so give it big hatches. Max 9.22e18 EU a cycle.
5. **Wireless:** a screwdriver switches the output to your wireless EU network (needs Superconductor Base UMV as the
   matter; still limited by the hatches).

Antimatter comes from the [Antimatter Forge](antimatter_forge.md) or the [Strange Matter Aggregator](strange_matter_aggregator.md).
'''

DEEP['multiblocks/strange_matter_aggregator.md'] = '''
## How the Strange Matter Aggregator works

It breeds **Semi-Stable Antimatter** and makes the fuel rods for the annihilation generators.

1. **Rings:** behind the main section go 3 to 8 rings, at least one of each kind, built from Field Generators
   (GTAA's own, or GT: Nexus's when it is installed): Spacetime Compression = **Oscillator**, Stabilisation =
   **Constraintor**, Time Acceleration = **Merger**. Generator tier 0-2 / 3-5 / 6-8 = ring tier 1 / 2 / 3. The 3D
   view's shapes show the ring counts. GTAA's generators are made in the Assembler (tiers 0-2 at UHV, 3-5 at UEV,
   6-8 at UIV).
2. **Power** comes from the wireless EU network (no energy hatch).
3. Each parallel takes (256 / sqrt(Oscillator rings)) mB of antimatter + hydrogen plasma and gives 1 L, plus 1 L more
   for every consecutive run (up to 24 / 144 / 384 runs by Merger tier). **Keep it running** for the bonus.
4. A **maintenance fluid** every run: SpaceTime, Universium or Magnetohydrodynamically Constrained Star Matter; better
   ones give more rods per Nuclear Star, need less plasma, and give byproducts. Without GT: Nexus only SpaceTime
   (GTAA's Molten SpaceTime, from the fusion reactor) is available.
5. It also eats Stellar Alloy Frames (1 per L), Tesseracts and Nuclear Stars; an Exquisite Strange Crystal doubles the byproducts.
'''

DEEP['multiblocks/real_annihilation_generator.md'] = '''
## Running the Real Annihilation Generator

1. **Fuel:** every 5 s it burns every Antimatter, Antimatter Fuel Rod and Strange Annihilation Fuel Rod in its input
   buses (each rod gives what it gives in the Artificial Star) and all liquid antimatter in its hatches (1e12 EU per mB).
2. **Power goes straight to your wireless EU network**; no dynamo hatches.
3. **Field generators** (time, spacetime, stabilisation) multiply output: x(1 + tiers / 9). **Running without a break**
   raises output up to x2.
4. Burnt rods can come back as Stellar Construction Frame Material (time x spacetime x stabilisation tier / 1000), so
   keep an output bus.
'''

DEEP['multiblocks/lightning_spire.md'] = '''
## Running the Lightning Spire

1. Feed **Spire Lightning Rods** through its input bus; it holds up to **512**. Breaking the controller drops them.
2. Every 12.8 s every rod strikes: **28,000,000 EU per rod** into the buffer (the buffer holds 280,000,000 EU per rod).
   Weather does not matter.
3. Each strike costs **128 L coolant** (Cryotheum, or Liquid Helium) and **72 L Molten Iron** per rod, in its input
   hatches. No coolant or iron, no strike.
4. The buffer empties into **Dynamo or Laser Source hatches**: size them for 28M EU per rod every 12.8 s
   (about 109,000 EU/t per rod on average).
5. Screwdriver toggles the lightning visuals.
'''

DEEP['multiblocks/eye_of_harmony_injector.md'] = '''
## Running the Eye of Harmony Injector

An [Eye of Harmony](../gtmultis/eye_of_harmony.md) needs exactly the right amount of hydrogen and helium, and too much
hurts. This machine feeds any number of Eyes the exact amount each one's planet needs.

1. Fill its **input hatches** with hydrogen and helium (or connect them to ME).
2. **Link:** sneak-right-click this controller with a **Data Stick**, then right-click each Eye of Harmony controller
   with it. **Sneak + screwdriver** clears all links.
3. It tops each Eye up to its planet's requirement, never over. Give it power (multi-amp and laser hatches work).
'''

DEEP['multiblocks/extreme_craft_center.md'] = '''
## Setting up the Extreme Craft Center

It replaces walls of Molecular Assemblers: crafting patterns run inside it, results go straight to ME.

1. Connect an **ME cable to the controller's face**. It shows up as a crafting provider on that network.
2. Put **encoded patterns** in its input bus: crafting, smithing and stonecutting patterns. They are pulled inside
   (up to 1,024); anything else goes to the output bus.
3. **Extreme Crafting Table recipes:** encode them as *processing* patterns using JEI's Extreme Crafting page; the
   inputs must add up to the recipe exactly. Other processing patterns are not accepted.
4. It uses **no EU** and no assemblers. **Screwdriver** changes the **magnification**: each pattern crafts x1 up to
   x1,048,576 per push. Sneak + screwdriver takes the patterns back out.
'''

DEEP['multiblocks/singularity_data_hub.md'] = '''
## Setting up the Singularity Data Hub

1. It stores **unlimited types and amounts** of items and fluids.
2. **Connect the controller to an ME network:** the hub becomes storage on it, like a giant drive.
3. While running it also pulls everything out of its own input buses and hatches.
4. Power: 98,304 EU/t (1/20 of UHV) from an energy hatch, or from your wireless network if it has none. **The storage
   is locked while it is not running**, so keep it powered.
5. Broken, the controller keeps its contents (pick it up and place it again).
'''

DEEP['multiblocks/quantum_force_transformer.md'] = '''
## Running the Quantum Force Transformer

It runs whole GT++ processing chains in one step (the rare earths, the platinum group, nuclear lines...).

1. **Catalysts:** every recipe needs its catalyst in an input bus. It is not used up, and **the number of catalysts
   sets the maximum parallels**, so put in a stack.
2. **Manipulators** in the structure set the **crafting tier** (which recipes it can run); **Shielding Cores** set the
   **focus tier** (how strong the boosts are). Every Manipulator must be the same tier, and every Shielding Core; the Configurator upgrades them all at once.
3. **Outputs:** each recipe has several outputs with an equal chance each. Two plasmas change that:
   * **Neptunium Plasma + a programmed circuit** focuses one output (circuit 0 = the first output in JEI).
   * **Fermium Plasma** raises the chance of every output.
   * Plasma use: focus tier x 4 x sqrt(parallels) L/s. **Running out voids the run**, so keep both stocked.
4. Power with energy hatches; JEI shows each recipe's tier.
'''

# ---------------------------------------------------------------- circuits and assembly
DEEP['multiblocks/nanochip_assembly_complex.md'] = '''
## Running the Nanochip Assembly Complex

It makes **every circuit**: the Circuit Assembler's recipes and the Assembly Line's circuit recipes.

1. **Modules** go in the **3x3 bay on the roof**. A Firewall Projection Casing marks an empty spot. The
   **Assembly Matrix** module is required; the others each unlock a family of circuits (the controller lists which
   module each recipe needs): Board Processor, Cutting Chamber, Wire Tracer, Etching Array, Biological Coordination,
   Optical Organizer, Encasement Wrapper, Part Processor.
2. **32 parallels per installed module**, and perfect overclocks: more modules = faster everything.
3. Power, input buses (an ME bus or pattern buffer suits it), input hatches for solder, output bus.
4. Assembly Line circuits still need their **research data**, as in the normal Assembly Line.
'''

DEEP['multiblocks/miracle_top.md'] = '''
## Running the Miracle Top

1. **Grow it ring by ring.** It is a ring section plus a conveying section, with **2 to 16 rings** (the 3D view's shapes,
   the Configurator's Growth tab builds the next ring). Each ring gives **128 parallels** and **+400% speed**.
2. **8 rings or more:** perfect overclocks.
3. It runs **Circuit Assembler** recipes, its own **Miracle Top** recipes (those only get the rings' speed, no
   parallels), and **Quantum Inversion** (Critical Photons into Antimatter and Core Elements).
4. Power, buses and hatches as usual; recipes with many ingredients like an ME Pattern Buffer.
'''

DEEP['multiblocks/circuit_assembly_line.md'] = '''
## Running the Circuit Assembly Line

It has two modes; **screwdriver the controller** to switch.

**Circuit Assembly Line mode** (the cheap one):

1. The first circuit it makes **imprints** it: from then on it only makes that circuit, from cheaper GT++ recipes.
   Imprints are permanent; break and replace the controller to clear one.
2. Its length is **5 to 16 slices** (the shapes in the 3D view): **4 parallels per slice**.

**Circuit Assembler mode:** any circuit, up to one tier below its energy hatch tier.

Both modes do 4/4 perfect overclocks.
'''

DEEP['multiblocks/component_assembly_line.md'] = '''
## Running the Component Assembly Line

1. It assembles **components** (motors, pumps, pistons, conveyors, robot arms, emitters, sensors, field generators) in
   big batches from molten metals and parts.
2. The **Component Assembly Line Casing** tier limits what it can make: an IV casing makes IV components and below.
   Each casing tier above a recipe **halves its time**.
3. Normal overclocks with no tier-skip limit. Most recipes need many fluids: use several input hatches or an ME Input Hatch.
'''

DEEP['multiblocks/integrated_assembly_matrix.md'] = '''
## Running the Integrated Assembly Matrix

An Assembly Line that does its own logistics: inputs can go in any input bus or hatch, in any order.

1. **128 parallels**, at 1.5x the base time.
2. It still needs **research**: a data stick in its Data Access Hatch (or a data bank link), as for the Assembly Line.
3. **Nanites speed it up** (in an input bus, not used up): up to 256 **Silver Nanites** bring it to 100% speed; up to
   1,024 **Gold Nanites** to 200% and double the parallels.
'''

# ---------------------------------------------------------------- fusion
DEEP['multiblocks/compact_fusion.md'] = '''
## Running a Compact Fusion Computer

1. Pick the mark for your fusion tier: MK-I runs LuV recipes and below, MK-II ZPM, MK-III UV, MK-IV UHV, MK-V UEV.
2. **Energy hatches** (up to 32, of the mark's tier or better) do two jobs: power, and **start-up buffer**. Each hatch
   adds its capacity (MK-I 5M EU each, up to MK-V 640M), and the total must be **more than a recipe's start-up EU**
   (JEI shows it) or that recipe never ignites.
3. **Parallels:** 64 + 64 for every tier the machine is above the recipe.
4. Overclocks are perfect: 2/2 for MK-I to III, 4/4 for MK-IV and V.
5. Two fluid input hatches (the two fusion inputs) and an output hatch, as on a normal fusion reactor.
'''

# ---------------------------------------------------------------- naquadah fuel
DEEP['multiblocks/large_naquadah_reactor.md'] = '''
## Running the Large Naquadah Reactor

1. **Fuel:** Liquid Nuclear Fuel or Liquid Naquadah Fuel (MkI-MkVI) in an input hatch.
2. **Liquid Air, 2,400 L/s, always.** Without it the reactor **voids the fuel** and makes nothing.
3. **Coolant (optional, efficiency):** Liquid Nitrogen 1,000 L/s 150%, Liquid Helium 1,000 L/s 275%, Tachyon Rich
   Temporal Fluid 20 L/s 500%.
4. **Booster (optional, more power and more fuel):** Molten Caesium x2, Molten Uranium-235 x3 (180 L/s), Molten
   Naquadah x4, Molten Atomic Separation Catalyst x16, Spatially Enlarged Fluid x64 (20 L/s).
5. Exactly **one Dynamo or Laser Source hatch**, big enough for what you boost it to.
'''

DEEP['multiblocks/hyper_naquadah_reactor.md'] = '''
## Running the Hyper Naquadah Reactors

1. Each **Hyper reaction** burns Naquadah Fuel with a catalyst (JEI's Hyper Naquadah Reaction page) for a fixed EU/t per
   parallel. The Hyper reactor runs MkI-MkIV reactions; the **Advanced** one runs all of them.
2. **Parallels:** Hyper 4, or **16** with 50 L/s Naquadah Gas at the start of a run (and x8 power, x4 speed);
   Advanced 16, or **64** with 100 L/s Molten SpaceTime (x16 power, x4 speed).
3. Power goes out through **dynamo / laser hatches**. Power they can't take is lost, so size them for the boosted output.
'''

DEEP['multiblocks/naquadah_fuel_refinery.md'] = '''
## Running the Naquadah Fuel Refinery

1. It makes **Naquadah Fuel MkI-MkVI** (JEI: inputs and the coil tier each fuel needs).
2. **Field Restriction Coils** set the fuel tier: **all coils the same tier**, 4 parallels per coil tier, and one
   perfect overclock per coil tier above the recipe's.
3. The [Fuel Refining Complex](fuel_refining_complex.md) is the bigger, faster version.
'''

DEEP['multiblocks/fuel_refining_complex.md'] = '''
## Running the Fuel Refining Complex

1. It refines Light + Heavy Naquadah Fuel and Atomic Separation Catalyst **straight into Naquadah Fuel MkI-MkVI**.
2. **Field Restriction Coils** set the fuel tier and give 4 parallels per tier (all the same tier).
3. **Heat** = coil temperature + 100 K per voltage tier above MV; every 900 K above a recipe's heat is one perfect overclock.
'''

# ---------------------------------------------------------------- heat and compression
DEEP['multiblocks/exothermic_hearth.md'] = '''
## Running the Exothermic Hearth

A huge Electric Blast Furnace (256 parallels).

1. **Heat** = its coils' temperature + 100 K for every voltage tier past MV. Every 900 K above a recipe's heat: -5% EU;
   every 1,800 K: one **perfect** overclock.
2. **It heats up while running:** parallels grow up to x2 over 30 minutes of constant work, and cool fast when it stops.
   Keep it busy. **Molten Blaze** (250-500 mB/s) makes it heat up 6x faster.
3. Multi-amp and laser hatches work.
'''

DEEP['multiblocks/black_hole_compressor.md'] = '''
## Running the Black Hole Compressor

1. As a plain **Compressor** it works like any mega compressor (8 parallels per voltage tier, 500% speed).
2. **Open a black hole:** put a **Black Hole Seed** in. Stability starts at 100 and falls 1 per second; at 0 it voids
   outputs and closes a minute later.
3. **Feed Spacetime** to stop the decay: 1 L/s, doubling every 30 s you hold it.
4. Low stability is a bonus: parallels x2 below 50, x4 below 20 (and the compressor uncapped below 20).
5. **Neutronium Compressor mode** (Avaritia singularities) needs an open black hole. A **Black Hole Collapser** closes it
   on purpose; open a new one to reset.
'''

DEEP['multiblocks/spinmatron.md'] = '''
## Running the Spinmatron-2737

1. **Rotors:** its rotor holders take turbine rotors; **4 parallels per total turbine tier** of all rotors.
2. **Diesel:** recipe tier x 10 mB/s, always; no diesel, no work.
3. **Upgrade blocks:** Naquadah Alloy, Neutronium or Infinity (block + frame) in the marked spots.
4. 300% speed, 70% EU; multi-amp and laser hatches work.
'''

DEEP['multiblocks/electric_implosion_compressor.md'] = '''
## Running the Electric Implosion Compressor

1. Every Implosion Compressor recipe **without explosives**.
2. The **27 containment blocks** set the parallels (all the same): Neutronium 1, Infinity 4, Transcendent Metal 16,
   Spacetime 64, Universium 256.
'''

DEEP['multiblocks/mega_distillation_tower.md'] = '''
## Running the Mega Distillation Tower

1. Build **2 to 13 layers** (the 3D view's shapes): **one fluid output hatch per layer**, like the normal tower: each
   layer outputs one product, top to bottom in JEI's order.
2. Up to **256 parallels**. Input hatch and the solid output bus at the bottom.
'''

# ---------------------------------------------------------------- farms and loot
DEEP['multiblocks/mystical_cultivation_array.md'] = '''
## Running the Mystical Cultivation Array

1. **Seeds** go in its **Seed Hatches** (up to 2): each seed is one crop and is never used up. Mystical Agriculture seeds
   and normal crops both work.
2. **Soil:** dirt or farmland gives 4x a crop's drops; Mystical Agriculture farmland more (Inferium 5x, Prudentium 6x,
   Tertium 7x, Imperium 8x, Supremium 10x, Insanium 12x), all soil the same kind.
3. **Glass caps the voltage:** Glass HV, Tempered IV, Laminated LuV, Fusion Glass any.
4. It harvests every 5 s at LV, twice as fast each tier (0.25 s at LuV), with room for 64 crops at LV doubling each tier.
5. Water: 1 L per 4 crops a second. The output spot also takes an ME Output Bus.
'''

DEEP['multiblocks/eden_garden.md'] = '''
## Running Eden Garden

1. Every **Greenhouse** recipe, 100 times faster, with **64 parallels per voltage tier**.
2. Seeds or saplings in the input bus (as in JEI's Greenhouse page); **no fertilizer or herbicide** needed. Water as the recipe asks.
'''

DEEP['multiblocks/library_of_ruina.md'] = '''
## Running the Library of Ruina

1. Put a **Twilight Forest boss trophy** in an input bus: it brings back that boss's loot every run. The trophy is not used up.
2. 8 parallels (a Parallel Hatch raises it), 167% speed, no efficiency lost when overclocked.
3. Get the trophies by beating the bosses once (HV-ish Twilight Forest progression), then farm here.
'''

DEEP['multiblocks/laser_meteor_miner.md'] = '''
## Running the Laser Meteor Miner

It mines the meteor Blood Magic's **Mark of the Falling Tower** ritual calls down.

1. Put the ritual's **Master Ritual Stone in the laser's column below the machine**, and a block **48 blocks above the
   top of the machine**, right over the beacon, to catch the meteor.
2. Three tiers (the 3D view's shapes): one block per cycle (with the fortune of the pickaxe in the first input bus),
   one row (Fortune III), or one layer (Fortune IV).
3. Cycles take 2 s at MV and overclock with power. Careful: **everything within 40 blocks** of the meteor's centre is
   mined, not only the meteor.
'''

DEEP['multiblocks/nether_interface.md'] = '''
## Running the Nether Interface

1. It brings back Nether resources: ancient debris, netherite scrap, quartz, glowstone, blaze rods and more (JEI).
2. **1 A of IV per parallel**, up to 64 parallels: more amps = more at once. One run a minute.
'''

DEEP['multiblocks/industrial_rock_breaker.md'] = '''
## Running the Industrial Rock Breaker

1. Water and lava in its input hatches.
2. A **programmed circuit** picks the block: 1 Cobblestone, 2 Stone, 3 Obsidian (uses redstone), 4 Basalt, 5 Deepslate,
   6 Netherrack, 7 End Stone (needs one of the block in the bus).
3. 8 parallels per voltage tier, 200% faster.
'''

DEEP['multiblocks/silicon_rock_synthesizer.md'] = '''
## Running the Silicon Rock Synthesizer

1. Every Industrial Rock Breaker recipe; the **circuit** picks the block (1 Cobblestone ... 7 End Stone).
2. 4 parallels, x4 per voltage tier above LV. Output x4; with **1,000 mB water and 1,000 mB lava** sitting in its
   hatches, x1,024. The water and lava are not used up.
'''

DEEP['multiblocks/super_water_purifier.md'] = '''
## Running the Super Water Purifier

1. **Every grade** of purified water in one machine, no units: a **programmed circuit** picks the grade (1-8).
2. 256 parallels at UHV, x4 per tier above (up to 2,000,000). Water in, purified water out.
'''

DEEP['multiblocks/ore_processing_factory.md'] = '''
## Running the General Ore Processing Factory

1. It runs every **Integrated Ore Processor** recipe: raw ore in, dusts and byproducts out (JEI's Ore Processing page).
2. Fixed **6.4 s** per run, no overclocking: instead it processes **as many inputs at once as its power allows**.
3. **Lubricant:** 3,200 mB every 12.8 s.
'''

# ---------------------------------------------------------------- magic
DEEP['multiblocks/alfheim_teleportation_array.md'] = '''
## Running the Alfheim Teleportation Array

1. It runs every Botania altar craft: mana pool, runic altar, terra plate, elven trade (circuit 3), pure daisy, petal
   apothecary, Mythic Botany infuser and rune rituals. Runes and catalysts are kept.
2. **Mana:** liquid mana (1 mB = 100 mana) in an input hatch, or Mana Hatches. It burns **100 mB a second** just to run.
   An **Everlasting Guilty Pool** or an **Asgard Dandelion** in an input bus gives unlimited mana.
3. Parallels are effectively unlimited; no efficiency lost when overclocked.
4. After the Gaia Guardian, recipes with Gaia Spirit are made only here.
'''

DEEP['multiblocks/draconic_fusion_crafting.md'] = '''
## Running Draconic Fusion Crafting

Draconic Evolution's fusion crafting without injectors.

1. **Core casings set the tier:** Draconium (1), Wyvern (2), Awakened (3), Chaotic (4). A recipe needs at least its
   tier (JEI shows "Fusion casing tier"); each tier above halves its time; tier 4 gives perfect overclocks.
2. Catalyst and ingredients go in input buses; 8 parallels (a Parallel Hatch adds more), 200% speed, 50% EU.
3. It also makes **Dragon Hearts** (from a Cyclic Heart Container, tier 3) and **Chaos Shards** (tier 3, and 1 into 2 at
   tier 4); see [Draconic Evolution](../lines/draconic-evolution.md).
'''

# ---------------------------------------------------------------- late-game fabricators
DEEP['multiblocks/crystalline_infinitier.md'] = '''
## Running the Crystalline Infinitier

1. **Autoclave** or **Chemical Bath** recipes; pick the mode in the controller GUI (+300% speed as an autoclave,
   +1,500% as a bath).
2. The **field generator** tier (Containment 1, Ultimate Containment 2, Stabilisation 3-11) and the voltage tier set
   the parallels; a higher field also lowers EU per tier. A **Stabilisation Field Generator** enables perfect overclocks.
'''

DEEP['multiblocks/micro_spacetime_fabricatorio.md'] = '''
## Running the Micro SpaceTime Fabricatorio

1. It makes **Quantum Anomalies** and **Nuclear Stars** in bulk (JEI), 16 parallels.
2. The **field generator** tier (Containment 1, Ultimate Containment 2, Stabilisation 3-11) speeds it up; a
   **Stabilisation Field Generator** enables perfect overclocks.
'''

DEEP['multiblocks/mass_fabricator_genesis.md'] = '''
## Running the Mass Fabricator Genesis

1. It makes **UU-Matter out of energy**.
2. Parallels come only from **Parallel Hatches**: use as many as you like, they add up. Perfect overclocks.
'''

DEEP['multiblocks/matter_fabricator.md'] = '''
## Running the Matter Fabricator

1. Any **ingot or gem** in (a block counts as 9): **circuit 1** gives 640 Matter Balls, **circuit 2** gives 2,000 mB of
   UU Matter Amplifier.
2. 8 parallels (a Parallel Hatch raises it), 167% speed, 80% EU.
'''

DEEP['multiblocks/plasma_forge_prototype_mk2.md'] = '''
## Running the Plasma Forge Prototype MK-II

1. It runs the **Dimensionally Transcendent Plasma Forge's** recipes, with 16 parallels (Parallel Hatches add more);
   coil heat and overclocks work like the Electric Blast Furnace.
2. **Run it non-stop:** after 24 h of continuous work it uses **75% less catalyst fuel**; stopped, the discount falls
   back to 0 within an hour.
3. The structure is huge (11,520 coils): let the Multiblock Configurator build it from an ME network.
'''

DEEP['multiblocks/divine_isa_forge.md'] = '''
## Running the Divine Isa Forge

1. It runs both **IsaMill** recipe lists and the **Space Assembler**; switch in the controller GUI.
2. Time = recipe time x 1 / (voltage tier^((voltage tier / 2) + 1))^(1/3): the higher the voltage, the absurdly faster.
   Multi-amp and laser hatches work.
3. IsaMill recipes need their **grinding balls** as in the IsaMill.
'''

DEEP['multiblocks/maxwell_maker.md'] = '''
## Running the Maxwell Maker

1. 8 EU/t for **16,000,000 seconds** (about 185 days). It cannot be overclocked or paralleled.
2. Progress is kept when you log off, but **the chunk must be loaded** for it to count (use a chunk loader).
3. The patient way to Maxwell; the impatient way is the [Miracle Top](miracle_top.md).
'''
