"""Intro completa: python3 filmato.py gol|fuori inizio passo  (fotogrammi in fot_<nome>/)"""
import sys,os
from scene import *
FPS=24;W,H=640,360
liscio=lambda x:(lambda k:k*k*(3-2*k))(min(1,max(0,x)))
lin=lambda x:min(1,max(0,x))
def tra(p,q,k):
    o={}
    for n in set(p)|set(q):
        a,b=p.get(n),q.get(n)
        if a is None or b is None or isinstance(a if a is not None else b,str):o[n]=(a if k<.5 else b) if (a is not None and b is not None) else (a if a is not None else b)
        elif isinstance(a,(list,tuple,np.ndarray)):o[n]=[x+(y-x)*k for x,y in zip(a,b)]
        else:o[n]=a+(b-a)*k
    return o
def chiavi(L,t):
    if t<=L[0][0]:return L[0][1]
    for (a,p),(b,q) in zip(L,L[1:]):
        if t<b:return tra(p,q,liscio((t-a)/(b-a)))
    return L[-1][1]
# --- passo umano (stesse curve del gioco, engine/Andatura.kt)
AC=[26,20,12,4,-4,-11,-13,-6,8,20,27,28];GC=[5,15,17,10,6,8,22,45,60,48,22,5];CC=[0,-6,2,7,10,9,-10,-18,-6,0,2,1]
AR=[38,28,12,-6,-22,-26,-14,8,32,52,58,50];GR=[18,38,42,28,18,42,88,118,122,96,55,22];CR=[2,14,20,4,-24,-30,-22,-12,-4,2,5,4]
def cur(v,c):
    x=(c%1)*12;i=int(x)%12;f=x-int(x);a,b,d,e=v[i-1],v[i],v[(i+1)%12],v[(i+2)%12];return b+.5*f*(d-a+f*(2*a-5*b+4*d-e+f*(3*(b-d)+e-a)))
def passo(d,v,**su):
    """d = metri percorsi, v = velocità m/s"""
    cyc=min(4.6,max(1.,1+.37*v));c=d/cyc;r=liscio((v-1.8)/1.8);P={}
    for n,s_,cc in(('S',1,c),('D',-1,c+.5)):
        h=np.radians(cur(AC,cc)+(cur(AR,cc)-cur(AC,cc))*r);k=np.radians(cur(GC,cc)+(cur(GR,cc)-cur(GC,cc))*r);q=np.radians(cur(CC,cc)+(cur(CR,cc)-cur(CC,cc))*r);b=h-k
        P[n]=(s_*.105,-.445*np.cos(h)-.43*np.cos(b),.445*np.sin(h)+.43*np.sin(b),b+q)
    y0=.075-min(P['S'][1],P['D'][1])+(r*.05*max(0,np.sin((c*2%1-.62)/.38*np.pi)) if (c*2%1)>.62 else 0);o=np.cos(2*np.pi*(c-.86));am=.24+.16*r
    f=lambda n:[P[n][0],P[n][1]+y0,P[n][2]]
    q=dict(bacino=[0,y0+.03,0],rbacino=[2+4*r,8*o,2*o],rbusto=[3+13*r,-15*o,0],rtesta=[-2-9*r,7*o,0],piedeS=f('S'),piedeD=f('D'),puntaS=[.12,np.sin(P['S'][3]),np.cos(P['S'][3])],puntaD=[-.12,np.sin(P['D'][3]),np.cos(P['D'][3])],
      manoS=[.27-.05*r,.98+.22*r+(.10*r)*(-o),.08+.10*r-am*o],manoD=[-.27+.05*r,.98+.22*r+(.10*r)*o,.08+.10*r+am*o],gomitoS=[.5,-.2,-1],gomitoD=[-.5,-.2,-1],mS='pugno',mD='pugno',palmoS=[-1,0,0],palmoD=[1,0,0],bocca=.05+.35*r)
    q.update(su);return q
def testo_px(im,s,cx,cy,dim,col,bordo=(14,10,34),om=2,alfa=1.):
    F=ImageFont.truetype(FONT,dim);w=int(F.getlength(s))+16;i=Image.new('L',(w,dim*2),0);ImageDraw.Draw(i).text((w/2,dim),s,255,F,anchor='mm');M=np.array(i)>120;B=M.copy()
    for a in range(-om,om+1):
        for b in range(-om,om+2):B|=np.roll(M,(b,a),(0,1))
    metti(im,B,A(*bordo),cx,cy,alfa);metti(im,M,A(*col),cx,cy,alfa)
def metti(im,M,col,cx,cy,alfa=1.):
    h,w=M.shape;x,y=int(cx-w/2),int(cy-h/2);x0,y0=max(0,x),max(0,y);x1,y1=min(W,x+w),min(H,y+h)
    if x0>=x1 or y0>=y1:return
    m=M[y0-y:y1-y,x0-x:x1-x];sub=im[y0:y1,x0:x1];c=col if col.ndim==1 else col[y0-y:y1-y,x0-x:x1-x][m];sub[m]=sub[m]*(1-alfa)+c*alfa
def coriandoli(im,t,n,cols,seme=1,vel=70):
    rg=np.random.RandomState(seme);X=rg.uniform(0,W,n);Y=rg.uniform(0,H+40,n);V=rg.uniform(.6,1.4,n)*vel;F=rg.uniform(0,6.28,n)
    for i in range(n):
        x=int(X[i]+14*np.sin(t*2+F[i]))%W;y=int((Y[i]+V[i]*t)%(H+40))-20;h=1+int(3*abs(np.sin(t*6+F[i])))
        if 0<=y<H-4 and x<W-4:im[y:y+h,x:x+3]=hx(cols[i%len(cols)])
def zolle(im,I,c,t,n=26,seme=3,forza=1.):
    rg=np.random.RandomState(seme)
    for i in range(n):
        v=A(rg.normal(0,.9),rg.uniform(1.2,3.2),rg.normal(0,.7))*forza;p=np.asarray(c,float)+v*t-A(0,4.9*t*t,0)
        if p[1]<0 or t<0:continue
        x,y,z=schermo(I,p);x,y=int(x),int(y);k=1+i%3
        if z>.3 and 0<=x<W-4 and 0<=y<H-4:im[y:y+k,x:x+k]=hx(['56b34a','2b8636','6b4a2a','8ad060'][i%4])
def lampo(im,I,b,k):
    x0,y0,z=schermo(I,b);yy,xx=np.mgrid[0:H,0:W];dx,dy=xx-x0,yy-y0;r=np.hypot(dx,dy);a=np.arctan2(dy,dx);bb=BA[yy%4,xx%4];q=(24+30*np.abs(np.cos(a*4+.4))**5)*k;n=~I['hit']
    im[(r<q)&n]=A(255,214,70);im[(r<q-7)&n]=A(255,250,225);m=(r<q+30)&(r>=q)&(bb>(r-q)/30)&n;im[m]=im[m]*.4+A(255,150,60)*.6
