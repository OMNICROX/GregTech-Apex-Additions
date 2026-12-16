"""The Green Revolution drawn as a flower (V, 2026-12-10: "follow the flower tree like gtnh ... start at the base of the
sprout and go up with the blocks and the progression and the seeds are unlocked when you reach the middle to the petals").

Stem (bottom to top): the blocks of Mystical Agriculture. Middle: the seed base. Petals: one per essence tier, the tier's
essence first, then every seed of that tier. Leaves on the stem: tools, soul jars, the Cultivation Array and the
Seed Synthesizer with its GregTech metal seeds by voltage.

Seed tiers come from the infusion recipes in the recipe dump (the essence each seed recipe asks for); GregTech seeds from
the Seed Synthesizer recipes. Seeds with no recipe in the pack (MA compat crops whose material is missing) are left out."""
import math
import json
import os

MA = 'mysticalagriculture:'
HERE = os.path.dirname(os.path.abspath(__file__))

# (key, colour, essence, seeds by name stem)
TIERS = [
    ('inferium', '&a', 'Inferium', 'air deepslate dirt earth fire ice stone water wood'),
    ('prudentium', '&2', 'Prudentium', 'amethyst chicken coal coral cow dye fish honey mystical_flower nature nether pig saltpeter sheep '
                                       'slime squid sulfur turtle'),
    ('tertium', '&6', 'Tertium', 'amethyst_bronze certus_quartz cloggrum copper creeper glowstone iron ironwood manasteel nether_quartz '
                                 'obsidian pig_iron prismarine rabbit redstone skeleton sky_stone slimesteel spider steeleaf zombie'),
    ('imperium', '&b', 'Imperium', 'ardite blaze elementium end enderman experience fiery_ingot fluix froststeel ghast gold knightmetal '
                                   'lapis_lazuli rose_gold soulium utherium'),
    ('supremium', '&c', 'Supremium', 'blaze_cube diamond draconium dragon_bone emerald hepatizon manyullyn netherite queens_slime regalium '
                                     'terrasteel wither_skeleton'),
    ('insanium', '&5', 'Insanium', 'crystal_matrix fire_dragonsteel gaia_spirit ice_dragonsteel lightning_dragonsteel'),
]
MOBS = set('chicken cow fish pig sheep slime squid turtle creeper rabbit skeleton spider zombie blaze enderman ghast wither_skeleton'.split())

# GregTech metal seeds by Seed Synthesizer voltage: (voltage key, name, one seed for the task, all seeds)
GT = [
    ('lv', 'LV', 'bronze', 'antimony bismuth bronze cobalt_brass pyrope wrought_iron'),
    ('mv', 'MV', 'aluminium', 'aluminium beryllium brass cinnabar cobalt magnalium manganese nickel opal ruby rutile sapphire '
                              'soldering_alloy sterling_silver tin topaz yellow_garnet'),
    ('hv', 'HV', 'stainless_steel', 'bismuth_bronze chromium damascus_steel electrum gadolinium germanium grossular lazurite lead neodymium '
                                    'olivine potin realgar red_alloy stainless_steel steel'),
    ('ev', 'EV', 'titanium', 'almandine andradite apatite battery_alloy cupronickel gallium_arsenide gallium invar malachite '
                             'nickel_zinc_ferrite platinum quartzite red_garnet rose_gold rtm_alloy silver sodalite spessartine '
                             'tellurium titanium uvarovite vanadium_steel zinc'),
    ('iv', 'IV', 'tungsten_carbide', 'black_steel blue_alloy blue_topaz green_sapphire monazite palladium stellite_100 '
                                     'titanium_tungsten_carbide tungsten_carbide uranium_235 watertight_steel yttrium'),
    ('luv', 'LuV', 'iridium', 'black_bronze europium hastelloy_c_276 hastelloy_x holmium hsla_steel hsse indium iridium kanthal '
                              'molybdenum_disilicide molybdenum naquadah nichrome niobium niobium_titanium osmiridium plutonium_241 '
                              'rhodium_plated_palladium rhodium samarium silicon tantalum_carbide tungsten vanadium zeron_100'),
    ('zpm', 'ZPM', 'tungsten_steel', 'duranium incoloy_ma_956 indium_gallium_phosphide plutonium ruridit ruthenium tantalum thorium '
                                     'titanium_carbide tungsten_steel ultimet uranium'),
    ('uv', 'UV', 'naquadria', 'americium enriched_naquadah hssg maraging_steel_300 naquadria osmium thulium trinium tritanium'),
    ('uhv', 'UHV', 'neutronium', 'darmstadtium hsss naquadah_alloy neutronium'),
]

