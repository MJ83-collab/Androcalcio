"""Biagio: barboncino marrone, mascotte del gioco. Scheletro di 17 ossa, pose e maglia 3D. Usato da tutti e due gli stili."""
from corpo import *
from corpo import _a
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
def corpo_f():
    f=Forma();g=G
    f.l((0,.402,-.300),(0,.425,.205),[(0,.056,.060),(.12,.090,.102),(.35,.086,.090,0,.006),(.6,.098,.112,0,-.012),(.85,.098,.118,0,-.010),(1,.062,.078)],.02)
    f.c(g['col']+A(0,-.02,-.02),g['tes']+A(0,-.045,-.025),.078,.066,.06)
    f.c(g['spa']+A(0,.02,-.01),g['gom'],.058,.040,.05).c(g['gom'],g['zaA']+A(0,.02,-.005),.040,.036,.02).e(g['zaA']+A(0,.006,.012),(.036,.032,.046),.02)
    f.c(g['anc']+A(-.006,.01,0),g['gin'],.074,.050,.05).c(g['gin'],g['gar'],.047,.034,.025).c(g['gar'],g['zaP']+A(0,.02,0),.033,.034,.02).e(g['zaP']+A(0,.006,.012),(.036,.032,.046),.02)
    return f
def testa_f():
    f=Forma();t=G['tes'];h=lambda x,y,z:t+A(x,y,z)
    f.e(h(0,.022,-.012),(.080,.080,.084),0).e(h(0,.075,-.005),(.060,.034,.060),.04)                      # cranio e ciuffo
    f.c(h(0,-.018,.050),h(0,-.026,.118),.050,.042,.035).e(h(.020,-.032,.105),(.037,.038,.042),.025)        # muso e baffi
    f.e(h(0,-.070,.070),(.028,.020,.052),.02)                                                              # mento
    return f
_OR=A(.072,.700,.255)
def orecchio_f():return Forma().c(_OR,_OR+A(.020,-.080,.004),.022,.036,0).c(_OR+A(.020,-.080,.004),_OR+A(.020,-.185,.016),.040,.034,.02)
def coda_f():return Forma().c(G['coda'],G['coda']+A(0,.075,-.060),.024,.030,0).c(G['coda']+A(0,.075,-.060),G['coda']+A(0,.170,-.050),.036,.034,.03)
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
def maglia_cane(passo=.0085):
    R={};co,te,oe,cd=con(corpo_f(),.010),con(testa_f(),.009,1.05),con(orecchio_f(),.012,.9),con(coda_f(),.012,.9);t=G['tes']
    R['corpo']=estrai(co,(-.19,-.03,-.42),(.19,.72,.36),passo,'corpo');R['testa']=estrai(te,(-.13,.50,.13),(.13,.82,.45),passo*.75,'testa')
    R['orecchie']=estrai(oe,(-.17,.48,.18),(.17,.76,.34),passo*.85,'orecchie');R['coda']=estrai(cd,(-.09,.40,-.42),(.09,.69,-.22),passo,'coda')
    duro=Forma().e(t+A(0,-.004,.166),(.0205,.0160,.0150),0).e(t+A(.037,.022,.074),(.0165,.0170,.0130),0);R['naso']=estrai(duro,(-.07,.60,.32),(.07,.70,.45),.0045,'duro')
    li=Forma().l(t+A(0,-.060,.095),t+A(0,-.140,.152),[(0,.0195,.0060),(.5,.0220,.0065),(1,.0170,.0055,0,.004)],0,1,2.4);R['lingua']=estrai(li,(-.03,.47,.33),(.03,.62,.45),.0040,'duro')
    pe=Forma();n=22
    for i in range(n):
        a,b=[2*np.pi*(i+j)/n for j in(0,1)];q=lambda u:A(np.sin(u)*.121,.410+np.cos(u)*.130,.128+.055*np.cos(u));pe.c(q(a),q(b),.0150,.0150,.003)
    pe.l(A(0,.295,.198),A(0,.470,.268),[(0,.030,.012),(.6,.056,.015),(1,.050,.012)],.01);R['pettorina']=estrai(pe,(-.16,.25,.0),(.16,.58,.32),.0058,'petto')
    ca=Forma().e(t+A(0,.058,-.012),(.0935,.090,.0985),0).e(t+A(0,-.020,.0),(.16,.062,.16),.003,-1).e(t+A(0,.055,-.012),(.0845,.080,.0890),.003,-1).e(t+A(0,.068,.082),(.034,.026,.05),.006,-1)
    ca.l(t+A(0,.050,-.085),t+A(0,.030,-.165),[(0,.072,.006),(.5,.064,.006,0,.008),(1,.034,.006,0,.012)],.006);R['cappello']=estrai(ca,(-.13,.62,.08),(.13,.83,.41),.0052,'cappello')
    B=b'';J=[]
    pzz=dict(naso='duro',lingua='duro',pettorina='petto')
    for n,(V,N,T) in R.items():
        if n in('testa','orecchie','naso','lingua','cappello'):V=t+(V-t)*1.16
        W=pesi_cane(V,pzz.get(n,n));o=np.argsort(-W,1)[:,:4];w=np.take_along_axis(W,o,1);w/=w.sum(1,keepdims=True);w8=np.round(w*255).astype(int);w8[:,0]+=255-w8.sum(1)
        occ=np.clip(.55+.45*ss(.02,.30,V[:,1])+(.0),0,1);z=np.zeros(len(V),np.dtype([('p','<f4',3),('n','i1',4),('b','u1',4),('w','u1',4)]));z['p']=V;z['n'][:,:3]=np.round(N*127);z['n'][:,3]=np.round(occ*127);z['b']=o;z['w']=w8.astype(np.uint8)
        J.append(dict(nome=n,v=len(V),t=len(T),ov=len(B)));B+=z.tobytes();J[-1]['oi']=len(B);B+=T.astype('<u4').tobytes();print('cane',n,len(V),len(T))
    open('cane0.bin','wb').write(B);json.dump(J,open('cane0.json','w'))
