"""Goal pages, one row per tier (V, 2026-12-10): a Multiblocks page whose rows open with that tier's hull and circuit,
and Armor and Weapons pages sorted the same way, with accessories (curio / bauble slot items) on the Weapons page.
Built after every other chapter (build.py) so a multiblock that already has a quest elsewhere reuses its first line."""
import json, os, re
from fw import Chapter

HERE = os.path.dirname(os.path.abspath(__file__))
TIERS = ['lv', 'mv', 'hv', 'ev', 'iv', 'luv', 'zpm', 'uv', 'uhv', 'uev', 'uiv', 'uxv', 'opv', 'max']
NAME = {'lv': 'LV', 'mv': 'MV', 'hv': 'HV', 'ev': 'EV', 'iv': 'IV', 'luv': 'LuV', 'zpm': 'ZPM', 'uv': 'UV', 'uhv': 'UHV',
        'uev': 'UEV', 'uiv': 'UIV', 'uxv': 'UXV', 'opv': 'OpV', 'max': 'MAX'}
COLOR = {'lv': '&7', 'mv': '&b', 'hv': '&6', 'ev': '&5', 'iv': '&9', 'luv': '&d', 'zpm': '&c', 'uv': '&3', 'uhv': '&4',
         'uev': '&a', 'uiv': '&2', 'uxv': '&e', 'opv': '&9', 'max': '&c'}
# the circuit that opens each row: the first one of that tier a player makes (from UEV on, the universal circuit)
CIRCUIT = {'lv': 'gtceu:basic_electronic_circuit', 'mv': 'gtceu:good_electronic_circuit', 'hv': 'gtceu:advanced_integrated_circuit',
           'ev': 'gtceu:nano_processor_assembly', 'iv': 'gtceu:quantum_processor_assembly', 'luv': 'gtceu:crystal_processor_assembly',
           'zpm': 'gtceu:wetware_processor_assembly', 'uv': 'gtceu:wetware_processor_computer', 'uhv': 'gtceu:wetware_processor_mainframe',
           'uev': 'extendedfeatures:uev_universal_circuit', 'uiv': 'extendedfeatures:uiv_universal_circuit',
           'uxv': 'extendedfeatures:uxv_universal_circuit', 'opv': 'extendedfeatures:opv_universal_circuit', 'max': None}

