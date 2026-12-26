from giri import *
A=App(700,900,q=2);q=uno()
A.prepara(q)
tavola(A,[('corsetta',.3,.5),],'l0.jpg',W=420,H=620,dist=4,fov=30)
o=Image.new('RGB',(1260,620))
for i,l in enumerate(("","_b","_c")):
    A.p.evaluate("l=>{const m=K83.s.m.mesh;if(!K83.orig)K83.orig={...m};for(const k in K83.orig)if(k[0]=='1'&&!/_[bc]$/.test(k)&&K83.orig[k+l])m[k]=K83.orig[k+l]}",l)
    tavola(A,[('corsetta',.3,.5)],'l.jpg',W=420,H=620,dist=4,fov=30);o.paste(Image.open('l.jpg'),(i*420,0))
o.save('lod.jpg')
