"""Pose per lo stile 83Kfake nell'app: tutte le mosse (giocatori e Biagio) come matrici delle ossa -> assets/k83/pose.bin + pose.json"""
import sys,json,os;sys.path.insert(0,os.path.dirname(os.path.abspath(__file__)))
from scheletro import *;import pose as PO
sys.path.insert(1,os.path.join(os.path.dirname(os.path.abspath(__file__)),'film'))
from articola import *;import fisica as FI
src=open('/home/claude/androcalcio/strumenti/intro_hd/filmato.py').read();a=src.index('def tuffo');exec(src[a:src.index('def linee_area')])
lisc=liscio;B=PO._B;cor=PO.corri
import difesa as DF
_fermo0=PO.fermo
def _fermo(k):
    """in piedi rilassato: braccia lungo i fianchi, peso che passa piano da una gamba all'altra (24/12: prima le braccia restavano staccate dal corpo)"""
    r=sin(k);p=dict(_fermo0(k));p.update(bacino=[.014*r,.972,0],rbacino=[2,3,1.6*r],rbusto=[4+1.0*sin(k),-3,-1.8*r],manoS=[.247+.006*r,.930,.055],manoD=[-.247+.006*r,.930,.045],gomitoS=[.22,-.15,-1],gomitoD=[-.22,-.15,-1],piedeS=[.115,.08,-.03],piedeD=[-.135,.08,.07]);return p
PO.fermo=_fermo
def clip(c,sp=1):return lambda k:c(k*c.fine,sp)      # gesti di difesa.py: la mossa intera, dall'inizio a quando e' di nuovo in piedi
def mano(p,s,d,gs=(1,-.3,-.4)):p.update(manoS=s,manoD=d,gomitoS=list(gs),gomitoD=[-gs[0],gs[1],gs[2]]);return p
def tuffo_(k,v):
    """0..0,16 molleggio, volo fino a 0,55, poi a terra sul fianco"""
    f=min(1,max(0,(k-.16)/.39));q,h=tuffo(f,v,1.05);h=(.80+(h-.80)*f) if f<.45 else h
    g=max(0,(k-.40)/.20);y=max(.26,h-1.1*min(1,g)**1.6) if k>.40 else h
    q=dict(q);q['_y']=y;q['_x']=1.95*v*(1-(1-f)**1.7);p=tra(pronto(.2),q,lisc((k-.06)/.16));p['_y']=y*lisc((k-.06)/.16);p['_x']=q['_x'];return p
def scivola(k):
    """entrata in scivolata: gamba destra tesa avanti, sinistra piegata sotto, mano a terra"""
    e=dict(B,bacino=[.06,.24,-.12],rbacino=[-34,0,10],rbusto=[-20,0,12],rtesta=[14,0,-8],piedeD=[-.05,.16,.86],puntaD=[0,.7,.8],ginocchioD=[0,1,.2],piedeS=[.20,.10,.20],puntaS=[.6,-.1,.5],ginocchioS=[.9,.5,.6])
    mano(e,[.52,.10,-.46],[-.52,.86,-.05]);a=dict(cor(.1,6.));u=dict(PO.fermo(0))
    w=lisc(k/.22);p=tra(a,e,w)
    return p if k<.74 else tra(e,u,lisc((k-.74)/.26))
def cade(k):
    """inciampa in avanti: perde l'equilibrio, a terra sulle mani, poi si rialza"""
    a=dict(cor(.1,5.));b=dict(B,bacino=[0,.62,.10],rbacino=[52,0,0],rbusto=[62,0,0],rtesta=[-20,0,0],piedeS=[.14,.10,-.30],piedeD=[-.14,.42,-.62],puntaD=[0,-1,-.3]);mano(b,[.34,.46,.72],[-.34,.46,.72],(1,0,-.4))
    d=dict(B,bacino=[0,.20,-.10],rbacino=[82,0,0],rbusto=[74,0,0],rtesta=[-44,0,0],piedeS=[.17,.10,-.92],piedeD=[-.17,.10,-.90],puntaS=[0,-.6,-1],puntaD=[0,-.6,-1],ginocchioS=[.2,-1,.3],ginocchioD=[-.2,-1,.3]);mano(d,[.42,.07,.52],[-.42,.07,.52],(1,.4,-.4))
    g=dict(PO.ginocchia(0));mano(g,[.30,.62,.22],[-.30,.62,.22]);g.update(rbacino=[8,0,0],rbusto=[16,0,0],rtesta=[6,0,0])
    P=[(0,a),(.20,b),(.36,d),(.62,d),(.82,g),(1,dict(PO.fermo(0)))]
    for (x,p),(y,q) in zip(P,P[1:]):
        if k<=y:return tra(p,q,lisc((k-x)/(y-x)))
    return P[-1][1]
