import numpy as np, ctypes, os
from PIL import Image, ImageDraw, ImageFont
_l=ctypes.CDLL(os.path.join(os.path.dirname(os.path.abspath(__file__)),'rm.so'))
A=lambda *a:np.array(a,float)
nz=lambda a:np.asarray(a,float)/(np.linalg.norm(a)+1e-9)
def rx(a):c,s=np.cos(a),np.sin(a);return np.array([[1,0,0],[0,c,-s],[0,s,c]])
def ry(a):c,s=np.cos(a),np.sin(a);return np.array([[c,0,s],[0,1,0],[-s,0,c]])
def rz(a):c,s=np.cos(a),np.sin(a);return np.array([[c,-s,0],[s,c,0],[0,0,1]])
def rot(e):e=np.radians(e);return ry(e[1])@rx(e[0])@rz(e[2])
def hx(h):return np.array([int(h[i:i+2],16) for i in (0,2,4)],float)
def ramp(h,n=7):
    c=hx(h)/255;out=[]
    for i in range(n):
        k=i/(n-1)
        if k<.6:
            q=k/.6;d=c*np.array([.24,.2,.36])+np.array([.02,.015,.07]);out.append(d*(1-q)+c*q)
        else:
            q=(k-.6)/.4;li=c+(np.array([1,.97,.82])-c)*.62;out.append(c*(1-q)+li*q)
    return np.array(out)*255
class Scena:
    def __init__(s):s.p=[];s.mat=[];s.g=0;s.fr=[];s.frames=[]
    def grp(s):s.g+=1
    def frame(s,R,o,sc=1):s.frames.append((R,o,sc));return len(s.frames)-1
    def cone(s,a,b,ra,rb,m,k=0,f=-1):
        s.p.append([0,s.g,k,*a,ra,*b,rb]+[0]*13);s.mat.append(m);s.fr.append(f)
    def ell(s,c,r,R,m,k=0,f=-1):
        s.p.append([1,s.g,k,*c,0,*r,0,*R.T.ravel()]+[0]*4);s.mat.append(m);s.fr.append(f)
    def box(s,c,h,R,m,rd=.01,k=0,f=-1):
        s.p.append([2,s.g,k,*c,rd,*h,0,*R.T.ravel()]+[0]*4);s.mat.append(m);s.fr.append(f)
def ik(a,t,l1,l2,pole):
    d=t-a;L=np.linalg.norm(d);u=d/(L+1e-9);L=min(L,(l1+l2)*.999);L=max(L,abs(l1-l2)+.01);t=a+u*L
    x=(l1*l1-l2*l2+L*L)/(2*L);h=np.sqrt(max(l1*l1-x*x,0));p=np.asarray(pole,float);p=p-u*(p@u);p=nz(p)
    return a+u*x+p*h,t
def mano(S,h,dir_,palm,m,tipo,sc=1):
    """palmo e dita; tipo: aperta, pugno"""
    d=nz(dir_);n=nz(palm-d*(palm@d));w=np.cross(d,n);R=np.stack([w,d,n],1);S.grp()
    S.ell(h+d*.045*sc,A(.042,.05,.02)*sc,R,m,.02)
    if tipo=='pugno':
        S.ell(h+d*.055*sc,A(.045,.043,.036)*sc,R,m,.012)
        for i in range(4):S.cone(h+d*.09*sc+w*(i-1.5)*.021*sc+n*.012*sc,h+d*.07*sc+w*(i-1.5)*.021*sc+n*.036*sc,.0135*sc,.012*sc,m,.004)
        S.cone(h+d*.05*sc+w*.045*sc,h+d*.07*sc+w*.01*sc+n*.045*sc,.014*sc,.012*sc,m,.006)
    else:
        for i in range(4):
            a=(i-1.5);q=h+d*.085*sc+w*a*.021*sc;e=q+nz(d+w*a*.16+n*.12)*(.078-.008*abs(a-.3))*sc;S.cone(q,e,.0125*sc,.009*sc,m,.006)
        S.cone(h+d*.03*sc+w*.035*sc,h+d*.075*sc+w*.085*sc+n*.015*sc,.015*sc,.011*sc,m,.01)
