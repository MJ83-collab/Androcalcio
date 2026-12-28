"""Ritocchi dalla foto vera (28/12): occhi piu' piccoli e infossati, naso piu' piccolo. Parte sempre da cane_orig.bin"""
import json,numpy as np
from scipy.sparse import coo_matrix
from scipy.sparse.csgraph import connected_components
J={q['nome']:q for q in json.load(open('cane.json'))};B=bytearray(open('cane_orig.bin','rb').read());T=np.array([0,.640,.270])
D=np.dtype([('p','<f4',3),('r','u1',12)]);q=J['naso'];z=np.frombuffer(bytes(B),D,q['v'],q['ov']).copy();i=np.frombuffer(bytes(B),'<u4',q['t']*3,q['oi']).reshape(-1,3)
p=z['p'].copy();_,k=np.unique(p.round(5),axis=0,return_inverse=True);k=k.ravel();n=k.max()+1
c=connected_components(coo_matrix((np.ones(len(i)*2),(np.r_[k[i[:,0]],k[i[:,1]]],np.r_[k[i[:,1]],k[i[:,2]]])),(n,n)),False)[1][k]
for g in np.unique(c):
    m=c==g;h=(p[m]-T)/1.27;print(g,m.sum(),h.min(0).round(4),h.max(0).round(4))
    ce=p[m].mean(0)
    if abs(h[:,0].mean())>.015: p[m]=ce+(p[m]-ce)*.72+np.array([-np.sign(ce[0])*.0015,0,-.0062])
    else: p[m]=ce+(p[m]-ce)*np.array([.80,.74,.90])+np.array([0,-.0290,.0170])*1.27
z['p']=p
# muso piu' largo e piu' lungo verso il basso
def muso(P):
    h=(P-T)/1.27;w=np.clip((h[:,2]-.02)/.05,0,1)*np.clip((.012-h[:,1])/.03,0,1);P=P.copy();P[:,0]*=1+.14*w;P[:,1]-=.012*w;P[:,2]+=.006*w;return P
for nome in('testa',):
    a=J[nome];y=np.frombuffer(bytes(B),D,a['v'],a['ov']).copy();y['p']=muso(y['p']);B[a['ov']:a['ov']+a['v']*24]=y.tobytes()
a=J['lingua'];y=np.frombuffer(bytes(B),D,a['v'],a['ov']).copy();y['p']+=np.array([0,-.0127,.0076],np.float32);B[a['ov']:a['ov']+a['v']*24]=y.tobytes()
B[q['ov']:q['ov']+q['v']*24]=z.tobytes();open('cane.bin','wb').write(B)
