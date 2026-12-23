// gcc -O3 -march=native -ffast-math -shared -fPIC orto.c -o orto.so -lm
// Come ../intro_hd/rm.c ma senza prospettiva: una finestra w×h attorno al personaggio, per le figure dei giocatori.
#include "../intro_hd/rm.c"
static void carica(const float*pr,int n){
 memcpy(P,pr,n*S*4);N=n;G=0;for(int i=0;i<n;i++){if(i==0||P[i][1]!=P[i-1][1]){gs[G]=i;if(G)ge[G-1]=i;G++;}}if(G)ge[G-1]=n;
 for(int g=0;g<G;g++){V lo=v(1e9,1e9,1e9),hi=v(-1e9,-1e9,-1e9);for(int i=gs[g];i<ge[g];i++){float*q=P[i];V c[2];float r[2];int m=1;c[0]=v(q[3],q[4],q[5]);
   if(q[0]==0){c[1]=v(q[7],q[8],q[9]);r[0]=q[6];r[1]=q[10];m=2;}else if(q[0]==1)r[0]=fmaxf(q[7],fmaxf(q[8],q[9]));else r[0]=len(v(q[7],q[8],q[9]));
   for(int j=0;j<m;j++){lo=v(fminf(lo.x,c[j].x-r[j]),fminf(lo.y,c[j].y-r[j]),fminf(lo.z,c[j].z-r[j]));hi=v(fmaxf(hi.x,c[j].x+r[j]),fmaxf(hi.y,c[j].y+r[j]),fmaxf(hi.z,c[j].z+r[j]));}}
  gc[g]=mul(add(lo,hi),.5f);gr[g]=len(sub(hi,lo))*.5f+.03f;}}
/** b = destra, su, avanti (9 numeri); (ax,ay) = pixel dell'origine; ppm = pixel per metro */
void orto(const float*pr,int n,const float*b,const float*L,int w,int h,float ax,float ay,float ppm,float*od,float*on,int*oi,float*osh,float*oao){
 carica(pr,n);V R=v(b[0],b[1],b[2]),U=v(b[3],b[4],b[5]),F=v(b[6],b[7],b[8]),l=v(L[0],L[1],L[2]);
 for(int y=0;y<h;y++)for(int x=0;x<w;x++){int o=y*w+x;V ro=add(add(mul(R,(x+.5f-ax)/ppm),mul(U,-(y+.5f-ay)/ppm)),mul(F,-4));
  float t=0;int id=-1,hit=0;od[o]=1e6;oi[o]=-1;
  for(int i=0;i<140&&t<8;i++){float d=map(add(ro,mul(F,t)),&id);if(d<.0012f&&id>=0){hit=1;break;}t+=d*.93f;}
  if(!hit)continue;
  V p=add(ro,mul(F,t));float e=.0025f;V k[4]={{1,-1,-1},{-1,-1,1},{-1,1,-1},{1,1,1}};V q=v(0,0,0);for(int j=0;j<4;j++)q=add(q,mul(k[j],map(add(p,mul(k[j],e)),0)));q=mul(q,1/(len(q)+1e-9f));
  od[o]=t;oi[o]=id;on[o*3]=q.x;on[o*3+1]=q.y;on[o*3+2]=q.z;osh[o]=shadow(add(p,mul(q,.012f)),l);
  float a=0,g=1;for(int j=1;j<=4;j++){float z=.03f*j;a+=(z-map(add(p,mul(q,z)),0))*g;g*=.7f;}oao[o]=fmaxf(0,1-3.2f*a);}}
