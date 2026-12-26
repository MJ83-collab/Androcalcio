"""foglio da approvare: giocatori e Biagio. python3 foglio.py uscita.jpg"""
from sei import *;from can import cane
from PIL import ImageFont
F=lambda s:ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',s)
A=App(640,720,q=2);o=Image.new('RGB',(1920,2150),(16,22,34));d=ImageDraw.Draw(o)
def tit(y,t):d.text((20,y+9),t,fill=(255,255,255),font=F(26))
tit(0,'I giocatori: corpo intero MakeHuman, divisa cucita addosso')
P=[('corre',.30,-.2),('fermo',.2,-.9),('corsetta',.3,-.5),('conserte',.05,-1.1),('tiro',.5,-.9),('corre',.80,-.2)]
for i,q in enumerate(G):
    foto(A,dict(q),'vigile',.2,([.25,-.75,.75,-.45,.6,-.9][i],1.72,1.45,0,1.64,0,18),'/tmp/v.jpg');o.paste(Image.open('/tmp/v.jpg').resize((320,360)),(i*320,50))
    m,k,a=P[i];foto(A,dict(q),m,k,(1.6,1.2,4.6,0,.93,0,29),'/tmp/v.jpg',ang=a);o.paste(Image.open('/tmp/v.jpg').resize((836,940)).crop((258,150,578,850)),(i*320,410))
A.b.close();A.pw.stop();B=App(960,800,q=2);B.prepara(uno());tit(1110,'Biagio: gomito, polso, ginocchio e garretto si piegano come in un cane vero')
cane(B,[('fermo',.1,.75,2.3),('seduto',.2,.6,2.3),('gioca',.05,1.3,2.3),('annusa',.1,1.4,2.4),('pipi',.2,1.2,2.4)],'/tmp/a.jpg',384,320,5);o.paste(Image.open('/tmp/a.jpg'),(0,1160))
import subprocess;subprocess.run(['python3','canecorre.py','/tmp/b.jpg','1.5','5'],check=True);b=Image.open('/tmp/b.jpg')
B.b.close();tit(1480,'Biagio al trotto (sopra) e al galoppo (sotto)')
for i,y in((0,0),(1,640)):
    for j in range(4):o.paste(b.crop((j*480,y+20,j*480+480,y+320)),(j*480,1530+i*310))
o.save(sys.argv[1],quality=92)
