import sys; sys.path.insert(0,'/tmp/claude-0/hf/scripts')
from iso import render
from designs2 import *
from PIL import Image, ImageDraw, ImageFont
fb=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',44)
fs=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',28)
tw,th=640,520
ov=Image.new('RGB',(tw*5,th*4+90),(10,12,22)); d=ImageDraw.Draw(ov)
d.text((30,24),"How each option grows, Tier 1 → Tier 5 (same scale across each row)",font=fb,fill=(240,236,220))
for r,(code,name,desc,fn) in enumerate(FAMILIES):
    render(fn(5), palette(5), glass=GLASS_KEYS, glow=GLOW_KEYS)
    W5=render.lastW
    for t in range(1,6):
        im=render(fn(t), palette(t), title=f"{code} · {name}", subtitle=f"Tier {t}: {TIERS[t]['name']} ({TIERS[t]['volt']})", glass=GLASS_KEYS, glow=GLOW_KEYS, fixedW=W5)
        ov.paste(im.resize((tw,th),Image.LANCZOS),((t-1)*tw,90+r*th))
ov.save('/tmp/claude-0/hf/out2/growth_overview.png')
