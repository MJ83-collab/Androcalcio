"""Difensori, portieri, arbitri e reazioni al gol subito: gesti con gli angoli delle articolazioni (articola.py).
Ogni gesto e' una tabella: secondi -> corpo(3: avanti+, giro, verso destra+) bacino(3) busto(3) gambaD(5) gambaS(5) braccioD(4) braccioS(4) testa(2: giu'+, verso sinistra+) aria.
aria = metri sopra il punto in cui il corpo toccherebbe terra: 0 vuol dire appoggiato davvero (lo calcola a_terra), mai affondato ne' sospeso."""
from articola import *
_P=[(4,O['testa']+A(0,.10,.02),.10),(2,A(0,1.36,-.13),.02),(0,A(0,.93,-.12),.03)]
for _i,_s in((0,1),(1,-1)):
    _m=A(_s,1,1);_P+=[(5+_i,O['spalla']*_m,.065),(7+_i,O['gomito']*_m,.045),(9+_i,O['polso']*_m,.035),(9+_i,O['polso']*_m+A(_s*.09,-.12,0),.02),(0,A(_s*.155,.95,0),.035),(13+_i,O['ginocchio']*_m+A(0,0,.02),.055),
        (15+_i,A(_s*.108,.0,.17),.0),(15+_i,A(_s*.10,.0,-.07),.0),(15+_i,A(_s*.10,.05,.05),.03)]
def basso(P):
    """quota del punto piu' basso del corpo con il bacino a zero"""
    M=ossa(dict(P,_y=0.));return min(float((M[i]@np.append(q,1.))[1])-r for i,q,r in _P)
class Clip:
    def __init__(s,righe):s.T=[r[0] for r in righe];s.V=np.array([sum((list(q) for q in r[1:9]),[])+[r[9]] for r in righe],float);s.fine=s.T[-1]
    def __call__(s,x,sp=1):
        """sp=-1: speculare"""
        v=spl(s.T,s.V,x);n=[('D','S'),('S','D')][sp<0];q=lambda a:[float(a[0]),float(a[1]*sp),float(a[2]*sp)];P=dict(bacino=[0.,0.,0.],corpo=q(v[0:3]),rbacino=q(v[3:6]),rbusto=q(v[6:9]),rtesta=[float(v[27]),float(v[28]*sp),0.],mS='pugno',mD='pugno')
        gamba(P,n[0],v[9:14]);gamba(P,n[1],v[14:19]);braccio(P,n[0],v[19:23]);braccio(P,n[1],v[23:27]);P['_y']=-basso(P)+max(0.,float(v[29]));return P
Z=(0,0,0)
# posizione del portiere e del difensore: peso sugli avampiedi, mani pronte
PG=(Z,(16,0,0),(20,0,0),(44,14,8,62,-16),(44,14,8,62,-16),(34,30,24,58),(34,30,24,58),(-14,0),0)
# ---- tuffo verso sinistra (x+): il piede vicino spinge, volo, caduta sul fianco, scivolata, poi si rialza passando dal ginocchio
def tuffo_tab(alto=0.,mani=2):
    f=40*alto;h=.30+.62*alto;b1=(172,10,0,10);b2=(172,8,0,10) if mani==2 else (52,40,20,60)
    return Clip([(0,)+PG,
     (.10,(4,0,-14),(18,0,-4),(20,0,-10),(30,20,10,58,10),(56,18,10,84,-18),(10,40,10,62),(20,46,10,58),(-8,14),0),
     (.20,(2,0,-46+f*.5),(6,0,-6),(6,0,-14),(52,8,4,72,30),(-4,14,0,16,44),(118,40,0,34),(128,34,0,26),(-4,20),.05+.10*alto),
     (.34,(0,0,-78+f),(0,0,-4),(0,4,-10),(34,14,0,58,36),(-8,4,0,16,46),b2,b1,(-10,16),h),
     (.50,(0,0,-86+f*.3),(4,0,0),(8,4,-6),(22,16,0,40,34),(2,4,0,18,40),b2,b1,(-6,14),.10+.22*alto),
     (.60,(2,0,-88),(8,0,2),(14,4,0),(30,14,0,46,24),(16,4,0,34,30),(128,8,0,34),(150,8,0,26),(0,10),0),
     (.90,(4,0,-86),(16,0,2),(24,4,4),(52,12,0,74,14),(36,4,0,62,20),(92,4,20,70),(104,6,10,58),(10,6),0),
     (1.25,(8,0,-80),(20,0,2),(28,2,4),(70,14,0,96,6),(52,6,0,88,10),(70,0,30,96),(82,6,20,84),(12,4),0),
     (1.60,(26,0,-46),(18,0,4),(22,4,10),(84,16,4,104,-6),(58,8,0,112,20),(46,24,20,70),(44,30,0,30),(2,4),0),
     (1.95,(22,0,-12),(12,0,2),(16,2,4),(88,10,4,92,-14),(8,8,0,98,40),(62,14,10,44),(24,26,10,46),(-6,0),0),
     (2.25,(14,0,-2),(14,0,0),(16,0,2),(74,10,6,92,-16),(38,8,4,92,20),(40,20,10,40),(26,24,12,50),(-6,0),0),
     (2.65,)+PG])
