"""Writes the Apex Guide (GuideME markdown) into src/main/resources/assets/gtapexadditions/guides/gtapexadditions/guide/."""
import os, sys, shutil
sys.path.insert(0, os.path.dirname(__file__))
from pages_core import P
import pages_prog, pages_world, pages_multis, pages_lines, pages_ref, pages_addons, pages_mech  # noqa: F401 (register pages)
import pages_multispec  # noqa: F401 (reference section on every multiblock page; last)

ROOT = os.path.join(os.path.dirname(__file__), '../../src/main/resources/assets/gtapexadditions/guides/gtapexadditions/guide')
ROOT = os.path.normpath(ROOT)

def fm(p):
    lines = ['---', 'navigation:', f'  title: "{p["title"]}"']
    if p['parent']: lines.append(f'  parent: {p["parent"]}')
    lines.append(f'  position: {p["pos"]}')
    if p['icon']: lines.append(f'  icon: {p["icon"]}')
    if p['cats']:
        lines.append('categories:'); lines += [f'- {c}' for c in p['cats']]
    if p['items']:
        lines.append('item_ids:'); lines += [f'- {i}' for i in p['items']]
    lines.append('---')
    return '\n'.join(lines) + '\n\n'

if __name__ == '__main__':
    keep_assets = os.path.join(ROOT, 'assets')
    for d in os.listdir(ROOT) if os.path.isdir(ROOT) else []:
        if d != 'assets':
            pth = os.path.join(ROOT, d)
            shutil.rmtree(pth) if os.path.isdir(pth) else os.remove(pth)
    # quests that point at a page are listed on it (written by tools/quests/book/build.py)
    ql = os.path.join(os.path.dirname(__file__), 'quest_links.json')
    if os.path.exists(ql):
        import json, collections
        by = collections.defaultdict(list)
        for page, qid, title, chap in json.load(open(ql)): by[page].append((chap, title, qid))
        for page, rows in by.items():
            if page not in P: print('quest link to unknown page', page); continue
            lines = '\n'.join(f'* <QuestLink id="{qid}">{title}</QuestLink> ({chap})' for chap, title, qid in rows)
            P[page]['body'] += f'\n## Quests\n\nThese quests cover this page. Click one to open it in the quest book.\n\n{lines}\n'
    # a link to a GTAA item with no page of its own shows as a red "No page found" error in game: write its name instead
    import re
    from pages_multispec import lang, clean
    have = {i for p in P.values() for i in p['items']}
    def name(i):
        ns, path = i.split(':')
        return clean(lang.get(f'block.{ns}.{path}') or lang.get(f'item.{ns}.{path}') or path.replace('_', ' ').title())
    unlinked = set()
    def link(m):
        i = m.group(1)
        if i in have: return m.group(0)
        unlinked.add(i)
        return f'**{name(i)}**'
    for p in P.values():
        p['body'] = re.sub(r'<ItemLink id="(gtapexadditions:[a-z0-9_/]+)"\s*/>', link, p['body'])
    print(len(unlinked), 'GTAA items without a page shown as plain names')
    for path, p in P.items():
        out = os.path.join(ROOT, path)
        os.makedirs(os.path.dirname(out), exist_ok=True)
        open(out, 'w').write(fm(p) + p['body'])
    print(len(P), 'pages')
