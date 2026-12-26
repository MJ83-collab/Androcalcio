"""Dipinge la pelle del viso sulle forme vere della testa: maschere (labbra, sopracciglia, barba) e tinta (rossori, occhiaie, macchie, vene). -> k83/viso_m.webp, viso_p.webp"""
from volti_mh import *;import cv2,numba as nb
R=1024;AN=2.2;Y0,Y1=1.545,1.815;ZC=.005
@nb.njit(cache=True)
def raster(U,C,T,R):
    Z=np.full((R,R),-1e9);O=np.zeros((R,R,C.shape[1]))
    for t in range(len(T)):
        a,b,c=U[T[t,0]],U[T[t,1]],U[T[t,2]];d=(b[0]-a[0])*(c[1]-a[1])-(b[1]-a[1])*(c[0]-a[0])
        if abs(d)<1e-9 or max(a[0],b[0],c[0])-min(a[0],b[0],c[0])>R*.4:continue
        for y in range(max(0,int(min(a[1],b[1],c[1]))),min(R-1,int(max(a[1],b[1],c[1]))+1)+1):
            for x in range(max(0,int(min(a[0],b[0],c[0]))),min(R-1,int(max(a[0],b[0],c[0]))+1)+1):
                px,py=x+.5,y+.5;w1=((px-a[0])*(c[1]-a[1])-(py-a[1])*(c[0]-a[0]))/d;w2=((b[0]-a[0])*(py-a[1])-(b[1]-a[1])*(px-a[0]))/d;w0=1-w1-w2
                if w0<-.002 or w1<-.002 or w2<-.002:continue
                q=w0*C[T[t,0]]+w1*C[T[t,1]]+w2*C[T[t,2]]
                if q[6]>Z[y,x]:Z[y,x]=q[6];O[y,x]=q
    return O,Z
def rumore(s,seme=0,ott=4):
    r=np.random.RandomState(seme);o=np.zeros((R,R),np.float32);a=1;t=0
    for k in range(ott):
        n=max(2,int(R/s*2**k));o+=a*cv2.resize(r.rand(n,n).astype(np.float32),(R,R),interpolation=cv2.INTER_CUBIC);t+=a;a*=.55
    return o/t