TUFFO=tuffo_tab(0.);TUFFO_ALTO=tuffo_tab(1.);UNA_MANO=tuffo_tab(.55,1);TUFFO_FINE=2.65
# riflesso da vicino: si allarga come una stella, gamba e braccio sul lato del tiro
RIFLESSO=Clip([(0,)+PG,
 (.07,Z,(14,0,-3),(14,0,-4),(48,20,12,72,-18),(48,18,12,70,-18),(30,56,10,40),(30,60,10,36),(-10,8),0),
 (.18,(0,0,-10),(10,0,-6),(8,0,-10),(58,26,24,104,-14),(34,50,26,12,-8),(34,84,0,24),(36,96,0,16),(4,14),0),
 (.34,(0,0,-12),(12,0,-6),(12,0,-10),(62,26,24,110,-10),(34,52,26,10,-8),(34,78,0,26),(30,88,0,16),(8,14),0),
 (.62,(4,0,-5),(16,0,-2),(20,0,-4),(62,18,14,92,-16),(56,24,14,76,-16),(32,44,14,48),(32,46,14,48),(-4,6),0),(.95,)+PG])
# uscita alta coi pugni e presa a due mani al petto
PUGNI=Clip([(0,)+PG,
 (.14,(8,0,0),(16,0,0),(20,0,0),(40,6,0,74,-16),(48,6,0,84,-16),(20,16,30,118),(20,16,30,118),(-26,0),0),
 (.30,(6,0,0),(4,0,0),(2,0,0),(-6,4,0,22,44),(76,6,0,96,20),(138,4,30,70),(138,4,30,70),(-24,0),.26),
 (.42,(4,0,0),(2,0,0),(8,0,0),(-8,4,0,18,44),(70,6,0,90,20),(158,2,20,10),(158,2,20,10),(-16,0),.36),
 (.62,(6,0,0),(8,0,0),(14,0,0),(8,6,0,24,20),(40,6,0,52,16),(96,16,20,48),(96,16,20,48),(-4,0),.10),
 (.74,(8,0,0),(16,0,0),(22,0,0),(46,10,4,72,-14),(46,10,4,72,-14),(50,24,20,60),(50,24,20,60),(-4,0),0),(1.05,)+PG])
PRESA=Clip([(0,)+PG,
 (.16,(2,0,0),(18,0,0),(24,0,0),(50,8,4,74,-18),(44,8,4,68,-18),(62,4,20,34),(62,4,20,34),(14,0),0),
 (.32,(4,0,0),(20,0,0),(34,0,0),(56,8,4,82,-18),(50,8,4,76,-18),(52,-6,42,104),(52,-6,42,104),(26,0),0),
 (.70,(2,0,0),(12,0,0),(24,0,0),(34,6,4,52,-14),(28,6,4,46,-14),(40,-8,46,118),(40,-8,46,118),(12,0),0),
 (1.05,Z,(6,0,0),(12,0,0),(18,5,4,26,-6),(12,5,4,20,-6),(34,-6,46,120),(34,-6,46,120),(-2,0),0)])
