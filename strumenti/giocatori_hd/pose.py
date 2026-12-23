"""Pose dei giocatori: corsa e esultanza. Ogni voce: nome -> (fotogrammi, funzione(k da 0 a 1) -> posa)."""
import os,sys,importlib.util
import numpy as np
QUI=os.path.dirname(os.path.abspath(__file__));INTRO=os.path.join(QUI,'..','intro_hd');sys.path.insert(0,INTRO)
def _passo():   # passo() vive in filmato.py, che però all'avvio disegna: prendo solo le prime funzioni
    s=open(os.path.join(INTRO,'filmato.py')).read();a=s.index('liscio=');b=s.index('def testo_px');d={'np':np};exec(s[a:b],d);return d
_d=_passo();passo,tra,chiavi,liscio=_d['passo'],_d['tra'],_d['chiavi'],_d['liscio']
sin=lambda x:float(np.sin(2*np.pi*x))
cos=lambda x:float(np.cos(2*np.pi*x))
def corri(k,v=6.5,**s):
    p=passo(k*min(4.6,max(1.,1+.37*v)),v)
    if v>2:   # braccia piegate ad angolo retto: mano al mento davanti, al fianco dietro
        for n,l,o in(('S',1,-cos(k-.86)),('D',-1,cos(k-.86))):f=.5+.5*o;p['mano'+n]=[l*(.31-.13*f),1.04+.27*f-.10*np.sin(np.pi*f)*.5,-.13+.49*f];p['gomito'+n]=[l*.45,-.5,-1]
    p.update(s);return p
PIEDI=dict(piedeS=[.13,.08,.02],piedeD=[-.13,.08,-.02])
def fermo(k):
    r=sin(k);return dict(PIEDI,bacino=[.012*r,.978+.006*cos(k*2),0],rbacino=[2,0,1.2*r],rbusto=[3+1.2*sin(k),0,-1.5*r],rtesta=[-2,3*r,0],manoS=[.33,.93+.012*r,.10],manoD=[-.33,.93+.012*r,.10],gomitoS=[.6,-.2,-1],gomitoD=[-.6,-.2,-1],palmoS=[-1,0,0],palmoD=[1,0,0],mS='pugno',mD='pugno')
def pronto(k):   # basso, gambe larghe, braccia aperte: portiere e difensore in attesa
    a=sin(k);return dict(bacino=[.03*a,.80+.012*cos(2*k),-.04],rbacino=[18,0,2*a],rbusto=[14,0,2*a],rtesta=[-22,0,0],manoS=[.50,1.02+.03*a,.30],manoD=[-.50,1.02-.03*a,.30],gomitoS=[.8,-.3,-.8],gomitoD=[-.8,-.3,-.8],palmoS=[-.3,0,1],palmoD=[.3,0,1],dirS=[.2,.5,.8],dirD=[-.2,.5,.8],piedeS=[.30,.08,.04],piedeD=[-.30,.08,.0],ginocchioS=[.4,0,1],ginocchioD=[-.4,0,1],ciglia=.8)
def corre_su(k):
    o=cos(k-.86);return corri(k,5.5,manoS=[.40+.05*o,1.83,.10],manoD=[-.40+.05*o,1.83,.10],gomitoS=[1,-.1,-.2],gomitoD=[-1,-.1,-.2],bocca=1.,ciglia=-.5,rtesta=[-12,5*o,0],palmoS=[0,0,1],palmoD=[0,0,1])
def corre_pugno(k):
    p=corri(k,6.);o=cos(k-.86);p.update(manoD=[-.24,1.93+.03*o,.08],gomitoD=[-1,-.1,-.1],mD='pugno',bocca=.95,ciglia=.4,rtesta=[-12,4*o,0]);return p
def aereo(k):
    s=sin(k);return corri(k,5.5,rbusto=[14,0,9*s],rtesta=[-12,0,-5*s],manoS=[.72,1.40+.10*s,-.04],manoD=[-.72,1.40-.10*s,-.04],gomitoS=[.2,-.2,-1],gomitoD=[-.2,-.2,-1],mS='aperta',mD='aperta',palmoS=[0,-1,0],palmoD=[0,-1,0],bocca=.8,ciglia=-.5)
