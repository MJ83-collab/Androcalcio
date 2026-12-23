from regia import *;from gira import Motore;import sys
m=Motore(1920,1080)
P=lambda n,k:POSE[n][1](k)
# A: inquadratura TV, area di destra
G=lambda n:n
def tv():
    g=[gioc(0,KA,chiavi(TIRO,.80),(40.2,0,5.6),62,0,num='10',nome='FERRANDI',tag='corto',pelle='8a5a3c',cap='1a1310'),gioc(2,KB,corri(.62),(42.6,0,5.0),-35,0,num='5'),gioc(3,KB,corri(.1),(36.6,0,9.2),75,0,num='8'),
     gioc(5,KB,pronto(.2),(38.6,0,-.6),40,1),gioc(7,KB,corri(.35,3.),(35.2,0,-2.5),60,1),gioc(8,KA,corri(.8),(34.3,0,-4.6),85,1),gioc(9,KA,corri(.3),(43.5,0,-4.2),70,1),gioc(6,KB,corri(.55),(44.0,0,-7.8),40,1),gioc(1,KA,corri(.05),(47.3,0,-6.4),45,1),gioc(10,KB,pronto(.6),(48.6,0,-.2),-60,1),
     gioc(4,KP,pronto(.4),(51.0,0,.6),-75,1,num='1'),gioc(11,KB,corri(.3,1.5),(29.6,0,-8.5),60,1),gioc(12,KR,fermo(.2),(25.8,0,-9.5),80,1,num='')]
    return quadro((37.0,11.0,25.5),(40.9,.2,.9),26.5,g,(42.0,1.15,3.6),(40,0,0),20)
def primo():
    g=[gioc(0,KA,chiavi(TIRO,.40),(0,0,0),18,0,num='10',nome='FERRANDI',tag='rasato',pelle='8a5a3c',cap='0d0a09',barba=.2),gioc(3,KB,pronto(.3),(2.35,0,-.2),-62,0,num='8',tag='medio',pelle='efc2a4',cap='5a3a20'),gioc(4,KB,corri(.60),(-1.5,0,-2.4),35,0,num='20',tag='corto',pelle='d9a37e',cap='1a1310'),gioc(6,KB,corri(.1),(-2.05,0,2.25),120,0,num='14'),gioc(7,KA,corri(.3),(-5.2,0,-13),40,1),gioc(9,KA,corri(.7),(7.0,0,-14),-50,1)]
    return quadro((-.15,1.28,6.0),(.25,.98,0),33,g,(-.22,.11,.62),(0,.5,-1),9,fili=11.,apre=1.0,fuoco=6.,dof=.9)
def festa():
    g=[gioc(0,KA,ginocchia(.2),(0,0,0),-8,0,num='10',nome='FERRANDI',tag='corto',pelle='8a5a3c',cap='0d0a09',barba=.2),gioc(1,KA,corre_su(.3),(-1.7,0,-2.6),25,0,num='7',pelle='e6b594',cap='3a2415',tag='medio'),gioc(5,KA,corre_pugno(.75),(1.6,0,-2.2),-22,0,num='9',tag='afro',pelle='5a3726',cap='0c0908'),gioc(9,KA,aereo(.4),(3.6,0,-4.6),-35,0,num='11'),gioc(4,KB,deluso2(.2),(-4.6,0,-7),30,1),gioc(7,KB,deluso1(.2),(5.4,0,-10),-30,1)]
    return quadro((.35,.95,5.0),(.15,1.05,0),36,g,(-6,.11,-9),(0,.5,-1),9,fili=9.,apre=1.1,fuoco=5.,dof=.9,festa=1.,T=1.3)
if __name__=='__main__':
    for n in sys.argv[1:] or('tv','primo','festa'):m.foto(globals()[n](),f'b_{n}.jpg')
