"""Corpo del calciatore: superfici implicite -> maglie di triangoli con pesi delle ossa. Tutto originale."""
import numpy as np, numba as nb, struct, json, sys
from skimage.measure import marching_cubes
A=lambda *a:np.array(a,np.float64)
O=dict(bacino=A(0,.985,0),vita=A(0,1.085,0),petto=A(0,1.30,-.005),collo=A(0,1.512,-.018),testa=A(0,1.60,-.004),
 spalla=A(.182,1.452,-.012),anca=A(.092,.955,0),ginocchio=A(.098,.512,.004),caviglia=A(.10,.082,-.018))
_a=np.radians(38);O['gomito']=O['spalla']+A(np.sin(_a),-np.cos(_a),0)*.285;_b=np.radians(35);O['polso']=O['gomito']+A(np.sin(_b),-np.cos(_b),.0)*.255
# --- primitive: coni arrotondati, ellissoidi, sezioni ("loft")
@nb.njit(cache=True,fastmath=True)
def smin(a,b,k):
    if k<=0:return min(a,b)
    h=max(k-abs(a-b),0.)/k;return min(a,b)-h*h*k*.25
@nb.njit(cache=True,fastmath=True)
def cono(p,q):
    bx,by,bz=q[3]-q[0],q[4]-q[1],q[5]-q[2];px,py,pz=p[0]-q[0],p[1]-q[1],p[2]-q[2];l=bx*bx+by*by+bz*bz+1e-12;t=(px*bx+py*by+pz*bz)/l;t=min(1.,max(0.,t));dx,dy,dz=px-bx*t,py-by*t,pz-bz*t
    return np.sqrt(dx*dx+dy*dy+dz*dz)-(q[6]+(q[7]-q[6])*t)
@nb.njit(cache=True,fastmath=True)
def ell(p,q):   # centro, raggi, rotazione attorno a x e z
    x,y,z=p[0]-q[0],p[1]-q[1],p[2]-q[2];c,s=np.cos(q[6]),np.sin(q[6]);y,z=y*c+z*s,-y*s+z*c;c,s=np.cos(q[7]),np.sin(q[7]);x,y=x*c+y*s,-x*s+y*c
    e=np.sqrt((x/q[3])**2+(y/q[4])**2+(z/q[5])**2);f=np.sqrt((x/q[3]**2)**2+(y/q[4]**2)**2+(z/q[5]**2)**2);return e*(e-1)/f if f>1e-6 else -min(q[3],q[4],q[5])
@nb.njit(cache=True,fastmath=True)
def loft(p,a,b,T,esp):
    """T: righe t,rx,rz,ox,oz; asse a->b; z = avanti; esp = esponente della sezione"""
    ux,uy,uz=b[0]-a[0],b[1]-a[1],b[2]-a[2];L=np.sqrt(ux*ux+uy*uy+uz*uz);ux/=L;uy/=L;uz/=L
    fx,fy,fz=-uz*ux,-uz*uy,1-uz*uz;n=np.sqrt(fx*fx+fy*fy+fz*fz);fx/=n;fy/=n;fz/=n;sx,sy,sz=uy*fz-uz*fy,uz*fx-ux*fz,ux*fy-uy*fx
    dx,dy,dz=p[0]-a[0],p[1]-a[1],p[2]-a[2];h=(dx*ux+dy*uy+dz*uz);t=h/L;s=dx*sx+dy*sy+dz*sz;w=dx*fx+dy*fy+dz*fz
    tt=min(T[-1,0],max(T[0,0],t));i=0
    while i<T.shape[0]-2 and tt>T[i+1,0]:i+=1
    k=(tt-T[i,0])/(T[i+1,0]-T[i,0]);n_=T.shape[0];r=np.zeros(4)
    for c in range(4):
        y0=T[max(0,i-1),c+1];y1=T[i,c+1];y2=T[i+1,c+1];y3=T[min(n_-1,i+2),c+1];r[c]=y1+.5*k*(y2-y0+k*(2*y0-5*y1+4*y2-y3+k*(3*(y1-y2)+y3-y0)))
    rx,rz=r[0],r[1];s-=r[2];w-=r[3];e=((abs(s)/rx)**esp+(abs(w)/rz)**esp)**(1/esp);d=(e-1)*min(rx,rz)*(1. if e<1 else (np.sqrt(s*s+w*w)/(e*min(rx,rz)+1e-9))*.5+.5)
    o=max(T[0,0]-t,t-T[-1,0])*L
    return d if o<=0 else (np.sqrt(max(d,0)**2+o*o) if d>0 else o)
