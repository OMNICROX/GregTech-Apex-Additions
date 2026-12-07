"""Writes recipe_lines.json: for every item a mod page (ch_mods.py) asks for, one line saying how the pack makes it, taken
from the game's recipe dump. Usage: python3 make_recipe_lines.py <apex_quest_recipes.json> <apex_quest_items.json>"""
import sys, json, re, collections
sys.path.insert(0, '.')
TW = ['ULV', 'LV', 'MV', 'HV', 'EV', 'IV', 'LuV', 'ZPM', 'UV', 'UHV', 'UEV', 'UIV', 'UXV', 'OpV', 'MAX']
SKIP = re.compile(r'macerat|arc_furnace|liquefaction|extractor|packer|recycl|uncraft|stonecutting|decompress')
MACH = {'crafting_shaped': None, 'crafting_shapeless': None, 'shaped_table': 'Extreme Crafting Table', 'shapeless_table': 'Extreme Crafting Table',
        'fusion_crafting': 'Fusion Crafting', 'smithing_transform': 'Smithing Table', 'storage_tier_upgrade': None, 'backpack_upgrade': None}


def main():
    import ch_mods
    recs = json.load(open(sys.argv[1]))['recipes']
    names = {i[0]: re.sub('§.', '', i[1]) for i in json.load(open(sys.argv[2]))['items']}
    want = set(ch_mods.ITEMS)
    by = collections.defaultdict(list)
    for r in recs:
        for o in r.get('o', []):
            if o in want and not SKIP.search(r['t']): by[o].append(r)
    out = {}
    for it in sorted(want):
        L = by.get(it)
        if not L: continue
        gt = [r for r in L if (r.get('tier') or 0) > 0 or r['t'].startswith('gt')]
        base = it.split(':')[1].replace('_ingot', '')
        def trivial(r):   # block <-> ingot <-> nugget, cooling a hot ingot, essences
            ins = [a[0] for a in r.get('i', []) if a]
            return len(set(ins)) <= 1 and (not ins or any(w in ins[0] for w in ('block', 'nugget', 'essence', 'hot_', base)))
        real = [r for r in L if not trivial(r)]
        if not real: continue   # only conversions: it comes from the world or a ritual, say nothing
        def rank(r):
            t = r['t']
            a = 0 if t.startswith('avaritia:') or t.startswith('draconicevolution:') else 1 if t in ('gtceu:assembler', 'gtceu:assembly_line') else 2 if t.startswith('minecraft:crafting') else 3
            return (a, r.get('tier') or 0, -len(r.get('i', [])))
        r = sorted(real, key=rank)[0]
        c = collections.Counter()
        for a in r.get('i', []):
            if a and 'programmed_circuit' not in a[0]: c[names.get(a[0], a[0].split(':')[1].replace('_', ' '))] += 1
        fl = [str(x if not isinstance(x, list) else x[0]).split(':')[-1].replace('_', ' ') for x in r.get('fi', [])]
        parts = [(f'{n} x {k}' if n > 1 else k) for k, n in c.items()]
        if fl: parts.append('molten or liquid ' + ', '.join(fl))
        t = r['t'].split(':')[-1]
        mach = MACH.get(t, t.replace('_', ' ').title())
        tier = r.get('tier') or 0
        head = (f'{mach} ({TW[tier]})' if tier > 0 else mach) if mach else 'Crafted'
        out[it] = (f'&7{head}: ' + ', '.join(parts)[:260] + '.').replace('NULL Singularity', 'singularities')
    json.dump(out, open('recipe_lines.json', 'w'), indent=0, sort_keys=True)
    print(len(out), 'of', len(want), 'items have a recipe line; none for:', sorted(want - set(out)))


if __name__ == '__main__':
    main()
