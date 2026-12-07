from pages_core import page

# id, title, tier, origin, category, description
M = [
 ('hero_fabricator', 'Hero Fabricator', 'MV', 'Apex Ascension', 'Assembly',
  'The Hero Tower: builds Iron Man marks (with War Machine and Iron Heart) and Powerborne hero suits from GregTech parts. Five tower tiers, each a taller tower of better casings: Steel Booth (MV), Workshop (EV), Armory (LuV), Hall of Heroes (UV) and Ascension Forge (UEV). The highest tier that is fully built is the one that counts, and a suit needs a tower of at least its tier. Parallels double each tier (1, 2, 4, 8, 16), and every tier above a suit\'s own makes it 25% faster. Hatches go on the plinth\'s main casing. The Multiblock Configurator builds and upgrades the tower a tier at a time.'),
 ('mystical_cultivation_array', 'Mystical Cultivation Array', 'LV', 'Apex', 'Farming',
  'A crop farm for Mystical Agriculture and the GregTech crops. Seeds go in its Seed Hatches (up to 2) and are never used up; each seed is one crop. Its output bus spot also takes an ME Output Bus.'),
 ('extreme_entity_crusher', 'Extreme Entity Crusher', 'MV', 'KubaTech (GTNH)', 'Farming',
  'A mob farm. Put a spawn egg or a Hostile Neural Networks data model in an input bus (not used up) and a sword (for looting) if you like: every cycle rolls the mob\'s loot many times in parallel. Power scales with the mob\'s health; bosses are refused. A data model\'s tier adds bonus loot rolls. Hostile mobs can roll as infernal (sigils raise the odds).'),
 ('industrial_rock_breaker', 'Industrial Rock Breaker', 'MV', 'GT++ (GTNH)', 'Processing',
  'Makes stone blocks from lava and water. A programmed circuit picks the block: 1 cobblestone, 2 stone, 3 obsidian (uses redstone), 4 basalt.'),
 ('library_of_ruina', 'Library of Ruina', 'IV', 'GT-Not-Leisure', 'Farming',
  'Makes Twilight Forest boss loot in bulk. Built with the Twilight bosses\' trophies, so you explore the Twilight Forest at HV and harvest it at IV.'),
 ('bloody_hell', 'Bloody Hell', 'IV', 'Twist Space Technology', 'Magic',
  'Every Blood Altar, Alchemy Table and Alchemy Array recipe in bulk, soaked from a pool of Life Essence inside the structure (tiers 3-6). Pipe Life Essence into an input hatch: the pool fills itself from it, 1,000 mB per block, up to 64 blocks a second, and the machine shows how much is still missing. Recipes start once the pool is full. Circuit 1 = altar, 2 = alchemy table (needs a Blood Orb in a bus), 11 = binding rituals. Tiers 1-6 give tier-cubed parallels and a higher effective altar tier; blood runes speed it up.'),
 ('alfheim_teleportation_array', 'Alfheim Teleportation Array', 'IV', 'GT-Not-Leisure', 'Magic',
  'Every Botania altar craft (mana pool, runic altar, pure daisy, petal apothecary, terrestrial agglomeration, elven trade, Mythic Botany) as a GregTech recipe. After the Gaia Guardian, recipes with Gaia Spirit are made only here. Runes and catalysts are kept.'),
 ('component_assembly_line', 'Component Assembly Line', 'IV', 'GoodGenerator (GTNH)', 'Assembly',
  'Assembles basic components (motors, pumps, pistons, conveyors, robot arms, emitters, sensors, field generators) in large batches. Its Component Assembly Line Casing tier limits which tiers it can make.'),
 ('large_naquadah_reactor', 'Large Naquadah Reactor', 'IV', 'GoodGenerator (GTNH)', 'Power',
  'Generates power from liquid nuclear fuel or liquid naquadah fuel. It needs liquid air every second or it voids the fuel; boosting fluids raise its output.'),
 ('extreme_craft_center', 'Extreme Craft Center', 'IV', 'Twist Space Technology', 'Automation',
  'An ME crafting provider: crafting patterns run inside it with pattern magnification, so it acts like a huge set of molecular assemblers on your AE2 network.'),
 ('nether_interface', 'Nether Interface', 'IV', 'Twist Space Technology', 'Processing',
  'Pulls Nether materials (netherrack, lava, quartz, glowstone...) from the Nether with power.'),
 ('silicon_rock_synthesizer', 'Silicon Rock Synthesizer', 'IV', 'Twist Space Technology', 'Processing',
  'Makes silicon-based rock and silicon dust from basic inputs in bulk.'),
 ('circuit_assembly_line', 'Circuit Assembly Line', 'LuV', 'GT++ / GTNH', 'Assembly',
  'Circuits in bulk. Imprinted by the first circuit it makes (imprints are permanent), it then makes that circuit from its parts much cheaper.'),
 ('draconic_fusion_crafting', 'Draconic Fusion Crafting', 'LuV', 'GT-Not-Leisure', 'Magic',
  'Draconic Evolution\'s fusion crafting as a multiblock: no injectors to set up, parallels from its casings.'),
 ('lightning_spire', 'Lightning Spire', 'LuV', 'Apex', 'Power',
  'Holds up to 512 Spire Lightning Rods (feed them through an input bus). Every 12.8 s each rod adds 28,000,000 EU to its buffer, which drains through dynamo hatches.'),
 ('laser_meteor_miner', 'Laser Meteor Miner', 'LuV', 'Twist Space Technology', 'Processing',
  'Mines a meteor (or anything) far above it with a laser. Tier 1 mines one block, tier 2 a row, tier 3 a layer. A Botania Terra Shatterer in the input bus gives fortune.'),
 ('ore_processing_factory', 'General Ore Processing Factory', 'LuV', 'Twist Space Technology', 'Processing',
  'Ore processing in one step: raw ore in, dusts and byproducts out, with big parallels.'),
 ('matter_fabricator', 'Matter Fabricator', 'ZPM', 'GT-Not-Leisure', 'Processing',
  'Makes UU-matter and scrap-based matter in bulk.'),
 ('exothermic_hearth', 'Exothermic Hearth', 'ZPM', 'GT5-Unofficial', 'Processing',
  'A huge blast furnace that heats itself.'),
 ('mega_distillation_tower', 'Mega Distillation Tower', 'ZPM', 'GTNH', 'Processing',
  'Distillation with up to 256 parallels. One fluid output hatch per layer, 2 to 13 layers (it grows in stages).'),
 ('eden_garden', 'Eden Garden', 'ZPM', 'GT-Not-Leisure', 'Farming',
  'A greenhouse that runs greenhouse recipes 100x faster.'),
 ('spinmatron', 'Spinmatron-2737', 'UV', 'GT5-Unofficial', 'Processing',
  'An industrial centrifuge with huge parallels.'),
 ('electric_implosion_compressor', 'Electric Implosion Compressor', 'UV', 'GTNH', 'Processing',
  'Runs every implosion compressor recipe without explosives. The 27 containment blocks set the parallels.'),
 ('nanochip_assembly_complex', 'Nanochip Assembly Complex', 'UV', 'GTNH', 'Assembly',
  'Every circuit recipe from the circuit assembler and the assembly line (circuits only), in bulk.'),
 ('integrated_assembly_matrix', 'Integrated Assembly Matrix', 'UV', 'Twist Space Technology', 'Assembly',
  'A huge assembler and assembly line in one.'),
 ('naquadah_fuel_refinery', 'Naquadah Fuel Refinery', 'UV', 'GoodGenerator (GTNH)', 'Power',
  'Produces naquadah fuels; 64 parallels per Field Restriction Coil tier.'),
 ('space_elevator', 'Space Elevator', 'UHV', 'GTNH', 'Space',
  'Elevates to space. Up to 12 modules: mining drones, pumps and the Space Assembler (which makes UIV+ components and GTNA\'s capstones).'),
 ('quantum_force_transformer', 'Quantum Force Transformer', 'UHV', 'GT++ (GTNH)', 'Processing',
  'Whole processing lines in one step. Every recipe needs a catalyst in an input bus (not consumed).'),
 ('black_hole_compressor', 'Pseudostable Black Hole Containment Field', 'UHV', 'GTNH', 'Processing',
  'A compressor and neutronium compressor powered by a black hole. Insert a Black Hole Seed to open it at 100 stability; stability drops over time; a Black Hole Collapser closes it.'),
 ('miracle_top', 'Miracle Top', 'UHV', 'Twist Space Technology', 'Assembly',
  'A circuit assembler built from a ring section and a conveying section, 2-16 rings (grows in stages). Its Quantum Inversion recipes turn Critical Photons into Antimatter and make Core Elements (see [The Dyson Sphere](../lines/dyson-sphere.md)).'),
 ('super_water_purifier', 'Super Water Purifier', 'UHV', 'Twist Space Technology', 'Processing',
  'Every grade of purified water in one machine, no units. A programmed circuit picks the grade (1-8).'),
 ('singularity_data_hub', 'Singularity Data Hub', 'UHV', 'GT-Not-Leisure', 'Automation',
  'Bulk item storage on your AE2 network. Its vault survives being broken (saved with the controller). Runs on wireless power if it has no energy hatch.'),
 ('crystalline_infinitier', 'Crystalline Infinitier', 'UHV', 'Twist Space Technology', 'Processing',
  'Grows crystals and gems in bulk.'),
 ('fuel_refining_complex', 'Fuel Refining Complex', 'UHV', 'GoodGenerator (GTNH)', 'Power',
  'Refines light and heavy naquadah fuel and atomic separation catalyst straight into naquadah fuel MkI-MkVI.'),
 ('antimatter_forge', 'SASS (Antimatter Forge)', 'UEV', 'GTNH', 'Power',
  'The Semi-Stable Antimatter Stabilization Sequencer converts protomatter into antimatter.'),
 ('antimatter_generator', 'SLAM (Antimatter Generator)', 'UEV', 'GTNH', 'Power',
  'The Shielded Lagrangian Annihilation Matrix generates energy by reacting semi-stable antimatter with matter.'),
 ('plasma_forge_prototype_mk2', 'DTPF Prototype MK-II', 'UEV', 'Twist Space Technology', 'Processing',
  'The Dimensionally Transcendent Plasma Forge prototype, huge (65x43x65): runs its recipes, parallel hatches add up to 16 parallels.'),
 ('micro_spacetime_fabricatorio', 'Micro SpaceTime Fabricatorio', 'UIV', 'Twist Space Technology', 'Processing',
  'Quantum anomalies and nuclear stars in bulk.'),
 ('strange_matter_aggregator', 'Strange Matter Aggregator', 'UIV', 'Twist Space Technology', 'Power',
  'Breeds antimatter. 3-8 rings of GTNA field generators set its tier; feed hydrogen plasma, Nuclear Star constrainers and Stellar Alloy frames. With Antimatter items (from Critical Photons) in its buses it runs Twist Space Technology\'s own recipe instead and makes Antimatter Fuel Rods (see [The Dyson Sphere](../lines/dyson-sphere.md)).'),
 ('mass_fabricator_genesis', 'Mass Fabricator Genesis', 'UIV', 'Twist Space Technology', 'Processing',
  'UU-matter and fabrication with perfect overclocks; parallel hatches add up.'),
 ('divine_isa_forge', 'Divine Isa Forge', 'UXV', '123Technology', 'Processing',
  'Two IsaMills and a Space Assembler in one: ore milling at the end of the game.'),
 ('real_annihilation_generator', 'Real Annihilation Generator', 'UXV', 'GT-Not-Leisure', 'Power',
  'GT-Not-Leisure\'s wireless version of the [Artificial Star](../lines/dyson-sphere.md): same shape family, different machine. The Artificial Star burns one fuel rod at a time and outputs through dynamo hatches; this one burns everything in its hatches every 5 seconds and sends it all to the wireless network. Fuels: Antimatter, Antimatter Fuel Rods and Strange Annihilation Fuel Rods (the same EU each as in the Artificial Star) in input buses, and liquid antimatter in input hatches (1e12 EU per mB). Output x(1 + field generator tiers / 9), and up to x2 more while it never runs dry. Burnt rods can come back as Stellar Construction Frame Material: time x spacetime x stabilisation tier / 1000 chance.'),
 ('source_chamber', 'Source Chamber', 'ZPM', 'GTNH (gtnhlanth)', 'Beamline',
  'Turns a material into a particle beam, one packet a second. More voltage gives a harder beam, not a faster one. See [Particle Beams](../lines/beamline.md).'),
 ('linac', 'Linear Accelerator', 'ZPM', 'GTNH (gtnhlanth)', 'Beamline',
  'Raises the energy of a beam of charged particles. 19 to 83 blocks long; longer and better powered means more energy, longer and warmer means less focus. Needs coolant below 200 K.'),
 ('synchrotron', 'Synchrotron', 'ZPM', 'GTNH (gtnhlanth)', 'Beamline',
  'Bends a charged beam round a ring and sends on the light it gives off: the output is always photons, for the Target Chamber. Four energy hatches of one kind; antenna casings set its tier.'),
 ('target_chamber', 'Target Chamber', 'ZPM', 'GTNH (gtnhlanth)', 'Beamline',
  'Shines a beam through a mask onto wafers or chips: one mask engraves a whole stack. The beam must be the right particle, inside an energy window, with enough focus.'),
 ('beam_mirror', 'Beam Mirror', 'UEV', 'GTNH', 'Beamline',
  'Passes a beam on unchanged in a new direction, with no power. The small shape turns it upward, the tall shape sends it back four blocks higher. Use the shape button to see both.'),
 ('beam_splitter', 'Beam Splitter', 'UHV', 'GTNH', 'Beamline',
  'Shares one beam between its four Filtered Beam Output Hatches; each hatch that passes the particle gets an equal part of the amount. No power.'),
 ('beam_stabilizer', 'Beam Stabilizer', 'UEV', 'GTNH', 'Beamline',
  'Stores the particles of one beam (up to 100,000) and lets them out at a steady amount you set in the controller. No power.'),
 ('beam_crafter', 'Beam Crafter', 'UHV', 'GTNH', 'Beamline',
  'Collects particles from two beams into buffers and spends them on recipes: the collider\'s module casings, quark catalysts, containment units. Up to 1,024 at once.'),
 ('large_hadron_collider', 'Large Hadron Collider', 'UIV', 'GTNH', 'Beamline',
  'A 109 x 13 x 122 ring that accelerates a beam cycle by cycle, then collides it with itself. Each of its four optional modules gives the particles of one fundamental force.'),
 ('bottled_chaos_prototype', 'Recipe Chain Validation Prototype', 'UV', 'Twist Space Technology', 'Automation',
  'The small [Bottled Chaos](bottled_chaos.md): recipes up to UV, no core blocks, 3 Credential Hatches (4 / 5 with a ZPM / UV Parallel Hatch), energy hatches up to 64A and no lasers. Its capacity segment is empty (1) or holds 48 Capacity Blocks I (4) or II (16). Modules, packaging and credentials work exactly as on the full machine.'),
 ('bottled_chaos', 'Bottled Chaos', 'UHV', 'Twist Space Technology', 'Automation',
  'Runs whole production chains in one machine: a route\'s raw input goes in, its product comes out, and every intermediate stays inside. Machines come from Structure Modules (a real multiblock packed into an item), routes from Credentials in Credential Hatches.'),
 ('purification_plant', 'Water Purification Plant', 'UV', 'GT5-Unofficial', 'Processing',
  'Main controller for the eight purification units (clarifier, ozonation, flocculation, pH adjustment, plasma heater, UV treatment, degasser, baryonic perfection). Every unit within 32 blocks links to it; each makes the next grade of purified water.'),
 ('neutronium_wire_cutter', 'Neutronium Wire Cutter', 'UHV', 'GT-Not-Leisure', 'Processing',
  'Endgame mass production for the cutter: 8 parallels at 500% speed and 60% EU; a Parallel Hatch multiplies its parallels by 16. Every glass tier: 5% less time and EU. Part of the [endgame production line](../lines/endgame-line.md).'),
 ('kerr_newman_homogenizer', 'Kerr-Newman Homogenizer', 'UIV', 'GT-Not-Leisure', 'Processing',
  'Endgame mass production for the mixer: 8 parallels at 500% speed and 60% EU; a Parallel Hatch multiplies its parallels by 16. Part of the [endgame production line](../lines/endgame-line.md).'),
 ('eye_of_harmony_injector', 'Eye of Harmony Injector', 'UXV', 'GT-Not-Leisure', 'Automation',
  'Fills linked Eyes of Harmony with hydrogen and helium from its input hatches, up to what each Eye\'s planet needs, every second. To link: sneak-right-click the injector with a Data Stick, then right-click an Eye of Harmony controller with it (any number of Eyes). Sneak-right-click the injector with a screwdriver to clear all links.'),
 ('dyson_sphere_launch_site', 'Dyson Sphere Module Launch Site', 'UIV', 'Twist Space Technology', 'Power',
  'Launches Solar Sails and Small Launch Vehicles into your own Dyson Sphere. See [The Dyson Sphere](../lines/dyson-sphere.md).'),
 ('dyson_sphere_ray_receiving_station', 'Dyson Sphere Ray Receiving Station', 'UIV', 'Twist Space Technology', 'Power',
  'Turns your Dyson Sphere\'s power points into EU, or into Critical Photons. See [The Dyson Sphere](../lines/dyson-sphere.md).'),
 ('bec_entanglement_apparatus', 'Bose-Einstein Condensate Entanglement Apparatus', 'UXV', 'GT5-Unofficial (TecTech)', 'Processing',
  'Turns molten metals into Entangled condensates, 1 L for 1 L, and sends them into its condensate network. See [Bose-Einstein Condensates](../lines/bec.md).'),
 ('bec_containment_field', 'Bose-Einstein Condensate Containment Field', 'UXV', 'GT5-Unofficial (TecTech)', 'Processing',
  'Stores condensate for its network. See [Bose-Einstein Condensates](../lines/bec.md).'),
 ('bec_observation_array', 'Bose-Einstein Condensate Observation Array', 'UXV', 'GT5-Unofficial (TecTech)', 'Processing',
  'Holds the nanites and powers Teleportation Nodes over line of sight. See [Bose-Einstein Condensates](../lines/bec.md).'),
 ('bec_teleportation_node', 'Bose-Einstein Condensate Teleportation Node', 'UXV', 'GT5-Unofficial (TecTech)', 'Processing',
  'Assembles with condensates and nanites: casings and parts in bulk. See [Bose-Einstein Condensates](../lines/bec.md).'),
 ('bec_maxwell_gate', 'Maxwell Gate', 'UXV', 'GT5-Unofficial (TecTech)', 'Processing',
  'A one-way router between two condensate networks. See [Bose-Einstein Condensates](../lines/bec.md).'),
 ('mega_wiremill', 'Mega Wiremill', 'UEV', 'GT-Not-Leisure', 'Processing',
  'Endgame mass production for the wiremill: 8 parallels at 500% speed and 60% EU, and a Parallel Hatch multiplies its parallels by 16 and cuts time 25% and EU 2 points per hatch tier. Every heating coil tier: 15% less time. Part of the [endgame production line](../lines/endgame-line.md).'),
 ('engraving_laser_plant', 'Engraving Laser Plant', 'UEV', 'GT-Not-Leisure', 'Processing',
  'Endgame mass production for the laser engraver: 8 parallels at 500% speed and 60% EU, and a Parallel Hatch multiplies its parallels by 16 and cuts time 25% and EU 2 points per hatch tier. Every glass tier and every Component Assembly Line Casing tier: 5% less time and EU. Part of the [endgame production line](../lines/endgame-line.md).'),
 ('integrated_assembly_facility', 'Integrated Assembly Facility', 'UIV', 'GT-Not-Leisure', 'Processing',
  'Endgame mass production for the assembler and Component Assembly Line: 8 parallels at 500% speed and 60% EU, and a Parallel Hatch multiplies its parallels by 16 and cuts time 25% and EU 2 points per hatch tier. Every glass tier and every Component Assembly Line Casing tier: 5% less time and EU. Component Assembly Line recipes get 1/16 of the parallels. Part of the [endgame production line](../lines/endgame-line.md).'),
 ('aetron_pressor', 'Aetron Pressor', 'UEV', 'GT-Not-Leisure', 'Processing',
  'Endgame mass production for the extruder: 8 parallels at 500% speed and 60% EU, and a Parallel Hatch multiplies its parallels by 16 and cuts time 25% and EU 2 points per hatch tier. Part of the [endgame production line](../lines/endgame-line.md).'),
 ('heavy_rolling', 'Heavy Rolling', 'UEV', 'GT-Not-Leisure', 'Processing',
  'Endgame mass production for the bender: 8 parallels at 500% speed and 60% EU, and a Parallel Hatch multiplies its parallels by 16 and cuts time 25% and EU 2 points per hatch tier. Every heating coil tier: 15% less time. Part of the [endgame production line](../lines/endgame-line.md).'),
 ('superconducting_magnetic_presser', 'Superconducting Magnetic Presser', 'UEV', 'GT-Not-Leisure', 'Processing',
  'Endgame mass production for the forming press: 8 parallels at 500% speed and 60% EU, and a Parallel Hatch multiplies its parallels by 16 and cuts time 25% and EU 2 points per hatch tier. Every glass tier: 5% less time and EU. Part of the [endgame production line](../lines/endgame-line.md).'),
 ('field_forge_press', 'Field Forge Press', 'UEV', 'GT-Not-Leisure', 'Processing',
  'Endgame mass production for the forge hammer: 8 parallels at 500% speed and 60% EU, and a Parallel Hatch multiplies its parallels by 16 and cuts time 25% and EU 2 points per hatch tier. Part of the [endgame production line](../lines/endgame-line.md).'),
 ('high_energy_laser_lathe', 'High Energy Laser Lathe', 'UEV', 'GT-Not-Leisure', 'Processing',
  'Endgame mass production for the lathe: 8 parallels at 500% speed and 60% EU, and a Parallel Hatch multiplies its parallels by 16 and cuts time 25% and EU 2 points per hatch tier. Every glass tier: 5% less time and EU. Part of the [endgame production line](../lines/endgame-line.md).'),
 ('gemini_containment_system', 'Gemini Containment System', 'UEV', 'GT-Not-Leisure', 'Processing',
  'Endgame mass production for the packer: 8 parallels at 500% speed and 60% EU, and a Parallel Hatch multiplies its parallels by 16 and cuts time 25% and EU 2 points per hatch tier. Every heating coil tier: 15% less time. Part of the [endgame production line](../lines/endgame-line.md).'),
 ('mega_canner', 'Mega Canner', 'UEV', 'GT-Not-Leisure', 'Processing',
  'Endgame mass production for the canner: 8 parallels at 500% speed and 60% EU, and a Parallel Hatch multiplies its parallels by 16 and cuts time 25% and EU 2 points per hatch tier. Part of the [endgame production line](../lines/endgame-line.md).'),
 ('phase_change_cube', 'Phase Change Cube', 'UIV', 'GT-Not-Leisure', 'Processing',
  'Endgame mass production for the extractor and fluid solidifier: 8 parallels at 500% speed and 60% EU, and a Parallel Hatch multiplies its parallels by 16 and cuts time 25% and EU 2 points per hatch tier. Every heating coil tier: 20% less time and EU. Part of the [endgame production line](../lines/endgame-line.md).'),
 ('extreme_electric_furnace', 'Extreme Electric Furnace', 'UEV', 'GT-Not-Leisure', 'Processing',
  'Endgame mass production for the alloy smelter: 8 parallels at 500% speed and 60% EU, and a Parallel Hatch multiplies its parallels by 16 and cuts time 25% and EU 2 points per hatch tier. Every heating coil tier: 15% less time. Part of the [endgame production line](../lines/endgame-line.md).'),
 ('magnetic_energy_reaction_furnace', 'Magnetic Energy Reaction Furnace', 'UEV', 'GT-Not-Leisure', 'Processing',
  'Endgame mass production for the arc furnace: 8 parallels at 500% speed and 60% EU, and a Parallel Hatch multiplies its parallels by 16 and cuts time 25% and EU 2 points per hatch tier. Every heating coil tier: 20% less time and EU. Part of the [endgame production line](../lines/endgame-line.md).'),
 ('giant_electrochemical_workstation', 'Giant Electrochemical Workstation', 'UEV', 'GT-Not-Leisure', 'Processing',
  'Endgame mass production for the electrolyzer: 8 parallels at 500% speed and 60% EU, and a Parallel Hatch multiplies its parallels by 16 and cuts time 25% and EU 2 points per hatch tier. Every heating coil tier: 15% less time. Part of the [endgame production line](../lines/endgame-line.md).'),
 ('superconducting_electromagnetism', 'Superconducting Electromagnetism', 'UEV', 'GT-Not-Leisure', 'Processing',
  'Endgame mass production for the electromagnetic separator and polarizer: 8 parallels at 500% speed and 60% EU, and a Parallel Hatch multiplies its parallels by 16 and cuts time 25% and EU 2 points per hatch tier. Every glass tier: 5% less time and EU. Part of the [endgame production line](../lines/endgame-line.md).'),
 ('smart_sifting_hub', 'Smart Sifting Hub', 'UEV', 'GT-Not-Leisure', 'Processing',
  'Endgame mass production for the sifter: 8 parallels at 500% speed and 60% EU, and a Parallel Hatch multiplies its parallels by 16 and cuts time 25% and EU 2 points per hatch tier. Part of the [endgame production line](../lines/endgame-line.md).'),
 ('mega_bath_tank', 'Mega Bath Tank', 'UEV', 'GT-Not-Leisure', 'Processing',
  'Endgame mass production for the chemical bath and ore washer: 8 parallels at 500% speed and 60% EU, and a Parallel Hatch multiplies its parallels by 16 and cuts time 25% and EU 2 points per hatch tier. Part of the [endgame production line](../lines/endgame-line.md).'),
 ('mega_brewer', 'Mega Brewer', 'UEV', 'GT-Not-Leisure', 'Processing',
  'Endgame mass production for the brewery and fermenter: 8 parallels at 500% speed and 60% EU, and a Parallel Hatch multiplies its parallels by 16 and cuts time 25% and EU 2 points per hatch tier. Every heating coil tier: 15% less time. Part of the [endgame production line](../lines/endgame-line.md).'),
 ('molten_core', 'Molten Core', 'UEV', 'GT-Not-Leisure', 'Processing',
  'Endgame mass production for the fluid heater: 8 parallels at 500% speed and 60% EU, and a Parallel Hatch multiplies its parallels by 16 and cuts time 25% and EU 2 points per hatch tier. Every heating coil tier: 15% less time. Part of the [endgame production line](../lines/endgame-line.md).'),
 ('compound_distillation_fractionator', 'Compound Distillation Fractionator', 'UEV', 'GT-Not-Leisure', 'Processing',
  'Endgame mass production for the distillation tower and distillery: 8 parallels at 500% speed and 60% EU, and a Parallel Hatch multiplies its parallels by 16 and cuts time 25% and EU 2 points per hatch tier. Give it an output hatch for every fluid a recipe makes. Part of the [endgame production line](../lines/endgame-line.md).'),
 ('nano_phagocytosis_plant', 'Nano Phagocytosis Plant', 'UEV', 'GT-Not-Leisure', 'Processing',
  'Endgame mass production for the macerator and IsaMill: 8 parallels at 500% speed and 60% EU, and a Parallel Hatch multiplies its parallels by 16 and cuts time 25% and EU 2 points per hatch tier. Every voltage tier of its energy hatches: 25% less time and EU. Part of the [endgame production line](../lines/endgame-line.md).'),
 ('vortex_matter_centrifuge', 'Vortex Matter Centrifuge', 'UEV', 'GT-Not-Leisure', 'Processing',
  'Endgame mass production for the centrifuge and the thermal centrifuge (two modes): 8 parallels at 500% speed and 60% EU, and a Parallel Hatch multiplies its parallels by 16 and cuts time 25% and EU 2 points per hatch tier. Part of the [endgame production line](../lines/endgame-line.md).'),
 ('chemical_complex', 'Chemical Complex', 'UEV', 'GT-Not-Leisure', 'Processing',
  'Endgame mass production for the large chemical reactor: 8 parallels at 500% speed and 60% EU, and a Parallel Hatch multiplies its parallels by 16 and cuts time 25% and EU 2 points per hatch tier. Every heating coil tier: 15% less time. Part of the [endgame production line](../lines/endgame-line.md).'),
 ('cracker_hub', 'Cracker Hub', 'UEV', 'GT-Not-Leisure', 'Processing',
  'Endgame mass production for the cracker: 8 parallels at 500% speed and 60% EU, and a Parallel Hatch multiplies its parallels by 16 and cuts time 25% and EU 2 points per hatch tier. Every glass tier: 5% less time and EU. Part of the [endgame production line](../lines/endgame-line.md).'),
 ('compound_extreme_cooling_unit', 'Compound Extreme Cooling Unit', 'UEV', 'GT-Not-Leisure', 'Processing',
  'Endgame mass production for the vacuum freezer: 8 parallels at 500% speed and 60% EU, and a Parallel Hatch multiplies its parallels by 16 and cuts time 25% and EU 2 points per hatch tier. Every glass tier: 5% less time and EU. Part of the [endgame production line](../lines/endgame-line.md).'),
 ('crystal_builder', 'Crystal Builder', 'UIV', 'GT-Not-Leisure', 'Processing',
  'Endgame mass production for the autoclave: 8 parallels at 500% speed and 60% EU, and a Parallel Hatch multiplies its parallels by 16 and cuts time 25% and EU 2 points per hatch tier. Every heating coil tier: 15% less time. Part of the [endgame production line](../lines/endgame-line.md).'),
 ('horizontal_compressor', 'Horizontal Compressor', 'UIV', 'GT-Not-Leisure', 'Processing',
  'Endgame mass production for the compressor: 8 parallels at 500% speed and 60% EU, and a Parallel Hatch multiplies its parallels by 16 and cuts time 25% and EU 2 points per hatch tier. Part of the [endgame production line](../lines/endgame-line.md).'),
]


