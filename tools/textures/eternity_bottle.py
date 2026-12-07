#!/usr/bin/env python3
"""Fills the flask of the Eternity Bottle's own texture with a starfield.

    python3 tools/textures/eternity_bottle.py

The bottle is NH-Utilities' Eternity Vial texture (the same picture as the Time Vial); there the stars come only from
Avaritia's cosmic shader. That shader is not drawn everywhere (not on a held item while a shader pack is on, not
without Avaritia), so the stars are also painted into the texture, inside the mask's area. Reads the Time in a
Bottle texture and the mask, writes eternity_bottle.png next to them.
"""
from pathlib import Path

from PIL import Image

from apex_circuits import cosmic_core

T = Path(__file__).resolve().parents[2] / 'src/main/resources/assets/gtapexadditions/textures/item'
S = 16


def main():
    bottle = Image.open(T / 'time_in_a_bottle.png').convert('RGBA')
    mask = Image.open(T / 'eternity_bottle_mask.png').convert('RGBA')
    frames = bottle.size[1] // S
    out = bottle.copy()
    for f in range(frames):
        for y in range(S):
            for x in range(S):
                if mask.getpixel((x, y + f * S))[3] == 0:
                    continue
                r, g, b, a = bottle.getpixel((x, y + f * S))
                if a == 0:
                    continue
                shade = 0.7 + 0.5 * (r + g + b) / 765   # keep the glass's own light and dark
                c = cosmic_core(x, y, f, frames)
                out.putpixel((x, y + f * S), tuple(min(255, int(v * shade)) for v in c) + (a,))
    out.save(T / 'eternity_bottle.png')


if __name__ == '__main__':
    main()
