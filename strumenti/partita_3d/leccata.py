"""Finale delle scenette dell'intro: Biagio corre verso lo schermo del telefono, ci appoggia il muso e da' una leccata al vetro.
Scrive due fogli di figure trasparenti (stesse pose): drawable-nodpi/leccata_hd.webp (83Kfake) e leccata_px.webp (retroHD, a punti)."""
import io,base64,sys
from cane import *;from regia import quadro;from gira import Motore;import cv2;from PIL import Image
S=480;N=30;COL=6;D='/home/claude/androcalcio/app/src/main/res/drawable-nodpi/'
CAM=A(0,.60,0);FOV=46.
def scatto(m,p,pos,yaw,roll=0.):
    M=ossa_cane(p,pos,yaw);L=pos[2]
    fr=quadro(CAM,CAM+A(0,-.02,-1.),FOV,[],(0,.11,-200),(0,0,0),3,cane=dict(o=[float(x) for x in M.ravel()],cap=1,strati=16),solo=1);fr['luce']=dict(fr['luce'],nebbia=0.,esp=1.05,dir=[float(x) for x in nz(A(-.35,.62,.70))])
    d=m.p.evaluate('f=>S.fotogramma(f)',fr);im=np.array(Image.open(io.BytesIO(base64.b64decode(d.split(',')[1]))).convert('RGBA'));return cv2.resize(im,(S,S),interpolation=cv2.INTER_AREA),M
def schermo(q):
    d=q-CAM;f=S/2/np.tan(np.radians(FOV/2));return S/2+d[0]/-d[2]*f,S/2-(d[1]+.02*-d[2])/-d[2]*f
def sopra(b,c,al):
    """c (colore) con trasparenza al sopra b (RGBA non premoltiplicato)"""
    b=b.astype(np.float32);ab=b[...,3:]/255;al=al[...,None];o=al+ab*(1-al);rgb=(c*al+b[...,:3]*ab*(1-al))/np.maximum(o,1e-4);return np.concatenate([rgb,o*255],2).clip(0,255).astype(np.uint8)
yy,xx=np.mgrid[0:S,0:S].astype(np.float32);rng=np.random.default_rng(4);gr=cv2.GaussianBlur(rng.normal(0,1,(S,S)).astype(np.float32),(0,0),1.6);gr/=gr.std();fib=cv2.GaussianBlur(rng.normal(0,1,(S,S)).astype(np.float32),(0,0),sigmaX=1.0,sigmaY=9.);fib/=fib.std()      # fibre per il lungo, come nella foto di Biagio
def ponte(x,a,b):return np.clip((x-a)/(b-a),0,1)
def lingua(im,cx,y0,y1,w):
    """lingua schiacciata sul vetro: dalla bocca (y0) alla punta (y1, piu' in alto), larga w"""
    giu=y1>y0;yv=yy if not giu else 2*y0-yy;y1=y1 if not giu else 2*y0-y1
    tondo=y0-y1<S*.20
    if tondo:y0=y1+S*.20
    L=max(1.,y0-y1);v=(y0-yv)/L;c=cx+10*np.sin(v*2.2);lar=w*(.60+.40*(lambda q:q*q*(3-2*q))(ponte(v,.10,.66)))*np.sqrt(np.clip(1-(ponte(v,.80,1.0))**2.6,0,1))*(np.sqrt(np.clip(1-(1-ponte(v,0,.45))**2.4,0,1)) if tondo else 1.);u=(xx-c)/np.maximum(lar,1)
    al=np.clip((1-np.abs(u))*np.maximum(lar,1)/2.2,0,1)*np.clip((v+.02)*L/2,0,1)*(v<=1)
    solco=np.exp(-((u-.02)/.045)**2)*ponte(1-v,.05,.30);fianco=np.exp(-((np.abs(u)-.22)/.16)**2);bordo=np.abs(u)**5;om=.74+.26*ponte(v,0,.30);pu=ponte(v,.25,1.)
    col=np.stack([214+16*pu-46*solco+8*fianco-26*bordo+4*fib,146-22*pu-52*solco+10*fianco-36*bordo+6*fib,160-16*pu-44*solco+10*fianco-32*bordo+6*fib],-1)*om[...,None]
    luce=np.exp(-((u+.42)/.13)**2-((v-.62)/.22)**2)*.75+np.exp(-((u-.40)/.10)**2-((v-.70)/.13)**2)*.5;col=col+(255-col)*(luce*.55)[...,None]
    im=sopra(im,np.zeros(3)+A(70,14,26),cv2.GaussianBlur(al,(0,0),5)*.45);return sopra(im,col,al)
def striscia(im,cx,y0,y1,w,cola):
    """bava sul vetro: scia lucida con righe, bordi chiari e gocce che colano"""
    if y0-y1<4:return im
    v=(y0-yy)/(y0-y1);lar=w*.98;u=(xx-cx-10*np.sin(v*2.2))/lar;d=np.clip((1-np.abs(u))*lar/3,0,1)*np.clip((1.0-v)*(y0-y1)/14,0,1)*np.clip((v)*(y0-y1)/14,0,1)
    righe=.5+.5*np.sin(u*17+3*np.sin(v*5));sf=.55+.45*np.sin(v*9+u*3+1)**2;al=d*sf*(.10+.13*righe+.26*np.exp(-((np.abs(u)-.93)/.06)**2))
    for gx,l,r in((-.62,.55,7),(.10,1.0,9),(.55,.35,6),(-.2,.7,5)):
        X=cx+gx*lar;Y=y0+l*cola;t=np.exp(-((xx-X)/(r*.55))**2)*(yy>y0-20)*(yy<Y);g=np.clip((r-np.hypot(xx-X,(yy-Y)*.85))/1.6,0,1);al=np.maximum(al,np.maximum(t*.22,g*.55)*(cola>4))
    c=np.zeros((S,S,3),np.float32)+A(226,240,255);return sopra(im,c,al)
