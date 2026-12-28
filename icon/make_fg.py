# Adaptive-icon foreground: the six-petal flower on transparent, centred in the 108dp safe zone.
import sys; sys.path.insert(0,'icon')
from PIL import Image
import importlib.util
spec=importlib.util.spec_from_file_location('m','icon/make_icon2.py')
src=open('icon/make_icon2.py').read().split('big=flower')[0]; ns={}; exec(src,ns)
for d,n in [('mdpi',108),('hdpi',162),('xhdpi',216),('xxhdpi',324),('xxxhdpi',432)]:
    fs=int(round(n*0.62/0.854)); f=ns['flower'](fs*4).resize((fs,fs),Image.LANCZOS)
    out=Image.new('RGBA',(n,n),(0,0,0,0)); out.paste(f,((n-fs)//2,(n-fs)//2),f)
    out.save(f'android/res/mipmap-{d}/ic_launcher_fg.png')
