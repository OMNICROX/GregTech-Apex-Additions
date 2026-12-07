"""Pack-wide recipe check from the game's own recipe dump (kubejs/apex_quest_recipes.json, written by
apex_quest_dump.js at world load). Run from tools/quests/book:  python3 ../../recipes/check.py
What it can see: which items and fluids go in and out of every recipe, the recipe's machine and voltage tier.
What it cannot see: amounts, chances, anything a machine does in code (beamline, HNN), loot, mob drops, trades.
"""
import sys, json, re, collections, importlib
sys.path.insert(0, '.')
import reach, rgraph
from reach import R, N, base, FLUIDS, have, mapped, PROD
# recipes, veins and code-made outputs added after the dump was written (tools/recipes/planned.json); they make the
# check answer "would it work with what is about to be installed". Set APEX_NO_PLANNED=1 to check the dump alone.
import os
_P = json.load(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'planned.json')))
PLANNED = {k: v for k, v in _P.items() if k != 'recipes'} if os.environ.get('APEX_NO_PLANNED') else json.load(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'planned.json')))
for r in PLANNED.get('recipes', []):
    R.append(r)
    for o in r['o'] + r['fo']: PROD.setdefault(o, []).append(r)
TW = ['ULV', 'LV', 'MV', 'HV', 'EV', 'IV', 'LuV', 'ZPM', 'UV', 'UHV', 'UEV', 'UIV', 'UXV', 'OpV', 'MAX']
INF = 99
OURS = ('gtapexadditions:', 'apex:', 'kubejs:')
name = lambda i: f"{N.get(i, '')} ({i})" if i in N else i
tw = lambda t: TW[t] if 0 <= t < 15 else 'never'

# ---- the lowest tier at which each thing can be made: max of the recipe's voltage, its machine, its inputs ----
tier = collections.defaultdict(lambda: INF)
for b in base: tier[b] = 0
for f in FLUIDS: tier[f] = 0
# the world also gives: ores of every vein (reach.py skips the ones that also have a recipe), the veins the pack's own
# scripts and GT Community Additions add, and a few fluids and blocks no recipe makes
VEIN_EXTRA = ['germanite', 'fayalite', 'green_fuchsite', 'red_fuchsite', 'red_zircon', 'yellow_limonite', 'sphalerite', 'ohriharukon']
for i in N:
    ns, p = i.split(':', 1)
    if ns in reach.GTNS and (p.startswith('raw_') or p.endswith('_ore')):
        mat = p[4:] if p.startswith('raw_') else None
        if (mat and (mat in reach.vein_mats or mat in VEIN_EXTRA)) or (p.endswith('_ore') and any(p.endswith(m + '_ore') for m in list(reach.vein_mats) + VEIN_EXTRA)):
            tier[i] = 0
WORLD = ['minecraft:lava_bucket', 'minecraft:water_bucket', 'minecraft:milk_bucket', 'botania:livingrock', 'botania:livingwood_log', 'minecraft:milk', 'bloodmagic:life_essence_fluid', 'gtceu:rubber_sapling', 'gtceu:rubber_log', 'gtceu:marble', 'gtceu:red_granite',
         'gtceu:sticky_resin', 'gtceu:rubber_leaves']
for i in WORLD: tier[i] = 0
# vanilla tools / armour / shield: their recipes were removed by RadsTinkersConstructMod until 2026-11-30 (mod removed),
# so the old dump lacks them; they are craftable again
REMOVED = re.compile(r'minecraft:(shield|(wooden|stone|iron|golden|diamond|netherite)_(sword|pickaxe|axe|shovel|hoe)|(leather|chainmail|iron|golden|diamond|netherite)_(helmet|chestplate|leggings|boots))$')
for i in N:
    if REMOVED.match(i): tier[i] = 0
