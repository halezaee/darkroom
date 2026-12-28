# Dark Room icon v2: the ORIGINAL icon file with only the flower redrawn (no "DR"). Keeps the old
# icon's exact outline/alpha and background so launchers treat it like before (no white plate).
from PIL import Image, ImageDraw, ImageFilter, ImageChops
import numpy as np, os
def flower(S, alpha=238):
    k=S/192; c=S/2; out=Image.new('RGBA',(S,S),(0,0,0,0))
    cols=[(237,183,81),(236,141,59),(220,92,43),(200,62,56),(165,50,86),(240,115,68)]
    L=82*k; W=50*k; r0=-4*k
    for i,col in enumerate(cols):
        p=Image.new('RGBA',(S,S),(0,0,0,0)); ImageDraw.Draw(p).rounded_rectangle([c-W/2,c-L,c+W/2,c-r0],radius=W/2,fill=col+(alpha,))
        p=p.rotate(-(60*i),resample=Image.BICUBIC,center=(c,c))
        sh=Image.new('RGBA',(S,S),(0,0,0,0)); sh.putalpha(p.getchannel('A').point(lambda a:int(a*0.25)))
        sh=ImageChops.offset(sh.filter(ImageFilter.GaussianBlur(6*k)),0,int(2*k))
        out=Image.alpha_composite(out,sh); out=Image.alpha_composite(out,p)
    return out
big=flower(1536)
for d in ['mdpi','hdpi','xhdpi','xxhdpi','xxxhdpi']:
    f=f'icon/res-orig/mipmap-{d}-v4/ic_launcher.png'; old=Image.open(f).convert('RGBA'); n=old.size[0]
    a=np.array(old).astype(float); rgb=a[...,:3]; al=a[...,3]
    sat=rgb.max(-1)-rgb.min(-1)
    petal=(sat>18)&(al>0)
    pm=Image.fromarray((petal*255).astype('uint8')).filter(ImageFilter.MaxFilter(3 if n<100 else 5))
    pm=np.array(pm)>0
    bg=rgb.copy()
    for y in range(n):                       # fill under the flower with that row's background colour
        row=(~pm[y])&(al[y]>250)
        if row.any():
            xs=np.where(row)[0]; inner=xs[(xs>n*0.12)&(xs<n*0.88)]
            src=inner if len(inner) else xs
            bg[y,pm[y]]=np.median(rgb[y,src],axis=0)
    base=Image.fromarray(np.dstack([bg,np.full((n,n),255)]).astype('uint8'),'RGBA')
    comp=Image.alpha_composite(base,big.resize((n,n),Image.LANCZOS))
    comp.putalpha(old.getchannel('A'))      # exact original outline
    os.makedirs(f'icon/res/mipmap-{d}-v4',exist_ok=True); comp.save(f'icon/res/mipmap-{d}-v4/ic_launcher.png')
Image.open('icon/res/mipmap-xxxhdpi-v4/ic_launcher.png').resize((512,512),Image.LANCZOS).save('icon/preview.png')
