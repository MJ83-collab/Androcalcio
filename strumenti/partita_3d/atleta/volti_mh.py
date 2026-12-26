"""Otto volti diversi dalle forme originali di MakeHuman (CC0), tutti inventati: origine + tratti. Il corpo sotto il collo e' lo stesso."""
from mhbase import *
import mhbase as M
def lr(n):return [n.replace('l-','l-',1),n.replace('/l-','/r-',1)]
def tratti(*v):
    o=[]
    for n,k in v:
        if '/l-' in n:o+=[(n,k),(n.replace('/l-','/r-'),k)]
        else:o.append((n,k))
    return o
VOLTI=[
 dict(e=(1,0,0),t=tratti(('head/head-rectangular',.45),('chin/chin-bones-incr',.4),('chin/chin-width-incr',.3),('nose/nose-hump-incr',.35),('eyes/l-eye-eyefold-down',.25))),
 dict(e=(.92,.08,0),t=tratti(('head/head-oval',.6),('nose/nose-scale-vert-incr',.2),('mouth/mouth-lowerlip-volume-incr',.35),('cheek/l-cheek-bones-incr',.35),('eyebrows/eyebrows-trans-down',.25))),
 dict(e=(1,0,0),t=tratti(('head/head-square',.45),('nose/nose-point-up',.35),('nose/nose-width3-incr',.3),('eyes/l-eye-height2-decr',.25),('chin/chin-prominent-incr',.35))),
 dict(e=(.08,.92,0),t=tratti(('head/head-oval',.4),('cheek/l-cheek-bones-incr',.5),('chin/chin-bones-incr',.3),('nose/nose-width2-decr',.2))),
 dict(e=(.35,.65,0),t=tratti(('head/head-diamond',.35),('chin/chin-width-incr',.35),('nose/nose-point-down',.2),('eyes/l-eye-scale-decr',.15))),
 dict(e=(0,1,0),t=tratti(('head/head-round',.35),('mouth/mouth-scale-horiz-incr',.2),('nose/nose-flaring-incr',.3),('forehead/forehead-scale-vert-incr',.3))),
 dict(e=(.15,0,.85),t=tratti(('head/head-oval',.3),('chin/chin-bones-incr',.3),('cheek/l-cheek-volume-decr',.3))),
 dict(e=(.75,.05,.20),t=tratti(('head/head-triangular',.3),('nose/nose-curve-convex',.35),('chin/chin-cleft-incr',.4),('mouth/mouth-scale-horiz-incr',.25),('cheek/l-cheek-volume-decr',.35)))]
def teste():
    """vertici interi del corpo per ogni volto, gia' sullo scheletro del gioco"""
    B=uomo(muscoli=.62);PB,_=adatta(dita(B));m=ss(.02,.75,W17[:,4]+.35*W17[:,3])[:,None];m[OC_]=1;R=[]
    for v in VOLTI:
        V=uomo(v['e'],.62,v['t']);c=lambda X:(giunto(X,'upperarm01.L')+giunto(X,'upperarm01.R'))/2;V=V+(giunto(B,'neck02')-giunto(V,'neck02'))
        Q,_=adatta(dita(B+(V-B)*m),rif=B);R.append(Q)
    return PB,R
ss=lambda a,b,x:(lambda k:k*k*(3-2*k))(np.clip((x-a)/(b-a),0,1))
OC_=np.unique(np.concatenate([np.array(sum(F[k],[])) for k in F if 'eye' in k]))
