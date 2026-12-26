"""Biagio: barboncino marrone, mascotte del gioco. Scheletro di 17 ossa, pose e maglia 3D. Usato da tutti e due gli stili."""
import sys;sys.path.insert(0,'/home/claude/androcalcio/strumenti/partita_3d')
from corpo import *
from corpo import _a
from cappello import cappello
import sys;sys.path.insert(0,'/home/claude/androcalcio/strumenti/partita_3d');import scheletro as SK
from scheletro import nz,rx,ry,rz,rot,ik,tela
liscio=SK.liscio;sin=lambda x:float(np.sin(2*np.pi*x));cos=lambda x:float(np.cos(2*np.pi*x))
# riposo: in piedi, z avanti, metri
G=dict(bac=A(0,.400,-.200),tor=A(0,.415,.110),col=A(0,.470,.195),tes=A(0,.640,.270),ore=A(.0835,.7096,.2526),coda=A(0,.450,-.285),
 spa=A(.064,.318,.180),gom=A(.070,.226,.092),car=A(.073,.096,.112),zaA=A(.075,.030,.130),anc=A(.064,.368,-.212),gin=A(.078,.236,-.168),gar=A(.078,.126,-.264),zaP=A(.080,.030,-.256))
NO=['bac','tor','col','tes','orS','orD','coda','aS','bS','aD','bD','cS','dS','eS','cD','dD','eD','mS','mD']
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
    f.c(g['spa']+A(-.004,.045,-.030),g['gom']+A(0,.006,.006),.066,.043,.05).c(g['gom'],g['car'],.040,.035,.025).c(g['car'],g['zaA']+A(0,.012,.0),.035,.038,.018).e(g['zaA']+A(0,.004,.012),(.036,.028,.046),.012)
    f.c(g['anc']+A(-.004,.012,.0),g['gin']+A(-.004,.012,-.014),.086,.058,.05).c(g['gin']+A(0,0,-.010),g['gar'],.052,.036,.028).c(g['gar'],g['zaP']+A(0,.012,.002),.036,.039,.018).e(g['zaP']+A(0,.004,.014),(.036,.028,.046),.012)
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
    n=len(V);W=np.zeros((n,19));x,y,z=V.T;L=x>=0;s=ss(-.02,.02,x)
    if pz in('testa','duro','cappello'):W[:,3]=1;return W
    if pz=='orecchie':W[np.arange(n),np.where(L,4,5)]=1;k=ss(-.01,-.045,y-G['ore'][1]);W*=k[:,None];W[:,3]+=1-k;return W
    if pz=='coda':k=ss(-.275,-.305,z);W[:,6]=k;W[:,0]=1-k;return W
    a=ss(-.13,.05,z);T=np.zeros((n,19));T[:,0]=1-a;T[:,1]=a
    c=ss(.0,.13,(V-G['col'])@nz(G['tes']-G['col']))*(z>.08);h=ss(.075,.150,(V-G['col'])@nz(G['tes']-G['col']))*(z>.08);T*=(1-c)[:,None];T[:,2]=c*(1-h);T[:,3]=c*h
    ant=z>-.03;ax=np.abs(x);co=np.where(ant,ss(.335,.245,y)*np.maximum(ss(.030,.085,ax),ss(.290,.250,y)*ss(.004,.022,ax)),ss(.375,.265,y)*ss(.008,.040,ax));i=np.arange(n)
    g1=ss(.250,.200,y);p1=ss(.112,.080,y);kn=ss(.030,-.030,(V-G['gin']*A(1,1,1))@nz(A(0,.5,1.)));k1=ss(.262,.215,y-.25*(z+.17));k2=ss(.150,.108,y);U=T*(1-co)[:,None]
    U[i,np.where(L,7,9)]+=np.where(ant,co*(1-g1),0);U[i,np.where(L,8,10)]+=np.where(ant,co*g1*(1-p1),0);U[i,np.where(L,17,18)]+=np.where(ant,co*g1*p1,0)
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

