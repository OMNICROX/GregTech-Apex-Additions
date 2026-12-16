"""The Architecture Fabricator as three fluted, twisting needle spires round a hub (V's reference picture, Dec 16).
Run: python3 architecture_fabricator.py > out.json, then copy "pattern" into structures/gtpp_industrial.json with "-" -> " ".
Preview: python3 voxel_render_view.py out.json view.png <yaw> <pitch> [scale].
Writes {"g": {"x,y,z": char}, "pattern": [z][y] rows} to stdout; --stats prints block counts to stderr."""
import json, math, sys

W = D = 37
H = 63
C = 18                                  # centre of the plaza
g = {}


def s(x, y, z, c):
    if 0 <= x < W and 0 <= y < H and 0 <= z < D:
        g[(x, y, z)] = c


def get(x, y, z):
    return g.get((x, y, z), ' ')


# ---------------- plaza: a round two-step platform with a lit ring ----------------
for x in range(W):
    for z in range(D):
        d = math.hypot(x - C, z - C)
        if d <= 18.2:
            s(x, 0, z, 'P' if d > 16.8 else ' ')       # lower step (a ring; the deck hides the rest)
        if d <= 17.2:
            s(x, 1, z, 'P')                              # the deck, hatches go anywhere on it
        if 15.1 < d <= 15.8:
            s(x, 1, z, 'N')                              # a ring of light set into the deck
        if 16.4 < d <= 17.2:
            s(x, 2, z, 'T')                              # kerb

# ---------------- the spires ----------------
SPIRES = [  # (angle of the spire round the plaza, height, base radius, flutes, twist per layer in degrees)
    (90, 58, 6.6, 16, 1.2),
    (210, 50, 5.8, 14, -1.5),
    (330, 43, 5.2, 14, 1.8),
]
DIST = 10.4


def radius(y, height, base):
    """a flared skirt sweeping up into a slender shaft that swells and narrows in waves, then the needle"""
    t = min(1.0, max(0.0, y / height))
    core = base * (0.26 + 0.74 * (1 - t) ** 2.4) + 0.9 * (1 - t)
    wave = 1 + 0.11 * math.cos(2 * math.pi * (t * 4.2 - 0.1)) * (1 - t)
    tip = min(1.0, (1 - t) / 0.22) ** 0.8          # the last fifth draws in to the needle
    return max(0.4, core * wave * tip)


for idx, (ang, height, base, flutes, twist) in enumerate(SPIRES):
    sx = C + DIST * math.cos(math.radians(ang))
    sz = C + DIST * math.sin(math.radians(ang))
    for y in range(2, height):
        r = radius(y - 2, height - 2, base)
        for x in range(int(sx - base - 2), int(sx + base + 3)):
            for z in range(int(sz - base - 2), int(sz + base + 3)):
                dx, dz = x + 0.5 - sx, z + 0.5 - sz
                d = math.hypot(dx, dz)
                a = (math.degrees(math.atan2(dz, dx)) - twist * y) % 360
                sector = int(a / (360 / flutes))
                fin = sector % 2 == 0
                rr = r if fin else r - 1.4
                if d <= rr and d > rr - 1.25:
                    c = 'W' if fin else 'T'
                    # light strips run up the grooves of the lower drums
                    if not fin and (3 <= y <= 7 or (y % 9 == 4 and y < height * 0.5)) and sector % 4 == 1:
                        c = 'N'
                    s(x, y, z, c)
                elif d <= rr - 1.25 and get(x, y, z) == ' ':
                    s(x, y, z, '-' if r > 2.2 else 'T')   # hollow inside; the needle is solid
    # the needle: a solid core where the drums get too thin, then frames and a light at the very tip
    nx, nz = int(sx), int(sz)
    for y in range(2, height):
        if radius(y - 2, height - 2, base) < 2.0:
            s(nx, y, nz, 'W')
            if radius(y - 2, height - 2, base) >= 1.3:
                for (ox, oz) in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    if get(nx + ox, y, nz + oz) in (' ', '-'):
                        s(nx + ox, y, nz + oz, 'T')
    for y in range(height, height + 3):
        s(nx, y, nz, 'Y')
    s(nx, height + 3, nz, 'N')

# ---------------- the hub: a low round workshop with a glass band, the sawbenches inside ----------------
HR = 4.6
for y in range(2, 9):
    for x in range(W):
        for z in range(D):
            d = math.hypot(x + 0.5 - C - 0.5, z + 0.5 - C - 0.5)
            if HR - 1 < d <= HR:
                c = 'K' if y in (2, 8) else ('G' if y in (4, 5, 6) else 'W')
                s(x, y, z, c)
            elif d <= HR - 1:
                s(x, y, z, '-' if y < 8 else 'W')
# dome over the hub
for i, y in enumerate(range(9, 12)):
    rr = HR - 1 - i * 1.3
    for x in range(W):
        for z in range(D):
            d = math.hypot(x - C, z - C)
            if rr - 1.1 < d <= rr:
                s(x, y, z, 'R')
s(C, 12, C, 'R'); s(C, 13, C, 'Y'); s(C, 14, C, 'N')
# controller in the hub's wall facing the front (low z), sawbenches and the item pipe ring inside
s(C, 3, C - 4, '~'); s(C, 2, C - 4, 'A'); s(C, 4, C - 4, 'A'); s(C - 1, 3, C - 4, 'A'); s(C + 1, 3, C - 4, 'A')
for (dx, dz) in ((0, 2), (2, 0), (-2, 0), (0, -2)):
    s(C + dx, 2, C + dz, 'S')
for x in range(W):
    for z in range(D):
        d = math.hypot(x - C, z - C)
        if 0.5 < d <= 1.5:
            s(x, 1, z, 'B')                              # the item pipe ring the benches feed
s(C, 1, C, '3')

# ---------------- lamp posts on the plaza ----------------
for k in range(12):
    a = math.radians(k * 30 + 15)
    x, z = int(round(C + 16 * math.cos(a))), int(round(C + 16 * math.sin(a)))
    for y in (2, 3):
        s(x, y, z, 'F')
    s(x, 4, z, 'N')

out = []
for z in range(D):
    out.append([''.join(get(x, y, z) for x in reversed(range(W))) for y in reversed(range(H))])
if '--stats' in sys.argv:
    from collections import Counter
    print(sorted(Counter(g.values()).items(), key=lambda kv: -kv[1]), file=sys.stderr)
json.dump({'g': {f'{x},{y},{z}': c for (x, y, z), c in g.items()}, 'pattern': out}, sys.stdout)
