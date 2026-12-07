"""Hero Fabricator: four structure families, five tiers each. Each tier contains the tier before it and grows."""
import math

G = 'gtceu/casings/'
A = 'gtapexadditions/casing/'
N = 'gtna/casings/'

# per-tier materials: main casing, secondary casing, frame/trim, glass, glowing core, energy accent
TIERS = {
    1: dict(name='Steel Booth', volt='MV', main=G + 'solid/machine_casing_solid_steel.png', sec=G + 'mechanic/machine_casing_assembly_line.png',
            trim=G + 'gcym/nonconducting_casing.png', glass=G + 'transparent/tempered_glass.png', core=G + 'unique/heat_vent.png',
            energy=G + 'coils/machine_coil_cupronickel.png'),
    2: dict(name='Workshop', volt='EV', main=G + 'solid/machine_casing_clean_stainless_steel.png', sec=G + 'mechanic/machine_casing_assembly_control.png',
            trim=G + 'gcym/stress_proof_casing.png', glass=G + 'transparent/laminated_glass.png', core=G + 'gcym/large_scale_assembling_casing.png',
            energy=G + 'coils/machine_coil_rtm_alloy.png'),
    3: dict(name='Armory', volt='LuV', main=G + 'solid/machine_casing_robust_tungstensteel.png', sec=G + 'hpca/high_power_casing.png',
            trim=G + 'fusion/fusion_casing.png', glass=G + 'transparent/fusion_glass.png', core=G + 'fusion/fusion_coil.png',
            energy=G + 'coils/machine_coil_trinium.png'),
    4: dict(name='Hall of Heroes', volt='UV', main=A + 'advanced_iridium_plated_casing.png', sec=G + 'fusion/fusion_casing_mk3.png',
            trim=N + 'three_proof_computer_casing.png', glass=N + 'plasma_field_glass.png', core=A + 'hyper_core.png',
            energy=G + 'coils/machine_coil_tritanium.png'),
    5: dict(name='Ascension Forge', volt='UEV', main=N + 'neutronium_stable_casing.png', sec=A + 'magtech_casing.png',
            trim=N + 'dimensionally_transcendent_casing.png', glass=A + 'force_field_glass.png', core=N + 'spacetime_assembly_line_unit.png',
            energy=A + 'infinity_cooled_casing.png'),
}
SUIT = {'suit_r': N + 'abs_red_casing.png', 'suit_y': N + 'abs_yellow_casing.png'}
GLASS_KEYS = {'glass'}
GLOW_KEYS = {'core', 'energy', 'suit_r', 'suit_y'}


def palette(t):
    p = dict(SUIT)
    p.update({k: v for k, v in TIERS[t].items() if k not in ('name', 'volt')})
    return p


def put(b, x, y, z, k, over=True):
    if over or (x, y, z) not in b:
        b[(x, y, z)] = k


def suit(b, x, y, z, tall=2):
    """a suit on its stand: legs (yellow) and torso/helmet (red)"""
    put(b, x, y, z, 'suit_y')
    for i in range(1, tall + 1):
        put(b, x, y + i, z, 'suit_r')


def circle_pts(r):
    pts = set()
    for a in range(0, 360 * 4):
        t = math.radians(a / 4)
        pts.add((round(r * math.cos(t)), round(r * math.sin(t))))
    return pts


def disc_pts(r):
    return {(x, z) for x in range(-r, r + 1) for z in range(-r, r + 1) if x * x + z * z <= r * r + r}