def su(k):
    a=sin(k);b=sin(k+.25);return dict(PIEDI,bacino=[.02*a,.970+.012*sin(2*k),0],rbacino=[-2,0,2*a],rbusto=[-6,0,-3*a],rtesta=[-12,6*a,0],manoS=[.34+.10*a,1.90-.05*abs(a),.06],manoD=[-.34+.10*a,1.90-.05*abs(a),.06],gomitoS=[1,-.1,-.2],gomitoD=[-1,-.1,-.2],bocca=.7+.3*abs(b),ciglia=-.5,palmoS=[0,0,1],palmoD=[0,0,1])
def salto(k):
    """0 = a terra piegato, 0,5 = nel punto più alto (il gioco alza la figura)"""
    h=np.sin(np.pi*k)**.7;g=1-h
    return dict(bacino=[0,.95-.16*g,-.03*g],rbacino=[14*g-4,0,0],rbusto=[12*g-10*h,0,0],rtesta=[-10,0,0],manoS=[.36-.08*h,1.35+.60*h,.22*g+.04],manoD=[-.36+.08*h,1.35+.60*h,.22*g+.04],gomitoS=[1,-.3,-.3],gomitoD=[-1,-.3,-.3],mS='pugno',mD='pugno',
        piedeS=[.15,.08+.16*h,.03-.30*h],piedeD=[-.15,.08+.03*h,-.02-.05*h],puntaS=[.12,-1.1*h-.05,1-.6*h],puntaD=[-.12,-1.3*h-.05,1-.5*h],bocca=.5+.5*h,ciglia=-.4,occhi=1.1-.3*h)
def ginocchia(k):
    a=sin(k);b=abs(a);return dict(bacino=[0,.5,-.08],rbacino=[-14,0,1.5*a],rbusto=[-20-5*b,0,3*a],rtesta=[-14,6*a,3],manoS=[.62-.10*b,1.52+.17*b,.08],manoD=[-.62+.10*b,1.52+.17*b,.08],gomitoS=[1,-.2,-.3],gomitoD=[-1,-.2,-.3],mS='pugno',mD='pugno',piedeS=[.24,.09,-.42],piedeD=[-.24,.09,-.42],
        ginocchioS=[.3,-.35,1],ginocchioD=[-.3,-.35,1],puntaS=[.1,-.25,-1],puntaD=[-.1,-.25,-1],bocca=1.,occhi=.75,ciglia=-.6)
def capriola(k):
    """giro completo in avanti attorno al bacino; raccolto a metà"""
    r=np.sin(np.pi*k)**.8;p=dict(bacino=[0,0,0],rbacino=[30*r,0,0],rbusto=[34*r,0,0],rtesta=[26*r-6,0,0],manoS=[.32-.06*r,.86-.92*r,.10+.40*r],manoD=[-.32+.06*r,.86-.92*r,.10+.40*r],gomitoS=[1,0,.2],gomitoD=[-1,0,.2],mS='aperta',mD='aperta',
        piedeS=[.12,-.87+.52*r,.05+.18*r],piedeD=[-.12,-.87+.52*r,-.05+.26*r],puntaS=[.1,-.8*r,1],puntaD=[-.1,-.8*r,1],bocca=.6,ciglia=.5)
    p['corpo']=[360*liscio(k),0,0];p['_y']=.95;return p
def disteso(k):
    a=sin(k);return dict(corpo=[88,0,0],_y=.17,_z=.48,bacino=[0,-.75,0],rbacino=[-4,0,0],rbusto=[-16,0,2*a],rtesta=[-46,8*a,0],manoS=[.34+.05*a,.62,-.05],manoD=[-.34+.05*a,.62,-.05],gomitoS=[1,0,-.1],gomitoD=[-1,0,-.1],palmoS=[0,0,1],palmoD=[0,0,1],
        piedeS=[.17,-1.58,-.05-.12*max(0,a)],piedeD=[-.17,-1.58,-.05-.12*max(0,-a)],puntaS=[.1,-1,.1],puntaD=[-.1,-1,.1],ginocchioS=[0,0,1],ginocchioD=[0,0,1],bocca=1.,ciglia=-.4)
def culla(k):
    a=sin(k);return dict(PIEDI,bacino=[.05*a,.965,0],rbacino=[2,0,3*a],rbusto=[4,8*a,-5*a],rtesta=[12,10*a,4*a],manoS=[-.10+.13*a,1.17+.05*a,.33],manoD=[.10+.13*a,1.10-.05*a,.30],gomitoS=[1,-.5,.1],gomitoD=[-1,-.5,.1],palmoS=[0,1,0],palmoD=[0,1,0],dirS=[-1,.1,.1],dirD=[1,.1,.1],bocca=.25,ciglia=-.5)