def testa_(k):
    """stacco e colpo di testa: arco indietro, frustata al centro"""
    h=float(np.sin(np.pi*min(1,max(0,(k-.12)/.76))));f=lisc((k-.42)/.14);b=-22+50*f
    p=dict(B,bacino=[0,.95-.14*(1-h)*(k<.2),0],rbacino=[-8+10*f,0,0],rbusto=[b,0,0],rtesta=[-18+34*f,0,0],piedeS=[.15,.08+.10*h,-.10-.24*h],piedeD=[-.15,.08+.02*h,-.05-.10*h],puntaS=[.1,-1.*h-.05,1-.5*h],puntaD=[-.1,-1.*h-.05,1-.5*h],_y=.52*h)
    mano(p,[.52,1.22,.22-.30*f],[-.52,1.22,.22-.30*f]);u=dict(PO.fermo(0));u['_y']=0.;return tra(u,p,lisc(min(k,1-k)/.12))
def presa_(k):
    p=dict(B,bacino=[0,.84,-.04],rbacino=[14,0,0],rbusto=[20,0,0],rtesta=[4,0,0],piedeS=[.19,.08,.05],piedeD=[-.19,.08,-.02]);u=lisc(k/.3)
    mano(p,[.12,1.10+.12*(1-u),.46-.20*u],[-.12,1.10+.12*(1-u),.46-.20*u],(1,-.8,.1));return tra(pronto(.2),p,u)
def contrasta(k):
    w=float(np.sin(np.pi*k))**.7;p=dict(B,bacino=[.05,.82,.02],rbacino=[10,14,0],rbusto=[18,-10,0],rtesta=[8,0,0],piedeD=[-.06,.14,.58],puntaD=[-.85,.1,.4],piedeS=[.17,.08,-.12]);mano(p,[.58,1.05,.10],[-.55,.98,-.18]);return tra(pronto(.2),p,w)
def spalla(k):
    w=float(np.sin(np.pi*k))**.7;a=dict(cor(k*1.4%1,5.));a['corpo']=[0,0,-13*w];return a
def protesta(k):
    s=sin(k*2);p=dict(PO.fermo(k));mano(p,[.72,1.12+.05*s,.24],[-.72,1.12+.05*s,.24],(.6,-.8,-.4));p.update(palmoS=[0,1,0],palmoD=[0,1,0],rtesta=[-10,0,6*s]);return p
def rovescia(k):
    f=lisc((k-.10)/.34);g=max(0,(k-.52)/.26);h=max(.30,.95+.75*float(np.sin(np.pi*min(1,k/.72)))-.55*min(1,g));c=lisc((k-.34)/.16)
    q=dict(bacino=[0,0,0],rbacino=[-6,0,0],rbusto=[18,0,0],rtesta=[24,0,0],piedeS=[.14,-.50,.58],piedeD=[-.12,-.86+.30*c,.10+.62*c],puntaS=[0,.4,1],puntaD=[0,.3,1]);mano(q,[.66,.30,-.10],[-.66,.30,-.10]);q['corpo']=[-112*f,0,0];q['_y']=h
    u=dict(PO.fermo(0));w=lisc(k/.14);p=tra(u,q,w);p['_y']=h*w;return p
def testa_tuffo(k):
    f=lisc(k/.30);y=max(.20,.95-.10*k+.10*float(np.sin(np.pi*min(1,k/.6)))-1.5*max(0,k-.38)**1.1*2)
    q=dict(bacino=[0,0,0],rbacino=[0,0,0],rbusto=[-10,0,0],rtesta=[-38,0,0],piedeS=[.14,-.84,-.12],piedeD=[-.14,-.80,-.25],puntaS=[0,-1,-.2],puntaD=[0,-1,-.2]);mano(q,[.42,.62,.34],[-.42,.62,.34]);q['corpo']=[80*f,0,0];q['_y']=y
    a=dict(cor(.1,6.));w=lisc(k/.16);p=tra(a,q,w);p['_y']=y*w;return p
def tacco(k):
    w=lisc(k/.25)*(1-lisc((k-.65)/.35));p=dict(B,bacino=[.04,.94,.03],rbacino=[10,0,0],rbusto=[10,0,0],rtesta=[4,0,0],piedeD=[-.10,.34,-.55*lisc((k-.25)/.2)+.15],puntaD=[0,-.6,.8]);mano(p,[.5,1.1,.1],[-.5,1.1,.1]);return tra(dict(cor(.1,4.)),p,w)
