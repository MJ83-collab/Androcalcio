# foglio ravvicinato dei gesti nuovi
from kick import *
def tempo_(n,nome):
    s=SCENE[n]()
    while s.att:s.avanza()
    return next(f[0] for f in s.fatti if f[1]==nome)
L=[('testata',1,'COLPO DI TESTA',(.8,.3,4.0),(-.42,-.30,-.24,-.14,-.07,0.,.06,.14,.24,.32,.42,.60)),('rovesciata',1,'ROVESCIATA',(1.2,.3,4.4),(-.60,-.42,-.34,-.22,-.12,-.05,0.,.08,.18,.32,.55,.9)),
 ('dribbling',0,'DOPPIO PASSO',(1.6,.35,3.4),(-1.0,-.88,-.76,-.64,-.52,-.40,-.28,-.16,-.04,.10,.20,.30)),('veronica',0,'VERONICA',(1.2,.6,3.6),(-.1,0.,.08,.16,.24,.32,.40,.48,.56,.64,.70,.80))]
if __name__=='__main__':
    q=[(n,c,tempo_(n,e),cam) for n,c,e,cam,_ in L if not sys.argv[1:] or n in sys.argv[1:]];D=[l[4] for l in L if not sys.argv[1:] or l[0] in sys.argv[1:]]
    R=[]
    for a,d in zip(q,D):foglio([a],'/home/claude/v/_.png',dts=d);R.append(cv2.imread('/home/claude/v/_.png'))
    cv2.imwrite('/home/claude/v/g.jpg',cv2.vconcat(R))
