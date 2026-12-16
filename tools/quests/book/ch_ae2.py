"""AE2 and Automation: Applied Energistics by tier, its add-ons, GregTech's ME hatches, and mob automation."""
from fw import Chapter

C = Chapter('ae2', '&bAE2 and Automation', 'ae2:controller', 'side', 22, 'Storage, autocrafting and mob farms', None, None, xp_base=25)
C.derive = False
q = C.q

q('start', '&b&lApplied Energistics', ['ae2:certus_quartz_crystal*8', 'ae2:charger'], [
    'AE2 works as it always does: hold &eG&r over any AE2 item for its own guide. What changes is &owhen&r: its machines are built in the GregTech assembler, at a tier.',
    'Certus quartz is a GregTech Nether vein. Charge it in the Charger.',
], ['lv/assembler'], kind='hub', guide='automation/ae2.md')

# ---------------------------------------------------------------- LV
q('inscriber', 'Forming Press', ['gtceu:lv_forming_press', 'ae2:fluix_crystal*8'], [
    'There is no Inscriber here. GregTech\'s &eForming Press&r does its job, and the Assembler finishes the processors.',
    'Presses come from meteorites. Fluix is charged certus, redstone and nether quartz in water.',
], ['start'])
q('network', '&7A First Network', ['ae2:energy_acceptor', 'ae2:drive', 'ae2:terminal'], [
    '&7LV.&r GregTech cables power the Energy Acceptor directly. Without a controller a network has 8 channels, enough for a drive and a terminal.',
], ['inscriber'], kind='main')
q('cells', '1k Storage', ['ae2:item_storage_cell_1k*4'], [
    'LV gets 1k cells only. One cell holds 63 types of item.',
], ['network'])
q('buses', 'Buses', ['ae2:import_bus', 'ae2:export_bus', 'ae2:storage_bus'], [
    'Import, export and storage buses are LV. A storage bus on a chest or drawer makes it part of the network.',
], ['network'])
q('crafting_terminal', 'Crafting Terminal', ['ae2:crafting_terminal'], [
    'A terminal with a crafting grid that pulls from the network.',
], ['network'], kind='opt')

# ---------------------------------------------------------------- MV
q('controller', '&bController', ['ae2:controller'], [
    '&bMV.&r 32 channels per face with dense cable. From here the network can grow.',
], ['network', 'mv/good_circuit'], kind='main')
q('autocraft', '&e&lAutocrafting', ['ae2:pattern_provider', 'ae2:molecular_assembler', 'ae2:crafting_unit'], [
    '&bMV.&r Pattern providers, molecular assemblers and a crafting CPU. A pattern provider on a GregTech machine sends it the ingredients; pipe or pull the results back.',
    '> Set programmed circuits on the machine, not in the pattern.',
], ['controller'], kind='hub', guide='gregtech/programmed-circuits.md')
q('bigger_cells', '4k and 16k Cells', ['ae2:item_storage_cell_4k', 'ae2:item_storage_cell_16k'], [
    'MV.',
], ['controller'])
q('interface', 'Interfaces and P2P', ['ae2:interface', 'ae2:me_p2p_tunnel'], [
    'Interfaces keep a stock of items in a machine or hand them to another network. P2P tunnels carry channels, items, fluids and even EU.',
], ['controller'])
q('subnet', 'Subnets', ['check'], [
    'A second small network that the main one sees through a storage bus on an interface. Use one to keep a wall of drives, or a processing line, off your main channels.',
], ['interface'], kind='tip', guide='automation/ae2.md')
q('requester', 'ME Requester', ['merequester:requester'], [
    'Keeps a set amount of an item in stock by ordering crafts on its own.',
], ['autocraft'], kind='opt')

