import importlib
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
from carve import RENAMES
MOVES = [
    ('ch_hv', 'ch_ev', 'angel_ring'),        # the Angel Block is an EV assembler recipe
    ('ch_hv', 'ch_ev', 'gaia_pylon'),        # needs the alfsteel pylon (EV)
    ('ch_hv', 'ch_uv', 'cleaning_hatch'),    # UV hull, UV robot arms, crystal mainframes
    ('ch_ev', 'ch_luv', 'large_mixer'),      # IV mixer and motors, osmiridium rotors
    ('ch_ev', 'ch_luv', 'ev_rig'),           # LuV hull, motor and pump
    ('ch_iv', 'ch_zpm', 'cal'),              # assembled in grade 3 purified water
    ('ch_stone', 'ch_mv', 'sleeping_mat'),   # Cyclic is MV assembler work (apex_v13_integration)
    ('ch_stone', 'ch_lv', 'pickup'), ('ch_stone', 'ch_lv', 'stack_up'),   # backpack upgrades: LV assembler
    ('ch_stone', 'ch_mv', 'waystone'), ('ch_stone', 'ch_mv', 'warp'),     # Waystones: MV assembler
    ('ch_steam', 'ch_mv', 'megatorch'),      # Torchmaster: MV assembler
    ('ch_steam', 'ch_hv', 'travel_staff'),   # Travel Anchors: HV assembler
    ('ch_luv', 'ch_zpm', 'naquadria'),       # hot naquadria comes from a ZPM blast furnace recipe
    ('ch_uv', 'ch_uhv', 'chaotic'),          # chaos shards take a wetware mainframe at UHV voltage
    ('ch_uiv', 'ch_uhv', 'solder'),          # mixed at UHV (apex_tier_fixes.js); UHV and UEV recipes use it
    ('ch_uhv', 'ch_uev', 'ore_proc'),        # the restraint device needs force field glass (UEV)
    # mellion and transcendent metal are UXV materials (nearly all their users are UXV recipes), so what needs them is UXV
    ('ch_uiv', 'ch_uxv', 'mellion'), ('ch_uiv', 'ch_uxv', 'tesseract'), ('ch_uiv', 'ch_uxv', 'transcendent'), ('ch_uiv', 'ch_uxv', 'glass'),
    ('ch_uiv', 'ch_uxv', 'dyson'), ('ch_uiv', 'ch_uxv', 'dyson_rx'), ('ch_uiv', 'ch_uxv', 'gravitational_lens'), ('ch_uiv', 'ch_uxv', 'swarm'),
    ('ch_uiv', 'ch_uxv', 'gtnl_integrated_assembly_facility'), ('ch_uiv', 'ch_uxv', 'gtnl_phase_change_cube'),
    ('ch_uiv', 'ch_uxv', 'gtnl_crystal_builder'), ('ch_uiv', 'ch_uxv', 'gtnl_horizontal_compressor'),
    ('ch_uiv', 'ch_uxv', 'rcm'),             # contains a Pumping Module MK-III
    ('ch_uiv', 'ch_uxv', 'msf'),             # needs an Eye of Harmony stabilisation field generator
    ('ch_uiv', 'ch_uxv', 'anomaly'), ('ch_uiv', 'ch_uxv', 'cosmic'), ('ch_uiv', 'ch_uxv', 'cosmic_assembly'), ('ch_uiv', 'ch_uxv', 'trans_circuits'),
    ('ch_uiv', 'ch_uev', 'protomatter'), ('ch_uiv', 'ch_uev', 'first_antimatter'), ('ch_uiv', 'ch_uev', 'sass_parts'),
    ('ch_uiv', 'ch_uev', 'sass'), ('ch_uiv', 'ch_uev', 'slam'),   # the owner moved antimatter down to UEV
]
for a, b, k in MOVES: move(a, b, k)
# the Stone Age wand quest goes: every Construction Wand is an LV assembler recipe, and the LV page has its own wand quest
_st = importlib.import_module('ch_stone').C
_w = next(x for x in _st.quests if x.key == 'stone/wand'); _st.quests.remove(_w); RENAMES['stone/wand'] = 'lv/wand'


