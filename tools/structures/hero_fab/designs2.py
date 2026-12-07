"""Hero Fabricator, round 2: four families, five tiers, each tier much bigger than the last."""
import math
from designs import TIERS, SUIT, palette, GLASS_KEYS, GLOW_KEYS

S = [0, 1.0, 1.45, 1.95, 2.55, 3.3]          # scale per tier


def put(b, x, y, z, k, over=True):
    if y < 0:
        return
    if over or (x, y, z) not in b:
        b[(x, y, z)] = k


def suit(b, x, y, z, big=1):
    """a suit on its stand; bigger tiers get a bigger suit (1x1, then 3x3 shoulders)"""
    put(b, x, y, z, 'suit_y'); put(b, x, y + 1, z, 'suit_y')
    put(b, x, y + 2, z, 'suit_r'); put(b, x, y + 3, z, 'suit_r')
    if big >= 2:
        for dx in (-1, 1):
            put(b, x + dx, y + 2, z, 'suit_r'); put(b, x + dx, y + 1, z, 'suit_y')
        put(b, x, y + 4, z, 'suit_y')


def octa(r, x, z):
    """inside a regular-ish octagon of radius r"""
    return abs(x) <= r and abs(z) <= r and abs(x) + abs(z) <= r * 1.42


def ring_pts(r, thick=1.0):
    pts = set()
    R = int(r + thick) + 1
    for x in range(-R, R + 1):
        for z in range(-R, R + 1):
            d = math.hypot(x, z)
            if r - thick / 2 <= d <= r + thick / 2:
                pts.add((x, z))
    return pts


def disc(r):
    return {(x, z) for x in range(-int(r) - 1, int(r) + 2) for z in range(-int(r) - 1, int(r) + 2) if math.hypot(x, z) <= r + 0.35}


def plinth(b, r, steps, shape='circle', y0=0):
    """stepped plinth: each step narrower, rim in trim, inset in main, energy line at the lip"""
    for s in range(steps):
        rr = r - s * 1.5
        y = y0 + s
        for x in range(-int(rr) - 1, int(rr) + 2):
            for z in range(-int(rr) - 1, int(rr) + 2):
                inside = math.hypot(x, z) <= rr + 0.35 if shape == 'circle' else octa(rr, x, z)
                if not inside:
                    continue
                edge = (math.hypot(x, z) > rr - 0.8) if shape == 'circle' else not octa(rr - 1, x, z)
                put(b, x, y, z, 'trim' if edge else ('sec' if (x + z) % 4 == 0 and s == steps - 1 else 'main'))
        # glowing lip just inside the edge of each step
        for x in range(-int(rr), int(rr) + 1):
            for z in range(-int(rr), int(rr) + 1):
                inside = (rr - 1.6 <= math.hypot(x, z) <= rr - 0.9) if shape == 'circle' else (octa(rr - 1, x, z) and not octa(rr - 2, x, z))
                if inside and (x * 7 + z * 3) % 5 == 0:
                    put(b, x, y, z, 'energy')
    return y0 + steps