class Forma:
    def __init__(s):s.v=[]
    def c(s,a,b,ra,rb,k=.02,op=1):s.v.append(('c',np.array([*a,*b,ra,rb],float),k,op));return s
    def e(s,c,r,k=.02,op=1,rx=0,rz=0):s.v.append(('e',np.array([*c,*r,rx,rz],float),k,op));return s
    def l(s,a,b,T,k=.02,op=1,esp=2.):
        T=np.array([list(r)+[0]*(5-len(r)) for r in T],float);s.v.append(('l',(np.array(a,float),np.array(b,float),T,esp),k,op));return s
    def __call__(s,P):
        d=np.full(len(P),1e3)
        for t,q,k,op in s.v:
            f=_c(P,q) if t=='c' else _e(P,q) if t=='e' else _l(P,*q)
            d=_u(d,f,k,op)
        return d
@nb.njit(parallel=True,cache=True)
def _c(P,q):
    r=np.empty(len(P))
    for i in nb.prange(len(P)):r[i]=cono(P[i],q)
    return r
@nb.njit(parallel=True,cache=True)
def _e(P,q):
    r=np.empty(len(P))
    for i in nb.prange(len(P)):r[i]=ell(P[i],q)
    return r
@nb.njit(parallel=True,cache=True)
def _l(P,a,b,T,esp):
    r=np.empty(len(P))
    for i in nb.prange(len(P)):r[i]=loft(P[i],a,b,T,esp)
    return r
@nb.njit(parallel=True,cache=True)
def _u(d,f,k,op):
    r=np.empty(len(d))
    for i in nb.prange(len(d)):r[i]=smin(d[i],f[i],k) if op>0 else -smin(-d[i],f[i],k)
    return r
def sym(P):Q=P.copy();Q[:,0]=np.sqrt(Q[:,0]**2+1e-7);return Q
# ---------------- pelle
H=O['testa']+A(0,.095,.016)   # centro della testa
def testa():
    f=Forma();h=lambda x,y,z:H+A(x,y,z)
    f.e(h(0,.030,-.020),(.0755,.086,.097),0).e(h(0,-.022,.018),(.066,.085,.070),.05)
    f.c(h(.054,-.052,-.006),h(.020,-.100,.052),.020,.017,.03).e(h(0,-.103,.060),(.022,.016,.018),.022)
    f.e(h(.046,-.022,.052),(.021,.017,.022),.025)                                   # zigomi
    f.c(h(.010,.027,.0795),h(.044,.029,.062),.0105,.0095,.020)                       # arcata
    f.e(h(.0325,.006,.092),(.0185,.0125,.017),.016,-1)                               # orbite
    f.e(h(.0320,.0045,.0635),(.0155,.0125,.0140),.004)                               # palpebre
    f.c(h(0,.022,.080),h(0,-.022,.0985),.0070,.0098,.012).e(h(0,-.0255,.1015),(.0105,.0095,.0105),.007).e(h(.0115,-.029,.090),(.0068,.0070,.0095),.006) # naso
    f.e(h(.0062,-.0365,.0965),(.0036,.0030,.0050),.004,-1)
    f.e(h(0,-.060,.066),(.032,.022,.022),.02)                                         # bocca
    f.c(h(.003,-.0535,.0868),h(.0215,-.0595,.0745),.0056,.0030,.005).c(h(0,-.0665,.0850),h(.0185,-.0615,.0750),.0064,.0032,.005)
    pass
    f.e(h(.0765,-.004,-.012),(.0085,.0305,.0180),.008,1,-.18).e(h(.0850,.000,-.008),(.0055,.0190,.0095),.006,-1,-.18)
    return f