def scia(im,I,punti,r0=6):
    for k,p in enumerate(punti[:-1]):
        a=schermo(I,p);b=schermo(I,punti[k+1])
        if min(a[2],b[2])<.3:continue
        i=Image.new('L',(W,H));ImageDraw.Draw(i).line([a[0],a[1],b[0],b[1]],fill=255,width=max(1,int(r0*(k+1)/len(punti))));m=(np.array(i)>0)&ombra_z(I,b[2]);yy,xx=np.nonzero(m);g=BA[yy%4,xx%4]<.25+.6*(k+1)/len(punti);im[yy[g],xx[g]]=im[yy[g],xx[g]]*.35+A(255,246,200)*.65
def tribuna_festa(im,I,t,z=-24.6,xx0=(-19,-11,-3,5,13),festa=1):
    cc=('e03040','f4ece0','ff7a38','e03040','f4ece0')
    for k,x in enumerate(xx0):
        bandiera(im,I,(x+3.4,2.6,z-.6),'cf2434' if k%2==0 else 'f4f0e8','f4f0e8' if k%2==0 else 'cf2434',k,t*5+k*1.4,6.2,4.,7.8,1 if k%2 else -1)
        if festa:fumo_t(im,I,(x,2.6,z),cc[k],t,k,20,11.5,.95,.25,1.6);torcia(im,I,(x,2.6,z),cc[k])
COL=['f2c21a','cf2434','ffffff','ff8a3c']
CA=[casa('lungo','capB',seme=7),casa('cresta','capN','2',seme=3),casa('corto','capM',barba=1,seme=5),casa('corto','capN',seme=6),casa('lungo','capM',seme=9)]
OS=[osp('corto','capN',barba=1,seme=5),osp('lungo','capN',seme=8),osp('cresta','capN','2',seme=4),osp('corto','capB',seme=2),osp('lungo','capB',seme=12)]
EROE=casa('lungo','capN',seme=11)
# ------------------------------------------------------------- INGRESSO
def ingresso(t,D):
    v=1.35;d=v*t;S=Scena()
    a=passo(d,v,manoD=[-.16,1.18,.3],mD='aperta',palmoD=[.2,1,0],dirD=[.6,0,.8]);z=-4.2+d;persona(S,(0,0,z),0,a,ARB);pallone(S,A(-.05,a['bacino'][1]+.42,z+.38),.115,(10,50+t*8,0))
    for i in range(5):
        for l,s_ in((CA,-1),(OS,1)):
            q=passo(d+.37*i+.5*(s_>0),v,rtesta=[0,s_*-7*np.sin(t*.8+i),0]);persona(S,(s_*(1.0+.62*i),0,z-.55-.95*i),0,q,l[i])
    k=liscio(t/D);cam=A(-2.4+2.7*k,.35+.35*k,z+3.6+1.3*(1-k));im,I=rendi(S,cam,(.05*k,1.45-.1*k,z-.4),42,stadio(-24,mosaico=mosaico_scritta('ANDROCALCIO',15,128),T0=t,festa=.6,lin=[('z',-8.5,-60,60),('z',1.6,-60,60)]),W,H,roll=.05*(1-k))
    megaschermo(im,I,(-12.3,11.6,-23.6),8.4,4.7,spot('officina' if t<D*.5 else 'pizza'));megaschermo(im,I,(12.6,11.6,-23.6),8.4,4.7,spot('gara',ris='0 - 0',min="0'"))
    for j,(x,y,zz,tp,vv) in enumerate(((-20.5,2.4,-25,3,1),(20.5,2.4,-25,2,-1),(-15.5,2.4,-25,1,-1),(15.6,2.4,-25,0,1))):bandiera(im,I,(x,y,zz),'cf2434' if x<5 else '35b6c8','f4f0e8' if x<5 else '1c2c66',tp,t*5+j*1.3,6.4,4.2,8.2,vv)
    for i,(x,c) in enumerate(((-18.5,'e03040'),(-5.6,'f4ece0'),(6.2,'35c8dc'),(18.5,'2a4ae0'))):fumo_t(im,I,(x,2.2,-24.5),c,t+2,i,26,12,.95,.12 if x<0 else -.12,1.4);torcia(im,I,(x,2.2,-24.5),c)
    coriandoli(im,t,110,['f2c21a','cf2434','ffffff','35b6c8'])
    if .5<t<D-.4:testo_px(im,'MARCO JANNINO',W/2,H-46,22,(255,246,214),alfa=1);testo_px(im,'presenta',W/2,H-24,13,(242,194,26))
    return im
# ------------------------------------------------------------- ATTACCO: fuga sulla fascia, scivolata saltata
SCIV=dict(bacino=[0,.2,0],rbacino=[-58,0,10],rbusto=[-6,0,-8],rtesta=[38,0,0],manoS=[.55,.35,-.35],manoD=[-.5,.08,-.55],piedeS=[.12,.10,1.0],piedeD=[-.12,.18,.55],ginocchioD=[-.8,.6,.4],puntaS=[.1,.9,.6],puntaD=[-.2,.5,1],bocca=.8,ciglia=1.)
def fuga(t,D):
    v=7.2;x=9-v*t;S=Scena();sal=np.sin(np.pi*lin((t-1.02)/.52)) if 1.02<t<1.54 else 0
    p=passo(v*t,v,ciglia=.7)
    if sal>0:p=tra(p,dict(p,piedeS=[.12,.62,.42],piedeD=[-.12,.5,-.5],puntaD=[0,-.7,.7],bacino=[0,1.0,0],manoS=[.55,1.45,.25],manoD=[-.6,1.4,.1]),min(1,sal*1.6))
    persona(S,(x,.34*sal,2),-90,p,EROE)
    b=A(x-.75-.25*np.sin(v*t*2.7),.115+(.5*sal),2.12);pallone(S,b,.115,(0,0,v*t*400))
    ts=t-.72;xd=9-v*1.28-.15
    if ts<0:persona(S,(xd-2.9+(ts)*-3.2*0-ts*-0,0,2.0-ts*0),90,passo(6*t,6.,ciglia=1.),OS[0]) if False else persona(S,(xd+3.6*ts*-1-2.2,0,1.4),62,passo(6*t,6.,ciglia=1.),OS[0])
    else:
        q=tra(passo(6*.72,6.),SCIV,liscio(ts/.22));e=1-(1-lin(ts/1.0))**2;persona(S,(xd-2.2+2.6*e,0,1.4+.75*e),62,q,OS[0])
    persona(S,(x+2.6,0,-.4),-90,passo(v*t+1,v),CA[1]);persona(S,(x+1.4+t*.5,0,3.6),-88,passo(6.8*t+.6,6.8,ciglia=1.),OS[2])
    cam=(x-1.7+.5*t,.62,6.6-.55*t);im,I=rendi(S,cam,(x-.35,1.02,1.8),43,stadio(-24,mosaico=mosaico_scritta('FORZA VALCE',15,150),T0=t,festa=.5,lin=[('z',5.2,-60,60),('z',-14,-60,60)]),W,H,roll=-.03)
    megaschermo(im,I,(-9,9.8,-23.6),8,4.5,spot('pizza'));tribuna_festa(im,I,t,xx0=(-23,-15,-4,6,14))
    if ts>.15:zolle(im,I,(xd-.4+1.*lin(ts),.05,2.),ts-.15,34,5,.8)
    scia(im,I,[b+A(.16*k,0,0) for k in(5,4,3,2,1)],5)
    yy=np.arange(0,H,2);rg=np.random.RandomState(int(t*24))
    for k in range(9):
        y=rg.randint(0,H);a=rg.randint(0,W-120);im[y:y+1,a:a+rg.randint(50,120)]=im[y:y+1,a:a+1]*.4+A(255,255,255)*.45
    return im
