"""Mani che battono: distanza fra la pelle delle due mani, posa per posa (negativa = si attraversano)."""
import json,numpy as np,sys
from scipy.spatial import cKDTree
D='/home/claude/androcalcio/app/src/main/assets/k83/'
C={q['nome']:q for q in json.load(open(D+'corpo1.json'))};B=open(D+'corpo1.bin','rb').read();q=C['braccia']
z=np.frombuffer(B,np.dtype([('p','<f4',3),('n','i1',4),('b','u1',4),('w','u1',4)]),q['v'],q['ov']);T=np.frombuffer(B,'<u4',q['t']*3,q['oi']).reshape(-1,3)
V=np.c_[z['p'],np.ones(len(z))];Nn=z['n'][:,:3]/127.;W=z['w']/255.
mano=[(z['b'][:,0]==9+l)&(z['w'][:,0]>200) for l in(0,1)]
def pelle(M):
    G=np.einsum('vk,vkij->vij',W,M[z['b']]);return np.einsum('vij,vj->vi',G,V),np.einsum('vij,vj->vi',G[:,:,:3],Nn)
def misura(M):
    P,N=pelle(M);a,b=P[mano[0]],P[mano[1]];na,nb=N[mano[0]],N[mano[1]];t=cKDTree(b);d,i=t.query(a);s=np.einsum('ij,ij->i',a-b[i],nb[i]);return d.min(),min(0,s[d<.04].min() if (d<.04).any() else 0),((s<-.003)&(d<.04)).sum()
if __name__=='__main__':
    J={q['n']:q for q in json.load(open(D+'pose.json'))};P=np.fromfile(D+'pose.bin','<f4').reshape(-1,17,3,4)
    for n in sys.argv[1:]:
        print(n)
        for k in range(J[n]['q']):d,s,c=misura(P[J[n]['da']+k]);print(f'  {k:2d} distanza {d*100:.1f} cm, dentro {-s*100:.1f} cm ({c} punti)')