def collo(f):
    f.l(O['collo']-A(0,.06,.0),H+A(0,-.07,-.022),[(0,.070,.066),(.45,.060,.060),(1,.057,.062)],.03)
    f.c(H+A(.052,-.045,-.03),A(.022,1.500,.040),.014,.010,.025)
    f.c(A(0,1.535,.045),A(0,1.570,.052),.010,.008,.02);f.c(A(.030,1.545,-.035),A(.075,1.488,-.025),.040,.030,.05);return f
def braccia(f):
    s,g,p=O['spalla'],O['gomito'],O['polso']
    f.l(s,g,[(-.1,.050,.054),(.2,.056,.060),(.45,.047,.054,0,.003),(.75,.040,.044,0,.002),(.93,.0370,.0380),(1.06,.0340,.0345)],.05)
    f.l(g,p,[(-.06,.0345,.0350),(.05,.0385,.0390),(.22,.0425,.0430,.003,.004),(.5,.0365,.0365,.002,.002),(.8,.0270,.0235),(.95,.0265,.0195),(1.03,.0235,.0175)],.007)
    d=(p-g)/np.linalg.norm(p-g);n=A(-np.cos(_b),-np.sin(_b),0);z=A(0,0,1)      # n = verso il corpo (palmo)
    q=lambda a,b,c:p+d*a+n*b+z*c
    f.l(q(-.01,0,0),q(.090,.004,0),[(0,.0165,.0245),(.4,.0170,.0355,0,.002),(.85,.0145,.0400),(1,.0125,.0385)],.012,1,2.4)
    f.e(q(.040,.012,.026),(.014,.027,.016),.012)
    for i,(c,l,r) in enumerate(((.029,.072,.0088),(.0095,.080,.0092),(-.0100,.074,.0088),(-.0285,.058,.0078))):
        a=q(.084,.004,c);b=q(.084+l*.48,.010,c*1.10);e=q(.084+l*.78,.026,c*1.10);h=q(.084+l*.94,.045,c*1.05);f.c(a,b,r*1.06,r,.006).c(b,e,r,r*.93,.003).c(e,h,r*.93,r*.80,.003)
    a=q(.022,.012,.030);b=q(.058,.024,.052);e=q(.088,.034,.056);f.c(a,b,.0135,.0108,.012).c(b,e,.0108,.0088,.004)
    return f
TS=[(-.05,.050,.053),(.04,.0545,.0575),(.10,.0545,.0575,0,.002),(.30,.0585,.0620,.001,-.013),(.5,.0490,.0545,0,-.012),(.75,.0345,.0400,0,-.004),(.92,.0300,.0360),(1,.032,.038)]
def gambe(f):
    a,g,c=O['anca'],O['ginocchio'],O['caviglia']
    f.l(a,g,[(0,.088,.098),(.25,.088,.097,0,.004),(.5,.079,.087,0,.007),(.75,.066,.071,0,.005),(.90,.0575,.0605,0,.002),(1.03,.0520,.0550)],.03)
    f.l(g,c,TS,.012);f.e(g+A(0,.005,.043),(.024,.030,.017),.03);f.e(g+A(.018,.085,.040),(.020,.038,.020),.03).e(g+A(-.030,.065,.035),(.022,.034,.022),.03);return f
