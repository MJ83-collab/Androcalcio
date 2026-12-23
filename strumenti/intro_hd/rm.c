// gcc -O3 -march=native -ffast-math -fopenmp -shared -fPIC rm.c -o rm.so -lm
#include <math.h>
#include <string.h>
#define S 24
typedef struct{float x,y,z;}V;
static inline V v(float x,float y,float z){V r={x,y,z};return r;}
static inline V sub(V a,V b){return v(a.x-b.x,a.y-b.y,a.z-b.z);}
static inline V add(V a,V b){return v(a.x+b.x,a.y+b.y,a.z+b.z);}
static inline V mul(V a,float s){return v(a.x*s,a.y*s,a.z*s);}
static inline float dot(V a,V b){return a.x*b.x+a.y*b.y+a.z*b.z;}
static inline float len(V a){return sqrtf(dot(a,a));}
static float P[4000][S];static int N,G;static int gs[1500],ge[1500];static V gc[1500];static float gr[1500];
static float prim(const float*q,V p){int t=(int)q[0];V a=v(q[3],q[4],q[5]),b=v(q[7],q[8],q[9]);float r1=q[6],r2=q[10];
 if(t==0){V ba=sub(b,a);float l2=dot(ba,ba);if(l2<1e-10f)return len(sub(p,a))-fmaxf(r1,r2);
  float rr=r1-r2,a2=l2-rr*rr;if(a2<=0)return fminf(len(sub(p,a))-r1,len(sub(p,b))-r2);float il2=1.f/l2;V pa=sub(p,a);float y=dot(pa,ba),z=y-l2;V w=sub(mul(pa,l2),mul(ba,y));float x2=dot(w,w),y2=y*y*l2,z2=z*z*l2;
  float k=(rr>0?1:rr<0?-1:0)*rr*rr*x2;
  if((z>0?1:-1)*a2*z2>k)return sqrtf(x2+z2)*il2-r2;
  if((y>0?1:-1)*a2*y2<k)return sqrtf(x2+y2)*il2-r1;
  return (sqrtf(x2*a2*il2)+y*rr)*il2-r1;}
 V d=sub(p,a);V l=v(q[11]*d.x+q[12]*d.y+q[13]*d.z,q[14]*d.x+q[15]*d.y+q[16]*d.z,q[17]*d.x+q[18]*d.y+q[19]*d.z);
 if(t==1){V e=v(l.x/b.x,l.y/b.y,l.z/b.z),f=v(e.x/b.x,e.y/b.y,e.z/b.z);float k0=len(e),k1=len(f);if(k1<1e-6f)return -b.x;return k0*(k0-1)/k1;}
 V o=v(fabsf(l.x)-b.x+r1,fabsf(l.y)-b.y+r1,fabsf(l.z)-b.z+r1);V m=v(fmaxf(o.x,0),fmaxf(o.y,0),fmaxf(o.z,0));
 return len(m)+fminf(fmaxf(o.x,fmaxf(o.y,o.z)),0)-r1;}
static float map(V p,int*id){float best=1e9;int bi=-1;
 for(int g=0;g<G;g++){float lb=len(sub(p,gc[g]))-gr[g];if(lb>=best)continue;if(lb>.12f){best=lb;bi=-1;continue;}
  float d=1e9,dm=1e9;int im=-1;for(int i=gs[g];i<ge[g];i++){float e=prim(P[i],p),k=P[i][2];if(e<dm){dm=e;im=i;}
   if(k>0&&d<1e8){float h=fmaxf(k-fabsf(d-e),0)/k;d=fminf(d,e)-h*h*k*.25f;}else d=fminf(d,e);}
  if(d<best){best=d;bi=im;}}
 if(id)*id=bi;return best;}
static float shadow(V p,V l){float t=.02f,r=1;for(int i=0;i<48&&t<7;i++){float h=map(add(p,mul(l,t)),0);if(h<.002f)return 0;r=fminf(r,14*h/t);t+=fminf(fmaxf(h,.012f),.5f);}return r;}
void render(const float*pr,int n,const float*cam,const float*L,int W,int H,float*od,float*on,int*oi,float*osh,float*oao,float*gsh){
 memcpy(P,pr,n*S*4);N=n;G=0;for(int i=0;i<n;i++){if(i==0||P[i][1]!=P[i-1][1]){gs[G]=i;if(G)ge[G-1]=i;G++;}}if(G)ge[G-1]=n;
 for(int g=0;g<G;g++){V lo=v(1e9,1e9,1e9),hi=v(-1e9,-1e9,-1e9);for(int i=gs[g];i<ge[g];i++){float*q=P[i];V c[2];float r[2];int m=1;c[0]=v(q[3],q[4],q[5]);
   if(q[0]==0){c[1]=v(q[7],q[8],q[9]);r[0]=q[6];r[1]=q[10];m=2;}else if(q[0]==1)r[0]=fmaxf(q[7],fmaxf(q[8],q[9]));else r[0]=len(v(q[7],q[8],q[9]));
   for(int j=0;j<m;j++){lo=v(fminf(lo.x,c[j].x-r[j]),fminf(lo.y,c[j].y-r[j]),fminf(lo.z,c[j].z-r[j]));hi=v(fmaxf(hi.x,c[j].x+r[j]),fmaxf(hi.y,c[j].y+r[j]),fmaxf(hi.z,c[j].z+r[j]));}}
  gc[g]=mul(add(lo,hi),.5f);gr[g]=len(sub(hi,lo))*.5f+.03f;}
 V ro=v(cam[0],cam[1],cam[2]),R=v(cam[3],cam[4],cam[5]),U=v(cam[6],cam[7],cam[8]),F=v(cam[9],cam[10],cam[11]);float f=cam[12];V l=v(L[0],L[1],L[2]);
 #pragma omp parallel for schedule(dynamic,4)
 for(int y=0;y<H;y++)for(int x=0;x<W;x++){int o=y*W+x;float sx=(x+.5f-W*.5f)/(H*.5f)/f,sy=-(y+.5f-H*.5f)/(H*.5f)/f;V d=add(add(mul(R,sx),mul(U,sy)),F);d=mul(d,1/len(d));
  float tg=d.y<-1e-5f?-ro.y/d.y:1e9f;float tm=fminf(tg,70);float t=.05f;int id=-1,hit=0;
  for(int i=0;i<160&&t<tm;i++){float h=map(add(ro,mul(d,t)),&id);if(h<.0006f*t+.0003f&&id>=0){hit=1;break;}t+=h*.93f;}
  od[o]=1e9;oi[o]=-1;osh[o]=1;oao[o]=1;gsh[o]=1;
  if(hit){V p=add(ro,mul(d,t));float e=.0025f;V k[4]={{1,-1,-1},{-1,-1,1},{-1,1,-1},{1,1,1}};V n=v(0,0,0);for(int j=0;j<4;j++)n=add(n,mul(k[j],map(add(p,mul(k[j],e)),0)));n=mul(n,1/(len(n)+1e-9f));
   od[o]=t;oi[o]=id;on[o*3]=n.x;on[o*3+1]=n.y;on[o*3+2]=n.z;osh[o]=shadow(add(p,mul(n,.012f)),l);
   float a=0,w=1;for(int j=1;j<=4;j++){float q=.03f*j;a+=(q-map(add(p,mul(n,q)),0))*w;w*=.7f;}oao[o]=fmaxf(0,1-3.2f*a);}
  else if(tg<60)gsh[o]=shadow(add(ro,mul(d,tg)),l);
 }}
