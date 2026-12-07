"""Pages for the mods that had none. Each quest names an item; its last line says how this pack makes it and comes from the
game's own recipes (recipe_lines.json, written by make_recipe_lines.py), so it stays true when the pack's scripts change."""
import json, os
from fw import Chapter

PAGES = []
ITEMS = set()
try: LINES = json.load(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'recipe_lines.json')))
except FileNotFoundError: LINES = {}


def page(key, title, icon, order, subtitle, start_title, start_task, start_desc, start_deps, quests):
    C = Chapter(key, title, icon, 'side', order, subtitle, None, None, xp_base=25)
    C.derive = False
    C.q('start', start_title, [start_task], start_desc, start_deps, kind='hub')
    for row in quests:
        k, title2, tasks, text, deps = row[:5]
        kind = row[5] if len(row) > 5 else 'quest'
        tasks = [tasks] if isinstance(tasks, str) else tasks
        desc = [text] if isinstance(text, str) else list(text)
        first = tasks[0].split('*')[0]
        ITEMS.update(t.split('*')[0] for t in tasks)
        if first in LINES: desc.append(LINES[first])
        C.q(k, title2, tasks, desc, deps or ['start'], kind=kind, guide=row[6] if len(row) > 6 else None)
    PAGES.append(C)
    return C


D = 'draconicevolution:'
page('draconic', '&5Draconic Evolution', D + 'draconium_core', 40, 'Draconium, fusion crafting and the energy core',
     '&5&lDraconic Evolution', D + 'draconium_ingot', [
         'Draconium ore is in the End. Everything Draconic is built from it, and in this pack every tier of it sits behind a GregTech one.',
     ], ['worlds/end'], [
    ('core', 'Draconium Core', D + 'draconium_core', 'The first core. Cores are the heart of every Draconic recipe.', None, 'main'),
    ('infused', 'Infused Obsidian', D + 'infused_obsidian*4', 'Obsidian soaked in draconium and blaze: the casing of the crafting core.', None),
    ('crafting_core', 'Fusion Crafting Core', [D + 'crafting_core', D + 'basic_crafting_injector*4'], 'The core sits in the middle with injectors pointing at it. Ingredients go in the injectors, the item to upgrade in the core, and power does the rest.', ['core', 'infused'], 'main'),
    ('wyvern_core', 'Wyvern Core', D + 'wyvern_core', 'The second tier of core.', ['crafting_core'], 'main'),
    ('wyvern_inj', 'Wyvern Injectors', D + 'wyvern_crafting_injector*4', 'Better injectors craft higher recipes, and faster.', ['wyvern_core']),
    ('wyvern_tools', 'Wyvern Tools', [D + 'wyvern_pickaxe', D + 'wyvern_sword'], 'Tools that run on energy and take modules instead of enchantments.', ['wyvern_core'], 'opt'),
    ('wyvern_chest', 'Wyvern Chestpiece', D + 'wyvern_chestpiece', 'One armor piece for the whole body, with a shield that runs on energy.', ['wyvern_core'], 'opt'),
    ('module_core', 'Module Core', D + 'module_core', 'The base of every module. Modules go into the grid of a tool or chestpiece.', ['core']),
    ('modules', 'Energy and Speed Modules', [D + 'item_draconium_energy', D + 'item_draconium_speed'], 'An energy module gives a tool its battery; speed, damage and area modules do what they say.', ['module_core'], 'opt'),
    ('capacitor', 'Wyvern Capacitor', D + 'wyvern_capacitor', 'A battery you carry. It charges what you wear and hold.', ['wyvern_core'], 'opt'),
    ('dislocator', 'Dislocator', D + 'dislocator', 'Remembers one place and takes you back to it. The advanced one remembers many.', ['core'], 'opt'),
    ('adv_dislocator', 'Advanced Dislocator', D + 'advanced_dislocator', 'A list of destinations, fuelled with ender pearls.', ['dislocator'], 'opt'),
    ('magnet', 'Item Magnet', D + 'magnet', 'Pulls drops to you.', ['core'], 'opt'),
    ('io_crystal', 'Energy Crystals', [D + 'basic_io_crystal', D + 'basic_relay_crystal'], 'Wireless power lines: an I/O crystal on each machine, relay crystals in between, linked with a Crystal Binder.', ['core'], 'opt'),
    ('binder', 'Crystal Binder', D + 'crystal_binder', 'Links energy crystals to each other.', ['io_crystal'], 'opt'),
    ('awakened_core', 'Awakened Core', D + 'awakened_core', 'The third tier. It needs awakened draconium.', ['wyvern_core'], 'main'),
    ('awakened', 'Awakened Draconium', D + 'awakened_draconium_ingot*4', 'Draconium, awakened with the heart of the dragon.', ['wyvern_core'], 'main'),
    ('awakened_inj', 'Awakened Injectors', D + 'awakened_crafting_injector*4', 'The third tier of injector.', ['awakened_core']),
    ('draconic_chest', 'Draconic Chestpiece', D + 'draconic_chestpiece', 'A bigger module grid and a stronger shield.', ['awakened_core'], 'opt'),
    ('staff', 'Draconic Staff of Power', D + 'draconic_staff', 'Pickaxe, shovel, axe and sword in one, with a huge mining area.', ['awakened_core'], 'opt'),
    ('energy_core', 'Energy Core', [D + 'energy_core', D + 'energy_core_stabilizer*4'], 'A multiblock battery in eight tiers. The core in the middle, four stabilizers around it, and a shell of draconium and redstone that grows with the tier.', ['wyvern_core'], 'main'),
    ('pylon', 'Energy Pylon', D + 'energy_pylon*2', 'How power gets in and out of the Energy Core: one pylon set to input, one to output.', ['energy_core']),
    ('flux_gate', 'Flux Gate', D + 'flux_gate', 'Lets exactly as much power through as you set. The reactor needs two.', ['core'], 'opt'),
    ('reactor', 'Draconic Reactor', [D + 'reactor_core', D + 'reactor_stabilizer*4', D + 'reactor_injector'], ['Awakened draconium in, enormous power out, and chaos shards left over. Its containment field must be fed, always.', '&cIf the field fails, the explosion takes the base with it.&r Read up before you start it.'], ['awakened_core'], 'main'),
    ('heart', 'Dragon Hearts on Demand', D + 'dragon_heart', 'Kill the Ender Dragon once. After that, the Draconic Fusion Crafter (casing tier 3) fuses a Dragon Heart from a Cyclic Heart Container, awakened draconium, dragon\'s breath, end crystals and a nether star.', ['awakened']),
    ('chaos', 'Chaos Shards', D + 'chaos_shard', 'From the Chaos Guardian\'s islands far out in the End, or from the Draconic Fusion Crafter: a Dragon Heart and awakened draconium make one at casing tier 3 (UV), and at tier 4 (UHV) one shard grows into two.', ['awakened_core', 'heart']),
    ('chaotic_core', 'Chaotic Core', D + 'chaotic_core', 'The last core.', ['chaos'], 'main'),
    ('chaotic_inj', 'Chaotic Injectors', D + 'chaotic_crafting_injector*4', 'The last injectors.', ['chaotic_core']),
    ('chaotic_chest', 'Chaotic Chestpiece', D + 'chaotic_chestpiece', 'The best armor Draconic has.', ['chaotic_core'], 'opt'),
    ('harness', 'Wyvern Harness', 'draconicadditions:wyvern_harness', 'Draconic Additions: an elytra that takes modules.', ['wyvern_core'], 'opt'),
    ('liquifier', 'Chaos Liquifier', 'draconicadditions:chaos_liquifier', 'Draconic Additions: melts chaos shards into liquid chaos for its own machines.', ['chaos'], 'opt'),
])