why = {}
# the machine list is older than the pack: drop machines that no longer exist, add the ones it does not know
MANUAL = {'gtapexadditions:mana_nexus': 'gtapexadditions:alfheim_teleportation_array', **PLANNED.get('machines', {})}
for t, m in MANUAL.items(): mapped[t] = {m}
for t in list(mapped):
    mapped[t] = {m for m in mapped[t] if m in N}
    if not mapped[t]: del mapped[t]
# made inside a machine by its own code (GTNA's Eye of Harmony and Forge of the Gods), so no recipe shows them:
# counted as obtainable at OpV
for f in ['gtna:space_time', 'gtna:universium', 'gtna:white_dwarf_matter', 'gtna:black_dwarf_matter', 'gtna:magmatter',
          'gtna:magnetohydrodynamically_constrained_star_matter', 'gtna:raw_star_matter']: tier[f] = 13
for f, t in PLANNED.get('code_made', {}).items(): tier[f] = t
for i in PLANNED.get('world', []): tier[i] = 0
def machine_tier(t):
    if t.startswith('minecraft:') or t not in mapped: return 0
    return min(tier[m] for m in mapped[t])
TP = re.compile(r'(ulv|lv|mv|hv|ev|iv|luv|zpm|uv|uhv|uev|uiv|uxv|opv|max|lp|hp)_')
MULTI = {t for t, ms in mapped.items() if any(not TP.match(m.split(':', 1)[1]) for m in ms)}
SKIP_TYPES = {'minecraft:smithing_transform', 'minecraft:smithing_trim', 'quark:smithing_rune'}
def level(r):
    # inputs of these are not in the dump (they would look free), and the NaN certificate's voltage overflows
    if r['id'] == 'gtceu:extruder/nan_certificate' or (r['t'] in SKIP_TYPES and not [a for a in r['i'] if a]): return (INF, 'not in the dump')
    lv = r.get('tier', 0) if r['t'].split(':')[0] in reach.GTNS else 0
    if lv > 0 and r['t'] in MULTI: lv -= 1   # a multiblock with two energy hatches runs recipes one tier above its hatches
    worst = (lv, 'voltage')
    mt = machine_tier(r['t'])
    if mt > worst[0]: worst = (mt, 'machine ' + r['t'])
    for alt in r['i']:
        if not alt: continue
        a = min(alt, key=lambda x: tier[x])
        if tier[a] > worst[0]: worst = (tier[a], a)
    for f in r.get('fi', []):
        if tier[f] > worst[0]: worst = (tier[f], f)
    return worst
def solve():
    changed = True
    while changed:
        changed = False
        for n, r in enumerate(R):
            lv, _ = level(r)
            if lv >= INF: continue
            for o in r['o'] + r.get('fo', []):
                if lv < tier[o]: tier[o] = lv; why[o] = n; changed = True
solve()
# things of other mods whose only recipes need the thing itself (repairing, slab <-> block, duplication): they come from
# the world, mobs or loot. Assumed findable, and listed, because the dump cannot tell.
ASSUMED = []
for _ in range(6):
    new = []
    for i in list(N):
        if tier[i] < INF or i.split(':')[0] in reach.GTNS or REMOVED.match(i): continue
        rs = PROD.get(i, [])
        def self_fed(r):
            for alt in r['i']:
                if alt and min(tier[a] for a in alt) >= INF: return True
            return any(tier[f] >= INF for f in r.get('fi', []))
        if rs and all(self_fed(r) and (i in [a for alt in r['i'] for a in alt] or len(r['i']) <= 2) for r in rs): new.append(i)
    if not new: break
    for i in new: tier[i] = 0
    ASSUMED += new
    solve()

out = []
P = out.append
P(f'Assumed to come from the world, mobs or loot (other mods, only self-referring recipes): {len(ASSUMED)} items, e.g. ' + ', '.join(ASSUMED[:25]) + '\n')

