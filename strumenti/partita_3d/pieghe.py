import numpy as np;from PIL import Image
N=512;r=np.random.RandomState(4)
def rum(fx,fy,s):
    k=np.fft.fftfreq(N)*N;X,Y=np.meshgrid(k,k);a=np.exp(-((X/fx)**2+(Y/fy)**2));z=np.fft.ifft2(np.fft.fft2(r.normal(size=(N,N)))*a).real;return z/z.std()*s
y,x=np.mgrid[0:N,0:N]
w=rum(3,3,1);h=np.zeros((N,N))
for fx,fy,a in((5,2.2,1.),(9,4,.55),(16,8,.25)):
    q=rum(fx,fy,1);h+=a*(1-np.abs(np.tanh(q*1.2)))**1.4      # creste morbide
h=h-h.min();h/=h.max();gx=(np.roll(h,-1,1)-np.roll(h,1,1));gy=(np.roll(h,-1,0)-np.roll(h,1,0));g=np.stack([-gx*26,-gy*26],-1);g=g/np.sqrt(1+(g**2).sum(-1,keepdims=True))
o=np.zeros((N,N,4),np.uint8);o[...,:2]=np.clip(g*127+128,0,255);o[...,2]=255;o[...,3]=np.clip(120+h*170,0,255);o.tofile('pieghe.bin')
