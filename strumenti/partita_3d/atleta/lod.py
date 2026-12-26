"""Versioni leggere per chi e' lontano (26/12 sera): stessi vertici, meno triangoli. Si lancia dopo monta.py. Nomi: 'maglia' -> 'maglia_b' (30%), 'maglia_c' (9%)"""
import json,subprocess,os,numpy as np
D='/home/claude/at/k83/';Q=(.30,.09)
if not os.path.exists('lod'):subprocess.check_call(['g++','-O2','-o','lod','lod.cpp'])
J=[j for j in json.load(open(D+'corpo1.json')) if j['nome'][-2:] not in('_b','_c')];B=open(D+'corpo1.bin','rb').read()[:max(j['oi']+j['t']*12 for j in J)]
S=[j for j in J if j['nome'][:4] not in('occh','cigl')]
with open('/tmp/lod.in','wb') as f:
    for j in S:
        P=np.frombuffer(B,'<f4',j['v']*8,j['ov']).reshape(-1,8)[:,:3];T=np.frombuffer(B,'<i4',j['t']*3,j['oi'])
        # vertici doppi (cuciture): uniti solo per il conto, cosi' non si aprono buchi
        u,i0,inv=np.unique(np.round(P,5),axis=0,return_index=True,return_inverse=True);inv=inv.reshape(-1);T2=i0[inv[T]].reshape(-1,3);T2=T2[(T2[:,0]!=T2[:,1])&(T2[:,1]!=T2[:,2])&(T2[:,0]!=T2[:,2])]
        np.array([len(P),len(T2),2],'<i4').tofile(f);P.astype('<f4').tofile(f);T2.astype('<i4').tofile(f);np.array(Q,'<f4').tofile(f)
subprocess.check_call(['./lod','/tmp/lod.in','/tmp/lod.out']);R=np.fromfile('/tmp/lod.out','<i4');k=0;tot=[0,0,0]
for j in S:
    for n,c in enumerate('bc'):
        m=R[k];T=R[k+1:k+1+m*3];k+=1+m*3;J.append(dict(nome=j['nome']+'_'+c,v=j['v'],t=int(m),ov=j['ov'],oi=len(B)));B+=T.astype('<u4').tobytes()
        if j['nome'][-1] in '0abcdefghijklmnopqrstuvwxyz':tot[n+1]+=int(m)
    if j['nome'][-1] in '0abcdefghijklmnopqrstuvwxyz':tot[0]+=j['t']
assert k==len(R);open(D+'corpo1.bin','wb').write(B);json.dump(J,open(D+'corpo1.json','w'),separators=(',',':'));print('triangoli a giocatore',tot,'file',len(B)//1024,'KB')