# ======================================================================== A · Grand Gantry (assembly cathedral)
def gantry(t):
    b = {}
    k = S[t]
    w = round(4 * k)                 # half width of the nave
    L = round(7 * k)                 # half length
    h = round(6 * k)                 # wall height
    # stepped podium
    for s in range(2):
        for x in range(-w - 3 + s, w + 4 - s):
            for z in range(-L - 3 + s, L + 4 - s):
                edge = x in (-w - 3 + s, w + 3 - s) or z in (-L - 3 + s, L + 3 - s)
                put(b, x, s, z, 'trim' if edge else 'main')
    y0 = 2
    # nave floor: assembly line stripe with glowing inlays
    for z in range(-L, L + 1):
        put(b, 0, y0 - 1, z, 'sec')
        if z % 3 == 0:
            put(b, -2, y0 - 1, z, 'energy'); put(b, 2, y0 - 1, z, 'energy')
    # walls: buttressed piers every 4, glass bays between, clerestory band
    bay = 4
    for side in (-1, 1):
        x = side * w
        for z in range(-L, L + 1):
            pier = (z + L) % bay == 0
            for y in range(y0, y0 + h):
                if pier:
                    put(b, x, y, z, 'trim')
                elif y == y0 or y == y0 + h - 1:
                    put(b, x, y, z, 'main')
                elif y == y0 + h // 2:
                    put(b, x, y, z, 'sec')
                else:
                    put(b, x, y, z, 'glass')
            if pier:
                # flying buttress: a stepped fin leaning out
                for d in range(1, 4):
                    for y in range(y0, y0 + h - 2 * d):
                        put(b, x + side * d, y, z, 'main' if d < 3 else 'trim')
                put(b, x + side * 3, y0 + h - 6, z, 'energy')
    # vaulted roof: arched ribs over each pier, glass panels between, a glowing ridge
    for z in range(-L, L + 1):
        rib = (z + L) % bay == 0
        for x in range(-w, w + 1):
            ry = y0 + h + round(math.sqrt(max(0, w * w - x * x)) * 0.55)
            if rib:
                put(b, x, ry, z, 'trim'); put(b, x, ry - 1, z, 'main')
            else:
                put(b, x, ry, z, 'glass' if abs(x) < w - 1 else 'main')
        put(b, 0, y0 + h + round(w * 0.55) + 1, z, 'energy' if z % 2 == 0 else 'sec')
    # end walls: back wall with a rose window, front portal arch
    for x in range(-w, w + 1):
        top = y0 + h + round(math.sqrt(max(0, w * w - x * x)) * 0.55)
        for y in range(y0, top + 1):
            rr = math.hypot(x, y - (y0 + h - 1))
            put(b, x, y, -L, 'glass' if rr < w * 0.45 and rr > 1 else 'energy' if rr <= 1 else 'main')
    for x in range(-w, w + 1):
        for y in range(y0, y0 + h + round(w * 0.55)):
            if abs(x) >= w - 1 or y >= y0 + h - 1 - round(math.sqrt(max(0, (w - 2) ** 2 - x * x)) * 0.0):
                if abs(x) > w - 3 or y >= y0 + h:
                    put(b, x, y, L, 'trim', over=False)
    put(b, 0, y0, L + 1, 'sec')            # controller
    # suit bays down the nave: pedestal, suit, overhead robot arm from the vault
    nb = max(1, (2 * L - 4) // (bay * 2) + 1)
    zs = [round(-L + 3 + i * (2 * L - 6) / max(1, nb - 1)) for i in range(nb)] if nb > 1 else [0]
    for z in zs:
        put(b, 0, y0, z, 'core')
        suit(b, 0, y0 + 1, z, big=2 if t >= 3 else 1)
        arm_top = y0 + h + round(w * 0.55) - 1
        for y in range(y0 + 6 + (1 if t >= 3 else 0), arm_top):
            put(b, 0, y, z, 'trim', over=False)
        put(b, 0, y0 + 5 + (1 if t >= 3 else 0), z, 'energy')
        for dx in (-2, 2):                                # side work cells
            put(b, dx, y0, z, 'sec'); put(b, dx, y0 + 1, z, 'energy' if t >= 2 else 'sec')
    # apse: a big display tube behind the back wall for the top suit
    if t >= 2:
        ar = 2 + t // 2
        for (x, z) in disc(ar + 1):
            put(b, x, 0, -L - ar - 2 + z, 'main'); put(b, x, 1, -L - ar - 2 + z, 'trim')
        for y in range(2, y0 + h + 2):
            for (x, z) in ring_pts(ar):
                put(b, x, y, -L - ar - 2 + z, 'glass' if y % 4 else 'energy')
        for (x, z) in disc(ar):
            put(b, x, y0 + h + 2, -L - ar - 2 + z, 'trim')
        put(b, 0, 2, -L - ar - 2, 'core')
        suit(b, 0, 3, -L - ar - 2, big=2)
    return b


# ======================================================================== B · Hero Tower (tapering spire)
def spire(t):
    b = {}
    k = S[t]
    R = round(5 * k)                     # plinth radius
    y = plinth(b, R, 2 + t // 2, 'octa')
    r = max(2, round(2.2 * k))           # shaft radius
    H = round(14 * k * (1 + 0.15 * t))   # tower height
    # the shaft: glass core inside a tapering lattice
    for i in range(H):
        yy = y + i
        taper = r + 1 + round((1 - i / H) * 1.5 * k)
        for (x, z) in ring_pts(r, 1.0):
            put(b, x, yy, z, 'glass')
        if i % 5 == 4:                                   # floating energy rings
            for (x, z) in ring_pts(r + 1.6, 1.2):
                put(b, x, yy, z, 'energy')
        # four (eight at T4+) ribs that taper in
        n = 4 if t < 4 else 8
        for j in range(n):
            a = 2 * math.pi * j / n + math.pi / 4
            for d in (taper, taper - 1):
                put(b, round(d * math.cos(a)), yy, round(d * math.sin(a)), 'trim')
        # balconies every 1/3 of the height
        if i in (H // 3, 2 * H // 3):
            for (x, z) in disc(taper + 1):
                if math.hypot(x, z) > r + 0.6:
                    put(b, x, yy, z, 'main')
            for (x, z) in ring_pts(taper + 1, 0.9):
                put(b, x, yy + 1, z, 'sec')
    # suits: one on the ground floor, one more per balcony at T3+
    put(b, 0, y, 0, 'core'); suit(b, 0, y + 1, 0, big=2 if t >= 3 else 1)
    if t >= 3:
        for i in (H // 3, 2 * H // 3):
            for (x, z) in disc(r - 0.5):
                put(b, x, y + i, z, 'sec')
            put(b, 0, y + i + 1, 0, 'core'); suit(b, 0, y + i + 2, 0, big=1)
    # buttress fins from plinth to a third of the height
    for j in range(4):
        a = 2 * math.pi * j / 4
        for d in range(r + 2, R):
            top = y + round((R - d) / (R - r - 2 + 0.01) * H * 0.38)
            for yy in range(y, top):
                put(b, round(d * math.cos(a)), yy, round(d * math.sin(a)), 'main' if yy < top - 1 else 'trim')
            put(b, round(d * math.cos(a)), top, round(d * math.sin(a)), 'energy')
    # crown: cap, narrowing tiers, a spike of core blocks
    yy = y + H
    for s in range(3):
        for (x, z) in disc(r + 1.5 - s):
            put(b, x, yy + s, z, 'trim' if s != 1 else 'sec')
    for i in range(round(4 * k)):
        put(b, 0, yy + 3 + i, 0, 'core' if i % 3 else 'energy')
    put(b, 0, 2, R + 1, 'sec')
    return b


# ======================================================================== C · Gimbal Forge (nested thick rings)
def torus_pts(R, plane, c, tilt=0.0, offset=0.0):
    """a 1-block ring; offset moves it along the ring plane's normal (for a back band)"""
    if plane == 'xy':
        e1, e2, n = (math.cos(tilt), 0, math.sin(tilt)), (0, 1, 0), (-math.sin(tilt), 0, math.cos(tilt))
    elif plane == 'zy':
        e1, e2, n = (math.sin(tilt), 0, math.cos(tilt)), (0, 1, 0), (math.cos(tilt), 0, -math.sin(tilt))
    else:
        e1, e2, n = (1, 0, 0), (0, math.sin(tilt), math.cos(tilt)), (0, math.cos(tilt), -math.sin(tilt))
    if n[0] + n[1] + n[2] > 0:           # put the back band on the side away from the camera
        n = (-n[0], -n[1], -n[2])
    pts = set()
    for a in range(0, 1440):
        th = math.radians(a / 4)
        u, v = R * math.cos(th), R * math.sin(th)
        p = [u * e1[i] + v * e2[i] + offset * n[i] for i in range(3)]
        pts.add((round(p[0]), round(c + p[1]), round(p[2])))
    return pts


def gimbal(t):
    b = {}
    k = S[t]
    radii = [round(4 * S[i]) for i in range(1, t + 1)]
    Rmax = radii[-1]
    F = Rmax + 3
    y = plinth(b, F, 2 + t // 2, 'circle')
    c = y + Rmax + 2
    # pillar up to the suit, with collars
    for yy in range(y, c - 2):
        put(b, 0, yy, 0, 'trim')
        pr = max(0, round((t - 1) * (1 - (yy - y) / max(1, c - 2 - y)) * 1.2))   # pillar flares at the base
        for x in range(-pr, pr + 1):
            for z in range(-pr, pr + 1):
                if abs(x) + abs(z) <= pr:
                    put(b, x, yy, z, 'main' if abs(x) + abs(z) < pr else 'trim')
        if (yy - y) % 4 == 3:
            for (x, z) in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                put(b, x, yy, z, 'sec')
    put(b, 0, c - 2, 0, 'core')
    suit(b, 0, c - 1, 0, big=2 if t >= 2 else 1)
    planes = [('xy', 0.0), ('zy', 0.0), ('xz', math.radians(20)), ('xy', math.radians(45)), ('xy', math.radians(-45))]
    mats = ['energy', 'sec', 'energy', 'sec', 'energy']
    for i, r in enumerate(radii):
        pl, tilt = planes[i]
        for p in torus_pts(r + 1, pl, c, tilt, offset=1.0):     # back band, a step wider
            if p[1] >= y:
                put(b, *p, 'trim')
        for p in torus_pts(r, pl, c, tilt, offset=1.0):
            if p[1] >= y:
                put(b, *p, 'main')
        for p in torus_pts(r, pl, c, tilt):                      # the glowing face
            if p[1] >= y:
                put(b, *p, mats[i])
    # emitter pylons around the floor pointing at the suit
    n = 4 + 2 * (t // 2)
    for j in range(n):
        a = 2 * math.pi * j / n + math.pi / n
        px, pz = round((F - 2) * math.cos(a)), round((F - 2) * math.sin(a))
        top = y + 3 + t
        for yy in range(y, top):
            put(b, px, yy, pz, 'main' if yy < top - 1 else 'trim')
            if yy == y:
                for (dx, dz) in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    put(b, px + dx, yy, pz + dz, 'trim')
        put(b, px, top, pz, 'core'); put(b, px, top + 1, pz, 'glass')
        # beam toward the centre
        for s in range(1, 4):
            put(b, round(px * (1 - s * 0.12)), top + s, round(pz * (1 - s * 0.12)), 'energy', over=False)
    put(b, 0, 2, F + 1, 'sec')
    return b


# ======================================================================== D · Armory Ring (pods around a fabricator tower)
def pod(b, px, y, pz, facing, big):
    """a suit pod: base, back wall, glass capsule, hood, light"""
    for (dx, dz) in ((0, 0), (1, 0), (-1, 0), (0, 1), (0, -1), (1, 1), (1, -1), (-1, 1), (-1, -1)):
        put(b, px + dx, y, pz + dz, 'trim')
    put(b, px, y, pz, 'core')
    suit(b, px, y + 1, pz, big=1)
    hgt = 5 + big
    for yy in range(y + 1, y + hgt):
        for (dx, dz) in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            back = (dx, dz) == (-facing[0], -facing[1])
            put(b, px + dx, yy, pz + dz, 'main' if back else 'glass', over=False)
        for (dx, dz) in ((1, 1), (1, -1), (-1, 1), (-1, -1)):
            put(b, px + dx, yy, pz + dz, 'trim', over=False)
    for (dx, dz) in ((0, 0), (1, 0), (-1, 0), (0, 1), (0, -1)):
        put(b, px + dx, y + hgt, pz + dz, 'sec')
    put(b, px, y + hgt + 1, pz, 'energy')


def armory(t):
    b = {}
    k = S[t]
    F = round(8 * k) + 2
    y = plinth(b, F, 2 + t // 2, 'octa')
    Ht = round(12 * k) + 2 * t
    # tower: octagonal core, glowing shaft, tiers of ledges
    for yy in range(y, y + Ht):
        tr = 2 + (1 if t >= 3 else 0) - (1 if yy > y + Ht * 0.7 else 0)
        for x in range(-tr, tr + 1):
            for z in range(-tr, tr + 1):
                if not octa(tr, x, z):
                    continue
                edge = not octa(tr - 1, x, z)
                if edge:
                    put(b, x, yy, z, 'glass' if (yy - y) % 4 in (1, 2) and abs(x) != abs(z) else 'trim')
                else:
                    put(b, x, yy, z, 'core' if (x, z) == (0, 0) else 'energy')
        if (yy - y) % 6 == 5:
            for x in range(-tr - 1, tr + 2):
                for z in range(-tr - 1, tr + 2):
                    if octa(tr + 1, x, z) and not octa(tr, x, z):
                        put(b, x, yy, z, 'sec')
    # crown and antenna
    top = y + Ht
    for s, rr in enumerate((3, 2, 1)):
        for x in range(-rr, rr + 1):
            for z in range(-rr, rr + 1):
                if octa(rr, x, z):
                    put(b, x, top + s, z, 'trim' if s != 1 else 'sec')
    for i in range(2 + t):
        put(b, 0, top + 3 + i, 0, 'energy' if i % 2 else 'core')
    # pod rings: an inner ring, plus a raised outer ring from T3
    rings = [(round(5.5 * k), 4 + 2 * t, y)]
    if t >= 3:
        rr = round(7.5 * k)
        rings.append((rr, 6 + 2 * t, y + 2))
        for (x, z) in disc(rr + 2):                       # raised terrace for the outer ring
            if math.hypot(x, z) > rr - 2:
                put(b, x, y, z, 'main'); put(b, x, y + 1, z, 'trim' if math.hypot(x, z) > rr + 1.2 or math.hypot(x, z) < rr - 1.3 else 'main')
    for (Rp, n, py) in rings:
        for j in range(n):
            a = 2 * math.pi * j / n
            px, pz = round(Rp * math.cos(a)), round(Rp * math.sin(a))
            facing = (-round(math.cos(a)), -round(math.sin(a)))
            pod(b, px, py, pz, facing, 1 if t < 4 else 2)
            # arm from the tower to each pod
            arm_y = py + 7 + (1 if t >= 4 else 0)
            for d10 in range(30, int(Rp * 10) - 10, 5):
                d = d10 / 10
                put(b, round(d * math.cos(a)), arm_y + (1 if d < 3.5 else 0), round(d * math.sin(a)), 'sec', over=False)
    # walkway ring between pods
    for (x, z) in ring_pts(rings[0][0] - 2.4, 1.0):
        put(b, x, y - 1, z, 'energy' if (x + z) % 3 == 0 else 'sec')
    put(b, 0, 2, F + 1, 'sec')
    return b


FAMILIES = [
    ('A', 'Grand Gantry', 'an assembly cathedral: buttressed glass nave, vaulted roof, an apse display tube', gantry),
    ('B', 'Hero Tower', 'a tapering spire with a glass core, floating rings and balconies, taller every tier', spire),
    ('C', 'Gimbal Forge', 'the suit floats inside nested rings, one bigger ring per tier, with emitter pylons', gimbal),
    ('D', 'Armory Ring', 'suit pods around a fabricator tower; a second raised ring of pods from Tier 3', armory),
]