# ---- pose: articolazioni vere del cane (26/12). Davanti: scapola che scorre, spalla, gomito, polso. Dietro: anca, ginocchio e garretto, che si piegano sempre insieme (come nei cani veri)
LG={k:float(np.linalg.norm(G[a]-G[b])) for k,a,b in(('om','spa','gom'),('av','gom','car'),('pa','car','zaA'),('fe','anc','gin'),('ti','gin','gar'),('me','gar','zaP'))}
def angolo(a,b,c):u,v=nz(a-b),nz(c-b);return float(np.degrees(np.arccos(np.clip(u@v,-1,1))))
R0A=dict(gomito=angolo(G['spa'],G['gom'],G['car']),polso=angolo(G['gom'],G['car'],G['zaA']),ginocchio=angolo(G['anc'],G['gin'],G['gar']),garretto=angolo(G['gin'],G['gar'],G['zaP']))
LIMITI=dict(gomito=(38,165),polso=(70,181),ginocchio=(38,165),garretto=(38,172))
F0=dict(y=0.,dx=0.,dz=0.,bec=0.,roll=0.,schiena=0.,testa=[0,0,0],coda=[0,0,0],ore=[0,0],aS=[.075,.030,.130],aD=[-.075,.030,.130],pS=[.080,.030,-.256],pD=[-.080,.030,-.256],fS=0.,fD=0.,mS=None,mD=None,gomito=None)
def _passo(c,x,z0,amp,alt,app,picco=.42):
    c=c%1
    if c<app:u=c/app;return [x,.030,z0+amp*(1-2*u)],0.
    q=(c-app)/(1-app);m=-2*amp/app*(1-app);z=(2*q**3-3*q*q+1)*(-amp)+(q**3-2*q*q+q)*m+(-2*q**3+3*q*q)*amp+(q**3-q*q)*m
    e=np.log(.5)/np.log(picco);s_=float(np.sin(np.pi*q**e));return [x,.030+alt*s_**1.3,z0+z],float(np.sin(np.pi*min(1,q/.86)**.80))
TROTTO=dict(amp=.092,app=.46);GALOPPO=dict(amp=.118,app=.24)
def fermo_c(k):
    w=sin(k*4);g=sin(k)+.35*sin(2*k+.13);i=max(0.,sin(k*1.-.30))**2;return dict(F0,y=-.004+.003*sin(k*3),dx=.007*sin(k),roll=1.2*sin(k),testa=[-2+3*sin(2*k),13*g,11*i-3*sin(2*k)],coda=[4+6*sin(k),30*w*(.55+.45*cos(k)),0],ore=[4*sin(3*k)+7*i,4*sin(3*k+.2)])
def trotta(k):
    v=np.cos(4*np.pi*(k-.48));b=dict(F0,y=-.014+.011*v,roll=2.0*sin(k-.11),bec=-1.+.8*v,schiena=1.5*v,testa=[-3-2.*v,3*sin(k),2*sin(k)],coda=[12+4*v,18*sin(k),0],ore=[7*np.cos(4*np.pi*(k-.60)),7*np.cos(4*np.pi*(k-.58))])
    for n,c,x,z,h in(('aS',k,.062,.128,.060),('pD',k+.02,-.066,-.236,.045),('aD',k+.5,-.062,.128,.060),('pS',k+.52,.066,-.236,.045)):
        b[n],f=_passo(c,x,z,TROTTO['amp'],h,TROTTO['app'])
        if n[0]=='a':b['f'+n[1]]=62*f
    return b
def galoppa(k):
    c=lambda f:float(np.cos(2*np.pi*(k-f)));r=c(.93);vo=.5*float(np.cos(4*np.pi*(k-.36)))+.5*c(.40)
    b=dict(F0,y=-.006+.024*vo,bec=-7*c(.13),schiena=15*r,testa=[-2+7*c(.13),0,2*c(.3)],coda=[-10-18*c(.30),6*c(.1),0],ore=[-12+24*c(.62),-12+24*c(.65)])
    for n,d,x,z,h,pk in(('pS',.0,.060,-.205,.060,.42),('pD',.08,-.060,-.205,.060,.42),('aS',.42,.052,.150,.085,.45),('aD',.53,-.052,.150,.085,.45)):
        b[n],f=_passo(k-d,x,z,GALOPPO['amp'],h,GALOPPO['app'],pk)
        if n[0]=='a':b['f'+n[1]]=58*f
    return b
def pipi(k):
    t=sin(k*6)*1.2;return dict(F0,dx=-.026,roll=-6,y=-.004,testa=[-10,-30+7*sin(k),5],coda=[24,8*sin(k*2),0],ore=[4,4],pS=[.190,.205+.003*t,-.215])
def seduto(k):
    """seduto: sedere a terra, garretti appoggiati, zampe davanti dritte sotto le spalle"""
    w=sin(k*4);i=max(0.,sin(k-.2))**2;return dict(F0,y=-.136+.002*sin(k*3),dz=-.010,bec=-34,schiena=-14+1.2*sin(k*3),testa=[8+3*sin(k),12*sin(k),16*i-4],coda=[62,30*w,0],aS=[.058,.030,.098],aD=[-.058,.030,.098],pS=[.098,.034,-.085],pD=[-.098,.034,-.085],mS=88.,mD=88.,ore=[3*w+8*i,3*w])
