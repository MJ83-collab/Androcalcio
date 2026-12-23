import sys
from film4 import *;from gira import Motore;import cv2
# foglio ravvicinato: scena, evento, tempi attorno al tocco
def foglio(casi,out,W=420,H=420,dts=(-.36,-.26,-.18,-.10,-.05,0.,.05,.10,.18,.28,.40,.55)):
    global M_;M_=globals().get('M_') or Motore(W,H);m=M_;R=[]
    for nome,chi,te,camo in casi:
        s=SCENE[nome]();im=[]
        for d in dts:
            while s.t<te+d-DT*.5:s.avanza()
            a=s.A[chi];c=a.p;m.foto(fo(s,c+A(*camo),c+A(.15,.85,0),36,(a,),(c[0],0,c[2]),4,fili=5.,apre=1.1),'k.jpg');i=cv2.imread('k.jpg');cv2.putText(i,'%+.2f'%d,(6,24),0,.7,(0,255,255),2);im.append(i)
        n=len(dts)//2;R+=[cv2.hconcat(im[:n]),cv2.hconcat(im[n:])]
    cv2.imwrite(out,cv2.vconcat(R))
if __name__=='__main__':
    s=SCENE['lungo']()
    while s.att:s.avanza()
    tv=s.fatti[-1][0];tc=[f for f in s.fatti if f[1]=='CROSS'][0][0];s=SCENE['filtrante']()
    while s.att:s.avanza()
    td=s.fatti[-1][0]
    foglio([('lungo',2,tv,(.6,.25,3.4)),('filtrante',1,td,(.6,.25,3.4))],'/home/claude/v/k.jpg')
