import numpy as np,ctypes,subprocess,sys
from scipy.signal import butter,sosfilt,lfilter,fftconvolve
from scipy.io import wavfile
SR=44100;N=int(22*SR);R=np.random.RandomState(7);_l=ctypes.CDLL('./svf.so')
def fl(x,f,t='low',o=2):return sosfilt(butter(o,f,t,fs=SR,output='sos'),x)
def svf(x,fc,q):
    x=x.astype(np.float32);fc=np.broadcast_to(np.asarray(fc,np.float32),x.shape).copy();o=np.zeros_like(x);p=lambda a:a.ctypes.data_as(ctypes.c_void_p);_l.svf(p(x),p(fc),ctypes.c_float(q),p(o),len(x),ctypes.c_float(SR));return o.astype(float)
hz=lambda m:440*2**((m-69)/12)
def T(d):return np.arange(int(d*SR))/SR
def add(b,x,t,v=1):
    i=int(t*SR)
    if i<0 or i>=len(b):return
    n=min(len(x),len(b)-i);b[i:i+n]+=x[:n]*v
sawp=lambda p:2*(p%1)-1
# --- batteria "campionata"
def kick(f=50):t=T(.3);return np.tanh(2.4*np.sin(2*np.pi*(f*t+5.5*(1-np.exp(-t*45))/1.6))*np.exp(-t/.1))+fl(R.randn(len(t)),2500,'high')*np.exp(-t/.004)*.5
def snare(p=1.):t=T(.26);return np.tanh(1.8*(np.sin(2*np.pi*(188*p*t+1.5*(1-np.exp(-t*60))))*np.exp(-t/.06)+fl(R.randn(len(t)),900*p,'high')*np.exp(-t/.075)*.85))
def hat(d):t=T(d*5+.02);return fl(R.randn(len(t)),7200,'high')*np.exp(-t/d)
def crash():t=T(2.2);return fl(R.randn(len(t)),3500,'high')*np.exp(-t/.6)
def tom(f):t=T(.35);return np.tanh(2*np.sin(2*np.pi*(f*t+2*(1-np.exp(-t*25))))*np.exp(-t/.13))
def corda(m,d,mute=False,det=0):
    f=hz(m)*(1+det);n=int((d+.03)*SR);L=int(SR/f-.5);x=np.zeros(n);x[:L]=fl(R.randn(L),3200 if mute else 6500);g=.965 if mute else .9975;a=np.zeros(L+2);a[0]=1;a[L]=-g*.5;a[L+1]=-g*.5
    y=lfilter([1],a,x);return y*np.clip((d+.03-np.arange(n)/SR)/.025,0,1)
def cassa_amp(x):x=np.tanh(x*7);x=fl(fl(x,95,'high'),4300,'low',4);return x+.55*fl(x,[1700,3000],'band',1)
def folla(d,env,f0=300,f1=2400):n=int(d*SR);t=np.arange(n)/n;return fl(fl(R.randn(n),f1),f0,'high')*np.interp(t,*env)*(1+.25*np.sin(2*np.pi*.9*np.arange(n)/SR))
def hey():
    t=T(.34);o=0
    for k in range(14):
        f=R.uniform(130,260)*(1.08-.3*t);p=np.cumsum(f)/SR;s=sawp(p+R.rand());o=o+sosfilt(butter(1,[430,720],'band',fs=SR,output='sos'),s)+.7*sosfilt(butter(1,[1700,2500],'band',fs=SR,output='sos'),s)
    return o*.16*np.minimum(t/.03,1)*np.exp(-np.maximum(t-.12,0)/.07)
