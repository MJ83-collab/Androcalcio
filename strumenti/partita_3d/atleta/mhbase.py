"""Corpo intero di MakeHuman (CC0) portato sullo scheletro del gioco. Un'unica pelle continua: testa, collo, spalle, braccia, mani, gambe e piedi.
Solo dati (modello, forme, pesi): il programma MakeHuman (AGPL) non si usa e non entra nell'app."""
import json,gzip,numpy as np,os
MH='/home/claude/mh/src/makehuman/data/';MP='/home/claude/mh/mpfb/src/mpfb/data/'
A=lambda *a:np.array(a,float)
O=dict(bacino=A(0,.985,0),vita=A(0,1.085,0),petto=A(0,1.30,-.005),collo=A(0,1.538,-.018),testa=A(0,1.640,-.004),spalla=A(.200,1.440,-.008),anca=A(.092,.955,0),ginocchio=A(.098,.512,.004),caviglia=A(.10,.082,-.018))
_a=np.radians(38);O['gomito']=O['spalla']+A(np.sin(_a),-np.cos(_a),0)*.285;_b=np.radians(35);O['polso']=O['gomito']+A(np.sin(_b),-np.cos(_b),.0)*.255
nz=lambda a:a/(np.linalg.norm(a,axis=-1,keepdims=True)+1e-12)
V0=[];UV=[];F={};FU={};g=None
for r in open(MH+'3dobjs/base.obj'):
    if r[:2]=='v ':V0.append([float(x) for x in r.split()[1:4]])
    elif r[:3]=='vt ':UV.append([float(x) for x in r.split()[1:3]])
    elif r[:2]=='g ':g=r.split()[1]
    elif r[:2]=='f ':
        q=[x.split('/') for x in r.split()[1:]];F.setdefault(g,[]).append([int(x[0])-1 for x in q]);FU.setdefault(g,[]).append([int(x[1])-1 for x in q])
V0=np.array(V0);UV=np.array(UV);NB=max(max(f) for f in F['body'])+1
_t={}
def forma(V,nome,k=1.):
    """aggiunge una forma MakeHuman (percorso senza .target)"""
    if nome not in _t:
        i,d=[],[]
        for r in open(MH+'targets/'+nome+'.target'):
            if r[0]!='#' and r.strip():p=r.split();i.append(int(p[0]));d.append([float(x) for x in p[1:4]])
        _t[nome]=(np.array(i,int),np.array(d).reshape(-1,3))
    i,d=_t[nome];V[i]+=d*k
def uomo(etnia=(1,0,0),muscoli=.45,extra=()):
    """etnia: caucasica, africana, asiatica (somma 1)"""
    V=V0.copy()
    for n,k in zip(('caucasian','african','asian'),etnia):
        if k:forma(V,f'macrodetails/{n}-male-young',k)
    for n,k in(('averagemuscle',1-muscoli),('maxmuscle',muscoli)):
        forma(V,f'macrodetails/universal-male-young-{n}-averageweight',k);forma(V,f'macrodetails/proportions/male-young-{n}-averageweight-idealproportions',k*.55)
    for n,k in extra:forma(V,n,k)
    return V
SK=json.load(open(MH+'rigs/default.mhskel'));PW=json.load(open(MH+'rigs/default_weights.mhw'))['weights']
def giunto(V,osso,capo='head'):return V[SK['joints'][SK['bones'][osso][capo]]].mean(0)
# 163 ossa di MakeHuman -> 17 del gioco
def gruppo(n):
    s=1 if n.endswith('.R') else 0;b=n.split('.')[0]
    if b in('root','pelvis','spine05'):return 0
    if b in('spine04','spine03'):return 1
    if b in('spine02','spine01','breast','clavicle'):return 2
    if b=='shoulder01':return ('spalla',s)
    if b.startswith('neck'):return 3
    if b.startswith('upperarm'):return 5+s
    if b.startswith('lowerarm'):return 7+s
    if b.startswith(('wrist','metacarpal','finger')):return 9+s
    if b.startswith('upperleg'):return 11+s
    if b.startswith('lowerleg'):return 13+s
    if b.startswith(('foot','toe')):return 15+s
    return 4
