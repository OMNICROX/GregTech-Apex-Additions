"""Isometric voxel renderer using real block textures."""
from PIL import Image, ImageDraw, ImageFont, ImageFilter
import math

T = '/tmp/claude-0/hf/tex/'
_tex = {}
_face = {}


def tex(path):
    if path not in _tex:
        im = Image.open(T + path).convert('RGBA')
        im = im.crop((0, 0, im.width, im.width)).resize((16, 16), Image.NEAREST)
        _tex[path] = im
    return _tex[path]


def _shade(im, f):
    r, g, b, a = im.split()
    r = r.point(lambda v: min(255, int(v * f)))
    g = g.point(lambda v: min(255, int(v * f)))
    b = b.point(lambda v: min(255, int(v * f)))
    return Image.merge('RGBA', (r, g, b, a))


def _affine(origin, du, dv):
    # screen = origin + u*du + v*dv  ->  invert for PIL (input = a*X + b*Y + c)
    det = du[0] * dv[1] - du[1] * dv[0]
    ia, ib = dv[1] / det, -dv[0] / det
    id_, ie = -du[1] / det, du[0] / det
    ox, oy = origin
    return (ia, ib, -(ia * ox + ib * oy), id_, ie, -(id_ * ox + ie * oy))


def face(path, which, W, glow=False):
    key = (path, which, W, glow)
    if key in _face:
        return _face[key]
    t = tex(path)
    s = W / 16.0
    if which == 'top':
        data = _affine((W / 2, 0), (W / 2 / 16, W / 4 / 16), (-W / 2 / 16, W / 4 / 16))
        shade = 1.0
    elif which == 'left':
        data = _affine((0, W / 4), (W / 2 / 16, W / 4 / 16), (0, W / 2 / 16))
        shade = 0.80
    else:
        data = _affine((W / 2, W / 2), (W / 2 / 16, -W / 4 / 16), (0, W / 2 / 16))
        shade = 0.62
    # supersample for clean edges
    big = t.resize((16, 16), Image.NEAREST)
    out = big.transform((W, W), Image.AFFINE, data, resample=Image.NEAREST, fillcolor=(0, 0, 0, 0))
    if not glow:
        out = _shade(out, shade)
    else:
        out = _shade(out, 0.95 + 0.05 * shade)
    # clip to polygon (avoid wrap artefacts)
    mask = Image.new('L', (W, W), 0)
    d = ImageDraw.Draw(mask)
    if which == 'top':
        poly = [(W / 2, 0), (W, W / 4), (W / 2, W / 2), (0, W / 4)]
    elif which == 'left':
        poly = [(0, W / 4), (W / 2, W / 2), (W / 2, W), (0, 3 * W / 4)]
    else:
        poly = [(W / 2, W / 2), (W, W / 4), (W, 3 * W / 4), (W / 2, W)]
    d.polygon(poly, fill=255)
    a = out.split()[3]
    a = Image.composite(a, Image.new('L', (W, W), 0), mask)
    out.putalpha(a)
    _face[key] = out
    return out


