"""Pages for the mods that had none. Each quest names an item; its last line says how this pack makes it and comes from the
game's own recipes (recipe_lines.json, written by make_recipe_lines.py), so it stays true when the pack's scripts change."""
import json, os
from fw import Chapter

PAGES = []
ITEMS = set()
try: LINES = json.load(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'recipe_lines.json')))
except FileNotFoundError: LINES = {}


def page(key, title, icon, order, subtitle, start_title, start_task, start_desc, start_deps, quests, start_extra=None):
    C = Chapter(key, title, icon, 'side', order, subtitle, None, None, xp_base=25)
    C.derive = False
    start_tasks = [start_task] if isinstance(start_task, str) else list(start_task)
    ITEMS.update(t.split('*')[0] for t in start_tasks)
    for it in (start_extra or {}).get('items', []): ITEMS.add(it.split('*')[0])
    C.q('start', start_title, start_tasks, start_desc, start_deps, kind='hub', **(start_extra or {}))
    for row in quests:
        k, title2, tasks, text, deps = row[:5]
        kind = row[5] if len(row) > 5 else 'quest'
        tasks = [tasks] if isinstance(tasks, str) else tasks
        desc = [text] if isinstance(text, str) else list(text)
        first = tasks[0].split('*')[0]
        ITEMS.update(t.split('*')[0] for t in tasks)
        if first in LINES: desc.append(LINES[first])
        extra = row[7] if len(row) > 7 else {}   # rewards: {'bag': 'lv', 'items': ['mod:item*4']}
        for it in extra.get('items', []): ITEMS.add(it.split('*')[0])
        C.q(k, title2, tasks, desc, deps or ['start'], kind=kind, guide=row[6] if len(row) > 6 else None, **extra)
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
page('storage', '&6Storing Everything', SS + 'controller', 42, 'Chests, barrels, backpacks and how to find things in them',
     '&6&lStoring Everything', 'minecraft:chest*4', [
         'Long before an ME network you will have a lot of chests, and a lot of time spent looking through them. This page is three mods that make that easier.',
         '&eIron Chests&r: bigger chests, upgraded where they stand. &eSophisticated Storage&r: chests and barrels that take upgrades and join into one searchable network. &eSophisticated Backpacks&r: a chest on your back that picks things up, feeds you and refills your hotbar.',
         '>Nothing here is needed for GregTech. Take what saves you time.',
     ], ['stone/begin'], [
    # ---- Iron Chests
    ('copper', 'Copper Chest', I + 'copper_chest', ['Iron Chests: the same chest, more rows. Copper ingots around a chest.', 'Each tier after this one is crafted around the chest before it, so nothing you build here is wasted.'], None, 'main', None, {'items': ['minecraft:chest*2']}),
    ('iron', 'Iron Chest', I + 'iron_chest', 'A copper chest wrapped in iron: room for six stacks of ore runs.', ['copper']),
    ('gold', 'Gold Chest', I + 'gold_chest', 'Gold ingots around an iron chest. Nine rows.', ['iron']),
    ('diamond', 'Diamond Chest', I + 'diamond_chest', 'The biggest of the plain chests.', ['gold']),
    ('crystal', 'Crystal and Obsidian Chests', [I + 'crystal_chest', I + 'obsidian_chest'], ['Two sideways steps from diamond. A crystal chest shows the items it holds through its glass; an obsidian chest does not break in an explosion.', 'Both need MV.'], ['diamond', 'mv/start'], 'opt'),
    ('upgrade', 'Chest Upgrades', [I + 'wood_to_copper_chest_upgrade', I + 'copper_to_iron_chest_upgrade'], ['Right-click a placed chest with an upgrade and it becomes the next tier, contents and all.', 'Much easier than emptying a full chest by hand.'], ['copper'], 'opt'),
    # ---- Sophisticated Storage
    ('ss_chest', 'Chests That Take Upgrades', [SS + 'chest', SS + 'barrel'], ['Sophisticated Storage: a wooden chest and barrel that hold what a vanilla chest holds, plus upgrade slots on the side of the window.', 'Upgrades are what make them worth it: more per slot, sorting by itself, crafting from what is inside. They also go up in tier like Iron Chests, contents and all.'], None, 'main', None, {'items': [SS + 'upgrade_base*2']}),
    ('ss_base', 'Upgrade Base', SS + 'upgrade_base*4', 'The blank every Sophisticated Storage upgrade is made from.', ['ss_chest']),
    ('ss_tier', 'Tier Upgrades', [SS + 'basic_to_iron_tier_upgrade'], ['Turns a chest, barrel or shulker box into a bigger one where it stands. Copper and iron at LV, gold at MV, diamond at HV, netherite at EV.', 'Each tier adds rows and upgrade slots.'], ['ss_chest']),
    ('ss_limited', 'Limited Barrels', [SS + 'limited_barrel_1', SS + 'limited_barrel_4'], ['A barrel with one, two, three or four big slots, and the item in each shown on its front. A wall of them is a wall of drawers: you see what is where without opening anything.'], ['ss_chest'], 'quest'),
    ('ss_stack', 'Stack Upgrades', SS + 'stack_upgrade_tier_1', ['Multiplies how much every slot holds. Tier 1 is LV and each tier after it is one voltage higher, up to Omega at IV.', 'One limited barrel with a few stack upgrades holds a whole ore line.'], ['ss_base', 'lv/start']),
    ('ss_compact', 'Compacting Upgrade', SS + 'compacting_upgrade', 'Turns nuggets into ingots and ingots into blocks as they arrive, so the storage holds nine times as much.', ['ss_base'], 'opt'),
    ('ss_void', 'Void Upgrade', SS + 'void_upgrade', 'Deletes what you tell it to: put it in the cobblestone barrel and it never fills up.', ['ss_base'], 'opt'),
    ('ss_hopper', 'Hopper Upgrade', SS + 'hopper_upgrade', 'The storage pulls items from the block above and pushes them to the block below by itself, filtered.', ['ss_base'], 'opt'),
    ('ss_crafting', 'Crafting Upgrade', SS + 'crafting_upgrade', 'A crafting grid inside the chest that takes from what the chest holds.', ['ss_base'], 'opt'),
    ('ss_smelting', 'Smelting Upgrades', [SS + 'smelting_upgrade', SS + 'auto_smelting_upgrade'], 'A furnace inside the chest. The auto version smelts what arrives and keeps the result.', ['ss_base'], 'opt'),
    ('ss_tape', 'Packing Tape', SS + 'packing_tape', ['Tape a full chest shut and break it: it drops as one item with everything still inside.', 'The easy way to move a storage room.'], ['ss_chest'], 'opt'),
    ('ss_shulker', 'Shulker Boxes', SS + 'shulker_box', 'A Sophisticated shulker box: it keeps its contents when broken, takes upgrades and goes up in tier like the chests.', ['ss_chest', 'worlds/end'], 'opt'),
    ('controller', 'Storage Controller', SS + 'controller', ['Every Sophisticated chest and barrel touching the controller, or touching one that does, becomes part of one network. Open the controller and you see all of it at once, searchable, and items you put in go where that item already is.', 'This is the pre-ME way to find things: a wall of barrels with a controller in the middle.'], ['ss_chest'], 'main', None, {'bag': 'lv'}),
    ('link', 'Storage Link', SS + 'storage_link', 'Connects storage that is not touching the network, from a few blocks away.', ['controller'], 'opt'),
    ('ss_io', 'Storage Input and Output', [SS + 'storage_input', SS + 'storage_output'], ['A pipe or conduit connected to an input puts items into the whole network; an output takes them out.', 'Feed your ore processing into one input instead of a dozen chests.'], ['controller']),
    ('ss_connector', 'Storage Connectors', SS + 'oak_storage_connector*4', 'Plain blocks that carry the network across a gap, made from any wood.', ['controller'], 'opt'),
    # ---- Sophisticated Backpacks
    ('backpack', 'Backpack', SB + 'backpack', ['Sophisticated Backpacks: a chest you wear. Press B to open it without taking it off, or place it on the ground.', 'Like the storage above, upgrades are the point. Every backpack tier adds rows and upgrade slots.'], None, 'main', None, {'items': [SB + 'upgrade_base*2']}),
    ('bp_base', 'Upgrade Base', SB + 'upgrade_base*4', 'The blank every backpack upgrade is made from.', ['backpack']),
    ('bp_copper', 'Copper and Iron Backpacks', [SB + 'copper_backpack', SB + 'iron_backpack'], 'The first two tiers: more rows and more upgrade slots each time, made from the backpack before.', ['backpack']),
    ('bp_gold', 'Gold Backpack', SB + 'gold_backpack', 'Bigger.', ['bp_copper']),
    ('bp_diamond', 'Diamond Backpack', SB + 'diamond_backpack', 'Bigger still.', ['bp_gold']),
    ('bp_netherite', 'Netherite Backpack', SB + 'netherite_backpack', 'The biggest backpack.', ['bp_diamond'], 'opt'),
    ('bp_pickup', 'Pickup and Magnet', [SB + 'pickup_upgrade', SB + 'magnet_upgrade'], ['Pickup puts what you walk over straight into the backpack, past a full inventory. Magnet pulls items from a few blocks away first.', 'Set a filter so only ore and drops go in.'], ['bp_base'], 'quest'),
    ('bp_feeding', 'Feeding Upgrade', SB + 'feeding_upgrade', 'Eats for you from the food in the backpack when you are hungry. Keep a stack of bread in it and stop thinking about food.', ['bp_base'], 'quest'),
    ('bp_refill', 'Refill and Restock', [SB + 'refill_upgrade', SB + 'restock_upgrade'], ['Refill keeps chosen hotbar slots topped up from the backpack: torches, blocks, food.', 'Restock fills the backpack from a chest when you open that chest.'], ['bp_base'], 'opt'),
    ('bp_crafting', 'Crafting Upgrade', SB + 'crafting_upgrade', 'A crafting grid inside the backpack.', ['bp_base'], 'opt'),
    ('bp_void', 'Void Upgrade', SB + 'void_upgrade', 'Deletes what you tell it to, so cobblestone and dirt never fill the bag on a mining trip.', ['bp_base'], 'opt'),
    ('bp_compacting', 'Compacting Upgrade', SB + 'compacting_upgrade', 'Packs nuggets into ingots and ingots into blocks as they come in.', ['bp_base'], 'opt'),
    ('bp_stack', 'Stack Upgrades', [SB + 'stack_upgrade_tier_1'], 'Multiplies how much every slot holds. Tier 1 at LV, one voltage up for each tier after.', ['bp_base', 'lv/start'], 'opt'),
    ('bp_tool', 'Tool Swapper', SB + 'tool_swapper_upgrade', 'Swaps the tool in your hand for the right one from the backpack when you start breaking a block.', ['bp_base'], 'opt'),
    ('bp_tank', 'Tank Upgrade', SB + 'tank_upgrade', 'A fluid tank in the backpack, filled and emptied with buckets or cells.', ['bp_base'], 'opt'),
    ('bp_everlasting', 'Everlasting Upgrade', SB + 'everlasting_upgrade', 'The backpack cannot be destroyed and never despawns: dropped in lava, it waits for you. EV.', ['bp_diamond', 'ev/start'], 'opt'),
    ('bp_inception', 'Inception Upgrade', SB + 'inception_upgrade', 'Backpacks inside backpacks, with the inner ones\' upgrades working too. EV.', ['bp_diamond', 'ev/start'], 'opt'),
], start_extra={'pick': 'pick_stone'})

