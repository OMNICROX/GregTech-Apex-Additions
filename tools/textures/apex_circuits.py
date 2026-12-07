#!/usr/bin/env python3
"""Makes the Cosmic and Transcendent circuit line (board, processor, assembly, computer, mainframe).

The shapes are GregTech CEu Modern's wetware circuit textures (first frame of each, copies in gtceu_circuit_shapes/,
LGPL-3.0, see CREDITS.md), recoloured: their body takes the tier's metal, their red parts the tier's animated core
(a starfield for Cosmic, a flowing rainbow for Transcendent), their legs and contacts the tier's pin colour.
(Two earlier attempts drew the parts from scratch; the owner found them lacking next to GregTech's own and asked for
the real shapes.)

usage: apex_circuits.py <out dir>   (writes <tier>_<part>.png + .mcmeta, and preview.png)
"""
import colorsys
import json
import math
import random
import sys
from pathlib import Path

from PIL import Image

S = 16
HERE = Path(__file__).resolve().parent / 'gtceu_circuit_shapes'
PARTS = {
    'circuit_board': 'wetware_printed_circuit_board',
    'processor': 'wetware_processor',
    'assembly': 'wetware_processor_assembly',
    'computer': 'wetware_processor_computer',
    'mainframe': 'wetware_processor_mainframe',
}


def lerp(a, b, t):
    return tuple(int(round(a[i] + (b[i] - a[i]) * t)) for i in range(3))


def mul(c, f):
    return tuple(max(0, min(255, int(round(v * f)))) for v in c)


def ramp(stops, t):
    """colour at t (0..1) along evenly spaced stops"""
    t = max(0.0, min(1.0, t)) * (len(stops) - 1)
    i = min(int(t), len(stops) - 2)
    return lerp(stops[i], stops[i + 1], t - i)


def stars(seed, n):
    rnd = random.Random(seed)
    return [(rnd.randrange(S), rnd.randrange(S), rnd.randrange(1000)) for _ in range(n)]


STARS = stars(7, 70)


def cosmic_core(x, y, f, frames):
    """deep space: violet drifting into blue, with stars that twinkle"""
    t = f / frames * 2 * math.pi
    n = 0.5 + 0.5 * math.sin(x * 0.8 + y * 0.5 + t)
    base = lerp((44, 22, 110), (30, 78, 176), n)
    if (x * 5 + y * 3) % 7 == 0:
        base = lerp(base, (140, 84, 226), 0.5 + 0.5 * math.sin(t + x))
    for sx, sy, ph in STARS:
        if sx == x and sy == y:
            tw = 0.5 + 0.5 * math.sin(t * (1 + ph % 2) + ph)
            star = [(255, 255, 255), (226, 204, 255), (160, 232, 255)][ph % 3]
            base = lerp(base, star, 0.25 + 0.75 * tw)
    return base