def persona(S,pos,yaw,pose,look):
    """pose in coordinate del personaggio: +z avanti, +x alla sua sinistra."""
    G=rot([0,yaw,0])@rot(pose.get('corpo',[0,0,0]));pos=np.asarray(pos,float);sc=look.get('scala',1.)
    W=lambda q:pos+G@(np.asarray(q,float)*sc)
    D=lambda q:G@np.asarray(q,float)
    pel=A(*pose.get('bacino',[0,.95,0]));Rp=rot(pose.get('rbacino',[0,0,0]));Rc=rot(pose.get('rbusto',[0,0,0]));Rh=rot(pose.get('rtesta',[0,0,0]))
    gr=look.get('pancia',0);m=look['mat'];top=look.get('tipo','calciatore')
    vita=pel+Rp@A(0,.1,0);pet=vita+Rc@A(0,.23,0);collo=vita+Rc@A(0,.43,-.005);tes=collo+Rh@A(0,.135,.025)
    fT=S.frame(G@Rc,W(pet),sc);RC=G@Rc;RP=G@Rp;RH=G@Rh
    k=look.get('largo',1.)
    # busto
    S.grp();c=m['busto']
    S.ell(W(pet+Rc@A(0,.03,0)),A(.185*k,.19,.125*k)*sc,RC,c,.05,fT)
    S.ell(W(vita+Rc@A(0,.05,.0)),A(.155*k+gr*.35,.17,.112*k+gr*.35)*sc,RC,c,.09,fT)
    if gr:S.ell(W(vita+Rc@A(0,.06,.06+gr*.3)),A(.16+gr*.4,.17+gr*.1,.12+gr*.55)*sc,RC,c,.09,fT)
    S.ell(W(pel+Rp@A(0,.045,0)),A(.165*k+gr*.25,.09,.12+gr*.3)*sc,RP,c,.07,fT)
    S.cone(W(collo+Rc@A(.12*k,-.05,0)),W(collo+Rc@A(-.12*k,-.05,0)),.062*sc,.062*sc,c,.06,fT)
    sh=[];
    for s_ in(1,-1):
        q=vita+Rc@A(s_*.195*k,.365,-.005);q=q+A(*pose.get('spalla'+('S' if s_>0 else 'D'),[0,0,0]));sh.append(q)
    lun=top!='calciatore'
    brac=[]
    for i,s_ in enumerate((1,-1)):
        n='S' if s_>0 else 'D';h=A(*pose['mano'+n]);po=pose.get('gomito'+n,[s_*.6,-.6,-.6]);e,h=ik(sh[i],h,.285,.255,po);brac.append((e,h))
        fA=S.frame(np.stack([nz(np.cross(D(e-sh[i]),D([0,0,1])+1e-3)),nz(D(e-sh[i])),D([0,0,1])],1),W(sh[i]),sc)
        if lun:
            S.cone(W(sh[i]),W(e),.078*sc,.06*sc,m['manica'],.05,fT)
        else:
            S.cone(W(sh[i]),W(sh[i]+(e-sh[i])*.62),.074*sc,.073*sc,m['manica'],.05,fT)
    if lun:
        for i in(0,1):
            e,h=brac[i];S.grp();S.cone(W(e),W(h-(h-e)*.06),.061*sc,.045*sc,m['manica'],.03,fT);S.cone(W(h-(h-e)*.1),W(h-(h-e)*.02),.044*sc,.042*sc,m.get('polso',m['manica']),.0,fT)
    else:
        for i in(0,1):
            e,h=brac[i];S.grp();u=sh[i]+(e-sh[i])*.4
            av=m.get('avam',m['pelle']);S.cone(W(u),W(e),.05*sc,.041*sc,av,.02);S.cone(W(e),W(h),.043*sc,.028*sc,av,.02);S.cone(W(e+(h-e)*.12),W(e+(h-e)*.42),.047*sc,.04*sc,av,.03)
    for i,n in enumerate('SD'):
        e,h=brac[i];s_=1-2*i
        mano(S,W(h),D(pose.get('dir'+n,h-e)),D(pose.get('palmo'+n,[-s_*.3,0,1.])),m.get('guanti',m['pelle']),pose.get('m'+n,'aperta'),sc*look.get('mani',1.08)*(1.35 if 'guanti' in m else 1))
    # collo e colletto
    S.grp();S.cone(W(collo-Rc@A(0,.03,0)),W(tes-Rh@A(0,.04,.02)),.058*sc*(1+gr*.5),.055*sc,m['pelle'],0)
    S.grp()
    for a in np.linspace(0,2*np.pi,11)[:-1]:
        a2=a+2*np.pi/10;f=lambda t:collo+Rc@A(np.sin(t)*.073*k,-.012-.022*np.cos(t),np.cos(t)*.066);S.cone(W(f(a)),W(f(a2)),.0145*sc,.0145*sc,m['colletto'],.01)
    # gambe
    hipx=.095*k
    piedi_=[]
    S.grp();S.ell(W(pel),A(.165*k+gr*.22,.12,.125+gr*.25)*sc,RP,m['calzoni'],.06)
    gam=[]
    for i,s_ in enumerate((1,-1)):
        n='S' if s_>0 else 'D';q=pel+Rp@A(s_*hipx,-.03,0);f=A(*pose['piede'+n]);kn,f=ik(q,f,.445,.43,pose.get('ginocchio'+n,[s_*.15,0,1]));gam.append((q,kn,f))
        if lun:S.cone(W(q),W(kn),.105*sc,.075*sc,m['calzoni'],.05)
        else:S.cone(W(q),W(q+(kn-q)*.66),.1*sc,.108*sc,m['calzoni'],.045)
    for i,n in enumerate('SD'):
        q,kn,f=gam[i];s_=1-2*i;fd=nz(A(*pose.get('punta'+n,[s_*.25,-.15,1])))
        if lun:
            S.grp();S.cone(W(kn),W(f-(f-kn)*.05),.076*sc,.066*sc,m['calzoni'],.03)
        else:
            S.grp();S.cone(W(q+(kn-q)*.4),W(kn),.08*sc,.056*sc,m['pelle'],.03);S.cone(W(kn),W(kn+(f-kn)*.2),.056*sc,.05*sc,m['pelle'],.03)
            u=nz(f-kn);fr=nz(fd-u*(fd@u))
            S.grp();S.cone(W(kn+(f-kn)*.16),W(f),.052*sc,.04*sc,m['calze'],.03);S.cone(W(kn+(f-kn)*.24-fr*.02),W(kn+(f-kn)*.5-fr*.014),.052*sc,.045*sc,m['calze'],.03)
            S.grp();S.cone(W(kn+(f-kn)*.15),W(kn+(f-kn)*.21),.059*sc,.058*sc,m['calze2'],0)
        up=nz(kn-f);S.grp();b=f-up*.035;piedi_.append(b+fd*.09)
        S.cone(W(b-fd*.045),W(b+fd*.06),.05*sc,.046*sc,m['scarpe'],.03);S.cone(W(b+fd*.06),W(b+fd*.165-up*.008),.046*sc,.036*sc,m['scarpe'],.03);S.cone(W(f+up*.02),W(b),.046*sc,.048*sc,m['scarpe'],.02)
        S.grp();S.cone(W(b-fd*.05-up*.035),W(b+fd*.165-up*.035),.03*sc,.026*sc,m['suola'],0)
    # testa
    hs=sc*look.get('testa',1.14);H=lambda x,y,z:W(tes)+RH@(A(x,y,z)*hs);fH=S.frame(RH,W(tes),hs);sk=m['volto']
    S.grp()
    S.ell(H(0,.03,-.012),A(.08,.1,.096)*hs,RH,sk,.03,fH);S.ell(H(0,-.045,.022),A(.06+gr*.1,.056,.062)*hs,RH,sk,.05,fH)
    S.cone(H(0,-.082,.055),H(0,-.082,.06),.024*hs,.02*hs,sk,.03,fH)
    nl=look.get('naso',1.);S.cone(H(0,.018,.086),H(0,-.018,.1+.012*nl),.0115*hs,.0175*nl*hs,sk,.014,fH)
    for s_ in(1,-1):
        S.cone(H(s_*.02,.034,.084),H(s_*.052,.03,.068),.012*hs,.012*hs,sk,.012,fH)
        S.ell(H(s_*.045,-.02,.06),A(.026,.022,.024)*hs,RH,sk,.03,fH)
        S.ell(H(s_*.082,-.002,-.008),A(.012,.03,.02)*hs,RH@ry(s_*.4),sk,.008,fH)
    S.grp();ar=pose.get('ciglia',0.)
    for s_ in(1,-1):S.cone(H(s_*.014,.036-.014*ar,.1),H(s_*.056,.036+.010*ar,.074),.008*hs*look.get('cigl',1),.005*hs,m['capelli'],0)
    ta=look.get('taglio','corto');hc=m['capelli'];S.grp()
    if ta=='ricci':
        rg=np.random.RandomState(5)
        for i in range(70):
            a=rg.uniform(0,2*np.pi);el=rg.uniform(-.55,1.5);d=A(np.cos(el)*np.sin(a),np.sin(el),np.cos(el)*np.cos(a))
            if d[2]>.35 and d[1]<.72:continue
            if d[1]>.86:continue
            S.ell(H(*(A(0,.028,-.018)+d*A(.09,.1,.1))),A(1,1,1)*hs*rg.uniform(.017,.027),RH,hc,.006,fH)
    elif ta!='calvo':
        S.ell(H(0,.052,-.026),A(.088,.092,.095)*hs,RH@rx(-.3),hc,.02,fH)
        rg=np.random.RandomState(look.get('seme',1));n={'corto':14,'lungo':22,'cresta':10}.get(ta,14)
        for i in range(n):
            if ta=='cresta':x=0;a=-.1+i*.16;b=H(x,.045+.095*np.cos(a),.0-.1*np.sin(a)+.05);e=b+RH@(A(rg.uniform(-.015,.015),.05,-.02)*hs)
            elif ta=='lungo' and i<14:a=np.pi*(.42+1.16*i/13);b=H(.085*np.sin(a),.01,-.02+.085*np.cos(a));e=b+RH@(A(.012*np.sin(a),-.1,-.02+look.get('vento',-.03))*hs)
            else:x=rg.uniform(-.06,.06);b=H(x,.125-.4*x*x*4,rg.uniform(-.03,.055));e=b+RH@(A(x*.4,.008,.035)*hs)
            S.cone(b,e,.022*hs,.007*hs,hc,.02,fH)
        for s_ in(1,-1):S.cone(H(s_*.083,.03,.022),H(s_*.081,-.012,.024),.01*hs,.006*hs,hc,.01,fH)
    if look.get('baffi'):
        S.grp()
        for s_ in(1,-1):S.cone(H(s_*.006,-.032,.108),H(s_*.04,-.038,.092),.0155*hs,.0165*hs,m['baffi'],.008);S.cone(H(s_*.04,-.038,.092),H(s_*.072,-.028,.07),.0155*hs,.005*hs,m['baffi'],.008)
    if look.get('cappello'):
        S.grp();S.ell(H(0,.075,-.015),A(.096,.066,.106)*hs,RH,m['cappello'],.01);S.grp();S.ell(H(0,.066,.095),A(.07,.012,.062)*hs,RH@rx(.18),m['cappello'],0)
    if look.get('fischietto'):
        a=vita+Rc@A(.03,.2,.17+gr*.7);S.grp()
        for s_ in(1,-1):S.cone(W(collo+Rc@A(s_*.06,-.03,.05)),W(a),.005*sc,.005*sc,'cordino',0)
        S.grp();S.cone(W(a),W(a+Rc@A(0,-.02,.012)),.017*sc,.02*sc,'metallo',0)
    S.pose_h=(fH,pose)
    S.teste=getattr(S,'teste',{});S.teste[fH]=dict(bocca=pose.get('bocca',.1),occhi=pose.get('occhi',1.),sg=pose.get('sguardo',[0,0]),barba=look.get('barba',0))
    S.busti=getattr(S,'busti',{});S.busti[fT]=look
    return dict(piedi=[W(b) for b in piedi_],W=W,D=D,tes=tes,collo=collo,mani=[W(b[1]) for b in brac])