ROOT = {'prudentium': 'tiers'}   # tier -> key of its quest (older keys kept so progress stays)
STEM = ['start', 'ma', 'prosperity', 'crystal', 'altar']     # bottom to top; the middle is first_seed
EXTRAS = {'imperium': ['master_crystal'], 'supremium': ['awakening', 'awakened'],
          'insanium': ['mag_farmland', 'mag_crux', 'mag_infinity']}
LEAVES = [   # (stem quest it grows from, side -1 left / 1 right, angle in degrees, keys)
    ('prosperity', -1, 195, ['watering_can', 'mag_paxel', 'farmland', 'accelerator', 'harvester']),
    ('crystal', 1, -20, ['souls']),
    ('synth', 1, 0, ['gt_' + g[0] for g in GT]),   # cultivation and synth sit on the leaf's stalk, placed by hand
]
KEEP_CROSS = {'start': ['stone/begin'], 'cultivation': ['lv/assembler'], 'mag_infinity': ['uev/start']}


def _names():
    try:
        return json.load(open('/tmp/names.json'))
    except Exception:
        return {}


def _title(names, sid, stem):
    return names.get(sid) or stem.replace('_', ' ').title() + ' Seeds'


def add(C):
    """Quests: tier roots, one per seed, one per GregTech voltage. Rewrites the middle and the essence quests."""
    names = _names()
    by = {q.key.split('/', 1)[1]: q for q in C.quests}
    q = C.q
    mid = by['first_seed']
    mid.title, mid.tasks, mid.kind = '&2&lIn Bloom', [MA + 'prosperity_seed_base*4'], 'hub'
    mid.desc = ['Every seed starts as a &eProsperity Seed Base&r: put it in the middle of the altar, the crop\'s material and '
                'essence on the pedestals, and start it with a wand.',
                'Each petal around this flower is one tier of seeds. A petal opens with its essence; the seeds in it need '
                'that essence on the altar.']
    by['altar'].tasks = [MA + 'infusion_altar']
    roots = {}
    for i, (k, col, name, seeds) in enumerate(TIERS):
        r = by.get(ROOT.get(k, k)) or q(k, '', [], [], [])
        ess = ('mysticalagradditions:' if k == 'insanium' else MA) + k + '_essence'
        r.title = f'{col}Tier {i + 1}: {name}'
        r.tasks = [MA + 'inferium_seeds'] if k == 'inferium' else [ess + '*4']
        n = len(seeds.split())
        if k == 'inferium':
            r.desc = ['The first essence, from mobs and inferium ore, and the seed that grows it.',
                      f'{n} crops grow at tier 1: the elements and the basic blocks.']
        else:
            prev = TIERS[i - 1][2].lower()
            r.desc = [f'Four {prev} essence and an infusion crystal make one {name.lower()}.',
                      f'{n} crops grow at tier {i + 1}' + (' (and the two below come with their crux).' if k == 'insanium' else '.')]
        r.kind = 'main'
        roots[k] = r
        for s in seeds.split():
            sid = f'{MA}{s}_seeds'
            d = [f'A tier {i + 1} crop: it grows {s.replace("_", " ")} essence.']
            if s in MOBS: d.append('Mob seed: the altar also wants a soul jar filled with that mob.')
            q('seed_' + s, _title(names, sid, s), [sid], d, [], kind='opt')
    for v, vn, rep, seeds in GT:
        ss = seeds.split()
        ns = [names.get(f'{MA}gt_{s}_seeds', s.replace('_', ' ').title() + ' Seeds').replace(' Seeds', '') for s in ss]
        q('gt_' + v, f'&7{vn} Metal Seeds', [f'{MA}gt_{rep}_seeds'], [
            f'An {vn} Seed Synthesizer makes {len(ss)} seeds: ' + ', '.join(ns) + '.',
            'Any one of them completes this quest\'s idea; the task asks for ' + ns[ss.index(rep)] + '.',
        ], [], kind='quest')