def transcendent_core(x, y, f, frames):
    """a rainbow that flows across the part"""
    hue = ((x + y) / 18.0 - f / frames) % 1.0
    r, g, b = colorsys.hsv_to_rgb(hue, 0.62, 1.0)
    c = (int(r * 255), int(g * 255), int(b * 255))
    if (x * 3 + y * 5 + f // 2) % 13 == 0:
        c = lerp(c, (255, 255, 255), 0.7)
    return c


TIERS = {
    'cosmic': dict(
        body=((18, 14, 36), (52, 44, 92), (84, 72, 132), (140, 128, 196)),
        pin=((96, 82, 150), (170, 152, 226), (232, 222, 255)), prong=((176, 178, 255), (232, 234, 255), (122, 120, 214)),
        core=cosmic_core, frames=16, frametime=3),
    'transcendent': dict(
        body=((84, 78, 112), (150, 144, 180), (204, 200, 224), (250, 248, 255)),
        pin=((168, 116, 36), (232, 178, 64), (255, 232, 150)), prong=((74, 82, 108), (150, 160, 190), (44, 50, 72)),
        core=transcendent_core, frames=24, frametime=2),
}


def classify(part, rgb):
    """which role a pixel of the template plays: 'core', 'pin' or 'body'"""
    h, s, v = colorsys.rgb_to_hsv(*(c / 255 for c in rgb))
    deg = h * 360
    if part == 'circuit_board':
        return 'core' if s > 0.5 and 35 <= deg <= 75 else 'body'      # the printed traces
    if s > 0.5 and (deg < 18 or deg > 340):
        # wetware red; its darkest shade is the part's outline, which stays part of the body
        return 'core' if v >= 0.45 else 'body'
    if s > 0.4 and 18 <= deg <= 50:
        return 'pin'                                                  # copper legs
    if v > 0.86 and s < 0.15:
        return 'pin'                                                  # white contacts
    return 'body'


# the assembly's prongs: in the template they are red stripes with white tips down its front side, which would
# vanish into the core colour. They keep the template's pattern exactly and take a colour of their own that stands
# off the body: light on Cosmic's dark metal, dark on Transcendent's pale one
ASSEMBLY_PRONGS = {(12, 8), (10, 9), (12, 9), (8, 10), (10, 10), (8, 11)}
# ...and each prong ends in a foot: a darker pixel beside its tip (above it, on the prong at the far right). Without
# the feet the prongs are plain straight bars; with them they have the template's bent, L-shaped look.
ASSEMBLY_FEET = {(13, 10), (11, 11), (9, 12), (14, 7), (14, 8)}


def template(part):
    im = Image.open(HERE / (PARTS[part] + '.png')).convert('RGBA')
    cells = {}
    for y in range(S):
        for x in range(S):
            r, g, b, a = im.getpixel((x, y))
            if a:
                cells[(x, y)] = (classify(part, (r, g, b)), max(r, g, b) / 255)
    fixed = {}
    if part == 'assembly':
        for pos in ASSEMBLY_PRONGS:
            fixed[pos] = ('prong', 0.0)
        for pos in ASSEMBLY_FEET:
            fixed[pos] = ('prong', 0.5)
        for pos, (role, v) in cells.items():
            if role == 'pin':
                fixed[pos] = ('prong', 1.0)                # the white tips
    # brightness of every role stretched to 0..1, so the recolour keeps the template's shading
    out = {}
    for role in ('core', 'pin', 'body'):
        vs = [v for r, v in cells.values() if r == role]
        if not vs:
            continue
        lo, hi = min(vs), max(vs)
        for pos, (r, v) in cells.items():
            if r == role:
                out[pos] = (role, (v - lo) / (hi - lo) if hi > lo else 1.0)
    out.update(fixed)
    return out


def draw(part, tier, f, cells):
    t = TIERS[tier]
    img = Image.new('RGBA', (S, S), (0, 0, 0, 0))
    for (x, y), (role, shade) in cells.items():
        if role == 'core':
            c = mul(t['core'](x, y, f, t['frames']), 0.62 + 0.38 * shade)
        elif role == 'prong':
            c = t['prong'][{0.0: 0, 1.0: 1, 0.5: 2}[shade]]
        elif role == 'pin':
            # a processor's legs are a large area: toned down so they do not outshine the chip
            c = mul(ramp(t['pin'], shade), 0.8 if part == 'processor' else 1.0)
        else:
            c = ramp(t['body'], shade)
        img.putpixel((x, y), c + (255,))
    return img


def main(out):
    out = Path(out)
    out.mkdir(parents=True, exist_ok=True)
    preview = Image.new('RGBA', (len(PARTS) * 136 + 8, 2 * 136 + 8), (70, 70, 70, 255))
    for r, tier in enumerate(TIERS):
        t = TIERS[tier]
        for c, part in enumerate(PARTS):
            cells = template(part)
            strip = Image.new('RGBA', (S, S * t['frames']), (0, 0, 0, 0))
            for f in range(t['frames']):
                strip.paste(draw(part, tier, f, cells), (0, S * f))
            strip.save(out / f'{tier}_{part}.png')
            (out / f'{tier}_{part}.png.mcmeta').write_text(json.dumps({'animation': {'frametime': t['frametime']}}, indent=2) + '\n')
            big = strip.crop((0, 0, S, S)).resize((128, 128), Image.NEAREST)
            preview.paste(big, (4 + c * 136, 4 + r * 136), big)
    preview.save(out / 'preview.png')


if __name__ == '__main__':
    main(sys.argv[1] if len(sys.argv) > 1 else 'out')