K0=dict(bacino=[0,.9,-.02],rbacino=[4,12,0],rbusto=[2,22,0],rtesta=[8,-18,0],piedeS=[.12,.08,.12],piedeD=[-.16,.6,-.58],puntaD=[0,-1,.1],manoS=[.62,1.36,.42],manoD=[-.6,1.12,-.36],bocca=.4,ciglia=.9)
K1=dict(bacino=[0,.88,.05],rbacino=[-4,-6,0],rbusto=[6,-4,0],rtesta=[12,0,0],piedeS=[.12,.08,.0],piedeD=[-.08,.13,.42],puntaD=[0,-.45,1],manoS=[.66,1.3,.1],manoD=[-.62,1.22,-.05],bocca=.7,ciglia=1.)
K2=dict(bacino=[0,.95,.12],rbacino=[-14,-16,0],rbusto=[-4,-20,0],rtesta=[4,14,0],piedeS=[.12,.1,-.04],piedeD=[.08,1.0,.86],puntaD=[0,.5,1],manoS=[.7,1.26,-.36],manoD=[-.5,1.4,.46],bocca=.8,ciglia=.6)
def cross(t,D):
    S=Scena();ti=.72
    if t<ti-.32:p=passo(6*t,6.);x=6*(t-(ti-.32))
    else:p=chiavi([(ti-.32,tra(passo(6*(ti-.32),6.),K0,.35)),(ti-.14,K0),(ti,K1),(ti+.24,K2),(ti+.8,tra(K2,passo(.6,2.),.7))],t);x=0
    yaw=-35;d=A(np.sin(np.radians(yaw)),0,np.cos(np.radians(yaw)));pos=d*x*.6;persona(S,pos,yaw,p,EROE if 0 else CA[0])
    b0=d*.55+A(-.05,.115,0)
    if t<ti:b=b0+d*0
    else:u=t-ti;b=b0+A(-7.5,8.6,3.2)*u-A(0,4.4*u*u,0)
    pallone(S,b,.115,(t*300,t*200,0))
    persona(S,(-2.5+.7*lin(t/.8),0,1.2-.5*lin(t/.8)),130,chiavi([(0,passo(4*t,4.)),(ti,dict(SCIV)),(2,SCIV)],t),OS[1])
    persona(S,(1.6,0,-3.4+t*2),-20,passo(4*t,4.),CA[3])
    im,I=rendi(S,(-1.5-.3*t,.34,3.7),(-.12,1.12+.22*lin((t-ti)*1.5),0),41,stadio(-24,mosaico=mosaico_scritta('OLE  OLE  OLE',15,140),T0=t,festa=.7,lin=[('z',-7,-60,60)]),W,H,roll=.09)
    megaschermo(im,I,(7,9.6,-23.6),8,4.5,spot('officina'));tribuna_festa(im,I,t+3,xx0=(-16,-7,1,14,21))
    if 0<=t-ti<.1:lampo(im,I,b0,.55)
    if t>ti:zolle(im,I,b0,t-ti,30,8,.9);scia(im,I,[b-(b-b0)*k*.12 for k in(5,4,3,2,1)] if t-ti<.8 else [b,b],7)
    return im
# ------------------------------------------------------------- ROVESCIATA (coordinate centrate sul bacino)
J=[(0.,dict(y=.93,ang=0,bacino=[0,0,0],rbacino=[4,0,0],rbusto=[-6,0,0],rtesta=[-28,0,0],piedeS=[.15,-.85,.12],piedeD=[-.15,-.85,-.12],manoS=[.5,.1,.15],manoD=[-.5,.12,.1],bocca=.2)),
   (.42,dict(y=.70,ang=4,bacino=[0,0,0],rbacino=[24,0,0],rbusto=[8,0,0],rtesta=[-40,0,0],piedeS=[.15,-.62,.1],piedeD=[-.15,-.62,-.14],manoS=[.45,-.1,-.45],manoD=[-.45,-.1,-.45],bocca=.3,ciglia=.6)),
   (.72,dict(y=1.12,ang=-32,bacino=[0,0,0],rbacino=[-6,0,0],rbusto=[-8,0,0],rtesta=[-6,0,0],piedeS=[.15,-.42,.62],piedeD=[-.12,-.86,-.06],puntaD=[0,-1,.2],manoS=[.6,.62,.2],manoD=[-.6,.6,.1],bocca=.5,ciglia=.8)),
   (1.18,dict(y=1.34,ang=-74,bacino=[0,0,0],rbacino=[-8,0,0],rbusto=[14,4,0],rtesta=[16,0,0],piedeS=[.16,-.36,.66],piedeD=[-.12,-.66,.18],puntaD=[0,-1,.3],manoS=[.74,.36,-.2],manoD=[-.72,.25,-.25],bocca=.6,ciglia=.9)),
   (1.5,dict(y=1.26,ang=-80,bacino=[0,0,0],rbacino=[-8,0,0],rbusto=[24,8,0],rtesta=[26,0,0],piedeS=[.16,-.72,.12],ginocchioS=[.2,.3,1],puntaS=[.1,-1,.4],piedeD=[-.1,-.5,.78],puntaD=[0,-.75,.7],manoS=[.72,.32,-.32],manoD=[-.7,.2,-.36],bocca=.85,ciglia=.9)),
   (1.72,dict(y=1.1,ang=-88,bacino=[0,0,0],rbacino=[-6,0,0],rbusto=[28,4,0],rtesta=[24,0,0],piedeS=[.16,-.8,.05],piedeD=[-.08,-.12,.92],puntaD=[0,-.3,1],manoS=[.7,.2,-.4],manoD=[-.7,.1,-.42],bocca=1.,ciglia=.5)),
   (2.2,dict(y=.42,ang=-96,bacino=[0,0,0],rbacino=[0,0,0],rbusto=[16,0,0],rtesta=[20,0,0],piedeS=[.16,-.7,.3],piedeD=[-.14,-.55,.6],manoS=[.62,.1,-.5],manoD=[-.6,.05,-.5],bocca=1.))]
def eroe_vola(S,t):
    p=dict(chiavi(J,t));y,a=p.pop('y'),p.pop('ang');p['corpo']=[a,0,0];return persona(S,(0,y,0),90,p,EROE)
GX=-13;Z0,Z1=-6.2,1.12;TI=1.5
_b=None
def impatto():
    global _b
    if _b is None:_b=eroe_vola(Scena(),TI)['piedi'][1]+A(-.17,.1,0)
    return _b