W = 'waystones:'
page('travel', '&bGetting Around', W + 'waystone', 43, 'Waystones, anchors and other ways to save your legs',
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
    ('collector', 'Item Collector', 'itemcollectors:basic_collector', 'Pulls dropped items around it into the inventory it sits on.', None, 'opt'),
])

GA, BB, CH, CW, BG, SUP = 'gtnh_arch:', 'betterblockz:', 'chipped:', 'constructionwand:', 'buildinggadgets2:', 'supplementaries:'
page('building', '&6Master Builder', GA + 'sawbench', 43, 'Shapes, decorative blocks, variant workbenches and building tools',
     '&6&lMaster Builder', 'check', [
         'Nothing on this page is needed to progress. All of it is here to make a base worth looking at: shapes cut from any block, '
         'thousands of decorative blocks, workbenches full of variants and tools that place a whole wall at once.',
     ], ['stone/begin'], [
    # ---- shapes
    ('sawbench', '&6Sawbench', GA + 'sawbench', [
        '&eGTNH ArchitectureCraft Shapes&r. Put a stack of any block in the sawbench, pick a shape and take it out: roofs, slopes, '
        'curves, arches, windows, pillars and more, in the material you put in.'], None, 'main'),
    ('arch_tools', 'Hammer and Chisel', [GA + 'hammer', GA + 'chisel'],
     'The hammer turns a shape you have placed. Sneak and use the chisel on a Face Panel to take it off again.', ['sawbench'], 'quest'),
    ('glow_brush', 'Glow Brush', GA + 'glowbrush',
     'Brush a shape to turn the glow of its light pieces on or off, like the strips of a shape cut from a lamp block.', ['sawbench'], 'opt'),
    ('face_panel', 'Face Panels', GA + 'cladding*16',
     'On the sawbench\'s Other page: 16 panels from one block. Use a panel on a side of a flat shape to cover that side in another '
     'material. A panel cut from a light block makes that side glow.', ['sawbench'], 'opt'),
    # ---- decorative blocks
    ('bbz_core', '&bBlockZ Core', BB + 'blockz_core*4',
     '&eBetterBlockz&r: stone, cobblestone and smooth stone make a core, and a core with a vanilla block makes a BlockZ base: '
     'iron, copper, quartz, clay, lapis, ice and many more.', None, 'main'),
    ('bbz_cutter', 'Stonecutter Families', ['minecraft:stonecutter', BB + 'synthalloy_blockz_0*16'],
     'Every BlockZ base goes in a stonecutter and comes out as its whole family: tiles, panels, pillars and trims. Synth Alloy is a '
     'core, iron and quartz.', ['bbz_core'], 'quest'),
    ('bbz_aurora', 'BlockZ Aurora', BB + 'aurora_blockz*8',
     'A core, glass and white dye. Aurora is the start of the clean white families: Agon, Zoea and tinted glass.', ['bbz_core'], 'opt'),
    ('cyberlight', 'Cyber Lights', BB + 'cyberlight_blockz_0*8',
     'Light blocks in every colour, and a rainbow one. Shapes cut from them on the sawbench glow on their light pieces.',
     ['bbz_core'], 'quest'),
    ('chipped', '&aChipped Workbenches', [CH + 'mason_table', CH + 'carpenters_table'],
     '&eChipped&r: put a block in and pick from dozens of looks for it. The mason table does stone, the carpenter\'s table wood.',
     None, 'main'),
    ('chipped_all', 'Every Workbench', [CH + 'botanist_workbench', CH + 'glassblower', CH + 'loom_table', CH + 'alchemy_bench',
                                        CH + 'tinkering_table'],
     'The botanist workbench for plants, the glassblower for glass, the loom table for wool and carpets; the alchemy bench and '
     'tinkering table cover the rest.', ['chipped'], 'opt'),
    ('quark', 'Quark Blocks', ['quark:oak_vertical_slab*4', 'quark:framed_glass*8'],
     '&eQuark&r adds vertical slabs for nearly every block, framed glass, shingles and new kinds of stone.', None, 'opt'),
    ('supp_decor', 'Signs, Planters and Flags', [SUP + 'sign_post_oak', SUP + 'planter', SUP + 'flag_white'],
     '&eSupplementaries&r: sign posts that point the way, planters, flags, sconces and timber frames.', None, 'opt'),
    ('suppsq', 'Plaques and Item Shelves', ['suppsquared:iron_plaque', SUP + 'item_shelf'],
     '&eSupplementaries Squared&r adds plaques to write on, item shelves in more woods, and wattle and daub.', ['supp_decor'], 'opt'),
    ('bwg_woods', 'New Woods', ['biomeswevegone:aspen_planks*16', 'biomeswevegone:redwood_planks*16'],
     '&eOh The Biomes We\'ve Gone&r grows trees vanilla does not have, aspen, redwood, maple, mahogany and more, each with a full '
     'set of wood blocks.', None, 'opt'),
    ('gt_decor', 'GregTech Lamps and Concrete', ['gtceu:white_lamp*4', 'gtceu:light_concrete*16'],
     'GregTech has lamps in 16 colours, with and without a border, and concrete and marble in bricks, tiles and polished forms.',
     None, 'opt'),
    ('catwalks', 'Catwalks', ['ags_catwalks:catwalk_floor_metal*8', 'ags_catwalks:railing_lane_metal*8'],
     'Metal floors, stairs and railings for walkways around big machines.', None, 'opt'),
    ('secret_rooms', 'Secret Rooms', ['secretroomsmod:camouflage_paste', 'secretroomsmod:one_way_glass'],
     'Blocks that look like other blocks: camouflage paste hides doors and switches in a wall, one-way glass looks like stone from '
     'outside. True vision goggles show what is fake.', None, 'opt'),
    # ---- tools that place for you (the same assembler tiers as on the tier pages)
    ('wand', '&eConstruction Wand', CW + 'stone_wand',
     'Use it on a wall and it adds a row of the same block from your inventory. Better wands place more at once.', None, 'main'),
    ('wand_better', 'Diamond and Infinity Wands', CW + 'diamond_wand',
     'LV, in the assembler. The infinity wand, made with a nether star, never breaks.', ['wand', 'lv/start'], 'opt'),
    ('wand_cores', 'Wand Cores', [CW + 'core_angel', CW + 'core_destruction', CW + 'core_exchange'],
     'MV. A core changes what a wand does: angel places blocks in mid-air, destruction takes a wall away, exchange swaps blocks.',
     ['wand_better', 'mv/start'], 'opt'),
    ('gadget', 'Building and Exchanging Gadgets', [BG + 'gadget_building', BG + 'gadget_exchanging'],
     'HV. The building gadget places walls, floors and stairs of a block in one click; the exchanging gadget swaps the blocks of '
     'a wall for others.', ['wand', 'hv/start'], 'quest'),
    ('destruction', 'Destruction Gadget', BG + 'gadget_destruction', 'HV. Clears a box of blocks in front of you.', ['gadget'], 'opt'),
    ('copy', 'Copy-Paste and Templates', [BG + 'gadget_copy_paste', BG + 'template_manager'],
     'EV. Copy a build and paste it somewhere else; the template manager keeps copies as templates to reuse and share.',
     ['gadget', 'ev/start'], 'quest'),
    ('forgematica', 'Schematics', 'check',
     '&eForgematica&r (Litematica for Forge) shows a schematic as a see-through hologram to build from, block by block. Press &eM&r '
     'for its menu.', None, 'tip'),
    ('carry', 'Carry It', 'check',
     '&eCarry On&r: sneak and use an empty hand on a chest or an animal to pick it up, contents and all.', None, 'tip'),
])