# ---------------------------------------------------------------- HV+
q('me_hatches', '&6ME Hatches for GregTech', ['gtceu:me_input_bus', 'gtceu:me_output_bus', 'gtceu:me_input_hatch', 'gtceu:me_output_hatch'], [
    'Buses and hatches that sit on your network: a multiblock pulls its inputs straight from storage and returns outputs to it. Check JEI for the tier of each.',
], ['autocraft', 'hv/ic'], kind='main', guide='gregtech/multiblock-basics.md')
q('pattern_buffer', 'ME Pattern Buffer', ['gtceu:me_pattern_buffer'], [
    '&dLuV&r, from the Assembly Line. A pattern provider and input bus in one hatch. Each pattern keeps its own ingredients apart, so one multiblock runs many recipes without mixing them.',
], ['me_hatches'], kind='opt')
q('ex_provider', 'Extended Pattern Provider', ['expatternprovider:ex_pattern_provider'], [
    'ExtendedAE: 36 patterns in one block, and many more tools. HV with the rest of AE2\'s default tier.',
], ['me_hatches'], kind='opt')
q('wireless', 'Wireless Terminal', ['ae2wtlib:wireless_universal_terminal'], [
    'One terminal for crafting, patterns and more, anywhere in range of a wireless access point.',
], ['me_hatches'], kind='opt')
q('quantum', '&5Quantum Bridge and Spatial', ['ae2:quantum_ring*8', 'ae2:quantum_link'], [
    '&5EV.&r Join two networks across any distance or dimension. Spatial storage and the big crafting accelerators are EV too.',
], ['me_hatches', 'ev/start'], kind='main')
q('craft_center', '&9Extreme Craft Center', ['gtapexadditions:extreme_craft_center'], [
    '&9IV.&r Crafting patterns run inside a GregTech multiblock with pattern magnification.',
], ['quantum', 'iv/start'], kind='opt', guide='multiblocks/extreme_craft_center.md')
q('adv_ae', '&9Advanced AE', ['advanced_ae:quantum_core', 'advanced_ae:quantum_crafter'], [
    '&9IV.&r The quantum computer is a multiblock crafting CPU with huge storage and many co-processors.',
], ['quantum', 'iv/start'], kind='opt')
q('mega', '&cMEGA Cells', ['megacells:cell_component_1m', 'megacells:mega_crafting_unit'], [
    '&cZPM&r for 1M to 16M, &3UV&r for 64M and 256M.',
], ['adv_ae', 'zpm/start'], kind='main')
q('data_hub', '&4Singularity Data Hub', ['gtapexadditions:singularity_data_hub'], [
    '&4UHV.&r Bulk storage as a GregTech multiblock on the network.',
], ['mega', 'uhv/start'], kind='opt', guide='multiblocks/singularity_data_hub.md')

# ---------------------------------------------------------------- mobs
q('learner', '&7Hostile Neural Networks', ['hostilenetworks:deep_learner', 'kubejs:overworld_data_model'], [
    'Data models are attuned with &edimension blanks&r: right-click a mob with the blank for the dimension you are standing in. Carry the model in the Deep Learner and kill that mob to train it.',
], ['start'], kind='main', guide='automation/hostile-neural-networks.md')
q('sim', '&bSimulation Chamber', ['hostilenetworks:sim_chamber', 'hostilenetworks:prediction_matrix*16'], [
    'An &bMV&r assembler recipe. It runs a trained model on GregTech power and makes &epredictions&r; a GregTech extractor turns a prediction into one drop, picked with a Programmed Circuit (circuit 1 = the first drop in JEI). A Large Extractor with circuit 32 gives every drop.',
], ['learner', 'mv/good_circuit'], kind='main', guide='automation/hostile-neural-networks.md')
q('crusher', '&bExtreme Entity Crusher', ['gtapexadditions:extreme_entity_crusher'], [
    'An &bMV&r multiblock mob farm. Put a spawn egg or a data model in its input bus and it rolls the mob\'s loot many times a cycle. Bosses only from their own data model, up to 16 at once.',
], ['sim'], kind='hub', guide='multiblocks/extreme_entity_crusher.md')
q('rock_breaker', 'Industrial Rock Breaker', ['gtapexadditions:industrial_rock_breaker'], [
    'Cobblestone, stone, obsidian and basalt from lava and water, picked by programmed circuit. MV.',
], ['start', 'mv/good_circuit'], kind='opt', guide='multiblocks/industrial_rock_breaker.md')
q('upgrader', 'Multiblock Configurator', ['gtapexadditions:structure_upgrader'], [
    'Builds and upgrades multiblocks from your inventory or your ME network: point it at a controller. MV.',
], ['start', 'mv/robot_arm'], kind='opt', guide='items/structure-upgrader.md')


