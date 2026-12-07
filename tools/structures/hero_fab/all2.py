import sys; sys.path.insert(0,'/tmp/claude-0/hf/scripts')
from iso import render
from designs2 import *
from PIL import Image, ImageDraw, ImageFont
O='/tmp/claude-0/hf/out2/'; import os; os.makedirs(O,exist_ok=True)
fb=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',44)
fs=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',24)
R={}
for t in range(1,6):
    for code,name,desc,fn in FAMILIES:
        b=fn(t)
        im=render(b, palette(t), title=f"{code} · {name} — Tier {t}: {TIERS[t]['name']} ({TIERS[t]['volt']})", subtitle=desc, glass=GLASS_KEYS, glow=GLOW_KEYS)
        im.save(O+f'T{t}_{code}.png'); R[(t,code)]=im
    w,h=1600,1300
    sheet=Image.new('RGB',(w*2,h*2+110),(10,12,22)); d=ImageDraw.Draw(sheet)
    d.text((36,30),f"Hero Fabricator · Tier {t}: {TIERS[t]['name']} ({TIERS[t]['volt']})",font=fb,fill=(240,236,220))
    for i,(code,*_) in enumerate(FAMILIES):
        sheet.paste(R[(t,code)],((i%2)*w,110+(i//2)*h))
    sheet.resize((2000,int((h*2+110)*2000/(w*2))),Image.LANCZOS).save(O+f'tier{t}_options.png')
# progression overview: one row per family, tiers left to right
tw,th=640,520
ov=Image.new('RGB',(tw*5,th*4+90),(10,12,22)); d=ImageDraw.Draw(ov)
d.text((30,24),"How each option grows, Tier 1 → Tier 5",font=fb,fill=(240,236,220))
for r,(code,*_) in enumerate(FAMILIES):
    for t in range(1,6):
        ov.paste(R[(t,code)].resize((tw,th),Image.LANCZOS),((t-1)*tw,90+r*th))
ov.save(O+'growth_overview.png')
print('ok')