def controlla(k):
    w=float(np.sin(np.pi*min(1,k*1.15)))**.8 if k<.87 else 0;p=dict(B,bacino=[.04,.93,-.02],rbacino=[4,-6,0],rbusto=[14,4,0],rtesta=[20,0,0],piedeD=[-.08,.20,.36],puntaD=[-.6,.15,.7]);mano(p,[.46,1.08,.12],[-.46,1.08,.10]);return tra(dict(PO.fermo(0)),p,w)
def petto(k):
    w=float(np.sin(np.pi*k))**.7;p=dict(PO.fermo(0),rbacino=[-10,0,0],rbusto=[-24,0,0],rtesta=[18,0,0]);mano(p,[.62,1.18,.0],[-.62,1.18,.0]);return tra(dict(PO.fermo(0)),p,w)
# ---- 23/12 sera: gesti con gli angoli delle articolazioni (articola.py) e passo con i piedi piantati (film/fisica.py)
DT=1/120.
def _passi(v,N,**k):
    """un ciclo di corsa vero, alla velocita' v, con la falcata del gioco (Andatura.ciclo): cosi' i piedi non pattinano"""
    L=min(4.6,max(1.,1+.37*v));a=FI.Atleta(0,None,0,0,lambda t,b:((b.p[0]+9,0),v),yaw=90,v=(v,0),acc=9,fase=0.);a.ciclo=lambda sp:L
    for _ in range(int(3/DT)):a.passo(DT,a.p+A(8,.11,0))
    P=[];f0=np.ceil(a.fase)
    for i in range(N):
        while a.fase<f0+i/N:a.passo(DT,a.p+A(8,.11,0))
        P.append(dict(a.posa()))
    return lambda k:P[int(round(k*N))%N]
def _calcio(tipo,N,t0,t1,alto=0.,v=3.4):
    """corsa, appoggio accanto alla palla, calcio, passo dopo: il tocco e' al punto 0,6"""
    a=FI.Atleta(0,None,0,0,lambda t,b:((b.p[0]+9,0),v if t<2.02 else 2.2),yaw=90,v=(v,0),acc=8,fase=0.);tc=2.;pb=A(0,.11+.62*alto,0);a.ev=[[tc,tipo,90.,-1,None,None]];b=copy_(a)
    while b.t<tc-DT*.5:b.passo(DT,A(8,.11,0))
    pb=b.p+A(.36,.11+.42*alto,-(-1)*.0)-FI.lato(90)*.19;a.ev[0][4]=pb;a.ev[0][5]=b.fase;P=[];T=[t0*(1-k/.6) if k<.6 else t1*(k-.6)/.4 for k in np.linspace(0,1,N)]
    for x in T:
        while a.t<tc+x-DT*.5:a.passo(DT,pb)
        P.append(dict(a.posa()))
    return lambda k:P[int(round(k*(N-1)))]
def copy_(a):
    import copy;b=copy.copy(a);b.pi=copy.deepcopy(a.pi);b.ev=copy.deepcopy(a.ev);b.v=a.v.copy();return b
def _finta(N,dur=1.1):
    """doppio passo: i piedi girano attorno a una palla che sta a mezzo metro"""
    a=FI.Atleta(0,None,0,0,lambda t,b:((b.p[0]+9,0),2.6),yaw=90,v=(2.6,0),acc=8,fase=0.);a.kf=1.35;P=[]
    q=lambda:a.p+A(.52,.11,0)
    while a.t<1.6:a.passo(DT,q())
    a.finta=(1.6,1.6+dur)
    for i in range(N):
        while a.t<1.6+dur*i/(N-1)-DT*.5:a.passo(DT,q())
        P.append(dict(a.posa()))
    return lambda k:P[int(round(k*(N-1)))]
def _veronica(N,dur=.8):
    a=FI.Atleta(0,None,0,0,lambda t,b:((b.p[0]+9,0),2.4),yaw=90,v=(2.4,0),acc=8,fase=0.);P=[]
    while a.t<1.6:a.passo(DT,a.p+A(.5,.11,0))
    a.giro=[1.6,dur,360.,90.];a.kf=1.25
    for i in range(N):
        while a.t<1.6+dur*i/(N-1)-DT*.5:a.passo(DT,a.p+A(.4,.11,0))
        p=dict(a.posa());p['_giro']=a.yaw-90.;P.append(p)
    return lambda k:P[int(round(k*(N-1)))]