# ================================================================ more to do in AE2 and automation (2026-11-28)
def also(key, *deps):
    x = next(x for x in C.quests if x.key == 'ae2/' + key)
    x.deps += [d if '/' in d else 'ae2/' + d for d in deps if (d if '/' in d else 'ae2/' + d) not in x.deps]


q('meteor', 'Meteorites', ['ae2:meteorite_compass'], [
    'The compass points at the nearest meteorite. Inside is sky stone, certus quartz and a mysterious cube that breaks into the four inscriber presses.',
], ['start'])
q('presses', 'The Presses', ['ae2:silicon_press'], [
    'Silicon, logic, calculation, engineering. A press and a block of iron in the Forming Press make a second press, so you never have to find another.',
], ['meteor'])
q('charger', 'Charger', ['ae2:charger'], [
    'Charges certus quartz crystals. Charged certus, redstone and nether quartz dropped in water grow fluix crystals.',
], ['start'])
q('fluix', 'Fluix', ['ae2:fluix_crystal*8'], [
    'The purple crystal every cable and most machines are made of.',
], ['charger'])
q('processors', 'Processors', ['ae2:logic_processor*4', 'ae2:calculation_processor*4', 'ae2:engineering_processor*4'], [
    'In the Forming Press a gold, certus quartz or diamond &eplate&r with its press makes the printed circuit, and a silicon plate makes printed silicon. The press is not used up.',
    'The Assembler joins a printed circuit and a printed silicon with molten redstone. Later the Large Material Press and Large Assembler do the same in bulk.',
], ['inscriber', 'presses'])
also('network', 'processors')
q('cable', 'Cable', ['ae2:fluix_glass_cable*16'], [
    'Glass cable carries &e8 channels&r. Every device on the network that stores, moves or crafts uses one.',
], ['fluix'])
also('network', 'cable')
q('drive', 'ME Drive', ['ae2:drive'], [
    'Ten storage cells in one block.',
], ['network'])
also('cells', 'drive')
q('terminal', 'Terminal', ['ae2:terminal'], [
    'Everything in the network, in one searchable window.',
], ['network'])
also('crafting_terminal', 'terminal')
q('energy_cell', 'Energy Cell', ['ae2:energy_cell'], [
    'A buffer for the network. Big crafting jobs draw power in bursts; without a buffer the network browns out and restarts.',
], ['network'])
q('export_bus', 'Export Bus', ['ae2:export_bus'], [
    'Pushes the items you list out of the network into what it touches.',
], ['buses'])
q('storage_bus', 'Storage Bus', ['ae2:storage_bus'], [
    'Makes the inventory it touches part of the network: a super chest, a drawer, a quantum tank. The network sees it and uses it, nothing is moved.',
], ['buses'])
q('level_emitter', 'Level Emitter', ['ae2:level_emitter'], [
    'A redstone signal when the network has more (or less) than a number of an item. A machine controller cover reads it: "keep 256 of this in stock" without autocrafting.',
], ['buses'], kind='opt')
q('fluid_cell', 'Fluid Cells', ['ae2:fluid_storage_cell_1k'], [
    'Fluids are stored exactly like items, in their own cells.',
], ['cells'], kind='opt')
q('dense_cable', 'Smart and Dense Cable', ['ae2:fluix_smart_cable*8', 'ae2:fluix_covered_dense_cable*8'], [
    'Dense cable carries &e32 channels&r. Smart cable shows how many channels it is carrying.',
], ['controller'])
q('p2p', 'P2P Tunnels', ['ae2:me_p2p_tunnel*2'], [
    'A pair of tunnels carries a whole dense cable through one channel of another network. This is how a big base gets channels where it needs them.',
], ['dense_cable'], kind='opt')
q('cards', 'Upgrade Cards', ['ae2:speed_card*4'], [
    'Cards go into buses, interfaces and assemblers. Speed cards first.',
], ['buses'], kind='opt')
q('pattern_terminal', 'Pattern Encoding Terminal', ['ae2:pattern_encoding_terminal', 'ae2:blank_pattern*16'], [
    'A pattern is a recipe on a card. For a GregTech recipe use the &eprocessing&r mode: list what goes in and what comes out.',
    'The + button of the recipe viewer fills it in for you.',
], ['autocraft'])
q('assembler', 'Molecular Assembler', ['ae2:molecular_assembler'], [
    'Does crafting-table patterns. Put it against a pattern provider.',
], ['autocraft'])
q('cpu', 'Crafting CPU', ['ae2:crafting_unit', 'ae2:1k_crafting_storage'], [
    'Every running job needs a crafting CPU of its own: any block of crafting units with at least one storage in it.',
], ['autocraft'])
q('coprocessor', 'Co-Processors', ['ae2:crafting_accelerator*4'], [
    'Each co-processor in a CPU lets the job hand out one more task at a time.',
], ['cpu'], kind='opt')
q('wap', 'Wireless Access Point', ['ae2:wireless_access_point'], [
    'Gives wireless terminals their range. Boosters in it extend the range and the power draw.',
], ['controller'])
also('wireless', 'wap')
q('singularity', 'Singularity', ['ae2:condenser', 'ae2:singularity'], [
    'A &eMatter Condenser&r eats items and, with a storage component in it, turns 256,000 of them into a singularity.',
    'A singularity blown up next to ender dust becomes an entangled pair: one for each end of a quantum bridge.',
    'From ZPM the &eMatter Fabricator&r makes them faster: ingots into matter balls, 1,000 matter balls into a singularity.',
], ['controller'])
also('quantum', 'singularity')
q('ex_drive', 'Extended Drive', ['expatternprovider:ex_drive'], [
    'Twenty cells instead of ten.',
], ['ex_provider'], kind='opt')
q('ex_assembler', 'Extended Molecular Assembler', ['expatternprovider:ex_molecular_assembler'], [
    'Several crafts at a time in one block.',
], ['ex_provider'], kind='opt')
q('adv_provider', 'Advanced Pattern Provider', ['advanced_ae:adv_pattern_provider'], [
    'A pattern provider that can send each ingredient to a chosen side of the machine: the answer to machines that want items on one face and fluids on another.',
], ['adv_ae'])
q('reaction_chamber', 'Reaction Chamber', ['advanced_ae:reaction_chamber'], [
    'Advanced AE\'s own machine, for its quantum alloy and the parts built from it.',
], ['adv_ae'], kind='opt')
q('bulk_cell', 'Bulk Cell', ['megacells:bulk_item_cell'], [
    'One item type, without limit. The cell for cobblestone.',
], ['mega'], kind='opt')
q('data_model', 'Boss and Master Blanks', ['kubejs:boss_data_model'], [
    'Bosses need the &eBoss blank&r; the &eMaster blank&r works on any mob, anywhere.',
    'A boss model gives shards, not drops: nine shards make a fragment and nine fragments make the real item.',
], ['learner'])
also('sim', 'data_model')


