"""Posa -> 17 matrici delle ossa (3x4). Le pose sono quelle di strumenti/giocatori_hd/pose.py"""
import sys,numpy as np
sys.path.insert(0,'/home/claude/androcalcio/strumenti/giocatori_hd')
from pose import *
from corpo import O,A
nz=lambda a:a/(np.linalg.norm(a)+1e-9)
def rx(a):c,s=np.cos(a),np.sin(a);return np.array([[1,0,0],[0,c,-s],[0,s,c]])
def ry(a):c,s=np.cos(a),np.sin(a);return np.array([[c,0,s],[0,1,0],[-s,0,c]])
def rz(a):c,s=np.cos(a),np.sin(a);return np.array([[c,-s,0],[s,c,0],[0,0,1]])
def rot(e):e=np.radians(e);return ry(e[1])@rx(e[0])@rz(e[2])
def ik(a,t,l1,l2,pole):
    d=t-a;L=np.linalg.norm(d);u=d/(L+1e-9);L=min(L,(l1+l2)*.9985);L=max(L,abs(l1-l2)+.02);t=a+u*L;x=(l1*l1-l2*l2+L*L)/(2*L);h=np.sqrt(max(l1*l1-x*x,0));p=np.asarray(pole,float);p=nz(p-u*(p@u));return a+u*x+p*h,t,p
def tela(d,p):d=nz(d);p=nz(p-d*(p@d));return np.stack([np.cross(d,p),d,p],1)
MIR=np.diag([-1.,1,1])
def ossa(pose,pos=(0,0,0),yaw=0.):
    pose=dict(pose);g=lambda n,d:np.array(pose.get(n,d),float)
    G=ry(np.radians(yaw))@rot(g('corpo',[0,0,0]));base=np.array(pos,float)+ry(np.radians(yaw))@A(0,pose.get('_y',0.),pose.get('_z',0.))
    pel=g('bacino',[0,.95,0]);Rp=rot(g('rbacino',[0,0,0]));Rc=rot(g('rbusto',[0,0,0]));Rh=rot(g('rtesta',[0,0,0]))
    vita=pel+Rp@A(0,.10,0);Rm=rot(g('rbacino',[0,0,0])*.5+g('rbusto',[0,0,0])*.5)   # colonna: metà strada
    M=np.zeros((17,3,4));R_=[None]*17;T_=[None]*17
    def metti(i,R,riposo,posto):M[i,:,:3]=G@R;M[i,:,3]=base+G@(posto-R@riposo)
    metti(0,Rp,O['bacino'],pel);metti(1,Rm,O['vita'],vita);petto=vita+Rm@(O['petto']-O['vita']);metti(2,Rc,O['petto'],petto)
    collo=petto+Rc@(O['collo']-O['petto']);Rn=rot(g('rbusto',[0,0,0])*.5+g('rtesta',[0,0,0])*.5);metti(3,Rn,O['collo'],collo);tes=collo+Rn@(O['testa']-O['collo']);metti(4,Rh,O['testa'],tes)
    for i,(n,s) in enumerate((('S',1),('D',-1))):
        m=A(s,1,1);rs,rg,rp=O['spalla']*m,O['gomito']*m,O['polso']*m;h=g('mano'+n,[s*.3,.95,.1]);sh=petto+Rc@(rs-O['petto'])
        al=nz(h-sh);sh=sh+Rc@A(0,1,0)*max(0,al[1])*.062+Rc@A(-s,0,0)*max(0,al[1])*.034     # la spalla sale quando il braccio si alza
        po=g('gomito'+n,[s*.4,-.5,-.8]);e,w,p=ik(sh,h,.285,.255,po);rp0=A(s*.25,0,-1)
        F0=tela(rg-rs,rp0);F=tela(e-sh,p);metti(5+i,F@F0.T,rs,sh);Fa0=tela(rp-rg,rp0);Fa=tela(w-e,p);Ra=Fa@Fa0.T;metti(7+i,Ra,rg,e);Rm_=Ra@rx(np.radians(-8))
        if 'dita'+n in pose:                                                   # verso delle dita (24/12): la mano si piega al polso
            u=nz(w-e);v=nz(np.array(pose['dita'+n],float));x=np.cross(u,v);c=u@v;K=np.array([[0,-x[2],x[1]],[x[2],0,-x[0]],[-x[1],x[0],0]]);Rm_=(np.eye(3)+K+K@K/(1+max(c,-.99)))@Rm_
        if 'posa'+n in pose:                                                   # mano intera (26/12): (verso delle dita, verso del palmo) nel riferimento del corpo
            F,N=(np.array(v,float) for v in pose['posa'+n]);F=nz(F);N=nz(N-F*(N@F));f0=nz(A(s*.406,-.908,-.10));n0=A(-s*.902,-.380,-.204);n0=nz(n0-f0*(n0@f0));Rm_=np.stack([F,N,np.cross(F,N)],1)@np.stack([f0,n0,np.cross(f0,n0)],1).T
        metti(9+i,Rm_,rp,w)
        ra,rk,rc=O['anca']*m,O['ginocchio']*m,O['caviglia']*m;q=pel+Rp@(ra-O['bacino']);f=g('piede'+n,[s*.12,.08,0]);k,f,p=ik(q,f,.4433,.4306,g('ginocchio'+n,[s*.12,0,1]))
        z=A(0,0,1.);metti(11+i,tela(k-q,p)@tela(rk-ra,z).T,ra,q);metti(13+i,tela(f-k,p)@tela(rc-rk,z).T,rk,k)
        d=nz(g('punta'+n,[s*.2,-.1,1]));up=nz(k-f);u=nz(up-d*(up@d));Fp=np.stack([np.cross(u,d),u,d],1);d0=nz(A(s*.07,-.02,1));u0=nz(A(0,1,0)-d0*d0[1]);F0=np.stack([np.cross(u0,d0),u0,d0],1);metti(15+i,Fp@F0.T,rc,f)
    return M.astype(np.float32)
def riposo():
    M=np.zeros((17,3,4),np.float32);M[:,:,:3]=np.eye(3);return M
