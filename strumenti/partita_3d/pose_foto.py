"""24/12: pose per la foto di squadra e per il migliore in campo. Aggiunte in fondo a pose.bin / pose.json senza rifare le altre:
python3 pose_foto.py   (si puo' rilanciare: sostituisce solo le sue, al loro posto). Ordine: quello in fondo a Scena83K.MOSSE."""
import sys,json,os
import numpy as np
from scheletro import ossa
D='/home/claude/androcalcio/app/src/main/assets/k83/'
s=lambda k,f=0.:float(np.sin(2*np.pi*(k+f)))
def mani(p,S,Dd,gS,gD):p.update(manoS=S,manoD=Dd,gomitoS=gS,gomitoD=gD)
def conserte(k):
    """in piedi, gambe larghe, braccia conserte, mento alto"""
    b=.006*s(k);p=dict(bacino=[.01*s(k,.25),.935,0],rbacino=[-3,0,0],rbusto=[-4,0,0],rtesta=[-5+1.2*s(k),7*s(k,.1),0],piedeS=[.25,.08,.03],piedeD=[-.25,.08,-.03],puntaS=[.42,-.02,1],puntaD=[-.42,-.02,1],ginocchioS=[.35,0,1],ginocchioD=[-.35,0,1])
    mani(p,[-.055,1.235+b,.235],[.045,1.165+b,.275],[1,-.55,-.1],[-1,-.55,-.1]);return p
def foto_su(k):
    """fila dietro: dritti, braccia lungo i fianchi"""
    p=dict(bacino=[.006*s(k),.955,0],rbusto=[-3,0,0],rtesta=[1+s(k),0,0],piedeS=[.13,.08,0],piedeD=[-.13,.08,0],puntaS=[.22,-.02,1],puntaD=[-.22,-.02,1])
    mani(p,[.275,.93,.03],[-.275,.93,.03],[.6,0,-1],[-.6,0,-1]);return p
def davanti(k,libero):
    """fila davanti (24/12, foto mandata da Marco): gambe larghe, busto in avanti, braccia sulle spalle dei vicini.
    libero: 0 = in mezzo, +1 / -1 = ultimo della fila, con la mano di quel lato appoggiata al ginocchio"""
    b=.004*s(k);p=dict(bacino=[0,.868+b,-.13],rbacino=[15,0,0],rbusto=[21,0,0],rtesta=[-1+.8*s(k),0,0],piedeS=[.25,.08,.03],piedeD=[-.25,.08,.03],puntaS=[.36,-.02,1],puntaD=[-.36,-.02,1],ginocchioS=[.42,0,1],ginocchioD=[-.42,0,1])
    # braccio sinistro sopra la spalla del vicino, mano che si vede davanti; il destro passa dietro la sua schiena, all'altezza delle costole
    S,D=[.565,1.415+b,-.01],[-.50,1.10+b,-.12];gS,gD=[.15,-.75,-.65],[-.7,-.6,-.35]
    if libero<=0:p['ditaS']=[.35,-.80,.48]
    if libero>0:S,gS=[.265,.735,.165],[1,.15,-.3]
    if libero<0:D,gD=[-.265,.735,.165],[-1,.15,-.3]
    mani(p,S,D,gS,gD);return p
def foto_giu(k):return davanti(k,0)
def foto_giuS(k):return davanti(k,1)
def foto_giuD(k):return davanti(k,-1)
# ---- 26/12: pose per foto sempre diverse (richiesta di Marco). Tutte iniziano per foto_: partita.js non sposta chi e' in posa
def gin(k,lato,sin,des):
    """in ginocchio su un ginocchio solo. lato +1: a terra il sinistro; sin, des: cosa fanno le braccia (cos, spalla, fianco, pugno)"""
    b=.004*s(k);t,a=('S','D') if lato>0 else ('D','S')
    p=dict(bacino=[0,.535+b,-.02],rbacino=[2,0,0],rbusto=[-2,0,0],rtesta=[-1+.9*s(k,.2),0,0])
    p['piede'+t]=[lato*.13,.115,-.43];p['punta'+t]=[lato*.05,-.93,.30];p['ginocchio'+t]=[lato*.12,-1,.95]
    p['piede'+a]=[-lato*.17,.08,.33];p['punta'+a]=[-lato*.20,-.02,1];p['ginocchio'+a]=[-lato*.25,.8,1]
    M,G=[],[]
    for q,come in((1,sin),(-1,des)):
        su=(q!=lato)                                              # da quella parte il ginocchio e' alto
        if come=='cos':m,g=([q*.17,.625+b,.33],[q*1,-.1,-.5]) if su else ([q*.15,.60+b,.10],[q*1,.05,-.8])
        elif come=='spalla':m,g=([.555,1.015+b,.03],[.15,-.8,-.6]) if q>0 else ([-.50,.74+b,-.13],[-.7,-.6,-.35])
        elif come=='pugno':m,g=[q*.30,1.36+b,.20],[q*.9,-.7,.1]
        else:m,g=[q*.215,.64+b,.02],[q*1,.1,-.7]
        M.append(m);G.append(g)
    if sin=='spalla':p['ditaS']=[.35,-.80,.48]
    mani(p,M[0],M[1],G[0],G[1]);return p
