import json,base64,re
s=open('motore.js').read()
b=lambda f:base64.b64encode(open(f,'rb').read()).decode()
# torcia: cono di luce + tono da film, solo nello shader del cane
cono="float cono(vec3 p){vec4 q=uSM*vec4(p,1.);float r=length((q.xy/q.w)*vec2(1.,1.)-uCc);return smoothstep(.62,.12,r)*(.82+.18*smoothstep(.10,.30,abs(r-.22)))+.015;}\nvec3 tono(vec3 c){c*=1.0;c=(c*(2.51*c+.03))/(c*(2.43*c+.59)+.14);return pow(clamp(c,0.,1.),vec3(1./2.2));}\n"
i=s.index('const FS_C=');j=s.index('const VS_O=')
f=s[i:j].replace('uniform int uM;uniform float uGu',cono+'uniform int uM;uniform float uGu',1).replace('uniform vec3 uL,','uniform vec3 uL,')
f=f.replace('float cono','uniform vec2 uCc;\nfloat cono',1)
f=f.replace('float s=ombra(wp,n),nl','float s=ombra(wp,n)*cono(wp),nl').replace('o=vec4(aria(col,wp),1.)','o=vec4(tono(col),1.)')
for a,bb in [
 ('vec2(abs(h.x)-.0392,h.y-.0168)/1.30','vec2(abs(h.x)-.0378,h.y-.0167)/.96'),
 ('mix(vec3(.36,.165,.036),vec3(.21,.080,.016),smoothstep(.0060,.0115,r))','mix(vec3(.130,.048,.011),vec3(.034,.012,.004),smoothstep(.0066,.0118,r))'),
 ('smoothstep(.0066,.0056,r)','smoothstep(.0082,.0070,r)'),
 ('vec3(.55,.50,.45)','vec3(.022,.013,.010)'),
 ('vec3(1.6),smoothstep(.0033,.0022,length(e-vec2(-.0038,.0030)))','vec3(1.2),smoothstep(.0021,.0014,length(e-vec2(-.0030,.0036)))'),
 ('e.y>.0080-uBat*.021-.14*e.x','e.y>.0078-uBat*.021-.05*abs(e.x)'),
 ('c=vec3(.050,.025,.014)*(.8+.4*v3(rp*700.))','c=vec3(.020,.011,.008)*(.8+.4*v3(rp*700.))'),
 ('c=vec3(.050,.030,.025);ru=.22','c=vec3(.018,.011,.009);ru=.42'),
 # fossetta dell'occhio e naso
 ('vec2(.0385,.0165))/vec2(.0245,.0255)','vec2(.0378,.0162))/vec2(.0185,.0180)'),
 ('oc<1.12&&uGu>0.','oc<.70+.45*uGu'),
 ('(h-vec3(0.,-.003,.126))','(h-vec3(0.,-.032,.156))'),('<.0275&&uGu>.12','<.0215&&uGu>.10'),('h.y+.013)','h.y+.0385)'),
 # riccioli: il pelo gira su se stesso mentre esce
 ('vec3 q=rp*150.;q+=1.6*vec3(sin(q.y*.9+uGu*2.2),sin(q.z*.8+uGu*2.),sin(q.x*.85));',
  'vec3 q=rp*400.;{vec3 w=rp*88.;vec3 g=3.*vec3(sin(w.y+1.7*sin(w.z*.7)),sin(w.z*1.1+1.6*sin(w.x*.8)),sin(w.x*.95+1.5*sin(w.y*.9)));q+=vec3(cos(g.x+uGu*4.2),sin(g.y+uGu*4.2),cos(g.z+uGu*4.2))*(1.2+2.6*uGu);}'),
 ('v3(q)*.62+v3(q*2.3)*.38','v3(q)*.72+v3(rp*95.)*.28'),
 ('vec3(0.,-.080,.098)','vec3(0.,-.090,.104)'),
 ('if(h.y<-.102&&length(vec2(h.x/.0172,(h.y+.102)/.022))','if(h.y<-.112&&length(vec2(h.x/.0172,(h.y+.112)/.022))'),
 ('uGu>.1&&h.y>.036&&abs(h.x)<.078&&h.z<.088','uGu>.1+.42*smoothstep(.070,.082,abs(h.x))&&h.y>.034&&abs(h.x)<.105&&h.z<.094'),
 ('!(h.z>.045&&h.y<.074&&abs(h.x)<.036)','!(h.z>.045&&h.y<.070&&abs(h.x)<.032&&uGu<.42)'),
 # colori letti dalla foto
 ('c=mix(vec3(.030,.015,.010),vec3(.120,.064,.040),uGu)','c=mix(vec3(.012,.006,.004),vec3(.050,.026,.017),uGu)'),
 ('vec3(.255,.190,.150)','vec3(.150,.112,.092)'),
 ('(smoothstep(.0,.06,h.y)*step(.5,rp.y)*.85+su*.45+.16)','(smoothstep(.022,.075,h.y)*step(.5,rp.y)*1.05+su*.34+.10)'),
 ('mix(vec3(.150,.055,.024),vec3(.250,.105,.046),fi)*(1.-.35*mu)','mix(vec3(.040,.016,.009),vec3(.088,.035,.017),fi)*mix(1.,mix(.55,1.05,smoothstep(-.055,.0,h.y)),mu)'),
 ('c*=mix(.45,1.15,uGu)','c*=mix(1.,.30,exp(-pow(oc_/2.3,2.)))*mix(.65,2.1,uGu)'),
 ('float oro=','float oc_=length((vec2(abs(h.x),h.y)-vec2(.0378,.0162))/vec2(.0185,.0180))+step(h.z,.02)*9.;float oro='),
]:
    assert f.count(a)==1,a; f=f.replace(a,bb)
