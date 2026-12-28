W='/home/claude/canestrofuria/app/src/main/assets/js/';s=open(W+'biagio.js').read()
def r(a,b,n=1):
    global s
    assert s.count(a)==n,(s.count(a),a[:80]);s=s.replace(a,b)
f=open('/home/claude/bia/shader_comune.js').read();i=f.index('const vec3 T=');j=f.index(' float s=ombra(');corpo=f[i:j].replace('uCapp>.5&&','').replace(',ao)',',occ)').rstrip()
corpo=corpo.replace('fi)*(1.-0.','fi)*(1.-0.');k='c*=mix(1.,.30,exp';assert corpo.count(k)==1;corpo=corpo.replace('mix(.65,2.1,uGu)','mix(BUIO,2.1,uGu)').replace('vec3(.012,.006,.004)','PELLE')
x=f.index('float h31(');V3='#ifdef LEG\n#define v3 vn3\n#define BUIO 1.7\n#define PELLE vec3(.046,.024,.016)\n#else\n#define BUIO .65\n#define PELLE vec3(.012,.006,.004)\n'+f[x:f.index('void main()',x)].strip()+'\n#endif'
a=s.index('const VS_CANE');b=s.index('const FS_CANE0')
vs='''const VS_CANE = `in vec4 aP; in vec4 aN; in vec4 aB; in vec4 aI; uniform mat4 uVP; uniform vec4 uO[57]; uniform float uGu; out vec3 vP,vN,rp,rn; out float vA;
void main(){ vec4 q=vec4(aP.xyz/30000.,1.); vec3 P=vec3(0.),N=vec3(0.); for(int i=0;i<4;i++){ int k=int(aB[i]+.5)*3; P+=aI[i]*vec3(dot(uO[k],q),dot(uO[k+1],q),dot(uO[k+2],q)); N+=aI[i]*vec3(dot(uO[k].xyz,aN.xyz),dot(uO[k+1].xyz,aN.xyz),dot(uO[k+2].xyz,aN.xyz)); }
  P/=aI.x+aI.y+aI.z+aI.w; rp=q.xyz; rn=aN.xyz; vA=aN.w; vN=normalize(N); vec3 p=q.xyz; P+=vN*uGu*(.019+.012*smoothstep(.665,.74,p.y)*step(.12,p.z)-.006*smoothstep(.36,.42,p.z))-vec3(0.,uGu*uGu*(.006+.008*smoothstep(.10,.15,abs(p.x))*step(.12,p.z)),0.); vP=P; gl_Position=uVP*vec4(P,1.); }`;
'''
fs='''// mantello, occhi e vestiti: stesso testo di Androcalcio (strumenti/biagio/shader_comune.js), cambia solo la luce
const FS_CANE = `in vec3 vP,vN,rp,rn; in float vA; out vec4 o; uniform int uM; uniform float uGu,uBat;
'''+V3+'''
void main(){ vec3 n=normalize(vN),v=normalize(uEye-vP),c; float ru=.7,sp=.03,occ=clamp(vA,.3,1.),wr=.2; '''+corpo+'''
  if(uM==0){ ru=.62; sp=.02*uGu; wr=.35; } vec3 k=lit(vP,n,c,ru,sp,wr,occ); if(uM==0)k=min(k,c*4.5+.004)+c*pow(clamp(1.-dot(n,v),0.,1.),3.)*1.1*uGu; o=vec4(k,1.); }`;
'''
s=s[:a]+vs+fs+s[b:]
s=s.replace('17 ossa','19 ossa').replace('Biagio, lo stesso di Androcalcio','Biagio, lo stesso di Androcalcio e della Stanza in piu\'')
s=s.replace('204','228')
# passo, soglie e molle uguali ad Androcalcio
r("(this.m === 'galoppa' ? 3.4 : 4.2)","(this.m === 'galoppa' ? 2.5 : 3.1)");r("(m === 'galoppa' ? 1.24 : .5)","(m === 'galoppa' ? .983 : .40)");r("this.w + dt / .28","this.w + dt / .20")
r("la = at[0] * c - at[2] * s,","la = at[0] * c - at[2] * s, vg = clamp(angDiff(this.yv === undefined || salto ? yaw : this.yv, yaw) / T, -9, 9),")
r("molla(2, la * 2.4, 15, .20); molla(4, -la * 1.5 +","this.yv = yaw; molla(6, av * .5 + at[1] * .35, 15, .42); if (Math.abs(S[6]) > .002) { const e = this.pt(3, 0, .60, .25); for (const h of [3, 4, 5]) this.ruota(h, Rr, clamp(-S[6], -.16, .16), e); } molla(2, la * 2.4 - vg * 26, 15, .20); molla(4, -vg * 42 +")
open(W+'biagio.js','w').write(s)
g=open(W+'sigla.js').read();assert g.count('h < 17')==1;open(W+'sigla.js','w').write(g.replace('h < 17','h < 19'))
