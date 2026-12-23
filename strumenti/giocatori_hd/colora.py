"""Colora una figura come farà il gioco (solo per le prove)."""
from figura import *
BASE=dict(bordo='100c20',pelle='e0a078',barba='e0a078',rasato='86604e',capelli='2b2124',occhio='ffffff',iride='20150f',ciglio='3a1f1c',bocca='4a0f18',denti='ffffff',lingua='c8505a',labbro='a85a4c',busto='cf2434',manica='cf2434',colletto='f4f0e8',calzoni='f4f0e8',calze='cf2434',calze2='f4f0e8',scarpe='2a2833',suola='eef0f4',mani='e0a078',avam='e0a078')
def colora(o,**c):
    B=dict(BASE,**c);T=np.zeros((256,3))
    for i,m in enumerate(MATI[1:],1):r=M.ramp(B[m]);T[i*8:i*8+7]=r;T[i*8+7]=r[1]*.6
    T[8:16]=M.hx('100c20');rgb=T[o[...,0]];s=(o[...,0]>>3)==MATI.index('busto');d=(o[...,1]&63)/64*.75+o[...,2]/64;b=s&(np.abs(d-.85)<.13);r=M.ramp('f4f0e8');rgb[b]=np.concatenate([r,r[1:2]*.6])[o[...,0][b]&7]
    return rgb,o[...,0]>0
