"""Cappellino di Biagio: stoffa morbida a sei spicchi, portato al contrario. Visiera dietro, davanti l'apertura col laccetto.
Coordinate prima dell'ingrandimento 1.16 della testa. L'ombra di cuciture e pieghe sta nel quarto valore della normale."""
import numpy as np
A=lambda *a:np.array(a,float)
def _griglia(P,O,chiuso):
    """P (righe,colonne,3) -> vertici, normali, triangoli, ombra"""
    R,C,_=P.shape;dv=np.gradient(P,axis=0)
    du=(np.roll(P,-1,1)-np.roll(P,1,1)) if chiuso else np.gradient(P,axis=1)
    N=np.cross(du,dv);N/=np.linalg.norm(N,axis=2)[...,None]+1e-12;i=np.arange(R*C).reshape(R,C);j=np.roll(i,-1,1) if chiuso else i[:,1:]
    k=i if chiuso else i[:,:-1];a,b,c,d=k[:-1],j[:-1],k[1:],j[1:]
    return P.reshape(-1,3),N.reshape(-1,3),np.concatenate([np.stack([a,b,c],-1).reshape(-1,3),np.stack([b,d,c],-1).reshape(-1,3)]),np.broadcast_to(O,(R,C)).reshape(-1)
def _lastra(P,N,O,sp,chiuso):
    """stoffa con spessore: sopra, bordo tondo, sotto"""
    g=[P+N*sp/2,P-N*sp/2];return g
CX=A(0,.040,-.012)
def cupola(th,v,sp=0.):
    """th: 0 davanti, pi dietro. v: 0 orlo, 1 bottone"""
    s=np.sin(th);c=np.cos(th);w=.40;arco=np.sqrt(np.clip(1-(np.angle(np.exp(1j*th))/w)**2,0,1))**.8*.046
    y0=-.006+.007*(1-c)*.5*-1+arco+.0022*np.sin(3*th+.6)                      # orlo: alto davanti (apertura), basso dietro
    H=.106;y=y0+(H-y0)*np.sin(v*np.pi/2)**1.0;q=np.clip((y+.012)/(H+.012),0,1)
    r=(1-q**2.7)**(1/2.15);r=np.where(v>=1,0,r)
    sp6=np.abs(np.sin(3*(th-np.pi/6)));cuc=np.exp(-(sp6/.10)**2)             # sei cuciture
    gonf=.0032*(sp6**.6-.6)*np.sin(np.pi*np.clip(q*1.05,0,1))
    # pieghe: la stoffa cede e si affloscia, di piu' verso dietro e da un lato
    pg=np.sin(q*17+2.2*np.sin(2*th+.5)+1.1*np.sin(5*th))*np.exp(-((q-.42)/.30)**2)*(.45+.55*np.sin(th*1.5+.9)**2)
    am=np.exp(-((np.angle(np.exp(1j*(th-2.2))))/.55)**2-((q-.70)/.16)**2)+.8*np.exp(-((np.angle(np.exp(1j*(th+1.25))))/.5)**2-((q-.74)/.15)**2)
    d=gonf+.0021*pg-.0105*am-.0010*cuc*(q<.97)
    R=r*(1+.0*th)+0;x=(.0925*R+d*np.minimum(1,R*2)+sp)*s;z=(.0990*R+d*np.minimum(1,R*2)+sp)*c
    af=np.clip((q-.45)/.55,0,1)**1.5;yy=y-.0085*am-.0050*af*(.5+.5*np.sin(th*2+1))+sp*q
    x=x+.0060*af;z=z-.0110*af
    om=1-.55*cuc*(q>.02)-.16*np.clip(-pg,0,1)-.22*am
    return CX+np.stack([x,yy,z],-1),np.clip(om,.25,1)
