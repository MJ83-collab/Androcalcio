import sys,json,base64,io
from playwright.sync_api import sync_playwright
from PIL import Image
def scatta(L):
    r=[]
    with sync_playwright() as p:
        b=p.chromium.launch(args=['--use-gl=angle','--use-angle=swiftshader','--enable-unsafe-swiftshader','--ignore-gpu-blocklist']);g=b.new_page();g.on('console',lambda m:print(m.text[:500]));g.on('pageerror',lambda e:print('ERR',str(e)[:900]));g.goto('file:///home/claude/bia/p.html')
        for o in L:
            d,e=g.evaluate('o=>scatta(o)',o).split('|')
            if e!='0':print('gl',e)
            r.append(Image.open(io.BytesIO(base64.b64decode(d.split(',')[1]))).convert('RGB'))
        b.close()
    return r
def base(**k):
    o=dict(W=960,H=540,q=134,ang=.35,cam=[.1,.62,2.3],mira=[0,.42,0],fov=30,torcia=[-.9,1.3,3.2],verso=[0,.4,0],col=[1.12,.98,.76],cielo=[.010,.014,.024],terra=[.006,.005,.004],st=24,lingua=0,R=1.7);o.update(k);return o
