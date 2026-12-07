"""Connected glass for the Apex pack (Athena, athena-forge 3.x).

For each GTAA glass with a 1-2 px frame, writes the four extra Athena CTM textures next to the original and switches
the block model to Athena's ctm loader. Athena picks one texture per quarter of a face:
  particle  = the original (no neighbours on that corner)    empty      = no frame at all (fully joined)
  center    = no frame, only the corner pixels (inner corner) vertical   = joined up/down: left/right frame kept
  horizontal= joined left/right: top/bottom frame kept
Run from the repo root: python3 tools/textures/ctm_glass.py
"""
import json, os, shutil
from PIL import Image

A = 'src/main/resources/assets/gtapexadditions'
# glasses drawn as a pattern (no plain frame) stay as they are
SKIP = {'field_restriction_glass', 'reinforced_glass', 'quantum_glass'}
EXTRA = ['bec_electromagnetic_waveguide', 'antimatter_containment_casing']
# glasses with a mark in the middle of each face: the joined variants get plain glass there, so a wall of them reads
# as one pane instead of a grid of marks
PLAIN = {'shielded_accelerator_glass'}
# frame widths the ring test gets wrong (patterned glass)
WIDTH = {'shielded_accelerator_glass': 2, 'bec_electromagnetic_waveguide': 2}


def ring_mean(f, k):
    px = f.load(); s = [0, 0, 0, 0]; n = 0
    for i in range(k, 16 - k):
        for (x, y) in ((i, k), (i, 15 - k), (k, i), (15 - k, i)):
            c = px[x, y]
            for j in range(4): s[j] += c[j]
            n += 1
    return [v / n for v in s]


def border_width(f):
    """frame rings from the edge inwards, while a ring stands out from the glass inside (ring 5)"""
    inner = ring_mean(f, 5)
    d = lambda a, b: sum(abs(a[i] - b[i]) for i in range(4))
    w = 0
    while w < 3 and d(ring_mean(f, w), inner) > 40:
        w += 1
    return max(1, w)


def plain(f, w):
    from collections import Counter
    out = f.copy(); px = out.load()
    fill = Counter(px[x, y] for x in range(w + 1, 15 - w) for y in range(w + 1, 15 - w)).most_common(1)[0][0]
    for y in range(w + 1, 15 - w):
        for x in range(w + 1, 15 - w):
            px[x, y] = fill
    return out


def variant(f, w, keep_lr, keep_tb, corners):
    src = f.load(); out = f.copy(); px = out.load()
    cl = lambda v: min(15 - w, max(w, v))
    for y in range(16):
        for x in range(16):
            in_lr, in_tb = x < w or x > 15 - w, y < w or y > 15 - w
            if in_lr and in_tb:
                if corners:
                    continue
                px[x, y] = src[x, cl(y)] if keep_lr else src[cl(x), y] if keep_tb else src[cl(x), cl(y)]
            elif in_lr and not keep_lr:
                px[x, y] = src[cl(x), y]
            elif in_tb and not keep_tb:
                px[x, y] = src[x, cl(y)]
    return out


def frames(im):
    n = im.height // im.width
    return [im.crop((0, i * im.width, im.width, (i + 1) * im.width)) for i in range(n)]


def build(name, tex):
    path = f'{A}/textures/{tex}.png'
    im = Image.open(path).convert('RGBA')
    if im.width != 16:
        print('skip (not 16 px)', name); return False
    fr = frames(im)
    w = WIDTH.get(name) or border_width(fr[0])
    kinds = {'empty': (False, False, False), 'center': (False, False, True),
             'vertical': (True, False, False), 'horizontal': (False, True, False)}
    for k, (lr, tb, cor) in kinds.items():
        out = Image.new('RGBA', (16, 16 * len(fr)))
        for i, f in enumerate(fr):
            out.paste(variant(plain(f, w) if name in PLAIN else f, w, lr, tb, cor), (0, 16 * i))
        out.save(f'{A}/textures/{tex}_ctm_{k}.png')
        if os.path.exists(path + '.mcmeta'):
            shutil.copy(path + '.mcmeta', f'{A}/textures/{tex}_ctm_{k}.png.mcmeta')
    return w


def render_type(tex, given):
    """see-through pixels that are only partly transparent need translucent: cutout draws them fully opaque"""
    im = Image.open(f'{A}/textures/{tex}.png').convert('RGBA')
    if any(0 < p[3] < 250 for p in im.getdata()):
        return 'minecraft:translucent'
    return given or 'minecraft:cutout'


def main():
    done = []
    for fn in sorted(os.listdir(f'{A}/models/block')):
        name = fn[:-5]
        if not (('glass' in name and name not in SKIP) or name in EXTRA):
            continue
        p = f'{A}/models/block/{fn}'
        d = json.load(open(p))
        if d.get('loader') == 'athena:athena':
            tex = d['ctm_textures']['particle'].split(':')[1]
        elif d.get('parent') == 'minecraft:block/cube_all':
            tex = d['textures']['all'].split(':')[1]
        else:
            continue
        w = build(name, tex)
        if not w:
            continue
        ns = 'gtapexadditions:'
        model = {'loader': 'athena:athena', 'athena:loader': 'athena:ctm',
                 'ctm_textures': {'particle': ns + tex, 'empty': ns + tex + '_ctm_empty',
                                  'center': ns + tex + '_ctm_center', 'vertical': ns + tex + '_ctm_vertical',
                                  'horizontal': ns + tex + '_ctm_horizontal'},
                 'render_type': render_type(tex, d.get('render_type'))}
        json.dump(model, open(p, 'w'), indent=2)
        # the item keeps a plain cube: Athena's model has no item display transforms, so held, dropped and GUI items
        # would draw as one big flat face
        item = {'parent': 'minecraft:block/cube_all', 'textures': {'all': ns + tex},
                'render_type': model['render_type']}
        json.dump(item, open(f'{A}/models/item/{name}.json', 'w'), indent=2)
        done.append((name, w))
    for n, w in done:
        print(f'{n}: frame {w}px')
    print(len(done), 'glasses connected')


if __name__ == '__main__':
    main()
