// Motore 3D di prova: OpenGL ES 3.0 (gli stessi shader girano su Android).
const $=(m)=>new Float32Array(m);
const V={sub:(a,b)=>a.map((x,i)=>x-b[i]),cr:(a,b)=>[a[1]*b[2]-a[2]*b[1],a[2]*b[0]-a[0]*b[2],a[0]*b[1]-a[1]*b[0]],dt:(a,b)=>a[0]*b[0]+a[1]*b[1]+a[2]*b[2],nz:a=>{const l=Math.hypot(...a)||1;return a.map(x=>x/l)}};
function mul(a,b){const o=new Float32Array(16);for(let c=0;c<4;c++)for(let r=0;r<4;r++){let s=0;for(let k=0;k<4;k++)s+=a[k*4+r]*b[c*4+k];o[c*4+r]=s}return o}
function guarda(e,t,u=[0,1,0]){const f=V.nz(V.sub(t,e)),s=V.nz(V.cr(f,u)),v=V.cr(s,f);return $([s[0],v[0],-f[0],0,s[1],v[1],-f[1],0,s[2],v[2],-f[2],0,-V.dt(s,e),-V.dt(v,e),V.dt(f,e),1])}
function persp(f,a,n,z){const t=1/Math.tan(f*Math.PI/360);return $([t/a,0,0,0,0,t,0,0,0,0,(z+n)/(n-z),-1,0,0,2*z*n/(n-z),0])}
function orto(l,r,b,t,n,f){return $([2/(r-l),0,0,0,0,2/(t-b),0,0,0,0,-2/(f-n),0,-(r+l)/(r-l),-(t+b)/(t-b),-(f+n)/(f-n),1])}
const LUCE=`
uniform vec3 uL,uLc,uCielo,uTerra,uCam;uniform highp sampler2DShadow uOmb;uniform mat4 uSM;uniform float uNebbia;
float h21(vec2 p){p=fract(p*vec2(123.34,456.21));p+=dot(p,p+45.32);return fract(p.x*p.y);}
float vn(vec2 p){vec2 i=floor(p),f=fract(p);f=f*f*(3.-2.*f);return mix(mix(h21(i),h21(i+vec2(1,0)),f.x),mix(h21(i+vec2(0,1)),h21(i+vec2(1,1)),f.x),f.y);}
float ombra(vec3 p,vec3 n){vec4 q=uSM*vec4(p+n*.012,1.);vec3 s=q.xyz*.5+.5;if(any(lessThan(s,vec3(0.)))||any(greaterThan(s,vec3(1.))))return 1.;float r=h21(gl_FragCoord.xy)*6.283,o=0.;mat2 R=mat2(cos(r),sin(r),-sin(r),cos(r));vec2 t=1.6/vec2(textureSize(uOmb,0));
 for(int i=0;i<8;i++){float a=float(i)*2.4,d=sqrt((float(i)+.5)/8.);o+=texture(uOmb,vec3(s.xy+R*vec2(cos(a),sin(a))*d*t,s.z-.0009));}return o/8.;}
float ggx(vec3 n,vec3 v,vec3 l,float r){vec3 h=normalize(v+l);float a=r*r,nh=max(dot(n,h),0.),nl=max(dot(n,l),1e-3),nv=max(dot(n,v),1e-3),d=nh*nh*(a*a-1.)+1.,k=(r+1.)*(r+1.)/8.;return a*a/(3.14159*d*d)/((nl*(1.-k)+k)*(nv*(1.-k)+k))*.25;}
// 26/12: due fari alle spalle, senza ombra propria: disegnano il bordo del corpo come nelle riprese vere
const vec3 F1=vec3(-.700,.520,-.490),F2=vec3(.735,.470,-.490);
vec3 fari(vec3 n,vec3 v,vec3 c,float ru,float sp,float occ){float a=max(dot(n,F1),0.),b=max(dot(n,F2),0.);return uLc*occ*(c*(a*.17+b*.21)+sp*1.3*(ggx(n,v,F1,ru)*a+ggx(n,v,F2,ru)*b));}
vec3 cielo(vec3 n){return mix(uTerra,uCielo,n.y*.5+.5);}
vec3 aria(vec3 c,vec3 p){float d=length(p-uCam);return mix(c,uCielo*.55+vec3(.05),1.-exp(-d*uNebbia));}
`;
const VS_G=`#version 300 es
layout(location=0)in vec3 p;layout(location=1)in vec4 n;layout(location=2)in uvec4 b;layout(location=3)in vec4 w;
uniform mat4 uVP;uniform vec4 uO[57];uniform float uGu;uniform vec4 uVolto;uniform vec2 uAbito;uniform vec4 uGuanti;out vec3 rp,rn,wp,wn;out float ao;
void main(){vec4 q=vec4(p,1.);
// ogni giocatore ha la sua testa: larghezza, mascella, mento
float te=smoothstep(1.55,1.62,p.y)*step(abs(p.x),.14),ma=te*(1.-smoothstep(1.64,1.70,p.y));q.x*=1.+te*uVolto.x*.055+ma*uVolto.y*.075;q.y-=ma*uVolto.w*.007;
// il Mister ha la pancia
if(uAbito.y>.5&&p.y<1.40&&p.y>.90&&abs(p.x)<.24){float b=exp(-pow((p.y-1.12)/.15,2.));q.z+=b*.125*smoothstep(-.04,.09,p.z);q.x*=1.+b*.14;}
// guantoni del portiere: mano e polso piu' grossi (25/12)
if(uGuanti.w>.5&&abs(p.x)>.42&&p.y<1.16)q.xyz+=n.xyz*.0125*smoothstep(-.075,-.055,dot(vec2(abs(p.x),p.y)-vec2(.504,1.019),vec2(.573,-.819)));
vec3 P=vec3(0.),N=vec3(0.);for(int i=0;i<4;i++){int k=int(b[i])*3;P+=w[i]*vec3(dot(uO[k],q),dot(uO[k+1],q),dot(uO[k+2],q));N+=w[i]*vec3(dot(uO[k].xyz,n.xyz),dot(uO[k+1].xyz,n.xyz),dot(uO[k+2].xyz,n.xyz));}
float W=w.x+w.y+w.z+w.w;P/=W;rp=p;rn=n.xyz;wn=N;P+=normalize(N)*uGu*.019-vec3(0.,uGu*uGu*.006,0.);wp=P;ao=n.w;gl_Position=uVP*vec4(P,1.);}`;
const FS_G=`#version 300 es
precision highp float;precision highp int;in vec3 rp,rn,wp,wn;in float ao;out vec4 o;${LUCE}
uniform int uM;uniform vec3 uPelle,uCap,uC1,uC2,uC3,uC4;uniform float uBarba;uniform vec4 uVolto;uniform vec2 uAbito;uniform vec4 uGuanti;uniform vec3 uTuta;uniform sampler2D uKit,uPieghe;
const vec3 H=vec3(0.,1.695,.012);
float cap(vec2 p,vec2 a,vec2 b,float r){p-=a;b-=a;return length(p-b*clamp(dot(p,b)/dot(b,b),0.,1.))-r;}
void main(){vec3 n=normalize(wn),v=normalize(uCam-wp),m=normalize(rn),c=uPelle;float ru=.55,sp=.04,so=0.,occ=ao;vec3 h=rp-H;
 float dist=length(uCam-wp);float vic=smoothstep(14.,5.,dist);
 if(uM==0){so=1.;ru=.43;{vec3 q=rp*820.;float g0=vn(q.xy+q.z);n=normalize(n+vec3(vn(q.xy+q.z+vec2(1.3,0.))-g0,vn(q.xy+q.z+vec2(0.,1.3))-g0,0.)*.16*vic);}c*=(.95+.10*vn(rp.xy*38.+rp.z*31.))*mix(vec3(.80,.77,.75),vec3(1.),smoothstep(.75,.25,uPelle.r));
  if(rp.y>1.53){float x=abs(h.x);vec2 f=vec2(x,h.y);float fr=smoothstep(.02,.05,h.z);
   c*=mix(vec3(1.),vec3(1.10,.86,.82),(smoothstep(.030,.0,length((f-vec2(.045,-.028))*vec2(1.,1.2)))*.5+smoothstep(.020,.0,length(f-vec2(0.,-.026)))*.22)*fr);
   float bl=.0195*(1.+.16*uVolto.y);float lab=smoothstep(.0035,-.001,cap(f,vec2(0.,-.0600),vec2(bl,-.0605),.0078-.10*x*.8))*fr;c=mix(c,c*vec3(.93,.70,.68),lab*.75);ru=mix(ru,.34,lab);
   float tg=smoothstep(.0014,.0,abs(h.y+.0602-.02*x)-.0004)*step(x,.0225)*fr;c=mix(c,vec3(.10,.03,.03),tg*.45);
   // occhio
   vec2 e=(f-vec2(.0325,.0045));float lid=e.y/(e.y>0.?.0056:.0046),oc=length(vec2(e.x/.0138,lid));float es=1.-smoothstep(.92,1.04,oc);es*=step(.058,h.z);
   float iri=length(e-vec2(-.0006*sign(1.),.0006));vec3 iride=uVolto.z<.001?vec3(.17,.09,.05):uVolto.z<.25?vec3(.10,.22,.34):uVolto.z<.4?vec3(.11,.22,.12):uVolto.z<.75?vec3(.17,.09,.05):vec3(.06,.035,.022);vec3 ec=mix(vec3(.56,.53,.51),iride,smoothstep(.0062,.0055,iri));ec=mix(ec,vec3(.01),smoothstep(.0031,.0026,iri));ec*=.42+.58*smoothstep(1.,.05,lid);ec=mix(ec,vec3(.95),smoothstep(.0016,.0009,length(e-vec2(-.0018,.0022)))*vic);
   c=mix(c,ec,es);ru=mix(ru,.12,es);so*=1.-es;
   float cig=smoothstep(.22,.0,abs(oc-1.03))*step(0.,e.y)*step(.05,h.z);c=mix(c,uCap*.25,cig*.85);
   float pi=smoothstep(.45,.0,abs(oc-1.38))*step(0.,e.y)*step(.05,h.z);c*=1.-.22*pi;
   float so_=cap(f,vec2(.0135,.0235),vec2(.0490,.0265-.4*max(0.,x-.036)),.0040+.0017*uVolto.w-.045*max(0.,x-.03));float pe=vn(vec2(h.x*1900.+h.y*900.,h.y*420.));c=mix(c,uCap*.45+c*.08,smoothstep(.0022,-.0012,so_)*fr*(.72+.28*pe));
   // barba
   float ba=smoothstep(-.022,-.050,h.y-.30*max(0.,x-.030)-.05*step(.02,x)*0.)*smoothstep(-.03,.015,h.z)*smoothstep(-.135,-.110,h.y);ba=max(ba,smoothstep(.007,.0,cap(f,vec2(0.,-.0470),vec2(.021,-.052),.0035))*fr);ba*=1.-lab;ba*=1.-smoothstep(.030,.012,length((f-vec2(.046,-.036))))*.8;
   float gr=vn(h.xy*2600.+h.z*1900.);c=mix(c,uCap*.55,ba*uBarba*(.55+.45*gr));c=mix(c,c*vec3(.90,.88,.90),ba*.35);
   float le=step(.72,uVolto.z*uVolto.w+uVolto.z*.5)*smoothstep(.62,.80,vn(h.xy*520.))*smoothstep(.030,.012,length((f-vec2(.030,-.020))*vec2(.8,1.3)))*fr;c=mix(c,c*vec3(.70,.55,.45),le*.7);
   {float orb=smoothstep(.030,.006,length((f-vec2(.031,.0115))*vec2(.85,1.25)))*fr,nl2=smoothstep(.011,.002,abs(x-.0155-.10*max(0.,-h.y-.012)))*smoothstep(-.050,-.030,h.y)*smoothstep(.004,-.012,h.y)*fr;c*=1.-.16*orb-.08*nl2;occ*=1.-.22*smoothstep(-.085,-.125,h.y);}c*=1.+.05*uVolto.x*(vn(h.xy*60.+uVolto.zw*9.)-.5)*2.;
   ru+=.06*vn(h.xy*900.);
   if(uAbito.y>.5){float bf=smoothstep(.0015,-.0015,cap(f,vec2(0.,-.0465),vec2(.031,-.0600),.0082-.11*x))*fr;c=mix(c,vec3(.018,.014,.012)*(.7+.6*vn(vec2(h.x*1500.,h.y*300.))),bf);}
  }else{c*=.97+.06*vn(rp.xy*260.);}
 }else if(uM==1){float an=atan(h.x,h.z+.03);float s=vn(vec2(an*95.+vn(vec2(an*9.,h.y*40.))*5.,h.y*16.))*.6+vn(vec2(an*260.,h.y*34.))*.4;s=mix(.5,s,smoothstep(16.,3.,dist)*.85+.15);c=uCap*(.62+.70*s)+vec3(.012,.008,.005)*smoothstep(.55,.9,s);ru=.62+.15*s;sp=.028;occ*=.86+.14*smoothstep(1.66,1.80,rp.y);n=normalize(n+(s-.5)*.22*vec3(.6,0.,.5));}
 else if(uM==2||uM==3||uM==4){float d=m.z>=0.?1.:-1.;
  if(uM==2){vec2 u=vec2(rp.x*d,rp.y);u=vec2((u.x+.42)/.84,(1.54-u.y)/.70);u.x=u.x*.5+(d<0.?.5:0.);c=textureGrad(uKit,u,dFdx(rp.xy)*vec2(.595,-1.43),dFdy(rp.xy)*vec2(.595,-1.43)).rgb;c*=c*.80;}
  if(uM==3)c=uC2;if(uM==4){c=uC3*.84;float la=step(.12,abs(rp.x))*smoothstep(.017,.014,abs(rp.z-.02-(.95-rp.y)*.10));c=mix(c,uC4,la*.9);c=mix(c,uC4,smoothstep(.603,.600,rp.y));vec2 q=(vec2(rp.x*d,rp.y)-vec2(.105,.71));}
  vec2 pu=uM==4?vec2(rp.x*d*1.5+(d<0.?.37:0.),rp.y*1.5):vec2(rp.x*d*1.35+(d<0.?.43:0.),rp.y*1.35);vec3 pg=texture(uPieghe,pu).xyz*2.-1.;float am=uM==2?mix(.20,.50,smoothstep(1.25,1.0,rp.y)+smoothstep(.17,.24,abs(rp.x))*.7):uM==4?.42:.14;if(uM!=3){vec3 p2=texture(uPieghe,pu*.43+.21).xyz*2.-1.;pg.xy+=p2.xy*.75;}
  vec3 t=normalize(cross(vec3(0.,1.,0.),n)+vec3(1e-4)),bt=cross(n,t);n=normalize(n+(t*pg.x+bt*pg.y)*am);occ*=mix(1.,texture(uPieghe,pu).a*.7+.45,am*.8);
  float tr=vn(rp.xy*1700.)*.5+.5;c*=mix(1.,.90+.20*tr,vic);ru=.62;sp=.040;}
 else if(uM==5){c=uC1*.84;c=mix(c,uC2,smoothstep(.440,.437,abs(rp.y-.0)-0.)*0.);float y=rp.y;c=mix(c,uC2,step(.428,y)*step(y,.440)+step(.408,y)*step(y,.420));n=normalize(n+vec3(sin(rp.x*2600.),0.,0.)*.05*vic);ru=.8;}
 else if(uM==6){c=uC1;c=mix(c,uC2,smoothstep(.004,.0,abs(fract((rp.z*1.2+rp.y*1.8)*9.)-.5)-.12)*step(.02,rp.z)*step(rp.z,.10)*step(.028,rp.y));c=mix(c,uC2*.8,step(rp.y,.022));float lc=step(abs(abs(rp.x)-.104),.016)*step(.045,rp.z)*step(rp.z,.10)*step(.045,rp.y);c=mix(c,vec3(.75),lc*step(.55,fract(rp.z*95.)));ru=.32;sp=.05;}
 else {c=uC2*.7;ru=.4;}
 if(uM==0&&uGuanti.w>.5&&abs(rp.x)>.42&&rp.y<1.16){float d=dot(vec2(abs(rp.x),rp.y)-vec2(.504,1.019),vec2(.573,-.819));if(d>-.065){c=uGuanti.rgb*(.90+.10*vn(rp.xy*900.));c=mix(c,vec3(.03),smoothstep(.004,.0,abs(d+.012)-.014)+.0);c=mix(c,vec3(.05),smoothstep(-.056,-.062,d));ru=.62;sp=.03;so=0.;}}
 // tuta: braccia e gambe coperte fino a polsi e caviglie, con la riga rossa sul lato
 if(uAbito.x>.5){bool br=rp.y>1.015&&rp.y<1.50&&abs(rp.x)>.14,ga=rp.y<.93&&rp.y>.09;
  if(uM==0&&(br||(rp.y<.81&&rp.y>.09))){c=uTuta*.84;ru=.8;sp=.02;so=0.;}
  float riga=br?smoothstep(.026,.019,abs(rp.z-.030))*step(.20,abs(rp.x)):ga&&abs(rp.x)<.30?smoothstep(.040,.032,abs(rp.z-.022))*smoothstep(.118,.132,abs(rp.x)):0.;c=mix(c,vec3(.62,.02,.03),riga);}
 float s=ombra(wp,n),nl=dot(n,uL);vec3 dif;
 if(so>0.)dif=mix(vec3(max(nl,0.)),clamp((vec3(nl)+vec3(.34,.14,.08))/vec3(1.34,1.14,1.08),0.,1.),so);else dif=vec3(uM==2||uM==4||uM==3?clamp((nl+.12)/1.12,0.,1.):max(nl,0.));
 float oc2=occ*mix(.75,1.,smoothstep(0.,.35,wp.y));vec3 am=cielo(n)*oc2;if(so>0.)am*=mix(vec3(1.),vec3(1.08,.97,.94),1.-occ);
 vec3 col=c*(am+uLc*dif*mix(s,1.,0.));float fre=pow(1.-max(dot(n,v),0.),5.);
 col+=uLc*s*max(nl,0.)*ggx(n,v,uL,ru)*(sp+(1.-sp)*pow(1.-max(dot(v,normalize(v+uL)),0.),5.));col+=cielo(reflect(-v,n))*(sp*.6+fre*(uM==2||uM==4?.16:.10)*(1.-ru*.5))*oc2;
 col+=fari(n,v,c,ru,sp,occ);
 o=vec4(aria(col,wp),1.);}`;
