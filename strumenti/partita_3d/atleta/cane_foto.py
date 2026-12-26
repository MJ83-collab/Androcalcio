"""Ritocchi dalla foto del vero Biagio (26/12 sera): orecchie piu' lunghe. Una volta sola, dopo cane2.py"""
import json,numpy as np
D='/home/claude/at/k83/';J=json.load(open(D+'cane.json'));B=bytearray(open(D+'cane.bin','rb').read())
j=[q for q in J if q['nome']=='orecchie'][0];z=np.frombuffer(B,np.dtype([('p','<f4',3),('r','u1',12)]),j['v'],j['ov']).copy();y=z['p'][:,1];y0=y.max()-.03;k=np.clip(y0-y,0,None)
print('orecchie',y.min(),y.max());z['p'][:,1]=y-k*.24;z['p'][:,0]*=1+.05*np.clip(k/.1,0,1);print(z['p'][:,1].min());B[j['ov']:j['ov']+j['v']*24]=z.tobytes();open(D+'cane.bin','wb').write(B)
