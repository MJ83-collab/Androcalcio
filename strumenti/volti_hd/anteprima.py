import re
from PIL import Image, ImageDraw, ImageFont
t=open('app/src/main/java/it/androcalcio/engine/Falso3D.kt',encoding='utf-8').read()
r=re.findall(r'^\s+"([.HhSsEMmNCcKB]{24})",$',t,re.M)
base=r[:23]+r[23:34]
def m(h): assert len(h)==12,h; return h+h[::-1]
# testa calva
for i,h in enumerate(["........SSSS",".......SSSSS","......SSSSSS","......SSSSSS","......SSSSSS"]): base[i]=m(h)
def S(**k): return {int(a[1:].replace('_','-')):(m(v) if len(v)==12 else v) for a,v in k.items()}
def O(d): return {a:(m(v) if len(v)==12 else v) for a,v in d.items()}
cap=["........HHHH",".......HHHHH","......HHHHHH"]
TAGLI=[
 ("laterale",O({0:"........HHHHHHHH........",1:".......HHHHHHHHHHH......",2:"......HHHHHHHHHHHH......",3:"......HHHHhhhhh.hH......",4:"......HHh.........h....."[:24]})),
 ("punte",O({-2:".......H...H......",-1:"",0:""})),
 ("corto",O({0:cap[0],1:cap[1],2:"......hhhhhh"})),
 ("pelato",{}),
 ("frangia",O({0:cap[0],1:cap[1],2:cap[2],3:"......HHHHHH",4:"......HH.HHh",5:".....HH.....",6:".....H......"})),
 ("cresta",O({-3:"..........HH",-2:"..........HH",-1:"..........HH",0:"........hhHH",1:".......hhhHH",2:"......hh..HH",3:"..........hh"})),
 ("afro",O({-3:".......HHHHH",-2:".....HHHHHHH",-1:"....HHHHHHHH",0:"...HHHHHHHHH",1:"...HHHHHHHHH",2:"...HHHHHHHHH",3:"...HHHHhhhhh",4:"...HHHh.....",5:"...HHH......",6:"....HH......"})),
 ("lunghi",O({0:cap[0],1:cap[1],2:cap[2],3:".....HHHhhhh",4:".....HH.....",5:".....HH.....",6:".....HH.....",7:".....HH.....",8:".....HH.....",9:".....HHh....",10:".....HHH....",11:".....hh....."})),
 ("ricci",O({-1:".......HH.HH",0:"......HHHHHH",1:".....HHhHHhH",2:".....HHHHHHH",3:"......h.h.h."})),
 ("riga",O({0:cap[0],1:cap[1],2:"......HHHHHh",3:"......HHHHh.",4:"......HHh...",5:"......H....."})),
 ("ciuffo",O({-3:"........HHHHHH..........",-2:".......HHHHHHHHH........",-1:".......HHHHHHHHHH.......",0:"......HHHHHHHHHHHH......",1:"......HHHhhhhhhHHH......",2:"......HH........HH......"})),
 ("scodella",O({0:"........HHHH",1:"......HHHHHH",2:".....HHHHHHH",3:".....HHHHHHH",4:".....HHhhhhh",5:".....HH....."})),
 ("treccine",O({0:cap[0],1:".......HhHhH",2:"......HhHhHh",3:"......hH....",4:".....HH.....",5:".....hh.....",6:".....HH.....",7:".....hh.....",8:".....HH.....",9:".....hh....."})),
 ("stempiato",O({1:".......H....",2:"......HH....",3:"......HH....",4:"......HH....",5:"......H....."})),
]
TAGLI[1]=("punte",O({-2:"......H..H..H..H..H.....",-1:"......HH.HH.HH.HH.HH....",0:"......HHHHHHHHHHHH......",1:".......HHHHHHHHHH.......",2:"......HHHHHHHHHHHH......",3:"......HHhhhhhhhhHH......"}))
BARBE=[("nessuna",{}),("baffi",O({7:".........hHH"})),("pizzetto",O({9:"..........HH",10:"...........H"})),
 ("barba",O({6:"......H.....",7:"......HH.hHH",8:"......HHHHss",9:".......HHHHH",10:".........HHH"})),
 ("barbona",O({6:"......HH....",7:"......HHHhHH",8:"......HHHHss",9:"......HHHHHH",10:".......HHHHH",11:".........HHH",12:"..........HH"})),
 ("basette",O({4:"......H.....",5:"......H.....",6:"......H.....",7:"......H....."}))]
FASCIA=O({3:"......FFFFFF"}); ORECCHINO={7:".....O.................."}
OCCHIALI=[{},O({5:"......GGGGGG",6:".......GG..."}),O({4:".......GG...",5:"......G..GGG",6:".......GG..."}),
 O({4:"......GGGG..",5:"......G..GGG",6:"......GGGG.."}),O({5:"......VVVVVV",6:"......VVVVVV"})]
OFF=3
def comp(tg,b=0,ex=0,oc=0):
    g=[['.']*24 for _ in range(34+OFF)]
    def put(rows):
        for y,row in rows.items():
            if not row: continue
            assert len(row)==24,(row,len(row))
            for x,ch in enumerate(row):
                if ch!='.': g[y+OFF][x]=ch
    put(dict(enumerate(base))); put(BARBE[b][1]); put(TAGLI[tg][1])
    if ex==4: put(FASCIA)
    if ex==3: put(ORECCHINO)
    put(OCCHIALI[oc]); return [''.join(r) for r in g]
def shade(c): return tuple(int(v*.74) for v in c)
def paint(d,f,x0,y0,k,pelle,cap_):
    col={'H':cap_,'h':shade(cap_),'S':pelle,'s':shade(pelle),'E':(17,17,17),'M':(200,30,40),'m':(148,22,30),'N':(255,255,255),'C':(245,245,245),'c':(181,181,181),'K':(200,30,40),'B':(17,17,17),'F':(255,255,255),'O':(255,213,79),'G':(17,17,17),'V':(41,182,246)}
    for y,row in enumerate(f):
        for x,ch in enumerate(row):
            if ch in col: d.rectangle([x0+x*k,y0+y*k,x0+x*k+k-1,y0+y*k+k-1],fill=col[ch])
font=ImageFont.load_default(size=18)
W=5*180; img=Image.new('RGB',(W,6*290),(62,156,58)); d=ImageDraw.Draw(img)
P=[(241,201,160),(141,90,60),(255,219,185),(198,134,86),(96,60,40)]; C=[(58,42,26),(20,20,20),(224,180,70),(170,70,30),(150,150,150)]
cells=[(f"{i+1} {n}",comp(i),i) for i,(n,_) in enumerate(TAGLI)]
cells+=[(n,comp(2,i),i) for i,(n,_) in enumerate(BARBE) if i]
cells+=[("fascia",comp(7,0,4),0),("orecchino",comp(2,0,3),1),("occhiali sole",comp(0,0,0,1),0),("tondi",comp(9,0,0,2),2),("rettangolari",comp(2,0,0,3),3),("visore",comp(3,0,0,4),0)]
for n,(lab,f,i) in enumerate(cells):
    x=(n%5)*180+18; y=(n//5)*290+10
    paint(d,f,x,y,6,P[i%5],C[(i*2)%5]); d.text((x,y+37*6+8),lab,font=font,fill=(255,255,255))
img=img.crop((0,0,W,((len(cells)+4)//5)*260+150 if False else ((len(cells)+4)//5)*290)); img.save('omini_volti.png'); print(len(cells))