# ---------------------------------------------------------------- Tinkers' Construct (opens with the Smeltery quest in the Stone Age)
# Rewritten 2026-12-10 (V: side quests too barebones): richer text, the pack's GregTech links (heat, parts from GT
# machines, casting costs), Gregic Tinkering's GregTech tools, rings, bows, item rewards.
TINKERS = Chapter('tinkers', '&6Tinkering', 'tconstruct:smeltery_controller', 'side', 29, 'Tinkers\' Construct: tools you build, not craft', None, None, xp_base=25)
TINKERS.derive = False
PAGES.append(TINKERS)
t = TINKERS.q
GT_ = 'gregic_tinkering:'

t('start', '&6&lTinkering', ['tconstruct:materials_and_you'], [
    'Tinkers\' Construct tools are built from parts, and every part\'s material adds its own traits: one metal heals the tool over time, another mines faster the more damaged it is. A broken tool is not lost; it stops working until you repair it with its head material.',
    'Tools also gain modifiers: plain items added at the Tinker Station (redstone to dig faster, quartz to hit harder) and slots earned as the tool levels up.',
    '&eMaterials and You&r lists every material and its traits. In this pack the smeltery\'s heat follows GregTech: the hotter a metal is to make in GregTech, the hotter the fuel it needs here.',
], ['stone/tinkers'], kind='hub', pick='pick_stone')

# ---- the stations
t('pattern', 'Patterns', ['tconstruct:pattern*8'], [
    'Planks and sticks. A pattern is the blank every tinkering table works from.',
], ['start'], items=['minecraft:oak_planks*16'])
t('crafting_station', 'Crafting Station', ['tconstruct:crafting_station'], [
    'A crafting table that keeps its items when you walk away, and reaches into a chest placed next to it.',
], ['pattern'])
t('part_builder', 'Part Builder', ['tconstruct:part_builder'], [
    'Cuts tool parts from wood, stone, flint, bone and other materials you can carve. Put a pattern in, pick the part, then add the material.',
    'Metal parts are cast in the smeltery instead.',
], ['pattern'], kind='main')
t('station', 'Tinker Station', ['tconstruct:tinker_station'], [
    'Parts go together into a tool here. The same station repairs it (the head\'s material), adds modifiers and shows every trait the tool has.',
], ['part_builder'], kind='main')
t('first_tool', 'A Pickaxe of Your Own', ['tconstruct:pickaxe'], [
    'A head, a handle and a binding. Any pickaxe you build counts.',
    'Try a few materials: flint is sharp but brittle, bone is tough, and the binding\'s material matters as much as the head\'s.',
], ['station'], kind='main', items=['minecraft:flint*16'])
t('axe', 'Hand Axe and Mattock', ['tconstruct:hand_axe', 'tconstruct:mattock'], [
    'The small tools: an axe that also clears leaves, and a mattock that digs and tills.',
], ['first_tool'], kind='opt')
t('sword', 'Sword and Dagger', ['tconstruct:sword', 'tconstruct:dagger'], [
    'A broad blade for reach and damage, a small blade for speed.',
], ['first_tool'], kind='opt')
t('pickadze', 'Pickadze and War Pick', ['tconstruct:pickadze', 'tconstruct:war_pick'], [
    'Two odd ones: a pickaxe that is also a shovel, and a pick built for fighting.',
], ['first_tool'], kind='opt')
t('kit', 'Repair Kit', ['tconstruct:repair_kit'], [
    'Repairs a tool in a crafting grid, away from the station. Made of the tool\'s head material.',
], ['station'], kind='opt')