def robot(k):
    i=int(k*4+.01)%4;g=dict(PIEDI,bacino=[0,.975-.07*(i%2),0],rbusto=[0,[24,0,-24,0][i],0],rtesta=[0,[-24,0,24,0][i],0],bocca=.15,ciglia=.3)
    U=([.36,1.66,.26],[1,0,0],[0,1,.1]);J=([.36,.94,.26],[1,.2,0],[0,-1,.1]);a,b=[(U,J),(U,U),(J,U),(J,J)][i]
    f=lambda q:[-q[0],q[1],q[2]]
    g.update(manoS=a[0],gomitoS=a[1],dirS=a[2],manoD=f(b[0]),gomitoD=f(b[1]),dirD=b[2]);return g
def gallina(k):
    a=sin(k);b=abs(a);return dict(bacino=[0,.80+.05*b,-.05],rbacino=[20,0,0],rbusto=[14,0,0],rtesta=[-30+14*a,0,0],manoS=[.20,1.22+.04*a,.12],manoD=[-.20,1.22+.04*a,.12],gomitoS=[1,-.5+1.3*b,-.3],gomitoD=[-1,-.5+1.3*b,-.3],mS='pugno',mD='pugno',piedeS=[.2,.08+.12*max(0,a),.06],piedeD=[-.2,.08+.12*max(0,-a),.06],ginocchioS=[.5,0,1],ginocchioD=[-.5,0,1],bocca=.6,ciglia=-.5)
def urlo(k):
    a=sin(k);return dict(bacino=[0,.90,0],rbacino=[4,0,0],rbusto=[-10+4*a,0,0],rtesta=[-20,3*a,0],manoS=[.42,1.18+.04*a,.34],manoD=[-.42,1.18+.04*a,.34],gomitoS=[1,-.3,-.6],gomitoD=[-1,-.3,-.6],mS='pugno',mD='pugno',palmoS=[0,1,.2],palmoD=[0,1,.2],piedeS=[.24,.08,.10],piedeD=[-.24,.08,-.08],bocca=1.,occhi=.6,ciglia=1.3)
def deluso1(k):   # mani sui fianchi, testa bassa
    a=sin(k);return dict(PIEDI,bacino=[.02,.972,0],rbacino=[2,0,3],rbusto=[12+1.5*a,0,-3],rtesta=[30+2*a,0,0],manoS=[.19,1.02,.06],manoD=[-.19,1.02,.06],gomitoS=[1,-.1,-.5],gomitoD=[-1,-.1,-.5],mS='pugno',mD='pugno',ciglia=-1.)
def deluso2(k):   # mani in testa
    a=sin(k);return dict(PIEDI,bacino=[0,.972,0],rbusto=[-3+1.5*a,0,0],rtesta=[4+6*a,0,0],manoS=[.10,1.77,-.01],manoD=[-.10,1.77,-.01],gomitoS=[1,.25,.3],gomitoD=[-1,.25,.3],dirS=[-.8,.4,-.3],dirD=[.8,.4,-.3],palmoS=[0,-1,0],palmoD=[0,-1,0],bocca=.4,ciglia=-1.4)