# ---- scivolata: corsa, si lascia andare sul fianco sinistro, destra tesa sulla palla, striscia, si gira e si rialza
SCIVOLATA=Clip([(0,(6,0,0),(12,10,0),(20,-12,0),(-14,4,0,40,30),(44,4,0,60,0),(34,14,20,84),(-34,14,10,70),(-10,0),0),
 (.12,(-10,0,-8),(6,4,-4),(22,-6,-2),(46,4,0,58,0),(8,10,8,72,10),(-10,44,0,48),(-20,40,0,40),(4,0),0),
 (.26,(-40,0,-16),(4,8,-4),(26,-10,4),(48,0,-4,14,6),(52,28,40,112,24),(22,70,0,40),(-42,34,0,24),(18,0),0),
 (.42,(-56,0,-20),(2,10,-4),(34,-14,6),(33,-4,-6,4,12),(64,36,46,122,30),(34,78,0,34),(-52,30,0,16),(28,4),0),
 (.70,(-56,0,-22),(2,8,-4),(38,-12,6),(36,-2,-6,10,8),(66,36,46,122,30),(30,70,0,40),(-50,32,0,18),(28,4),0),
 (.98,(-34,0,-16),(8,4,0),(40,-6,6),(54,4,4,54,-6),(70,28,34,124,24),(40,40,10,50),(-34,30,0,26),(10,0),0),
 (1.24,(8,0,-12),(18,0,2),(34,0,8),(92,8,6,98,-14),(48,12,6,116,30),(58,18,10,46),(20,30,0,24),(-10,0),0),
 (1.48,(18,0,-2),(14,0,0),(22,0,2),(76,6,4,90,-16),(12,6,2,60,36),(20,16,14,72),(44,16,14,66),(-14,0),0),
 (1.75,(6,0,0),(10,0,0),(14,0,0),(22,5,2,36,-8),(12,5,2,24,-6),(14,14,14,58),(14,14,14,58),(-6,0),0)])
# ---- contrasto: passo dentro, piede di piatto bloccato sulla palla, spalla che spinge
CONTRASTO=Clip([(0,Z,(14,0,0),(18,0,0),(34,8,6,52,-12),(34,10,8,52,-14),(26,34,14,54),(26,34,14,54),(10,0),0),
 (.12,(6,0,0),(14,-14,0),(18,8,0),(-14,10,34,56,0),(48,8,6,62,-18),(-26,40,0,40),(36,48,10,50),(16,0),0),
 (.26,(12,0,3),(16,10,-3),(26,-12,-3),(40,8,54,26,-12),(42,8,6,70,-20),(26,62,10,44),(-22,52,10,40),(20,0),0),
 (.40,(14,0,4),(16,14,-3),(28,-14,-4),(48,8,52,20,-12),(38,8,6,64,-14),(24,60,10,46),(-26,52,10,42),(20,0),0),
 (.62,(6,0,0),(12,4,0),(18,-4,0),(30,6,14,46,-6),(20,6,4,36,-4),(20,26,14,62),(12,26,14,62),(4,0),0)])
# affondo: allunga la gamba per rubare palla o chiudere la linea di passaggio, poi recupera
AFFONDO=Clip([(0,Z,(14,0,0),(18,0,0),(34,8,6,52,-12),(34,10,8,52,-14),(26,34,14,54),(26,34,14,54),(10,0),0),
 (.18,(4,0,3),(12,12,4),(24,-8,-4),(62,16,16,20,0),(26,16,10,84,-20),(-18,58,0,30),(48,60,10,36),(18,0),0),
 (.32,(6,0,4),(12,18,4),(30,-12,-6),(68,18,18,6,6),(20,18,10,100,-18),(-28,66,0,24),(52,64,10,30),(22,0),0),
 (.50,(6,0,2),(14,10,2),(28,-6,-3),(60,14,14,34,-6),(30,14,10,92,-20),(0,44,8,40),(38,46,10,42),(14,0),0),
 (.80,Z,(14,0,0),(18,0,0),(34,8,6,52,-12),(34,10,8,52,-14),(26,34,14,54),(26,34,14,54),(10,0),0)])
# muro: si gira di fianco, gamba alta sulla traiettoria, braccia dietro la schiena per non fare rigore
MURO=Clip([(0,Z,(14,0,0),(18,0,0),(34,8,6,52,-12),(34,10,8,52,-14),(26,34,14,54),(26,34,14,54),(6,0),0),
 (.14,(0,0,6),(10,18,2),(12,24,4),(46,24,10,56,0),(22,6,4,36,-8),(-34,14,60,74),(-34,14,60,74),(-4,-10),0),
 (.30,(-4,0,10),(6,30,4),(8,40,8),(62,34,14,18,10),(2,4,0,14,20),(-38,12,70,80),(-38,12,70,80),(6,-26),.10),
 (.46,(-2,0,8),(8,24,4),(12,32,8),(46,28,12,34,8),(12,4,0,24,4),(-36,14,60,74),(-36,14,60,74),(12,-20),.02),
 (.75,Z,(12,4,0),(16,4,0),(28,8,6,44,-10),(28,8,6,44,-10),(14,22,14,56),(14,22,14,56),(2,0),0)])
