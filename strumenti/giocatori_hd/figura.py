"""Una figura = indici, non colori: materiale e tono (piano 0), punto della maglia (piani 1 e 2). I colori li mette il gioco."""
import ctypes
from pose import *
import motore as M
from motore import A,nz,Scena,persona,rot,BA
_o=ctypes.CDLL(os.path.join(QUI,'orto.so'))
MATI=['vuoto','bordo','pelle','barba','rasato','capelli','occhio','iride','ciglio','bocca','denti','lingua','labbro','busto','manica','colletto','calzoni','calze','calze2','scarpe','suola','mani','avam']
TAGLI=['corto','rasato','lungo','ricci','cresta']
for n,b,k in[('busto','rosso',{}),('manica','rosso',{}),('colletto','bianco',{}),('calzoni','bianco',{}),('calze','rosso',{}),('calze2','bianco',{}),('scarpe','nero',{}),('suola','bianco',{}),('mani','pelle',{}),('avam','pelle',{}),('capelli','capN',{}),('rasato','pelle',{}),('barba','pelle',{})]:M.MAT[n]=dict(M.MAT[b])
M.MAT['calzoni']['stoffa']=1.;M.MAT['capelli']['sp']=.2;L=nz((-.45,.8,.5));CONTRO=nz((.7,.35,-.65))
def look(t,snello):return dict(taglio='calvo' if t=='rasato' else t,seme={'corto':6,'lungo':9,'ricci':5,'cresta':3}.get(t,1),testa=1.2 if snello else 1.16,mani=.80,largo=1.04,vento=-.03,mat=dict(busto='busto',manica='manica',colletto='colletto',calzoni='calzoni',calze='calze',calze2='calze2',scarpe='scarpe',suola='suola',pelle='pelle',avam='avam',guanti='mani',volto='volto',capelli='capelli'))
def monta(p,taglio,yaw,grosso=0.):
    p=dict(p);y=p.pop('_y',0.);z=p.pop('_z',0.);a=np.radians(yaw);S=Scena();lk=look(taglio,grosso>0);r=persona(S,(z*np.sin(a),y,z*np.cos(a)),yaw,p,lk)
    if grosso:   # da lontano braccia e gambe un po' più piene, altrimenti restano solo i contorni
        for q,m in zip(S.p,S.mat):
            if q[0]==0 and m in('pelle','avam','calze','calze2','manica','scarpe'):k=1+grosso*(.3 if m=='manica' else 1);q[6]*=k;q[10]*=k
            elif m=='mani':
                for i in((6,10) if q[0]==0 else (7,8,9)):q[i]*=1+grosso
    return S,r,taglio
