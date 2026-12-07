from pages_core import page

page('lines/lines-index.md', 'Processing Lines', '''
# Processing Lines

The big chemical and material chains, step by step. JEI has every recipe; these pages tell you the order.

<SubPages />
''', pos=35, icon='gtceu:large_chemical_reactor')

def line(path, title, pos, icon, body):
    page('lines/' + path, title, body, parent='lines/lines-index.md', pos=pos, icon=icon)

line('rubber-and-plastics.md', 'Rubber and Plastics', 10, 'gtceu:lv_chemical_reactor', '''
# Rubber and Plastics

1. **Rubber**: sticky resin from rubber trees -> raw rubber pulp (extractor) -> rubber (with sulfur in a chemical reactor
   for bulk). Insulates LV-HV cables.
2. **Polyethylene** (MV): ethylene (from ethanol + sulfuric acid, or oil) + oxygen in a chemical reactor. Circuit boards
   and cable insulation from MV.
3. **Polytetrafluoroethylene** (HV-EV) and **polybenzimidazole** (IV+) for better boards and parts.
''')

line('oil.md', 'Oil Processing', 20, 'gtceu:distillation_tower', '''
# Oil Processing

1. Find oil with a prospector (fluid mode) and pump it, or make it from oil sands / bedrock fluid drills.
2. **Desulfurize** in a chemical reactor (hydrogen) and **distill** in the <ItemLink id="gtceu:distillation_tower" />.

<Multiblock id="gtceu:distillation_tower" />

3. Light fuel + heavy fuel -> **diesel**; with tetranitromethane -> **cetane-boosted diesel** (best LCE fuel).
4. Naphtha / gases -> ethylene, propene, benzene for plastics. Ad Astra rockets burn GregTech rocket fuel.
''')

line('titanium.md', 'Titanium', 30, 'gtceu:ev_machine_hull', '''
# Titanium (HV -> EV)

1. Rutile / ilmenite / bauxite byproducts -> **rutile dust**.
2. Rutile + carbon + chlorine -> **titanium tetrachloride** (chemical reactor).
3. Titanium tetrachloride + **magnesium** -> titanium sponge / hot titanium in the EBF; magnesium chloride gets
   electrolyzed back to magnesium + chlorine (loop it).
4. Cool hot ingots in the vacuum freezer. Magnesium comes from magnesite / olivine (Twilight Forest) or salt water.
''')

line('tungsten.md', 'Tungsten and Tungstensteel', 40, 'gtceu:iv_machine_hull', '''
# Tungsten and Tungstensteel (EV -> IV)

1. Scheelite / tungstate (End, Mars) -> tungstic acid with hydrochloric acid -> tungsten trioxide -> tungsten (EBF with hydrogen).
2. **Tungstensteel** = tungsten + steel (mixer) -> EBF at 3,000 K (Nichrome coils) -> vacuum freezer.
''')

line('platinum.md', 'Platinum Group', 50, 'gtceu:iv_machine_hull', '''
# Platinum Group (IV)

1. Platinum group sludge from sheldonite / cooperite (End) and from many ores' byproducts (nickel, copper, chalcopyrite...).
2. Sludge + aqua regia -> **platinum** and **palladium** salts -> metal; the residue gives **iridium**, **osmium**,
   **rhodium** and **ruthenium** through further chemistry.
3. Rhodium-plated palladium (LuV parts, LuV glass), iridium (ZPM), osmium (UV).
''')

line('rare-earths.md', 'Rare Earths and Nuclear', 60, 'gtceu:ev_chemical_reactor', '''
# Rare Earths and Nuclear (EV)

* **Rare earths** (bastnasite, monazite, neodymium) come from the Nether and the **Undergarden**: neodymium for magnets,
  lanthanum / cerium / yttrium / europium for superconductors and LuV+ parts.
* **Uranium and thorium** (pitchblende, uraninite: End, Undergarden): enriched uranium, plutonium; uranium-238
  centrifuges from Undergarden utherium.
''')

