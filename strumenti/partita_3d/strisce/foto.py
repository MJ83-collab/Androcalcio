"""Le foto di squadra, uno schema per riquadro (dump.sh prima): python3 foto.py"""
from strisce import *
D={q['n']:q for q in json.load(open('dump.json'))};A=App(548,1126);F=[]
for i in range(7):striscia(A,D[f'foto{i}'],[1.0],f'x{i}.jpg',W=548,col=1);F.append(Image.open(f'x{i}.jpg').crop((0,420,548,840)))
o=Image.new('RGB',(548*4,420*2))
for i,im in enumerate(F):o.paste(im,(i%4*548,i//4*420))
o.save('v_foto.jpg',quality=88)
