"""Progression audit: the lowest voltage tier at which each item can really be made, from the game's recipe dump, compared
with the tier page its quest sits on. tier(item) = min over its recipes of max(recipe voltage, tier of every ingredient).
Items nothing produces count as raw (tier 0). Usage: python3 audit_tiers.py <apex_quest_recipes.json> [item ...]"""
import sys, json, importlib, collections, re
sys.path.insert(0, '.')
TW = ['ulv', 'lv', 'mv', 'hv', 'ev', 'iv', 'luv', 'zpm', 'uv', 'uhv', 'uev', 'uiv', 'uxv', 'opv', 'max']
INF = 99


def solve(recs, seeds=()):
    by_in = collections.defaultdict(list)
    made = set()
    slots = []
    for n, r in enumerate(recs):
        s = [list(a) for a in r.get('i', []) if a]
        for a in r.get('fi', []):
            a = a if isinstance(a, list) else [a]
            if a: s.append(['F:' + x for x in a])
        slots.append(s)
        for a in s:
            for x in a: by_in[x].append(n)
        for o in r.get('o', []): made.add(o)
        for o in r.get('fo', []): made.add('F:' + o)
    tier = collections.defaultdict(lambda: INF)
    why = {}
    names = set(by_in) | made
    for x in names:
        if x not in made: tier[x] = 0
    for x in seeds: tier[x] = 0
    # recipes become available in rising tier order (like Dijkstra, on the max of the parts)
    done = [False] * len(recs)
    for level in range(len(TW)):
        todo = list(range(len(recs)))
        changed = True
        while changed:
            changed = False
            rest = []
            for n in todo:
                if done[n]: continue
                r = recs[n]
                if (r.get('tier') or 0) > level: rest.append(n); continue
                if all(any(tier[x] <= level for x in a) for a in slots[n]):
                    done[n] = True
                    for o in list(r.get('o', [])) + ['F:' + f for f in r.get('fo', [])]:
                        if tier[o] > level: tier[o] = level; why[o] = n; changed = True
                else: rest.append(n)
            todo = rest
    return tier, why, slots


if __name__ == '__main__':
    recs = json.load(open(sys.argv[1]))['recipes']
    tier, why, slots = solve(recs)
    if len(sys.argv) > 2:
        for x in sys.argv[2:]:
            t = tier[x]; print(x, TW[t] if t < INF else 'never')
            if x in why:
                r = recs[why[x]]; print('   via', r['id'], r['t'], [(a[0], TW[min(tier[y] for y in a)] if min(tier[y] for y in a) < INF else 'never') for a in slots[why[x]]])
        sys.exit()
    import build, ch_pages, carve
    chs = [importlib.import_module(m).C for m in build.CHAPTERS]
    bad = 0; unknown = []
    for ch in chs:
        if ch.key not in TW: continue
        page = TW.index(ch.key)
        for q in ch.quests:
            def tt(i):
                if tier[i] < INF or not i.endswith('_bucket'): return tier[i]
                ns, p = i[:-7].split(':', 1)
                return min([tier[f] for f in ('F:' + ns + ':' + p, 'F:gtceu:' + p) if f in tier] or [INF])
            worst = max([(tt(t.split('*')[0]), t.split('*')[0]) for t in q.tasks if ':' in t and not t.startswith('dim:')] or [(0, '')])
            if worst[0] == INF: unknown.append(q.key + ' ' + worst[1]); continue
            if worst[0] > page:
                bad += 1
                print(f"{q.key:26} needs {TW[worst[0]] if worst[0] < INF else 'NEVER':5} {worst[1]}")
    print(bad, 'quests ask for something a later tier makes')
    print('no recipe path found (machine logic, loot or world):', unknown)
