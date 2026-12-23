"""Gesti descritti con gli ANGOLI delle articolazioni (gradi), come nel corpo vero, non con punti nello spazio.
gamba: [fianco avanti+, fianco in fuori+, coscia ruotata in fuori+, ginocchio piegato+, punta tesa+]
braccio: [spalla avanti+, in fuori+, ruotato in dentro+, gomito piegato+]      busto/bacino: come in ossa() (avanti+, verso sinistra+, a destra+)"""
from scheletro import *
L1,L2,B1,B2=.4433,.4306,.285,.255
GIU=A(0,-1.,0);AV=A(0,0,1.)
def nan(a):return np.asarray(a,float)
def Rang(f,ab,ro,s):f,ab,ro=np.radians([f,ab,ro]);return rx(-f)@rz(s*ab)@ry(s*ro)
def anca_(P,s):return nan(P['bacino'])+rot(P.get('rbacino',[0,0,0]))@(O['anca']*A(s,1,1)-O['bacino'])
def spalla_(P,s):
    Rp=rot(P.get('rbacino',[0,0,0]));Rm=rot(nan(P.get('rbacino',[0,0,0]))*.5+nan(P.get('rbusto',[0,0,0]))*.5);Rc=rot(P.get('rbusto',[0,0,0]))
    return nan(P['bacino'])+Rp@A(0,.10,0)+Rm@(O['petto']-O['vita'])+Rc@(O['spalla']*A(s,1,1)-O['petto']),Rc
# limiti umani: oltre questi l'articolazione è "rotta"
LG=[(-28,118),(-22,52),(-38,58),(2,138),(-22,52)];LB=[(-62,178),(-14,140),(-70,95),(4,142)]
taglia=lambda a,L:[float(np.clip(x,*l)) for x,l in zip(a,L)]
def braccio(P,n,a):
    """mette in P la mano e il gomito del braccio n con gli angoli a"""
    s=1 if n=='S' else -1;a=taglia(a,LB);sh,Rc=spalla_(P,s);R=Rc@Rang(a[0],a[1],-a[2],s);b=np.radians(a[3]);u=R@GIU;v=R@rx(-b)@GIU;h=sh+u*B1+v*B2
    al=nz(h-sh);h=h+Rc@A(0,1,0)*max(0,al[1])*.045+Rc@A(-s,0,0)*max(0,al[1])*.02;P['mano'+n]=h;P['gomito'+n]=R@A(0,0,-1.)
def gamba_R(P,n,a):
    s=1 if n=='S' else -1;a=taglia(a,LG);return rot(P.get('rbacino',[0,0,0]))@Rang(a[0],a[1],a[2],s),a[3],a[4]
def metti_gamba(P,n,Rt,gi,ca):
    s=1 if n=='S' else -1;q=anca_(P,s);k=q+Rt@GIU*L1;Rs=Rt@rx(np.radians(gi));f=k+Rs@GIU*L2;P['piede'+n]=f;P['ginocchio'+n]=Rt@AV;P['punta'+n]=Rs@rx(np.radians(ca))@nz(A(s*.07,-.02,1.))
def gamba(P,n,a):metti_gamba(P,n,*gamba_R(P,n,a))
def leggi_gamba(P,n):
    """da caviglia+ginocchio+punta agli angoli: serve per passare da un gesto all'altro senza strappi"""
    s=1 if n=='S' else -1;q=anca_(P,s);k,f,p=ik(q,nan(P['piede'+n]),L1,L2,P.get('ginocchio'+n,[s*.12,0,1]));y=nz(q-k);z=nz(p-y*(p@y));Rt=np.stack([np.cross(y,z),y,z],1)
    d=Rt.T@nz(f-k);gi=np.degrees(np.arctan2(-d[2],-d[1]));Rs=Rt@rx(np.radians(gi));e=Rs.T@nz(nan(P.get('punta'+n,[s*.1,-.05,1])));return Rt,gi,float(np.degrees(np.arctan2(-e[1],e[2]))),float(np.degrees(np.arctan2(e[0],e[2])))
def slerp(Ra,Rb,w):
    D=Ra.T@Rb;c=np.clip((np.trace(D)-1)/2,-1,1);an=np.arccos(c)
    if an<1e-4:return Ra if w<.5 else Rb
    if an>3.12:return Ra if w<.5 else Rb
    k=A(D[2,1]-D[1,2],D[0,2]-D[2,0],D[1,0]-D[0,1])/(2*np.sin(an));an*=w;K=np.array([[0,-k[2],k[1]],[k[2],0,-k[0]],[-k[1],k[0],0]]);return Ra@(np.eye(3)+np.sin(an)*K+(1-np.cos(an))*K@K)
