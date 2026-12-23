from motore import *
def tr_mister(a,l,n):
    x,y,z=l.T
    tuta=a=='blu'
    a[tuta&(z>0)&(np.abs(x)<.012)]='metallo'
    man=tuta&(np.abs(x)>.17)
    a[tuta&(z>0)&(np.abs(np.abs(x)-.085-(y*.12))<.016)]='rosso'
    a[tuta&(np.abs(y-.045)<.022)&(np.abs(np.abs(x)-.13)<.03)&(z>0)]='bianco'
def tr_apre(a,l,n):   # camicia bianca e cravatta storta
    x,y,z=l.T;c=a=='bianco';a[c&(z>0)&(np.abs(x-.02*np.sin(y*9))<.022+.02*np.clip(-y+.05,0,.3))&(y<.17)]='rosso'
def tr_fascia(a,l,n):
    x,y,z=l.T;s=(a=='rosso');d=x*.75+y*.66;a[s&(np.abs(d)<.05)&(np.abs(x)<.17)]='bianco';a[s&(np.abs(np.abs(d)-.062)<.012)&(np.abs(x)<.17)]='blus'
    c=(z>0)&((x-.085)**2+(y-.09)**2<.028**2);a[c]='oro'
def tr_cerchi(a,l,n):
    x,y,z=l.T;s=(a=='celeste')&(np.abs(x)<.165);a[s&(np.floor(y/.085)%2==0)]='blus';c=(z>0)&((x-.085)**2+(y-.09)**2<.028**2);a[c]='oro'
def tr_arb(a,l,n):
    x,y,z=l.T;a[(a=='giallo')&(z>0)&(np.abs(np.abs(x)-.09)<.03)&(np.abs(y-.06)<.035)]='neroS'
def tr_camice(a,l,n):
    x,y,z=l.T;s=a=='beige';a[s&(z>0)&(np.abs(x)<.03+.12*np.clip(y,0,1))&(y>.0)]='verdeC';a[s&(z>0)&(np.abs(x)<.006)&(y<=0)]='ciglio';a[s&(z>0)&(np.abs(x-.09)<.035)&(np.abs(y-.06)<.006)]='ciglio';a[s&(z>0)&(np.abs(x-.09)<.007)&(np.abs(y-.075)<.03)]='rosso'
