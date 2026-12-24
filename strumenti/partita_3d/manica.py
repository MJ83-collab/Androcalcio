"""24/12: maniche piu' aderenti (prima erano a palloncino e col braccio alzato il braccio sembrava infilato in un secchio).
python3 manica.py <cartella con corpo1.bin e corpo1.json>   Dopo corpo.py, liscia.py e testa_mh.py. Se le maniche sono gia' strette non fa nulla."""
import sys,json,numpy as np
from liscia import FMT,normali
from scheletro import O,A
ss=lambda a,b,x:(lambda k:k*k*(3-2*k))(np.clip((x-a)/(b-a),0,1))
def lavora(D):
    info=json.load(open(D+'/corpo1.json'));B=bytearray(open(D+'/corpo1.bin','rb').read());m=next(q for q in info if q['nome']=='maglia')
    V=np.frombuffer(B,FMT,m['v'],m['ov']).copy();T=np.frombuffer(B,'<u4',m['t']*3,m['oi']).reshape(-1,3).astype(int);P=V['p'].astype(float)
    peso=sum((V['w'][:,i]/255.)*np.isin(V['b'][:,i],(5,6,7,8)) for i in range(4));s,g=O['spalla'],O['gomito'];u=(g-s)/np.linalg.norm(g-s);sg=np.where(P[:,0]>=0,1.,-1.);Q=P*np.stack([sg,np.ones(len(P)),np.ones(len(P))],1)
    t=(Q-s)@u;asse=s+t[:,None]*u;r=np.linalg.norm(Q-asse,axis=1);orlo=(t>.13)&(peso>.8);print('raggio orlo',r[orlo].mean())
    if r[orlo].mean()<.068:return print('gia fatto')
    k=1-.21*ss(.02,.13,t)*ss(.35,.85,peso);Q=asse+(Q-asse)*k[:,None];Q[:,1]-=.004*ss(.10,.02,t)*peso
    P=Q*np.stack([sg,np.ones(len(P)),np.ones(len(P))],1);N=normali(P,T,V['n'][:,:3]/127.);V['p']=P;V['n'][:,:3]=np.round(N*127);B[m['ov']:m['ov']+m['v']*24]=V.tobytes();open(D+'/corpo1.bin','wb').write(B)
def mezze(D):
    """ossa 17 e 18 = spalla a meta' strada fra petto e braccio (le calcola partita.js): la stoffa non si strozza col braccio in alto"""
    info=json.load(open(D+'/corpo1.json'));B=bytearray(open(D+'/corpo1.bin','rb').read())
    for m in info:
        if m['nome'] not in('maglia','braccia'):continue
        V=np.frombuffer(B,FMT,m['v'],m['ov']).copy()
        if V['b'].max()>16:print(m['nome'],'gia fatto');continue
        W=np.zeros((len(V),19))
        for i in range(4):np.add.at(W,(np.arange(len(V)),V['b'][:,i]),V['w'][:,i]/255.)
        for br,me in((5,17),(6,18)):
            t=W[:,2]+W[:,br];a=np.where(t>1e-6,W[:,br]/np.maximum(t,1e-6),0);sotto=a<.5
            pe=np.where(sotto,1-2*a,0)*t;mez=np.where(sotto,2*a,2-2*a)*t;bra=np.where(sotto,0,2*a-1)*t;c=W[:,br]>0;W[c,2]=pe[c];W[c,me]=mez[c];W[c,br]=bra[c]
        o=np.argsort(-W,1)[:,:4];w=np.take_along_axis(W,o,1);w/=w.sum(1,keepdims=True);w8=np.round(w*255).astype(int);w8[:,0]+=255-w8.sum(1);V['b']=o;V['w']=w8;B[m['ov']:m['ov']+m['v']*24]=V.tobytes();print(m['nome'],'mezze spalle')
    open(D+'/corpo1.bin','wb').write(B)
if __name__=='__main__':lavora(sys.argv[1]);mezze(sys.argv[1])