def porta_prim(S):
    S.grp()
    for z in(Z0,Z1):S.cone(A(GX,0,z),A(GX,2.44,z),.065,.065,'palo')
    S.cone(A(GX,2.44,Z0),A(GX,2.44,Z1),.065,.065,'palo')
def tuffo(k,verso=1,h=1.4):
    """portiere in volo, k 0..1"""
    q0=dict(y=.8,roll=0,bacino=[0,0,0],rbacino=[20,0,0],rbusto=[14,0,0],rtesta=[-14,0,0],piedeS=[.32,-.72,.05],piedeD=[-.32,-.72,.05],manoS=[.55,.3,.4],manoD=[-.55,.3,.4],bocca=.4)
    q1=dict(y=h,roll=-74*verso,bacino=[0,0,0],rbacino=[0,0,0],rbusto=[0,0,8*verso],rtesta=[-8,0,20*verso],piedeS=[.16,-.84,-.1],piedeD=[-.16,-.6,-.45],puntaS=[0,-1,.2],puntaD=[0,-1,-.2],manoS=[.3,1.0,.12],manoD=[-.18,.98,.12],bocca=.9)
    q=tra(q0,q1,liscio(k*1.4));y,r=q.pop('y'),q.pop('roll');q['corpo']=[0,0,r];return q,y
def linee_area():return [('x',GX,-60,60),('z',-11.5,GX,GX+16.5),('x',GX+16.5,-60,60),('z',-8.2,GX,GX+5.5)]
def area(S,t,extra=True):
    persona(S,(-3.3+.25*t,0,-1.2),70,tra(passo(1.2*t,1.2,rtesta=[-22,0,0],bocca=.6,ciglia=-1.),dict(bacino=[0,.9,0],manoS=[.5,1.2,.3],manoD=[-.55,1.35,.1],rtesta=[-20,0,0],rbusto=[-6,0,0]),lin(t/1.4)),OS[3])
    persona(S,(2.6-.5*t,0,-3.4),-60,passo(1.5+3*t,3.),OS[2])
    q,y=tuffo(0);persona(S,(GX+.9,y,-2.3+.35*np.sin(t*3)),80,q,POR);porta_prim(S)
def fondo_area(im,I,t):
    megaschermo(im,I,(-17.6,9.2,-23.6),7.8,4.4,spot('gara'));megaschermo(im,I,(3.6,6.6,-23.6),7.,3.9,spot('pizza'));tribuna_festa(im,I,t+5,xx0=(-17,-12,-5,-1,9))
def attesa(t,D):
    """l'attaccante guarda la palla arrivare dall'alto"""
    S=Scena();p=dict(chiavi(J,max(0,t-(D-.42))));y,a=p.pop('y'),p.pop('ang');m=passo(-2.2*t,2.);p2=dict(p,corpo=[a,0,0])
    if t<D-.42:
        r=A(*m['bacino']);p2=dict(p2);[p2.__setitem__(n,list(A(*m[n])-r)) for n in('piedeS','piedeD')];p2['puntaS'],p2['puntaD']=m['puntaS'],m['puntaD'];y=r[1]
    x=1.1*(1-lin(t/(D-.42)));persona(S,(x,y,0),90,p2,EROE);area(S,t)
    k=t/D;b=A(3.4,8.4,-9)*(1-k)+A(.35,3.7,-.8)*k+A(0,1.*np.sin(np.pi*k),0);pallone(S,b,.12,(t*260,t*140,0))
    im,I=rendi(S,(2.9-.5*k,.45,3.6-.4*k),(-.2+.5*(1-k),1.95+.1*k,-.3),56,stadio(-24,xs=-22,mosaico=mosaico_scritta('VALCE',15,96),T0=t,festa=.4,lin=linee_area(),porta=porta_fn(GX,Z0,Z1)),W,H,roll=-.05)
    fondo_area(im,I,t);scia(im,I,[b+A(.35,.45,-.95)*.16*q for q in(6,5,4,3,2,1)],6);return im
def rovesciata(t,D,ti=1.55,replay=False):
    """rallentatore fino all'impatto, poi la palla parte verso la porta"""
    u=.42+(TI-.42)*lin(t/ti) if t<ti else TI+(t-ti)*.9
    S=Scena();eroe_vola(S,u);b1=impatto()
    if t<ti:k=t/ti;b=A(.35,3.7,-.8)*(1-k)+b1*k+A(0,.25*np.sin(np.pi*k),0)
    else:k=lin((t-ti)/.5);b=b1*(1-k)+A(GX+.2,2.1,.55)*k+A(0,.5*np.sin(np.pi*k),0)
    pallone(S,b,.125,(20+t*160,40+t*90,10));area(S,1.4+t*.4)
    k=liscio(t/D)
    if replay:cam=(-3.2+.8*k,.5+.5*k,2.9);mira=(-.1,1.5,-.2);ro=.12;fov=46
    else:cam=(2.0-.65*k,.36,3.0-.5*k);mira=(-.3-.32*k,1.5+.08*k,-.45);ro=-.05-.08*k;fov=50
    im,I=rendi(S,cam,mira,fov,stadio(-24,xs=-22 if not replay else 48,mosaico=mosaico_scritta('VALCE',15,96),T0=t*.5,festa=.6,lin=linee_area(),porta=porta_fn(GX,Z0,Z1)),W,H,roll=ro)
    if replay:megaschermo(im,I,(6,8.2,-23.6),8,4.5,spot('gol'));tribuna_festa(im,I,t+9,xx0=(-6,1,8,13,20))
    else:fondo_area(im,I,t*.6)
    if -.02<=t-ti<.2:lampo(im,I,b1,1.05-3*(t-ti))
    if t>ti:scia(im,I,[b1*(1-k2)+b*k2 for k2 in(.1,.3,.5,.7,.85,1)],9)
    if t<ti and not replay:   # bande da cinema nel rallentatore
        h=int(26*liscio(t*4));im[:h]=A(6,5,16);im[H-h:]=A(6,5,16)
    if replay:
        im[::3]*=.86;testo_px(im,'REPLAY',70,30,24,(255,80,64) if int(t*4)%2==0 else (255,255,255))
    return im
