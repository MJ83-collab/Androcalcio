import pickle,cv2,numpy as np,subprocess
from PIL import Image,ImageDraw,ImageFont
import sys
FPS=int(sys.argv[1]);FONT=sys.argv[2]
F,cap,_=pickle.load(open('film6.pkl','rb'));N=len(F);del F
T={'uno':'Uno contro uno: affondo, scivolata, tuffo','ruba':'Il difensore ruba palla','giravolta':'Entrata mancata, muro e parata','testa':'Colpo di testa e parata a terra','fallo':"Fallo: l'arbitro arriva e decide",'RALLENTATORE: SCIVOLATA E FALLO':'Al rallentatore: scivolata e fallo','RALLENTATORE: TUFFO, CADUTA E RIALZATA':'Al rallentatore: tuffo, caduta, rialzata','RALLENTATORE: CONTRASTO':'Al rallentatore: contrasto','CHI HA SUBITO IL GOL':'Chi ha subito il gol: ognuno reagisce col suo carattere'}
def fascia(t):
    f=ImageFont.truetype(FONT,28);w=int(f.getlength(t))+44;im=Image.new('RGB',(w,52),(14,20,30));d=ImageDraw.Draw(im);d.rectangle((0,0,6,52),fill=(255,140,30));d.text((24,9),t,font=f,fill=(255,255,255));return np.array(im)[...,::-1]
def metti(q,b,x=36,y=632):
    h,w=b.shape[:2];q[y:y+h,x:x+w]=cv2.addWeighted(q[y:y+h,x:x+w],.15,b,.85,0)
p=subprocess.Popen(f'ffmpeg -y -loglevel error -f rawvideo -pix_fmt bgr24 -s 1280x720 -r {FPS} -i - -c:v libx264 -preset medium -crf 20 -pix_fmt yuv420p -movflags +faststart Difensori_portieri_Biagio.mp4'.split(),stdin=subprocess.PIPE)
B={a:fascia(T[t]) for a,b,t in cap};cur=None
for i in range(N):
    q=cv2.imread(f'fot6/{i:05d}.jpg');cur=B.get(i,cur);metti(q,cur);p.stdin.write(q.tobytes())
bg=cv2.imread('fot6/00000.jpg')[200:560,40:680];bg=cv2.GaussianBlur(cv2.resize(bg,(1280,720)),(0,0),9);cv2.line(bg,(640,0),(640,720),(20,20,20),4)
R='/home/claude/androcalcio/app/src/main/res/drawable-nodpi/'
def fig(n):
    a=np.array(Image.open(R+n).convert('RGBA'));s=a.shape[1]//6;o=[]
    for i in range(30):
        c=cv2.resize(a[i//6*s:(i//6+1)*s,i%6*s:(i%6+1)*s],(640,640),interpolation=cv2.INTER_NEAREST if s<200 else cv2.INTER_CUBIC);o.append((c[...,2::-1],cv2.cvtColor(c[...,3],cv2.COLOR_GRAY2BGR)))
    return o
A,C=fig('leccata_px.webp'),fig('leccata_hd.webp');b1,b2=fascia('retroHD'),fascia('83Kfake')
for i in range(int(3.6*FPS)):
    q=bg.copy();j=min(29,int(i/FPS*12))
    for x,(c,a) in((0,A[j]),(640,C[j])):
        z=q[80:720,x:x+640];z[:]=cv2.add(cv2.multiply(z,255-a,scale=1/255),cv2.multiply(c,a,scale=1/255))
    metti(q,b1,24,20);metti(q,b2,664,20);p.stdin.write(q.tobytes())
p.stdin.close();p.wait()
