from scheletro import *
KA=dict(id='A',stile='tinta',c1='#f2f2f4',c2='#f2f2f4',c3='#0f6b52',num='#12303a',col='#0f6b52',pan='#f2f2f4',pan2='#0f6b52',cal='#f2f2f4',cal2='#0f6b52',sp=['OFFICINA','SAETTA'],st='V')
KB=dict(id='B',stile='strisce',c1='#c4182c',c2='#f3f3f3',c3='#1b2f86',num='#ffffff',col='#1b2f86',pan='#1c3590',pan2='#f3f3f3',cal='#1c3590',cal2='#f3f3f3',sp=['PIZZERIA','VESUVIO'],st='L')
KP=dict(id='P',stile='tinta',c1='#19b98a',c2='#19b98a',c3='#0a3a30',num='#0a3a30',col='#0a3a30',pan='#19b98a',pan2='#0a3a30',cal='#19b98a',cal2='#0a3a30',sp=['PIZZERIA','VESUVIO'],st='L')
KR=dict(id='R',stile='tinta',c1='#16181c',c2='#16181c',c3='#e8e8e8',num='#16181c',col='#e8e8e8',pan='#16181c',pan2='#16181c',cal='#16181c',cal2='#e8e8e8',sp=['',''],st='')
PEL=['e6b594','8a5a3c','d9a37e','5a3726','c48a62','efc2a4'];CAP=['1a1310','0d0a09','3a2415','0c0908','241812','7a5a34'];TAG=['corto','rasato','medio','afro','corto','medio','lungo'];SC=[['f01858','ffffff'],['f4f4f6','2050e0'],['18b8e8','ffffff'],['f0e020','101010'],['111114','f04020']]
NOMI=['FERRANDI','ROSSINI','BALDI','MORETTO','GALLO','VITALI','SERRA','CONTI','NERI','LODI','MARCHI','PINNA','RIVA','SALA','TESTA','URSO']
def gioc(i,k,pose,pos,yaw,lod=1,**s):
    d=dict(k=k,num=str([10,4,7,20,8,3,11,5,6,9,2,14][i%12]),nome=NOMI[i%16],pelle=PEL[(i*5+i//6)%6],cap=CAP[(i*5+i//6)%6],tag=TAG[(i*3)%7],barba=[.0,.5,.15,.8,.0,.35][(i*7)%6],scarpe=SC[(i*3)%5],lod=lod);d.update(s);d['o']=[float(x) for x in ossa(pose,pos,yaw).ravel()];return d
_l=nz(A(-.48,.78,.34));LUCE=dict(dir=[float(x) for x in _l],col=[2.45,2.25,1.95],cielo=[.50,.58,.72],terra=[.20,.30,.12],nebbia=.0022,sfondo=[.42,.56,.80],esp=.80)
I3=[[1,0,0],[0,1,0],[0,0,1]]
def quadro(cam,mira,fov,g,palla,centro,raggio,**k):return dict(dict(cam=list(map(float,cam)),mira=list(map(float,mira)),fov=fov,g=g,palla=dict(c=list(map(float,palla)),rot=k.pop('rot',I3)),centro=list(map(float,centro)),raggio=raggio,luce=LUCE,tifo=['f2f2f4','0f6b52'],T=0.),**k)
