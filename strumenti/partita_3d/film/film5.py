from gioco import *
import pickle
FPS=30;PASSI=4
def contatti(g,pal):
    r=[]
    for q in g:
        for i,w in enumerate(piedi_mondo(q)):
            if w[1]<.30:r+=[float(w[0]),float(w[1]),float(w[2]),.115 if i%2==0 else .095]
    r+=[float(pal[0]),float(pal[1]-RP),float(pal[2]),.12];return r[-256:]
def fo(s,cam,mira,fov,vic,centro,raggio,**k):
    g=s.gente(vic);return quadro(cam,mira,fov,g,s.pal.p,centro,raggio,rot=s.pal.rot.tolist(),piedi=contatti(g,s.pal.p),rete=[float(x) for x in s.pal.rete],T=s.t,**k)
TIT_=dict(filtrante='FILTRANTE',pallonetto='PALLONETTO',arretrato='PASSAGGIO ARRETRATO',lungo='LANCIO TROPPO LUNGO E CROSS')
def tv(nome):
    s=SCENE[nome]();c=s.pal.p.copy();F=[];fine=None;c[1]=0;gol=None;vc=A(0,0,0)
    while fine is None or s.t<fine:
        for _ in range(PASSI):
            s.avanza();m=s.pal.p*A(1,0,1)+s.pal.v*A(1,0,1)*.22
            if s.att:m=m*.72+s.att['chi'].p*.28
            m=A(np.clip(m[0],-46,46.6),0,m[2]*.72);vc=vc+((m-c)*7.-vc*5.0)*DT;c=c+vc*DT       # anche la telecamera ha massa
            if gol is None and s.pal.p[0]>52.6 and abs(s.pal.p[2])<3.66 and s.pal.p[1]<2.44:gol=s.t
        if fine is None and not s.att:fine=s.t+1.45
        F.append(fo(s,(c[0]-2.4,9.0,c[2]+20.),(c[0]+.3,.45,c[2]-.2),25.5,(),(c[0],0,c[2]),15.5,festa=float(su(gol,gol+.4,s.t)) if gol else 0.))
    return F,s
def replay(nome,t0,t1,chi,lato_cam,rit=3,segue=1.):
    s=SCENE[nome]();F=[]
    while s.t<t0:s.avanza()
    a=s.A[chi];c=a.p.copy();n=0
    while s.t<t1:
        for _ in range(4//rit if rit<4 else 1):s.avanza()
        n+=1;c=c+(a.p-c)*.12;cam=c+A(*lato_cam)
        F.append(fo(s,cam,c+A(.35,.80,0),36,(a,s.por),(c[0]+1,0,c[2]),7,fili=8.,apre=1.2,fuoco=float(np.linalg.norm(cam-c)),dof=.55))
    return F
if __name__=='__main__':
    from gira import Motore
    if sys.argv[1]=='fai':
        F=[];cap=[]
        def met(x,t):cap.append((len(F),len(F)+len(x),t));F.extend(x)
        info={}
        for n in('dribbling','pochi_piedi','testata','rovesciata','veronica','sombrero','lungo'):
            f,s=tv(n);met(f,n);info[n]=s.fatti
        ev={n:{e[1]:e[0] for e in v} for n,v in info.items()}
        for n,e,chi,cam,a,b in(('lungo','TIRO AL VOLO',2,(.7,.25,3.5),-.45,.55),('dribbling','DOPPIO PASSO',0,(1.7,.35,3.4),-1.0,.25),('testata','COLPO DI TESTA',1,(.8,.3,4.1),-.45,.45),('rovesciata','ROVESCIATA',1,(1.3,.3,4.5),-.62,.75)):
            t=ev[n][e];met(replay(n,t+a,t+b,chi,cam,rit=2),'RALLENTATORE: '+e)
        pickle.dump((F,cap,info),open('film5.pkl','wb'));print(len(F),cap)
    else:
        F,cap,_=pickle.load(open('film5.pkl','rb'));k,n=int(sys.argv[2]),int(sys.argv[3]);os.makedirs('fot5',exist_ok=True)
        if sys.argv[1]=='prova':
            import cv2;m=Motore(960,540);L=[];
            for i in range(k,n,int(sys.argv[4])):
                m.foto(F[i],'y.jpg');q=cv2.imread('y.jpg');cv2.putText(q,str(i),(8,34),0,1,(0,255,255),2);L.append(q)
            L+=[L[-1]*0]*(-len(L)%4);cv2.imwrite('/home/claude/v/f5.jpg',cv2.vconcat([cv2.hconcat(L[a:a+4]) for a in range(0,len(L),4)]))
        else:
            m=Motore(1280,720)
            for i in range(k,len(F),n):
                if not os.path.exists(f'fot5/{i:04d}.jpg'):m.foto(F[i],f'fot5/{i:04d}.jpg')