# ---------------------------------------------------------------- A: Gantry Bay (grows in length and height)
def gantry(t):
    b = {}
    w = 2 + t            # half width: 3..7
    L = 3 + 3 * t        # half length: 6..18 -> length 7..37? kept modest below
    L = [0, 3, 5, 7, 9, 11][t]
    h = 4 + t            # wall height
    for x in range(-w, w + 1):
        for z in range(-L, L + 1):
            put(b, x, 0, z, 'main')
    for z in range(-L, L + 1):
        put(b, 0, 0, z, 'sec')               # conveyor stripe
    # side walls: trim pillars every 2, glass between
    for side in (-w, w):
        for z in range(-L, L + 1):
            for y in range(1, h + 1):
                pillar = (z - L) % 3 == 0
                put(b, side, y, z, 'trim' if pillar or y == h else 'glass')
    # back wall
    for x in range(-w, w + 1):
        for y in range(1, h + 1):
            put(b, x, y, -L, 'main' if (x + y) % 3 else 'sec')
    # roof gantry beams across every 2 blocks, plus a spine
    for z in range(-L, L + 1, 3):
        for x in range(-w, w + 1):
            put(b, x, h + 1, z, 'trim')
    for z in range(-L, L + 1):
        put(b, 0, h + 1, z, 'sec')
    # suit bays along the line: pedestal + suit + robot arm above
    for z in range(-L + 2, L - 1, 4):
        put(b, 0, 1, z, 'core')
        suit(b, 0, 2, z)
        for y in range(5, h + 1):
            put(b, 0, y, z, 'energy')
        if t >= 3:
            for x in (-2, 2):
                put(b, x, 1, z, 'sec')
                put(b, x, 2, z, 'energy')
    # front arch with controller
    for x in range(-w, w + 1):
        put(b, x, h, L, 'trim')
    for y in range(1, h):
        put(b, -w, y, L, 'trim'); put(b, w, y, L, 'trim')
    put(b, 0, 1, L + 1, 'sec')
    return b


# ---------------------------------------------------------------- B: Display Spire (grows in height)
def spire(t):
    b = {}
    r = [0, 2, 2, 3, 3, 4][t]
    H = [0, 6, 9, 12, 15, 19][t]
    R = r + 2
    for (x, z) in disc_pts(R):
        put(b, x, 0, z, 'main')
    for (x, z) in circle_pts(R):
        put(b, x, 0, z, 'trim')
    for (x, z) in disc_pts(r):
        put(b, x, 1, z, 'sec')
    # glass tube
    for y in range(2, H):
        for (x, z) in circle_pts(r):
            put(b, x, y, z, 'glass')
        if (y - 2) % 3 == 2:
            for (x, z) in circle_pts(r + 1):
                put(b, x, y, z, 'energy')
    put(b, 0, 2, 0, 'core')
    suit(b, 0, 3, 0, tall=2 if t < 4 else 3)
    # buttresses
    n = 4 if t < 3 else 8
    for i in range(n):
        a = 2 * math.pi * i / n + math.pi / n
        x, z = round(R * math.cos(a)), round(R * math.sin(a))
        top = min(H - 2, 3 + 2 * t)
        for y in range(1, top):
            put(b, x, y, z, 'trim')
        put(b, x, top, z, 'energy')
    # crown
    for (x, z) in circle_pts(r):
        put(b, x, H, z, 'trim')
    for (x, z) in disc_pts(max(1, r - 1)):
        put(b, x, H, z, 'sec')
    for y in range(H + 1, H + 1 + max(1, t - 1)):
        put(b, 0, y, 0, 'core')
    put(b, 0, 1, R + 1, 'sec')
    return b