def render(blocks, palette, title='', subtitle='', size=(1600, 1300), glass=(), glow=(), bg=((58, 66, 92), (150, 160, 186)), fixedW=None):
    """blocks: {(x,y,z): key}; palette: key -> texture path."""
    if not blocks:
        raise ValueError('empty')
    xs = [p[0] for p in blocks]; ys = [p[1] for p in blocks]; zs = [p[2] for p in blocks]
    minx, maxx, miny, maxy, minz, maxz = min(xs), max(xs), min(ys), max(ys), min(zs), max(zs)
    # screen extents in block units
    def scr(x, y, z):
        return ((x - z) / 2.0, (x + z) / 4.0 - y / 2.0)
    pts = [scr(x, y, z) for x in (minx, maxx + 1) for y in (miny, maxy + 1) for z in (minz, maxz + 1)]
    sxmin = min(p[0] for p in pts); sxmax = max(p[0] for p in pts)
    symin = min(p[1] for p in pts); symax = max(p[1] for p in pts)
    availw, availh = size[0] - 120, size[1] - 190
    W = int(min(availw / (sxmax - sxmin + 0.5), availh / (symax - symin + 0.75), 64))
    W -= W % 4
    W = max(W, 8)
    if fixedW:
        W = fixedW
    img = Image.new('RGBA', size)
    # background gradient
    top, bot = bg
    gd = ImageDraw.Draw(img)
    for yy in range(size[1]):
        f = yy / size[1]
        gd.line([(0, yy), (size[0], yy)], fill=tuple(int(top[i] + (bot[i] - top[i]) * f) for i in range(3)) + (255,))
    ox = size[0] / 2 - (sxmin + sxmax) / 2 * W - W / 2
    oy = 140 + (availh - (symax - symin) * W) / 2 - symin * W
    # soft floor shadow
    sh = Image.new('L', size, 0)
    sd = ImageDraw.Draw(sh)
    floor = [scr(x, miny, z) for x in (minx - 1, maxx + 2) for z in (minz - 1, maxz + 2)]
    fp = [(ox + p[0] * W + W / 2, oy + p[1] * W + W / 2) for p in (floor[0], floor[2], floor[3], floor[1])]
    sd.polygon(fp, fill=110)
    sh = sh.filter(ImageFilter.GaussianBlur(18))
    img.paste(Image.new('RGBA', size, (0, 0, 0, 255)), (0, 0), sh)

    solid = {p for p, k in blocks.items() if k not in glass}
    glows = []
    order = sorted(blocks, key=lambda p: (p[0] + p[1] + p[2], p[1], p[0]))
    for (x, y, z) in order:
        k = blocks[(x, y, z)]
        path = palette[k]
        isg = k in glass
        sx = ox + (x - z) * W / 2
        sy = oy + (x + z) * W / 4 - y * W / 2
        for which, nb in (('top', (x, y + 1, z)), ('left', (x, y, z + 1)), ('right', (x + 1, y, z))):
            n = blocks.get(nb)
            if n is not None:
                if nb in solid and not isg:
                    continue
                if n == k:
                    continue
                if nb in solid and isg:
                    continue
            f = face(path, which, W, glow=k in glow)
            # ambient occlusion: darken a face by the solid blocks around the cell it faces
            if not isg and k not in glow:
                cx, cy, cz = nb
                if which == 'top':
                    around = [(cx + i, cy, cz + j) for i in (-1, 0, 1) for j in (-1, 0, 1) if i or j]
                elif which == 'left':
                    around = [(cx + i, cy + j, cz) for i in (-1, 0, 1) for j in (-1, 0, 1) if i or j]
                else:
                    around = [(cx, cy + j, cz + i) for i in (-1, 0, 1) for j in (-1, 0, 1) if i or j]
                occ = sum(1 for q in around if q in solid)
                depth = 0.82 + 0.18 * ((y - miny) / max(1, maxy - miny))
                fac = max(0.45, (1 - 0.055 * occ) * depth)
                if fac < 0.99:
                    f = _shade(f, fac)
            img.alpha_composite(f, (int(round(sx)), int(round(sy))))
            if k in glow:
                glows.append((sx, sy))
    # bloom around glowing blocks
    if glows:
        gl = Image.new('RGBA', size, (0, 0, 0, 0))
        gdr = ImageDraw.Draw(gl)
        for (gx, gy) in glows:
            gdr.ellipse([gx - W * 0.15, gy - W * 0.05, gx + W * 1.15, gy + W * 1.05], fill=(120, 200, 255, 26))
        gl = gl.filter(ImageFilter.GaussianBlur(max(4, W // 2)))
        img = Image.alpha_composite(img, gl)
    d = ImageDraw.Draw(img)
    try:
        fb = ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf', 34)
        fs = ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf', 20)
    except Exception:
        fb = fs = ImageFont.load_default()
    d.text((36, 28), title, font=fb, fill=(240, 236, 220))
    d.text((38, 76), subtitle, font=fs, fill=(170, 200, 230))
    dims = f"{maxx - minx + 1} x {maxy - miny + 1} x {maxz - minz + 1}  ·  {len(blocks)} blocks"
    d.text((38, size[1] - 44), dims, font=fs, fill=(150, 156, 180))
    render.lastW = W
    return img.convert('RGB')