MISTER=dict(tipo='lungo',scala=.97,pancia=.12,largo=1.06,testa=1.38,naso=1.55,cigl=1.9,taglio='ricci',baffi=1,fischietto=1,mani=1.25,trama=tr_mister,mat=dict(busto='blu',manica='blu',polso='rosso',colletto='rosso',calzoni='blu',scarpe='bianco',suola='rosso',pelle='pelle3',volto='volto3',capelli='grigi',baffi='baffi'))
MISTER_C=dict(MISTER,trama=tr_apre,mat=dict(MISTER['mat'],busto='bianco',manica='bianco',polso='bianco',colletto='bianco'))
MAG=dict(tipo='lungo',scala=.96,largo=.86,testa=1.3,naso=1.6,taglio='corto',cappello=1,mani=1.2,trama=tr_camice,mat=dict(busto='beige',manica='beige',polso='beige',colletto='verdeC',calzoni='neroS',scarpe='nero',suola='nero',pelle='pelle',volto='volto',capelli='capM',cappello='verdeC'))
def casa(taglio='corto',cap='capN',p='',seme=1,**k):return dict(taglio=taglio,seme=seme,trama=tr_fascia,testa=1.16,mat=dict(busto='rosso',manica='rosso',colletto='bianco',calzoni='bianco',calze='rosso',calze2='bianco',scarpe='nero',suola='bianco',pelle='pelle'+p,volto='volto'+p,capelli=cap),**k)
def osp(taglio='corto',cap='capM',p='',seme=2,**k):return dict(taglio=taglio,seme=seme,trama=tr_cerchi,testa=1.16,mat=dict(busto='celeste',manica='blus',colletto='bianco',calzoni='blus',calze='celeste',calze2='bianco',scarpe='bianco',suola='nero',pelle='pelle'+p,volto='volto'+p,capelli=cap),**k)
POR=dict(taglio='lungo',seme=4,testa=1.16,mat=dict(busto='verdeF',manica='verdeF',colletto='nero',calzoni='nero',calze='verdeF',calze2='nero',scarpe='nero',suola='bianco',pelle='pelle',volto='volto',capelli='capB',guanti='arancioF'))
ARB=dict(taglio='calvo',testa=1.2,naso=1.2,fischietto=1,trama=tr_arb,mat=dict(busto='giallo',manica='giallo',colletto='neroS',calzoni='neroS',calze='neroS',calze2='giallo',scarpe='nero',suola='nero',pelle='pelle3',volto='volto3',capelli='capN'))
def giacca(S,c,R,ap=1.):
    S.grp();c=A(*c);w=lambda x,y,z:c+R@A(x,y,z)
    S.box(w(0,0,0),A(.2,.25,.028),R,'blu',.025,.05);S.box(w(.05,-.2,.03),A(.15,.09,.03),R@rz(.3),'blu',.025,.05)
    S.cone(w(.18,.2,0),w(.43*ap,.12,.09),.062,.05,'blu',.05);S.cone(w(.43*ap,.12,.09),w(.6*ap,-.1,.04),.05,.045,'blu',.04)
    S.cone(w(-.18,.2,0),w(-.42*ap,.24,-.08),.062,.05,'blu',.05);S.cone(w(-.42*ap,.24,-.08),w(-.55*ap,.45,.02),.05,.045,'blu',.04)
    S.grp();
    for s in(1,-1):S.cone(w(s*.085,.24,.024),w(s*.075,-.24,.024),.017,.017,'rosso')
    S.cone(w(.6*ap,-.1,.04),w(.61*ap,-.12,.035),.05,.048,'rosso');S.cone(w(-.55*ap,.45,.02),w(-.555*ap,.47,.025),.05,.048,'rosso')
def panchina(S,x0,x1,z,occ=()):
    S.grp();S.box(A((x0+x1)/2,.42,z),A((x1-x0)/2,.04,.22),np.eye(3),'legno');S.box(A((x0+x1)/2,.8,z-.25),A((x1-x0)/2,.18,.03),np.eye(3),'legno')
    S.grp();S.box(A((x0+x1)/2,2.15,z-.05),A((x1-x0)/2+.2,.04,.75),rx(.12),'plexi');S.box(A((x0+x1)/2,2.02,z+.7),A((x1-x0)/2+.2,.06,.04),np.eye(3),'palo')
    S.grp();S.box(A((x0+x1)/2,1.2,z-.7),A((x1-x0)/2+.2,.95,.03),np.eye(3),'plexi')
    S.grp()
    for x in(x0-.2,x1+.2):S.cone(A(x,0,z+.7),A(x,2.05,z+.7),.04,.04,'palo');S.cone(A(x,0,z-.7),A(x,2.2,z-.7),.04,.04,'palo')