const FS_C=`#version 300 es
precision highp float;precision highp int;in vec3 rp,rn,wp,wn;in float ao;out vec4 o;${LUCE}
uniform int uM;uniform float uGu,uCapp,uBat;
float h31(vec3 p){p=fract(p*vec3(.1031,.1030,.0973));p+=dot(p,p.yxz+33.33);return fract((p.x+p.y)*p.z);}
float v3(vec3 p){vec3 i=floor(p),f=fract(p);f=f*f*(3.-2.*f);return mix(mix(mix(h31(i),h31(i+vec3(1,0,0)),f.x),mix(h31(i+vec3(0,1,0)),h31(i+vec3(1,1,0)),f.x),f.y),mix(mix(h31(i+vec3(0,0,1)),h31(i+vec3(1,0,1)),f.x),mix(h31(i+vec3(0,1,1)),h31(i+vec3(1,1,1)),f.x),f.y),f.z);}
void main(){vec3 n=normalize(wn),v=normalize(uCam-wp),c;float ru=.7,sp=.03,occ=ao;const vec3 T=vec3(0.,.640,.270);vec3 h=(rp-T)/1.27;
 if(uM==0){if(uCapp>.5&&uGu>.1+.42*smoothstep(.070,.082,abs(h.x))&&h.y>.034&&abs(h.x)<.105&&h.z<.094&&!(h.z>.045&&h.y<.070&&abs(h.x)<.032&&uGu<.42))discard;vec3 q=rp*400.;{vec3 w=rp*88.;vec3 g=3.*vec3(sin(w.y+1.7*sin(w.z*.7)),sin(w.z*1.1+1.6*sin(w.x*.8)),sin(w.x*.95+1.5*sin(w.y*.9)));q+=vec3(cos(g.x+uGu*4.2),sin(g.y+uGu*4.2),cos(g.z+uGu*4.2))*(1.2+2.6*uGu);}float ri=v3(q)*.72+v3(rp*95.)*.28,fi=v3(rp*620.+vec3(uGu*3.));if(uGu>0.&&ri*.72+fi*.28<.30+uGu*.46)discard;
  float mu=smoothstep(.030,.072,h.z)*smoothstep(.035,-.010,h.y)*step(.5,rp.y),orr=smoothstep(.095,.13,abs(rp.x))*step(.44,rp.y)*step(.12,rp.z)*smoothstep(.72,.58,rp.y),cod=smoothstep(-.29,-.36,rp.z)*step(.40,rp.y),za=smoothstep(.16,.02,rp.y)*.35;
  float oc_=length((vec2(abs(h.x),h.y)-vec2(.0378,.0162))/vec2(.0185,.0180))+step(h.z,.02)*9.;float oro=clamp(mu*.85+orr*.95+cod*.30+za*.7,0.,1.)*(.35+.65*uGu);c=mix(vec3(.012,.006,.004),vec3(.050,.026,.017),uGu);c*=.80+.40*v3(rp*13.);float su=smoothstep(-.1,.75,rn.y),gri=(smoothstep(.022,.075,h.y)*step(.5,rp.y)*1.05+su*.34+.10)*smoothstep(.35,1.,uGu)*(1.-clamp(oro,0.,1.));c=mix(c,vec3(.150,.112,.092)*(.75+.5*fi),clamp(gri*(.35+.65*v3(rp*34.)),0.,.85));c=mix(c,mix(vec3(.040,.016,.009),vec3(.088,.035,.017),fi)*mix(1.,mix(.55,1.05,smoothstep(-.055,.0,h.y)),mu),oro*.92);
  float oc=length((vec2(abs(h.x),h.y)-vec2(.0378,.0162))/vec2(.0185,.0180));if(h.z>.03&&oc<.70+.45*uGu)discard;if(length((h-vec3(0.,-.032,.156))*vec3(1.,1.15,.8))<.0215&&uGu>.10)discard;if(length((h-vec3(0.,-.090,.104))*vec3(1.,.6,.7))<.0225&&uGu>.25)discard;c*=mix(1.,.30,exp(-pow(oc_/2.3,2.)))*mix(.65,2.1,uGu)*(.72+.5*ri);occ*=mix(.55,1.,uGu);}
 else if(uM==1){if(h.z>.108){c=vec3(.018,.011,.009);ru=.42;sp=.06;float na=smoothstep(.0048,.0030,length(vec2(abs(h.x)-.0075,h.y+.0385)));c*=1.-.7*na;}
  else{vec2 e=vec2(abs(h.x)-.0378,h.y-.0167)/.96;float r=length(e);c=mix(vec3(.130,.048,.011),vec3(.034,.012,.004),smoothstep(.0066,.0118,r));c=mix(c,vec3(.006),smoothstep(.0082,.0070,r));c=mix(c,vec3(.022,.013,.010),smoothstep(.0120,.0128,abs(e.x)+max(0.,-e.y)*.4));c=mix(c,vec3(.02,.012,.01),smoothstep(.0128,.0140,r));c=mix(c,vec3(1.2),smoothstep(.0021,.0014,length(e-vec2(-.0030,.0036))));ru=.10;sp=.07;if(e.y>.0078-uBat*.021-.05*abs(e.x)){c=vec3(.020,.011,.008)*(.8+.4*v3(rp*700.));ru=.8;sp=.02;}}}
 else if(uM==2){if(h.y<-.112&&length(vec2(h.x/.0172,(h.y+.112)/.022))>1.)discard;c=vec3(.68,.20,.24)*(1.-.28*smoothstep(.0028,.0,abs(rp.x))*smoothstep(-.135,-.11,h.y))*(.92+.08*v3(rp*900.));ru=.34;sp=.05;}
 else if(uM==3){c=vec3(.040,.125,.250)*(.75+.5*step(.5,fract(rp.x*220.))*step(.5,fract(rp.y*220.)));float bo=smoothstep(.003,.0015,abs(abs(rp.x)-.030-.12*max(0.,rp.y-.34)));if(rn.z>.3)c=mix(c,vec3(.62,.68,.74),bo*step(.45,fract(rp.y*110.)));ru=.8;}
 else{c=vec3(.50,.014,.022)*mix(.30,1.,ao);float tw=sin((rp.x+rp.y*.6+rp.z)*2600.);c*=.93+.07*tw+.10*(v3(rp*260.)-.5);ru=.92;sp=.015;   // cotone: spento, trama diagonale
  float az=atan(h.x,h.z+.012)*.95493,oh=length(vec2((fract(az+.5)-.5)*.066,h.y-.112));if(h.z>-.088){c=mix(c,vec3(.30,.006,.012),smoothstep(.0050,.0042,oh));c=mix(c,vec3(.02),smoothstep(.0024,.0018,oh));}}
 float s=ombra(wp,n),nl=dot(n,uL),d=uM==0?clamp((nl+.30)/1.30,0.,1.):max(nl,0.);vec3 col=c*(cielo(n)*occ+uLc*d*s);col+=uLc*s*max(nl,0.)*ggx(n,v,uL,ru)*sp*(uM==0?uGu:1.);if(uM==0)col+=c*(uCielo+uLc*s*.5)*pow(1.-max(dot(n,v),0.),3.)*.9*uGu;col+=cielo(reflect(-v,n))*sp*.8*(1.-ru);o=vec4(aria(col,wp),1.);}`;