# ---------------------------------------------------------------- C: Gimbal Forge (a new ring per tier around the suit)
def gimbal(t):
    b = {}
    radii = [3, 4, 5, 6, 7][:t]
    c = 1 + radii[-1]          # ring centre height
    F = radii[-1] + 2
    for (x, z) in disc_pts(F):
        put(b, x, 0, z, 'main')
    for (x, z) in circle_pts(F):
        put(b, x, 0, z, 'trim')
    for i in range(8):                       # floor spokes
        a = 2 * math.pi * i / 8
        for d in range(2, F):
            put(b, round(d * math.cos(a)), 0, round(d * math.sin(a)), 'sec')
    # central column: pedestal stack up to the suit at the ring centre
    for y in range(1, c - 1):
        put(b, 0, y, 0, 'trim')
    put(b, 0, c - 1, 0, 'core')
    suit(b, 0, c, 0)
    planes = ['xy', 'zy', 'xz', 'xy45', 'zy45']
    mats = ['energy', 'sec', 'energy', 'sec', 'energy']
    for i, r in enumerate(radii):
        pl = planes[i]
        for a in range(0, 1440):
            th = math.radians(a / 4)
            u, v = r * math.cos(th), r * math.sin(th)
            if pl == 'xy':
                p = (round(u), round(c + v), 0)
            elif pl == 'zy':
                p = (0, round(c + v), round(u))
            elif pl == 'xz':
                p = (round(u), c, round(v))
            elif pl == 'xy45':
                p = (round(u * 0.7071), round(c + v), round(u * 0.7071))
            else:
                p = (round(u * 0.7071), round(c + v), round(-u * 0.7071))
            if p[1] >= 1:
                put(b, *p, mats[i])
    # support pylons to the floor under the lowest points of vertical rings
    for (x, y, z), k in list(b.items()):
        if k in ('energy', 'sec') and y > 0 and (x, y - 1, z) not in b and (x != 0 or z != 0):
            low = y - 1
            while low >= 1 and (x, low, z) not in b:
                low -= 1
            if y - low <= 2:
                for yy in range(low + 1, y):
                    put(b, x, yy, z, 'trim')
    # four glass-topped emitters
    for i in range(4):
        a = 2 * math.pi * i / 4 + math.pi / 4
        x, z = round((F - 1) * math.cos(a)), round((F - 1) * math.sin(a))
        for y in range(1, 2 + t):
            put(b, x, y, z, 'trim')
        put(b, x, 2 + t, z, 'core')
        put(b, x, 3 + t, z, 'glass')
    put(b, 0, 1, F + 1, 'sec')
    return b


# ---------------------------------------------------------------- D: Armory Ring (a ring of suit pods around a fabricator tower)
def armory(t):
    b = {}
    pods = [0, 4, 6, 8, 10, 12][t]
    Rp = [0, 4, 5, 6, 7, 8][t]
    F = Rp + 2
    for (x, z) in disc_pts(F):
        put(b, x, 0, z, 'main')
    for (x, z) in circle_pts(Rp):
        put(b, x, 0, z, 'sec')
    # fabricator tower
    Ht = 4 + 2 * t
    for y in range(1, Ht):
        for (x, z) in ((0, 0), (1, 0), (-1, 0), (0, 1), (0, -1)):
            put(b, x, y, z, 'energy' if (x, z) == (0, 0) and y % 2 == 0 else 'trim' if (x, z) != (0, 0) else 'core')
    for (x, z) in disc_pts(2):
        put(b, x, Ht, z, 'sec')
    put(b, 0, Ht + 1, 0, 'core')
    # arms from the tower out to each pod
    for i in range(pods):
        a = 2 * math.pi * i / pods
        px, pz = round(Rp * math.cos(a)), round(Rp * math.sin(a))
        # pod: base, suit, glass capsule, cap
        put(b, px, 1, pz, 'core')
        suit(b, px, 2, pz)
        for (dx, dz) in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            for y in range(1, 5):
                put(b, px + dx, y, pz + dz, 'glass', over=False)
        for (dx, dz) in ((0, 0), (1, 0), (-1, 0), (0, 1), (0, -1)):
            put(b, px + dx, 5, pz + dz, 'trim')
        # overhead arm
        for d in range(2, Rp):
            put(b, round(d * math.cos(a)), Ht - 1, round(d * math.sin(a)), 'sec', over=False)
        put(b, px, 6, pz, 'energy')
        for y in range(7, Ht):
            put(b, px, y, pz, 'trim', over=False)
    put(b, 0, 1, F + 1, 'sec')
    return b


FAMILIES = [
    ('A', 'Gantry Bay', 'an assembly hall that gets longer and taller each tier', gantry),
    ('B', 'Display Spire', 'a glass showcase tube that gets taller each tier', spire),
    ('C', 'Gimbal Forge', 'a new gimbal ring around the suit each tier', gimbal),
    ('D', 'Armory Ring', 'more suit pods around the fabricator tower each tier', armory),
]