# spallata: corre e carica la spalla sinistra
SPALLATA=Clip([(0,(8,0,0),(12,6,0),(18,-8,0),(-16,4,0,44,30),(40,4,0,56,0),(32,14,20,86),(-32,14,10,70),(-6,0),0),
 (.20,(10,0,-14),(12,-6,-4),(20,14,-8),(36,8,4,50,0),(-12,10,0,26,30),(-20,34,0,60),(16,-2,30,86),(-2,20),0),
 (.36,(10,0,-20),(14,-10,-4),(20,22,-12),(-6,14,0,32,30),(46,4,0,58,-8),(10,56,0,50),(8,-8,40,96),(0,24),0),
 (.55,(10,0,-9),(12,4,-2),(18,4,-4),(40,6,2,54,-4),(-14,6,0,34,30),(-18,34,10,60),(20,22,14,70),(-4,8),0),
 (.80,(8,0,0),(12,6,0),(18,-8,0),(-16,4,0,44,30),(40,4,0,56,0),(32,14,20,86),(-32,14,10,70),(-6,0),0)])
# caduta dopo un fallo: gamba agganciata, mani avanti, rotola su un fianco, si tiene la caviglia, si rialza
CADUTA=Clip([(0,(10,0,0),(12,8,0),(20,-10,0),(-16,4,0,50,30),(42,4,0,58,0),(34,16,20,80),(-30,16,10,60),(-6,0),0),
 (.16,(38,0,4),(12,0,0),(24,0,0),(-18,6,0,88,40),(4,6,0,52,40),(74,30,10,30),(66,34,10,30),(-22,0),0),
 (.32,(70,0,10),(4,0,0),(8,0,4),(-6,8,0,58,40),(6,8,0,34,40),(84,48,0,96),(78,50,0,100),(-34,0),0),
 (.52,(78,0,44),(6,0,6),(14,0,8),(24,10,0,62,30),(14,8,0,48,30),(40,10,20,110),(50,10,20,90),(-14,0),0),
 (.80,(40,0,78),(14,0,4),(28,0,6),(62,2,4,96,10),(48,10,0,84,16),(30,0,20,96),(62,6,20,60),(14,0),0),
 (1.15,(24,0,70),(18,0,4),(36,0,6),(84,0,6,112,0),(58,10,0,96,10),(50,-6,20,60),(70,6,10,34),(20,0),0),
 (1.45,(26,0,34),(18,0,0),(30,0,0),(70,12,6,112,14),(88,10,6,102,-10),(34,30,0,26),(52,18,10,48),(4,0),0),
 (1.75,(20,0,4),(14,0,0),(20,0,0),(8,6,2,94,38),(86,8,4,92,-14),(18,22,10,50),(54,12,10,44),(-6,0),0),
 (2.10,(4,0,0),(8,0,0),(14,0,0),(14,5,2,26,-6),(20,5,2,32,-8),(12,14,14,50),(16,14,14,50),(6,0),0)])
# ---- marcatura: passo laterale basso, busto girato a tre quarti, un braccio che tiene la distanza (ciclo di un secondo)
def _guardia(k):
    c=2*np.pi*k;s=np.sin(c);u=max(0,s);w=max(0,-s);q=np.cos(c)
    P=dict(bacino=[0,0,0],corpo=[0,0,0],rbacino=[17,10+4*q,2*s],rbusto=[22,-4-4*q,-3*s],rtesta=[4,-6,0],mS='aperta',mD='aperta')
    gamba(P,'D',(40+14*u,17-9*q,12,60+30*u,-14+22*u));gamba(P,'S',(46+14*w,17+9*q,14,66+30*w,-16+22*w))
    braccio(P,'D',(6+10*s,24,16,62));braccio(P,'S',(34-10*s,28,14,56));P['_y']=-basso(P);return P