# ---- A. things nothing can make ----
unreach = [i for i in N if tier[i] >= INF]
P(f'## A. Items that cannot be made or found: {len(unreach)} of {len(N)}\n')
byns = collections.Counter(i.split(':')[0] for i in unreach)
P('By mod: ' + ', '.join(f'{k} {v}' for k, v in byns.most_common(25)) + '\n')
def leaves(item, seen=()):
    if tier[item] < INF: return set()
    if item in seen: return set()
    rs = PROD.get(item, [])
    if not rs: return {item}
    best = None
    for r in rs[:6]:
        miss = set()
        for alt in r['i']:
            if alt and min(tier[a] for a in alt) >= INF: miss |= leaves(sorted(alt)[0], seen + (item,))
        for f in r.get('fi', []):
            if tier[f] >= INF: miss |= leaves(f, seen + (item,))
        if machine_tier(r['t']) >= INF: miss |= {'MACHINE ' + r['t']}
        if best is None or len(miss) < len(best): best = miss
        if len(seen) > 10: break
    return best if best else {'LOOP ' + item}
sys.setrecursionlimit(10000)
block = collections.Counter(); blocked_by = collections.defaultdict(list)
ORESTEP = re.compile(r':(crushed_|purified_|refined_|impure_|pure_|raw_)|_ore$|_indicator$|_bucket$')
focus = [i for i in unreach if i.split(':')[0] in reach.GTNS and not ORESTEP.search(i)]
for i in focus:
    for l in leaves(i):
        block[l] += 1; blocked_by[l].append(i)
P(f'GregTech-family items among them, not counting ore-processing steps of ores that have no vein: {len(focus)}. Root causes (what is missing, how many items it blocks):\n')
for l, c in block.most_common(60):
    P(f'- {c:4d}  {name(l)}' + ('' if c == 1 and blocked_by[l][0] == l else '  e.g. ' + ', '.join(blocked_by[l][:3])))
P('')
ours_un = [i for i in unreach if i.startswith('gtapexadditions:') and not i.endswith('_bucket')]
P(f'Ours ({len(ours_un)}): ' + ', '.join(sorted(x.split(":")[1] for x in ours_un)) + '\n')

# ---- B. quests ----
import build
chs = [importlib.import_module(m).C for m in build.CHAPTERS]
import ch_pages, ch_mods   # the book as built: pages carved out and the quests already moved to their real tier
chs += ch_pages.PAGES + ch_mods.PAGES
keys = ['ulv', 'lv', 'mv', 'hv', 'ev', 'iv', 'luv', 'zpm', 'uv', 'uhv', 'uev', 'uiv', 'uxv', 'opv', 'max']
def item_tier(i):
    if tier[i] < INF or not i.endswith('_bucket'): return tier[i]
    ns, p = i[:-7].split(':', 1)
    return min([tier[f] for f in (ns + ':' + p, 'gtceu:' + p) if f in tier] or [INF])
late, never, total, gate = [], [], 0, 0
for ch in chs:
    page = keys.index(ch.key) if ch.key in keys else None
    for q in ch.quests:
        for t in q.tasks:
            if ':' not in t or t.startswith('dim:'): continue
            i = t.split('*')[0]; total += 1
            it = item_tier(i)
            if it >= INF: never.append((ch.key, q.key, i)); continue
            if page is not None and it > page:
                if q.key.split('/')[-1] == keys[min(14, page + 1)] and it == page + 1: gate += 1; continue
                late.append((page, q.key, i, it))
P(f'## B. Quests: {total} item tasks checked\n')
P(f'### Quest items that cannot be made or found ({len(never)})\n')
for ck, qk, i in never: P(f'- {qk}: {name(i)}  <- ' + ', '.join(name(l) for l in list(leaves(i))[:4]))
P(f'\n### Quests on a tier page whose item needs a later tier ({len(late)}; {gate} "reach the next tier" quests not counted)\n')
for page, qk, i, it in sorted(late, key=lambda x: (x[0], x[3] - x[0]), reverse=False):
    r = R[why[i]] if i in why else None
    cause = level(r)[1] if r else ''
    P(f'- {qk} ({TW[page]} page): {name(i)} needs {tw(it)}' + (f' because of {name(cause)} [{r["id"]}]' if r else ''))