def pesi17():
    W=np.zeros((len(V0),17))
    for n,l in PW.items():
        i=np.array([x[0] for x in l],int);w=np.array([x[1] for x in l]);q=gruppo(n)
        if isinstance(q,tuple):np.add.at(W,(i,np.full(len(i),2)),w*.55);np.add.at(W,(i,np.full(len(i),5+q[1])),w*.45)
        else:np.add.at(W,(i,np.full(len(i),q)),w)
    s=W.sum(1,keepdims=True);W=np.where(s>0,W/np.maximum(s,1e-9),0);return W
W17=pesi17()
for _k in F:
    if 'eye' in _k:W17[np.unique(np.array(sum(F[_k],[])))]=np.eye(17)[4]
def _rot(a,b):
    a,b=nz(a),nz(b);v=np.cross(a,b);c=a@b;K=np.array([[0,-v[2],v[1]],[v[2],0,-v[0]],[-v[1],v[0],0]]);return np.eye(3)+K+K@K/(1+c)
def _asse(n,a):
    n=nz(n);K=np.array([[0,-n[2],n[1]],[n[2],0,-n[0]],[-n[1],n[0],0]]);return np.eye(3)+np.sin(a)*K+(1-np.cos(a))*K@K
def dita(V,piega=(16,24,18),pollice=(4,10,14)):
    """mano rilassata: le dita si chiudono un po', ognuna con le sue tre falangi (pesi originali)"""
    V=V.copy()
    for lato,s in(('L',1),('R',-1)):
        pl=giunto(V,f'wrist.{lato}');nocche=[giunto(V,f'finger{d}-1.{lato}') for d in(2,3,4,5)];pal=nz(np.cross(nocche[0]-pl,nocche[3]-pl))*s   # normale del dorso/palmo
        for d in(1,2,3,4,5):
            M=np.eye(4);acc=np.zeros_like(V);tot=np.zeros(len(V))
            for f in(1,2,3):
                n=f'finger{d}-{f}.{lato}';c=giunto(V,n);t=giunto(V,n,'tail');dire=nz(t-c);ax=nz(np.cross(dire,pal)) if d>1 else nz(np.cross(dire,nz(nocche[1]-c)))
                g=(pollice if d==1 else piega)[f-1]*(1+.10*(d-3) if d>1 else 1);R=_asse(ax,np.radians(g) if d==1 else np.radians(g)*SEGNO);L=np.eye(4);L[:3,:3]=R;L[:3,3]=c-R@c;M=M@L
                i=np.array([x[0] for x in PW[n]],int);w=np.array([x[1] for x in PW[n]]);q=V[i]@M[:3,:3].T+M[:3,3];acc[i]+=w[:,None]*(q-V[i]);tot[i]+=w
            V+=acc
    return V