# ---- melting
t('grout', 'Grout and Seared Bricks', ['tconstruct:grout*16', 'tconstruct:seared_brick*16'], [
    'Clay, sand and gravel make grout; smelt it into seared bricks. Everything that melts metal is built from them.',
], ['start'], items=['minecraft:clay_ball*16'])
t('melter', 'Melter and Heater', ['tconstruct:seared_melter', 'tconstruct:seared_heater'], [
    'The small start: a melter on a heater burns solid fuel and melts a few items at a time. Enough for your first casts.',
], ['grout'], kind='main')
t('casting', 'Table, Basin and Faucet', ['tconstruct:seared_table', 'tconstruct:seared_basin', 'tconstruct:seared_faucet'], [
    'A faucet pours from a tank or drain into what is below it: a casting table makes items, a basin makes blocks.',
    'Right-click the faucet to start a pour, or give it a redstone signal.',
], ['grout'], kind='main')
t('casts', 'Casts', ['tconstruct:blank_sand_cast*4', 'tconstruct:ingot_cast'], [
    'Press an item into a blank sand cast for a cast that is used up once. Pour gold over an item on the table for one that lasts.',
    'Make gold casts of every part you use: GregTech machines take them too.',
], ['casting', 'melter'])
t('smeltery', 'The Smeltery', ['tconstruct:smeltery_controller', 'tconstruct:seared_drain', 'tconstruct:seared_fuel_tank'], [
    'The full multiblock: a seared floor and walls, a controller, a fuel tank and a drain. It melts many stacks at once, mixes alloys inside its tank and gives extra metal from ore.',
    'Lava is its first fuel. &ePuny Smelting&r walks you through the melter, &eMighty Smelting&r through this.',
], ['melter', 'casting'], kind='hub', bag='steam')
t('duct', 'Chutes and Ducts', ['tconstruct:seared_chute', 'tconstruct:seared_duct'], [
    'A chute lets hoppers, pipes and conduits put items in. A duct is a drain that only lets one fluid out.',
], ['smeltery'], kind='opt')
t('casting_tank', 'Casting Tank and Gauges', ['tconstruct:seared_casting_tank', 'tconstruct:seared_ingot_gauge'], [
    'Tanks that hold metal and show how much. Keep a metal ready in a tank and pour from it whenever you need a part.',
], ['smeltery'], kind='opt')

# ---- the pack's GregTech links
t('heat', 'Hotter Fuels', ['tconstruct:blazing_blood_bucket'], [
    'The smeltery\'s heat follows GregTech. Lava melts everything up to MV: any metal that needs no Electric Blast Furnace, or one up to 1,800 K.',
    'Blazing blood (melt blazes in the smeltery) melts HV to IV metals, up to 3,600 K. Above that only GregTech plasmas burn hot enough: helium, oxygen, nitrogen, argon, iron and nickel plasma, each hotter and faster.',
], ['smeltery', 'worlds/nether'], kind='main')
t('gt_parts', 'Parts from GregTech', ['gtceu:lv_fluid_solidifier'], [
    'Every Tinkers metal that is also a GregTech material can be cast without the smeltery: a Fluid Solidifier takes the molten metal and a gold cast, an Extruder takes the ingots and the cast. The cast is never used up.',
    'The machine\'s voltage follows the metal, like the heat above. Once you have GregTech machines this is the fast way to make parts.',
], ['casts', 'lv/start'], kind='main', bag='lv')
t('casting_cost', 'Plates and Gears', ['tconstruct:plate_cast', 'tconstruct:gear_cast'], [
    'A casting table can still pour plates, gears and rods, but here it costs more metal than GregTech does: a plate takes two ingots, a gear six, a small gear two, a rod one.',
    'Use it in a pinch. For GregTech parts the hammer and the machines are cheaper.',
], ['casts'], kind='opt')

# ---- metals
t('rose_gold', 'Rose Gold and Amethyst Bronze', ['tconstruct:rose_gold_ingot*4', 'tconstruct:amethyst_bronze_ingot*4'], [
    'The first alloys, mixed in the smeltery: copper with gold, and copper with amethyst.',
], ['smeltery'])
t('slimesteel', 'Slimesteel', ['tconstruct:slimesteel_ingot*4'], [
    'Iron, skyslime and seared stone. A tool made of it heals itself over time, and the Tinker\'s Anvil is built from it.',
], ['smeltery'], kind='main')
t('pig_iron', 'Pig Iron', ['tconstruct:pig_iron_ingot*4'], [
    'Iron, blood and honey. Tools of it sometimes drop bacon, and it is a good, cheap handle.',
], ['smeltery'], kind='opt')
t('anvil', 'Tinker\'s Anvil', ['tconstruct:tinkers_anvil'], [
    'The big tools need more room than the station has: sledge hammers, excavators, broad axes, cleavers and plate armour are built on an anvil.',
], ['slimesteel', 'station'], kind='main', bag='steam')
t('hammer', 'Sledge Hammer and Excavator', ['tconstruct:sledge_hammer', 'tconstruct:excavator'], [
    'A pick that mines 3x3 and a shovel that digs 3x3. They take large plates, so the smeltery (or GregTech) has to cast them.',
], ['anvil'], kind='main')
t('vein_hammer', 'Vein Hammer', ['tconstruct:vein_hammer'], [
    'Mines a whole vein of ore at once.',
], ['anvil'], kind='opt')
t('broad_axe', 'Broad Axe', ['tconstruct:broad_axe'], [
    'Fells a whole tree in one swing.',
], ['anvil'], kind='opt')
t('cleaver', 'Cleaver and Scythe', ['tconstruct:cleaver', 'tconstruct:scythe'], [
    'A cleaver takes heads; a scythe harvests crops and cuts in a wide sweep.',
], ['anvil'], kind='opt')
t('worktable', 'Modifier Worktable', ['tconstruct:modifier_worktable'], [
    'Removes or rearranges modifiers on a tool, so a mistake costs you an item, not the tool.',
], ['station'], kind='opt')
t('reinforcement', 'Reinforcements', ['tconstruct:iron_reinforcement*4'], [
    'Cast over an obsidian pane. A reinforcement makes a tool or armour piece wear more slowly; better metals reinforce more.',
], ['smeltery'], kind='opt')
t('slime_crystals', 'Slime Crystals', ['tconstruct:earth_slime_crystal', 'tconstruct:sky_slime_crystal'], [
    'They grow from budding slime crystal blocks, like amethyst. Each colour is a modifier of its own.',
], ['station'], kind='opt')

