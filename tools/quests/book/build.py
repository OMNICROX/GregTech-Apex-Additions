"""Builds the hand-written book into out/config/ftbquests/quests, checks it, and renders a layout preview per chapter."""
import os, sys, shutil, importlib, json
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import fw
from fw import hid, to_snbt, table_hex, exists, name
import picks

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, 'out', 'config', 'ftbquests', 'quests')
PREVIEW = os.path.join(HERE, 'out', 'preview')
CHAPTERS = ['ch_stone', 'ch_steam', 'ch_lv', 'ch_mv', 'ch_hv', 'ch_ev', 'ch_iv', 'ch_luv', 'ch_zpm', 'ch_uv', 'ch_uhv', 'ch_uev', 'ch_uiv', 'ch_uxv', 'ch_opv', 'ch_max', 'ch_endgame', 'ch_worlds', 'ch_ae2', 'ch_heroes']
NUDGES = json.load(open(os.path.join(HERE, 'nudges.json'))) if os.path.exists(os.path.join(HERE, 'nudges.json')) else {}
MANY_LINES = {'building', 'community', 'multiblocks', 'armor', 'weapons', 'worlds', 'ae2', 'heroes', 'magic', 'blood', 'mystical', 'aether', 'twilight', 'undergarden', 'space', 'dragons', 'mobs', 'stones', 'tinkers', 'draconic', 'avaritia', 'storage', 'travel', 'exu', 'logistics', 'beamline'}   # chapters of independent lines: no single path through them
# the owner wants every chapter always visible: no folder for the side pages (only the dev-only reference has one)
GROUPS = [('gtnh_ref', '&8GTNH Reference (dev only)')]


def render(ch, path):
    from PIL import Image, ImageDraw, ImageFont
    qs = ch.quests
    xs = [q.x for q in qs]; ys = [q.y for q in qs]
    S = 46
    mx, my = min(xs) - 2, min(ys) - 2
    W = int((max(xs) - mx + 3) * S); H = int((max(ys) - my + 3) * S)
    im = Image.new('RGB', (W, H), (24, 24, 30)); d = ImageDraw.Draw(im)
    f = ImageFont.load_default()
    pos = {q.key: q for q in qs}
    P = lambda q: ((q.x - mx) * S, (q.y - my) * S)
    for q in qs:
        if q.hide: continue
        for dk in q.deps:
            if dk in pos:
                d.line([P(q), P(pos[dk])], fill=(200, 40, 40), width=4)
    col = {'hub': (240, 180, 60), 'main': (120, 200, 240), 'quest': (200, 200, 200), 'opt': (130, 200, 130), 'tip': (200, 140, 220)}
    for q in qs:
        r = fw.KIND[q.kind][0] * S * 0.42
        x, y = P(q)
        d.rectangle([x - r, y - r, x + r, y + r], outline=col[q.kind], width=3, fill=(34, 34, 44))
        t = q.title.replace('&l', '')
        import re
        t = re.sub('&.', '', t)[:18]
        if q.kind in ('hub', 'main'): d.text((x - r, y + r + 2), t[:14], fill=(220, 220, 220), font=f)
    im.save(path)


LOCKED = os.path.join(HERE, 'locked')   # chapter files as you arranged them in game; their layout always wins


def keep_user_layout(ch, d):
    """If you've arranged this chapter in game, keep your positions, sizes, shapes and lines exactly; only text,
    tasks and rewards come from here. New quests you haven't placed yet go in a column to the right, flagged."""
    p = os.path.join(LOCKED, ch.key + '.snbt')
    if not os.path.exists(p): return
    import snbt_read
    from fw import Dbl
    user, links = snbt_read.layout(p)
    xs = [u['x'] for u in user.values()] or [0]
    new = 0
    for q in d['quests']:
        u = user.get(q['id'])
        if not u:
            q['x'] = Dbl(max(xs) + 4); q['y'] = Dbl(new * 2.0); new += 1
            q['title'] = '&c[NEW] &r' + q['title']
            continue
        q['x'], q['y'] = Dbl(u['x']), Dbl(u['y'])
        for k in ('size', 'shape'):
            if u[k] is not None: q[k] = Dbl(u[k]) if k == 'size' else u[k]
        if u['deps']: q['dependencies'] = u['deps']
        else: q.pop('dependencies', None)
        if u['hide']: q['hide_dependency_lines'] = True
    if links: d['quest_links'] = links
    gone = set(user) - {q['id'] for q in d['quests']}
    print(f'  {ch.key}: kept your layout for {len(user) - len(gone)} quests, {new} new, {len(gone)} removed')


