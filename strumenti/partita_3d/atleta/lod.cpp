// semplifica una maglia togliendo spigoli (quadriche); i vertici restano quelli, cambia solo l'elenco dei triangoli
// uso: lod in out  | in: int nv,nt,n; float p[nv*3]; int t[nt*3]; float quote[n]   out: per ogni quota int k; int t[k*3]
#include <cstdio>
#include <vector>
#include <queue>
#include <cmath>
#include <map>
#include <algorithm>
using namespace std;typedef double D;
struct Q{D a[10]={0};void piano(D x,D y,D z,D d,D w){D v[4]={x,y,z,d};int k=0;for(int i=0;i<4;i++)for(int j=i;j<4;j++)a[k++]+=v[i]*v[j]*w;}void piu(const Q&o){for(int i=0;i<10;i++)a[i]+=o.a[i];}
 D e(const float*p)const{D x=p[0],y=p[1],z=p[2];return a[0]*x*x+2*a[1]*x*y+2*a[2]*x*z+2*a[3]*x+a[4]*y*y+2*a[5]*y*z+2*a[6]*y+a[7]*z*z+2*a[8]*z+a[9];}};
struct E{D c;int u,v,su,sv;bool operator<(const E&o)const{return c>o.c;}};
int main(int c,char**a){FILE*f=fopen(a[1],"rb"),*g=fopen(a[2],"wb");int h[3];while(fread(h,4,3,f)==3){int nv=h[0],nt=h[1],n=h[2];vector<float>P(nv*3),r(n);vector<int>T(nt*3);fread(P.data(),4,nv*3,f);fread(T.data(),4,nt*3,f);fread(r.data(),4,n,f);
 vector<Q>q(nv);vector<vector<int>>A(nv);vector<char>vivo(nt,1);vector<int>st(nv,0);map<pair<int,int>,int>S;
 auto nor=[&](int i,int j,int k,D*N){D x[3],y[3];for(int e=0;e<3;e++){x[e]=P[j*3+e]-P[i*3+e];y[e]=P[k*3+e]-P[i*3+e];}N[0]=x[1]*y[2]-x[2]*y[1];N[1]=x[2]*y[0]-x[0]*y[2];N[2]=x[0]*y[1]-x[1]*y[0];return sqrt(N[0]*N[0]+N[1]*N[1]+N[2]*N[2]);};
 for(int t=0;t<nt;t++){int*v=&T[t*3];D N[3];D l=nor(v[0],v[1],v[2],N);for(int e=0;e<3;e++){A[v[e]].push_back(t);int x=v[e],y=v[(e+1)%3];S[{min(x,y),max(x,y)}]++;}if(l<1e-14)continue;for(D&x:N)x/=l;D d=-(N[0]*P[v[0]*3]+N[1]*P[v[0]*3+1]+N[2]*P[v[0]*3+2]);for(int e=0;e<3;e++)q[v[e]].piano(N[0],N[1],N[2],d,l);}
 vector<char>bo(nv,0);for(auto&s:S)if(s.second==1){int x=s.first.first,y=s.first.second;bo[x]=bo[y]=1;}
 for(int t=0;t<nt;t++){int*v=&T[t*3];for(int e=0;e<3;e++){int x=v[e],y=v[(e+1)%3];if(S[{min(x,y),max(x,y)}]!=1)continue;D N[3];D l=nor(v[0],v[1],v[2],N);if(l<1e-14)continue;D s[3]={P[y*3]-P[x*3],P[y*3+1]-P[x*3+1],P[y*3+2]-P[x*3+2]};D m[3]={s[1]*N[2]-s[2]*N[1],s[2]*N[0]-s[0]*N[2],s[0]*N[1]-s[1]*N[0]},k=sqrt(m[0]*m[0]+m[1]*m[1]+m[2]*m[2]);if(k<1e-20)continue;for(D&z:m)z/=k;D d=-(m[0]*P[x*3]+m[1]*P[x*3+1]+m[2]*P[x*3+2]),w=(s[0]*s[0]+s[1]*s[1]+s[2]*s[2])*12;q[x].piano(m[0],m[1],m[2],d,w);q[y].piano(m[0],m[1],m[2],d,w);}}
 priority_queue<E>H;auto metti=[&](int u,int v){if(bo[u]&&!bo[v])return;Q s=q[u];s.piu(q[v]);D L=0;for(int e=0;e<3;e++){D d=P[u*3+e]-P[v*3+e];L+=d*d;}H.push({max(0.,s.e(&P[v*3]))+L*1e-7,u,v,st[u],st[v]});};
 for(auto&s:S){metti(s.first.first,s.first.second);metti(s.first.second,s.first.first);}
 int ora=nt;for(int k=0;k<n;k++){int voglio=int(nt*r[k]);while(ora>voglio&&!H.empty()){E e=H.top();H.pop();if(st[e.u]!=e.su||st[e.v]!=e.sv)continue;int u=e.u,v=e.v;bool no=false;int com=0;
   for(int t:A[u])if(vivo[t]){int*w=&T[t*3];if(w[0]==v||w[1]==v||w[2]==v){com++;continue;}D N[3],M[3];D l=nor(w[0],w[1],w[2],N);int z[3];for(int i=0;i<3;i++)z[i]=w[i]==u?v:w[i];D m=nor(z[0],z[1],z[2],M);if(m<1e-13||(l>1e-14&&(N[0]*M[0]+N[1]*M[1]+N[2]*M[2])<.2*l*m)){no=true;break;}}
   if(no||com==0||com>2)continue;
   for(int t:A[u])if(vivo[t]){int*w=&T[t*3];if(w[0]==v||w[1]==v||w[2]==v){vivo[t]=0;ora--;}else{for(int i=0;i<3;i++)if(w[i]==u)w[i]=v;A[v].push_back(t);}}
   st[u]=1<<30;q[v].piu(q[u]);st[v]++;vector<int>L,B;for(int t:A[v])if(vivo[t]){B.push_back(t);for(int i=0;i<3;i++)if(T[t*3+i]!=v)L.push_back(T[t*3+i]);}A[v]=B;sort(L.begin(),L.end());L.erase(unique(L.begin(),L.end()),L.end());for(int x:L){metti(x,v);metti(v,x);}}
  vector<int>O;for(int t=0;t<nt;t++)if(vivo[t])for(int i=0;i<3;i++)O.push_back(T[t*3+i]);int m=O.size()/3;fwrite(&m,4,1,g);fwrite(O.data(),4,O.size(),g);}}
}