def gioca(k):
    """inchino: gomiti e avambracci a terra, sedere in alto, coda che sventola; ogni tanto un saltello davanti"""
    b=max(0.,sin(2*k))**2;t=sin(k);return dict(F0,y=-.052+.012*b,dz=-.030,bec=34-2*b,schiena=9,roll=1.5*t,testa=[-30-3*b,13*t,11*t],coda=[-22+8*b,46*sin(k*4),0],aS=[.080,.016+.022*b,.290],aD=[-.080,.016+.022*b,.280],pS=[.084,.030,-.256],pD=[-.084,.030,-.256],gomito=A(0,-1.,-.35),ore=[8+8*b,8+7*b])
def annusa(k):return dict(F0,bec=9,y=-.018+.002*sin(6*k),testa=[44+3*sin(k*6),16*sin(k),4*sin(k)],coda=[-6,20*sin(k*3),0],ore=[-14+3*sin(6*k),-14+3*sin(6*k+.1)],aS=[.076,.030,.150],aD=[-.076,.030,.112])
MOSSE=dict(fermo=(12,fermo_c),trotta=(12,trotta),galoppa=(16,galoppa),pipi=(8,pipi),seduto=(12,seduto),gioca=(12,gioca),annusa=(8,annusa))
def due(a,t,l1,l2,pol,lim):
    """gamba a due ossa con l'angolo in mezzo sempre dentro i limiti"""
    d=t-a;L=float(np.linalg.norm(d));u=d/(L+1e-9);f=lambda g:float(np.sqrt(l1*l1+l2*l2-2*l1*l2*np.cos(np.radians(g))));L=min(max(L,f(lim[0])),f(lim[1]));t=a+u*L;x=(l1*l1-l2*l2+L*L)/(2*L);h=np.sqrt(max(l1*l1-x*x,0));p=nz(pol-u*(pol@u));return a+u*x+p*h,t
