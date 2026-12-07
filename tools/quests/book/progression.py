"""Side pages read as a line of big quests, like the tier pages: each page's steps are made "main" and chained in the
order a player meets them, and the small quests hang off the step they belong to. Applied after the chapters are built
(build.py), so the pages themselves stay as they were written. Format: key -> (kind or None, deps or None)."""

M, Q, O = 'main', 'quest', 'opt'

PAGES = {
    # Twilight Forest: the bosses in the order the forest's own progression (and GT New Horizons' page) gives them
    'twilight': {
        'twilight': (M, None), 'naga': (M, ['twilight']), 'lich': (M, ['naga']), 'minoshroom': (M, ['lich']),
        'hydra': (M, ['minoshroom']), 'phantoms': (M, ['hydra']), 'ur_ghast': (M, ['phantoms']), 'yeti': (M, ['ur_ghast']),
        'snow_queen': (M, ['yeti']), 'lamp': (M, ['snow_queen']),
        'magic_map': (Q, ['twilight']), 'sapphire': (Q, ['twilight']), 'ironwood': (O, ['twilight']), 'uncrafting': (O, ['twilight']),
        'ore_magnet': (O, ['naga']), 'fiery': (O, ['hydra']), 'knightmetal': (O, ['phantoms']), 'ruina': (O, ['ur_ghast']),
    },
    'aether': {
        'aether': (M, None), 'ambrosium': (M, ['aether']), 'aether_altar': (M, ['ambrosium']), 'bronze_key': (M, ['aether_altar']),
        'silver_key': (M, ['bronze_key']), 'gold_key': (M, ['silver_key']),
        'gravitite': (Q, ['aether_altar']), 'zanite': (O, ['ambrosium']), 'bauxite': (Q, ['aether']), 'parachute': (O, ['aether']),
    },
    'undergarden': {
        'undergarden': (M, None), 'cloggrum': (M, ['undergarden']), 'rare_earth': (M, ['cloggrum']), 'uranium': (M, ['rare_earth']),
        'utherium': (O, ['cloggrum']), 'forgotten': (O, ['cloggrum']),
    },
    'dragons': {
        'dragon': (M, None), 'dragon_blood': (M, ['dragon']), 'dragonforge': (M, ['dragon_blood']), 'dragonsteel': (M, ['dragonforge']),
        'scales': (O, ['dragon']),
    },
    'mobs': {'data_model': (M, None)},
    'stones': {
        'dwarf_star': (M, None), 'gauntlet': (M, None), 'space_stone': (M, ['gauntlet']), 'time_stone': (M, ['space_stone']),
        'mind_stone': (M, ['time_stone', 'worlds/end']), 'power_stone': (M, ['mind_stone', 'space/glacio']),
        'reality_stone': (M, ['power_stone']), 'soul_stone': (M, ['reality_stone']),
        'kree_ship': (O, ['dwarf_star']), 'temple': (O, ['dwarf_star']), 'thanos': (O, ['gauntlet']),
    },
    'worlds': {
        'blaze': (M, None), 'scheelite': (M, ['end']), 'sheldonite': (M, ['scheelite']), 'naquadah': (M, ['sheldonite']),
    },
    'heroes': {
        'lead_circuit': (M, None), 'vibranium': (M, None), 'flux_crystal': (Q, ['lead_circuit']),
        'spider': (M, ['suit_stand']), 'web_shooters': (Q, None), 'cap_suit': (O, ['suit_stand']), 'superman': (O, ['suit_stand']),
        'sentry': (O, ['suit_stand']), 'sun_totem': (O, ['sentry']),
        'moon_knight': (M, ['suit_stand']), 'lunar_stone': (M, None),
        'uru': (M, ['suit_stand']), 'galvan': (M, None), 'machined': (M, None), 'omnitrix_bench': (M, ['quartz_circuit', 'machined']),
    },
    'exu': {
        'enchanted': (M, None),
        'compressed': (Q, None), 'glass': (O, ['compressed']), 'drum': (O, ['compressed']), 'trash': (O, ['user']), 'clock': (O, ['user']),
        'spikes': (O, ['enchanted']), 'bag': (O, ['enchanted']), 'feather': (Q, ['enchanted']),
        'user': (M, ['enchanted']), 'ender_core': (M, ['user']),
    },
    'travel': {
        'anchor': (M, ['waystone']), 'megatorch': (M, ['anchor']), 'elevator': (O, ['waystone']), 'wand': (O, ['anchor']),
        'gadget': (O, ['anchor']), 'collector': (O, ['megatorch']),
    },
    'storage': {
        'iron': (M, None), 'gold': (M, None), 'diamond': (M, None), 'backpack': (M, ['copper']), 'bp_iron': (M, None),
        'bp_gold': (M, None), 'bp_diamond': (M, None), 'controller': (M, ['backpack']),
    },
    'logistics': {
        'fluid_pipe': (M, None), 'pipe_wrench': (Q, ['fluid_pipe']), 'manager': (M, ['fluid_pipe']), 'computer': (M, ['manager']),
    },
    'avaritia': {'lattice': (M, None), 'record': (Q, ['lattice']), 'double': (Q, ['lattice']), 'blaze': (O, ['lattice'])},
}


def apply(chapters):
    for ch in chapters:
        rules = PAGES.get(ch.key)
        if not rules: continue
        byk = {q.key.split('/', 1)[1]: q for q in ch.quests}
        for key, (kind, deps) in rules.items():
            q = byk.get(key)
            if q is None:
                print('progression: no quest', ch.key + '/' + key); continue
            if kind: q.kind = kind
            if deps is not None:
                q.deps = [d if '/' in d else f'{ch.key}/{d}' for d in deps]
                q.deps0 = list(q.deps)
