"""Piedi e contatti in 83Kfake: i giocatori corrono a varie velocita', in curva, fermandosi. Misura quanto scivola il piede d'appoggio
(metri al secondo) e quanto va sotto terra. python3 prova_passi.py [cartella immagini]"""
import sys,math,base64
import prova_app as P
JS="""([st,dt])=>{const s=K83.s;let t=window._t||1000;performance.now=()=>window._t;window._t=t;s.stato(st);s.dts=1;window._t=t+dt*1000;s.passo(dt);
 return s.g.slice(0,22).map(e=>[0,1].map(l=>{const o=e.o,r=(15+l)*12,x=l?-.105:.105,p=(y,z)=>[0,4,8].map(k=>o[r+k]*x+o[r+k+1]*y+o[r+k+2]*z+o[r+k+3]);const a=p(0,-.05),b=p(0,.05),c=p(0,.16);return[b[0],Math.min(a[1],b[1],c[1]),b[2]]}))}"""
A=P.App(900,420);A.prepara(P.squadre());ve=[0,.6,1.4,2.2,3,4,5,6.5,8];dt=1/60;pr=None;S={};giu=0
I=P.IDX
for f in range(240):
    t=f*dt;a=[5250,3400,0,0,0,5250,3400,1,-1,23]
    for i in range(23):
        v=ve[i] if i<9 else 0;x=2000+i*150;y=1000+i*300
        if i<9:x+=v*t*100;ang=0;m='fermo' if v<.35 else 'cammina' if v<2.4 else 'corsetta' if v<4.6 else 'corre'
        elif i<13:   # curve
            w=(5.,3.)[i%2]/6.;ang=w*t;x+=600*math.sin(ang);y+=-600*math.cos(ang);m='corre' if i%2==0 else 'corsetta'
        elif i<15:   # scatto e frenata
            q=2*math.sin(t*1.6);x+=100*(q*1.6);sp=abs(3.2*1.6*math.cos(t*1.6));ang=0 if math.cos(t*1.6)>=0 else math.pi;m='fermo' if sp<.35 else 'cammina' if sp<2.4 else 'corsetta' if sp<4.6 else 'corre'
        else:ang=0;m=['pronto','addosso','fianchi','applauso','contrasto','tiro','passa','protesta'][i-15]
        a+=[round(x),round(y),0,round(((ang+math.pi)%(2*math.pi)-math.pi)*1000),I[m],int((v*t/min(4.6,1+.37*v) if 0<i<9 else t*.9)%1*1000)]   # ciclo come engine/Andatura
    a+=[0,0,0,0,'',0,0,0];r=A.p.evaluate(JS,[a,dt])
    if pr and f>40:
        for i in range(22):
            for l in(0,1):
                b,c=pr[i][l],r[i][l];giu=min(giu,c[1])
                if b[1]<.02 and c[1]<.02:S.setdefault(i,[]).append(math.hypot(c[0]-b[0],c[2]-b[2])/dt)
    pr=r
N=[f'dritto {v} m/s' for v in ve]+['curva 3','curva 5','curva 3','curva 5','scatto','scatto','pronto','addosso','fianchi','applauso','contrasto','tiro','passa']
for i in sorted(S):q=sorted(S[i]);print(f'{N[i]:14s} scivola: media {sum(q)/len(q):.2f}  peggio(95%) {q[int(len(q)*.95)]:.2f} m/s')
print('sotto terra al massimo:',round(giu,3),'m')
