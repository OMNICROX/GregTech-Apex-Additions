"""One page per mod. The quests were written in the broad Magic, Worlds, AE2 and Heroes chapters; here they move to pages
of their own. New quests for a mod go in its block below."""
from fw import Chapter
from carve import carve

PAGES = []


def page(src, key, title, icon, order, subtitle, start_title, start_task, start_desc, start_deps, keys, guide=None):
    C = Chapter(key, title, icon, 'side', order, subtitle, None, None, xp_base=25)
    C.derive = False
    s = C.q('start', start_title, [start_task], start_desc, start_deps, kind='hub', guide=guide)
    carve(src, C, keys, s)
    PAGES.append(C)
    return C


BOTANIA = page('ch_magic', 'magic', '&aFlower Power', 'botania:lexicon', 30, 'Botania, Mythic Botany and the mana machines',
    '&a&lFlower Power', 'check', [
        'Botania runs on mana, made by flowers. Its steps are locked behind voltage tiers here, mostly by moving a key recipe into a GregTech assembler.',
        'In return it gets a GregTech multiblock at IV that does its crafting in bulk.',
    ], ['stone/begin'],
    ['lexicon', 'apothecary', 'pure_daisy', 'living', 'wand', 'mana', 'spreader', 'endoflame', 'hydroangeas', 'tablet', 'manasteel', 'pearl',
     'spark', 'runic_altar', 'rune', 'mechanical', 'terrasteel', 'pylon', 'natura', 'alfheim', 'elementium', 'dreamwood', 'life',
     'tiara', 'terra_tools', 'gaia', 'gaia_ingot', 'alfsteel', 'infuser', 'alfsteel_ingot', 'array'], guide='magic/botania.md')

BLOOD = page('ch_magic', 'blood', '&4Paying the Highest Price', 'bloodmagic:altar', 31, 'Blood Magic: altars, orbs, slates and rituals',
    '&4&lPaying the Highest Price', 'check', [
        'Blood Magic trades life for power. Every orb tier here needs a Raw Blood Orb from a GregTech assembler first, so the altar follows the voltage tiers.',
    ], ['stone/begin'],
    ['blood', 'b_altar', 'snare', 'orb1', 'slates', 'blank_rune', 'runes', 'orb2', 'forge', 'gem', 'sentient', 'alchemy_table', 'sigils', 'arc',
     'reinforced', 'orb3', 'imbued', 'rituals', 'ritual_stones', 'orb4', 'demon_slate', 'living_armor', 'orb5', 'ethereal', 'bloody_hell'],
    guide='magic/blood-magic.md')

MYSTICAL = page('ch_magic', 'mystical', '&2The Green Revolution', 'mysticalagriculture:inferium_seeds', 32, 'Mystical Agriculture: resources that grow',
    '&2&lThe Green Revolution', 'check', [
        'Mystical Agriculture grows materials as crops. The seed tiers follow the voltage tiers, and GregTech materials get seeds of their own.',
    ], ['stone/begin'],
    ['ma', 'prosperity', 'altar', 'crystal', 'first_seed', 'farmland', 'watering_can', 'tiers', 'souls', 'tertium', 'master_crystal', 'cultivation',
     'synth', 'awakening', 'awakened', 'accelerator', 'harvester', 'insanium'], guide='magic/mystical-agriculture.md')

AETHER = page('ch_worlds', 'aether', '&bThe Aether', 'aether:zanite_gemstone', 33, 'Sky islands, dungeons and the first aluminium',
    '&b&lThe Aether', 'check', [
        'Islands in the sky, reached through a glowstone portal lit with water. Its ore veins carry what the Overworld lacks.',
    ], ['worlds/start'],
    ['aether', 'ambrosium', 'zanite', 'gravitite', 'bauxite', 'aether_altar', 'parachute', 'bronze_key', 'silver_key', 'gold_key'], guide='dimensions/aether.md')

TWILIGHT = page('ch_worlds', 'twilight', '&2The Twilight Forest', 'twilightforest:naga_scale', 34, 'A forest of bosses, in order',
    '&2&lThe Twilight Forest', 'check', [
        'A world of endless dusk. Its bosses guard each other: each one opens the way to the next.',
    ], ['worlds/start'],
    ['twilight', 'magic_map', 'ore_magnet', 'sapphire', 'ironwood', 'naga', 'lich', 'minoshroom', 'hydra', 'fiery', 'phantoms', 'knightmetal',
     'ur_ghast', 'yeti', 'snow_queen', 'lamp', 'uncrafting', 'ruina'])

