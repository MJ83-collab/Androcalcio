import sys;sys.path.insert(0,'/home/claude/lav2')
from giri import *;exec(open('/home/claude/at/vv.py').read().split("if __name__")[0].split('\n',1)[1])
from indica0 import q
A=App(900,1000,q=2);o=Image.new('RGB',(1800,1000));g=dict(q['g'][0],tag=3)
foto(A,g,'vigile',.2,(.12,1.70,1.05,0,1.67,0,18),'/tmp/v.jpg');o.paste(Image.open('/tmp/v.jpg').resize((900,1000)),(0,0))
foto(A,g,'fianchi',.2,(.9,1.35,2.6,0,1.18,0,36),'/tmp/v.jpg');o.paste(Image.open('/tmp/v.jpg').resize((900,1000)),(900,0));o.save('mis.jpg')
