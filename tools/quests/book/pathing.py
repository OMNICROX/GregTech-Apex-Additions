"""Makes progression readable (V, 2026-12-10: "very hard to go through the quests and understand how to progress").

After the layout is known (build.py), this
  - numbers the path of every tier page (1, 2, 3 ...), draws those quests as hexagons with "Step n of N" under the
    title, and marks every other big quest "Optional goal" so the path stands out;
  - ends every path quest with a "Next:" line naming the next step (the last one names the next tier page), and every
    big quest on a side page with the big quests that follow it;
  - adds an "Opens:" line to the quest that unlocks a side page, and a roadmap page ("Start Here") with one quest per
    tier that completes with that tier's first quest and lists the side pages it opens."""
import re
from fw import Chapter

STRIP = re.compile(r'&.')


def plain(t):
    return STRIP.sub('', t).strip()


def annotate(chapters, plans, tier_keys, side_keys):
    byk = {q.key: q for ch in chapters for q in ch.quests}
    chap_of = {q.key: ch for ch in chapters for q in ch.quests}
    tiers = [ch for ch in chapters if ch.key in tier_keys]
    tiers.sort(key=lambda c: c.order)
    nxt = {a.key: b for a, b in zip(tiers, tiers[1:])}
    # ---- tier pages: the numbered path
    for ch in tiers:
        plan = plans.get(ch.key)
        if not plan: continue
        spine = plan['spine']
        steps = spine[1:]
        n = len(steps)
        for i, k in enumerate(steps):
            q = byk[k]
            q.base_title = q.title
            q.title = f'&6{i + 1}.&r {q.title}'
            q.shape = 'hexagon'
            q.sub = f'Step {i + 1} of {n}'
        root = byk[spine[0]]
        if steps:
            root.desc = list(root.desc) + [f'&6Start here:&r follow the numbered hexagons, &61&r to &6{n}&r. Circles and '
                                           f'unnumbered quests are optional or preparation for the step they sit next to.',
                                           ('link', steps[0], f'First: 1. {plain(byk[steps[0]].base_title)}')]
        for i, k in enumerate(steps):
            q = byk[k]
            if i + 1 < n:
                q.desc = list(q.desc) + [('link', steps[i + 1], f'Next: {i + 2}. {plain(byk[steps[i + 1]].base_title)}')]
            elif ch.key in nxt:
                q.desc = list(q.desc) + [('link', nxt[ch.key].quests[0].key, f'Next page: {plain(nxt[ch.key].title)}')]
        on_path = set(spine)
        for q in ch.quests:
            if q.kind == 'main' and q.key not in on_path and not q.sub:
                q.sub = 'Side goal: not needed for the next tier'
    # ---- side pages: what follows each big quest
    for ch in chapters:
        if ch.key in tier_keys: continue
        plan = plans.get(ch.key)
        if not plan: continue
        bpar = plan['bpar']
        kids = {}
        for b, p in bpar.items(): kids.setdefault(p, []).append(b)
        order = {q.key: i for i, q in enumerate(ch.quests)}
        for k, ks in kids.items():
            q = byk[k]
            ks = sorted(ks, key=lambda x: order[x])
            label = 'Start with' if k == ch.quests[0].key else 'Next'
            q.desc = list(q.desc) + [('link', x, f'{label}: {plain(byk[x].title)}') for x in ks[:4]]
    # ---- which quest opens which side page
    opens = {}   # quest key -> [side chapter]
    for ch in chapters:
        if ch.key not in side_keys or not ch.quests: continue
        for d in ch.quests[0].deps:
            if d in byk and chap_of[d] is not ch: opens.setdefault(d, []).append(ch)
    for k, chs in opens.items():
        byk[k].desc = list(byk[k].desc) + ['&dOpens the side page' + ('s' if len(chs) > 1 else '') + ':&r '
                                           + ', '.join(c.title + '&r' for c in chs)]
    return opens