# ---- bows
t('bow', 'Longbow and Crossbow', ['tconstruct:longbow', 'tconstruct:crossbow'], [
    'Ranged tools are built the same way: limbs, a grip and a bowstring. The limb material decides draw speed and power.',
], ['station'], kind='opt')

# ---- the nether
t('cobalt', 'Cobalt', ['tconstruct:cobalt_ingot*4'], [
    'Blue ore in the Nether. Light and fast: cobalt tools mine quicker than anything before them.',
], ['smeltery', 'worlds/nether'], kind='main')
t('ardite', 'Ardite', ['tic3nh:ardite_ingot*4'], [
    'The orange ore of the Nether, brought back from older Tinkers. It smelts in a furnace and has traits of its own.',
], ['cobalt'], kind='opt')
t('nether_grout', 'Nether Grout', ['tconstruct:nether_grout*16', 'tconstruct:scorched_brick*16'], [
    'Magma cream, soul sand and gravel; smelt it into scorched bricks.',
], ['smeltery', 'worlds/nether'])
t('foundry', 'The Foundry', ['tconstruct:foundry_controller'], [
    'The scorched multiblock. It gives no extra metal from ore, but keeps the byproducts that ore holds. &eFantastic Foundry&r is its book.',
], ['nether_grout'], kind='main')
t('alloyer', 'Scorched Alloyer', ['tconstruct:scorched_alloyer'], [
    'Mixes alloys from tanks around it, without a smeltery.',
], ['foundry'], kind='opt')
t('queens_slime', 'Queen\'s Slime', ['tconstruct:queens_slime_ingot*4'], [
    'Cobalt, gold and magma, alloyed in the smeltery.',
], ['cobalt'], kind='opt')
t('hepatizon', 'Hepatizon', ['tconstruct:hepatizon_ingot*4'], [
    'Copper, cobalt and quartz, alloyed in the smeltery.',
], ['cobalt'], kind='opt')
t('manyullyn', 'Manyullyn', ['tconstruct:manyullyn_ingot*4'], [
    'Cobalt and netherite debris. The hardest-hitting metal Tinkers\' has on its own.',
], ['cobalt'], kind='main', bag='mv')

# ---- armour
t('travelers', 'Traveler\'s Gear', ['tconstruct:travelers_boots'], [
    'Light armour of copper and leather with plenty of room for modifiers.',
], ['station'], kind='opt')
t('plate_armor', 'Plate Armor', ['tconstruct:plate_chestplate'], [
    'Armour built like tools: plating and maille, each of a material, on the anvil.',
], ['anvil'], kind='opt')
t('slime_armor', 'Slimesuit', ['tconstruct:slime_helmet'], [
    'Slime armour with lots of room for modifiers. The Slimeskull is built around a mob head, and the head decides its traits.',
], ['slimesteel'], kind='opt')