def spl(T,V,x):
    """curva morbida che passa per i punti chiave (tempo, valori): niente scatti di velocità"""
    T=nan(T);V=nan(V);n=len(T)
    if x<=T[0]:return V[0]
    if x>=T[-1]:return V[-1]
    i=int(np.searchsorted(T,x,side='right')-1);h=T[i+1]-T[i];u=(x-T[i])/h
    def m(j):
        if j in(0,n-1):return V[0]*0
        a=(V[j]-V[j-1])/(T[j]-T[j-1]);b=(V[j+1]-V[j])/(T[j+1]-T[j]);return np.where(a*b<=0,0,2*a*b/(a+b+np.where(a+b==0,1,0)))      # armonica: non supera mai i punti chiave
    u2,u3=u*u,u*u*u;return V[i]*(2*u3-3*u2+1)+m(i)*h*(u3-2*u2+u)+V[i+1]*(3*u2-2*u3)+m(i+1)*h*(u3-u2)
class Gesto:
    """tabella: secondi dal tocco -> bacino(3) busto(3) gamba che calcia(5) braccio opposto(4) braccio dello stesso lato(4)"""
    def __init__(s,righe):s.T=[r[0] for r in righe];s.V=np.array([sum((list(q) for q in r[1:]),[]) for r in righe],float)
    def __call__(s,x):v=spl(s.T,s.V,x);return dict(bac=v[0:3],bus=v[3:6],gam=v[6:11],bo=v[11:15],bs=v[15:19])
# calcio di collo, piede destro. Il ginocchio resta piegato mentre la coscia avanza, poi la gamba si apre come una frusta
COLLO=Gesto([(-.34,(9,-6,0),(16,6,0),(2,4,0,45,20),(8,16,10,55),(8,14,10,60)),
 (-.22,(12,-26,-2),(8,16,-3),(-20,16,4,72,34),(-32,58,-20,34),(28,18,15,60)),
 (-.13,(10,-22,-5),(9,12,-6),(-14,20,6,100,42),(-22,72,-10,28),(20,22,10,52)),
 (-.055,(4,-2,-7),(14,0,-8),(16,15,4,78,46),(18,62,5,34),(-10,30,5,45)),
 (0,(-2,10,-9),(18,-8,-9),(33,3,0,55,46),(38,48,20,44),(-28,34,0,40)),
 (.05,(-7,18,-7),(17,-14,-8),(50,0,-4,20,44),(48,36,34,54),(-38,36,0,38)),
 (.13,(-10,24,-5),(13,-18,-5),(68,-5,-8,9,36),(50,24,45,66),(-42,34,0,42)),
 (.24,(-6,18,-3),(12,-14,-2),(62,-4,-6,32,20),(34,18,34,70),(-28,26,5,56)),
 (.42,(6,4,0),(17,-4,0),(34,3,0,46,4),(6,14,15,72),(4,14,12,72))])
# piatto: la coscia gira in fuori, la caviglia resta bloccata, gesto corto
PIATTO=Gesto([(-.32,(9,-4,0),(16,4,0),(0,4,4,38,14),(6,16,10,50),(8,14,10,56)),
 (-.17,(10,-15,-2),(12,9,-3),(-14,14,34,52,4),(-20,36,-5,40),(18,20,10,55)),
 (-.06,(6,-4,-4),(14,2,-5),(4,14,52,46,-4),(8,38,5,40),(2,26,8,48)),
 (0,(3,4,-5),(15,-3,-5),(20,10,56,34,-6),(20,34,12,44),(-10,28,5,44)),
 (.10,(0,11,-4),(13,-8,-4),(38,6,48,24,-2),(28,26,20,52),(-22,28,5,46)),
 (.20,(3,9,-2),(13,-6,-2),(36,4,28,34,2),(20,20,18,58),(-14,22,8,54)),
 (.36,(7,2,0),(16,-2,0),(26,3,8,42,4),(6,14,12,62),(4,14,12,62))])
# salti: secondi dallo stacco -> corpo(1: ribaltamento) bacino(3) busto(3) gambaD(5) gambaS(5) braccioD(4) braccioS(4) testa(1)
class Volo:
    def __init__(s,righe):s.T=[r[0] for r in righe];s.V=np.array([[r[1]]+sum((list(q) for q in r[2:8]),[])+[r[8]] for r in righe],float)
    def __call__(s,x,sp=1):
        v=spl(s.T,s.V,x);n=[('D','S'),('S','D')][sp<0];q=lambda a:[float(a[0]),float(a[1]*sp),float(a[2]*sp)];P=dict(bacino=[0.,0.,0.],rbacino=q(v[1:4]),rbusto=q(v[4:7]),rtesta=[float(v[25]),0,0],corpo=[float(v[0]),0,0],mS='pugno',mD='pugno')
        gamba(P,n[0],v[7:12]);gamba(P,n[1],v[12:17]);braccio(P,n[0],v[17:21]);braccio(P,n[1],v[21:25]);return P