def pelle():return gambe(braccia(collo(testa())))
# ---------------- divisa
def maglia(cavo=True):
    f=Forma();T=[(.840,.198,.156,0,.004),(.90,.193,.150,0,.004),(1.00,.181,.137,0,.004),(1.10,.172,.126,0,.004),(1.20,.173,.123,0,.003),(1.31,.184,.126,0,.002),(1.39,.178,.118,0,-.004),(1.45,.146,.098,0,-.010),(1.490,.102,.082,0,-.016),(1.525,.072,.071,0,-.014)]
    f.l((0,0,0),(0,1,0),T,0,1,2.35);f.c((.055,1.488,-.018),(.172,1.440,-.012),.046,.060,.06)
    f.e((.080,1.335,.070),(.085,.065,.045),.05)     # pettorali
    s,g=O['spalla'],O['gomito'];f.l(s,g,[(.06,.050,.058),(.20,.066,.073),(.38,.071,.077),(.68,.077,.083)],.075)
    if not cavo:return f
    f.l(s,g,[(.54,.050,.056),(.60,.062,.068),(.80,.070,.075)],.006,-1);f.l((0,0,0),(0,1,0),[(.78,.188,.146,0,.004),(.895,.183,.140,0,.004),(.92,.150,.11,0,.004)],.006,-1,2.35)
    f.l((0,1.455,-.012),(0,1.58,.0),[(0,.050,.050),(1,.070,.070)],.004,-1);return f
def colletto():
    f=Forma();n=26
    for i in range(n):
        a,b=[2*np.pi*(i+j)/n for j in(0,1)];q=lambda t:A(np.sin(t)*.0725,1.5165-.022*max(0,np.cos(t))**2,-.014+np.cos(t)*.0725);f.c(q(a),q(b),.0072,.0072,.004)
    return f
def pantaloncini(cavo=True):
    f=Forma();f.l((0,0,0),(0,1,0),[(.80,.170,.132,0,.002),(.86,.170,.132,0,.002),(.95,.154,.116,0,.002),(1.04,.140,.100)],0,1,2.35)
    a,g=O['anca'],O['ginocchio'];b=g+A(.012,0,.004);f.l(a,b,[(.02,.066,.105),(.12,.080,.118),(.3,.099,.124,.004,.004),(.6,.110,.122,.010,.006),(.80,.113,.123,.012,.007)],.035,1,2.2)
    f.e((0,.640,0),(.012,.070,.16),.015,-1)
    if cavo:f.l(a,b,[(.62,.080,.090,.010,.006),(.69,.100,.110,.011,.006),(.95,.103,.113,.012,.007)],.006,-1,2.2)
    return f
def calze():
    g,c=O['ginocchio'],O['caviglia'];T=[(t,a+.0045,b+.0045,*r) for t,a,b,*r in TS];T=[(.10,.0592,.0622,0,.002)]+[r for r in T if r[0]>.12]+[(1.08,.036,.042)]
    return Forma().l(g,c,T,0).l(g,c,[(.095,.0625,.0655,0,.001),(.165,.0632,.0660,0,-.004)],.006)
def scarpe():
    x=.10;f=Forma();f.e((x,.052,-.030),(.034,.044,.044),0).l((x,.0,-.055),(x+.012,.0,.175),[(0,.028,.030,0,.034),(.25,.034,.040,0,.040),(.55,.043,.034,0,.034),(.8,.045,.026,0,.026),(1,.030,.017,0,.022)],.03)
    f.l(O['caviglia']-A(0,.02,0),O['caviglia']+A(0,.032,0),[(0,.036,.044),(1,.0375,.0435)],.015);f.c((x+.002,.070,.030),(x+.006,.052,.085),.020,.018,.02)
    return f
def suola():
    x=.10;f=Forma();f.l((x,.0,-.060),(x+.012,.0,.172),[(0,.027,.006,0,.012),(.25,.033,.006,0,.013),(.55,.044,.006,0,.011),(.8,.046,.006,0,.011),(1,.028,.006,0,.014)],0)
    for z,w in((-.045,.018),(-.010,.020),(.070,.028),(.105,.030),(.145,.020)):
        for s in(-1,1):f.c((x+.006+s*w,.012,z),(x+.006+s*w,.001,z),.007,.005,.003)
    return f
