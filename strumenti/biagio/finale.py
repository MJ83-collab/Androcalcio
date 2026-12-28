from scatta import *
import numpy as np,cv2
W,H=2560,1440
r=scatta([base(W=W,H=H,q=134,ang=-.12,st=40,cam=[-.55,.50,2.15],mira=[.28,.42,0],fov=27,torcia=[-1.3,1.0,3.0],verso=[.05,.38,0]),
 base(W=1800,H=1350,q=134,ang=.10,st=40,fov=14,cam=[0,.62,2.2],mira=[.03,.60,0]),
 base(W=1800,H=1350,q=200,ang=1.0,st=40,cam=[.05,.55,2.3],mira=[.02,.36,0],fov=24)])
def film(i,s):
    a=np.asarray(i.resize(s,Image.LANCZOS)).astype(np.float32);h,w=a.shape[:2]
    y,x=np.mgrid[0:h,0:w];d=np.hypot((x-w/2)/w,(y-h/2)/h);a*=(1-.55*np.clip(d-.25,0,1)/.45)[...,None]
    a+=cv2.GaussianBlur(np.random.default_rng(1).normal(0,5,(h,w)).astype(np.float32),(0,0),.7)[...,None]
    return Image.fromarray(np.clip(a,0,255).astype(np.uint8))
film(r[0],(1280,720)).save('biagio1.jpg',quality=90);film(r[1],(900,675)).save('biagio2.jpg',quality=90);film(r[2],(900,675)).save('biagio3.jpg',quality=90)