def main():
    import ch_pages, carve   # one page per mod: carved out of the broad chapters before anything reads them
    chapters = [importlib.import_module(m).C for m in CHAPTERS]
    import ch_mods
    chapters += ch_pages.PAGES + ch_mods.PAGES
    import ch_gtaddons; ch_gtaddons.add(chapters)   # GT add-ons on the tier pages
    import ch_misc; ch_misc.add(chapters)
    import ch_more; ch_more.add(chapters)   # the thin side pages filled out   # the last mods without quests, on the pages they belong to
    import ch_goals; chapters += ch_goals.build(chapters)   # Multiblock Goals, Armor, Weapons and Accessories
    chapters.append(ch_misc.community())   # Commands and Community
    carve.fix(chapters)
    import progression; progression.apply(chapters)   # side pages get a main line
    for k, dropped in carve.no_forward(chapters): print('  dropped requirement on a later tier:', k, dropped)
    import guide_map
    byk = {q.key: q for ch in chapters for q in ch.quests}
    for k, page in guide_map.MAP.items():
        if k not in byk: fw.ERRORS.append(f'guide_map: no quest {k}')
        elif not byk[k].guide: byk[k].guide = page
    # links from the recipes, merged with the hand-written ones, then reduced and laid out as a flow
    import rgraph2, flow
    allq = {q.key: q for ch in chapters for q in ch.quests}
    items = {k: [t.split('*')[0] for t in q.tasks if ':' in t and t.split(':')[0] not in ('dim', 'kill', 'structure')]
             for k, q in allq.items()}
    derived = rgraph2.derive(list(allq), lambda k: items[k])
    flow.merge_deps(chapters, derived)
    flow.reduce(allq)
    import pathing
    tier_keys = {c.key for c in chapters if c.group == '' and c.key not in MANY_LINES}
    for door, k in pathing.extend_doors(chapters, derived, tier_keys): print('  path now includes', k, '(needed later), before', door)
    plans = {}
    for ch in chapters:
        import grid
        mine = os.path.join(LOCKED, ch.key + '.snbt')
        if os.path.exists(mine):   # arranged by hand in game: positions and links stay exactly as they are
            import snbt_read
            user, _ = snbt_read.layout(mine)
            for q in ch.quests:
                if q.id in user: q.x, q.y = user[q.id]['x'], user[q.id]['y']
            print(f"{ch.key:7} arranged by hand: left alone")
            continue
        if ch.key == 'mystical':   # drawn as a flower (flower.py)
            import flower
            bad = flower.layout(ch)
            if bad: fw.ERRORS.append(f'flower overlaps: {bad[:6]}')
            print(f"{ch.key:7} drawn as a flower: {len(ch.quests)} quests, overlaps {len(bad)}")
            continue
        plan = grid.layout(ch, one_path=ch.key not in MANY_LINES)
        plans[ch.key] = plan
        for q in ch.quests:   # single quests the owner moved in game (nudges.json: quest key -> [x, y])
            if q.key in NUDGES: q.x, q.y = NUDGES[q.key]
        cf = flow.conflicts(ch)
        xs = [q.x for q in ch.quests]; ys = [q.y for q in ch.quests]
        print(f"{ch.key:7} path of {len(plan['spine']):2}  {max(xs) - min(xs):4.1f} x {max(ys) - min(ys):4.1f}  links over a quest: "
              f"{sum(1 for c in cf if c[0] == 'over')}  crossings: {sum(1 for c in cf if c[0] == 'cross')}  "
              f"far links dropped: {len(plan['dropped'])}  not drawn: {len(plan['hidden'])}")
    # numbered path, Next lines, side-page openings, the Start Here roadmap (pathing.py)
    side_keys = {c.key for c in chapters if c.group == 'side'}
    opens = pathing.annotate(chapters, plans, tier_keys, side_keys)
    chapters.append(pathing.roadmap(chapters, tier_keys, opens))
    import gtnh_ref
    refs = gtnh_ref.chapters()
    chapters = chapters + refs
    # FTB renumbers order_index 0, 1, 2 ... when it saves the book; do the same here, so a file deployed alone keeps its place
    main = sorted((c for c in chapters if c.group != 'gtnh_ref'), key=lambda c: (c.order, chapters.index(c)))
    for i, c in enumerate(main): c.order = i
    idmap = {}
    for ch in chapters:
        for q in ch.quests:
            assert q.key not in idmap, q.key
            idmap[q.key] = q.id
    if os.path.exists(OUT): shutil.rmtree(OUT)
    os.makedirs(OUT + '/chapters'); os.makedirs(OUT + '/reward_tables'); os.makedirs(PREVIEW, exist_ok=True)
    total = 0
    for ch in chapters:
        d = fw.chapter_snbt(ch, idmap, hid('b2/group/' + ch.group) if ch.group == 'gtnh_ref' else '')
        keep_user_layout(ch, d)
        import ingame; ingame.apply(ch.key, d)   # V's own edits from the game's editor
        open(f'{OUT}/chapters/{ch.key}.snbt', 'w').write(to_snbt(d) + '\n')
        total += len(ch.quests)
        if not ch.key.startswith('gtnh_'): render(ch, f'{PREVIEW}/{ch.key}.png')
        ov = fw.overlaps(ch)
        if ov: print('OVERLAP', ch.key, ov)
    open(f'{OUT}/chapter_groups.snbt', 'w').write(to_snbt({'chapter_groups': [{'id': hid('b2/group/' + g), 'title': t} for g, t in GROUPS]}) + '\n')
    for key, t in picks.tables().items():
        open(f'{OUT}/reward_tables/{key}.snbt', 'w').write(to_snbt(t) + '\n')
    data = '/mnt/user-data/uploads/Apex Ascension/config/ftbquests/quests/data.snbt'
    if os.path.exists(data): shutil.copy(data, f'{OUT}/data.snbt')
    # the pack copy: everything except the GTNH reference chapters
    REL = os.path.join(HERE, 'out', 'release', 'config', 'ftbquests', 'quests')
    if os.path.exists(REL): shutil.rmtree(REL)
    shutil.copytree(OUT, REL, ignore=lambda d, names: [n for n in names if n.startswith('gtnh_')])
    open(f'{REL}/chapter_groups.snbt', 'w').write(to_snbt({'chapter_groups': [{'id': hid('b2/group/' + g), 'title': t} for g, t in GROUPS if g != 'gtnh_ref']}) + '\n')
    print(f'{len(chapters)} chapters, {total} quests')
    for ch in chapters:
        kinds = {}
        for q in ch.quests: kinds[q.kind] = kinds.get(q.kind, 0) + 1
        print(' ', ch.key, len(ch.quests), kinds)
    groot = os.path.normpath(os.path.join(HERE, '../../../src/main/resources/assets/gtapexadditions/guides/gtapexadditions/guide'))
    for page, qid, title, chap in fw.GUIDE_LINKS:
        if not os.path.exists(os.path.join(groot, page)): fw.ERRORS.append(f'guide page missing: {page} ({title})')
    import json
    json.dump(sorted(set(fw.GUIDE_LINKS)), open(os.path.normpath(os.path.join(HERE, '../../guide/quest_links.json')), 'w'), indent=0)
    print('guide links:', len(fw.GUIDE_LINKS))
    print('missing items:', fw.MISSING + picks.MISSING)
    print('errors:', fw.ERRORS)


if __name__ == '__main__':
    main()
