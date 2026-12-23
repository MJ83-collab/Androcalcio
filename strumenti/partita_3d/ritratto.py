from biagio_figure import *
m=Motore(1100,1100)
def r(p,yaw,ev,ppm,ax,ay,n):
    im=foto(m,p,yaw,ev,ppm,1100,ax,ay,strati=20);Image.fromarray(im).resize((550,550),Image.LANCZOS).save(n);return im
sd=dict(seduto(.10));sd['testa']=[20,14,12]
r(sd,-22,8,2250,655,1960,'ritratto.png');r(sd,-22,8,1050,550,960,'intero.png')
b=Image.new('RGB',(1100,550),(90,170,90))
for i,n in enumerate(('ritratto.png','intero.png')):q=Image.open(n);b.paste(q,(i*550,0),q)
b.save('ritratti.jpg')
