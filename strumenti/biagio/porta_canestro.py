"""Porta il Biagio comune in Canestro Furia: maglie, 19 ossa, 7 movimenti, colori, pelo e passi uguali ad Androcalcio."""
import json,re,base64,numpy as np,sys
K='/home/claude/androcalcio/app/src/main/assets/k83/';W='/home/claude/canestrofuria/app/src/main/assets/js/'
cj=json.load(open(K+'cane.json'));cb=open(K+'cane.bin','rb').read();B=b'';L=[]
for m in cj:
    V=np.frombuffer(cb,np.dtype([('p','<f4',3),('n','i1',4),('b','u1',4),('w','u1',4)]),m['v'],m['ov']);T=np.frombuffer(cb,'<u4',m['t']*3,m['oi']).astype('<u2')
    z=np.zeros(m['v'],np.dtype([('p','<i2',4),('n','i1',4),('b','u1',4),('w','u1',4)]));z['p'][:,:3]=np.round(V['p']*30000);z['n']=V['n'];z['b']=V['b'];z['w']=V['w'];assert abs(V['p']).max()*30000<32767
    e=dict(n=m['nome'],v=m['v'],i=m['t']*3,ov=len(B));B+=z.tobytes();e['oi']=len(B);B+=T.tobytes();B+=b'\0'*(-len(B)%4);L.append(e)
P=np.fromfile(K+'cane_pose.bin','<f4');print('pose max',abs(P).max());assert abs(P).max()*12000<32767
Q={j['n'][2:]:[j['da'],j['q']] for j in json.load(open(K+'cane_pose.json'))}
open(W+'biagio_dati.js','w').write("'use strict';\n/* Biagio comune (Androcalcio, strumenti/biagio): maglie e pose. Rifare con strumenti/porta_biagio.py */\nconst BG_M="+json.dumps(L,separators=(',',':'))+",BG_K="+json.dumps(Q,separators=(',',':'))+",BG_B='"+base64.b64encode(B).decode()+"',BG_P='"+base64.b64encode(np.round(P*12000).astype('<i2').tobytes()).decode()+"';\n")