s=s[:i]+f+"const VS_C=VS_G.replace('uGu*.019-vec3(0.,uGu*uGu*.006,0.)','uGu*(.019+.012*smoothstep(.665,.74,p.y)*step(.12,p.z)-.006*smoothstep(.36,.42,p.z))-vec3(0.,uGu*uGu*(.006+.008*smoothstep(.10,.15,abs(p.x))*step(.12,p.z)),0.)');\n"+s[j:]
s=re.sub(r'this\.P=\{g:this\.prog.*?\};','this.P={c:this.prog(VS_C,FS_C),o:this.prog(VS_O,FS_0)};',s,count=1)
stanza=r'''
const VS_W=`#version 300 es
layout(location=0)in vec3 p;layout(location=1)in vec3 n;uniform mat4 uVP;out vec3 wp,wn;void main(){wp=p;wn=n;gl_Position=uVP*vec4(p,1.);}`;
const FS_W=`#version 300 es
precision highp float;in vec3 wp,wn;out vec4 o;${LUCE}
uniform vec2 uCc;'''+cono+r'''
float fb(vec2 p){return vn(p)*.5+vn(p*2.1)*.3+vn(p*4.3)*.2;}
void main(){vec3 n=normalize(wn),v=normalize(uCam-wp),c;float ru=.7,sp=.02;
 if(n.y>.5){float t=wp.x/.11,i=floor(t),f=fract(t);float z=wp.z+h21(vec2(i,3.))*2.;float k=floor(z/.9);c=mix(vec3(.10,.052,.026),vec3(.19,.105,.055),h21(vec2(i,k)));c*=.65+.6*fb(vec2(wp.x*70.,z*5.));float g=min(smoothstep(.0,.03,f)*smoothstep(1.,.97,f),smoothstep(0.,.004,fract(z/.9)));c*=mix(.18,1.,g);ru=.34+.25*fb(wp.xz*9.);sp=.045;n=normalize(n+vec3(fb(wp.xz*vec2(90.,8.))-.5,0.,fb(wp.xz*vec2(60.,7.)+9.)-.5)*.10);}
 else{vec2 u=vec2(abs(n.z)>.5?wp.x:wp.z,wp.y);if(u.y<.16){c=vec3(.30,.27,.22)*(.8+.3*fb(u*20.));c*=mix(.4,1.,smoothstep(.0,.006,abs(u.y-.135)));ru=.45;sp=.04;}
  else{c=vec3(.235,.20,.115)*(.75+.4*fb(u*3.));vec2 g=(fract(u/vec2(.24,.30)+vec2(0.,.5*mod(floor(u.x/.24),2.)))-.5)*vec2(.24,.30);float a=atan(g.y,g.x),r=length(g);float q=smoothstep(.004,.0,abs(r-.055-.022*cos(a*5.)))+smoothstep(.003,.0,abs(r-.024-.008*cos(a*4.)));c*=1.-.42*clamp(q,0.,1.);c*=mix(.55,1.,smoothstep(.16,.5,u.y+.25*fb(u*4.)));c*=.94+.12*vn(u*900.);}}
 float s=ombra(wp,n)*cono(wp),nl=max(dot(n,uL),0.);vec3 col=c*(cielo(n)*smoothstep(-.05,.35,wp.y+.2)+uLc*nl*s);col+=uLc*s*nl*ggx(n,v,uL,ru)*sp;
 float ct=exp(-pow(length(wp.xz-vec2(.0,-.05))/.26,2.))*step(.5,n.y);col*=1.-.45*ct;o=vec4(tono(col),1.);}`;
'''
h='''<!doctype html><meta charset=utf-8><style>body{margin:0;background:#000}</style><body><script>'''+s+stanza+'''
const D=t=>Uint8Array.from(atob(t),c=>c.charCodeAt(0)).buffer;
const m=new Motore(16,16,1),g=m.g;m.corpo('c','''+open('cane.json').read()+''',D("'''+b('cane.bin')+'''"));const PO=new Float32Array(D("'''+b('cane_pose.bin')+'''"));m.P.w=m.prog(VS_W,FS_W);
function quad(L){return m.geo($(L.flat(9)),[3,3])}
const Q=(a,b,c,d,n)=>[a,b,c,a,c,d].map(p=>[p,n]);
const st=quad([Q([-4,0,4],[4,0,4],[4,0,-1.5],[-4,0,-1.5],[0,1,0]),Q([-4,0,-1.5],[4,0,-1.5],[4,3,-1.5],[-4,3,-1.5],[0,0,1])]);
window.scatta=(o)=>{m.c.width=m.W=o.W;m.c.height=m.H=o.H;m.T=0;
 const f=(o.q||0)*228,O=o.O?new Float32Array(o.O):PO.slice(f,f+228),r=o.ang,co=Math.cos(r),si=Math.sin(r);for(let k=0;k<19;k++){for(let c=0;c<4;c++){const x=O[k*12+c],z=O[k*12+8+c];O[k*12+c]=co*x+si*z;O[k*12+8+c]=-si*x+co*z}}
 const T=o.torcia,Mi=o.verso||[0,.35,0];m.cam=$(o.cam);m.VP=mul(persp(o.fov,o.W/o.H,o.solo?o.vic:.05,o.solo?o.lon:30),guarda(o.cam,o.mira));
 const d=V.nz(V.sub(T,Mi));const nd=mul(orto(-o.R,o.R,-o.R,o.R,.1,o.R*5.3),guarda(T,Mi));const bi=$([.5,0,0,0,0,.5,0,0,0,0,.5,0,.5,.5,.5,1]);
 m.S=nd;m.L={dir:$(d),col:$(o.col),cielo:$(o.cielo),terra:$(o.terra),nebbia:0};
 g.bindFramebuffer(g.FRAMEBUFFER,m.fo);g.viewport(0,0,m.SM,m.SM);g.clear(g.DEPTH_BUFFER_BIT);g.enable(g.DEPTH_TEST);g.useProgram(m.P.o.p);g.uniformMatrix4fv(m.P.o.u.uVP,false,nd);g.uniform4fv(m.P.o.u.uO,O);for(const n of['corpo','testa','orecchie','coda'].concat(o.cap?['cappello']:[]))m.dis(m.mesh['c'+n]);
 g.bindFramebuffer(g.FRAMEBUFFER,null);g.viewport(0,0,o.W,o.H);g.clearColor(0,0,0,o.solo?0:1);g.clear(g.COLOR_BUFFER_BIT|g.DEPTH_BUFFER_BIT);
 let u=m.usa(m.P.w);g.uniform2f(u.uCc,0,0);if(!o.solo)m.dis(st);u=m.usa(m.P.c);g.uniform2f(u.uCc,0,0);g.uniform4fv(u.uO,O);g.uniform1f(u.uCapp,o.cap?1:0);if(u.uBat)g.uniform1f(u.uBat,0);
 for(let i=0;i<=o.st;i++){g.uniform1f(u.uGu,i/o.st);g.uniform1i(u.uM,0);for(const n of['corpo','testa','orecchie','coda'])m.dis(m.mesh['c'+n])}g.uniform1f(u.uGu,0);g.uniform1i(u.uM,1);m.dis(m.mesh.cnaso);if(o.lingua){g.uniform1i(u.uM,2);m.dis(m.mesh.clingua)}if(o.solo||o.cap){g.uniform1i(u.uM,3);m.dis(m.mesh.cpettorina)}if(o.cap){g.uniform1i(u.uM,4);m.dis(m.mesh.ccappello)}
 return m.c.toDataURL('image/png')+'|'+g.getError()};
</script>'''
open('p.html','w').write(h)