SCORRI=dict(bacino=[0,.5,-.08],rbacino=[-16,0,0],rbusto=[-24,0,4],rtesta=[-16,10,6],manoS=[.62,1.62,.1],manoD=[-.6,1.66,.12],gomitoS=[1,-.2,-.3],gomitoD=[-1,-.2,-.3],mS='pugno',mD='pugno',piedeS=[.26,.09,-.42],piedeD=[-.26,.09,-.42],ginocchioS=[.35,-.35,1],ginocchioD=[-.35,-.35,1],puntaS=[.1,-.25,-1],puntaD=[-.1,-.25,-1],bocca=1.,occhi=.75,ciglia=-.6)
def scena_mister(W=640,H=360):
    S=Scena()
    persona(S,(-.35,0,.55),14,SCORRI,MISTER_C)
    giacca(S,(.12,2.28,.1),rot([20,-20,24]),.85)
    persona(S,(1.62,.24,-.55),-26,dict(bacino=[0,.95,0],rbacino=[-6,0,0],rbusto=[-10,0,4],rtesta=[-6,-4,-6],manoS=[.42,2.0,.1],manoD=[-.45,1.95,.12],gomitoS=[1,0,-.2],gomitoD=[-1,0,-.2],piedeS=[.25,.32,-.35],piedeD=[-.2,.2,-.28],puntaS=[.2,-1,.2],puntaD=[-.2,-1,.3],bocca=.9,occhi=1.15,ciglia=-.5),MAG)
    persona(S,(-2.1,0,-1.0),38,dict(bacino=[0,.88,.0],rbacino=[10,0,0],rbusto=[6,0,0],rtesta=[-8,0,0],manoS=[.45,1.75,.45],manoD=[-.5,1.3,.4],piedeS=[.14,.08,.42],piedeD=[-.12,.3,-.55],puntaD=[0,-.9,.5],bocca=.9,mS='pugno',mD='pugno'),casa('lungo','capB',seme=7))
    panchina(S,-.1,3.4,-3.2)
    im,I=rendi(S,(-.1,.62,4.35),(.1,1.32,0),37,stadio(-9.5,lin=[('z',-1.6,-60,60)],cart=False,mosaico=mosaico_scritta('FORZA VALCE')),W,H,roll=.025)
    megaschermo(im,I,(-5.6,4.6,-9.2),5.2,2.9,spot('gol'));megaschermo(im,I,(6.4,4.7,-9.2),5.2,2.9,spot('pizza'))
    bandiera(im,I,(-1.9,2.2,-10.5),'cf2434','f4f0e8',3,.6,3.2,2.1,5.4,1);bandiera(im,I,(2.1,3.2,-12),'cf2434','f4f0e8',2,2.,4.2,2.7,5.2);bandiera(im,I,(-.6,3.6,-13),'f4f0e8','cf2434',1,3.4,4.,2.6,5.,-1)
    for i,(x,c) in enumerate(((-2.7,'e03040'),(.9,'f4ece0'),(4.6,'ff7a38'))):fumo(im,I,(x,2.2,-10),c,i,30,6.5,.95,.4);torcia(im,I,(x,2.2,-10),c)
    fumo(im,I,(-3.6,.1,-3.4),'e03040',9,16,1.2,.45,1.2,1.)
    rc=np.random.RandomState(4)
    for i in range(170):
        x,y=rc.randint(0,W-4),int(rc.uniform(0,H*.9));im[y:y+rc.randint(1,4),x:x+rc.randint(1,4)]=hx(['f2c21a','cf2434','ffffff','ff8a3c'][i%4])
    # zolle e scia sull'erba
    rg=np.random.RandomState(3)
    for i in range(70):
        p=A(-.35+rg.normal(0,.42),rg.uniform(0,.32)**1.3,.75+rg.normal(0,.3));x,y,z=schermo(I,p);x,y=int(x),int(y)
        if 0<=x<W-2 and 0<=y<H-2:im[y:y+rg.randint(1,4),x:x+rg.randint(1,4)]=hx(['56b34a','2b8636','6b4a2a','8ad060'][i%4])
    return im