const VS_C=VS_G.replace('uGu*.019-vec3(0.,uGu*uGu*.006,0.)','uGu*(.019+.012*smoothstep(.665,.74,p.y)*step(.12,p.z)-.006*smoothstep(.36,.42,p.z))-vec3(0.,uGu*uGu*(.006+.008*smoothstep(.10,.15,abs(p.x))*step(.12,p.z)),0.)');   // pelo di Biagio: ciuffo lungo in testa, corto sul muso, orecchie che pendono
const VS_O=`#version 300 es
layout(location=0)in vec3 p;layout(location=2)in uvec4 b;layout(location=3)in vec4 w;uniform mat4 uVP;uniform vec4 uO[57];
void main(){vec4 q=vec4(p,1.);vec3 P=vec3(0.);for(int i=0;i<4;i++){int k=int(b[i])*3;P+=w[i]*vec3(dot(uO[k],q),dot(uO[k+1],q),dot(uO[k+2],q));}P/=w.x+w.y+w.z+w.w;gl_Position=uVP*vec4(P,1.);}`;
const FS_0=`#version 300 es
precision highp float;out vec4 o;void main(){o=vec4(1.);}`;
// prato
const VS_P=`#version 300 es
layout(location=0)in vec3 p;uniform mat4 uVP;out vec3 wp;void main(){wp=p;gl_Position=uVP*vec4(p,1.);}`;
const LINEE=`
float ln(float d,float w,float a){return clamp((w-abs(d))/a+.5,0.,1.);}
float linee(vec2 p){vec2 a2=fwidth(p);float a=max(max(a2.x,a2.y),.004),w=.06,l=0.;vec2 q=vec2(abs(p.x),abs(p.y));float in_=step(q.x,52.56)*step(q.y,34.06);
 l=max(l,ln(q.x-52.5,w,a2.x+.004)*step(q.y,34.06));l=max(l,ln(q.y-34.,w,a2.y+.004)*step(q.x,52.56));l=max(l,ln(p.x,w,a2.x+.004)*step(q.y,34.));
 l=max(l,ln(q.x-36.,w,a2.x+.004)*step(q.y,20.22));l=max(l,ln(q.y-20.16,w,a2.y+.004)*step(35.94,q.x));l=max(l,ln(q.x-47.,w,a2.x+.004)*step(q.y,9.22));l=max(l,ln(q.y-9.16,w,a2.y+.004)*step(46.94,q.x));
 l=max(l,ln(length(p)-9.15,w,a));float r=length(vec2(q.x-41.5,p.y));l=max(l,ln(r-9.15,w,a)*step(q.x,36.));l=max(l,ln(r,.11,a));l=max(l,ln(length(p),.11,a));l=max(l,ln(length(q-vec2(52.5,34.))-1.,w,a));return l*in_;}`;