A = 'avaritia:'
page('avaritia', '&dInfinite Greed', A + 'extreme_crafting_table', 41, 'Avaritia: a 9x9 crafting grid and what it is for',
     '&d&lInfinite Greed', A + 'compressed_crafting_table', [
         'Avaritia is about making one absurd thing from thousands of ordinary ones. Its metals are GregTech\'s here: neutronium is GregTech neutronium, and infinity is forged as a GregTech material.',
     ], ['uv/extreme_table'], [
    ('double', 'Double Compressed Crafting Table', A + 'double_compressed_crafting_table', 'Nine compressed tables. The Extreme Crafting Table is built around them.', None),
    ('lattice', 'Diamond Lattice', A + 'diamond_lattice*4', 'The first step towards crystal matrix.', None),
    ('crystal_ingot', 'Crystal Matrix Ingot', A + 'crystal_matrix_ingot*4', 'Most Avaritia recipes are neutronium and crystal matrix.', ['lattice'], 'main'),
    ('compressor', 'Neutronium Compressor', A + 'neutron_compressor', 'Squeezes thousands of one material into a singularity.', ['crystal_ingot'], 'main'),
    ('gear', 'Neutron Gear', A + 'neutron_gear*2', 'The moving part of the compressors.', ['crystal_ingot']),
    ('dense', 'Dense Compressors', A + 'dense_neutron_compressor', 'Three more tiers of compressor, each faster.', ['compressor'], 'opt'),
    ('record', 'Record Fragment', A + 'record_fragment', 'The catalyst wants one.', None),
    ('meatballs', 'Cosmic Meatballs', A + 'cosmic_meatballs', 'One of the two dishes the catalyst asks for.', ['crystal_ingot']),
    ('stew', 'Ultimate Stew', A + 'ultimate_stew', 'The other dish.', ['crystal_ingot']),
    ('pearl', 'Endest Pearl', A + 'endest_pearl', 'An ender pearl that takes the area with it.', ['crystal_ingot']),
    ('singularity', 'Eternal Singularity', A + 'eternal_singularity', 'One of every singularity.', ['compressor'], 'main'),
    ('catalyst', 'Infinity Catalyst', A + 'infinity_catalyst', 'The meatballs, the stew, the pearl, the record, the singularity and the best of the magic mods.', ['singularity', 'meatballs', 'stew', 'pearl', 'record'], 'main'),
    ('infinity', 'Infinity', 'gtna:infinity_ingot', 'Neutronium, crystal matrix and catalysts in the Extreme Crafting Table. From UEV the Plasma Forge makes it molten instead.', ['catalyst'], 'main'),
    ('smithing', 'Extreme Smithing Table', A + 'extreme_smithing_table', 'Where the infinity gear that is not a tool or armor is made: totem, elytra, chest, bucket, clock.', ['crystal_ingot'], 'opt'),
    ('pickaxe', 'World Breaker', A + 'infinity_pickaxe', 'Breaks anything, bedrock included.', ['infinity'], 'opt'),
    ('sword', 'Sword of the Cosmos', A + 'infinity_sword', 'Kills anything.', ['infinity'], 'opt'),
    ('armor', 'Infinity Armor', A + 'infinity_chestplate', 'Nothing gets through. The full set flies.', ['infinity'], 'opt'),
    ('chest', 'Infinity Chest', A + 'infinity_chest', 'A chest with no bottom.', ['infinity', 'smithing'], 'opt'),
    ('cake', 'Endless Cake', A + 'endless_cake', 'It is never finished.', ['crystal_ingot'], 'opt'),
    ('blaze', 'Blaze Cube', A + 'blaze_cube*4', 'A tool material of its own.', None, 'opt'),
    ('star_fuel', 'Star Fuel', A + 'star_fuel', 'A UEV extractor turns it into raw star matter.', ['crystal_ingot'], 'opt'),
])

