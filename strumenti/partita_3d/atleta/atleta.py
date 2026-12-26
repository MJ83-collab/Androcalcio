"""Calciatore intero: pelle MakeHuman + divisa simulata + scarpe. python3 atleta.py -> k83/corpo1.bin"""
import sys;from mhbase import *;from stoffa import *
def nz_(a):return nz(np.array(a,float))
def braccio(Q,m=None):
    """quanto lungo il braccio (0 spalla, 1 gomito)"""
    s=np.where(Q[:,0]>=0,1.,-1.);q=Q*np.c_[s,np.ones(len(Q)),np.ones(len(Q))];u=O['gomito']-O['spalla'];return ((q-O['spalla'])@u)/(u@u)
def avamb(Q):
    s=np.where(Q[:,0]>=0,1.,-1.);q=Q*np.c_[s,np.ones(len(Q)),np.ones(len(Q))];u=O['polso']-O['gomito'];return ((q-O['gomito'])@u)/(u@u)
def COLLO(Q):
    """girocollo: anello dove il collo incontra le spalle, piu' basso davanti (positivo = maglia)"""
    r=np.sqrt((Q[...,0]/.076)**2+((Q[...,2]+.022)/.078)**2);d=(r-1)*.075;basso=1.462-Q[...,1];return np.maximum(d,basso)
def base():
    P,S=adatta(dita(uomo(muscoli=.62)));m=ss(.035,.07,np.abs(P[:,0]))*ss(.185,.15,np.abs(P[:,0]))*ss(1.12,1.18,P[:,1])*ss(1.36,1.31,P[:,1])*(P[:,2]>.0);Q=P.copy();Q[:NB]=spiana(P[:NB],CORPO,45,.5);return P*(1-m[:,None])+Q*m[:,None]   # il petto sotto la maglia e' liscio
def zonaW(T,W,ossa,soglia=.5):return W[T].mean(1)[:,ossa].sum(1)>soglia
def pelle_liscia(P,T):return normali(P,T)
def pantaloncini(P,N,W):
    T=CORPO[zonaW(CORPO,W,[0,1,11,12])];Q,T,w,n=compatta(P,T,W,N)
    Q,T,w=taglia(Q,T,w,lambda q:np.minimum(1.03-q[:,1],q[:,1]-.545))
    n=normali(Q,T);g=ss(1.0,.60,Q[:,1]);Q=Q+n*(.003+.010*g)[:,None]
    # svasati: dal fianco in giu' il tubo della gamba si allarga; il cavallo scende e si chiude morbido
    c=np.c_[np.where(Q[:,0]>=0,.100,-.100),Q[:,1],np.full(len(Q),.012)];d=(Q-c)*A(1,0,1);k=ss(.93,.60,Q[:,1])
    Q=c+d*(1+.24*k)[:,None];lato=np.where(w[:,11]>=w[:,12],1,-1);x=Q[:,0]*lato;Q[:,0]=np.where((Q[:,1]<.86)&(x<.006),.006*lato,Q[:,0])
    fi=Q[:,1]>.985;Q=spiana(Q,T,10,.5)
    Q,T,w=suddividi(Q,T,w)if len(T)<3500 else(Q,T,w)
    fi=Q[:,1]>.975
    X=simula(Q,T,fi,P[:NB],N[:NB],lambda m:1.0+.045*ss(.98,.80,m[:,1]),marg=.005,duro=.6,passi=200)
    X=spiana(X,T,5,.5);X,T,w=taglia(X,T,w,lambda q:q[:,1]-.575)
    return X,T,w
def maglia(P,N,W,sotto):
    T=CORPO[zonaW(CORPO,W,[0,1,2,3,5,6,11,12])];Q,T,w=compatta(P,T,W)
    f=lambda q:np.minimum(np.minimum(COLLO(q),q[:,1]-.845),(.66-np.where((np.abs(q[:,0])>.17)&(q[:,1]>1.12),braccio(q),0))*.285)
    Q,T,w=taglia(Q,T,w,f)
    n=normali(Q,T);b=np.clip(braccio(Q),0,1)*ss(.17,.23,np.abs(Q[:,0]))*(Q[:,1]>1.12);k=ss(1.42,1.05,Q[:,1])*(1-ss(.2,.3,b))
    coll=ss(.055,.0,COLLO(Q))
    # sotto la vita la maglia e' un tubo unico: niente solco fra le gambe
    Q=Q+n*(.0045+.010*k+.013*b)[:,None]*(1-.10*coll)[:,None]
    m=(Q[:,1]<1.07)&(b<=0);y=Q[m,1];an=np.arctan2(Q[m,0]/.178,(Q[m,2]-.022)/.135);gi=np.c_[.199*np.sin(an),y,.020+.166*np.cos(an)];kk=ss(1.06,.97,y)[:,None];Q[m]=Q[m]*(1-kk)+gi*kk
    Q=spiana(Q,T,14,.5)
    Q,T,w=suddividi(Q,T,w) if len(T)<7000 else (Q,T,w)
    fi=COLLO(Q)<.016
    CP=np.r_[P[:NB],sotto[0]];CN=np.r_[N[:NB],sotto[1]]
    X=simula(Q,T,fi,CP,CN,lambda m:1.0+.060*ss(1.40,1.0,m[:,1])+.05*ss(.2,.27,np.abs(m[:,0])),marg=.0050,duro=.45,passi=240)
    X=spiana(X,T,3,.5);X,T,w=taglia(X,T,w,lambda q:q[:,1]-.892)
    return X,T,w