line('fusion.md', 'Fusion', 70, 'gtceu:luv_fusion_reactor', '''
# Fusion (LuV -> UV)

1. <ItemLink id="gtceu:luv_fusion_reactor" /> (MK-I), <ItemLink id="gtceu:zpm_fusion_reactor" /> (MK-II),
   <ItemLink id="gtceu:uv_fusion_reactor" /> (MK-III); Apex adds MK-IV (UHV) and MK-V (UEV) and the GoodGenerator
   Compact Fusion Computers MK-I to MK-V (parallels).
<Multiblock id="gtceu:luv_fusion_reactor" />

2. Each recipe needs a start-up energy (EU stored in the reactor): more energy hatches = more storage.
3. **Plasmas** (helium, oxygen, nitrogen, nickel, iron...) burn in the <ItemLink id="gtceu:plasma_large_turbine" />.
4. Fusion makes europium, americium, naquadria, duranium, tritanium and other late metals.
''')

line('naquadah.md', 'Naquadah', 80, 'gtceu:naquadah_coil_block', '''
# Naquadah (LuV+)

1. Naquadah ore (End, planets) -> naquadah oxide mixture -> **naquadah**, **enriched naquadah**, **naquadria** through
   acid chemistry.
2. Naquadah alloy and naquadah coils (7,200 K) for ZPM-UV.
3. **Naquadah fuel** (GoodGenerator): the [Naquadah Fuel Refinery](../multiblocks/naquadah_fuel_refinery.md) and
   [Fuel Refining Complex](../multiblocks/fuel_refining_complex.md) make fuel MkI-MkVI for the
   [Large Naquadah Reactor](../multiblocks/large_naquadah_reactor.md).
''')

line('antimatter.md', 'Antimatter', 90, 'gtapexadditions:antimatter_forge', '''
# Antimatter (UEV+)

1. Protomatter -> **semi-stable antimatter** in the [SASS](../multiblocks/antimatter_forge.md) (with an Antimatter Hatch).
2. Burn it with matter in the [SLAM](../multiblocks/antimatter_generator.md) for enormous power, or wireless with the
   [Real Annihilation Generator](../multiblocks/real_annihilation_generator.md), which also burns Antimatter Fuel Rods
   and Strange Annihilation Fuel Rods.
3. The [Strange Matter Aggregator](../multiblocks/strange_matter_aggregator.md) breeds more antimatter at UIV.
''')

line('draconic-evolution.md', 'Draconic Evolution', 100, 'draconicevolution:draconium_ingot', '''
# Draconic Evolution

Draconic Evolution's crafting moves into GregTech assemblers: base items at IV, **Wyvern** at LuV, **Draconic** at ZPM,
**Chaotic** at UV. Draconium is smelted in the Electric Blast Furnace. Its free generator is removed.
[Draconic Fusion Crafting](../multiblocks/draconic_fusion_crafting.md) (LuV) does fusion crafting without injectors.

## Dragon Hearts and Chaos Shards

You only have to kill the Ender Dragon once. Everything after that comes out of the
[Draconic Fusion Crafter](../multiblocks/draconic_fusion_crafting.md):

| Makes | Casing tier | Voltage | From |
|---|---|---|---|
| <ItemLink id="draconicevolution:dragon_heart" /> | 3 (Awakened) | UV | a Cyclic <ItemLink id="cyclic:heart" />, 4 awakened draconium, 4 dragon's breath, 2 end crystals, a nether star |
| <ItemLink id="draconicevolution:chaos_shard" /> | 3 (Awakened) | UV | a Dragon Heart, 16 awakened draconium, neutronium, 2 ZPM field generators, 2 UV circuits, 4 nether stars |
| 2 Chaos Shards | 4 (Chaotic) | UHV | a Chaos Shard, 8 awakened draconium, neutronium, 2 nether stars, a UHV circuit |

The Cyclic Heart Containers are GregTech recipes too: the empty one in an MV assembler (rose gold plates, a fluid cell,
a fermented spider eye and glistering melons), the full one in an HV chemical reactor (the empty one, an enchanted golden
apple, emeralds, diamond dust and biomass). Eating a Heart Container still gives you an extra heart.
''')

