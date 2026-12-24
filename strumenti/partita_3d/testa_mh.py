"""Testa dei calciatori dal modello base di MakeHuman (CC0, settembre 2020), piegata sulle misure della testa di prima:
cosi' occhi, bocca, sopracciglia e barba dipinti dallo shader e le capigliature restano al loro posto.
Uso: python3 testa_mh.py <cartella makehuman/data> <cartella con corpo1.bin e corpo1.json>. Il programma MakeHuman (AGPL) non si usa e non va nell'app."""
import sys,json,numpy as np
sys.path.insert(0,__file__.rsplit('/',1)[0])
from corpo import O,A,H,maglia,sym,pesi,liscia
B,D=sys.argv[1].rstrip('/')+'/',sys.argv[2].rstrip('/')+'/'
V=[];G={};g=None
for r in open(B+'3dobjs/base.obj'):
    if r.startswith('v '):V.append([float(x) for x in r.split()[1:4]])
    elif r.startswith('g '):g=r.split()[1]
    elif r.startswith('f '):
        q=[int(x.split('/')[0])-1 for x in r.split()[1:]]
        for i in range(1,len(q)-1):G.setdefault(g,[]).append((q[0],q[i],q[i+1]))
V=np.array(V)
for t in('caucasian-male-young','universal-male-young-averagemuscle-averageweight'):
    for r in open(B+'targets/macrodetails/'+t+'.target'):
        if r[0]!='#' and r.strip():p=r.split();V[int(p[0])]+=[float(x) for x in p[1:4]]
T=np.concatenate([np.array(G[k]) for k in('body','helper-l-eye','helper-r-eye')])
occhio=np.zeros(len(V),bool);occhio[np.unique(np.concatenate([np.array(G[k]) for k in('helper-l-eye','helper-r-eye')]))]=True
corpo=np.unique(np.array(G['body']))
# --- prima una scala uguale in tutte le direzioni, poi la piega sui punti di riferimento (h = coordinate dal centro della testa)
S=.0975
def base(p):return (p-A(0,8.216,1.465))*S+A(0,.0045,.0765)
def vicino(y,z=None,x=0.,largo=.03):
    """il vertice del profilo (o del fianco) piu' adatto, in decimetri MakeHuman"""
    P=V[corpo];c=P[(np.abs(P[:,1]-y)<.12)&(np.abs(P[:,0]-x)<largo+.06)]
    return c[np.argmax(c[:,2])] if z is None else c[np.argmin(np.abs(c[:,2]-z)+np.abs(c[:,0]-x))]
coppie=[]
def p(src,dst,specchio=False):
    coppie.append((base(src),A(*dst)))
    if specchio:coppie.append((base(src*A(-1,1,1)),A(-dst[0],dst[1],dst[2])))
for s in(1,-1):
    coppie.append((base(A(.293*s,8.216,1.465)),A(.0325*s,.0045,.0765)))
p(A(0,7.805,1.761),(0,-.0265,.1115));p(A(0,8.204,1.537),(0,.010,.0885));p(A(0,8.449,1.563),(0,.040,.0870))
p(A(0,7.585,1.640),(0,-.0530,.0895));p(A(0,7.500,1.575),(0,-.0602,.0850));p(A(0,7.441,1.587),(0,-.0670,.0872))
p(A(0,7.092,1.46),(0,-.106,.0750));p(A(0,8.864,1.461),(0,.082,.068))
# angoli della bocca e mascella
m=vicino(7.50,1.33,.26);p(m,(.0245,-.0600,.0785),True)
P_=V[corpo];f=P_[(np.abs(P_[:,1]-7.45)<.15)&(P_[:,2]>.3)&(P_[:,2]<.9)&(np.abs(P_[:,0])<1.)];p(f[np.argmax(f[:,0])],(.0585,-.050,.000),True)
# cranio: sulle misure dell'ellissoide su cui sono fatte le capigliature
C=A(0,.032,-.021);R=A(.0755,.086,.097);Q=base(V[corpo])
for d,sp in(((0,1,0),0),((0,0,-1),0),((0,.7,-.7),0),((0,.75,.65),0),((1,0,0),1),((.7,.7,0),1),((.7,0,-.7),1),((.55,.6,-.55),1),((0,-.45,-.9),0)):
    d=A(*d)/np.linalg.norm(d);w=Q-C;w=w[(Q[:,1]>-.06)];q=Q[Q[:,1]>-.06];cs=(w@d)/(np.linalg.norm(w,axis=1)+1e-9);vicini=np.where(cs>min(.985,cs.max()-.004))[0]
    i=vicini[np.argmax((w[vicini]**2).sum(1))];dst=C+d/np.linalg.norm(d/R)*.985
    coppie.append((q[i],dst))
    if sp:coppie.append((q[i]*A(-1,1,1),dst*A(-1,1,1)))