# ================================================================ the add-ons (2026-12-10, V: "a lot of the addons aren't even in the quests")
EP, EAP, ET = 'expatternprovider:', 'extendedae_plus:', 'extendedterminal:'
# ---- ExtendedAE (HV unless the tier script says otherwise)
q('ex_interface', 'Extended Interface', [EP + 'ex_interface'], [
    'ExtendedAE\'s interface: more slots to stock than the plain one.',
], ['ex_provider', 'interface'], kind='opt')
q('ex_upgrades', 'Upgrade in Place', [EP + 'pattern_provider_upgrade', EP + 'interface_upgrade'], [
    'Use an upgrade on a placed pattern provider, interface, drive or import/export bus and it becomes the extended version where it stands, patterns and settings kept.',
    'No need to tear down an autocrafting wall to make it bigger.',
], ['ex_provider'])
q('ex_buses', 'Smarter Buses', [EP + 'tag_storage_bus', EP + 'precise_export_bus'], [
    'Storage buses that filter by tag (one bus for every ore) or by mod, an export bus that sends exactly the amount you set, and one that only exports above or below a threshold.',
], ['ex_provider', 'storage_bus'], kind='opt')
q('ex_wireless', 'Wireless Connector', [EP + 'wireless_connect*2', EP + 'wireless_tool'], [
    'Two connectors bound with the wireless tool join their networks without a cable: right-click one, then the other.',
    'They need power at both ends. The connector\'s screen says when the other end is missing or unpowered.',
], ['ex_provider', 'controller'])
q('ex_pattern_access', 'Extended Pattern Access Terminal', [EP + 'ex_pattern_access_part'], [
    'Every pattern provider on the network in one window. Search by what a pattern makes or by the provider\'s name, and highlight a provider in the world to find it.',
], ['ex_provider', 'pattern_terminal'])
q('pattern_modifier', 'Pattern Modifier', [EP + 'pattern_modifier'], [
    'Changes many processing patterns at once: multiply or divide every input and output, or wipe patterns back to blanks.',
    'Doubling a GregTech pattern means one push fills the machine for two runs.',
], ['ex_pattern_access'], kind='opt')
q('assembler_matrix', '&5Assembler Matrix', [EP + 'assembler_matrix_frame*16', EP + 'assembler_matrix_pattern', EP + 'assembler_matrix_crafter', EP + 'assembler_matrix_speed'], [
    '&5EV.&r A molecular assembler as a multiblock: a hollow box of frames, walls and glass with cores inside. Pattern cores hold crafting patterns, crafter cores run crafts side by side, speed cores make each craft faster.',
    'One matrix replaces a wall of molecular assemblers and pattern providers.',
], ['ex_assembler', 'ev/start'], kind='main')
# ---- ExtendedAE Plus
q('eap_accel', 'Bigger Co-Processors', [EAP + '4x_crafting_accelerator', EAP + '16x_crafting_accelerator'], [
    'ExtendedAE Plus: crafting accelerators that count as 4, 16, 64, 256 or 1,024 co-processors in one block. 4x is MV, 16x and 64x EV, 256x IV, 1,024x LuV.',
], ['coprocessor'], kind='opt')
q('eap_upload', 'Assembler Matrix Upload Core', [EAP + 'assembler_matrix_upload_core'], [
    'Puts a crafting pattern straight into an Assembler Matrix from the pattern terminal, without opening the matrix. Processing patterns are skipped.',
], ['assembler_matrix'], kind='opt')
q('eap_super', '&9Super Assembler Matrix', [EAP + 'ultimate_super_assembler_matrix_builder', EAP + 'super_assembler_matrix_frame*16'], [
    '&9IV.&r A bigger matrix with better cores. The builder places it for you: right-click to pick where it starts, again to confirm, and sneak-click an ME Interface first to let it take the blocks from your network.',
], ['assembler_matrix', 'iv/start'], kind='opt')
q('eap_cell', '&3Devourer of Cosmic Silence', [EAP + 'infinity_biginteger_cell'], [
    '&3UV.&r ExtendedAE Plus\'s last storage cell, built around the Devouring Storage Core.',
], ['eap_super', 'uv/start'], kind='opt')
# ---- Extended Terminal
q('et_terminal', 'Extended Terminal', [ET + 'et_terminal'], [
    'A terminal with a smithing table, a stonecutter and an anvil on the network. The anvil\'s experience can come from you, from an experience fluid or from a cell.',
], ['crafting_terminal'], kind='opt')
q('et_crafting', 'Extended Crafting Terminals', [ET + 'basic_terminal', ET + 'advanced_terminal'], [
    'Crafting terminals with bigger grids: Basic (LV), Advanced (MV), Elite (HV) and Ultimate (LuV). They craft from the network like the plain one.',
], ['crafting_terminal'])
q('et_extreme', 'Extreme Crafting Terminal', [ET + 'extreme_terminal'], [
    'IV. The 9x9 grid of Avaritia\'s Extreme Crafting Table, on the network. Its big recipes take hundreds of ingredients; here they come straight from storage.',
], ['et_crafting', 'iv/start'], kind='opt')
q('et_united', 'United Terminal', [ET + 'united_terminal'], [
    'ZPM. One terminal for every kind of crafting: a button cycles the recipe type.',
], ['et_extreme', 'zpm/start'], kind='opt')
# ---- AE2 Things, Network Analyser, Programmed Circuit Card
q('disk', 'DISK Drives', ['ae2things:disk_housing', 'ae2things:disk_drive_1k'], [
    'AE2 Things: a storage disk with no limit on types. It counts items, not types, so it is the cell for the thousand different things a GregTech base makes once each.',
    'Housing at LV; the bigger disks use AE2\'s storage components.',
], ['cells'], kind='opt')
q('analyser', 'ME Network Analyser', ['ae2netanalyser:network_analyser'], [
    'Shows a network as you look at it: which cables carry how many channels and where they run out. The tool for "why is this device not online".',
], ['controller'], kind='opt')
q('pc_card', 'Programmed Circuit Card', ['pccard:card_programmed_circuit'], [
    'MV. In a pattern provider it sets the Programmed Circuit on the GregTech machine for each pattern, so one machine can run recipes with different circuits.',
], ['autocraft'], kind='opt')
q('requester_terminal', 'ME Requester Terminal', ['merequester:requester_terminal'], [
    'Every ME Requester on the network in one window.',
], ['requester'], kind='opt')
q('wt_pattern', 'Wireless Pattern Terminals', ['ae2wtlib:wireless_pattern_encoding_terminal', 'ae2wtlib:wireless_pattern_access_terminal'], [
    'Encode patterns and reach your providers from anywhere in range. All of them can be combined into the universal terminal.',
], ['wireless'], kind='opt')
# ---- Advanced AE
q('adv_cards', 'Quantum Armor', ['advanced_ae:quantum_chestplate', 'advanced_ae:quantum_upgrade_base'], [
    'IV. Armor that takes upgrade cards: flight, magnet, auto-feeding from the ME system, auto-stock, night vision, step assist, lava immunity, and a recharging card that charges it from your network.',
    'Press the configure key with it on to set each card. The upgrade base is the blank for every card.',
], ['adv_ae'], kind='opt')
q('adv_io', 'Advanced Buses', ['advanced_ae:import_export_bus_part', 'advanced_ae:advanced_io_bus_part'], [
    'An import bus and export bus in one part, and an IO bus that keeps a machine stocked and pulls back what is over the filter.',
], ['adv_ae', 'buses'], kind='opt')
q('quantum_computer', 'Quantum Computer Parts', ['advanced_ae:quantum_structure*16', 'advanced_ae:data_entangler', 'advanced_ae:quantum_multi_threader'], [
    'The quantum computer is a box of quantum structure around its core. A Data Entangler multiplies its crafting storage, a Multi-Threader multiplies its co-processors; there is a limit on each per computer.',
], ['adv_ae'], kind='opt')
q('quantum_crafter', 'Quantum Crafter Terminal', ['advanced_ae:quantum_crafter_terminal'], [
    'Every Quantum Crafter on the network in one window, to fill and check their patterns.',
], ['adv_ae'], kind='opt')
# ---- MEGA
q('mega_interface', 'MEGA Interface and Pattern Provider', ['megacells:mega_interface', 'megacells:mega_pattern_provider'], [
    'A bigger interface for late-game stock, and a pattern provider made for machines: it takes processing patterns only.',
], ['mega'], kind='opt')
q('mega_compression', 'Compression Card', ['megacells:compression_card', 'megacells:bulk_cell_component'], [
    'In a bulk cell the compression card stores nuggets, ingots and blocks of one metal as one, and hands out whichever you ask for.',
], ['bulk_cell'], kind='opt')
q('mega_dock', 'ME Cell Dock', ['megacells:cell_dock'], [
    'One cell on a cable, no drive needed. Handy for a single bulk cell.',
], ['mega'], kind='opt')
q('mega_cpu', 'MEGA Crafting CPU', ['megacells:1m_crafting_storage', 'megacells:mega_crafting_accelerator'], [
    'Crafting storage from 1M to 256M, and co-processors worth four threads each.',
], ['mega', 'cpu'], kind='opt')
# ---- Insane AE (UV and up; its free-power, unlimited-cell and acceleration items are removed)
q('insane', '&3Insane AE', ['insaneae:insane_processor', 'insaneae:item_storage_cell_1g'], [
    '&3UV.&r Insane AE starts where MEGA ends: G-size cells and the Insane Processor at UV, T-size at UHV, P-size at UEV and E-size at UIV.',
    'Its solar panels, DISK drives, unlimited cell and machine acceleration cards are not in this pack.',
], ['mega', 'uv/start'], kind='main', bag='uv')
q('insane_interface', 'Insane Interface and Pattern Provider', ['insaneae:insane_interface', 'insaneae:insane_pattern_provider'], [
    'An interface with 81 slots that each hold over two billion, and a pattern provider to match.',
], ['insane'], kind='opt')
q('insane_cable', 'Hyperdimensional Cable', ['insaneae:fluix_hyper_cable*8'], [
    'The cable for networks too big for dense cable.',
], ['insane'], kind='opt')
q('insane_cpu', '&4Quantum CPU', ['insaneae:quantum_cpu'], [
    '&4UHV.&r A crafting CPU in one block with 1,620 pattern slots. The Quantum CPU Acceleration Card speeds it up, and the Task Fusion Card counts a bulk craft as a single operation.',
], ['insane', 'uhv/start'], kind='opt')