# GregTech's own multiblocks and the add-ons' (GTAA's come from its guide pages): id -> (tier, line)
GT = {
    'gtceu:electric_blast_furnace': ('lv', 'Smelts the metals that need heat. Its coils set how hot it gets.'),
    'gtceu:multi_smelter': ('mv', 'A furnace for many stacks at once.'),
    'gtceu:pyrolyse_oven': ('mv', 'Bakes logs into charcoal and the oils and gases of wood.'),
    'gtceu:implosion_compressor': ('mv', 'Crushes dust into gems with explosives.'),
    'gtceu:vacuum_freezer': ('hv', 'Cools hot ingots and freezes gases into liquids.'),
    'gtceu:large_chemical_reactor': ('hv', 'Every chemical reactor recipe, plus the big ones only it can run.'),
    'gtceu:distillation_tower': ('hv', 'Splits a fluid into all its fractions at once, one per layer.'),
    'gtceu:cracker': ('hv', 'Cracks fuels with steam or hydrogen into lighter ones.'),
    'gtceu:cleanroom': ('hv', 'A sealed room for recipes that need clean air: the better circuits.'),
    'gtceu:steam_large_turbine': ('hv', 'Steam into a lot of power.'),
    'gtceu:gas_large_turbine': ('hv', 'Gas fuels into power.'),
    'gtceu:large_assembler': ('hv', 'An assembler with parallels.'),
    'gtceu:large_electrolyzer': ('hv', 'An electrolyzer with parallels.'),
    'gtceu:alloy_blast_smelter': ('ev', 'Mixes alloys straight into the molten metal, skipping the mixer and the furnace.'),
    'gtceu:large_maceration_tower': ('ev', 'A macerator with parallels, for whole ore lines.'),
    'gtceu:large_centrifuge': ('ev', 'A centrifuge with parallels.'),
    'gtceu:assembly_line': ('iv', 'Builds the parts that need research: put in the data, feed the inputs in order.'),
    'gtceu:plasma_large_turbine': ('iv', 'Plasma into enormous power.'),
    'gtceu:large_engraving_laser': ('iv', 'Wafers and lenses in bulk.'),
    'gtceu:luv_fusion_reactor': ('luv', 'Fuses light elements into heavy ones, and makes plasma.'),
    'gtceu:large_mixer': ('luv', 'A mixer with parallels.'),
    'gtceu:research_station': ('zpm', 'Researches the newest recipes with computation.'),
    'gtceu:high_performance_computation_array': ('zpm', 'The computation the research station runs on.'),
    'gtceu:mega_blast_furnace': ('zpm', 'A blast furnace with huge parallels.'),
    'gtceu:mega_vacuum_freezer': ('zpm', 'A vacuum freezer with huge parallels.'),
    'gtceu:zpm_fusion_reactor': ('zpm', 'The second fusion reactor.'),
    'gtceu:uv_fusion_reactor': ('uv', 'The third fusion reactor.'),
    'gtca:green_house': ('mv', 'Grows saplings and crops into logs and food.'),
    'gtca:isamill': ('ev', 'Grinds ore into milled ore for the Flotation Cell.'),
    'gtca:flotation_cell_regulator': ('ev', 'Turns milled ore into froth, with far more of the rare metals.'),
    'gtca:nano_forge': ('iv', 'Makes nanites.'),
    'gtca:comet': ('iv', 'Shoots particles: protons, neutrons, ions.'),
    'gtca:pcb_factory_mki': ('uv', 'Circuit boards in bulk.'),
    'gtca:tegmark_forge': ('uhv', 'Adamantium, orundum and ohriharukon from particles.'),
    'extendedfeatures:large_gas_collector': ('ev', 'Air, nether air and ender air with parallels.'),
    'extendedfeatures:expanded_assembly_line': ('zpm', 'An assembly line without ordered inputs.'),
    'extendedfeatures:rock_processing_plant': ('ev', 'Rock breaker output into useful dusts and gases.'),
    'extendedfeatures:synthesis_vessel': ('luv', 'Whole chemical lines in one cycle.'),
    'extendedfeatures:universal_disassembly_machine': ('luv', 'Takes machines and components apart.'),
    'extendedfeatures:matrix_data_relay': ('luv', 'A wireless databank.'),
    'extendedfeatures:robust_alloy_materializer': ('zpm', 'Alloy blast recipes with perfect overclocks.'),
}


def _guide():
    root = os.path.normpath(os.path.join(HERE, '../../../src/main/resources/assets/gtapexadditions/guides/gtapexadditions/guide/multiblocks'))
    out = {}
    for f in sorted(os.listdir(root)):
        if not f.endswith('.md') or f == 'multiblocks-index.md': continue
        s = open(os.path.join(root, f)).read()
        ids = re.findall(r'item_ids:\n((?:- .*\n)+)', s)
        ids = re.findall(r'- (\S+)', ids[0]) if ids else []
        tier = re.search(r'\*\*Tier:\*\* ([A-Za-z]+)', s)
        body = s.split('**Tier:**', 1)[-1].split('\n', 2)[-1].strip().split('\n\n')[0]
        body = re.sub(r'\[([^\]]+)\]\([^)]*\)', r'\1', body).replace('**', '').replace('\n', ' ')
        for i in ids[:1]:
            if tier: out[i] = (tier.group(1).lower(), body)
    return out


def _first_lines(chapters):
    out = {}
    for ch in chapters:
        for q in ch.quests:
            if len(q.tasks) == 1 and q.desc and q.tasks[0].split('*')[0] not in out:
                d = q.desc[0] if isinstance(q.desc[0], str) else ''
                out[q.tasks[0].split('*')[0]] = (ch.key, q.key, re.sub(r'&.', '', d))
    return out