BA=np.array([[0,8,2,10],[12,4,14,6],[3,11,1,9],[15,7,13,5]])/16.
def h2(a,b,s=0):
    x=np.sin(a*127.1+b*311.7+s*74.7)*43758.5453;return x-np.floor(x)
def rendi(S,cam,mira,fov,sfondo,W=640,H=360,luce=(-.45,.8,.5),contro=(.7,.35,-.65),roll=0):
    cam=np.asarray(cam,float);F=nz(np.asarray(mira,float)-cam);R=nz(np.cross(F,[0,1,0]));U=np.cross(R,F)
    if roll:c,s=np.cos(roll),np.sin(roll);R,U=R*c+U*s,U*c-R*s
    f=1/np.tan(np.radians(fov)/2);L=nz(luce)
    # pannelli ordinati per gruppo
    P=np.array(S.p,np.float32) if S.p else np.zeros((0,24),np.float32)
    c=np.array([*cam,*R,*U,*F,f],np.float32);l=np.array(L,np.float32)
    od=np.zeros((H,W),np.float32);on=np.zeros((H,W,3),np.float32);oi=np.zeros((H,W),np.int32);sh=od.copy();ao=od.copy();gs=od.copy()
    q=lambda a:a.ctypes.data_as(ctypes.c_void_p)
    _l.render(q(P),len(P),q(c),q(l),W,H,q(od),q(on),q(oi),q(sh),q(ao),q(gs))
    yy,xx=np.mgrid[0:H,0:W];sx=(xx+.5-W/2)/(H/2)/f;sy=-(yy+.5-H/2)/(H/2)/f
    d=sx[...,None]*R+sy[...,None]*U+F;d/=np.linalg.norm(d,axis=2,keepdims=True)
    ba=BA[yy%4,xx%4]
    img=sfondo(cam,d,gs,ba,xx,yy).astype(float)
    hit=oi>=0
    if hit.any():
        p=(cam+d*od[...,None])[hit];n=on[hit].astype(float);ii=oi[hit];mats=sorted(set(S.mat));mi=np.array([mats.index(m) for m in S.mat])[ii];fi=np.array(S.fr)[ii]
        stoffa=np.zeros(len(p));
        for j,m in enumerate(mats):
            if MAT[m].get('stoffa'):stoffa[mi==j]=MAT[m]['stoffa']
        # pieghe della stoffa
        w=p*A(1,1,1)
        def fold(q):
            a=q[:,0]*17+q[:,1]*31+q[:,2]*13+1.6*np.sin(q[:,1]*14+q[:,0]*9);b=q[:,0]*-29+q[:,1]*18+q[:,2]*21+1.5*np.sin(q[:,2]*15+q[:,1]*6)
            return np.maximum(np.sin(a),0)**2+.8*np.maximum(np.sin(b),0)**3
        e=.004;f0=fold(w);g=np.stack([(fold(w+np.eye(3)[i]*e)-f0)/e for i in range(3)],1);g-=n*(g*n).sum(1,keepdims=True)
        n=n-g*.018*stoffa[:,None];n/=np.linalg.norm(n,axis=1,keepdims=True)
        dv=d[hit];df=np.clip(n@L,0,1)*np.clip(sh[hit],0,1);hem=.5+.5*n[:,1]
        rim=np.clip(n@nz(contro),0,1)*np.clip(1+(n*dv).sum(1)*.85,0,1)**1.2
        hv=nz(L)-dv;hv/=np.linalg.norm(hv,axis=1,keepdims=True);sp=np.clip((n*hv).sum(1),0,1)
        I=(.17+.17*hem)*ao[hit]+.60*df+.75*rim
        col=np.zeros((len(p),3));bh=ba[hit]
        matn=np.array(mats,object)[mi].copy()
        ov={}   # colori sostituiti (trama)
        for fr in set(fi[fi>=0]):
            s_=fi==fr;Rm,o,sc=S.frames[fr];lp=(p[s_]-o)@Rm/sc;ln=n[s_]@Rm
            if fr in S.busti:
                fn=S.busti[fr].get('trama')
                if fn:
                    a=matn[s_];fn(a,lp,ln);matn[s_]=a
            if fr in S.teste:
                T=S.teste[fr];a=matn[s_];pelle=np.array([x.startswith('volto') for x in a]);x,y,z=lp.T;fro=pelle&(z>.03);op=T['occhi']
                for sg in(1,-1):
                    ex=x-sg*.033;ey=y-.010;q2=(ex/.0205)**2+(ey/(.0135*op))**2
                    a[fro&(q2<1.75)&(ey>0)]='ciglio';a[fro&(q2<1)]='occhio';px,py=T['sg'];a[fro&(q2<1)&((ex-px*.01)**2+(ey-py*.006)**2<.0085**2)]='iride'
                b=T['bocca'];my=y+.056+.012*b;q2=(x/(.026+.012*b))**2+(my/(.004+.026*b))**2
                a[fro&(q2<1.5)&(q2>=1)&(b>.2)]='labbro';a[fro&(q2<1)]='bocca'
                if b>.3:
                    a[fro&(q2<1)&(my>.026*b*.42)]='denti';a[fro&(q2<1)&(my<-.026*b*.45)]='lingua'
                if T['barba']:
                    s2=pelle&(np.array([q_ not in('bocca','denti','lingua','labbro','occhio','iride','ciglio') for q_ in a]))&(y<-.03+.5*np.abs(x)*.6)&(z>-.03);a[s2]=[q_+'_b' for q_ in a[s2]]
                matn[s_]=a
        for m in set(matn):
            s_=matn==m;M=MAT[m];r=M['r'];nl=len(r);v=I[s_]*M.get('g',1)+M.get('sp',0)*sp[s_]**M.get('se',30)
            q_=np.clip(np.floor(v*(nl-1)*1.02+.18+(bh[s_])*.62),0,nl-1).astype(int);col[s_]=r[q_]
        img[hit]=col
        # contorni
        gid=np.full((H,W),-1);gid[hit]=np.array([x[1] for x in S.p])[ii];dep=np.where(hit,od,1e6);chn=np.zeros((H,W),int)
        chars=np.zeros((H,W),bool);inn=np.zeros((H,W),bool)
        for dy,dx in((0,1),(0,-1),(1,0),(-1,0)):
            g2=np.roll(gid,(dy,dx),(0,1));d2=np.roll(dep,(dy,dx),(0,1))
            chars|=hit&(d2>dep+.16);inn|=hit&(g2!=gid)&(d2>dep+.012)&(d2<=dep+.16)
        img[inn]=img[inn]*.5+A(12,8,30)*.12;img[chars]=img[chars]*.16+A(14,10,34)*.85
    return img,dict(cam=cam,R=R,U=U,F=F,f=f,W=W,H=H,dep=od,hit=hit)