I = 'ironchest:'; SS = 'sophisticatedstorage:'; SB = 'sophisticatedbackpacks:'
page('storage', '&6Storing Everything', SS + 'controller', 42, 'Chests, backpacks and how to find things in them',
     '&6&lStoring Everything', 'minecraft:chest', [
         'Before an ME network there are a lot of chests. These make them bigger, smarter and easier to search.',
     ], ['stone/begin'], [
    ('copper', 'Copper Chest', I + 'copper_chest', 'Iron Chests: bigger single chests. Copper is the first step up from wood.', None, 'main'),
    ('iron', 'Iron Chest', I + 'iron_chest', 'Bigger again.', ['copper']),
    ('gold', 'Gold Chest', I + 'gold_chest', 'Nine rows.', ['iron']),
    ('diamond', 'Diamond Chest', I + 'diamond_chest', 'The biggest of the plain ones.', ['gold']),
    ('crystal', 'Crystal and Obsidian', [I + 'crystal_chest', I + 'obsidian_chest'], 'A crystal chest shows what is inside; an obsidian chest survives explosions.', ['diamond'], 'opt'),
    ('upgrade', 'Chest Upgrades', I + 'wood_to_copper_chest_upgrade', 'Upgrade a chest where it stands, contents and all.', ['copper'], 'opt'),
    ('backpack', 'Backpack', SB + 'backpack', 'Sophisticated Backpacks: a chest on your back, with upgrade slots.', None, 'main'),
    ('bp_iron', 'Iron Backpack', SB + 'iron_backpack', 'More rows and more upgrade slots with each tier.', ['backpack']),
    ('bp_gold', 'Gold Backpack', SB + 'gold_backpack', 'Bigger.', ['bp_iron']),
    ('bp_diamond', 'Diamond Backpack', SB + 'diamond_backpack', 'Bigger still.', ['bp_gold']),
    ('bp_pickup', 'Pickup and Magnet', [SB + 'pickup_upgrade', SB + 'magnet_upgrade'], 'Picked-up items go straight into the backpack; the magnet pulls them in from a distance.', ['backpack'], 'opt'),
    ('bp_feeding', 'Feeding Upgrade', SB + 'feeding_upgrade', 'Eats for you from the food in the backpack.', ['backpack'], 'opt'),
    ('bp_stack', 'Stack Upgrade', SB + 'stack_upgrade_tier_1', 'Multiplies how much every slot holds.', ['bp_iron'], 'opt'),
    ('bp_crafting', 'Crafting Upgrade', SB + 'crafting_upgrade', 'A crafting grid inside the backpack.', ['backpack'], 'opt'),
    ('bp_refill', 'Refill and Restock', [SB + 'refill_upgrade', SB + 'restock_upgrade'], 'Refill keeps your hotbar stocked from the backpack; restock fills the backpack from a chest you click.', ['backpack'], 'opt'),
    ('bp_void', 'Void Upgrade', SB + 'void_upgrade', 'Deletes what you tell it to, so cobblestone never fills the bag.', ['backpack'], 'opt'),
    ('bp_everlasting', 'Everlasting Upgrade', SB + 'everlasting_upgrade', 'The backpack cannot be destroyed and does not despawn.', ['bp_diamond'], 'opt'),
    ('bp_inception', 'Inception Upgrade', SB + 'inception_upgrade', 'Backpacks inside backpacks.', ['bp_diamond'], 'opt'),
    ('controller', 'Storage Controller', SS + 'controller', 'Sophisticated Storage: every chest and barrel touching the controller becomes one inventory for pipes and hoppers.', None, 'main'),
    ('link', 'Storage Link', SS + 'storage_link', 'Connects storage that is not next to the controller.', ['controller'], 'opt'),
    ('ss_tier', 'Tier Upgrades', SS + 'basic_to_iron_tier_upgrade', 'Upgrade a chest, barrel or shulker box in place.', ['controller'], 'opt'),
    ('ss_stack', 'Stack Upgrade', SS + 'stack_upgrade_tier_1', 'Multiplies the stack size of every slot in that storage.', ['controller'], 'opt'),
    ('ss_compact', 'Compacting Upgrade', SS + 'compacting_upgrade', 'Turns nuggets into ingots and ingots into blocks as they arrive.', ['controller'], 'opt'),
    ('ss_hopper', 'Hopper Upgrade', SS + 'hopper_upgrade', 'The storage pulls from above and pushes below by itself.', ['controller'], 'opt'),
])