X = 'extrautilitiesreborn:'; F = 'ironfurnaces:'; CY = 'cyclic:'
page('exu', '&eUtilities', X + 'angel_block', 44, 'Extra Utilities, Cyclic and Iron Furnaces: small machines and odd blocks',
     '&e&lUtilities', X + 'enchanted_ingot*4', [
         'Extra Utilities Reborn is a drawer of small things: a block you can place in mid-air, spikes that kill like a player, drums that carry a lake, and a few tools made of a metal that does not want to exist.',
         'In this pack its generators, quarry and block breakers are gone (GregTech does that work), and its metals are made in GregTech machines as well as the mod\'s own ways.',
         'Further down: &eCyclic&r (its machines, cables, charms and farm blocks; its generators are gone, GregTech powers it) and &eIron Furnaces&r.',
         'Start with its bright metal: the Enchanted Ingot, gold soaked in lapis. The mod makes it in its own Enchanter; here an MV alloy smelter makes it from a gold ingot and four lapis dust.',
     ], ['mv/start'], [
    # ---- the angel line
    ('feather', 'Golden Feather', X + 'golden_feather', ['A feather dipped in gold in an HV assembler. Every flying thing on this page starts with it.'], ['hv/start'], 'quest'),
    ('angel', 'Angel Block', X + 'angel_block*4', ['Place it anywhere, even in thin air. Break it and it goes straight back into your inventory.', 'The first block of every sky base, every bridge over the void and every scaffold you would rather not build. EV.'], ['feather', 'ev/start'], 'main', None, {'bag': 'ev'}),
    ('wing', 'Chicken Wing Ring', X + 'chicken_wing_ring', 'A golden feather, an enchanted ingot and a redstone crystal: you move faster while you carry it. HV.', ['feather'], 'quest'),
    ('wing2', 'Advanced Chicken Wing Ring', X + 'advanced_chicken_wing_ring', ['The ring again, with gold and evil infused iron. Faster still, and you take no fall damage.', 'It is also the heart of the Angel Ring, which lets you fly.'], ['wing', 'evil'], 'main'),
    # ---- metals
    ('evil_drop', 'Drop of Evil', X + 'drop_of_evil*4', ['One wither skeleton in ten drops one. In bulk, mix soul sand, coal dust, blaze powder and lava in an HV mixer.'], ['worlds/nether'], 'quest'),
    ('evil', 'Evil Infused Iron', X + 'evil_infused_iron_ingot*4', ['The dark metal of this page. The mod\'s Enchanter wants eight iron and a nether star for one; an MV alloy smelter takes an iron ingot and a drop of evil.'], ['evil_drop'], 'quest'),
    ('demon', 'Demon Ingot', X + 'demon_ingot*4', 'Gold bathed in lava in an HV chemical bath.', ['evil_drop'], 'opt'),
    # ---- the unstable ingot
    ('sigil', 'Division Sigil', X + 'devision_sigil', ['The Wither and the Ender Dragon drop one, and loot chests hold them. Obsidian, gold and an eye of ender craft another; four at a time come from a nether star in an EV assembler.', 'Each Unstable Ingot uses one up.'], None, 'main'),
    ('unstable', 'Unstable Ingot', X + 'unstable_ingot', ['A sigil, an iron ingot and a diamond in a crafting grid.', 'It is the material of the tools below. In the original mod it explodes if you take too long; here it keeps.'], ['sigil'], 'main', None, {'bag': 'mv'}),
    ('unstable_nugget', 'Unstable Nuggets', X + 'unstable_nugget*4', 'A cheaper way in: gold nugget, sigil and diamond in an MV assembler.', ['sigil'], 'opt'),
    ('erosion', 'Erosion Shovel and Destruction Pickaxe', [X + 'erosion_shovel', X + 'destruction_pickaxe'], ['Two unstable tools for clearing ground, one for soil and sand, one for stone.', 'IV assembler, an unstable ingot and obsidian each.'], ['unstable', 'iv/start'], 'opt'),
    ('etheric', 'Etheric Sword', X + 'etheric_sword', 'A sword that hits through armour. IV.', ['unstable', 'iv/start'], 'opt'),
    ('healing_axe', 'Healing Axe', X + 'healing_axe', ['An unstable ingot and obsidian in an IV assembler.', 'It feeds you while you hold it, and heals what it hits instead of hurting it: you never need to eat again.'], ['unstable', 'iv/start'], 'main'),
    ('reversing', 'Reversing Hoe', X + 'reversing_hoe', 'An unstable hoe that turns blocks back into what they were before. MV assembler.', ['unstable'], 'opt'),
    ('shears', 'Precision Shears', X + 'precision_shears', 'Shears for taking blocks whole. An unstable ingot and an angel block in an IV assembler.', ['unstable', 'angel', 'iv/start'], 'opt'),
    ('kikoku', 'Kikoku', X + 'kikoku', 'A sword built from an etheric sword, diamond spikes, netherite and four nether stars. The strongest blade Extra Utilities has.', ['etheric', 'diamond_spikes'], 'opt'),
    # ---- spikes and mobs
    ('spikes', 'Spikes', X + 'iron_spikes*8', ['Swords set in a block: mobs that walk on them take damage. Wood, stone, iron, gold and diamond, each harsher than the last.', 'The floor of a mob farm.'], None, 'quest'),
    ('diamond_spikes', 'Diamond Spikes', X + 'diamond_spikes*4', 'They kill as a player would, so mobs drop everything they would drop for you, experience included. EV.', ['spikes', 'ev/start'], 'opt'),
    # ---- fluids and trash
    ('drum', 'Drums', [X + 'stone_drum', X + 'iron_drum'], ['A tank that keeps its fluid when you pick it up. Fill it at a lake, carry it home.', 'A stone drum holds 16 buckets, an iron one 256 and a reinforced one 4,096. EV assembler.'], ['ev/start'], 'quest'),
    ('reinforced_drum', 'Reinforced Drum', X + 'reinforced_drum', 'An iron drum, a diamond and a pressure plate: 4,096 buckets in one block you can carry.', ['drum'], 'opt'),
    ('trash', 'Trash Cans', [X + 'trash_can', X + 'fluid_trash_can', X + 'energy_trash_can'], ['Voids whatever is piped or pushed into it: items, fluids or energy.', 'Every overflow line wants one at the end: a full output that has nowhere to go stops the machine behind it. HV.'], ['hv/start'], 'quest', None, {'bag': 'hv'}),
    # ---- small helpers
    ('clock', 'Redstone Clock', X + 'redstone_clock', 'A redstone clock in one block. MV.', None, 'opt'),
    ('sorting', 'Sorting Machine', X + 'sorting_machine', 'Sorts the items it is given by their tags. MV assembler: cobblestone, a chest and a redstone crystal.', None, 'opt'),
    ('chandelier', 'Chandelier', X + 'chandelier', 'Gold, a diamond and three torches: a light for a big hall.', None, 'opt'),
    ('enchanter', 'Enchanter', X + 'enchanter', ['The mod\'s own machine for its metals: enchanted ingots, evil infused iron, magical wood. Its tooltip on each item says what it takes.', 'It needs a Machine Block (HV) and is made in an EV assembler.'], ['ev/start'], 'opt'),
    # ---- glass
    ('glass', 'Odd Glass', [X + 'dark_glass', X + 'ethereal_glass'], ['Dark glass lets no light through. Ethereal glass is solid to mobs and lets players walk through it.', 'Eight glass round black dye or moon stone.'], None, 'quest'),
    ('ineffable', 'Ineffable Glass', X + 'ineffable_glass*4', 'Four ethereal glass make four of these: more of the ethereal kind, for builders.', ['glass'], 'opt'),
    ('bag', 'Golden Bag of Holding', X + 'golden_bag_of_holding', 'A double chest in your inventory. EV.', ['ev/start'], 'opt'),
    # ---- Iron Furnaces (copper, iron and gold by hand; the rest gated)
    ('furnace', 'Iron Furnaces', [F + 'copper_furnace', F + 'iron_furnace'], ['&eIron Furnaces&r: faster furnaces, each tier crafted around the one before. Copper, iron and gold are crafted by hand, so they help from the Steam Age on.', 'A furnace still beats a GregTech machine for food and the odd smelt.'], ['steam/boiler'], 'main', None, {'items': ['minecraft:coal*16']}),
    ('furnace2', 'Gold and Diamond Furnaces', [F + 'gold_furnace', F + 'diamond_furnace'], 'Faster again. Diamond and emerald need an LV assembler.', ['furnace'], 'opt'),
    ('furnace_aug', 'Augments', [F + 'augment_speed', F + 'augment_blasting'], ['An augment goes in a furnace\'s side slot: speed, fuel efficiency, blasting, smoking or factory (several items at once).', 'The generator augment is not in this pack.'], ['furnace'], 'opt'),
    ('furnace3', 'Crystal, Obsidian and Netherite', [F + 'crystal_furnace', F + 'netherite_furnace'], 'The MV furnaces.', ['furnace2', 'mv/start'], 'opt'),
    ('rainbow', 'Rainbow Furnace', F + 'million_furnace', 'HV: a netherite furnace in a ring of coloured glass becomes the rainbow core, and the core and its plating the fastest furnace of all.', ['furnace3', 'hv/start'], 'opt'),
    # ---- Cyclic (MV; machines HV; generators removed)
    ('cyclic', 'Cyclic Cables', [CY + 'item_pipe*8', CY + 'fluid_pipe*8', CY + 'cable_wrench'], ['&eCyclic&r is a box of everyday machines. Its cables are MV: item, fluid and energy.', 'Right-click a cable with the wrench to make it pull (extraction, with a filter screen); sneak-click to block it.'], None, 'main', None, {'bag': 'mv'}),
    ('cy_energy', 'Energy Cable and Battery', [CY + 'energy_pipe*8', CY + 'battery'], 'Cyclic machines run on Forge Energy. Its generators are not in this pack: feed them from GregTech power.', ['cyclic'], 'quest'),
    ('cy_bag', 'Storage Bag', CY + 'storage_bag', 'A bag you open in your hand. It can pick items up, refill your hotbar and deposit into chests.', ['cyclic'], 'opt'),
    ('cy_gloves', 'Climbing Gloves and Flippers', [CY + 'glove_climb', CY + 'flippers'], 'Climb any wall as if it were a ladder; swim faster. Both fit an accessory slot.', ['cyclic'], 'opt'),
    ('cy_farm', 'Sprinkler and Rich Soil', [CY + 'sprinkler', CY + 'soil'], ['A sprinkler with water inside makes nearby crops grow faster. Rich soil keeps farmland around it wet without any water.', 'Terra preta under farmland does the sprinkler\'s job without the particles.'], ['cyclic'], 'opt'),
    ('cy_tank', 'Tank and Cask', [CY + 'tank', CY + 'cask'], 'The tank holds 64 buckets of one fluid, the cask less. Buckets, cells and pipes all work on them.', ['cyclic'], 'opt'),
    ('cy_machines', 'Melter and Solidifier', [CY + 'melter', CY + 'solidifier'], 'Cyclic\'s own recipe machines: one melts items into fluids, the other sets fluids into items. A few of its items are only made here.', ['cy_energy'], 'opt'),
    ('cy_crafter', 'Crafting Machine', CY + 'crafter', ['HV. Set a 3x3 recipe and it crafts as many as its inputs allow, with pipes or conduits feeding it.', 'For crafting-table recipes you want made without AE2.'], ['cy_energy', 'hv/start'], 'main', None, {'bag': 'hv'}),
    ('cy_farmers', 'Harvester and Forester', [CY + 'harvester', CY + 'forester'], 'HV. The harvester breaks and replants ripe crops in front of it; the forester plants saplings and fells the trees.', ['cy_crafter'], 'opt'),
    ('cy_user', 'Item User and Block Placer', [CY + 'user', CY + 'placer'], 'HV. One right-clicks the block in front of it with any item you give it; the other places blocks from its inventory.', ['cy_crafter'], 'opt'),
    ('cy_collector', 'Item and Fluid Collectors', [CY + 'collector', CY + 'collector_fluid'], 'HV. Pick up dropped items around them, or draw fluid from the area in front.', ['cy_crafter'], 'opt'),
    ('cy_anvil', 'Powered Anvil and Disenchanter', [CY + 'anvil', CY + 'disenchanter'], 'HV. The powered anvil repairs gear with energy. The disenchanter moves enchantments onto books, one at a time.', ['cy_crafter'], 'opt'),
    ('cy_xp', 'Experience Pylon', CY + 'experience_pylon', 'HV. Collects experience orbs around it, and from players who crouch on it, as fluid.', ['cy_crafter'], 'opt'),
    ('cy_wireless', 'Wireless Redstone', [CY + 'wireless_transmitter', CY + 'wireless_receiver'], 'HV. A redstone signal from one point to another, no wire between.', ['cy_crafter'], 'opt'),
    ('cy_charms', 'Charms', [CY + 'charm_void', CY + 'charm_fire'], ['HV. Charms work from your inventory or an accessory slot: the void charm saves you from falling out of the world, the fire charm guards against fire and lava, and others stop fall damage, drowning, poison or wither.'], ['cyclic', 'hv/start'], 'quest'),
    ('cy_talisman', 'Charm Talisman', CY + 'charm_ultimate', 'EV. Four charms in one: poison, wither, fire, lava and void protection.', ['cy_charms', 'ev/start'], 'opt'),
    ('cy_heart', 'Heart Container', CY + 'heart', ['An extra heart for good. In this pack an empty heart container is filled in a GregTech machine (HV).'], ['cyclic', 'hv/start'], 'quest'),
    ('cy_net', 'Monster Ball', CY + 'magic_net', 'Throw it at a creature to catch it; right-click a block to let it out again.', ['cyclic'], 'opt'),
], start_extra={'items': ['gtceu:lapis_dust*16']})