class Pista:
    def __init__(s,bpm):s.bar=240/bpm;s.s=s.bar/16;s.dr,s.gt,s.gt2,s.bs,s.sy,s.fx,s.sc=[np.zeros(N) for _ in range(7)]
    def t(s,b,k=0):return b*s.bar+k*s.s
    def bat(s,b,K,S,H,sw=.0,v=1,g='',rid=.028):
        for k in range(16):
            t=s.t(b,k)+(s.s*sw if k%2 else 0)
            if k<len(K) and K[k]=='x':add(s.dr,kick(),t,.95*v);add(s.sc,np.exp(-T(.22)/.09),t)
            if k<len(S) and S[k]=='x':add(s.dr,snare(),t,.8*v)
            if k<len(g) and g[k]=='o':add(s.dr,snare(1.15),t,.2*v)
            if k<len(H) and H[k]!='.':add(s.dr,hat(.11 if H[k]=='o' else rid),t,(.3 if k%4==0 else .2)*v)
    def chit(s,b,seq,oct_=0,v=1,det=0):   # (passo, durata, nota, mute)
        for k,d,m,mu in seq:
            for j,q in enumerate((0,7,12)):
                add(s.gt,corda(m+q+oct_,d*s.s,mu,det),s.t(b,k)+.004*j,.3*v);add(s.gt2,corda(m+q+oct_,d*s.s,mu,.0025+det),s.t(b,k)+.011+.004*j,.3*v)
    def basso(s,b,seq,drive=3,fc=900,sweep=0):
        for k,d,m in seq:
            t=T(d*s.s);p=hz(m)*t;x=sawp(p)+.8*sawp(p*1.006)+np.sin(2*np.pi*p/1);x=svf(x,fc*(1+3*np.exp(-t/.07))+sweep*t,1.6);add(s.bs,np.tanh(x*drive/2)*np.clip((d*s.s-t)/.01,0,1)*np.minimum(t/.003,1),s.t(b,k),.42)
    def acido(s,b,note,fc0,fc1,q=9,v=.3):
        for k,m in enumerate(note):
            if m is None:continue
            t=T(s.s*.95);c=fc0+(fc1-fc0)*k/len(note);acc=1.5 if k%5==0 else 1;x=svf(sawp(hz(m)*t),c*(.5+2.4*acc*np.exp(-t/.05)),q);add(s.sy,np.tanh(x*1.6)*np.clip((s.s*.95-t)/.008,0,1),s.t(b,k),v)
    def stab(s,b,ks,ch,v=.3,d=2.2,fc=3200):
        for k in ks:
            t=T(d*s.s);x=sum(sawp(hz(m)*t+R.rand())+sawp(hz(m)*1.008*t+R.rand()) for m in ch)/len(ch);add(s.sy,svf(x,fc*np.exp(-t/.16)+300,2.2)*np.exp(-t/.17),s.t(b,k),v)
    def salita(s,b,nb,v=.5):
        n=int(nb*s.bar*SR);x=np.arange(n)/n;add(s.fx,svf(R.randn(n),300+7500*x**2,3)*x**1.6,s.t(b),v*.6)
    def mix(s,rot=None):
        g1,g2=cassa_amp(s.gt),cassa_amp(s.gt2);duck=1-.55*np.clip(s.sc,0,1);d=np.tanh(s.dr*1.5)*.95
        def ir(sd,l):r=np.random.RandomState(sd);t=T(l);return fl(r.randn(len(t)),5000)*np.exp(-t/(l/5))*.02
        o=[]
        for c,(ga,gb,sd) in enumerate(((g1,g2,1),(g2,g1,2))):
            sec=s.bs*duck*.95+(s.sy*duck)*.8+ga*.40*(.75+.25*duck)+gb*.10+s.fx;sp=s.dr*.35+s.sy*.7+ga*.15+s.fx*.5;o.append(d*.8+sec+fl(fftconvolve(sp,ir(sd,1.1))[:N],250,'high'))
        return np.stack(o,1)
def frena(y,t0,dur=1.1):   # effetto giradischi che si ferma
    i=int(t0*SR);n=int(dur*SR);u=np.arange(n)/n;pos=i-int(.6*SR)+np.cumsum((1-u)**1.4);f=np.floor(pos).astype(int);return y[f]*(1-u[:,None])**.4
