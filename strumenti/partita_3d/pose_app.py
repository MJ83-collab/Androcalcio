"""Pose per lo stile 83Kfake nell'app: tutte le mosse (giocatori e Biagio) come matrici delle ossa -> assets/k83/pose.bin + pose.json"""
import sys,json,os;sys.path.insert(0,os.path.dirname(os.path.abspath(__file__)))
from scheletro import *;import pose as PO
src=open('/home/claude/androcalcio/strumenti/intro_hd/filmato.py').read();a=src.index('def tuffo');exec(src[a:src.index('def linee_area')])
lisc=liscio;B=PO._B;cor=PO.corri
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
# nome: (fotogrammi, funzione, si ripete)
C,U=1,0
M={'fermo':(16,PO.fermo,C),'cammina':(20,lambda k:cor(k,1.5),C),'corre':(20,lambda k:cor(k,6.5),C),'pronto':(12,PO.pronto,C),'tiro':(24,lambda k:PO.chiavi(PO.TIRO,k),U),'passa':(20,lambda k:PO.chiavi(PO.PASSA,k),U),
 'su':(10,PO.su,C),'salto':(12,PO.salto,C),'corre_su':(16,PO.corre_su,C),'corre_pugno':(16,PO.corre_pugno,C),'aereo':(16,PO.aereo,C),'ginocchia':(10,PO.ginocchia,C),'capriola':(20,PO.capriola,C),'disteso':(10,PO.disteso,C),'culla':(12,PO.culla,C),'robot':(4,PO.robot,C),'gallina':(12,PO.gallina,C),'urlo':(8,PO.urlo,C),'deluso1':(6,PO.deluso1,C),'deluso2':(6,PO.deluso2,C),
 'tuffoS':(28,lambda k:tuffo_(k,1),U),'tuffoD':(28,lambda k:tuffo_(k,-1),U),'scivolata':(20,scivola,U),'caduta':(24,cade,U),'testa':(18,testa_,U),'presa':(12,presa_,U),'contrasto':(12,contrasta,U),'spallata':(14,spalla,U),'protesta':(12,protesta,C),'rovesciata':(26,rovescia,U),'tuffo_testa':(20,testa_tuffo,U),'tacco':(14,tacco,U),'controllo':(12,controlla,U),'petto':(12,petto,U)}
def matrice(f,k):
    p=dict(f(k));x=p.pop('_x',0.);return ossa(p,(x,0,0),0.)
def tutte():
    O=[];J=[];pos=0
    from cane import MOSSE,ossa_cane
    for n,(N,f,c) in M.items():
        for i in range(N):O.append(matrice(f,i/N if c else i/(N-1)))
        J.append(dict(n=n,da=pos,q=N,c=c));pos+=N
    for n,(N,f) in MOSSE.items():
        for i in range(16):O.append(ossa_cane(f(i/16)))
        J.append(dict(n='c_'+n,da=pos,q=16,c=1));pos+=16
    return np.stack(O).astype('<f4'),J
if __name__=='__main__':
    D='/home/claude/androcalcio/app/src/main/assets/k83/';O,J=tutte();assert np.isfinite(O).all();open(D+'pose.bin','wb').write(O.tobytes());json.dump(J,open(D+'pose.json','w'),separators=(',',':'));print(len(O),'pose',O.nbytes//1024,'KB')