def multiblocks(chapters, names):
    """names: item id -> display name (from the game's item dump)."""
    C = Chapter('multiblocks', '&6Multiblock Goals', 'gtceu:electric_blast_furnace', 'side', 48,
                'Every big machine, by tier: each row opens with that tier\'s hull and circuit', None, None, xp_base=25)
    C.derive = False
    C.q('start', '&6&lMultiblock Goals', ['check'], [
        'Every multiblock in the pack, sorted by the tier it unlocks at. Each row opens when you hold that tier\'s machine hull and its first circuit; then every multiblock of that tier is a goal.',
        'Press &eU&r on a controller in the recipe viewer to see the structure in 3D.',
        '>Many of these are on the tier pages too. Finishing one there finishes it here.',
    ], ['lv/start'], kind='hub')
    found = dict(GT)
    for i, (t, line) in _guide().items():
        if t in NAME and i in names: found[i] = (t, line)
    # the recipes say later than the guide (tier pages moved these too): CAL needs grade 3 purified water
    # (and the UIV machines below are made from tesseracts, transcendent metal or UXV nanites)
    for i, t in {'gtapexadditions:component_assembly_line': 'zpm',
                 **{'gtapexadditions:' + m: 'uxv' for m in ('dyson_sphere_launch_site', 'dyson_sphere_ray_receiving_station',
                    'integrated_assembly_facility', 'phase_change_cube', 'crystal_builder', 'horizontal_compressor',
                    'micro_spacetime_fabricatorio')}}.items():
        if i in found: found[i] = (t, found[i][1])
    known = _first_lines(chapters)
    prev = 'start'
    for t in TIERS:
        rows = [(i, line) for i, (tt, line) in found.items() if tt == t and i in names]
        if not rows: continue
        tasks = [f'gtceu:{t}_machine_hull'] + ([CIRCUIT[t]] if CIRCUIT[t] else [])
        C.q(f'row_{t}', f'{COLOR[t]}&l{NAME[t]} Multiblocks', tasks, [
            f'A {NAME[t]} machine hull and a {NAME[t]} circuit: the {len(rows)} multiblocks of this tier open from here.',
        ], [prev], kind='main')
        for i, line in sorted(rows, key=lambda r: names[r[0]]):
            k = 'mb_' + i.split(':')[1]
            if k in {q.key.split('/', 1)[1] for q in C.quests}: continue
            text = line or (known.get(i, ('', '', ''))[2])
            C.q(k, names[i], [i], [text] if text else [], [f'row_{t}'], kind='quest')
        prev = f'row_{t}'
    return C


# ---------------------------------------------------------------- armor, weapons and accessories
ROW_STONE = ('stone', '&7&lStone and Steam Age', 'check', 'Gear you can make before electricity.')
ROW_WORLDS = ('worlds', '&2&lFound in Other Worlds', 'check', 'Gear from bosses, dungeons and the materials of other dimensions. It follows those worlds, not the voltage tiers.')