def onde(P,s,f,seme=0):
    r=np.random.RandomState(seme);o=np.zeros(len(P))
    for i in range(6):k=r.normal(size=3)*f*(1+.5*i);o+=np.sin(P@k+r.rand()*6.28+1.3*np.sin(P@(k[::-1]*.6)))/(1+.5*i)
    return o*s
def capelli(tipo):
    f=Forma();h=lambda x,y,z:H+A(x,y,z);g={'corto':.006,'medio':.015,'afro':.030,'rasato':.0022,'lungo':.016}[tipo]
    f.e(h(0,.032,-.021),(.0765+g*.8,.0875+g,.0975+g*.8),0)
    if tipo=='medio':f.e(h(.010,.100,.045),(.050,.026,.040),.02)
    if tipo=='corto':f.e(h(0,.102,.030),(.045,.018,.045),.02)
    if tipo=='lungo':f.l(h(0,.02,-.06),h(0,-.155,-.075),[(0,.078,.060),(.5,.074,.045),(1,.050,.026)],.03).c(h(.066,.045,.030),h(.080,-.08,-.03),.018,.012,.02)
    # taglio: fronte, tempie, orecchie, nuca
    f.e(h(0,-.030,.120),(.066,.092,.085),.008,-1).e(h(.066,-.035,.060),(.040,.070,.050),.008,-1)
    if tipo!='lungo':f.e(h(0,-.110,-.02),(.12,.075,.11),.010,-1).e(h(.080,-.012,-.008),(.020,.034,.022),.006,-1)
    F=f
    def d(P):
        q=P-H;amp={'corto':.0008,'medio':.0022,'afro':.0030,'rasato':0,'lungo':.0020}[tipo];n=onde(q*A(1,1,.35) if tipo!='afro' else q,amp,170 if tipo!='afro' else 210,3);return F(P)+n
    return d
OSSA=['bacino','vita','petto','collo','testa','brS','brD','avS','avD','maS','maD','coS','coD','gaS','gaD','piS','piD']
ss=lambda a,b,x:(lambda k:k*k*(3-2*k))(np.clip((x-a)/(b-a),0,1))
def pesi(V,pezzo):
    n=len(V);W=np.zeros((n,17));x=np.abs(V[:,0]);y=V[:,1];L=V[:,0]>=0;P=np.stack([x,y,V[:,2]],1)
    if pezzo in('testa','capelli'):k=ss(1.555,1.615,y);k2=ss(1.47,1.55,y);W[:,4]=k;W[:,3]=(1-k)*k2;W[:,2]=(1-k)*(1-k2);return W
    def assi(a,b):u=(b-a)/np.linalg.norm(b-a);return (P-a)@u
    s,g,p=O['spalla'],O['gomito'],O['polso'];lung=assi(s,g)
    if pezzo in('maglia','pelle'):
        u_=(g-s)/np.linalg.norm(g-s);far=np.linalg.norm((P-s)-lung[:,None]*u_,axis=1)
        br=ss(-.045,.085,lung)*ss(.120,.205,x)*(ss(.150,.088,far) if pezzo=='maglia' else 1.);el=ss(-.035,.035,assi(g,p));ma=ss(-.02,.02,assi(p,p+(p-g)))
    else:br=el=ma=np.zeros(n)
    if pezzo=='pelle':alto=y>1.0;alto=alto|(x>.30)
    else:alto=np.full(n,pezzo in('maglia','colletto'))
    # tronco
    a=ss(1.00,1.12,y);b=ss(1.13,1.27,y);c=ss(1.49,1.55,y)*(pezzo!='maglia')
    T=np.zeros((n,17));T[:,0]=1-a;T[:,1]=a*(1-b);T[:,2]=a*b*(1-c);T[:,3]=a*b*c
    if pezzo=='maglia':   # il fondo della maglia segue un po' le cosce
        q=ss(.985,.88,y)*.34;s_=ss(-.05,.05,V[:,0]);T[:,0]*=1-q;T[:,11]=q*s_;T[:,12]=q*(1-s_)
    U=T*(1-br)[:,None]
    for i in range(n) if False else []:pass
    for lato,(ub,av,ma_) in((True,(5,7,9)),(False,(6,8,10))):
        m=L==lato;U[m,ub]+=(br*(1-el))[m];U[m,av]+=(br*el*(1-ma))[m];U[m,ma_]+=(br*el*ma)[m]
    # gambe
    h=O['anca'];G=np.zeros((n,17));co=ss(.985,.84,y) if pezzo=='pantaloncini' else ss(1.0,.90,y);s_=ss(-.022,.022,V[:,0]) if pezzo=='pantaloncini' else L*1.;gi=ss(.555,.468,y);pi=ss(.115,.060,y)*(1 if pezzo in('scarpe','suola') else .6)
    if pezzo in('scarpe','suola'):pi=ss(.135,.095,y)
    G[:,0]=1-co
    for w,(c_,g_,p_) in((s_,(11,13,15)),(1-s_,(12,14,16))):G[:,c_]+=co*w*(1-gi);G[:,g_]+=co*w*gi*(1-pi);G[:,p_]+=co*w*gi*pi
    return np.where(alto[:,None],U,G)