W = 'waystones:'
page('travel', '&bGetting Around', W + 'waystone', 43, 'Waystones, anchors, wands and other ways to save your legs',
     '&b&lGetting Around', W + 'warp_stone', [
         'The pack is big and its worlds are far apart. Waystones are found in villages and can be crafted.',
     ], ['stone/begin'], [
    ('waystone', 'Waystone', W + 'waystone', 'Activate it once and you can travel to it from any other waystone.', None, 'main'),
    ('scroll', 'Warp and Return Scrolls', [W + 'warp_scroll', W + 'return_scroll'], 'A warp scroll takes you to any waystone you know, once. A return scroll takes you to the last one you used.', ['waystone'], 'opt'),
    ('sharestone', 'Sharestone', W + 'sharestone', 'A network of its own: every sharestone of one colour connects to the others, for anyone.', ['waystone'], 'opt'),
    ('plate', 'Warp Plate', W + 'warp_plate', 'Stand on it and go: a fixed link to one other plate, set with an attuned shard.', ['waystone'], 'opt'),
    ('portstone', 'Portstone', W + 'portstone', 'A way into the waystone network that is not itself a destination.', ['waystone'], 'opt'),
    ('anchor', 'Travel Anchor', ['travelanchors:travel_anchor*2', 'travelanchors:travel_staff'], 'Look at an anchor and jump to it. With the staff you can also blink a short way to wherever you look.', None, 'main'),
    ('elevator', 'Elevator', 'elevatorid:elevator_white*2', 'Two blocks above each other: jump to go up, sneak to go down.', None, 'opt'),
    ('megatorch', 'Mega Torch', 'torchmaster:megatorch', 'Stops hostile mobs from spawning in a wide area around it.', None, 'main'),
    ('dreadlamp', 'Dread Lamp', 'torchmaster:dreadlamp', 'The same, for passive mobs.', ['megatorch'], 'opt'),
    ('wand', 'Construction Wand', 'constructionwand:iron_wand', 'Extends the wall you click on with the block it is made of, a row at a time.', None, 'opt'),
    ('wand_core', 'Angel and Destruction Cores', ['constructionwand:core_angel', 'constructionwand:core_destruction'], 'An angel core lets the wand place blocks in mid-air; a destruction core takes them away.', ['wand'], 'opt'),
    ('gadget', 'Building Gadget', 'buildinggadgets2:gadget_building', 'Places walls, floors, stairs and grids of a block in one click.', None, 'opt'),
    ('exchange', 'Exchanging Gadget', 'buildinggadgets2:gadget_exchanging', 'Swaps the blocks of a wall for others without taking it down.', ['gadget'], 'opt'),
    ('copy', 'Copy-Paste Gadget', 'buildinggadgets2:gadget_copy_paste', 'Copies a build and pastes it somewhere else.', ['gadget'], 'opt'),
    ('collector', 'Item Collector', 'itemcollectors:basic_collector', 'Pulls dropped items around it into the inventory it sits on.', None, 'opt'),
])

