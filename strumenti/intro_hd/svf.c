#include <math.h>
void svf(const float*x,const float*fc,float q,float*o,int n,float sr){float a=0,b=0;for(int i=0;i<n;i++){float g=tanf(3.14159f*fmin(fc[i],sr*.42f)/sr),k=1/q,a1=1/(1+g*(g+k)),v3=x[i]-b,v1=a1*(a+g*v3),v2=b+g*v1;a=2*v1-a;b=2*v2-b;a=tanhf(a*.5f)*2;o[i]=v2;}}