def fai(D):
    P,_=teste();T=CORPO[W17[CORPO].mean(1)[:,3:5].sum(1)>.4];N=np.zeros_like(P);N[:NB]=normali(P[:NB],CORPO)
    a=np.arctan2(P[:,0],P[:,2]-ZC);U=np.c_[(a/(2*AN)+.5)*R,(Y1-P[:,1])/(Y1-Y0)*R];r=np.hypot(P[:,0],P[:,2]-ZC)
    lap=np.zeros(len(P));from stoffa import vicinato
    Mv=vicinato(len(P),CORPO);cav=((Mv@P-P)*N).sum(1)
    for _ in range(1):cav=.5*cav+.5*(Mv@cav)
    O,Z=raster(U,np.c_[P,N,r,cav],T,R);ok=Z>0;x,y,z=O[...,0],O[...,1],O[...,2];n=O[...,3:6];X=np.abs(x);cav=O[...,7]
    fr=ss(.03,.06,z)
    # --- labbra: arco di cupido, angoli, bordo morbido
    L=.0262;u=np.clip(X/L,0,1);mezzo=1.6168-.0012*u**2
    su=mezzo+(.0078-.0012*np.exp(-(X/.0028)**2)+.0010*np.exp(-((X-.0058)/.0035)**2))*(1-u**2.2)**.9;giu=mezzo-.0128*(1-u**2.4)**.75
    n1=(rumore(24,3)-.5)*.0012;lab=ss(.0009,-.0009,np.maximum(y-su+n1,giu-y+n1))*(X<L)*(z>.075)
    grinze=np.sin(x*4200+6*rumore(40,8))*.5+.5
    # --- sopracciglia: peli uno per uno
    so=np.zeros((R,R),np.float32);rs=np.random.RandomState(5);S4=4;cs=np.zeros((R*2,R*2),np.float32)
    def uv(xx,yy):   # punto del viso (x,y) -> pixel: cerca la z vera
        return None
    # tabella inversa: per ogni (x,y) davanti, l'angolo
    gx=np.linspace(-.07,.07,281);gy=np.linspace(1.68,1.74,121);from scipy.interpolate import griddata
    m=ok&(fr>.3)&(y>1.675)&(y<1.745);pts=np.c_[x[m],y[m]][::3];va=np.arctan2(x[m],z[m]-ZC)[::3];G=griddata(pts,va,tuple(np.meshgrid(gx,gy)),method='linear',fill_value=0)
    def pix(xx,yy):
        i=np.clip((xx+.07)/.14*280,0,279.9);j=np.clip((yy-1.68)/.06*120,0,119.9);i0,j0=int(i),int(j);f,g=i-i0,j-j0;a_=(G[j0,i0]*(1-f)+G[j0,i0+1]*f)*(1-g)+(G[j0+1,i0]*(1-f)+G[j0+1,i0+1]*f)*g
        return ((a_/(2*AN)+.5)*R*2,(Y1-yy)/(Y1-Y0)*R*2)
    for lato in(-1,1):
        for _ in range(1050):
            t=rs.rand()**.9;cx=.0125+t*.0405;cy=1.7075+.0062*np.sin(np.pi*min(1,t*.78)**1.15)-.0045*max(0,t-.68)/.32;h=.0044*(1-.62*max(0,t-.45)/.55)*(.75+.25*min(1,t/.12));v=rs.uniform(-1,1);yy=cy+v*h
            an=np.radians(62-58*min(1,t/.35)-22*max(0,t-.5)*2)+(-v)*.35*(t>.15)+rs.normal()*.12;l=.0052*(1-.35*t)*rs.uniform(.7,1.15);p0=(cx,yy);p1=(cx+l*.55*np.cos(an),yy+l*.55*np.sin(an));p2=(p1[0]+l*.45*np.cos(an-.25),p1[1]+l*.45*np.sin(an-.25))
            q=np.array([pix(lato*a_,b_) for a_,b_ in(p0,p1,p2)]);tm=np.zeros_like(cs);forza=rs.uniform(.45,.85)*(1-.55*abs(v)**3)*min(1,.35+t/.10)
            x0,y0=np.floor(q.min(0)).astype(int)-3;x1,y1=np.ceil(q.max(0)).astype(int)+4;f=np.zeros((y1-y0,x1-x0),np.uint8);cv2.polylines(f,[np.round((q-[x0,y0])*16).astype(np.int32)],False,int(255*forza),1,cv2.LINE_AA,4);cs[y0:y1,x0:x1]=1-(1-cs[y0:y1,x0:x1])*(1-f/255.)
    so=cv2.resize(cs,(R,R),interpolation=cv2.INTER_AREA);so=np.clip(so*1.15+.30*cv2.GaussianBlur(so,(0,0),3.),0,1)
    # --- barba: baffi, mento, mascella fino alla basetta; via dalle guance
    ang=np.abs(np.arctan2(x,z-ZC));linea=np.interp(ang,[0,.25,.42,.62,.85,1.10,1.28],[1.640,1.637,1.622,1.622,1.636,1.664,1.690])+(rumore(60,11)-.5)*.007
    ba=ss(.004,-.006,y-linea)*ss(1.42,1.27,ang)*ss(1.553,1.578,y+.05*np.clip(ang-.7,0,1));ba*=1-lab
    ba*=1-.75*np.exp(-((X-.021)/.007)**2-((y-1.6035)/.006)**2);ba*=1-.35*np.exp(-(X/.0045)**2-((y-1.632)/.006)**2);ba*=1-.4*np.exp(-((X-.030)/.006)**2-((y-1.612)/.008)**2)
    # --- tinta della pelle (moltiplica il colore): 128 = invariato
    r1,r2,r3=rumore(150,1),rumore(28,2,3),rumore(7,4,2);t=np.ones((R,R,3))
    def tinta(m,c):
        nonlocal t;t=t*(1+(np.array(c)-1)*m[...,None])
    e=lambda cx,cy,rx,ry:np.exp(-((X-cx)/rx)**2-((y-cy)/ry)**2)*fr
    tinta(e(.047,1.652,.020,.017)*(.6+.8*r2),(1.05,.86,.83));tinta(e(0,1.652,.014,.012),(1.05,.85,.81));tinta(e(0,1.585,.016,.012),(1.03,.90,.87))
    tinta(np.exp(-((ang-1.62)/.16)**2-((y-1.675)/.03)**2),(1.06,.80,.77));tinta(e(.030,1.6775,.014,.0045),(.90,.82,.84));tinta(e(.019,1.690,.006,.006),(.95,.80,.78))
    tinta(e(.030,1.7015,.017,.0045),(.92,.84,.82));tinta(ss(1.725,1.76,y)*fr*.6,(1.02,1.0,.95));tinta(np.exp(-((X-(.0165+.33*np.clip(1.646-y,0,1)))/.0035)**2)*(y<1.647)*(y>1.612)*fr,(.96,.92,.91))
    t*=(1+.13*(r1-.5)+.12*(r2-.5)+.07*(r3-.5))[...,None];t[...,1:]*=(1-.06*(r2-.5))[...,None]
    t*=np.clip(1-np.clip(cav/.0016,0,1)*.30,.6,1)[...,None]**np.array([.75,1.05,1.1])
    for _ in range(26):
        i,j=rs.randint(R),rs.randint(R);q=np.exp(-(((np.arange(R)-i)/rs.uniform(1.,2.4))[None]**2+((np.arange(R)-j)/rs.uniform(1.,2.4))[:,None]**2));t*=(1-rs.uniform(.12,.4)*q*(fr>0))[...,None]
    M=np.stack([lab*(.82+.18*grinze),so,np.clip(ba,0,1)],-1)
    def riempi(im):   # fuori dalla testa: colore vicino, cosi' le mipmap non sbiadiscono
        b=(~ok).astype(np.uint8);b=cv2.dilate(b,np.ones((3,3)));return cv2.inpaint(im,b,3,cv2.INPAINT_TELEA) if b.mean()<.35 else im
    M=riempi((np.clip(M,0,1)*255).astype(np.uint8));t=riempi((np.clip(t*.5,0,1)*255).astype(np.uint8))
    cv2.imwrite(D+'/viso_m.webp',M[...,::-1],[cv2.IMWRITE_WEBP_QUALITY,92]);cv2.imwrite(D+'/viso_p.webp',t[...,::-1],[cv2.IMWRITE_WEBP_QUALITY,92]);cv2.imwrite('visom.jpg',np.hstack([M[...,::-1],t[...,::-1]]));print(ok.mean())
if __name__=='__main__':fai('/home/claude/at/k83')