X = 'extrautilitiesreborn:'
page('exu', '&eExtra Utilities', X + 'angel_block', 44, 'Small machines and odd blocks that solve one problem each',
     '&e&lExtra Utilities', X + 'angel_block', [
         'A block you can place in mid-air: the start of every sky base. Extra Utilities is a drawer of things like that.',
     ], ['stone/begin'], [
    ('feather', 'Golden Feather', X + 'golden_feather', 'The ingredient of the angel things.', None),
    ('wing', 'Chicken Wing Ring', X + 'chicken_wing_ring', 'Slows your fall.', ['feather'], 'opt'),
    ('drum', 'Iron Drum', X + 'iron_drum', 'A tank you can pick up with its contents.', None, 'opt'),
    ('bedrock_drum', 'Bedrock Drum', X + 'bedrock_drum', 'A much bigger one.', ['drum'], 'opt'),
    ('trash', 'Trash Cans', [X + 'fluid_trash_can', X + 'energy_trash_can'], 'Voids whatever is piped into it. Every overflow line wants one.', None, 'opt'),
    ('compressed', 'Compressed Cobblestone', X + 'compressed_cobblestone*8', 'Nine cobblestone in one block, and it compresses again, eight times over.', None, 'opt'),
    ('clock', 'Redstone Clock', X + 'redstone_clock', 'A pulse every second.', None, 'opt'),
    ('spikes', 'Spikes', X + 'iron_spikes*8', 'Damage mobs that stand on them. Diamond spikes kill as a player would, so mobs drop everything.', None, 'opt'),
    ('diamond_spikes', 'Diamond Spikes', X + 'diamond_spikes*4', 'Player kills without a player.', ['spikes'], 'opt'),
    ('user', 'Mechanical User', X + 'mechanical_user', 'Right-clicks for you, with whatever you give it.', None, 'main'),
    ('miner', 'Mechanical Miner', X + 'mechanical_miner', 'Breaks the block in front of it.', ['user'], 'opt'),
    ('enchanted', 'Enchanted Ingot', X + 'enchanted_ingot*4', 'A magic metal: the material of the better machines here. Gold and lapis in an alloy smelter.', None),
    ('evil', 'Evil Infused Iron', X + 'evil_infused_iron_ingot*4', 'A darker metal, for the darker tools: iron and a Drop of Evil in an alloy smelter.', ['evil_drop'], 'opt'),
    ('demon', 'Demon Ingot', X + 'demon_ingot*4', 'The metal of the demonic tools: gold bathed in lava.', ['evil_drop'], 'opt'),
    ('bedrockium', 'Bedrockium', X + 'bedrockium_ingot', 'Compressed cobblestone taken to its end.', ['compressed'], 'opt'),
    ('ender_core', 'Ender Core', X + 'ender_core', 'The part the ender machines are built around.', None, 'main'),
    ('quarry', 'Ender Quarry', [X + 'ender_quarry', X + 'ender_marker*4'], 'Mines a marked area and leaves the ground whole: it replaces what it takes with dirt.', ['ender_core'], 'main'),
    ('quarry_up', 'Quarry Upgrades', [X + 'ender_quarry_upgrade_base', X + 'ender_quarry_speed_upgrade_i'], 'Speed, and the world hole upgrade that leaves no dirt behind.', ['quarry'], 'opt'),
    ('pump', 'Ender-Thermic Pump', X + 'ender_thermic_pump', 'Pumps lava from the Nether and replaces it with stone, so nothing flows and nothing lags.', ['ender_core'], 'opt'),
    ('bag', 'Golden Bag of Holding', X + 'golden_bag_of_holding', 'A double chest in your inventory.', None, 'opt'),
    ('glass', 'Odd Glass', [X + 'dark_glass', X + 'ethereal_glass'], 'Dark glass blocks light; ethereal glass lets players through and stops mobs.', None, 'opt'),
    ('evil_drop', 'Drop of Evil', X + 'drop_of_evil*4', 'Wither skeletons leave these behind. This pack also mixes one from soul sand, coal dust, blaze powder and lava.', ['enchanted'], 'main'),
    ('sigil', 'Division Sigil', X + 'devision_sigil', ['Found in loot chests, and the Wither drops one. This pack also crafts one from four obsidian, four gold ingots and an Eye of Ender, or assembles four from a nether star at EV.', 'Each Unstable Ingot uses one up.'], ['enchanted'], 'main'),
    ('unstable', 'Unstable Ingot', X + 'unstable_ingot', 'A sigil, an iron ingot and a diamond in a crafting grid.', ['sigil'], 'main'),
    ('healing_axe', 'Healing Axe', X + 'healing_axe', ['An unstable ingot and obsidian in an IV assembler.', 'It feeds you while you hold it, and heals what it hits instead of hurting it: you never need to eat again.'], ['unstable', 'iv/start'], 'main'),
])

page('logistics', '&9Moving Things', 'pipez:item_pipe', 45, 'Pipes, factory managers and computers',
     '&9&lMoving Things', 'pipez:item_pipe*8', [
         'GregTech pipes carry one thing each and care about pressure and heat. These do not.',
     ], ['steam/boiler'], [
    ('fluid_pipe', 'Fluid and Energy Pipes', ['pipez:fluid_pipe*8', 'pipez:energy_pipe*8'], 'Pipez: a pipe pulls from a side you set with the wrench and delivers to everything else it touches.', None),
    ('universal', 'Universal Pipe', 'pipez:universal_pipe*8', 'Items, fluids, gas and energy in one pipe.', ['fluid_pipe'], 'opt'),
    ('pipe_wrench', 'Pipe Wrench', 'pipez:wrench', 'Sneak-click a pipe end to make it extract.', None),
    ('upgrades', 'Pipe Upgrades', ['pipez:basic_upgrade', 'pipez:improved_upgrade'], 'Speed, and from the improved upgrade on, filters and redstone control.', ['pipe_wrench'], 'opt'),
    ('manager', 'Factory Manager', ['sfm:manager', 'sfm:cable*8', 'sfm:disk'], ['Super Factory Manager: one block, a few cables and a program on a disk that moves items, fluids and energy between everything the cables touch.', 'The program is text: INPUT FROM a, OUTPUT TO b, EVERY 20 TICKS.'], None, 'main'),
    ('labelgun', 'Label Gun', 'sfm:labelgun', 'Names the inventories your program talks about.', ['manager']),
    ('network_tool', 'Network Tool', 'sfm:network_tool', 'Shows what a manager is connected to.', ['manager'], 'opt'),
    ('computer', 'Computer', 'computercraft:computer_normal', 'CC: Tweaked: a computer you program in Lua. With a modem it reads and moves the contents of anything next to it.', None, 'main'),
    ('turtle', 'Turtle', 'computercraft:turtle_normal', 'A computer that moves, digs and places.', ['computer'], 'opt'),
    ('modem', 'Wired Modem', 'computercraft:wired_modem*2', 'Connects computers to each other and to inventories.', ['computer'], 'opt'),
    ('monitor', 'Monitor', 'computercraft:monitor_normal*4', 'A screen, as large as you build it.', ['computer'], 'opt'),
    ('adv_computer', 'Advanced Computer', 'computercraft:computer_advanced', 'Colour and mouse clicks.', ['computer'], 'opt'),
])