# ---- Gregic Tinkering: GregTech tools built at the Tinker Station
t('gt_tool', 'GregTech Tools, Tinkered', [GT_ + 'hammer'], [
    '&eGregic Tinkering&r: GregTech\'s crafting tools built as Tinkers tools. A Hard Hammer, File, Saw, Screwdriver, Wrench or Wire Cutter gets a head of any metal and a handle, keeps that metal\'s traits, and is repaired instead of thrown away.',
    'The heads are cast: from a gold head cast on the casting table, or in a Fluid Solidifier or Extruder.',
], ['station', 'casts'], kind='main', items=[GT_ + 'hammer_head_cast'])
t('gt_hand', 'File, Saw and Screwdriver', [GT_ + 'file', GT_ + 'saw', GT_ + 'screwdriver'], [
    'Three more of GregTech\'s hand tools, built the same way.',
], ['gt_tool'])
t('gt_hand2', 'Wrench and Wire Cutter', [GT_ + 'wrench', GT_ + 'wire_cutter'], [
    'The wrench picks up GregTech machines and turns their faces; the wire cutter cuts cable and wire.',
], ['gt_tool'], kind='opt')
t('gt_other', 'Mallet, Crowbar and Plunger', [GT_ + 'soft_mallet', GT_ + 'crowbar', GT_ + 'plunger'], [
    'The soft mallet pauses and restarts GregTech machines, the crowbar pries covers off, the plunger empties a machine\'s tanks.',
], ['gt_tool'], kind='opt')
t('gt_engine', 'Engine Unit', [GT_ + 'engine'], [
    'Electric tools need a motor. The first engine unit is bronze and runs on steam; later ones are built from a GregTech electric motor, cables and a circuit of their tier.',
], ['gt_tool'])
t('gt_battery', 'Battery/Tank', [GT_ + 'battery'], [
    'The power source: a GregTech battery with a cable for the electric tools, or a cell with a rubber ring as the steam tank.',
], ['gt_tool'])
t('gt_casing', 'Tool Casing', [GT_ + 'casing'], [
    'Plates, a rod and screws of one metal, put together with a screwdriver. The shell of every powered tool.',
], ['gt_hand'])
t('gt_drill', 'Electric Drill', [GT_ + 'drill'], [
    'A drill head, an engine unit, a battery and a casing. It mines like a pickaxe and a shovel at once, drawing on its battery as it works.',
], ['gt_engine', 'gt_battery', 'gt_casing'], kind='main', bag='lv')
t('gt_powered', 'More Powered Tools', [GT_ + 'chainsaw', GT_ + 'powered_wrench', GT_ + 'powered_screwdriver'], [
    'The chainsaw, impact wrench and screw gun, plus a buzzsaw, jackhammer, angle grinder and powered wire cutter: the electric version of every hand tool.',
], ['gt_drill'], kind='opt')

# ---- jewellery and late materials
t('ring', 'Rings', ['tinkersjewelry:ring'], [
    '&eTinkers\' Jewelry&r: a ring built at the Tinker Station from a plain ring and a cut gem. Its book, &eArtificing for Dummies&r, explains the gems and what each does.',
], ['station'], kind='opt', items=['tinkersjewelry:book'])
t('infinity', 'Infinity, Tinkered', ['tinkers_avaritia:molten_infinity_bucket'], [
    'At the very end, the GregTech Infinity ingot melts into a Tinkers material of its own, and neutronium does too. Tools of it are as close to unbreakable as anything here.',
], ['manyullyn', 'heat', 'uev/start'], kind='opt')
t('gadgetry', 'Tinkers\' Gadgetry', ['tconstruct:tinkers_gadgetry'], [
    'The book of the odd things: slime slings, staffs, cakes and the piggy backpack.',
], ['start'], kind='opt')