# ---- pose
F0=dict(y=0.,dx=0.,bec=0.,roll=0.,schiena=0.,testa=[0,0,0],coda=[0,0,0],ore=[0,0],aS=[.076,.030,.130],aD=[-.076,.030,.130],pS=[.080,.030,-.255],pD=[-.080,.030,-.255])
def fermo_c(k):
    w=sin(k*3);return dict(F0,y=.003*sin(k),testa=[0,8*sin(k*.5),5*sin(k)],coda=[0,34*w,0],ore=[3*w,3*w])
def _zampa(c,x,z0,amp,alt,app):
    c=c%1
    if c<app:u=c/app;return [x,.030,z0+amp*(1-2*u)]
    u=(c-app)/(1-app);return [x,.030+alt*np.sin(np.pi*u),z0-amp*cos(u*.5)]
def trotta(k):
    b=dict(F0,y=-.006+.012*abs(sin(k)),testa=[2+3*sin(2*k),0,0],coda=[8,18*sin(k),0],ore=[10*sin(2*k),10*sin(2*k)])
    b.update(aS=_zampa(k,.066,.135,.12,.075,.5),pD=_zampa(k+.02,-.070,-.245,.12,.06,.5),aD=_zampa(k+.5,-.066,.135,.12,.075,.5),pS=_zampa(k+.52,.070,-.245,.12,.06,.5));return b
def galoppa(k):
    """corsa vera del cane: raccolto, spinta dietro, volo disteso, appoggio davanti"""
    r=cos(k);b=dict(F0,y=.030+.045*sin(k+.12),bec=-9*sin(k+.02),schiena=20*r,testa=[-4+10*sin(k),0,0],coda=[-30+26*sin(k),6*r,0],ore=[-46+44*sin(k+.2),-46+44*sin(k+.27)])
    b.update(pS=_zampa(k+.88,.066,-.17,.25,.10,.30),pD=_zampa(k+.96,-.066,-.17,.25,.10,.30),aS=_zampa(k+.36,.060,.15,.25,.13,.30),aD=_zampa(k+.46,-.060,.15,.25,.13,.30));return b
def pipi(k):
    t=sin(k*6)*1.2;return dict(F0,dx=-.030,roll=-7,y=-.004,testa=[-14,-38+7*sin(k),6],coda=[24,8*sin(k*2),0],ore=[4,4],pS=[.235,.300+.004*t,-.250])
def seduto(k):
    w=sin(k*2);return dict(F0,y=-.155,bec=-40,schiena=-8,testa=[32+3*sin(k),7*sin(k*.5),14*sin(k*.5)],coda=[70,40*w,0],aS=[.064,.030,.095],aD=[-.064,.030,.095],pS=[.115,.030,-.110],pD=[-.115,.030,-.110],ore=[2*w,2*w])
def gioca(k):   # inchino: "prendimi!"
    b=abs(sin(k));return dict(F0,y=-.05,bec=24,testa=[-34,14*sin(k),8*sin(k)],coda=[-10,48*sin(k*3),0],aS=[.10,.030,.27],aD=[-.10,.030,.27],pS=[.085,.030+.03*b,-.245],pD=[-.085,.030,-.245],ore=[8*b,8*b])
def annusa(k):return dict(F0,bec=8,y=-.02,testa=[50+4*sin(k*4),16*sin(k),0],coda=[-10,20*sin(k*2),0],ore=[-20,-20])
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