SEGNO=1
def adatta(V,scala=None,rif=None):
    """porta il corpo sullo scheletro del gioco: ogni osso ha la sua trasformazione, i pesi originali le fondono (la pelle resta intera)"""
    J={'anca':'upperleg01','ginocchio':'lowerleg01','caviglia':'foot','spalla':'upperarm01','gomito':'lowerarm01','polso':'wrist'}
    X=V;V=V if rif is None else rif;alto=V[:NB,1].max()-V[:NB,1].min();S=1.815/alto if scala is None else scala
    T=np.zeros((17,3,4))
    def metti(i,src,dst,d0=None,d1=None,al=None,s=S):
        """src->dst; d0->d1 direzione; al = allungamento lungo l'asse"""
        R=_rot(d0,d1) if d0 is not None else np.eye(3);E=np.eye(3)*s
        if al is not None:u=nz(d0);E=s*np.eye(3)+(al-s)*np.outer(u,u)
        M=R@E;T[i,:,:3]=M;T[i,:,3]=dst-M@src
    c=lambda n,k='head':giunto(V,n,k)
    an=(c('upperleg01.L')+c('upperleg01.R'))/2;sp=(c('upperarm01.L')+c('upperarm01.R'))/2;co=c('neck01');te=c('head')
    metti(0,an,A(0,.955,0));y0,y1=an[1],sp[1];ay=(O['spalla'][1]-.955)/(y1-y0)
    # tronco: stessa scala di lato, altezza e avanti/indietro raccordate dalle anche alle spalle
    zs=(O['spalla'][2]-S*(sp[2]-an[2]))/(y1-y0);xs=O['spalla'][0]/abs(c('upperarm01.L')[0])
    for i,kx in((0,S),(1,S*.5+xs*.5),(2,xs)):T[i,:,:3]=[[kx,0,0],[0,ay,0],[0,zs,S]];T[i,:,3]=A(0,.955-ay*y0,-S*an[2]-zs*y0)
    pc=T[2,:,:3]@co+T[2,:,3];pt=O['testa'];metti(4,te,A(0,O['testa'][1]+.010,O['testa'][2]),s=S)
    d0,d1=te-co,(T[4,:,:3]@te+T[4,:,3])-pc;metti(3,co,pc,d0,d1,np.linalg.norm(d1)/np.linalg.norm(d0))
    for k,(l,s) in enumerate((('L',1),('R',-1))):
        m=A(s,1,1)
        for i,a,b in((5,'spalla','gomito'),(7,'gomito','polso'),(11,'anca','ginocchio'),(13,'ginocchio','caviglia')):
            p,q=c(J[a]+'.'+l),c(J[b]+'.'+l);P,Q=O[a]*m,O[b]*m;metti(i+k,p,P,q-p,Q-P,np.linalg.norm(Q-P)/np.linalg.norm(q-p))
        p=c('wrist.'+l);metti(9+k,p,O['polso']*m,c('finger3-1.'+l)-p,(O['polso']-O['gomito'])*m)
        p=c('foot.'+l);t=c('toe1-1.'+l)*.0+(c('toe2-1.'+l)+c('toe3-1.'+l))/2-p;t[1]=0;metti(15+k,p,O['caviglia']*m,nz(t),nz(A(s*.07,0,1)))
    P=np.einsum('vk,kij,vj->vi',W17,T,np.c_[X,np.ones(len(X))])
    fermi=W17.sum(1)<.5;P[fermi]=0
    # la pianta tocca terra
    for k in(0,1):
        m=(W17[:,15+k]>.9);P[m,1]-=0
    return P,S
def tri(q):return np.array([(f[0],f[i],f[i+1]) for f in q for i in range(1,len(f)-1)])
CORPO=tri(F['body']);OCCHI=tri(F['helper-l-eye']+F['helper-r-eye'])
def zona(n):
    d=json.load(gzip.open(MP+f'uv_layers/{n}.json.gz'));return [int(k) for k in d]
FMT=np.dtype([('p','<f4',3),('n','i1',4),('b','u1',4),('w','u1',4),('r','<i2',4)])   # r = posizione sul volto di base (1/16384 m, testa da 1.6): li' si dipingono viso e attaccatura
def normali(P,T):
    c=np.cross(P[T[:,1]]-P[T[:,0]],P[T[:,2]]-P[T[:,0]]);N=np.zeros_like(P)
    for k in range(3):np.add.at(N,T[:,k],c)
    return nz(N)
def pacco(P,N,T,W,ao=None,rb=None):
    o=np.argsort(-W,1)[:,:4];w=np.take_along_axis(W,o,1);w=w/np.maximum(w.sum(1,keepdims=True),1e-9);w8=np.round(w*255).astype(int);w8[:,0]+=255-w8.sum(1)
    z=np.zeros(len(P),FMT);z['p']=P;z['n'][:,:3]=np.round(np.clip(N,-1,1)*127);z['n'][:,3]=np.round(127*(np.ones(len(P)) if ao is None else np.clip(ao,0,1)));z['b']=o;z['w']=w8.astype(np.uint8);q=P if rb is None else rb;z['r'][:,:3]=np.round((q-A(0,1.,0))*16384);return z,T
def scrivi(R,cart,nome='corpo1'):
    J=[];B=b''
    for n,(z,T) in R.items():
        j=dict(nome=n,v=len(z),t=len(T),ov=len(B));B+=z.tobytes();j['oi']=len(B);B+=np.asarray(T,'<u4').tobytes();J.append(j)
    open(f'{cart}/{nome}.bin','wb').write(B);json.dump(J,open(f'{cart}/{nome}.json','w'));return sum(j['v'] for j in J),sum(j['t'] for j in J),len(B)