def liscia(W,T,n):
    from scipy.sparse import coo_matrix,diags
    e=np.concatenate([T[:,[0,1]],T[:,[1,2]],T[:,[2,0]]]);e=np.concatenate([e,e[:,::-1]]);M=coo_matrix((np.ones(len(e)),(e[:,0],e[:,1])),shape=(len(W),)*2).tocsr();M.data[:]=1;M=diags(1/np.maximum(np.asarray(M.sum(1)).ravel(),1))@M
    for _ in range(n):W=.4*W+.6*(M@W)
    return W
def estrai(f,lo,hi,passo,pezzo,simm=True):
    lo,hi=np.array(lo,float),np.array(hi,float);n=np.ceil((hi-lo)/passo).astype(int)+1;g=np.stack(np.meshgrid(*[lo[i]+np.arange(n[i])*passo for i in range(3)],indexing='ij'),-1).reshape(-1,3)
    F=(lambda P:f(sym(P))) if simm else f
    d=F(g).reshape(n).astype(np.float32);V,T,_,_=marching_cubes(d,0,spacing=(passo,)*3);V=V+lo
    def grad(P,e):return np.stack([F(P+np.eye(3)[i]*e)-F(P-np.eye(3)[i]*e) for i in range(3)],1)
    for _ in range(2):   # vertici esattamente sulla superficie
        N=grad(V,.0006);m=np.linalg.norm(N,axis=1)[:,None]+1e-9;V=V-np.clip(F(V)[:,None]/(m/.0012),-passo*.3,passo*.3)*N/m
    N=grad(V,max(.0008,passo*.15));N/=np.linalg.norm(N,axis=1)[:,None]+1e-9
    c=np.cross(V[T[:,1]]-V[T[:,0]],V[T[:,2]]-V[T[:,0]]);ar=np.linalg.norm(c,axis=1);T=T[ar>1e-10];c=c[ar>1e-10]
    if (c*N[T[:,0]]).sum()<0:T=T[:,::-1]
    return V,N,T
def compatta(V,N,T,tieni,tutti=False):
    k=tieni[T].all(1) if tutti else tieni[T].any(1);T=T[k];u,i=np.unique(T,return_inverse=True);return V[u],N[u],i.reshape(-1,3)
def ao(V,N,campi):
    a=np.zeros(len(V));w=1.;tot=0
    for r in(.012,.03,.065,.12):
        Q=sym(V+N*r);d=np.min([c(Q) for c in campi],0);a+=w*np.clip((r-d)/r,0,1);tot+=w;w*=.8
    return np.clip(1-a/tot*1.05,0,1)
