"""Biagio: barboncino marrone, mascotte del gioco. Scheletro di 17 ossa, pose e maglia 3D. Usato da tutti e due gli stili."""
from corpo import *
from corpo import _a
from cappello import cappello
import scheletro as SK
from scheletro import nz,rx,ry,rz,rot,ik,tela
liscio=SK.liscio;sin=lambda x:float(np.sin(2*np.pi*x));cos=lambda x:float(np.cos(2*np.pi*x))
# riposo: in piedi, z avanti, metri
G=dict(bac=A(0,.400,-.200),tor=A(0,.415,.110),col=A(0,.470,.195),tes=A(0,.640,.270),ore=A(.0835,.7096,.2526),coda=A(0,.450,-.285),
 spa=A(.070,.350,.150),gom=A(.074,.200,.115),zaA=A(.076,.030,.130),anc=A(.072,.370,-.215),gin=A(.080,.225,-.150),gar=A(.080,.130,-.285),zaP=A(.080,.030,-.255))
NO=['bac','tor','col','tes','orS','orD','coda','aS','bS','aD','bD','cS','dS','eS','cD','dD','eD']
def pelo(P,amp,f=1.):
    """riccioli: rilievo a grumi"""
    q=P*95*f;w=np.sin(q[:,0]+1.7*np.sin(q[:,1]*.7)+.8*np.sin(q[:,2]*1.3))*np.sin(q[:,1]*1.1+1.5*np.sin(q[:,2]*.8))*np.sin(q[:,2]*.95+1.6*np.sin(q[:,0]*.9))
    return -amp*(np.abs(w)**.6)
TESTA=1.27                                                       # ingrandimento della testa (uguale in motore.js, FS_C)
def corpo_f():
    """26/12: petto pieno, vita che rientra, cosce tonde e zampe a campana (il taglio da orsetto dei barboncini)"""
    f=Forma();g=G
    f.l((0,.402,-.300),(0,.425,.205),[(0,.060,.062),(.12,.096,.106),(.35,.084,.086,0,.010),(.6,.102,.112,0,-.010),(.85,.108,.126,0,-.014),(1,.070,.088)],.02)
    f.c(g['col']+A(0,-.045,-.010),g['tes']+A(0,-.045,-.030),.092,.080,.07).e(A(0,.395,.205),(.070,.080,.046),.05)      # collo folto e pettorale
    f.c(g['spa']+A(0,.02,-.01),g['gom'],.060,.041,.05).c(g['gom'],g['zaA']+A(0,.030,-.004),.041,.045,.025).e(g['zaA']+A(0,.006,.014),(.036,.030,.048),.012)
    f.c(g['anc']+A(-.006,.01,0),g['gin'],.082,.055,.05).c(g['gin'],g['gar'],.050,.037,.025).c(g['gar'],g['zaP']+A(0,.030,.002),.037,.045,.022).e(g['zaP']+A(0,.006,.014),(.036,.030,.048),.012)
    return f
def testa_f():
    f=Forma();t=G['tes'];h=lambda x,y,z:t+A(x,y,z)
    f.e(h(0,.022,-.012),(.082,.080,.084),0).e(h(0,.075,-.005),(.060,.034,.060),.04)                      # cranio e ciuffo
    f.e(h(.030,-.034,.048),(.046,.046,.052),.035)                                                          # guance piene
    f.c(h(0,-.020,.050),h(0,-.026,.098),.050,.044,.030).e(h(.020,-.033,.092),(.036,.034,.040),.022)        # muso corto e baffi tondi
    f.e(h(0,-.066,.066),(.034,.024,.044),.02)                                                              # mento
    return f
_OR=A(.072,.700,.255)
def orecchio_f():return Forma().c(_OR,_OR+A(.022,-.070,.004),.024,.038,0).c(_OR+A(.022,-.070,.004),_OR+A(.022,-.150,.014),.044,.046,.02)
def coda_f():return Forma().c(G['coda'],G['coda']+A(0,.070,-.056),.024,.026,0).e(G['coda']+A(0,.128,-.066),(.050,.054,.050),.02)   # pompon
def con(f,amp,k=1.):return lambda P:f(P)+pelo(P,amp,k)+amp*.45
def pesi_cane(V,pz):
    n=len(V);W=np.zeros((n,17));x,y,z=V.T;L=x>=0;s=ss(-.02,.02,x)
    if pz in('testa','duro','cappello'):W[:,3]=1;return W
    if pz=='orecchie':W[np.arange(n),np.where(L,4,5)]=1;k=ss(-.01,-.045,y-G['ore'][1]);W*=k[:,None];W[:,3]+=1-k;return W
    if pz=='coda':k=ss(-.275,-.305,z);W[:,6]=k;W[:,0]=1-k;return W
    a=ss(-.13,.05,z);T=np.zeros((n,17));T[:,0]=1-a;T[:,1]=a
    c=ss(.0,.13,(V-G['col'])@nz(G['tes']-G['col']))*(z>.08);h=ss(.075,.150,(V-G['col'])@nz(G['tes']-G['col']))*(z>.08);T*=(1-c)[:,None];T[:,2]=c*(1-h);T[:,3]=c*h
    if pz=='petto':return T
    ant=z>-.03;co=np.where(ant,ss(.375,.285,y),ss(.385,.285,y))*ss(.012,.045,np.abs(x))
    G1=ss(.225,.175,y);k1=ss(.245,.195,y);k2=ss(.150,.105,y);U=T*(1-co)[:,None];i=np.arange(n)
    U[i,np.where(L,7,9)]+=np.where(ant,co*(1-G1),0);U[i,np.where(L,8,10)]+=np.where(ant,co*G1,0)
    U[i,np.where(L,11,14)]+=np.where(ant,0,co*(1-k1));U[i,np.where(L,12,15)]+=np.where(ant,0,co*k1*(1-k2));U[i,np.where(L,13,16)]+=np.where(ant,0,co*k1*k2);return U