ARMOR = [
    ('stone', [
        ('travelers', 'Traveler\'s Gear', ['tconstruct:travelers_chestplate'], 'Tinkers\' light armour of copper and leather, with room for many modifiers.'),
        ('bronze', 'Bronze Armour', ['gtceu:bronze_chestplate'], 'GregTech\'s first metal armour.'),
        ('manasteel', 'Manasteel Armour', ['botania:manasteel_chestplate'], 'Botania\'s armour: it repairs itself with mana from your inventory.'),
        ('plate', 'Plate Armour', ['tconstruct:plate_chestplate'], 'Tinkers armour built like tools on the anvil: plating and maille of any metal.'),
    ]),
    ('lv', [
        ('hazmat', 'Hazmat Suit', ['gtceu:hazmat_chestpiece'], 'Keeps GregTech\'s toxic and radioactive materials from hurting you.'),
        ('living', 'Living Armour', ['bloodmagic:livingplate'], 'Blood Magic\'s armour learns: running, fighting and taking hits level up its upgrades.'),
        ('mystical', 'Mystical Armour', ['mysticalagriculture:inferium_chestplate'], 'An armour set for every essence tier, each stronger than the last.'),
    ]),
    ('mv', [
        ('terrasteel', 'Terrasteel Armour', ['botania:terrasteel_chestplate'], 'Botania\'s best plain armour, from the terrestrial plate.'),
    ]),
    ('hv', [
        ('nano', 'NanoMuscle Suite', ['gtceu:nanomuscle_chestplate'], 'GregTech\'s first powered suit: it runs on EU and takes hits while it has charge.'),
        ('space_suit', 'Space Suit', ['ad_astra:space_suit'], 'Air to breathe away from Earth. Fill it at an oxygen loader.'),
        ('elementium', 'Elementium Armour', ['botania:elementium_chestplate'], 'Pixies come to your aid when you are hit.'),
    ]),
    ('ev', [
        ('adv_nano', 'Advanced NanoMuscle', ['gtceu:advanced_nanomuscle_chestplate'], 'The chestplate gains a jetpack.'),
        ('netherite_suit', 'Netherite Space Suit', ['ad_astra:netherite_space_suit'], 'A space suit that takes the heat of Venus and Mercury.'),
    ]),
    ('iv', [
        ('quark', 'QuarkTech Suite', ['gtceu:quarktech_chestplate'], 'GregTech\'s strongest suit before the advanced one: powered protection that stops almost everything.'),
        ('quantum_ae', 'Quantum Armour', ['advanced_ae:quantum_chestplate'], 'Advanced AE\'s armour: cards for flight, magnet, auto-feeding from your network and more.'),
        ('alfsteel', 'Alfsteel Armour', ['mythicbotany:alfsteel_chestplate'], 'Mythic Botany\'s armour, past terrasteel.'),
    ]),
    ('luv', [
        ('wyvern', 'Wyvern Armour', ['draconicevolution:wyvern_chestpiece'], 'Draconic armour: a shield that soaks up hits and recharges from energy. Modules add flight, speed and more.'),
    ]),
    ('zpm', [
        ('adv_quark', 'Advanced QuarkTech', ['gtceu:advanced_quarktech_chestplate'], 'The QuarkTech chestplate with flight.'),
        ('draconic', 'Draconic Armour', ['draconicevolution:draconic_chestpiece'], 'A bigger shield and more module slots.'),
    ]),
    ('uv', [
        ('chaotic', 'Chaotic Armour', ['draconicevolution:chaotic_chestpiece'], 'The best Draconic has.'),
    ]),
    ('uev', [
        ('infinity', '&dInfinity Armour', ['avaritia:infinity_chestplate'], 'Nothing gets through. The full set flies.'),
    ]),
    ('worlds', [
        ('twilight', 'Twilight Armour', ['twilightforest:naga_chestplate', 'twilightforest:knightmetal_chestplate', 'twilightforest:fiery_chestplate'], 'Naga scale from the first boss, knightmetal from the goblin knights\' armour shards, fiery armour from the Hydra\'s blood.'),
        ('yeti', 'Arctic and Yeti Jackets', ['twilightforest:yeti_chestplate'], 'Furs from the snowy end of the Twilight Forest.'),
        ('aether', 'Aether Armour', ['aether:zanite_chestplate', 'aether:gravitite_chestplate'], 'Zanite grows stronger as it wears; gravitite lets you jump higher.'),
        ('aether_dungeon', 'Dungeon Armour', ['aether:valkyrie_chestplate', 'aether:neptune_chestplate', 'aether:phoenix_chestplate'], 'Valkyrie armour lets you fly for a moment, Neptune armour swims, Phoenix armour shrugs off fire.'),
        ('undergarden', 'Undergarden Armour', ['undergarden:cloggrum_chestplate', 'undergarden:froststeel_chestplate', 'undergarden:utherium_chestplate'], 'The metals of the world below.'),
        ('dragonsteel', 'Dragonsteel Armour', ['iceandfire:dragonsteel_fire_chestplate'], 'Ice and Fire\'s best, from dragon blood and iron at a dragonforge.'),
    ]),
]

