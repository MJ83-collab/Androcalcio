"""Tre brani da menu (circa 45 s) con gli stessi strumenti dei temi dell'intro: python3 musica_menu.py cartella"""
import musica98 as M, numpy as np, subprocess, sys, os
from scipy.io import wavfile
M.N=int(50*M.SR);R=M.R
def rock():
    p=M.Pista(120);r=38
    a=[(0,2,r,0),(3,1,r,1),(4,2,r+3,0),(7,1,r,1),(8,2,r+5,0),(11,1,r+5,1),(12,2,r+3,0),(14,2,r-2,0)];b=[(0,4,r+8,0),(4,4,r+3,0),(8,4,r+10,0),(12,4,r+5,0)]
    for k in range(22):
        sez=k//4
        p.basso(k,[(q,2,r+(0,0,8,3)[k%4] if sez%2 else r) for q in range(0,16,2)],3,700+100*(k%4))
        if k>=2:p.bat(k,'x..x..x.x.x.....','....x.......x...' if k%4!=3 else '....x.....x.x.xx','c.o.c.o.c.o.c.o.',0,.85,'.......o.o.....o')
        if k>=4 and k<21:p.chit(k,a if sez%2 else b,0,.7)
        if k>=8:p.stab(k,(4,12),(65,69,72) if k%2 else (62,65,69),.2)
        if k%8==4:M.add(p.dr,M.crash(),p.t(k),.45)
    p.chit(22,[(0,12,r,0)]);p.basso(22,[(0,12,r)]);M.add(p.dr,M.crash(),p.t(22),.6);M.add(p.dr,M.kick(),p.t(22));return p,22*p.bar+1.5
def big():
    p=M.Pista(125);r=40;n=None
    ac=[r+12,r+12,r+24,r+12,n,r+15,r+12,r+22,r+12,n,r+24,r+12,r+19,r+12,r+15,r+11];lin=[(0,2,r),(2,1,r),(3,2,r+12),(6,1,r),(7,2,r+3),(10,2,r-2),(12,1,r),(13,1,r+10),(14,2,r+7)]
    for k in range(23):
        p.acido(k,ac if k%4!=3 else ac[::-1],400+500*np.sin(k/23*3.1),1200+1800*np.sin(k/23*3.1),9,.26)
        if k>=2:p.bat(k,'x.x.......xx....' if k%2==0 else 'x.x...x...x..x..','....x.......x...','c.o.c.o.c.o.c.o.',.12,.9,'.......o.o.....o')
        if k>=4:p.basso(k,[(a,d,m+(0,0,3,-2)[k//2%4]) for a,d,m in lin],4,900)
        if k>=8 and k%8<6:p.stab(k,(3,6,11),(64,67,71,74) if k%4<2 else (67,71,74,79),.26)
        if k in(4,12,20):M.add(p.dr,M.crash(),p.t(k),.45)
    p.basso(23,[(0,10,r)]);p.stab(23,(0,),(64,67,71,76),.5,9);M.add(p.dr,M.crash(),p.t(23),.6);M.add(p.dr,M.kick(),p.t(23));return p,23*p.bar+1.5
def jungle():
    p=M.Pista(170);r=33
    for k in range(31):
        n=(r,r,r-4,r-2)[k//2%4];c=((69,72,76),(69,72,76),(65,69,72),(67,71,74))[k//2%4]
        if k>=4:p.bat(k,'x.x.......x.....' if k%2 else 'x.x....x..x..x..','....x..x.x..x...','c.c.c.c.c.c.c.c.',0,.85,'.........o.....o')
        if k>=8:p.basso(k,[(0,6,n),(6,4,n+12),(10,3,n),(13,3,n+7)],4,600,1200)
        p.stab(k,(0,3,6,11) if k>=8 else (0,6,12),c,.3,2.8,1400+90*k)
        if k>=16:p.acido(k,[n+24+x for x in(0,12,0,7,0,12,3,0,10,0,12,0,7,0,15,12)],700,2000,7,.13)
        if k%8==0 and k:M.add(p.dr,M.crash(),p.t(k),.4)
    p.basso(31,[(0,12,r)]);p.stab(31,(0,),(69,72,76,81),.5,12);M.add(p.dr,M.crash(),p.t(31),.6);M.add(p.dr,M.kick(),p.t(31));return p,31*p.bar+1.6
D=sys.argv[1]
for n,f in(('menu_rock',rock),('menu_bigbeat',big),('menu_breakbeat',jungle)):
    p,d=f();y=np.tanh(p.mix()*.8);y=M.fl(y.T,32,'high').T[:int(d*M.SR)];t=np.arange(len(y))/M.SR;y*=np.minimum(np.minimum(t/.3,1),np.clip((d-t)/1.4,0,1))[:,None];y=y/np.abs(y).max()*.85
    wavfile.write('/tmp/m.wav',M.SR,(y*32767).astype(np.int16));subprocess.run(['ffmpeg','-y','-loglevel','error','-i','/tmp/m.wav','-c:a','libvorbis','-q:a','2',os.path.join(D,n+'.ogg')],check=True);print(n,round(d,1),os.path.getsize(os.path.join(D,n+'.ogg'))//1024,'KB','rms',round(float(20*np.log10(np.sqrt((y**2).mean()))),1))