# pages that need more than a line: how to actually run the machine
EXTRA = {'large_hadron_collider': """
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
"""}

EXTRA['bottled_chaos'] = EXTRA['bottled_chaos_prototype'] = """
## How it works

1. **Machines: Structure Modules.** Craft a blank Structure Module. Open the controller, go to the **Packaging** tab, put
   the module in the first slot and the machine's controller plus every block of its structure in the other slots (JEI
   shows the exact list under *Bottled Chaos Packaging*; press U on a module or a controller). Press **Pack**. N
   controllers with N times the blocks pack N machines into one module, which runs faster. A Parallel Hatch packed with
   it (one per machine) gives its parallels; programmed circuits are handed back. **Unpack** gives everything back.
2. **Install modules** in the **Structure Modules** tab. You have 6 slots, and 6 more for every level of Parallel Hatch
   in the controller's own structure (IV = level 1).
3. **Routes: Credentials.** Craft a Credential Frame (capacity 1, 4, 16, 64, 256 or 1024). In the **Credentials** tab put
   the frame in the first slot, click the routes you want, put the payment in the slots on the right and press
   **Write**. Each new route costs 64 of its raw input (when that is an item) and circuits of its rated tier. **Read**
   loads the routes already on a frame. Every route has a capacity cost; the frame must hold their sum.
4. **Groups: Credential Hatches.** Each hatch is one processing group: put the written credential in it (its GUI, or
   right-click). The inputs under a hatch belong to that group only; the central inputs are shared. Its GUI pauses the
   group and shows what it is doing.
5. **Capacity.** The controller's capacity regions hold Capacity Blocks; groups spend capacity in hatch order. Groups
   with identical credentials share one job.

A group takes a route's raw input, plans the whole chain with the modules you installed (each step needs a module
whose machine runs that recipe type and tier) and runs it as one job. Every route and its steps are in JEI under
*Bottled Chaos Routes*, resolved from this pack's own recipes.

## Routes in Apex

All of the original's routes except three: titanium, tungsten, indium, the platinum group and its four residues,
monazite, bastnasite, cerium, samarium, the IsaMill flotation lines (eleven minerals, GTCA's and GT: New Age's
machines), naquadah (three grades) and the naquadah fuel precursors and fuels III to VI, crude oil refining, cracking,
diesel, gasoline and ethanol gasoline, wood distillation, purified water grades 1 to 8, fusion, the crystal cycle,
growth medium, stem cells, seaweed broth, Tau Ceti E seaweed extract, bio catalyst medium and bio cells, the radox
line, Kevlar, netherite, prismatic acid, Ce:LuAG, the lanthanide nano resins, the tesseract, eternity and the phonon
medium. Not here: honeycomb (this pack has no bee combs), magmatter and quark-gluon plasma (the godforge makes them in
its own code).

Kevlar, radox, netherite, prismatic acid, the bio media, Ce:LuAG and the nano resins are GT New Horizons chains that
Apex did not have; GTAA ports them for these routes, with their own items and fluids and recipes in the usual
machines (JEI shows each).
"""

