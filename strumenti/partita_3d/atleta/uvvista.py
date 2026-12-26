from mhbase import *;import cv2
im=np.zeros((1400,1400,3),np.uint8);col={}
sc=set(zona('scalp_solid'));li=set(zona('lips_solid'));ey=set(zona('eyelids_solid'));fa=set(zona('face_solid'))
for k,(f,u) in enumerate(zip(F['body'],FU['body'])):
    h=W17[f,4].mean()>.5;c=(90,90,90)
    if h:c=(200,200,200)
    if k in fa:c=(80,200,80)
    if k in sc:c=(200,80,80)
    if k in li:c=(80,80,230)
    if k in ey:c=(0,230,230)
    p=UV[u].copy();p[:,1]=1-p[:,1];cv2.polylines(im,[np.round(p*1400).astype(int)],True,c,1)
cv2.imwrite('uv.png',im);ii=[u for k,(f,u) in enumerate(zip(F['body'],FU['body'])) if W17[f,4].mean()>.3];q=UV[np.concatenate(ii)];print(q.min(0),q.max(0))
print(len(sc),len(li),len(ey),len(fa));q=UV[np.unique(np.concatenate(FU['helper-l-eye']))];print(q.min(0),q.max(0))