const PRATO=`uniform vec4 uPi[64];uniform int uNp;
float tocca(vec2 p){float a=1.;for(int i=0;i<uNp;i++){vec2 e=p-uPi[i].xz;float r=uPi[i].w,q=dot(e,e)/(r*r);if(q<6.)a*=1.-.80*exp(-q*1.6)*exp(-max(uPi[i].y,0.)*13.);}return a;}
vec3 prato(vec2 p,sampler2D T,float d,out float alt){
 vec4 a=texture(T,p*.62),b=texture(T,p.yx*.171+.37),e=texture(T,p*.043);alt=a.a;float st=smoothstep(-.06,.06,sin(p.x*3.14159/5.5));
 float k=mix(.5,a.r,smoothstep(60.,8.,d))*.62+b.r*.38;vec3 g=mix(vec3(.016,.044,.009),vec3(.078,.152,.030),k);g*=mix(.80,1.16,st)*(.86+.30*e.r);g=mix(g,g*vec3(1.35,1.12,.75),smoothstep(.50,.85,vn(p*.33)*.6+vn(p*1.7)*.4)*.30);return g;}`;
const FS_P=`#version 300 es
precision highp float;in vec3 wp;out vec4 o;${LUCE}${LINEE}${PRATO}uniform sampler2D uErba;
void main(){float d=length(uCam-wp),al;vec3 g=prato(wp.xz,uErba,d,al);float fu=step(52.5+3.6,abs(wp.x));fu=max(fu,step(34.+3.6,abs(wp.z)));g=mix(g,vec3(.030,.085,.060)*(.85+.3*vn(wp.xz*9.)),fu);
 float l=linee(wp.xz)*(.72+.38*al);g=mix(g,vec3(.66,.72,.62),l);vec3 gr=texture(uErba,wp.xz*.62).rgb;vec3 n=normalize(vec3((texture(uErba,wp.xz*.62+vec2(.004,0.)).a-al)*-2.,1.,(texture(uErba,wp.xz*.62+vec2(0.,.004)).a-al)*-2.)*vec3(smoothstep(45.,5.,d)*.9,1.,smoothstep(45.,5.,d)*.9));
 vec3 v=normalize(uCam-wp);float tc=tocca(wp.xz),s=ombra(wp,vec3(0.,1.,0.))*mix(tc,1.,.35),nl=max(dot(n,uL),0.);float tra=pow(max(dot(-v,uL),0.),3.)*.35;vec3 c=g*(uCielo*tc*(.75+.35*al)+uLc*s*(nl+tra));c+=g*uCielo*pow(1.-max(v.y,0.),4.)*.55;o=vec4(aria(c,wp),1.);}`;