UNDER = page('ch_worlds', 'undergarden', '&8The Undergarden', 'undergarden:cloggrum_ingot', 35, 'Deep below: rare earths and uranium',
    '&8&lThe Undergarden', 'check', [
        'A dark world under the world. Its veins carry rare earths and uranium.',
    ], ['worlds/start'],
    ['undergarden', 'cloggrum', 'utherium', 'forgotten', 'rare_earth', 'uranium'])

SPACE = page('ch_worlds', 'space', '&9Space Race', 'ad_astra:tier_1_rocket', 36, 'Rockets, suits and every planet',
    '&9&lSpace Race', 'check', [
        'Ad Astra\'s rockets are gated by voltage tier, one planet at a time. Every planet has ore veins found nowhere else.',
    ], ['worlds/start'],
    ['nasa', 'launch_pad', 'suit', 'oxygen', 'moon', 'desh', 'cheese', 'rover', 'mars', 'ostrum', 'hot_suit', 'venus', 'calorite', 'glacio', 'outer', 'personal'])

DRAGONS = page('ch_worlds', 'dragons', '&cHere Be Dragons', 'iceandfire:dragonbone', 37, 'Ice and Fire: dragons and what they are made of',
    '&c&lHere Be Dragons', 'check', [
        'Ice and Fire fills the Overworld with dragons. They are dangerous, and every part of one is useful.',
    ], ['worlds/start'],
    ['dragon', 'scales', 'dragon_blood', 'dragonforge', 'dragonsteel'])

MOBS = page('ch_ae2', 'mobs', '&cKill All the Things', 'hostilenetworks:deep_learner', 38, 'Mob drops without the mobs',
    '&c&lKill All the Things', 'check', [
        'Mob drops by simulation and by machine: Hostile Neural Networks, and GregTech\'s own entity crusher.',
    ], ['ae2/start'],
    ['learner', 'data_model', 'sim', 'crusher'])

STONES = page('ch_heroes', 'stones', '&dThe Infinity Stones', 'infinity:infinity_gauntlet', 39, 'Six stones, hidden across the worlds',
    '&d&lThe Infinity Stones', 'check', [
        'The six stones have no recipes. Each waits in a structure somewhere in the worlds, and each has a guardian or a trick.',
    ], ['heroes/start'],
    ['dwarf_star', 'kree_ship', 'temple', 'gauntlet', 'space_stone', 'time_stone', 'mind_stone', 'power_stone', 'reality_stone', 'soul_stone', 'thanos'])


# ---------------------------------------------------------------- quests on the wrong tier page
# audit_tiers.py works out the lowest tier each item can be made at from the game's recipes. These sat on an earlier page.
from carve import move
MOVES = [
    ('ch_hv', 'ch_ev', 'angel_ring'),        # the Angel Block is an EV assembler recipe
    ('ch_hv', 'ch_ev', 'gaia_pylon'),        # needs the alfsteel pylon (EV)
    ('ch_hv', 'ch_uv', 'cleaning_hatch'),    # UV hull, UV robot arms, crystal mainframes
    ('ch_ev', 'ch_luv', 'large_mixer'),      # IV mixer and motors, osmiridium rotors
    ('ch_ev', 'ch_luv', 'ev_rig'),           # LuV hull, motor and pump
    ('ch_iv', 'ch_zpm', 'cal'),              # assembled in grade 3 purified water
    ('ch_luv', 'ch_uv', 'defc'),             # radiation absorbent casings are neutronium
    ('ch_uv', 'ch_uhv', 'chaotic'),          # chaos shards take a wetware mainframe at UHV voltage
    ('ch_uhv', 'ch_uiv', 'ore_proc'),        # the restraint device is soldered in mutated living solder
    ('ch_uiv', 'ch_uxv', 'rcm'),             # contains a Pumping Module MK-III
    ('ch_uiv', 'ch_uxv', 'msf'),             # needs an Eye of Harmony stabilisation field generator
    ('ch_uiv', 'ch_uxv', 'anomaly'), ('ch_uiv', 'ch_uxv', 'cosmic'), ('ch_uiv', 'ch_uxv', 'cosmic_assembly'), ('ch_uiv', 'ch_uxv', 'trans_circuits'),
    ('ch_uiv', 'ch_uev', 'protomatter'), ('ch_uiv', 'ch_uev', 'first_antimatter'), ('ch_uiv', 'ch_uev', 'sass_parts'),
    ('ch_uiv', 'ch_uev', 'sass'), ('ch_uiv', 'ch_uev', 'slam'),   # the owner moved antimatter down to UEV
]
for a, b, k in MOVES: move(a, b, k)