def _petal(n, ox, oy, angle, r0, step=1.2, wmax=None):
    """Positions for n quests in a teardrop along `angle` (degrees, screen space: y down) from (ox, oy)."""
    if wmax is None: wmax = 1 if n <= 2 else 2 if n <= 5 else 3 if n <= 11 else 4
    up = list(range(1, wmax + 1)); down = list(range(wmax - 1, 0, -1))
    k = 0
    while sum(up) + wmax * k + sum(down) < n: k += 1
    rows = up + [wmax] * k + down
    while sum(rows) > n:   # take the extra off the tip end
        for j in range(len(rows) - 1, -1, -1):
            if rows[j] > 1 or sum(rows) - n >= rows[j]:
                rows[j] -= 1
                break
        rows = [w for w in rows if w > 0]
    a = math.radians(angle)
    ax, ay = math.cos(a), math.sin(a)
    px, py = -ay, ax
    out = []
    for j, w in enumerate(rows):
        d = r0 + j * step
        for i in range(w):
            o = (i - (w - 1) / 2) * step
            out.append((round(ox + ax * d + px * o, 2), round(oy + ay * d + py * o, 2)))
    return out


def _blob(n, ox, oy, angle, start, taken, KIND, ratio=0.55, pitch=1.1):
    """n grid cells (pitch 1.1) filling a teardrop along `angle` from (ox, oy), starting `start` out: the cells that sit
    deepest inside an ellipse, skipping cells that would touch a quest already placed. Returned base first."""
    A = math.sqrt(max(n, 1) * pitch * pitch / (math.pi * ratio)) + 0.3
    B = A * ratio
    D = start + A
    a = math.radians(angle); ax, ay = math.cos(a), math.sin(a)
    cx, cy = ox + ax * D, oy + ay * D
    cells = []
    R = int(A / pitch) + 3
    gx, gy = round(cx / pitch), round(cy / pitch)
    for i in range(gx - R, gx + R + 1):
        for j in range(gy - R, gy + R + 1):
            x, y = i * pitch, j * pitch
            u = (x - ox) * ax + (y - oy) * ay - D
            v = -(x - ox) * ay + (y - oy) * ax
            # teardrop: narrower towards the base
            w = B * (0.65 + 0.35 * max(-1.0, min(1.0, u / A)))
            cells.append(((u / A) ** 2 + (v / w) ** 2, u, x, y))
    cells.sort()
    out = []
    for score, u, x, y in cells:
        if len(out) == n: break
        if all(max(abs(x - tx), abs(y - ty)) >= (1.0 + ts) / 2 + 0.08 for tx, ty, ts in taken):
            out.append((u, x, y)); taken.append((x, y, 1.0))
    out.sort()
    return [(round(x, 3), round(y, 3)) for u, x, y in out]