def tutte():
    m=Motore(S*2,S*2);F=[];via=0
    for i in range(N):
        t=i/12.                    # dodici figure al secondo, due secondi e mezzo
        if t<.80:
            k=t/.80;z=-6.2+5.30*k**.85;p=galoppa((t*2.6)%1);y=.0;pos=(.35*(1-k)**2,y,z);yaw=-6*(1-k)
        elif t<1.05:
            k=liscio((t-.80)/.25);p=dict(fermo_c(.1));p['testa']=[-6-6*k,-14*k,16*k];pos=(.0,-.02+.03*k,-.90+.13*k);yaw=0
        elif t<1.95:
            k=(t-1.05)/.90;su=liscio(k);p=dict(fermo_c(.1+t));p['testa']=[16-38*su,-14+6*su,16-10*su];p['ore']=[-20*su,-20*su];pos=(.0,-.02+.06*su,-.77);yaw=0
        else:
            k=liscio((t-1.95)/.40);p=dict(fermo_c(.2+t*1.5));p['testa']=[-8,10*np.sin(t*9),-14*k];pos=(.0,.04-.66*k*k,-.77-.25*k);yaw=0
        if t>=1.05 and not via:m.p.evaluate("()=>{for(const k in S.m.mesh)if(k=='clingua')S.m.mesh[k].n=0}");via=1      # la lingua del modello lascia il posto a quella sul vetro
        im,M=scatto(m,p,pos,yaw)
        b=M[3,:,:3]@(G['tes']+(A(0,-.055,.115)*1.16))+M[3,:,3];bx,by=schermo(b)
        if t>=1.05:
            k=ponte(t,1.05,1.80);y1=S*(.86-.76*liscio(k));w=S*.185
            if t<1.95:
                if i:im=striscia(im,CX_:=S*.50,S*.86,max(y1+8,0),w,0)
                ritira=ponte(t,1.80,1.95);punta=y1+(by-y1)*ritira
                if ritira<.95:im=lingua(im,(bx+S*.5)/2,by+10,punta,w*(1-.35*ritira))
            else:im=striscia(im,S*.50,S*.86,y1+8,w,(t-1.95)*S*.16)
        F.append(im)
    m.b.close();m.pw.stop();return F
def foglio(F,s):
    o=np.zeros((s*((len(F)+COL-1)//COL),s*COL,4),np.uint8)
    for i,f in enumerate(F):o[i//COL*s:(i//COL+1)*s,i%COL*s:(i%COL+1)*s]=f
    return Image.fromarray(o)
def a_punti(F,k=4):
    s=S//k;R=[]
    for f in F:
        a=f[...,3:].astype(np.float32)/255;q=cv2.resize(np.concatenate([f[...,:3]*a,a*255],2),(s,s),interpolation=cv2.INTER_AREA);al=q[...,3]/255;rgb=q[...,:3]/np.maximum(al,.01)[...,None]
        pieno=al>.75;velo=(al>.12)&~pieno;b=(cv2.dilate(pieno.astype(np.uint8),np.array([[0,1,0],[1,1,1],[0,1,0]],np.uint8))>0)&~pieno
        o=np.zeros((s,s,4),np.uint8);o[...,:3]=np.round(rgb.clip(0,255)/17)*17;o[...,3]=np.where(pieno,255,np.where(velo,110,0));o[b]=(24,12,8,255);R.append(o)
    return R
if __name__=='__main__':
    F=tutte();foglio(F,S).save(D+'leccata_hd.webp',quality=80,method=6);P=a_punti(F);foglio(P,S//4).save(D+'leccata_px.webp',lossless=True,method=6)
    v=np.full((S*2,S*5,3),(70,120,60),np.uint8)
    for j,i in enumerate((2,7,10,13,16)):
        for r,g in((0,F[i]),(1,cv2.resize(P[i],(S,S),interpolation=cv2.INTER_NEAREST))):a=g[...,3:]/255.;v[r*S:(r+1)*S,j*S:(j+1)*S]=(g[...,:3]*a+v[r*S:(r+1)*S,j*S:(j+1)*S]*(1-a)).astype(np.uint8)
    for r,g in((0,F[20]),(1,F[27])):a=g[...,3:]/255.;v=np.concatenate([v,np.full((0,S*5,3),0,np.uint8)]) if 0 else v
    Image.fromarray(v).save('/home/claude/v/lec.jpg');w=np.full((S,S*4,3),(70,120,60),np.uint8)
    for j,i in enumerate((18,21,24,29)):a=F[i][...,3:]/255.;w[:,j*S:(j+1)*S]=(F[i][...,:3]*a+w[:,j*S:(j+1)*S]*(1-a)).astype(np.uint8)
    Image.fromarray(w).save('/home/claude/v/lec2.jpg')