def esci(y,nome,fine):
    t=np.arange(N)/SR;y=np.tanh(y*.95);y=fl(y.T,32,'high').T;y=y*np.clip((fine+1.4-t)/1.1,0,1)[:,None];y=y[:int((fine+1.4)*SR)];y=y/np.abs(y).max()*.92;wavfile.write(nome+'.wav',SR,(y*32767).astype(np.int16));subprocess.run(['ffmpeg','-y','-loglevel','error','-i',nome+'.wav','-b:a','192k',nome+'.mp3'],check=True);return y
def coda(p,b,gol,root):
    add(p.dr,crash(),p.t(b),.6)
def comp(tema,gol):
    R.seed(7);n_=None
    if tema=='rock':      # 120, chitarre fuzz, piano-forte, re minore
        p=Pista(120);I,A,TI,E,TT,F=0,2,5,6,8,10;r=38
        rif=[(0,2,r,0),(2,1,r,1),(3,1,r,1),(4,2,r+3,0),(6,2,r,1),(8,1,r+5,0),(9,2,r+6,0),(11,1,r+5,0),(12,2,r+3,0),(14,2,r-2,0)]
        rif2=[(0,3,r,0),(3,3,r+8,0),(6,2,r+7,0),(8,3,r+3,0),(11,3,r+10,0),(14,2,r+5,0)]
        p.basso(0,[(k,2,r-0) for k in range(0,16,2)],2,500);p.basso(1,[(k,2,r) for k in range(0,16,2)],3,900);p.bat(0,'x...x...x...x...','','c.c.c.c.c.c.c.c.');p.bat(1,'x...x...x...x...','............xxxx','c.c.c.c.c.c.o.o.')
        p.chit(0,rif,12,.25);p.chit(1,rif,0,.5);[add(p.fx,hey(),p.t(1,k),.9) for k in(4,12)]
        for b in(2,3,4):
            p.chit(b,rif if b!=4 else rif2);p.basso(b,[(a,d,m-0) for a,d,m,_ in(rif if b!=4 else rif2)],4,1400);p.bat(b,'x..x..x.x.x.....','....x.......x..'+('x' if b==4 else '.'),'o.o.o.o.o.o.o.o.',g='.......o.o.....o');[add(p.fx,hey(),p.t(b,k),.8) for k in(14,)]
        add(p.dr,crash(),p.t(2),.6);add(p.dr,crash(),p.t(4),.5)
        go=[(0,4,r+5,0),(4,4,r+9-12+12,0),(8,4,r+12,0),(12,4,r+7,0)];cm=(65,69,72)
        tt=[rif,rif2]
    elif tema=='bigbeat': # 140, break storto, basso sporco e acido, mi minore
        p=Pista(140);I,A,TI,E,TT,F=0,2,6,7,9,12;r=40
        lin=[(0,2,r-12+12),(2,1,r),(3,2,r+12),(6,1,r),(7,2,r+3),(10,2,r-2),(12,1,r),(13,1,r+10),(14,2,r+7)]
        ac=[r+12,r+12,r+24,r+12,n_,r+15,r+12,r+22,r+12,n_,r+24,r+12,r+19,r+12,r+15,r+11]
        K,S,G='x.x.......xx....','....x.......x...','.......o.o.....o'
        p.acido(0,ac,250,700,12,.42);p.acido(1,ac,700,2200,12,.42);p.bat(0,'x...............','','');p.bat(1,K,S,'c.c.c.c.c.c.c.c.',.12,.7,G);p.salita(0,2,.4)
        for b in range(2,6):
            p.basso(b,lin,5,1100 if b%2 else 800);p.bat(b,K if b%2==0 else 'x.x...x...x..x..',S if b!=5 else '....x...x.x.xxxx','c.o.c.o.c.o.c.o.',.12,1,G);p.acido(b,ac,900+400*(b-2),1500+500*(b-2),10,.26)
            if b>3:p.chit(b,[(0,3,r,0),(6,2,r+3,0),(10,2,r-2,0),(14,2,r+5,0)],0,.8)
            p.stab(b,(4,7) if b%2 else (3,),(64,67,71,74),.26)
        add(p.dr,crash(),p.t(2),.6);add(p.dr,crash(),p.t(4),.6)
        go=[(0,3,r,0),(3,3,r+3,0),(6,4,r+7,0),(10,2,r+5,0),(12,4,r+10,0)];cm=(67,71,74)
    else:                 # breakbeat veloce 180, basso grosso, accordi rave, la minore
        p=Pista(180);I,A,TI,E,TT,F=0,3,8,9,12,15;r=33
        K,S,G='x.x.......x.....','....x..x.x..x...','.........o.....o'
        for b in range(3):
            p.stab(b,(0,6,12) if b<2 else (0,3,6,9,12,14),(57+12,60+12,64+12) if b!=1 else (65,69,72),.5,3,900+1400*b);p.bat(b,'x.......x.......' if b<2 else 'x...x...x.x.xxxx','' if b<2 else '........x.x.xxxx','c.c.c.c.c.c.c.c.',0,.8)
        p.salita(0,3,.55)
        for b in range(3,8):
            n=(r,r,r-4,r-2,r)[b-3];p.basso(b,[(0,6,n+0),(6,4,n+12),(10,3,n),(13,3,n+7)],5,650,1500);p.bat(b,K if b%2 else 'x.x....x..x..x..',S,'c.c.c.c.c.c.c.c.',0,1,G)
            c=((69,72,76),(69,72,76),(65,69,72),(67,71,74),(69,72,76))[b-3];p.stab(b,(0,3,6,11),c,.36,2.5,3600)
            if b>=5:p.acido(b,[n+24+x for x in(0,12,0,7,0,12,3,0,10,0,12,0,7,0,15,12)],800,2600,7,.2)
        add(p.dr,crash(),p.t(3),.6);add(p.dr,crash(),p.t(6),.5)
        go=[(0,6,r+3,0),(6,6,r+10,0),(12,4,r+5,0)];cm=(72,76,79)
    # TIRO: tutto si svuota, cuore, salita, silenzio di un attimo
    for k in(0,2,6,8):add(p.dr,kick(42),p.t(TI,k),.8)
    p.salita(TI,.94,1.);add(p.fx,folla(p.bar,([0,.9,1],[.05,.5,0])),p.t(TI),.35)
    for k in range(8,15):add(p.dr,snare(1+.04*k),p.t(TI,k),.15+.05*(k-8))
    k0=dict(rock='x..x..x.x.x.....',bigbeat='x.x.......xx....',jungle='x.x.......x.....')[tema];s0='....x.......x...' if tema!='jungle' else '....x..x.x..x...'
    if gol:
        add(p.dr,crash(),p.t(E),.8);add(p.dr,crash(),p.t(TT),.8);add(p.fx,folla(9,([0,.02,.3,.7,1],[.4,1.4,.9,.5,0])),p.t(E),.36)
        for b in range(E,F):
            tit=b>=TT;up=(0,5,3,0,7)[(b-E)%5] if not tit else (0,3,5)[(b-TT)%3]
            p.chit(b,[(k,d,m+(up if tit else 0),q) for k,d,m,q in go],0,1);p.basso(b,[(k,d,m+(up if tit else 0)) for k,d,m,_ in go],4,1300);p.bat(b,k0,s0 if b not in(TT-1,F-1) else '....x...x.x.xxxx','o.o.o.o.o.o.o.o.',0,1,'.......o.o.....o')
            p.stab(b,(0,3,6,10,12) if tit else (0,6,12),[m+(up if tit else 0) for m in cm],.3,2.5,4200)
            for k in((4,12) if tit else (0,6,12)):add(p.fx,hey(),p.t(b,k),.85)
        p.chit(F,[(0,12,r+12 if r<36 else r,0)]);p.basso(F,[(0,12,r)],4,1200);p.stab(F,(0,),cm,.5,10);add(p.dr,crash(),p.t(F),.9);add(p.dr,kick(),p.t(F),1.2);add(p.dr,snare(),p.t(F),.9);y=p.mix()
    else:
        # giradischi che si ferma, "ooh", poi groove zoppo e titolo cupo a metà tempo
        q=Pista(240/p.bar);q.__dict__.update({k:v.copy() if isinstance(v,np.ndarray) else v for k,v in p.__dict__.items()})
        for b in(E,):p.basso(b,[(0,16,r)],3,600)
        y0=p.mix();q.fx+=0;tb=p.t(E)
        q.fx[:]=q.fx;add(q.fx,folla(2.6,([0,.06,.4,1],[.3,1.3,.6,0]),250,800),tb,.8)
        z=E+(1 if tema!='jungle' else 1.5);dur=(TT-z)*p.bar;st=dur/8
        for i,(m,d) in enumerate(((r+7,1),(r+6,1),(r+5,1),(r+4,1),(r+3,2.6))):   # chitarra sola, stonata, che scende
            tt_=(z*p.bar+(i*1.35)*st);
            if i<4 or 1:
                add(q.gt,corda(m+12,d*st*1.2,False,.012*(-1)**i),tt_,.7);add(q.gt2,corda(m+12,d*st*1.2,False,-.015),tt_+.02,.5)
            add(q.dr,kick(44) if i%2==0 else snare(.8),tt_,.7)
        for b in range(TT,F):      # titolo: metà tempo, pesante, senza cori né accordi aperti
            j=b-TT;m=(r,r-2 if r>35 else r+1,r+1)[j%3];q.chit(b,[(0,7,m,0),(8,1,m,1),(10,1,m,1),(12,4,m+1,0)],0,1);q.basso(b,[(0,7,m),(8,4,m),(12,4,m+1)],5,500);q.bat(b,'x.........x.....','........x.......','o...o...o...o...',0,1)
        add(q.dr,crash(),q.t(TT),.7);q.chit(F,[(0,3,r,0)]);q.basso(F,[(0,3,r)],4,700);add(q.dr,kick(),q.t(F),1.2);add(q.dr,tom(70),q.t(F,6),.8);add(q.dr,tom(52),q.t(F,8),.9)
        y=q.mix();fr=frena(y0,tb);i=int(tb*SR);y[i:i+len(fr)]=y[i:i+len(fr)]*.75+fr*1.1
    return y,[round(p.t(x),2) for x in(A,TI,E,TT,F)]
if __name__=='__main__':
    import itertools
    O={}
    for i,t in enumerate(('rock','bigbeat','jungle')):
        for g in(1,0):
            y,c=comp(t,g);n='%d_%s_%s'%(i+1,dict(rock='rock',bigbeat='bigbeat',jungle='breakbeat')[t],'gol' if g else 'fuori');y=esci(y,n,c[-1]);O[t,g]=(y,c);cc=[0]+c;print(n,round(len(y)/SR,1),'tagli',c,'rms',[round(float(20*np.log10(np.sqrt((y[int(a*SR):int(b*SR)]**2).mean()))),1) for a,b in zip(cc,cc[1:])])
        a,b=O[t,1][0],O[t,0][0];c=c;s=lambda y,u,v:y[int(u*SR):int(v*SR),0]
        print('  corr gol/fuori: azione %.2f esito %.2f titolo %.2f'%tuple(np.corrcoef(s(a,u,v),s(b,u,v))[0,1] for u,v in((c[0],c[1]),(c[2],c[3]),(c[3],c[4]))))