# ================================================================ richer text and rewards (2026-12-10, V: side quests too barebones)
# key -> (lines added to the description, rewards). Only facts about AE2 itself; the tiers above stay as written.
ENRICH = {
    'start': ([], {'pick': 'pick_lv', 'items': ['ae2:charged_certus_quartz_crystal*4']}),
    'network': (['Put the drive and terminal next to the acceptor, or join them with cable. A cell in the drive and the terminal shows it.'], {'bag': 'lv'}),
    'cells': (['A cell has two limits: bytes and types. Every new type costs some bytes before its first item goes in, so a cell holding a few types holds the most items.'], {}),
    'buses': (['Each bus works on the block it faces, a few items at a time; upgrade cards make it faster and smarter.'], {}),
    'crafting_terminal': (['Shift-click the result to craft as many as the network has ingredients for.'], {}),
    'controller': (['Controller blocks placed together form one controller; keep it in one piece. A network with two separate controllers stops working.', 'Each face sends 32 channels down a dense cable, so six faces feed a big base.'], {'bag': 'mv'}),
    'autocraft': ([], {'pick': 'pick_mv', 'items': ['ae2:blank_pattern*16']}),
    'bigger_cells': (['Each size holds four times the bytes of the one before. The &eCell Workbench&r partitions a cell so it only takes the items you list: one cell for ores, one for dusts.'], {'items': ['ae2:cell_workbench']}),
    'interface': (['Set an interface to stock a few of an item and it keeps them there: a machine next to it always has its catalyst.'], {}),
    'me_hatches': (['With them a multiblock needs no chests or pipes at all: its inputs come from storage and its outputs go straight back.'], {'bag': 'hv'}),
    'quantum': (['Each end is a ring of eight quantum rings around a link chamber holding one half of an entangled singularity pair.'], {'bag': 'ev'}),
    'mega': (['MEGA also has bigger crafting storage and co-processors, for jobs no ordinary CPU can hold.'], {'bag': 'zpm'}),
    'learner': ([], {'items': ['minecraft:experience_bottle*8']}),
    'sim': ([], {'bag': 'mv'}),
    'crusher': ([], {'pick': 'pick_mv'}),
    'cable': (['Cables of one colour only connect to their own colour and to plain fluix, so two networks can run side by side.'], {'items': ['ae2:fluix_glass_cable*16']}),
    'drive': (['Every drive uses one channel, however many cells it holds.'], {'items': ['ae2:item_storage_cell_1k']}),
    'energy_cell': (['A dense energy cell holds eight times as much.'], {}),
    'export_bus': (['With a crafting card it orders a craft when the network runs out of what it exports.'], {}),
    'cards': (['Capacity cards add filter slots, redstone cards add redstone control, fuzzy cards ignore damage, and crafting cards let buses and interfaces order crafts.'], {'items': ['ae2:capacity_card']}),
    'pattern_terminal': (['Crafting patterns go in a molecular assembler, processing patterns in a pattern provider next to a machine.'], {}),
    'cpu': (['Its storage decides how big a job it takes; a job that needs more than the CPU holds will not start.'], {'items': ['ae2:crafting_accelerator']}),
    'wap': (['It uses a channel, like any other device.'], {'items': ['ae2:wireless_booster*2']}),
}
for _k, (_lines, _rew) in ENRICH.items():
    _x = next(x for x in C.quests if x.key == 'ae2/' + _k)
    _x.desc = list(_x.desc) + _lines
    for _a, _v in _rew.items():
        setattr(_x, _a, list(_v) if _a == 'items' else _v)