def maglia_cane(passo=.0085,berretto=None):
    R={};co,te,oe,cd=con(corpo_f(),.010),con(testa_f(),.009,1.05),con(orecchio_f(),.012,.9),con(coda_f(),.012,.9);t=G['tes']
    R['corpo']=estrai(co,(-.19,-.03,-.42),(.19,.72,.36),passo,'corpo');R['testa']=estrai(te,(-.13,.50,.13),(.13,.82,.45),passo*.75,'testa')
    R['orecchie']=estrai(oe,(-.17,.48,.18),(.17,.76,.34),passo*.85,'orecchie');R['coda']=estrai(cd,(-.09,.40,-.42),(.09,.69,-.22),passo,'coda')
    duro=Forma().e(t+A(0,-.003,.137),(.0195,.0150,.0150),0).e(t+A(.0385,.0165,.077),(.0205,.0215,.0150),0);R['naso']=estrai(duro,(-.07,.60,.30),(.07,.70,.45),.0042,'duro')
    li=Forma().l(t+A(0,-.058,.078),t+A(0,-.122,.122),[(0,.0195,.0060),(.5,.0220,.0065),(1,.0170,.0055,0,.004)],0,1,2.4);R['lingua']=estrai(li,(-.03,.47,.31),(.03,.62,.45),.0040,'duro')
    pe=Forma();n=22
    for i in range(n):
        a,b=[2*np.pi*(i+j)/n for j in(0,1)];q=lambda u:A(np.sin(u)*.137,.402+np.cos(u)*.146,.128+.055*np.cos(u));pe.c(q(a),q(b),.0150,.0150,.003)
    pe.l(A(0,.285,.221),A(0,.455,.300),[(0,.032,.014),(.6,.062,.018),(1,.056,.015)],.01);R['pettorina']=estrai(pe,(-.18,.22,.0),(.18,.60,.36),.0058,'petto')
    V,N,T,OC=berretto or cappello(t);R['cappello']=(V,N,T)
    B=b'';J=[]
    pzz=dict(naso='duro',lingua='duro',pettorina='petto')
    for n,(V,N,T) in R.items():
        if n in('testa','orecchie','naso','lingua','cappello'):V=t+(V-t)*TESTA
        W=pesi_cane(V,pzz.get(n,n));o=np.argsort(-W,1)[:,:4];w=np.take_along_axis(W,o,1);w/=w.sum(1,keepdims=True);w8=np.round(w*255).astype(int);w8[:,0]+=255-w8.sum(1)
        occ=np.clip(.55+.45*ss(.02,.30,V[:,1])+(.0),0,1);occ=OC if n=='cappello' else occ;z=np.zeros(len(V),np.dtype([('p','<f4',3),('n','i1',4),('b','u1',4),('w','u1',4)]));z['p']=V;z['n'][:,:3]=np.round(N*127);z['n'][:,3]=np.round(occ*127);z['b']=o;z['w']=w8.astype(np.uint8)
        J.append(dict(nome=n,v=len(V),t=len(T),ov=len(B)));B+=z.tobytes();J[-1]['oi']=len(B);B+=T.astype('<u4').tobytes();print('cane',n,len(V),len(T))
    open('cane0.bin','wb').write(B);json.dump(J,open('cane0.json','w'))
