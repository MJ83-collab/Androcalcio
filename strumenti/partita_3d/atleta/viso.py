from sei import *
A=App(900,1000,q=2);o=Image.new('RGB',(1800,1000))
foto(A,dict(G[0]),'vigile',.2,(.12,1.70,1.05,0,1.67,0,18),'/tmp/v.jpg');o.paste(Image.open('/tmp/v.jpg').resize((900,1000)),(0,0))
foto(A,dict(G[4]),'vigile',.2,(.3,1.45,2.6,0,1.28,0,24),'/tmp/v.jpg');o.paste(Image.open('/tmp/v.jpg').resize((900,1000)),(900,0))
o.save('viso.jpg',quality=93)
