from regia import *;from cane import *;from gira import Motore
m=Motore(1200,800);far=(0,.11,-20)
def ca(p,pos,y,cap=1):return dict(o=[float(x) for x in ossa_cane(p,pos,y).ravel()],cap=cap)
def q(c,cam,mira,fov,**k):return quadro(cam,mira,fov,[],far,(0,0,0),3,cane=c,fili=4.,apre=1.3,fuoco=float(np.linalg.norm(np.array(cam)-np.array(mira))),dof=.8,**k)
m.foto(q(ca(seduto(.1),(0,0,0),-12),(.25,.62,1.75),(0,.40,0),30),'c0.jpg')
m.foto(q(ca(galoppa(.02),(0,0,0),70),(.2,.5,2.3),(0,.36,0),30,tennis=[.75,.2,.1]),'c1.jpg')
m.foto(q(ca(galoppa(.5),(0,0,0),70),(.2,.5,2.3),(0,.36,0),30,tennis=[.75,.2,.1]),'c2.jpg')
m.foto(q(ca(pipi(.1),(0,0,0),-60),(.2,.6,2.3),(0,.36,0),30),'c3.jpg')
m.foto(q(ca(gioca(.2),(0,0,0),50),(.2,.6,2.3),(0,.34,0),30),'c4.jpg')
m.foto(q(ca(trotta(.2),(0,0,0),75),(.2,.6,2.3),(0,.36,0),30),'c5.jpg')
from PIL import Image
o=Image.new('RGB',(1800,800))
for i in range(6):o.paste(Image.open(f'c{i}.jpg').resize((600,400)),(i%3*600,i//3*400))
o.save('cani.jpg')
