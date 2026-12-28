"""Biagio da Androcalcio (assets/k83/cane.*) a Biagio.glb per Unity: 19 ossa piatte, 5 movimenti, occhi e naso in texture."""
import json,struct,io,numpy as np
from PIL import Image
J={q['nome']:q for q in json.load(open('cane.json'))};B=open('cane.bin','rb').read();P=np.frombuffer(open('cane_pose.bin','rb').read(),'<f4').reshape(224,19,3,4)
D=np.dtype([('p','<f4',3),('n','i1',4),('b','u1',4),('w','u1',4)]);T=np.array([0,.640,.270])
buf=bytearray();BV=[];AC=[]
def acc(a,ct,ty,tgt=None,mm=False):
    while len(buf)%4:buf.append(0)
    bv=dict(buffer=0,byteOffset=len(buf),byteLength=a.nbytes)
    if tgt:bv['target']=tgt
    BV.append(bv);buf.extend(a.tobytes());d=dict(bufferView=len(BV)-1,componentType=ct,count=len(a),type=ty)
    if mm:d['min']=np.atleast_1d(a.min(0)).astype(float).tolist();d['max']=np.atleast_1d(a.max(0)).astype(float).tolist()
    AC.append(d);return len(AC)-1
ss=lambda a,b,x:(lambda t:t*t*(3-2*t))(np.clip((x-a)/(b-a),0,1))
def pelo(p):
    h=(p-T)/1.27;x,y,z=p.T
    mu=ss(.030,.072,h[:,2])*ss(.035,-.010,h[:,1])*(y>.5);orr=ss(.095,.13,abs(x))*(y>.44)*(z>.12)*ss(.72,.58,y);za=ss(.16,.02,y)*.25
    o=np.clip(mu*.85+orr*.95+za,0,1)[:,None];gri=((ss(.022,.075,h[:,1])*(y>.5))*.75+.08)[:,None]*(1-o)
    c=np.array([.068,.037,.025])*(1-gri)+np.array([.19,.145,.12])*gri;c=c*(1-o*.9)+np.array([.10,.042,.021])*o*.9
    oc=np.hypot((abs(h[:,0])-.0378)/.0185,(h[:,1]-.0162)/.018)+(z<.29)*9;return c*(1-.7*np.exp(-(oc/2.3)**2))[:,None]
prims=[]
for nome,mat in(('corpo',0),('testa',0),('orecchie',0),('coda',0),('naso',1)):
    q=J[nome];v=np.frombuffer(B,D,q['v'],q['ov']);i=np.frombuffer(B,'<u4',q['t']*3,q['oi']);assert i.max()<q['v']
    n=v['n'][:,:3]/127.;l=np.linalg.norm(n,axis=1,keepdims=True);l[l==0]=1;n=(n/l).astype('<f4');n[np.linalg.norm(n,axis=1)<.5]=[0,1,0]
    w=v['w']/255.;w=(w/w.sum(1,keepdims=True)).astype('<f4');b=v['b'].copy();b[w==0]=0;h=(v['p']-T)/1.27
    at=dict(POSITION=acc(v['p'].astype('<f4'),5126,'VEC3',34962,True),NORMAL=acc(n,5126,'VEC3',34962),JOINTS_0=acc(b,5121,'VEC4',34962),WEIGHTS_0=acc(w,5126,'VEC4',34962),TEXCOORD_0=acc(np.stack([h[:,0]/.14+.5,.5-(h[:,1]-.0)/.14],1).astype('<f4'),5126,'VEC2',34962))
    if mat==0:at['COLOR_0']=acc(np.c_[pelo(v['p']),np.ones(len(v))].astype('<f4'),5126,'VEC4',34962)
    prims.append(dict(attributes=at,indices=acc(i,5125,'SCALAR',34963),material=mat))