# ---------------------------------------------------------------- Tinkers' Construct (opens with the Smeltery quest in the Stone Age)
TINKERS = Chapter('tinkers', '&6Tinkering', 'tconstruct:smeltery_controller', 'side', 29, 'Tinkers\' Construct: tools you build, not craft', None, None, xp_base=25)
TINKERS.derive = False
PAGES.append(TINKERS)
t = TINKERS.q

t('start', '&6&lTinkering', ['tconstruct:materials_and_you'], [
    'Tinkers\' Construct tools are built from parts, and every part\'s material gives the tool a trait. They level with modifiers instead of wearing out for good: a broken tool is repaired, not replaced.',
    '&eMaterials and You&r lists every material and what it does.',
], ['stone/tinkers'], kind='hub')
t('pattern', 'Patterns', ['tconstruct:pattern*8'], [
    'Planks and sticks. Patterns are the ingredient of every tinkering table.',
], ['start'])
t('crafting_station', 'Crafting Station', ['tconstruct:crafting_station'], [
    'A crafting table that keeps its items and can use the chest next to it.',
], ['pattern'])
t('part_builder', 'Part Builder', ['tconstruct:part_builder'], [
    'Cuts tool parts from wood, stone, flint, bone and the like. A pattern in the left slot is used as the template and stays.',
], ['pattern'], kind='main')
t('station', 'Tinker Station', ['tconstruct:tinker_station'], [
    'Put parts together into a tool here, and add modifiers or repair with the head material.',
], ['part_builder'], kind='main')
t('first_tool', 'A Pickaxe of Your Own', ['tconstruct:pickaxe'], [
    'A head, a handle and a binding. Any pickaxe you build counts.',
], ['station'], kind='main')
t('axe', 'Hand Axe and Mattock', ['tconstruct:hand_axe', 'tconstruct:mattock'], [
    'The small tools: an axe that also clears leaves, and a mattock that digs and tills.',
], ['first_tool'], kind='opt')
t('sword', 'Sword and Dagger', ['tconstruct:sword', 'tconstruct:dagger'], [
    'A broad blade for reach, a small blade for speed.',
], ['first_tool'], kind='opt')
t('kit', 'Repair Kit', ['tconstruct:repair_kit'], [
    'Repairs a tool in the crafting grid, away from the station.',
], ['station'], kind='opt')

# ---- melting
t('grout', 'Grout and Seared Bricks', ['tconstruct:grout*16', 'tconstruct:seared_brick*16'], [
    'Clay, sand and gravel make grout; smelt it into seared bricks.',
], ['start'])
t('melter', 'Melter and Heater', ['tconstruct:seared_melter', 'tconstruct:seared_heater'], [
    'The small start: a melter on a heater burns solid fuel and melts three items at a time. Good enough for your first casts.',
], ['grout'], kind='main')
t('casting', 'Table, Basin and Faucet', ['tconstruct:seared_table', 'tconstruct:seared_basin', 'tconstruct:seared_faucet'], [
    'A faucet pours into a casting table (items) or a basin (blocks).',
], ['grout'], kind='main')
t('casts', 'Casts', ['tconstruct:blank_sand_cast*4', 'tconstruct:ingot_cast'], [
    'Press an item into a blank sand cast for a single-use cast, or pour gold over the item on a table for a cast that lasts.',
], ['casting', 'melter'])
t('smeltery', 'The Smeltery', ['tconstruct:smeltery_controller', 'tconstruct:seared_drain', 'tconstruct:seared_fuel_tank'], [
    'The full multiblock: a seared floor and walls with a controller, a fuel tank of lava and a drain. It melts many stacks at once, alloys inside the tank and doubles ore.',
    '&ePuny Smelting&r walks you through the melter, &eMighty Smelting&r through this.',
], ['melter', 'casting'], kind='hub')
t('duct', 'Chutes and Ducts', ['tconstruct:seared_chute', 'tconstruct:seared_duct'], [
    'A chute lets hoppers and pipes put items in; a duct is a drain filtered to one fluid.',
], ['smeltery'], kind='opt')