// fili d'erba vicini
const VS_E=`#version 300 es
layout(location=0)in vec2 p;layout(location=4)in vec4 i;uniform mat4 uVP;uniform vec3 uCam;out vec3 wp;out float k;out float r;
void main(){float h=.020+.014*i.w,a=i.z*6.283;vec2 d=vec2(cos(a),sin(a)),c=normalize(vec2(uCam.z-i.y,-(uCam.x-i.x)));vec3 q=vec3(i.x,0.,i.y);float dd=length(uCam-q);float w=max(.0016,dd*.00042);q.xz+=c*p.x*w*(1.-p.y*.8)+d*p.y*p.y*h*.75;q.y=p.y*h;wp=q;k=p.y;r=i.w;gl_Position=uVP*vec4(q,1.);}`;
const FS_E=`#version 300 es
precision highp float;in vec3 wp;in float k,r;out vec4 o;${LUCE}${LINEE}${PRATO}uniform sampler2D uErba;
void main(){float d=length(uCam-wp),al;vec3 g=prato(wp.xz,uErba,d,al)*(.62+1.05*k)*(.75+.5*r);g=mix(g,vec3(.70,.76,.66)*(.6+.5*k),linee(wp.xz)*.92);float s=ombra(wp,vec3(0.,1.,0.));vec3 v=normalize(uCam-wp);float tc=tocca(wp.xz);tc=mix(tc,1.,k*.35);vec3 c=g*tc*(uCielo*(.55+.6*k)+uLc*s*(.62+.5*k*pow(max(dot(-v,uL),0.),2.)));o=vec4(aria(c,wp),1.);}`;
// oggetti semplici: colore, scritte luminose, pubblico, rete
const VS_S=`#version 300 es
layout(location=0)in vec3 p;layout(location=1)in vec3 n;layout(location=2)in vec3 c;layout(location=3)in vec3 u;uniform mat4 uVP;out vec3 wp,wn,cc,uv;void main(){wp=p;wn=n;cc=c;uv=u;gl_Position=uVP*vec4(p,1.);}`;
// oggetti che si muovono: pallone, anelli
const VS_M=`#version 300 es
layout(location=0)in vec3 p;layout(location=1)in vec3 n;layout(location=2)in vec3 c;layout(location=3)in vec3 u;uniform mat4 uVP;uniform mat3 uR;uniform vec3 uP;uniform float uK;out vec3 wp,wn,cc,uv;void main(){vec3 q=uR*p*uK+uP;wp=q;wn=uR*n;cc=c;uv=u;gl_Position=uVP*vec4(q,1.);}`;
const FS_S=`#version 300 es
precision highp float;in vec3 wp,wn,cc,uv;out vec4 o;${LUCE}uniform sampler2D uTex;uniform float uT,uFesta;
void main(){int k=int(uv.z+.5);vec3 n=normalize(wn);if(k==1){vec4 t=texture(uTex,vec2(fract(uv.x+uT*.012),uv.y));float px=1.;o=vec4(aria(t.rgb*t.rgb*1.5,wp),1.);return;}
 if(k==5){o=vec4(cc,1.);return;}
 float s=k==4?1.:ombra(wp,n);vec3 c=cc*(cielo(n)*.8+uLc*s*max(dot(n,uL),0.)*.8);if(k==3){c+=uLc*s*ggx(n,normalize(uCam-wp),uL,.3)*.04;}o=vec4(aria(c,wp),1.);}`;
