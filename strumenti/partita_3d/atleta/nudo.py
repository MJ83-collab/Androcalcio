from mhbase import *
import sys
V=dita(uomo(muscoli=.5));P,S=adatta(V);print('scala',S,'altezza',P[:NB,1].min(),P[:NB,1].max(),'pianta',P[W17[:,15]>.9][:,1].min())
T=np.concatenate([CORPO,OCCHI]);u,i=np.unique(T,return_inverse=True);T=i.reshape(-1,3);N=normali(P[u],T);z,T=pacco(P[u],N,T,W17[u])
J=json.load(open('/home/claude/androcalcio/app/src/main/assets/k83/corpo1.json'));v=(z[:3],np.array([[0,0,0]]))
R={j['nome']:v for j in J};R['testa']=(z,T);print(scrivi(R,'/home/claude/at/k83'))
