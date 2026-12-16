"""Edits V makes in the game's quest editor, kept across rebuilds.

`python3 ingame.py capture <pack chapters dir>` compares the pack's chapter files with out/release and writes
ingame_edits.snbt:
  - icons V set on builder quests (`icon`, FTB Quests Entity Visualizer's `ftbquestsentityvis_icon`), and
  - whole quests V made himself (builder quests always carry min_width 300; his do not), also when he re-made one
    of the builder's (its pack version replaces the builder's).
build.py calls apply() on every chapter before writing it. Values are kept as the exact SNBT text the game wrote.
Captures add to what is already recorded; nothing is dropped unless removed from the file by hand."""
import os
import re
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
FILE = os.path.join(HERE, 'ingame_edits.snbt')
FIELDS = ('icon', 'ftbquestsentityvis_icon')
TOK = re.compile(r'\s*(?:(\{)|(\})|(\[)|(\])|("(?:\\.|[^"\\])*")|([^\s{}\[\]:"]+)|(:))', re.S)


class Raw:
    def __init__(self, t): self.t = t
    def __eq__(self, o): return isinstance(o, Raw) and o.t == self.t
    def __repr__(self): return self.t


def parse(text):
    """SNBT -> dicts / lists / str, every other scalar kept as Raw(text)."""
    toks = list(TOK.finditer(text)); pos = 0

    def val():
        nonlocal pos
        m = toks[pos]; pos += 1
        if m.group(1):
            d = {}
            while not toks[pos].group(2):
                k = toks[pos]; pos += 1
                key = k.group(5)[1:-1] if k.group(5) else k.group(6)
                pos += 1
                d[key] = val()
            pos += 1
            return d
        if m.group(3):
            out = []
            while not toks[pos].group(4): out.append(val())
            pos += 1
            return out
        if m.group(5): return bytes(m.group(5)[1:-1], 'utf8').decode('unicode_escape')
        return Raw(m.group(6))
    return val()


def load():
    if not os.path.exists(FILE): return {}
    return parse(open(FILE, encoding='utf8').read()) or {}


_EDITS = None


def apply(key, d):
    global _EDITS
    if _EDITS is None: _EDITS = load()
    e = _EDITS.get(key)
    if not e: return 0
    byid = {q['id']: q for q in d['quests']}
    n = 0
    for qid, fields in (e.get('set') or {}).items():
        if qid in byid:
            byid[qid].update(fields); n += 1
    for q in e.get('quests') or []:
        if q['id'] in byid: d['quests'][d['quests'].index(byid[q['id']])] = q
        else: d['quests'].append(q)
        n += 1
    return n


def capture(pack_dir, rel_dir):
    sys.path.insert(0, os.path.dirname(HERE))
    from core import to_snbt
    edits = load()
    for f in sorted(os.listdir(pack_dir)):
        if not f.endswith('.snbt') or not os.path.exists(os.path.join(rel_dir, f)): continue
        key = f[:-5]
        pk = parse(open(os.path.join(pack_dir, f), encoding='utf8').read())
        rel = parse(open(os.path.join(rel_dir, f), encoding='utf8').read())
        rid = {q['id']: q for q in rel['quests']}
        e = edits.setdefault(key, {})
        sets = e.setdefault('set', {}); own = {q['id']: q for q in e.get('quests') or []}
        for q in pk['quests']:
            r = rid.get(q['id'])
            if 'min_width' not in q and (r is None or 'min_width' in r):   # his quest, or his remake of one of ours
                own[q['id']] = q
                continue
            if r is None: continue   # a quest the builder dropped
            ch = {k: q[k] for k in FIELDS if k in q and (k not in r or str(r[k]) != str(q[k]))}
            if ch: sets.setdefault(q['id'], {}).update(ch)
        e['quests'] = list(own.values())
        if not e['set'] and not e['quests']: edits.pop(key)
    open(FILE, 'w', encoding='utf8').write(to_snbt(edits) + '\n')
    for k, e in edits.items():
        print(f"{k}: {len(e.get('set') or {})} quests with his icons, {len(e.get('quests') or [])} quests of his own")


if __name__ == '__main__' and sys.argv[1:2] == ['capture']:
    capture(sys.argv[2], os.path.join(HERE, 'out', 'release', 'config', 'ftbquests', 'quests', 'chapters'))
