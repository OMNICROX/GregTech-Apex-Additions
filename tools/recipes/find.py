"""Query the recipe dump: python3 find.py <type-substring|-> <input-substring|-> <output-substring|-> [limit]"""
import json, sys
S = '/tmp/claude-0/-home-claude/e2e2a1ea-2802-5c5f-8206-9605d72f9e6a/scratchpad/apex_quest_recipes.json'
R = json.load(open(S))['recipes']
t, i, o = sys.argv[1:4]
lim = int(sys.argv[4]) if len(sys.argv) > 4 else 12
n = 0
for r in R:
    if t != '-' and t not in r['t']: continue
    ins = [a[0] for a in r['i'] if a] + r['fi']
    outs = r['o'] + r['fo']
    if i != '-' and not any(i in x for x in ins): continue
    if o != '-' and not any(o in x for x in outs): continue
    n += 1
    if n > lim: continue
    fmt = lambda xs, ns: ', '.join(f'{int(c) if c else "?"} {x}' for x, c in zip(xs, ns + [None] * len(xs)))
    print(f"{r['id']} [{r['t']}] T{r['tier']} {r['d']}t | {fmt([a[0] for a in r['i'] if a], r.get('n', []))} + {fmt(r['fi'], r.get('fn', []))} -> {fmt(r['o'], r.get('on', []))} + {fmt(r['fo'], r.get('fon', []))}")
print(n, 'matches')