E = 'enderio:'; AP = 'advancedperipherals:'; CC = 'computercraft:'
page('logistics', '&9Moving Things', E + 'item_conduit', 45, 'Ender IO conduits, factory managers and computers',
     '&9&lMoving Things', E + 'conduit_binder_composite*8', [
         'GregTech pipes carry one thing each, and care about pressure, heat and what flows through them. For moving things around a base there is a lighter way: &eEnder IO&r conduits. Different kinds share one block, so an item line, a fluid line and a redstone line can run side by side through a single wall.',
         'Every conduit starts with conduit binder. Craft the composite from gravel, sand and clay, then smelt it.',
         '>Further on: &eSuper Factory Manager&r, which runs a whole factory from one block and a short program, and &eCC: Tweaked&r computers.',
     ], ['steam/boiler'], [
    # ---- Ender IO: the first conduits (Steam Age)
    ('binder', 'Conduit Binder', E + 'conduit_binder*16', ['Smelt the composite in any furnace. Every conduit is three binder above, three below, and the conduit\'s own material in the middle row.', 'Make a stack: you will use a lot of it.'], None, 'quest', None, {'items': [E + 'conduit_binder_composite*16']}),
    ('grains', 'Grains of Infinity', E + 'grains_of_infinity*4', ['Set fire to bedrock in the Overworld. When the fire goes out it leaves a pinch of grains of infinity half the time.', 'A flint and steel at the bottom of the world and a little patience.'], None, 'quest', None, {'items': ['minecraft:flint_and_steel']}),
    ('primitive', 'Primitive Alloy Smelter', E + 'primitive_alloy_smelter', ['Three furnaces, deepslate and grains of infinity. It burns fuel like a furnace and makes Ender IO\'s alloys with no power at all, one at a time.', 'The powered Alloy Smelter comes at MV. Until then this one makes every alloy on this page.'], ['grains'], 'main', None, {'bag': 'steam'}),
    ('pulsating', 'Pulsating Alloy', E + 'pulsating_alloy_ingot*2', 'An iron ingot and an ender pearl in the alloy smelter. Break the ingots into nuggets: the item conduit takes nuggets, not ingots.', ['primitive'], 'quest', None, {'items': ['minecraft:ender_pearl*4']}),
    ('item_conduit', 'Item Conduits', E + 'item_conduit*16', [
        'Six binder and three pulsating alloy nuggets make eight. Conduits join up as you place them, and every side that touches a block gets its own settings.',
        'Right-click a connection to set it: extract pulls items out of that block, insert puts them in. Give a line its own channel colour and two lines can share the same conduits without mixing.',
        '>An extracting side moves a few items at a time. The speed upgrades below make it faster.',
     ], ['binder', 'pulsating'], 'main', None, {'bag': 'steam'}),
    ('filters', 'Item Filters', [E + 'basic_item_filter', E + 'advanced_item_filter'], ['A filter goes in a connection\'s filter slot and decides which items pass. The basic one is paper around a hopper.', 'The advanced one (LV assembler) holds more items and has more ways to match.'], ['item_conduit'], 'opt'),
    ('upgrades', 'Extraction Speed Upgrades', [E + 'extraction_speed_upgrade_1', E + 'extraction_speed_upgrade_2'], 'Each tier moves more items per operation from an extracting side. Tier 1 is LV, Tier 2 MV, Tier 3 HV and Tier 4 EV, all in the assembler.', ['item_conduit', 'lv/start'], 'opt'),
    ('probe', 'Conduit Probe', E + 'conduit_probe', 'Two modes: probe shows what a conduit is doing, copy/paste copies one connection\'s settings onto others. Set up one furnace line, then paste it onto the rest.', ['item_conduit'], 'opt'),
    ('clear_glass', 'Clear Glass', E + 'clear_glass*8', 'Plain glass run through the alloy smelter. It is the middle row of the fluid conduit, and a clean glass for building.', ['primitive'], 'quest'),
    ('fluid_conduit', 'Fluid Conduits', E + 'fluid_conduit*16', ['Binder and clear glass. A plain fluid conduit locks to the first fluid it carries (its menu can reset it), so give each fluid its own line.', 'For a boiler or an early steam line it is lighter than bronze pipe. For big flows GregTech pipes still win.'], ['binder', 'clear_glass'], 'main', None, {'bag': 'steam'}),
    ('pressurized', 'Pressurized Fluid Conduit', E + 'pressurized_fluid_conduit*8', 'Several times the flow of the plain conduit. MV assembler.', ['fluid_conduit', 'mv/start'], 'opt'),
    ('ender_fluid', 'Ender Fluid Conduit', E + 'ender_fluid_conduit*8', 'The fastest fluid conduit, and the one that keeps different fluids apart on their own channels. HV assembler.', ['pressurized', 'hv/start'], 'opt'),
    # ---- silicon and the LV conduits
    ('silicon', 'Silicon', 'gtceu:silicon_dust*8', ['Copper alloy and redstone alloy both need silicon. Ender IO grinds it from sand in its SAG Mill, an MV machine here, but in this pack GregTech\'s silicon dust counts too.', 'At LV it comes as a byproduct: centrifuge purified asbestos or fuller\'s earth dust.'], ['primitive', 'lv/start'], 'quest'),
    ('alloys', 'Copper Alloy and Redstone Alloy', [E + 'copper_alloy_ingot*4', E + 'redstone_alloy_ingot*4'], 'Copper with silicon, and redstone with silicon, in the alloy smelter. Copper alloy goes on into conductive alloy and the Yeta Wrench; redstone alloy makes redstone conduits.', ['silicon'], 'quest'),
    ('wrench', 'Yeta Wrench', E + 'yeta_wrench', 'Copper alloy and a stone compound gear. It turns Ender IO machines, and takes conduits and machines down when you sneak.', ['alloys'], 'quest'),
    ('redstone_conduit', 'Redstone Conduits', E + 'redstone_conduit*16', ['Binder and redstone alloy. A signal that goes in at one end comes out wherever the conduit runs, on sixteen colour channels, in the same block as your items.', 'One lever for a whole row of machines.'], ['alloys', 'binder'], 'quest'),
    ('conductive', 'Conductive Alloy', E + 'conductive_alloy_ingot*4', 'Copper alloy, iron and redstone in the alloy smelter.', ['alloys'], 'quest'),
    ('energy_conduit', 'Energy Conduits', E + 'energy_conduit*16', ['Binder and conductive alloy, in an LV assembler. It carries Forge Energy: power for Ender IO machines and other mods\' blocks.', 'GregTech machines still want GregTech cables.'], ['conductive', 'lv/start'], 'quest', None, {'bag': 'lv'}),
    ('me_conduit', 'ME Conduit', E + 'me_conduit*3', 'Binder and AE2 covered cable: an ME network line that fits inside a conduit block with everything else.', ['item_conduit', 'ae2/start'], 'opt'),
    # ---- Ender IO machines (MV)
    ('capacitor', 'Basic Capacitor', E + 'basic_capacitor*2', ['Every Ender IO machine has a capacitor slot. A better capacitor makes the machine faster and lets it hold more energy.', 'The basic one is LV, the Double Layer MV, the Octadic HV.'], ['lv/start'], 'quest'),
    ('chassis', 'Void Chassis', E + 'void_chassis', 'The frame every Ender IO machine is built on. MV assembler.', ['primitive', 'mv/start'], 'quest'),
    ('alloy_smelter', 'Alloy Smelter', E + 'alloy_smelter', ['The powered alloy smelter: much faster than the primitive one, and it never needs fuel.', 'Feed it with an energy conduit, or straight from GregTech power.'], ['chassis', 'capacitor'], 'main', None, {'bag': 'mv'}),
    ('sag_mill', 'SAG Mill', E + 'sag_mill', 'Ender IO\'s grinder. It makes silicon from sand and clay, and gives more with grinding balls in its slot.', ['chassis', 'capacitor'], 'opt'),
    ('capacitors2', 'Better Capacitors', [E + 'double_layer_capacitor', E + 'octadic_capacitor'], 'Swap the capacitor in a machine for one of these and it runs faster. Double Layer at MV, Octadic at HV.', ['capacitor', 'hv/start'], 'opt'),
    ('capacitor_bank', 'Capacitor Bank', E + 'basic_capacitor_bank', 'Stores Forge Energy. Banks placed next to each other join into one big bank.', ['capacitor'], 'opt'),
    ('vacuum', 'Vacuum Chest', E + 'vacuum_chest', 'Pulls dropped items around it into itself. A filter decides which.', ['chassis'], 'opt'),
    # ---- Super Factory Manager (LV)
    ('manager', 'Factory Manager', ['sfm:manager', 'sfm:cable*16', 'sfm:disk'], [
        '&eSuper Factory Manager&r: one block, cables to everything it should reach, and a program on a disk. The program moves items, fluids and energy between any inventories the cables touch, on a timer you choose.',
        'The program is a few lines of text, typed in the manager:',
        '&7EVERY 20 TICKS DO',
        '&7  INPUT FROM furnaces',
        '&7  OUTPUT TO chest',
        '&7END',
        '>"furnaces" and "chest" are labels you put on blocks with the Label Gun.',
     ], ['start', 'lv/start'], 'main', None, {'bag': 'lv'}),
    ('labelgun', 'Label Gun', 'sfm:labelgun', 'Type a label in the gun, then click blocks to tag them. Every block with one label counts as one group, so twenty furnaces are "furnaces" and one line of the program feeds them all.', ['manager']),
    ('network_tool', 'Network Tool', 'sfm:network_tool', 'Shows what a manager\'s cables reach, and the labels on what they touch.', ['manager'], 'opt'),
    ('fancy', 'Fancy and Tough Cable', ['sfm:fancy_cable*8', 'sfm:tough_cable*8'], 'Fancy cable is the same cable drawn with its connections. Tough cable is cable set in obsidian, in an MV assembler.', ['manager'], 'opt'),
    # ---- CC: Tweaked
    ('computer', 'Computer', CC + 'computer_normal', [
        '&eCC: Tweaked&r: a computer you program in Lua. Type "help" to start, "edit name" to write a program and "name" to run it.',
        'With modems it reaches the inventories around it and moves their contents: a sorting system, a stock screen, an alarm when a tank runs low.',
     ], None, 'main', None, {'items': ['minecraft:redstone*16']}),
    ('disk', 'Disk Drive', [CC + 'disk_drive', CC + 'disk'], 'Floppy disks carry programs from one computer to another. A program named "startup" on a disk runs when the computer boots.', ['computer']),
    ('modem', 'Wired Modems', [CC + 'wired_modem_full*2', CC + 'cable*16'], ['Put a full-block modem against an inventory, run networking cable back to the computer and right-click the modem to connect it.', 'The inventory then shows up as a peripheral: the computer can list it and move items in and out.'], ['computer']),
    ('monitor', 'Monitor', CC + 'monitor_normal*4', 'Monitors placed together become one big screen. Advanced monitors show colour and take clicks.', ['computer'], 'opt'),
    ('adv_computer', 'Advanced Computer', CC + 'computer_advanced', 'Colour, and mouse clicks on its screen.', ['computer'], 'opt'),
    ('turtle', 'Turtle', CC + 'turtle_normal', 'A computer that moves, digs, places and fights. Craft it with a tool to give it that tool: a diamond pickaxe makes a mining turtle.', ['computer'], 'opt'),
    ('wireless', 'Wireless Modems', [CC + 'wireless_modem_normal', CC + 'wireless_modem_advanced'], 'Computers talk to each other through the air. The ordinary one has a range; the Ender Modem reaches everywhere, across dimensions.', ['computer'], 'opt'),
    ('pocket', 'Pocket Computer', CC + 'pocket_computer_normal', 'A computer in your inventory. With a wireless modem it talks to the computers at home.', ['wireless'], 'opt'),
    # ---- Advanced Peripherals and Tom's Peripherals
    ('casing', 'Peripheral Casing', AP + 'peripheral_casing', '&eAdvanced Peripherals&r: iron, bars and a block of redstone. Every block of that mod is built on it, and each one gives a computer something new to read or do.', ['computer']),
    ('inv_manager', 'Inventory Manager', AP + 'inventory_manager', 'Reads and changes a player\'s inventory. Put a Memory Card bound to you inside it.', ['casing'], 'opt'),
    ('me_bridge', 'ME Bridge', AP + 'me_bridge', 'Lets a computer read your ME network: list items, export them and start crafting jobs.', ['casing', 'ae2/start'], 'opt'),
    ('detectors', 'Energy and Player Detectors', [AP + 'energy_detector', AP + 'player_detector'], 'One measures the energy flowing through it; the other tells a computer who is nearby.', ['casing'], 'opt'),
    ('chat_box', 'Chat Box', AP + 'chat_box', 'Sends chat messages from a program and reads what players type.', ['casing'], 'opt'),
    ('geo_scanner', 'Geo Scanner', AP + 'geo_scanner', 'Lists the blocks around it, ores included.', ['casing'], 'opt'),
    ('gpu', 'GPU and Monitors', ['toms_peripherals:gpu', 'toms_peripherals:monitor*4'], '&eTom\'s Peripherals&r: a graphics card that draws pictures and text at full resolution on its own monitors.', ['computer'], 'opt'),
    ('keyboard', 'Keyboard', 'toms_peripherals:keyboard', 'Type into a connected computer while you look at its screen.', ['gpu'], 'opt'),
], start_extra={'pick': 'pick_steam'})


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


# ---- Avaritia Integration on the Avaritia page (2026-12-10, V: add-ons missing from the quests)
_AV = next(p for p in PAGES if p.key == 'avaritia')
_AV.q('armok', '&4Blood Orb of Armok', ['avaritia_integration:blood_orb_of_armok'], [
    '&eAvaritia Integration&r ties Avaritia to the other mods. Its blood orb takes two Archmage\'s Blood Orbs, infinity and catalysts in the Extreme Crafting Table, and holds more Life Essence than any other.',
], ['avaritia/infinity', 'blood/orb5'], kind='opt')
_AV.q('asgard', 'Asgard Dandelion', ['avaritia_integration:asgard_dandelion'], [
    'A Botania flower made of infinity in the Extreme Crafting Table: the last word in mana.',
], ['avaritia/infinity', 'magic/start'], kind='opt')
_AV.q('infinity_cell', 'Infinity ME Storage Cell', ['avaritia_integration:infinity_me_storage_cell'], [
    'Its component comes from the Extreme Crafting Table; the cell itself is the component in AE2\'s item and fluid housings.',
], ['avaritia/infinity', 'ae2/start'], kind='opt')
