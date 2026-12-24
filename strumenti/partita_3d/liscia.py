"""Rifinitura dei corpi gia' creati: capelli, maglia e pantaloncini lisciati (Taubin), colletto portato fuori dal tessuto.
Si usa dopo corpo.py, una volta sola: python3 liscia.py <cartella con corpo1.bin e corpo1.json>"""
import numpy as np, json, sys
FMT=np.dtype([('p','<f4',3),('n','i1',4),('b','u1',4),('w','u1',4)])
GIRI={'capelli':6,'maglia':9,'pantaloncini':18,'calze':2}

def vicini(n,T):
    e=np.concatenate([T[:,[0,1]],T[:,[1,2]],T[:,[2,0]]]);e=np.concatenate([e,e[:,::-1]])
    return np.unique(e,axis=0)

def media(P,e):
    s=np.zeros_like(P);c=np.zeros(len(P));np.add.at(s,e[:,0],P[e[:,1]]);np.add.at(c,e[:,0],1)
    return np.where(c[:,None]>0,s/np.maximum(c,1)[:,None],P)

def taubin(P,e,giri):
    for _ in range(giri):
        P=P+.55*(media(P,e)-P);P=P-.57*(media(P,e)-P)
    return P

def normali(P,T,vecchie):
    c=np.cross(P[T[:,1]]-P[T[:,0]],P[T[:,2]]-P[T[:,0]]);N=np.zeros_like(P)
    for i in range(3):np.add.at(N,T[:,i],c)
    N/=np.linalg.norm(N,axis=1)[:,None]+1e-12
    if (N*vecchie).sum()<0:N=-N
    return N

def lavora(D):
    info=json.load(open(D+'/corpo1.json'));B=bytearray(open(D+'/corpo1.bin','rb').read())
    for m in info:
        nome=m['nome'];V=np.frombuffer(B,FMT,m['v'],m['ov']).copy();T=np.frombuffer(B,'<u4',m['t']*3,m['oi']).reshape(-1,3).astype(np.int64)
        P=V['p'].astype(float);N=V['n'][:,:3].astype(float)/127
        giri=next((g for k,g in GIRI.items() if nome.startswith(k)),0)
        if nome=='colletto':   # alla distanza di gioco il collo della maglia non e' scavato: il colletto va appoggiato sopra
            d=P[:,[0,2]]-np.array([0,-.014]);d/=np.linalg.norm(d,axis=1)[:,None]+1e-9
            P[:,0]+=d[:,0]*.004;P[:,2]+=d[:,1]*.004+.007*np.clip(d[:,1],0,1);P[:,1]+=.006*np.clip(d[:,1],0,1)
        elif giri:
            e=vicini(len(P),T);P=taubin(P,e,giri)
        else:continue
        N=normali(P,T,N);V['p']=P;V['n'][:,:3]=np.round(N*127)
        B[m['ov']:m['ov']+m['v']*24]=V.tobytes()
    open(D+'/corpo1.bin','wb').write(B)

if __name__=='__main__':lavora(sys.argv[1])