WEAPONS = [
    ('stone', [
        ('tinkers_sword', 'A Sword of Your Own', ['tconstruct:sword'], 'Tinkers\' sword, built from parts of whatever metal hits hardest.'),
        ('gt_sword', 'GregTech Swords', ['gtceu:bronze_sword'], 'GregTech makes a sword of every metal it knows.'),
        ('manasteel_sword', 'Manasteel Sword', ['botania:manasteel_sword'], 'Repairs itself with mana.'),
        ('artifacts', 'Artifacts', ['check'], '&eArtifacts&r are found, not made: chests in dungeons and mineshafts, and the mimics that pretend to be chests. Each goes in an accessory slot.'),
        ('art_move', 'Artifacts: Getting Around', ['check'], 'Bunny Hoppers jump higher and stop fall damage, Running Shoes sprint faster and step up blocks, a Cloud in a Bottle double-jumps, Aqua-Dashers run on water and the Helium Flamingo swims through the air for a while.'),
        ('art_fight', 'Artifacts: Fighting', ['check'], 'The Power Glove hits harder, Feral Claws swing faster, the Fire Gauntlet sets targets alight, the Vampiric Glove heals you as you hit, and the pendants strike back at whatever hits you.'),
        ('art_defend', 'Artifacts: Staying Alive', ['check'], 'The Crystal Heart adds health, the Cross Necklace makes you invincible longer after a hit, the Obsidian Skull shrugs off fire once it burns you, and the Chorus Totem teleports you away from a hit that would kill you.'),
        ('art_util', 'Artifacts: Handy Ones', ['check'], 'The Lucky Scarf adds Fortune, the Golden Hook more experience, the Universal Attractor pulls items to you, Night Vision Goggles see in the dark, and the Pickaxe Heater smelts ores as you mine them.'),
        ('hearts', 'Heart Canisters', ['bhc:red_heart_canister'], '&eBaubley Heart Canisters&r: monsters drop hearts; melted into canisters they add permanent extra health from an accessory slot. Red, yellow, green and blue, each harder to get, and the heart amulet holds them all.'),
        ('pets', 'Inventory Pets', ['check'], '&eInventory Pets&r: tiny pets that live in your inventory. Each one gives its own power while you keep it fed with nuggets.'),
    ]),
    ('lv', [
        ('travel_belt', 'Travel Belt and Mana Ring', ['botania:travel_belt', 'botania:mana_ring'], 'Botania accessories: run faster and step up blocks; the mana ring (it needs a mana tablet, LV here) carries more mana for your tools.'),
        ('sentient', 'Sentient Sword', ['bloodmagic:soulsword'], 'Collects demon will from what it kills; more will, more damage.'),
        ('mystical_sword', 'Mystical Swords and Bows', ['mysticalagriculture:inferium_sword'], 'A sword, bow and crossbow for every essence tier.'),
    ]),
    ('mv', [
        ('terra_blade', 'Terra Blade', ['botania:terra_sword'], 'Fires a mana beam on a full swing.'),
        ('cleaver', 'Cleaver', ['tconstruct:cleaver'], 'Tinkers\' heavy blade: it takes heads.'),
    ]),
    ('hv', [
        ('wing_ring', 'Chicken Wing Rings', ['extrautilitiesreborn:chicken_wing_ring'], 'Faster movement; the advanced ring stops fall damage too.'),
        ('charms', 'Cyclic Charms', ['cyclic:charm_void', 'cyclic:glove_climb'], 'Accessories: the void charm saves you from falling out of the world, the gloves climb walls.'),
        ('elementium_sword', 'Elementium Sword', ['botania:elementium_sword'], 'Botania\'s elven blade.'),
    ]),
    ('ev', [
        ('nano_saber', 'Nano Saber', ['gtceu:nano_saber'], 'GregTech\'s powered blade.'),
        ('angel_ring', '&bAngel Ring', ['gtapexadditions:angel_ring'], 'Creative flight from an accessory slot.'),
        ('tiara', 'Flugel Tiara', ['botania:flight_tiara'], 'Botania\'s flight, paid in mana.'),
    ]),
    ('iv', [
        ('etheric', 'Etheric Sword and Kikoku', ['extrautilitiesreborn:etheric_sword', 'extrautilitiesreborn:kikoku'], 'Extra Utilities\' unstable blades.'),
        ('alfsteel_sword', 'Alfsteel Sword', ['mythicbotany:alfsteel_sword'], 'Mythic Botany\'s sword.'),
        ('greatest_rings', 'Greatest Rings', ['mythicbotany:aura_ring_greatest', 'mythicbotany:andwari_ring'], 'Mythic Botany\'s accessories: the greatest band of aura, and Andwari\'s ring.'),
        ('talisman', 'Charm Talisman', ['cyclic:charm_ultimate'], 'Four Cyclic charms in one accessory.'),
    ]),
    ('luv', [
        ('wyvern_weapons', 'Wyvern Sword and Bow', ['draconicevolution:wyvern_sword', 'draconicevolution:wyvern_bow'], 'Draconic\'s first weapons: they run on energy and take modules.'),
    ]),
    ('zpm', [
        ('draconic_weapons', 'Draconic Sword, Bow and Staff', ['draconicevolution:draconic_sword', 'draconicevolution:draconic_bow'], 'Stronger, with more module slots.'),
    ]),
    ('uv', [
        ('chaotic_weapons', 'Chaotic Sword, Bow and Staff', ['draconicevolution:chaotic_sword', 'draconicevolution:chaotic_bow'], 'The best Draconic has.'),
    ]),
    ('uev', [
        ('cosmos', '&dSword of the Cosmos', ['avaritia:infinity_sword'], 'Kills anything.'),
        ('heavens', 'Longbow of the Heavens', ['avaritia:infinity_bow'], 'Avaritia\'s infinity bow, and the infinity crossbow beside it.'),
    ]),
    ('worlds', [
        ('twilight_blades', 'Twilight Blades', ['twilightforest:fiery_sword', 'twilightforest:knightmetal_sword', 'twilightforest:ice_sword'], 'Fiery, knightmetal and ice swords from the forest\'s bosses and their loot.'),
        ('twilight_bows', 'Twilight Bows and Scepters', ['twilightforest:triple_bow', 'twilightforest:twilight_scepter'], 'Bows that fire three arrows or seek their target, and scepters from the Lich.'),
        ('dragonbone', 'Dragonbone and Dragonsteel', ['iceandfire:dragonbone_sword', 'iceandfire:dragonsteel_fire_sword'], 'Ice and Fire\'s weapons, from the bones and blood of dragons.'),
        ('tide', 'Tide Trident', ['iceandfire:tide_trident'], 'Ice and Fire\'s trident of the sea.'),
        ('aether_swords', 'Aether Weapons', ['aether:zanite_sword', 'aether:gravitite_sword', 'aether:valkyrie_lance'], 'Zanite, gravitite and the Valkyrie lance, which reaches far.'),
        ('aether_acc', 'Aether Accessories', ['aether:iron_gloves', 'aether:zanite_ring', 'aether:agility_cape'], 'The Aether\'s accessory slots: gloves add armour and damage, rings and pendants add small powers, capes change how you move.'),
    ]),
]