# ---- the add-ons (2026-12-10, V: "a lot of the addons aren't even in the quests")
TT = 'tinkers_thinking:'
t('tt_tools', 'Tinkers\' Thinking: New Tools', [TT + 'paxel', TT + 'knife'], [
    '&eTinkers\' Thinking&r adds tools and materials of its own. The Paxel breaks almost anything and is best at rock and logs; the Knife is a cheap, light blade that also cuts food.',
], ['station'], kind='opt')
t('tt_weapons', 'Mace and Cutlass', [TT + 'mace', TT + 'cutlass'], [
    'The Mace hits harder the farther you fall before you strike. The Cutlass blocks instantly for a moment, then answers.',
], ['tt_tools'], kind='opt')
t('tt_ranged', 'Repeating Crossbow and Arrow Thrower', [TT + 'repeating_crossbow', TT + 'arrow_thrower'], [
    'The repeating crossbow loads three arrows and fires them one after another. The arrow thrower throws arrows by hand, for range in close combat.',
], ['bow', 'tt_tools'], kind='opt')
t('tt_staffs', 'Staffs', [TT + 'quartz_staff', TT + 'magma_staff'], [
    'Three staffs: clay, quartz and magma, each built around a crystal of its own.',
], ['tt_tools'], kind='opt')
t('tt_rack', 'Drying Rack', [TT + 'drying_rack', TT + 'beef_jerky*4'], [
    'Three slabs. Hang raw meat or fish on it and it dries into jerky: light food that keeps well.',
], ['start'], kind='opt')
t('tt_chlorophyte', 'Chlorophyte', [TT + 'chlorophyte_ingot*4'], [
    'Chlorophyll ore grows underground where the surface is thick with plants: jungles, swamps, lush caves. It drops two kinds of chlorophyll, and the two together make the compound you melt.',
    'Chlorophyll also goes into shroomite (with warped fungus and glow ink) and spectre (with a ghast tear and crying obsidian).',
], ['smeltery'], kind='opt')
t('tt_lightite', 'Lightite', [TT + 'lightite_ingot*4'], [
    'Phantom membranes cast into a compound, then melted. Lighter than air, as its flavour text says.',
], ['smeltery'], kind='opt')
t('tt_warden', 'Warden Steel and Echo Bronze', [TT + 'warden_steel_ingot*2', TT + 'echo_bronze_ingot*2'], [
    'The deep dark\'s metals. Some of their ingredients only drop from mobs killed by a warden\'s sonic boom: Creepers leave soul vine, Iron Golems bound chain.',
], ['smeltery'], kind='opt')
t('tt_zith', 'Zith and Adamantium', [TT + 'zith_ingot*2', TT + 'adamantium_ingot*2'], [
    'The rarest of Tinkers\' Thinking\'s metals. Zith ore is not to be mined by hand: read its tooltip before you swing.',
], ['tt_chlorophyte', 'tt_warden'], kind='opt')
t('tic3nh_moss', 'Mending Moss', ['tic3nh:ball_of_moss'], [
    'From tic3nh, the Tinkers 1 features brought back: moss on a tool repairs it slowly, faster in sunlight. tic3nh also adds tool levels: mining and fighting earn XP and upgrade slots.',
], ['station'], kind='opt')
t('tic3nh_shovel', 'The Old Shovel', ['tic3nh:shovel'], [
    'The plain shovel from older Tinkers, back as a tool of its own.',
], ['first_tool'], kind='opt')
t('tc_botania', 'Botania Materials', ['botania:manasteel_ingot*4', 'botania:terrasteel_ingot'], [
    '&eTCIntegrations&r turns other mods\' metals into Tinkers materials. Botania\'s are the strongest of them: manasteel tools repair themselves from mana in your inventory, terrasteel fires a mana burst on a full swing, and livingwood makes repairs go further.',
], ['station', 'magic/start'], kind='opt')
t('gems', 'Ring Gems', ['tinkersjewelry:fire_opal', 'tinkersjewelry:malachite'], [
    'Every gem gives a ring one effect: attack speed, lifesteal, a few seconds of flight, armour, armour piercing, speed, fire resistance, water breathing, night vision, silk touch, fortune, poison or fire on hit. The book lists which gem does which.',
], ['ring'], kind='opt')