# collo: resta sotto il colletto
def anello(y,d):
    q=Q[(np.abs(Q[:,1]-y)<.012)&(np.abs(Q[:,0])<.09)];return q[np.argmax(q@A(*d))]
for d,dst in(((0,0,1),(0,-.130,.040)),((0,0,-1),(0,-.130,-.075)),((1,0,0),(.058,-.130,-.018)),((-1,0,0),(-.058,-.130,-.018))):
    coppie.append((anello(-.128,d),A(*dst)))
X=np.array([c[0] for c in coppie]);Y=np.array([c[1] for c in coppie]);n=len(X)
K=np.linalg.norm(X[:,None]-X[None],axis=2)+np.eye(n)*.004;M=np.concatenate([np.ones((n,1)),X],1)
sol=np.linalg.solve(np.block([[K,M],[M.T,np.zeros((4,4))]]),np.concatenate([Y-X,np.zeros((4,3))]))
def piega(q):return q+np.concatenate([np.linalg.norm(q[:,None]-X[None],axis=2),np.ones((len(q),1)),q],1)@sol
usati=np.unique(T);W=np.zeros_like(V);W[usati]=piega(base(V[usati]))+H
# il collo resta stretto: niente spalle di MakeHuman sopra il colletto
r=np.hypot(W[:,0],W[:,2]+.012);rm=.0545+np.clip(W[:,1]-1.565,0,None)*1.6;k=(W[:,1]<1.595)&(r>rm)&~occhio
W[k,0]*=rm[k]/r[k];W[k,2]=(W[k,2]+.012)*rm[k]/r[k]-.012
# --- ritaglio come prima (testa e collo fuori dalla maglia), normali, ombra nelle cavita'
tieni=np.zeros(len(V),bool);tieni[usati]=(maglia()(sym(W[usati]))>-.028)&(np.abs(W[usati,0])<.12)&(W[usati,1]>1.465)
T=T[tieni[T].any(1)];u,inv=np.unique(T,return_inverse=True);P=W[u];T=inv.reshape(-1,3);eye=occhio[u]
def normali(P,T):
    c=np.cross(P[T[:,1]]-P[T[:,0]],P[T[:,2]]-P[T[:,0]]);N=np.zeros_like(P)
    for k in range(3):np.add.at(N,T[:,k],c)
    return N/(np.linalg.norm(N,axis=1)[:,None]+1e-12)
N=normali(P,T)
e=np.concatenate([T[:,[0,1]],T[:,[1,2]],T[:,[2,0]]]);e=np.concatenate([e,e[:,::-1]])
def media(v):
    s=np.zeros_like(v);c=np.zeros(len(P));np.add.at(s,e[:,0],v[e[:,1]]);np.add.at(c,e[:,0],1);return s/(c[:,None] if v.ndim>1 else c)
conc=((media(P)-P)*N).sum(1);ao=np.clip(1-conc/.0022*.45,.45,1)
for _ in range(2):ao=.5*ao+.5*media(ao)
ao*=np.clip((maglia()(sym(P+N*.02))+.012)/.03,.55,1);ao[eye]=.92
w=liscia(pesi(P,'testa'),T,2);o=np.argsort(-w,1)[:,:4];w=np.take_along_axis(w,o,1);w/=w.sum(1,keepdims=True)
w8=np.round(w*255).astype(int);w8[:,0]+=255-w8.sum(1)
z=np.zeros(len(P),np.dtype([('p','<f4',3),('n','i1',4),('b','u1',4),('w','u1',4)]));z['p']=P;z['n'][:,:3]=np.round(N*127);z['n'][:,3]=np.round(ao*127);z['b']=o;z['w']=w8.astype(np.uint8)
# --- si riscrive corpo1.bin cambiando solo la testa
J=json.load(open(D+'corpo1.json'));old=open(D+'corpo1.bin','rb').read();out=b''
for j in J:
    if j['nome']=='testa':a,b=z.tobytes(),T.astype('<u4').tobytes();j['v'],j['t']=len(P),len(T)
    else:a,b=old[j['ov']:j['ov']+j['v']*24],old[j['oi']:j['oi']+j['t']*12]
    j['ov']=len(out);out+=a;j['oi']=len(out);out+=b
open(D+'corpo1.bin','wb').write(out);json.dump(J,open(D+'corpo1.json','w'))
print('testa',len(P),len(T),'punti',n)
