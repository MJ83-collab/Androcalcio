import json,struct,numpy as np,cv2
from scipy.spatial.transform import Rotation as Ro
B=open('Biagio.glb','rb').read();n=struct.unpack('<I',B[12:16])[0];G=json.loads(B[20:20+n]);D=B[28+n:]
def A(i):
    a=G['accessors'][i];v=G['bufferViews'][a['bufferView']];c={'SCALAR':1,'VEC2':2,'VEC3':3,'VEC4':4,'MAT4':16}[a['type']];t={5126:'<f4',5125:'<u4',5121:'u1'}[a['componentType']]
    return np.frombuffer(D,t,a['count']*c,v['byteOffset']).reshape(-1,c)
def posa(nome,f):
    a=[x for x in G['animations'] if x['name']==nome][0];M=np.zeros((19,3,4))
    r={}
    for c in a['channels']:r[c['target']['node'],c['target']['path']]=A(a['samplers'][c['sampler']]['output'])[f]
    for k in range(19):M[k,:,:3]=Ro.from_quat(r[k+1,'rotation']).as_matrix()*r[k+1,'scale'];M[k,:,3]=r[k+1,'translation']
    return M
bv=G['images'][0]['bufferView'];v=G['bufferViews'][bv];TX=cv2.cvtColor(cv2.imdecode(np.frombuffer(D[v['byteOffset']:v['byteOffset']+v['byteLength']],'u1'),1),cv2.COLOR_BGR2RGB)
out=[]
for nome,f,ang in(('seduto',5,.3),('trotta',8,1.2),('annusa',6,1.4),('seduto',5,0)):
    M=posa(nome,f);I=np.full((500,500,3),60,np.uint8);T=[]
    for p in G['meshes'][0]['primitives']:
        a=p['attributes'];X=A(a['POSITION']);J=A(a['JOINTS_0']);W=A(a['WEIGHTS_0']);H=np.c_[X,np.ones(len(X))];Q=np.einsum('vj,vjab,vb->va',W,M[J],H)
        c,s=np.cos(ang),np.sin(ang);Q=np.stack([c*Q[:,0]+s*Q[:,2],Q[:,1],-s*Q[:,0]+c*Q[:,2]],1);i=A(p['indices']).reshape(-1,3);tri=Q[i];N=np.cross(tri[:,1]-tri[:,0],tri[:,2]-tri[:,0]);N/=np.linalg.norm(N,axis=1,keepdims=True)+1e-12
        if 'COLOR_0' in a:C=A(a['COLOR_0'])[i][:,:,:3].mean(1)**(1/2.2)*255
        elif p['material']==1:uv=A(a['TEXCOORD_0'])[i].mean(1);C=TX[np.clip(uv[:,1]*1024,0,1023).astype(int),np.clip(uv[:,0]*1024,0,1023).astype(int)]
        else:C=np.full((len(i),3),(170,80,90.))
        z=520 if len(out)<3 else 1500;y0=.02 if len(out)<3 else .50
        for t,nn,cc in zip(tri,N,C):
            if nn[2]>0:T.append((t[:,2].mean(),np.c_[t[:,0]*z+250,480-(t[:,1]-y0)*z],cc*(.35+.9*max(0,nn@np.array([-.3,.5,.81])))))
    for d,q,cc in sorted(T,key=lambda x:x[0]):cv2.fillConvexPoly(I,q.astype(np.int32),np.clip(cc,0,255).tolist())
    out.append(I)
cv2.imwrite('g.jpg',np.hstack(out)[:,:,::-1])
