"""The last mods without quests (V, 2026-12-10: "finish the rest of the quests"), added to the page each belongs on.
Texts from each mod's own tooltips and language files; tiers from apex_v13_integration.js."""
EV_, SC, SU, TS, CY = 'easy_villagers:', 'securitycraft:', 'supplementaries:', 'tombstone:', 'chaospersists:'

ROWS = {
    'exu': [   # Utilities
        ('ev_villager', 'Easy Villagers', [EV_ + 'villager'], [
            '&eEasy Villagers&r: sneak and right-click a villager to pick it up as an item, then put it in a block. The blocks open at MV.',
        ], ['start'], 'quest'),
        ('ev_trader', 'Trader and Auto Trader', [EV_ + 'trader', EV_ + 'auto_trader'], [
            'A villager in a trader block trades with you like the real thing. The auto trader (HV) does its trades by itself, from a chest and into one.',
        ], ['ev_villager'], 'opt'),
        ('ev_breeding', 'Breeder, Incubator and Converter', [EV_ + 'breeder', EV_ + 'incubator', EV_ + 'converter'], [
            'Two villagers and food in the breeder make babies, the incubator grows them up, the converter cures zombie villagers.',
        ], ['ev_villager'], 'opt'),
        ('ev_farms', 'Farmer and Iron Farm', [EV_ + 'farmer', EV_ + 'iron_farm'], [
            'A villager in the farmer grows a crop; the iron farm (HV) makes iron, the way a village does.',
        ], ['ev_villager'], 'opt'),
        ('sc_reinforce', 'SecurityCraft: Reinforced Blocks', [SC + 'universal_block_reinforcer_lvl1'], [
            '&eSecurityCraft&r: the reinforcer turns blocks into reinforced ones that only you can break. A base nobody can dig into.',
        ], ['start'], 'quest'),
        ('sc_keypad', 'Keypads and Keycards', [SC + 'keypad', SC + 'keycard_reader'], [
            'MV. A keypad opens a door for the right code; a keycard reader for the right card level. Keypad versions of doors, furnaces and barrels lock them away.',
        ], ['sc_reinforce', 'mv/start'], 'opt'),
        ('sc_traps', 'Laser Blocks and Cage Traps', [SC + 'laser_block', SC + 'cage_trap'], [
            'MV. Lasers between two blocks catch anyone walking through; a cage trap closes on whoever steps in.',
        ], ['sc_reinforce', 'mv/start'], 'opt'),
        ('sc_sentry', 'Sentry and Cameras', [SC + 'sentry', SC + 'camera_monitor'], [
            'HV. A sentry shoots intruders; cameras let you watch your base from a monitor.',
        ], ['sc_traps', 'hv/start'], 'opt'),
        ('su_storage', 'Supplementaries: Sack and Jar', [SU + 'sack', SU + 'jar'], [
            '&eSupplementaries&r: a sack carries a few stacks and can be placed; a jar holds liquids, cookies or a small creature and shows what is inside.',
        ], ['start'], 'opt'),
        ('su_tools', 'Rope, Slingshot and Wrench', [SU + 'rope', SU + 'slingshot', SU + 'wrench'], [
            'Rope to climb down and to pull things up, a slingshot that throws blocks and items, a wrench that turns blocks.',
        ], ['su_storage'], 'opt'),
        ('su_redstone', 'Bellows and Faucet', [SU + 'bellows', SU + 'faucet'], [
            'Bellows blow on what is in front of them (a furnace burns faster); a faucet drains a container or barrel below it.',
        ], ['su_storage'], 'opt'),
        ('chance', 'Chance Cubes', ['chancecubes:chance_cube'], [
            'Break it and something happens: good, bad or very strange.',
        ], ['start'], 'opt'),
    ],
    'travel': [   # Getting Around
        ('graves', 'Graves', [TS + 'grave_key'], [
            '&eCorail Tombstone&r: when you die your items stay in a grave. The grave key shows where it is, teleports you there, and you take your things back by right-clicking it or sneaking over it.',
        ], ['start'], 'quest'),
        ('soulbound', 'Book of Soulbound', [TS + 'book_of_soulbound'], [
            'Enchants an item with Soulbound: it stays with you when you die.',
        ], ['graves'], 'opt'),
        ('tablets', 'Tablets of Home and Recall', [TS + 'tablet_of_home', TS + 'tablet_of_recall'], [
            'One takes you to your respawn point, the other to a place it remembers. The tablet of assistance takes you to another player.',
        ], ['graves'], 'opt'),
        ('ankh', 'Ankh of Prayer', [TS + 'ankh_of_prayer'], [
            'Pray at a grave for your soul. Decorative graves are sometimes haunted by souls, and that is where the mod\'s magic starts.',
        ], ['graves'], 'opt'),
        ('explorers_compass', 'Explorer\'s Compass', ['explorerscompass:explorerscompass'], [
            'Pick a structure and the compass points to the nearest one: villages, temples, the other mods\' dungeons.',
        ], ['start'], 'opt'),
    ],
    'worlds': [
        ('lootr', 'Loot for Everyone', ['check'], [
            '&eLootr&r: dungeon chests have their own loot for each player. Your friend opening a chest first does not take yours.',
        ], ['start'], 'tip'),
    ],
    'mobs': [   # Kill All the Things
        ('bomd', 'Bosses of Mass Destruction', ['check'], [
            'Four bosses with their own lairs: the Night Lich in a frozen tower, the Obsidilith in the End, the Nether Gauntlet in a Nether arena and the Void Blossom in a cave deep underground. Each drops something you will not find anywhere else.',
        ], ['start'], 'quest'),
        ('mutants', 'Mutant Monsters', ['mutantmonsters:hulk_hammer', 'mutantmonsters:endersoul_hand'], [
            '&eMutant Monsters&r: huge versions of zombies, skeletons, creepers and endermen. Their drops become weapons: the hulk hammer from the mutant zombie, the endersoul hand from the mutant enderman, skeleton armour from the mutant skeleton\'s bones.',
        ], ['start'], 'opt'),
        ('chaos', 'Chaos Persists', [CY + 'cageempty'], [
            '&eChaos Persists&r brings OreSpawn back: dinosaurs, giant insects, robots and its bosses, Mobzilla, the King and the Queen. An empty cage catches a creature to carry it home.',
        ], ['start'], 'quest'),
        ('chaos_gear', 'Ultimate and Royal Gear', [CY + 'ultimate_chest', CY + 'royal_chest'], [
            'OreSpawn\'s best armour and weapons. The Queen\'s scales and Mobzilla\'s make armour of their own.',
        ], ['chaos'], 'opt'),
    ],
    'space': [   # Space Race
        ('cws', 'Core With Stuff', ['corewithstuff:basic_circuit', 'corewithstuff:basic_wire*4'], [
            '&eCore With Stuff&r adds its own machines for life in space. Its basic circuits and wire come from an HV assembler; its moon has mythril, which smelts straight into ingots.',
        ], ['start'], 'quest'),
        ('cws_air', 'Oxygen and Gravity Generators', ['corewithstuff:oxygen_generator', 'corewithstuff:gravity_generator'], [
            'Air and gravity for a base off-world. The artificial gravity core goes into the gravity generator.',
        ], ['cws'], 'opt'),
        ('cws_airlock', 'Airlock Projector', ['corewithstuff:airlock_projector'], [
            'EV. Projects an airlock field across a doorway: you walk through, the air stays in.',
        ], ['cws', 'ev/start'], 'opt'),
        ('cws_fabricator', 'Fabricator and Holo-Pad', ['corewithstuff:fabricator', 'corewithstuff:hologram_stand'], [
            'EV. The mod\'s workshop and its hologram projector.',
        ], ['cws', 'ev/start'], 'opt'),
    ],
}