page('multiblocks/multiblocks-index.md', 'Apex Multiblocks', '''
# Apex Multiblocks

Every multiblock Apex Ascension adds, ported from GT New Horizons and its addons (credits in each page).
To see one in 3D, press **U** on its controller in JEI (see [Seeing multiblocks](../getting-started/multiblock-preview.md)).

| Multiblock | Tier | Kind |
|---|---|---|
''' + '\n'.join(f'| [{t}]({i}.md) | {tier} | {cat} |' for i, t, tier, o, cat, d in M) + '''

Also in Apex: the Compact Fusion Computers MK-I to MK-V (GoodGenerator), the Quantum Force Transformer catalysts,
and GTNH multis from GT++, GoodGenerator, KubaTech, GT-Not-Leisure, Twist Space Technology and 123Technology.
''', pos=70, icon='gtapexadditions:extreme_entity_crusher')

for i, (mid, title, tier, origin, cat, desc) in enumerate(M):
    page(f'multiblocks/{mid}.md', title, f'''
# {title}

<Multiblock id="gtapexadditions:{mid}" />

**Tier:** {tier} · **Kind:** {cat} · **From:** {origin}

{desc}
{EXTRA.get(mid, '')}
## Building it

In the 3D view, left drag rotates, the scroll wheel zooms and right or middle drag pans; right-click a block to see what
that spot accepts. The buttons beside it zoom, reset the view, switch between shapes, show where hatches can go and
list every block you need; the sliders under it pick a tier or show one layer at a time. The
[Multiblock Configurator](../items/structure-upgrader.md) builds it for you.

## Controller recipe

<GTRecipesFor id="gtapexadditions:{mid}" limit="1" fallbackText="See JEI for the controller recipe." />
''', parent='multiblocks/multiblocks-index.md', pos=10 + i, icon=f'gtapexadditions:{mid}', items=[f'gtapexadditions:{mid}'],
         cats=[cat.lower()])
