from sei import *
A=App(960,1080,q=2);o=Image.new('RGB',(1920,1080))
for i,(j,mo,k) in enumerate([(0,'corre',.05),(4,'tiro',.5)]):
    foto(A,dict(G[j]),mo,k,(1.6,1.2,4.6,0,.93,0,29),'/tmp/v.jpg',ang=-.9);o.paste(Image.open('/tmp/v.jpg'),(i*960,0))
o.save('zoom.jpg',quality=93)
