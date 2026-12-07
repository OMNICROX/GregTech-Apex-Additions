"""LabPBR emission maps (<texture>_s.png) for light blocks whose mod ships none, so shader packs that read LabPBR
emission (Complementary: "IPBR+ Emissive Mode: labPBR > IPBR+", or RP Support: labPBR) make every face with that
texture glow: full blocks, GTNH shapes, microblocks. No block ids involved, and no light is cast by the shader.
LabPBR _s: R smoothness, G F0, B porosity, A emission (0-254 = strength, 255 = none).
Usage: python3 -I labpbr_lights.py <dir with the mod's block textures> <out dir> [strength 1-254]
"""
import os, shutil, sys
from PIL import Image

src, out = sys.argv[1], sys.argv[2]
strength = int(sys.argv[3]) if len(sys.argv) > 3 else 200
os.makedirs(out, exist_ok=True)
n = 0
for fn in sorted(os.listdir(src)):
    if not fn.endswith('.png') or fn.endswith('_s.png') or fn.endswith('_n.png'):
        continue
    im = Image.open(os.path.join(src, fn)).convert('RGBA')
    px = im.load()
    lit = any(max(px[x, y][:3]) >= 70 for x in range(im.width) for y in range(im.height))
    s = Image.new('RGBA', im.size)
    sp = s.load()
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = px[x, y]
            # the dark frame of a bar / panel lamp does not glow; an all-dark lamp (black) glows as a whole
            dark = lit and max(r, g, b) < 70
            sp[x, y] = (0, 10, 0, 255 if dark or a == 0 else strength)
    s.save(os.path.join(out, fn[:-4] + '_s.png'))
    if os.path.exists(os.path.join(src, fn + '.mcmeta')):
        shutil.copy(os.path.join(src, fn + '.mcmeta'), os.path.join(out, fn[:-4] + '_s.png.mcmeta'))
    n += 1
print(n, 'emission maps')