def scena_rabbia(W=640,H=360):
    S=Scena();giacca(S,(.0,.06,.62),rx(-1.45)@rz(.5),1.05)
    persona(S,(0,.12,.3),6,dict(bacino=[0,.98,-.02],rbacino=[8,0,-3],rbusto=[16,-6,4],rtesta=[12,10,-4],manoS=[.52,1.02,.32],manoD=[-.55,1.12,.3],gomitoS=[1,.1,-.5],gomitoD=[-1,.1,-.5],mS='pugno',mD='pugno',palmoS=[0,1,.2],palmoD=[0,1,.2],piedeS=[.2,.52,.36],piedeD=[-.16,.02,.1],puntaS=[.2,.25,1],bocca=1.,occhi=.8,ciglia=1.4,sguardo=[-.2,-.7]),MISTER_C)
    persona(S,(1.55,0,-1.3),-24,dict(bacino=[0,.9,0],rbusto=[-4,0,0],rtesta=[-14,0,3],manoS=[.13,1.78,.02],manoD=[-.13,1.78,.02],gomitoS=[1,.35,.3],gomitoD=[-1,.35,.3],dirS=[-.7,.4,-.2],dirD=[.7,.4,-.2],palmoS=[0,-1,0],palmoD=[0,-1,0],piedeS=[.2,.08,.05],piedeD=[-.2,.08,0],bocca=.55,ciglia=-1.4),casa('corto','capN','2',seme=3))
    # il magazziniere svenuto
    persona(S,(-1.75,.16,-.55),0,dict(corpo=[-90,0,-78],bacino=[0,0,0],manoS=[.62,.55,-.02],manoD=[-.5,.25,.05],piedeS=[.22,-.86,.05],piedeD=[-.16,-.84,.0],puntaS=[.5,0,1],puntaD=[-.5,0,1],rtesta=[0,-30,0],bocca=.5,occhi=.3),MAG)
    # fischietto lanciato
    S.grp();p=A(.98,1.5,.9);S.cone(p,p+A(.05,.03,.02),.03,.036,'metallo');q=p
    for i in range(9):
        n=p+A(-.05*i-.05,-.05*i+.06*np.sin(i*.9),-.03*i);S.grp();S.cone(q,n,.009,.009,'cordino');q=n
    panchina(S,-3.6,-.6,-3.2)
    im,I=rendi(S,(.05,.5,4.4),(.02,1.12,0),36,stadio(-9.5,lin=[('z',-1.6,-60,60)],cart=False,seme=5),W,H,roll=-.03)
    megaschermo(im,I,(4.9,4.5,-9.2),5.2,2.9,spot('fuori'));megaschermo(im,I,(-6.3,4.7,-9.2),5.2,2.9,spot('officina'))
    bandiera(im,I,(-1.7,2.2,-11),'f4f0e8','cf2434',0,1.5,3.8,2.4,3.4,1);fumo(im,I,(-3.2,2.2,-10),'8a8a98',3,24,5.,.7,.5);fumo(im,I,(7.4,2.2,-10),'8a8a98',5,24,5.,.7,-.4);rg=np.random.RandomState(8)
    for i in range(60):
        p=A(rg.normal(0,.45),rg.uniform(0,.35)**1.4,.85+rg.normal(0,.2));x,y,z=schermo(I,p);x,y=int(x),int(y);r=rg.randint(1,4)
        if 0<=x<W-3 and 0<=y<H-3:im[y:y+r,x:x+r]=hx(['56b34a','2b8636','6b4a2a','8ad060'][i%4])
    return im
def porta_fn(x,z0,z1,h=2.44,prof=2.,verso=1):
    def f(out,cam,d,T,g,tg):
        def rete(t,u,v,ok):
            w=np.maximum(.012,t*.0011);m=ok&(t>0)&((np.abs(u%.16-.08)<w)|(np.abs(v%.16-.08)<w));out[m]=out[m]*.45+A(235,240,250)*.55
        t=(x-prof-cam[0])/(d[...,0]+1e-9);y=cam[1]+d[...,1]*t;z=cam[2]+d[...,2]*t;rete(t,z,y,(z>z0)&(z<z1)&(y>0)&(y<h*.8))
        for zz in(z0,z1):
            t=(zz-cam[2])/(d[...,2]+1e-9);y=cam[1]+d[...,1]*t;X=cam[0]+d[...,0]*t;rete(t,X,y,(X<x)&(X>x-prof)&(y>0)&(y<h-(x-X)*.24))
        t=(h-cam[1])/(d[...,1]+1e-9)
    return f