def roadmap(chapters, tier_keys, opens):
    byk = {q.key: q for ch in chapters for q in ch.quests}
    chap_of = {q.key: ch for ch in chapters for q in ch.quests}
    tiers = sorted((ch for ch in chapters if ch.key in tier_keys), key=lambda c: c.order)
    R = Chapter('roadmap', '&f&lStart Here', 'ftbquests:book', '', -2, 'The order of the book, and when each side page opens', None, None, xp_base=0)
    R.derive = False
    intro = R.q('how', '&f&lHow This Book Works', ['check'], [
        'Each tier page is one tier of GregTech: Stone Age, Steam Age, then LV, MV and on. Do them in order.',
        'On a tier page, follow the &6numbered hexagons&r: 1, 2, 3. Every step ends with a &6Next:&r line. Circles are optional; small squares are preparation for the step they sit next to.',
        'Side pages (magic, worlds, storage, AE2 and the rest) are extras. Each opens at a point on a tier page, which says &dOpens the side page&r when you get there. This page lists them per tier.',
        '>Hold &eG&r over any AE2 item for its own guide, and press the recipe viewer\'s keys on any item to see how this pack makes it.',
    ], [], kind='hub', xp=0)
    intro.x, intro.y = 0.0, 0.0
    prev = intro
    side_by_tier = {}
    for k, chs in opens.items():
        side_by_tier.setdefault(chap_of[k].key, []).extend(chs)
    for i, ch in enumerate(tiers):
        root = ch.quests[0]
        steps = [q for q in ch.quests if getattr(q, 'sub', '') and q.sub.startswith('Step ')]
        desc = [ch.subtitle or '', f'Follow the {len(steps)} numbered steps on that page.',
                ('link', root.key, f'Open {plain(ch.title)}')]
        sides = side_by_tier.get(ch.key, [])
        if sides:
            desc += ['&dSide pages that open here:&r'] + [('link', c.quests[0].key, plain(c.title)) for c in sides]
        tasks = [t for t in root.tasks] or ['check']
        q = R.q(ch.key, ch.title, tasks, desc, [prev.key.split('/', 1)[1]], kind='main', xp=0, icon=ch.icon)
        q.x, q.y = 3.0 + (i % 6) * 3.0, (i // 6) * 3.0 * (1 if (i // 6) % 2 == 0 else 1)
        prev = q
    # rows of six read left to right; put each row under the last
    return R


# not progression even though a later quest is made from them: tool and AE2 lines that only feed their own next step
NOT_PATH = {'mv/ae2_autocraft', 'hv/mm_prototype', 'iv/mm_mk2'}


def extend_doors(chapters, derived, tier_keys):
    """A big quest that is not on a tier's path but that a later tier is made from (UV components, field generators,
    energy hatches...) is not optional: the tier's last quest (its door) now requires it, so it joins the numbered path.
    Truly optional goals (nothing later is made from them) stay off the path."""
    chap_of = {q.key: ch for ch in chapters for q in ch.quests}
    users = {}
    for k, ds in derived.items():
        for d in ds: users.setdefault(d, set()).add(k)
    for ch in chapters:
        for q in ch.quests:
            for d in q.deps: users.setdefault(d, set()).add(q.key)
    added = []
    for ch in chapters:
        if ch.key not in tier_keys or len(ch.quests) < 2: continue
        byk = {q.key: q for q in ch.quests}
        big = {k for k, q in byk.items() if q.kind in ('hub', 'main')}
        memo = {}
        def anc(k):
            if k not in memo:
                memo[k] = set()
                s = set()
                for d in byk[k].deps:
                    if d in byk: s.add(d); s |= anc(d)
                memo[k] = s
            return memo[k]
        used = {d for q in ch.quests for d in q.deps if d in byk}
        root = ch.quests[0].key
        ends = [k for k in big if k not in used and k != root]
        if not ends: continue
        door = max(ends, key=lambda k: (byk[k].kind == 'hub', len(anc(k))))
        on = anc(door) | {door}
        for k in sorted(big - on - {root}, key=lambda k: [q.key for q in ch.quests].index(k)):
            later = [u for u in users.get(k, ()) if u in chap_of and chap_of[u].key in tier_keys and chap_of[u].order > ch.order]
            if later and k not in NOT_PATH and '/gta_' not in k and door not in anc(k):
                byk[door].deps.append(k); added.append((door, k)); memo.clear()
    return added