def tutto(liv):
    """liv 0 = primo piano, 1 = partita"""
    k=[1.,2.1][liv];ma,pa,ca,sc,te=maglia(liv==0),pantaloncini(liv==0),calze(),scarpe(),testa();br=braccia(Forma());ga=gambe(Forma());pe=pelle();R={}
    campi=[pe,ma,pa,ca,sc]
    V,N,T=estrai(collo(testa()),(-.17,1.44,-.15),(.17,1.86,.16),.0040*k,'testa');V,N,T=compatta(V,N,T,(ma(sym(V))>-.008)&(np.abs(V[:,0])<.12));R['testa']=(V,N,T)
    V,N,T=estrai(br,(-.64,.80,-.10),(.64,1.52,.10),.0062*k if liv else .0055,'pelle');V,N,T=compatta(V,N,T,(maglia()(sym(V))>.0005)&((V[:,1]<1.40)|(np.abs(V[:,0])>.27)),True);R['braccia']=(V,N,T)
    V,N,T=estrai(ga,(-.24,.36,-.15),(.24,1.0,.15),.0085*k,'pelle');V,N,T=compatta(V,N,T,(pa(sym(V))>-.004)&(ca(sym(V))>-.003)&(V[:,1]<.80));R['gambe']=(V,N,T)
    R['maglia']=estrai(ma,(-.44,.80,-.19),(.44,1.56,.19),.0170 if liv else .0062,'maglia')
    R['colletto']=estrai(colletto(),(-.09,1.47,-.10),(.09,1.54,.08),.0045*k*(.8 if liv else 1),'colletto')
    R['pantaloncini']=estrai(pa,(-.27,.54,-.19),(.27,1.06,.19),.0170 if liv else .0062,'pantaloncini')
    R['calze']=estrai(ca,(-.19,.03,-.12),(.19,.50,.11),.0080*k*(.85 if liv else 1),'calze')
    R['scarpe']=estrai(sc,(-.19,-.01,-.12),(.19,.16,.22),.0060*k,'scarpe');R['suola']=estrai(suola(),(-.19,-.012,-.12),(.19,.035,.22),.0045*k*(.9 if liv else 1),'suola')
    for t in('corto','medio','afro','rasato','lungo'):R['capelli_'+t]=estrai(capelli(t),(-.14,1.46,-.19),(.14,1.90,.16),.0042*k if t!='rasato' else .0045*k,'capelli',True)
    inizi=[];B=b''
    for n,(V,N,T) in R.items():
        pz={'braccia':'pelle','gambe':'pelle'}.get(n,'capelli' if n.startswith('cap') else n);W=pesi(V,pz);W=liscia(W,T,{'maglia':[60,8],'pantaloncini':[40,5]}.get(n,[8,2])[liv]) if pz!='capelli' else W;o=np.argsort(-W,1)[:,:4];w=np.take_along_axis(W,o,1);w/=w.sum(1,keepdims=True);oc=ao(V,N,campi)
        w8=np.round(w*255).astype(int);w8[:,0]+=255-w8.sum(1);w8=w8.astype(np.uint8);z=np.zeros(len(V),np.dtype([('p','<f4',3),('n','i1',4),('b','u1',4),('w','u1',4)]));z['p']=V;z['n'][:,:3]=np.round(N*127);z['n'][:,3]=np.round(oc*127);z['b']=o;z['w']=w8
        inizi.append(dict(nome=n,v=len(V),t=len(T),ov=len(B)));B+=z.tobytes();inizi[-1]['oi']=len(B);B+=T.astype('<u4').tobytes();print(liv,n,len(V),len(T))
    open(f'corpo{liv}.bin','wb').write(B);json.dump(inizi,open(f'corpo{liv}.json','w'))
if __name__=='__main__':
    for l in(0,1):tutto(l)
