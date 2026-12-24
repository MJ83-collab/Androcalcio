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
POSE=[('conserte',conserte,16),('foto_su',foto_su,12),('foto_giu',foto_giu,12)]
NUOVE=[('foto_giuS',foto_giuS,12),('foto_giuD',foto_giuD,12)]   # in fondo a tutte, dopo difesa.NUOVE
if __name__=='__main__':
    J=json.load(open(D+'pose.json'));O=np.fromfile(D+'pose.bin','<f4').reshape(-1,17,3,4);dove={q['n']:q for q in J}
    for n,f,N in POSE+NUOVE:                       # chi c'e' gia' resta al suo posto, le nuove vanno in fondo
        M=np.stack([ossa(f(i/N)) for i in range(N)]).astype('<f4');assert np.isfinite(M).all()
        if n in dove:assert dove[n]['q']==N;O[dove[n]['da']:dove[n]['da']+N]=M
        else:J.append(dict(n=n,da=len(O),q=N,c=1));O=np.concatenate([O,M])
    open(D+'pose.bin','wb').write(O.astype('<f4').tobytes());json.dump(J,open(D+'pose.json','w'),separators=(',',':'));print(len(O),'pose')