P('')

# ---- C. our recipes whose voltage says one tier and whose ingredients need a later one ----
P('## C. Our recipes labelled lower than they really are (2 tiers or more)\n')
rows = []
for r in R:
    if not r['id'].startswith(OURS) or r['t'].split(':')[0] not in reach.GTNS: continue
    lv, cause = level(r)
    if lv >= INF or lv - r.get('tier', 0) < 2: continue
    rows.append((lv - r.get('tier', 0), r, lv, cause))
P(f'{len(rows)} recipes. Largest gaps first (voltage -> real tier, what forces it):\n')
seen = collections.Counter()
for gap, r, lv, cause in sorted(rows, key=lambda x: -x[0]):
    k = (r['t'], cause)
    seen[k] += 1
    if seen[k] > 2: continue
    P(f'- {r["id"]}: {tw(r.get("tier", 0))} -> {tw(lv)} because of {name(cause)}')
P('\nSame cause repeated more than twice is listed twice only. Count by cause: ' + ', '.join(f'{name(c)} x{n}' for (t, c), n in seen.most_common(12)) + '\n')
dead = [r for r in R if r['id'].startswith(OURS) and level(r)[0] >= INF]
P(f'### Our recipes that can never run ({len(dead)})\n')
dc = collections.Counter()
for r in dead:
    for alt in r['i']:
        if alt and min(tier[a] for a in alt) >= INF: dc[sorted(alt)[0]] += 1
    for f in r.get('fi', []):
        if tier[f] >= INF: dc[f] += 1
    if machine_tier(r['t']) >= INF: dc['MACHINE ' + r['t']] += 1
for c, n in dc.most_common(40): P(f'- {n:4d} recipes wait on {name(c)}  <- ' + ', '.join(name(l) for l in list(leaves(c) if not c.startswith('MACHINE') else [c])[:3]))
P('')

# ---- D. two recipes one machine cannot tell apart ----
P('## D. Recipe conflicts (same machine, same items and fluids in, different result)\n')
groups = collections.defaultdict(list)
for r in R:
    if r['t'].split(':')[0] not in reach.GTNS or r['t'].startswith('minecraft'): continue
    if 'crafting' in r['t'] or r['t'] in ('gtceu:research_station', 'gtceu:scanner'): continue
    key = (r['t'], tuple(sorted(tuple(sorted(a)) for a in r['i'] if a)), tuple(sorted(r.get('fi', []))))
    groups[key].append(r)
conf = [g for g in groups.values() if len(g) > 1 and len({(tuple(x['o']), tuple(x.get('fo', []))) for x in g}) > 1]
mine = [g for g in conf if any(x['id'].startswith(OURS) for x in g)]
P(f'{len(conf)} groups in the whole pack (amounts are not in the dump, so some of these differ only by quantity and are fine); {len(mine)} involve a recipe of ours:\n')
for g in mine[:60]: P('- ' + g[0]['t'] + ': ' + '  |  '.join(x['id'] + ' -> ' + ','.join((x['o'] + x.get('fo', []))[:2]) for x in g[:4]))
P('')

# ---- E. machines ----
P('## E. Machines\n')
types = collections.Counter(r['t'] for r in R)
for t, n in types.most_common():
    if t not in mapped: continue
    mt = machine_tier(t)
    if mt >= INF: P(f'- {t}: {n} recipes, but none of its machines can be made ({", ".join(sorted(mapped[t])[:3])})')
P('')
early = []
for t in types:
    if t not in mapped or not t.startswith('gtapexadditions:'): continue
    mt = machine_tier(t)
    lows = [r.get('tier', 0) for r in R if r['t'] == t]
    if mt < INF: early.append((t, mt, min(lows), max(lows), types[t]))