def rete(t,D):
    """da dietro la porta: la palla gonfia l'angolo"""
    S=Scena();porta_prim(S);q,y=tuffo(lin(t/.35+.35),-1,1.5);persona(S,(GX+.55,y-1.0*lin((t-.35)*1.6)**2*1.2 if y-1.2*lin((t-.35)*1.6)**2>.3 else .3,-1.7+1.2*lin(t/.3)),90,q,POR)
    e=np.exp(-4*t);g=GX-1.55-.45*min(1,t*9)*(1 if t<.12 else e+.25*np.cos(t*22)*e);b=A(g,2.05-(4.4*max(0,t-.18)**2 if t>.18 else 0),.62);b[1]=max(.12,b[1]);pallone(S,b,.12,(t*200,0,t*90))
    p=dict(chiavi(J,2.2));p.pop('y');p.pop('ang');persona(S,(0,.2,0),90,dict(p,corpo=[-90,0,0],manoS=[.5,.9,.1],manoD=[-.5,.9,.1]),EROE)
    persona(S,(-3+t*.5,0,2.4),-70,passo(5*t,5.,manoS=[.5,1.9,.1],manoD=[-.5,1.9,.1],bocca=.9),CA[1])
    im,I=rendi(S,(GX-3.7+.5*t,1.15,-.9),(GX+1.,1.62,-.35),62,stadio(-24,xs=46,mosaico=mosaico_scritta('VALCE',15,96),T0=t,festa=1.,lin=linee_area(),porta=porta_fn(GX,Z0,Z1,2.44,2.+.35*np.exp(-5*t)*np.cos(t*26))),W,H,roll=.04)
    tribuna_festa(im,I,t+2,xx0=(-9,-2,6,14,22))
    if t<.09:im[:]=im*.35+255*.65
    s=1+.25*np.exp(-6*t)*np.cos(t*20);testo_px(im,'GOOOL!',W/2,86,int(84*s),(255,216,32) if int(t*12)%2==0 else (255,255,255),om=4);coriandoli(im,t,90,COL,3,120);return im
CORSA=lambda t,v:passo(v*t,v,manoS=[.6,1.75,.15],manoD=[-.6,1.75,.15],bocca=1.,ciglia=-.5,rtesta=[-14,0,0])
def mister_gioia(t,D):
    """corre, si lancia in ginocchio, la giacca vola"""
    S=Scena();tr=.42;k=1-(1-lin((t-tr)/.75))**2;z=-3.1+4.2*lin(t/tr)*.5+1.55*k
    q=CORSA(t,5.) if t<tr else tra(CORSA(tr,5.),SCORRI,liscio((t-tr)/.2))
    if t>tr+.4:q=dict(q,manoS=list(A(*q['manoS'])+A(.04*np.sin(t*26),.05*np.sin(t*19),0)),manoD=list(A(*q['manoD'])+A(.04*np.sin(t*23),.05*np.cos(t*19),0)),bocca=.85+.15*np.sin(t*20))
    persona(S,(-.35,0,z),14,q,MISTER_C);g=t-.1;giacca(S,(.0+.35*g,1.9+2.1*g-1.25*g*g,z*.3+.1),rot([20+90*g,-20+140*g,24+80*g]),.85)
    h=abs(np.sin(t*7.5));persona(S,(1.62,.3*h,-.55),-26,dict(bacino=[0,.95-.1*(1-h),0],rbacino=[-6*h,0,0],rbusto=[-10*h,0,4*np.sin(t*8)],rtesta=[-6,-4,-6],manoS=[.42,1.75+.25*h,.1],manoD=[-.45,1.7+.25*h,.12],gomitoS=[1,0,-.2],gomitoD=[-1,0,-.2],piedeS=[.25,.08+.2*h,-.3*h],piedeD=[-.2,.08+.12*h,-.22*h],puntaS=[.2,-h,.3],puntaD=[-.2,-h,.3],bocca=.9,occhi=1.15,ciglia=-.5),MAG)
    persona(S,(-3.4+1.5*lin(t/.9),0,-2.4+1.5*lin(t/.9)),42,CORSA(t+.2,4.5) if t<.9 else dict(CORSA(1.1,1.2)),CA[0]);persona(S,(-4.6+1.7*lin(t/1.2),0,-3.2+1.2*lin(t/1.2)),46,CORSA(t+.5,4.5),CA[1]);panchina(S,-.1,3.4,-3.2)
    im,I=rendi(S,(-.1+.15*t,.62,4.6-.25*t),(.05,1.3,0),37,stadio(-9.5,lin=[('z',-1.6,-60,60)],cart=False,mosaico=mosaico_scritta('FORZA VALCE'),T0=t,festa=1.),W,H,roll=.025+.01*np.sin(t*9))
    megaschermo(im,I,(-5.6,4.6,-9.2),5.2,2.9,spot('gol'));megaschermo(im,I,(6.4,4.7,-9.2),5.2,2.9,spot('pizza'))
    for j,(x,y,zz,tp,vv) in enumerate(((-1.9,2.2,-10.5,3,1),(2.1,3.2,-12,2,1),(-.6,3.6,-13,1,-1))):bandiera(im,I,(x,y,zz),'cf2434','f4f0e8',tp,t*6+j*1.4,3.6,2.3,5.,vv)
    for i,(x,c) in enumerate(((-2.7,'e03040'),(.9,'f4ece0'),(4.6,'ff7a38'))):fumo_t(im,I,(x,2.2,-10),c,t+3,i,24,6.5,.95,.4);torcia(im,I,(x,2.2,-10),c)
    if tr+.1<t<tr+1.2:
        for j in range(3):zolle(im,I,(-.35,.02,z+.1),(t-tr-.1-j*.14)%.5,16,20+j,.75)
    coriandoli(im,t,130,COL,5,90);return im
# ------------------------------------------------------------- RIGORE
def rigorista(t,ti):
    """rincorsa di 5 passi: ritorna posa e distanza dal pallone"""
    if t<ti-1.25:return tra(passo(0,.3),dict(bacino=[0,.95,0],manoS=[.3,.98,.12],manoD=[-.3,.98,.12],rtesta=[6,0,0],piedeS=[.16,.08,.05],piedeD=[-.16,.08,-.05],bocca=.05+.1*np.sin(t*4)),.9),3.7
    if t<ti-.26:
        k=(t-(ti-1.25))/.99;return passo(3.25*k**1.3+.4,4.8,ciglia=.9),3.7-3.25*k**1.3
    return chiavi([(ti-.26,tra(passo(3.65,4.8),K0,.5)),(ti-.13,K0),(ti,K1),(ti+.24,K2),(ti+.9,dict(bacino=[0,.92,0],piedeS=[.16,.08,.05],piedeD=[-.16,.08,.1],manoS=[.3,1.,.1],manoD=[-.3,1.,.1],rtesta=[-12,0,0],bocca=.6))],t),.45