def pesi_maglia(X,w):
    """il tessuto sotto la vita segue il bacino e solo un po' le cosce"""
    w=w.copy();t=w[:,[0,11,12,13,14,15,16]].sum(1);w[:,11:17]=0;q=fianco(X);w[:,0]=t*q[:,0];w[:,11]=t*q[:,1];w[:,12]=t*q[:,2];return w
def fianco(X):
    k=ss(1.03,.85,X[:,1])*.62;s=ss(-.075,.075,X[:,0]);return np.c_[1-k,k*s,k*(1-s)]
def pesi_pantaloncini(X,w):
    """in alto si muovono insieme alla maglia, in basso con la coscia"""
    a=ss(.80,.90,X[:,1])[:,None];q=np.zeros_like(w);f=fianco(X);q[:,0],q[:,11],q[:,12]=f.T;return w*(1-a)+q*a
def calze(P,N,W):
    T=CORPO[zonaW(CORPO,W,[13,14,15,16])];Q,T,w=compatta(P,T,W);Q,T,w=taglia(Q,T,w,lambda q:np.minimum(.462-q[:,1],q[:,1]-.055))
    n=normali(Q,T);sx=np.where(Q[:,0]>=0,1,-1);c=np.c_[.099*sx,Q[:,1],np.zeros(len(Q))];r=nz((Q-c)*A(1,0,1))
    par=np.exp(-((Q[:,1]-.27)/.085)**2)*ss(.2,.9,r[:,2]);bo=ss(.428,.434,Q[:,1])
    Q=Q+n*(.0028+.0050*par+.0030*bo)[:,None];Q=spiana(Q,T,2,.4);Q,T,w=suddividi(Q,T,w);b=ss(.215,.150,Q[:,1])[:,None];p=ss(.150,.098,Q[:,1]);z=np.zeros_like(w);l=Q[:,0]>=0;z[:,15],z[:,16],z[:,13],z[:,14]=p*l,p*~l,(1-p)*l,(1-p)*~l;return Q,T,w*(1-b)+z*b   # alla caviglia si piega insieme alla scarpa
def chiusura(P,passo,r1,r2,lo,hi):
    """solido liscio attorno ai punti: gonfia di r1 e sgonfia di r2 (le dita del piede diventano una punta sola)"""
    from scipy.ndimage import distance_transform_edt as edt,gaussian_filter
    from skimage.measure import marching_cubes
    lo,hi=np.array(lo),np.array(hi);n=np.ceil((hi-lo)/passo).astype(int);g=np.ones(n,bool);i=np.round((P-lo)/passo).astype(int);m=((i>=0)&(i<n)).all(1);i=i[m];g[i[:,0],i[:,1],i[:,2]]=False
    d=edt(g)*passo;pieno=d<r1;from scipy.ndimage import binary_fill_holes as bf
    for k in range(3):
        for j in range(n[k]):
            s=[slice(None)]*3;s[k]=j;pieno[tuple(s)]=bf(pieno[tuple(s)])
    f=edt(pieno)*passo-edt(~pieno)*passo-r2;f=gaussian_filter(f.astype(np.float32),1.6);return f,lo