const VS_F=`#version 300 es
layout(location=0)in vec3 p;layout(location=1)in vec4 u;uniform mat4 uVP;out vec3 wp;out vec4 uv;void main(){wp=p;uv=u;gl_Position=uVP*vec4(p,1.);}`;
const FS_F=`#version 300 es
precision highp float;in vec3 wp;in vec4 uv;out vec4 o;${LUCE}uniform sampler2D uTex;uniform float uT,uFesta;uniform vec3 uC1,uC2;
void main(){float N=32.,x=uv.x,id=floor(x),r=h21(vec2(id,uv.z)),r2=h21(vec2(id+7.,uv.z+3.)),r3=h21(vec2(id+3.,uv.z+11.));if(r3<.035)discard;
 float f=(fract(x)-.5)*.74+.5+(r2-.5)*.10,ju=abs(sin(uT*(3.+2.*uFesta)+r*6.283))*(.02+.16*uFesta*step(.25,r2));float y=uv.y*1.28-.02-ju-(r3-.5)*.10;if(f<0.||f>1.||y<0.||y>1.)discard;
 float su=step(1.-(.10+.62*uFesta),r);float col=floor(r2*8.),ri=su;vec2 gx=vec2(dFdx(uv.x)/8.,dFdx(uv.y)*.64),gy=vec2(dFdy(uv.x)/8.,dFdy(uv.y)*.64);float fi=max(length(gx*vec2(768.,256.)),length(gy*vec2(768.,256.)));vec4 t=textureGrad(uTex,vec2((col+clamp(f,.04,.96))/8.,(ri+1.-clamp(y,.01,.99))*.5),gx*.7,gy*.7);if(t.a<mix(.45,.22,smoothstep(2.,10.,fi)))discard;t.rb/=max(t.a,.3);
 float rc=h21(vec2(id+19.,uv.z+5.));vec3 ve=rc<.30?uC1*.85:rc<.48?uC2:rc<.62?vec3(.045,.05,.08):rc<.70?vec3(.50,.50,.51):rc<.79?vec3(.08,.13,.30):rc<.84?vec3(.45,.30,.06):rc<.92?vec3(.16,.17,.18):rc<.96?vec3(.42,.05,.06):vec3(.10,.22,.12);
 vec3 c=t.r*t.r*vec3(1.);float mz=t.b;vec3 pe=mix(vec3(.60,.36,.24),vec3(.20,.10,.06),step(.82,r3));c=mix(ve,pe,step(.4,mz)*step(mz,.75));c=mix(c,mix(vec3(.03,.02,.015),vec3(.16,.09,.04),r3),step(.75,mz));c*=.30+.95*t.r;
 float al=uv.w;vec3 l=(uCielo*.55+uLc*.16)*al;o=vec4(aria(c*l,wp),1.);}`;
const FS_R=`#version 300 es
precision highp float;in vec3 wp;in vec4 uv;out vec4 o;${LUCE}void main(){vec2 q=uv.xy/.125;vec2 a=abs(fract(q)-.5),w=fwidth(q);float l=max(smoothstep(.5-.07-w.x,.5-.05,a.x),smoothstep(.5-.07-w.y,.5-.05,a.y));float cop=mix(l,.20,clamp(max(w.x,w.y)*1.4-.35,0.,1.));o=vec4(vec3(.72)*(uCielo+uLc*.45),cop*.85);}`;
const VS_Q=`#version 300 es
layout(location=0)in vec2 p;out vec2 u;void main(){u=p;gl_Position=vec4(p*2.-1.,0.,1.);}`;
const FS_B=`#version 300 es
precision highp float;in vec2 u;out vec4 o;uniform sampler2D t;uniform vec2 d;uniform float k;void main(){vec3 c=vec3(0.);float s=0.;for(int i=-7;i<=7;i++){float w=exp(-float(i*i)/20.);vec3 a=texture(t,u+d*float(i)).rgb;c+=max(a-k,vec3(0.))*w;s+=w;}o=vec4(c/s,1.);}`;
const FS_T=`#version 300 es
precision highp float;in vec2 u;out vec4 o;uniform sampler2D t,bl,dz;uniform vec4 uD;uniform vec2 px;uniform float uEsp,uSolo;
float z(vec2 q){float d=texture(dz,q).r*2.-1.;return 2.*uD.z*uD.w/(uD.w+uD.z-d*(uD.w-uD.z));}
vec3 aces(vec3 x){return clamp((x*(2.51*x+.03))/(x*(2.43*x+.59)+.14),0.,1.);}
void main(){vec3 c=texture(t,u).rgb;float nit=uSolo>0.?0.:.42;
 if(uD.y>0.){float Z=z(u),r=clamp((abs(Z-uD.x)/Z-.16)*uD.y,0.,1.);nit*=1.-r;if(r>.04){vec3 a=c;float w=1.,R=r*8.5*(1./px.y)/900.;for(int i=1;i<20;i++){float g=float(i)*2.4,q=sqrt(float(i)/20.)*R;vec2 p=u+vec2(cos(g),sin(g))*q*px;float zz=z(p),k=zz>Z-.8?1.:clamp((abs(zz-uD.x)/zz-.16)*uD.y,0.,1.);a+=texture(t,p).rgb*k;w+=k;}c=a/w;}}
 if(nit>.02){vec3 q=texture(t,u+vec2(px.x,0.)).rgb+texture(t,u-vec2(px.x,0.)).rgb+texture(t,u+vec2(0.,px.y)).rgb+texture(t,u-vec2(0.,px.y)).rgb;c=max(c+clamp((c-q*.25)*nit,-.25,.25),0.);}
 c+=texture(bl,u).rgb*.16;c*=uEsp;vec2 q=u-.5;c*=1.-dot(q,q)*.42;c=aces(c);c=pow(c,vec3(1./2.2));float l=dot(c,vec3(.3,.59,.11));c=mix(vec3(l),c,1.08);if(uSolo>0.){float al=step(texture(dz,u).r,.99999);o=vec4(c*al,al);return;}o=vec4(c,1.);}`;
// 24/12: effetti speciali. Un solo disegno per tutti: x,y,z,lato,alto -> quadratino rivolto a chi guarda (o steso sull'erba)
const VS_X=`#version 300 es
layout(location=0)in vec3 p;layout(location=1)in vec2 u;layout(location=2)in vec4 c;layout(location=3)in float f;uniform mat4 uVP;out vec2 q;out vec4 cc;flat out float ff;void main(){q=u;cc=c;ff=f;gl_Position=uVP*vec4(p,1.);}`;
const FS_X=`#version 300 es
precision highp float;in vec2 q;in vec4 cc;flat in float ff;out vec4 o;uniform sampler2D uTex;uniform float uLuce;
void main(){float r=length(q),a=0.;vec3 k=pow(cc.rgb,vec3(2.2));
 if(ff<.5){a=exp(-r*r*4.5)*clamp(1.-r,0.,1.);o=vec4(k*a*cc.a*3.4,a*cc.a*.12);return;}
 if(ff<1.5){a=pow(clamp(1.-r,0.,1.),.8)*cc.a;o=vec4(k*uLuce*a,a);return;}
 if(ff<2.5){o=vec4(k*uLuce*1.1*cc.a,cc.a);return;}
 if(ff<4.5){a=smoothstep(.72,.90,r)*smoothstep(1.,.93,r)*cc.a;o=vec4(k*a*1.6,a*.5);return;}
 if(ff<5.5){a=exp(-q.y*q.y*9.)*(1.-abs(q.x))*cc.a;o=vec4(k*a*uLuce,a*.6);return;}
 float n=ff-10.;vec2 t=(vec2(mod(n,8.),floor(n/8.))+vec2(q.x*.5+.5,.5-q.y*.5)*.98+.01)/8.;vec4 e=texture(uTex,t);o=vec4(pow(e.rgb,vec3(2.2))*e.a*1.25*cc.a,e.a*cc.a);if(o.a<.01)discard;}`;
