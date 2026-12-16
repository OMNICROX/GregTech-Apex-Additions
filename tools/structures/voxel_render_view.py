"""Orthographic voxel render at any yaw/pitch: python3 render2.py in.json out.png yaw pitch [scale]"""
import json, math, sys
from PIL import Image, ImageDraw
from voxel_render import COL

g = json.load(open(sys.argv[1]))['g']
yaw, pitch = math.radians(float(sys.argv[3])), math.radians(float(sys.argv[4]))
scale = float(sys.argv[5]) if len(sys.argv) > 5 else 12
vox = {}
for k, c in g.items():
    if c in (' ', '-'):
        continue
    x, y, z = map(int, k.split(','))
    vox[(x, y, z)] = c
# camera looks along v (from the eye into the scene); world -> screen basis
cy, sy, cp, sp = math.cos(yaw), math.sin(yaw), math.cos(pitch), math.sin(pitch)
right = (cy, 0, -sy)
fwd = (sy * cp, -sp, cy * cp)            # view direction
up = (sy * sp, cp, cy * sp)
light = (0.4, 0.8, 0.45)


def proj(p):
    return (p[0] * right[0] + p[1] * right[1] + p[2] * right[2], -(p[0] * up[0] + p[1] * up[1] + p[2] * up[2]))


FACES = [((1, 0, 0), [(1, 0, 0), (1, 1, 0), (1, 1, 1), (1, 0, 1)]), ((-1, 0, 0), [(0, 0, 0), (0, 0, 1), (0, 1, 1), (0, 1, 0)]),
         ((0, 1, 0), [(0, 1, 0), (0, 1, 1), (1, 1, 1), (1, 1, 0)]), ((0, -1, 0), [(0, 0, 0), (1, 0, 0), (1, 0, 1), (0, 0, 1)]),
         ((0, 0, 1), [(0, 0, 1), (1, 0, 1), (1, 1, 1), (0, 1, 1)]), ((0, 0, -1), [(0, 0, 0), (0, 1, 0), (1, 1, 0), (1, 0, 0)])]
pts = [proj(p) for p in vox]
minx, maxx = min(p[0] for p in pts) - 2, max(p[0] for p in pts) + 3
miny, maxy = min(p[1] for p in pts) - 3, max(p[1] for p in pts) + 2
img = Image.new('RGB', (int((maxx - minx) * scale), int((maxy - miny) * scale)), (170, 205, 235))
dr = ImageDraw.Draw(img)
order = sorted(vox, key=lambda p: -(p[0] * fwd[0] + p[1] * fwd[1] + p[2] * fwd[2]))
for p in order:
    c = COL.get(vox[p], (255, 0, 255))
    for n, quad in FACES:
        if n[0] * fwd[0] + n[1] * fwd[1] + n[2] * fwd[2] >= 0:
            continue
        if (p[0] + n[0], p[1] + n[1], p[2] + n[2]) in vox:
            continue
        sh = 0.55 + 0.45 * max(0, n[0] * light[0] + n[1] * light[1] + n[2] * light[2])
        col = tuple(int(v * sh) for v in c)
        poly = []
        for q in quad:
            sx, sy_ = proj((p[0] + q[0], p[1] + q[1], p[2] + q[2]))
            poly.append(((sx - minx) * scale, (sy_ - miny) * scale))
        dr.polygon(poly, fill=col, outline=tuple(int(v * 0.85) for v in col))
img.save(sys.argv[2])