def layout(ch):
    by = {q.key.split('/', 1)[1]: q for q in ch.quests}
    full = lambda k: 'mystical/' + k
    for q in ch.quests:   # dependencies are drawn by hand here; only the planned cross-chapter ones stay
        q.deps = list(KEEP_CROSS.get(q.key.split('/', 1)[1], []))
        q.hide = False
    # stem
    ys = [12.6, 10.6, 8.7, 6.9, 5.1]
    for i, k in enumerate(STEM):
        q = by[k]; q.x, q.y = 0.0, ys[i]
        if i: q.deps.append(full(STEM[i - 1]))
    mid = by['first_seed']; mid.x, mid.y = 0.0, 0.0; mid.deps = [full('altar')]
    from fw import KIND
    for i, (k, col, name, seeds) in enumerate(TIERS):   # the tier roots ring the middle
        ang = 150 + i * 48
        r = by[ROOT.get(k, k)]
        r.x, r.y = round(2.7 * math.cos(math.radians(ang)), 2), round(2.7 * math.sin(math.radians(ang)), 2)
    fixed = STEM + ['first_seed'] + [ROOT.get(t[0], t[0]) for t in TIERS]
    taken = [(by[k].x, by[k].y, KIND[by[k].kind][0]) for k in fixed]
    # petals: spread over the top 240 degrees, tier 1 on the left, round clockwise to tier 6 on the right
    for i, (k, col, name, seeds) in enumerate(TIERS):
        ang = 150 + i * 48
        r = by[ROOT.get(k, k)]
        r.deps = [full('first_seed')] + ([full(ROOT.get(TIERS[i - 1][0], TIERS[i - 1][0]))] if i else [])
        keys = EXTRAS.get(k, []) + ['seed_' + s for s in seeds.split()]
        for kk, (x, y) in zip(keys, _blob(len(keys), 0.0, 0.0, ang, 3.2, taken, KIND)):
            q = by[kk]; q.x, q.y = x, y
            q.deps += [full(ROOT.get(k, k))]
            q.hide = kk != keys[0]   # one line from the root into its petal
        if k == 'supremium': by['awakened'].deps = [full('awakening')]; by['awakened'].hide = False
        if k == 'insanium':
            by['mag_infinity'].deps = [full('mag_crux'), 'uev/start']; by['mag_infinity'].hide = False
            by['mag_crux'].hide = False
    # leaves
    cu, sy = by['cultivation'], by['synth']
    cu.x, cu.y = 2.3, by['ma'].y; sy.x, sy.y = 4.4, by['ma'].y - 0.3
    cu.deps += [full('ma')]
    taken += [(cu.x, cu.y, KIND[cu.kind][0]), (sy.x, sy.y, KIND[sy.kind][0])]
    for stem, side, ang, keys in LEAVES:
        s = by[stem]
        pts = _blob(len(keys), s.x, s.y, ang, 0.3, taken, KIND, ratio=0.45)
        for j, (kk, (x, y)) in enumerate(zip(keys, pts)):
            q = by[kk]; q.x, q.y = x, y
            q.deps += [full(stem)]
            q.hide = j > 0
    syn = by['synth']; syn.deps = [full('cultivation')]; syn.hide = False
    for v, *_ in GT:
        q = by['gt_' + v]
        q.deps = [full('synth'), f'{v}/start']
        q.hide = v != 'lv'   # one line from the Synthesizer into its leaf
    by['awakening'].deps = [full('supremium')]
    by['master_crystal'].deps = [full('imperium')]
    by['mag_farmland'].deps = [full('insanium')]
    by['mag_crux'].deps = [full('insanium')]
    probs = []
    qs = ch.quests
    for a in range(len(qs)):
        for b in range(a + 1, len(qs)):
            A, B = qs[a], qs[b]
            need = (KIND[A.kind][0] + KIND[B.kind][0]) / 2 + 0.05
            if max(abs(A.x - B.x), abs(A.y - B.y)) < need: probs.append((A.key, B.key))
    return probs


def _settle(qs, KIND, pitch=1.1, gap=0.08):
    """Quests are squares on screen, so rotated rows touch at the corners. The stem, the middle and the tier roots stay
    where they are; every other quest goes to the free cell of a 1.1 grid nearest its ideal spot, in order, so petals
    keep their teardrop and nothing overlaps."""
    fixed = set(STEM + ['first_seed'] + [ROOT.get(t[0], t[0]) for t in TIERS])
    placed = [q for q in qs if q.key.split('/', 1)[1] in fixed]

    def free(q, x, y):
        s = KIND[q.kind][0]
        return all(max(abs(x - p.x), abs(y - p.y)) >= (s + KIND[p.kind][0]) / 2 + gap for p in placed)

    for q in qs:
        if q in placed: continue
        cx, cy = round(q.x / pitch), round(q.y / pitch)
        cands = sorted(((cx + dx) * pitch, (cy + dy) * pitch) for dx in range(-4, 5) for dy in range(-4, 5))
        cands.sort(key=lambda c: (c[0] - q.x) ** 2 + (c[1] - q.y) ** 2)
        for x, y in cands:
            if free(q, x, y):
                q.x, q.y = round(x, 3), round(y, 3); break
        placed.append(q)