line('avaritia.md', 'Avaritia Endgame', 110, 'avaritia:extreme_crafting_table', '''
# Avaritia Endgame

* **Extreme Crafting Table**: Nether Stars (the Wither), diamond blocks and a crafting table.
* **Neutronium Compressor**: a Void Thorn (Void Blossom) and a Blazing Eye (Gauntlet), from Bosses of Mass Destruction,
  netherite blocks and a Botania Terrasteel block. Avaritia's own neutronium is replaced by GregTech's.
* **Infinity**: the ingot is extreme-crafted but is GregTech Infinity; shaping it is UV work.
* **Infinity Catalyst**: every singularity (the Eternal Singularity) plus Botania's top materials.
* The Infinity Stones' crafting is locked.
''')

line('heroes.md', 'Hero Suits', 120, 'gtapexadditions:hero_fabricator', '''
# Hero Suits

Suits come from the [Hero Fabricator](../multiblocks/hero_fabricator.md), the Hero Tower. Each tier of the tower is a
taller build of better casings, and each unlocks the next batch of suits. The basic hero circuits and machines
(Palladium's circuits and capacitors, the arc reactor, the Omnitrix bench) are GregTech assembler recipes.

| Tower tier | Voltage | Suits |
|---|---|---|
| 1 · Steel Booth | MV | Mark 1 armour, the Mark 2-4 undersuits, the prototype flight suit, War Machine Mark 1 |
| 2 · Workshop | EV | Marks 5-17, the advanced flight suit, War Machine Mark 2, Iron Heart Mark 1, Captain America, Spider-Man |
| 3 · Armory | LuV | Marks 18-33, Model 13, the Iron Legion prototype, the Prehensyle suit, Big Shot, War Machine Marks 3-4 |
| 4 · Hall of Heroes | UV | Marks 34-49, Models 37, 72, 75 and Nil, War Machine Marks 5-6, Iron Heart Mark 3, Thor, Superman |
| 5 · Ascension Forge | UEV | the nano suits (Marks 50, 80-86, 1873, Model 50, Model Prime, Extremis, Blooded, Taken), Quantum, Sentry |

Every suit takes the tier's plates, circuits, motors and sensors (emitters from tier 2, field generators from tier 3)
plus its hero's own part: an arc reactor and repulsors for Iron Man (nano circuits and nanoparticles for the nano
suits), Web-Shooters for Spider-Man, Uru for Thor, and stars for Superman and Sentry.
''')


line('beamline.md', 'Particle Beams and the Collider', 200, 'gtapexadditions:large_hadron_collider', '''
# Particle Beams and the Large Hadron Collider

Ported from GT New Horizons. A beam is not an item or a fluid: it is a packet sent once a second from a
<ItemLink id="gtapexadditions:beam_output_hatch" /> straight ahead, through up to 128
<ItemLink id="gtapexadditions:beamline_pipe" />, into a <ItemLink id="gtapexadditions:beam_input_hatch" /> that faces it.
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
<ItemLink id="gtapexadditions:antenna_casing_t1" />; the amount of photons rises with the square root of the power.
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

Masks start from an <ItemLink id="gtapexadditions:photomask_blank1" /> and are engraved with a coloured lens in a clean
room; the higher blanks and the "prepared" masks are steps on the way to the better chips. JEI has every step.

## 5. Shape the line

* [Beam Mirror](../multiblocks/beam_mirror.md): turns a beam up, or back on itself four blocks higher.
* [Beam Splitter](../multiblocks/beam_splitter.md): shares a beam between up to four
  <ItemLink id="gtapexadditions:beam_filtered_output_hatch" />. Open a hatch to choose which particles it passes.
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
''')