def add(chapters):
    byc = {c.key: c for c in chapters}
    for ck, rows in ROWS.items():
        C = byc[ck]
        for key, title, tasks, desc, deps, kind in rows:
            C.q(key, title, tasks, desc, deps, kind=kind)


# ---------------------------------------------------------------- Commands and Community (V, 2026-12-07)
# Player commands checked against the FTB Essentials 2001.2.4 jar: everything below is on by default and needs no
# operator rights (heal, fly, hat, near, kits, tpx, setwarp... do). /discord comes from Discord Integration, a server-side
# mod: it exists only on servers that run it. Nothing here names a key that another mod may also use.
DISCORD = 'https://discord.gg/a8VRt3jmuT'


def community():
    from fw import Chapter
    C = Chapter('community', '&b&lCommands and Community', 'minecraft:writable_book', '', -1,
                'Player commands, teams, claims and the Discord', None, None, xp_base=5)
    C.derive = False
    q = C.q
    q('start', '&b&lCommands and Community', ['check'], [
        'Everything here works on the Apex servers and in single player with cheats off. Type a command in chat; press Tab to finish its name.',
        'Questions, bug reports, builds to show off: come to the Discord.',
        ('url', DISCORD, 'Join the Apex Ascension Discord'),
    ], [], kind='hub')
    q('discord', 'The Discord', ['check'], [
        'On the Apex server &e/discord&r prints the invite in chat; click it to join.',
        'Post crashes with your &elatest.log&r (in the logs folder of the instance) so they can be fixed.',
        ('url', DISCORD, 'Open the invite'),
    ], ['start'], kind='quest')
    q('homes', 'Homes', ['check'], [
        '&e/sethome&r saves where you stand; &e/home&r takes you back. Give them names to keep several: &e/sethome mine&r, &e/home mine&r.',
        '&e/listhomes&r shows them all, &e/delhome <name>&r removes one.',
    ], ['start'], kind='quest')
    q('moving', 'Spawn, Back and Random', ['check'], [
        '&e/spawn&r: back to the world spawn. &e/back&r: to where you last teleported from, or where you died.',
        '&e/rtp&r: somewhere random and far away, for fresh ground to mine.',
    ], ['start'], kind='quest')
    q('tpa', 'Teleport to Friends', ['check'], [
        '&e/tpa <player>&r asks to go to them, &e/tpahere <player>&r asks them to come to you.',
        'They answer with &e/tpaccept&r or &e/tpdeny&r (or click the message).',
    ], ['start'], kind='quest')
    q('warps', 'Warps', ['check'], [
        '&e/listwarps&r shows the places the server has set up, &e/warp <name>&r takes you there.',
    ], ['start'], kind='opt')
    q('handy', 'Handy Ones', ['check'], [
        '&e/trashcan&r opens a bin for junk. &e/enderchest&r opens your ender chest from anywhere.',
        '&e/leaderboard&r compares deaths, play time and more. &e/recording&r and &e/streaming&r put a mark by your name so others know.',
    ], ['start'], kind='opt')
    q('teams', 'Teams', ['check'], [
        'Play together as a team: quest progress, claimed land and allies are shared.',
        '&e/ftbteams party create <name>&r makes one, &e/ftbteams party invite <player>&r asks a friend in.',
    ], ['start'], kind='quest')
    q('claims', 'Claiming Land', ['check'], [
        '&e/ftbchunks claim&r claims the chunk you stand in; &e/ftbchunks unclaim&r gives it back. Nobody outside your team can break or use blocks in your claims.',
        'Claims also show on the world map.',
    ], ['teams'], kind='quest')
    # V made this one in game (2026-12-10); kept with its id
    q('ae_channels', 'AE Channel Reset', ['check'], [
        'Sets AE2 back to its default channel mode. Repeatable every 5 minutes.',
    ], [], kind='opt', xp=0, cmds=['ae2 channelmode default'], raw={'can_repeat': True, 'repeat_cooldown': 300},
      fixed_id='1C1018A8F87F00A3')
    return C