class Motore{
 constructor(W,H,qual=1){const c=document.createElement('canvas');c.width=W;c.height=H;document.body.append(c);this.c=c;this.W=W;this.H=H;const g=this.g=c.getContext('webgl2',{preserveDrawingBuffer:true,antialias:false});g.getExtension('EXT_color_buffer_float');g.getExtension('EXT_color_buffer_half_float');g.getExtension('OES_texture_float_linear');this.an=g.getExtension('EXT_texture_filter_anisotropic');
  this.P={g:this.prog(VS_A,FS_A),c:this.prog(VS_C,FS_C),o:this.prog(VS_O,FS_0),p:this.prog(VS_P,FS_P),e:this.prog(VS_E,FS_E),s:this.prog(VS_S,FS_S),sm:this.prog(VS_M,FS_S),mo:this.prog(VS_M.replace('out vec3 wp,wn,cc,uv;','').replace('wp=q;wn=uR*n;cc=c;uv=u;',''),FS_0),so:this.prog(VS_S.replace('out vec3 wp,wn,cc,uv;','').replace('wp=p;wn=n;cc=c;uv=u;',''),FS_0),f:this.prog(VS_F,FS_F),r:this.prog(VS_F,FS_R),b:this.prog(VS_Q,FS_B),t:this.prog(VS_Q,FS_T)};
  this.SM=qual>0?2048:1024;const t=this.omb=g.createTexture();g.bindTexture(g.TEXTURE_2D,t);g.texStorage2D(g.TEXTURE_2D,1,g.DEPTH_COMPONENT24,this.SM,this.SM);for(const[k,v]of[[g.TEXTURE_COMPARE_MODE,g.COMPARE_REF_TO_TEXTURE],[g.TEXTURE_COMPARE_FUNC,g.LEQUAL],[g.TEXTURE_MIN_FILTER,g.LINEAR],[g.TEXTURE_MAG_FILTER,g.LINEAR]])g.texParameteri(g.TEXTURE_2D,k,v);this.fo=g.createFramebuffer();g.bindFramebuffer(g.FRAMEBUFFER,this.fo);g.framebufferTexture2D(g.FRAMEBUFFER,g.DEPTH_ATTACHMENT,g.TEXTURE_2D,t,0);
  this.mesh={};this.vao0=this.geo($([0,0,2,0,0,2]),[2]).v;this.liv=-1;if(!this.scendi(W,H))throw Error('la scheda grafica non regge il disegno')}
 /** formati del disegno, dal migliore al piu' semplice: si scende se la scheda grafica non ce la fa o se esce tutto nero */
 scendi(W,H){const g=this.g,F=[[g.RGBA16F,4],[g.RGBA16F,0],[g.RGBA8,4],[g.RGBA8,0],[g.RGBA8,-1]];while(++this.liv<F.length){[this.fmt,this.camp]=F[this.liv];this.misura(W,H);let ok=!g.getError();for(const f of[this.ms,this.f1,this.fb1,this.fb2]){g.bindFramebuffer(g.FRAMEBUFFER,f);ok=ok&&g.checkFramebufferStatus(g.FRAMEBUFFER)==g.FRAMEBUFFER_COMPLETE}if(ok)return true}return false}
 /** dove si perde l'immagine: scena, sfocatura, uscita, uscita dopo una pulizia rossa, valori usati (solo se esce nera) */
 diagnosi(){const g=this.g,p=new Uint8Array(4),q=new Float32Array(4),L=(f,x,y)=>{g.bindFramebuffer(g.FRAMEBUFFER,f);if(this.fmt==g.RGBA8||!f){g.readPixels(x|0,y|0,1,1,g.RGBA,g.UNSIGNED_BYTE,p);return[...p].join(',')}g.readPixels(x|0,y|0,1,1,g.RGBA,g.FLOAT,q);return[...q].map(v=>v.toFixed(2)).join(',')};const w=this.W/2,h=this.H/2,o=['scena '+L(this.f1,w,h),'sfoc '+L(this.fb2,w/4,h/4),'uscita '+L(null,w,h)];const P=this.P.t;o.push('esp '+g.getUniform(P.p,P.u.uEsp)+' t '+g.getUniform(P.p,P.u.t));g.bindFramebuffer(g.FRAMEBUFFER,null);g.clearColor(1,0,0,1);g.clear(g.COLOR_BUFFER_BIT);o.push('rosso '+L(null,w,h),this.W+'x'+this.H,'err '+g.getError());const i=g.getExtension('WEBGL_debug_renderer_info');o.push(i?g.getParameter(i.UNMASKED_RENDERER_WEBGL):'');return o.join('; ').replace(/[|"]/g,' ')}
 /** luce media di 16 punti dell'immagine finita, 0-255 */
 luce(){const g=this.g,p=new Uint8Array(4);let s=0;g.bindFramebuffer(g.FRAMEBUFFER,null);for(let i=0;i<16;i++){g.readPixels((this.W*(i%4+.5)/4)|0,(this.H*((i>>2)+.5)/4)|0,1,1,g.RGBA,g.UNSIGNED_BYTE,p);s+=p[0]+p[1]+p[2]}return s/48}
 /** bersagli del disegno: si rifanno quando cambia la risoluzione */
 misura(W,H){const g=this.g;if(this.vecchi)for(const[t,o]of this.vecchi)g['delete'+t](o);const Z=this.vecchi=[];this.W=W;this.H=H;this.c.width=W;this.c.height=H;
  const rb=(f)=>{const r=g.createRenderbuffer();Z.push(['Renderbuffer',r]);g.bindRenderbuffer(g.RENDERBUFFER,r);g.renderbufferStorageMultisample(g.RENDERBUFFER,this.camp,f,W,H);return r};if(this.camp>=0){this.ms=g.createFramebuffer();Z.push(['Framebuffer',this.ms]);const a=rb(this.fmt),b=rb(g.DEPTH_COMPONENT24);g.bindFramebuffer(g.FRAMEBUFFER,this.ms);g.framebufferRenderbuffer(g.FRAMEBUFFER,g.COLOR_ATTACHMENT0,g.RENDERBUFFER,a);g.framebufferRenderbuffer(g.FRAMEBUFFER,g.DEPTH_ATTACHMENT,g.RENDERBUFFER,b)}
  const T=(f,w,h,l)=>{const t=g.createTexture();Z.push(['Texture',t]);g.bindTexture(g.TEXTURE_2D,t);g.texStorage2D(g.TEXTURE_2D,1,f,w,h);for(const k of[g.TEXTURE_WRAP_S,g.TEXTURE_WRAP_T])g.texParameteri(g.TEXTURE_2D,k,g.CLAMP_TO_EDGE);for(const k of[g.TEXTURE_MIN_FILTER,g.TEXTURE_MAG_FILTER])g.texParameteri(g.TEXTURE_2D,k,l);return t};const F=(t,z)=>{const f=g.createFramebuffer();Z.push(['Framebuffer',f]);g.bindFramebuffer(g.FRAMEBUFFER,f);g.framebufferTexture2D(g.FRAMEBUFFER,g.COLOR_ATTACHMENT0,g.TEXTURE_2D,t,0);if(z)g.framebufferTexture2D(g.FRAMEBUFFER,g.DEPTH_ATTACHMENT,g.TEXTURE_2D,z,0);return f};
  this.t1=T(this.fmt,W,H,g.LINEAR);this.tz=T(g.DEPTH_COMPONENT24,W,H,g.NEAREST);this.f1=F(this.t1,this.tz);if(this.camp<0)this.ms=this.f1;this.bw=W>>2;this.bh=H>>2;this.b1=T(this.fmt,this.bw,this.bh,g.LINEAR);this.b2=T(this.fmt,this.bw,this.bh,g.LINEAR);this.fb1=F(this.b1);this.fb2=F(this.b2);}
 prog(v,f){const g=this.g,p=g.createProgram();for(const[k,s]of[[g.VERTEX_SHADER,v],[g.FRAGMENT_SHADER,f]]){const o=g.createShader(k);g.shaderSource(o,s);g.compileShader(o);if(!g.getShaderParameter(o,g.COMPILE_STATUS))throw Error(g.getShaderInfoLog(o)+'\n'+s.split('\n').slice(0,3));g.attachShader(p,o)}g.linkProgram(p);if(!g.getProgramParameter(p,g.LINK_STATUS))throw Error(g.getProgramInfoLog(p));const u={},n=g.getProgramParameter(p,g.ACTIVE_UNIFORMS);for(let i=0;i<n;i++){const a=g.getActiveUniform(p,i).name;u[a.replace('[0]','')]=g.getUniformLocation(p,a)}return{p,u}}
 corpo(l,idx,buf,st=24){const g=this.g,visti={};for(const m of idx){const v=g.createVertexArray();g.bindVertexArray(v);if(visti[m.ov])g.bindBuffer(g.ARRAY_BUFFER,visti[m.ov]);else{g.bindBuffer(g.ARRAY_BUFFER,visti[m.ov]=g.createBuffer());g.bufferData(g.ARRAY_BUFFER,new Uint8Array(buf,m.ov,m.v*st),g.STATIC_DRAW)}g.enableVertexAttribArray(0);g.vertexAttribPointer(0,3,g.FLOAT,false,st,0);g.enableVertexAttribArray(1);g.vertexAttribPointer(1,4,g.BYTE,true,st,12);g.enableVertexAttribArray(2);g.vertexAttribIPointer(2,4,g.UNSIGNED_BYTE,st,16);g.enableVertexAttribArray(3);g.vertexAttribPointer(3,4,g.UNSIGNED_BYTE,true,st,20);if(st==32){g.enableVertexAttribArray(5);g.vertexAttribPointer(5,4,g.SHORT,true,32,24)}g.bindBuffer(g.ELEMENT_ARRAY_BUFFER,g.createBuffer());g.bufferData(g.ELEMENT_ARRAY_BUFFER,new Uint8Array(buf,m.oi,m.t*12),g.STATIC_DRAW);this.mesh[l+m.nome]={v,n:m.t*3,i:true}}g.bindVertexArray(null)}
 geo(dati,att,idx){const g=this.g,v=g.createVertexArray();g.bindVertexArray(v);g.bindBuffer(g.ARRAY_BUFFER,g.createBuffer());g.bufferData(g.ARRAY_BUFFER,dati,g.STATIC_DRAW);const st=att.reduce((a,b)=>a+b,0)*4;let o=0;att.forEach((n,i)=>{g.enableVertexAttribArray(i);g.vertexAttribPointer(i,n,g.FLOAT,false,st,o);o+=n*4});let n=dati.length*4/st;if(idx){g.bindBuffer(g.ELEMENT_ARRAY_BUFFER,g.createBuffer());g.bufferData(g.ELEMENT_ARRAY_BUFFER,idx,g.STATIC_DRAW);n=idx.length}g.bindVertexArray(null);return{v,n,i:!!idx}}
 tex(src,mip=true,rip=true){const g=this.g,t=g.createTexture();g.bindTexture(g.TEXTURE_2D,t);if(src.data)g.texImage2D(g.TEXTURE_2D,0,g.RGBA,src.width,src.height,0,g.RGBA,g.UNSIGNED_BYTE,src.data);else g.texImage2D(g.TEXTURE_2D,0,g.RGBA,g.RGBA,g.UNSIGNED_BYTE,src);if(mip)g.generateMipmap(g.TEXTURE_2D);g.texParameteri(g.TEXTURE_2D,g.TEXTURE_MIN_FILTER,mip?g.LINEAR_MIPMAP_LINEAR:g.LINEAR);const w=rip?g.REPEAT:g.CLAMP_TO_EDGE;g.texParameteri(g.TEXTURE_2D,g.TEXTURE_WRAP_S,w);g.texParameteri(g.TEXTURE_2D,g.TEXTURE_WRAP_T,w);if(this.an)g.texParameterf(g.TEXTURE_2D,this.an.TEXTURE_MAX_ANISOTROPY_EXT,8);return t}
 usa(p){const g=this.g,u=p.u,L=this.L;g.useProgram(p.p);g.uniformMatrix4fv(u.uVP,false,this.VP);if(u.uL)g.uniform3fv(u.uL,L.dir);if(u.uLc)g.uniform3fv(u.uLc,L.col);if(u.uCielo)g.uniform3fv(u.uCielo,L.cielo);if(u.uTerra)g.uniform3fv(u.uTerra,L.terra);if(u.uCam)g.uniform3fv(u.uCam,this.cam);if(u.uSM)g.uniformMatrix4fv(u.uSM,false,this.S);if(u.uNebbia)g.uniform1f(u.uNebbia,L.nebbia);if(u.uOmb){g.activeTexture(g.TEXTURE7);g.bindTexture(g.TEXTURE_2D,this.omb);g.uniform1i(u.uOmb,7)}if(u.uT)g.uniform1f(u.uT,this.T);if(u.uNp){const q=this.piedi||[];g.uniform1i(u.uNp,q.length/4);if(q.length)g.uniform4fv(u.uPi,q)}if(u.uFesta)g.uniform1f(u.uFesta,this.festa||0);return u}
 att(u,n,t){const g=this.g;g.activeTexture(g.TEXTURE0+n);g.bindTexture(g.TEXTURE_2D,t);g.uniform1i(u,n)}
 dis(m,modo){const g=this.g;g.bindVertexArray(m.v);if(m.i)g.drawElements(modo??g.TRIANGLES,m.n,g.UNSIGNED_INT,0);else g.drawArrays(modo??g.TRIANGLES,0,m.n)}
}