GUARDIA=lambda k:_guardia(k%1)
# marcatura stretta: a contatto, mano sul fianco dell'avversario
def ADDOSSO(k):
    c=2*np.pi*k;P=dict(bacino=[0,0,0],corpo=[4,0,-4],rbacino=[14,-10,0],rbusto=[18,14+3*np.sin(c),-3],rtesta=[4,8,0],mS='aperta',mD='aperta');gamba(P,'D',(30,12,8,46+4*np.sin(c),-12));gamba(P,'S',(34,16,10,50-4*np.sin(c),-14));braccio(P,'D',(-6,20,12,54));braccio(P,'S',(50,16,22,62+6*np.sin(c)));P['_y']=-basso(P);return P
# ---- in piedi: arbitro, allenatori e chi ha subito il gol. (bacino, busto, gambaD, gambaS, braccioD, braccioS, testa)
def fermo_(rb,rt,gd,gs,bd,bs,te,corpo=(0,0,0),md='pugno',ms='pugno'):
    P=dict(bacino=[0,0,0],corpo=list(map(float,corpo)),rbacino=list(map(float,rb)),rbusto=list(map(float,rt)),rtesta=[float(te[0]),float(te[1]),0.],mS=ms,mD=md);gamba(P,'D',gd);gamba(P,'S',gs);braccio(P,'D',bd);braccio(P,'S',bs);P['_y']=-basso(P);return P
G1,G2=(4,5,6,8,0),(2,7,8,6,0)
on=lambda k,a=1.,f=1,z=0.:a*np.sin(2*np.pi*(k*f+z))
FISCHIO=lambda k:fermo_((0,0,0),(-2,0,0),G1,G2,(172+on(k,2),8,0,6),(58,-12,44,126),(-6,0),md='aperta')          # fischietto in bocca, braccio su
PUNIZIONE=lambda k:fermo_((0,-8,0),(2,-14,0),(10,5,6,14,0),G2,(88+on(k,2),6,0,4),(56,-12,44,126),(0,-10),md='aperta')
CARTELLINO=lambda k:fermo_((0,6,0),(-4,8,0),(10,5,6,12,0),G2,(166+on(k,3,2),4,0,8),(6,10,10,24),(-10,0))
VANTAGGIO=lambda k:fermo_((6,0,0),(10,0,0),(24,5,4,30,0),(-10,5,4,16,14),(74+on(k,8,2),16,0,14),(74+on(k,8,2),16,0,14),(-6,0),md='aperta',ms='aperta')
CALMA=lambda k:fermo_((2,0,0),(8,0,0),G1,G2,(48+on(k,9,2),22,0,30),(48+on(k,9,2),22,0,30),(2,on(k,6)),md='aperta',ms='aperta')          # palmi in giu': state calmi
CAPELLI=lambda k:fermo_((-4,0,0),(-10+on(k,2),on(k,5),0),G1,G2,(116,52,40,136),(116,52,40,136),(-14+on(k,4),on(k,8)))              # mani nei capelli
def FIANCHI(k):                                                                                                                        # mani sui fianchi, scuote la testa (26/12 sera: dita lungo il fianco)
    a=float(np.sin(2*np.pi*k));p=dict(bacino=[.010*a,.950,0],rbacino=[1,3*a,0],rbusto=[5,5*a,0],rtesta=[14,14*a,0],piedeS=[.16,.082,.03],piedeD=[-.15,.082,-.02],puntaS=[.24,-.02,1],puntaD=[-.22,-.02,1],ginocchioS=[.20,0,1],ginocchioD=[-.18,0,1])
    for q,l in((1,'S'),(-1,'D')):p['mano'+l]=[q*.208+.010*a,1.050,-.010+q*-.012*a];p['gomito'+l]=[q,.05,-.45];p['dita'+l]=[-.16*q,-.42,.89]
    return p
PIEGATO=lambda k:fermo_((30,0,0),(48+on(k,3),0,0),(62,8,6,36,-10),(62,8,6,36,-10),(34,10,10,12),(34,10,10,12),(14+on(k,3),0))          # mani sulle ginocchia
RABBIA=lambda k:fermo_((8,on(k,8,2),0),(14,on(k,14,2),0),(18,8,6,30,-4),(18,10,8,30,-4),(44-on(k,46,2),18,10,70),(30-on(k,30,2),18,10,80),(12,0))   # pugni giu' con rabbia
def _battito(k):
    """0 = mani a contatto, 1 = aperte: si toccano un istante, si aprono in fretta, tornano piu' veloci"""
    k%=1.;return 0. if k<.10 else float(np.sin(np.pi*((k-.10)/.90)**.80))**.85
