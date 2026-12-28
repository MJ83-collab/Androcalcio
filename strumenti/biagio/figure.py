"""Biagio in retroHD, ritratto e leccata allo schermo, dallo STESSO modello 3D di 83Kfake. python3 figure.py [figure|ritratto|leccata]"""
import sys,io,base64,os,types
Q='/home/claude/androcalcio/strumenti/partita_3d/';sys.path[:0]=[Q+'atleta',Q,os.path.dirname(os.path.abspath(__file__))]
import cane2;from cane2 import *;import cv2;from PIL import Image;from playwright.sync_api import sync_playwright
from regia import LUCE
CAP=0 if sys.argv[2:]==['senza'] else 1
class M:
    def __init__(s):
        s.pw=sync_playwright().start();s.b=s.pw.chromium.launch(args=['--use-gl=angle','--use-angle=swiftshader','--enable-unsafe-swiftshader','--ignore-gpu-blocklist']);s.g=s.b.new_page();s.g.on('pageerror',lambda e:print('ERR',str(e)[:500]));s.g.goto('file:///home/claude/bia/p.html')
    def scatto(s,O,cam,mira,fov,S,st=8,lingua=1,vic=.05,lon=30,dir=(-.45,.72,.60)):
        d=np.array(dir)/np.linalg.norm(dir);c=np.array([O[1,0,3],.35,O[1,2,3]]);o=dict(W=S,H=S,O=[float(x) for x in O.ravel()],ang=0,cam=list(map(float,cam)),mira=list(map(float,mira)),fov=float(fov),torcia=[float(x) for x in c+d*8],verso=[float(x) for x in c],col=[1.75,1.6,1.4],cielo=[.24,.27,.33],terra=[.12,.115,.09],st=st,lingua=lingua,cap=CAP,solo=1,R=6.,vic=vic,lon=lon)
        d,e=s.g.evaluate('o=>scatta(o)',o).split('|');assert e=='0',e;return np.array(Image.open(io.BytesIO(base64.b64decode(d.split(',')[1]))).convert('RGBA'))
def foto(m,p,yaw,ev,ppm,S,ax,ay,cap=1,strati=8):
    e=np.radians(ev);D=60.;H=S/ppm;fov=np.degrees(2*np.arctan(H/2/D));cy=(ay-S/2)/ppm;U=A(0,np.cos(e),-np.sin(e));cx=-(ax-S/2)/ppm;B=A(0,np.sin(e),np.cos(e));c=U*cy+A(cx,0,0)
    return m.scatto(ossa_cane(p,(0,0,0),yaw),c+B*D,c,fov,S,strati,vic=50,lon=70)
if __name__=='__main__':
    cosa=sys.argv[1];m=M();B_=''if CAP else'_b';R='/home/claude/androcalcio/app/src/main/res/drawable-nodpi/'
    if cosa=='prova':
        v=np.full((400,1600,3),(90,150,80),np.uint8)
        for i,(n,k,y,ev) in enumerate((('fermo',.1,30,10),('trotta',.1,90,28),('seduto',.2,20,10),('gioca',.2,60,48))):
            f=foto(m,MOSSE[n][1](k),y,ev,250,400,200,300);a=f[...,3:]/255.;v[:,i*400:(i+1)*400]=(f[...,:3]+v[:,i*400:(i+1)*400]*(1-a)).clip(0,255)
        Image.fromarray(v).save('/home/claude/v/f.jpg')
    if cosa=='ritratto':
        sd=dict(seduto(.10));sd['testa']=[4,14,8];im=foto(m,sd,-18,6,2250*.66,1100,560,1330,strati=22)
        im=cv2.resize(im,(360,360),interpolation=cv2.INTER_AREA).astype(np.float32);a=im[...,3:]/255;im[...,:3]=(im[...,:3]/np.maximum(a,.01)).clip(0,255);im=Image.fromarray(im.astype(np.uint8));im.save(R+'biagio_ritratto'+B_+'.webp',quality=90,method=6);b=Image.new('RGB',im.size,(120,140,160));b.paste(im,(0,0),im);b.save('/home/claude/v/r.jpg')
    if cosa in('figure','leccata'):
        nome='biagio_figure' if cosa=='figure' else 'leccata';src=open(Q+nome+'.py').read();src=src.replace('from cane import *;from regia import quadro;from gira import Motore;','from cane2 import *;')
        src=src.replace('biagio.bin','biagio'+B_+'.bin').replace('leccata_hd.webp','leccata_hd'+B_+'.webp').replace('leccata_px.webp','leccata_px'+B_+'.webp');src=src.replace('(A(0,-.055,.115)*1.16)','(A(0,-.082,.112)*1.27)');g=dict(__name__='x',foto_=foto)
        # le funzioni restano quelle, cambia solo chi disegna il cane
        exec(src.split("if __name__=='__main__':")[0],g);main=src.split("if __name__=='__main__':\n")[1]
        class Finto:
            def __init__(s,*a):s.b=s.pw=s.p=s
            def close(s):pass
            def stop(s):pass
            def evaluate(s,*a):g['VIA']=1
        g['Motore']=Finto
        if cosa=='figure':g['foto']=lambda _,p,yaw,ev,ppm,S,ax,ay,cap=1,strati=8:foto(m,p,yaw,ev,ppm,S,ax,ay)
        else:
            def sc(_,p,pos,yaw,roll=0.):
                O=ossa_cane(p,pos,yaw);S=g['S'];C=g['CAM'];im=m.scatto(O,C,C+A(0,-.02,-1.),g['FOV'],S*2,16,0 if g.get('VIA') else 1,dir=(-.35,.62,.70));im=im.astype(np.float32);a=im[...,3:]/255;im[...,:3]=(im[...,:3]/np.maximum(a,.01)).clip(0,255);im=im.astype(np.uint8);return cv2.resize(im,(S,S),interpolation=cv2.INTER_AREA),O
            g['scatto']=sc
        import textwrap;exec(textwrap.dedent(main),g)