def scarpe(P,N,W):
    from skimage.measure import marching_cubes
    R=[];lato=P[:NB][(W[:NB,15]>.3)]
    T=CORPO[zonaW(CORPO,W,[15,13],.3)];den=[P[T].mean(1)]
    r=np.random.RandomState(0)
    for _ in range(10):q=r.dirichlet((1,1,1),len(T));den.append((P[T]*q[:,:,None]).sum(1))
    D=np.concatenate([lato]+den);D=D[D[:,1]<.16];pas=.0032
    f,lo=chiusura(D,pas,.017,.0125,(D[:,0].min()-.04,-.03,D[:,2].min()-.04),(D[:,0].max()+.04,.17,D[:,2].max()+.05))
    X=np.stack(np.meshgrid(*[lo[k]+np.arange(f.shape[k])*pas for k in range(3)],indexing='ij'),-1)
    # collo della scarpa: piu' alto dietro e davanti (linguetta), piu' basso ai malleoli
    z=X[...,2];top=.102+.018*np.exp(-((z+.075)/.022)**2)+.020*np.exp(-((z-.045)/.028)**2)
    f=np.minimum(f,top-X[...,1]);f=np.minimum(f,X[...,1]-.0075)
    from scipy.ndimage import gaussian_filter
    f=gaussian_filter(f,1.0);V,F_,_,_=marching_cubes(f[::2,::2,::2],0,spacing=(pas*2,)*3);V=V+lo
    if (np.cross(V[F_[:,1]]-V[F_[:,0]],V[F_[:,2]]-V[F_[:,0]])*(V[F_[:,0]]-V.mean(0))).sum()<0:F_=F_[:,::-1]
    V=spiana(V,F_,6,.5);z_=V[:,2]
    # suola: impronta della scarpa, spessore 9 mm, con i tacchetti
    from scipy.ndimage import distance_transform_edt as edt
    im=(f>-.001)[:,:int(.05/pas)+10].any(1);d2=edt(im)*pas-edt(~im)*pas
    g=np.minimum(d2[:,None,:]+.0015,np.minimum(X[...,1]-.0015,.0125-X[...,1]))
    cz=(D[:,2].min(),D[:,2].max());cx=lambda zz:np.median(D[(np.abs(D[:,2]-zz)<.02)&(D[:,1]<.03)][:,0])
    for t,l in((.10,.017),(.20,.017),(.62,.027),(.78,.029),(.90,.017)):
        zz=cz[0]+(cz[1]-cz[0])*t;c=cx(zz)
        for s in(-1,1):
            r2=np.hypot(X[...,0]-c-s*l,X[...,2]-zz);g=np.maximum(g,np.minimum(.0062-r2-(.006-X[...,1])*.2,np.minimum(.006-X[...,1],X[...,1]+.006)))
    g=gaussian_filter(g.astype(np.float32),.6);S,G_,_,_=marching_cubes(g[::2,:,::2],0,spacing=(pas*2,pas,pas*2));S=S+lo
    if (np.cross(S[G_[:,1]]-S[G_[:,0]],S[G_[:,2]]-S[G_[:,0]])*(S[G_[:,0]]-S.mean(0))).sum()<0:G_=G_[:,::-1]
    out=[]
    for V,F_,k in((V,F_,0),(S,G_,1)):
        w=np.zeros((len(V),17));p=ss(.150,.098,V[:,1]);w[:,15]=p;w[:,13]=1-p;Vm=V*A(-1,1,1);wm=np.zeros_like(w);wm[:,16]=p;wm[:,14]=1-p
        out.append((np.r_[V,Vm],np.r_[F_,F_[:,::-1]+len(V)],np.r_[w,wm]))
    return out
ss=lambda a,b,x:(lambda k:k*k*(3-2*k))(np.clip((x-a)/(b-a),0,1))
def aocc(P,N,sfera):
    """ombra d'ambiente: quanto spazio c'e' davanti a ogni punto"""
    from scipy.spatial import cKDTree
    k=cKDTree(sfera);a=np.zeros(len(P));t=0;w=1
    for r in(.012,.028,.055,.10):d=k.query(P+N*r)[0];a+=w*np.clip((r-d)/r,0,1);t+=w;w*=.8
    return np.clip(1-a/t*1.25,.25,1)
def costruisci():
    P=base();N=np.zeros_like(P);N[:NB]=normali(P[:NB],CORPO);W=W17
    R={};pa=pantaloncini(P,N,W);npa=normali(pa[0],pa[1]);print('pantaloncini',len(pa[1]));ma=maglia(P,N,W,(pa[0],npa));print('maglia',len(ma[1]));ca=calze(P,N,W);print('calze',len(ca[1]));sc,su=scarpe(P,N,W);print('scarpe',len(sc[1]),'suola',len(su[1]))
    R=dict(maglia=(ma[0],ma[1],pesi_maglia(ma[0],ma[2])),pantaloncini=(pa[0],pa[1],pesi_pantaloncini(pa[0],pa[2])),calze=ca,scarpe=sc,suola=su)
    return P,N,W,R
def pelle_visibile(P,N,W):
    """pezzi di pelle tagliati dallo stesso corpo: le normali sono quelle del corpo intero, quindi nessuna giunta si vede"""
    WN=np.c_[W,N];out={}
    def pezzo(ossa,f,s=.5):
        T=CORPO[zonaW(CORPO,W,ossa,s)];Q,T,w=compatta(P,T,WN);Q,T,w=taglia(Q,T,w,f);return Q,T,w[:,:17],nz(w[:,17:])
    out['testa']=pezzo([3,4,2],lambda q:np.where(q[:,1]>1.555,.05,np.minimum(.030-COLLO(q),.16-np.abs(q[:,0]))))
    out['braccia']=pezzo([5,6,7,8,9,10],lambda q:np.where(np.abs(q[:,0])>.22,braccio(q)-.42,-1)*.285)
    out['gambe']=pezzo([11,12,13,14],lambda q:np.minimum(.625-q[:,1],q[:,1]-.446))
    return out
if __name__=='__main__':
    import pickle;P,N,W,R=costruisci();S=pelle_visibile(P,N,W);pickle.dump((P,N,W,R,S),open('at.pkl','wb'))