B = 'gtapexadditions:'
BG = 'lines/beamline.md'
page('beamline', '&bParticle Beams', B + 'large_hadron_collider', 46, 'Accelerators, the Target Chamber and the Large Hadron Collider',
     '&b&lParticle Beams', B + 'mu_metal_ingot*8', [
         'Ported from GT New Horizons. A beam is neither an item nor a fluid: it is sent once a second from a beam output hatch, straight ahead through beam pipes, into a beam input hatch.',
         'Everything here is shielded with mu-metal: permalloy (nickel, iron, molybdenum) mixed with copper and chromium, then blasted at 4,500 K.',
         '>This page starts at ZPM with the accelerators and ends at UIV with the collider.',
     ], ['zpm/start'], [
    # ---- shielding and transport
    ('casing', 'Shielded Accelerator Casing', B + 'shielded_accelerator_casing*16', 'A steel casing lined with lead and six dense mu-metal plates. Every machine on this page is built from it.', None, 'main', BG),
    ('glass', 'Shielded Accelerator Glass', B + 'shielded_accelerator_glass*8', 'Borosilicate glass cast round a mu-metal lattice.', ['casing']),
    ('capillary', 'Capillary Exchange', B + 'capillary_exchange*4', 'Tiny tungstensteel pipes that carry coolant. The hatches and the coolant casing need them.', None),
    ('pipe', 'Beam Pipe', B + 'beamline_pipe*8', ['Carries a beam in a straight line, up to 128 pipes between two hatches.', 'Beams cannot bend or cross. A pipe lying across the line stops it.'], None, 'main', BG),
    ('hatches', 'Beam Hatches', [B + 'beam_input_hatch', B + 'beam_output_hatch'], ['One sends, one receives, and they must face each other. Both are made on the Assembly Line.', '>Right-click a beam hatch with an empty hand to read the beam in it.'], ['pipe', 'capillary'], 'main', BG),
    # ---- making and accelerating
    ('source', 'Source Chamber', B + 'source_chamber', ['Turns a material into a beam: a tungsten rod into electrons, hydrogen into protons, uranium dust into alpha particles.', 'More voltage than the recipe needs gives a harder beam, never a faster one.'], ['hatches', 'casing'], 'main', 'multiblocks/source_chamber.md'),
    ('electrode', 'Electrode Casing', B + 'electrode_casing*16', 'Silver and gold: the plates that push the beam along.', ['casing']),
    ('coolant', 'Coolant Delivery Casing', B + 'coolant_delivery_casing*16', 'The accelerators run cold: liquid oxygen, liquid nitrogen or liquid helium, colder than 200 K. The gas comes back.', ['capillary']),
    ('linac', 'Linear Accelerator', B + 'linac', ['Raises a beam\'s energy. It can be 19 to 83 blocks long: longer and better powered means more energy, longer and warmer means less focus.', 'It drinks 1,000 L of coolant per block of length every second.'], ['source', 'electrode', 'coolant'], 'main', 'multiblocks/linac.md'),
    ('cavity', 'Niobium Cavity Casing', B + 'niobium_cavity_casing*16', 'A niobium frame filled with helium. The Synchrotron takes 64.', ['casing']),
    ('antenna', 'Antenna Casing', B + 'antenna_casing_t1*4', 'The Synchrotron\'s tier. All four must match. Tier 2 gives far harder light from the same beam.', ['cavity']),
    ('antenna2', 'Antenna Casing T2', B + 'antenna_casing_t2*4', 'Researched from the first. The same electrons give photons of a much higher energy.', ['antenna'], 'opt'),
    ('synchrotron', 'Synchrotron', B + 'synchrotron', ['A ring 36 blocks wide. Charged particles go in, photons come out.', 'Photon energy rises steeply with the beam\'s energy; the amount of photons rises with the square root of the power. It needs four energy hatches of one kind and 32,000 L of coolant a second.'], ['linac', 'antenna', 'coolant'], 'main', 'multiblocks/synchrotron.md'),
    # ---- target chamber
    ('holders', 'Focus and Target', [B + 'focus_holder', B + 'target_holder', B + 'focus_manipulation_casing*4', B + 'target_receptacle_casing*4'], 'The inside of the Target Chamber: the mask sits in the Focus Holder, the wafers in the Target Holder.', ['casing']),
    ('blank', 'Blank Mask', B + 'photomask_blank1', ['An iron-coated quartz plate, oxidised in an autoclave in a clean room.', 'Every mask starts as a blank. The better blanks (T2, T3 and crystal) are longer chains for the better chips.'], None),
    ('mask', 'Your First Mask', B + 'photomask_ilc', 'A blank engraved through a red lens. Its tooltip says which photons it needs and how many wafers it does.', ['blank']),
    ('target', 'Target Chamber', B + 'target_chamber', ['Masks in the front bus, wafers in the back bus, photons from the Synchrotron.', 'One Logic IC mask engraves 100 silicon wafers into 800. Better wafers give twice as much per tier.', '>Outputs come by the thousand: give it an ME output bus.'], ['synchrotron', 'holders', 'mask'], 'main', 'multiblocks/target_chamber.md'),
    ('blank2', 'T2 Blank Mask', B + 'photomask_blank2', 'Silicon grown on glass, coated with nitride, masked and etched. CPU, SoC and power IC masks are made from this one.', ['target'], 'opt'),
    ('cblank', 'Crystal Blank Mask', B + 'photomask_cblank', 'For crystal chips: crystal CPUs, lapotron chips and crystal SoCs, four for each chip put in.', ['blank2'], 'opt'),
    # ---- beam crafter and relays (UHV-UEV)
    ('filtered', 'Filtered Beam Output Hatch', B + 'beam_filtered_output_hatch', 'An output hatch with a switch for every particle. The Beam Splitter and the collider\'s modules use these.', ['hatches', 'uhv/start'], 'quest', BG),
    ('crafter', 'Beam Crafter', B + 'beam_crafter', ['Fills a buffer for every kind of particle from its two beam hatches and spends them on recipes. Energy and focus do not matter to it.', 'It starts a recipe on items and fluids alone, then waits for the particles, still drawing power.'], ['target', 'uhv/start'], 'main', 'multiblocks/beam_crafter.md'),
    ('unknown', 'Unknown Particle', B + 'unknown_particle', 'Hydrogen, 120 protons and 720 electrons: about one in five tries makes one. Liquid hydrogen with protons and muons does far better.', ['crafter']),
    ('liquid_hydrogen', 'Liquid Hydrogen', 'gtceu:liquid_hydrogen_bucket', 'Hydrogen crushed cold in the plasma forge.', ['unknown', 'uev/start'], 'opt'),
    ('containment', 'Containment Units', [B + 'stable_empty_containment_unit*16', B + 'stable_baryon_containment_unit'], 'An empty unit and the right two beams: protons and neutrons make a baryon unit, electrons a lepton unit.', ['crafter'], 'opt'),
    ('splitter', 'Beam Splitter', B + 'beam_splitter', 'Shares one beam between up to four filtered hatches. No power.', ['filtered'], 'opt', 'multiblocks/beam_splitter.md'),
    ('stabilizer', 'Beam Stabilizer', B + 'beam_stabilizer', 'Stores up to 100,000 particles and lets them out at the amount you set. No power.', ['crafter', 'uev/start'], 'opt', 'multiblocks/beam_stabilizer.md'),
    ('mirror', 'Beam Mirror', B + 'beam_mirror', 'Turns a beam upward, or back the way it came four blocks higher. It sets its own hatches the right way round.', ['crafter', 'uev/start'], 'opt', 'multiblocks/beam_mirror.md'),
    # ---- the collider (UEV-UIV)
    ('collider_casing', 'Collider Casing', B + 'collider_casing*64', ['32 at a time on the Assembly Line. The ring alone takes 5,664 of them.', '>Start early.'], ['cavity', 'uev/start'], 'main'),
    ('solenoid', 'Magnet Solenoids', B + 'superconducting_magnet_solenoid_uv*4', 'Four tiers, UV to UIV, each researched from the one before. Each module casing is made from four solenoids of its tier.', ['crafter']),
    ('cms', 'CMS Casing', B + 'cms_casing*8', ['The first module casing, made in the Beam Crafter from 6,000 electrons, UV solenoids and americium plasma.', 'A Source Chamber is enough for this one. The controller itself needs eight.'], ['solenoid'], 'main', BG),
    ('lhc', '&b&lLarge Hadron Collider', B + 'large_hadron_collider', [
        'A ring 109 blocks wide and 122 long. It takes one beam of charged particles and exactly one energy or laser hatch.',
        'Accelerator: each second is a cycle. Below the target energy a cycle adds energy; above it, it multiplies the amount by 1.3. A cycle costs 1 A of UV x the amount x (cycle number) squared, every tick.',
        'Collider: after the set cycles the beam collides with itself at twice its energy, and every module hatch gives one particle a second.',
        '&cThe input beam must not change during a run, and the power must not fail: either loses the beam in the ring.&r',
     ], ['collider_casing', 'cms', 'crafter', 'uiv/start'], 'hub', 'multiblocks/large_hadron_collider.md'),
    ('cms_module', 'The CMS Module', B + 'cms_casing*148', ['Electromagnetic: photons, muons, tau, protons, omega and the W boson.', 'Its tau are what the next casing is made of. A tau needs a collision of 1.78 GeV.'], ['lhc'], 'main', BG),
    ('atlas', 'The ATLAS Module', B + 'atlas_casing*160', ['Weak: the Z, W and Higgs bosons, the three neutrinos, eta, J/psi, upsilon and pions.', 'Each four casings take 1,800 tau. Its muon neutrinos make the next.'], ['cms_module'], 'main', BG),
    ('alice', 'The ALICE Module', B + 'alice_casing*158', ['Strong: neutrons, lambda, eta, J/psi, upsilon, pions and glueballs.', 'Each four casings take 900 muon neutrinos.'], ['atlas'], 'main', BG),
    ('lhcb', 'The LHCb Module', B + 'lhcb_casing*144', ['Gravity: the Higgs boson and the graviton.', 'Each four casings take 750 glueballs and 750 omega. A Higgs needs a collision of 125 GeV.'], ['alice'], 'main', BG),
    # ---- what it makes
    ('housing', 'Quark Catalyst Housing', B + 'quark_catalyst_housing', 'The shell of a quark releasing catalyst.', ['lhc'], 'quest'),
    ('quark', 'Quark Releasing Catalysts', [B + 'quark_creation_catalyst_up', B + 'quark_creation_catalyst_down'], 'A housing, a noble gas and two beams. Up and down take protons or neutrons with pions; charm, strange, bottom and top take the heavy mesons and the Higgs.', ['housing', 'atlas'], 'opt'),
    ('tesseract', 'Energised Tesseract', B + 'energised_tesseract', 'A Raw Tesseract charged with electron and tau neutrinos.', ['atlas'], 'opt'),
    ('pseudo_star', 'Pseudo Star', B + 'pseudo_star', 'A gravi star and raw star matter in the plasma forge. Sixty-four of them, gravitons and a Higgs turn Inactive Cosmic Solder into Boundless Cosmic Solder.', ['lhcb'], 'opt'),
])


