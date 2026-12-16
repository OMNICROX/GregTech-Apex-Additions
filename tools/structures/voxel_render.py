"""Quick isometric voxel render of a structure dict {"x,y,z": char} -> PNG (painter's order, visible faces only)."""
import json, sys
from PIL import Image, ImageDraw

COL = {
    'P': (92, 96, 104), 'R': (150, 165, 180), 'K': (50, 56, 76), 'W': (214, 218, 222), 'T': (110, 112, 120), 'G': (150, 200, 225),
    'B': (150, 150, 150), '1': (120, 120, 125), '2': (175, 180, 185), '3': (205, 190, 200), '4': (70, 75, 95),
    'F': (110, 110, 115), 'X': (200, 180, 195), 'Y': (55, 60, 80), 'O': (130, 130, 135), 'Q': (200, 185, 195),
    'U': (60, 65, 85), 'A': (150, 110, 70), 'L': (200, 170, 60), 'S': (160, 120, 80), 'H': (90, 90, 90), '~': (60, 200, 90), 'N': (255, 230, 150),
}


def render(g, out, flip=False, scale=14):
    vox = {}
    for k, c in g.items():
        if c in (' ', '-'):
            continue
        x, y, z = map(int, k.split(','))
        if flip:
            x, z = 40 - x, 40 - z
        vox[(x, y, z)] = c
    xs = [p[0] for p in vox]; zs = [p[2] for p in vox]; ys = [p[1] for p in vox]
    Wd = int((max(xs) - min(xs) + max(zs) - min(zs) + 4) * scale * 0.87) + 40
    Ht = int((max(ys) + 4) * scale + (max(xs) - min(xs) + max(zs) - min(zs) + 4) * scale * 0.5) + 40
    img = Image.new('RGB', (Wd, Ht), (170, 205, 235))
    dr = ImageDraw.Draw(img)
    ox = (max(zs) - min(zs) + 2) * scale * 0.87 + 20
    oy = (max(ys) + 2) * scale + 20

    def P(x, y, z):
        u = (x - min(xs)) - (z - min(zs))
        v = (x - min(xs)) + (z - min(zs))
        return (ox + u * scale * 0.87, oy + v * scale * 0.5 - y * scale)

    order = sorted(vox, key=lambda p: (p[0] + p[2], p[1]))
    for (x, y, z) in order:
        c = COL.get(vox[(x, y, z)], (255, 0, 255))
        sh = lambda f: tuple(int(v * f) for v in c)
        if (x, y + 1, z) not in vox:
            dr.polygon([P(x, y + 1, z), P(x + 1, y + 1, z), P(x + 1, y + 1, z + 1), P(x, y + 1, z + 1)], fill=sh(1.0), outline=sh(0.85))
        if (x, y, z + 1) not in vox:   # face toward +z (left on screen)
            dr.polygon([P(x, y, z + 1), P(x + 1, y, z + 1), P(x + 1, y + 1, z + 1), P(x, y + 1, z + 1)], fill=sh(0.75), outline=sh(0.62))
        if (x + 1, y, z) not in vox:   # face toward +x (right)
            dr.polygon([P(x + 1, y, z), P(x + 1, y, z + 1), P(x + 1, y + 1, z + 1), P(x + 1, y + 1, z)], fill=sh(0.58), outline=sh(0.48))
    img.save(out)


if __name__ == '__main__':
    g = json.load(open(sys.argv[1]))['g']
    # front view: the facade (z=0) should face the camera -> flip z so z=0 is nearest
    render(g, sys.argv[2], flip=True)
    render(g, sys.argv[3], flip=False)