def disegna(S,taglio,yaw,elev,ppm,w,h,ax,ay):
    e=np.radians(elev);R=A(1,0,0);U=A(0,np.cos(e),-np.sin(e));F=A(0,-np.sin(e),-np.cos(e))
    P=np.array(S.p,np.float32);b=np.array([*R,*U,*F],np.float32);l=np.array(L,np.float32);z=lambda *s:np.zeros(s,np.float32)
    od,on,sh,ao=z(h,w),z(h,w,3),z(h,w),z(h,w);oi=np.zeros((h,w),np.int32);q=lambda a:a.ctypes.data_as(ctypes.c_void_p);cf=ctypes.c_float
    _o.orto(q(P),len(P),q(b),q(l),w,h,cf(ax),cf(ay),cf(ppm),q(od),q(on),q(oi),q(sh),q(ao))
    out=np.zeros((h,w,3),np.uint8);hit=oi>=0
    if not hit.any():return out
    yy,xx=np.mgrid[0:h,0:w];p=(((xx+.5-ax)/ppm)[...,None]*R-((yy+.5-ay)/ppm)[...,None]*U+(od-4)[...,None]*F)[hit];n=on[hit].astype(float);ii=oi[hit]
    matn=np.array(S.mat,object)[ii].copy();fi=np.array(S.fr)[ii];uv=np.zeros((len(p),2),np.uint8)
    st=np.array([M.MAT[m].get('stoffa',0) for m in S.mat])[ii];Ry=M.ry(np.radians(yaw));pl=p@Ry;nl=n@Ry
    def fold(q):
        a=q[:,0]*17+q[:,1]*31+q[:,2]*13+1.6*np.sin(q[:,1]*14+q[:,0]*9);b=q[:,0]*-29+q[:,1]*18+q[:,2]*21+1.5*np.sin(q[:,2]*15+q[:,1]*6);return np.maximum(np.sin(a),0)**2+.8*np.maximum(np.sin(b),0)**3
    f0=fold(pl);g=np.stack([(fold(pl+np.eye(3)[i]*.004)-f0)/.004 for i in range(3)],1);g-=nl*(g*nl).sum(1,keepdims=True);n=(nl-g*.018*st[:,None])@Ry.T;n/=np.linalg.norm(n,axis=1,keepdims=True)
    df=np.clip(n@L,0,1)*np.clip(sh[hit],0,1);hem=.5+.5*n[:,1];rim=np.clip(n@CONTRO,0,1)*np.clip(1+(n@F)*.85,0,1)**1.2;hv=nz(L-F);sp=np.clip(n@hv,0,1);I=(.19+.18*hem)*ao[hit]+.60*df+.5*rim
    for fr in set(fi[fi>=0]):
        s_=fi==fr;Rm,o,sc=S.frames[fr];lp=(p[s_]-o)@Rm/sc;ln=n[s_]@Rm;x,y,z_=lp.T;a=matn[s_]
        if fr in S.busti:
            bu=a=='busto';u=np.clip((x/.205+1)*32,0,63).astype(np.uint8);v=np.clip((.205-y)/.56*64,0,63).astype(np.uint8);t=np.stack([u|np.where(z_<0,64,0).astype(np.uint8),v],1);t[~bu]=0;uv[s_]=t
        if fr in S.teste:
            T=S.teste[fr];vo=a=='volto';fro=vo&(z_>.03);op=T['occhi']
            for sg in(1,-1):
                ex=x-sg*.033;ey=y-.010;q2=(ex/.0205)**2+(ey/(.0135*op))**2;a[fro&(q2<1.75)&(ey>0)]='ciglio';a[fro&(q2<1)]='occhio';a[fro&(q2<1)&(ex**2+ey**2<.0085**2)]='iride'
            b=T['bocca'];my=y+.056+.012*b;q2=(x/(.026+.012*b))**2+(my/(.004+.026*b))**2;a[fro&(q2<1.5)&(q2>=1)&(b>.2)]='labbro';a[fro&(q2<1)]='bocca'
            if b>.3:a[fro&(q2<1)&(my>.026*b*.42)]='denti';a[fro&(q2<1)&(my<-.026*b*.45)]='lingua'
            r_=a=='volto';a[r_&(y<-.03+.3*np.abs(x))&(z_>-.03)]='barba'
            if taglio=='rasato':r_=a=='volto';a[r_&((y>.062)|((z_<.018)&(y>-.02+.9*np.maximum(z_,0))))&(np.abs(x)<.0935)]='rasato'
            a[a=='volto']='pelle';matn[s_]=a
    matn[matn=='volto']='pelle';idx=np.array([MATI.index(m) for m in matn]);gm=np.array([M.MAT[m].get('g',1) for m in MATI[2:]]);sm=np.array([M.MAT[m].get('sp',0) for m in MATI[2:]]);em=np.array([M.MAT[m].get('se',30) for m in MATI[2:]])
    v=I*gm[idx-2]+sm[idx-2]*sp**em[idx-2];lev=np.clip(np.floor(v*6*1.02+.30+BA[yy%4,xx%4][hit]*.40),0,6).astype(int)
    out[hit,0]=idx*8+lev;out[hit,1]=uv[:,0];out[hit,2]=uv[:,1]
    gid=np.full((h,w),-1);gid[hit]=np.array([x[1] for x in S.p])[ii];inn=np.zeros((h,w),bool);cop=inn.copy();est=inn.copy()
    for dy,dx in((0,1),(0,-1),(1,0),(-1,0)):
        g2=np.roll(gid,(dy,dx),(0,1));d2=np.roll(od,(dy,dx),(0,1));h2=np.roll(hit,(dy,dx),(0,1));est|=~hit&h2;cop|=hit&h2&(od>d2+.13);inn|=hit&h2&(g2!=gid)&(od>d2+.012)&(od<=d2+.13)
    out[...,0]=np.where(inn,(out[...,0]//8)*8+7,out[...,0]);out[cop|est]=(8,0,0)
    return out