P('Our machines: when the controller can first be made, and the voltage range of its recipes:\n')
for t, mt, lo, hi, n in sorted(early, key=lambda x: x[1]): P(f'- {t.split(":")[1]}: controller {tw(mt)}, {n} recipes {tw(lo)}-{tw(hi)}' + ('  <-- recipes below the controller tier never matter' if lo < mt - 1 else ''))
# ---- F. tier skips: something named for a tier that can be made at a lower one ----
P('\n## F. Tier skips: named for one tier, makeable at a lower one\n')
skips = []
for i in N:
    ns, p = i.split(':', 1)
    if ns not in reach.GTNS: continue
    m = re.match(r'(ulv|lv|mv|hv|ev|iv|luv|zpm|uv|uhv|uev|uiv|uxv|opv|max)_', p)
    if not m or tier[i] >= INF: continue
    named = keys.index(m.group(1))
    if tier[i] < named - 1 and i in why: skips.append((named - tier[i], i, named))
P(f'{len(skips)} items are makeable two or more tiers below their name. By kind:\n')
kinds = collections.Counter(re.sub(r'^(ulv|lv|mv|hv|ev|iv|luv|zpm|uv|uhv|uev|uiv|uxv|opv|max)_', '', i.split(':', 1)[1]) for g, i, n in skips)
P(', '.join(f'{k} x{v}' for k, v in kinds.most_common(40)) + '\n')
shown = collections.Counter()
for gap, i, named in sorted(skips, reverse=True):
    k = re.sub(r'^[a-z]+_', '', i.split(':', 1)[1])
    shown[k] += 1
    if shown[k] > 1: continue
    r = R[why[i]]
    P(f'- {name(i)}: named {TW[named]}, makeable at {tw(tier[i])} via {r["id"]} ({r["t"]})')
open(sys.argv[1] if len(sys.argv) > 1 and sys.argv[1] not in ('chain', 'origin') else '/dev/null', 'w').write('\n'.join(out) + '\n')
print('tiers solved;', len(unreach), 'unreachable;', len(never), 'quest items unreachable;', len(late), 'quests late;', len(rows), 'mislabelled;', len(dead), 'dead;', len(mine), 'conflicts of ours')

if len(sys.argv) > 2:
    for item in sys.argv[2:]:
        print(item, tw(tier[item]), 'recipes', len(PROD.get(item, [])), 'machines for type', sorted(mapped.get(item, []))[:4])
        for r in PROD.get(item, [])[:5]:
            miss = [sorted(alt, key=lambda x: tier[x])[0] for alt in r['i'] if alt and min(tier[a] for a in alt) >= INF] + [f for f in r.get('fi', []) if tier[f] >= INF]
            if machine_tier(r['t']) >= INF: miss.append('MACHINE ' + r['t'] + ' ' + str(sorted(mapped.get(r['t'], []))[:3]))
            print('   ', r['id'], r['t'], tw(r.get('tier', 0)), 'missing:', miss)

def chain(item, depth=0, seen=None):
    seen = seen or set()
    if item in seen or depth > 7 or item not in why: return
    seen.add(item)
    r = R[why[item]]
    lv, cause = level(r)
    print('  ' * depth + f'{item} @{tw(tier[item])} via {r["id"]} [{r["t"]}] worst input: {cause}')
    if cause in why: chain(cause, depth + 1, seen)
if len(sys.argv) > 2 and sys.argv[1] == 'chain':
    for i in sys.argv[2:]: chain(i)
if len(sys.argv) > 2 and sys.argv[1] == 'origin':
    pat = re.compile(sys.argv[2])
    n = 0
    for r in R:
        outs = [o for o in r['o'] + r.get('fo', []) if pat.search(o)]
        if not outs: continue
        ins = [a for alt in r['i'] for a in alt] + r.get('fi', [])
        if any(pat.search(a) for a in ins): continue
        lv, cause = level(r)
        if lv <= int(sys.argv[3]):
            n += 1
            if n <= 12: print(tw(lv), r['id'], r['t'], [sorted(alt, key=lambda x: tier[x])[0] for alt in r['i'] if alt][:6], r.get('fi', [])[:4], '->', outs[:2])
    print(n, 'recipes')