# ---- pose
F0=dict(y=0.,dx=0.,bec=0.,roll=0.,schiena=0.,testa=[0,0,0],coda=[0,0,0],ore=[0,0],aS=[.076,.030,.130],aD=[-.076,.030,.130],pS=[.080,.030,-.255],pD=[-.080,.030,-.255])
def fermo_c(k):
    """in piedi: respira, sposta il peso, guarda di qua e di la', inclina la testa come se capisse tutto; la coda fa a modo suo"""
    w=sin(k*4);g=sin(k)+.35*sin(2*k+.13);i=max(0.,sin(k*1.-.30))**2;return dict(F0,y=-.004+.003*sin(k*3),dx=.007*sin(k),roll=1.2*sin(k),testa=[-2+3*sin(2*k),13*g,11*i-3*sin(2*k)],coda=[4+6*sin(k),30*w*(.55+.45*cos(k)),0],ore=[4*sin(3*k)+7*i,4*sin(3*k+.2)])
def _zampa(c,x,z0,amp,alt,app):
    c=c%1
    if c<app:u=c/app;return [x,.030,z0+amp*(1-2*u)]
    u=(c-app)/(1-app);return [x,.030+alt*np.sin(np.pi*u),z0-amp*cos(u*.5)]
def _passo(c,x,z0,amp,alt,app,picco=.42):
    """zampa di un'andatura vera (26/12): a terra arretra alla velocita' del corpo; in aria parte e arriva con la stessa velocita', con il punto alto al momento [picco]"""
    c=c%1
    if c<app:u=c/app;return [x,.030,z0+amp*(1-2*u)]
    q=(c-app)/(1-app);m=-2*amp/app*(1-app);z=(2*q**3-3*q*q+1)*(-amp)+(q**3-2*q*q+q)*m+(-2*q**3+3*q*q)*amp+(q**3-q*q)*m
    e=np.log(.5)/np.log(picco);return [x,.030+alt*float(np.sin(np.pi*q**e))**1.3,z0+z]
# metri per ciclo (scala 1): il motore fa avanzare il ciclo coi metri percorsi, cosi' le zampe non pattinano (CICLO_CANE in partita.js)
TROTTO=dict(amp=.115,app=.46);GALOPPO=dict(amp=.155,app=.25)
def trotta(k):
    """trotto: zampe in diagonale, due piccoli voli per ciclo, testa ferma e corpo che molleggia, sedere che ondeggia"""
    v=np.cos(4*np.pi*(k-.48));b=dict(F0,y=-.012+.013*v,roll=2.2*sin(k-.11),bec=-1.5+1.*v,schiena=2*v,testa=[-3-2.5*v,3*sin(k),2*sin(k)],coda=[14+4*v,20*sin(k),0],ore=[9*np.cos(4*np.pi*(k-.60)),9*np.cos(4*np.pi*(k-.58))])
    P=lambda c,x,z,h:_passo(c,x,z,TROTTO['amp'],h,TROTTO['app']);b.update(aS=P(k,.060,.140,.085),pD=P(k+.03,-.064,-.235,.065),aD=P(k+.5,-.060,.140,.085),pS=P(k+.53,.064,-.235,.065));return b
def galoppa(k):
    """galoppo: spingono le zampe dietro, volo disteso, atterra davanti, si raccoglie come una molla (volo a palla) e riparte"""
    c=lambda f:float(np.cos(2*np.pi*(k-f)));r=c(.93);vo=.5*float(np.cos(4*np.pi*(k-.36)))+.5*c(.40)
    b=dict(F0,y=.004+.030*vo,bec=-10*c(.13),schiena=19*r,testa=[-2+9*c(.13),0,2*c(.3)],coda=[-14-24*c(.30),7*c(.1),0],ore=[-18+34*c(.62),-18+34*c(.65)])
    P=lambda d,x,z,h,pk:_passo(k-d,x,z,GALOPPO['amp'],h,GALOPPO['app'],pk);b.update(pS=P(.00,.058,-.190,.085,.40),pD=P(.08,-.058,-.190,.085,.40),aS=P(.42,.050,.165,.115,.45),aD=P(.53,-.050,.165,.115,.45));return b
def pipi(k):
    t=sin(k*6)*1.2;return dict(F0,dx=-.030,roll=-7,y=-.004,testa=[-14,-38+7*sin(k),6],coda=[24,8*sin(k*2),0],ore=[4,4],pS=[.235,.300+.004*t,-.250])
def seduto(k):
    w=sin(k*4);i=max(0.,sin(k-.2))**2;return dict(F0,y=-.155+.003*sin(k*3),bec=-40,schiena=-8+1.5*sin(k*3),testa=[32+3*sin(k),12*sin(k),18*i-4],coda=[70,38*w,0],aS=[.064,.030,.095],aD=[-.064,.030,.095],pS=[.115,.030,-.110],pD=[-.115,.030,-.110],ore=[3*w+8*i,3*w])
def gioca(k):
    """inchino con rimbalzo: "prendimi!" """
    b=abs(sin(k))**.7;t=sin(k);return dict(F0,y=-.05-.012*b,bec=24+3*b,roll=2*t,testa=[-34-5*b,16*t,12*t],coda=[-10+10*b,50*sin(k*4),0],aS=[.10,.030+.055*max(0,sin(2*k)),.27],aD=[-.10,.030+.055*max(0,-sin(2*k)),.27],pS=[.085,.030,-.245],pD=[-.085,.030,-.245],ore=[14*b,12*b])