def visiera(a,k):
    """a: -1..1 lungo l'attacco, k: 0 attacco, 1 punta"""
    th=np.pi+a*1.12;P,_=cupola(th,np.full_like(th,.03));L=.088*np.sqrt(np.clip(1-np.abs(a)**2.1,0,1))
    fu=A(0,0,-1.);la=np.stack([np.sin(th),0*th,np.cos(th)],-1);dr=la*.35+fu*.65;dr/=np.linalg.norm(dr,axis=-1)[...,None]
    P=P+dr*(L*k)[...,None]*1.0;P[...,1]+=-.012*k*(1-.35*k)-.013*(a**2)*k+.0016*np.sin(a*5+1)*k-.0005
    cu=np.exp(-((((k*4.6)%1)-.5)/.09)**2)*(k>.12);return P,np.clip(1-.32*cu,.3,1)
def cappello(t):
    pz=[]
    u=np.linspace(-1,1,240,endpoint=False);th=np.pi*(np.sign(u)*np.abs(u)**1.25)   # piu' colonne sull'apertura davanti
    v=np.r_[np.linspace(0,.12,8,endpoint=False),np.linspace(.12,1,52)];TH,V=np.meshgrid(th,v)
    Pe,Oe=cupola(TH,V,.0012);Pi,_=cupola(TH,V,-.0012)
    orlo=.5*(Pe[0]+Pi[0])+A(0,-.0012,0)
    P=np.concatenate([Pi[::-1],orlo[None],Pe]);O=np.concatenate([Oe[::-1]*0+.35,np.full((1,len(th)),.6),Oe])
    O[len(v)+1+7:len(v)+1+9]*=.62                                                                # cucitura dell'orlo
    pz.append(_griglia(P,O,True))
    a=np.linspace(-1,1,90);k=np.linspace(0,1,34);K,AA=np.meshgrid(k,a,indexing='ij');Pv,Ov=visiera(AA,K);sp=A(0,.0022,0)
    P=np.concatenate([Pv-sp,Pv[-1:]+(Pv[-1:]-Pv[-2:-1])*.8,(Pv+sp)[::-1]]);O=np.concatenate([Ov*0+.55,Ov[-1:]*0+.8,Ov[::-1]]);pz.append(_griglia(P[:,::-1],O[:,::-1],False))
    # bottone
    f,g=np.meshgrid(np.linspace(-np.pi,np.pi,20,endpoint=False),np.linspace(0,np.pi/2,7));top=cupola(np.zeros(1),np.ones(1)*.9999)[0][0]
    pz.append(_griglia(top+A(0,-.0010,0)+np.stack([.0072*np.cos(g)*np.sin(f),.0052*np.sin(g),.0072*np.cos(g)*np.cos(f)],-1),np.where(g<.2,.45,.95),True))
    # laccetto davanti: striscia che chiude l'apertura
    b=np.linspace(-.47,.47,40);h=np.linspace(-.5,.5,6);n=np.stack([np.sin(b),0*b,np.cos(b)],-1);c=CX+np.stack([.0955*np.sin(b),0*b-.0005,.1020*np.cos(b)],-1)
    est=c[None]+A(0,1,0)*(h*.0125)[:,None,None]+n[None]*.0016;inn=est-n[None]*.0030;P=np.concatenate([est,inn[::-1],est[:1]])
    O=np.ones((len(P),40))*.9;O[0]=O[5]=.6;pz.append(_griglia(P,O,False))
    Vs,Ns,Ts,Os=[],[],[],[];m=0
    for q,(V,N,T,O) in enumerate(pz):
        # verso giusto: verificato dalla somma con la direzione esterna
        fn=np.cross(V[T[:,1]]-V[T[:,0]],V[T[:,2]]-V[T[:,0]]);
        if (fn*N[T[:,0]]).sum()<0:T=T[:,::-1]
        if q in(0,2):
            z=slice(-len(V)//3,None);
            if (N[z]*(V[z]-CX-(0 if q==0 else A(0,.100,0)))).sum()<0:N=-N;T=T[:,::-1]
        if q==1 and N[-len(V)//3:,1].sum()<0:N=-N;T=T[:,::-1]
        if q==3 and N[:80,2].sum()<0:N=-N;T=T[:,::-1]
        Vs.append(V);Ns.append(N);Ts.append(T+m);Os.append(O);m+=len(V)
    return t+np.concatenate(Vs),np.concatenate(Ns),np.concatenate(Ts),np.concatenate(Os)