def gear_page(key, title, icon, order, subtitle, intro, rows):
    C = Chapter(key, title, icon, 'side', order, subtitle, None, None, xp_base=25)
    C.derive = False
    C.q('start', title.replace('&', '&') + '', ['check'], intro, ['stone/begin'], kind='hub')
    prev = 'start'
    for t, items in rows:
        if t == 'stone': rk, rt, rtask, rd = ROW_STONE
        elif t == 'worlds': rk, rt, rtask, rd = ROW_WORLDS
        else: rk, rt, rtask, rd = t, f'{COLOR[t]}&l{NAME[t]} Gear', f'gtceu:{t}_machine_hull', f'Gear you can make at {NAME[t]}.'
        rdeps = ['start', 'worlds/start'] if t == 'worlds' else [prev]
        C.q(f'row_{rk}', rt, [rtask], [rd], rdeps, kind='main')
        for k, tt, tasks, d in items:
            C.q(k, tt, tasks, [d], [f'row_{rk}'], kind='quest')
        if t != 'worlds': prev = f'row_{rk}'
    return C


def build(chapters):
    names = {k: re.sub('§.', '', v) for k, v in json.load(open('/mnt/user-data/uploads/Apex Ascension/kubejs/apex_quest_items.json'))['items']}
    mb = multiblocks(chapters, names)
    armor = gear_page('armor', '&9Armor', 'gtceu:quarktech_chestplate', 49, 'Every armour set, from bronze to infinity', [
        'Every armour set in the pack, sorted by the tier you can make it at. Rows open with that tier\'s machine hull; the last row is armour found in other worlds.',
    ], ARMOR)
    weapons = gear_page('weapons', '&cWeapons and Accessories', 'draconicevolution:draconic_sword', 50, 'Swords, bows and accessory-slot items by tier', [
        'Weapons and accessories (the items that go in curio / bauble slots), sorted by the tier you can make them at. Rows open with that tier\'s machine hull; the last row is gear found in other worlds.',
    ], WEAPONS)
    return [mb, armor, weapons]