def schermo(I,p):
    q=np.asarray(p,float)-I['cam'];z=q@I['F'];return q@I['R']/z*I['f']*I['H']/2+I['W']/2,-(q@I['U'])/z*I['f']*I['H']/2+I['H']/2,z
MAT={}
def mat(n,h,**k):MAT[n]=dict(r=ramp(h),**k)
for n,h,k in[('pelle','e0a078',{}),('pelle2','8a5638',{}),('pelle3','efb58e',{}),('volto','e0a078',{}),('volto2','8a5638',{}),('volto3','ecae88',{}),('volto_b','a87a64',{}),('volto3_b','b39081',{}),('volto2_b','5e3b2c',{}),
 ('occhio','ffffff',dict(g=1.5)),('iride','20150f',dict(g=.8)),('ciglio','3a1f1c',dict(g=.6)),('bocca','4a0f18',dict(g=.6)),('denti','ffffff',dict(g=1.4)),('lingua','c8505a',{}),('labbro','a85a4c',{}),
 ('nero','2a2833',dict(sp=.35)),('capN','2b2124',dict(sp=.4,se=14)),('capB','c99a3c',dict(sp=.3,se=14)),('capM','6b3d22',dict(sp=.35,se=14)),('grigi','b4b6c0',dict(sp=.2)),('baffi','26222a',dict(sp=.3)),
 ('metallo','c4ccd6',dict(sp=.8)),('cordino','d8c020',{}),('bianco','eef0f4',dict(stoffa=1.)),('oro','f0b828',dict(sp=.6)),('verdeF','7ce04a',dict(sp=.4)),('arancioF','ff7a28',dict(sp=.4)),
 ('rosso','cf2434',dict(stoffa=1.)),('blu','2448b8',dict(stoffa=1.)),('blus','1c2c66',dict(stoffa=1.)),('celeste','35b6c8',dict(stoffa=1.)),('giallo','f4d020',dict(stoffa=1.)),('neroS','2c2a3c',dict(stoffa=1.)),('beige','b89a68',dict(stoffa=1.)),('verdeC','3c7a4c',dict(stoffa=1.)),
 ('palla','f6f6f8',dict(sp=.4)),('pallaN','26242e',{}),('palo','f4f6fa',dict(sp=.5)),('legno','a8703c',{}),('plexi','7fc4dc',dict(sp=.5)),('acqua','9fe4ff',dict(g=1.4))]:mat(n,h,**k)