line('dyson-sphere.md', 'The Dyson Sphere', 92, 'gtapexadditions:solar_sail', '''
# The Dyson Sphere (UIV and up)

Twist Space Technology's Dyson Sphere Program. Every player has their own Dyson Sphere around each star system's star,
saved with the world, and any number of machines can share it.

## Building the sphere

1. Make **Stellar Construction Frame Material** in the Space Assembler; almost everything below needs it.
2. Make **Solar Sails** (Space Assembler, from UXV) and **Small Launch Vehicles** (Dyson Sphere Frame Components in the
   assembler, inside an Empty Small Launch Vehicle).
3. Launch them from the [Launch Site](../multiblocks/dyson_sphere_launch_site.md):
   * a Solar Sail adds a sail (120 s at UHV),
   * a Small Launch Vehicle adds a node (900 s at UXV); the empty vehicle comes back 99% of the time.
   * Better Space Elevator Motors in its structure launch faster. Space Warpers give 15 minutes of overload each.
   * Without an energy hatch it pays each launch up front from your wireless EU network.
4. The sphere's **power points** = 524,288 x sails x (nodes + 1)^0.8. It holds 2,048 sails plus 256 per node; sails
   above that are slowly lost, so launch nodes too.

## Getting power out

The [Ray Receiving Station](../multiblocks/dyson_sphere_ray_receiving_station.md) takes up to 2,199,023,254,528 power
points (more with Astral Array Fabricators in its GUI) and turns them into EU/t:

* EU/t = power points x planet coefficient x star coefficient. Overworld 1.0, End 1.07, Moon 1.3, Mars 1.01, Venus 1.6,
  Mercury 2.3, Glacio 2.2 (Proxima Centauri x2.3). Dimensions without a planet count as the Overworld.
* A Gravitational Lens in its input bus gives x4 for 10 minutes.
* Mode EU: into Dynamo or Laser Source hatches, or your wireless network without one.
* Mode Critical Photons: one Critical Photon per 2,147,483,647 EU.

## The antimatter chain

1. **Critical Photons -> Antimatter**: two photons make one Antimatter in the
   [Miracle Top](../multiblocks/miracle_top.md)'s Quantum Inversion recipes.
2. **Antimatter Fuel Rods**: Space Assembler (2, 8 or 64 rods), or in bulk in the
   [Strange Matter Aggregator](../multiblocks/strange_matter_aggregator.md) with Antimatter in its buses. Core Elements
   (Quantum Inversion, with a Matter Recombinator from the Miracle Top) make it put out Strange Annihilation Fuel Rods.
3. **Burn them** in GTNA's Artificial Star: Antimatter Fuel Rods, Strange Annihilation Fuel Rods (32x a rod) and plain
   Antimatter. The rods sometimes give back Stellar Construction Frame Material.
4. Or burn them wireless in the [Real Annihilation Generator](../multiblocks/real_annihilation_generator.md), GT-Not-Leisure's
   upgrade of the Artificial Star. Its shape looks almost the same, but it burns everything in its hatches every 5 seconds,
   straight into the wireless network, with a bonus from its field generator tiers.
''')

line('bec.md', 'Bose-Einstein Condensates', 94, 'gtapexadditions:bec_teleportation_node', '''
# Bose-Einstein Condensates (UXV)

GT New Horizons' condensate machines (TecTech). Molten metals become **Entangled** condensates, which flow through a
network of hatches and conduits to the machines that build with them.

## The network

* Every BEC machine has **BEC hatches**. Hatches connect through **BEC Conduits** of the same colour (right-click a
  conduit with a dye to paint it, sneak-right-click with an empty hand to clear it), or by facing each other directly.
* Colours must match exactly; an unpainted conduit only joins unpainted ones.
* The [Maxwell Gate](../multiblocks/bec_maxwell_gate.md) passes condensate one way between two networks, and only the
  kinds its input hatches allow.

## The machines

1. [Entanglement Apparatus](../multiblocks/bec_entanglement_apparatus.md): molten metal in, the same amount of its
   condensate out into the network.
2. [Containment Field](../multiblocks/bec_containment_field.md): stores condensate. Set its field strength in the GUI:
   that is both its capacity (L) and its EU/t. Overfilled, the contents decay; without power, they are voided.
   Condensate Detector hatches give a redstone signal from what it holds.
3. [Observation Array](../multiblocks/bec_observation_array.md): holds nanites in its Nanite Containment Buses (they
   are never used up) and powers Teleportation Nodes it can see through Line of Sight hatches.
4. [Teleportation Node](../multiblocks/bec_teleportation_node.md): runs the Condensate Assembly recipes, which need
   nanites of a tier in the array and condensates from the network. Node Controller hatches pause it by redstone.
''')