_B=dict(gomitoS=[.6,-.3,-.7],gomitoD=[-.6,-.3,-.7],mS='aperta',mD='aperta',palmoS=[0,-1,.3],palmoD=[0,-1,.3],piedeS=[.12,.08,.04],puntaS=[.12,-.05,1],ginocchioS=[.15,0,1],ginocchioD=[-.15,0,1],ciglia=.8)
TIRO=[(0.,dict(_B,bacino=[.02,.93,-.10],rbacino=[8,-6,0],rbusto=[8,10,0],rtesta=[8,0,0],manoS=[.42,1.18,.28],manoD=[-.42,1.08,-.10],piedeD=[-.13,.26,-.42],puntaD=[-.1,-.8,.6],bocca=.1)),
 (.38,dict(_B,bacino=[.03,.92,-.06],rbacino=[12,-22,4],rbusto=[-4,34,4],rtesta=[14,-10,0],manoS=[.66,1.42,.26],manoD=[-.48,1.12,-.34],piedeD=[-.20,.60,-.60],puntaD=[-.15,-1,-.35],bocca=.25)),
 (.60,dict(_B,bacino=[.04,.93,.02],rbacino=[2,8,5],rbusto=[16,-6,4],rtesta=[14,0,0],manoS=[.62,1.30,-.02],manoD=[-.56,1.22,-.08],piedeD=[-.08,.13,.34],puntaD=[0,-.75,.8],bocca=.5)),
 (.72,dict(_B,bacino=[.04,.95,.05],rbacino=[-8,22,5],rbusto=[8,-26,5],rtesta=[4,6,0],manoS=[.52,1.18,-.26],manoD=[-.60,1.36,.20],piedeD=[.0,.62,.76],puntaD=[.05,.25,1],bocca=.6,piedeS=[.12,.10,.02],puntaS=[.12,-.35,1])),
 (.84,dict(_B,bacino=[.04,.97,.08],rbacino=[-14,30,5],rbusto=[-2,-34,5],rtesta=[-2,8,0],manoS=[.46,1.14,-.34],manoD=[-.52,1.42,.34],piedeD=[.10,.92,.74],puntaD=[.1,.7,.8],bocca=.6,piedeS=[.12,.13,.0],puntaS=[.12,-.6,.9])),
 (1.,dict(_B,bacino=[.02,.95,.08],rbacino=[2,8,2],rbusto=[8,-8,0],rtesta=[0,0,0],manoS=[.40,1.12,.0],manoD=[-.42,1.16,.14],piedeD=[-.08,.24,.40],puntaD=[0,0,1],bocca=.3))]
PASSA=[(0.,dict(_B,bacino=[.02,.93,-.06],rbacino=[6,-4,0],rbusto=[6,6,0],rtesta=[14,0,0],manoS=[.40,1.06,.18],manoD=[-.40,1.02,-.02],piedeD=[-.14,.18,-.26],puntaD=[-.5,-.4,.7])),
 (.38,dict(_B,bacino=[.03,.92,-.03],rbacino=[8,-16,3],rbusto=[4,18,3],rtesta=[18,0,0],manoS=[.52,1.18,.20],manoD=[-.46,1.04,-.22],piedeD=[-.20,.34,-.42],puntaD=[-.8,-.3,.4])),
 (.60,dict(_B,bacino=[.04,.93,.0],rbacino=[4,4,4],rbusto=[10,-4,3],rtesta=[18,0,0],manoS=[.52,1.14,-.02],manoD=[-.50,1.08,-.02],piedeD=[-.08,.13,.28],puntaD=[-.95,.1,.35])),
 (.78,dict(_B,bacino=[.04,.94,.04],rbacino=[-2,16,4],rbusto=[8,-16,3],rtesta=[4,4,0],manoS=[.46,1.08,-.16],manoD=[-.50,1.14,.14],piedeD=[.02,.38,.58],puntaD=[-.75,.35,.6])),
 (1.,dict(_B,bacino=[.02,.95,.05],rbacino=[2,4,1],rbusto=[8,-4,0],rtesta=[0,0,0],manoS=[.38,1.04,.02],manoD=[-.40,1.06,.08],piedeD=[-.11,.16,.26],puntaD=[-.2,0,1]))]
def tempo(k,n,prima):
    """pochi fotogrammi prima del tocco (0,6), tanti dopo: nel gioco il calcio si vede quasi sempre dal tocco in poi"""
    f=int(k*n+.5);return .6*f/prima if f<prima else .6+.4*(f-prima)/(n-1-prima)
def tiro(k):return chiavi(TIRO,tempo(k,14,5))
def passa(k):return chiavi(PASSA,tempo(k,10,3))
POSE=dict(tiro=(14,tiro),passa=(10,passa),fermo=(4,fermo),cammina=(12,lambda k:corri(k,1.5)),corre=(16,corri),pronto=(4,pronto),su=(6,su),salto=(8,lambda k:salto(k*8/7)),
 corre_su=(12,corre_su),corre_pugno=(12,corre_pugno),aereo=(12,aereo),ginocchia=(6,ginocchia),capriola=(12,capriola),disteso=(4,disteso),culla=(8,culla),robot=(4,robot),gallina=(6,gallina),urlo=(4,urlo),deluso1=(2,deluso1),deluso2=(2,deluso2))