def APPLAUSO(k):
    """batte le mani davanti al petto (rifatto il 26/12: prima le mani restavano una dentro l'altra e non si aprivano mai). Tre battute per giro"""
    a=_battito(k*3);P=fermo_((3,on(k,3),0),(7+1.5*(1-a),on(k,5),0),G1,(8,8,8,12,0),(40,8,46,84),(40,8,46,84),(-3+2*(1-a),on(k,12)))
    B=np.array([0.,1.225+.006*on(k,1),.375]);x=.105*a       # punto dove si incontrano i palmi (dal centro del petto) e apertura
    for n,s in(('S',1),('D',-1)):
        t=.30*a;P['posa'+n]=((s*(.10+.30*a),.62-s*.10,.76),(-s*np.cos(t),.10*a,s*0.-.35*a));P['mano'+n]=[s*(_PALMO+x),B[1]-.072-s*.010,B[2]-.075-.02*a+s*.004];P['gomito'+n]=[s*.55,-.75,-.35]
    P['manoS'],P['manoD']=[list(np.array(P[m])+np.array([0,P0,0])) for m,P0 in(('manoS',-1.0),('manoD',-1.0))];return P
_PALMO=.0145   # mezza mano: i palmi si toccano (2 mm) e non si attraversano mai
INCITA=lambda k:fermo_((6,-6,0),(8,on(k,8),0),(14,8,6,20,0),(4,9,8,10,0),(84+on(k,22,2),26,6,84-on(k,20,2)),(62+on(k,14,2),26,6,72),(-6,on(k,18)),md='aperta',ms='aperta')   # su, su, avanti!
def INDICA(k):                                                                                                                         # indica il centrocampo: si riparte (rifatta 26/12 sera: i piedi erano girati di lato)
    a=float(np.sin(2*np.pi*k));b=.004*a
    return dict(bacino=[-.012,.945+b*.5,0],rbacino=[1,3,0],rbusto=[2,7,0],rtesta=[-2,-6+2*a,0],piedeS=[.135,.082,-.03],piedeD=[-.135,.082,.05],puntaS=[.20,-.02,1],puntaD=[-.17,-.02,1],ginocchioS=[.17,0,1],ginocchioD=[-.15,0,1],
        manoD=[-.30+.012*a,1.40+.016*a,.53],gomitoD=[-.55,-.75,-.1],manoS=[.265,.985+b,.10],gomitoS=[.55,-.1,-1],ditaD=[-.05,.02,1],mS='pugno',mD='aperta')
CONSOLA=lambda k:fermo_((8,0,0),(12,on(k,4),0),(12,6,4,16,0),G2,(66+on(k,6,2),14,16,30),(20,16,10,40),(12,-10),md='aperta')            # mano sulla spalla del compagno
def PANCHINA(k):                                                                                                                       # riserve sedute in panchina
    P=dict(bacino=[0,0,0],corpo=[0,0,0],rbacino=[-4,0,0],rbusto=[8+on(k,2),0,0],rtesta=[2,on(k,14),0]);gamba(P,'D',(88,9,4,86,4));gamba(P,'S',(88,9,4,86,4));braccio(P,'D',(34,8,14,56));braccio(P,'S',(34,8,14,56));P['_y']=-basso(P);return P
def SEDUTO_GOL(k):                                                                                                                     # portiere seduto, gomiti sulle ginocchia
    P=dict(bacino=[0,0,0],corpo=[-34,0,0],rbacino=[0,0,0],rbusto=[56+on(k,2),0,0],rtesta=[52+on(k,3),0,0],mS='pugno',mD='pugno');gamba(P,'D',(104,14,8,112,10));gamba(P,'S',(96,16,10,102,10));braccio(P,'D',(62,16,30,70));braccio(P,'S',(62,16,30,70));P['_y']=-basso(P);return P
def SU(k):                                                                                                                             # braccia al cielo: distese, pugni, molleggia
    b=.5+.5*np.sin(4*np.pi*k);r=on(k,1);return fermo_((-3,0,2*r),(-8,4*r,-3*r),(12+8*b,7,6,22+14*b,-4),(10+8*b,8,8,20+14*b,-4),(164+6*r,17,0,16+10*b),(164-6*r,17,0,16+10*b),(-14,8*r))