def dischetto(t,D):
    """primo piano basso: il pallone sul dischetto, il tiratore respira, l'arbitro fischia"""
    S=Scena();pallone(S,A(0,.16,0),.16,(15,35,8))
    p,_=rigorista(0,9);p=dict(p,bacino=[0,.95+.008*np.sin(t*5),0],rtesta=[14-16*liscio((t-1.6)/.7),0,0],ciglia=.6);persona(S,(-.25,0,-3.3),4,p,EROE)
    f=liscio((t-D+1.35)/.3);persona(S,(2.5,0,-3.9),-28,tra(dict(bacino=[0,.95,0],manoS=[.3,.98,.1],manoD=[-.3,.98,.1],piedeS=[.15,.08,0],piedeD=[-.15,.08,0]),dict(bacino=[0,.95,0],manoS=[.2,1.95,.1],manoD=[-.09,1.55,.27],piedeS=[.15,.08,0],piedeD=[-.15,.08,0],gomitoD=[-1,-.2,.2],bocca=.1),f),ARB)
    for i,(x,l) in enumerate(((-3.6,CA[1]),(-4.6,OS[0]),(4.3,CA[3]),(5.4,OS[2]))):persona(S,(x,0,-6),(20 if x<0 else -20),dict(bacino=[0,.8,0],rbacino=[24,0,0],rbusto=[18,0,0],rtesta=[-28,0,0],manoS=[.2,.62,.35],manoD=[-.2,.62,.35],piedeS=[.24,.08,.05],piedeD=[-.24,.08,-.1]),l)
    k=liscio(t/D);im,I=rendi(S,(.75-.5*k,.2+.04*k,1.75-.25*k),(.02,.62+.22*k,-1.6),52,stadio(-24,mosaico=mosaico_scritta('FORZA VALCE',15,150),T0=t,festa=.15,lin=[('z',-5.4,-60,60)]),W,H,roll=.04*(1-k))
    megaschermo(im,I,(-9.5,9.6,-23.6),8,4.5,spot('gara'));tribuna_festa(im,I,t,xx0=(-18,-3,3,9,18))
    if t<1.7 and t>.15:testo_px(im,'RIGORE AL 90\'',W/2,H-38,30,(255,216,32),om=3)
    if D-1.15<t<D-.35:testo_px(im,'FIIII!',470,int(92-6*np.sin(t*40)),26,(255,255,255),om=3)
    return im
def portiere_attesa(t,D):
    S=Scena();gz=0.
    S.grp()
    for x in(-3.66,3.66):S.cone(A(x,0,0),A(x,2.44,0),.065,.065,'palo')
    S.cone(A(-3.66,2.44,0),A(3.66,2.44,0),.065,.065,'palo')
    s=np.sin(t*7);h=abs(np.sin(t*7));persona(S,(.45*np.sin(t*2.4),.05*h,.35),-2,dict(bacino=[.05*s,.8+.04*h,0],rbacino=[18,0,3*s],rbusto=[14,0,4*s],rtesta=[-14,0,0],manoS=[.72,1.12+.16*s,.35],manoD=[-.72,1.12-.16*s,.35],piedeS=[.36,.08+.05*h,.05],piedeD=[-.36,.08+.05*h,.05],bocca=.35+.3*h,ciglia=1.2,sguardo=[.1*s,0]),POR)
    def rf(out,cam,d,T,g,tg):
        t_=(-2-cam[2])/(d[...,2]+1e-9);y=cam[1]+d[...,1]*t_;x=cam[0]+d[...,0]*t_;w=np.maximum(.012,t_*.0011);m=(t_>0)&(np.abs(x)<3.66)&(y>0)&(y<2.)&((np.abs(x%.16-.08)<w)|(np.abs(y%.16-.08)<w));out[m]=out[m]*.45+A(235,240,250)*.55
    k=t/D;im,I=rendi(S,(.5-.7*k,.75,5.3-1.7*k),(0,1.2,0),37,stadio(-11,lin=[('z',0,-60,60),('z',5.5,-60,60)],cart=True,T0=t,festa=.3,seme=4,porta=rf),W,H,roll=-.03)
    megaschermo(im,I,(-6.8,6.2,-10.6),5.6,3.1,spot('officina'));megaschermo(im,I,(6.8,6.2,-10.6),5.6,3.1,spot('pizza'))
    for i,(x,c) in enumerate(((-3.4,'35c8dc'),(3.6,'2a4ae0'))):fumo_t(im,I,(x,3,-12),c,t+2,i,22,7,.9,.2*(-1)**i,1.1);torcia(im,I,(x,3,-12),c)
    bandiera(im,I,(-1.2,3.2,-12),'35b6c8','1c2c66',1,t*5,4.2,2.7,5.4);return im
def rincorsa(t,D,ti,esterno=True):
    """alle spalle del tiratore: rincorsa, tiro, palla sopra la traversa"""
    S=Scena();p,dist=rigorista(t,ti);persona(S,(.42*lin(dist/3.7)+.12,0,dist),180,p,EROE);Z=-11
    S.grp()
    for x in(-3.66,3.66):S.cone(A(x,0,Z),A(x,2.44,Z),.065,.065,'palo')
    S.cone(A(-3.66,2.44,Z),A(3.66,2.44,Z),.065,.065,'palo')
    u=max(0,t-ti);b=A(0,.115,0) if u==0 else A(1.5*u,.115+7.6*u-1.6*u*u,-19*u);pallone(S,b,.125,(-u*500,30,10))
    q,y=tuffo(lin((t-ti+.02)/.45),1,1.3);persona(S,(0+2.1*lin((t-ti)/.45),y,Z+.4),0,q,POR)
    def rf(out,cam,d,T,g,tg):
        t_=(Z-2-cam[2])/(d[...,2]+1e-9);yy=cam[1]+d[...,1]*t_;x=cam[0]+d[...,0]*t_;w=np.maximum(.012,t_*.0011);m=(t_>0)&(np.abs(x)<3.66)&(yy>0)&(yy<2.)&((np.abs(x%.16-.08)<w)|(np.abs(yy%.16-.08)<w));out[m]=out[m]*.45+A(235,240,250)*.55
    k=liscio(t/D);im,I=rendi(S,(-1.15+.2*k,.62+.1*k,dist*.45+4.7-.9*k),(.25,1.25+1.5*liscio(u*1.8),-5),50,stadio(-22,mosaico=mosaico_scritta('VALCE',15,96),T0=t,festa=.4,lin=[('z',Z,-60,60),('z',Z+5.5,-9.2,9.2),('z',Z+16.5,-20,20),('x',-9.2,Z,Z+5.5),('x',9.2,Z,Z+5.5)],porta=rf),W,H,roll=.05)
    megaschermo(im,I,(6.4,9.6,-21.6),8,4.5,spot('gara'));megaschermo(im,I,(-9.,9.6,-21.6),8,4.5,spot('pizza'));tribuna_festa(im,I,t+4,z=-22.6,xx0=(-17,-12,-1,3,15))
    if 0<=t-ti<.12:lampo(im,I,(0,.115,0),.9)
    if u>0:zolle(im,I,(0,.05,0),u,34,9);scia(im,I,[b+A(-1.5,-7+2*u,19)*.028*j for j in(6,5,4,3,2,1)],9)
    return im
