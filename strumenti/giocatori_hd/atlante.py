"""Crea app/src/main/assets/giocatori.bin: tutte le figure di corsa ed esultanza. python3 atlante.py (2 processi, pochi minuti)
Formato (little endian): 'GHD1', n. voci (u16); per voce: nome (u8+ascii), elevazione (u8), px/m (u8), fotogrammi (u8), direzioni (u8), poi f*d inizi (u32, dal blocco dati) e la fine.
Ogni figura e' un blocco deflate: w,h (u8), ax,ay (i16), finestra dei capelli x,y,w,h (u8), piano 0, piani maglia u e v, poi per ogni taglio dopo il primo i 3 piani della finestra in XOR con la base."""
import struct,zlib,time
from multiprocessing import Pool
from figura import *
VISTE=[(48,40,.20,16),(28,56,.08,16),(10,68,.04,16)]          # inclinazione, px per metro, arti più pieni, direzioni
TUTTE=('fermo','cammina','corre','pronto','su','salto','tiro','passa');FESTA=[n for n in POSE if n not in TUTTE]
SEQ=['rasato','corto','lungo','ricci','cresta']
def una(a):
    nm,f,d,ev,ppm,gr=a;N,fn=POSE[nm];p=fn(f/N);yaw=d
    m=int(1.45*ppm);W=2*m;H=int(2.75*ppm);ax,ay=m,int(2.15*ppm)
    S,r,_=monta(p,SEQ[0],yaw,gr);b=disegna(S,SEQ[0],yaw,ev,ppm,W,H,ax,ay)
    e=np.radians(ev);t=r['W'](r['tes']);hx=ax+t[0]*ppm;hy=ay-(t[1]*np.cos(e)-t[2]*np.sin(e))*ppm
    x0,x1=int(hx-.25*ppm),int(hx+.25*ppm)+1;y0,y1=int(hy-.27*ppm),int(hy+.27*ppm)+1;P=[]
    for tg in SEQ[1:]:
        S,_,_=monta(p,tg,yaw,gr);q=disegna(S,tg,yaw,ev,ppm,x1-x0+4,y1-y0+4,ax-x0+2,ay-y0+2)[2:-2,2:-2];P.append(q)
    u=b[...,0]>0;u[y0:y1,x0:x1]|=np.any([q[...,0]>0 for q in P],0);ys=np.where(u.any(1))[0];xs=np.where(u.any(0))[0];X0,X1,Y0,Y1=xs[0],xs[-1]+1,ys[0],ys[-1]+1
    assert X0>0 and Y0>0 and X1<W and Y1<H,(nm,f,d,ev,X0,X1,Y0,Y1,W,H)
    c=b[Y0:Y1,X0:X1];a0,a1,b0,b1=max(x0,X0),min(x1,X1),max(y0,Y0),min(y1,Y1)
    o=struct.pack('<BBhhBBBB',X1-X0,Y1-Y0,ax-X0,ay-Y0,a0-X0,b0-Y0,a1-a0,b1-b0)+b''.join(c[...,i].tobytes() for i in range(3))
    bb=b[b0:b1,a0:a1]
    for q in P:
        z=q[b0-y0:b1-y0,a0-x0:a1-x0]^bb;o+=b''.join(z[...,i].tobytes() for i in range(3))
    k=zlib.compressobj(9,zlib.DEFLATED,-15);return k.compress(o)+k.flush()
if __name__=='__main__':
    t=time.time();voci=[];lav=[]
    for ev,ppm,gr,nd in VISTE:
        for nm in list(TUTTE)+(FESTA if ev==10 else []):
            N=POSE[nm][0];D=nd if nm in TUTTE or nm.startswith('corre') or nm=='aereo' else 8;voci.append((nm,ev,ppm,N,D));lav+=[(nm,f,d*360/D,ev,ppm,gr) for f in range(N) for d in range(D)]
    print(len(lav),'figure',flush=True)
    with Pool(2) as p:R=p.map(una,lav,chunksize=16)
    T=b'GHD1'+struct.pack('<H',len(voci));i=0;pos=0
    for nm,ev,ppm,N,D in voci:
        T+=bytes([len(nm)])+nm.encode()+bytes([ev,ppm,N,D]);s0=pos
        for _ in range(N*D+1):
            T+=struct.pack('<I',pos)
            if _<N*D:pos+=len(R[i]);i+=1
        print(nm,ev,(pos-s0)//1024,'KB')
    out=os.path.join(QUI,'../../app/src/main/assets/giocatori.bin');open(out,'wb').write(T+b''.join(R));print(os.path.getsize(out)//1024,'KB in',int(time.time()-t),'s')