def pallone(S,c,r=.115,rt=(20,30,0)):
    R=rot(rt);S.grp();S.ell(c,A(r,r,r),R,'palla',0);g=(1+5**.5)/2
    for a in[(0,1,g),(0,1,-g),(0,-1,g),(0,-1,-g),(1,g,0),(1,-g,0),(-1,g,0),(-1,-g,0),(g,0,1),(g,0,-1),(-g,0,1),(-g,0,-1)]:
        v=R@nz(a);z=v;x=nz(np.cross(z,[.3,1,.2]));y=np.cross(z,x);S.ell(np.asarray(c)+v*r*.93,A(.4*r,.4*r,.11*r),np.stack([x,y,z],1),'pallaN',0)
def stadio(zs=-38,xs=None,lin=None,colA='cf2434',colB='f4f0e8',porta=None,tele=0,mosaico=None,T0=None,festa=0.,notte=True,seme=0,strisce=5.5,cart=True,alza=.35):
    """prato, cartelloni, tribune piene, tetto, riflettori, cielo"""
    pr=np.array([hx(x) for x in('0f3d22','17552a','1f6e30','2b8636','3b9c3e','56b34a')]);cA,cB=hx(colA),hx(colB)
    vest=np.array([cA,cA,cA,cB,cB,hx('30406e'),hx('e0c050'),hx('4a4a5c'),hx('9a5030'),hx('e8e8f0')]);pel=np.array([hx('e0a078'),hx('c98862'),hx('8a5638'),hx('efb58e')]);cap=np.array([hx('2b2124'),hx('5b3522'),hx('8a8a94'),hx('c99a3c')])
    def f(cam,d,gs,ba,xx,yy):
        H,W=ba.shape;out=np.zeros((H,W,3))
        k=np.clip(d[...,1]*2.2,0,1);sk=np.array([hx(x) for x in('e88a5a','c8587a','7a3c8c','43307e','271f5c','161640')]);kk=np.clip(np.floor(k*5.2+ba*.95),0,5).astype(int);out[:]=sk[kk]
        T=np.full((H,W),1e8)
        # tribune
        for asse,pos in((2,zs),(0,xs)):
            if pos is None:continue
            sg=np.sign(pos);o=1-asse//2*1;u_ax=0 if asse==2 else 2
            cartp=pos-sg*1.6;t=(cartp-cam[asse])/(d[...,asse]+1e-9);y=cam[1]+d[...,1]*t;u=cam[u_ax]+d[...,u_ax]*t
            # piano inclinato: y=1.2+alza*... rispetto alla distanza dopo 'pos'
            m=.62;den=d[...,1]-m*sg*d[...,asse];t2=(1.3+m*sg*(cam[asse]-pos)-cam[1])/(den+1e-9);q=cam[asse]+d[...,asse]*t2;y2=cam[1]+d[...,1]*t2;u2=cam[u_ax]+d[...,u_ax]*t2
            ok=(t2>0)&(sg*(q-pos)>0)&(y2<17)&(t2<T);px=t2*.0032
            v=(y2-1.3)/m;c=np.zeros((H,W,3))+A(26,24,52)
            for dr in(1,0):      # fila dietro, poi quella davanti
                rr=np.floor(v/.85)-0+0*dr;rr=rr-(0 if dr else 1)*0
                r_=np.floor(v/.85+dr*0.);fv=(v/.85-r_)
                if dr==0:r_=r_-1;fv=fv+1
                su=u2/.52+h2(r_,r_*0,1)*7;cu=np.floor(su);fu=(su-cu-.5)*.52;a=h2(cu,r_,2+seme);fv=fv*.85*m*1.25
                if T0 is not None:fv=fv-(.05+.16*festa)*np.abs(np.sin(T0*(4+3*festa)+a*6.28))
                b=h2(cu,r_,3);e=h2(cu,r_,4)
                pres=a>.05;hy=.62+.1*b;ve=vest[(e*10).astype(int)%10];sc=.62+.38*np.clip(1-r_/22,0,1)
                body=pres&(np.abs(fu)<.2-.09*np.clip((fv-hy+.24)/.12,0,1))&(fv<hy-.12);c[body]=(ve*(np.where(fu<0,1.,.72))[...,None]*sc[...,None])[body]
                up=pres&(b>.55)&(np.abs(np.abs(fu)-.18-.05*(fv-.5))<.035)&(fv>hy-.3)&(fv<hy+.26);c[up]=(pel[(a*4).astype(int)%4]*sc[...,None])[up]
                he=pres&((fu/.095)**2+((fv-hy)/.12)**2<1);c[he]=(pel[(b*4).astype(int)%4]*np.where(fu<.02,1,.74)[...,None]*sc[...,None])[he]
                ha=he&(fv>hy+.03);c[ha]=(cap[(e*37).astype(int)%4]*sc[...,None])[ha]
                bo=pres&(b>.55)&((fu/.035)**2+((fv-hy+.045)/.035)**2<1);c[bo]=A(70,16,26)
            c=c*.74+A(8,6,22)
            if mosaico is not None:
                mh,mw=mosaico.shape;cw=.62;ci=np.floor(u2/cw).astype(int)+mw//2;ri=mh-1-np.floor(v/.85).astype(int);mm=(ci>=0)&(ci<mw)&(ri>=0)&(ri<mh);kk_=np.zeros((H,W),int);kk_[mm]=mosaico[ri[mm],ci[mm]];on_=mm&(kk_>0);bordo=((u2/cw)%1<.07)|((v/.85)%1<.1);var=.86+.2*h2(ci*1.,ri*1.,7);pc=np.array([[0,0,0],cA,cB,hx('16225a')]);c[on_]=(pc[kk_]*(np.where(bordo,.62,1)*var)[...,None])[on_]
            # corridoi e parapetti
            co=np.abs((u2+3)%14-7)>6.45;c[co]=A(74,72,104)*(.8+.3*(np.floor(v/.42)%2))[...,None][co]
            for y0 in(7.6,):
                s_=np.abs(y2-y0)<.42;c[s_]=(A(58,60,96)*np.where(y2>y0+.25,1.6,1)[...,None])[s_]
            # sfocatura in lontananza a blocchi
            out[ok]=c[ok];T[ok]=t2[ok]
            tet=(t2>0)&(sg*(q-pos)>0)&(y2>=17)&(y2<19.2)&(t2<T);out[tet]=(np.where((y2>18.3)[...,None],A(92,96,140),A(30,30,62)))[tet];T[tet]=t2[tet]
            ff=tet&(np.abs(u2%9-4.5)<1.1)&(y2<18.2);out[ff]=A(255,250,220)
            mu=(t2>0)&(sg*(q-pos)<=0)&(d[...,1]*0+y2<1.35);tm=(pos-cam[asse])/(d[...,asse]+1e-9);ym=cam[1]+d[...,1]*tm;mu=(tm>0)&(ym>0)&(ym<1.32)&(tm<T);out[mu]=np.where((ym>1.2)[...,None],A(120,124,170),A(44,44,82))[mu];T[mu]=tm[mu]
            if cart:
                s_=(t>0)&(t<T)&(y<1.02)&(y>0);seg=np.floor(u/5.5);uu=(u/5.5-seg);uu=1-uu if (asse==0 and sg<0) or (asse==2 and sg>0) else uu;cc=np.array([hx(x) for x in('f2c21a','e8e8f0','2a58c8','e23a3a','1fa06a','f07820')]);ci=(h2(seg,0*seg,9+seme)*6).astype(int);z_=cc[ci];
                z_=np.where((y>.95)[...,None],A(250,250,250),np.where((y<.09)[...,None],A(40,40,60),z_));out[s_]=z_[s_]
                testo(out,s_,seg,uu,y,h2(seg,seg*0,4+seme));T[s_]=t[s_]
        # prato
        tg=np.where(d[...,1]<-1e-5,-cam[1]/np.minimum(d[...,1],-1e-5),1e8);g=tg<T;gx=cam[0]+d[...,0]*tg;gz=cam[2]+d[...,2]*tg
        st=(np.floor(gx/strisce)%2);fi=.55*h2(np.floor(gx*22),np.floor(gz*22))+.45*h2(np.floor(gx*7),np.floor(gz*7),3);amp=np.clip(9/tg,.12,1)
        v=2.55+st*.95+(fi-.5)*2.3*amp-np.clip(tg-10,0,40)*.012;v=v-np.where(gs<.5,1.75,0);q=np.clip(np.floor(v+ba*.8),0,5).astype(int);c=pr[q]
        lw=np.maximum(.06,tg*.0016)
        L=np.zeros((H,W),bool)
        for l in lin or[]:
            if l[0]=='x':L|=(np.abs(gx-l[1])<lw)&(gz>l[2])&(gz<l[3])
            elif l[0]=='z':L|=(np.abs(gz-l[1])<lw)&(gx>l[2])&(gx<l[3])
            else:L|=np.abs(np.hypot(gx-l[1],gz-l[2])-l[3])<lw
        L&=(fi>.16);c=np.where(L[...,None],np.where((gs<.5)[...,None],A(120,140,170),A(236,244,238)),c);out[g]=c[g]
        if tele:
            pass
        if porta:porta(out,cam,d,T,g,tg)
        return out
    return f
