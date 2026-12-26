import sys
from strisce import *
D={q['n']:q for q in json.load(open('pre.json'))}
if sys.argv[1]=='v':
    A=App(548,1126,q=2)
    for i in(0,1,2):striscia(A,D[f'pre{i}v'],[2.6],f'p{i}v.jpg',W=480,col=1)
else:
    A=App(1126,520,q=2)
    for i in(0,1,2):striscia(A,D[f'pre{i}o'],[2.6],f'p{i}o.jpg',W=860,col=1)
    L=[Image.open(f'p{i}v.jpg') for i in range(3)];R=[Image.open(f'p{i}o.jpg') for i in range(3)]
    o=Image.new('RGB',(480*3+860,max(L[0].height,3*R[0].height)))
    for i in range(3):o.paste(L[i],(i*480,0));o.paste(R[i],(1440,i*R[0].height))
    o.save('v_pre.jpg',quality=88)