def annusa(k):return dict(F0,bec=8,y=-.02+.003*sin(6*k),testa=[50+3.5*sin(k*6),20*sin(k),4*sin(k)],coda=[-10,22*sin(k*3),0],ore=[-20+3*sin(6*k),-20+3*sin(6*k+.1)],aS=[.076,.030+.03*max(0,sin(k)),.130+.02*sin(k)])
MOSSE=dict(fermo=(12,fermo_c),trotta=(12,trotta),galoppa=(16,galoppa),pipi=(8,pipi),seduto=(12,seduto),gioca=(12,gioca),annusa=(8,annusa))
def misto(a,b,k):return {n:(np.array(a[n],float)*(1-k)+np.array(b[n],float)*k) for n in F0}
def ossa_cane(p,pos=(0,0,0),yaw=0.,scala=1.):
    p={**F0,**p};Y=ry(np.radians(yaw));R0=Y@rz(np.radians(p['roll']))@rx(np.radians(p['bec']));c=A(0,.40,-.06);base=np.array(pos,float)
    def W(q):return R0@(q-c)+A(p['dx'],0,0)@Y.T+c*A(0,1,0)+Y@(c*A(1,0,1))+A(0,p['y'],0)
    M=np.zeros((17,3,4));s=np.radians(p['schiena'])*.5
    def metti(i,R,rip,po):M[i,:,:3]=R*scala;M[i,:,3]=base+scala*(po-R@rip)
    me=A(0,.42,-.05);Rb=R0@rx(-s);Rt=R0@rx(s);pm=W(me);metti(0,Rb,me,pm);metti(1,Rt,me,pm);B=lambda q:pm+Rb@(q-me);T=lambda q:pm+Rt@(q-me)
    te=np.array(p['testa'],float);Rh=Y@rz(np.radians(p['roll']*.3))@rx(np.radians(p['bec']*.25))@rot(te);Rn=.5*(Rt+Rh);u_,_,v_=np.linalg.svd(Rn);Rn=u_@v_
    col=T(G['col']);metti(2,Rn,G['col'],col);tes=col+Rn@(G['tes']-G['col']);metti(3,Rh,G['tes'],tes)
    for i,sg in((4,1),(5,-1)):q=G['ore']*A(sg,1,1);o=float(p['ore'][i-4]);metti(i,Rh@rx(np.radians(-o*.8))@rz(np.radians(sg*abs(o)*.5)),q,tes+Rh@(q-G['tes']))
    cd=np.array(p['coda'],float);metti(6,Rb@ry(np.radians(cd[1]))@rx(np.radians(-cd[0]))@rz(np.radians(cd[1]*.5)),G['coda'],B(G['coda']))
    for k,(n,sg) in enumerate((('S',1),('D',-1))):
        m=A(sg,1,1);t=Y@np.array(p['a'+n],float);a=T(G['spa']*m);l1=np.linalg.norm(G['gom']-G['spa']);l2=np.linalg.norm(G['zaA']-G['gom']);pol=Rt@A(0,0,-1);e,w,q=ik(a,t,l1,l2,pol);z=A(0,0,-1.)
        metti(7+2*k,tela(e-a,q)@tela((G['gom']-G['spa'])*m,z).T,G['spa']*m,a);metti(8+2*k,tela(w-e,q)@tela((G['zaA']-G['gom'])*m,z).T,G['gom']*m,e)
        t=Y@np.array(p['p'+n],float);a=B(G['anc']*m);inc=Rb@nz((G['gar']-G['zaP'])*m);su=max(0.,t[1]-.03);gr=t+nz(inc+A(0,.4,0)-Y@A(0,0,1)*min(1.2,su*5))*np.linalg.norm(G['gar']-G['zaP'])
        l1=np.linalg.norm(G['gin']-G['anc']);l2=np.linalg.norm(G['gar']-G['gin']);e,g_,q=ik(a,gr,l1,l2,Rb@A(sg*.1,0,1));z=A(0,0,1.);metti(11+3*k,tela(e-a,q)@tela((G['gin']-G['anc'])*m,z).T,G['anc']*m,a);metti(12+3*k,tela(g_-e,q)@tela((G['gar']-G['gin'])*m,z).T,G['gin']*m,e)
        d=t-gr;d=nz(d)*np.linalg.norm(G['zaP']-G['gar']);metti(13+3*k,tela(d,Y@A(0,0,1))@tela((G['zaP']-G['gar'])*m,z).T,G['gar']*m,g_)
    return M.astype(np.float32)
if __name__=='__main__':maglia_cane()