def ossa_cane(p,pos=(0,0,0),yaw=0.,scala=1.,angoli=None):
    p={**F0,**p};Y=ry(np.radians(yaw));R0=Y@rz(np.radians(p['roll']))@rx(np.radians(p['bec']));c=A(0,.40,-.06);base=np.array(pos,float)
    def W(q):return R0@(q-c)+Y@A(p['dx'],0,p['dz'])+c*A(0,1,0)+Y@(c*A(1,0,1))+A(0,p['y'],0)
    M=np.zeros((19,3,4));s=np.radians(p['schiena'])*.5
    def metti(i,R,rip,po):M[i,:,:3]=R*scala;M[i,:,3]=base+scala*(po-R@rip)
    me=A(0,.42,-.05);Rb=R0@rx(-s);Rt=R0@rx(s);pm=W(me);metti(0,Rb,me,pm);metti(1,Rt,me,pm);B=lambda q:pm+Rb@(q-me);T=lambda q:pm+Rt@(q-me)
    te=np.array(p['testa'],float);Rh=Y@rz(np.radians(p['roll']*.3))@rx(np.radians(p['bec']*.25))@rot(te);Rn=.5*(Rt+Rh);u_,_,v_=np.linalg.svd(Rn);Rn=u_@v_
    col=T(G['col']);metti(2,Rn,G['col'],col);tes=col+Rn@(G['tes']-G['col']);metti(3,Rh,G['tes'],tes)
    for i,sg in((4,1),(5,-1)):q=G['ore']*A(sg,1,1);o=float(p['ore'][i-4]);metti(i,Rh@rx(np.radians(-o*.8))@rz(np.radians(sg*abs(o)*.5)),q,tes+Rh@(q-G['tes']))
    cd=np.array(p['coda'],float);metti(6,Rb@ry(np.radians(cd[1]))@rx(np.radians(-cd[0]))@rz(np.radians(cd[1]*.5)),G['coda'],B(G['coda']))
    lato=Y@A(1,0,0)
    for k,(n,sg) in enumerate((('S',1),('D',-1))):
        m=A(sg,1,1);ri=lambda a,b:tela((G[b]-G[a])*m,A(0,0,1.))
        # davanti
        t=Y@np.array(p['a'+n],float);t0=Y@np.array(F0['a'+n]);a=T(G['spa']*m);da=(t-t0)@(Y@A(0,0,1));a=a+Y@A(0,0,1)*np.clip(da*.28,-.030,.034)-A(0,1,0)*min(.012,abs(da)*.08)      # la scapola accompagna il passo
        pen=np.degrees(np.arctan2((a-t)@(Y@A(0,0,1)),a[1]-t[1]))   # quanto e' inclinata la zampa
        th=np.radians(-15.3+.35*pen+p['f'+n]*1.0) if p['gomito'] is None else np.radians(-22);d=Y@A(0,np.cos(th),np.sin(th));car=t+d*LG['pa']   # dal piede al polso; piegandosi il piede va dietro
        if p['gomito'] is None and p['f'+n]:car=t+(Y@A(0,np.cos(np.radians(-15.3+.35*pen))*np.cos(np.radians(p['f'+n]))+.0,np.sin(np.radians(-15.3+.35*pen))*np.cos(np.radians(p['f'+n]))+np.sin(np.radians(p['f'+n]))))*LG['pa']
        pol=(Rt@A(0,0,-1.) if p['gomito'] is None else Y@p['gomito'])+Rt@A(sg*.05,0,0);e,w=due(a,car,LG['om'],LG['av'],pol,LIMITI['gomito']);t=w+nz(t-car)*LG['pa'];z=Rt@A(0,0,1.) if p['gomito'] is None else Y@A(0,1.,.2)
        fr=lambda v,q:np.stack([np.cross(nz(v),nz(q-nz(v)*(q@nz(v)))),nz(v),nz(q-nz(v)*(q@nz(v)))],1)
        metti(7+2*k,fr(e-a,z)@ri('spa','gom').T,G['spa']*m,a);metti(8+2*k,fr(w-e,z)@ri('gom','car').T,G['gom']*m,e);metti(17+k,fr(t-w,z if p['gomito'] is None else Y@A(0,.3,1.))@ri('car','zaA').T,G['car']*m,w)
        if angoli is not None:angoli.setdefault('gomito',[]).append(angolo(a,e,w));angoli.setdefault('polso',[]).append(angolo(e,w,t))
        # dietro: si cerca l'inclinazione del garretto che lo fa piegare insieme al ginocchio
        t=Y@np.array(p['p'+n],float);a=B(G['anc']*m);best=None;pol=Rb@A(sg*.10,0,1.)
        for g in ([p['m'+n]] if p['m'+n] is not None else np.arange(-46,88,1.5)):
            d=Y@A(0,np.cos(np.radians(g)),-np.sin(np.radians(g)));ga=t+d*LG['me'];e,g_=due(a,ga,LG['fe'],LG['ti'],pol,LIMITI['ginocchio']);S=angolo(a,e,g_);K=angolo(e,g_,g_+t-ga);er=abs((K-R0A['garretto'])-.95*(S-R0A['ginocchio']))+300*np.linalg.norm(g_-ga)+.03*abs(g-17)+(50 if not LIMITI['garretto'][0]<=K<=LIMITI['garretto'][1] else 0)
            if best is None or er<best[0]:best=(er,e,g_,t+g_-ga,S,K)
        _,e,g_,t,S,K=best;z=Rb@A(0,0,1.)
        metti(11+3*k,fr(e-a,z)@ri('anc','gin').T,G['anc']*m,a);metti(12+3*k,fr(g_-e,z)@ri('gin','gar').T,G['gin']*m,e);metti(13+3*k,fr(t-g_,Y@A(0,.2,1.))@ri('gar','zaP').T,G['gar']*m,g_)
        if angoli is not None:angoli.setdefault('ginocchio',[]).append(S);angoli.setdefault('garretto',[]).append(K)
    return M.astype(np.float32)
def berretto(b,j,sc):
    q=[q for q in json.load(open(j)) if q['nome']=='cappello'][0];B=open(b,'rb').read();z=np.frombuffer(B,np.dtype([('p','<f4',3),('n','i1',4),('b','u1',4),('w','u1',4)]),q['v'],q['ov']);t=G['tes']
    return t+(z['p'].astype(float)-t)/sc,z['n'][:,:3]/127.,np.frombuffer(B,'<u4',q['t']*3,q['oi']).reshape(-1,3).astype(int),z['n'][:,3]/127.
def controlla():
    print('riposo',{k:round(v) for k,v in R0A.items()})
    for n,(_,f) in MOSSE.items():
        a={};[ossa_cane(f(i/32),angoli=a) for i in range(32)];print(n,{k:(round(min(v)),round(max(v))) for k,v in a.items()},'FUORI' if any(min(v)<LIMITI[k][0]-1 or max(v)>LIMITI[k][1]+1 for k,v in a.items()) else 'ok')
def pose_cane(D):
    O=[];J=[]
    for n,(N,f) in MOSSE.items():
        J.append(dict(n='c_'+n,da=len(O),q=32,c=1))
        for i in range(32):O.append(ossa_cane(f(i/32)))
    open(D+'cane_pose.bin','wb').write(np.stack(O).astype('<f4').tobytes());json.dump(J,open(D+'cane_pose.json','w'))
if __name__=='__main__':
    import shutil;D='/home/claude/at/k83/';controlla();pose_cane(D);maglia_cane(.0135,berretto('cane_mv.bin','cane_mv.json',1.27))
    for e in('bin','json'):shutil.move('cane0.'+e,D+'cane.'+e)