def acc(k):
    """accosciato: seduto sui talloni, gomiti sulle ginocchia"""
    b=.004*s(k);p=dict(bacino=[0,.375+b,-.17],rbacino=[14,0,0],rbusto=[13,0,0],rtesta=[2+.9*s(k,.3),0,0],piedeS=[.17,.10,.02],piedeD=[-.17,.10,-.01],puntaS=[.36,-.12,1],puntaD=[-.36,-.12,1],ginocchioS=[.55,.45,1],ginocchioD=[-.55,.45,1])
    mani(p,[.075,.47+b,.36],[-.075,.47+b,.36],[1,-.25,.1],[-1,-.25,.1]);return p
def su(k,sin,des):
    """in piedi. braccia: abbraccio, schiena, fianco, lungo, pugno, spalle (sulle spalle di chi sta davanti in ginocchio)"""
    b=.005*s(k);p=dict(bacino=[.006*s(k,.2),.955,0],rbusto=[-2,0,0],rtesta=[1+s(k,.1),0,0],piedeS=[.14,.08,.02],piedeD=[-.14,.08,-.01],puntaS=[.24,-.02,1],puntaD=[-.24,-.02,1])
    M,G=[],[]
    for q,come in((1,sin),(-1,des)):
        if come=='abbraccio':m,g=([.565,1.475+b,.045],[.15,-.8,-.6]) if q>0 else ([-.50,1.17+b,-.15],[-.7,-.6,-.4])
        elif come=='schiena':m,g=[q*.05,.98+b,-.17],[q*1,-.1,-.6]
        elif come=='fianco':m,g=[q*.205,1.050+b,-.015],[q*1,.05,-.45];p['dita'+('S' if q>0 else 'D')]=[-.16*q,-.42,.89]   # 26/12 sera: le dita seguono il fianco, non bucano la maglia
        elif come=='pugno':m,g=[q*.36,1.74+.03*s(k),.13],[q*1,-.3,.15]
        elif come=='spalle':m,g=[q*.21,1.075+b,.46],[q*.9,-.6,-.2]
        else:m,g=[q*.275,.93,.03],[q*.6,0,-1]
        M.append(m);G.append(g)
    if sin=='abbraccio':p['ditaS']=[.35,-.80,.48]
    mani(p,M[0],M[1],G[0],G[1]);return p
CASUALI=[('foto_ginS',lambda k:gin(k,1,'cos','cos')),('foto_ginD',lambda k:gin(k,-1,'cos','cos')),
 ('foto_ginA',lambda k:gin(k,-1,'spalla','spalla')),('foto_ginAS',lambda k:gin(k,-1,'cos','spalla')),('foto_ginAD',lambda k:gin(k,1,'spalla','cos')),
 ('foto_ginP',lambda k:gin(k,-1,'cos','pugno')),('foto_acc',acc),
 ('foto_abb',lambda k:su(k,'abbraccio','abbraccio')),('foto_abbS',lambda k:su(k,'fianco','abbraccio')),('foto_abbD',lambda k:su(k,'abbraccio','fianco')),
 ('foto_sch',lambda k:su(k,'schiena','schiena')),('foto_fia',lambda k:su(k,'fianco','fianco')),('foto_pug',lambda k:su(k,'lungo','pugno')),('foto_spa',lambda k:su(k,'spalle','spalle'))]
POSE=[('conserte',conserte,16),('foto_su',foto_su,12),('foto_giu',foto_giu,12)]
NUOVE=[('foto_giuS',foto_giuS,12),('foto_giuD',foto_giuD,12)]+[(n,f,12) for n,f in CASUALI]   # in fondo a tutte, dopo difesa.NUOVE
if __name__=='__main__':
    J=json.load(open(D+'pose.json'));O=np.fromfile(D+'pose.bin','<f4').reshape(-1,17,3,4);dove={q['n']:q for q in J}
    for n,f,N in POSE+NUOVE:                       # chi c'e' gia' resta al suo posto, le nuove vanno in fondo
        M=np.stack([ossa(f(i/N)) for i in range(N)]).astype('<f4');assert np.isfinite(M).all()
        if n in dove:assert dove[n]['q']==N;O[dove[n]['da']:dove[n]['da']+N]=M
        else:J.append(dict(n=n,da=len(O),q=N,c=1));O=np.concatenate([O,M])
    open(D+'pose.bin','wb').write(O.astype('<f4').tobytes());json.dump(J,open(D+'pose.json','w'),separators=(',',':'));print(len(O),'pose')