def scena_tiro(W=640,H=360):
    """rovesciata: telecamera bassa, la porta sul fondo (x negativo)"""
    S=Scena();gx=-13;z0,z1=-6.2,1.12
    S.grp()
    for z in(z0,z1):S.cone(A(gx,0,z),A(gx,2.44,z),.065,.065,'palo')
    S.cone(A(gx,2.44,z0),A(gx,2.44,z1),.065,.065,'palo')
    # attaccante a mezz'aria, schiena verso il suolo
    P=persona(S,(0,1.18,0),90,dict(corpo=[-78,0,0],bacino=[0,0,0],rbacino=[-8,0,0],rbusto=[24,8,0],rtesta=[26,0,0],manoS=[.72,.32,-.32],manoD=[-.7,.2,-.36],piedeD=[-.1,-.5,.78],puntaD=[0,-.75,.7],piedeS=[.16,-.72,.12],ginocchioS=[.2,.3,1],puntaS=[.1,-1,.4],bocca=.8,ciglia=.9,occhi=.9),casa('lungo','capN',seme=11,vento=-.06))
    b=P['piedi'][1]+A(-.17,.1,0);pallone(S,b,.125,(20,40,10))
    persona(S,(-3.3,0,-1.2),70,dict(bacino=[0,.9,0],rbacino=[8,0,0],rbusto=[8,20,0],rtesta=[-16,0,0],manoS=[.5,1.2,.3],manoD=[-.55,1.35,.1],piedeS=[.2,.08,.35],piedeD=[-.2,.12,-.42],puntaD=[0,-.6,.8],bocca=.7,ciglia=-1),osp('corto','capB',seme=5))
    persona(S,(2.4,0,-3.4),-60,dict(bacino=[0,.9,0],rbusto=[8,0,0],manoS=[.4,1.1,.4],manoD=[-.5,1.0,-.1],piedeS=[.15,.08,.4],piedeD=[-.15,.3,-.45],puntaD=[0,-.9,.5],bocca=.6),osp('cresta','capN','2',seme=8))
    persona(S,(gx+.9,0,-2.3),80,dict(bacino=[0,.78,0],rbacino=[14,0,0],rbusto=[14,0,0],rtesta=[-12,0,0],manoS=[.6,1.1,.35],manoD=[-.6,1.1,.35],piedeS=[.34,.08,.05],piedeD=[-.34,.08,.05],bocca=.6),POR)
    im,I=rendi(S,(1.35,.32,2.5),(-.62,1.56,-.5),50,stadio(-24,xs=-22,mosaico=mosaico_scritta('VALCE',15,96),lin=[('x',gx,-60,60),('z',-11.5,gx,gx+16.5),('x',gx+16.5,-60,60),('z',-6.2-5.5+3.5,gx,gx+5.5)],porta=porta_fn(gx,z0,z1)),W,H,roll=-.13)
    megaschermo(im,I,(-17.6,9.2,-23.6),7.8,4.4,spot('gara'));megaschermo(im,I,(3.6,6.6,-23.6),7.,3.9,spot('pizza'))
    bandiera(im,I,(-17,3,-25),'cf2434','f4f0e8',2,1.,7,4.6,8.5);bandiera(im,I,(-8.8,3.5,-26),'f4f0e8','cf2434',1,2.4,6.5,4.2,8,-1);bandiera(im,I,(2.,3,-25),'cf2434','f4f0e8',3,.3,7,4.4,8.5)
    for i,(x,c) in enumerate(((-12.6,'e03040'),(-8.4,'f4ece0'),(-1.6,'ff7a38'))):fumo(im,I,(x,3,-25),c,i,34,13,1.,.35,2.1);torcia(im,I,(x,3,-25),c)
    # scia del pallone e lampo d'impatto
    x0,y0,z=schermo(I,b);yy,xx=np.mgrid[0:H,0:W];dx,dy=xx-x0,yy-y0;r=np.hypot(dx,dy);a=np.arctan2(dy,dx);bb=BA[yy%4,xx%4]
    k=30+26*np.abs(np.cos(a*4+.4))**5;im[(r<k)&~I['hit']]=A(255,214,70);im[(r<k-7)&~I['hit']]=A(255,250,225);al=(r<k+30)&(r>=k)&(bb>(r-k)/30)&~I['hit'];im[al]=im[al]*.4+A(255,150,60)*.6
    return im