# occhi e naso: stessi disegni dello shader
N=1024;X,Y=np.meshgrid((np.arange(N)+.5)/N,(np.arange(N)+.5)/N);hx=(X-.5)*.14;hy=(.5-Y)*.14
ex=(abs(hx)-.0378)/.96;ey=(hy-.0167)/.96;r=np.hypot(ex,ey)
def mx(c,d,t):return c*(1-t[...,None])+np.array(d)*t[...,None]
c=mx(np.full((N,N,3),1.)*np.array([.130,.048,.011]),[.034,.012,.004],ss(.0066,.0118,r));c=mx(c,[.006]*3,ss(.0082,.0070,r));c=mx(c,[.02,.012,.01],ss(.0128,.0140,r));c=mx(c,[.05,.025,.014],(ey>.0078-.05*abs(ex))*1.)
na=abs(hx)<.0185;c[na]=[.018,.011,.009]
im=Image.fromarray((np.clip(np.where(c<=.0031308,c*12.92,1.055*np.clip(c,1e-9,1)**(1/2.4)-.055),0,1)*255).astype(np.uint8));f=io.BytesIO();im.save(f,'PNG')
while len(buf)%4:buf.append(0)
BV.append(dict(buffer=0,byteOffset=len(buf),byteLength=len(f.getvalue())));buf.extend(f.getvalue());vi=len(BV)-1
def trs(M):
    A=M[:,:3];s=np.linalg.norm(A,axis=0);R=A/s
    from scipy.spatial.transform import Rotation as Ro
    return M[:,3],Ro.from_matrix(R).as_quat(),s
AN=[];K=30;t=acc(np.arange(33,dtype='<f4')/K,5126,'SCALAR',None,True);err=0
for nome,da in(('fermo',0),('trotta',32),('galoppa',64),('seduto',128),('gioca',160),('annusa',192),('pipi',96)):
    S=[];C=[]
    for k in range(19):
        Z=[trs(P[da+q%32,k]) for q in range(33)];Q=np.array([z[1] for z in Z])
        for a in range(1,33):
            if(Q[a]@Q[a-1])<0:Q[a]*=-1
        for path,a,ty in(('translation',np.array([z[0] for z in Z]),'VEC3'),('rotation',Q,'VEC4'),('scale',np.array([z[2] for z in Z]),'VEC3')):
            S.append(dict(input=t,output=acc(a.astype('<f4'),5126,ty),interpolation='LINEAR'));C.append(dict(sampler=len(S)-1,target=dict(node=k+1,path=path)))
        from scipy.spatial.transform import Rotation as Ro
        for a in range(32):err=max(err,abs(Ro.from_quat(Q[a]).as_matrix()*Z[a][2]-P[da+a,k][:,:3]).max())
    AN.append(dict(name=nome,samplers=S,channels=C))
print('errore pose',err)
ib=acc(np.tile(np.eye(4,dtype='<f4').reshape(1,16),(19,1)),5126,'MAT4')
G=dict(asset=dict(version='2.0',generator='glb.py'),scene=0,scenes=[dict(nodes=[0])],nodes=[dict(name='Biagio',children=list(range(1,20))+[20])]+[dict(name=f'osso{k:02d}') for k in range(19)]+[dict(name='Biagio_corpo',mesh=0,skin=0)],
 meshes=[dict(name='Biagio',primitives=prims)],skins=[dict(joints=list(range(1,20)),inverseBindMatrices=ib,skeleton=0)],
 materials=[dict(name='Biagio pelo',pbrMetallicRoughness=dict(metallicFactor=0,roughnessFactor=.9)),dict(name='Biagio occhi e naso',pbrMetallicRoughness=dict(baseColorTexture=dict(index=0),metallicFactor=0,roughnessFactor=.18))],
 textures=[dict(source=0)],images=[dict(bufferView=vi,mimeType='image/png')],animations=AN,accessors=AC,bufferViews=BV,buffers=[dict(byteLength=len(buf)+(-len(buf)%4))])
while len(buf)%4:buf.append(0)
js=json.dumps(G,separators=(',',':')).encode();js+=b' '*(-len(js)%4)
open('Biagio.glb','wb').write(struct.pack('<4sII',b'glTF',2,28+len(js)+len(buf))+struct.pack('<I4s',len(js),b'JSON')+js+struct.pack('<I4s',len(buf),b'BIN\0')+buf)
print(len(js)+len(buf),'byte',sum(J[n]['t'] for n in('corpo','testa','orecchie','coda','naso')),'triangoli')
