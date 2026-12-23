import sys,os;from film import *;from cane import *
def ca(p,pos,y):return dict(o=[float(x) for x in ossa_cane(p,pos,y,1.12).ravel()],cap=1,strati=14)
liscio=lambda x:(lambda k:k*k*(3-2*k))(min(1.,max(0.,x)))
def pipi_d(k):   # la zampa destra, verso la bandierina
    p=pipi(k);p['pS'],p['pD']=[.080,.030,-.255],[-p['pS'][0],p['pS'][1],p['pS'][2]];p['roll']*=-1;p['dx']*=-1;p['testa']=[-10,30+7*sin(k),-6];return p
KQ=dict(KR,id='Q',c1='#14161c',c3='#d8e020',num='#14161c',col='#d8e020')
Z=-36.0
def quarto(p,pos,y):return gioc(4,KQ,p,pos,y,0,num='',tag='rasato',pelle='e6b594',cap='6b6b72',barba=.5)
def corre_q(d,v,**k):
    p=dict(corri(d/(1+.37*v),v),corpo=[0,0,0]);p['rbusto']=[16,0,0];p['bocca']=.6;p.update(k);return p
def fotogrammi():
    F=[];V=7.6
    folla=[gioc(1,KB,pronto(.2),(6,0,-25),20,1),gioc(2,KA,corri(.3,2.),(-7,0,-22),70,1)]
    # 1) la pallina scappa, Biagio dietro, il quarto uomo dietro a lui
    for i in range(84):
        t=i/30;x=-10+V*t;tb=t+.4;b=(x+1.55-.10*t,.045+.42*abs(np.sin(tb*5.2)),Z+.05*np.sin(t*3));qx=x-3.1+.15*t
        g=[quarto(corre_q(qx+20,7.,manoS=[.26,1.30,.52] if t>1 else None,manoD=[-.26,1.25,.50] if t>1 else None) if t>1 else corre_q(qx+20,7.),(qx,0,Z-.25),90)]
        F.append(dict(g=g+folla,cane=ca(galoppa(t*2.5),(x,0,Z),90),tennis=b,cam=(x+2.6,.75,Z+5.0),mira=(x-.5,.72,Z),fov=38))
    # 2) finta: inchino, il quarto uomo si tuffa a vuoto, Biagio gli passa sotto
    x0=11.3
    for i in range(66):
        t=i/30;qx=x0-6.6+5.2*min(t,.75);du=liscio((t-.62)/.35);sc=(max(0,t-.75))
        cp=misto(galoppa(.5),gioca(t*1.4),liscio(t/.2)) if t<1.0 else misto(gioca(1.4),galoppa((t-1.0)*2.5+.6),liscio((t-1.0)/.18));cx=x0 if t<1. else x0-V*(t-1.);cz=Z if t<.8 else Z+1.05*liscio((t-.8)/.4);cy=180-90-180*0
        yaw=90+(-0) if t<.10 else 90+180*liscio((t-.05)/.25)
        d=dict(disteso(t*.5));d.pop('_z',None);d['_y']=.17+.75*np.sin(np.pi*min(1,max(0,(t-.62)/.55)))*(1-.5*du);p=tra(corre_q(qx+20,7.),d,du)
        if '_y' not in p:p['_y']=0
        p['_y']=d['_y']*du;qq=qx+(1.5*(1-np.exp(-sc*2.6)))
        F.append(dict(g=[quarto(p,(qq,0,Z-.15),90)]+folla,cane=ca(cp,(cx,0,cz),yaw),cam=(x0-1.6,.85,Z+5.4),mira=(x0-2.2,.60,Z),fov=40))
    # 3) la bandierina
    X=52.4;zc=-33.9
    for i in range(96):
        t=i/30
        if t<.8:cp=trotta(t*2);cx=X+.34-2.4*(.8-t)
        else:cp=misto(trotta(1.6),pipi_d((t-.8)*.4),liscio((t-.8)/.35));cx=X+.34
        F.append(dict(g=[quarto(corre_q(10+t*6,6.),(X-14+t*3.6,0,zc-1.6),80)],cane=ca(cp,(cx,0,zc-.46),90),pipi=(t if t>1.35 else 0),cam=(X-1.5+.2*t,.62,zc+2.9),mira=(X-.05,.50,zc),fov=34))
    # 4) si siede e ti guarda
    for i in range(66):
        t=i/30;c=misto(trotta(.4+t*2),seduto(t*.35),liscio((t-.1)/.4));c['testa']=np.array(c['testa'])*(1-liscio((t-.5)/.3))+np.array([18,12*np.sin(t*2),13])*liscio((t-.5)/.3)
        F.append(dict(g=[quarto(deluso1(t*.4),(1.5,0,Z-2.4),-20),],cane=ca(c,(0,0,Z),-14),cam=(.30-.1*t,.66,Z+2.3-.32*t),mira=(.02,.50,Z),fov=31))
    o=[]
    for i,f in enumerate(F):
        c=f['cam'];mi=f['mira'];q=quadro(c,mi,f['fov'],f['g'],(0,.11,-20),(mi[0],0,mi[2]),8,fili=7.,apre=1.2,fuoco=float(np.linalg.norm(np.array(c)-np.array(mi))),dof=.7,T=i/30,festa=.5,cane=f['cane'])
        q['asta']=1;q['raggio']=8
        if 'tennis' in f:q['tennis']=[float(v) for v in f['tennis']]
        if f.get('pipi'):
            a=f['cane'];q['gocce']=[[float(X-.42-.12+ .02),0,0]];k=[]
            for j in range(16):u=(j/16+f['pipi']*2.2)%1;k.append([float(X-.03),float(.40+.05*u-.24*u*u),float(zc-.36+.24*u)])
            q['gocce']=k
        o.append(q)
    return o
if __name__=='__main__':
    F=fotogrammi();print(len(F));from gira import Motore
    if sys.argv[1]=='prova':
        m=Motore(960,540)
        for i in map(int,sys.argv[2].split(',')):m.foto(F[i],f'q_{i:03d}.jpg')
    else:
        m=Motore(1280,720);k,n=map(int,sys.argv[1:3]);os.makedirs('fob',exist_ok=True)
        for i in range(k,len(F),n):m.foto(F[i],f'fob/{i:04d}.jpg')
        print('finito')