# ---- metals
t('rose_gold', 'Rose Gold and Amethyst Bronze', ['tconstruct:rose_gold_ingot*4', 'tconstruct:amethyst_bronze_ingot*4'], [
    'The first alloys, mixed in the smeltery: copper with gold, and copper with amethyst.',
], ['smeltery'])
t('slimesteel', 'Slimesteel', ['tconstruct:slimesteel_ingot*4'], [
    'Iron, skyslime and seared stone. A tool made of it heals itself over time, and the Tinker\'s Anvil is built from it.',
], ['smeltery'], kind='main')
t('pig_iron', 'Pig Iron', ['tconstruct:pig_iron_ingot*4'], [
    'Iron, blood and honey. Tools of it sometimes drop bacon.',
], ['smeltery'], kind='opt')
t('anvil', 'Tinker\'s Anvil', ['tconstruct:tinkers_anvil'], [
    'The big tools are built on an anvil: sledge hammers, excavators, broad axes, cleavers.',
], ['slimesteel', 'station'], kind='main')
t('hammer', 'Sledge Hammer and Excavator', ['tconstruct:sledge_hammer', 'tconstruct:excavator'], [
    'A 3x3 pick and a 3x3 shovel. They take large plates, so the smeltery has to pour them.',
], ['anvil'], kind='main')
t('vein_hammer', 'Vein Hammer', ['tconstruct:vein_hammer'], [
    'Mines a whole vein of ore at once.',
], ['anvil'], kind='opt')
t('broad_axe', 'Broad Axe', ['tconstruct:broad_axe'], [
    'Fells a whole tree.',
], ['anvil'], kind='opt')
t('cleaver', 'Cleaver and Scythe', ['tconstruct:cleaver', 'tconstruct:scythe'], [
    'A cleaver takes heads; a scythe harvests and cuts in a wide sweep.',
], ['anvil'], kind='opt')
t('worktable', 'Modifier Worktable', ['tconstruct:modifier_worktable'], [
    'Removes or rearranges modifiers on a tool.',
], ['smeltery'], kind='opt')
t('reinforcement', 'Reinforcements', ['tconstruct:iron_reinforcement*4'], [
    'Cast over an obsidian pane. Reinforcements are armor modifiers; iron makes a piece wear more slowly.',
], ['smeltery'], kind='opt')

# ---- the nether
t('cobalt', 'Cobalt', ['tconstruct:cobalt_ingot*4'], [
    'Blue ore in the Nether. Light and fast: cobalt tools mine quicker than anything before them.',
], ['smeltery', 'worlds/nether'], kind='main')
t('nether_grout', 'Nether Grout', ['tconstruct:nether_grout*16', 'tconstruct:scorched_brick*16'], [
    'Magma cream, soul sand and gravel; smelt it into scorched bricks.',
], ['smeltery', 'worlds/nether'])
t('foundry', 'The Foundry', ['tconstruct:foundry_controller'], [
    'The scorched multiblock. It gives no ore doubling but keeps the byproducts, and its fuel burns hotter. &eFantastic Foundry&r is its book.',
], ['nether_grout'], kind='main')
t('queens_slime', 'Queen\'s Slime', ['tconstruct:queens_slime_ingot*4'], [
    'Cobalt, gold and magma, alloyed in the smeltery.',
], ['cobalt'], kind='opt')
t('hepatizon', 'Hepatizon', ['tconstruct:hepatizon_ingot*4'], [
    'Copper, cobalt and quartz, alloyed in the smeltery.',
], ['cobalt'], kind='opt')
t('manyullyn', 'Manyullyn', ['tconstruct:manyullyn_ingot*4'], [
    'Cobalt and netherite debris. The hardest-hitting metal Tinkers\' has on its own.',
], ['cobalt'], kind='main')
t('plate_armor', 'Plate Armor', ['tconstruct:plate_chestplate'], [
    'Armor built like tools: plating and maille, each of a material, on the anvil.',
], ['anvil'], kind='opt')
t('travelers', 'Traveler\'s Gear', ['tconstruct:travelers_boots'], [
    'Light armor of copper and leather with plenty of room for modifiers.',
], ['station'], kind='opt')
t('gadgetry', 'Tinkers\' Gadgetry', ['tconstruct:tinkers_gadgetry'], [
    'The book of the odd things: slime slings, staffs, cakes and the piggy backpack.',
], ['start'], kind='opt')