def _volo(T,tc,h0,hc,x0,x1,rov):
    vy=(hc-h0+.5*9.81*tc*tc)/tc;ta=(vy+np.sqrt(vy*vy+2*9.81*(h0-.165)))/9.81 if rov else 2*vy/9.81
    def f(k):
        x=x0+(x1-x0)*k;P=T(x,1);y=h0-.20*lisc((x+.26)/.16)*(1-lisc((x+.10)/.10)) if x<0 else h0+vy*x-4.905*x*x if x<ta else (.165 if rov else h0);y=max(y,.165);G=rot(nan(P['corpo']))
        for n in'SD':
            for m,l in(('piede',.076),('mano',.05)):
                w=G@nan(P[m+n])+A(0,y,0)
                if w[1]<l:w[1]=l;P[m+n]=G.T@(w-A(0,y,0))
        P['_y']=y;return P
    return f
_t=_volo(TESTA,TESTA_TC,.90,.90+.34,-.28,.62,False);_r=_volo(ROVESCIATA,ROV_TC,.90,1.20,-.26,.94,True)
def da_fermo(f,w0=.12,w1=0.,gira=0.):
    u=dict(PO.fermo(0))
    def g(k):
        p=dict(f(k));y=p.pop('_y',0.);q=dict(u);h=nan(q['bacino'])
        for n in('piedeS','piedeD','manoS','manoD','bacino'):q[n]=nan(q[n])-h
        w=lisc(k/w0) if w0 else 1.
        if w1:w*=1-lisc((k-1+w1)/w1)
        r=tra(q,p,w);r['_y']=float(h[1]*(1-w)+y*w);r['_giro']=gira*lisc(k/.20);return r
    return g
CICLO_CAMMINA=1.36
def cammina(k):
    """camminata vera (25/12: prima il bacino cadeva di 8 cm a ogni passo e sembrava zoppicare). Tallone, pianta, spinta sulla punta; il bacino oscilla di 3,5 cm"""
    CY,Z0,ST=CICLO_CAMMINA,.325,.62
    def appoggio(u):
        """caviglia (z, y) e inclinazione del piede in gradi (+ punta in su) con il piede a terra"""
        z=Z0-CY*u
        if u<.09:a=16*(1-u/.09);return z,.082+.05*np.sin(np.radians(a)),a
        if u<.36:return z,.082,0.
        a=46*((u-.36)/(ST-.36))**1.5;c,s=np.cos(np.radians(a)),np.sin(np.radians(a));return z+.12-.12*c+.06*s,.022+.12*s+.06*c,-a
    def piede(u):
        u%=1
        if u<ST:return appoggio(u)
        q=(u-ST)/(1-ST);z0,y0,a0=appoggio(ST-1e-6);z1,y1,a1=appoggio(0.);T=(1-ST)*CY
        h=lambda a,b,m,n:(2*q**3-3*q*q+1)*a+(q**3-2*q*q+q)*m+(-2*q**3+3*q*q)*b+(q**3-q*q)*n
        return h(z0,z1,-.25*T,-1.*T),h(y0,y1,.10,-.06)+.035*float(np.sin(np.pi*q))**2,a0+(a1-a0)*lisc(q/.80)
    p=dict(B);c=float(np.cos(2*np.pi*k));p.update(bacino=[.016*float(np.cos(2*np.pi*(k-.31))),.936-.0175*float(np.cos(4*np.pi*(k-.06))),0],rbacino=[2,-5*c,0],rbusto=[3,9*c,0],rtesta=[-1,-4*c,0])
    for n,u,s in(('S',k,1),('D',k+.5,-1)):
        z,y,a=piede(u);r=np.radians(a);p['piede'+n]=[s*.098,y,z];p['punta'+n]=[s*.10,float(np.sin(r)),float(np.cos(r))];p['ginocchio'+n]=[s*.10,.1,1]
        w=-c*s;p['mano'+n]=[s*(.255-.02*max(0,w)),.925+.045*max(0,w)+.01*abs(w),.055+.19*w];p['gomito'+n]=[s*.25,-.15,-1]
    return p
