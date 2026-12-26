// 26/12: calciatori rifatti. Corpo e volti dal modello MakeHuman (CC0), divisa simulata, pelle e capelli disegnati qui.
const VS_A=`#version 300 es
layout(location=0)in vec3 p;layout(location=1)in vec4 n;layout(location=2)in uvec4 b;layout(location=3)in vec4 w;layout(location=5)in vec4 r;
uniform mat4 uVP;uniform vec4 uO[57];uniform float uGu;uniform vec4 uTaglio;uniform vec2 uAbito;uniform vec4 uGuanti;uniform vec3 uSguardo;centroid out vec3 rp,rn,wp,wn,rb,wt;centroid out float ao;
void main(){vec4 q=vec4(p,1.);rb=r.xyz*2.+vec3(0.,1.,0.);vec3 T=vec3(0.,-1.,0.);
if(uAbito.y>.5&&p.y<1.42&&p.y>.86&&abs(p.x)<.26){float b=exp(-pow((p.y-1.12)/.16,2.));q.z+=b*.165*smoothstep(-.04,.10,p.z);q.x*=1.+b*.17;}
if(uGuanti.w>.5&&abs(p.x)>.42&&p.y<1.16)q.xyz+=n.xyz*.0105*smoothstep(-.075,-.055,dot(vec2(abs(p.x),p.y)-vec2(.522,1.007),vec2(.573,-.819)));
// capelli: ogni strato e' un po' piu' lontano dalla testa; lunghi sopra, corti ai lati, pettinati
if(uGu>=0.){float su=smoothstep(1.722,1.768,rb.y),L=mix(uTaglio.y,uTaglio.x,su),g=uGu;vec3 N=n.xyz;
 vec3 av=normalize(vec3(rb.x*2.2,.10,1.)-N*dot(N,vec3(rb.x*2.2,.10,1.))),giu=normalize(vec3(rb.x*1.2,-1.,-.35)-N*dot(N,vec3(rb.x*1.2,-1.,-.35)));T=normalize(mix(giu,av*sign(uTaglio.w+.001),su*step(.05,abs(uTaglio.w))*(uTaglio.w<0.?smoothstep(-.075,.02,rb.z):1.)));
 float cu=uTaglio.z;q.xyz+=L*(N*g*mix(uTaglio.y>.05?mix(.16,.62,su):.66,1.,cu)+T*g*g*mix(.80,.0,cu)*abs(uTaglio.w));if(uTaglio.y>.05)q.xyz+=vec3(0.,-.50*L*g*g,-.12*L*g)*(1.-su*.75);T=normalize(mix(N,T,.35+.6*g));}
vec3 P=vec3(0.),N=vec3(0.),Q=vec3(0.);for(int i=0;i<4;i++){int k=int(b[i])*3;P+=w[i]*vec3(dot(uO[k],q),dot(uO[k+1],q),dot(uO[k+2],q));N+=w[i]*vec3(dot(uO[k].xyz,n.xyz),dot(uO[k+1].xyz,n.xyz),dot(uO[k+2].xyz,n.xyz));Q+=w[i]*vec3(dot(uO[k].xyz,T),dot(uO[k+1].xyz,T),dot(uO[k+2].xyz,T));}
float W=w.x+w.y+w.z+w.w;P/=W;rp=p;rn=n.xyz;wn=N;wt=Q;wp=P;ao=n.w;gl_Position=uVP*vec4(P,1.);}`;
const FS_A=`#version 300 es
precision highp float;precision highp int;centroid in vec3 rp,rn,wp,wn,rb,wt;centroid in float ao;out vec4 o;${LUCE}
uniform int uM;uniform vec3 uPelle,uCap,uC1,uC2,uC3,uC4,uTuta;uniform float uBarba,uGu,uBaffi;uniform vec4 uVolto,uTaglio,uGuanti;uniform vec2 uAbito;uniform sampler2D uKit,uPieghe,uViM,uViP;
float h31(vec3 p){p=fract(p*vec3(.1031,.1030,.0973));p+=dot(p,p.yxz+33.33);return fract((p.x+p.y)*p.z);}
float v3(vec3 p){vec3 i=floor(p),f=fract(p);f=f*f*(3.-2.*f);return mix(mix(mix(h31(i),h31(i+vec3(1,0,0)),f.x),mix(h31(i+vec3(0,1,0)),h31(i+vec3(1,1,0)),f.x),f.y),mix(mix(h31(i+vec3(0,0,1)),h31(i+vec3(1,0,1)),f.x),mix(h31(i+vec3(0,1,1)),h31(i+vec3(1,1,1)),f.x),f.y),f.z);}
/** distanza dall'attaccatura dei capelli (positiva = dentro): fronte, tempie, basetta, giro dell'orecchio, nuca */
float attacca(vec3 q){float a=abs(atan(q.x,q.z-.005)),y=q.y,l;
 l=mix(1.7500,1.7535,smoothstep(.0,.50,a));l=mix(l,1.7240,smoothstep(.62,1.02,a));l=mix(l,1.6980,smoothstep(.98,1.14,a));l=mix(l,1.6660,smoothstep(1.10,1.24,a));l=mix(l,1.7150,smoothstep(1.36,1.46,a));l=mix(l,1.6700,smoothstep(1.78,2.02,a));l=mix(l,1.5930,smoothstep(2.0,2.35,a));
 return y-l+(vn(vec2(q.x*150.+3.,q.y*150.+q.z*90.))-.5)*.0075;}
vec3 rilievo(vec3 n,vec3 p,float h,float k){vec3 a=dFdx(p),b=dFdy(p),r1=cross(b,n),r2=cross(n,a);float d=dot(a,r1);vec3 g=sign(d)*(dFdx(h)*r1+dFdy(h)*r2);vec3 q=abs(d)*n-g*k;float l=dot(q,q);return l>1e-20?q/sqrt(l):n;}
void main(){vec3 n=normalize(wn+vec3(1e-6)),v=normalize(uCam-wp),m=normalize(rn+vec3(1e-6)),c=uPelle;float ru=.5,sp=.04,so=0.,occ=ao,dist=length(uCam-wp),vic=smoothstep(5.,1.7,dist),scuro=smoothstep(.45,.10,uPelle.g);bool te=rb.y>1.545&&abs(rb.x)<.13;
 if(uM==0){if(rp.y<1.535&&rp.y>1.40&&abs(rp.x)<.17&&abs(rp.x)>.079)discard;so=1.;float lab=0.,ba=0.,so_=0.;c*=mix(vec3(.60,.525,.465),vec3(1.),scuro);
  if(te){float a=atan(rb.x,rb.z-.005);vec2 u=vec2(a/4.4+.5,(1.815-rb.y)/.27);vec2 dx=dFdx(rb.xy),dy=dFdy(rb.xy);float es=length(vec2(length(dx),length(dy)))/.27;float li=log2(max(es*1024.,1.))-.6;float ok=step(abs(a),2.18)*smoothstep(1.552,1.580,rb.y);
   vec3 k=textureLod(uViM,u,li).rgb*ok,t=textureLod(uViP,u,li).rgb*2.;t=mix(vec3(1.),t*t/max(t,vec3(.4))*1.,ok);c*=mix(t,mix(vec3(dot(t,vec3(.33))),t,.55),scuro);lab=k.r;so_=k.g;ba=k.b;
   c=mix(c,c*mix(vec3(.90,.60,.57),vec3(.98,.72,.70),scuro),lab*.80);
   c=mix(c,uCap*.36+c*.03,smoothstep(.10,.72,so_*(.85+.25*uVolto.w))*.90);
   float pe=v3(rb*2300.),pf=v3(rb*1250.);float om=smoothstep(.52,.74,pe);c=mix(c,c*vec3(.80,.80,.84),ba*(.22+.20*min(uBarba*3.,1.)));float den=smoothstep(.04,.55,uBarba);c=mix(c,uCap*.50+c*.10,ba*den*mix(.55,mix(.45,1.,om),vic)*(.62+.38*pf));
   if(uAbito.y>.5){float x=abs(rb.x),q=clamp(x/.036,0.,1.),yb=uBaffi-.004-.013*q*q,h=mix(.0088,.0030,q*q)+.0016*(v3(rb*vec3(900.,250.,900.))-.5);float bf=smoothstep(.0012,-.0012,abs(rb.y-yb)-h)*step(x,.0385)*step(.06,rb.z);c=mix(c,vec3(.016,.012,.010)*(.6+.9*v3(rb*vec3(2200.,380.,900.))),bf*.97);lab*=1.-bf;so_=max(so_,bf);}
   float at=attacca(rb),cu=smoothstep(-.003,.018,at);float fi=mix(.78,.62,uTaglio.y<.004?1.:0.);c=mix(c,uCap*.55+c*.10,cu*fi*(.75+.25*v3(rb*1900.)));
   occ*=1.-.35*smoothstep(1.585,1.560,rb.y)*step(.0,rb.z);}
  float h=v3(rb*1150.)*.55+v3(rb*2600.)*.45;if(te)h=mix(h,v3(vec3(rb.x*2600.,rb.y*350.,rb.z*350.)),lab);n=rilievo(n,wp,h*.00042*vic,1.);
  c*=.95+.10*v3(rb*70.);c*=mix(1.,.93+.14*v3(rb*620.),vic);
  float zT=te?smoothstep(.045,.0,abs(rb.x))*smoothstep(.06,.10,rb.z):0.;ru=mix(.50,.40,zT)+.10*(v3(rb*300.)-.5);ru=mix(ru,.33,lab);ru=mix(ru,.62,max(so_,ba*den_()));}
 else if(uM==8){vec3 g=normalize(vec3(0.,0.,1.));float d=length(m.xy-g.xy)+(1.-step(0.,m.z))*2.;vec3 ir=uVolto.z<.12?vec3(.070,.120,.165):uVolto.z<.22?vec3(.075,.10,.055):uVolto.z<.6?vec3(.115,.055,.025):vec3(.055,.026,.014);float an=atan(m.y,m.x);
  ir*=.45+.8*vn(vec2(an*14.,d*16.));ir*=mix(1.5,.75,smoothstep(.14,.33,d));c=mix(vec3(.40,.365,.335),vec3(.36,.24,.20),smoothstep(.55,1.,abs(m.x))*.8);c=mix(c,ir,smoothstep(.375,.345,d));c*=1.-.55*smoothstep(.31,.36,d)*smoothstep(.41,.36,d);c=mix(c,vec3(.004),smoothstep(.150,.132,d));
  float cy=(rp.y-uC4.x)/.0060;occ=mix(1.,.28,smoothstep(.15,1.05,cy))*mix(1.,.6,smoothstep(-.6,-1.1,cy))*.95;ru=.11;sp=.030;}
 else if(uM==9){vec2 u=rb.xy-vec2(0.,1.);if(fract((u.x+u.y)*260.)>.62)discard;c=uCap*.12;ru=.7;sp=.01;}
 else if(uM==1){float at=attacca(rb);float su=smoothstep(1.722,1.768,rb.y),L=mix(uTaglio.y,uTaglio.x,su),cu=uTaglio.z,g=uGu;if(at<g*g*.006)discard;
  // ciocche: celle strette e lunghe nel verso del pelo; ognuna ha la sua altezza
  vec3 q=rb;float az=atan(q.x,q.z-.005);vec3 K;if(cu>.5){vec3 w=q*mix(260.,420.,vic);w+=1.5*vec3(sin(q.y*330.+g*5.),sin(q.z*350.+g*4.),sin(q.x*340.));K=w;}
  else{float r=length(q.xz);vec3 lati=vec3(az*r*1150.,q.y*120.,3.),sopra=vec3(q.x*1150.,q.z*120.,9.);float mo=(vn(vec2(q.x*60.,q.z*55.))-.5)*7.;K=mix(lati,sopra,step(.5,su))+vec3(mo,g*3.,0.);if(L<.006)K=q*1500.;}
  float a=v3(K),b=v3(K*vec3(.31,.8,.8)+7.),f=v3(K*vec3(2.1,1.3,1.)+3.);float pi=a*.50+b*.34+f*.16,bordo=smoothstep(.0,.014,at);float al=cu>.5?.30+.30*g:.26+.42*g*g+.10*g;al+=(1.-bordo)*.16;if(uTaglio.y<.02)al+=.34*(1.-smoothstep(.0,.020,at))*(1.-su);if(pi<al)discard;
  float to=.55+.55*a+.35*(b-.5);c=mix(uCap,uCap*.8+uPelle*.10,(1.-su)*step(uTaglio.y,.006))*mix(.42,1.15,g)*to+vec3(.010,.007,.004)*g;c=mix(c,c*1.35+vec3(.012,.008,.004),smoothstep(.62,.85,b)*g*(1.-cu)*.7);occ*=mix(.40,1.,g);ru=.5;
  vec3 T=normalize(wt+(a-.5)*.30*n),H_=normalize(v+uL);float th=dot(T,H_),k1=pow(sqrt(max(0.,1.-th*th)),38.),k2=pow(sqrt(max(0.,1.-(th+.16)*(th+.16))),14.);float s=ombra(wp,n),nl=dot(n,uL),df=clamp(.35+.65*nl,0.,1.);
  vec3 col=c*(cielo(n)*occ+uLc*df*s*mix(.75,1.,g));col+=uLc*s*max(nl+.2,0.)*(vec3(.030)*k1+uCap*.35*k2)*g*mix(1.,.35,cu);col+=c*uLc*(pow(max(dot(n,F1),0.),2.)*.22+pow(max(dot(n,F2),0.),2.)*.26)*g;o=vec4(aria(col,wp),1.);return;}
 else if(uM==2||uM==3||uM==4){float d=m.z>=0.?1.:-1.;
  if(uM==2){vec2 u=vec2(rp.x*d,rp.y);u=vec2((u.x+.42)/.84,(1.54-u.y)/.70);u.x=u.x*.5+(d<0.?.5:0.);c=textureGrad(uKit,u,dFdx(rp.xy)*vec2(.595,-1.43),dFdy(rp.xy)*vec2(.595,-1.43)).rgb;c*=c*.80;c*=1.-.25*smoothstep(.0045,.0030,abs(rp.y-.903))*step(abs(rp.x),.24)*.6;}
  if(uM==3){c=uC2*(.86+.22*smoothstep(-.6,.6,sin(atan(rp.x,rp.z+.022)*170.)));}
  if(uM==4){c=uC3*.84;float la=step(.12,abs(rp.x))*smoothstep(.017,.014,abs(rp.z-.02-(.95-rp.y)*.05));c=mix(c,uC4,la*.9);c=mix(c,uC4,smoothstep(.592,.590,rp.y));c*=1.-.3*smoothstep(.0014,.0006,abs(rp.y-.5935));}
  vec2 pu=vec2(rp.x*d*1.35+(d<0.?.43:0.),rp.y*1.35);vec3 pg=texture(uPieghe,pu).xyz*2.-1.;float am=uM==3?.03:mix(.10,.20,smoothstep(1.25,.95,rp.y));
  vec3 t=normalize(cross(vec3(0.,1.,0.),n)+vec3(1e-4)),bt=cross(n,t);n=normalize(n+(t*pg.x+bt*pg.y)*am);
  vec2 tr=vec2(rp.x*d,rp.y)*1150.;float ma=(.5+.5*sin(tr.x*1.0))*(.5+.5*sin(tr.y*1.0+3.14*step(.0,sin(tr.x))));c*=mix(1.,.86+.24*ma,smoothstep(3.2,1.1,dist));ru=.58;sp=.040;}
 else if(uM==5){c=uC1*.84;float y=rp.y;c=mix(c,uC2,step(.428,y)*step(y,.440)+step(.408,y)*step(y,.420));float az=atan(rp.x-.099*sign(rp.x),rp.z);float co=sin(az*62.);n=normalize(n+normalize(cross(vec3(0.,1.,0.),n))*cos(az*62.)*.16*vic);c*=1.-.10*(.5-.5*co)*vic;ru=.8;sp=.03;}
 else if(uM==6){c=uC1*.9;float z=rp.z,y=rp.y,x=abs(rp.x)-.104-.055*z;c=mix(c,uC2,smoothstep(.0022,.0,abs(y-.036-.55*(z-.02)-.010*sin(z*40.))-.0065)*step(-.035,z)*step(z,.075)*step(.018,y));
  float li=smoothstep(.0155,.0145,abs(x))*step(.030,z)*step(z,.098)*step(.040,y);c=mix(c,c*.72,li);float la=li*smoothstep(.0021,.0012,abs(fract(z*92.)-.5)/92.+.10*abs(x)*0.);c=mix(c,vec3(.80),la*step(abs(x),.0135));c*=1.-.45*smoothstep(.0016,.0,abs(y-.0165));
  n=rilievo(n,wp,(la*.0011+v3(rp*1500.)*.00012)*vic,1.);ru=.30;sp=.05;}
 else {c=mix(uC2*.55,uC1*.5,step(rp.y,.0035));ru=.38;}
 if(uM==0&&uGuanti.w>.5&&abs(rp.x)>.42&&rp.y<1.16){float d=dot(vec2(abs(rp.x),rp.y)-vec2(.522,1.007),vec2(.573,-.819));if(d>-.065){c=uGuanti.rgb*(.90+.10*vn(rp.xy*900.));c=mix(c,vec3(.03),smoothstep(.004,.0,abs(d+.012)-.014));c=mix(c,vec3(.05),smoothstep(-.056,-.062,d));ru=.62;sp=.03;so=0.;}}
 if(uAbito.x>.5){bool br=rp.y>1.015&&rp.y<1.50&&abs(rp.x)>.20,ga=rp.y<.90&&rp.y>.09;if(uM==0&&!te&&(br||(rp.y<.81&&rp.y>.09))){c=uTuta*.84;ru=.8;sp=.02;so=0.;}
  float riga=br?smoothstep(.026,.019,abs(rp.z-.030))*step(.20,abs(rp.x)):ga&&abs(rp.x)<.30?smoothstep(.040,.032,abs(rp.z-.022))*smoothstep(.118,.132,abs(rp.x)):0.;if(!te){if(uM==2&&abs(rp.x)>.21)c=uTuta*.84;c=mix(c,vec3(.62,.02,.03),riga);}}
 float s=ombra(wp,n),nl=dot(n,uL);vec3 dif;float ng=dot(normalize(wn),uL);
 if(so>0.){vec3 w=mix(vec3(.30,.10,.055),vec3(.16,.07,.05),scuro);vec3 nn=vec3(mix(nl,ng,.65),mix(nl,ng,.30),mix(nl,ng,.15));dif=clamp((nn+w)/(1.+w),0.,1.);dif*=mix(vec3(1.),pow(vec3(max(s,.004)),vec3(.62,1.05,1.15)),1.);}
 else dif=vec3(uM==2||uM==4||uM==3?clamp((nl+.12)/1.12,0.,1.):max(nl,0.))*s;
 float oc2=occ*mix(.75,1.,smoothstep(0.,.35,wp.y));vec3 am=cielo(n)*mix(vec3(oc2),pow(vec3(oc2),vec3(.72,1.05,1.12)),so);
 vec3 col=c*(am+uLc*dif);float f5=pow(1.-max(dot(v,normalize(v+uL)),0.),5.);
 col+=uLc*s*max(nl,0.)*(so>0.?ggx(n,v,uL,ru)*.65+ggx(n,v,uL,ru*.55)*.35*(.6+.6*(1.-ba_())):ggx(n,v,uL,ru))*(sp+(1.-sp)*f5);float fre=pow(1.-max(dot(n,v),0.),5.);
 col+=cielo(reflect(-v,n))*(sp*(uM==8?.7:.6)+fre*(uM==2||uM==4?.14:uM==8?.25:.12)*(1.-ru*.5))*oc2;col+=fari(n,v,c,ru,sp,occ);
 o=vec4(aria(min(col,vec3(30.)),wp),1.);if(o.r!=o.r||o.g!=o.g||o.b!=o.b)o=vec4(c*.5,1.);}`.replace('den_()','smoothstep(.04,.55,uBarba)').replace('*(.6+.6*(1.-ba_()))','');
