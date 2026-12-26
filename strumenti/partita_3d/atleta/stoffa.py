"""Divisa cucita sul corpo: si ritaglia dalla pelle, si allarga, poi una simulazione di stoffa (peso, elasticita', piega, contatto col corpo) fa cadere il tessuto e crea le pieghe."""
import numpy as np,numba as nb
from scipy.spatial import cKDTree
from mhbase import nz,normali
def compatta(P,T,*att):
    u,i=np.unique(T,return_inverse=True);return (P[u],i.reshape(-1,3),*[a[u] for a in att])
def suddividi(P,T,W):
    e=np.sort(np.concatenate([T[:,[0,1]],T[:,[1,2]],T[:,[2,0]]]),1);u,i=np.unique(e,axis=0,return_inverse=True);i=i.reshape(-1);n=len(T);m=len(P)+i;a,b,c=m[:n],m[n:2*n],m[2*n:]
    return np.r_[P,(P[u[:,0]]+P[u[:,1]])/2],np.concatenate([np.c_[T[:,0],a,c],np.c_[T[:,1],b,a],np.c_[T[:,2],c,b],np.c_[a,b,c]]),np.r_[W,(W[u[:,0]]+W[u[:,1]])/2]
def taglia(P,T,W,f,aggancia=.38):
    """tiene la parte con f>=0, bordo netto: i vertici vicini al taglio ci scivolano sopra, il resto si divide"""
    P,W=P.copy(),W.copy();v=f(P);e=np.unique(np.sort(np.concatenate([T[:,[0,1]],T[:,[1,2]],T[:,[2,0]]]),1),axis=0);x=e[v[e[:,0]]*v[e[:,1]]<0];best=np.full(len(P),9.);dst=P.copy();dw=W.copy()
    for a,b in x:
        t=v[a]/(v[a]-v[b])
        for i,j,q in((a,b,t),(b,a,1-t)):
            if q<aggancia and q<best[i]:best[i]=q;dst[i]=P[i]+(P[j]-P[i])*q;dw[i]=W[i]+(W[j]-W[i])*q
    m=best<9;P[m]=dst[m];W[m]=dw[m];v[m]=0;PP=list(P);WW=list(W);memo={};R=[]
    def mezzo(a,b):
        k=(min(a,b),max(a,b))
        if k not in memo:t=v[a]/(v[a]-v[b]);memo[k]=len(PP);PP.append(P[a]+(P[b]-P[a])*t);WW.append(W[a]+(W[b]-W[a])*t)
        return memo[k]
    for t in T:
        s=[int(v[i]>0)-int(v[i]<0) for i in t]
        if min(s)>=0:
            if max(s)>0:R.append(t)
            continue
        if max(s)<=0:continue
        pol=[]
        for k in range(3):
            a,b=t[k],t[(k+1)%3]
            if v[a]>=0:pol.append(a)
            if v[a]*v[b]<0:pol.append(mezzo(a,b))
        for k in range(1,len(pol)-1):R.append((pol[0],pol[k],pol[k+1]))
    return compatta(np.array(PP),np.array(R),np.array(WW))
def bordi(T):
    e=np.concatenate([T[:,[0,1]],T[:,[1,2]],T[:,[2,0]]]);s=np.sort(e,1);u,i,c=np.unique(s,axis=0,return_inverse=True,return_counts=True);return e[c[i.reshape(-1)]==1]
def vicinato(n,T):
    from scipy.sparse import coo_matrix,diags
    e=np.concatenate([T[:,[0,1]],T[:,[1,2]],T[:,[2,0]]]);e=np.concatenate([e,e[:,::-1]]);M=coo_matrix((np.ones(len(e)),(e[:,0],e[:,1])),shape=(n,n)).tocsr();M.data[:]=1;return diags(1/np.maximum(np.asarray(M.sum(1)).ravel(),1))@M
