from giri import *
def pro(A,q,m,ks,out):
    A.prepara(q);tavola(A,[(m,k,a) for k in ks for a in(0.,.6)],out,W=420,H=620,col=6,dist=3.6,alt=1.2,fov=32)
q=dict(cart=CART,tifo=['#c4182c','#f5f5f5'],sera=False,g=[dict(k=dict(CASA,c1='#2448b8',c2='#2448b8',pan='#2448b8',cal='#2448b8',f=[],sp=''),n=0,nome='',pelle=PEL[0],cap='#9a9a9a',tag=2,barba=.3,sc='#f4f4f6',tipo=1)])
if __name__=='__main__':
    A=App(700,900,q=2);pro(A,q,'indica',[.0,.35,.7],'ind.jpg')
