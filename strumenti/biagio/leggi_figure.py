import struct,zlib,numpy as np;from PIL import Image
d=open('/home/claude/androcalcio/app/src/main/assets/biagio.bin','rb').read();i=4;n,=struct.unpack('<H',d[4:6]);nc=d[6];i=7;pal=np.frombuffer(d[i:i+nc*3],'u1').reshape(-1,3);i+=nc*3;V=[]
for _ in range(n):
    l=d[i];nome=d[i+1:i+1+l].decode();i+=1+l;ev,ppm,N,D=d[i:i+4];i+=4;ini=struct.unpack('<%dI'%(N*D+1),d[i:i+4*(N*D+1)]);i+=4*(N*D+1);V.append((nome,ev,ppm,N,D,ini))
base=i;T=np.r_[[[0,0,0],[16,12,32]],pal].astype('u1');o=Image.new('RGB',(1500,660),(80,140,75));y=0
for ev in(48,28,10):
    x=0
    for v in V:
        if v[1]!=ev or x>1380:continue
        for q in(1,v[4]//4+v[4]):
            if x>1380:break
            b=zlib.decompress(d[base+v[5][q]:base+v[5][q+1]],-15);w,h=b[0],b[1];p=np.frombuffer(b[6:],'u1').reshape(h,w);im=np.dstack([T[p],(p>0)*255]).astype('u1');s=2 if ev<48 else 3;k=Image.fromarray(im).resize((w*s,h*s),0);o.paste(k,(x,y),k);x+=w*s+8
    y+=210
o.save('/home/claude/v/fi.png');print([v[:5] for v in V])
