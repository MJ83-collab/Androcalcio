"""Monta corpo1.bin: otto teste, occhi, ciglia, cuoio capelluto, corpo e divisa"""
import pickle,json;from atleta import *;from volti_mh import teste
from scipy.spatial import cKDTree
def monta(cart='/home/claude/at/k83'):
    P,N,W,R,S=pickle.load(open('at.pkl','rb'));tutti=np.concatenate([S[k][0] for k in S]+[R[k][0] for k in R]);X={}
    _,VV=teste();WN=W
    # testa: vertici del corpo intero; dentro la bocca non serve
    tz=zonaW(CORPO,W,[3,4,2]);c=P[CORPO].mean(1);T=CORPO[tz]
    r=np.linalg.norm(P[T].mean(1)*A(1,0,1)-A(0,0,.005),axis=1)
    fuori=~((np.abs(P[T].mean(1)[:,0])<.030)&(P[T].mean(1)[:,2]<.104)&(P[T].mean(1)[:,2]>-.02)&(P[T].mean(1)[:,1]>1.575)&(P[T].mean(1)[:,1]<1.665)&((N[T].mean(1)*nz(P[T].mean(1)-A(0,1.63,.06))).sum(1)<.1))
    T=T[fuori];Wt=np.c_[W,np.arange(len(P))]
    f=lambda q:np.where(q[:,1]>1.555,.05,np.minimum(.013-COLLO(q),.16-np.abs(q[:,0])))
    # il taglio in basso si fa una volta sola, uguale per tutti (il collo sotto e' comune)
    Q,Tq,w=compatta(P,T,np.c_[W,N,P]);Q,Tq,w=taglia(Q,Tq,w,f);k=cKDTree(P[:NB]);d,ii=k.query(Q);esatto=d<1e-7
    capo=np.unique(np.concatenate([np.array(F['body'][z]) for z in zona('scalp_solid')]))
    for v,V in enumerate(VV):
        Nv=normali(V[:NB],CORPO);q=Q.copy();n=nz(w[:,17:20]);q[esatto]=V[ii[esatto]];n[esatto]=Nv[ii[esatto]]
        a=aocc(q,n,np.concatenate([V[:NB][W[:NB,3:5].sum(1)>.3],R['maglia'][0]]));X[f'testa{v}']=pacco(q,n,Tq,w[:,:17],a,Q)
        u=np.unique(OCCHI);i=np.full(len(P),-1);i[u]=np.arange(len(u));X[f'occhi{v}']=pacco(V[u],normali(V[u],i[OCCHI]),i[OCCHI],W[u],None,P[u])
        cg=[];uv=[];tt=[]
        for nome in[k for k in F if 'eyelashes' in k]:
            for fa,fu in zip(F[nome],FU[nome]):b=len(cg);cg+=list(fa);uv+=list(UV[fu]);tt+=[(b,b+1,b+2),(b,b+2,b+3)]
        uv=np.array(uv);cg=np.array(cg);tt=np.array(tt);X[f'ciglia{v}']=pacco(V[cg],normali(V[cg],tt),tt,W[cg],None,np.c_[uv,np.zeros(len(uv))]+A(0,1,0))
    # cuoio capelluto: stessi vertici della testa, solo i triangoli dove possono stare i capelli
    h=Q[Tq].mean(1);an=np.abs(np.arctan2(h[:,0],h[:,2]-.005));m=(h[:,1]>1.560)&((h[:,1]>np.interp(an,[0,.7,.95,1.15,1.35,1.95,2.2,3.2],[1.742,1.742,1.70,1.655,1.655,1.60,1.570,1.565])))
    for v in range(8):X[f'capo{v}']=(X[f'testa{v}'][0],Tq[m])
    for k in('braccia','gambe'):q,t,w_,n=S[k];X[k]=pacco(q,n,t,w_,aocc(q,n,tutti))
    for k,(q,t,w_) in R.items():n=normali(q,t);X[k]=pacco(q,n,t,w_,aocc(q,n,tutti))
    # colletto a coste: una fascia che nasce dal bordo della maglia e segue il collo
    q,t,w_=R['maglia'];b=bordi(t);b=b[(COLLO(q[b]).max(1)<.02)&(q[b][:,:,1].min(1)>1.40)&(np.abs(q[b][:,:,0]).max(1)<.12)];nx=dict(b);s0=b[0,0];giro=[s0]
    while nx.get(giro[-1],s0)!=s0 and len(giro)<2000:giro.append(nx[giro[-1]])
    G=q[giro];wg=w_[giro]
    for _ in range(6):G=.5*G+.25*(np.roll(G,1,0)+np.roll(G,-1,0))
    ce=A(0,0,-.022);r=nz((G-ce)*A(1,0,1));kp=cKDTree(P[:NB])
    for _ in range(4):   # il colletto sta sempre fuori dalla pelle del collo
        G=.5*G+.25*(np.roll(G,1,0)+np.roll(G,-1,0))
        for hh in(0.,.012):
            d,ii=kp.query(G+A(0,hh,0));g=((G+A(0,hh,0)-P[ii])*N[ii]).sum(1);G=G+r*np.clip(.0042-g,0,.01)[:,None];prof=[(-.004,-.003),(.0015,-.001),(.0032,.004),(.0026,.010),(.0008,.0135),(-.0018,.0125),(-.0022,.004)]
    pt=np.stack([G+r*(a-b_*.42)+A(0,1,0)*b_ for a,b_ in prof]);m,l=pt.shape[:2];tt=[]
    for i in range(m-1):
        for j in range(l):a,b1,c1,d1=i*l+j,i*l+(j+1)%l,(i+1)*l+(j+1)%l,(i+1)*l+j;tt+=[(a,b1,c1),(a,c1,d1)]
    pt=pt.reshape(-1,3);tt=np.array(tt)
    if ((np.cross(pt[tt[:,1]]-pt[tt[:,0]],pt[tt[:,2]]-pt[tt[:,0]]))[:l*2*2]*r[(tt[:l*4,0]%l)]).sum()<0:tt=tt[:,::-1]
    X['colletto']=pacco(pt,normali(pt,tt),tt,np.tile(wg,(m,1)))
    print(scrivi(X,cart),{k:len(x[1]) for k,x in X.items() if k[-1] in '0abcdefghijklmnopqrstuvwxyz'})
if __name__=='__main__':monta()