BCG = 'multiblocks/bottled_chaos.md'
page('bottledchaos', '&dBottled Chaos', B + 'bottled_chaos', 47, 'Whole production chains in one machine',
     '&d&lBottled Chaos', B + 'bottled_chaos_machine_structure_module', [
         'Ported from Twist Space Technology. A route\'s raw input goes in, its product comes out, and every step in between happens inside, run by machines you packed into Structure Modules.',
         '>The controller\'s GUI has three extra tabs: Structure Modules, Packaging and Credentials.',
     ], ['zpm/start'], [
    ('module', 'Structure Module', B + 'bottled_chaos_machine_structure_module*4', ['A blank module. In the Packaging tab it takes a multiblock\'s controller and every block of its structure, and becomes that machine.', 'N controllers with N times the blocks make one module of N machines, which runs faster. JEI lists every machine\'s blocks under Bottled Chaos Packaging.'], None, 'main', BCG),
    ('frame', 'Credential Frame', B + 'bottled_chaos_credential_frame_1', ['A frame carries routes. Write them in the Credentials tab: pick routes, pay 64 of each new route\'s raw input (when it is an item) and circuits of its tier, press Write.', 'Each route has a capacity cost; bigger frames (4 up to 1024) are upgraded from the one below.'], None, 'main', BCG),
    ('hatch', 'Credential Hatch', B + 'bottled_chaos_credential_hatch', ['One processing group: it holds a written credential. The inputs right under it feed only that group.', 'Its GUI pauses the group and shows what it is doing.'], ['frame'], 'main', BCG),
    ('prototype', 'Recipe Chain Validation Prototype', B + 'bottled_chaos_prototype', ['The small Bottled Chaos: recipes up to UV, 3 groups (4 or 5 with a ZPM or UV Parallel Hatch), energy hatches up to 64A, one capacity segment.', '>JEI lists every route and its steps under Bottled Chaos Routes.'], ['module', 'hatch', 'uv/start'], 'main', 'multiblocks/bottled_chaos_prototype.md'),
    ('capacity', 'Capacity Blocks', B + 'bottled_chaos_capacity_block_1*8', ['Fill a capacity region with one tier to raise the capacity the groups share. Eight of a tier make eight of the next.'], ['prototype'], 'quest', BCG),
    ('chaos', '&d&lBottled Chaos', B + 'bottled_chaos', ['The full machine: up to 15 groups, 48 module slots and four capacity regions.', 'Its core (an Energy Sustainment Matrix and a Stabilisation Field Generator of one tier, UHV to OpV) sets the recipe tier; the shaft glass must match it.'], ['prototype', 'uhv/start'], 'hub', BCG),
    ('core2', 'Better Cores', [B + 'energy_sustainment_matrix_uev', B + 'bc_stabilisation_field_generator_uev'], 'Each core tier raises the machine one voltage tier. The OpV core runs every recipe.', ['chaos', 'uev/start'], 'main', BCG),
])
