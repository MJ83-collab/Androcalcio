from giri import *
def foto(A,q,mo,k,cam,out,ang=-math.pi/2,sera=False):
    st=[5250+800,3400,0,8,0,5250,3400,1,-1,1,5250,3400,0,int(ang*1000),IDX[mo],int(k*1000),0,0,0,0,'',0,0,0]+[int(v*100) for v in cam]+[-1,0,0,0,0]
    A.prepara(dict(cart=CART,tifo=['#c4182c','#f5f5f5'],sera=sera,g=[q]));A.foto(st,out)
if __name__=='__main__':
    A=App(800,800,q=2);q=uno()['g'][0];o=Image.new('RGB',(1800,600))
    for i,(x,y,z) in enumerate(((0,1.72,1.5),(.8,1.72,1.25),(1.45,1.72,.1))):
        foto(A,dict(q),'conserte',.2,(x,y,z,0,1.66,0,17),'/tmp/v.jpg');o.paste(Image.open('/tmp/v.jpg').resize((600,600)),(i*600,0))
    o.save('testa.jpg',quality=92)