# ================================================================ magic and worlds add-ons (2026-12-10, V: add-ons missing from the quests)
AN, BA, MAG, AR, AE = 'animus:', 'botanicadds:', 'mysticalagradditions:', 'aether_redux:', 'adastraextra:'
# ---- Animus (Blood Magic): its sigils and orb come from GTAA's Bloody Hell or the alchemy table
b = BLOOD.q
b('animus', 'Animus', [AN + 'imperfect_ritual_stone'], [
    '&eAnimus&r adds to Blood Magic: more sigils, sentient weapons, a sixth orb and small rituals.',
    'The imperfect ritual stone is a ritual in one block: the block you set on top decides what it does, and your network pays for it.',
], ['orb2'], kind='main')
b('animus_sigils', 'Animus Sigils', [AN + 'sigil_builder', AN + 'sigil_reparare'], [
    'Each sigil is a reagent set on a slate: the Fast Builder places blocks quicker, Reparare mends your gear, and there are a dozen more, from storms to time itself.',
    'The alchemy table makes them; Bloody Hell makes them in bulk.',
], ['animus', 'alchemy_table', 'imbued'], kind='quest')
b('animus_rune', 'Rune of Unleashed Nature', [AN + 'rune_unleashed_nature'], [
    'An altar rune made with Botania\'s manasteel on an imbued slate.',
], ['animus', 'imbued', 'magic/manasteel'], kind='opt')
b('animus_diviner', 'Sanguine Diviner', [AN + 'sanguine_diviner'], [
    'A ritual diviner remade in Bloody Hell.',
], ['animus', 'bloody_hell'], kind='opt')
b('animus_orb', '&dTranscendent Blood Orb', [AN + 'blood_orb_transcendent'], [
    'The orb past the Archmage\'s, from a block of crystallized demon will in Bloody Hell. It holds more Life Essence than any orb before it.',
], ['orb5', 'bloody_hell'], kind='main')
# ---- Botanic Additions (Botania): tiers from apex_botania.js
m = BOTANIA.q
m('ba_weather', 'Weather Flowers', [BA + 'flowers/rainute', BA + 'flowers/tempestea'], [
    '&eBotanic Additions&r adds generating flowers. The Rainute makes mana while it rains (the Glaciflora does the same in snow), the Tempestea when lightning strikes nearby.',
], ['endoflame'], kind='opt')
m('ba_energizera', 'Energizera', [BA + 'flowers/energizera'], [
    'Turns Forge Energy into mana: it drains nearby blocks that hold FE, such as a capacitor bank.',
], ['endoflame'], kind='opt')
m('ba_necroidus', 'Necroidus', [BA + 'flowers/necroidus'], [
    'Builds a Wither for you, paid in mana: drop soul sand and wither skulls near it. A steady supply of nether stars, if you can handle what it builds.',
], ['endoflame', 'worlds/nether'], kind='opt')
m('ba_altar', 'Elven Altar and Dreaming Pool', [BA + 'elven_altar', BA + 'dreaming_pool'], [
    'IV. The Elven Altar is a faster runic altar. The Dreaming Mana Pool is two mana pools in one block.',
    'Dreamrock and elven lapis come from trades at the Elven Gateway.',
], ['alfheim', 'iv/start'], kind='main')
m('ba_tesseract', 'Mana Tesseract', [BA + 'mana_tesseract*2', BA + 'tesseract_attuner'], [
    'LuV. Sends mana across any distance, between dimensions too. Rename the attunement tool to make a channel, craft it with a tesseract to set that channel, and sneak-click to make it public or private.',
], ['ba_altar', 'luv/start'], kind='opt')
m('ba_gaia', '&9Gaia Agglomeration Plate', [BA + 'gaia_plate', BA + 'gaiasteel_ingot'], [
    'LuV. The terrestrial plate\'s bigger sibling, and gaiasteel, the metal it makes. Gaiasteel also goes into the Gaiasteel Pylon and the fifth mana core.',
], ['terrasteel', 'life', 'luv/start'], kind='main')
m('ba_rings', 'Gaia Bands', [BA + 'mana_ring_gaia', BA + 'aura_ring_gaia'], [
    'The best Band of Mana and Band of Aura: more mana carried, more mana made as you walk.',
], ['ba_gaia'], kind='opt')
# ---- Mystical Agradditions (Mystical Agriculture) and Avaritia Integration's crux
y = MYSTICAL.q
y('mag_paxel', 'Paxels', [MAG + 'inferium_paxel'], [
    '&eMystical Agradditions&r: a pickaxe, axe and shovel in one, in every essence tier.',
], ['ma'], kind='opt')
y('mag_farmland', 'Insanium Farmland', [MAG + 'insanium_farmland*4'], [
    'The sixth tier of essence farmland. Crops on farmland of their tier or higher have a chance of an extra essence.',
], ['insanium'], kind='opt')
y('mag_crux', 'Awakened Draconium Seeds', [MAG + 'awakened_draconium_crux', 'mysticalagriculture:awakened_draconium_seeds'], [
    'Some seeds grow only with a crux under their farmland. The awakened draconium crux is crafted; the seed is infused.',
], ['insanium'], kind='opt')
y('mag_infinity', '&dInfinity Seeds', ['avaritia_integration:infinity_crux', 'mysticalagriculture:infinity_seeds'], [
    'Avaritia Integration\'s crux, crafted from infinity, catalysts and the best essences, lets the infinity seed grow. Infinity from a farm.',
], ['mag_crux', 'uev/start'], kind='opt')
import flower; flower.add(MYSTICAL)   # The Green Revolution as a flower: seeds per tier on the petals
# ---- Aether Redux (Aether)
a = AETHER.q
a('redux_veridium', 'Veridium', [AR + 'veridium_ingot*4'], [
    '&eAether Redux&r adds a metal: veridium ore smelts straight into ingots.',
], ['aether'], kind='quest')
a('redux_infuse', 'Infused Veridium', [AR + 'veridium_pickaxe'], [
    'Right-click a veridium tool with an ambrosium shard and it glows blue, far stronger for a short time.',
], ['redux_veridium', 'ambrosium'], kind='opt')
a('redux_feather', 'Cockatrice Feather', [AR + 'cockatrice_feather'], [
    'Cockatrices drop it. Carried, it guards against some of the Blight\'s dangers; the Feather of Warding made from it also stops Inebriation.',
], ['aether'], kind='opt')
a('redux_bronze', 'Bronze Dungeon Treasures', [AR + 'airbound_cape', AR + 'vampire_amulet'], [
    'From the Bronze Dungeon\'s chests: a cape that lets you double-jump, and an amulet that steals life at night and weakens you by day.',
], ['bronze_key'], kind='opt')
a('redux_valkyrie', 'Valkyrie Spoils', [AR + 'ring_of_construction'], [
    'A rare drop from Valkyries: you reach farther while building. The Valkyrie Queen drops the Grand Victory Medal.',
], ['silver_key'], kind='opt')
a('redux_gold', 'Gold Dungeon Treasures', [AR + 'subzero_crossbow', AR + 'solar_emblem'], [
    'A crossbow that slows what it hits, and the Sun Spirit\'s emblem, which shoots fireballs.',
], ['gold_key'], kind='opt')
a('redux_rings', 'Enchanted Rings', [AR + 'ring_of_wisdom', AR + 'shroom_ring'], [
    'More rings: the Ring of Wisdom from holystone and zanite, the Shroom Ring that can give a burst of adrenaline when your health is low, and the Sentry Ring that throws blue embers at nearby mobs.',
], ['zanite'], kind='opt')
# ---- Ad Astra Extra and the Ad Astra add-on (Space)
s_ = SPACE.q
s_('moons_mars', 'Phobos and Deimos', [AE + 'phobos_rock', AE + 'deimos_rock'], [
    '&eAd Astra Extra&r adds more places to land. The two moons of Mars take a Tier 3 rocket.',
], ['venus'], kind='opt')
s_('jupiter', 'Jupiter and Its Moons', [AE + 'jupiter_rock', AE + 'thebe_rock'], [
    'Tier 5: Jupiter, Thebe, Amalthea, Metis and Adrastea. Gas giants have gas clouds that hurt: do not stand in them.',
], ['outer'], kind='opt')
s_('far_planets', 'Saturn, Uranus and Neptune', [AE + 'saturn_rock', AE + 'uranus_rock', AE + 'neptune_rock'], [
    'Saturn takes a Tier 6 rocket, Uranus and Neptune a Tier 7.',
], ['jupiter'], kind='opt')
s_('fuel_loader', 'Fuel Loader and Rocket Sensor', ['ad_astra_giselle_addon:fuel_loader', 'ad_astra_giselle_addon:rocket_sensor'], [
    'The fuel loader fills a rocket on its pad from pipes; the rocket sensor gives a redstone signal for a rocket nearby.',
], ['launch_pad'], kind='opt')
s_('auto_nasa', 'Automation NASA Workbench', ['ad_astra_giselle_addon:automation_nasa_workbench'], [
    'A NASA workbench that takes its parts from hoppers and pipes, so rockets can be built automatically.',
], ['nasa'], kind='opt')
s_('oxygen_can', 'Oxygen Can', ['ad_astra_giselle_addon:oxygen_can'], [
    'Carries spare oxygen and tops up your suit from your inventory.',
], ['oxygen'], kind='opt')
