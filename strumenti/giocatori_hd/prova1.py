from colora import *
from PIL import Image;import time
t=time.time();n=0
def foglio(elev,ppm,gr,nomi,W,H,ay,k,out,dirs=(0,45,90,135,180,-90)):
    global n;im=np.zeros((H*len(nomi),W*len(dirs)*1,3));im[:]=(58,150,60)
    for r,(nm,f) in enumerate(nomi):
        for c,d in enumerate(dirs):
            N,fn=POSE[nm];tg=TAGLI[(r+c)%5];S,_,_=monta(fn(((f+c)%N)/N),tg,d,gr);o=disegna(S,tg,d,elev,ppm,W,H,W/2,ay);n+=1;sk=['e0a078','8a5638','efb58e'][c%3];rgb,m=colora(o,pelle=sk,mani=sk,avam=sk,barba=sk,capelli=['2b2124','c99a3c','6b3d22'][r%3]);a=im[r*H:r*H+H,c*W:c*W+W];a[m]=rgb[m]
    Image.fromarray(im.clip(0,255).astype(np.uint8)).resize((im.shape[1]*k,im.shape[0]*k),0).save(out)
foglio(48,40,.20,[('corre',i) for i in(0,3,6,9)]+[('fermo',0)],90,90,68,3,'/tmp/a.png')
foglio(10,80,0,[('corre',0),('corre_su',3),('corre_pugno',5),('aereo',2),('ginocchia',0),('salto',2)],190,190,170,1,'/tmp/b.png')
foglio(10,76,0,[('corre',i) for i in(0,4,8,12)]+[('disteso',0),('fermo',0),('capriola',5)],210,190,165,1,'/tmp/c.png')
print((time.time()-t)/n)
foglio(48,40,.20,[('tiro',i) for i in(3,5,8)]+[('passa',1),('passa',5)],90,90,68,3,'/tmp/d.png')
foglio(10,68,.04,[('tiro',i) for i in(0,2,4,5,7,9,11,13)]+[('passa',i) for i in(1,3,5,7)],190,160,145,1,'/tmp/e.png')
