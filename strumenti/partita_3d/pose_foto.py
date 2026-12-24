"""24/12: pose per la foto di squadra e per il migliore in campo. Aggiunte in fondo a pose.bin / pose.json senza rifare le altre:
python3 pose_foto.py   (si puo' rilanciare: sostituisce solo le sue). Ordine: quello in fondo a Scena83K.MOSSE."""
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
    """fila dietro: dritti, mani dietro la schiena"""
    p=dict(bacino=[.006*s(k),.955,0],rbusto=[-3,0,0],rtesta=[1+s(k),0,0],piedeS=[.13,.08,0],piedeD=[-.13,.08,0],puntaS=[.22,-.02,1],puntaD=[-.22,-.02,1])
    mani(p,[.07,.98,-.20],[-.07,.97,-.22],[.8,-.3,-.7],[-.8,-.3,-.7]);return p
def foto_giu(k):
    """fila davanti: piegati, mani sulle ginocchia"""
    b=.005*s(k);p=dict(bacino=[0,.745+b,-.20],rbacino=[26,0,0],rbusto=[31,0,0],rtesta=[-3+s(k),0,0],piedeS=[.27,.08,.04],piedeD=[-.27,.08,.04],puntaS=[.38,-.02,1],puntaD=[-.38,-.02,1],ginocchioS=[.45,0,1],ginocchioD=[-.45,0,1])
    mani(p,[.27,.62,.27],[-.27,.62,.27],[1,.1,-.35],[-1,.1,-.35]);return p
POSE=[('conserte',conserte,16),('foto_su',foto_su,12),('foto_giu',foto_giu,12)]
if __name__=='__main__':
    J=json.load(open(D+'pose.json'));O=np.fromfile(D+'pose.bin','<f4').reshape(-1,17,3,4);nomi=[n for n,_,_ in POSE]
    J=[q for q in J if q['n'] not in nomi];pos=J[-1]['da']+J[-1]['q'];O=[O[:pos]]
    for n,f,N in POSE:
        M=np.stack([ossa(f(i/N)) for i in range(N)]);assert np.isfinite(M).all();O.append(M);J.append(dict(n=n,da=pos,q=N,c=1));pos+=N
    O=np.concatenate(O).astype('<f4');open(D+'pose.bin','wb').write(O.tobytes());json.dump(J,open(D+'pose.json','w'),separators=(',',':'));print(len(O),'pose')
