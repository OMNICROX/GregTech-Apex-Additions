"""More quests for the side pages that were thin (V, 2026-12-10: "some chapters have as little as 10 quests").

Every item id is checked against the item dump. Texts stay with what the mods themselves do; no tier claims, those come
from the recipes. Same row format as ch_misc: (key, title, tasks, description, requirements, kind)."""
IF = 'iceandfire:'; UG = 'undergarden:'; BM = 'bosses_of_mass_destruction:'; MM = 'mutantmonsters:'
AE = 'aether:'; TF = 'twilightforest:'; MC = 'minecraft:'

ROWS = {
    # ---------------------------------------------------------------- Ice and Fire
    'dragons': [
        ('bestiary', 'The Bestiary', [IF + 'bestiary'], [
            'Ice and Fire\'s own book. It starts with a few pages; manuscripts from dungeon chests and dragon hoards add more.',
            'Read the page on a creature before you go looking for it.',
        ], ['start'], 'tip'),
        ('eggs', 'A Dragon Egg', [IF + 'dragonegg_red'], [
            'Eggs lie in dragon roosts and caves, guarded by their mother. Each colour belongs to fire, ice or lightning, and each hatches in its own element.',
            'Stand close when it hatches: a baby dragon bonds with the nearest player.',
        ], ['dragon'], 'quest'),
        ('horn_flute', 'Dragon Horn and Flute', [IF + 'dragon_horn', IF + 'dragon_flute'], [
            'The horn stores a tamed dragon as an item, so it travels in your pocket. The flute calls your dragons to you.',
        ], ['eggs'], 'opt'),
        ('meal', 'Dragon Meal', [IF + 'dragon_meal'], 'Feeding a young dragon speeds its growth. Dragons grow through stages and only carry a rider once they are big enough.', ['eggs'], 'opt'),
        ('dragon_armor', 'Armour for Your Dragon', [IF + 'dragonarmor_iron_body'], 'Dragons wear armour too: head, neck, body and tail pieces in iron, gold, diamond and finally dragonsteel.', ['meal'], 'opt'),
        ('bone_tools', 'Dragonbone Tools', [IF + 'dragonbone_sword', IF + 'dragonbone_pickaxe'], 'Dragon bones make tools that outlast iron and diamond, and a bow and arrows that hit far harder.', ['dragon'], 'quest'),
        ('element_swords', 'Elemental Swords', [IF + 'dragonbone_sword_fire'], 'A dragonbone sword quenched in dragon blood takes on that dragon\'s element: it sets targets alight, freezes them or calls lightning.', ['bone_tools', 'dragon_blood'], 'opt'),
        ('scale_armor', 'Dragonscale Armour', [IF + 'armor_red_chestplate'], 'Scales from a slain dragon make armour in its colour. It resists that dragon\'s breath.', ['scales'], 'opt'),
        ('dragonsteel_gear', 'Dragonsteel Gear', [IF + 'dragonsteel_fire_sword', IF + 'dragonsteel_fire_chestplate'], 'The best tools and armour of the mod, forged from dragonsteel of one element.', ['dragonsteel'], 'quest'),
        ('skull', 'A Dragon Skull', [IF + 'dragon_skull_fire'], 'Proof of a dragon slain. A trophy for the wall, nothing more.', ['dragon'], 'opt'),
        ('cyclops', 'Cyclops', [IF + 'cyclops_eye'], 'Cyclopes keep sheep in caves by the shore. Their eye makes a helmet charm that fights back against mobs.', ['start'], 'opt'),
        ('gorgon', 'The Gorgon', [IF + 'gorgon_head'], 'Her gaze turns you to stone, so fight her with a blindfold or look away. Her head does the same to others.', ['start'], 'opt'),
        ('siren', 'Sirens', [IF + 'siren_flute', IF + 'earplugs'], 'Sirens sing sailors into the water. Earplugs keep the song out; their flute turns the charm on others.', ['start'], 'opt'),
        ('hydra', 'The Hydra', [IF + 'hydra_heart'], 'A swamp hydra grows two heads for every one cut off unless the stump is burned. Its heart heals you while you carry it.', ['start'], 'opt'),
        ('deathworm', 'Death Worms', [IF + 'deathworm_chitin_yellow', IF + 'deathworm_gauntlet_yellow'], 'They swim through desert sand. Their chitin makes armour, and the gauntlet pulls mobs to you like a fishing line.', ['start'], 'opt'),
        ('serpent', 'Sea Serpents', [IF + 'sea_serpent_scales_blue'], 'Huge serpents of the deep ocean. Their scales make tide guardian armour, good under water.', ['start'], 'opt'),
        ('myrmex', 'Myrmex Hives', [IF + 'myrmex_desert_resin', IF + 'myrmex_desert_sword'], 'Giant ant colonies in deserts and jungles. Their resin and chitin make tools, and a royal jelly earns their trust.', ['start'], 'opt'),
        ('pixies', 'Pixies', [IF + 'pixie_dust'], 'Pixies steal items and fly off with them. Their dust makes you float.', ['start'], 'opt'),
        ('dread', 'The Dread Mausoleum', [IF + 'dread_shard', IF + 'dread_queen_sword'], 'In icy lands the Dread Lich and the Dread Queen raise an army of undead. Their shards and the Queen\'s sword are the prize.', ['dragonsteel_gear'], 'opt'),
    ],
    # ---------------------------------------------------------------- The Undergarden
    'undergarden': [
        ('catalyst', 'The Catalyst', [UG + 'catalyst'], 'Lights the portal: a frame of stone bricks, opened with the catalyst.', ['start'], 'quest'),
        ('slingshot', 'Slingshot', [UG + 'slingshot'], 'Fires depthrock pebbles or blisterbombs. A ranged weapon for the first hours down there.', ['undergarden'], 'opt'),
        ('food', 'Food Below', [UG + 'underbeans', UG + 'gloomgourd'], 'Underbeans, gloomgourds and blisterberries grow in the dark. Rotten blisterberries are not food: they make blisterbombs.', ['undergarden'], 'opt'),
        ('ditchbulb', 'Ditchbulbs', [UG + 'ditchbulb'], 'Glowing bulbs on the cave walls. Mash them into paste, or plant them for light.', ['undergarden'], 'opt'),
        ('cloggrum_gear', 'Cloggrum Gear', [UG + 'cloggrum_chestplate', UG + 'cloggrum_shield'], 'The first metal down there: armour, a battleaxe and a shield.', ['cloggrum'], 'opt'),
        ('froststeel', 'Froststeel', [UG + 'froststeel_ingot', UG + 'froststeel_sword'], 'Found in the frozen parts. Froststeel weapons slow what they hit.', ['cloggrum'], 'quest'),
        ('utherium_gear', 'Utherium Gear', [UG + 'utherium_chestplate', UG + 'utherium_sword'], 'Utherium is poison to the rotspawn, the corrupted creatures of the Undergarden; its weapons hit them far harder.', ['utherium'], 'opt'),
        ('regalium', 'Regalium', [UG + 'regalium_crystal'], 'A rare crystal of the deepest caves.', ['undergarden'], 'opt'),
        ('masticator', 'The Masticator', [UG + 'masticated_chestplate'], 'A boss that chews through stone. Its scales make a chestplate.', ['froststeel'], 'opt'),
        ('forgotten_guardian', 'The Forgotten Guardian', [UG + 'forgotten_battleaxe'], 'Guards the ruins of the people who lived here. Forgotten metal from those ruins makes the best tools of the dimension.', ['forgotten'], 'opt'),
        ('discs', 'Music of the Deep', [UG + 'music_disc_relict'], 'The Undergarden has its own music discs, found in its ruins.', ['undergarden'], 'opt'),
    ],
    # ---------------------------------------------------------------- mobs
    'mobs': [
        ('lich', 'Night Lich', [BM + 'soul_star'], 'Bosses of Mass Destruction\'s lich haunts a tower in snowy lands. It drops soul stars.', ['bomd'], 'opt'),
        ('obsidilith', 'Obsidilith', [BM + 'obsidian_heart'], 'A living obsidian monolith in the End. Its heart is the prize.', ['bomd'], 'opt'),
        ('gauntlet', 'The Gauntlet', [BM + 'blazing_eye'], 'A giant fist of blackstone in the Nether, with one burning eye.', ['bomd'], 'opt'),
        ('void_blossom', 'Void Blossom', [BM + 'void_thorn', BM + 'void_lily'], 'A carnivorous plant boss deep underground. It drops void thorns and lilies.', ['bomd'], 'opt'),
        ('mutant_creeper', 'Mutant Creeper', [MM + 'creeper_shard'], 'Mutant Monsters\' creeper: it jumps, charges and blows up more than once. Its shard does the same.', ['mutants'], 'opt'),
        ('mutant_zombie', 'Mutant Zombie', [MM + 'hulk_hammer'], 'Slams the ground hard enough to throw you. The hulk hammer lets you do the same.', ['mutants'], 'opt'),
        ('mutant_enderman', 'Mutant Enderman', [MM + 'endersoul_hand'], 'Throws blocks and teleports you around. The endersoul hand picks up blocks and throws them.', ['mutants'], 'opt'),
        ('mutant_skeleton', 'Mutant Skeleton Armour', [MM + 'mutant_skeleton_chestplate'], 'Built from the bones a mutant skeleton drops: a set that makes your arrows hit harder.', ['mutants'], 'opt'),
        ('wither', 'The Wither', [MC + 'nether_star'], 'Vanilla\'s own boss: three wither skeleton skulls on soul sand. GregTech wants its stars.', ['start'], 'quest'),
        ('dragon_egg', 'The Ender Dragon', [MC + 'dragon_head'], 'Kill her again and again: each fight is a chance at her head, and her breath bottles up for potions.', ['start'], 'opt'),
        ('totem', 'Cheating Death', [MC + 'totem_of_undying'], 'Evokers in woodland mansions and raids drop totems. Hold one and the next death does not happen.', ['start'], 'opt'),
    ],
    # ---------------------------------------------------------------- vanilla worlds
    'worlds': [
        ('ancient_city', 'The Ancient City', [MC + 'echo_shard'], 'Deep under the mountains, quiet as a library: the warden hears every step. Echo shards make a recovery compass.', ['start'], 'opt'),
    ],
    # ---------------------------------------------------------------- The Aether
    'aether': [
        ('moa', 'A Moa of Your Own', [AE + 'blue_moa_egg'], 'Moa eggs hatch in an incubator. A grown moa is a mount that glides, and some can jump more than once.', ['aether'], 'opt'),
        ('swet', 'Swets and Aechor Petals', [AE + 'swet_ball', AE + 'aechor_petal'], 'Swet balls are the Aether\'s slime; aechor plants drop petals that feed moa chicks.', ['aether'], 'opt'),
        ('amber', 'Golden Amber', [AE + 'golden_amber'], 'Golden oaks drop amber when you strip them with gravitite or zanite tools. It makes golden darts and parachutes.', ['ambrosium'], 'opt'),
        ('cloud_staff', 'Cloud Staff', [AE + 'cloud_staff'], 'Summons two cloud sentries that fight for you.', ['aether_altar'], 'opt'),
        ('accessories', 'Aether Accessories', [AE + 'iron_ring', AE + 'golden_gloves'], 'Rings, pendants, gloves and capes go in the Aether\'s accessory slots: the ice ring freezes water you walk on, the regeneration stone heals you slowly.', ['aether'], 'opt'),
        ('dungeon_weapons', 'Dungeon Weapons', [AE + 'valkyrie_lance', AE + 'flaming_sword'], 'Dungeon treasure: the Valkyrie lance reaches further than any sword, the flaming sword sets targets on fire.', ['silver_key'], 'opt'),
        ('armor_sets', 'Dungeon Armour', [AE + 'valkyrie_chestplate', AE + 'phoenix_chestplate'], 'Valkyrie armour lets you fly for a while; phoenix armour makes you immune to fire, and in water it turns to obsidian armour.', ['gold_key'], 'opt'),
    ],
    # ---------------------------------------------------------------- The Twilight Forest
    'twilight': [
        ('trophies', 'Trophies', [TF + 'naga_trophy', TF + 'lich_trophy'], 'Every Twilight boss drops its trophy, and every trophy unlocks the next part of the map. Mount them on the wall.', ['lich'], 'opt'),
        ('naga_armor', 'Naga Scale Armour', [TF + 'naga_chestplate'], 'From the Naga\'s scales: armour that shrugs off knockback.', ['naga'], 'opt'),
        ('scepters', 'The Lich\'s Scepters', [TF + 'twilight_scepter', TF + 'lifedrain_scepter'], 'The Lich drops one of four scepters: twilight bolts, lifedrain, zombie summoning or fortification shields.', ['lich'], 'opt'),
        ('charms', 'Charms', [TF + 'charm_of_life_1', TF + 'charm_of_keeping_1'], 'A charm of life saves you from death once; a charm of keeping keeps your hotbar or more when you die.', ['lich'], 'opt'),
        ('maze', 'Mazebreaker and Ore Meter', [TF + 'mazebreaker_pickaxe', TF + 'ore_meter'], 'Labyrinth loot: a pickaxe made for maze stone, and a meter that counts the ores around you.', ['minoshroom'], 'opt'),
        ('steeleaf_gear', 'Steeleaf and Ironwood Gear', [TF + 'steeleaf_chestplate', TF + 'ironwood_chestplate'], 'Two cheap sets for the early forest: ironwood repairs over time, steeleaf grows from steeleaf leaves.', ['ironwood'], 'opt'),
        ('knight_gear', 'Knightmetal Gear', [TF + 'knightmetal_chestplate', TF + 'block_and_chain'], 'Knightmetal armour turns damage aside; the block and chain is a flail that breaks blocks too.', ['knightmetal'], 'opt'),
        ('fiery_gear', 'Fiery Gear', [TF + 'fiery_chestplate', TF + 'fiery_sword'], 'From fiery ingots: armour and tools that set targets alight and smelt what they mine.', ['fiery'], 'opt'),
        ('carminite', 'Carminite and the Dark Tower', [TF + 'carminite', TF + 'towerwood'], 'The Ur-Ghast\'s tower: carminite from its ghastlings, towerwood that turns to the dark wood\'s blocks.', ['ur_ghast'], 'opt'),
        ('yeti_gear', 'Yeti and Arctic Armour', [TF + 'yeti_chestplate', TF + 'arctic_chestplate'], 'The Alpha Yeti\'s fur makes armour that freezes attackers; arctic armour keeps out the cold.', ['yeti'], 'opt'),
        ('bows', 'Twilight Bows', [TF + 'triple_bow', TF + 'seeker_bow'], 'Loot bows: the triple bow fires three arrows, the seeker bow\'s arrows home in, the ender bow swaps places with what it hits.', ['naga'], 'opt'),
        ('magic_trees', 'Magic Trees', [TF + 'time_sapling', TF + 'mining_sapling'], 'Trees with a core that works on its own: the tree of time speeds up what is around it, the miner\'s tree digs ores toward you, the sorting tree sorts chests.', ['twilight'], 'opt'),
        ('beans', 'Magic Beans', [TF + 'magic_beans'], 'Plant them on uberous soil and climb the beanstalk to the giants\' castles in the clouds, where the giant pickaxe waits.', ['twilight'], 'opt'),
        ('giant_pickaxe', 'Giant Pickaxe', [TF + 'giant_pickaxe'], 'A giant\'s tool: it mines a block as big as itself.', ['beans'], 'opt'),
    ],
}


def add(chapters):
    byc = {c.key: c for c in chapters}
    for ck, rows in ROWS.items():
        C = byc[ck]
        for key, title, tasks, desc, deps, kind in rows:
            C.q(key, title, tasks, desc, deps, kind=kind)