# 0 = stacco; TC = istante del tocco
TESTA_TC=.24
TESTA=Volo([(-.24,0,(22,0,0),(26,0,0),(48,6,0,78,-14),(48,6,0,78,-14),(-48,18,0,28),(-48,18,0,28),-26),
 (-.02,0,(4,0,0),(2,0,0),(-6,4,0,10,42),(-6,4,0,10,42),(70,40,10,70),(70,40,10,70),-22),
 (.13,0,(-12,0,0),(-26,0,0),(-22,6,0,62,40),(-22,8,0,70,40),(48,72,10,62),(48,72,10,62),-26),
 (TESTA_TC,0,(6,0,0),(16,0,0),(10,6,0,34,38),(14,8,0,38,38),(-22,52,10,82),(-22,52,10,82),14),
 (.33,0,(14,0,0),(34,0,0),(26,6,0,24,30),(30,8,0,26,30),(-34,40,10,70),(-34,40,10,70),24),
 (.50,0,(10,0,0),(20,0,0),(16,7,0,26,20),(18,9,0,28,20),(10,44,10,48),(10,44,10,48),-6),(.75,0,(10,0,0),(16,0,0),(30,7,0,48,-4),(30,9,0,48,-4),(14,30,10,50),(14,30,10,50),-6)])
ROV_TC=.36
ROVESCIATA=Volo([(-.30,0,(16,0,0),(18,0,0),(44,8,0,74,-12),(40,8,0,70,-12),(-44,26,0,20),(-44,26,0,20),-34),
 (-.03,-14,(-4,0,0),(-10,0,0),(-6,8,0,16,40),(42,8,0,60,10),(78,46,0,30),(78,46,0,30),-40),
 (.14,-52,(4,0,0),(8,0,0),(6,10,0,78,38),(88,8,0,42,20),(34,82,0,22),(34,82,0,22),-22),
 (.27,-82,(4,0,0),(16,0,0),(46,10,0,74,40),(58,10,0,48,24),(-10,88,0,18),(-10,88,0,18),-6),
 (ROV_TC,-96,(2,0,0),(18,0,0),(86,6,0,14,40),(20,12,0,52,20),(-34,78,0,16),(-34,78,0,16),6),
 (.46,-98,(4,0,0),(24,0,0),(100,4,0,16,30),(16,12,0,64,14),(-50,58,0,14),(-50,58,0,14),18),
 (.66,-90,(8,0,0),(26,0,0),(66,10,0,52,14),(48,12,0,74,6),(-46,44,0,22),(-46,44,0,22),30),
 (1.0,-84,(6,0,0),(16,0,0),(42,12,0,74,8),(46,14,0,80,8),(-22,52,0,30),(-22,52,0,30),26),(1.8,-80,(6,0,0),(22,0,0),(40,14,0,78,8),(48,14,0,84,8),(-26,48,0,40),(-26,48,0,40),32)])
def misto(g,x,alto=0.,indietro=0.):
    """alto: palla in aria (0 rasoterra, 1 all'altezza dell'anca). indietro: busto all'indietro per alzare la palla"""
    v=g(x);w=float(np.exp(-(x/.13)**2)) if x<0 else float(np.exp(-(x/.22)**2));v['gam'][0]+=30*alto*w;v['gam'][1]+=10*alto*w;v['gam'][3]+=30*alto*w;v['bus'][2]-=15*alto*w;v['bus'][0]-=(14*alto+15*indietro)*w;v['bac'][0]-=(9*alto+7*indietro)*w;v['bac'][2]-=9*alto*w
    return {k:list(q) for k,q in v.items()}
def corsa_braccia(c,r,on,bas,l):
    """braccia della corsa: oscillano dalla spalla, il gomito resta piegato. c=fase del passo, l=+1 sinistro"""
    o=np.cos(2*np.pi*(c-.86))*(-l)*on;am=mix_(17,42,r);return [mix_(4,-4,r)+am*o+10*bas,mix_(9,15,r)+24*bas,mix_(8,24,r)*(1+.6*o)*.8,mix_(24,92,r)+mix_(8,14,r)*o+34*bas]
mix_=lambda a,b,k:a+(b-a)*k
def rotture(P):
    """quante articolazioni escono dai limiti umani (per i controlli)"""
    r=[]
    for n in'SD':
        s=1 if n=='S' else -1;Rt,gi,ca,la=leggi_gamba(P,n);R=rot(P.get('rbacino',[0,0,0])).T@Rt;d=R@GIU;fl=np.degrees(np.arctan2(d[2],-d[1]));ab=np.degrees(np.arcsin(np.clip(d[0]*s,-1,1)))
        for nome,v,(a,b),t in(('fianco',fl,LG[0],14),('apertura',ab,LG[1],10),('ginocchio',gi,LG[3],8),('caviglia',ca,LG[4],14),('piede storto',la*s,(-20,38),10)):
            if v<a-t or v>b+t:r.append((nome+n,round(float(v))))
    t=abs(nan(P['rbusto'])[1]-nan(P['rbacino'])[1])
    if t>55:r.append(('torsione',round(float(t))))
    return r