def spiana(P,T,n,k=.5,fermi=None):
    M=vicinato(len(P),T);P=P.copy();b=np.unique(bordi(T));Mb=np.zeros(len(P),bool);Mb[b]=True
    be=bordi(T);s=np.zeros_like(P);c=np.zeros(len(P))
    for _ in range(n):
        Q=M@P;s[:]=0;c[:]=0;np.add.at(s,be[:,0],P[be[:,1]]);np.add.at(s,be[:,1],P[be[:,0]]);np.add.at(c,be[:,0],1);np.add.at(c,be[:,1],1);Q[Mb]=s[Mb]/c[Mb][:,None]
        D=Q-P
        if fermi is not None:D[fermi]=0
        P+=k*D
    return P
@nb.njit(cache=True,fastmath=True)
def _vinc(P,w,I,J,L,al,giri):
    for _ in range(giri):
        for k in range(len(I)):
            i,j=I[k],J[k];dx=P[j,0]-P[i,0];dy=P[j,1]-P[i,1];dz=P[j,2]-P[i,2];d=np.sqrt(dx*dx+dy*dy+dz*dz)+1e-9;s=w[i]+w[j]
            if s==0:continue
            c=(d-L[k])/d*al[k]/s
            P[i,0]+=w[i]*c*dx;P[i,1]+=w[i]*c*dy;P[i,2]+=w[i]*c*dz;P[j,0]-=w[j]*c*dx;P[j,1]-=w[j]*c*dy;P[j,2]-=w[j]*c*dz
def simula(P,T,fissi,corpoP,corpoN,agio,passi=260,g=9.8,marg=.004,duro=.25,smorza=.985,riposo=None,freno=.6):
    """agio(P) = quanto tessuto in piu' (1.06 = 6%) per lato"""
    e=np.sort(np.concatenate([T[:,[0,1]],T[:,[1,2]],T[:,[2,0]]]),1);u=np.unique(e,axis=0);R=P if riposo is None else riposo
    L=np.linalg.norm(R[u[:,0]]-R[u[:,1]],axis=1)*agio((R[u[:,0]]+R[u[:,1]])/2)
    # piega: vertici opposti di due triangoli vicini
    d={}
    for t in T:
        for k in range(3):d.setdefault((min(t[k],t[(k+1)%3]),max(t[k],t[(k+1)%3])),[]).append(t[(k+2)%3])
    b=np.array([q for q in d.values() if len(q)==2]);Lb=np.linalg.norm(R[b[:,0]]-R[b[:,1]],axis=1)*1.03
    I=np.r_[u[:,0],b[:,0]].astype(np.int64);J=np.r_[u[:,1],b[:,1]].astype(np.int64);LL=np.r_[L,Lb];al=np.r_[np.full(len(u),.9),np.full(len(b),duro)]
    o=np.random.RandomState(1).permutation(len(I));I,J,LL,al=I[o],J[o],LL[o],al[o]
    w=np.ones(len(P));w[fissi]=0;X=P.copy();V=np.zeros_like(P);k=cKDTree(corpoP);dt=1/120
    for n in range(passi):
        V[:,1]-=g*dt;V*=smorza;Y=X+V*dt*(w[:,None]>0);_vinc(Y,w,I,J,LL,al,14)
        dd,ii=k.query(Y,k=4);q=1/(dd+1e-4)**2;q/=q.sum(1,keepdims=True);c=(corpoP[ii]*q[:,:,None]).sum(1);nn=nz((corpoN[ii]*q[:,:,None]).sum(1));h=((Y-c)*nn).sum(1);m=(h<marg)&(dd[:,0]<.06)&(w>0)
        Y[m]+=nn[m]*(marg-h[m])[:,None];V=(Y-X)/dt;vn=(V[m]*nn[m]).sum(1)[:,None]*nn[m];V[m]=vn+(V[m]-vn)*(1-freno);X=Y
    return X