def scena_ingresso(W=640,H=360):
    S=Scena()
    def cam(f,br=1):return dict(bacino=[0,.92,0],rbusto=[2,6*f,0],rtesta=[0,0,0],manoS=[.3,.98-.03*f,.1-.24*f],manoD=[-.3,.98+.03*f,.1+.24*f],gomitoS=[.6,0,-1],gomitoD=[-.6,0,-1],mS='pugno',mD='pugno',palmoS=[-1,0,0],palmoD=[1,0,0],piedeS=[.11,.09+(.05 if f<0 else 0),.3*f],piedeD=[-.11,.09+(.05 if f>0 else 0),-.3*f],puntaS=[.1,.25*f if f>0 else -.6,1],puntaD=[-.1,-.6 if f>0 else .25,1],bocca=.05)
    p=cam(1);p['manoD']=[-.16,1.18,.3];p['mD']='aperta';p['palmoD']=[.2,1,0];p['dirD']=[.6,.0,.8]
    persona(S,(0,0,0),0,p,ARB);pallone(S,A(-.05,1.33,.38),.115,(10,50,0))
    L=[casa('lungo','capB',seme=7),casa('cresta','capN','2',seme=3),casa('corto','capM',barba=1,seme=5),casa('corto','capN',seme=6),casa('lungo','capM',seme=9)]
    R=[osp('corto','capN',barba=1,seme=5),osp('lungo','capN',seme=8),osp('cresta','capN','2',seme=4),osp('corto','capB',seme=2),osp('lungo','capB',seme=12)]
    for i in range(5):
        for l,s in((L,-1),(R,1)):
            q=cam(1 if (i+(s>0))%2 else -1);q['sguardo']=[.0,0];q['rtesta']=[0,s*-6*(i%2),0];persona(S,(s*(1.0+.74*i),0,-.55-.95*i),0,q,l[i])
    # bandierine d'angolo e coriandoli
    im,I=rendi(S,(.25,.55,5.3),(.05,1.32,0),40,stadio(-24,mosaico=mosaico_scritta('ANDROCALCIO',15,128),lin=[('z',-8.5,-60,60),('z',1.6,-60,60)]),W,H)
    megaschermo(im,I,(-12.3,11.6,-23.6),8.4,4.7,spot('officina'));megaschermo(im,I,(12.6,11.6,-23.6),8.4,4.7,spot('gara',ris='0 - 0',min="0'"))
    for k,(x,y,z,t,vv) in enumerate(((-20.5,2.4,-25,3,1),(20.5,2.4,-25,2,-1),(-15.5,2.4,-25,1,-1),(15.6,2.4,-25,0,1),(-2.,8.,-33,4,1))):bandiera(im,I,(x,y,z),'cf2434' if x<5 else '35b6c8','f4f0e8' if x<5 else '1c2c66',t,k*1.3,6.4,4.2,8.2,vv)
    for i,(x,c) in enumerate(((-18.5,'e03040'),(-5.6,'f4ece0'),(6.2,'35c8dc'),(18.5,'2a4ae0'))):fumo(im,I,(x,2.2,-24.5),c,i,34,12,.95,.12 if x<0 else -.12,1.35);torcia(im,I,(x,2.2,-24.5),c)
    fumo(im,I,(-6.6,.05,-5.4),'e03040',11,20,1.5,.7,1.,1.25);fumo(im,I,(6.8,.05,-5.4),'35c8dc',12,20,1.5,.7,-1.,1.25)
    rg=np.random.RandomState(2)
    for i in range(150):
        x,y=rg.randint(0,W-4),int(rg.uniform(0,H*.8));r=rg.randint(1,4);im[y:y+r,x:x+rg.randint(1,4)]=hx(['f2c21a','cf2434','ffffff','35b6c8'][i%4])
    return im
if __name__=='__main__':
    import sys,time
    for n in sys.argv[1:]:
        t=time.time();im=globals()['scena_'+n]();Image.fromarray(np.clip(im,0,255).astype(np.uint8)).resize((1280,720),0).save(n+'.png');print(n,round(time.time()-t,1))