/** tagli: lunghezza sopra, ai lati, riccio, pettinatura (>0 avanti, <0 indietro) */
const TAGLIO={rasato:[.0045,.0030,0,0],corto:[.017,.0032,0,.75],medio:[.036,.0095,0,-.95],afro:[.030,.021,1,0],lungo:[.030,.052,0,-.9]};
const PEZZI_A=[['testa',0],['occhi',8],['ciglia',9],['braccia',0],['gambe',0],['maglia',2],['colletto',3],['pantaloncini',4],['calze',5],['scarpe',6],['suola',7]],PER_VOLTO={testa:1,occhi:1,ciglia:1};
/** un giocatore. d = distanza da chi guarda: decide quanti strati di capelli */
function disegnaAtleta(m,u,v,o,d){const g=m.g,liv=d<6?'':d<15?'_b':'_c',N=(n)=>m.mesh['1'+n+(PER_VOLTO[n]?v.faccia:'')+(n=='occhi'||n=='ciglia'?'':liv)];g.uniform4fv(u.uO,o);g.uniform3fv(u.uPelle,v.pelle);g.uniform3fv(u.uCap,v.cap);g.uniform1f(u.uBarba,v.barba);g.uniform1f(u.uBaffi,BAFFI_Y);g.uniform4fv(u.uVolto,v.volto);g.uniform2fv(u.uAbito,v.abito);g.uniform4fv(u.uGuanti,v.guanti);g.uniform3fv(u.uTuta,v.tuta);g.uniform4fv(u.uTaglio,TAGLIO[v.tag]);g.uniform1f(u.uGu,-1);m.att(u.uKit,0,v.t);
 for(const[n,t]of PEZZI_A){if(t==9&&d>6||t==8&&d>22||t==7&&d>15)continue;g.uniform1i(u.uM,t);if(t==3)g.uniform3fv(u.uC2,v.c3);if(t==4){g.uniform3fv(u.uC3,v.pan);g.uniform3fv(u.uC4,v.c3)}if(t==5){g.uniform3fv(u.uC1,v.cal);g.uniform3fv(u.uC2,v.c3)}if(t==6){g.uniform3fv(u.uC1,v.sc);g.uniform3fv(u.uC2,[.9,.9,.9])}if(t==8)g.uniform3fv(u.uC4,[OCCHI_Y[v.faccia],0,0]);m.dis(N(n))}
 const T=TAGLIO[v.tag],k=T[0]<.006?6:T[2]?18:22,S=d<3?k:d<7?Math.ceil(k*.55):d<14?5:3;g.uniform1i(u.uM,1);for(let i=1;i<=S;i++){g.uniform1f(u.uGu,i/S);m.dis(m.mesh['1capo'+v.faccia+liv])}g.uniform1f(u.uGu,-1)}
const BAFFI_Y=1.6440;
const OCCHI_Y=[1.6909, 1.6914, 1.6909, 1.6965, 1.6949, 1.697, 1.6925, 1.6916];