FONT='/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf'
SCR=['VALCE','ANDROCALCIO','BAR SPORT','GOMME GINO','CAFFÈ LINA','PIZZA ALÌ']
_t={}
def tex(s):
    if s not in _t:
        F=ImageFont.truetype(FONT,28);w=int(F.getlength(s))+8;i=Image.new('L',(w,34));ImageDraw.Draw(i).text((4,0),s,255,F);_t[s]=np.array(i)>110
    return _t[s]
def testo(out,sel,seg,uu,y,h):
    ix=(h*len(SCR)).astype(int)
    for j,s in enumerate(SCR):
        T=tex(s);th,tw=T.shape;asp=tw/th;ww=min(.9,asp*.7/5.5);m=sel&(ix==j)&(np.abs(uu-.5)<ww/2)&(y>.14)&(y<.88)
        if m.any():
            a=((uu[m]-.5)/ww+.5)*(tw-1);b=(1-(y[m]-.14)/.74)*(th-1);k=T[b.astype(int),a.astype(int)];o=out[m];lum=o.sum(1);o[k]=np.where((lum[k]>430)[:,None],A(30,26,60),A(255,255,250));out[m]=o

def mosaico_scritta(t,h=15,larg=132,bande=True):
    F=ImageFont.truetype(FONT,13);i=Image.new('L',(larg,h));d=ImageDraw.Draw(i);d.text((larg/2,h/2+.5),t,255,F,anchor='mm');T=np.array(i)>120
    m=np.ones((h,larg),int);
    if bande:m[(np.add.outer(np.arange(h),np.arange(larg))//9)%2==0]=1
    m[:1]=2;m[-1:]=2;m[T]=2;return m
def ombra_z(I,z):return (I['dep']>z)|~I['hit']
def fumo(im,I,p,col,seme=0,n=26,alto=6.,forza=1.,vento=.5,lar=1.):
    """colonna di fumo a sbuffi, tre toni con retinatura; coperta da ciò che sta davanti"""
    rg=np.random.RandomState(seme);H,W=I['H'],I['W'];yy,xx=np.mgrid[0:H,0:W];ba=BA[yy%4,xx%4];c=hx(col);dens=np.zeros((H,W));luce=np.zeros((H,W));p=np.asarray(p,float);z0=schermo(I,p)[2]
    for i in range(n):
        v=(i+rg.rand())/n;q=p+A(vento*v*alto*.6+rg.normal(0,.22+.5*v)*lar,v*alto,rg.normal(0,.2));x,y,z=schermo(I,q);r=(.28+1.15*v)*lar*rg.uniform(.75,1.25)*I['f']*H/2/z
        x0,x1=int(max(0,x-r)),int(min(W,x+r+1));y0,y1=int(max(0,y-r)),int(min(H,y+r+1))
        if x0>=x1 or y0>=y1:continue
        dx=(xx[y0:y1,x0:x1]-x)/r;dy=(yy[y0:y1,x0:x1]-y)/r;d2=dx*dx+dy*dy;b=np.clip(1-d2,0,1);a=b*(1-v)**.55*1.25*forza
        s_=dens[y0:y1,x0:x1];l=luce[y0:y1,x0:x1];m=b>.02;h=np.clip(.55-.45*dx-.5*dy,0,1);l[m]=(l[m]*s_[m]+h[m]*a[m])/(s_[m]+a[m]+1e-6);s_+=a*(1-s_*.45)
    vis=ombra_z(I,z0);liv=np.clip(dens,0,1);al=np.where(liv+ba*.22>.92,.9,np.where(liv+ba*.3>.58,.66,np.where(liv+ba*.34>.36,.36,0)))*vis
    t=np.clip(np.floor(luce*3.2+ba*.8),0,3).astype(int);pal=np.stack([c*.45+A(20,10,40)*.4,c*.78,c,c*.55+A(255,250,235)*.45]);im[:]=im*(1-al[...,None])+pal[t]*al[...,None]
def torcia(im,I,p,col):
    x,y,z=schermo(I,p);H,W=I['H'],I['W'];yy,xx=np.mgrid[0:H,0:W];r=np.hypot(xx-x,yy-y)*z/I['f']/H*2;ba=BA[yy%4,xx%4];v=ombra_z(I,z);m=v&(r<1.1)&(ba>r/1.1);im[m]=im[m]*.45+hx(col)*.55;m=v&(r<.3);im[m]=hx('ffd890');m=v&(r<.16);im[m]=A(255,255,245)
def poligono(I,pts):
    i=Image.new('L',(I['W'],I['H']));q=[schermo(I,p) for p in pts]
    if min(a[2] for a in q)<=.1:return None,0
    ImageDraw.Draw(i).polygon([(a[0],a[1]) for a in q],fill=255);return np.array(i)>0,sum(a[2] for a in q)/len(q)
def bandiera(im,I,p,col1,col2,tipo=0,t=0.,larg=4.,alta=2.6,asta=5.,verso=1):
    p=np.asarray(p,float);u=np.linspace(0,1,15);nr=6;vis_=None
    a,b=schermo(I,p),schermo(I,p+A(0,asta,0));d=Image.new('L',(I['W'],I['H']));ImageDraw.Draw(d).line([a[0],a[1],b[0],b[1]],fill=255,width=max(1,int(.07*I['f']*I['H']/2/a[2])));m=(np.array(d)>0)&ombra_z(I,a[2]);im[m]=hx('6a5238')
    G=lambda i,j:p+A(verso*u[i]*larg,asta-j/nr*alta+np.sin(u[i]*6.5-t)*.26*u[i]**.6-u[i]*.45,np.cos(u[i]*6.5-t)*.35*u[i])
    c1,c2=hx(col1),hx(col2)
    for i in range(14):
        l=np.cos(u[i]*6.5-t+.6)
        for j in range(nr):
            q=[(j<nr/2),((i//3+j//2)%2==0),not((5<=i<=8)or(2<=j<=3)),((i//2)%2==0),abs(i/2.3-j)<1.4][tipo%5];c=c1 if q else c2;m,z=poligono(I,[G(i,j),G(i+1,j),G(i+1,j+1),G(i,j+1)])
            if m is None:continue
            m&=ombra_z(I,z);im[m]=c*(1.12 if l>.5 else .92 if l>-.2 else .62)
def megaschermo(im,I,c,w,h,contenuto):
    """contenuto: immagine PIL; telaio, piloni, righe dei LED"""
    c=np.asarray(c,float);P=lambda x,y:c+A(x*w/2,y*h/2,0)
    for e,k in((.18,'141722'),(.10,'3c4254'),(.03,'0a0c14')):
        m,z=poligono(I,[P(-1-e*2/w,1+e*2/h),P(1+e*2/w,1+e*2/h),P(1+e*2/w,-1-e*2/h),P(-1-e*2/w,-1-e*2/h)]);m&=ombra_z(I,z);im[m]=hx(k)
    a=schermo(I,P(-1,1));b=schermo(I,P(1,-1));H,W=I['H'],I['W'];yy,xx=np.mgrid[0:H,0:W];u=(xx+.5-a[0])/(b[0]-a[0]);v=(yy+.5-a[1])/(b[1]-a[1]);m=(u>=0)&(u<1)&(v>=0)&(v<1)&ombra_z(I,a[2])
    T=np.array(contenuto.convert('RGB').resize((max(2,int(b[0]-a[0])),max(2,int(b[1]-a[1]))),Image.LANCZOS)).astype(float);th,tw=T.shape[:2];im[m]=np.clip(T[(v[m]*th).astype(int),(u[m]*tw).astype(int)]*np.where(yy[m]%2==0,1.12,.9)[:,None]+6,0,255)
def spot(tipo,**k):
    i=Image.new('RGB',(320,180));d=ImageDraw.Draw(i);F=lambda n:ImageFont.truetype(FONT,n)
    def tx(x,y,s,n,c,b=None):d.text((x,y),s,c,F(n),anchor='mm',stroke_width=3 if b else 0,stroke_fill=b)
    if tipo=='gol':
        for j in range(-6,14):d.polygon([(j*32,0),(j*32+16,0),(j*32+76,180),(j*32+60,180)],fill='#cf2434')
        for j in range(-6,14):d.polygon([(j*32+16,0),(j*32+32,0),(j*32+92,180),(j*32+76,180)],fill='#f4f0e8')
        d.rectangle([0,44,320,136],fill='#141420');tx(160,90,'GOOOL!',70,'#ffd820')
    elif tipo=='fuori':
        d.rectangle([0,0,320,180],fill='#141a3c');tx(160,66,'FUORI!',64,'#ff5040');tx(160,136,'di pochissimo...',27,'#e8e8f0')
    elif tipo=='pizza':
        d.rectangle([0,0,320,180],fill='#b81c1c');d.rectangle([0,122,320,180],fill='#f2c21a');d.ellipse([22,14,118,110],fill='#e8a040');d.ellipse([30,22,110,102],fill='#f8d868')
        for x,y in((50,44),(82,40),(92,74),(58,80),(72,60)):d.ellipse([x-9,y-9,x+9,y+9],fill='#c02020')
        tx(218,44,'PIZZERIA',30,'white');tx(218,82,'VESUVIO',34,'white');tx(160,151,'IL MISTER NE VUOLE DUE',21,'#401008')
    elif tipo=='officina':
        d.rectangle([0,0,320,180],fill='#1650b0');d.polygon([(66,12),(26,84),(60,84),(40,150),(108,66),(72,66),(98,12)],fill='#ffd820');tx(214,50,'OFFICINA',30,'white');tx(214,92,'SAETTA',38,'#ffd820');tx(206,146,'Zero fuorigioco',22,'white')
    elif tipo=='gara':
        d.rectangle([0,0,320,180],fill='#0c2454');d.rectangle([0,0,100,44],fill='#cf2434');d.rectangle([220,0,320,44],fill='#35b6c8');tx(50,23,'CASA',26,'white');tx(270,23,'OSPITI',22,'white');tx(160,23,k.get('min',"90'"),28,'#ffd820');tx(160,112,k.get('ris','1 - 1'),84,'#fff4c8')
    return i

def fumo_t(im,I,p,col,t,seme=0,n=22,alto=6.,forza=1.,vento=.5,lar=1.,vel=.16):
    """fumo animato: gli sbuffi salgono e ricominciano"""
    rg=np.random.RandomState(seme);H,W=I['H'],I['W'];ba=BA[np.arange(H)[:,None]%4,np.arange(W)[None]%4];c=hx(col);p=np.asarray(p,float);x0_,y0_,z0=schermo(I,p)
    if z0<.4:return
    R0=I['f']*H/2/z0;bx0=int(np.clip(min(x0_,x0_+vento*alto*.6*R0)-2.6*lar*R0,0,W));bx1=int(np.clip(max(x0_,x0_+vento*alto*.6*R0)+2.6*lar*R0,0,W));by0=int(np.clip(y0_-(alto+2*lar)*R0,0,H));by1=int(np.clip(y0_+1.2*lar*R0,0,H))
    if bx1-bx0<2 or by1-by0<2:return
    h,w=by1-by0,bx1-bx0;yy,xx=np.mgrid[by0:by1,bx0:bx1].astype(np.float32);dens=np.zeros((h,w),np.float32);luce=np.zeros((h,w),np.float32)
    par=[(rg.rand(),rg.normal(),rg.normal(),rg.uniform(.75,1.25)) for _ in range(n)]
    for i in range(n):
        f,g1,g2,rr=par[i];v=((i+f)/n+t*vel)%1;q=p+A(vento*v*alto*.6+g1*(.22+.5*v)*lar+.25*np.sin(t*1.3+i)*v*lar,v*alto,g2*.2);x,y,z=schermo(I,q);r=(.28+1.15*v)*lar*rr*R0
        a0,a1=int(max(0,x-r-bx0)),int(min(w,x+r+1-bx0));b0,b1=int(max(0,y-r-by0)),int(min(h,y+r+1-by0))
        if a0>=a1 or b0>=b1:continue
        dx=(xx[b0:b1,a0:a1]-x)/r;dy=(yy[b0:b1,a0:a1]-y)/r;b=np.clip(1-dx*dx-dy*dy,0,1);al=b*(1-v)**.55*1.25*forza*min(1,v*12);s_=dens[b0:b1,a0:a1];l=luce[b0:b1,a0:a1];m=b>.02;hh=np.clip(.55-.45*dx-.5*dy,0,1);l[m]=(l[m]*s_[m]+hh[m]*al[m])/(s_[m]+al[m]+1e-6);s_+=al*(1-s_*.45)
    ba=ba[by0:by1,bx0:bx1];vis=ombra_z(I,z0)[by0:by1,bx0:bx1];liv=np.clip(dens,0,1);al=np.where(liv+ba*.22>.92,.9,np.where(liv+ba*.3>.58,.66,np.where(liv+ba*.34>.36,.36,0)))*vis
    tt=np.clip(np.floor(luce*3.2+ba*.8),0,3).astype(int);pal=np.stack([c*.45+A(20,10,40)*.4,c*.78,c,c*.55+A(255,250,235)*.45]);sub=im[by0:by1,bx0:bx1];sub[:]=sub*(1-al[...,None])+pal[tt]*al[...,None]
