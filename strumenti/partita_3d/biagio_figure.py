"""Biagio in retroHD: dalla maglia 3D alle figure a punti. Scrive assets/biagio.bin e i ritratti."""
import io,base64,struct,zlib,sys;from cane import *;from regia import quadro;from gira import Motore;import cv2;from PIL import Image
VISTE=[(48,40,8),(28,56,8),(10,92,8)];N_=dict(galoppa=12,trotta=8,fermo=6,pipi=4,seduto=6,gioca=6,annusa=4)
OUT='/home/claude/androcalcio/app/src/main/assets/biagio.bin'
def foto(m,p,yaw,ev,ppm,S,ax,ay,cap=1,strati=8):
    e=np.radians(ev);D=60.;H=S/ppm;fov=np.degrees(2*np.arctan(H/2/D));cy=(ay-S/2)/ppm;U=A(0,np.cos(e),-np.sin(e));B=A(0,np.sin(e),np.cos(e));c=U*cy;cam=c+B*D
    fr=quadro(cam,c,fov,[],(0,.11,-200),(0,0,0),3,cane=dict(o=[float(x) for x in ossa_cane(p,(0,0,0),yaw).ravel()],cap=cap,strati=strati),solo=1);fr['luce']=dict(fr['luce'],nebbia=0.,esp=1.0)
    d=m.p.evaluate('f=>S.fotogramma(f)',fr);return np.array(Image.open(io.BytesIO(base64.b64decode(d.split(',')[1]))).convert('RGBA'))
def punti(im,k):
    a=im[...,3:].astype(np.float32)/255;q=cv2.resize(np.concatenate([im[...,:3]*a,a*255],2).astype(np.float32),None,fx=1/k,fy=1/k,interpolation=cv2.INTER_AREA);al=q[...,3]/255;on=al>.42;rgb=np.where(on[...,None],q[...,:3]/np.maximum(al,.01)[...,None],0)
    b=cv2.dilate(on.astype(np.uint8),np.array([[0,1,0],[1,1,1],[0,1,0]],np.uint8))>0;return rgb.clip(0,255),on,b&~on
if __name__=='__main__':
    R=[];voci=[]
    for ev,ppm,nd in VISTE:
        K=4;S=int(1.7*ppm)*K;m=Motore(S,S)
        for n,N in N_.items():
            if ev==10 and n not in('galoppa','trotta','seduto','fermo'):continue
            D=16 if n=='galoppa' and ev!=10 else nd;voci.append((n,ev,ppm,N,D))
            for f in range(N):
                for d in range(D):R.append(punti(foto(m,MOSSE[n][1](f/N),d*360/D,ev,ppm*K,S,S/2,S*.72),K)+(int(S/K/2),int(round(S/K*.72))))
        m.b.close();m.pw.stop();print(ev,len(R),flush=True)
    camp=np.concatenate([r[r2][::7] for r,r2,*_ in R[::5]]);pal=Image.fromarray(camp.astype(np.uint8)[None]).quantize(63,method=Image.Quantize.MEDIANCUT);P=np.array(pal.getpalette()[:63*3]).reshape(-1,3)
    def ind(rgb):return ((rgb[:,None,:].astype(np.float32)-P[None])**2*A(.3,.59,.11)).sum(2).argmin(1)
    T=b'BIA1'+struct.pack('<H',len(voci))+bytes([len(P)])+P.astype(np.uint8).tobytes();pos=0;j=0;B=[]
    for n,ev,ppm,N,D in voci:
        T+=bytes([len(n)])+n.encode()+bytes([ev,ppm,N,D])
        for _ in range(N*D):
            rgb,on,bo,ax,ay=R[j];j+=1;o=np.zeros(on.shape,np.uint8);o[on]=ind(rgb[on])+2;o[bo]=1;ys=np.where(o.any(1))[0];xs=np.where(o.any(0))[0];c=o[ys[0]:ys[-1]+1,xs[0]:xs[-1]+1]
            k=zlib.compressobj(9,zlib.DEFLATED,-15);z=k.compress(struct.pack('<BBhh',c.shape[1],c.shape[0],ax-xs[0],ay-ys[0])+c.tobytes())+k.flush();T+=struct.pack('<I',pos);pos+=len(z);B.append(z)
        T+=struct.pack('<I',pos)
    open(OUT,'wb').write(T+b''.join(B));print(len(B),'figure',(len(T)+pos)//1024,'KB')