def schermo_rotto(t,D):
    """la palla vola in curva e centra il megaschermo"""
    S=Scena();k=lin(t/.34);b=A(-2.2,2.2,9)*(1-k)+A(.5,7.1,-9.1)*k if t<.34 else A(.5+.8*(t-.34),7.1+1.2*(t-.34)-4.9*(t-.34)**2,-9.1+2.6*(t-.34));pallone(S,b,.2,(t*400,t*100,0))
    im,I=rendi(S,(-.6,1.6,8.5),(.3,6.2,-9),40,stadio(-9.5,cart=False,T0=t,festa=.2,seme=2),W,H,roll=-.05+(.05*np.sin(t*60)*np.exp(-9*(t-.34)) if t>.34 else 0))
    c=spot('gara' if t<.34 else 'fuori')
    if t>.34:
        d=ImageDraw.Draw(c);rg=np.random.RandomState(4);o=(168,86)
        for j in range(13):
            a=j*.483+rg.uniform(-.1,.1);l=rg.uniform(50,190);m=(o[0]+np.cos(a)*l*.5+rg.normal(0,8),o[1]+np.sin(a)*l*.5+rg.normal(0,8));d.line([o,m,(o[0]+np.cos(a)*l,o[1]+np.sin(a)*l)],fill='#e8f4ff',width=2)
        d.ellipse([o[0]-15,o[1]-15,o[0]+15,o[1]+15],fill='#05060c')
        if int(t*20)%5==0:c=c.point(lambda v:v//3)
    megaschermo(im,I,(.4,6.9,-9.3),9.6,5.4,c)
    if .32<t<.46:lampo(im,I,(.5,7.1,-9.1),1.2)
    if t>.34:
        rg=np.random.RandomState(6);u=t-.34
        for j in range(46):
            p=A(.5,7.1,-9.1)+A(rg.normal(0,3),rg.uniform(-1,3),rg.uniform(1,5))*u-A(0,4.9*u*u,0);x,y,z=schermo(I,p);x,y=int(x),int(y);q=rg.randint(2,6)
            if 0<=x<W-6 and 0<=y<H-6:im[y:y+q,x:x+q]=hx(['ffd890','ffffff','8fd0ff','ff8a3c'][j%4])
    return im
def mister_rabbia(t,D):
    """si strappa la giacca, la scaglia, ci salta sopra; il magazziniere sviene"""
    S=Scena();N=dict(bacino=[0,.96,0],rbusto=[4,0,0],manoS=[.42,1.72,.12],manoD=[-.42,1.72,.12],gomitoS=[1,.1,.1],gomitoD=[-1,.1,.1],dirS=[-.7,.4,-.2],dirD=[.7,.4,-.2],palmoS=[0,-1,0],palmoD=[0,-1,0],piedeS=[.2,.08,.05],piedeD=[-.2,.08,0],bocca=.9,ciglia=-1.4,occhi=1.2,rtesta=[-10,0,0])
    SU=dict(bacino=[0,1.0,0],rbacino=[-6,0,0],rbusto=[-14,0,0],rtesta=[-6,0,0],manoS=[.34,2.0,.05],manoD=[-.34,2.0,.05],gomitoS=[1,0,0],gomitoD=[-1,0,0],mS='pugno',mD='pugno',piedeS=[.2,.08,.05],piedeD=[-.2,.08,0],bocca=1.,ciglia=1.4,occhi=.8)
    GIU=dict(SU,bacino=[0,.84,-.05],rbacino=[26,0,0],rbusto=[30,0,0],rtesta=[-18,0,0],manoS=[.3,.72,.6],manoD=[-.3,.72,.6])
    PE=dict(bacino=[0,.98,-.02],rbacino=[8,0,-3],rbusto=[16,-6,4],rtesta=[12,10,-4],manoS=[.52,1.02,.32],manoD=[-.55,1.12,.3],gomitoS=[1,.1,-.5],gomitoD=[-1,.1,-.5],mS='pugno',mD='pugno',palmoS=[0,1,.2],palmoD=[0,1,.2],piedeS=[.2,.52,.36],piedeD=[-.16,.08,.1],puntaS=[.2,.25,1],bocca=1.,occhi=.8,ciglia=1.4,sguardo=[-.2,-.7])
    tl=1.0;ts=1.35
    if t<ts:q=chiavi([(0,N),(.3,N),(.62,SU),(.78,SU),(tl,GIU),(ts,tra(GIU,PE,.3))],t);y=0;zz=0
    else:
        u=(t-ts)*2.6;f=u%1;h=np.sin(np.pi*min(1,f*1.25)) if f<.8 else 0;b=dict(PE,piedeS=[.2,.08+.5*h,.3],piedeD=[-.16,.08+.12*h,.12],bacino=[0,.9+.1*h,-.02],rtesta=[12,10*np.sin(t*9),-4],manoS=[.52,1.0+.22*h,.32],manoD=[-.55,1.22-.2*h,.3]);q=b if int(u)%2==0 else dict(b,piedeS=[.16,.08+.12*h,.12],piedeD=[-.2,.08+.5*h,.3]);y=.12*h+.05;zz=.22*lin((t-ts)*3)
    persona(S,(0,y,zz),6,q,MISTER_C)
    if t<.55:pass
    if .5<t<tl:k=(t-.5)/(tl-.5);giacca(S,(0,2.15-.9*max(0,k-.55)/.45,.25+.5*max(0,k-.55)/.45),rot([-30*k,20,60*k]),.8)
    elif t>=tl:k=lin((t-tl)/.22);giacca(S,(.0,1.05*(1-k)**1+.06,.6+.1*k),rx(-1.45*k)@rz(.5),1.05)
    persona(S,(1.55,0,-1.3),-24,dict(N,bacino=[0,.9-.22*liscio((t-.5)/1.4),0],rbacino=[10*liscio((t-.5)/1.4),0,0],bocca=.55),CA[1])
    # magazziniere: barcolla e sviene
    k=liscio((t-.75)/.6);kk=k*k
    ST=dict(bacino=[0,.0,0],manoS=[.3,.6,.12],manoD=[-.2,.7,.14],piedeS=[.16,-.86,.05],piedeD=[-.16,-.86,.0],bocca=.6,occhi=1.2,ciglia=-1.2,rtesta=[-8,8*np.sin(t*10)*(1-k),0]);TE=dict(bacino=[0,0,0],manoS=[.62,.55,-.02],manoD=[-.5,.25,.05],piedeS=[.22,-.86,.05],piedeD=[-.16,-.84,0],puntaS=[.5,0,1],puntaD=[-.5,0,1],rtesta=[0,-30,0],bocca=.5,occhi=.3)
    m=tra(ST,TE,k);m['corpo']=[-90*kk,0,-78*kk];persona(S,(-1.75,.93*(1-kk)+.16*kk,-.55),20*(1-k),m,MAG)
    if t>1.0:
        u=t-1.0;p=A(.3+1.4*u,1.3+3.0*u-3.6*u*u,.7+.3*u)
        if p[1]>.05:
            S.grp();S.cone(p,p+A(.05,.03,.02),.03,.036,'metallo');q_=p
            for i in range(9):n=p+A(-.05*i-.05,-.05*i+.06*np.sin(i*.9+t*14),-.03*i);S.grp();S.cone(q_,n,.009,.009,'cordino');q_=n
    panchina(S,-3.6,-.6,-3.2);tr=.012*np.sin(t*50) if t>ts else 0
    im,I=rendi(S,(.05,.5+tr,4.7-.22*t),(.02,1.18,0),36,stadio(-9.5,lin=[('z',-1.6,-60,60)],cart=False,seme=5,T0=t*.3),W,H,roll=-.03+tr)
    megaschermo(im,I,(4.9,4.5,-9.2),5.2,2.9,spot('fuori'));megaschermo(im,I,(-6.3,4.7,-9.2),5.2,2.9,spot('officina'));fumo_t(im,I,(-3.2,2.2,-10),'8a8a98',t,3,20,5.,.6,.5)
    if t>ts:
        for j in range(3):zolle(im,I,(0,.06,.75),((t-ts)*2.6-j*.3)%1*.42,14,30+j,.7)
    if .3<t<1.0:testo_px(im,'NOOO!',250,60,38,(255,255,255),(150,16,20),3)
    if t>1.5:testo_px(im,'MIA NONNA LA METTEVA!',W/2-24,26,24,(255,216,32),om=3)
    return im
# ------------------------------------------------------------- TITOLO
_L=None
def lettere():
    global _L
    if _L:return _L
    F=ImageFont.truetype(FONT,78);R=[]
    for n,ch in enumerate('ANDROCALCIO'):
        w=int(F.getlength(ch));i=Image.new('L',(w+20,112),0);ImageDraw.Draw(i).text((10,14),ch,255,F);M=np.array(i)>120;R.append((M,w))
    S=Scena();pallone(S,A(0,3,0),1.,(18,28,6));im,I=rendi(S,(0,3,4.2),(0,3,0),30,lambda cam,d,gs,ba,xx,yy:np.zeros(xx.shape+(3,)),68,68);_L=(R,im,I['hit']);return _L
def titolo(t,D,gol):
    S=Scena()
    for i in range(3):
        a=abs(np.sin(t*6+i));L=dict(bacino=[0,.95-.08*(1-a),0],manoS=[.45,1.75+.25*a,.1],manoD=[-.45,1.75+.25*a,.1],gomitoS=[1,0,-.2],gomitoD=[-1,0,-.2],piedeS=[.2,.08+.15*a,-.1*a],piedeD=[-.2,.08+.12*a,-.1*a],puntaS=[.2,-a,.4],puntaD=[-.2,-a,.4],bocca=.9,rbusto=[-8*a,0,0]);G=dict(bacino=[0,.9,0],rtesta=[24,0,0],rbusto=[14,0,0],manoS=[.26,.9,.12],manoD=[-.26,.9,.12],piedeS=[.15,.08,0],piedeD=[-.15,.08,0])
        persona(S,((i-1)*1.55,(.22*a if gol else 0),-.4*(i!=1)),(1-i)*14,L if gol else G,(EROE,MISTER if gol else MISTER_C,MAG)[i])
    k=liscio(t/D);im,I=rendi(S,(0,.55,6.6-.7*k),(0,2.25,0),41,stadio(-20,mosaico=mosaico_scritta('ANDROCALCIO',15,128) if gol else None,T0=t,festa=1. if gol else 0.,lin=[('z',-6,-60,60)]),W,H)
    megaschermo(im,I,(-11.6,11.4,-19.6),7.4,4.2,spot('pizza'));megaschermo(im,I,(11.6,11.4,-19.6),7.4,4.2,spot('gol' if gol else 'fuori'))
    if gol:
        for j,x in enumerate((-15,-7.5,7.2,14.6)):c=('e03040','f4ece0','ff7a38','e03040')[j];fumo_t(im,I,(x,2.4,-20.6),c,t+4,j,24,11,.95,.12,1.5);torcia(im,I,(x,2.4,-20.6),c);bandiera(im,I,(x+2.6,2.4,-21),'cf2434','f4f0e8',j,t*5+j,5.6,3.6,7.2,1 if j<2 else -1)
        coriandoli(im,t,140,COL,7,80)
    im[:176]=im[:176]*.72+A(10,8,34)*.28
    R,bi,bh=lettere();xs=22;sp=(W-44-sum(w for _,w in R)-0)/10
    grad=np.array([hx('fff6b0'),hx('ffe23d'),hx('ffc020'),hx('ff9420'),hx('f0602a'),hx('d8303a')])
    for n,(M,w) in enumerate(R):
        q=(t-.06*n)/.42
        if q>0:
            e=1-np.exp(-6*q)*np.cos(q*9);y=86-int(170*(1-e)) if q<3 else 86;y+=int(2*np.sin(t*3+n*.6)) if q>1 else 0;cx=xs+w/2
            if n==4:
                B=bh.copy()
                for a in range(-3,4):
                    for b in range(-3,5):B|=np.roll(bh,(b,a),(0,1))
                metti(im,B,A(18,14,60),cx,y+1);metti(im,bh,bi,cx,y+1)
            else:
                B=np.zeros_like(M)
                for a in range(-3,4):
                    for b in range(-3,9):B|=np.roll(M,(b,a),(0,1))
                metti(im,B,A(18,14,60),cx,y)
                for b in range(5,0,-1):metti(im,np.roll(M,b,0),A(130,24,44),cx,y)
                hh=M.shape[0];g=grad[np.clip((np.arange(hh)-24)//11,0,5)][:,None].repeat(M.shape[1],1).copy();ri=(np.add.outer(np.arange(hh)*.6,np.arange(M.shape[1])+xs)-(t*420-260))%900<16;g[ri]=255;metti(im,M,g,cx,y);al=M&~np.roll(M,2,0);metti(im,al,A(255,255,236),cx,y)
        xs+=w+sp
    if t>1.0:testo_px(im,'by Marco & Biagio',W/2,152,20,(255,246,214),om=2,alfa=liscio((t-1)/.4))
    if t>1.7 and int(t*2.2)%2==0:testo_px(im,'TOCCA PER GIOCARE',W/2,H-20,17,(255,255,255),om=2)
    if t<.12:im[:]=im*.4+255*.6
    return im
FILM=dict(
 gol=(20.6,[(0,4,ingresso),(4,6.1,fuga),(6.1,8.1,cross),(8.1,10,attesa),(10,12,rovesciata),(12,12.75,rete),(12.75,14.5,mister_gioia),(14.5,16,lambda t,D:rovesciata(t,D,1.1,True)),(16,99,lambda t,D:titolo(t,4,True))],'1_rock_gol.wav'),
 fuori=(21.4,[(0,3.43,ingresso),(3.43,6.9,dischetto),(6.9,9.1,portiere_attesa),(9.1,12.45,lambda t,D:rincorsa(t,D,2.9)),(12.45,13.35,schermo_rotto),(13.35,15.43+.9,mister_rabbia),(16.33,99,lambda t,D:titolo(t,4,False))],'2_bigbeat_fuori.wav'))
def fotogramma(n,t):
    for a,b,f in FILM[n][1]:
        if a<=t<b:return f(t-a,b-a)
if __name__=='__main__':
    n=sys.argv[1]
    if sys.argv[2]=='foglio':
        T=[float(x) for x in sys.argv[3].split(',')];o=Image.new('RGB',(480*4,270*((len(T)+3)//4)))
        for i,t in enumerate(T):o.paste(Image.fromarray(np.clip(fotogramma(n,t),0,255).astype(np.uint8)).resize((480,270)),(i%4*480,i//4*270))
        o.save('prov_%s.png'%n)
    else:
        os.makedirs('fot_'+n,exist_ok=True)
        for i in range(int(sys.argv[2]),int(FILM[n][0]*FPS),int(sys.argv[3])):Image.fromarray(np.clip(fotogramma(n,i/FPS),0,255).astype(np.uint8)).save('fot_%s/%04d.png'%(n,i))