line('endgame-line.md', 'Endgame Production Line', 96, 'gtapexadditions:mega_wiremill', '''
# The Endgame Production Line (UEV)

GT-Not-Leisure's mass-production machines: one for almost every GregTech machine, all with the same base numbers.

* **8 parallels, 500% speed, 60% EU.**
* A **Parallel Hatch** multiplies the parallels by 16, and every voltage tier of the hatch takes another 25% off the
  time and 2 points off the EU.
* Many add their own bonus per heating coil, glass or casing tier; their pages say which.
* They take Multi-Amp, Laser and Wireless Energy Hatches.

Each controller follows GT-Not-Leisure's own recipe: an assembly line (UHV to UIV, mostly UEV) with up to 64 of the
matching Large machine, the single-block machines, the casing it is built from, nanites, superconductor wire and
fluids like Mutated Living Solder. The Compound Extreme Cooling Unit comes early (UV); the Integrated Assembly
Facility, Phase Change Cube, Crystal Builder and Horizontal Compressor wait for UIV.

| Machine | Runs |
|---|---|
| [Mega Wiremill](../multiblocks/mega_wiremill.md) | Wiremill |
| [Engraving Laser Plant](../multiblocks/engraving_laser_plant.md) | Laser Engraver |
| [Integrated Assembly Facility](../multiblocks/integrated_assembly_facility.md) | Assembler, Component Assembly Line |
| [Aetron Pressor](../multiblocks/aetron_pressor.md) | Extruder |
| [Heavy Rolling](../multiblocks/heavy_rolling.md) | Bender |
| [Superconducting Magnetic Presser](../multiblocks/superconducting_magnetic_presser.md) | Forming Press |
| [Field Forge Press](../multiblocks/field_forge_press.md) | Forge Hammer |
| [High Energy Laser Lathe](../multiblocks/high_energy_laser_lathe.md) | Lathe |
| [Neutronium Wire Cutter](../multiblocks/neutronium_wire_cutter.md) | Cutter |
| [Gemini Containment System](../multiblocks/gemini_containment_system.md) | Packer |
| [Mega Canner](../multiblocks/mega_canner.md) | Canner |
| [Phase Change Cube](../multiblocks/phase_change_cube.md) | Extractor, Fluid Solidifier |
| [Extreme Electric Furnace](../multiblocks/extreme_electric_furnace.md) | Alloy Smelter |
| [Magnetic Energy Reaction Furnace](../multiblocks/magnetic_energy_reaction_furnace.md) | Arc Furnace |
| [Giant Electrochemical Workstation](../multiblocks/giant_electrochemical_workstation.md) | Electrolyzer |
| [Superconducting Electromagnetism](../multiblocks/superconducting_electromagnetism.md) | Electromagnetic Separator, Polarizer |
| [Smart Sifting Hub](../multiblocks/smart_sifting_hub.md) | Sifter |
| [Mega Bath Tank](../multiblocks/mega_bath_tank.md) | Chemical Bath, Ore Washer |
| [Mega Brewer](../multiblocks/mega_brewer.md) | Brewery, Fermenter |
| [Molten Core](../multiblocks/molten_core.md) | Fluid Heater |
| [Kerr-Newman Homogenizer](../multiblocks/kerr_newman_homogenizer.md) | Mixer |
| [Compound Distillation Fractionator](../multiblocks/compound_distillation_fractionator.md) | Distillation Tower, Distillery |
| [Nano Phagocytosis Plant](../multiblocks/nano_phagocytosis_plant.md) | Macerator, IsaMill |
| [Vortex Matter Centrifuge](../multiblocks/vortex_matter_centrifuge.md) | Centrifuge, Thermal Centrifuge |
| [Chemical Complex](../multiblocks/chemical_complex.md) | Large Chemical Reactor |
| [Cracker Hub](../multiblocks/cracker_hub.md) | Cracker |
| [Compound Extreme Cooling Unit](../multiblocks/compound_extreme_cooling_unit.md) | Vacuum Freezer |
| [Crystal Builder](../multiblocks/crystal_builder.md) | Autoclave |
| [Horizontal Compressor](../multiblocks/horizontal_compressor.md) | Compressor |
''')