# nome: (fotogrammi, funzione, si ripete)
C,U=1,0
M={'fermo':(16,PO.fermo,C),'cammina':(20,cammina,C),'corre':(20,_passi(6.2,20),C),'pronto':(12,PO.pronto,C),'tiro':(30,_calcio('tiro',30,-.36,.42),U),'passa':(24,_calcio('passa',24,-.32,.32),U),
 'su':(10,DF.SU,C),'salto':(12,PO.salto,C),'corre_su':(16,PO.corre_su,C),'corre_pugno':(16,PO.corre_pugno,C),'aereo':(16,PO.aereo,C),'ginocchia':(10,PO.ginocchia,C),'capriola':(20,PO.capriola,C),'disteso':(10,PO.disteso,C),'culla':(12,PO.culla,C),'robot':(4,PO.robot,C),'gallina':(12,PO.gallina,C),'urlo':(8,PO.urlo,C),'deluso1':(6,PO.deluso1,C),'deluso2':(6,PO.deluso2,C),
 'tuffoS':(54,clip(DF.TUFFO),U),'tuffoD':(54,clip(DF.TUFFO,-1),U),'scivolata':(36,clip(DF.SCIVOLATA),U),'caduta':(42,clip(DF.CADUTA),U),'testa':(24,da_fermo(_t,.10,.16),U),'presa':(22,clip(DF.PRESA),U),'contrasto':(16,clip(DF.CONTRASTO),U),'spallata':(18,clip(DF.SPALLATA),U),'protesta':(12,protesta,C),'rovesciata':(32,da_fermo(_r,.16),U),'tuffo_testa':(20,testa_tuffo,U),'tacco':(14,tacco,U),'controllo':(12,controlla,U),'petto':(12,petto,U),
 'corsetta':(20,_passi(3.4,20),C),'volee':(30,_calcio('tiro',30,-.36,.42,.8),U),'doppio_passo':(34,_finta(34),U),'veronica':(26,_veronica(26),U),
 'tuffoaS':(54,clip(DF.TUFFO_ALTO),U),'tuffoaD':(54,clip(DF.TUFFO_ALTO,-1),U),'unamanoS':(54,clip(DF.UNA_MANO),U),'unamanoD':(54,clip(DF.UNA_MANO,-1),U),'riflessoS':(22,clip(DF.RIFLESSO),U),'riflessoD':(22,clip(DF.RIFLESSO,-1),U),'pugni':(24,clip(DF.PUGNI),U),
 'guardia':(20,DF.GUARDIA,C),'addosso':(8,DF.ADDOSSO,C),'affondo':(18,clip(DF.AFFONDO),U),'muro':(18,clip(DF.MURO),U),
 **{n:(q,getattr(DF,n.upper()),C) for n,q in(('fischio',6),('punizione',6),('cartellino',8),('vantaggio',8),('calma',10),('capelli',10),('fianchi',10),('piegato',8),('rabbia',14),('applauso',16),('incita',14),('indica',8),('consola',8),('seduto_gol',8))}}
def matrice(f,k):
    p=dict(f(k));x=p.pop('_x',0.);return ossa(p,(x,0,0),p.pop('_giro',0.))
def tutte():
    O=[];J=[];pos=0
    from cane import MOSSE,ossa_cane
    for n,(N,f,c) in M.items():
        for i in range(N):O.append(matrice(f,i/N if c else i/(N-1)))
        J.append(dict(n=n,da=pos,q=N,c=c));pos+=N
    for n,(N,f) in MOSSE.items():
        for i in range(16):O.append(ossa_cane(f(i/16)))
        J.append(dict(n='c_'+n,da=pos,q=16,c=1));pos+=16
    for i in range(8):O.append(matrice(DF.PANCHINA,i/8))      # in fondo: l'ordine e' quello di Scena83K.MOSSE
    J.append(dict(n='panchina',da=pos,q=8,c=1));pos+=8
    import pose_foto as PF
    for n,f,N in PF.POSE:
        for i in range(N):O.append(ossa(f(i/N)))
        J.append(dict(n=n,da=pos,q=N,c=1));pos+=N
    for n,f,N in DF.NUOVE+PF.NUOVE:                                    # 24/12 sera
        for i in range(N):O.append(matrice(f,i/N))
        J.append(dict(n=n,da=pos,q=N,c=1));pos+=N
    return np.stack(O).astype('<f4'),J
if __name__=='__main__':
    D='/home/claude/androcalcio/app/src/main/assets/k83/';O,J=tutte()
    fuori={}
    for n in('corre','corsetta','cammina','tiro','passa','volee','doppio_passo','veronica','tuffoS','tuffoaS','unamanoS','riflessoS','pugni','presa','scivolata','contrasto','affondo','muro','spallata','caduta','guardia'):
        N,f,c=M[n]
        for i in range(N):
            for q in rotture(f(i/N if c else i/(N-1))):fuori.setdefault(n,[]).append(q)
    print('fuori dai limiti umani:',fuori)
    assert np.isfinite(O).all();open(D+'pose.bin','wb').write(O.tobytes());json.dump(J,open(D+'pose.json','w'),separators=(',',':'));print(len(O),'pose',O.nbytes//1024,'KB')