def PUGNO(k):                                                                                                                          # un pugno in alto, l'altro stretto al fianco
    b=.5+.5*np.sin(4*np.pi*k);r=on(k,1);return fermo_((-2,-6,1),(-6,-6+3*r,-2),(8+3*b,8,8,14+4*b,0),(5,9,8,10,0),(92+14*b,24,8,104-10*b),(10,16,22,84+4*b),(-8,6+4*r))   # gomito piegato, pugno all'altezza della testa: mai il braccio teso
def VIGILE(k):                                                                                                                         # segue il gioco: ginocchia morbide, gomiti vicini al corpo
    r=on(k,1);return fermo_((9,3*r,1.5*r),(11,-3*r,-1.5*r),(24+3*r,8,8,34+4*r,-6),(20-3*r,9,9,30-4*r,-6),(4+5*r,11,16,48),(8-5*r,11,16,52),(-6,4*r))
def CURA(k):                                                                                                                           # medico in ginocchio accanto al ferito, mani sulla gamba
    r=on(k,1,2);P=dict(bacino=[0,0,0],corpo=[0,0,0],rbacino=[24,0,0],rbusto=[44+2*r,3*r,0],rtesta=[14,5*on(k,1),0]);gamba(P,'D',(18,8,4,112,40));gamba(P,'S',(96,10,6,108,-6));braccio(P,'D',(62+7*r,4,14,24));braccio(P,'S',(58-7*r,4,14,26));P['_y']=-basso(P);return P
def FERITO(k):                                                                                                                         # sulla schiena, si tiene il ginocchio e si dondola
    r=on(k,1);P=dict(bacino=[0,0,0],corpo=[-88+2*r,0,5*r],rbacino=[2,0,0],rbusto=[20+3*r,0,0],rtesta=[20+6*on(k,1,2),8*r,0]);gamba(P,'D',(92+5*r,2,2,104,14));gamba(P,'S',(46-5*r,12,14,86,6));braccio(P,'D',(44,4,14,20));braccio(P,'S',(56,0,34,22));P['_y']=-basso(P);P['bacino']=[0,0,0];return P
def BARELLATO(k):                                                                                                                      # sdraiato sulla barella, un braccio sulla fronte
    r=on(k,1);P=dict(bacino=[0,0,0],corpo=[-90,0,0],rbacino=[0,0,0],rbusto=[4+r,0,0],rtesta=[8,10*r,0]);gamba(P,'D',(34,3,3,58,16));gamba(P,'S',(2,3,6,6,24));braccio(P,'D',(150,20,60,128));braccio(P,'S',(4,7,10,16));P['_y']=-basso(P);return P
def TIENE(k):                                                                                                                          # portiere in piedi con la palla fra le braccia (le mani le mette il motore sulla palla)
    r=on(k,1);return fermo_((3,2*r,1*r),(6,-2*r,-1*r),(9,7,8,14,-2),(5,8,9,9,-1),(34,2,44,112),(34,2,44,112),(-4,14*r))
NUOVE=[('vigile',VIGILE,16),('pugno',PUGNO,12),('cura',CURA,12),('ferito',FERITO,16),('barellato',BARELLATO,8),('tiene',TIENE,12)]
if __name__=='__main__':
    for n,c in dict(TUFFO=TUFFO,TUFFO_ALTO=TUFFO_ALTO,UNA_MANO=UNA_MANO,RIFLESSO=RIFLESSO,PUGNI=PUGNI,PRESA=PRESA,SCIVOLATA=SCIVOLATA,CONTRASTO=CONTRASTO,AFFONDO=AFFONDO,MURO=MURO,SPALLATA=SPALLATA,CADUTA=CADUTA).items():
        r={};y=[]
        for x in np.linspace(0,c.fine,40):
            P=c(x);y.append(P['_y'])
            for a,b in rotture(P):r.setdefault(a,[]).append(b)
        if n in('CADUTA','SCIVOLATA'):
            for x in(.16,.26,.32,.42,.52,.8,1.15):M=ossa(dict(c(x),_y=0.));L=sorted((round(float((M[i]@np.append(q,1.))[1])-w,2),j) for j,(i,q,w) in enumerate(_P))[:3];print('   ',x,round(c(x)['_y'],2),L)
        print(n,'%.2f s'%c.fine,'bacino',np.round(y[::5],2),r)
